package com.example

import com.example.capture.LiveCaptureSessionBus
import com.example.engine.CascadeSimulator
import com.example.engine.MatchDetector
import com.example.engine.ModifierRegistry
import com.example.engine.PairRecommender
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvisor
import com.example.model.BoardState
import com.example.model.BoosterCatalog
import com.example.model.CalibrationSnapshot
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.LastSetupSnapshot
import com.example.model.ModifierId
import com.example.model.MoveZone
import com.example.model.MutationLabVariant
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModifierCatalog
import com.example.model.PieceColor
import com.example.model.RiskProfile
import com.example.model.SwapPair
import com.example.model.UserInventoryProfile
import com.example.ui.SetupStep
import com.example.ui.SetupWizardState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfficialCatalogWizardAndStrategyTest {

    @After
    fun tearDown() {
        LiveCaptureSessionBus.markServiceStopped(null)
    }

    @Test
    fun officialCatalogMatchesExactCandivoreCounts() {
        val modes = OfficialModeCatalog.allModes
        val daily = modes.filter { it.isDailyMode }
        val solo = modes.filter { it.isSoloEvent }
        val studio = modes.filter { it.isStudio }
        val mods = OfficialModifierCatalog.allModifiers

        assertEquals(47, daily.size)
        assertEquals(8, solo.size)
        assertEquals(10, studio.size)
        assertEquals(31, mods.size)
        assertEquals(9, mods.count { it.overlappingDailyModeId != null })
        assertTrue(modes.any { it.id == "pvp_standard" && !it.isDailyMode && !it.isSoloEvent })
        assertTrue(modes.any { it.id == "match_rumble" && !it.isDailyMode && !it.isSoloEvent })
        assertTrue(modes.any { it.id == "booster_clash" && !it.isDailyMode && !it.isSoloEvent && it.isSpecialFormat })
        assertEquals(58, modes.size)

        val modIds = mods.map { it.id }.toSet()
        assertEquals(31, modIds.size)
        assertEquals(ModifierId.entries.toSet(), modIds + ModifierId.UNKNOWN_MODIFIER)

        val rebalancedCodes = solo.filter { it.hasSoloRebalanceNotice }.map { it.code }.toSet()
        assertEquals(setOf("C1", "C2", "C3", "C4", "C5", "C6"), rebalancedCodes)
    }

    @Test
    fun modifierToggleEnforcesMaxThreeAndConflictAutoSwaps() {
        val s1 = OfficialModifierCatalog.applyModifierToggle(
            current = setOf(ModifierId.FIVE_COLORS, ModifierId.BOOSTED),
            toggled = ModifierId.SEVEN_COLORS,
            overlappingModeModifier = null
        )
        assertEquals(setOf(ModifierId.BOOSTED, ModifierId.SEVEN_COLORS), s1)

        val s2 = OfficialModifierCatalog.applyModifierToggle(
            current = setOf(ModifierId.RED_ALERT),
            toggled = ModifierId.SHARED_ENERGY,
            overlappingModeModifier = null
        )
        assertEquals(setOf(ModifierId.SHARED_ENERGY), s2)

        val s3 = OfficialModifierCatalog.applyModifierToggle(
            current = setOf(ModifierId.FOUR_ROUNDS),
            toggled = ModifierId.SUPER_SPRINT,
            overlappingModeModifier = null
        )
        assertEquals(setOf(ModifierId.SUPER_SPRINT), s3)

        val three = setOf(ModifierId.ANY_MOVE, ModifierId.BOOSTED, ModifierId.GIMME_GREENS)
        val attemptFourth = OfficialModifierCatalog.applyModifierToggle(
            current = three,
            toggled = ModifierId.RAINBOW,
            overlappingModeModifier = null
        )
        assertEquals(three, attemptFourth)

        val withOverlap = OfficialModifierCatalog.applyModifierToggle(
            current = setOf(ModifierId.FIVE_COLORS, ModifierId.ANY_MOVE, ModifierId.BOOSTED),
            toggled = ModifierId.GIMME_GREENS,
            overlappingModeModifier = ModifierId.FIVE_COLORS
        )
        assertTrue(ModifierId.GIMME_GREENS in withOverlap)
    }

    @Test
    fun strategyProfileResolverTranslatesSpecialModePhysics() {
        val showdown = StrategyProfileResolver.resolve(
            GameMode.SHOWDOWN,
            EventParameters(selectedOfficialModeId = "showdown")
        )
        assertTrue(showdown.isIndependentBoard)
        assertFalse(showdown.useOpponentExpectimax)

        val bestTurn = StrategyProfileResolver.resolve(
            GameMode.BEST_TURN_WINS,
            EventParameters(selectedOfficialModeId = "best_turn_wins")
        )
        assertEquals(RiskProfile.OPPORTUNISTIC, bestTurn.defaultRiskProfile)

        val plunderPvp = StrategyProfileResolver.resolve(
            GameMode.PVP_DAILY,
            EventParameters(selectedOfficialModeId = "plunder_pirates")
        )
        assertEquals(5, plunderPvp.blunderOrChestChargeValue)

        val mutationRumble = StrategyProfileResolver.resolve(
            GameMode.MUTATION_LAB,
            EventParameters(
                selectedOfficialModeId = "mutation_lab_daily",
                mutationLabVariant = MutationLabVariant.RUMBLE
            )
        )
        assertTrue(mutationRumble.isTimerContinuous)
        assertTrue(mutationRumble.hardZeroSecondLockout)

        val rumble = StrategyProfileResolver.resolve(
            GameMode.MATCH_RUMBLE,
            EventParameters(selectedOfficialModeId = "match_rumble")
        )
        assertTrue(rumble.hardZeroSecondLockout)
        assertTrue(rumble.isTimerContinuous)
    }

    @Test
    fun arcadeManClearsRowAndSpecialORamaCreatesSpecialOnMatch() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R G B Y P O R
                G R G Y O P G
                B Y R G P Y B
                O B O P R G Y
                Y P G B O R P
                P O Y R G B O
                G B P O Y G R
            """.trimIndent()
        )
        val arcadeBoard = board
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.RED))
        val swap = SwapPair(CellCoord(1, 2), CellCoord(0, 2))

        val arcadeSim = CascadeSimulator.simulateSwap(
            board = arcadeBoard,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "arcade_man"),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue((0 until 7).all { c -> CellCoord(0, c) in arcadeSim.clearedCoords })

        val specialSim = CascadeSimulator.simulateSwap(
            board = arcadeBoard,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(
                selectedOfficialModeId = "pvp_standard",
                activeModifiers = setOf(ModifierId.SPECIAL_O_RAMA)
            ),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(specialSim.createdSpecials.isNotEmpty())
    }

    @Test
    fun floorIsLavaExplodesSecondHitAndExtraMovesHonorsCustomX() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B B G Y P O
                G Y R O P B G
                B O G Y B R P
                P R Y B O G Y
                Y G P R B O R
                O P R G Y B P
                R Y G B P O B
            """.trimIndent()
        )
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(1, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(0, 3, CellContent.ColorPiece(PieceColor.RED))
        val swap = SwapPair(CellCoord(1, 1), CellCoord(0, 1))

        val lavaSim = CascadeSimulator.simulateSwap(
            board = board,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(
                selectedOfficialModeId = "the_floor_is_lava",
                floorIsLavaHits = mapOf(2 to 1)
            ),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(2 in lavaSim.lavaTriggeredCols)
        assertTrue(lavaSim.destroyedCount >= 7)

        val extra5 = CascadeSimulator.simulateSwap(
            board = board,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(
                selectedOfficialModeId = "extra_moves",
                extraMoveMinMatch = 5
            ),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertEquals(0, extra5.extraMoveCount)
    }

    @Test
    fun merge2DetectsSize2PairOnlyWhenTouchingSwappedCells() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R G B Y P O R
                G Y R B O P G
                B Y G O P R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent()
        )
        val swap = SwapPair(CellCoord(0, 0), CellCoord(1, 0))
        val swapped = board.swapped(swap)
        val groups = MatchDetector.detect(
            board = swapped,
            preferredSpawnCells = setOf(swap.a, swap.b),
            merge2Enabled = true
        )
        val matched = groups.flatMap { it.cells }.toSet()
        assertTrue(CellCoord(0, 0) in matched && CellCoord(0, 1) in matched)
        assertTrue(groups.any { it.grantsExtraMove })

        val noTouch = MatchDetector.detect(
            board = swapped,
            preferredSpawnCells = setOf(CellCoord(6, 6)),
            merge2Enabled = true
        )
        val noTouchCells = noTouch.flatMap { it.cells }.toSet()
        assertFalse(CellCoord(0, 0) in noTouchCells && CellCoord(0, 1) in noTouchCells)
    }

    @Test
    fun colorCrushClearsNonEnergyAndPreservesBlue() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                B R G Y P O R
                R B B Y O P G
                G Y R G P Y B
                O B O P R G Y
                Y P G B O R P
                P O Y R G B O
                G B P O Y G R
            """.trimIndent()
        )
        val setup = board
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(4, 4, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(6, 6, CellContent.ColorPiece(PieceColor.GREEN))
        val sim = CascadeSimulator.simulateSwap(
            board = setup,
            pair = SwapPair(CellCoord(1, 2), CellCoord(0, 2)),
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "color_crush"),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(sim.destroyedCount > 3)
        assertTrue(CellCoord(6, 6) in sim.clearedCoords)
        assertFalse(CellCoord(4, 4) in sim.clearedCoords)
    }

    @Test
    fun timingAdvisorAndBoosterCostFollowSuperSprintAndLimitedActivations() {
        val booster = BoosterCatalog.findById("firecracker")!!
        val normalCost = BoosterCatalog.effectiveChargeCost(booster, EventParameters())
        val superSprintCost = BoosterCatalog.effectiveChargeCost(
            booster,
            EventParameters(activeModifiers = setOf(ModifierId.SUPER_SPRINT))
        )
        assertEquals(6, normalCost)
        assertEquals(3, superSprintCost)

        val sim = CascadeSimulator.simulateSwap(
            board = BoardState.fromTokens(
                7, 7,
                """
                    R B G Y P O R
                    G R G O P B G
                    B Y B P R Y B
                    O B O Y G G Y
                    Y P G B O R P
                    P O Y R G B O
                    G B P O Y G R
                """.trimIndent()
            ).withCell(0, 2, CellContent.ColorPiece(PieceColor.RED)),
            pair = SwapPair(CellCoord(1, 1), CellCoord(0, 1)),
            mode = GameMode.PVP_DAILY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )

        val lockedByLimit = TimingAdvisor.advise(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(
                activeBoosterId = "firecracker",
                isBoosterReady = true,
                boosterActivationsThisTurn = 2,
                activeModifiers = setOf(ModifierId.LIMITED_ACTIVATIONS)
            ),
            topSim = sim,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL
        )
        assertTrue(lockedByLimit.shortChip.contains("2/ronde"))

        val lockedAtZeroRumble = TimingAdvisor.advise(
            mode = GameMode.MATCH_RUMBLE,
            params = EventParameters(
                selectedOfficialModeId = "match_rumble",
                activeBoosterId = "firecracker",
                isBoosterReady = true,
                turnSecondsRemaining = 0
            ),
            topSim = sim,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL
        )
        assertTrue(lockedAtZeroRumble.shortChip.contains("0d"))
    }

    @Test
    fun modifierRegistryDifferentiatesVerticalRushAndMatchAndHatch() {
        val dummyBoard = BoardState.fromTokens(
            7, 7,
            """
                R B G Y P O R
                G R G O P B G
                B Y B P R Y B
                O B O Y G G Y
                Y P G B O R P
                P O Y R G B O
                G B P O Y G R
            """.trimIndent()
        )
        val verticalBoard = dummyBoard
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(1, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 1, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.GREEN))
        val verticalSim = CascadeSimulator.simulateSwap(
            verticalBoard,
            SwapPair(CellCoord(2, 1), CellCoord(2, 0)),
            GameMode.PVP_DAILY,
            EventParameters(selectedOfficialModeId = "vertical_rush"),
            maxCascadeDepth = 1,
            refillRng = null
        )

        val vRes = ModifierRegistry.evaluateAdjustments(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "vertical_rush"),
            sim = verticalSim
        )
        assertTrue(vRes.utilityDelta > 0.0)

        val mhSim = verticalSim.copy(extraMoveCount = 1)
        val mhRes = ModifierRegistry.evaluateAdjustments(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "match_and_hatch"),
            sim = mhSim
        )
        assertTrue(mhRes.utilityDelta > 0.0)
    }

    @Test
    fun pairRecommenderAdaptsTop3PerOfficialModeAndWizardGateRequiresAllThreeSteps() {
        val inv = UserInventoryProfile(isConfigured = false, trophyCount = 30_000)
        val matchHatchPairs = PairRecommender.recommend(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "match_and_hatch"),
            inventory = inv,
            filterByInventory = false,
            officialMode = OfficialModeCatalog.findById("match_and_hatch"),
            maxResults = 3
        )
        assertEquals(3, matchHatchPairs.size)
        assertEquals(3, matchHatchPairs.map { it.booster.id }.toSet().size)

        val step0 = SetupWizardState()
        assertFalse(step0.canStartOverlay)
        val step1Done = step0.copy(modeConfirmed = true, currentStep = SetupStep.MODIFIER)
        assertFalse(step1Done.canStartOverlay)
        val step2Done = step1Done.copy(modifierConfirmed = true, currentStep = SetupStep.PAIR)
        assertFalse(step2Done.canStartOverlay)
        val step3Done = step2Done.copy(selectedPair = matchHatchPairs.first(), pairConfirmed = true)
        assertTrue(step3Done.canStartOverlay)

        val snap = CalibrationSnapshot(
            lastSetupSnapshot = LastSetupSnapshot(
                officialModeId = "vertical_rush",
                modifiers = setOf(ModifierId.BOOSTED, ModifierId.FIVE_COLORS),
                boosterId = matchHatchPairs.first().booster.id,
                perk1Id = matchHatchPairs.first().perk1.id,
                perk2Id = matchHatchPairs.first().perk2.id
            )
        )
        assertNotNull(snap.lastSetupSnapshot)
        assertNull(OfficialModeCatalog.findById("non_existent_mode"))

        val baseParams = EventParameters(selectedOfficialModeId = "vertical_rush")
        LiveCaptureSessionBus.updateConfig {
            it.copy(mode = GameMode.PVP_DAILY, params = baseParams)
        }
        LiveCaptureSessionBus.lockWizardBaseline(GameMode.PVP_DAILY, baseParams)
        assertFalse(LiveCaptureSessionBus.state.value.setupChangedInOverlay)
        LiveCaptureSessionBus.toggleModifier(ModifierId.BOOSTED)
        assertTrue(LiveCaptureSessionBus.state.value.setupChangedInOverlay)
    }
}
