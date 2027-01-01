package com.example

import com.example.engine.CascadeSimulator
import com.example.engine.MatchDetector
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchAndCascadeTest {

    @Test
    fun detectsFiveInARowAsLightningAtMovedCell() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B B B B
                R G Y P O
                O R G Y P
                P O R G Y
                Y P O R G
            """.trimIndent()
        )
        val preferred = setOf(CellCoord(0, 2))
        val groups = MatchDetector.detect(board, squareMatchEnabled = false, preferredSpawnCells = preferred)
        assertEquals(1, groups.size)
        val g = groups.first()
        assertEquals(SpecialType.LIGHTNING, g.spawnSpecial)
        assertEquals(CellCoord(0, 2), g.spawnCoord)
        assertTrue(g.grantsExtraMove)
    }

    @Test
    fun detectsTShapeAsBombWithoutDoubleCounting() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R R R G Y
                O R P O G
                Y R O G P
                G P Y O R
                O Y G R P
            """.trimIndent()
        )
        val groups = MatchDetector.detect(board)
        assertEquals(1, groups.size)
        val g = groups.first()
        assertEquals(SpecialType.BOMB, g.spawnSpecial)
        assertEquals(5, g.cells.size)
    }

    @Test
    fun detectsSquareMatchAsCrosshairWhenModifierActive() {
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                G G R Y
                G G O P
                R O P G
                Y P G R
            """.trimIndent()
        )
        val off = MatchDetector.detect(board, squareMatchEnabled = false)
        assertTrue(off.isEmpty())
        val on = MatchDetector.detect(board, squareMatchEnabled = true)
        assertEquals(1, on.size)
        assertEquals(SpecialType.CROSSHAIR, on.first().spawnSpecial)
    }

    @Test
    fun bfsChainPropagationHandlesAdjacentSpecialsWithoutLooping() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G Y P O
                O AH AV G R
                Y P O R G
                G O R Y P
                P Y G O R
            """.trimIndent()
        )
        val sim = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(1, 1), CellCoord(1, 2)),
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            maxCascadeDepth = 2,
            refillRng = null
        )
        assertTrue(sim.isSpecialComboSwap)
        assertTrue(sim.destroyedCount >= 8)
        assertTrue(sim.triggeredSpecials.isNotEmpty())
    }

    @Test
    fun repeatedRefillCascadeIsCappedAtEightEvenWhenCallerRequestsMore() {
        val board = BoardState.fromTokens(
            rows = 3,
            cols = 3,
            tokenGrid = """
                R G Y
                G Y R
                R R G
            """.trimIndent()
        )
        val sameBoardSeedProvider: (Int, Int, Int, List<PieceColor>, Map<PieceColor, Double>?) -> PieceColor =
            { _, _, _, _, _ -> PieceColor.RED }
        val sim = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(1, 2), CellCoord(2, 2)),
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            maxCascadeDepth = 100,
            crnRefillProvider = sameBoardSeedProvider
        )

        assertEquals(8, sim.cascadeWaves)
        assertEquals(0, sim.guaranteedCascadeWaves)
        assertEquals(8, CascadeSimulator.MAX_CASCADE_DEPTH)
    }

    @Test
    fun historicalDepthsAndEightWaveEngineCompareOnSameBoardAndRefillSeed() {
        val board = BoardState.fromTokens(
            rows = 3,
            cols = 3,
            tokenGrid = """
                R G Y
                G Y R
                R R G
            """.trimIndent()
        )
        val pair = SwapPair(CellCoord(1, 2), CellCoord(2, 2))
        val sameCrnRefill: (Int, Int, Int, List<PieceColor>, Map<PieceColor, Double>?) -> PieceColor =
            { _, _, _, _, _ -> PieceColor.RED }
        val oldEngine = CascadeSimulator.simulateSwap(
            board, pair, GameMode.PVP_STANDARD, EventParameters(), maxCascadeDepth = 2,
            crnRefillProvider = sameCrnRefill
        )
        val newEngine = CascadeSimulator.simulateSwap(
            board, pair, GameMode.PVP_STANDARD, EventParameters(), maxCascadeDepth = 8,
            crnRefillProvider = sameCrnRefill
        )
        assertEquals(2, oldEngine.cascadeWaves)
        assertEquals(8, newEngine.cascadeWaves)

        val oldMc = com.example.engine.MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_STANDARD, EventParameters(),
            sampleCount = 8, refillDistribution = com.example.engine.RefillDistribution(),
            enableBeam2Ply = false, enableExpectimaxPvP = false, maxCascadeDepth = 4
        )
        val newMc = com.example.engine.MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_STANDARD, EventParameters(),
            sampleCount = 8, refillDistribution = com.example.engine.RefillDistribution(),
            enableBeam2Ply = false, enableExpectimaxPvP = false, maxCascadeDepth = 8
        )
        assertEquals(8, oldMc.sampleCount)
        assertEquals(8, newMc.sampleCount)
        assertTrue(oldMc.chainDepthP90 <= 4.0)
        assertTrue(newMc.chainDepthP90 <= 8.0)

        val report = File("build/reports/engine-comparison.txt")
        report.parentFile?.mkdirs()
        report.writeText(
            "boardSignature=${board.signature()}\n" +
                "refillSeed=constant RED for deterministic path; CRN seed derived from boardSignature + sampleIndex for MC\n" +
                "deterministic waves: historical-depth-2=${oldEngine.cascadeWaves}, eight-wave=${newEngine.cascadeWaves}\n" +
                "MC depth 4: samples=${oldMc.sampleCount}, meanPoints=${oldMc.pointsMean}, meanWaves=${oldMc.chainDepthMean}, p90Waves=${oldMc.chainDepthP90}, extraCascadeRate=${oldMc.extraCascadeProbability}\n" +
                "MC depth 8: samples=${newMc.sampleCount}, meanPoints=${newMc.pointsMean}, meanWaves=${newMc.chainDepthMean}, p90Waves=${newMc.chainDepthP90}, extraCascadeRate=${newMc.extraCascadeProbability}\n"
        )
    }

    @Test
    fun antiGravityAndScoreRallyCapWorkProperly() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G Y P O
                O R G Y P
                P O R G Y
                Y P O R G
                B B O B Y
            """.trimIndent()
        )
        val swap = SwapPair(CellCoord(4, 2), CellCoord(4, 3))
        val params = EventParameters(
            currentScore = 98,
            targetScore = 100,
            checkpoints = listOf(100),
            activeModifiers = setOf(ModifierId.ANTI_GRAVITY)
        )
        val sim = CascadeSimulator.simulateSwap(
            board = board,
            pair = swap,
            mode = GameMode.SCORE_RALLY,
            params = params,
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(sim.directPoints >= 3)
        assertEquals(1, sim.guaranteedCascadeWaves)
        assertTrue(sim.cappedCheckpointPoints <= 2)
        // Refill at bottom row on anti-gravity should leave Unknown at bottom
        assertTrue(sim.finalBoard.cellAt(4, 0) is CellContent.Unknown || sim.finalBoard.cellAt(4, 1) is CellContent.Unknown)
    }

    @Test
    fun nonIntersectingTouchingParallelMatchesStaySeparateAndDoNotSpawnBomb() {
        // Staggered horizontal 3-matches of RED touching orthogonally at column 2 without forming a vertical 3-run
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R R R G Y
                O P R R R
                G Y P O B
                B O G P Y
                Y P B G O
            """.trimIndent()
        )
        val groups = MatchDetector.detect(board, squareMatchEnabled = false)
        assertEquals(2, groups.size)
        assertTrue(groups.all { it.cells.size == 3 })
        assertTrue(groups.all { it.spawnSpecial == null })
        assertTrue(groups.all { !it.grantsExtraMove })
    }
}
