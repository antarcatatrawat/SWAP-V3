package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.capture.AutoLoopController
import com.example.capture.BoardStabilityTracker
import com.example.capture.FrameStabilityDecision
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.computeFrameDigestKey
import com.example.capture.shouldApplyShimmerGrace
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.ModifierId
import com.example.model.MutationLabVariant
import com.example.model.PieceColor
import com.example.model.QuickPreset
import com.example.model.SpecialType
import com.example.ui.SoloAdvisorViewModel
import com.example.vision.ColorProfileKind
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Stage7BoardChangeAndManualSetupTest {

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("solo_advisor_calibration_v1", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        LiveCaptureSessionBus.updateConfig(preserveLiveParams = false, overrideLockedFields = true) { LiveCaptureConfig() }
        LiveCaptureSessionBus.updateState { LiveCaptureState() }
    }

    @After
    fun tearDown() {
        LiveCaptureSessionBus.updateConfig(preserveLiveParams = false, overrideLockedFields = true) { LiveCaptureConfig() }
        LiveCaptureSessionBus.updateState { LiveCaptureState() }
    }

    private fun simpleBoard(token: String = "R"): BoardState {
        val grid = (0 until 7).joinToString("\n") { r ->
            (0 until 7).joinToString(" ") { c ->
                when ((r + c) % 4) {
                    0 -> token
                    1 -> "B"
                    2 -> "G"
                    else -> "Y"
                }
            }
        }
        return BoardState.fromTokens(7, 7, grid, PieceColor.PALETTE_6)
    }

    @Test
    fun boardStabilityTracker_resetControlsCommittedProfile() {
        val tracker = BoardStabilityTracker()
        val board = simpleBoard()

        // Commit ASSIST profile with 2 consecutive frames meeting hysteresis margin
        tracker.observeFrame(board, false, ColorProfileKind.ASSIST, 0.08f)
        val committed = tracker.observeFrame(board, false, ColorProfileKind.ASSIST, 0.08f)
        assertEquals(ColorProfileKind.ASSIST, committed.profileToUse)

        // reset(resetProfile = false) preserves committed ASSIST (pause/resume flow)
        tracker.reset(resetProfile = false)
        val afterResume = tracker.observeFrame(board, false, ColorProfileKind.ASSIST, 0.01f)
        assertEquals(ColorProfileKind.ASSIST, afterResume.profileToUse)

        // reset(resetProfile = true) clears back to NORMAL (new session flow)
        tracker.reset(resetProfile = true)
        val afterNewSession = tracker.observeFrame(board, false, ColorProfileKind.NORMAL, 0.01f)
        assertEquals(ColorProfileKind.NORMAL, afterNewSession.profileToUse)
    }

    @Test
    fun shouldApplyShimmerGrace_rejectsMultiCellDiffAndLargeUnknownJump() {
        val mildUnstable = FrameStabilityDecision(
            isStable = false,
            isBlockedOrBlack = false,
            isLobbyOrMenu = false,
            shouldAutoUnlockManualLocks = false,
            profileToUse = ColorProfileKind.NORMAL,
            structuralDiff = 1,
            unknownJump = 0.02f
        )
        assertTrue(
            shouldApplyShimmerGrace(
                decision = mildUnstable,
                boardUnstableGraceStreak = 0,
                isNonGameHidden = false,
                isOpponentTurn = false,
                isPaused = false,
                unknownRatio = 0.04f,
                hasRecommendations = true
            )
        )

        val twoCellDiff = mildUnstable.copy(structuralDiff = 2)
        assertFalse(
            shouldApplyShimmerGrace(
                decision = twoCellDiff,
                boardUnstableGraceStreak = 0,
                isNonGameHidden = false,
                isOpponentTurn = false,
                isPaused = false,
                unknownRatio = 0.04f,
                hasRecommendations = true
            )
        )

        val bigUnknownJump = mildUnstable.copy(unknownJump = 0.05f)
        assertFalse(
            shouldApplyShimmerGrace(
                decision = bigUnknownJump,
                boardUnstableGraceStreak = 0,
                isNonGameHidden = false,
                isOpponentTurn = false,
                isPaused = false,
                unknownRatio = 0.04f,
                hasRecommendations = true
            )
        )
    }

    @Test
    fun computeFrameDigestKey_distinguishesContextualModeAndEffectiveParams() {
        val pixels = IntArray(4 * 4) { 0xFF336699.toInt() }
        val baseParams = EventParameters(
            selectedOfficialModeId = "score_rally",
            mutationLabVariant = MutationLabVariant.SOLO,
            soloQuestSubModeId = null,
            extraMoveMinMatch = 4,
            activeTargetColumn = null,
            energizedColors = emptySet(),
            inPartyGreenZone = false
        )
        val baseCfg = LiveCaptureConfig(params = baseParams)
        val baseState = LiveCaptureState(effectiveParams = baseParams)
        val baseKey = computeFrameDigestKey(pixels, 4, 4, baseCfg, null, baseState)

        assertNotEquals(
            baseKey,
            computeFrameDigestKey(pixels, 4, 4, baseCfg.copy(params = baseParams.copy(selectedOfficialModeId = "super_sized")), null, baseState)
        )
        assertNotEquals(
            baseKey,
            computeFrameDigestKey(pixels, 4, 4, baseCfg.copy(params = baseParams.copy(mutationLabVariant = MutationLabVariant.PVP)), null, baseState)
        )
        assertNotEquals(
            baseKey,
            computeFrameDigestKey(pixels, 4, 4, baseCfg.copy(params = baseParams.copy(soloQuestSubModeId = "lava_run")), null, baseState)
        )
        assertNotEquals(
            baseKey,
            computeFrameDigestKey(pixels, 4, 4, baseCfg.copy(params = baseParams.copy(extraMoveMinMatch = 5)), null, baseState)
        )
        assertNotEquals(
            baseKey,
            computeFrameDigestKey(pixels, 4, 4, baseCfg.copy(params = baseParams.copy(activeTargetColumn = 2)), null, baseState)
        )
        assertNotEquals(
            baseKey,
            computeFrameDigestKey(pixels, 4, 4, baseCfg.copy(params = baseParams.copy(energizedColors = setOf(PieceColor.RED))), null, baseState)
        )
        assertNotEquals(
            baseKey,
            computeFrameDigestKey(pixels, 4, 4, baseCfg, null, baseState.copy(effectiveParams = baseParams.copy(inPartyGreenZone = true)))
        )
    }

    @Test
    fun autoLoopController_doesNotTriggerFalseNewMatchWhenMovesIncreaseFromMidMatch() {
        val controller = AutoLoopController()
        controller.startSession()
        controller.onConsentGranted()
        controller.onRoiCalibrated(isLobbyScreen = false)

        // Seed mid-match state with 5 moves remaining and low score
        val seed = controller.onFrameEvaluatedReadiness(
            boardSignature = 111L,
            unknownRatio = 0f,
            isBoardStable = true,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 5,
            currentScore = 20,
            boosterReady = false
        )
        assertFalse(seed.isNewMatchDetected)

        // Moves jump from 5 -> 8 (e.g. extra moves / OCR correction): prevMoves > 2 must NOT trigger new match
        val jumped = controller.onFrameEvaluatedReadiness(
            boardSignature = 222L,
            unknownRatio = 0f,
            isBoardStable = true,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 8,
            currentScore = 20,
            boosterReady = false
        )
        assertFalse(jumped.isNewMatchDetected)

        // Real refill from 1 -> 8 with low score triggers new match
        controller.onFrameEvaluatedReadiness(
            boardSignature = 333L,
            unknownRatio = 0f,
            isBoardStable = true,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 1,
            currentScore = 20,
            boosterReady = false
        )
        val refilled = controller.onFrameEvaluatedReadiness(
            boardSignature = 444L,
            unknownRatio = 0f,
            isBoardStable = true,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 8,
            currentScore = 20,
            boosterReady = false
        )
        assertTrue(refilled.isNewMatchDetected)
    }

    @Test
    fun quickPreset_roundTripsNewFieldsAndDecodesLegacyJson() {
        val preset = QuickPreset(
            id = "p_custom",
            label = "Mutation Custom",
            officialModeId = "mutation_lab",
            boosterId = "b_test",
            perk1Id = "pk_1",
            perk2Id = "pk_2",
            gridDim = 8,
            modifiers = setOf(ModifierId.SUPER_SIZED, ModifierId.SEVEN_COLORS),
            hotColor = PieceColor.GREEN,
            totalRounds = 4,
            mutationLabVariant = MutationLabVariant.PVP,
            soloQuestSubModeId = "score_rally",
            energizedColors = setOf(PieceColor.RED, PieceColor.BLUE),
            extraMoveMinMatch = 5
        )
        val encoded = CalibrationJsonCodec.encode(CalibrationSnapshot(quickPresets = listOf(preset)))
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        val restored = decoded!!.quickPresets.single()
        assertEquals(MutationLabVariant.PVP, restored.mutationLabVariant)
        assertEquals("score_rally", restored.soloQuestSubModeId)
        assertEquals(setOf(PieceColor.RED, PieceColor.BLUE), restored.energizedColors)
        assertEquals(5, restored.extraMoveMinMatch)

        val legacyJson = """
            {
              "version": 1,
              "quickPresets": [
                {
                  "id": "legacy_1",
                  "label": "Legacy Preset",
                  "modeId": "score_rally",
                  "gridDim": 7
                }
              ]
            }
        """.trimIndent()
        val legacyDecoded = CalibrationJsonCodec.decode(legacyJson)
        assertNotNull(legacyDecoded)
        val legacy = legacyDecoded!!.quickPresets.single()
        assertEquals("legacy_1", legacy.id)
        assertEquals(MutationLabVariant.SOLO, legacy.mutationLabVariant)
        assertEquals(emptySet<PieceColor>(), legacy.energizedColors)
        assertEquals(4, legacy.extraMoveMinMatch)
    }

    @Test
    fun viewModel_initDoesNotOverwriteLiveRunningConfig() {
        val liveParams = EventParameters(
            selectedOfficialModeId = "super_sized",
            currentScore = 450,
            movesRemaining = 9,
            hotColor = PieceColor.PURPLE
        )
        LiveCaptureSessionBus.updateConfig(
            preserveLiveParams = false,
            overrideLockedFields = true
        ) {
            LiveCaptureConfig(params = liveParams, rows = 8, cols = 8)
        }
        LiveCaptureSessionBus.updateState { it.copy(isServiceRunning = true, effectiveParams = liveParams) }

        val vm = SoloAdvisorViewModel(app)
        val busCfg = LiveCaptureSessionBus.config.value
        assertEquals("super_sized", busCfg.params.selectedOfficialModeId)
        assertEquals(8, busCfg.rows)
        assertEquals(8, busCfg.cols)
        assertEquals(PieceColor.PURPLE, busCfg.params.hotColor)
        assertEquals("super_sized", vm.uiState.value.params.selectedOfficialModeId)
    }

    @Test
    fun viewModel_confirmNoModifiersResetsRoundsAndBoardSize() {
        val vm = SoloAdvisorViewModel(app)
        vm.selectOfficialMode("super_sized")
        vm.updateParams { it.copy(totalRounds = 9) }
        vm.selectOfficialMode("score_rally")
        vm.confirmNoModifiers()

        val state = vm.uiState.value
        assertEquals(7, state.manualBoard.rows)
        assertEquals(7, state.manualBoard.cols)
        assertEquals(5, state.params.totalRounds)
        assertTrue(state.setupWizard.modifierConfirmed)
    }

    @Test
    fun viewModel_updateParamsLocksManualHudFieldsWhenLiveRunning() {
        LiveCaptureSessionBus.updateState { it.copy(isServiceRunning = true) }
        val vm = SoloAdvisorViewModel(app)
        vm.updateParams { it.copy(currentScore = 777, movesRemaining = 6, isBoosterReady = true) }

        val st = LiveCaptureSessionBus.state.value
        assertTrue(st.hudLocks.scoreLocked)
        assertTrue(st.hudLocks.movesLocked)
        assertTrue(st.hudLocks.boosterLocked)
    }

    @Test
    fun viewModel_applyQuickPresetDoesNotPinModeWhenServiceStopped() {
        val vm = SoloAdvisorViewModel(app)
        assertFalse(LiveCaptureSessionBus.state.value.isServiceRunning)

        vm.applyQuickPreset(
            QuickPreset(
                id = "p_stopped",
                label = "Test Stopped",
                officialModeId = "super_sized",
                gridDim = 8
            )
        )
        assertFalse(LiveCaptureSessionBus.state.value.isAutoModePinned)
        assertEquals(8, vm.uiState.value.manualBoard.rows)
        assertEquals(8, vm.uiState.value.manualBoard.cols)
    }

    @Test
    fun viewModel_applyCellCorrectionPreservesSpecialAndBlocker() {
        val vm = SoloAdvisorViewModel(app)
        val blocker = BlockerState(frozen = true, locked = true)
        val specialBoard = simpleBoard().withCell(
            0,
            0,
            CellContent.SpecialPiece(
                type = SpecialType.BOMB,
                baseColor = PieceColor.RED,
                blocker = blocker
            )
        )
        val colorBlockerBoard = specialBoard.withCell(
            1,
            1,
            CellContent.ColorPiece(
                color = PieceColor.GREEN,
                blocker = BlockerState(covered = true)
            )
        )
        val field = SoloAdvisorViewModel::class.java.getDeclaredField("_uiState")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val stateFlow = field.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<com.example.ui.AdvisorUiState>
        stateFlow.value = stateFlow.value.copy(previewBoard = colorBlockerBoard)

        vm.applyCellCorrection(CellCoord(0, 0), PieceColor.BLUE)
        val correctedSpecial = vm.uiState.value.previewBoard!!.cellAt(0, 0) as CellContent.SpecialPiece
        assertEquals(SpecialType.BOMB, correctedSpecial.type)
        assertEquals(PieceColor.BLUE, correctedSpecial.baseColor)
        assertEquals(blocker, correctedSpecial.blocker)

        vm.applyCellCorrection(CellCoord(1, 1), PieceColor.YELLOW)
        val correctedColor = vm.uiState.value.previewBoard!!.cellAt(1, 1) as CellContent.ColorPiece
        assertEquals(PieceColor.YELLOW, correctedColor.color)
        assertTrue(correctedColor.blocker.covered)
    }

    @Test
    fun viewModel_undoManualBoardRestoresPriorCell() {
        val vm = SoloAdvisorViewModel(app)
        val coord = CellCoord(2, 2)
        val before = vm.uiState.value.manualBoard.cellAt(coord)

        val targetColor = if (before is CellContent.ColorPiece && before.color == PieceColor.PURPLE) {
            PieceColor.ORANGE
        } else {
            PieceColor.PURPLE
        }
        vm.setManualBrushColor(targetColor)
        vm.paintManualCell(coord)
        assertNotEquals(before, vm.uiState.value.manualBoard.cellAt(coord))
        assertTrue(vm.uiState.value.manualBoardUndoStack.isNotEmpty())

        vm.undoManualBoard()
        assertEquals(before, vm.uiState.value.manualBoard.cellAt(coord))
    }
}
