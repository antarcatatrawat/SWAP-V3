package com.example

import com.example.capture.AutoLoopController
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureFrameProcessor
import com.example.capture.LiveCaptureHudCoordinator
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.MatchContextLockController
import com.example.capture.MatchLockPhase
import com.example.capture.computeFrameDigestKey
import com.example.engine.CascadeSimulator
import com.example.engine.EvaluationResult
import com.example.engine.MoveRecommendation
import com.example.engine.RecommendationEngineV2
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvice
import com.example.model.BoardState
import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModeConfidenceStatus
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.PieceColor
import com.example.model.QuickPreset
import com.example.model.RiskProfile
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.vision.HudFingerprint
import com.example.vision.HudOcrParser
import com.example.vision.LoadoutDetector
import com.example.vision.ModeClassifier
import com.example.vision.NormalizedRoi
import kotlin.random.Random
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.test.core.app.ApplicationProvider
import android.content.Context

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StaticAuditRemediationTest {

    @Before
    @After
    fun cleanBus() {
        LiveCaptureSessionBus.markServiceStopped(null)
    }

    private fun solidBoard(color: PieceColor = PieceColor.BLUE): BoardState =
        BoardState(7, 7, List(49) { CellContent.ColorPiece(color, confidence = 0.95f) })

    private fun dummyMove(rank: Int, a: CellCoord, b: CellCoord, pts: Int): MoveRecommendation {
        val sim = com.example.engine.SimulationResult(
            finalBoard = solidBoard(),
            directPoints = pts,
            cappedCheckpointPoints = pts,
            destroyedCount = 3,
            cascadeWaves = 1,
            createdSpecials = emptyList(),
            triggeredSpecials = emptyList(),
            specialChainCount = 0,
            extraMoveCount = 0,
            chargeBlueLower = 0,
            chargeBlueUpper = 0,
            opponentRedCharge = 0,
            mushroomsTriggered = 0,
            clearedCoords = emptySet(),
            cascadeEstimated = false,
            isSpecialComboSwap = false
        )
        return MoveRecommendation(
            rank = rank,
            swap = SwapPair(a, b),
            priorityTier = 5,
            utilityScore = pts.toDouble(),
            riskProfile = RiskProfile.BALANCED,
            badgeTag = "",
            reasons = listOf("Langkah #$rank"),
            uncertainties = emptyList(),
            uncertainInputCells = 0,
            netMoveCost = 1,
            cascadeEstimated = false,
            isSpecialCombo = false,
            clearedCoords = emptySet(),
            pointsP25 = pts.toDouble(),
            pointsEv = pts.toDouble(),
            pointsP90 = pts.toDouble(),
            chainDepthMean = 1.0,
            chainDepthP90 = 1.0,
            specialChainMean = 0.0,
            extraMoveChainEv = 0.0,
            deadBoardRisk = 0.0,
            chargeRange = 0..0,
            simulation = sim
        )
    }

    @Test
    fun cascadeSimulator_crystalPlusSpecialTargetsPartnerColorWithoutDoubleTrigger() {
        // Crystal (YELLOW) swapped with Arrow_H (GREEN) at row 2:
        // After swap, Crystal moves to (2,3) and Arrow_H moves to (2,2).
        // Under Color Crystals, crystalColor MUST resolve to GREEN (partner's color), clearing GREEN tiles (not YELLOW).
        val base = solidBoard(PieceColor.BLUE)
            .withCell(0, 5, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(4, 1, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(5, 5, CellContent.ColorPiece(PieceColor.YELLOW))
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.CRYSTAL, PieceColor.YELLOW))
            .withCell(2, 3, CellContent.SpecialPiece(SpecialType.ARROW_H, PieceColor.GREEN))

        val params = EventParameters(
            selectedOfficialModeId = "color_crystals",
            activeModifiers = setOf(ModifierId.COLOR_CRYSTALS)
        )
        val simOrderAB = CascadeSimulator.simulateSwap(
            board = base,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.PVP_STANDARD,
            params = params,
            refillRng = null
        )
        assertTrue(simOrderAB.isSpecialComboSwap)
        assertTrue("(4,1) GREEN tile must be cleared via Crystal target", CellCoord(4, 1) in simOrderAB.clearedCoords)
        assertTrue("(0,5) GREEN tile must be cleared via Crystal target", CellCoord(0, 5) in simOrderAB.clearedCoords)
        assertFalse("(5,5) YELLOW tile must NOT be targeted when partner is GREEN", CellCoord(5, 5) in simOrderAB.clearedCoords)

        // Reverse order (Arrow at pair.a, Crystal at pair.b) must behave identically
        val reversed = base
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.ARROW_H, PieceColor.GREEN))
            .withCell(2, 3, CellContent.SpecialPiece(SpecialType.CRYSTAL, PieceColor.YELLOW))
        val simOrderBA = CascadeSimulator.simulateSwap(
            board = reversed,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.PVP_STANDARD,
            params = params,
            refillRng = null
        )
        assertTrue(CellCoord(4, 1) in simOrderBA.clearedCoords)
        assertTrue(CellCoord(0, 5) in simOrderBA.clearedCoords)
        assertFalse(CellCoord(5, 5) in simOrderBA.clearedCoords)

        // Crystal + Lightning must NOT fall through to Crystal's own YELLOW color clear or double-fire
        val crystalLightning = base
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.CRYSTAL, PieceColor.YELLOW))
            .withCell(2, 3, CellContent.SpecialPiece(SpecialType.LIGHTNING, PieceColor.GREEN))
        val simLightningDet = CascadeSimulator.simulateSwap(
            board = crystalLightning,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.PVP_STANDARD,
            params = params,
            refillRng = null
        )
        assertTrue(CellCoord(4, 1) in simLightningDet.clearedCoords)
        assertTrue(CellCoord(0, 5) in simLightningDet.clearedCoords)
        assertFalse(CellCoord(5, 5) in simLightningDet.clearedCoords)
        assertEquals(listOf(SpecialType.CRYSTAL, SpecialType.LIGHTNING), simLightningDet.triggeredSpecials)

        val simLightningRng = CascadeSimulator.simulateSwap(
            board = crystalLightning,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.PVP_STANDARD,
            params = params,
            refillRng = Random(42)
        )
        assertTrue(simLightningRng.clearedCoords.size > simLightningDet.clearedCoords.size)
        assertEquals(listOf(SpecialType.CRYSTAL, SpecialType.LIGHTNING), simLightningRng.triggeredSpecials.take(2))
    }

    @Test
    fun pvpDenialWeightAndDangerHelperStayUnified() {
        assertEquals(0.30, RecommendationEngineV2.PVP_DENIAL_WEIGHT, 1e-6)
        val board = solidBoard(PieceColor.BLUE)
            .withCell(3, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(3, 1, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(3, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(3, 3, CellContent.ColorPiece(PieceColor.RED))
        val params = EventParameters(selectedOfficialModeId = "pvp_standard")
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val sim = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(3, 0), CellCoord(3, 1)),
            mode = GameMode.PVP_STANDARD,
            params = params,
            strategyProfile = strategy
        )
        val danger = RecommendationEngineV2.computeOpponentDangerScore(sim, strategy)
        assertTrue("Opponent danger score should exceed 0 on red clear", danger > 0.0)
    }

    @Test
    fun hudOcrParser_allowsSingleDigitScoreForPvpZonesAndStripsNoise() {
        val zeroZone = HudOcrParser.parse("0", isPvP = false, allowSingleDigitScore = true)
        assertEquals(0, zeroZone.currentScore)

        val singleZone = HudOcrParser.parse("Top 5 Rank 2 x4  7", isPvP = false, allowSingleDigitScore = true)
        assertEquals(7, singleZone.currentScore)

        val ignoredByDefault = HudOcrParser.parse("7", isPvP = false, allowSingleDigitScore = false)
        assertNull(ignoredByDefault.currentScore)
    }

    @Test
    fun frameProcessor_preservesSelectedRankOnSameBoardAndResetsOnNewBoard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = CalibrationStore(context)
        val autoLoop = AutoLoopController()
        autoLoop.startSession()
        autoLoop.onConsentGranted()
        autoLoop.onRoiCalibrated(false)
        val processor = LiveCaptureFrameProcessor(store, autoLoop) { false }

        val boardA = solidBoard(PieceColor.BLUE)
        val sigA = boardA.structuralSignature()
        autoLoop.onFrameEvaluatedReadiness(sigA, 0f, true, false, false, 6, 100, false)
        LiveCaptureSessionBus.updateState {
            it.copy(
                isServiceRunning = true,
                status = CaptureStatus.RUNNING,
                lastCapturedBoard = boardA,
                effectiveParams = EventParameters(movesRemaining = 6, movesSource = MoveSource.PIPS)
            )
        }
        val m1 = dummyMove(1, CellCoord(0, 0), CellCoord(0, 1), 120)
        val m2 = dummyMove(2, CellCoord(1, 0), CellCoord(1, 1), 95)
        val m3 = dummyMove(3, CellCoord(2, 0), CellCoord(2, 1), 70)
        val evalA = EvaluationResult.Recommendations(
            moves = listOf(m1, m2, m3),
            timingAdvice = TimingAdvice("Pakai", "Test"),
            riskProfile = RiskProfile.BALANCED,
            elapsedMs = 5L
        )
        processor.applyEvaluation(sigA, evalA)
        assertEquals(1, LiveCaptureSessionBus.state.value.selectedRecommendationRank)

        // User chooses rank #2 on Board A; subsequent evaluation of the SAME board preserves rank #2
        LiveCaptureSessionBus.selectRecommendationRank(2)
        autoLoop.onFrameEvaluatedReadiness(sigA, 0f, true, false, false, 6, 100, false)
        processor.applyEvaluation(sigA, evalA)
        assertEquals(2, LiveCaptureSessionBus.state.value.selectedRecommendationRank)
        assertEquals(m2.swap, LiveCaptureSessionBus.state.value.primaryRecommendation?.swap)

        // Board changes to Board B -> first tick detects change (WAIT_BOARD_CHANGE), second stabilized tick arms EVALUATE, rank resets cleanly to #1
        val boardB = boardA.withCell(0, 0, CellContent.ColorPiece(PieceColor.RED))
        val sigB = boardB.structuralSignature()
        autoLoop.onFrameEvaluatedReadiness(sigB, 0f, true, false, false, 5, 195, false)
        autoLoop.onFrameEvaluatedReadiness(sigB, 0f, true, false, false, 5, 195, false)
        LiveCaptureSessionBus.updateState { it.copy(lastCapturedBoard = boardB) }
        val bm1 = dummyMove(1, CellCoord(3, 0), CellCoord(3, 1), 150)
        val bm2 = dummyMove(2, CellCoord(4, 0), CellCoord(4, 1), 90)
        processor.applyEvaluation(
            sigB,
            EvaluationResult.Recommendations(
                moves = listOf(bm1, bm2),
                timingAdvice = TimingAdvice("Pakai", "Test"),
                riskProfile = RiskProfile.BALANCED,
                elapsedMs = 4L
            )
        )
        assertEquals(1, LiveCaptureSessionBus.state.value.selectedRecommendationRank)
        assertEquals(bm1.swap, LiveCaptureSessionBus.state.value.primaryRecommendation?.swap)
    }

    @Test
    fun frameDigestKey_reactsToKillSwitchOverlayAndLoadoutChanges() {
        val w = 140
        val h = 200
        val pixels = IntArray(w * h) { 0xFF224466.toInt() }
        val cfg = LiveCaptureConfig()
        val st = LiveCaptureState(
            effectiveParams = EventParameters(
                activeBoosterId = "doctor_color",
                selectedPerkIds = "teleport" to "hammer",
                movesRemaining = 6
            )
        )
        val base = computeFrameDigestKey(pixels, w, h, cfg, null, st)
        assertNotEquals(
            base,
            computeFrameDigestKey(pixels, w, h, cfg.copy(killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH)), null, st)
        )
        assertNotEquals(
            base,
            computeFrameDigestKey(pixels, w, h, cfg.copy(showBoosterTargetOverlay = false), null, st)
        )
        assertNotEquals(
            base,
            computeFrameDigestKey(pixels, w, h, cfg, null, st.copy(effectiveParams = st.effectiveParams.copy(isBoosterReady = true)))
        )
        assertNotEquals(
            base,
            computeFrameDigestKey(pixels, w, h, cfg, null, st.copy(effectiveParams = st.effectiveParams.copy(perk1Available = false)))
        )
        assertNotEquals(
            base,
            computeFrameDigestKey(pixels, w, h, cfg, null, st.copy(effectiveParams = st.effectiveParams.copy(movesRemaining = 5)))
        )
    }

    @Test
    fun hudCoordinator_zeroMovesGuardConfirmsAfter3FramesAndOppTurnHolds40s() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val hud = LiveCaptureHudCoordinator(CalibrationStore(context), AutoLoopController())

        // Establish 5 valid moves
        assertEquals(5, hud.evaluateZeroMovesGuard(5, movesLocked = false, MoveSource.PIPS, unknownRatio = 0.05f))
        // 1st and 2nd transient 0-move readings hold at 5
        assertEquals(5, hud.evaluateZeroMovesGuard(0, movesLocked = false, MoveSource.PIPS, unknownRatio = 0.05f))
        assertEquals(5, hud.evaluateZeroMovesGuard(0, movesLocked = false, MoveSource.PIPS, unknownRatio = 0.05f))
        // 3rd consecutive 0-move confirms Game Over -> returns 0
        assertEquals(0, hud.evaluateZeroMovesGuard(0, movesLocked = false, MoveSource.PIPS, unknownRatio = 0.05f))

        // Transition from 1 -> 0 accepts immediately without holding at 1
        assertEquals(1, hud.evaluateZeroMovesGuard(1, movesLocked = false, MoveSource.OCR, unknownRatio = 0.05f))
        assertEquals(0, hud.evaluateZeroMovesGuard(0, movesLocked = false, MoveSource.OCR, unknownRatio = 0.05f))

        // Opponent turn visual holds beyond 18s (up to 40s) and releases cleanly after timeout or visual off
        assertFalse(hud.updateOpponentTurnState(isVeryDark = false, isOpponentTurnVisual = true, isPvpOpponentActive = true, nowMs = 1_000L))
        assertTrue(hud.updateOpponentTurnState(isVeryDark = false, isOpponentTurnVisual = true, isPvpOpponentActive = true, nowMs = 2_000L))
        assertTrue(hud.updateOpponentTurnState(isVeryDark = false, isOpponentTurnVisual = true, isPvpOpponentActive = true, nowMs = 25_000L))
        assertTrue(hud.updateOpponentTurnState(isVeryDark = false, isOpponentTurnVisual = true, isPvpOpponentActive = true, nowMs = 39_500L))
        assertFalse(hud.updateOpponentTurnState(isVeryDark = false, isOpponentTurnVisual = true, isPvpOpponentActive = true, nowMs = 41_500L))
    }

    @Test
    fun autoLoopController_ignoresSingleTransientScoreDropAndResetsOnConfirmedDrop() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)
        ctrl.onHudUpdated(movesRemaining = 6, currentScore = 300, boosterReady = false, unknownRatio = 0f, nowMs = 1_000L)

        // Single glitched drop to 0 does NOT reset
        val glitch = ctrl.onHudUpdated(movesRemaining = 6, currentScore = 0, boosterReady = false, unknownRatio = 0f, nowMs = 2_000L)
        assertFalse(glitch.isNewMatchDetected)

        // Score recovers to 340 -> reset candidate cleared
        val recovered = ctrl.onHudUpdated(movesRemaining = 5, currentScore = 340, boosterReady = false, unknownRatio = 0f, nowMs = 3_000L)
        assertFalse(recovered.isNewMatchDetected)

        // 2 consecutive score drops to 0 confirm new match
        val drop1 = ctrl.onHudUpdated(movesRemaining = 5, currentScore = 0, boosterReady = false, unknownRatio = 0f, nowMs = 4_000L)
        assertFalse(drop1.isNewMatchDetected)
        val drop2 = ctrl.onHudUpdated(movesRemaining = 5, currentScore = 0, boosterReady = false, unknownRatio = 0f, nowMs = 5_000L)
        assertTrue(drop2.isNewMatchDetected)
    }

    @Test
    fun matchContextLock_keepsHonestConfidencePercentWhenHardLocked() {
        val lock = MatchContextLockController(provisionalWindowMs = 1_000L)
        val mode = ModeClassifier.classify(
            bannerText = "Score Rally",
            hud = HudFingerprint(hasCheckpointLabel = true, isLobbyScreen = false)
        ).copy(confidencePercent = 76, status = ModeConfidenceStatus.CONFIDENT, isManuallyPinned = false)
        val loadout = LoadoutDetector.detectFromText("Doctor Color | Teleport | Hammer")

        lock.observe(false, true, mode, loadout, 6, nowMs = 1_000L)
        val sealed = lock.observe(false, true, mode, loadout, 6, nowMs = 2_500L)
        assertEquals(MatchLockPhase.HARD_LOCKED, sealed.snapshot.phase)
        assertEquals(76, sealed.effectiveModeClass.confidencePercent)
        assertEquals(ModeConfidenceStatus.CONFIDENT, sealed.effectiveModeClass.status)
    }

    @Test
    fun calibrationStore_validatesEofNonFiniteRoiPresetCapAndLegacyPvpDaily() {
        // Trailing garbage after root JSON is rejected
        assertNull(CalibrationJsonCodec.decode("""{"version":3} extra"""))

        // Out-of-bounds or inverted ROI is rejected back to DEFAULT_PORTRAIT & excluded from roiProfiles
        val badRoiJson = """
            {"version":3,"roi":[-0.5,0.8,0.2,0.1],"roiProfiles":{"bad":[0.9,0.9,0.1,0.1],"ok":[0.05,0.24,0.95,0.74]}}
        """.trimIndent()
        val decodedBadRoi = CalibrationJsonCodec.decode(badRoiJson)
        assertNotNull(decodedBadRoi)
        assertEquals(NormalizedRoi.DEFAULT_PORTRAIT, decodedBadRoi!!.roiPortrait)
        assertFalse(decodedBadRoi.roiProfiles.containsKey("bad"))
        assertTrue(decodedBadRoi.roiProfiles.containsKey("ok"))

        // Quick presets capped at 25
        val manyPresets = (1..40).map { idx ->
            QuickPreset(id = "p_$idx", label = "Preset $idx", officialModeId = "score_rally")
        }
        val encodedMany = CalibrationJsonCodec.encode(CalibrationSnapshot(quickPresets = manyPresets))
        val decodedMany = CalibrationJsonCodec.decode(encodedMany)
        assertEquals(25, decodedMany!!.quickPresets.size)

        // Legacy pvp_daily migrates cleanly to pvp_standard
        val (sanitized, changes) = CalibrationStore.sanitizeCatalogReferences(
            CalibrationSnapshot(
                quickPresets = listOf(QuickPreset(id = "leg", label = "Legacy", officialModeId = "pvp_daily"))
            )
        )
        assertEquals(1, changes)
        assertEquals("pvp_standard", sanitized.quickPresets.first().officialModeId)
    }
}
