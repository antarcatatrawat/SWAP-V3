package com.example

import com.example.engine.CascadeSimulator
import com.example.engine.EvaluationResult
import com.example.engine.MonteCarloRefill
import com.example.engine.RecommendationEngineV2
import com.example.engine.RefillDistribution
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.MoveSource
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineAlgorithmRefinementTest {

    @Test
    fun doubleArrowComboClearsFullCrossAndDoubleBombClears5x5() {
        val arrowsBoard = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G Y P O
                O AH AH G R
                Y P O R G
                G O R Y P
                P Y G O R
            """.trimIndent()
        )
        val arrowSim = CascadeSimulator.simulateSwap(
            board = arrowsBoard,
            pair = SwapPair(CellCoord(1, 1), CellCoord(1, 2)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(arrowSim.isSpecialComboSwap)
        // Row 1 (5 tiles) + Col 2 (5 tiles) - intersection (1) = 9 tiles
        assertEquals(9, arrowSim.clearedCoords.size)

        val bombsBoard = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G Y P O
                O G R G Y
                Y BM BM R G
                G O R Y P
                P Y G O R
            """.trimIndent()
        )
        val bombSim = CascadeSimulator.simulateSwap(
            board = bombsBoard,
            pair = SwapPair(CellCoord(2, 1), CellCoord(2, 2)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(bombSim.isSpecialComboSwap)
        // Double bomb centered at (2,2) with radius 2 covers the entire 5x5 board
        assertEquals(25, bombSim.clearedCoords.size)
    }

    @Test
    fun lightningComboDeterministicEstimateExceedsPlainLightning() {
        val base = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                R G B Y O P
                G B Y O P R
                B Y O P R G
                Y O P R G B
                O P R G B Y
                P R G B Y O
            """.trimIndent()
        )
        val ltBombCells = base.cells.toMutableList().apply {
            this[base.indexOf(2, 2)] = CellContent.SpecialPiece(SpecialType.LIGHTNING)
            this[base.indexOf(2, 3)] = CellContent.SpecialPiece(SpecialType.BOMB)
        }
        val ltArrowCells = base.cells.toMutableList().apply {
            this[base.indexOf(2, 2)] = CellContent.SpecialPiece(SpecialType.LIGHTNING)
            this[base.indexOf(2, 3)] = CellContent.SpecialPiece(SpecialType.ARROW_H)
        }
        val ltOnlyCells = base.cells.toMutableList().apply {
            this[base.indexOf(2, 2)] = CellContent.SpecialPiece(SpecialType.LIGHTNING)
            this[base.indexOf(2, 3)] = CellContent.SpecialPiece(SpecialType.LIGHTNING)
        }

        val ltBombSim = CascadeSimulator.simulateSwap(
            base.copy(cells = ltBombCells), SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            GameMode.SCORE_RALLY, EventParameters(), maxCascadeDepth = 1, refillRng = null
        )
        val ltArrowSim = CascadeSimulator.simulateSwap(
            base.copy(cells = ltArrowCells), SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            GameMode.SCORE_RALLY, EventParameters(), maxCascadeDepth = 1, refillRng = null
        )
        val doubleLtSim = CascadeSimulator.simulateSwap(
            base.copy(cells = ltOnlyCells), SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            GameMode.SCORE_RALLY, EventParameters(), maxCascadeDepth = 1, refillRng = null
        )

        assertTrue("LT+Bomb (${ltBombSim.destroyedCount}) should exceed plain LT (13)", ltBombSim.destroyedCount > 16)
        assertTrue("LT+Arrow (${ltArrowSim.destroyedCount}) should exceed plain LT (13)", ltArrowSim.destroyedCount > 16)
        assertEquals(26, doubleLtSim.destroyedCount)
    }

    @Test
    fun specialValueMultiplierRanksLightningAboveCrosshairBombAndArrow() {
        // Put 4-match Arrow row (R) above 5-match Lightning row (G) so neither triggers a wave-2 cascade
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 6,
            tokenGrid = """
                R R Y R P B
                P O R B Y G
                O Y G P B R
                G G O G G Y
                B P Y O B O
            """.trimIndent()
        )
        RecommendationEngineV2.clearCache()
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 0, targetScore = 500, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH, enableBeam2Ply = false, enableOpponentExpectimax = false),
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations

        val lightningMove = res.moves.firstOrNull { SpecialType.LIGHTNING in it.simulation.createdSpecials }
        val arrowMove = res.moves.firstOrNull {
            SpecialType.LIGHTNING !in it.simulation.createdSpecials &&
                (SpecialType.ARROW_H in it.simulation.createdSpecials || SpecialType.ARROW_V in it.simulation.createdSpecials)
        }
        assertTrue("Expected both Lightning and Arrow spawns: ${res.moves.map { it.swap to it.simulation.createdSpecials }}", lightningMove != null && arrowMove != null)
        assertTrue(
            "Lightning (${lightningMove!!.utilityScore} / ${lightningMove.swap} / ${lightningMove.scoreBreakdown} / w=${lightningMove.simulation.cascadeWaves}) should strictly outscore Arrow (${arrowMove!!.utilityScore} / ${arrowMove.swap} / ${arrowMove.scoreBreakdown} / w=${arrowMove.simulation.cascadeWaves})",
            lightningMove.utilityScore > arrowMove.utilityScore
        )
    }

    @Test
    fun successiveHalvingPreservesRound1McStatsForNonFinalists() {
        RecommendationEngineV2.clearCache()
        // Explicitly crafted 6x6 board with 6 independent horizontal legal 3-matches
        val board = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                R R O R G P
                G O R G Y O
                B B Y B R G
                O G P O Y R
                Y Y G Y P B
                P O R P B G
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 0, targetScore = 500, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED),
            thermalLevel = ThermalLevel.NORMAL,
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations

        assertTrue("Expected at least 4 suggestions, got ${res.moves.size}", res.moves.size >= 4)
        val withMc = res.moves.count { (it.mcSampleCount ?: 0) >= 8 }
        assertTrue(
            "Expected non-finalists to retain Round 1 MC stats (>= 4 with mc>=8), got $withMc: ${res.moves.map { it.mcSampleCount }}",
            withMc >= 4
        )
        assertTrue("Expected fast completion (<= 650ms cold JVM) got ${res.elapsedMs}ms", res.elapsedMs <= 650L)
    }

    @Test
    fun pvpDenialTracksOpponentRedEnergyEvenWithoutRedAlert() {
        RecommendationEngineV2.clearCache()
        // Swapping (0,2)=Y with (1,2)=G completes a Green 3-match at row 0 while leaving Red 3-match R R _ R at row 2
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
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(currentScore = 0, opponentScore = 0, movesRemaining = 7),
            killSwitch = KillSwitchConfig(
                speedPreset = EngineSpeedPreset.BALANCED,
                enableMonteCarlo = false,
                enableBeam2Ply = false,
                enableOpponentExpectimax = true
            ),
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations

        val greenMove = res.moves.firstOrNull { it.swap.canonical() == SwapPair(CellCoord(0, 2), CellCoord(1, 2)).canonical() }
        assertTrue("Expected green move in PvP results", greenMove != null)
        assertTrue(
            "Green move leaves an easy Red match reply for opponent — expected pvpDenialPenalty > 0, got ${greenMove!!.pvpDenialPenalty}",
            greenMove.pvpDenialPenalty > 0.0
        )
    }

    @Test
    fun learnedRefillCumulativeWeightsRemainDeterministic() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y R P O
                R G Y R Y
                P O R G P
                O Y G P R
            """.trimIndent()
        )
        val pair = SwapPair(CellCoord(0, 2), CellCoord(1, 2))
        val dist = RefillDistribution(
            counts = mapOf(PieceColor.BLUE to 40, PieceColor.RED to 2, PieceColor.GREEN to 2, PieceColor.YELLOW to 2, PieceColor.ORANGE to 2, PieceColor.PURPLE to 2)
        )
        val m1 = MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_DAILY, EventParameters(),
            sampleCount = 12, refillDistribution = dist, enableBeam2Ply = false, enableExpectimaxPvP = true
        )
        val m2 = MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_DAILY, EventParameters(),
            sampleCount = 12, refillDistribution = dist, enableBeam2Ply = false, enableExpectimaxPvP = true
        )
        assertEquals(m1.pointsMean, m2.pointsMean, 1e-6)
        assertEquals(m1.opponentExpectimaxPenalty, m2.opponentExpectimaxPenalty, 1e-6)
        assertTrue(m1.isLearnedRefill)
    }

    @Test
    fun pvpWithTwoMovesRemainingUses2PlyBeamAndSkipsDenialUntilLastMove() {
        RecommendationEngineV2.clearCache()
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
        val ks = KillSwitchConfig(
            speedPreset = EngineSpeedPreset.BALANCED,
            enableMonteCarlo = false,
            enableBeam2Ply = true,
            enableOpponentExpectimax = true
        )

        // 2 moves left in PvP (verified PIPS source): keeps turn after 1st move -> 2-Ply Beam active, no opponent denial
        val res2Moves = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(currentScore = 0, opponentScore = 0, movesRemaining = 2, movesSource = MoveSource.PIPS),
            killSwitch = ks,
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations
        assertEquals(2, res2Moves.telemetry.depthReached)
        assertTrue("Expected positive 2-ply beam bonus when PvP has 2 moves left", res2Moves.moves.any { it.beam2PlyBonus > 0.0 })
        assertTrue("Expected 0 PvP denial when PvP has 2 moves left", res2Moves.moves.all { it.pvpDenialPenalty == 0.0 })

        // Do NOT clear cache: verify SimCacheKey separates movesRemaining=2 from movesRemaining=1
        val res1Move = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(currentScore = 0, opponentScore = 0, movesRemaining = 1, movesSource = MoveSource.PIPS),
            killSwitch = ks,
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations
        val greenMove = res1Move.moves.firstOrNull {
            it.swap.canonical() == SwapPair(CellCoord(0, 2), CellCoord(1, 2)).canonical()
        }
        assertTrue("Expected green move when movesRemaining=1", greenMove != null)
        assertEquals(0.0, greenMove!!.beam2PlyBonus, 1e-6)
        assertTrue("Expected PvP denial penalty > 0 on last move (movesRemaining=1)", greenMove.pvpDenialPenalty > 0.0)
    }
}
