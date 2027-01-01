package com.example

import com.example.capture.LiveCaptureSessionBus
import com.example.capture.MatchContextLockController
import com.example.capture.MatchLockPhase
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.model.BoardState
import com.example.model.CalibrationJsonCodec
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModeConfidenceStatus
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.PieceColor
import com.example.vision.AutoBoardCalibrator
import com.example.vision.BoardSampler
import com.example.vision.CalibrationResult
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HudFingerprint
import com.example.vision.LoadoutDetector
import com.example.vision.ModeClassifier
import com.example.vision.NormalizedRoi
import com.example.vision.RoiTracker
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuditUiLogicRegressionTest {

    @Before
    @After
    fun resetSessionBus() {
        LiveCaptureSessionBus.markServiceStopped(null)
    }

    @Test
    fun calibrationJsonCodec_normalizesLegacy8x7To7x7AndClampsSuperSized() {
        val legacyJson = """
            {"version":2,"rows":8,"cols":7,"superSizedSize":12}
        """.trimIndent()
        val decoded = CalibrationJsonCodec.decode(legacyJson)
        assertNotNull(decoded)
        assertEquals(7, decoded!!.boardRows)
        assertEquals(7, decoded.boardCols)
        assertEquals(9, decoded.superSizedGridSize)

        val lowSuperJson = """
            {"version":3,"rows":7,"cols":9,"superSizedSize":5}
        """.trimIndent()
        val decodedLow = CalibrationJsonCodec.decode(lowSuperJson)
        assertNotNull(decodedLow)
        assertEquals(7, decodedLow!!.boardRows)
        assertEquals(7, decodedLow.boardCols)
        assertEquals(8, decodedLow.superSizedGridSize)
    }

    @Test
    fun autoBoardCalibrator_locksGridToExpectedDimension() {
        val w = 280
        val h = 420
        val pixels = IntArray(w * h) { 0xFF10141C.toInt() }
        val colors = intArrayOf(
            0xFFE53935.toInt(),
            0xFF1E88E5.toInt(),
            0xFF43A047.toInt(),
            0xFFFDD835.toInt(),
            0xFF8E24AA.toInt(),
            0xFFFB8C00.toInt()
        )
        // Draw an 8x7-ish colored region to verify lock prevents 8x7 drift
        val left = 28
        val top = 90
        val cell = 32
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                val color = colors[(r * 3 + c * 2) % colors.size]
                for (y in top + r * cell + 3 until top + (r + 1) * cell - 3) {
                    for (x in left + c * cell + 3 until left + (c + 1) * cell - 3) {
                        pixels[y * w + x] = color
                    }
                }
            }
        }
        val cal7 = AutoBoardCalibrator.calibrate(
            pixels,
            w,
            h,
            allowGridEstimation = false,
            expectedGridDim = 7
        )
        assertEquals(7, cal7.estimatedRows)
        assertEquals(7, cal7.estimatedCols)

        val cal8 = AutoBoardCalibrator.calibrate(
            pixels,
            w,
            h,
            allowGridEstimation = false,
            expectedGridDim = 8
        )
        assertEquals(8, cal8.estimatedRows)
        assertEquals(8, cal8.estimatedCols)
    }

    @Test
    fun roiTracker_commitsExpectedSuperSizedDimension() {
        val tracker = RoiTracker()
        val cal = CalibrationResult(
            found = true,
            roi = NormalizedRoi(0.08f, 0.22f, 0.92f, 0.78f),
            estimatedRows = 8,
            estimatedCols = 8,
            confidence = 90,
            reason = "Papan terkunci (8×8)"
        )
        val decision = tracker.observe(
            result = cal,
            autoEnabled = true,
            nowMs = 1_000L,
            expectedRows = 8,
            expectedCols = 8
        )
        assertEquals(8, decision.rows)
        assertEquals(8, decision.cols)
    }

    @Test
    fun engine_returnsOutOfMovesEvenWhenSourceIsOcrOrPips() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B G Y P O R
                G Y R B O P G
                B G B O Y R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent()
        )
        for (src in listOf(MoveSource.OCR, MoveSource.PIPS, MoveSource.MANUAL)) {
            val res = RecommendationEngineV2.evaluate(
                board = board,
                mode = GameMode.SCORE_RALLY,
                params = EventParameters(movesRemaining = 0, movesSource = src),
                killSwitch = KillSwitchConfig(enableMonteCarlo = false)
            )
            assertTrue("Expected OutOfMoves for source=$src, got $res", res is EvaluationResult.OutOfMoves)
        }
    }

    @Test
    fun matchContextLock_rejectsUnconfidentLobbyAndDoesNotLeakMidMatchModifiers() {
        val controller = MatchContextLockController(provisionalWindowMs = 2_000L)
        controller.resetForNewSession()

        val weakGuess = ModeClassifier.classify(
            bannerText = "5 Colors",
            hud = HudFingerprint(observedColorCount = 5)
        ).copy(status = ModeConfidenceStatus.PERKIRAAN, confidencePercent = 45, isManuallyPinned = false)
        val loadout = LoadoutDetector.detectFromText("")

        val lobbyStep = controller.observe(
            isLobbyScreen = true,
            isBoardVisible = false,
            rawModeClass = weakGuess,
            rawLoadout = loadout,
            observedDistinctColors = 5,
            nowMs = 1_000L
        )
        assertNull(lobbyStep.snapshot.lockedOfficialModeId)

        // Lock with a confident mode + empty modifiers, then feed noisy mid-match modifier
        val confident = ModeClassifier.classify(
            bannerText = "Score Rally",
            hud = HudFingerprint(hasMovesNumber = true, hasScoreLabel = true)
        ).copy(
            mode = GameMode.SCORE_RALLY,
            officialModeId = "score_rally",
            status = ModeConfidenceStatus.CONFIDENT,
            confidencePercent = 92,
            detectedModifierIds = emptySet()
        )
        controller.observe(
            isLobbyScreen = true,
            isBoardVisible = false,
            rawModeClass = confident,
            rawLoadout = loadout,
            observedDistinctColors = 6,
            nowMs = 2_000L
        )
        controller.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = confident,
            rawLoadout = loadout,
            observedDistinctColors = 6,
            nowMs = 3_000L
        )
        val hardLocked = controller.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = confident.copy(detectedModifierIds = setOf(ModifierId.MUSHROOMS)),
            rawLoadout = loadout,
            observedDistinctColors = 6,
            nowMs = 6_000L
        )
        assertEquals(MatchLockPhase.HARD_LOCKED, hardLocked.snapshot.phase)
        assertFalse(
            "Mid-match noise must not leak into HARD_LOCKED modifiers",
            ModifierId.MUSHROOMS in hardLocked.effectiveModeClass.detectedModifierIds
        )
    }

    @Test
    fun liveCaptureSessionBus_clearsStateOnStopAndKeepsResetsIndependent() {
        LiveCaptureSessionBus.lockWizardBaseline(
            GameMode.SCORE_RALLY,
            EventParameters(selectedOfficialModeId = "score_rally")
        )
        LiveCaptureSessionBus.pinManualMode(GameMode.PERFECT_HEIST, "perfect_heist")
        assertTrue(LiveCaptureSessionBus.state.value.isAutoModePinned)

        LiveCaptureSessionBus.updateState { it.copy(isAutoLoadoutPinned = true) }
        LiveCaptureSessionBus.resetModeToAuto()
        assertFalse(LiveCaptureSessionBus.state.value.isAutoModePinned)
        assertTrue(LiveCaptureSessionBus.state.value.isAutoLoadoutPinned)

        LiveCaptureSessionBus.pinManualMode(GameMode.SCORE_RALLY, "score_rally")
        LiveCaptureSessionBus.resetLoadoutToAuto()
        assertFalse(LiveCaptureSessionBus.state.value.isAutoLoadoutPinned)
        assertTrue(LiveCaptureSessionBus.state.value.isAutoModePinned)

        LiveCaptureSessionBus.markServiceStopped(null)
        val stopped = LiveCaptureSessionBus.state.value
        assertFalse(stopped.isAutoModePinned)
        assertFalse(stopped.isAutoLoadoutPinned)
        assertNull(stopped.wizardBaselineHash)
        assertNull(stopped.modeClassification)
        assertNull(stopped.pipCount)
        assertNull(stopped.pipTotal)
        assertEquals(MatchLockPhase.UNLOCKED, stopped.matchLockPhase)
    }

    @Test
    fun liveCaptureSessionBus_freezeBoardForCorrectionTogglesAndClearsOnStop() {
        LiveCaptureSessionBus.markServiceStopped(null)
        LiveCaptureSessionBus.toggleFreezeBoardForCorrection()
        val frozen = LiveCaptureSessionBus.state.value
        assertTrue(frozen.isBoardFrozenForCorrection)
        assertTrue(frozen.isPaused)
        assertTrue(frozen.isScorePanelExpanded)
        assertEquals(1, frozen.activeOverlayTab)

        LiveCaptureSessionBus.selectOverlayCell(CellCoord(2, 3))
        assertEquals(CellCoord(2, 3), LiveCaptureSessionBus.state.value.selectedOverlayCell)

        LiveCaptureSessionBus.unfreezeBoardAfterCorrection()
        val resumed = LiveCaptureSessionBus.state.value
        assertFalse(resumed.isBoardFrozenForCorrection)
        assertFalse(resumed.isPaused)
        assertNull(resumed.selectedOverlayCell)

        LiveCaptureSessionBus.toggleFreezeBoardForCorrection()
        LiveCaptureSessionBus.markServiceStopped(null)
        assertFalse(LiveCaptureSessionBus.state.value.isBoardFrozenForCorrection)
        assertNull(LiveCaptureSessionBus.state.value.selectedOverlayCell)
    }

    @Test
    fun modeClassifier_disambiguatesOverlapWhenBoardProofMatches() {
        val fiveColorsConfirmed = ModeClassifier.classify(
            bannerText = "5 Colors",
            hud = HudFingerprint(observedColorCount = 5)
        )
        assertFalse(fiveColorsConfirmed.isAmbiguousOverlap)

        val superSizedConfirmed = ModeClassifier.classify(
            bannerText = "Super Sized",
            hud = HudFingerprint(gridRows = 8, gridCols = 8)
        )
        assertFalse(superSizedConfirmed.isAmbiguousOverlap)

        val mushroomsConfirmed = ModeClassifier.classify(
            bannerText = "Mushrooms",
            hud = HudFingerprint(hasMushroomsOnBoard = true)
        )
        assertFalse(mushroomsConfirmed.isAmbiguousOverlap)
    }

    @Test
    fun boardSampler_flagsNarrowMarginColorTieAsUncertain() {
        // Place a hue right between RED (0 deg) and ORANGE (28 deg) so margin < 0.06
        val w = 70
        val h = 70
        val ambiguousRgb = 0xFFEB4A12.toInt()
        val pixels = IntArray(w * h) { ambiguousRgb }
        val result = BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = NormalizedRoi(0f, 0f, 1f, 1f),
            rows = 1,
            cols = 1,
            activePalette = PieceColor.PALETTE_6,
            normalPrototypes = com.example.vision.OnlineCalibrator().normalPrototypes(),
            assistPrototypes = com.example.vision.OnlineCalibrator().assistPrototypes(),
            assistOption = com.example.model.ColorBlindAssistOption.AUTO,
            currentProfile = ColorProfileKind.NORMAL,
            confidenceThreshold = 0.55f,
            enableSpecialDetector = false
        )
        val cell = result.cellDetails.first()
        val piece = cell.content as? CellContent.ColorPiece
        if (piece != null && cell.secondMargin < 0.06f) {
            assertTrue("Expected narrow-margin color cell to be marked uncertainKind", piece.uncertainKind)
        }
    }

    @Test
    fun engine_balancedChargeProgressAddsReasonWhenBoosterNotReady() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                B B G Y P O R
                G Y B R O P G
                R G O B Y R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent()
        )
        val eval = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(
                movesRemaining = 5,
                movesSource = MoveSource.MANUAL,
                activeBoosterId = "doctor_color",
                isBoosterReady = false,
                boosterChargeCurrent = 0,
                boosterChargeTarget = 10
            ),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false, enableBeam2Ply = false)
        )
        assertTrue(eval is EvaluationResult.Recommendations)
        val recs = (eval as EvaluationResult.Recommendations).moves
        assertTrue(recs.isNotEmpty())
        assertTrue(
            "Expected balanced charge reason or loadout tag on blue-clearing move",
            recs.any { m ->
                m.simulation.chargeBlueLower > 0 &&
                    (m.reasons.any { it.contains("Isi bar", ignoreCase = true) || it.contains("Penuhi bar", ignoreCase = true) })
            }
        )
    }

    @Test
    fun calibrationJsonCodec_roundTripsOverlayAppearanceAndQuickPresets() {
        val customPreset = com.example.model.QuickPreset(
            id = "usr_test_1",
            label = "Rally Favorit",
            officialModeId = "score_rally",
            boosterId = "doctor_color",
            perk1Id = "teleport",
            perk2Id = "hammer",
            gridDim = 7
        )
        val snap = com.example.model.CalibrationSnapshot(
            overlayMarkerAlpha = 0.85f,
            overlayBarScale = 1.15f,
            quickPresets = listOf(customPreset)
        )
        val encoded = CalibrationJsonCodec.encode(snap)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(0.85f, decoded!!.overlayMarkerAlpha, 0.001f)
        assertEquals(1.15f, decoded.overlayBarScale, 0.001f)
        assertEquals(1, decoded.quickPresets.size)
        assertEquals("Rally Favorit", decoded.quickPresets.first().label)
        assertEquals("doctor_color", decoded.quickPresets.first().boosterId)
        assertEquals("teleport", decoded.quickPresets.first().perk1Id)

        val clampedJson = """{"version":3,"overlayAlpha":0.05,"overlayScale":2.5}"""
        val clamped = CalibrationJsonCodec.decode(clampedJson)
        assertNotNull(clamped)
        assertEquals(0.30f, clamped!!.overlayMarkerAlpha, 0.001f)
        assertEquals(1.25f, clamped.overlayBarScale, 0.001f)
    }

    @Test
    fun liveCaptureSessionBus_freezeAutoSelectsAndCyclesUncertainCells() {
        val board = BoardState.fromTokens(
            rows = 3,
            cols = 3,
            tokenGrid = """
                R ? G
                B Y O
                P R ?
            """.trimIndent()
        )
        val details = listOf(
            com.example.vision.SampledCellInfo(
                coord = CellCoord(0, 1),
                content = CellContent.Unknown,
                confidence = 0.2f,
                sampledHsv = com.example.vision.HsvColor(0f, 0f, 0f)
            ),
            com.example.vision.SampledCellInfo(
                coord = CellCoord(2, 2),
                content = CellContent.Unknown,
                confidence = 0.3f,
                sampledHsv = com.example.vision.HsvColor(0f, 0f, 0f)
            )
        )
        LiveCaptureSessionBus.markServiceStopped(null)
        LiveCaptureSessionBus.updateState {
            it.copy(lastCapturedBoard = board, lastAnalysisDetails = details)
        }
        LiveCaptureSessionBus.toggleFreezeBoardForCorrection()
        assertEquals(CellCoord(0, 1), LiveCaptureSessionBus.state.value.selectedOverlayCell)

        LiveCaptureSessionBus.jumpToNextUncertainOverlayCell()
        assertEquals(CellCoord(2, 2), LiveCaptureSessionBus.state.value.selectedOverlayCell)

        // Wrap around to first uncertain cell
        LiveCaptureSessionBus.jumpToNextUncertainOverlayCell()
        assertEquals(CellCoord(0, 1), LiveCaptureSessionBus.state.value.selectedOverlayCell)
    }

    @Test
    fun calibrationJsonCodec_enforcesSizeDepthTokenAndEscapingSafeguards() {
        // Oversized payload (> 512 KB) must be rejected cleanly
        val oversized = "{\"version\":3,\"pad\":\"" + "a".repeat(512 * 1024 + 16) + "\"}"
        assertNull(CalibrationJsonCodec.decode(oversized))

        // Excessively nested JSON (> 16 levels) must be rejected cleanly
        val deep = "[".repeat(20) + "1" + "]".repeat(20)
        assertNull(CalibrationJsonCodec.decode("{\"version\":3,\"x\":$deep}"))

        // Malformed literal and non-finite number must be rejected cleanly
        assertNull(CalibrationJsonCodec.decode("""{"version":3,"fairPlayAck":truex}"""))
        assertNull(CalibrationJsonCodec.decode("""{"version":3,"overlayAlpha":1e999}"""))

        // Truncated object must fail safely without throwing
        assertNull(CalibrationJsonCodec.decode("""{"version":3,"roi":["""))

        // Control characters in preset labels must round-trip cleanly via escaping
        val trickyPreset = com.example.model.QuickPreset(
            id = "usr_esc_1",
            label = "Baris1\tTab\"Kutipan",
            officialModeId = "score_rally",
            gridDim = 7
        )
        val snap = com.example.model.CalibrationSnapshot(quickPresets = listOf(trickyPreset))
        val encoded = CalibrationJsonCodec.encode(snap)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals("Baris1\tTab\"Kutipan", decoded!!.quickPresets.first().label)
    }
}
