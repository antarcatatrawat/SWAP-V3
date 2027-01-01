package com.example

import com.example.engine.CascadeSimulator
import com.example.engine.EvaluationResult
import com.example.engine.MatchDetector
import com.example.engine.MonteCarloRefill
import com.example.engine.RecommendationEngineV2
import com.example.engine.RefillDistribution
import com.example.engine.RefillSessionTracker
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase3EngineAccuracyTest {

    private fun solidBoard(rows: Int = 5, cols: Int = 5): BoardState {
        val pattern = listOf(PieceColor.RED, PieceColor.GREEN, PieceColor.YELLOW, PieceColor.PURPLE, PieceColor.ORANGE)
        val cells = MutableList<CellContent>(rows * cols) { idx ->
            val r = idx / cols
            val c = idx % cols
            CellContent.ColorPiece(pattern[(r * 2 + c) % pattern.size])
        }
        return BoardState(rows, cols, cells, PieceColor.PALETTE_6)
    }

    @Test
    fun refillSessionTracker_learnsPerColumnIncreasesAndResetsOnSessionSwitch() {
        val tracker = RefillSessionTracker()
        val b1 = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                R G Y O
                G Y O R
                Y O R G
                O R G Y
            """.trimIndent()
        )
        // First board establishes baseline
        tracker.observeStableBoard(b1, "SCORE_RALLY:NORMAL")
        assertEquals(0, tracker.current().totalObserved)

        // Pure gravity shift in col 0 (same multiset) must NOT add counts
        val pureShift = b1
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.ORANGE))
            .withCell(1, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(3, 0, CellContent.ColorPiece(PieceColor.YELLOW))
        tracker.observeStableBoard(pureShift, "SCORE_RALLY:NORMAL")
        assertEquals(0, tracker.current().totalObserved)

        // Col 1 & 2 get new BLUE pieces refilled (count increase)
        val refilled = pureShift
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.95f))
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.95f))
            .withCell(1, 1, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.95f))
        tracker.observeStableBoard(refilled, "SCORE_RALLY:NORMAL")
        assertEquals(3, tracker.current().counts[PieceColor.BLUE])

        // Low-confidence blue piece must not pollute empirical refill distribution
        val lowConfRefill = refilled
            .withCell(0, 3, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.55f))
            .withCell(1, 3, CellContent.ColorPiece(PieceColor.RED, confidence = 0.95f))
        tracker.observeStableBoard(lowConfRefill, "SCORE_RALLY:NORMAL")
        assertEquals(3, tracker.current().counts[PieceColor.BLUE])

        // Session key change (mode/profile) resets stats cleanly
        tracker.observeStableBoard(b1, "PVP_DAILY:ASSIST")
        assertEquals(0, tracker.current().totalObserved)
    }

    @Test
    fun gravity_anchorsImmovableBlockersInNormalAndAntiGravity() {
        // Vertical 3-match in col 2 at rows 2,3,4? No, put horizontal match at row 3 below a locked blocker at (1,2)
        val b = solidBoard(rows = 5, cols = 5)
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.ORANGE, blocker = BlockerState(locked = true)))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.PURPLE))
            .withCell(3, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(3, 2, CellContent.ColorPiece(PieceColor.YELLOW))
            .withCell(3, 3, CellContent.ColorPiece(PieceColor.RED))
            .withCell(3, 4, CellContent.ColorPiece(PieceColor.RED))
            .withCell(4, 2, CellContent.ColorPiece(PieceColor.YELLOW))

        val simNormal = CascadeSimulator.simulateSwap(
            board = b,
            pair = SwapPair(CellCoord(3, 1), CellCoord(3, 2)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )
        // Locked piece MUST remain anchored at (1, 2)
        val anchoredNormal = simNormal.finalBoard.cellAt(1, 2) as CellContent.ColorPiece
        assertTrue("Expected locked piece to remain at (1,2)", anchoredNormal.blocker.locked)
        assertEquals(PieceColor.ORANGE, anchoredNormal.color)
        // Above-blocker tile at (0,2) must NOT fall through (1,2)
        assertEquals(PieceColor.GREEN, (simNormal.finalBoard.cellAt(0, 2) as CellContent.ColorPiece).color)
        // Below-blocker tile at (2,2) compacts to (3,2) leaving Empty at (2,2) (cannot refill through blocker)
        assertEquals(CellContent.Empty, simNormal.finalBoard.cellAt(2, 2))
        assertEquals(PieceColor.PURPLE, (simNormal.finalBoard.cellAt(3, 2) as CellContent.ColorPiece).color)

        // Anti-gravity: locked blocker at (3,2) prevents (4,2) from rising above row 3
        val bAnti = solidBoard(rows = 5, cols = 5)
            .withCell(1, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.YELLOW))
            .withCell(1, 3, CellContent.ColorPiece(PieceColor.RED))
            .withCell(1, 4, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.PURPLE))
            .withCell(3, 2, CellContent.ColorPiece(PieceColor.ORANGE, blocker = BlockerState(covered = true)))
            .withCell(4, 2, CellContent.ColorPiece(PieceColor.GREEN))

        val simAnti = CascadeSimulator.simulateSwap(
            board = bAnti,
            pair = SwapPair(CellCoord(1, 1), CellCoord(1, 2)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(activeModifiers = setOf(ModifierId.ANTI_GRAVITY)),
            maxCascadeDepth = 1,
            refillRng = null
        )
        val anchoredAnti = simAnti.finalBoard.cellAt(3, 2) as CellContent.ColorPiece
        assertTrue("Expected covered piece to remain anchored at (3,2)", anchoredAnti.blocker.covered)
        assertEquals(PieceColor.GREEN, (simAnti.finalBoard.cellAt(4, 2) as CellContent.ColorPiece).color)
        assertEquals(CellContent.Empty, simAnti.finalBoard.cellAt(2, 2))
    }

    @Test
    fun frozenDefaultThawsIceOnly_configurableRemove_andLockedUnlocksOnBlast() {
        val b = solidBoard(rows = 5, cols = 5)
            .withCell(3, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(3, 1, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(3, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(3, 3, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.YELLOW, blocker = BlockerState(frozen = true)))

        // Default: thaw ice only, keep piece on board!
        val thawOnly = CascadeSimulator.simulateSwap(
            board = b,
            pair = SwapPair(CellCoord(3, 0), CellCoord(3, 1)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(selectedOfficialModeId = "frozen_feud"),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertEquals(1, thawOnly.thawedFrozenCount)
        assertFalse("Default thaw must keep tile coord out of clearedCoords", CellCoord(2, 2) in thawOnly.clearedCoords)
        val cellAfterThaw = thawOnly.finalBoard.cellAt(2, 2)
        assertTrue("Expected YELLOW tile preserved after thaw-only", cellAfterThaw is CellContent.ColorPiece && !cellAfterThaw.blocker.frozen)

        // Configurable rule: thawRemovesPiece = true clears the tile
        val thawRemove = CascadeSimulator.simulateSwap(
            board = b,
            pair = SwapPair(CellCoord(3, 0), CellCoord(3, 1)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(selectedOfficialModeId = "frozen_feud"),
            maxCascadeDepth = 1,
            refillRng = null,
            thawRemovesPiece = true
        )
        assertEquals(1, thawRemove.thawedFrozenCount)
        assertTrue("Expected frozen coord cleared when thawRemovesPiece=true", CellCoord(2, 2) in thawRemove.clearedCoords)

        // Locked piece hit by Bomb+Arrow blast unlocks cleanly without deleting the piece
        val lockBoard = solidBoard(rows = 5, cols = 5)
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.BOMB))
            .withCell(2, 3, CellContent.SpecialPiece(SpecialType.ARROW_H))
            .withCell(4, 3, CellContent.ColorPiece(PieceColor.BLUE, blocker = BlockerState(locked = true)))
        val lockSim = CascadeSimulator.simulateSwap(
            board = lockBoard,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue("Expected locked blocker hit count > 0", lockSim.clearedBlockersCount >= 1)
        val unlocked = lockSim.finalBoard.cellAt(4, 3) as CellContent.ColorPiece
        assertFalse("Expected locked tile to be unlocked after blast", unlocked.blocker.locked)
        assertEquals(PieceColor.BLUE, unlocked.color)
    }

    @Test
    fun crosshairAndFireworkCombosExpandProperly() {
        val crossBoard = solidBoard(rows = 6, cols = 6)
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.CROSSHAIR))
            .withCell(2, 3, CellContent.SpecialPiece(SpecialType.BOMB))
        val crossSim = CascadeSimulator.simulateSwap(
            board = crossBoard,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(crossSim.isSpecialComboSwap)
        // 3-wide row (18) + 3-wide col (18) - 3x3 overlap (9) + 5x5 bomb corners >= 27
        assertTrue("Expected large Crosshair+Bomb blast, got ${crossSim.clearedCoords.size}", crossSim.clearedCoords.size >= 27)

        val fwBoard = solidBoard(rows = 6, cols = 6)
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.FIREWORK))
            .withCell(2, 3, CellContent.SpecialPiece(SpecialType.FIREWORK))
        val fwSim = CascadeSimulator.simulateSwap(
            board = fwBoard,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = kotlin.random.Random(42L)
        )
        assertTrue(fwSim.isSpecialComboSwap)
        assertTrue("Expected Double Firework to clear 3x3 + random strikes (>= 9), got ${fwSim.clearedCoords.size}", fwSim.clearedCoords.size >= 9)

        val fwDetSim = CascadeSimulator.simulateSwap(
            board = fwBoard,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue("Deterministic firework combo must flag cascadeEstimated", fwDetSim.cascadeEstimated)
    }

    @Test
    fun deterministicLightningUpdatesChargeUpperAndRedEstimatesFromRemainingBoard() {
        val pattern = listOf(PieceColor.BLUE, PieceColor.RED, PieceColor.GREEN, PieceColor.YELLOW)
        val cells = MutableList<CellContent>(36) { idx ->
            val r = idx / 6
            val c = idx % 6
            CellContent.ColorPiece(pattern[(r * 2 + c) % pattern.size])
        }
        val b = BoardState(6, 6, cells, PieceColor.PALETTE_6)
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.LIGHTNING))
            .withCell(2, 3, CellContent.SpecialPiece(SpecialType.LIGHTNING))

        val sim = CascadeSimulator.simulateSwap(
            board = b,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.PVP_DAILY,
            params = EventParameters(activeModifiers = setOf(ModifierId.RED_ALERT)),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue("Lightning must flag cascadeEstimated", sim.cascadeEstimated)
        assertTrue("Expected estimated chargeBlueUpper > chargeBlueLower (${sim.chargeBlueUpper} vs ${sim.chargeBlueLower})", sim.chargeBlueUpper > sim.chargeBlueLower)
        assertTrue("Expected estimated opponentRedCharge > 0 under RED_ALERT, got ${sim.opponentRedCharge}", sim.opponentRedCharge > 0)
        assertTrue("Expected estimated clearedRedCount > 0, got ${sim.clearedRedCount}", sim.clearedRedCount > 0)
    }

    @Test
    fun chargeBlueLowerIncludesGuaranteedWave1SpecialChainBlues() {
        // Matching 3 RED at row 2 triggers an ARROW_H on row 2 that contains 3 guaranteed BLUE pieces
        val b = solidBoard(rows = 5, cols = 6)
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.ARROW_H, baseColor = PieceColor.RED))
            .withCell(2, 3, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 4, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 5, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.GREEN))

        // Swap (1,2)=G with (2,2)=ARROW_H? Wait: put RED at (1,2) and GREEN at (2,2) so swapping activates ARROW_H in a RED match!
        val board = b
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(1, 2, CellContent.SpecialPiece(SpecialType.ARROW_H, baseColor = PieceColor.RED))
        val sim = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(1, 2), CellCoord(2, 2)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(
            "Expected chargeBlueLower to include 3 guaranteed BLUE tiles cleared by wave-1 ARROW_H, got ${sim.chargeBlueLower}",
            sim.chargeBlueLower >= 3
        )
    }

    @Test
    fun arrowOrientationConsistentBetweenDetectAndLocalAnalysis() {
        val hBoard = solidBoard(rows = 5, cols = 5)
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 1, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(2, 3, CellContent.ColorPiece(PieceColor.BLUE))

        val localH = MatchDetector.analyzeSwapLocal(hBoard, CellCoord(1, 2), CellCoord(2, 2))
        val detectH = MatchDetector.detect(hBoard.swapped(SwapPair(CellCoord(1, 2), CellCoord(2, 2))))
        assertEquals(SpecialType.ARROW_H, localH?.expectedSpecial)
        assertEquals(SpecialType.ARROW_H, detectH.first().spawnSpecial)

        val vBoard = solidBoard(rows = 5, cols = 5)
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 1, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(3, 2, CellContent.ColorPiece(PieceColor.BLUE))

        val localV = MatchDetector.analyzeSwapLocal(vBoard, CellCoord(2, 1), CellCoord(2, 2))
        val detectV = MatchDetector.detect(vBoard.swapped(SwapPair(CellCoord(2, 1), CellCoord(2, 2))))
        assertEquals(SpecialType.ARROW_V, localV?.expectedSpecial)
        assertEquals(SpecialType.ARROW_V, detectV.first().spawnSpecial)
    }

    @Test
    fun continuousEvPrefersHugeSpecialComboOverSmallMatch4WhenMovesArePlentiful() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                R G B Y O P
                G O P R G Y
                Y LT BM O P R
                O P Y G R G
                B B G B B O
                P R O Y G B
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 0, targetScore = 500, movesRemaining = 8),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH, enableBeam2Ply = false, enableOpponentExpectimax = false),
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations

        val top = res.moves.first()
        assertTrue(
            "Expected LT+BM combo to beat small Match-4 under continuous EV with 8 moves left, got top=${top.swap} combo=${top.isSpecialCombo} extra=${top.simulation.extraMoveCount}",
            top.isSpecialCombo
        )
    }

    @Test
    fun dominantComboDoesNotBypassEvaluationOnSmallScoreRallyGapOrPvpLastMove() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G Y O P
                G LT BM R G
                Y O P G R
                O P R Y G
                P R G O Y
            """.trimIndent()
        )
        val srRes = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 475, targetScore = 500, movesRemaining = 5),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED),
            thermalLevel = ThermalLevel.NORMAL
        ) as EvaluationResult.Recommendations
        assertFalse("Small Score Rally gap (25) must not early-exit past MC", srRes.telemetry.earlyExit)

        RecommendationEngineV2.clearCache()
        val pvpRes = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(currentScore = 0, opponentScore = 0, movesRemaining = 1, movesSource = MoveSource.PIPS),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED),
            thermalLevel = ThermalLevel.NORMAL
        ) as EvaluationResult.Recommendations
        assertFalse("PvP final move of turn must not early-exit past Expectimax", pvpRes.telemetry.earlyExit)
    }

    @Test
    fun weightedUncertaintyPenalizesMatchFormingCellsMoreThanIncidentalBlastCells() {
        val base = solidBoard(rows = 5, cols = 6)
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(1, 2, CellContent.SpecialPiece(SpecialType.ARROW_H, baseColor = PieceColor.RED))
            .withCell(2, 5, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.55f))

        RecommendationEngineV2.clearCache()
        val incidentalRes = RecommendationEngineV2.evaluate(
            board = base,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 0, targetScore = 500, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH, enableBeam2Ply = false, enableOpponentExpectimax = false)
        ) as EvaluationResult.Recommendations
        val swap = SwapPair(CellCoord(1, 2), CellCoord(2, 2)).canonical()
        val incidentalPen = incidentalRes.moves.first { it.swap.canonical() == swap }.uncertainInputPenalty

        val matchFormingBoard = base
            .withCell(2, 5, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.99f))
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.RED, confidence = 0.55f))
        RecommendationEngineV2.clearCache()
        val matchFormingRes = RecommendationEngineV2.evaluate(
            board = matchFormingBoard,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 0, targetScore = 500, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH, enableBeam2Ply = false, enableOpponentExpectimax = false)
        ) as EvaluationResult.Recommendations
        val matchFormingPen = matchFormingRes.moves.first { it.swap.canonical() == swap }.uncertainInputPenalty

        assertTrue(
            "Match-forming low-conf penalty ($matchFormingPen) must exceed incidental blast penalty ($incidentalPen)",
            matchFormingPen > incidentalPen * 2.0
        )
    }

    @Test
    fun adaptiveBeamInMonteCarloScalesByPreset() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                G G Y O P
                P O G P B
                R R Y R P
                Y P R Y O
                O B P O Y
            """.trimIndent()
        )
        val pair = SwapPair(CellCoord(0, 2), CellCoord(1, 2))
        val mOff = MonteCarloRefill.evaluateCandidate(
            board = board,
            boardSignature = board.signature(),
            pair = pair,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(movesRemaining = 5),
            sampleCount = 6,
            refillDistribution = RefillDistribution(),
            enableBeam2Ply = false,
            enableExpectimaxPvP = false,
            maxBeamSamples = 0
        )
        val mOn = MonteCarloRefill.evaluateCandidate(
            board = board,
            boardSignature = board.signature(),
            pair = pair,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(movesRemaining = 5),
            sampleCount = 6,
            refillDistribution = RefillDistribution(),
            enableBeam2Ply = true,
            enableExpectimaxPvP = false,
            maxBeamSamples = EngineSpeedPreset.BALANCED.mcBeamR1Samples,
            maxBeamFollowCheck = 4
        )
        assertEquals(0.0, mOff.beam2PlyEv, 1e-6)
        assertTrue("Expected positive adaptive 2-Ply beam EV inside MC", mOn.beam2PlyEv > 0.0)
        assertTrue(EngineSpeedPreset.DEEP.mcBeamR2Samples > EngineSpeedPreset.BALANCED.mcBeamR2Samples)
        assertEquals(0, EngineSpeedPreset.FLASH.mcBeamR1Samples)
    }
}
