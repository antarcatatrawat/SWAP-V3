package com.example.capture

import android.content.Intent
import com.example.engine.EvaluationResult
import com.example.engine.MoveRecommendation
import com.example.model.AutoLoopState
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.ColorBlindAssistOption
import com.example.model.EngineTelemetry
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.HudLocks
import com.example.model.KillSwitchConfig
import com.example.model.ModeConfidenceStatus
import com.example.model.MoveSource
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.ThermalLevel
import com.example.vision.ColorProfileKind
import com.example.vision.HudSnapshot
import com.example.vision.LoadoutDetection
import com.example.vision.ModeClassification
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.RoiTrackingStatus
import com.example.vision.SampledCellInfo
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal fun isCaptureEvaluationCurrent(
    evaluationBoardSignature: Long,
    currentBoardSignature: Long?,
    serviceRunning: Boolean,
    stopHandled: Boolean
): Boolean = !stopHandled && serviceRunning && currentBoardSignature == evaluationBoardSignature

enum class CaptureStatus(val label: String) {
    IDLE("Siap"),
    WAITING_CONSENT("Menunggu Izin"),
    RUNNING("Aktif"),
    PAUSED("Dijeda"),
    STABILIZING("Menstabilkan"),
    OPPONENT_TURN("Giliran Lawan"),
    BLOCKED_SECURE("Layar Terlindungi"),
    ERROR("Kendala")
}

data class LiveCaptureConfig(
    val mode: GameMode = GameMode.PVP_DAILY,
    val params: EventParameters = EventParameters(),
    val rows: Int = 7,
    val cols: Int = 7,
    val superSizedGridSize: Int = 8,
    val paletteSize: Int = 6,
    val roi: NormalizedRoi = NormalizedRoi.DEFAULT_PORTRAIT,
    val pipStrip: NormalizedPipStrip? = null,
    val assistOption: ColorBlindAssistOption = ColorBlindAssistOption.AUTO,
    val killSwitch: KillSwitchConfig = KillSwitchConfig(),
    val showCalibrationOverlay: Boolean = false,
    val autoTrackRoiEnabled: Boolean = true,
    val calibrationVersion: Long = 0L,
    val overlayMarkerAlpha: Float = 0.68f,
    val overlayBarScale: Float = 1.0f,
    val showBoosterTargetOverlay: Boolean = true,
    val powerUpBoosterIds: Set<String> = emptySet()
)

data class LivePhysicsAuditStats(
    val consistentCount: Int = 0,
    val mismatchCount: Int = 0,
    val lastPrecision: Float = 1f,
    val flaggedCoords: List<CellCoord> = emptyList(),
    val totalFlaggedFalseBlockers: Int = 0,
    val totalFlaggedFalseSpecials: Int = 0
) {
    val totalAudits: Int get() = consistentCount + mismatchCount
}

data class LiveCaptureState(
    val status: CaptureStatus = CaptureStatus.IDLE,
    val isServiceRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isMarkerHidden: Boolean = false,
    val isScorePanelExpanded: Boolean = false,
    val controlXFrac: Float = 0.72f,
    val controlYFrac: Float = 0.14f,
    val controlWindowRect: NormalizedRoi? = null,
    val markerExcludeRects: List<NormalizedRoi> = emptyList(),
    val roi: NormalizedRoi = NormalizedRoi.DEFAULT_PORTRAIT,
    val roiTrackingStatus: RoiTrackingStatus = RoiTrackingStatus.SEARCHING,
    val roiConfidence: Int = 0,
    val roiReason: String = "Menunggu papan terbuka",
    val pipStrip: NormalizedPipStrip? = null,
    val pipCount: Int? = null,
    val pipTotal: Int? = null,
    val hudSnapshot: HudSnapshot = HudSnapshot(),
    val hudLocks: HudLocks = HudLocks(),
    val effectiveParams: EventParameters = EventParameters(),
    val activeProfile: ColorProfileKind = ColorProfileKind.NORMAL,
    val thermalLevel: ThermalLevel = ThermalLevel.NORMAL,
    val lastCapturedBoard: BoardState? = null,
    val lastAnalysisDetails: List<SampledCellInfo> = emptyList(),
    val lastEvaluation: EvaluationResult? = null,
    val recommendations: List<MoveRecommendation> = emptyList(),
    val primaryRecommendation: MoveRecommendation? = null,
    val statusLine: String = "Siap mulai",
    val lastErrorReason: String? = null,
    val forceOcrTrigger: Long = 0L,
    val forceRecalcTrigger: Long = 0L,
    val recalibrateTrigger: Long = 0L,
    val wizardBaselineHash: Int? = null,
    val setupChangedInOverlay: Boolean = false,
    val autoLoopState: AutoLoopState = AutoLoopState.IDLE,
    val isNonGameHidden: Boolean = false,
    val isAutoModePinned: Boolean = false,
    val isAutoLoadoutPinned: Boolean = false,
    val modeClassification: ModeClassification? = null,
    val loadoutDetection: LoadoutDetection? = null,
    val engineTelemetry: EngineTelemetry? = null,
    val matchLockPhase: MatchLockPhase = MatchLockPhase.UNLOCKED,
    val matchLockToastText: String? = null,
    val matchLockToastUntilMs: Long = 0L,
    val unlockMatchTrigger: Long = 0L,
    val manualPinSyncTrigger: Long = 0L,
    val perk1ManualState: Pair<Long, Boolean>? = null,
    val perk2ManualState: Pair<Long, Boolean>? = null,
    val isBarMinimized: Boolean = false,
    val activeOverlayTab: Int = 0,
    val isBoardFrozenForCorrection: Boolean = false,
    val selectedOverlayCell: CellCoord? = null,
    val boosterTargetHysteresis: com.example.engine.BoosterTargetHysteresis? = null,
    val selectedRecommendationRank: Int = 1,
    val physicsAuditStats: LivePhysicsAuditStats = LivePhysicsAuditStats()
)

/**
 * Single source of truth connecting MainActivity/ViewModel, LiveCaptureService,
 * OverlayMarkerView, and OverlayControlView. Holds the 1-time MediaProjection consent token atomically.
 */
object LiveCaptureSessionBus {

    private data class ConsentToken(val resultCode: Int, val data: Intent)

    private val pendingConsent = AtomicReference<ConsentToken?>(null)

    private val _config = MutableStateFlow(LiveCaptureConfig())
    val config: StateFlow<LiveCaptureConfig> = _config.asStateFlow()

    private val _state = MutableStateFlow(LiveCaptureState())
    val state: StateFlow<LiveCaptureState> = _state.asStateFlow()

    fun stageOneTimeConsent(resultCode: Int, data: Intent) {
        pendingConsent.set(ConsentToken(resultCode, data))
    }

    fun consumeOneTimeConsent(): Pair<Int, Intent>? {
        val token = pendingConsent.getAndSet(null) ?: return null
        return token.resultCode to token.data
    }

    fun clearConsent() {
        pendingConsent.set(null)
    }

    private fun setupSignature(params: EventParameters, mode: GameMode): Int =
        31 * params.physicalModifierHash() + mode.ordinal

    fun lockWizardBaseline(mode: GameMode, params: EventParameters) {
        val entry = params.selectedOfficialModeId?.let { com.example.model.OfficialModeCatalog.findById(it) }
            ?: com.example.model.OfficialModeCatalog.defaultEntryFor(mode)
        val cleanedMods = entry.overlappingModifierId?.let { params.activeModifiers - it } ?: params.activeModifiers
        val pinnedParams = params.copy(
            selectedOfficialModeId = entry.id,
            activeModifiers = cleanedMods
        )
        val strategy = com.example.engine.StrategyProfileResolver.resolve(mode, pinnedParams, entry)
        val isSuperSized = com.example.model.ModifierId.SUPER_SIZED in cleanedMods || entry.id == "super_sized"
        _config.update { c ->
            val dim = if (isSuperSized) c.superSizedGridSize.coerceIn(8, 9) else 7
            c.copy(
                mode = entry.baseEngineMode,
                rows = dim,
                cols = dim,
                paletteSize = strategy.paletteSize,
                params = pinnedParams.copy(
                    activeBoosterIsPowerUp = pinnedParams.activeBoosterId != null &&
                        com.example.model.BoosterCatalog.findById(pinnedParams.activeBoosterId)?.hasPowerUpVersion == true &&
                        pinnedParams.activeBoosterId in c.powerUpBoosterIds
                )
            )
        }
        val sig = setupSignature(pinnedParams, entry.baseEngineMode)
        val setupModeClass = ModeClassification(
            mode = entry.baseEngineMode,
            officialModeId = entry.id,
            displayName = entry.displayName,
            categoryGroup = entry.categoryGroup,
            confidencePercent = 100,
            status = ModeConfidenceStatus.CONFIDENT,
            signals = listOf("Setup Manual Penuh"),
            isManuallyPinned = true,
            lockedByLobby = true,
            detectedModifierIds = cleanedMods,
            reasoning = "Mode, modifier, dan loadout dikunci penuh dari Setup Manual."
        )
        val booster = com.example.model.BoosterCatalog.findById(pinnedParams.activeBoosterId)
        val p1 = com.example.model.PerkCatalog.findById(pinnedParams.selectedPerkIds?.first)
        val p2 = com.example.model.PerkCatalog.findById(pinnedParams.selectedPerkIds?.second)
        val hasLoadout = booster != null || p1 != null || p2 != null
        val powerUpIds = _config.value.powerUpBoosterIds
        val finalParams = pinnedParams.copy(
            activeBoosterIsPowerUp = booster != null && booster.hasPowerUpVersion && booster.id in powerUpIds,
            boosterTierHint = booster?.tier ?: pinnedParams.boosterTierHint
        )
        val nowNano = System.nanoTime()
        _state.update { s ->
            val setupLoadoutDet = if (hasLoadout) {
                com.example.vision.LoadoutDetection(
                    booster = com.example.vision.DetectedItem(
                        booster,
                        if (booster != null) 100 else 0,
                        if (booster != null) ModeConfidenceStatus.CONFIDENT else ModeConfidenceStatus.UNKNOWN,
                        if (booster != null) "Setup Manual" else ""
                    ),
                    perk1 = com.example.vision.DetectedItem(
                        p1,
                        if (p1 != null) 100 else 0,
                        if (p1 != null) ModeConfidenceStatus.CONFIDENT else ModeConfidenceStatus.UNKNOWN,
                        if (p1 != null) "Setup Manual" else ""
                    ),
                    perk2 = com.example.vision.DetectedItem(
                        p2,
                        if (p2 != null) 100 else 0,
                        if (p2 != null) ModeConfidenceStatus.CONFIDENT else ModeConfidenceStatus.UNKNOWN,
                        if (p2 != null) "Setup Manual" else ""
                    ),
                    boosterReady = finalParams.isBoosterReady,
                    perk1Available = finalParams.perk1Available,
                    perk2Available = finalParams.perk2Available,
                    boosterTierHint = booster?.tier,
                    isManuallyPinned = true
                )
            } else {
                s.loadoutDetection
            }
            s.copy(
                wizardBaselineHash = sig,
                setupChangedInOverlay = false,
                isAutoModePinned = true,
                isAutoLoadoutPinned = if (hasLoadout) true else s.isAutoLoadoutPinned,
                matchLockPhase = MatchLockPhase.HARD_LOCKED,
                effectiveParams = finalParams,
                modeClassification = setupModeClass,
                loadoutDetection = setupLoadoutDet,
                boosterTargetHysteresis = null,
                manualPinSyncTrigger = nowNano,
                forceRecalcTrigger = if (s.isServiceRunning) nowNano else s.forceRecalcTrigger
            )
        }
    }

    fun updateConfig(
        preserveLiveParams: Boolean = false,
        overrideLockedFields: Boolean = false,
        transform: (LiveCaptureConfig) -> LiveCaptureConfig
    ) {
        val prevCfg = _config.value
        _config.update(transform)
        val cfg = _config.value
        val configChanged = cfg != prevCfg
        _state.update { s ->
            val nextParams = if (preserveLiveParams) {
                s.effectiveParams
            } else {
                val p = s.effectiveParams
                val locks = s.hudLocks
                cfg.params.copy(
                    currentScore = if (!overrideLockedFields && locks.scoreLocked) p.currentScore else cfg.params.currentScore,
                    targetScore = if (!overrideLockedFields && locks.targetLocked) p.targetScore else cfg.params.targetScore,
                    opponentScore = if (!overrideLockedFields && locks.opponentScoreLocked) p.opponentScore else cfg.params.opponentScore,
                    playerHp = if (!overrideLockedFields && locks.hpLocked) p.playerHp else cfg.params.playerHp,
                    opponentHp = if (!overrideLockedFields && locks.hpLocked) p.opponentHp else cfg.params.opponentHp,
                    turnSecondsRemaining = if (!overrideLockedFields && locks.timerLocked) p.turnSecondsRemaining else cfg.params.turnSecondsRemaining,
                    movesRemaining = if (!overrideLockedFields && locks.movesLocked) p.movesRemaining else cfg.params.movesRemaining,
                    movesSource = if (!overrideLockedFields && locks.movesLocked) p.movesSource else cfg.params.movesSource,
                    isBoosterReady = if (!overrideLockedFields && locks.boosterLocked) p.isBoosterReady else cfg.params.isBoosterReady
                )
            }
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, cfg.mode) } ?: false
            val shouldRecalc = configChanged && s.isServiceRunning && !preserveLiveParams
            s.copy(
                roi = cfg.roi,
                pipStrip = cfg.pipStrip,
                effectiveParams = nextParams,
                setupChangedInOverlay = changed,
                forceRecalcTrigger = if (shouldRecalc) System.nanoTime() else s.forceRecalcTrigger
            )
        }
    }

    fun applyManualHudLocks(
        scoreLocked: Boolean = false,
        targetLocked: Boolean = false,
        opponentScoreLocked: Boolean = false,
        hpLocked: Boolean = false,
        timerLocked: Boolean = false,
        movesLocked: Boolean = false,
        boosterLocked: Boolean = false
    ) {
        _state.update { s ->
            val nextLocks = s.hudLocks.copy(
                scoreLocked = s.hudLocks.scoreLocked || scoreLocked,
                targetLocked = s.hudLocks.targetLocked || targetLocked,
                opponentScoreLocked = s.hudLocks.opponentScoreLocked || opponentScoreLocked,
                hpLocked = s.hudLocks.hpLocked || hpLocked,
                timerLocked = s.hudLocks.timerLocked || timerLocked,
                movesLocked = s.hudLocks.movesLocked || movesLocked,
                boosterLocked = s.hudLocks.boosterLocked || boosterLocked
            )
            if (nextLocks == s.hudLocks) s else s.copy(hudLocks = nextLocks)
        }
    }

    fun pinManualLoadout(boosterId: String?, perk1Id: String?, perk2Id: String?) {
        val powerUpIds = _config.value.powerUpBoosterIds
        val booster = com.example.model.BoosterCatalog.findById(boosterId)
        val p1 = com.example.model.PerkCatalog.findById(perk1Id)
        val p2 = com.example.model.PerkCatalog.findById(perk2Id)
        _config.update { c ->
            c.copy(
                params = c.params.copy(
                    activeBoosterId = booster?.id,
                    activeBoosterIsPowerUp = booster != null && booster.hasPowerUpVersion && booster.id in powerUpIds,
                    selectedPerkIds = if (p1 != null || p2 != null) p1?.id to p2?.id else null
                )
            )
        }
        _state.update { s ->
            val nextP = s.effectiveParams.copy(
                activeBoosterId = booster?.id,
                activeBoosterIsPowerUp = booster != null && booster.hasPowerUpVersion && booster.id in powerUpIds,
                boosterTierHint = booster?.tier,
                selectedPerkIds = if (p1 != null || p2 != null) p1?.id to p2?.id else null
            )
            val nextDet = com.example.vision.LoadoutDetection(
                booster = com.example.vision.DetectedItem(
                    booster,
                    if (booster != null) 100 else 0,
                    if (booster != null) ModeConfidenceStatus.CONFIDENT else ModeConfidenceStatus.UNKNOWN,
                    if (booster != null) "Manual" else ""
                ),
                perk1 = com.example.vision.DetectedItem(
                    p1,
                    if (p1 != null) 100 else 0,
                    if (p1 != null) ModeConfidenceStatus.CONFIDENT else ModeConfidenceStatus.UNKNOWN,
                    if (p1 != null) "Manual" else ""
                ),
                perk2 = com.example.vision.DetectedItem(
                    p2,
                    if (p2 != null) 100 else 0,
                    if (p2 != null) ModeConfidenceStatus.CONFIDENT else ModeConfidenceStatus.UNKNOWN,
                    if (p2 != null) "Manual" else ""
                ),
                boosterReady = nextP.isBoosterReady,
                perk1Available = nextP.perk1Available,
                perk2Available = nextP.perk2Available,
                boosterTierHint = booster?.tier,
                isManuallyPinned = true
            )
            val nowNano = System.nanoTime()
            s.copy(
                isAutoLoadoutPinned = true,
                effectiveParams = nextP,
                loadoutDetection = nextDet,
                boosterTargetHysteresis = null,
                manualPinSyncTrigger = nowNano,
                forceRecalcTrigger = if (s.isServiceRunning) nowNano else s.forceRecalcTrigger
            )
        }
    }

    fun notifyCalibrationChanged() {
        _config.update { it.copy(calibrationVersion = System.nanoTime()) }
    }

    fun updateState(transform: (LiveCaptureState) -> LiveCaptureState) {
        _state.update(transform)
    }

    fun updateStateIfCurrentCaptureEvaluation(
        evaluationBoardSignature: Long,
        stopHandled: Boolean,
        transform: (LiveCaptureState) -> LiveCaptureState
    ): Boolean {
        while (true) {
            val current = _state.value
            if (!isCaptureEvaluationCurrent(
                    evaluationBoardSignature = evaluationBoardSignature,
                    currentBoardSignature = current.lastCapturedBoard?.structuralSignature(),
                    serviceRunning = current.isServiceRunning,
                    stopHandled = stopHandled
                )
            ) return false
            if (_state.compareAndSet(current, transform(current))) return true
        }
    }

    fun togglePaused() {
        _state.update { s ->
            val next = !s.isPaused
            s.copy(
                isPaused = next,
                isBoardFrozenForCorrection = if (next) s.isBoardFrozenForCorrection else false,
                selectedOverlayCell = if (next) s.selectedOverlayCell else null,
                recommendations = if (!next && s.isServiceRunning) emptyList() else s.recommendations,
                primaryRecommendation = if (!next && s.isServiceRunning) null else s.primaryRecommendation,
                forceRecalcTrigger = if (!next && s.isServiceRunning) System.nanoTime() else s.forceRecalcTrigger,
                status = when {
                    !s.isServiceRunning -> s.status
                    next -> CaptureStatus.PAUSED
                    else -> CaptureStatus.STABILIZING
                },
                statusLine = if (next) "Dijeda oleh pengguna" else "Menstabilkan papan..."
            )
        }
    }

    fun uncertainCellsOf(
        board: BoardState?,
        details: List<SampledCellInfo>
    ): List<CellCoord> {
        if (board == null) return emptyList()
        val detailMap = details.associateBy { it.coord }
        val out = ArrayList<CellCoord>()
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val coord = CellCoord(r, c)
                val info = detailMap[coord]
                val isUncertain = info?.let {
                    it.content is CellContent.Unknown ||
                        (it.content as? CellContent.ColorPiece)?.uncertainKind == true ||
                        (it.content as? CellContent.SpecialPiece)?.uncertainKind == true ||
                        it.confidence < 0.72f
                } ?: (board.cellAt(r, c).let {
                    it is CellContent.Unknown ||
                        (it as? CellContent.SpecialPiece)?.uncertainKind == true
                })
                if (isUncertain) out += coord
            }
        }
        return out
    }

    fun nextUncertainOverlayCell(
        board: BoardState?,
        details: List<SampledCellInfo>,
        after: CellCoord? = null,
        exclude: CellCoord? = null
    ): CellCoord? {
        val list = uncertainCellsOf(board, details).filter { it != exclude }
        if (list.isEmpty()) return null
        if (after == null) return list.first()
        val afterIdx = after.row * (board?.cols ?: 7) + after.col
        return list.firstOrNull { (it.row * (board?.cols ?: 7) + it.col) > afterIdx } ?: list.first()
    }

    fun toggleFreezeBoardForCorrection() {
        _state.update { s ->
            val freezeNext = !s.isBoardFrozenForCorrection
            if (freezeNext) {
                val firstUncertain = nextUncertainOverlayCell(s.lastCapturedBoard, s.lastAnalysisDetails)
                val count = uncertainCellsOf(s.lastCapturedBoard, s.lastAnalysisDetails).size
                s.copy(
                    isBoardFrozenForCorrection = true,
                    isPaused = true,
                    isScorePanelExpanded = true,
                    isBarMinimized = false,
                    activeOverlayTab = 1,
                    selectedOverlayCell = firstUncertain,
                    status = if (s.isServiceRunning) CaptureStatus.PAUSED else s.status,
                    statusLine = if (count > 0) {
                        "Papan dibekukan — $count sel kurang yakin siap dikoreksi"
                    } else {
                        "Papan dibekukan — ketuk sel untuk koreksi warna"
                    }
                )
            } else {
                s.copy(
                    isBoardFrozenForCorrection = false,
                    isPaused = false,
                    selectedOverlayCell = null,
                    status = if (s.isServiceRunning) CaptureStatus.RUNNING else s.status,
                    statusLine = "Melanjutkan analisis papan...",
                    forceRecalcTrigger = System.nanoTime()
                )
            }
        }
    }

    fun jumpToNextUncertainOverlayCell() {
        _state.update { s ->
            val next = nextUncertainOverlayCell(
                board = s.lastCapturedBoard,
                details = s.lastAnalysisDetails,
                after = s.selectedOverlayCell
            )
            s.copy(selectedOverlayCell = next)
        }
    }

    fun unfreezeBoardAfterCorrection() {
        _state.update { s ->
            s.copy(
                isBoardFrozenForCorrection = false,
                isPaused = false,
                selectedOverlayCell = null,
                status = if (s.isServiceRunning) CaptureStatus.RUNNING else s.status,
                statusLine = "Koreksi disimpan — melanjutkan...",
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun selectOverlayCell(coord: CellCoord?) {
        _state.update { it.copy(selectedOverlayCell = coord) }
    }

    fun toggleMarkerHidden() {
        _state.update { it.copy(isMarkerHidden = !it.isMarkerHidden) }
    }

    fun toggleScorePanel() {
        _state.update { it.copy(isScorePanelExpanded = !it.isScorePanelExpanded, isBarMinimized = false) }
    }

    fun toggleBarMinimized() {
        _state.update { s ->
            val next = !s.isBarMinimized
            s.copy(
                isBarMinimized = next,
                isScorePanelExpanded = if (next) false else s.isScorePanelExpanded
            )
        }
    }

    fun setActiveOverlayTab(tab: Int) {
        _state.update { it.copy(activeOverlayTab = tab.coerceIn(0, 1)) }
    }

    fun dismissMatchToast() {
        _state.update { it.copy(matchLockToastText = null, matchLockToastUntilMs = 0L) }
    }

    fun setControlPosition(xFrac: Float, yFrac: Float) {
        _state.update {
            it.copy(
                controlXFrac = xFrac.coerceIn(0.02f, 0.90f),
                controlYFrac = yFrac.coerceIn(0.04f, 0.86f)
            )
        }
    }

    fun adjustMoves(delta: Int) {
        _state.update { s ->
            val base = s.effectiveParams.movesRemaining ?: 0
            val next = (base + delta).coerceIn(0, 45)
            val nextParams = s.effectiveParams.copy(movesRemaining = next, movesSource = MoveSource.MANUAL)
            s.copy(
                effectiveParams = nextParams,
                hudLocks = s.hudLocks.copy(movesLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
        _config.update { c ->
            val base = _state.value.effectiveParams.movesRemaining
            c.copy(params = c.params.copy(movesRemaining = base, movesSource = MoveSource.MANUAL))
        }
    }

    fun adjustScore(delta: Int) {
        _state.update { s ->
            val next = (s.effectiveParams.currentScore + delta).coerceAtLeast(0)
            s.copy(
                effectiveParams = s.effectiveParams.copy(currentScore = next),
                hudLocks = s.hudLocks.copy(scoreLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun adjustOpponentScore(delta: Int) {
        _state.update { s ->
            val next = ((s.effectiveParams.opponentScore ?: 0) + delta).coerceAtLeast(0)
            s.copy(
                effectiveParams = s.effectiveParams.copy(opponentScore = next),
                hudLocks = s.hudLocks.copy(opponentScoreLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun adjustOpponentHp(delta: Int) {
        _state.update { s ->
            val next = ((s.effectiveParams.opponentHp ?: 250) + delta).coerceIn(0, 2000)
            s.copy(
                effectiveParams = s.effectiveParams.copy(opponentHp = next),
                hudLocks = s.hudLocks.copy(hpLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun adjustTimer(delta: Int) {
        val mode = _config.value.mode
        _state.update { s ->
            val isCosmic = com.example.engine.StrategyProfileResolver.resolve(mode, s.effectiveParams).effectiveModeId == "cosmic_rush"
            val base = if (isCosmic) (s.effectiveParams.oxygenSeconds ?: s.effectiveParams.turnSecondsRemaining ?: 40) else (s.effectiveParams.turnSecondsRemaining ?: 30)
            val next = (base + delta).coerceIn(0, 300)
            s.copy(
                effectiveParams = s.effectiveParams.copy(
                    turnSecondsRemaining = next,
                    oxygenSeconds = if (isCosmic) next else s.effectiveParams.oxygenSeconds
                ),
                hudLocks = s.hudLocks.copy(timerLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun toggleMutation(mutation: PermanentMutation) {
        _config.update { c ->
            val next = if (mutation in c.params.activeMutations) {
                c.params.activeMutations - mutation
            } else {
                c.params.activeMutations + mutation
            }
            c.copy(params = c.params.copy(activeMutations = next))
        }
        _state.update { s ->
            val cfg = _config.value
            val nextParams = s.effectiveParams.copy(activeMutations = cfg.params.activeMutations)
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, cfg.mode) } ?: false
            s.copy(
                effectiveParams = nextParams,
                setupChangedInOverlay = changed,
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun toggleModifier(modifier: com.example.model.ModifierId) {
        _config.update { c ->
            val modeEntry = com.example.model.OfficialModeCatalog.findById(c.params.selectedOfficialModeId)
                ?: com.example.model.OfficialModeCatalog.defaultEntryFor(c.mode)
            val next = com.example.model.OfficialModifierCatalog.applyModifierToggle(
                current = c.params.activeModifiers,
                toggled = modifier,
                overlappingModeModifier = modeEntry.overlappingModifierId
            )
            val nextPalette = when {
                com.example.model.ModifierId.SEVEN_COLORS in next -> 7
                com.example.model.ModifierId.FIVE_COLORS in next || modeEntry.overlappingModifierId == com.example.model.ModifierId.FIVE_COLORS -> 5
                else -> 6
            }
            c.copy(
                paletteSize = nextPalette,
                params = c.params.copy(activeModifiers = next)
            )
        }
        _state.update { s ->
            val cfg = _config.value
            val nextParams = s.effectiveParams.copy(activeModifiers = cfg.params.activeModifiers)
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, cfg.mode) } ?: false
            s.copy(
                effectiveParams = nextParams,
                setupChangedInOverlay = changed,
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun setHotColor(color: PieceColor?) {
        _config.update { c -> c.copy(params = c.params.copy(hotColor = color)) }
        _state.update { s ->
            val cfg = _config.value
            val nextParams = s.effectiveParams.copy(hotColor = color)
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, cfg.mode) } ?: false
            s.copy(
                effectiveParams = nextParams,
                setupChangedInOverlay = changed,
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun toggleBoosterReady() {
        val prev = _state.value.effectiveParams
        val next = !prev.isBoosterReady
        val target = prev.boosterChargeTarget ?: com.example.model.BoosterCatalog.effectiveChargeCost(
            com.example.model.BoosterCatalog.findById(prev.activeBoosterId),
            prev
        )
        val nextCharge = if (next) target else 0
        _config.update { c ->
            c.copy(
                params = c.params.copy(
                    isBoosterReady = next,
                    boosterChargeCurrent = nextCharge,
                    boosterChargeTarget = target,
                    isBoosterChargeEstimated = false
                )
            )
        }
        _state.update { s ->
            s.copy(
                effectiveParams = s.effectiveParams.copy(
                    isBoosterReady = next,
                    boosterChargeCurrent = nextCharge,
                    boosterChargeTarget = target,
                    isBoosterChargeEstimated = false
                ),
                loadoutDetection = s.loadoutDetection?.copy(
                    boosterReady = next,
                    boosterChargeCurrent = nextCharge,
                    boosterChargeTarget = target
                ),
                hudLocks = s.hudLocks.copy(boosterLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun cycleMode() {
        val curOfficialId = _state.value.effectiveParams.selectedOfficialModeId
        val curEntry = curOfficialId?.let { com.example.model.OfficialModeCatalog.findById(it) }
            ?: com.example.model.OfficialModeCatalog.defaultEntryFor(_config.value.mode)

        // Restrict cycling pool to active category / solo modes so Solo sessions never jump into PvP!
        val pool: List<com.example.model.OfficialModeEntry> = when {
            curEntry.isSoloEvent -> com.example.model.OfficialModeCatalog.soloEvents
            curEntry.isSpecialFormat -> com.example.model.OfficialModeCatalog.specialFormatModes
            curEntry.isStudio -> com.example.model.OfficialModeCatalog.studioModes
            else -> com.example.model.OfficialModeCatalog.dailyModes
        }.ifEmpty { com.example.model.OfficialModeCatalog.soloEvents }

        val curIdx = pool.indexOfFirst { it.id == curEntry.id }
        val nextEntry = pool[((if (curIdx >= 0) curIdx + 1 else 0) % pool.size)]
        val nextMode = nextEntry.baseEngineMode
        val curP = _state.value.effectiveParams
        val nextModifiers = nextEntry.overlappingModifierId?.let { curP.activeModifiers - it } ?: curP.activeModifiers
        val prelimParams = curP.copy(
            selectedOfficialModeId = nextEntry.id,
            activeModifiers = nextModifiers,
            oxygenSeconds = if (nextMode == GameMode.COSMIC_RUSH) curP.oxygenSeconds ?: 40 else null,
            playerHp = if (nextMode.isHpMode) curP.playerHp ?: 250 else null,
            opponentHp = if (nextMode.isHpMode) curP.opponentHp ?: 250 else null
        )
        val strategy = com.example.engine.StrategyProfileResolver.resolve(nextMode, prelimParams, nextEntry)
        val nextParams = prelimParams.copy(
            playerHp = if (strategy.isHpMode) prelimParams.playerHp ?: 250 else null,
            opponentHp = if (strategy.isHpMode) prelimParams.opponentHp ?: 250 else null
        )
        _config.update {
            it.copy(
                mode = nextMode,
                paletteSize = strategy.paletteSize,
                params = nextParams,
                pipStrip = if (strategy.hasMoveLimit) it.pipStrip else null
            )
        }
        _state.update { s ->
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, nextMode) } ?: false
            val nextClass = ModeClassification(
                mode = nextMode,
                officialModeId = nextEntry.id,
                displayName = nextEntry.displayName,
                categoryGroup = nextEntry.categoryGroup,
                confidencePercent = 100,
                status = ModeConfidenceStatus.CONFIDENT,
                signals = listOf("Override manual"),
                isManuallyPinned = true,
                reasoning = "Dipilih manual dari bar overlay."
            )
            s.copy(
                isAutoModePinned = true,
                matchLockPhase = MatchLockPhase.HARD_LOCKED,
                effectiveParams = nextParams,
                modeClassification = nextClass,
                pipStrip = if (strategy.hasMoveLimit) s.pipStrip else null,
                setupChangedInOverlay = changed,
                recommendations = emptyList(),
                primaryRecommendation = null,
                selectedRecommendationRank = 1,
                boosterTargetHysteresis = null,
                manualPinSyncTrigger = System.nanoTime(),
                forceRecalcTrigger = System.nanoTime(),
                statusLine = "Mode manual: ${strategy.officialMode.displayName}"
            )
        }
    }

    fun selectRecommendationRank(rank: Int) {
        _state.update { st ->
            val recEval = st.lastEvaluation as? EvaluationResult.Recommendations ?: return@update st
            if (recEval.moves.isEmpty()) return@update st
            val clampedRank = rank.coerceIn(1, recEval.moves.size)
            val targetMove = recEval.moves.firstOrNull { it.rank == clampedRank }
                ?: recEval.moves.getOrNull(clampedRank - 1)
                ?: recEval.moves.first()
            st.copy(
                selectedRecommendationRank = clampedRank,
                primaryRecommendation = targetMove
            )
        }
    }

    fun cycleBooster() {
        val boosters = com.example.model.BoosterCatalog.allBoosters
        if (boosters.isEmpty()) return
        val curId = _state.value.effectiveParams.activeBoosterId
        val curIdx = boosters.indexOfFirst { it.id == curId }
        val next = boosters[(curIdx + 1) % boosters.size]
        _config.update { c ->
            c.copy(
                params = c.params.copy(
                    activeBoosterId = next.id,
                    activeBoosterIsPowerUp = next.hasPowerUpVersion && next.id in c.powerUpBoosterIds
                )
            )
        }
        val powerUpIds = _config.value.powerUpBoosterIds
        _state.update { s ->
            val nextP = s.effectiveParams.copy(
                activeBoosterId = next.id,
                activeBoosterIsPowerUp = next.hasPowerUpVersion && next.id in powerUpIds,
                boosterTierHint = next.tier
            )
            val prevDet = s.loadoutDetection ?: LoadoutDetection(
                booster = com.example.vision.DetectedItem(next, 100, ModeConfidenceStatus.CONFIDENT, "Manual"),
                perk1 = com.example.vision.DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN),
                perk2 = com.example.vision.DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN)
            )
            val nextDet = prevDet.copy(
                booster = com.example.vision.DetectedItem(next, 100, ModeConfidenceStatus.CONFIDENT, "Manual"),
                boosterTierHint = next.tier,
                isManuallyPinned = true
            )
            s.copy(
                isAutoLoadoutPinned = true,
                matchLockPhase = MatchLockPhase.HARD_LOCKED,
                effectiveParams = nextP,
                loadoutDetection = nextDet,
                boosterTargetHysteresis = null,
                manualPinSyncTrigger = System.nanoTime(),
                forceRecalcTrigger = System.nanoTime(),
                statusLine = "Booster: ${next.name}"
            )
        }
    }

    fun cyclePerk(slotIndex: Int) {
        val perks = com.example.model.PerkCatalog.allPerks
        if (perks.isEmpty()) return
        val curPair = _state.value.effectiveParams.selectedPerkIds
        val currentId = if (slotIndex == 0) curPair?.first else curPair?.second
        val otherId = if (slotIndex == 0) curPair?.second else curPair?.first
        val curIdx = perks.indexOfFirst { it.id == currentId }
        var nextIdx = (curIdx + 1) % perks.size
        if (perks.size > 1 && perks[nextIdx].id == otherId) {
            nextIdx = (nextIdx + 1) % perks.size
        }
        val nextPerk = perks[nextIdx]
        val nextPair = if (slotIndex == 0) {
            nextPerk.id to (otherId ?: perks[(nextIdx + 1) % perks.size].id)
        } else {
            (otherId ?: perks[(nextIdx + 1) % perks.size].id) to nextPerk.id
        }
        _config.update { c ->
            c.copy(params = c.params.copy(selectedPerkIds = nextPair))
        }
        _state.update { s ->
            val p1Entry = com.example.model.PerkCatalog.findById(nextPair.first)
            val p2Entry = com.example.model.PerkCatalog.findById(nextPair.second)
            val nowNano = System.nanoTime()
            val nextP = s.effectiveParams.copy(
                selectedPerkIds = nextPair,
                perk1Available = if (slotIndex == 0) true else s.effectiveParams.perk1Available,
                perk2Available = if (slotIndex == 1) true else s.effectiveParams.perk2Available
            )
            val baseDet = s.loadoutDetection ?: LoadoutDetection(
                booster = com.example.vision.DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN),
                perk1 = com.example.vision.DetectedItem(p1Entry, 100, ModeConfidenceStatus.CONFIDENT, "Manual"),
                perk2 = com.example.vision.DetectedItem(p2Entry, 100, ModeConfidenceStatus.CONFIDENT, "Manual")
            )
            val nextDet = baseDet.copy(
                perk1 = p1Entry?.let { com.example.vision.DetectedItem(it, 100, ModeConfidenceStatus.CONFIDENT, "Manual") } ?: baseDet.perk1,
                perk2 = p2Entry?.let { com.example.vision.DetectedItem(it, 100, ModeConfidenceStatus.CONFIDENT, "Manual") } ?: baseDet.perk2,
                perk1Available = nextP.perk1Available,
                perk2Available = nextP.perk2Available,
                isManuallyPinned = true
            )
            s.copy(
                isAutoLoadoutPinned = true,
                matchLockPhase = MatchLockPhase.HARD_LOCKED,
                effectiveParams = nextP,
                loadoutDetection = nextDet,
                perk1ManualState = if (slotIndex == 0) (nowNano to true) else s.perk1ManualState,
                perk2ManualState = if (slotIndex == 1) (nowNano to true) else s.perk2ManualState,
                manualPinSyncTrigger = nowNano,
                forceRecalcTrigger = nowNano,
                statusLine = "Perk ${slotIndex + 1}: ${nextPerk.name}"
            )
        }
    }

    fun togglePerkAvailability(slotIndex: Int) {
        val nowNano = System.nanoTime()
        _state.update { s ->
            val next1 = if (slotIndex == 0) !s.effectiveParams.perk1Available else s.effectiveParams.perk1Available
            val next2 = if (slotIndex == 1) !s.effectiveParams.perk2Available else s.effectiveParams.perk2Available
            val nextP = s.effectiveParams.copy(
                perk1Available = next1,
                perk2Available = next2
            )
            val labelState = if (if (slotIndex == 0) next1 else next2) "Aktif" else "Terpakai"
            s.copy(
                effectiveParams = nextP,
                loadoutDetection = s.loadoutDetection?.copy(
                    perk1Available = next1,
                    perk2Available = next2
                ),
                perk1ManualState = if (slotIndex == 0) (nowNano to next1) else s.perk1ManualState,
                perk2ManualState = if (slotIndex == 1) (nowNano to next2) else s.perk2ManualState,
                forceRecalcTrigger = nowNano,
                statusLine = "Perk ${slotIndex + 1}: $labelState"
            )
        }
    }

    fun unlockMatchIdentity() {
        val nowMs = System.currentTimeMillis()
        val nowNano = System.nanoTime()
        _state.update { s ->
            s.copy(
                isAutoModePinned = false,
                isAutoLoadoutPinned = false,
                matchLockPhase = MatchLockPhase.UNLOCKED,
                wizardBaselineHash = null,
                setupChangedInOverlay = false,
                matchLockToastText = "🔓 Kunci match dibuka — memindai ulang...",
                matchLockToastUntilMs = nowMs + 3_000L,
                modeClassification = s.modeClassification?.copy(isManuallyPinned = false, lockedByLobby = false),
                loadoutDetection = s.loadoutDetection?.copy(isManuallyPinned = false),
                effectiveParams = s.effectiveParams.copy(
                    perk1Available = true,
                    perk2Available = true
                ),
                manualPinSyncTrigger = nowNano,
                unlockMatchTrigger = nowNano,
                forceOcrTrigger = nowNano,
                forceRecalcTrigger = nowNano,
                statusLine = "Kunci match dibuka — memindai ulang..."
            )
        }
    }

    fun nudgeRoi(dx: Float, dy: Float) {
        _config.update { c ->
            val shifted = c.roi.shifted(dx, dy)
            val shiftedPip = c.pipStrip?.shifted(dx, dy)
            c.copy(roi = shifted, pipStrip = shiftedPip, autoTrackRoiEnabled = false)
        }
        _state.update { s ->
            s.copy(
                roi = _config.value.roi,
                pipStrip = _config.value.pipStrip,
                roiTrackingStatus = RoiTrackingStatus.MANUAL,
                roiReason = "Digeser manual (otomatis dijeda)",
                forceRecalcTrigger = System.nanoTime(),
                statusLine = "Menganalisis ulang..."
            )
        }
    }

    fun setControlWindowRect(rect: NormalizedRoi?) {
        _state.update { it.copy(controlWindowRect = rect?.takeIf { r -> r.isValidExclude() }) }
    }

    fun setMarkerExcludeRects(rects: List<NormalizedRoi>) {
        val valid = rects.filter { it.isValidExclude() }
        _state.update { cur ->
            if (cur.markerExcludeRects == valid) cur else cur.copy(markerExcludeRects = valid)
        }
    }

    fun setAutoTrackRoi(enabled: Boolean) {
        _config.update { it.copy(autoTrackRoiEnabled = enabled) }
        _state.update { s ->
            s.copy(
                roiTrackingStatus = if (enabled) RoiTrackingStatus.SEARCHING else RoiTrackingStatus.MANUAL,
                roiReason = if (enabled) "Pelacakan otomatis aktif" else "Pelacakan otomatis dijeda (Manual)",
                recalibrateTrigger = if (enabled) System.nanoTime() else s.recalibrateTrigger
            )
        }
    }

    fun resumeAutoTrackRoi() {
        setAutoTrackRoi(true)
    }

    fun requestForceOcr() {
        _state.update { it.copy(forceOcrTrigger = System.nanoTime(), statusLine = "Baca ulang OCR...") }
    }

    fun forceInstantScan() {
        _state.update {
            it.copy(
                forceRecalcTrigger = System.nanoTime(),
                status = when {
                    !it.isServiceRunning -> it.status
                    it.isPaused -> CaptureStatus.PAUSED
                    else -> CaptureStatus.RUNNING
                },
                statusLine = if (it.isPaused) "Dijeda — ketuk Lanjut untuk memindai" else "Memindai seketika..."
            )
        }
    }

    fun toggleShowCalibrationOverlay() {
        _config.update { it.copy(showCalibrationOverlay = !it.showCalibrationOverlay) }
    }

    fun setShowCalibrationOverlay(show: Boolean) {
        _config.update { it.copy(showCalibrationOverlay = show) }
    }

    fun requestRecalibrate() {
        _config.update { it.copy(pipStrip = null, autoTrackRoiEnabled = true) }
        _state.update {
            it.copy(
                pipStrip = null,
                roiTrackingStatus = RoiTrackingStatus.SEARCHING,
                roiReason = "Memindai ulang papan...",
                recalibrateTrigger = System.nanoTime(),
                forceRecalcTrigger = System.nanoTime(),
                statusLine = "Deteksi ulang papan & titik..."
            )
        }
    }

    fun resetControlPosition() {
        _state.update {
            it.copy(
                controlXFrac = 0.72f,
                controlYFrac = 0.14f,
                statusLine = "Posisi bar melayang direset"
            )
        }
    }

    fun releaseAllLocks() {
        _state.update { s ->
            s.copy(
                hudLocks = HudLocks(),
                effectiveParams = s.effectiveParams.copy(
                    movesSource = if (s.pipCount != null) MoveSource.PIPS else MoveSource.OCR
                ),
                statusLine = "Semua kunci dilepas",
                forceOcrTrigger = System.nanoTime()
            )
        }
    }

    fun markServiceStopped(reason: String? = null) {
        _state.update { s ->
            s.copy(
                isServiceRunning = false,
                isPaused = false,
                isBoardFrozenForCorrection = false,
                selectedOverlayCell = null,
                isScorePanelExpanded = false,
                autoLoopState = AutoLoopState.IDLE,
                isNonGameHidden = false,
                recommendations = emptyList(),
                primaryRecommendation = null,
                selectedRecommendationRank = 1,
                isAutoModePinned = false,
                isAutoLoadoutPinned = false,
                matchLockPhase = MatchLockPhase.UNLOCKED,
                wizardBaselineHash = null,
                setupChangedInOverlay = false,
                manualPinSyncTrigger = 0L,
                hudLocks = HudLocks(),
                modeClassification = null,
                loadoutDetection = null,
                pipCount = null,
                pipTotal = null,
                markerExcludeRects = emptyList(),
                physicsAuditStats = LivePhysicsAuditStats(),
                status = if (reason != null) CaptureStatus.ERROR else CaptureStatus.IDLE,
                statusLine = reason ?: "Dihentikan",
                lastErrorReason = reason
            )
        }
    }

    fun pinManualMode(mode: GameMode, officialModeId: String? = null) {
        val entry = com.example.model.OfficialModeCatalog.findById(officialModeId)
            ?: com.example.model.OfficialModeCatalog.defaultEntryFor(mode)
        lateinit var resolvedStrategy: com.example.engine.StrategyProfile
        _config.update { c ->
            val cleanedMods = entry.overlappingModifierId?.let { c.params.activeModifiers - it } ?: c.params.activeModifiers
            val prelim = c.params.copy(
                selectedOfficialModeId = entry.id,
                activeModifiers = cleanedMods,
                oxygenSeconds = if (mode == GameMode.COSMIC_RUSH) c.params.oxygenSeconds ?: 40 else null,
                playerHp = if (entry.isHpMode || mode.isHpMode) c.params.playerHp ?: 250 else null,
                opponentHp = if (entry.isHpMode || mode.isHpMode) c.params.opponentHp ?: 250 else null
            )
            resolvedStrategy = com.example.engine.StrategyProfileResolver.resolve(mode, prelim, entry)
            val finalParams = prelim.copy(
                playerHp = if (resolvedStrategy.isHpMode) prelim.playerHp ?: 250 else null,
                opponentHp = if (resolvedStrategy.isHpMode) prelim.opponentHp ?: 250 else null
            )
            c.copy(
                mode = mode,
                paletteSize = resolvedStrategy.paletteSize,
                params = finalParams,
                pipStrip = if (resolvedStrategy.hasMoveLimit) c.pipStrip else null
            )
        }
        _state.update { s ->
            val curP = s.effectiveParams
            val cleanedMods = entry.overlappingModifierId?.let { curP.activeModifiers - it } ?: curP.activeModifiers
            val prelim = curP.copy(
                selectedOfficialModeId = entry.id,
                activeModifiers = cleanedMods,
                oxygenSeconds = if (mode == GameMode.COSMIC_RUSH) curP.oxygenSeconds ?: 40 else null,
                playerHp = if (resolvedStrategy.isHpMode) curP.playerHp ?: 250 else null,
                opponentHp = if (resolvedStrategy.isHpMode) curP.opponentHp ?: 250 else null
            )
            val nextClass = ModeClassification(
                mode = mode,
                officialModeId = entry.id,
                displayName = entry.displayName,
                categoryGroup = entry.categoryGroup,
                confidencePercent = 100,
                status = ModeConfidenceStatus.CONFIDENT,
                signals = listOf("Override manual"),
                isAmbiguousOverlap = false,
                isManuallyPinned = true,
                autoSwitched = false,
                detectedModifierIds = cleanedMods,
                reasoning = "Dikunci manual oleh pengguna."
            )
            val changed = s.wizardBaselineHash?.let { it != setupSignature(prelim, mode) } ?: false
            s.copy(
                isAutoModePinned = true,
                matchLockPhase = MatchLockPhase.HARD_LOCKED,
                effectiveParams = prelim,
                modeClassification = nextClass,
                pipStrip = if (resolvedStrategy.hasMoveLimit) s.pipStrip else null,
                pipCount = if (resolvedStrategy.hasMoveLimit) s.pipCount else null,
                pipTotal = if (resolvedStrategy.hasMoveLimit) s.pipTotal else null,
                setupChangedInOverlay = changed,
                recommendations = emptyList(),
                primaryRecommendation = null,
                selectedRecommendationRank = 1,
                statusLine = "Mode dikunci manual: ${entry.displayName}",
                manualPinSyncTrigger = System.nanoTime(),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun resetModeToAuto() {
        val nowNano = System.nanoTime()
        _state.update { s ->
            val nextPhase = if (s.isAutoLoadoutPinned) MatchLockPhase.HARD_LOCKED else MatchLockPhase.UNLOCKED
            s.copy(
                isAutoModePinned = false,
                matchLockPhase = nextPhase,
                modeClassification = null,
                wizardBaselineHash = null,
                setupChangedInOverlay = false,
                effectiveParams = s.effectiveParams.copy(selectedOfficialModeId = null),
                manualPinSyncTrigger = nowNano,
                unlockMatchTrigger = if (!s.isAutoLoadoutPinned) nowNano else s.unlockMatchTrigger,
                statusLine = "Deteksi mode kembali ke Auto",
                forceOcrTrigger = nowNano
            )
        }
    }

    fun resetLoadoutToAuto() {
        val nowNano = System.nanoTime()
        _state.update { s ->
            val nextPhase = if (s.isAutoModePinned) MatchLockPhase.HARD_LOCKED else MatchLockPhase.UNLOCKED
            s.copy(
                isAutoLoadoutPinned = false,
                matchLockPhase = nextPhase,
                hudLocks = s.hudLocks.copy(boosterLocked = false),
                loadoutDetection = s.loadoutDetection?.copy(isManuallyPinned = false),
                manualPinSyncTrigger = nowNano,
                unlockMatchTrigger = if (!s.isAutoModePinned) nowNano else s.unlockMatchTrigger,
                statusLine = "Deteksi booster/perk kembali ke Auto",
                forceOcrTrigger = nowNano
            )
        }
    }
}
