package com.example

import com.example.engine.EvaluationResult
import com.example.engine.MonteCarloRefill
import com.example.engine.RecommendationEngineV2
import com.example.engine.RefillDistribution
import com.example.model.BoardState
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineV2Test {

    @Test
    fun zeroMovesReturnsOutOfMovesInsteadOfFakeSwap() {
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                B B O B
                R G Y P
                O R G Y
                P O R G
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(movesRemaining = 0)
        )
        assertTrue(res is EvaluationResult.OutOfMoves)
    }

    @Test
    fun deadBoardReturnsDeadBoardWithoutFakeSwap() {
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                R G Y P
                O B R G
                Y P O B
                R G Y P
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(movesRemaining = 5)
        )
        assertTrue(res is EvaluationResult.DeadBoard)
    }

    @Test
    fun anyMoveAllowsNonMatchingSwapOnDeadBoard() {
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                R G Y P
                O B R G
                Y P O B
                R G Y P
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(activeModifiers = setOf(ModifierId.ANY_MOVE)),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false)
        )
        assertTrue(res is EvaluationResult.Recommendations)
        val recs = (res as EvaluationResult.Recommendations).moves
        assertTrue(recs.isNotEmpty())
        assertEquals("Any Move", recs.first().badgeTag)
    }

    @Test
    fun lastMovePrefersExtraMoveOverOrdinaryMatch3() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y R P O
                R G Y R Y
                P O R G P
                R R G R O
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(movesRemaining = 1, targetScore = 999),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false)
        )
        assertTrue(res is EvaluationResult.Recommendations)
        val best = (res as EvaluationResult.Recommendations).moves.first()
        assertEquals(0, best.netMoveCost)
        assertTrue(best.badgeTag.contains("LAST!"))
    }

    @Test
    fun cacheHitReScoresContextChangesQuickly() {
        RecommendationEngineV2.clearCache()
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
        val first = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(movesRemaining = 6, currentScore = 0),
            thermalLevel = ThermalLevel.MODERATE
        )
        val second = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(movesRemaining = 1, currentScore = 500, targetScore = 550),
            thermalLevel = ThermalLevel.MODERATE
        )
        assertTrue(first is EvaluationResult.Recommendations)
        assertTrue(second is EvaluationResult.Recommendations)
        assertTrue((second as EvaluationResult.Recommendations).usedCache)
    }

    @Test
    fun uncertainBoardEvidenceIsFlaggedAndConfidenceChangesMissCache() {
        RecommendationEngineV2.clearCache()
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
        val uncertainBoard = board.copy(cells = board.cells.map { cell ->
            when (cell) {
                is com.example.model.CellContent.ColorPiece -> cell.copy(confidence = 0.70f)
                is com.example.model.CellContent.SpecialPiece -> cell.copy(confidence = 0.70f)
                else -> cell
            }
        })
        val params = EventParameters(movesRemaining = 6)
        val noMc = KillSwitchConfig(enableMonteCarlo = false)

        val certain = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = params,
            killSwitch = noMc
        ) as EvaluationResult.Recommendations
        val uncertain = RecommendationEngineV2.evaluate(
            board = uncertainBoard,
            mode = GameMode.PERFECT_HEIST,
            params = params,
            killSwitch = noMc
        ) as EvaluationResult.Recommendations

        assertFalse(certain.usedCache)
        assertFalse("A confidence change must not reuse cached base candidates", uncertain.usedCache)
        assertTrue(uncertain.moves.isNotEmpty())
        assertTrue(uncertain.moves.all { it.uncertainInputCells > 0 })
        assertTrue(uncertain.moves.all { move ->
            move.uncertainties.any { it.contains("Pembacaan sel kurang yakin") }
        })
    }

    @Test
    fun crnMonteCarloIsStrictlyDeterministic() {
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
        val dist = RefillDistribution(mapOf(PieceColor.BLUE to 20, PieceColor.RED to 15))
        val m1 = MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_STANDARD, EventParameters(),
            sampleCount = 12, refillDistribution = dist, enableBeam2Ply = false, enableExpectimaxPvP = true
        )
        val m2 = MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_STANDARD, EventParameters(),
            sampleCount = 12, refillDistribution = dist, enableBeam2Ply = false, enableExpectimaxPvP = true
        )
        assertEquals(m1.pointsMean, m2.pointsMean, 1e-6)
        assertEquals(m1.pointsP90, m2.pointsP90, 1e-6)
        assertEquals(m1.opponentExpectimaxPenalty, m2.opponentExpectimaxPenalty, 1e-6)
        assertEquals(m1.extraCascadeProbability, m2.extraCascadeProbability, 1e-6)
        assertTrue(m1.extraCascadeProbability in 0.0..1.0)
    }

    @Test
    fun expiredMonteCarloDeadlineDoesNotReportUnfinishedSamples() {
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
        val metrics = MonteCarloRefill.evaluateCandidate(
            board = board,
            boardSignature = board.signature(),
            pair = com.example.model.SwapPair(CellCoord(0, 2), CellCoord(1, 2)),
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            sampleCount = 20,
            refillDistribution = RefillDistribution(),
            enableBeam2Ply = true,
            enableExpectimaxPvP = true,
            deadlineNanos = System.nanoTime() - 1
        )

        assertEquals(0, metrics.sampleCount)
        assertEquals(0.0, metrics.pointsMean, 1e-6)
    }

    @Test
    fun dirichletSmoothingNeverProducesZeroWeight() {
        val dist = RefillDistribution(mapOf(PieceColor.RED to 50))
        val weights = dist.weightsFor(PieceColor.PALETTE_6)
        assertTrue(weights.values.all { it > 0.0 })
        assertTrue(weights.getValue(PieceColor.RED) > weights.getValue(PieceColor.BLUE))
    }
}
