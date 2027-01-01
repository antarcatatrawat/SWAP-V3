package com.example

import com.example.engine.EvaluationResult
import com.example.engine.LoadoutStrategyContext
import com.example.engine.PerkTacticalAdvisor
import com.example.engine.RecommendationEngineV2
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvisor
import com.example.model.BoosterActionKind
import com.example.model.BoardState
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.MoveZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveLoadoutStrategyTest {

    @Test
    fun timingAdvisorDistinguishesReadyRecolorHoldAfterMoveAndChargingRemaining() {
        // 1. Recolor booster ready with Match-5/Lightning creation on #1 -> HOLD_AFTER_MOVE ("Sesudah #1")
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y B P O
                R G Y R Y
                P O R G P
                O Y G P R
            """.trimIndent()
        )
        val recolorRes = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(
                activeBoosterId = "doctor_color",
                isBoosterReady = true,
                movesRemaining = 6
            ),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false)
        ) as EvaluationResult.Recommendations

        assertEquals(BoosterActionKind.HOLD_AFTER_MOVE, recolorRes.timingAdvice.actionKind)
        assertEquals("Sesudah #1", recolorRes.timingAdvice.pillLabel)

        // 2. Charging at 4/7 -> remaining = 3 ("Tahan 4/7")
        val chargingParams = EventParameters(
            activeBoosterId = "doctor_color",
            isBoosterReady = false,
            boosterChargeCurrent = 4,
            boosterChargeTarget = 7,
            movesRemaining = 6
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, chargingParams)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, chargingParams, strategy)
        assertEquals(3, loadout.remainingChargeNeeded)

        val advice = TimingAdvisor.advise(
            mode = GameMode.PVP_STANDARD,
            params = chargingParams,
            topSim = null,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL,
            strategyProfile = strategy,
            loadoutContext = loadout
        )
        assertEquals(BoosterActionKind.HOLD_CHARGING, advice.actionKind)
        assertEquals("Tahan 4/7", advice.pillLabel)
    }

    @Test
    fun deadBoardSuggestsShufflePerkWhenAvailable() {
        val deadBoard = BoardState.fromTokens(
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
            board = deadBoard,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(
                movesRemaining = 5,
                selectedPerkIds = "shuffle" to "hammer",
                perk1Available = true,
                perk2Available = true
            )
        )
        assertTrue(res is EvaluationResult.DeadBoard)
        val dead = res as EvaluationResult.DeadBoard
        assertNotNull(dead.perkAdvice)
        assertEquals("shuffle", dead.perkAdvice?.perkId)
        assertEquals("Shuffle!", dead.perkAdvice?.shortBadge)
    }

    @Test
    fun perkTacticalAdvisorSpotsTeleportComboBetweenNearbySpecials() {
        // Two combinable specials (AH & BM) separated by 1 normal cell at row 1 (col 1 and col 3)
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B Y
                G AH R BM O
                R G Y R Y
                P O R G P
                O Y G P R
            """.trimIndent()
        )
        val params = EventParameters(
            activeBoosterId = "el_magneto",
            selectedPerkIds = "teleport" to "energy_boost",
            movesRemaining = 5
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = params,
            killSwitch = KillSwitchConfig(enableMonteCarlo = false)
        ) as EvaluationResult.Recommendations

        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)
        val tele = PerkTacticalAdvisor.analyze(board, GameMode.PVP_STANDARD, params, strategy, loadout, res.moves)
        assertNotNull(tele)
        assertEquals("teleport", tele?.perkId)
        assertTrue(tele?.useBeforePrimarySwap == true)
        assertEquals(2, tele?.targetCells?.size)
    }

    @Test
    fun nearFullChargeBoostsBlueStarSwapOverEqualNonBlueSwap() {
        RecommendationEngineV2.clearCache()
        // Symmetric board: Blue Match-3 on top row vs Red Match-3 on bottom row
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B Y
                G Y R P O
                O P G Y P
                Y G P O G
                R R O R Y
            """.trimIndent()
        )
        val nearFullParams = EventParameters(
            activeBoosterId = "doctor_color",
            isBoosterReady = false,
            boosterChargeCurrent = 4,
            boosterChargeTarget = 7,
            movesRemaining = 6
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = nearFullParams,
            killSwitch = KillSwitchConfig(enableMonteCarlo = false)
        ) as EvaluationResult.Recommendations

        val best = res.moves.first()
        // Top-row Blue Match-3 produces 3 blue stars -> reaches charge target (4 + 3 = 7)
        assertEquals(0, best.swap.a.row)
    }
}
