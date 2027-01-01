package com.example.vision

import com.example.engine.CascadeSimulator
import com.example.engine.StrategyProfile
import com.example.engine.StrategyProfileResolver
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.SwapPair

/**
 * Closed-loop post-swap vision audit comparing deterministic physics prediction from
 * [preBoard] + [recommendedSwap] against the settled observed [postBoard].
 * Detects false blocker locks, un-triggered special hallucinations, and low-precision resets
 * before empirical refill/color learners consume the transition.
 */
data class PhysicsDiffReport(
    val isPhysicsConsistent: Boolean,
    val matchPrecision: Float,
    val clearedCoordsVerified: Int,
    val flaggedFalseBlockers: List<CellCoord>,
    val flaggedFalseSpecials: List<CellCoord>,
    val isReliableForLearning: Boolean
)

object PhysicsDiffValidator {

    fun auditTransition(
        preBoard: BoardState,
        recommendedSwap: SwapPair,
        postBoard: BoardState,
        mode: GameMode,
        params: EventParameters,
        strategyProfile: StrategyProfile? = null
    ): PhysicsDiffReport {
        if (preBoard.rows != postBoard.rows || preBoard.cols != postBoard.cols || preBoard.rows <= 0) {
            return PhysicsDiffReport(
                isPhysicsConsistent = false,
                matchPrecision = 0f,
                clearedCoordsVerified = 0,
                flaggedFalseBlockers = emptyList(),
                flaggedFalseSpecials = emptyList(),
                isReliableForLearning = false
            )
        }

        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        val sim = CascadeSimulator.simulateSwap(
            board = preBoard,
            pair = recommendedSwap,
            mode = mode,
            params = params,
            maxCascadeDepth = 2,
            strategyProfile = strategy
        )
        val expectedCleared = sim.clearedCoords
        if (expectedCleared.isEmpty()) {
            return PhysicsDiffReport(
                isPhysicsConsistent = true,
                matchPrecision = 1f,
                clearedCoordsVerified = 0,
                flaggedFalseBlockers = emptyList(),
                flaggedFalseSpecials = emptyList(),
                isReliableForLearning = postBoard.unknownRatio() <= 0.15f
            )
        }

        var changedCount = 0
        var totalTotalChanged = 0
        val falseBlockers = mutableListOf<CellCoord>()
        val falseSpecials = mutableListOf<CellCoord>()

        for (r in 0 until preBoard.rows) {
            for (c in 0 until preBoard.cols) {
                val preCell = preBoard.cellAt(r, c)
                val postCell = postBoard.cellAt(r, c)
                if (!cellsMatchStructurally(preCell, postCell)) {
                    totalTotalChanged++
                }
            }
        }

        for (coord in expectedCleared) {
            if (!cellsMatchStructurally(preBoard.cellAt(coord), postBoard.cellAt(coord))) {
                changedCount++
            }
        }

        // Detect if the player likely played a DIFFERENT legal swap elsewhere on the board
        // (swap coords untouched while several unrelated cells changed cleanly).
        val swapTouched = !cellsMatchStructurally(preBoard.cellAt(recommendedSwap.a), postBoard.cellAt(recommendedSwap.a)) ||
            !cellsMatchStructurally(preBoard.cellAt(recommendedSwap.b), postBoard.cellAt(recommendedSwap.b))
        val likelyAlternateMove = !swapTouched && changedCount == 0 && totalTotalChanged >= 3

        if (!likelyAlternateMove) {
            for (coord in expectedCleared) {
                val preCell = preBoard.cellAt(coord)
                val postCell = postBoard.cellAt(coord)
                val changed = !cellsMatchStructurally(preCell, postCell)
                if (!changed) {
                    // Tile expected to clear stayed identical in place -> check false special or misdetected blocker
                    when {
                        preCell is CellContent.SpecialPiece && !preCell.blocker.isImmovable -> falseSpecials += coord
                        postCell is CellContent.ColorPiece && !postCell.blocker.isNone -> falseBlockers += coord
                        preCell is CellContent.ColorPiece && preCell.blocker.isNone && postCell is CellContent.ColorPiece -> {
                            // A supposedly movable tile refused to move at swap coords -> suspect undetected blocker or wrong frame
                            if (coord == recommendedSwap.a || coord == recommendedSwap.b) {
                                falseBlockers += coord
                            }
                        }
                    }
                }
            }
        }

        // Check if board completely reset (>80% unrelated turnover suggests new match / opponent burst)
        val totalCells = (preBoard.rows * preBoard.cols).coerceAtLeast(1)
        val boardTurnover = totalTotalChanged.toFloat() / totalCells
        val precision = (changedCount.toFloat() / expectedCleared.size.coerceAtLeast(1)).coerceIn(0f, 1f)
        val consistent = if (likelyAlternateMove) {
            boardTurnover <= 0.85f
        } else {
            precision >= 0.45f && boardTurnover <= 0.85f && falseBlockers.size <= 1
        }
        val reliableForLearning = consistent && !likelyAlternateMove && postBoard.unknownRatio() <= 0.15f && boardTurnover <= 0.65f

        return PhysicsDiffReport(
            isPhysicsConsistent = consistent,
            matchPrecision = precision,
            clearedCoordsVerified = changedCount,
            flaggedFalseBlockers = falseBlockers,
            flaggedFalseSpecials = falseSpecials,
            isReliableForLearning = reliableForLearning
        )
    }

    private fun cellsMatchStructurally(a: CellContent, b: CellContent): Boolean = when {
        a === b -> true
        a is CellContent.ColorPiece && b is CellContent.ColorPiece -> a.color == b.color && a.blocker == b.blocker
        a is CellContent.SpecialPiece && b is CellContent.SpecialPiece -> a.type == b.type && a.baseColor == b.baseColor && a.blocker == b.blocker
        a is CellContent.Empty && b is CellContent.Empty -> true
        a is CellContent.Unknown && b is CellContent.Unknown -> true
        else -> false
    }
}
