package com.example.capture

import android.graphics.Bitmap
import com.example.engine.StrategyProfile
import com.example.engine.StrategyProfileResolver
import com.example.model.BoardStabilityThresholds
import com.example.model.CalibrationStore
import com.example.model.GameMode
import com.example.model.ModeConfidenceStatus
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.OfficialModeCatalog
import com.example.model.PieceColor
import com.example.vision.BoosterStabilityTracker
import com.example.vision.ColorProfileKind
import com.example.vision.HudFingerprint
import com.example.vision.HudOcrReader
import com.example.vision.HudOcrSmoother
import com.example.vision.HudVisualScanResult
import com.example.vision.HudVisualScanner
import com.example.vision.LoadoutDetector
import com.example.vision.ModeClassifier
import com.example.vision.ModeStabilityTracker
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.PerkStabilityTracker
import com.example.vision.PipReader
import com.example.vision.PipStabilityTracker
import com.example.vision.RoiTrackingStatus
import com.example.vision.VisualLoadoutMatcher

internal data class HudPassResult(
    val effectiveMode: GameMode,
    val effectivePaletteSize: Int,
    val palette: List<PieceColor>,
    val strategy: StrategyProfile,
    val visualHud: HudVisualScanResult,
    val isOpponentTurnNow: Boolean,
    val guardedMovesForReadiness: Int?,
    val invalidatedBoardDigest: Boolean
)

/**
 * Coordinates PipReader, HudVisualScanner (masked against all self-overlay
 * rects), throttled ML Kit OCR, Mode/Loadout auto-detection, and MatchContextLock.
 */
internal class LiveCaptureHudCoordinator(
    private val store: CalibrationStore,
    private val autoLoop: AutoLoopController
) {
    private val ocrReader by lazy { HudOcrReader() }
    private val ocrSmoother = HudOcrSmoother()
    private val pipTracker = PipStabilityTracker()
    private val modeStabilityTracker = ModeStabilityTracker()
    private val boosterTracker = BoosterStabilityTracker()
    private val perkTracker = PerkStabilityTracker()
    private val matchLock = MatchContextLockController()

    var activeStrip: NormalizedPipStrip? = null
    var lastObservedBoardColors: Int? = null
    var lastObservedMushrooms: Boolean = false
    var lastKnownValidMoves: Int? = null
        private set

    private var lastBannerText: String = ""
    private var lastBannerSeenMs: Long = 0L
    private var lastLoadoutText: String = ""
    private var lastOpponentBannerSeenMs: Long = 0L
    private var lastVisualHud: HudVisualScanResult? = null
    private var ocrBurstUntilMs: Long = 0L
    private var visualOppTurnStreak: Int = 0
    private var visualOppTurnStartedMs: Long = 0L
    private var lastOcrTimeMs: Long = 0L
    private var lastUnlockMatchTrigger: Long = 0L
    private var lastManualPinSyncTrigger: Long = 0L
    private var lastManualPerk1Nano: Long = 0L
    private var lastManualPerk2Nano: Long = 0L
    private var consecutiveZeroMovesCount: Int = 0
    private var pendingUpwardMoves: Int? = null
    private var pendingUpwardStreak: Int = 0
    private var lastSeenRound: Int? = null
    private var lastSeenScore: Int? = null
    private var pendingLocatedStrip: NormalizedPipStrip? = null
    private var pendingLocatedStripStreak: Int = 0
    private var oppScoreClimbCueUntilMs: Long = 0L
    private var lastObservedOppScore: Int? = null
    private var lastObservedPlayerScoreForOppCue: Int? = null
    private var lastObservedMovesForOppCue: Int? = null

    private fun resetMoveGuardState() {
        lastKnownValidMoves = null
        consecutiveZeroMovesCount = 0
        pendingUpwardMoves = null
        pendingUpwardStreak = 0
        lastSeenRound = null
        lastSeenScore = null
    }

    fun currentLockPhase(): MatchLockPhase = matchLock.current().phase

    fun bannerMatchesGame(unknownRatio: Float): Boolean = unknownRatio < 0.85f && GAME_BANNER_KEYWORDS.any {
        lastBannerText.contains(it, ignoreCase = true)
    }

    fun resetForNewSession(cfg: LiveCaptureConfig, st: LiveCaptureState, nowMs: Long) {
        val targetEntry = cfg.params.selectedOfficialModeId?.let { OfficialModeCatalog.findById(it) }
            ?: OfficialModeCatalog.defaultEntryFor(cfg.mode)
        matchLock.resetForNewSession(
            initialMode = cfg.mode,
            initialOfficialModeId = targetEntry.id,
            initialModifiers = cfg.params.activeModifiers,
            initialBoosterId = cfg.params.activeBoosterId,
            initialPerk1Id = cfg.params.selectedPerkIds?.first,
            initialPerk2Id = cfg.params.selectedPerkIds?.second,
            isPinned = st.isAutoModePinned,
            isLoadoutPinned = st.isAutoLoadoutPinned,
            nowMs = nowMs
        )
        lastManualPinSyncTrigger = st.manualPinSyncTrigger
        lastUnlockMatchTrigger = st.unlockMatchTrigger
        activeStrip = cfg.pipStrip
    }

    fun syncManualTriggers(st: LiveCaptureState, nowMs: Long): Boolean {
        var digestReset = false
        if (st.unlockMatchTrigger != 0L && st.unlockMatchTrigger != lastUnlockMatchTrigger) {
            lastUnlockMatchTrigger = st.unlockMatchTrigger
            matchLock.unlockForRescan()
            perkTracker.reset()
            modeStabilityTracker.reset()
            lastBannerText = ""
            lastBannerSeenMs = 0L
            lastLoadoutText = ""
            lastObservedBoardColors = null
            ocrBurstUntilMs = nowMs + 2_500L
            digestReset = true
        }
        if (st.manualPinSyncTrigger != 0L && st.manualPinSyncTrigger != lastManualPinSyncTrigger) {
            lastManualPinSyncTrigger = st.manualPinSyncTrigger
            val cfg = LiveCaptureSessionBus.config.value
            val p = st.effectiveParams
            val targetMode = p.selectedOfficialModeId?.let { OfficialModeCatalog.findById(it)?.baseEngineMode } ?: cfg.mode
            matchLock.syncManualPin(
                mode = targetMode,
                officialModeId = p.selectedOfficialModeId,
                modifiers = p.activeModifiers,
                boosterId = p.activeBoosterId,
                perk1Id = p.selectedPerkIds?.first,
                perk2Id = p.selectedPerkIds?.second,
                pinMode = st.isAutoModePinned,
                pinLoadout = st.isAutoLoadoutPinned,
                nowMs = nowMs
            )
            if (!st.isAutoModePinned) {
                modeStabilityTracker.reset()
                lastBannerText = ""
            }
            if (!st.isAutoLoadoutPinned) {
                lastLoadoutText = ""
            }
            ocrBurstUntilMs = nowMs + 2_000L
            digestReset = true
        }
        st.perk1ManualState?.let { (stamp, avail) ->
            if (stamp != lastManualPerk1Nano) {
                lastManualPerk1Nano = stamp
                perkTracker.setManual(0, avail)
            }
        }
        st.perk2ManualState?.let { (stamp, avail) ->
            if (stamp != lastManualPerk2Nano) {
                lastManualPerk2Nano = stamp
                perkTracker.setManual(1, avail)
            }
        }
        if (st.matchLockToastText != null && nowMs > st.matchLockToastUntilMs && st.matchLockToastUntilMs > 0L) {
            LiveCaptureSessionBus.updateState {
                if (it.matchLockToastUntilMs == st.matchLockToastUntilMs) {
                    it.copy(matchLockToastText = null, matchLockToastUntilMs = 0L)
                } else it
            }
        }
        return digestReset
    }

    fun resetForRecalibrate(nowMs: Long) {
        pipTracker.reset()
        ocrSmoother.reset()
        modeStabilityTracker.reset()
        boosterTracker.reset()
        perkTracker.reset()
        matchLock.onNewMatchReset()
        lastBannerText = ""
        lastBannerSeenMs = 0L
        lastLoadoutText = ""
        lastObservedBoardColors = null
        lastObservedMushrooms = false
        visualOppTurnStreak = 0
        visualOppTurnStartedMs = 0L
        oppScoreClimbCueUntilMs = 0L
        lastObservedOppScore = null
        lastObservedPlayerScoreForOppCue = null
        lastObservedMovesForOppCue = null
        resetMoveGuardState()
        ocrBurstUntilMs = nowMs + 2_500L
        activeStrip = null
        pendingLocatedStrip = null
        pendingLocatedStripStreak = 0
    }

    fun onRoiShifted() {
        activeStrip = null
        pendingLocatedStrip = null
        pendingLocatedStripStreak = 0
        pipTracker.reset()
    }

    fun resetForResize() {
        activeStrip = null
        pendingLocatedStrip = null
        pendingLocatedStripStreak = 0
        pipTracker.reset()
        lastVisualHud = null
        visualOppTurnStreak = 0
        visualOppTurnStartedMs = 0L
        lastOpponentBannerSeenMs = 0L
        oppScoreClimbCueUntilMs = 0L
        lastObservedOppScore = null
        lastObservedPlayerScoreForOppCue = null
        lastObservedMovesForOppCue = null
    }

    fun onTransitionedOutOfLobby(nowMs: Long) {
        ocrBurstUntilMs = nowMs + 2_500L
    }

    fun triggerTransitionOcrBurst(nowMs: Long) {
        ocrBurstUntilMs = maxOf(ocrBurstUntilMs, nowMs + 1_600L)
    }

    fun onLobbyUnlockedReset() {
        ocrSmoother.reset()
        pipTracker.reset()
        perkTracker.reset()
        matchLock.onLobbyEntered()
        modeStabilityTracker.reset()
        lastObservedBoardColors = null
        oppScoreClimbCueUntilMs = 0L
        lastObservedOppScore = null
        lastObservedPlayerScoreForOppCue = null
        lastObservedMovesForOppCue = null
        resetMoveGuardState()
    }

    fun onNewMatchDetected() {
        matchLock.onNewMatchReset()
        perkTracker.reset()
        modeStabilityTracker.reset()
        lastObservedBoardColors = null
        oppScoreClimbCueUntilMs = 0L
        lastObservedOppScore = null
        lastObservedPlayerScoreForOppCue = null
        lastObservedMovesForOppCue = null
        resetMoveGuardState()
    }

    fun clearSessionState() {
        lastBannerText = ""
        lastBannerSeenMs = 0L
        lastLoadoutText = ""
        lastOpponentBannerSeenMs = 0L
        lastVisualHud = null
        lastObservedBoardColors = null
        lastObservedMushrooms = false
        ocrBurstUntilMs = 0L
        modeStabilityTracker.reset()
        boosterTracker.reset()
        perkTracker.reset()
        matchLock.resetForNewSession()
        visualOppTurnStreak = 0
        visualOppTurnStartedMs = 0L
        oppScoreClimbCueUntilMs = 0L
        lastObservedOppScore = null
        lastObservedPlayerScoreForOppCue = null
        lastObservedMovesForOppCue = null
        lastManualPinSyncTrigger = 0L
        lastUnlockMatchTrigger = 0L
        resetMoveGuardState()
        activeStrip = null
        pendingLocatedStrip = null
        pendingLocatedStripStreak = 0
    }

    fun close() {
        ocrReader.close()
    }

    suspend fun runHudPass(
        frame: Bitmap,
        pixels: IntArray,
        w: Int,
        h: Int,
        cfg: LiveCaptureConfig,
        st: LiveCaptureState,
        activeRoi: NormalizedRoi,
        activeRows: Int,
        activeCols: Int,
        isVeryDark: Boolean,
        lastUnknownRatio: Float,
        lastDecisionWasLobby: Boolean,
        nowMs: Long
    ): HudPassResult {
        var effectiveMode = cfg.mode
        var effectivePaletteSize = cfg.paletteSize
        var palette = PieceColor.defaultForSize(effectivePaletteSize)
        var strategy = StrategyProfileResolver.resolve(effectiveMode, st.effectiveParams)
        var invalidatedDigest = false

        val controlMask = st.controlWindowRect
        val markerMasks = st.markerExcludeRects
        val allHudExcludes = buildList {
            controlMask?.let(::add)
            addAll(markerMasks)
        }

        if (activeStrip == null && strategy.hasMoveLimit && !isVeryDark) {
            val located = PipReader.autoLocateStrip(pixels, w, h, activeRoi, excludeRects = allHudExcludes)
            if (located != null) {
                val prev = pendingLocatedStrip
                val isConsistent = prev != null &&
                    prev.totalSlots == located.totalSlots &&
                    kotlin.math.abs(prev.startX - located.startX) <= 0.02f &&
                    kotlin.math.abs(prev.startY - located.startY) <= 0.02f &&
                    kotlin.math.abs(prev.endX - located.endX) <= 0.02f &&
                    kotlin.math.abs(prev.endY - located.endY) <= 0.02f
                pendingLocatedStrip = located
                pendingLocatedStripStreak = if (isConsistent) pendingLocatedStripStreak + 1 else 1
                if (pendingLocatedStripStreak >= 2) {
                    activeStrip = located
                    pendingLocatedStrip = null
                    pendingLocatedStripStreak = 0
                    LiveCaptureSessionBus.updateConfig(preserveLiveParams = true) { it.copy(pipStrip = located) }
                    store.update { it.copy(pipStrip = located) }
                }
            } else {
                pendingLocatedStrip = null
                pendingLocatedStripStreak = 0
            }
        }
        val pipResult = activeStrip?.let { strip ->
            val reading = PipReader.readStrip(pixels, w, h, strip, excludeRects = allHudExcludes)
            pipTracker.observe(reading, st.hudLocks.movesLocked)
        }

        val visualHud = if (!isVeryDark) {
            HudVisualScanner.scan(
                argbPixels = pixels,
                imageWidth = w,
                imageHeight = h,
                roi = activeRoi,
                excludeRect = controlMask,
                excludeRects = markerMasks,
                isColorBlindAssist = (st.activeProfile == ColorProfileKind.ASSIST)
            ).also { lastVisualHud = it }
        } else {
            lastVisualHud ?: HudVisualScanResult()
        }

        val forceOcr = st.forceOcrTrigger != 0L && (nowMs - lastOcrTimeMs > 280L)
        val isLobbyLikeNow = st.roiTrackingStatus == RoiTrackingStatus.SEARCHING || lastDecisionWasLobby
        val lockSnapNow = matchLock.current()
        val ocrIntervalMs = if (nowMs < ocrBurstUntilMs || isLobbyLikeNow || !lockSnapNow.isHardLocked) 420L else 1200L
        var hudMetricsUpdated = false
        val stabilizedPerksPreview = perkTracker.observe(
            visual = visualHud,
            isVeryDark = isVeryDark || lastUnknownRatio > BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO
        )

        if (nowMs - lastOcrTimeMs >= ocrIntervalMs || forceOcr) {
            lastOcrTimeMs = nowMs
            val isLobbyLike = isLobbyLikeNow
            val bundle = ocrReader.readHudBundle(
                fullFrame = frame,
                roi = activeRoi,
                isPvP = strategy.isPvpOpponentActive || strategy.officialMode.isPvP,
                isHpMode = strategy.isHpMode,
                readLoadoutBand = isLobbyLike || !lockSnapNow.isLoadoutFrozen,
                excludeRects = allHudExcludes
            )
            if (!LiveCaptureSessionBus.state.value.isServiceRunning) {
                return HudPassResult(
                    effectiveMode = effectiveMode,
                    effectivePaletteSize = effectivePaletteSize,
                    palette = palette,
                    strategy = strategy,
                    visualHud = visualHud,
                    isOpponentTurnNow = false,
                    guardedMovesForReadiness = null,
                    invalidatedBoardDigest = false
                )
            }
            val rawHud = bundle.snapshot
            val freshOpponentHit = bundle.bannerText.contains("opponent", ignoreCase = true) ||
                bundle.bannerText.contains("giliran lawan", ignoreCase = true)
            lastOpponentBannerSeenMs = if (freshOpponentHit) nowMs else 0L

            val cleanBannerCandidate = if (isLobbyLike) bundle.bannerText else bundle.centerHudText
            if (!lockSnapNow.isModeFrozen && cleanBannerCandidate.isNotBlank() && !freshOpponentHit) {
                lastBannerText = cleanBannerCandidate
                lastBannerSeenMs = nowMs
            }
            if ((isLobbyLike || !lockSnapNow.isLoadoutFrozen) && bundle.loadoutText.isNotBlank()) {
                lastLoadoutText = bundle.loadoutText
            }

            val smoothed = ocrSmoother.smooth(rawHud, st.hudLocks, pipsActive = pipResult?.acceptedCount != null)
            val ocrContextForFingerprint = if (isLobbyLike || !lockSnapNow.isModeFrozen) {
                "$lastBannerText\n${rawHud.movesRemaining?.let { "moves $it" } ?: ""}\n$lastLoadoutText"
            } else {
                "${rawHud.movesRemaining?.let { "moves $it" } ?: ""} ${bundle.centerHudText}"
            }
            val fingerprint = HudFingerprint.fromOcrText(
                rawText = ocrContextForFingerprint,
                hasPipStrip = activeStrip != null,
                isLobbyScreen = isLobbyLike,
                visual = visualHud,
                observedColorCount = lastObservedBoardColors,
                gridRows = activeRows,
                gridCols = activeCols,
                hasMushroomsOnBoard = lastObservedMushrooms,
                maxObservedColorsInMatch = lockSnapNow.maxObservedDistinctColorsInMatch
            )
            val rawModeClass = ModeClassifier.classify(
                bannerText = if (lockSnapNow.isModeFrozen) "" else lastBannerText,
                hud = fingerprint,
                previousLocked = st.modeClassification,
                manualOverrideMode = if (st.isAutoModePinned) cfg.mode else null,
                manualOverrideOfficialId = if (st.isAutoModePinned) cfg.params.selectedOfficialModeId else null,
                userFallbackMode = cfg.mode
            )
            val stabilityObservedMode = modeStabilityTracker.observe(
                classification = rawModeClass,
                currentActiveMode = effectiveMode,
                currentActiveOfficialId = st.effectiveParams.selectedOfficialModeId
            )
            val knownBoosterId = if (st.isAutoLoadoutPinned) cfg.params.activeBoosterId else st.effectiveParams.activeBoosterId
            val expectedCost = com.example.model.BoosterCatalog.effectiveChargeCost(
                com.example.model.BoosterCatalog.findById(knownBoosterId),
                st.effectiveParams
            )
            val boosterStatus = boosterTracker.observe(
                visual = visualHud,
                ocrCharge = bundle.boosterCharge,
                manualLocked = st.hudLocks.boosterLocked,
                manualReadyValue = st.effectiveParams.isBoosterReady,
                expectedTargetCost = expectedCost
            )
            val rawLoadoutDet = LoadoutDetector.detectFromText(
                rawLoadoutText = if (lockSnapNow.isLoadoutFrozen && !isLobbyLike) "" else lastLoadoutText,
                previous = st.loadoutDetection,
                boosterReady = boosterStatus.boosterReady,
                manualBoosterId = if (st.isAutoLoadoutPinned) cfg.params.activeBoosterId else null,
                manualPerk1Id = if (st.isAutoLoadoutPinned) cfg.params.selectedPerkIds?.first else null,
                manualPerk2Id = if (st.isAutoLoadoutPinned) cfg.params.selectedPerkIds?.second else null,
                boosterCharge = bundle.boosterCharge,
                visual = visualHud
            ).copy(
                perk1Available = stabilizedPerksPreview.perk1Available,
                perk2Available = stabilizedPerksPreview.perk2Available
            )
            val visualFusedLoadoutDet = if (st.isAutoLoadoutPinned) {
                rawLoadoutDet
            } else {
                VisualLoadoutMatcher.fuseDetectionWithVisual(
                    ocrDetection = rawLoadoutDet,
                    boosterSig = visualHud.boosterIconSig,
                    perk1Sig = visualHud.perk1IconSig,
                    perk2Sig = visualHud.perk2IconSig
                )
            }

            val isBoardVisibleNow = !isLobbyLike && lastUnknownRatio <= BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO
            val lockStep = matchLock.observe(
                isLobbyScreen = isLobbyLike,
                isBoardVisible = isBoardVisibleNow,
                rawModeClass = stabilityObservedMode,
                rawLoadout = visualFusedLoadoutDet,
                observedDistinctColors = lastObservedBoardColors,
                nowMs = nowMs
            )
            val modeClass = lockStep.effectiveModeClass
            val loadoutDet = lockStep.effectiveLoadout.copy(
                perk1Available = stabilizedPerksPreview.perk1Available,
                perk2Available = stabilizedPerksPreview.perk2Available
            )

            if (isLobbyLike && !isBoardVisibleNow) {
                autoLoop.onLobbyDetected(autoSwitchAllowed = !st.isAutoModePinned)
            }
            var switchedStrategy: StrategyProfile? = null
            if (!st.isAutoModePinned && modeClass.autoSwitched) {
                ocrBurstUntilMs = nowMs + 2_500L
                val targetEntry = modeClass.officialModeId?.let { OfficialModeCatalog.findById(it) }
                    ?: OfficialModeCatalog.defaultEntryFor(modeClass.mode)
                val shouldApplyMods = modeClass.status == ModeConfidenceStatus.CONFIDENT &&
                    !modeClass.isAmbiguousOverlap &&
                    modeClass.detectedModifierIds.isNotEmpty()
                val nextMods = if (shouldApplyMods) {
                    val raw = modeClass.detectedModifierIds.take(3).toSet()
                    targetEntry.overlappingModifierId?.let { raw - it } ?: raw
                } else {
                    targetEntry.overlappingModifierId?.let { st.effectiveParams.activeModifiers - it }
                        ?: st.effectiveParams.activeModifiers
                }
                val prelim = st.effectiveParams.copy(
                    selectedOfficialModeId = targetEntry.id,
                    activeModifiers = nextMods,
                    oxygenSeconds = if (modeClass.mode == GameMode.COSMIC_RUSH) st.effectiveParams.oxygenSeconds ?: 40 else null,
                    playerHp = if (targetEntry.isHpMode || modeClass.mode.isHpMode) st.effectiveParams.playerHp ?: 250 else null,
                    opponentHp = if (targetEntry.isHpMode || modeClass.mode.isHpMode) st.effectiveParams.opponentHp ?: 250 else null
                )
                val resolved = StrategyProfileResolver.resolve(modeClass.mode, prelim, targetEntry)
                switchedStrategy = resolved
                effectiveMode = modeClass.mode
                effectivePaletteSize = resolved.paletteSize
                palette = PieceColor.defaultForSize(effectivePaletteSize)
                strategy = resolved
                if (!resolved.hasMoveLimit) {
                    activeStrip = null
                    pipTracker.reset()
                }
                invalidatedDigest = true
                LiveCaptureSessionBus.updateConfig(preserveLiveParams = true) { c ->
                    c.copy(
                        mode = modeClass.mode,
                        paletteSize = resolved.paletteSize,
                        pipStrip = if (resolved.hasMoveLimit) c.pipStrip else null,
                        params = c.params.copy(
                            selectedOfficialModeId = targetEntry.id,
                            activeModifiers = nextMods
                        )
                    )
                }
            }
            if (!st.isAutoLoadoutPinned && loadoutDet.autoUpdated && LiveCaptureSessionBus.state.value.isServiceRunning) {
                LiveCaptureSessionBus.updateConfig(preserveLiveParams = true) { c ->
                    val existingPerks = c.params.selectedPerkIds
                    val nextPerk1 = loadoutDet.perk1.item?.id ?: existingPerks?.first
                    val nextPerk2 = loadoutDet.perk2.item?.id ?: existingPerks?.second
                    val nextPerks = if (nextPerk1 != null || nextPerk2 != null) nextPerk1 to nextPerk2 else existingPerks
                    val nextBoosterId = loadoutDet.booster.item?.id ?: c.params.activeBoosterId
                    c.copy(
                        params = c.params.copy(
                            activeBoosterId = nextBoosterId,
                            activeBoosterIsPowerUp = nextBoosterId != null && nextBoosterId in c.powerUpBoosterIds,
                            selectedPerkIds = nextPerks
                        )
                    )
                }
            }
            if (!LiveCaptureSessionBus.state.value.isServiceRunning) {
                return HudPassResult(
                    effectiveMode = effectiveMode,
                    effectivePaletteSize = effectivePaletteSize,
                    palette = palette,
                    strategy = strategy,
                    visualHud = visualHud,
                    isOpponentTurnNow = false,
                    guardedMovesForReadiness = null,
                    invalidatedBoardDigest = false
                )
            }
            autoLoop.onContextLocked(modeClass, autoSwitched = modeClass.autoSwitched)

            LiveCaptureSessionBus.updateState { cur ->
                if (!cur.isServiceRunning) return@updateState cur
                val p = cur.effectiveParams
                val curStrategy = switchedStrategy ?: StrategyProfileResolver.resolve(effectiveMode, p)
                val nextPerk1 = if (!cur.isAutoLoadoutPinned && loadoutDet.perk1.item != null) loadoutDet.perk1.item.id else p.selectedPerkIds?.first
                val nextPerk2 = if (!cur.isAutoLoadoutPinned && loadoutDet.perk2.item != null) loadoutDet.perk2.item.id else p.selectedPerkIds?.second
                val nextPerks = if (nextPerk1 != null || nextPerk2 != null) nextPerk1 to nextPerk2 else p.selectedPerkIds
                val nextMods = switchedStrategy?.let {
                    if (modeClass.status == ModeConfidenceStatus.CONFIDENT &&
                        !modeClass.isAmbiguousOverlap &&
                        modeClass.detectedModifierIds.isNotEmpty()
                    ) {
                        val raw = modeClass.detectedModifierIds.take(3).toSet()
                        it.officialMode.overlappingModifierId?.let { ov -> raw - ov } ?: raw
                    } else {
                        it.officialMode.overlappingModifierId?.let { ov -> p.activeModifiers - ov } ?: p.activeModifiers
                    }
                } ?: p.activeModifiers
                val timerVal = if (!cur.hudLocks.timerLocked && smoothed.timerSeconds != null) smoothed.timerSeconds else p.turnSecondsRemaining
                val nextOxygen = when {
                    curStrategy.effectiveModeId == "cosmic_rush" && !cur.hudLocks.timerLocked && smoothed.timerSeconds != null -> smoothed.timerSeconds
                    curStrategy.effectiveModeId == "cosmic_rush" -> p.oxygenSeconds ?: 40
                    switchedStrategy != null -> null
                    else -> p.oxygenSeconds
                }
                val nextReady = if (cur.hudLocks.boosterLocked) p.isBoosterReady else boosterStatus.boosterReady
                val resolvedBoosterId = if (!cur.isAutoLoadoutPinned && loadoutDet.booster.item != null) loadoutDet.booster.item.id else p.activeBoosterId
                val nextParams = p.copy(
                    currentScore = if (!cur.hudLocks.scoreLocked && smoothed.currentScore != null) smoothed.currentScore else p.currentScore,
                    targetScore = if (!cur.hudLocks.targetLocked && smoothed.targetScore != null) smoothed.targetScore else p.targetScore,
                    opponentScore = if (!cur.hudLocks.opponentScoreLocked && smoothed.opponentScore != null) smoothed.opponentScore else p.opponentScore,
                    playerHp = if (!cur.hudLocks.hpLocked && smoothed.playerHp != null) smoothed.playerHp else if (switchedStrategy != null && !curStrategy.isHpMode) null else p.playerHp,
                    opponentHp = if (!cur.hudLocks.hpLocked && smoothed.opponentHp != null) smoothed.opponentHp else if (switchedStrategy != null && !curStrategy.isHpMode) null else p.opponentHp,
                    turnSecondsRemaining = timerVal,
                    oxygenSeconds = nextOxygen,
                    currentRound = smoothed.currentRound ?: p.currentRound,
                    totalRounds = smoothed.totalRounds ?: p.totalRounds,
                    selectedOfficialModeId = if (!cur.isAutoModePinned && (modeClass.autoSwitched || lockStep.didApplyModeChange) && modeClass.status == ModeConfidenceStatus.CONFIDENT && modeClass.officialModeId != null) modeClass.officialModeId else p.selectedOfficialModeId,
                    activeModifiers = nextMods,
                    activeBoosterId = resolvedBoosterId,
                    activeBoosterIsPowerUp = resolvedBoosterId != null && resolvedBoosterId in cfg.powerUpBoosterIds,
                    selectedPerkIds = nextPerks,
                    isBoosterReady = nextReady,
                    boosterChargeCurrent = if (cur.hudLocks.boosterLocked) {
                        if (nextReady) (boosterStatus.chargeTarget ?: p.boosterChargeTarget) else (boosterStatus.chargeCurrent ?: p.boosterChargeCurrent)
                    } else {
                        boosterStatus.chargeCurrent ?: loadoutDet.boosterChargeCurrent
                    },
                    boosterChargeTarget = boosterStatus.chargeTarget ?: loadoutDet.boosterChargeTarget,
                    isBoosterChargeEstimated = boosterStatus.isEstimatedFromBar,
                    boosterTierHint = loadoutDet.boosterTierHint ?: p.boosterTierHint,
                    perk1Available = stabilizedPerksPreview.perk1Available,
                    perk2Available = stabilizedPerksPreview.perk2Available,
                    boosterActivationsThisTurn = autoLoop.current().boosterActivationsThisTurn,
                    boosterActivationsThisRound = autoLoop.current().boosterActivationsThisRound,
                    hotColor = if (curStrategy.effectiveModeId == "hot_color") {
                        if (cur.isAutoModePinned && p.hotColor != null) p.hotColor else (visualHud.detectedHotColorHint ?: p.hotColor)
                    } else p.hotColor,
                    inPartyGreenZone = visualHud.inGreenZoneHint ?: p.inPartyGreenZone,
                    movesRemaining = when {
                        cur.hudLocks.movesLocked -> p.movesRemaining
                        pipResult?.acceptedCount != null -> pipResult.acceptedCount
                        smoothed.movesRemaining != null -> smoothed.movesRemaining
                        else -> p.movesRemaining
                    },
                    movesSource = when {
                        cur.hudLocks.movesLocked -> MoveSource.MANUAL
                        pipResult?.acceptedCount != null -> MoveSource.PIPS
                        smoothed.movesRemaining != null -> MoveSource.OCR
                        else -> p.movesSource
                    }
                )
                cur.copy(
                    hudSnapshot = smoothed,
                    pipStrip = if (curStrategy.hasMoveLimit) cur.pipStrip else null,
                    pipCount = if (curStrategy.hasMoveLimit) (pipResult?.acceptedCount ?: cur.pipCount) else null,
                    pipTotal = if (curStrategy.hasMoveLimit) (pipResult?.acceptedTotal ?: cur.pipTotal) else null,
                    effectiveParams = nextParams,
                    modeClassification = modeClass,
                    loadoutDetection = loadoutDet,
                    matchLockPhase = lockStep.snapshot.phase,
                    matchLockToastText = lockStep.justLockedToast ?: cur.matchLockToastText,
                    matchLockToastUntilMs = if (lockStep.justLockedToast != null) lockStep.toastUntilMs else cur.matchLockToastUntilMs,
                    recommendations = if (modeClass.autoSwitched) emptyList() else cur.recommendations,
                    primaryRecommendation = if (modeClass.autoSwitched) null else cur.primaryRecommendation,
                    autoLoopState = autoLoop.current().state,
                    forceOcrTrigger = if (cur.forceOcrTrigger == st.forceOcrTrigger) 0L else cur.forceOcrTrigger
                )
            }
            hudMetricsUpdated = true
        } else {
            val visualBooster = if (visualHud.hasBottomTrayVisible) {
                val expectedCost = com.example.model.BoosterCatalog.effectiveChargeCost(
                    com.example.model.BoosterCatalog.findById(st.effectiveParams.activeBoosterId),
                    st.effectiveParams
                )
                boosterTracker.observe(
                    visual = visualHud,
                    ocrCharge = null,
                    manualLocked = st.hudLocks.boosterLocked,
                    manualReadyValue = st.effectiveParams.isBoosterReady,
                    expectedTargetCost = expectedCost
                )
            } else null

            val nextP1Avail = stabilizedPerksPreview.perk1Available
            val nextP2Avail = stabilizedPerksPreview.perk2Available
            val pipUpdated = pipResult?.stabilized == true && pipResult.acceptedCount != null && !st.hudLocks.movesLocked
            val chargeChanged = visualBooster != null && (
                visualBooster.chargeCurrent != st.effectiveParams.boosterChargeCurrent ||
                    visualBooster.chargeTarget != st.effectiveParams.boosterChargeTarget ||
                    visualBooster.isEstimatedFromBar != st.effectiveParams.isBoosterChargeEstimated
                )
            val boosterFlipped = visualBooster != null && !st.hudLocks.boosterLocked &&
                visualBooster.boosterReady != st.effectiveParams.isBoosterReady

            if (pipUpdated || boosterFlipped || chargeChanged || nextP1Avail != st.effectiveParams.perk1Available || nextP2Avail != st.effectiveParams.perk2Available) {
                LiveCaptureSessionBus.updateState { cur ->
                    if (!cur.isServiceRunning) return@updateState cur
                    val curStrategy = StrategyProfileResolver.resolve(effectiveMode, cur.effectiveParams)
                    val nextP = cur.effectiveParams.copy(
                        movesRemaining = if (pipUpdated) pipResult.acceptedCount else cur.effectiveParams.movesRemaining,
                        movesSource = if (pipUpdated) MoveSource.PIPS else cur.effectiveParams.movesSource,
                        isBoosterReady = if (boosterFlipped && !cur.hudLocks.boosterLocked) visualBooster!!.boosterReady else cur.effectiveParams.isBoosterReady,
                        boosterChargeCurrent = visualBooster?.chargeCurrent ?: cur.effectiveParams.boosterChargeCurrent,
                        boosterChargeTarget = visualBooster?.chargeTarget ?: cur.effectiveParams.boosterChargeTarget,
                        isBoosterChargeEstimated = visualBooster?.isEstimatedFromBar ?: cur.effectiveParams.isBoosterChargeEstimated,
                        perk1Available = nextP1Avail,
                        perk2Available = nextP2Avail,
                        boosterTierHint = if (cur.matchLockPhase == MatchLockPhase.HARD_LOCKED) cur.effectiveParams.boosterTierHint else (visualHud.boosterTierHint ?: cur.effectiveParams.boosterTierHint),
                        hotColor = if (curStrategy.effectiveModeId == "hot_color" && cur.matchLockPhase != MatchLockPhase.HARD_LOCKED) {
                            cur.effectiveParams.hotColor ?: visualHud.detectedHotColorHint
                        } else {
                            cur.effectiveParams.hotColor
                        },
                        inPartyGreenZone = visualHud.inGreenZoneHint ?: cur.effectiveParams.inPartyGreenZone
                    )
                    cur.copy(
                        pipCount = if (pipUpdated) pipResult.acceptedCount else cur.pipCount,
                        pipTotal = if (pipUpdated) pipResult.acceptedTotal else cur.pipTotal,
                        effectiveParams = nextP,
                        loadoutDetection = cur.loadoutDetection?.copy(
                            boosterReady = nextP.isBoosterReady,
                            boosterChargeCurrent = nextP.boosterChargeCurrent,
                            boosterChargeTarget = nextP.boosterChargeTarget,
                            perk1Available = nextP.perk1Available,
                            perk2Available = nextP.perk2Available,
                            boosterTierHint = nextP.boosterTierHint
                        )
                    )
                }
                hudMetricsUpdated = true
            }
        }

        val freshStateAfterHud = LiveCaptureSessionBus.state.value
        val curParams = freshStateAfterHud.effectiveParams
        val prevScore = st.effectiveParams.currentScore
        val curScore = curParams.currentScore
        val prevRound = st.effectiveParams.currentRound
        val curRound = curParams.currentRound
        val isScoreRallyCheckpoint = (strategy.effectiveModeId == "score_rally" || strategy.capsScoreAtCheckpoint) &&
            curParams.targetScore != null && curScore >= curParams.targetScore
        val hasExtraMoveSignal = (freshStateAfterHud.primaryRecommendation?.simulation?.extraMoveCount ?: 0) > 0 &&
            curScore > prevScore
        val prevValidMovesBeforeGuard = lastKnownValidMoves
        val guardedMovesForReadiness = evaluateZeroMovesGuard(
            moves = curParams.movesRemaining,
            movesLocked = freshStateAfterHud.hudLocks.movesLocked,
            movesSource = curParams.movesSource,
            unknownRatio = lastUnknownRatio,
            extraMoveSignal = hasExtraMoveSignal,
            checkpointRefillSignal = isScoreRallyCheckpoint,
            roundChangedSignal = curRound > prevRound,
            newMatchSignal = false,
            previousRound = prevRound,
            currentRound = curRound,
            currentScore = curScore
        )
        if (!freshStateAfterHud.hudLocks.movesLocked &&
            guardedMovesForReadiness != curParams.movesRemaining &&
            freshStateAfterHud.isServiceRunning
        ) {
            LiveCaptureSessionBus.updateState { cur ->
                if (!cur.isServiceRunning || cur.hudLocks.movesLocked) return@updateState cur
                cur.copy(
                    effectiveParams = cur.effectiveParams.copy(movesRemaining = guardedMovesForReadiness),
                    pipCount = if (cur.effectiveParams.movesSource == MoveSource.PIPS) guardedMovesForReadiness else cur.pipCount
                )
            }
        }

        if (hudMetricsUpdated && freshStateAfterHud.isServiceRunning) {
            val hudLoop = autoLoop.onHudUpdated(
                movesRemaining = guardedMovesForReadiness,
                currentScore = curParams.currentScore,
                boosterReady = freshStateAfterHud.loadoutDetection?.boosterReady ?: curParams.isBoosterReady,
                unknownRatio = lastUnknownRatio,
                nowMs = nowMs,
                currentRound = curParams.currentRound
            )
            if (hudLoop.isNewMatchDetected) {
                onNewMatchDetected()
            }
            LiveCaptureSessionBus.updateState { cur ->
                if (!cur.isServiceRunning) return@updateState cur
                cur.copy(
                    effectiveParams = cur.effectiveParams.copy(
                        boosterActivationsThisTurn = hudLoop.boosterActivationsThisTurn,
                        boosterActivationsThisRound = hudLoop.boosterActivationsThisRound
                    ),
                    matchLockPhase = matchLock.current().phase
                )
            }
        }

        val curOppScore = curParams.opponentScore
        val prevOppScore = lastObservedOppScore
        val prevPlayerBaseline = lastObservedPlayerScoreForOppCue ?: prevScore
        val oppScoreDelta = if (curOppScore != null && prevOppScore != null) curOppScore - prevOppScore else 0
        val playerScoredVsBaseline = curScore > prevScore || curScore > prevPlayerBaseline
        val playerMovedOrScored = playerScoredVsBaseline ||
            (prevValidMovesBeforeGuard != null && guardedMovesForReadiness != null && guardedMovesForReadiness < prevValidMovesBeforeGuard)
        if (playerMovedOrScored) {
            visualOppTurnStreak = 0
            visualOppTurnStartedMs = 0L
            oppScoreClimbCueUntilMs = 0L
        } else {
            val oppScoreClimbedWhilePlayerFrozen = strategy.isPvpOpponentActive &&
                !isVeryDark &&
                oppScoreDelta in 1..50_000 &&
                (lastObservedMovesForOppCue == null || guardedMovesForReadiness == null || guardedMovesForReadiness >= lastObservedMovesForOppCue!!)
            if (oppScoreClimbedWhilePlayerFrozen) {
                oppScoreClimbCueUntilMs = nowMs + 3_200L
            }
        }
        if (curOppScore != null) {
            lastObservedOppScore = curOppScore
        }
        lastObservedPlayerScoreForOppCue = curScore
        lastObservedMovesForOppCue = guardedMovesForReadiness

        val isOpponentTurnNow = updateOpponentTurnState(
            isVeryDark = isVeryDark,
            isOpponentTurnVisual = visualHud.isOpponentTurnVisual,
            isPvpOpponentActive = strategy.isPvpOpponentActive,
            nowMs = nowMs
        )

        return HudPassResult(
            effectiveMode = effectiveMode,
            effectivePaletteSize = effectivePaletteSize,
            palette = palette,
            strategy = strategy,
            visualHud = visualHud,
            isOpponentTurnNow = isOpponentTurnNow,
            guardedMovesForReadiness = guardedMovesForReadiness,
            invalidatedBoardDigest = invalidatedDigest
        )
    }

    internal fun updateOpponentTurnState(
        isVeryDark: Boolean,
        isOpponentTurnVisual: Boolean,
        isPvpOpponentActive: Boolean,
        nowMs: Long
    ): Boolean {
        val isOpponentBanner = !isVeryDark && lastOpponentBannerSeenMs > 0L && (nowMs - lastOpponentBannerSeenMs) < 2_600L
        val isOppScoreClimbCue = !isVeryDark && oppScoreClimbCueUntilMs > nowMs
        if (isVeryDark) {
            // Do not advance opponent-turn streak using stale cached visualHud during dark frames
            visualOppTurnStreak = 0
            visualOppTurnStartedMs = 0L
            oppScoreClimbCueUntilMs = 0L
        } else if (isOpponentTurnVisual) {
            visualOppTurnStreak++
            if (visualOppTurnStartedMs == 0L) visualOppTurnStartedMs = nowMs
        } else {
            visualOppTurnStreak = 0
            visualOppTurnStartedMs = 0L
        }
        val visualOppConfirmed = !isVeryDark && visualOppTurnStreak >= 2 &&
            (visualOppTurnStartedMs == 0L || (nowMs - visualOppTurnStartedMs) < OPPONENT_VISUAL_TIMEOUT_MS)
        return isPvpOpponentActive && (isOpponentBanner || visualOppConfirmed || isOppScoreClimbCue)
    }

    internal fun evaluateZeroMovesGuard(
        moves: Int?,
        movesLocked: Boolean,
        movesSource: MoveSource,
        unknownRatio: Float,
        extraMoveSignal: Boolean = false,
        checkpointRefillSignal: Boolean = false,
        roundChangedSignal: Boolean = false,
        newMatchSignal: Boolean = false,
        previousRound: Int? = null,
        currentRound: Int? = null,
        currentScore: Int? = null
    ): Int? {
        if (moves == null) {
            consecutiveZeroMovesCount = 0
            pendingUpwardMoves = null
            pendingUpwardStreak = 0
            return null
        }
        if (movesLocked || movesSource == MoveSource.MANUAL) {
            consecutiveZeroMovesCount = 0
            pendingUpwardMoves = null
            pendingUpwardStreak = 0
            if (moves >= 1) lastKnownValidMoves = moves
            if (currentRound != null) lastSeenRound = currentRound
            if (currentScore != null) lastSeenScore = currentScore
            return moves
        }
        if (moves <= 0) {
            pendingUpwardMoves = null
            pendingUpwardStreak = 0
            if (unknownRatio > 0.42f || (lastKnownValidMoves ?: 0) < 2) {
                consecutiveZeroMovesCount = 0
                return 0
            }
            consecutiveZeroMovesCount++
            return if (consecutiveZeroMovesCount >= ZERO_MOVE_CONFIRM_FRAMES) {
                0
            } else {
                lastKnownValidMoves
            }
        }

        consecutiveZeroMovesCount = 0
        val prev = lastKnownValidMoves
        val prevSeenRound = lastSeenRound
        val prevSeenScore = lastSeenScore
        val isRoundAdvance = roundChangedSignal ||
            (previousRound != null && currentRound != null && currentRound > previousRound) ||
            (prevSeenRound != null && currentRound != null && currentRound > prevSeenRound)
        val isScoreIncrease = currentScore != null && prevSeenScore != null && currentScore > prevSeenScore

        if (prev == null || moves <= prev || newMatchSignal || isRoundAdvance) {
            pendingUpwardMoves = null
            pendingUpwardStreak = 0
            lastKnownValidMoves = moves
            if (currentRound != null) lastSeenRound = currentRound
            if (currentScore != null) lastSeenScore = currentScore
            return moves
        }

        val delta = moves - prev
        val hasValidRefillSignal = (checkpointRefillSignal && delta in 1..6) ||
            (delta == 1 && (extraMoveSignal || isScoreIncrease))
        if (hasValidRefillSignal) {
            pendingUpwardMoves = null
            pendingUpwardStreak = 0
            lastKnownValidMoves = moves
            if (currentRound != null) lastSeenRound = currentRound
            if (currentScore != null) lastSeenScore = currentScore
            return moves
        }

        // Reject suspicious upward jumps (e.g. 2 -> 4) unless confirmed across consecutive frames
        if (pendingUpwardMoves == moves) {
            pendingUpwardStreak++
        } else {
            pendingUpwardMoves = moves
            pendingUpwardStreak = 1
        }
        val requiredFrames = if (delta >= 2) UPWARD_JUMP_CONFIRM_FRAMES else 2
        return if (pendingUpwardStreak >= requiredFrames) {
            pendingUpwardMoves = null
            pendingUpwardStreak = 0
            lastKnownValidMoves = moves
            if (currentRound != null) lastSeenRound = currentRound
            if (currentScore != null) lastSeenScore = currentScore
            moves
        } else {
            if (currentRound != null) lastSeenRound = currentRound
            if (currentScore != null) lastSeenScore = currentScore
            prev
        }
    }

    companion object {
        private const val ZERO_MOVE_CONFIRM_FRAMES = 3
        private const val UPWARD_JUMP_CONFIRM_FRAMES = 3
        private const val OPPONENT_VISUAL_TIMEOUT_MS = 40_000L
        private val GAME_BANNER_KEYWORDS = listOf(
            "match", "solo", "pvp", "rally", "heist", "rumble", "clash",
            "rush", "party", "studio", "lava", "knockout", "feud", "hatch", "arcade"
        )
    }
}
