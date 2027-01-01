package com.example.capture

import android.graphics.Bitmap
import android.util.Log
import com.example.engine.BoosterTargetHysteresis
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.engine.RefillSessionTracker
import com.example.engine.StrategyProfileResolver
import com.example.model.AutoLoopState
import com.example.model.BoardStabilityThresholds
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.CellContent
import com.example.model.EngineSpeedPreset
import com.example.model.GameMode
import com.example.model.HapticCue
import com.example.model.KillSwitchConfig
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.ThermalLevel
import com.example.vision.AutoBoardCalibrator
import com.example.vision.BoardSampler
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import com.example.vision.RoiTracker
import com.example.vision.RoiTrackingStatus

/**
 * Pure hard-gate preventing recommendation evaluation or publishing whenever the
 * screen is hidden/non-game, opponent turn is active, moves == 0, or paused.
 */
internal fun isHardBlockedForEvaluation(
    isNonGameHidden: Boolean,
    isOpponentTurn: Boolean,
    movesRemaining: Int?,
    isPaused: Boolean,
    isFrozenForCorrection: Boolean
): Boolean {
    if (isNonGameHidden) return true
    if (isOpponentTurn) return true
    if (movesRemaining == 0) return true
    if (isPaused && !isFrozenForCorrection) return true
    return false
}

internal fun canTriggerForceRecalcOnNullFrame(state: LiveCaptureState): Boolean {
    val board = state.lastCapturedBoard ?: return false
    if (state.status == CaptureStatus.OPPONENT_TURN || state.status == CaptureStatus.BLOCKED_SECURE) {
        return false
    }
    if (board.unknownRatio() > BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO) return false
    if (state.isServiceRunning && !state.autoLoopState.isOverlayAllowed) return false
    return !isHardBlockedForEvaluation(
        isNonGameHidden = state.isNonGameHidden,
        isOpponentTurn = state.status == CaptureStatus.OPPONENT_TURN,
        movesRemaining = state.effectiveParams.movesRemaining,
        isPaused = state.isPaused,
        isFrozenForCorrection = state.isBoardFrozenForCorrection
    )
}

internal fun isForceInstantEvalAllowed(
    hardBlocked: Boolean,
    forceRecalcTrigger: Long,
    isVeryDark: Boolean,
    unknownRatio: Float,
    decision: FrameStabilityDecision
): Boolean = !hardBlocked &&
    forceRecalcTrigger != 0L &&
    !isVeryDark &&
    decision.isStable &&
    unknownRatio <= BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO &&
    !decision.isLikelySwap &&
    !decision.profileFlipped

internal fun shouldApplyShimmerGrace(
    decision: FrameStabilityDecision,
    boardUnstableGraceStreak: Int,
    isNonGameHidden: Boolean,
    isOpponentTurn: Boolean,
    isPaused: Boolean,
    unknownRatio: Float,
    hasRecommendations: Boolean
): Boolean {
    if (decision.isStable || decision.isLikelySwap || decision.profileFlipped) return false
    if (decision.structuralDiff > BoardStabilityThresholds.SHIMMER_DIFF_TOLERANCE) return false
    if (decision.unknownJump >= BoardStabilityThresholds.MAX_SHIMMER_UNKNOWN_JUMP) return false
    return boardUnstableGraceStreak < 2 &&
        !isNonGameHidden &&
        !isOpponentTurn &&
        !isPaused &&
        unknownRatio <= BoardStabilityThresholds.MAX_SHIMMER_UNKNOWN_RATIO &&
        hasRecommendations
}

/**
 * Processes captured RGBA frames: Auto-ROI tracking, BoardSampler, stability &
 * non-game visibility detection, hard opponent-turn gate, and Engine v2 execution.
 */
internal class LiveCaptureFrameProcessor(
    private val store: CalibrationStore,
    private val autoLoop: AutoLoopController,
    private val isStopHandled: () -> Boolean
) {
    private val stabilityTracker = BoardStabilityTracker()
    private val recStabilizer = OverlayRecommendationStabilizer()
    private val roiTracker = RoiTracker()
    val onlineCalibrator = OnlineCalibrator()
    val refillTracker = RefillSessionTracker()

    private var lastCalibrateTimeMs: Long = 0L
    private var lastCalibrationVersion: Long = 0L
    private var lastObservedAutoTrack: Boolean = true
    private var lastObservedManualRoi: NormalizedRoi? = null
    private var lastFrameDigest: Long = 0L
    private var lastUnknownRatio: Float = 1f
    private var lastDecisionWasLobby: Boolean = false
    private var boardUnstableGraceStreak: Int = 0
    private var reusablePixels: IntArray? = null
    private var lastEvaluatedBoardSig: Long? = null
    private var lastStaticHeartbeatMs: Long = 0L

    fun initFromSnapshot(snap: CalibrationSnapshot, initialRoi: NormalizedRoi) {
        roiTracker.reset(initialRoi)
        if (!snap.autoTrackRoiEnabled) {
            roiTracker.syncManualRoi(initialRoi, snap.boardRows, snap.boardCols)
        }
        lastObservedAutoTrack = snap.autoTrackRoiEnabled
        lastObservedManualRoi = if (!snap.autoTrackRoiEnabled) initialRoi else null
        onlineCalibrator.loadFrom(snap.normalPrototypes, snap.assistPrototypes)
    }

    fun resetForResize(resRoi: NormalizedRoi) {
        reusablePixels = null
        lastFrameDigest = 0L
        lastCalibrateTimeMs = 0L
        lastStaticHeartbeatMs = 0L
        lastUnknownRatio = 1f
        lastDecisionWasLobby = false
        boardUnstableGraceStreak = 0
        lastEvaluatedBoardSig = null
        stabilityTracker.reset()
        recStabilizer.reset()
        refillTracker.reset()
        roiTracker.reset(resRoi)
    }

    fun resetAfterResume() {
        lastFrameDigest = 0L
        lastCalibrateTimeMs = 0L
        lastStaticHeartbeatMs = 0L
        lastUnknownRatio = 1f
        boardUnstableGraceStreak = 0
        lastEvaluatedBoardSig = null
        stabilityTracker.reset()
        recStabilizer.reset()
    }

    fun invalidateDigest() {
        lastFrameDigest = 0L
    }

    fun clearSessionState() {
        reusablePixels = null
        lastFrameDigest = 0L
        lastCalibrateTimeMs = 0L
        lastStaticHeartbeatMs = 0L
        lastUnknownRatio = 1f
        lastDecisionWasLobby = false
        boardUnstableGraceStreak = 0
        lastEvaluatedBoardSig = null
        stabilityTracker.reset()
        recStabilizer.reset()
        refillTracker.reset()
    }

    suspend fun processFrame(
        frame: Bitmap,
        cfg: LiveCaptureConfig,
        st: LiveCaptureState,
        screenW: Int,
        screenH: Int,
        hudCoordinator: LiveCaptureHudCoordinator,
        onHapticCue: (HapticCue) -> Unit
    ) {
        val w = frame.width
        val h = frame.height
        if (w < 120 || h < 120) return

        val required = w * h
        val pixels = reusablePixels?.takeIf { it.size == required }
            ?: IntArray(required).also { reusablePixels = it }
        frame.getPixels(pixels, 0, w, 0, 0, w, h)

        val nowMs = System.currentTimeMillis()
        val mask = st.controlWindowRect
        val isVeryDark = computeAvgLuma(pixels, w, h) < 0.03f
        val digest = computeFullFrameDigest(pixels, w, h, cfg, mask, st)

        var activeRoi = cfg.roi.clamped()
        var activeRows = cfg.rows
        var activeCols = cfg.cols
        val forceRecal = st.recalibrateTrigger != 0L

        if (cfg.calibrationVersion != lastCalibrationVersion) {
            lastCalibrationVersion = cfg.calibrationVersion
            val snap = store.load()
            onlineCalibrator.loadFrom(snap.normalPrototypes, snap.assistPrototypes)
            lastFrameDigest = 0L
        }

        if (cfg.autoTrackRoiEnabled != lastObservedAutoTrack ||
            (!cfg.autoTrackRoiEnabled && cfg.roi != lastObservedManualRoi)
        ) {
            lastObservedAutoTrack = cfg.autoTrackRoiEnabled
            lastObservedManualRoi = if (!cfg.autoTrackRoiEnabled) cfg.roi else null
            store.update { snap ->
                snap.copy(
                    autoTrackRoiEnabled = cfg.autoTrackRoiEnabled,
                    roiPortrait = if (!cfg.autoTrackRoiEnabled) cfg.roi else snap.roiPortrait,
                    pipStrip = if (!cfg.autoTrackRoiEnabled) cfg.pipStrip else snap.pipStrip
                )
            }
        }

        val manualTriggersChanged = hudCoordinator.syncManualTriggers(st, nowMs)
        if (manualTriggersChanged) {
            lastFrameDigest = 0L
        }

        val hasStableEval = st.recommendations.isNotEmpty() ||
            st.lastEvaluation is EvaluationResult.DeadBoard ||
            st.lastEvaluation is EvaluationResult.OutOfMoves
        val prePassStaticBlocked = isHardBlockedForEvaluation(
            isNonGameHidden = st.isNonGameHidden,
            isOpponentTurn = st.status == CaptureStatus.OPPONENT_TURN,
            movesRemaining = st.effectiveParams.movesRemaining,
            isPaused = st.isPaused,
            isFrozenForCorrection = st.isBoardFrozenForCorrection
        )
        val canPrePassSkipStatic = !forceRecal &&
            st.forceRecalcTrigger == 0L &&
            !manualTriggersChanged &&
            lastFrameDigest != 0L &&
            digest == lastFrameDigest &&
            !prePassStaticBlocked &&
            !isVeryDark &&
            !lastDecisionWasLobby &&
            st.roiTrackingStatus == RoiTrackingStatus.LOCKED &&
            lastUnknownRatio <= BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO &&
            hasStableEval &&
            (nowMs - lastStaticHeartbeatMs) < STATIC_FRAME_HEARTBEAT_MS
        if (canPrePassSkipStatic) {
            return
        }
        lastStaticHeartbeatMs = nowMs

        if (forceRecal) {
            roiTracker.reset(activeRoi)
            stabilityTracker.reset()
            recStabilizer.reset()
            refillTracker.reset()
            hudCoordinator.resetForRecalibrate(nowMs)
            boardUnstableGraceStreak = 0
            lastDecisionWasLobby = false
        }

        val calIntervalMs = when (st.thermalLevel) {
            ThermalLevel.NORMAL -> if (st.roiTrackingStatus == RoiTrackingStatus.LOCKED) 950L else 350L
            ThermalLevel.LIGHT -> if (st.roiTrackingStatus == RoiTrackingStatus.LOCKED) 1300L else 480L
            ThermalLevel.MODERATE -> if (st.roiTrackingStatus == RoiTrackingStatus.LOCKED) 1750L else 620L
            ThermalLevel.SEVERE -> if (st.roiTrackingStatus == RoiTrackingStatus.LOCKED) 2400L else 850L
        }
        val shouldRunAutoDetect = cfg.autoTrackRoiEnabled && (
            forceRecal ||
                st.roiTrackingStatus != RoiTrackingStatus.LOCKED ||
                (!st.isScorePanelExpanded && (lastUnknownRatio > 0.42f || (nowMs - lastCalibrateTimeMs) >= calIntervalMs))
            )

        val isSuperSizedMode = ModifierId.SUPER_SIZED in cfg.params.activeModifiers ||
            cfg.params.selectedOfficialModeId == "super_sized"
        val expectedGridDim = if (isSuperSizedMode) cfg.superSizedGridSize.coerceIn(8, 9) else 7
        val palette = PieceColor.defaultForSize(cfg.paletteSize)

        if (!cfg.autoTrackRoiEnabled) {
            activeRows = expectedGridDim
            activeCols = expectedGridDim
            roiTracker.syncManualRoi(activeRoi, activeRows, activeCols)
            if (st.roiTrackingStatus != RoiTrackingStatus.MANUAL) {
                LiveCaptureSessionBus.updateState {
                    it.copy(
                        roiTrackingStatus = RoiTrackingStatus.MANUAL,
                        roiReason = "Pelacakan otomatis dijeda (Manual)"
                    )
                }
            }
        } else if (shouldRunAutoDetect && !isVeryDark) {
            lastCalibrateTimeMs = nowMs
            val cal = AutoBoardCalibrator.calibrate(
                argbPixels = pixels,
                imageWidth = w,
                imageHeight = h,
                allowGridEstimation = false,
                activePalette = palette,
                excludeTopFrac = 0.08f,
                excludeRect = mask,
                expectedGridDim = expectedGridDim
            )
            val holdLimit = if (lastDecisionWasLobby) 3 else 8
            val decision = roiTracker.observe(
                result = cal,
                autoEnabled = true,
                nowMs = nowMs,
                holdMissLimit = holdLimit,
                expectedRows = expectedGridDim,
                expectedCols = expectedGridDim
            )
            activeRoi = decision.roi
            activeRows = expectedGridDim
            activeCols = expectedGridDim

            if (decision.roiShiftedSignificantly) {
                hudCoordinator.onRoiShifted()
                stabilityTracker.reset()
                recStabilizer.reset()
            }

            val roiChanged = decision.roi.maxEdgeDelta(cfg.roi) > 0.002f ||
                activeRows != cfg.rows || activeCols != cfg.cols ||
                decision.roiShiftedSignificantly
            if (roiChanged) {
                LiveCaptureSessionBus.updateConfig(preserveLiveParams = true) {
                    it.copy(
                        roi = activeRoi,
                        rows = activeRows,
                        cols = activeCols,
                        pipStrip = if (decision.roiShiftedSignificantly) null else it.pipStrip
                    )
                }
            }
            if (decision.shouldPersist) {
                val resKey = CalibrationSnapshot.resolutionKey(screenW, screenH)
                store.update { snap ->
                    val nextProfiles = snap.roiProfiles.toMutableMap().apply { put(resKey, activeRoi) }
                    snap.copy(
                        roiPortrait = activeRoi,
                        boardRows = activeRows,
                        boardCols = activeCols,
                        roiProfiles = nextProfiles,
                        autoTrackRoiEnabled = true
                    )
                }
            }
            LiveCaptureSessionBus.updateState { cur ->
                cur.copy(
                    roi = activeRoi,
                    roiTrackingStatus = decision.status,
                    roiConfidence = decision.confidence,
                    roiReason = decision.reason,
                    pipStrip = if (decision.roiShiftedSignificantly) null else cur.pipStrip,
                    recalibrateTrigger = if (forceRecal && cur.recalibrateTrigger == st.recalibrateTrigger) 0L else cur.recalibrateTrigger,
                    recommendations = if (decision.shouldClearRecommendations) emptyList() else cur.recommendations,
                    primaryRecommendation = if (decision.shouldClearRecommendations) null else cur.primaryRecommendation,
                    selectedRecommendationRank = if (decision.shouldClearRecommendations) 1 else cur.selectedRecommendationRank,
                    status = if (decision.shouldClearRecommendations) CaptureStatus.STABILIZING else cur.status,
                    statusLine = if (decision.shouldClearRecommendations) decision.reason else cur.statusLine
                )
            }
            if (decision.shouldClearRecommendations) {
                stabilityTracker.reset()
                recStabilizer.reset()
                boardUnstableGraceStreak = 0
                lastCalibrateTimeMs = 0L
                lastFrameDigest = 0L
                lastEvaluatedBoardSig = null
                return
            }
        } else if (forceRecal && !isVeryDark) {
            LiveCaptureSessionBus.updateState { cur ->
                if (cur.recalibrateTrigger == st.recalibrateTrigger) cur.copy(recalibrateTrigger = 0L) else cur
            }
        }

        val hudPass = hudCoordinator.runHudPass(
            frame = frame,
            pixels = pixels,
            w = w,
            h = h,
            cfg = cfg,
            st = st,
            activeRoi = activeRoi,
            activeRows = activeRows,
            activeCols = activeCols,
            isVeryDark = isVeryDark,
            lastUnknownRatio = lastUnknownRatio,
            lastDecisionWasLobby = lastDecisionWasLobby,
            nowMs = nowMs
        )
        if (hudPass.invalidatedBoardDigest) {
            lastFrameDigest = 0L
        }

        // Skip re-sampling unchanged frames if we already have stable recommendations and are not hard-blocked
        val hardBlockedPreSample = isHardBlockedForEvaluation(
            isNonGameHidden = st.isNonGameHidden,
            isOpponentTurn = hudPass.isOpponentTurnNow,
            movesRemaining = hudPass.guardedMovesForReadiness,
            isPaused = st.isPaused,
            isFrozenForCorrection = st.isBoardFrozenForCorrection
        )
        val hasCachedOutcome = st.recommendations.isNotEmpty() ||
            st.lastEvaluation is EvaluationResult.DeadBoard ||
            st.lastEvaluation is EvaluationResult.OutOfMoves
        if (!hardBlockedPreSample &&
            lastFrameDigest != 0L &&
            digest == lastFrameDigest &&
            st.forceRecalcTrigger == 0L &&
            !forceRecal &&
            hasCachedOutcome
        ) {
            return
        }
        lastFrameDigest = digest

        val boardExcludes = buildList {
            mask?.takeIf { it.isValidExclude() }?.let(::add)
            for (er in st.markerExcludeRects) {
                if (er.isValidExclude()) add(er)
            }
        }
        val analysis = BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = activeRoi,
            rows = activeRows,
            cols = activeCols,
            activePalette = hudPass.palette,
            normalPrototypes = onlineCalibrator.normalPrototypes(),
            assistPrototypes = onlineCalibrator.assistPrototypes(),
            assistOption = cfg.assistOption,
            currentProfile = st.activeProfile,
            enableSpecialDetector = cfg.killSwitch.enableSpecialDetector,
            detectMushrooms = hudPass.strategy.mushroomsEnabled || cfg.params.isMushrooms(),
            excludeRects = boardExcludes,
            enableFrozenFeudDetection = hudPass.strategy.frozenFeudEnabled
        )
        lastUnknownRatio = analysis.board.unknownRatio()
        hudCoordinator.lastObservedBoardColors = analysis.observedDistinctColors.takeIf { it in 5..7 }
        hudCoordinator.lastObservedMushrooms = analysis.detectedMushroomsCount > 0

        val decision = stabilityTracker.observeFrame(
            board = analysis.board,
            isVeryDarkFrame = isVeryDark,
            detectedProfile = analysis.detectedProfile,
            profileMargin = analysis.profileMargin
        )
        if (!decision.isLobbyOrMenu && lastDecisionWasLobby) {
            hudCoordinator.onTransitionedOutOfLobby(nowMs)
        }
        lastDecisionWasLobby = decision.isLobbyOrMenu

        if (decision.shouldAutoUnlockManualLocks) {
            LiveCaptureSessionBus.releaseAllLocks()
            hudCoordinator.onLobbyUnlockedReset()
            refillTracker.reset()
        }

        if (decision.isBlockedOrBlack) {
            val darkSnap = autoLoop.onBlockedOrDarkFrame()
            boardUnstableGraceStreak = 0
            lastCalibrateTimeMs = 0L
            lastEvaluatedBoardSig = null
            recStabilizer.reset()
            LiveCaptureSessionBus.updateState {
                it.copy(
                    status = CaptureStatus.BLOCKED_SECURE,
                    autoLoopState = darkSnap.state,
                    statusLine = darkSnap.statusMessage,
                    lastErrorReason = "Layar hitam / dilindungi (FLAG_SECURE)",
                    recommendations = emptyList(),
                    primaryRecommendation = null,
                    selectedRecommendationRank = 1,
                    forceRecalcTrigger = 0L
                )
            }
            return
        }

        val isGameLike = !decision.isLobbyOrMenu ||
            lastUnknownRatio < BoardStabilityThresholds.LOBBY_UNKNOWN_RATIO ||
            hudCoordinator.bannerMatchesGame(lastUnknownRatio)
        val visSnap = autoLoop.onFrameGameVisibility(isGameLike, cfg.killSwitch.enableAutoHideNonGame)

        val curParams = LiveCaptureSessionBus.state.value.effectiveParams
        val boardStructuralSig = analysis.board.structuralSignature()
        if (hudPass.isOpponentTurnNow) {
            boardUnstableGraceStreak = 0
        } else if (!decision.isStable) {
            boardUnstableGraceStreak++
        } else {
            boardUnstableGraceStreak = 0
        }
        val shimmerGrace = shouldApplyShimmerGrace(
            decision = decision,
            boardUnstableGraceStreak = boardUnstableGraceStreak,
            isNonGameHidden = visSnap.isNonGameHidden,
            isOpponentTurn = hudPass.isOpponentTurnNow,
            isPaused = st.isPaused,
            unknownRatio = lastUnknownRatio,
            hasRecommendations = st.recommendations.isNotEmpty()
        )
        if (shimmerGrace) {
            lastFrameDigest = 0L
            return
        }

        val readySnap = autoLoop.onFrameEvaluatedReadiness(
            boardSignature = boardStructuralSig,
            unknownRatio = lastUnknownRatio,
            isBoardStable = decision.isStable,
            isOpponentTurn = hudPass.isOpponentTurnNow,
            isPaused = st.isPaused,
            movesRemaining = hudPass.guardedMovesForReadiness,
            currentScore = curParams.currentScore,
            boosterReady = st.loadoutDetection?.boosterReady ?: curParams.isBoosterReady,
            nowMs = nowMs,
            stabilizingReason = decision.reason
        )
        if (readySnap.isNewMatchDetected) {
            hudCoordinator.onNewMatchDetected()
            refillTracker.reset()
        }
        readySnap.pendingHapticCue?.let { cue ->
            if (cfg.killSwitch.enableHapticTurnAlert) onHapticCue(cue)
            autoLoop.consumeHapticCue()
        }

        // HARD GATE (P0.3): Never bypass opponent turn, non-game hide, or L=0 even on forceRecalcTrigger
        val hardBlocked = isHardBlockedForEvaluation(
            isNonGameHidden = visSnap.isNonGameHidden,
            isOpponentTurn = hudPass.isOpponentTurnNow,
            movesRemaining = hudPass.guardedMovesForReadiness,
            isPaused = st.isPaused,
            isFrozenForCorrection = st.isBoardFrozenForCorrection
        )
        val forceInstantEval = isForceInstantEvalAllowed(
            hardBlocked = hardBlocked,
            forceRecalcTrigger = st.forceRecalcTrigger,
            isVeryDark = isVeryDark,
            unknownRatio = lastUnknownRatio,
            decision = decision
        )

        if (hardBlocked || visSnap.isNonGameHidden || readySnap.clearRecommendations || (!decision.isStable && !forceInstantEval)) {
            if (!readySnap.clearRecommendations && !hardBlocked) {
                lastFrameDigest = 0L
            }
            val shouldClear = hardBlocked || readySnap.clearRecommendations
            if (shouldClear) {
                lastEvaluatedBoardSig = null
            }
            LiveCaptureSessionBus.updateState {
                it.copy(
                    status = when {
                        hudPass.strategy.isPvpOpponentActive && hudPass.isOpponentTurnNow -> CaptureStatus.OPPONENT_TURN
                        st.isPaused -> CaptureStatus.PAUSED
                        else -> CaptureStatus.STABILIZING
                    },
                    autoLoopState = readySnap.state,
                    isNonGameHidden = visSnap.isNonGameHidden,
                    activeProfile = decision.profileToUse,
                    matchLockPhase = hudCoordinator.currentLockPhase(),
                    lastCapturedBoard = analysis.board,
                    lastAnalysisDetails = analysis.cellDetails,
                    recommendations = if (shouldClear) emptyList() else it.recommendations,
                    primaryRecommendation = if (shouldClear) null else it.primaryRecommendation,
                    selectedRecommendationRank = if (shouldClear) 1 else it.selectedRecommendationRank,
                    forceRecalcTrigger = if (hardBlocked && it.forceRecalcTrigger == st.forceRecalcTrigger) 0L else it.forceRecalcTrigger,
                    statusLine = readySnap.statusMessage
                )
            }
            if (!forceInstantEval) return
        }

        val freshState = LiveCaptureSessionBus.state.value
        if (decision.isStable && !isVeryDark && lastUnknownRatio <= 0.15f && !hardBlocked) {
            val highConfObs = analysis.cellDetails.mapNotNull { detail ->
                val color = (detail.content as? CellContent.ColorPiece)?.takeIf { !it.uncertainKind && it.blocker.isNone }?.color
                if (color != null) Triple(color, detail.sampledHsv, detail.confidence to detail.secondMargin) else null
            }
            if (highConfObs.size >= 12) {
                onlineCalibrator.learnFromStableFrame(
                    profile = decision.profileToUse,
                    observations = highConfObs,
                    boardUnknownRatio = lastUnknownRatio
                )
            }
            refillTracker.observeStableBoard(
                board = analysis.board,
                sessionKey = "${hudPass.effectiveMode.name}:${decision.profileToUse.name}"
            )
        }
        val effectiveKillSwitch = resolveEffectiveKillSwitch(cfg, freshState)
        val eval = RecommendationEngineV2.evaluate(
            board = analysis.board,
            mode = hudPass.effectiveMode,
            params = freshState.effectiveParams,
            killSwitch = effectiveKillSwitch,
            thermalLevel = freshState.thermalLevel,
            refillDistribution = refillTracker.current(),
            boosterHysteresis = freshState.boosterTargetHysteresis
        )

        LiveCaptureSessionBus.updateState {
            it.copy(
                activeProfile = decision.profileToUse,
                lastCapturedBoard = analysis.board,
                lastAnalysisDetails = analysis.cellDetails,
                effectiveParams = it.effectiveParams.copy(
                    boosterActivationsThisTurn = readySnap.boosterActivationsThisTurn
                ),
                isNonGameHidden = visSnap.isNonGameHidden,
                forceRecalcTrigger = if (it.forceRecalcTrigger == st.forceRecalcTrigger) 0L else it.forceRecalcTrigger
            )
        }
        applyEvaluation(boardStructuralSig, eval)
    }

    fun processNullFrameForceRecalc(cfg: LiveCaptureConfig, st: LiveCaptureState) {
        val board = st.lastCapturedBoard ?: return
        if (!canTriggerForceRecalcOnNullFrame(st)) {
            LiveCaptureSessionBus.updateState { cur ->
                val clear = cur.status == CaptureStatus.OPPONENT_TURN ||
                    cur.isNonGameHidden ||
                    cur.effectiveParams.movesRemaining == 0
                cur.copy(
                    recommendations = if (clear) emptyList() else cur.recommendations,
                    primaryRecommendation = if (clear) null else cur.primaryRecommendation,
                    forceRecalcTrigger = if (cur.forceRecalcTrigger == st.forceRecalcTrigger) 0L else cur.forceRecalcTrigger
                )
            }
            return
        }
        val eval = RecommendationEngineV2.evaluate(
            board = board,
            mode = st.modeClassification?.mode ?: cfg.mode,
            params = st.effectiveParams,
            killSwitch = resolveEffectiveKillSwitch(cfg, st),
            thermalLevel = st.thermalLevel,
            refillDistribution = refillTracker.current(),
            boosterHysteresis = st.boosterTargetHysteresis
        )
        applyEvaluation(board.structuralSignature(), eval, isManualFreezeCorrection = st.isBoardFrozenForCorrection)
        LiveCaptureSessionBus.updateState { cur ->
            if (cur.forceRecalcTrigger == st.forceRecalcTrigger) cur.copy(forceRecalcTrigger = 0L) else cur
        }
    }

    fun applyEvaluation(
        boardSig: Long,
        eval: EvaluationResult,
        isManualFreezeCorrection: Boolean = false
    ) {
        val evalRec = eval as? EvaluationResult.Recommendations
        val best = evalRec?.let { recStabilizer.stabilize(boardSig, it.moves) }
        val isSameEvaluatedBoard = lastEvaluatedBoardSig != null && lastEvaluatedBoardSig == boardSig
        val snapNow = LiveCaptureSessionBus.state.value
        val boardUnknownRatio = snapNow.lastCapturedBoard?.unknownRatio() ?: lastUnknownRatio
        val loopMemento = autoLoop.captureMemento()
        val loopAfter = if (evalRec != null && best != null && !isManualFreezeCorrection && !isHardBlockedForEvaluation(
                isNonGameHidden = snapNow.isNonGameHidden,
                isOpponentTurn = snapNow.status == CaptureStatus.OPPONENT_TURN,
                movesRemaining = snapNow.effectiveParams.movesRemaining,
                isPaused = snapNow.isPaused,
                isFrozenForCorrection = snapNow.isBoardFrozenForCorrection
            )
        ) {
            autoLoop.onRecommendationReady(
                boardSignature = boardSig,
                primarySwapLabel = best.swap.directionLabel(),
                expectedPoints = best.simulation.directPoints,
                elapsedMs = evalRec.elapsedMs,
                movesSource = snapNow.effectiveParams.movesSource,
                unknownRatio = boardUnknownRatio,
                movesRemaining = snapNow.effectiveParams.movesRemaining,
                degradedReason = evalRec.degradedReason
            )
        } else {
            autoLoop.current()
        }
        val autoRejected = !isManualFreezeCorrection &&
            evalRec != null &&
            best != null &&
            loopAfter.clearRecommendations
        val published = LiveCaptureSessionBus.updateStateIfCurrentCaptureEvaluation(
            evaluationBoardSignature = boardSig,
            stopHandled = isStopHandled()
        ) { current ->
            if (isHardBlockedForEvaluation(
                    isNonGameHidden = current.isNonGameHidden,
                    isOpponentTurn = current.status == CaptureStatus.OPPONENT_TURN,
                    movesRemaining = current.effectiveParams.movesRemaining,
                    isPaused = current.isPaused,
                    isFrozenForCorrection = current.isBoardFrozenForCorrection
                )
            ) {
                return@updateStateIfCurrentCaptureEvaluation current.copy(
                    recommendations = emptyList(),
                    primaryRecommendation = null,
                    selectedRecommendationRank = 1
                )
            }
            val cfgNow = LiveCaptureSessionBus.config.value
            val stratNow = StrategyProfileResolver.resolve(
                current.modeClassification?.mode ?: cfgNow.mode,
                current.effectiveParams
            )
            val boardNow = current.lastCapturedBoard
            val evalTarget = when (eval) {
                is EvaluationResult.Recommendations -> eval.boosterTarget
                is EvaluationResult.DeadBoard -> eval.boosterTarget
                else -> null
            }
            val nextHysteresis = if (evalTarget != null && boardNow != null) {
                BoosterTargetHysteresis(
                    boosterId = evalTarget.boosterId,
                    rows = boardNow.rows,
                    cols = boardNow.cols,
                    antiGravity = stratNow.antiGravity,
                    previous = evalTarget
                )
            } else null

            when (eval) {
                is EvaluationResult.Recommendations -> if (autoRejected) {
                    current.copy(
                        status = CaptureStatus.STABILIZING,
                        autoLoopState = loopAfter.state,
                        recommendations = emptyList(),
                        primaryRecommendation = null,
                        selectedRecommendationRank = 1,
                        statusLine = loopAfter.statusMessage
                    )
                } else {
                    val canPreserveRank = isSameEvaluatedBoard &&
                        current.lastEvaluation is EvaluationResult.Recommendations &&
                        eval.moves.isNotEmpty()
                    val nextRank = if (canPreserveRank) {
                        current.selectedRecommendationRank.coerceIn(1, eval.moves.size)
                    } else {
                        1
                    }
                    val chosenMove = if (nextRank > 1 && eval.moves.isNotEmpty()) {
                        eval.moves.firstOrNull { it.rank == nextRank }
                            ?: eval.moves.getOrNull(nextRank - 1)
                            ?: best
                    } else {
                        best
                    }
                    current.copy(
                        status = if (current.isBoardFrozenForCorrection) CaptureStatus.PAUSED else CaptureStatus.RUNNING,
                        autoLoopState = loopAfter.state,
                        lastEvaluation = eval,
                        recommendations = eval.moves,
                        primaryRecommendation = chosenMove,
                        selectedRecommendationRank = nextRank,
                        engineTelemetry = eval.telemetry,
                        boosterTargetHysteresis = nextHysteresis,
                        statusLine = if (current.isBoardFrozenForCorrection) {
                            "Papan dibekukan — saran diperbarui"
                        } else {
                            chosenMove?.let { m ->
                                if (nextRank > 1) {
                                    "Pilihan #$nextRank ${m.swap.directionLabel()} (${eval.elapsedMs}ms)"
                                } else {
                                    "Pilihan Utama ${m.swap.directionLabel()} (${eval.elapsedMs}ms)"
                                }
                            } ?: "Siap"
                        },
                        lastErrorReason = eval.degradedReason
                    )
                }
                is EvaluationResult.OutOfMoves -> current.copy(
                    status = if (current.isBoardFrozenForCorrection) CaptureStatus.PAUSED else CaptureStatus.RUNNING,
                    autoLoopState = AutoLoopState.WAIT_TURN,
                    lastEvaluation = eval,
                    recommendations = emptyList(),
                    primaryRecommendation = null,
                    selectedRecommendationRank = 1,
                    boosterTargetHysteresis = null,
                    statusLine = eval.message
                )
                is EvaluationResult.DeadBoard -> current.copy(
                    status = if (current.isBoardFrozenForCorrection) CaptureStatus.PAUSED else CaptureStatus.RUNNING,
                    autoLoopState = AutoLoopState.WAIT_TURN,
                    lastEvaluation = eval,
                    recommendations = emptyList(),
                    primaryRecommendation = null,
                    selectedRecommendationRank = 1,
                    boosterTargetHysteresis = nextHysteresis,
                    statusLine = eval.message
                )
                is EvaluationResult.InsufficientBoard -> current.copy(
                    status = CaptureStatus.STABILIZING,
                    autoLoopState = AutoLoopState.WAIT_TURN,
                    lastEvaluation = eval,
                    recommendations = emptyList(),
                    primaryRecommendation = null,
                    selectedRecommendationRank = 1,
                    statusLine = eval.message
                )
            }
        }
        if (published) {
            lastEvaluatedBoardSig = if (eval is EvaluationResult.Recommendations && !autoRejected) {
                boardSig
            } else {
                null
            }
        } else {
            autoLoop.restoreMemento(loopMemento)
            Log.d(TAG, "Mengabaikan hasil evaluasi usang atau sesi yang sudah berhenti")
        }
    }

    private fun resolveEffectiveKillSwitch(cfg: LiveCaptureConfig, st: LiveCaptureState): KillSwitchConfig =
        if (cfg.killSwitch.autoFlashOnTimerMode &&
            (cfg.mode == GameMode.COSMIC_RUSH ||
                st.effectiveParams.turnSecondsRemaining?.let { it in 1..12 } == true ||
                st.effectiveParams.oxygenSeconds?.let { it in 1..15 } == true)
        ) {
            cfg.killSwitch.copy(speedPreset = EngineSpeedPreset.FLASH)
        } else {
            cfg.killSwitch
        }

    private fun computeAvgLuma(pixels: IntArray, w: Int, h: Int): Float {
        var lumaSum = 0L
        var sampleCnt = 0
        val step = maxOf(8, w / 30)
        for (y in h / 6 until (h * 5) / 6 step step) {
            val rowOff = y * w
            for (x in 0 until w step step) {
                val px = pixels[rowOff + x]
                lumaSum += ((px shr 16) and 0xFF) + ((px shr 8) and 0xFF) + (px and 0xFF)
                sampleCnt++
            }
        }
        return if (sampleCnt > 0) lumaSum.toFloat() / (sampleCnt * 765f) else 0f
    }

    private fun computeFullFrameDigest(
        pixels: IntArray,
        w: Int,
        h: Int,
        cfg: LiveCaptureConfig,
        mask: NormalizedRoi?,
        st: LiveCaptureState
    ): Long = computeFrameDigestKey(pixels, w, h, cfg, mask, st)

    companion object {
        private const val TAG = "LiveCaptureProcessor"
        private const val STATIC_FRAME_HEARTBEAT_MS = 4_000L
    }
}

internal fun computeFrameDigestKey(
    pixels: IntArray,
    w: Int,
    h: Int,
    cfg: LiveCaptureConfig,
    mask: NormalizedRoi?,
    st: LiveCaptureState = LiveCaptureState()
): Long {
    var digest = cfg.mode.ordinal.toLong()
    digest = digest * 31L + (if (cfg.autoTrackRoiEnabled) 1L else 0L)
    digest = digest * 31L + cfg.rows
    digest = digest * 31L + cfg.cols
    digest = digest * 31L + cfg.paletteSize
    digest = digest * 31L + cfg.assistOption.ordinal
    digest = digest * 31L + (if (cfg.showBoosterTargetOverlay) 1L else 0L)
    val ks = cfg.killSwitch
    digest = digest * 31L + (if (ks.enableMonteCarlo) 1L else 0L)
    digest = digest * 31L + (if (ks.enableBeam2Ply) 1L else 0L)
    digest = digest * 31L + (if (ks.enableOpponentExpectimax) 1L else 0L)
    digest = digest * 31L + (if (ks.enableTimingAdvisor) 1L else 0L)
    digest = digest * 31L + (if (ks.enableSpecialDetector) 1L else 0L)
    digest = digest * 31L + (if (ks.autoFlashOnTimerMode) 1L else 0L)
    digest = digest * 31L + ks.speedPreset.ordinal
    val ep = st.effectiveParams
    digest = digest * 31L + (ep.activeBoosterId?.hashCode() ?: 0)
    digest = digest * 31L + (if (ep.activeBoosterIsPowerUp) 1L else 0L)
    digest = digest * 31L + (if (ep.isBoosterReady) 1L else 0L)
    digest = digest * 31L + (ep.selectedPerkIds?.hashCode() ?: 0)
    digest = digest * 31L + (if (ep.perk1Available) 1L else 0L)
    digest = digest * 31L + (if (ep.perk2Available) 1L else 0L)
    digest = digest * 31L + (ep.hotColor?.ordinal ?: -1)
    digest = digest * 31L + ep.activeModifiers.hashCode()
    digest = digest * 31L + ep.activeMutations.hashCode()
    digest = digest * 31L + (ep.movesRemaining ?: -1)
    digest = digest * 31L + (ep.targetScore ?: -1)
    digest = digest * 31L + ep.currentScore
    digest = digest * 31L + (ep.opponentScore ?: -1)
    digest = digest * 31L + (ep.playerHp ?: -1)
    digest = digest * 31L + (ep.opponentHp ?: -1)
    digest = digest * 31L + (ep.turnSecondsRemaining ?: -1)
    digest = digest * 31L + (ep.oxygenSeconds ?: -1)
    digest = digest * 31L + ep.currentRound
    digest = digest * 31L + ep.totalRounds
    digest = digest * 31L + (ep.boosterChargeCurrent ?: -1)
    digest = digest * 31L + (ep.boosterChargeTarget ?: -1)
    digest = digest * 31L + ep.boosterActivationsThisTurn
    digest = digest * 31L + (if (ep.shieldActive) 1L else 0L)
    digest = digest * 31L + ep.stakesMultiplier
    val r = cfg.roi.clamped()
    digest = digest * 31L + r.left.toBits()
    digest = digest * 31L + r.top.toBits()
    digest = digest * 31L + r.right.toBits()
    digest = digest * 31L + r.bottom.toBits()

    val validExCount = (if (mask != null && mask.isValidExclude()) 1 else 0) +
        st.markerExcludeRects.count { it.isValidExclude() }
    val exBounds = if (validExCount == 0) {
        IntArray(0)
    } else {
        IntArray(validExCount * 4).also { arr ->
            var idx = 0
            if (mask != null && mask.isValidExclude()) {
                arr[idx++] = (mask.left * w).toInt()
                arr[idx++] = (mask.top * h).toInt()
                arr[idx++] = (mask.right * w).toInt()
                arr[idx++] = (mask.bottom * h).toInt()
            }
            for (er in st.markerExcludeRects) {
                if (!er.isValidExclude()) continue
                arr[idx++] = (er.left * w).toInt()
                arr[idx++] = (er.top * h).toInt()
                arr[idx++] = (er.right * w).toInt()
                arr[idx++] = (er.bottom * h).toInt()
            }
        }
    }

    // Coarse global frame sampling (HUD + surround)
    val dxStep = maxOf(8, w / 16)
    val dyStep = maxOf(8, h / 22)
    for (y in dyStep until h step dyStep) {
        val rowOff = y * w
        for (x in dxStep until w step dxStep) {
            if (exBounds.isNotEmpty() && isExcludedDigestPixel(x, y, exBounds)) continue
            digest = digest * 31L + pixels[rowOff + x]
        }
    }

    // Dense >= 24x24 sampling strictly inside board ROI so 2-tile swaps are never missed
    val roiL = (r.left * w).toInt().coerceIn(0, w - 1)
    val roiT = (r.top * h).toInt().coerceIn(0, h - 1)
    val roiR = (r.right * w).toInt().coerceIn(roiL + 1, w)
    val roiB = (r.bottom * h).toInt().coerceIn(roiT + 1, h)
    val roiSpanW = roiR - roiL
    val roiSpanH = roiB - roiT
    val roiGrid = 24
    for (gy in 0 until roiGrid) {
        val y = (roiT + ((gy + 0.5f) * roiSpanH / roiGrid).toInt()).coerceIn(roiT, roiB - 1)
        val rowOff = y * w
        for (gx in 0 until roiGrid) {
            val x = (roiL + ((gx + 0.5f) * roiSpanW / roiGrid).toInt()).coerceIn(roiL, roiR - 1)
            if (exBounds.isNotEmpty() && isExcludedDigestPixel(x, y, exBounds)) continue
            digest = digest * 31L + pixels[rowOff + x]
        }
    }
    return digest
}

private fun isExcludedDigestPixel(x: Int, y: Int, exBounds: IntArray): Boolean {
    var i = 0
    while (i < exBounds.size) {
        if (x in exBounds[i]..exBounds[i + 2] && y in exBounds[i + 1]..exBounds[i + 3]) return true
        i += 4
    }
    return false
}
