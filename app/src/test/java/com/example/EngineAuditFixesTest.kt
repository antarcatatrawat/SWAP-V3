package com.example

import com.example.engine.CascadeSimulator
import com.example.engine.LoadoutStrategyContext
import com.example.engine.MatchDetector
import com.example.engine.ModifierRegistry
import com.example.engine.PairRecommender
import com.example.engine.PerkTacticalAdvisor
import com.example.engine.RecommendationEngineV2
import com.example.engine.SimulationResult
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvisor
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.BoosterActionKind
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.MoveZone
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.UserInventoryProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineAuditFixesTest {

    private fun solidBoard(rows: Int = 7, cols: Int = 7): BoardState {
        val pattern = listOf(
            PieceColor.RED, PieceColor.GREEN, PieceColor.YELLOW,
            PieceColor.PURPLE, PieceColor.WHITE, PieceColor.ORANGE
        )
        val cells = MutableList<CellContent>(rows * cols) { idx ->
            val r = idx / cols
            val c = idx % cols
            CellContent.ColorPiece(pattern[(r * 2 + c) % pattern.size])
        }
        return BoardState(rows = rows, cols = cols, cells = cells)
    }

    private fun BoardState.withCell(r: Int, c: Int, content: CellContent): BoardState {
        val next = cells.toMutableList()
        next[indexOf(r, c)] = content
        return copy(cells = next)
    }

    private fun dummySim(
        directPoints: Int = 6,
        destroyedCount: Int = 3,
        chargeBlueLower: Int = 0,
        opponentRedCharge: Int = 0,
        clearedGreenCount: Int = 0,
        clearedYellowCount: Int = 0,
        clearedLeafCount: Int = 0,
        createdSpecials: List<SpecialType> = emptyList(),
        extraMoveCount: Int = 0
    ): SimulationResult = SimulationResult(
        finalBoard = solidBoard(),
        directPoints = directPoints,
        cappedCheckpointPoints = directPoints,
        destroyedCount = destroyedCount,
        cascadeWaves = 1,
        createdSpecials = createdSpecials,
        triggeredSpecials = emptyList(),
        specialChainCount = 0,
        extraMoveCount = extraMoveCount,
        chargeBlueLower = chargeBlueLower,
        chargeBlueUpper = chargeBlueLower,
        opponentRedCharge = opponentRedCharge,
        mushroomsTriggered = 0,
        clearedCoords = emptySet(),
        cascadeEstimated = false,
        isSpecialComboSwap = false,
        clearedGreenCount = clearedGreenCount,
        clearedYellowCount = clearedYellowCount,
        clearedLeafCount = clearedLeafCount
    )

    @Test
    fun physicalModifierHash_tracksAllModifiers() {
        val base = EventParameters()
        assertNotEquals(
            base.physicalModifierHash(),
            base.copy(activeModifiers = setOf(ModifierId.FIVE_COLORS)).physicalModifierHash()
        )
        assertNotEquals(
            base.copy(activeModifiers = setOf(ModifierId.FIVE_COLORS)).physicalModifierHash(),
            base.copy(activeModifiers = setOf(ModifierId.SEVEN_COLORS)).physicalModifierHash()
        )
        assertNotEquals(
            base.physicalModifierHash(),
            base.copy(activeModifiers = setOf(ModifierId.COLOR_CRYSTALS)).physicalModifierHash()
        )
        assertNotEquals(
            base.physicalModifierHash(),
            base.copy(activeModifiers = setOf(ModifierId.SPRINT)).physicalModifierHash()
        )
    }

    @Test
    fun modifierRegistry_gimmeGreensAndYummyYellowsCheckActualClears() {
        val paramsG = EventParameters(activeModifiers = setOf(ModifierId.GIMME_GREENS))
        val noGreen = ModifierRegistry.evaluateAdjustments(GameMode.PERFECT_HEIST, paramsG, dummySim(clearedGreenCount = 0))
        val withGreen = ModifierRegistry.evaluateAdjustments(GameMode.PERFECT_HEIST, paramsG, dummySim(clearedGreenCount = 4))
        assertEquals(0.0, noGreen.utilityDelta, 1e-6)
        assertTrue(withGreen.utilityDelta > 0.0)

        val paramsY = EventParameters(activeModifiers = setOf(ModifierId.YUMMY_YELLOWS))
        val noYellow = ModifierRegistry.evaluateAdjustments(GameMode.PERFECT_HEIST, paramsY, dummySim(clearedYellowCount = 0))
        val withYellow = ModifierRegistry.evaluateAdjustments(GameMode.PERFECT_HEIST, paramsY, dummySim(clearedYellowCount = 3))
        assertFalse(noYellow.reasons.any { "kuning" in it.lowercase() })
        assertTrue(withYellow.reasons.any { "kuning" in it.lowercase() })
    }

    @Test
    fun modifierRegistry_redAlertDoesNotDoublePenalizeAndJungleJamUsesConfiguredValue() {
        val redParams = EventParameters(activeModifiers = setOf(ModifierId.RED_ALERT))
        val redAdj = ModifierRegistry.evaluateAdjustments(GameMode.PVP_STANDARD, redParams, dummySim(opponentRedCharge = 3))
        assertEquals(0.0, redAdj.utilityDelta, 1e-6)
        assertTrue(redAdj.uncertainties.any { "Red Alert" in it })

        val jjParams = EventParameters(selectedOfficialModeId = "jungle_jam")
        val jjAdj = ModifierRegistry.evaluateAdjustments(GameMode.PERFECT_HEIST, jjParams, dummySim(clearedLeafCount = 2))
        assertEquals(6.0, jjAdj.utilityDelta, 1e-6)
    }

    @Test
    fun matchDetector_rejectsIdenticalColorSwaps() {
        val b = solidBoard()
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 3, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 4, CellContent.ColorPiece(PieceColor.BLUE))
        assertFalse(MatchDetector.mightFormMatchAfterSwap(b, CellCoord(2, 2), CellCoord(2, 3)))
    }

    @Test
    fun cascadeSimulator_thawsFrozenAdjacentAndFlagsBonusColorEnergy() {
        val b = solidBoard()
            .withCell(3, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(3, 1, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(3, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(3, 3, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.YELLOW, blocker = BlockerState(frozen = true)))

        val sim = CascadeSimulator.simulateSwap(
            board = b,
            pair = SwapPair(CellCoord(3, 0), CellCoord(3, 1)),
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(activeMutations = setOf(PermanentMutation.COLOR_BONUS_ENERGY)),
            refillRng = null
        )
        assertEquals(1, sim.thawedFrozenCount)
        assertTrue(sim.includesBonusColorEnergy)
    }

    @Test
    fun timingAdvisor_handlesNullBoosterLockoutAndPvpCreatedSpecial() {
        val rumbleParams = EventParameters(
            selectedOfficialModeId = "match_rumble",
            activeBoosterId = null,
            isBoosterReady = true,
            turnSecondsRemaining = 1
        )
        val lockAdvice = TimingAdvisor.advise(
            mode = GameMode.PVP_STANDARD,
            params = rumbleParams,
            topSim = null,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL
        )
        assertEquals(BoosterActionKind.HOLD_TIMER_OR_CAP, lockAdvice.actionKind)

        val pvpParams = EventParameters(
            selectedOfficialModeId = "pvp_standard",
            activeBoosterId = "firecracker",
            isBoosterReady = true
        )
        val pvpAdvice = TimingAdvisor.advise(
            mode = GameMode.PVP_STANDARD,
            params = pvpParams,
            topSim = dummySim(createdSpecials = listOf(SpecialType.BOMB), extraMoveCount = 0),
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL
        )
        assertNotEquals(BoosterActionKind.HOLD_AFTER_MOVE, pvpAdvice.actionKind)
    }

    @Test
    fun perkTacticalAdvisor_teleportTriesSecondCornerAndMiniCleoLastMove() {
        val b = solidBoard()
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.BOMB))
            .withCell(3, 3, CellContent.SpecialPiece(SpecialType.ARROW_H))
            .withCell(2, 3, CellContent.ColorPiece(PieceColor.RED, blocker = BlockerState(frozen = true)))

        val params = EventParameters(
            selectedPerkIds = "teleport" to "mini_cleo",
            perk1Available = true,
            perk2Available = true,
            movesRemaining = 1
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, params, strategy)
        val adviceTele = PerkTacticalAdvisor.analyze(
            board = b,
            mode = GameMode.PERFECT_HEIST,
            params = params,
            strategy = strategy,
            loadout = loadout,
            topMoves = listOf(
                com.example.engine.MoveRecommendation(
                    rank = 1,
                    swap = SwapPair(CellCoord(0, 0), CellCoord(0, 1)),
                    priorityTier = 5,
                    utilityScore = 10.0,
                    riskProfile = com.example.model.RiskProfile.BALANCED,
                    badgeTag = "",
                    reasons = emptyList(),
                    uncertainties = emptyList(),
                    uncertainInputCells = 0,
                    netMoveCost = 1,
                    cascadeEstimated = false,
                    isSpecialCombo = false,
                    clearedCoords = emptySet(),
                    pointsP25 = null,
                    pointsEv = null,
                    pointsP90 = null,
                    chainDepthMean = null,
                    chainDepthP90 = null,
                    specialChainMean = null,
                    extraMoveChainEv = null,
                    deadBoardRisk = null,
                    chargeRange = 0..0,
                    simulation = dummySim()
                )
            )
        )
        assertNotNull(adviceTele)
        assertEquals("teleport", adviceTele?.perkId)
        assertEquals(CellCoord(3, 2), adviceTele?.targetCells?.get(1))

        val cleoOnlyParams = params.copy(selectedPerkIds = "mini_cleo" to null)
        val cleoLoadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, cleoOnlyParams, strategy)
        val cleoAdvice = PerkTacticalAdvisor.analyze(
            board = b,
            mode = GameMode.PERFECT_HEIST,
            params = cleoOnlyParams,
            strategy = strategy,
            loadout = cleoLoadout,
            topMoves = emptyList()
        )
        assertNotNull(cleoAdvice)
        assertEquals("mini_cleo", cleoAdvice?.perkId)
        assertTrue(cleoAdvice!!.useBeforePrimarySwap)
    }

    @Test
    fun strategyProfileResolver_keepsRedInEnergizedSharedEnergyAndCapsRampUp() {
        val params = EventParameters(
            selectedOfficialModeId = "energized",
            energizedColors = setOf(PieceColor.GREEN, PieceColor.YELLOW),
            activeModifiers = setOf(ModifierId.SHARED_ENERGY, ModifierId.RAMP_UP, ModifierId.LIMITED_ACTIVATIONS),
            boosterActivationsThisTurn = 5
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        assertTrue(PieceColor.RED in strategy.effectiveFillerColors)
        assertTrue(PieceColor.GREEN in strategy.effectiveFillerColors)
        assertEquals(2, strategy.boosterCostDelta)
    }

    @Test
    fun pairRecommender_neverPraisesStarMakerOnEnergized() {
        val params = EventParameters(
            selectedOfficialModeId = "energized"
        )
        val recs = PairRecommender.recommend(
            mode = GameMode.PVP_STANDARD,
            params = params,
            inventory = UserInventoryProfile(isConfigured = false),
            filterByInventory = false,
            maxResults = 3
        )
        assertTrue(recs.none { "Star Maker + Mini Cleo" in it.reason })
    }
}
