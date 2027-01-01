package com.example

import com.example.engine.EvaluationResult
import com.example.engine.MatchDetector
import com.example.engine.RecommendationEngineV2
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineRefinementTest {

    @Test
    fun preFilterHasZeroFalseNegativesAgainstFullMatchDetector() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R G B Y O P R
                G R Y B P O G
                B Y O R G P B
                Y B R O P G Y
                O P G Y R B O
                P O B G Y R P
                R G Y O B P R
            """.trimIndent()
        )
        for (square in listOf(false, true)) {
            for (merge2 in listOf(false, true)) {
                for (r in 0 until board.rows) {
                    for (c in 0 until board.cols) {
                        val a = CellCoord(r, c)
                        for (b in listOf(CellCoord(r, c + 1), CellCoord(r + 1, c))) {
                            if (!board.inBounds(b.row, b.col)) continue
                            val full = MatchDetector.detect(
                                board = board.swapped(SwapPair(a, b)),
                                squareMatchEnabled = square,
                                preferredSpawnCells = setOf(a, b),
                                merge2Enabled = merge2
                            ).isNotEmpty()
                            val pre = MatchDetector.mightFormMatchAfterSwap(
                                board = board,
                                a = a,
                                b = b,
                                squareMatchEnabled = square,
                                merge2Enabled = merge2
                            )
                            if (full) {
                                assertTrue(
                                    "Pre-filter missed match at ($a<->$b, sq=$square, m2=$merge2)",
                                    pre
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun positionalBonusRewardsSetupInSoloAndPenalizesHandingComboInPvp() {
        RecommendationEngineV2.clearCache()
        val base = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                Y O P G B
                G P B O Y
                R R G O P
                B Y O P G
                O G P B Y
            """.trimIndent()
        )
        val cells = base.cells.toMutableList()
        // Swap (2,2)=G with (3,2)=R to make a 3-match of R at (2,0)(2,1)(2,2),
        // dropping the Arrow at (0,2) down near the Bomb at (1,3) -> wait: put Bomb at (2,3) and Arrow at (1,2)!
        // When (2,2) clears, Arrow at (1,2) falls to (2,2), right next to Bomb at (2,3) = newly adjacent combo!
        cells[base.indexOf(1, 2)] = CellContent.SpecialPiece(SpecialType.ARROW_H)
        cells[base.indexOf(2, 0)] = CellContent.ColorPiece(PieceColor.RED)
        cells[base.indexOf(2, 1)] = CellContent.ColorPiece(PieceColor.RED)
        cells[base.indexOf(2, 2)] = CellContent.ColorPiece(PieceColor.GREEN)
        cells[base.indexOf(3, 2)] = CellContent.ColorPiece(PieceColor.RED)
        cells[base.indexOf(2, 3)] = CellContent.SpecialPiece(SpecialType.BOMB)
        val testBoard = base.copy(cells = cells)
        val targetSwap = SwapPair(CellCoord(2, 2), CellCoord(3, 2)).canonical()

        val soloRes = RecommendationEngineV2.evaluate(
            board = testBoard,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 0, targetScore = 500, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH, enableBeam2Ply = false, enableOpponentExpectimax = false),
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations
        val soloMove = soloRes.moves.firstOrNull { it.swap.canonical() == targetSwap }
        assertTrue("Expected target swap in Solo results", soloMove != null)
        assertTrue(
            "Solo should reward setting up adjacent specials: ${soloMove!!.reasons} / ${soloMove.scoreBreakdown}",
            soloMove.reasons.any { it.contains("Siapkan kombo", ignoreCase = true) }
        )

        val pvpRes = RecommendationEngineV2.evaluate(
            board = testBoard,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(currentScore = 0, opponentScore = 0, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH, enableBeam2Ply = false, enableOpponentExpectimax = false),
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations
        val pvpMove = pvpRes.moves.firstOrNull { it.swap.canonical() == targetSwap }
        assertTrue("Expected target swap in PvP results", pvpMove != null)
        assertTrue(
            "PvP should warn about leaving adjacent specials to opponent: ${pvpMove!!.reasons} / ${pvpMove.scoreBreakdown}",
            pvpMove.reasons.any { it.contains("buka kombo lawan", ignoreCase = true) }
        )
        assertTrue(
            "Solo utility (${soloMove.utilityScore}) should strictly exceed PvP utility (${pvpMove.utilityScore})",
            soloMove.utilityScore > pvpMove.utilityScore + 30.0
        )
    }

    @Test
    fun highImpactSpecialComboPromotesToTier3() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G B Y O
                G B LT BM P
                B Y O P R
                Y O P R G
                O P R G B
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 0, targetScore = 500, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH)
        ) as EvaluationResult.Recommendations

        val combo = res.moves.firstOrNull { it.isSpecialCombo }
        assertTrue("Expected LT+BM combo in recommendations", combo != null)
        assertEquals(3, combo!!.priorityTier)
    }

    @Test
    fun boosterReadyReducesRedundantBlueChargeUtilityUnlessRampUp() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B G Y O
                G Y B P R
                O P R Y G
                Y R G O P
                P G O R Y
            """.trimIndent()
        )
        val ks = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH, enableBeam2Ply = false, enableOpponentExpectimax = false)
        val charging = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(isBoosterReady = false, movesRemaining = 7),
            killSwitch = ks
        ) as EvaluationResult.Recommendations
        val ready = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(isBoosterReady = true, movesRemaining = 7),
            killSwitch = ks
        ) as EvaluationResult.Recommendations
        val rampUpReady = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(
                isBoosterReady = true,
                movesRemaining = 7,
                activeModifiers = setOf(ModifierId.RAMP_UP)
            ),
            killSwitch = ks
        ) as EvaluationResult.Recommendations

        val blueSwap = SwapPair(CellCoord(0, 2), CellCoord(1, 2)).canonical()
        val uCharging = charging.moves.firstOrNull { it.swap.canonical() == blueSwap }?.utilityScore
        val uReady = ready.moves.firstOrNull { it.swap.canonical() == blueSwap }?.utilityScore
        val uRampUp = rampUpReady.moves.firstOrNull { it.swap.canonical() == blueSwap }?.utilityScore
        assertTrue("Expected blue swap in all evaluations", uCharging != null && uReady != null && uRampUp != null)
        assertTrue("Utility when booster ready ($uReady) must be lower than when charging ($uCharging)", uReady!! < uCharging!!)
        assertTrue("Ramp Up should preserve charge utility ($uRampUp >= $uCharging)", uRampUp!! >= uCharging)
    }

    @Test
    fun upgradedBalancedPresetEvaluatesDeeplyWithinBudget() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R G B Y O P R
                G R Y B P O G
                B Y O R G P B
                Y B R O P G Y
                O P G Y R B O
                P O B G Y R P
                R G Y O B P R
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(currentScore = 100, opponentScore = 120, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED),
            thermalLevel = ThermalLevel.NORMAL
        ) as EvaluationResult.Recommendations

        assertTrue("Expected recommendations", res.moves.isNotEmpty())
        assertTrue("Expected deeper MC samples (>= 8) got ${res.telemetry.mcSamples}", res.telemetry.mcSamples >= 8)
        assertTrue("Expected fast completion (<= 650ms cold JVM) got ${res.elapsedMs}ms", res.elapsedMs <= 650L)
    }
}
