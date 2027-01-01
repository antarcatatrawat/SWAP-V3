package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.engine.EvaluationResult
import com.example.engine.MoveRecommendation
import com.example.engine.OracleRegretSummary
import com.example.engine.PairRecommendation
import com.example.engine.PairRecommender
import com.example.engine.RecommendationEngineV2
import com.example.engine.StrategyProfileResolver
import com.example.model.BoardState
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.CellPatchSample
import com.example.model.ColorBlindAssistOption
import com.example.model.LocalDatasetStats
import com.example.model.LocalTrainingDatasetStore
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.LastSetupSnapshot
import com.example.model.ModeCategoryTab
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.MutationLabVariant
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModifierCatalog
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.QuickPreset
import com.example.model.SpecialType
import com.example.model.UserInventoryProfile
import com.example.vision.AutoBoardCalibrator
import com.example.vision.BoardSampler
import com.example.vision.ColorProfileKind
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import com.example.vision.PipReader
import com.example.vision.SampledCellInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.model.ContextualInputKind

enum class ActiveSheet {
    NONE,
    GUIDE,
    CALIBRATION,
    MANUAL,
    PAIR,
    PERMISSIONS,
    AUDIT
}

enum class SetupStep(val stepNumber: Int, val label: String) {
    MODE(1, "1. Mode"),
    MODIFIER(2, "2. Modifier"),
    PAIR(3, "3. Paket")
}

data class SetupWizardState(
    val currentStep: SetupStep = SetupStep.MODE,
    val selectedTab: ModeCategoryTab = ModeCategoryTab.DAILY,
    val modeSearchQuery: String = "",
    val selectedOfficialModeId: String = "pvp_standard",
    val modeConfirmed: Boolean = false,
    val modifierConfirmed: Boolean = false,
    val selectedPair: PairRecommendation? = null,
    val pairConfirmed: Boolean = false,
    val isWizardCollapsed: Boolean = true
) {
    val canStartOverlay: Boolean
        get() = modeConfirmed && modifierConfirmed && pairConfirmed && selectedPair != null
}

data class AdvisorUiState(
    val mode: GameMode = GameMode.PVP_STANDARD,
    val params: EventParameters = EventParameters(selectedOfficialModeId = "pvp_standard"),
    val setupWizard: SetupWizardState = SetupWizardState(),
    val calibration: CalibrationSnapshot = CalibrationSnapshot(),
    val liveState: LiveCaptureState = LiveCaptureState(),
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val guidePage: Int = 0,
    val showCalibrationGridInOverlay: Boolean = false,
    val showFairPlayDialog: Boolean = true,
    val toastMessage: String? = null,
    // Screenshot / freeze-snapshot preview state
    val previewBoard: BoardState? = null,
    val previewDetails: List<SampledCellInfo> = emptyList(),
    val previewProfile: ColorProfileKind = ColorProfileKind.NORMAL,
    val previewEvaluation: EvaluationResult? = null,
    val selectedFreezeCoord: CellCoord? = null,
    val testScreenshotBitmap: Bitmap? = null,
    val testScreenshotStatus: String? = null,
    // Manual board editor state
    val manualBoard: BoardState = defaultStarterManualBoard(),
    val manualBoardUndoStack: List<BoardState> = emptyList(),
    val manualBrushColor: PieceColor = PieceColor.BLUE,
    val manualBrushSpecial: SpecialType? = null,
    val manualBrushErase: Boolean = false,
    val manualBrushBlocker: com.example.model.BlockerState = com.example.model.BlockerState(),
    // PairRecommender state
    val pairFilterOwned: Boolean = false,
    val pairLockedBoosterId: String? = null,
    val pairResults: List<PairRecommendation> = emptyList(),
    val selectedRecommendationRank: Int = 1,
    val datasetStats: LocalDatasetStats = LocalDatasetStats(),
    val auditSummary: CalibrationAuditSummary? = null,
    val auditBenchmarkSummary: OracleRegretSummary? = null,
    val isAuditBenchmarkRunning: Boolean = false
)

private fun expectedGridDimFor(params: EventParameters, superSizedGridSize: Int): Int {
    val isSuperSized = ModifierId.SUPER_SIZED in params.activeModifiers ||
        params.selectedOfficialModeId == "super_sized"
    return if (isSuperSized) superSizedGridSize.coerceIn(8, 9) else 7
}

private fun defaultStarterManualBoard(dim: Int = 7): BoardState {
    val d = dim.coerceIn(7, 9)
    val baseRows = listOf(
        "R B G Y P O R G Y",
        "G Y R B O P G B R",
        "B G B O Y R B O P",
        "O P Y G B O Y R B",
        "Y O R P G Y O B G",
        "P R O B R G P Y O",
        "B Y G R O B R P G",
        "R G O B Y P G R O",
        "Y B P O G R B Y P"
    )
    val grid = baseRows.take(d).joinToString("\n") { row ->
        row.split(" ").take(d).joinToString(" ")
    }
    return BoardState.fromTokens(rows = d, cols = d, tokenGrid = grid, palette = PieceColor.PALETTE_6)
}

class SoloAdvisorViewModel(application: Application) : AndroidViewModel(application) {

    private val store = CalibrationStore(application)
    private val datasetStore = LocalTrainingDatasetStore(application)
    private val onlineCalibrator = OnlineCalibrator()

    private val _uiState = MutableStateFlow(AdvisorUiState())
    val uiState: StateFlow<AdvisorUiState> = _uiState.asStateFlow()

    private var evalJob: Job? = null
    private var wasServiceRunning = false

    init {
        val snap = store.load()
        onlineCalibrator.loadFrom(snap.normalPrototypes, snap.assistPrototypes)
        val savedSetup = snap.lastSetupSnapshot
        val initialEntry = savedSetup?.officialModeId?.let { OfficialModeCatalog.findById(it) }
            ?: OfficialModeCatalog.findById("pvp_standard")
            ?: OfficialModeCatalog.allModes.first()
        val savedPerks = if (savedSetup?.perk1Id != null || savedSetup?.perk2Id != null) {
            savedSetup.perk1Id to savedSetup.perk2Id
        } else null
        val rawInitialParams = EventParameters(
            selectedOfficialModeId = initialEntry.id,
            mutationLabVariant = savedSetup?.mutationLabVariant ?: MutationLabVariant.SOLO,
            soloQuestSubModeId = savedSetup?.soloQuestSubModeId,
            activeModifiers = savedSetup?.modifiers ?: emptySet(),
            activeMutations = savedSetup?.activeMutations ?: emptySet(),
            hotColor = savedSetup?.hotColor,
            energizedColors = savedSetup?.energizedColors ?: emptySet(),
            extraMoveMinMatch = savedSetup?.extraMoveMinMatch ?: 4,
            activeTargetColumn = savedSetup?.activeTargetColumn,
            totalRounds = savedSetup?.totalRounds ?: 5,
            activeBoosterId = savedSetup?.boosterId,
            selectedPerkIds = savedPerks,
            shieldActive = snap.inventory.shieldActive,
            stakesMultiplier = snap.inventory.stakesMultiplier
        )
        val initialParams = sanitizeContextualParams(rawInitialParams, initialEntry, snap.superSizedGridSize)
        val initStrategy = StrategyProfileResolver.resolve(initialEntry.baseEngineMode, initialParams, initialEntry)
        val initialPairs = PairRecommender.recommend(
            mode = initialEntry.baseEngineMode,
            params = initialParams,
            inventory = snap.inventory,
            filterByInventory = snap.inventory.isConfigured,
            officialMode = initialEntry,
            maxResults = 3
        )
        val liveNow = LiveCaptureSessionBus.state.value
        val cfgNow = LiveCaptureSessionBus.config.value
        val useLiveSession = liveNow.isServiceRunning
        val activeEntry = if (useLiveSession) {
            val liveModeId = liveNow.effectiveParams.selectedOfficialModeId ?: cfgNow.params.selectedOfficialModeId
            liveModeId?.let { OfficialModeCatalog.findById(it) } ?: OfficialModeCatalog.defaultEntryFor(cfgNow.mode)
        } else {
            initialEntry
        }
        val activeTab = tabForEntry(activeEntry)
        val activeParams = if (useLiveSession) liveNow.effectiveParams else initialParams
        val activeDim = expectedGridDimFor(activeParams, snap.superSizedGridSize)
        val effectivePaletteSize = if (useLiveSession) cfgNow.paletteSize else initStrategy.paletteSize
        _uiState.update {
            it.copy(
                mode = activeEntry.baseEngineMode,
                params = activeParams,
                setupWizard = SetupWizardState(
                    currentStep = SetupStep.MODE,
                    selectedTab = activeTab,
                    selectedOfficialModeId = activeEntry.id
                ),
                manualBoard = if (activeDim != 7) defaultStarterManualBoard(activeDim) else it.manualBoard,
                calibration = snap.copy(
                    boardRows = activeDim,
                    boardCols = activeDim,
                    paletteSize = effectivePaletteSize
                ),
                showFairPlayDialog = !snap.fairPlayAcknowledged,
                pairFilterOwned = snap.inventory.isConfigured,
                pairResults = initialPairs,
                datasetStats = datasetStore.stats(),
                liveState = liveNow
            )
        }
        if (!useLiveSession) {
            syncConfigToBus(initialEntry.baseEngineMode, initialParams, snap.copy(paletteSize = initStrategy.paletteSize))
        }

        viewModelScope.launch {
            LiveCaptureSessionBus.state.collect { live ->
                val justStopped = wasServiceRunning && !live.isServiceRunning
                wasServiceRunning = live.isServiceRunning
                _uiState.update { cur ->
                    val shouldUpdatePreview = live.lastCapturedBoard != null && cur.selectedFreezeCoord == null
                    val isEditingWizard = !cur.setupWizard.isWizardCollapsed
                    val overlayUnlockedAll = live.isServiceRunning &&
                        !live.isAutoModePinned &&
                        !live.isAutoLoadoutPinned &&
                        live.wizardBaselineHash == null &&
                        cur.setupWizard.canStartOverlay
                    val nextParams = if (justStopped) {
                        cur.params.copy(
                            currentScore = 0,
                            opponentScore = null,
                            playerHp = null,
                            opponentHp = null,
                            turnSecondsRemaining = null,
                            oxygenSeconds = null,
                            currentRound = 1,
                            totalRounds = 5,
                            movesRemaining = null
                        )
                    } else if (live.isServiceRunning && !isEditingWizard) {
                        live.effectiveParams
                    } else {
                        cur.params
                    }
                    val nextWizard = if (justStopped) {
                        cur.setupWizard.copy(
                            currentStep = SetupStep.MODE,
                            modeConfirmed = false,
                            modifierConfirmed = false,
                            selectedPair = null,
                            pairConfirmed = false,
                            isWizardCollapsed = true
                        )
                    } else if (live.isServiceRunning && !isEditingWizard) {
                        val liveModeId = live.effectiveParams.selectedOfficialModeId
                            ?: cur.setupWizard.selectedOfficialModeId
                        val liveEntry = OfficialModeCatalog.findById(liveModeId)
                        val liveTab = liveEntry?.let(::tabForEntry) ?: cur.setupWizard.selectedTab
                        if (overlayUnlockedAll) {
                            cur.setupWizard.copy(
                                currentStep = SetupStep.MODE,
                                selectedTab = liveTab,
                                selectedOfficialModeId = liveEntry?.id ?: cur.setupWizard.selectedOfficialModeId,
                                modeConfirmed = false,
                                modifierConfirmed = false,
                                selectedPair = null,
                                pairConfirmed = false,
                                isWizardCollapsed = true
                            )
                        } else {
                            cur.setupWizard.copy(
                                selectedTab = liveTab,
                                selectedOfficialModeId = liveEntry?.id ?: cur.setupWizard.selectedOfficialModeId
                            )
                        }
                    } else {
                        cur.setupWizard
                    }
                    val nextRank = if (live.isServiceRunning) {
                        val moveCount = (live.lastEvaluation as? EvaluationResult.Recommendations)?.moves?.size ?: 1
                        live.selectedRecommendationRank.coerceIn(1, moveCount.coerceAtLeast(1))
                    } else {
                        cur.selectedRecommendationRank
                    }
                    cur.copy(
                        liveState = live,
                        params = nextParams,
                        setupWizard = nextWizard,
                        selectedRecommendationRank = nextRank,
                        previewBoard = if (shouldUpdatePreview) live.lastCapturedBoard else cur.previewBoard,
                        previewDetails = if (shouldUpdatePreview && live.lastAnalysisDetails.isNotEmpty()) live.lastAnalysisDetails else cur.previewDetails,
                        previewProfile = if (shouldUpdatePreview) live.activeProfile else cur.previewProfile,
                        previewEvaluation = if (shouldUpdatePreview && live.lastEvaluation != null) live.lastEvaluation else cur.previewEvaluation
                    )
                }
            }
        }
        viewModelScope.launch {
            LiveCaptureSessionBus.config.collect { cfg ->
                _uiState.update { cur ->
                    if (!cur.liveState.isServiceRunning) return@update cur
                    val isEditingWizard = !cur.setupWizard.isWizardCollapsed
                    val nextCal = cur.calibration.copy(
                        roiPortrait = cfg.roi,
                        pipStrip = cfg.pipStrip,
                        boardRows = if (isEditingWizard) cur.calibration.boardRows else cfg.rows,
                        boardCols = if (isEditingWizard) cur.calibration.boardCols else cfg.cols,
                        superSizedGridSize = cfg.superSizedGridSize.coerceIn(8, 9),
                        autoTrackRoiEnabled = cfg.autoTrackRoiEnabled
                    )
                    cur.copy(
                        mode = if (isEditingWizard) cur.mode else cfg.mode,
                        calibration = nextCal
                    )
                }
            }
        }
    }

    private fun tabForEntry(entry: com.example.model.OfficialModeEntry): ModeCategoryTab = when {
        entry.isSoloEvent -> ModeCategoryTab.SOLO
        entry.isStudio -> ModeCategoryTab.STUDIO
        entry.isSpecialFormat -> ModeCategoryTab.SPECIAL_FORMAT
        else -> ModeCategoryTab.DAILY
    }

    private fun sanitizeContextualParams(
        params: EventParameters,
        entry: com.example.model.OfficialModeEntry,
        superSizedGridSize: Int
    ): EventParameters {
        val cleanSoloSub = if (entry.id == "solo_quest") params.soloQuestSubModeId else null
        val cleanedMods = entry.overlappingModifierId?.let { params.activeModifiers - it }
            ?: params.activeModifiers
        val withMods = params.copy(
            selectedOfficialModeId = entry.id,
            activeModifiers = cleanedMods,
            soloQuestSubModeId = cleanSoloSub
        )
        val requiredContext = buildSet {
            addAll(entry.contextualInputs)
            cleanedMods.forEach { modId ->
                OfficialModifierCatalog.findById(modId)?.let { addAll(it.contextualInputs) }
            }
        }
        val strategy = StrategyProfileResolver.resolve(entry.baseEngineMode, withMods, entry)
        val activePalette = PieceColor.defaultForSize(strategy.paletteSize)
        val expectedDim = expectedGridDimFor(withMods, superSizedGridSize)
        val safeTotalRounds = withMods.totalRounds.coerceIn(1, 20)
        val needsOxygen = entry.baseEngineMode == GameMode.COSMIC_RUSH ||
            (entry.id == "solo_quest" && cleanSoloSub == "cosmic_rush")
        return withMods.copy(
            hotColor = if (ContextualInputKind.HOT_COLOR in requiredContext && withMods.hotColor in activePalette) {
                withMods.hotColor
            } else null,
            energizedColors = if (ContextualInputKind.ENERGIZED_COLORS in requiredContext) {
                withMods.energizedColors.filter { it in activePalette }.take(2).toSet()
            } else emptySet(),
            extraMoveMinMatch = withMods.extraMoveMinMatch.coerceIn(3, 6),
            activeTargetColumn = if (ContextualInputKind.TARGET_COLUMN in requiredContext) {
                withMods.activeTargetColumn?.takeIf { it in 0 until expectedDim }
            } else null,
            oxygenSeconds = if (needsOxygen) (withMods.oxygenSeconds ?: 40).coerceIn(1, 300) else null,
            playerHp = if (strategy.isHpMode) (withMods.playerHp ?: 250).coerceIn(1, 9999) else null,
            opponentHp = if (strategy.isHpMode) (withMods.opponentHp ?: 250).coerceIn(1, 9999) else null,
            totalRounds = safeTotalRounds,
            currentRound = withMods.currentRound.coerceIn(1, safeTotalRounds)
        )
    }

    private fun syncConfigToBus(
        mode: GameMode,
        params: EventParameters,
        snap: CalibrationSnapshot,
        overrideLockedFields: Boolean = false
    ) {
        val strategy = StrategyProfileResolver.resolve(mode, params)
        val safeSuper = snap.superSizedGridSize.coerceIn(8, 9)
        val expectedDim = expectedGridDimFor(params, safeSuper)
        val effectiveParams = params.copy(
            activeBoosterIsPowerUp = params.activeBoosterId != null &&
                com.example.model.BoosterCatalog.findById(params.activeBoosterId)?.hasPowerUpVersion == true &&
                params.activeBoosterId in snap.inventory.powerUpBoosterIds
        )
        LiveCaptureSessionBus.updateConfig(overrideLockedFields = overrideLockedFields) {
            it.copy(
                mode = mode,
                params = effectiveParams,
                rows = expectedDim,
                cols = expectedDim,
                superSizedGridSize = safeSuper,
                paletteSize = strategy.paletteSize,
                roi = snap.roiPortrait,
                pipStrip = snap.pipStrip,
                assistOption = snap.assistOption,
                killSwitch = snap.killSwitch,
                autoTrackRoiEnabled = snap.autoTrackRoiEnabled,
                overlayMarkerAlpha = snap.overlayMarkerAlpha,
                overlayBarScale = snap.overlayBarScale,
                showBoosterTargetOverlay = snap.showBoosterTargetOverlay,
                powerUpBoosterIds = snap.inventory.powerUpBoosterIds
            )
        }
    }

    fun openSheet(sheet: ActiveSheet) {
        if (sheet == ActiveSheet.PAIR) refreshPairRecommendations()
        if (sheet == ActiveSheet.AUDIT) refreshCalibrationAudit()
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun refreshCalibrationAudit() {
        viewModelScope.launch(Dispatchers.IO) {
            val ds = datasetStore.loadDataset()
            val stats = datasetStore.stats()
            val physics = LiveCaptureSessionBus.state.value.physicsAuditStats
            val summary = CalibrationAuditCalculator.compute(ds, physics)
            _uiState.update { it.copy(auditSummary = summary, datasetStats = stats) }
        }
    }

    fun runQuickAuditBenchmark() {
        if (_uiState.value.isAuditBenchmarkRunning) return
        _uiState.update { it.copy(isAuditBenchmarkRunning = true) }
        viewModelScope.launch(Dispatchers.Default) {
            val result = runCatching { CalibrationAuditCalculator.runQuickOracleBenchmark() }.getOrNull()
            _uiState.update {
                it.copy(
                    auditBenchmarkSummary = result ?: it.auditBenchmarkSummary,
                    isAuditBenchmarkRunning = false,
                    toastMessage = if (result != null) {
                        "Uji cepat engine selesai."
                    } else {
                        "Uji cepat engine gagal dijalankan."
                    }
                )
            }
        }
    }

    fun openGuide(page: Int = 0) {
        _uiState.update { it.copy(activeSheet = ActiveSheet.GUIDE, guidePage = page.coerceIn(0, 3)) }
    }

    fun setGuidePage(page: Int) {
        _uiState.update { it.copy(guidePage = page.coerceIn(0, 3)) }
    }

    fun toggleShowCalibrationGridInOverlay() {
        val next = !_uiState.value.showCalibrationGridInOverlay
        LiveCaptureSessionBus.setShowCalibrationOverlay(next)
        _uiState.update { it.copy(showCalibrationGridInOverlay = next) }
    }

    fun resetControlBarPosition() {
        val next = store.update { it.copy(controlXFrac = 0.72f, controlYFrac = 0.14f) }
        LiveCaptureSessionBus.resetControlPosition()
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Posisi bar kontrol melayang dikembalikan ke kanan atas."
            )
        }
    }

    fun loadSampleBoardDemo() {
        val demoBoard = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B G Y P O R
                G Y B O P G B
                B G B AH:B BM:R O Y
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent(),
            palette = PieceColor.PALETTE_6
        )
        val demoParams = _uiState.value.params.copy(
            movesRemaining = 5,
            movesSource = MoveSource.SETUP,
            currentScore = 240,
            targetScore = 600
        )
        _uiState.update {
            it.copy(
                params = demoParams,
                previewBoard = demoBoard,
                previewDetails = emptyList(),
                selectedFreezeCoord = null,
                activeSheet = ActiveSheet.NONE,
                toastMessage = "Contoh papan 7×7 dimuat. Ketuk sel untuk koreksi atau baca Top 5 di bawah."
            )
        }
        syncConfigToBus(_uiState.value.mode, demoParams, _uiState.value.calibration)
        evaluateBoardAsync(demoBoard)
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun dismissFairPlayDialog() {
        val next = store.update { it.copy(fairPlayAcknowledged = true) }
        _uiState.update { it.copy(calibration = next, showFairPlayDialog = false) }
    }

    fun collapseOnboarding() {
        val next = store.update { it.copy(onboardingCollapsed = !it.onboardingCollapsed) }
        _uiState.update { it.copy(calibration = next) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // ─── Mandatory 3-Step Pre-Match Wizard Actions ───
    fun selectWizardTab(tab: ModeCategoryTab) {
        _uiState.update { it.copy(setupWizard = it.setupWizard.copy(selectedTab = tab)) }
    }

    fun setModeSearchQuery(query: String) {
        _uiState.update { it.copy(setupWizard = it.setupWizard.copy(modeSearchQuery = query)) }
    }

    fun selectOfficialMode(modeId: String) {
        val entry = OfficialModeCatalog.findById(modeId) ?: return
        val cur = _uiState.value
        val cleanedMods = entry.overlappingModifierId?.let { cur.params.activeModifiers - it }
            ?: cur.params.activeModifiers
        val baseMode = entry.baseEngineMode
        val defaultRounds = when {
            ModifierId.FIVE_ROUNDS in cleanedMods -> 5
            ModifierId.FOUR_ROUNDS in cleanedMods -> 4
            ModifierId.SPRINT in cleanedMods || ModifierId.TRICKY_TRIPLES in cleanedMods -> 3
            ModifierId.SUPER_SPRINT in cleanedMods || ModifierId.TRIPLE_SPRINT in cleanedMods -> 2
            entry.id == "match_rumble" -> 3
            entry.id == "win_by_rounds" || entry.id == "rounds_multiplier" -> 4
            else -> cur.params.totalRounds
        }
        val prelimParams = sanitizeContextualParams(
            params = cur.params.copy(
                selectedOfficialModeId = entry.id,
                activeModifiers = cleanedMods,
                totalRounds = defaultRounds,
                currentRound = cur.params.currentRound.coerceIn(1, defaultRounds)
            ),
            entry = entry,
            superSizedGridSize = cur.calibration.superSizedGridSize
        )
        val strategy = StrategyProfileResolver.resolve(baseMode, prelimParams, entry)
        val expectedDim = expectedGridDimFor(prelimParams, cur.calibration.superSizedGridSize)
        val nextSnap = store.update {
            it.copy(
                paletteSize = strategy.paletteSize,
                boardRows = expectedDim,
                boardCols = expectedDim
            )
        }
        val nextManual = if (cur.manualBoard.rows != expectedDim || cur.manualBoard.cols != expectedDim) {
            defaultStarterManualBoard(expectedDim)
        } else cur.manualBoard
        val nextWizard = cur.setupWizard.copy(
            selectedTab = tabForEntry(entry),
            selectedOfficialModeId = entry.id,
            modeConfirmed = false,
            modifierConfirmed = false,
            selectedPair = null,
            pairConfirmed = false,
            isWizardCollapsed = false
        )
        _uiState.update {
            it.copy(
                mode = baseMode,
                params = prelimParams,
                setupWizard = nextWizard,
                calibration = nextSnap,
                manualBoard = nextManual,
                manualBoardUndoStack = if (nextManual !== cur.manualBoard) emptyList() else it.manualBoardUndoStack
            )
        }
        syncConfigToBus(baseMode, prelimParams, nextSnap)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun setMutationLabVariant(variant: MutationLabVariant) {
        val cur = _uiState.value
        val nextParams = cur.params.copy(mutationLabVariant = variant)
        _uiState.update {
            it.copy(
                params = nextParams,
                setupWizard = it.setupWizard.copy(
                    modifierConfirmed = false,
                    selectedPair = null,
                    pairConfirmed = false
                )
            )
        }
        syncConfigToBus(cur.mode, nextParams, cur.calibration)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun setSoloQuestSubMode(subModeId: String?) {
        val cur = _uiState.value
        val nextParams = cur.params.copy(
            soloQuestSubModeId = subModeId,
            oxygenSeconds = if (subModeId == "cosmic_rush") cur.params.oxygenSeconds ?: 40 else null
        )
        _uiState.update {
            it.copy(
                params = nextParams,
                setupWizard = it.setupWizard.copy(
                    modifierConfirmed = false,
                    selectedPair = null,
                    pairConfirmed = false
                )
            )
        }
        syncConfigToBus(cur.mode, nextParams, cur.calibration)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun confirmModeStep() {
        val cur = _uiState.value
        _uiState.update {
            it.copy(
                setupWizard = it.setupWizard.copy(
                    modeConfirmed = true,
                    currentStep = SetupStep.MODIFIER,
                    isWizardCollapsed = false
                )
            )
        }
        syncConfigToBus(cur.mode, cur.params, cur.calibration)
        refreshPairRecommendations()
    }

    fun toggleWizardModifier(mod: ModifierId) {
        val cur = _uiState.value
        val entry = OfficialModeCatalog.findById(cur.setupWizard.selectedOfficialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(cur.mode)
        if (mod == entry.overlappingModifierId) {
            _uiState.update {
                it.copy(toastMessage = "${mod.displayName} sudah aktif otomatis oleh Mode ${entry.displayName}.")
            }
            return
        }
        val nextMods = OfficialModifierCatalog.applyModifierToggle(
            current = cur.params.activeModifiers,
            toggled = mod,
            overlappingModeModifier = entry.overlappingModifierId
        )
        if (nextMods == cur.params.activeModifiers && mod !in cur.params.activeModifiers) {
            _uiState.update {
                it.copy(toastMessage = "Maksimal 3 modifier tambahan aktif sekaligus.")
            }
            return
        }
        applyModifiersAndInvalidate(cur, nextMods, entry)
    }

    fun confirmNoModifiers() {
        val cur = _uiState.value
        val entry = OfficialModeCatalog.findById(cur.setupWizard.selectedOfficialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(cur.mode)
        val defaultRounds = when (entry.id) {
            "match_rumble" -> 3
            "win_by_rounds", "rounds_multiplier" -> 4
            else -> 5
        }
        val nextParams = sanitizeContextualParams(
            params = cur.params.copy(
                activeModifiers = emptySet(),
                totalRounds = defaultRounds,
                currentRound = cur.params.currentRound.coerceIn(1, defaultRounds)
            ),
            entry = entry,
            superSizedGridSize = cur.calibration.superSizedGridSize
        )
        val strategy = StrategyProfileResolver.resolve(cur.mode, nextParams, entry)
        val expectedDim = expectedGridDimFor(nextParams, cur.calibration.superSizedGridSize)
        val nextSnap = store.update {
            it.copy(
                paletteSize = strategy.paletteSize,
                boardRows = expectedDim,
                boardCols = expectedDim
            )
        }
        val nextManual = if (cur.manualBoard.rows != expectedDim || cur.manualBoard.cols != expectedDim) {
            defaultStarterManualBoard(expectedDim)
        } else cur.manualBoard
        _uiState.update {
            it.copy(
                params = nextParams,
                calibration = nextSnap,
                manualBoard = nextManual,
                manualBoardUndoStack = if (nextManual !== cur.manualBoard) emptyList() else it.manualBoardUndoStack,
                setupWizard = it.setupWizard.copy(
                    modeConfirmed = true,
                    modifierConfirmed = true,
                    currentStep = SetupStep.PAIR,
                    selectedPair = null,
                    pairConfirmed = false,
                    isWizardCollapsed = false
                )
            )
        }
        syncConfigToBus(cur.mode, nextParams, nextSnap)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun confirmModifierStep() {
        val cur = _uiState.value
        _uiState.update {
            it.copy(
                setupWizard = it.setupWizard.copy(
                    modeConfirmed = true,
                    modifierConfirmed = true,
                    currentStep = SetupStep.PAIR,
                    selectedPair = null,
                    pairConfirmed = false,
                    isWizardCollapsed = false
                )
            )
        }
        syncConfigToBus(cur.mode, cur.params, cur.calibration)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun selectWizardPair(pair: PairRecommendation) {
        val cur = _uiState.value
        val nextParams = cur.params.copy(
            activeBoosterId = pair.booster.id,
            selectedPerkIds = pair.perk1.id to pair.perk2.id
        )
        val savedSnapshot = LastSetupSnapshot(
            officialModeId = cur.setupWizard.selectedOfficialModeId,
            modifiers = nextParams.activeModifiers,
            boosterId = pair.booster.id,
            perk1Id = pair.perk1.id,
            perk2Id = pair.perk2.id,
            hotColor = nextParams.hotColor,
            energizedColors = nextParams.energizedColors,
            extraMoveMinMatch = nextParams.extraMoveMinMatch,
            activeTargetColumn = nextParams.activeTargetColumn,
            activeMutations = nextParams.activeMutations,
            totalRounds = nextParams.totalRounds,
            mutationLabVariant = nextParams.mutationLabVariant,
            soloQuestSubModeId = nextParams.soloQuestSubModeId
        )
        val nextSnap = store.update { it.copy(lastSetupSnapshot = savedSnapshot) }
        _uiState.update {
            it.copy(
                params = nextParams,
                calibration = nextSnap,
                setupWizard = it.setupWizard.copy(
                    modeConfirmed = true,
                    modifierConfirmed = true,
                    selectedPair = pair,
                    pairConfirmed = true,
                    isWizardCollapsed = true
                ),
                toastMessage = "Setup dikonfirmasi (${pair.booster.name}). Terkunci penuh saat overlay berjalan."
            )
        }
        syncConfigToBus(cur.mode, nextParams, nextSnap, overrideLockedFields = true)
        LiveCaptureSessionBus.lockWizardBaseline(cur.mode, nextParams)
        reEvaluateCurrentPreview()
    }

    fun applyLastSetupSnapshot() {
        val cur = _uiState.value
        val saved = cur.calibration.lastSetupSnapshot ?: return
        val entry = OfficialModeCatalog.findById(saved.officialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(cur.mode)
        val tab = tabForEntry(entry)
        val cleanedMods = entry.overlappingModifierId?.let { saved.modifiers - it } ?: saved.modifiers
        val savedPerks = if (saved.perk1Id != null || saved.perk2Id != null) {
            saved.perk1Id to saved.perk2Id
        } else null
        val restoredRounds = saved.totalRounds ?: when {
            ModifierId.FIVE_ROUNDS in cleanedMods -> 5
            ModifierId.FOUR_ROUNDS in cleanedMods -> 4
            ModifierId.SPRINT in cleanedMods || ModifierId.TRICKY_TRIPLES in cleanedMods -> 3
            ModifierId.SUPER_SPRINT in cleanedMods || ModifierId.TRIPLE_SPRINT in cleanedMods -> 2
            entry.id == "match_rumble" -> 3
            entry.id == "win_by_rounds" || entry.id == "rounds_multiplier" -> 4
            else -> cur.params.totalRounds
        }
        val nextParams = sanitizeContextualParams(
            params = cur.params.copy(
                selectedOfficialModeId = entry.id,
                mutationLabVariant = saved.mutationLabVariant,
                soloQuestSubModeId = saved.soloQuestSubModeId,
                activeModifiers = cleanedMods,
                activeMutations = saved.activeMutations,
                hotColor = saved.hotColor,
                energizedColors = saved.energizedColors,
                extraMoveMinMatch = saved.extraMoveMinMatch,
                activeTargetColumn = saved.activeTargetColumn,
                totalRounds = restoredRounds,
                activeBoosterId = saved.boosterId,
                selectedPerkIds = savedPerks
            ),
            entry = entry,
            superSizedGridSize = cur.calibration.superSizedGridSize
        )
        val strategy = StrategyProfileResolver.resolve(entry.baseEngineMode, nextParams, entry)
        val expectedDim = expectedGridDimFor(nextParams, cur.calibration.superSizedGridSize)
        val nextSnap = store.update {
            it.copy(
                paletteSize = strategy.paletteSize,
                boardRows = expectedDim,
                boardCols = expectedDim
            )
        }
        val nextManual = if (cur.manualBoard.rows != expectedDim || cur.manualBoard.cols != expectedDim) {
            defaultStarterManualBoard(expectedDim)
        } else cur.manualBoard
        val pairs = PairRecommender.recommend(
            mode = entry.baseEngineMode,
            params = nextParams,
            inventory = nextSnap.inventory,
            filterByInventory = cur.pairFilterOwned,
            lockedBoosterId = cur.pairLockedBoosterId,
            maxResults = 3,
            officialMode = entry
        )
        val matchingPair = pairs.firstOrNull { pair ->
            pair.booster.id == nextParams.activeBoosterId &&
                nextParams.selectedPerkIds?.let { (p1, p2) ->
                    pair.perk1.id == p1 && pair.perk2.id == p2
                } == true
        }
        _uiState.update {
            it.copy(
                mode = entry.baseEngineMode,
                params = nextParams,
                calibration = nextSnap,
                manualBoard = nextManual,
                manualBoardUndoStack = if (nextManual !== cur.manualBoard) emptyList() else it.manualBoardUndoStack,
                pairResults = pairs,
                setupWizard = SetupWizardState(
                    currentStep = SetupStep.PAIR,
                    selectedTab = tab,
                    selectedOfficialModeId = entry.id,
                    modeConfirmed = true,
                    modifierConfirmed = true,
                    selectedPair = matchingPair,
                    pairConfirmed = false,
                    isWizardCollapsed = false
                ),
                toastMessage = "Setup terakhir dimuat (${entry.displayName}). Konfirmasi paket di Langkah 3."
            )
        }
        syncConfigToBus(entry.baseEngineMode, nextParams, nextSnap)
        reEvaluateCurrentPreview()
    }

    fun jumpToWizardStep(step: SetupStep) {
        val cur = _uiState.value
        val wiz = cur.setupWizard
        val allowed = when (step) {
            SetupStep.MODE -> true
            SetupStep.MODIFIER -> wiz.modeConfirmed
            SetupStep.PAIR -> wiz.modeConfirmed && wiz.modifierConfirmed
        }
        if (!allowed) {
            _uiState.update {
                it.copy(toastMessage = "Konfirmasi langkah sebelumnya terlebih dahulu.")
            }
            return
        }
        if (step == SetupStep.PAIR) refreshPairRecommendations()
        _uiState.update {
            it.copy(
                setupWizard = wiz.copy(
                    currentStep = step,
                    isWizardCollapsed = false
                )
            )
        }
    }

    fun toggleWizardExpanded() {
        _uiState.update {
            it.copy(setupWizard = it.setupWizard.copy(isWizardCollapsed = !it.setupWizard.isWizardCollapsed))
        }
    }

    fun resetManualSetupToAuto() {
        LiveCaptureSessionBus.resetModeToAuto()
        LiveCaptureSessionBus.resetLoadoutToAuto()
        _uiState.update {
            it.copy(
                setupWizard = it.setupWizard.copy(
                    currentStep = SetupStep.MODE,
                    modeConfirmed = false,
                    modifierConfirmed = false,
                    selectedPair = null,
                    pairConfirmed = false,
                    isWizardCollapsed = true
                ),
                toastMessage = "Kunci setup manual dilepas — kembali ke deteksi otomatis."
            )
        }
    }

    private fun applyModifiersAndInvalidate(
        cur: AdvisorUiState,
        nextMods: Set<ModifierId>,
        entry: com.example.model.OfficialModeEntry
    ) {
        val nextRounds = when {
            ModifierId.FIVE_ROUNDS in nextMods -> 5
            ModifierId.FOUR_ROUNDS in nextMods -> 4
            ModifierId.SPRINT in nextMods || ModifierId.TRICKY_TRIPLES in nextMods -> 3
            ModifierId.SUPER_SPRINT in nextMods || ModifierId.TRIPLE_SPRINT in nextMods -> 2
            else -> cur.params.totalRounds
        }
        val nextParams = sanitizeContextualParams(
            params = cur.params.copy(
                activeModifiers = nextMods,
                totalRounds = nextRounds,
                currentRound = cur.params.currentRound.coerceIn(1, nextRounds)
            ),
            entry = entry,
            superSizedGridSize = cur.calibration.superSizedGridSize
        )
        val strategy = StrategyProfileResolver.resolve(cur.mode, nextParams, entry)
        val expectedDim = expectedGridDimFor(nextParams, cur.calibration.superSizedGridSize)
        val nextSnap = store.update {
            it.copy(
                paletteSize = strategy.paletteSize,
                boardRows = expectedDim,
                boardCols = expectedDim
            )
        }
        val nextManual = if (cur.manualBoard.rows != expectedDim || cur.manualBoard.cols != expectedDim) {
            defaultStarterManualBoard(expectedDim)
        } else cur.manualBoard
        _uiState.update {
            it.copy(
                params = nextParams,
                calibration = nextSnap,
                manualBoard = nextManual,
                manualBoardUndoStack = if (nextManual !== cur.manualBoard) emptyList() else it.manualBoardUndoStack,
                setupWizard = it.setupWizard.copy(
                    modifierConfirmed = false,
                    selectedPair = null,
                    pairConfirmed = false
                )
            )
        }
        syncConfigToBus(cur.mode, nextParams, nextSnap)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun toggleMutation(mutation: PermanentMutation) {
        val cur = _uiState.value
        val nextSet = if (mutation in cur.params.activeMutations) {
            cur.params.activeMutations - mutation
        } else {
            cur.params.activeMutations + mutation
        }
        val nextParams = cur.params.copy(activeMutations = nextSet)
        _uiState.update {
            it.copy(
                params = nextParams,
                setupWizard = it.setupWizard.copy(selectedPair = null, pairConfirmed = false)
            )
        }
        syncConfigToBus(cur.mode, nextParams, cur.calibration)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun updateParams(transform: (EventParameters) -> EventParameters) {
        val cur = _uiState.value
        val prev = cur.params
        val nextParams = transform(prev)
        val strategy = StrategyProfileResolver.resolve(cur.mode, nextParams)
        val physicalChanged = nextParams.physicalModifierHash() != prev.physicalModifierHash()
        _uiState.update {
            it.copy(
                params = nextParams,
                setupWizard = if (physicalChanged) {
                    it.setupWizard.copy(selectedPair = null, pairConfirmed = false)
                } else {
                    it.setupWizard
                }
            )
        }
        syncConfigToBus(
            mode = cur.mode,
            params = nextParams,
            snap = cur.calibration.copy(paletteSize = strategy.paletteSize),
            overrideLockedFields = true
        )
        if (cur.liveState.isServiceRunning) {
            LiveCaptureSessionBus.applyManualHudLocks(
                scoreLocked = nextParams.currentScore != prev.currentScore,
                targetLocked = nextParams.targetScore != prev.targetScore,
                opponentScoreLocked = nextParams.opponentScore != prev.opponentScore,
                hpLocked = nextParams.playerHp != prev.playerHp || nextParams.opponentHp != prev.opponentHp,
                timerLocked = nextParams.turnSecondsRemaining != prev.turnSecondsRemaining ||
                    nextParams.oxygenSeconds != prev.oxygenSeconds,
                movesLocked = nextParams.movesRemaining != prev.movesRemaining,
                boosterLocked = nextParams.isBoosterReady != prev.isBoosterReady
            )
            if (nextParams.activeBoosterId != prev.activeBoosterId || nextParams.selectedPerkIds != prev.selectedPerkIds) {
                LiveCaptureSessionBus.pinManualLoadout(
                    boosterId = nextParams.activeBoosterId,
                    perk1Id = nextParams.selectedPerkIds?.first,
                    perk2Id = nextParams.selectedPerkIds?.second
                )
            }
        }
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun selectRecommendationRank(rank: Int) {
        LiveCaptureSessionBus.selectRecommendationRank(rank)
        _uiState.update { it.copy(selectedRecommendationRank = rank) }
    }

    fun setAssistOption(option: ColorBlindAssistOption) {
        val next = store.update { it.copy(assistOption = option) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
    }

    fun updateKillSwitch(transform: (KillSwitchConfig) -> KillSwitchConfig) {
        val next = store.update { it.copy(killSwitch = transform(it.killSwitch)) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        reEvaluateCurrentPreview()
    }

    fun updateOverlayAppearance(
        markerAlpha: Float? = null,
        barScale: Float? = null,
        showBoosterTarget: Boolean? = null
    ) {
        val next = store.update { cur ->
            cur.copy(
                overlayMarkerAlpha = (markerAlpha ?: cur.overlayMarkerAlpha).coerceIn(0.30f, 1.0f),
                overlayBarScale = (barScale ?: cur.overlayBarScale).coerceIn(0.85f, 1.25f),
                showBoosterTargetOverlay = showBoosterTarget ?: cur.showBoosterTargetOverlay
            )
        }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
    }

    fun saveCurrentAsQuickPreset(label: String) {
        val clean = label.trim().take(28)
        if (clean.isEmpty()) return
        val cur = _uiState.value
        val modeId = cur.params.selectedOfficialModeId
            ?: OfficialModeCatalog.defaultEntryFor(cur.mode).id
        val dim = expectedGridDimFor(cur.params, cur.calibration.superSizedGridSize)
        val existing = cur.calibration.quickPresets.firstOrNull { it.label.equals(clean, ignoreCase = true) }
        val preset = QuickPreset(
            id = existing?.id ?: "usr_${System.currentTimeMillis()}",
            label = clean,
            officialModeId = modeId,
            boosterId = cur.params.activeBoosterId,
            perk1Id = cur.params.selectedPerkIds?.first,
            perk2Id = cur.params.selectedPerkIds?.second,
            gridDim = dim,
            modifiers = cur.params.activeModifiers,
            hotColor = cur.params.hotColor,
            totalRounds = cur.params.totalRounds,
            mutationLabVariant = cur.params.mutationLabVariant,
            soloQuestSubModeId = cur.params.soloQuestSubModeId,
            energizedColors = cur.params.energizedColors,
            extraMoveMinMatch = cur.params.extraMoveMinMatch
        )
        val next = store.update { snap ->
            val deduped = snap.quickPresets.filterNot { it.label.equals(clean, ignoreCase = true) }
            snap.copy(quickPresets = (listOf(preset) + deduped).take(com.example.model.CalibrationJsonCodec.MAX_QUICK_PRESETS))
        }
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = if (existing != null) "Preset '$clean' diperbarui" else "Preset '$clean' disimpan"
            )
        }
    }

    fun applyQuickPreset(preset: QuickPreset) {
        val entry = OfficialModeCatalog.findById(preset.officialModeId) ?: return
        val cur = _uiState.value
        val cleanedMods = entry.overlappingModifierId?.let { preset.modifiers - it } ?: preset.modifiers
        val isSuperSized = entry.id == "super_sized" || ModifierId.SUPER_SIZED in cleanedMods
        val targetDim = if (isSuperSized) preset.gridDim.coerceIn(8, 9) else 7
        val nextSuper = if (isSuperSized) targetDim else cur.calibration.superSizedGridSize
        val nextRounds = preset.totalRounds?.coerceIn(1, 20) ?: when {
            ModifierId.FIVE_ROUNDS in cleanedMods -> 5
            ModifierId.FOUR_ROUNDS in cleanedMods -> 4
            ModifierId.SPRINT in cleanedMods || ModifierId.TRICKY_TRIPLES in cleanedMods -> 3
            ModifierId.SUPER_SPRINT in cleanedMods || ModifierId.TRIPLE_SPRINT in cleanedMods -> 2
            entry.id == "win_by_rounds" || entry.id == "rounds_multiplier" -> 4
            else -> cur.params.totalRounds
        }
        val nextParams = cur.params.copy(
            selectedOfficialModeId = entry.id,
            activeModifiers = cleanedMods,
            activeBoosterId = preset.boosterId,
            isBoosterReady = false,
            selectedPerkIds = if (preset.perk1Id != null || preset.perk2Id != null) {
                preset.perk1Id to preset.perk2Id
            } else null,
            perk1Available = true,
            perk2Available = true,
            hotColor = preset.hotColor,
            energizedColors = preset.energizedColors,
            extraMoveMinMatch = preset.extraMoveMinMatch.coerceIn(3, 6),
            mutationLabVariant = preset.mutationLabVariant,
            soloQuestSubModeId = preset.soloQuestSubModeId,
            oxygenSeconds = if (entry.baseEngineMode == GameMode.COSMIC_RUSH || preset.soloQuestSubModeId == "cosmic_rush") {
                cur.params.oxygenSeconds ?: 40
            } else null,
            playerHp = if (entry.isHpMode || ModifierId.KNOCKOUT in cleanedMods) cur.params.playerHp ?: 250 else null,
            opponentHp = if (entry.isHpMode || ModifierId.KNOCKOUT in cleanedMods) cur.params.opponentHp ?: 250 else null,
            totalRounds = nextRounds,
            currentRound = cur.params.currentRound.coerceIn(1, nextRounds)
        )
        val strategy = StrategyProfileResolver.resolve(entry.baseEngineMode, nextParams, entry)
        val nextSnap = store.update { snap ->
            snap.copy(
                superSizedGridSize = nextSuper,
                boardRows = targetDim,
                boardCols = targetDim,
                paletteSize = strategy.paletteSize
            )
        }
        val wizardTab = when {
            entry.isSoloEvent -> ModeCategoryTab.SOLO
            entry.isStudio -> ModeCategoryTab.STUDIO
            entry.isSpecialFormat -> ModeCategoryTab.SPECIAL_FORMAT
            else -> ModeCategoryTab.DAILY
        }
        val nextManual = if (cur.manualBoard.rows != targetDim || cur.manualBoard.cols != targetDim) {
            defaultStarterManualBoard(targetDim)
        } else cur.manualBoard
        _uiState.update {
            it.copy(
                mode = entry.baseEngineMode,
                params = nextParams,
                calibration = nextSnap,
                setupWizard = it.setupWizard.copy(
                    selectedTab = wizardTab,
                    selectedOfficialModeId = entry.id,
                    modeConfirmed = true,
                    modifierConfirmed = true,
                    selectedPair = null,
                    pairConfirmed = false
                ),
                manualBoard = nextManual,
                manualBoardUndoStack = if (nextManual !== cur.manualBoard) emptyList() else it.manualBoardUndoStack,
                toastMessage = "Preset '${preset.label}' diterapkan"
            )
        }
        syncConfigToBus(entry.baseEngineMode, nextParams, nextSnap)
        if (LiveCaptureSessionBus.state.value.isServiceRunning) {
            LiveCaptureSessionBus.pinManualMode(entry.baseEngineMode, entry.id)
            if (preset.boosterId != null || preset.perk1Id != null || preset.perk2Id != null) {
                LiveCaptureSessionBus.pinManualLoadout(preset.boosterId, preset.perk1Id, preset.perk2Id)
            }
        }
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun deleteQuickPreset(id: String) {
        val next = store.update { snap ->
            snap.copy(quickPresets = snap.quickPresets.filterNot { it.id == id })
        }
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Preset dihapus"
            )
        }
    }

    fun updateRoi(roi: NormalizedRoi) {
        val clamped = roi.clamped()
        val next = store.update { it.copy(roiPortrait = clamped, autoTrackRoiEnabled = false) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        LiveCaptureSessionBus.updateState {
            it.copy(
                roi = clamped,
                roiTrackingStatus = com.example.vision.RoiTrackingStatus.MANUAL,
                roiReason = "Digeser manual (otomatis dijeda)"
            )
        }
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
    }

    fun setAutoTrackRoi(enabled: Boolean) {
        val next = store.update { it.copy(autoTrackRoiEnabled = enabled) }
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = if (enabled) "Pelacakan ROI otomatis diaktifkan" else "Pelacakan ROI otomatis dijeda (Manual)"
            )
        }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        LiveCaptureSessionBus.setAutoTrackRoi(enabled)
    }

    fun resumeAutoTrackRoi() {
        val next = store.update { it.copy(autoTrackRoiEnabled = true) }
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Reset ke pelacakan ROI otomatis — memindai ulang papan..."
            )
        }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        LiveCaptureSessionBus.requestRecalibrate()
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = true) }
    }

    fun updatePipStrip(strip: NormalizedPipStrip?) {
        val clamped = strip?.clamped()
        val next = store.update { it.copy(pipStrip = clamped) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
    }

    fun updateSuperSizedGridSize(size: Int) {
        val s = if (size >= 9) 9 else 8
        val cur = _uiState.value
        val expectedDim = expectedGridDimFor(cur.params, s)
        val next = store.update {
            it.copy(
                superSizedGridSize = s,
                boardRows = expectedDim,
                boardCols = expectedDim
            )
        }
        val nextManual = if (cur.manualBoard.rows != expectedDim || cur.manualBoard.cols != expectedDim) {
            defaultStarterManualBoard(expectedDim)
        } else cur.manualBoard
        _uiState.update {
            it.copy(
                calibration = next,
                manualBoard = nextManual,
                toastMessage = "Ukuran grid Super Sized diatur ke ${s}×$s"
            )
        }
        syncConfigToBus(cur.mode, cur.params, next)
        cur.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
            ?: reEvaluateCurrentPreview()
    }

    // ─── Photo Picker Screenshot Test Pipeline (no storage permission) ───
    fun loadTestScreenshot(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(testScreenshotStatus = "Memuat screenshot...") }
            val decoded = withContext(Dispatchers.IO) { decodeScaledBitmap(uri, maxWidth = 900) }
            if (decoded == null) {
                _uiState.update {
                    it.copy(
                        testScreenshotStatus = "Gagal membuka gambar",
                        toastMessage = "Gambar tidak dapat dibaca"
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(testScreenshotBitmap = decoded, selectedFreezeCoord = null) }
            runAnalysisOnBitmap(decoded, autoLocate = true)
        }
    }

    private fun decodeScaledBitmap(uri: Uri, maxWidth: Int): Bitmap? = runCatching {
        val resolver = getApplication<Application>().contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@runCatching null
        val maxHeight = maxWidth * 3
        var sample = 1
        while (boundsOpts.outWidth / sample > maxWidth || boundsOpts.outHeight / sample > maxHeight) {
            sample *= 2
        }
        val loadOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, loadOpts) }
    }.onFailure {
        Log.e(TAG, "Gagal decode screenshot URI", it)
    }.getOrNull()

    fun runAnalysisOnBitmap(bitmap: Bitmap, autoLocate: Boolean) {
        evalJob?.cancel()
        evalJob = viewModelScope.launch(Dispatchers.Default) {
            val cur = _uiState.value
            val w = bitmap.width
            val h = bitmap.height
            val pixels = IntArray(w * h)
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

            val strategy = StrategyProfileResolver.resolve(cur.mode, cur.params)
            val palette = PieceColor.defaultForSize(strategy.paletteSize)
            val expectedGridDim = expectedGridDimFor(cur.params, cur.calibration.superSizedGridSize)
            var roi = cur.calibration.roiPortrait
            val rows = expectedGridDim
            val cols = expectedGridDim
            var statusNote: String

            if (autoLocate) {
                val cal = AutoBoardCalibrator.calibrate(
                    pixels,
                    w,
                    h,
                    allowGridEstimation = false,
                    expectedGridDim = expectedGridDim,
                    activePalette = palette
                )
                if (cal.found && cal.roi != null) {
                    roi = cal.roi
                    statusNote = "${cal.reason} • Keyakinan ${cal.confidence}%"
                } else {
                    statusNote = "${cal.reason} (pakai ROI saat ini)"
                }
            } else {
                statusNote = "Dianalisis dengan ROI manual (${rows}×${cols})"
            }

            var strip = if (strategy.hasMoveLimit) cur.calibration.pipStrip else null
            if (autoLocate && strategy.hasMoveLimit && strip == null) {
                strip = PipReader.autoLocateStrip(pixels, w, h, roi)
            }
            val pipReading = if (strategy.hasMoveLimit) {
                strip?.let { PipReader.readStrip(pixels, w, h, it) }
            } else null

            val analysis = BoardSampler.analyzeGrid(
                argbPixels = pixels,
                imageWidth = w,
                imageHeight = h,
                roi = roi,
                rows = rows,
                cols = cols,
                activePalette = palette,
                normalPrototypes = onlineCalibrator.normalPrototypes(),
                assistPrototypes = onlineCalibrator.assistPrototypes(),
                assistOption = cur.calibration.assistOption,
                currentProfile = cur.previewProfile,
                enableSpecialDetector = cur.calibration.killSwitch.enableSpecialDetector,
                detectMushrooms = strategy.mushroomsEnabled,
                enableSpecialCrossCheck = cur.calibration.killSwitch.enableSpecialCrossCheck
            )

            val nextParams = if (strategy.hasMoveLimit && pipReading != null && pipReading.confidence >= 0.65f) {
                cur.params.copy(movesRemaining = pipReading.filledCount, movesSource = MoveSource.PIPS)
            } else {
                cur.params
            }

            val evalParams = nextParams.copy(
                activeBoosterIsPowerUp = nextParams.activeBoosterId != null &&
                    com.example.model.BoosterCatalog.findById(nextParams.activeBoosterId)?.hasPowerUpVersion == true &&
                    nextParams.activeBoosterId in cur.calibration.inventory.powerUpBoosterIds
            )
            val eval = RecommendationEngineV2.evaluate(
                board = analysis.board,
                mode = cur.mode,
                params = evalParams,
                killSwitch = cur.calibration.killSwitch,
                thermalLevel = cur.liveState.thermalLevel
            )

            val updatedCal = if (autoLocate) {
                store.update {
                    it.copy(
                        roiPortrait = roi,
                        pipStrip = if (strategy.hasMoveLimit) strip else it.pipStrip,
                        boardRows = rows,
                        boardCols = cols
                    )
                }.also { syncConfigToBus(cur.mode, nextParams, it) }
            } else {
                cur.calibration
            }

            val clampedRank = ((eval as? EvaluationResult.Recommendations)?.moves?.size ?: 1).coerceAtLeast(1)
            val pipInfo = pipReading?.let { " • Titik ${it.filledCount}/${it.totalSlots}" } ?: ""
            _uiState.update {
                it.copy(
                    calibration = updatedCal,
                    params = nextParams,
                    previewBoard = analysis.board,
                    previewDetails = analysis.cellDetails,
                    previewProfile = analysis.detectedProfile,
                    previewEvaluation = eval,
                    selectedRecommendationRank = it.selectedRecommendationRank.coerceIn(1, clampedRank),
                    testScreenshotStatus = "$statusNote$pipInfo • Profil: ${analysis.detectedProfile.displayName}"
                )
            }
        }
    }

    // ─── Freeze-Snapshot Cell Correction ───
    fun selectCellToCorrect(coord: CellCoord?) {
        _uiState.update { it.copy(selectedFreezeCoord = coord) }
    }

    fun applyCellCorrection(coord: CellCoord, correctedColor: PieceColor) {
        val cur = _uiState.value
        val board = cur.previewBoard ?: return
        val detail = cur.previewDetails.firstOrNull { it.coord == coord }
        val existingCell = board.cellAt(coord.row, coord.col)
        val correctedCell = when (existingCell) {
            is CellContent.SpecialPiece -> existingCell.copy(
                baseColor = correctedColor,
                confidence = 1f,
                uncertainKind = false
            )
            is CellContent.ColorPiece -> existingCell.copy(
                color = correctedColor,
                confidence = 1f,
                uncertainKind = false
            )
            else -> CellContent.ColorPiece(correctedColor, confidence = 1f)
        }
        val updatedBoard = board.withCell(coord.row, coord.col, correctedCell)

        var updatedCal = cur.calibration
        var nextStats = cur.datasetStats
        if (detail != null) {
            onlineCalibrator.learnFromUserCorrection(cur.previewProfile, correctedColor, detail.wbCorrectedHsv)
            updatedCal = store.update {
                it.copy(
                    normalPrototypes = onlineCalibrator.normalPrototypes(),
                    assistPrototypes = onlineCalibrator.assistPrototypes(),
                    manualCorrectedNormal = onlineCalibrator.manualCorrectedNormalColors(),
                    manualCorrectedAssist = onlineCalibrator.manualCorrectedAssistColors()
                )
            }
            if (updatedCal.optInLocalDatasetLogging) {
                val predColor = when (val c = detail.content) {
                    is CellContent.ColorPiece -> c.color
                    is CellContent.SpecialPiece -> c.baseColor
                    else -> null
                }
                val saved = datasetStore.recordCellCorrection(
                    sample = CellPatchSample(
                        timestampMs = System.currentTimeMillis(),
                        profile = cur.previewProfile.name,
                        row = coord.row,
                        col = coord.col,
                        rows = board.rows,
                        cols = board.cols,
                        rawHsv = detail.sampledHsv,
                        wbCorrectedHsv = detail.wbCorrectedHsv,
                        patchLab = com.example.vision.HsvClassifier.hsvToLab(detail.wbCorrectedHsv),
                        predictedColor = predColor,
                        predictedConfidence = detail.confidence,
                        secondMargin = detail.secondMargin,
                        correctedColor = correctedColor
                    ),
                    optInEnabled = true
                )
                if (saved) nextStats = datasetStore.stats()
            }
            LiveCaptureSessionBus.notifyCalibrationChanged()
        }

        _uiState.update {
            it.copy(
                calibration = updatedCal,
                previewBoard = updatedBoard,
                selectedFreezeCoord = null,
                datasetStats = nextStats,
                toastMessage = "Sel ${coord.label()} dikoreksi ke ${correctedColor.displayName} & dilatih"
            )
        }
        evaluateBoardAsync(updatedBoard)
    }

    // ─── Manual Board Editor ───
    fun setManualBrushColor(color: PieceColor) {
        _uiState.update { it.copy(manualBrushColor = color, manualBrushSpecial = null, manualBrushErase = false) }
    }

    fun setManualBrushSpecial(special: SpecialType?) {
        _uiState.update { it.copy(manualBrushSpecial = special, manualBrushErase = false) }
    }

    fun setManualBrushErase() {
        _uiState.update { it.copy(manualBrushErase = true, manualBrushSpecial = null) }
    }

    fun toggleManualBrushBlocker(kind: String) {
        _uiState.update { st ->
            val cur = st.manualBrushBlocker
            val next = when (kind) {
                "frozen" -> cur.copy(frozen = !cur.frozen)
                "locked" -> cur.copy(locked = !cur.locked)
                "covered" -> cur.copy(covered = !cur.covered)
                "counter" -> {
                    val nextCounter = when (cur.counter) {
                        null -> 1
                        1 -> 2
                        2 -> 3
                        else -> null
                    }
                    cur.copy(counter = nextCounter)
                }
                "clear" -> com.example.model.BlockerState()
                else -> cur
            }
            st.copy(manualBrushBlocker = next, manualBrushErase = false)
        }
    }

    fun resetManualBoard() {
        val cur = _uiState.value
        val dim = expectedGridDimFor(cur.params, cur.calibration.superSizedGridSize)
        _uiState.update {
            it.copy(
                manualBoardUndoStack = (it.manualBoardUndoStack + it.manualBoard).takeLast(20),
                manualBoard = defaultStarterManualBoard(dim),
                toastMessage = "Papan manual dikembalikan ke pola awal (${dim}×${dim})"
            )
        }
    }

    fun paintManualCell(coord: CellCoord) {
        val cur = _uiState.value
        val content = when {
            cur.manualBrushErase -> CellContent.Unknown
            cur.manualBrushSpecial != null -> CellContent.SpecialPiece(
                type = cur.manualBrushSpecial,
                baseColor = cur.manualBrushColor,
                blocker = cur.manualBrushBlocker
            )
            else -> CellContent.ColorPiece(
                color = cur.manualBrushColor,
                blocker = cur.manualBrushBlocker
            )
        }
        val nextBoard = cur.manualBoard.withCell(coord.row, coord.col, content)
        if (nextBoard == cur.manualBoard) return
        _uiState.update {
            it.copy(
                manualBoardUndoStack = (it.manualBoardUndoStack + cur.manualBoard).takeLast(20),
                manualBoard = nextBoard
            )
        }
    }

    fun undoManualBoard() {
        _uiState.update { st ->
            val previous = st.manualBoardUndoStack.lastOrNull() ?: return@update st
            st.copy(
                manualBoard = previous,
                manualBoardUndoStack = st.manualBoardUndoStack.dropLast(1)
            )
        }
    }

    fun focusFirstUncertainCell() {
        val cur = _uiState.value
        val next = LiveCaptureSessionBus.nextUncertainOverlayCell(
            board = cur.previewBoard,
            details = cur.previewDetails,
            after = null
        )
        _uiState.update { it.copy(selectedFreezeCoord = next) }
    }

    fun copyPreviewToManualBoard() {
        val cur = _uiState.value
        val src = cur.previewBoard ?: return
        _uiState.update {
            it.copy(
                manualBoardUndoStack = (it.manualBoardUndoStack + it.manualBoard).takeLast(20),
                manualBoard = src,
                toastMessage = "Papan preview (${src.rows}×${src.cols}) disalin ke editor manual"
            )
        }
    }

    fun evaluateManualBoard() {
        val board = _uiState.value.manualBoard
        val unknownTooHigh = board.unknownRatio() > com.example.model.BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO
        _uiState.update {
            it.copy(
                previewBoard = board,
                previewDetails = emptyList(),
                selectedFreezeCoord = null,
                activeSheet = ActiveSheet.NONE,
                toastMessage = if (unknownTooHigh) {
                    "Terlalu banyak sel kosong/ragu (${(board.unknownRatio() * 100).toInt()}%). Lengkapi papan terlebih dahulu."
                } else {
                    it.toastMessage
                }
            )
        }
        evaluateBoardAsync(board)
    }

    private fun reEvaluateCurrentPreview() {
        val board = _uiState.value.previewBoard ?: return
        evaluateBoardAsync(board)
    }

    private fun evaluateBoardAsync(board: BoardState) {
        evalJob?.cancel()
        evalJob = viewModelScope.launch(Dispatchers.Default) {
            val cur = _uiState.value
            val evalParams = cur.params.copy(
                activeBoosterIsPowerUp = cur.params.activeBoosterId != null &&
                    com.example.model.BoosterCatalog.findById(cur.params.activeBoosterId)?.hasPowerUpVersion == true &&
                    cur.params.activeBoosterId in cur.calibration.inventory.powerUpBoosterIds
            )
            val eval = RecommendationEngineV2.evaluate(
                board = board,
                mode = cur.mode,
                params = evalParams,
                killSwitch = cur.calibration.killSwitch,
                thermalLevel = cur.liveState.thermalLevel
            )
            val maxRank = ((eval as? EvaluationResult.Recommendations)?.moves?.size ?: 1).coerceAtLeast(1)
            _uiState.update {
                it.copy(
                    previewEvaluation = eval,
                    selectedRecommendationRank = it.selectedRecommendationRank.coerceIn(1, maxRank)
                )
            }
        }
    }

    // ─── PairRecommender & Inventory ───
    fun updateInventory(transform: (UserInventoryProfile) -> UserInventoryProfile) {
        val cur = _uiState.value
        val next = store.update { snap ->
            snap.copy(inventory = transform(snap.inventory).copy(isConfigured = true))
        }
        val nextParams = cur.params.copy(
            shieldActive = next.inventory.shieldActive,
            stakesMultiplier = next.inventory.stakesMultiplier
        )
        _uiState.update { it.copy(calibration = next, params = nextParams) }
        syncConfigToBus(cur.mode, nextParams, next)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun setPairFilterOwned(filterOwned: Boolean) {
        _uiState.update { it.copy(pairFilterOwned = filterOwned) }
        refreshPairRecommendations()
    }

    fun setPairLockedBooster(boosterId: String?) {
        _uiState.update { it.copy(pairLockedBoosterId = boosterId) }
        refreshPairRecommendations()
    }

    fun refreshPairRecommendations() {
        val cur = _uiState.value
        val official = OfficialModeCatalog.findById(cur.setupWizard.selectedOfficialModeId)
        val results = PairRecommender.recommend(
            mode = cur.mode,
            params = cur.params,
            inventory = cur.calibration.inventory,
            filterByInventory = cur.pairFilterOwned,
            lockedBoosterId = cur.pairLockedBoosterId,
            maxResults = 3,
            officialMode = official
        )
        _uiState.update { it.copy(pairResults = results) }
    }

    // ─── Partial & Full Reset + SAF JSON Export/Import ───
    fun resetColorProfile(profile: ColorProfileKind) {
        onlineCalibrator.resetProfile(profile)
        val next = store.resetProfile(profile)
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Profil warna ${profile.displayName} direset"
            )
        }
        RecommendationEngineV2.clearCache()
        LiveCaptureSessionBus.notifyCalibrationChanged()
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
            ?: reEvaluateCurrentPreview()
    }

    fun resetRoiAndPip() {
        val next = store.resetRoiAndPip()
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "ROI & titik langkah direset"
            )
        }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
    }

    fun resetAllCalibration() {
        onlineCalibrator.resetAll()
        val next = store.resetAll()
        RecommendationEngineV2.clearCache()
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Semua kalibrasi dikembalikan ke bawaan"
            )
        }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        LiveCaptureSessionBus.notifyCalibrationChanged()
        refreshPairRecommendations()
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
            ?: reEvaluateCurrentPreview()
    }

    fun setOptInLocalDatasetLogging(enabled: Boolean) {
        val next = store.update { it.copy(optInLocalDatasetLogging = enabled) }
        _uiState.update {
            it.copy(
                calibration = next,
                datasetStats = datasetStore.stats(),
                toastMessage = if (enabled) {
                    "Pencatatan dataset latih lokal (opt-in) diaktifkan."
                } else {
                    "Pencatatan dataset latih lokal dimatikan."
                }
            )
        }
    }

    fun refreshDatasetStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val st = datasetStore.stats()
            _uiState.update { it.copy(datasetStats = st) }
        }
    }

    fun clearLocalDataset() {
        viewModelScope.launch(Dispatchers.IO) {
            val cleared = datasetStore.clearAll()
            _uiState.update {
                it.copy(
                    datasetStats = cleared,
                    toastMessage = "Dataset latih lokal telah dihapus permanen dari perangkat."
                )
            }
        }
    }

    fun exportDatasetToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = runCatching {
                val json = datasetStore.exportJson()
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("Output stream null")
            }.isSuccess
            _uiState.update {
                it.copy(
                    datasetStats = datasetStore.stats(),
                    toastMessage = if (ok) "Dataset latih lokal (JSON) berhasil diekspor." else "Gagal mengekspor dataset lokal."
                )
            }
        }
    }

    fun exportCalibrationToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = runCatching {
                val json = store.exportJson()
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("Output stream null")
            }.isSuccess
            _uiState.update {
                it.copy(
                    toastMessage = if (ok) "Cadangan kalibrasi JSON berhasil diekspor." else "Gagal mengekspor cadangan JSON."
                )
            }
        }
    }

    fun importCalibrationFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val imported = runCatching {
                val json = getApplication<Application>().contentResolver.openInputStream(uri)?.use { ins ->
                    val maxBytes = 512 * 1024
                    val buffer = java.io.ByteArrayOutputStream()
                    val chunk = ByteArray(8 * 1024)
                    var total = 0
                    while (true) {
                        val read = ins.read(chunk)
                        if (read < 0) break
                        total += read
                        if (total > maxBytes) error("File JSON terlalu besar")
                        buffer.write(chunk, 0, read)
                    }
                    buffer.toString(Charsets.UTF_8.name())
                } ?: error("Input stream null")
                store.importJson(json)
            }.getOrNull()
            if (imported != null) {
                onlineCalibrator.loadFrom(imported.normalPrototypes, imported.assistPrototypes)
                RecommendationEngineV2.clearCache()
                val cur = _uiState.value
                syncConfigToBus(cur.mode, cur.params, imported)
                LiveCaptureSessionBus.notifyCalibrationChanged()
                _uiState.update {
                    it.copy(
                        calibration = imported,
                        toastMessage = "Cadangan kalibrasi JSON berhasil dipulihkan."
                    )
                }
                refreshPairRecommendations()
                cur.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
                    ?: reEvaluateCurrentPreview()
            } else {
                _uiState.update {
                    it.copy(toastMessage = "File JSON tidak valid atau gagal dibaca.")
                }
            }
        }
    }

    fun sanitizeSavedDatabase() {
        viewModelScope.launch(Dispatchers.IO) {
            val (sanitized, changes) = store.sanitizeNow()
            val msg = if (changes == 0) {
                "Database rapi — semua data sudah sesuai katalog resmi."
            } else {
                "$changes referensi lama berhasil dimigrasi ke katalog resmi."
            }
            if (changes > 0) {
                val cur = _uiState.value
                syncConfigToBus(cur.mode, cur.params, sanitized)
                LiveCaptureSessionBus.notifyCalibrationChanged()
            }
            _uiState.update {
                it.copy(
                    calibration = sanitized,
                    toastMessage = msg
                )
            }
            if (changes > 0) {
                refreshPairRecommendations()
            }
        }
    }

    fun releaseAllManualLocks() {
        LiveCaptureSessionBus.releaseAllLocks()
        _uiState.update { it.copy(toastMessage = "Semua kunci manual dilepas") }
    }

    override fun onCleared() {
        super.onCleared()
        evalJob?.cancel()
        _uiState.update { it.copy(testScreenshotBitmap = null) }
    }

    companion object {
        private const val TAG = "SoloAdvisorViewModel"
    }
}
