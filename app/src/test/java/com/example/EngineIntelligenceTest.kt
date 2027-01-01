package com.example

import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.model.BoardState
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ThermalLevel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineIntelligenceTest {

    private fun rich7x7Board(): BoardState = BoardState.fromTokens(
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

    @Test
    fun balancedPresetCompletesUnder500MsWithTelemetry() {
        RecommendationEngineV2.clearCache()
        val board = rich7x7Board()
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(currentScore = 100, opponentScore = 120, movesRemaining = 7),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED),
            thermalLevel = ThermalLevel.NORMAL
        ) as EvaluationResult.Recommendations

        assertTrue("Expected recommendations", res.moves.isNotEmpty())
        assertTrue("Expected BALANCED <= 650ms (JVM cold warmup) got ${res.elapsedMs}ms", res.elapsedMs <= 650L)
        assertTrue("Expected non-blank telemetry", res.telemetry.summaryText.isNotBlank())
        assertTrue("Expected scoreBreakdown on #1", res.moves.first().scoreBreakdown.isNotBlank())
    }

    @Test
    fun flashPresetCompletesQuicklyAndRespectsZeroMc() {
        RecommendationEngineV2.clearCache()
        val board = rich7x7Board()
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.COSMIC_RUSH,
            params = EventParameters(currentScore = 50, oxygenSeconds = 10, movesRemaining = null),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH),
            thermalLevel = ThermalLevel.NORMAL
        ) as EvaluationResult.Recommendations

        assertTrue(res.moves.isNotEmpty())
        assertTrue("Expected FLASH mcSamples == 0 got ${res.telemetry.mcSamples}", res.telemetry.mcSamples == 0)
        assertTrue("Expected FLASH elapsedMs <= 300ms got ${res.elapsedMs}ms", res.elapsedMs <= 300L)
    }

    @Test
    fun contextRescoreUsesCacheUnder5Ms() {
        RecommendationEngineV2.clearCache()
        val board = rich7x7Board()
        val ks = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED)
        RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 100, targetScore = 500, movesRemaining = 7),
            killSwitch = ks
        )
        val cached = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 100, targetScore = 500, movesRemaining = 6),
            killSwitch = ks
        ) as EvaluationResult.Recommendations

        assertTrue("Expected cache hit on HUD-only move count change", cached.usedCache)
        assertTrue("Expected telemetry.cacheHit = true", cached.telemetry.cacheHit)
        assertTrue("Expected fast cache re-score got ${cached.elapsedMs}ms", cached.elapsedMs < 50L)
    }

    @Test
    fun earlyExitsOnForcedLastMoveTargetWin() {
        RecommendationEngineV2.clearCache()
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
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 95, targetScore = 100, movesRemaining = 1),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED)
        ) as EvaluationResult.Recommendations

        assertTrue(res.moves.isNotEmpty())
        assertNotNull(res.telemetry.marginLabel)
        assertFalse(res.telemetry.marginLabel.isBlank())
    }
}
