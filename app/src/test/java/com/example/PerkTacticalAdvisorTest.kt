package com.example

import com.example.engine.LoadoutStrategyContext
import com.example.engine.MoveRecommendation
import com.example.engine.PerkTacticalAdvisor
import com.example.engine.SimulationResult
import com.example.engine.StrategyProfileResolver
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.PieceColor
import com.example.model.RiskProfile
import com.example.model.SpecialType
import com.example.model.SwapPair
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerkTacticalAdvisorTest {

    private fun createUniformBoard(rows: Int = 7, cols: Int = 7): BoardState {
        val cells = ArrayList<CellContent>(rows * cols)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val color = PieceColor.PALETTE_6[(r * cols + c) % 6]
                cells.add(CellContent.ColorPiece(color))
            }
        }
        return BoardState(rows = rows, cols = cols, cells = cells, activePalette = PieceColor.PALETTE_6)
    }

    private fun dummySim(
        board: BoardState,
        directPoints: Int = 10,
        destroyedCount: Int = 3,
        chargeBlueLower: Int = 0
    ): SimulationResult = SimulationResult(
        finalBoard = board,
        directPoints = directPoints,
        cappedCheckpointPoints = directPoints,
        destroyedCount = destroyedCount,
        cascadeWaves = 1,
        createdSpecials = emptyList(),
        triggeredSpecials = emptyList(),
        specialChainCount = 0,
        extraMoveCount = 0,
        chargeBlueLower = chargeBlueLower,
        chargeBlueUpper = chargeBlueLower,
        opponentRedCharge = 0,
        mushroomsTriggered = 0,
        clearedCoords = emptySet(),
        cascadeEstimated = false,
        isSpecialComboSwap = false
    )

    private fun dummyMove(board: BoardState, sim: SimulationResult): MoveRecommendation = MoveRecommendation(
        rank = 1,
        swap = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
        priorityTier = 5,
        utilityScore = 10.0,
        riskProfile = RiskProfile.BALANCED,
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
        simulation = sim
    )

    @Test
    fun testEmptyLoadoutReturnsNull() {
        val board = createUniformBoard()
        val params = EventParameters()
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)

        val advice = PerkTacticalAdvisor.analyze(board, GameMode.PVP_STANDARD, params, strategy, loadout, emptyList())
        assertNull(advice)
    }

    @Test
    fun testDeadBoardEmergencyShuffle() {
        val board = createUniformBoard()
        val params = EventParameters(
            selectedPerkIds = "shuffle" to "star_maker",
            perk1Available = true,
            perk2Available = true
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)

        val advice = PerkTacticalAdvisor.analyze(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = params,
            strategy = strategy,
            loadout = loadout,
            topMoves = emptyList(),
            isDeadBoard = true
        )

        assertNotNull(advice)
        assertEquals("shuffle", advice?.perkId)
        assertTrue(advice!!.useBeforePrimarySwap)
    }

    @Test
    fun testDeadBoardEmergencyStarMakerWhenNoShuffle() {
        val board = createUniformBoard()
        val params = EventParameters(
            selectedPerkIds = "star_maker" to "hammer",
            perk1Available = true,
            perk2Available = true
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)

        val advice = PerkTacticalAdvisor.analyze(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = params,
            strategy = strategy,
            loadout = loadout,
            topMoves = emptyList(),
            isDeadBoard = true
        )

        assertNotNull(advice)
        assertEquals("star_maker", advice?.perkId)
        assertTrue(advice!!.useBeforePrimarySwap)
    }

    @Test
    fun testDeadBoardEmergencyHammer() {
        val board = createUniformBoard()
        val params = EventParameters(
            selectedPerkIds = "hammer" to null,
            perk1Available = true
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)

        val advice = PerkTacticalAdvisor.analyze(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = params,
            strategy = strategy,
            loadout = loadout,
            topMoves = emptyList(),
            isDeadBoard = true
        )

        assertNotNull(advice)
        assertEquals("hammer", advice?.perkId)
        assertTrue(advice!!.useBeforePrimarySwap)
        assertTrue(advice.targetCells.isNotEmpty())
    }

    @Test
    fun testEnergyBoostRecommendedBeforeHugeBlast() {
        val board = createUniformBoard()
        val params = EventParameters(
            isBoosterReady = false,
            boosterChargeCurrent = 4,
            boosterChargeTarget = 10,
            selectedPerkIds = "energy_boost" to null,
            perk1Available = true
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)

        val sim = dummySim(board = board, directPoints = 40, destroyedCount = 9, chargeBlueLower = 1)
        val move = dummyMove(board, sim)

        val advice = PerkTacticalAdvisor.analyze(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = params,
            strategy = strategy,
            loadout = loadout,
            topMoves = listOf(move),
            isDeadBoard = false
        )

        assertNotNull(advice)
        assertEquals("energy_boost", advice?.perkId)
        assertTrue(advice!!.useBeforePrimarySwap)
        assertEquals(2, advice.targetCells.size)
    }

    @Test
    fun testTeleportPairsSeparatedSpecials() {
        val rows = 7
        val cols = 7
        val cells = ArrayList<CellContent>(rows * cols)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                cells.add(CellContent.ColorPiece(PieceColor.PALETTE_6[(r * 2 + c) % 6]))
            }
        }
        cells[2 * cols + 2] = CellContent.SpecialPiece(SpecialType.BOMB)
        cells[2 * cols + 4] = CellContent.SpecialPiece(SpecialType.BOMB)
        val boardWithSpecials = BoardState(rows = rows, cols = cols, cells = cells, activePalette = PieceColor.PALETTE_6)

        val params = EventParameters(
            selectedPerkIds = "teleport" to null,
            perk1Available = true
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)

        val sim = dummySim(board = boardWithSpecials, directPoints = 10, destroyedCount = 3)
        val move = dummyMove(boardWithSpecials, sim)

        val advice = PerkTacticalAdvisor.analyze(
            board = boardWithSpecials,
            mode = GameMode.PVP_STANDARD,
            params = params,
            strategy = strategy,
            loadout = loadout,
            topMoves = listOf(move),
            isDeadBoard = false
        )

        assertNotNull(advice)
        assertEquals("teleport", advice?.perkId)
        assertTrue(advice!!.useBeforePrimarySwap)
        assertEquals(2, advice.targetCells.size)
    }
}
