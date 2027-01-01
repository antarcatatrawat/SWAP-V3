package com.example

import com.example.engine.EvaluationResult
import com.example.engine.MatchDetector
import com.example.engine.RecommendationEngineV2
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SwapDetectionEngineUpgradeTest {

    @Test
    fun analyzeSwapLocalClassifiesAllMajorSwapShapes() {
        // 5-match Lightning swap: swap (0,2)=G with (1,2)=R
        val lightningBoard = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R R G R R
                G O R Y P
                P Y B O G
                O G P B Y
                Y B O G P
            """.trimIndent()
        )
        val ltShape = MatchDetector.analyzeSwapLocal(lightningBoard, CellCoord(0, 2), CellCoord(1, 2))
        assertNotNull(ltShape)
        assertEquals(5, ltShape!!.maxLineLength)
        assertEquals(SpecialType.LIGHTNING, ltShape.expectedSpecial)
        assertTrue(ltShape.grantsExtraMove)
        assertFalse(ltShape.isSpecialCombo)
        assertFalse(ltShape.isDoubleMatch)

        // T-shape Bomb swap: swap (1,2)=O with (1,3)=R -> row 1 (1,0..1,2)=R AND col 2 (1,2..3,2)=R
        val tBombBoard = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                G O P Y B
                R R O R P
                Y P R B O
                O G R Y P
                B Y P O G
            """.trimIndent()
        )
        val bombShape = MatchDetector.analyzeSwapLocal(tBombBoard, CellCoord(1, 2), CellCoord(1, 3))
        assertNotNull(bombShape)
        assertTrue(bombShape!!.formsTOrL)
        assertEquals(SpecialType.BOMB, bombShape.expectedSpecial)
        assertTrue(bombShape.grantsExtraMove)

        // 2x2 Square Crosshair swap: swap (0,1)=O with (0,2)=G -> forms G square at (0,0)(0,1)(1,0)(1,1)
        val sqBoard = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                G O G Y
                G G P R
                R P O B
                Y B R P
            """.trimIndent()
        )
        assertNull(MatchDetector.analyzeSwapLocal(sqBoard, CellCoord(0, 1), CellCoord(0, 2), squareMatchEnabled = false))
        val sqShape = MatchDetector.analyzeSwapLocal(sqBoard, CellCoord(0, 1), CellCoord(0, 2), squareMatchEnabled = true)
        assertNotNull(sqShape)
        assertTrue(sqShape!!.formsSquare2x2)
        assertEquals(SpecialType.CROSSHAIR, sqShape.expectedSpecial)
        assertTrue(sqShape.grantsExtraMove)

        // Double-Match swap: swap (2,1)=R with (2,2)=B -> col 1 (0..2)=B AND col 2 (0..2)=R
        val doubleBoard = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                G B R Y O
                O B R G P
                P R B P G
                Y O P B Y
                O G B O R
            """.trimIndent()
        )
        val dblShape = MatchDetector.analyzeSwapLocal(doubleBoard, CellCoord(2, 1), CellCoord(2, 2))
        assertNotNull(dblShape)
        assertTrue(dblShape!!.isDoubleMatch)
        assertEquals(3, dblShape.maxLineLength)

        // Non-adjacent / out-of-bounds / frozen pieces return null safely
        assertNull(MatchDetector.analyzeSwapLocal(doubleBoard, CellCoord(0, 0), CellCoord(2, 2)))
        assertNull(MatchDetector.analyzeSwapLocal(doubleBoard, CellCoord(0, 0), CellCoord(-1, 0)))
        val frozenBoard = doubleBoard.withCell(
            2, 1,
            CellContent.ColorPiece(PieceColor.RED, blocker = BlockerState(frozen = true))
        )
        assertNull(MatchDetector.analyzeSwapLocal(frozenBoard, CellCoord(2, 1), CellCoord(2, 2)))
    }

    @Test
    fun merge2DoesNotEmitOverlappingDuplicateGroups() {
        // (1,1)=R touches BOTH (1,2)=R and (2,1)=R after moving into (1,1)
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                G Y P O
                O R R G
                P R B Y
                Y O G B
            """.trimIndent()
        )
        val groups = MatchDetector.detect(
            board = board,
            preferredSpawnCells = setOf(CellCoord(1, 1)),
            merge2Enabled = true
        )
        assertEquals(1, groups.size)
        val totalCellRefs = groups.sumOf { it.cells.size }
        val uniqueCells = groups.flatMap { it.cells }.toSet().size
        assertEquals(uniqueCells, totalCellRefs)
        assertEquals(2, uniqueCells)
        assertTrue(groups.first().grantsExtraMove)
    }

    @Test
    fun prioritizedEnumerationRanksCombosAndHighShapesAheadOfRegularMatches() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R R G R R P O
                G O R Y P B G
                P Y O B G O P
                B B Y O P Y B
                O P B R B G O
                Y G P O R P Y
                LT BM G P O B R
            """.trimIndent()
        )
        val ranked = MatchDetector.enumeratePrioritizedSwapShapes(board)
        assertTrue("Expected at least 3 legal swaps, got ${ranked.size}", ranked.size >= 3)

        // #1 must be the bottom-row LT+BM Special Combo
        assertTrue(ranked[0].isSpecialCombo)
        assertEquals(SwapPair(CellCoord(6, 0), CellCoord(6, 1)).canonical(), ranked[0].pair.canonical())

        // #2 must be the top-row 5-match Lightning (ahead of middle-row plain 3-matches!)
        assertEquals(SpecialType.LIGHTNING, ranked[1].expectedSpecial)
        assertEquals(5, ranked[1].maxLineLength)
        assertEquals(SwapPair(CellCoord(0, 2), CellCoord(1, 2)).canonical(), ranked[1].pair.canonical())
    }

    @Test
    fun engineRanksDoubleMatchAbovePlainMatchAndTagsGanda() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                G B R Y O P
                O B R G P Y
                P R B P G O
                O P G Y R B
                Y G P O B G
                P O B G Y O
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 0, targetScore = 500, movesRemaining = 7),
            killSwitch = KillSwitchConfig(
                speedPreset = EngineSpeedPreset.FLASH,
                enableMonteCarlo = false,
                enableBeam2Ply = false,
                enableOpponentExpectimax = false
            ),
            maxSuggestions = 5
        ) as EvaluationResult.Recommendations

        val dblMove = res.moves.firstOrNull {
            it.swap.canonical() == SwapPair(CellCoord(2, 1), CellCoord(2, 2)).canonical()
        }
        assertNotNull("Expected Double-Match move in recommendations", dblMove)
        assertEquals(1, dblMove!!.rank)
        assertTrue(
            "Expected 'Match ganda' reason, got ${dblMove.reasons}",
            dblMove.reasons.any { it.contains("Match ganda", ignoreCase = true) }
        )
        assertTrue("Expected 'Ganda' engine tag, got ${dblMove.engineTags}", "Ganda" in dblMove.engineTags)
    }

    @Test
    fun analyzeSwapLocalNeverMissesFullDetectorMatchesAcrossGrid() {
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
                            val shape = MatchDetector.analyzeSwapLocal(
                                board = board,
                                a = a,
                                b = b,
                                squareMatchEnabled = square,
                                merge2Enabled = merge2
                            )
                            if (full) {
                                assertNotNull(
                                    "analyzeSwapLocal missed match at ($a<->$b, sq=$square, m2=$merge2)",
                                    shape
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
