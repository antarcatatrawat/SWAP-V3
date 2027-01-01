package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair

/**
 * Connected-component match shape detector preventing double-counting on
 * overlapping T/L/5-in-a-row/2x2 intersections and computing exact special spawn
 * coordinates (preferring the player's moved cell when part of the group).
 */
data class MatchGroup(
    val color: PieceColor,
    val cells: Set<CellCoord>,
    val spawnSpecial: SpecialType?,
    val spawnCoord: CellCoord,
    val grantsExtraMove: Boolean,
    val isHorizontalRun: Boolean,
    val isVerticalRun: Boolean,
    val isSquareMatch: Boolean,
    val maxLineLength: Int
)

/**
 * Fast local tactical classification of a single adjacent swap before running
 * full cascade simulation. Enables priority-first evaluation under tight time
 * budgets and eliminates duplicate swap-scanning logic across the engine.
 */
data class SwapShape(
    val pair: SwapPair,
    val isSpecialCombo: Boolean,
    val maxLineLength: Int,
    val formsTOrL: Boolean,
    val formsSquare2x2: Boolean,
    val isDoubleMatch: Boolean,
    val isMerge2: Boolean,
    val expectedSpecial: SpecialType?,
    val grantsExtraMove: Boolean,
    val priorityScore: Int,
    val primaryAnchor: CellCoord
)

object MatchDetector {

    private data class Run(val color: PieceColor, val cells: List<CellCoord>, val horizontal: Boolean)

    fun detect(
        board: BoardState,
        squareMatchEnabled: Boolean = false,
        preferredSpawnCells: Set<CellCoord> = emptySet(),
        extraMoveMinMatch: Int = 4,
        merge2Enabled: Boolean = false
    ): List<MatchGroup> {
        val runs = mutableListOf<Run>()

        // Horizontal runs >= 3
        for (r in 0 until board.rows) {
            var c = 0
            while (c < board.cols) {
                val col = matchableColor(board.cellAt(r, c))
                if (col == null) {
                    c++
                    continue
                }
                var end = c + 1
                while (end < board.cols && matchableColor(board.cellAt(r, end)) == col) end++
                if (end - c >= 3) {
                    runs += Run(col, (c until end).map { CellCoord(r, it) }, horizontal = true)
                }
                c = end
            }
        }

        // Vertical runs >= 3
        for (c in 0 until board.cols) {
            var r = 0
            while (r < board.rows) {
                val col = matchableColor(board.cellAt(r, c))
                if (col == null) {
                    r++
                    continue
                }
                var end = r + 1
                while (end < board.rows && matchableColor(board.cellAt(end, c)) == col) end++
                if (end - r >= 3) {
                    runs += Run(col, (r until end).map { CellCoord(it, c) }, horizontal = false)
                }
                r = end
            }
        }

        // 2x2 Square Match groups when modifier active
        val squareGroups = mutableListOf<Pair<PieceColor, List<CellCoord>>>()
        if (squareMatchEnabled) {
            for (r in 0 until board.rows - 1) {
                for (c in 0 until board.cols - 1) {
                    val col = matchableColor(board.cellAt(r, c)) ?: continue
                    if (matchableColor(board.cellAt(r, c + 1)) == col &&
                        matchableColor(board.cellAt(r + 1, c)) == col &&
                        matchableColor(board.cellAt(r + 1, c + 1)) == col
                    ) {
                        squareGroups += col to listOf(
                            CellCoord(r, c),
                            CellCoord(r, c + 1),
                            CellCoord(r + 1, c),
                            CellCoord(r + 1, c + 1)
                        )
                    }
                }
            }
        }

        // Merge 2: adjacent pairs of size 2 touching preferredSpawnCells (the moved tiles)
        val merge2Pairs = mutableListOf<Run>()
        if (merge2Enabled && preferredSpawnCells.isNotEmpty()) {
            val occupiedByLargerMatch = mutableSetOf<CellCoord>().apply {
                runs.forEach { addAll(it.cells) }
                squareGroups.forEach { addAll(it.second) }
            }
            for (r in 0 until board.rows) {
                for (c in 0 until board.cols) {
                    val a = CellCoord(r, c)
                    val colA = matchableColor(board.cellAt(a)) ?: continue
                    if (a in occupiedByLargerMatch) continue
                    val right = CellCoord(r, c + 1)
                    if (board.inBounds(right.row, right.col) &&
                        right !in occupiedByLargerMatch &&
                        matchableColor(board.cellAt(right)) == colA &&
                        (a in preferredSpawnCells || right in preferredSpawnCells)
                    ) {
                        merge2Pairs += Run(colA, listOf(a, right), horizontal = true)
                    }
                    val down = CellCoord(r + 1, c)
                    if (board.inBounds(down.row, down.col) &&
                        down !in occupiedByLargerMatch &&
                        matchableColor(board.cellAt(down)) == colA &&
                        (a in preferredSpawnCells || down in preferredSpawnCells)
                    ) {
                        merge2Pairs += Run(colA, listOf(a, down), horizontal = false)
                    }
                }
            }
        }

        if (runs.isEmpty() && squareGroups.isEmpty() && merge2Pairs.isEmpty()) return emptyList()

        // Group same-color overlapping shapes into connected components via shape-internal adjacency
        // (touching non-intersecting parallel/perpendicular runs stay separate, never forming a false Bomb)
        val colorAdjacency = mutableMapOf<PieceColor, MutableMap<CellCoord, MutableSet<CellCoord>>>()
        val cellHasHRun = mutableSetOf<CellCoord>()
        val cellHasVRun = mutableSetOf<CellCoord>()
        val cellHasSquare = mutableSetOf<CellCoord>()

        fun linkShape(color: PieceColor, cells: List<CellCoord>) {
            val adj = colorAdjacency.getOrPut(color) { mutableMapOf() }
            for (cell in cells) {
                adj.getOrPut(cell) { mutableSetOf() }
            }
            for (i in 0 until cells.size - 1) {
                val u = cells[i]
                val v = cells[i + 1]
                adj.getValue(u).add(v)
                adj.getValue(v).add(u)
            }
        }

        for (run in runs) {
            linkShape(run.color, run.cells)
            if (run.horizontal) cellHasHRun.addAll(run.cells) else cellHasVRun.addAll(run.cells)
        }
        for ((col, sq) in squareGroups) {
            val adj = colorAdjacency.getOrPut(col) { mutableMapOf() }
            for (u in sq) {
                val set = adj.getOrPut(u) { mutableSetOf() }
                for (v in sq) {
                    if (u != v) set.add(v)
                }
            }
            cellHasSquare.addAll(sq)
        }

        val minExtra = extraMoveMinMatch.coerceIn(3, 6)
        val result = mutableListOf<MatchGroup>()
        for ((color, adj) in colorAdjacency) {
            val unvisited = adj.keys.toMutableSet()
            while (unvisited.isNotEmpty()) {
                val start = unvisited.first()
                val component = mutableSetOf<CellCoord>()
                val queue = ArrayDeque<CellCoord>()
                queue.add(start)
                unvisited.remove(start)
                while (queue.isNotEmpty()) {
                    val cur = queue.removeFirst()
                    component.add(cur)
                    val neighbors = adj[cur] ?: continue
                    for (n in neighbors) {
                        if (n in unvisited) {
                            unvisited.remove(n)
                            queue.add(n)
                        }
                    }
                }

                // Compute max straight line length strictly within this component
                val maxH = maxLineInSet(component, horizontal = true)
                val maxV = maxLineInSet(component, horizontal = false)
                val maxLine = maxOf(maxH, maxV)
                val hasH = component.any { it in cellHasHRun }
                val hasV = component.any { it in cellHasVRun }
                val hasSquare = squareMatchEnabled && component.any { it in cellHasSquare }

                val spawnSpecial = when {
                    maxLine >= 5 -> SpecialType.LIGHTNING
                    hasSquare && (hasH || hasV) -> SpecialType.CROSSHAIR
                    hasH && hasV && component.size >= 5 -> SpecialType.BOMB
                    maxLine == 4 -> if (maxH > maxV) SpecialType.ARROW_H else SpecialType.ARROW_V
                    hasSquare -> SpecialType.CROSSHAIR
                    else -> null
                }

                val grantsExtraMove = maxLine >= minExtra ||
                    (hasH && hasV && component.size >= maxOf(5, minExtra)) ||
                    hasSquare

                val spawnCoord = preferredSpawnCells.firstOrNull { it in component }
                    ?: pickGeometricCenter(component)

                result += MatchGroup(
                    color = color,
                    cells = component,
                    spawnSpecial = spawnSpecial,
                    spawnCoord = spawnCoord,
                    grantsExtraMove = grantsExtraMove,
                    isHorizontalRun = maxH >= 3,
                    isVerticalRun = maxV >= 3,
                    isSquareMatch = hasSquare,
                    maxLineLength = maxLine
                )
            }
        }

        // Emit Merge 2 groups (isolated size-2 pairs touching swapped coordinates) without double-counting overlapping pairs
        val coveredBy3Plus = result.flatMap { it.cells }.toSet()
        val emittedMerge2Cells = mutableSetOf<CellCoord>()
        for (m2 in merge2Pairs) {
            if (m2.cells.any { it in coveredBy3Plus || it in emittedMerge2Cells }) continue
            val pairSet = m2.cells.toSet()
            emittedMerge2Cells.addAll(pairSet)
            val spawn = preferredSpawnCells.firstOrNull { it in pairSet } ?: m2.cells.first()
            result += MatchGroup(
                color = m2.color,
                cells = pairSet,
                spawnSpecial = null,
                spawnCoord = spawn,
                grantsExtraMove = true,
                isHorizontalRun = m2.horizontal,
                isVerticalRun = !m2.horizontal,
                isSquareMatch = false,
                maxLineLength = 2
            )
        }

        return result
    }

    private fun matchableColor(content: CellContent): PieceColor? = when (content) {
        is CellContent.ColorPiece -> if (content.blocker.isImmovable) null else content.color
        is CellContent.SpecialPiece -> if (content.blocker.isImmovable) null else content.baseColor
        else -> null
    }

    /**
     * Zero-allocation O(1) pre-filter checking whether swapping [a] and [b] can create
     * any match (3-in-a-row, optional 2x2 square, or optional Merge-2 pair) centered at
     * [a] or [b], avoiding unnecessary board copies and full-grid scans.
     */
    fun mightFormMatchAfterSwap(
        board: BoardState,
        a: CellCoord,
        b: CellCoord,
        squareMatchEnabled: Boolean = false,
        merge2Enabled: Boolean = false
    ): Boolean {
        val colA = matchableColor(board.cellAt(a))
        val colB = matchableColor(board.cellAt(b))
        if (colA == null && colB == null) return false
        if (colA == colB) return false
        if (colB != null && formsLocalMatchAt(board, a, colB, a, b, colA, colB, squareMatchEnabled, merge2Enabled)) {
            return true
        }
        if (colA != null && formsLocalMatchAt(board, b, colA, a, b, colA, colB, squareMatchEnabled, merge2Enabled)) {
            return true
        }
        return false
    }

    private fun colorAfterSwap(
        board: BoardState,
        r: Int,
        c: Int,
        a: CellCoord,
        b: CellCoord,
        colA: PieceColor?,
        colB: PieceColor?
    ): PieceColor? = when {
        r == a.row && c == a.col -> colB
        r == b.row && c == b.col -> colA
        else -> matchableColor(board.cellAt(r, c))
    }

    private fun formsLocalMatchAt(
        board: BoardState,
        center: CellCoord,
        target: PieceColor,
        a: CellCoord,
        b: CellCoord,
        colA: PieceColor?,
        colB: PieceColor?,
        squareMatchEnabled: Boolean,
        merge2Enabled: Boolean
    ): Boolean {
        val r = center.row
        val c = center.col

        // Horizontal run
        var hCount = 1
        var cc = c - 1
        while (cc >= 0 && colorAfterSwap(board, r, cc, a, b, colA, colB) == target) {
            hCount++
            if (hCount >= 3) return true
            cc--
        }
        cc = c + 1
        while (cc < board.cols && colorAfterSwap(board, r, cc, a, b, colA, colB) == target) {
            hCount++
            if (hCount >= 3) return true
            cc++
        }

        // Vertical run
        var vCount = 1
        var rr = r - 1
        while (rr >= 0 && colorAfterSwap(board, rr, c, a, b, colA, colB) == target) {
            vCount++
            if (vCount >= 3) return true
            rr--
        }
        rr = r + 1
        while (rr < board.rows && colorAfterSwap(board, rr, c, a, b, colA, colB) == target) {
            vCount++
            if (vCount >= 3) return true
            rr++
        }

        if (merge2Enabled && (hCount >= 2 || vCount >= 2)) return true

        if (squareMatchEnabled) {
            for (dr in -1..0) {
                for (dc in -1..0) {
                    val topR = r + dr
                    val leftC = c + dc
                    if (topR >= 0 && leftC >= 0 && topR + 1 < board.rows && leftC + 1 < board.cols) {
                        if (colorAfterSwap(board, topR, leftC, a, b, colA, colB) == target &&
                            colorAfterSwap(board, topR, leftC + 1, a, b, colA, colB) == target &&
                            colorAfterSwap(board, topR + 1, leftC, a, b, colA, colB) == target &&
                            colorAfterSwap(board, topR + 1, leftC + 1, a, b, colA, colB) == target
                        ) {
                            return true
                        }
                    }
                }
            }
        }
        return false
    }

    private class LocalEndpointEval(
        val hLen: Int,
        val vLen: Int,
        val maxLine: Int,
        val isTL: Boolean,
        val hasSquare: Boolean,
        val isMerge2Only: Boolean,
        val special: SpecialType?,
        val grantsExtra: Boolean,
        val score: Int
    ) {
        val isMatch: Boolean get() = maxLine >= 3 || hasSquare || isMerge2Only
    }

    /**
     * Classifies a swap between adjacent coordinates [a] and [b] in O(1) time
     * with zero board copies. Returns null if the swap is illegal (immovable,
     * out-of-bounds, non-adjacent, or forms neither a combo nor a match).
     */
    fun analyzeSwapLocal(
        board: BoardState,
        a: CellCoord,
        b: CellCoord,
        squareMatchEnabled: Boolean = false,
        extraMoveMinMatch: Int = 4,
        merge2Enabled: Boolean = false,
        colorCrystalsActive: Boolean = false
    ): SwapShape? {
        if (!board.inBounds(a.row, a.col) || !board.inBounds(b.row, b.col)) return null
        val pair = SwapPair(a, b)
        if (!pair.isAdjacent()) return null
        if (!board.isMovable(a) || !board.isMovable(b)) return null

        val ca = board.cellAt(a)
        val cb = board.cellAt(b)
        val isCombo = (ca is CellContent.SpecialPiece && ca.type.isCombinableSpecial) &&
            (cb is CellContent.SpecialPiece && cb.type.isCombinableSpecial)
        if (isCombo) {
            val spA = ca.type
            val spB = cb.type
            return SwapShape(
                pair = pair,
                isSpecialCombo = true,
                maxLineLength = 0,
                formsTOrL = false,
                formsSquare2x2 = false,
                isDoubleMatch = false,
                isMerge2 = false,
                expectedSpecial = null,
                grantsExtraMove = false,
                priorityScore = comboPriorityScore(spA, spB, colorCrystalsActive),
                primaryAnchor = a
            )
        }

        val colA = matchableColor(ca)
        val colB = matchableColor(cb)
        if (colA == null && colB == null) return null
        if (colA == colB) return null

        val minExtra = extraMoveMinMatch.coerceIn(3, 6)
        val eA = if (colB != null) {
            evalEndpointAfterSwap(board, a, colB, a, b, colA, colB, minExtra, squareMatchEnabled, merge2Enabled)
        } else null
        val eB = if (colA != null) {
            evalEndpointAfterSwap(board, b, colA, a, b, colA, colB, minExtra, squareMatchEnabled, merge2Enabled)
        } else null

        val matchA = eA?.isMatch == true
        val matchB = eB?.isMatch == true
        if (!matchA && !matchB) return null

        val isDoubleMatch = matchA && matchB
        val bestSpecial = pickHigherSpecial(eA?.special, eB?.special)
        val maxLine = maxOf(eA?.maxLine ?: 0, eB?.maxLine ?: 0)
        val formsTL = (eA?.isTL == true) || (eB?.isTL == true)
        val formsSquare = (eA?.hasSquare == true) || (eB?.hasSquare == true)
        val isMerge2 = (eA?.isMerge2Only == true) || (eB?.isMerge2Only == true)
        val grantsExtra = (eA?.grantsExtra == true) || (eB?.grantsExtra == true)
        val doubleBonus = if (isDoubleMatch) 14 else 0
        val priority = (eA?.score ?: 0) + (eB?.score ?: 0) + doubleBonus
        val primaryAnchor = when {
            matchA && !matchB -> a
            matchB && !matchA -> b
            (eA?.score ?: 0) >= (eB?.score ?: 0) -> a
            else -> b
        }

        return SwapShape(
            pair = pair,
            isSpecialCombo = false,
            maxLineLength = maxLine,
            formsTOrL = formsTL,
            formsSquare2x2 = formsSquare,
            isDoubleMatch = isDoubleMatch,
            isMerge2 = isMerge2,
            expectedSpecial = bestSpecial,
            grantsExtraMove = grantsExtra,
            priorityScore = priority,
            primaryAnchor = primaryAnchor
        )
    }

    /**
     * Fast O(R*C) check verifying whether at least one legal swap exists
     * (either a combinable 2-special swap or a color match swap).
     */
    fun hasAnyLegalSwap(
        board: BoardState,
        squareMatchEnabled: Boolean = false,
        merge2Enabled: Boolean = false
    ): Boolean {
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val a = CellCoord(r, c)
                if (!board.isMovable(a)) continue
                val ca = board.cellAt(a)
                val aCombo = ca is CellContent.SpecialPiece && ca.type.isCombinableSpecial
                for (b in listOf(CellCoord(r, c + 1), CellCoord(r + 1, c))) {
                    if (!board.inBounds(b.row, b.col) || !board.isMovable(b)) continue
                    val cb = board.cellAt(b)
                    if (aCombo && cb is CellContent.SpecialPiece && cb.type.isCombinableSpecial) {
                        return true
                    }
                    if (mightFormMatchAfterSwap(board, a, b, squareMatchEnabled, merge2Enabled)) {
                        return true
                    }
                }
            }
        }
        return false
    }

    /**
     * Scans all adjacent legal swaps across [board] using [analyzeSwapLocal] and
     * returns them sorted by descending tactical priority (combos, 5-matches,
     * T/L bombs, 2x2 squares, 4-matches, double-matches, then regular matches).
     */
    fun enumeratePrioritizedSwapShapes(
        board: BoardState,
        squareMatchEnabled: Boolean = false,
        extraMoveMinMatch: Int = 4,
        merge2Enabled: Boolean = false,
        maxCheck: Int = Int.MAX_VALUE,
        colorCrystalsActive: Boolean = false,
        antiGravity: Boolean = false
    ): List<SwapShape> {
        val shapes = ArrayList<SwapShape>(24)
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val a = CellCoord(r, c)
                if (!board.isMovable(a)) continue
                val right = CellCoord(r, c + 1)
                if (right.col < board.cols) {
                    analyzeSwapLocal(board, a, right, squareMatchEnabled, extraMoveMinMatch, merge2Enabled, colorCrystalsActive)
                        ?.let { shapes.add(it) }
                }
                val down = CellCoord(r + 1, c)
                if (down.row < board.rows) {
                    analyzeSwapLocal(board, a, down, squareMatchEnabled, extraMoveMinMatch, merge2Enabled, colorCrystalsActive)
                        ?.let { shapes.add(it) }
                }
            }
        }
        val midR = board.rows / 2
        shapes.sortWith(
            compareByDescending<SwapShape> { it.priorityScore }
                .thenBy { shape ->
                    if (shape.grantsExtraMove) {
                        if (antiGravity) -shape.pair.a.row else shape.pair.a.row
                    } else {
                        if (antiGravity) shape.pair.a.row else -shape.pair.a.row
                    }
                }
                .thenBy { kotlin.math.abs(it.pair.a.row - midR) }
                .thenBy { it.pair.a.col }
        )
        return if (maxCheck < shapes.size) shapes.subList(0, maxCheck.coerceAtLeast(0)).toList() else shapes
    }

    private fun countHorizontalAt(
        board: BoardState,
        r: Int,
        c: Int,
        target: PieceColor,
        a: CellCoord,
        b: CellCoord,
        colA: PieceColor?,
        colB: PieceColor?
    ): Int {
        var h = 1
        var cc = c - 1
        while (cc >= 0 && colorAfterSwap(board, r, cc, a, b, colA, colB) == target) { h++; cc-- }
        cc = c + 1
        while (cc < board.cols && colorAfterSwap(board, r, cc, a, b, colA, colB) == target) { h++; cc++ }
        return h
    }

    private fun countVerticalAt(
        board: BoardState,
        r: Int,
        c: Int,
        target: PieceColor,
        a: CellCoord,
        b: CellCoord,
        colA: PieceColor?,
        colB: PieceColor?
    ): Int {
        var v = 1
        var rr = r - 1
        while (rr >= 0 && colorAfterSwap(board, rr, c, a, b, colA, colB) == target) { v++; rr-- }
        rr = r + 1
        while (rr < board.rows && colorAfterSwap(board, rr, c, a, b, colA, colB) == target) { v++; rr++ }
        return v
    }

    private fun evalEndpointAfterSwap(
        board: BoardState,
        center: CellCoord,
        target: PieceColor,
        a: CellCoord,
        b: CellCoord,
        colA: PieceColor?,
        colB: PieceColor?,
        minExtra: Int,
        squareMatchEnabled: Boolean,
        merge2Enabled: Boolean
    ): LocalEndpointEval? {
        val r = center.row
        val c = center.col
        var cLeft = c
        while (cLeft - 1 >= 0 && colorAfterSwap(board, r, cLeft - 1, a, b, colA, colB) == target) { cLeft-- }
        var cRight = c
        while (cRight + 1 < board.cols && colorAfterSwap(board, r, cRight + 1, a, b, colA, colB) == target) { cRight++ }
        val h = cRight - cLeft + 1

        var rTop = r
        while (rTop - 1 >= 0 && colorAfterSwap(board, rTop - 1, c, a, b, colA, colB) == target) { rTop-- }
        var rBot = r
        while (rBot + 1 < board.rows && colorAfterSwap(board, rBot + 1, c, a, b, colA, colB) == target) { rBot++ }
        val v = rBot - rTop + 1

        var maxH = h
        var maxV = v
        var hasPerpIntersect = h >= 3 && v >= 3
        var hasSq = squareMatchEnabled && hasLocalSquare(board, r, c, target, a, b, colA, colB)

        if (h >= 3) {
            for (cc in cLeft..cRight) {
                if (cc != c) {
                    val pv = countVerticalAt(board, r, cc, target, a, b, colA, colB)
                    if (pv >= 3) {
                        hasPerpIntersect = true
                        if (pv > maxV) maxV = pv
                    }
                    if (squareMatchEnabled && !hasSq && hasLocalSquare(board, r, cc, target, a, b, colA, colB)) {
                        hasSq = true
                    }
                }
            }
        }
        if (v >= 3) {
            for (rr in rTop..rBot) {
                if (rr != r) {
                    val ph = countHorizontalAt(board, rr, c, target, a, b, colA, colB)
                    if (ph >= 3) {
                        hasPerpIntersect = true
                        if (ph > maxH) maxH = ph
                    }
                    if (squareMatchEnabled && !hasSq && hasLocalSquare(board, rr, c, target, a, b, colA, colB)) {
                        hasSq = true
                    }
                }
            }
        }

        val maxLine = maxOf(maxH, maxV)
        val isTL = hasPerpIntersect
        val isMerge2Only = merge2Enabled && maxLine == 2 && !hasSq
        if (maxLine < 3 && !hasSq && !isMerge2Only) return null

        val special = when {
            maxLine >= 5 -> SpecialType.LIGHTNING
            hasSq -> SpecialType.CROSSHAIR
            isTL -> SpecialType.BOMB
            maxLine == 4 -> if (maxH > maxV) SpecialType.ARROW_H else SpecialType.ARROW_V
            else -> null
        }
        val grantsExtra = maxLine >= minExtra || isTL || hasSq || isMerge2Only

        var score = maxLine + (if (isTL) 4 else 0)
        if (maxLine >= 5) score += 36
        else if (hasSq) score += 28
        else if (isTL) score += 26
        else if (maxLine == 4) score += 16
        if (grantsExtra) score += 20
        // Slight boost when the swap directly involves a special piece's base color (triggers existing special!)
        val original = if (center == a) board.cellAt(b) else board.cellAt(a)
        if (original is CellContent.SpecialPiece) score += 6

        return LocalEndpointEval(
            hLen = maxH,
            vLen = maxV,
            maxLine = maxLine,
            isTL = isTL,
            hasSquare = hasSq,
            isMerge2Only = isMerge2Only,
            special = special,
            grantsExtra = grantsExtra,
            score = score
        )
    }

    private fun hasLocalSquare(
        board: BoardState,
        r: Int,
        c: Int,
        target: PieceColor,
        a: CellCoord,
        b: CellCoord,
        colA: PieceColor?,
        colB: PieceColor?
    ): Boolean {
        for (dr in -1..0) {
            for (dc in -1..0) {
                val tr = r + dr
                val lc = c + dc
                if (tr >= 0 && lc >= 0 && tr + 1 < board.rows && lc + 1 < board.cols) {
                    if (colorAfterSwap(board, tr, lc, a, b, colA, colB) == target &&
                        colorAfterSwap(board, tr, lc + 1, a, b, colA, colB) == target &&
                        colorAfterSwap(board, tr + 1, lc, a, b, colA, colB) == target &&
                        colorAfterSwap(board, tr + 1, lc + 1, a, b, colA, colB) == target
                    ) return true
                }
            }
        }
        return false
    }

    private fun pickHigherSpecial(a: SpecialType?, b: SpecialType?): SpecialType? {
        fun rank(t: SpecialType?): Int = when (t) {
            SpecialType.LIGHTNING -> 5
            SpecialType.CROSSHAIR -> 4
            SpecialType.BOMB -> 3
            SpecialType.ARROW_H, SpecialType.ARROW_V -> 2
            null -> 0
            else -> 1
        }
        return if (rank(a) >= rank(b)) a else b
    }

    private fun comboPriorityScore(
        a: SpecialType,
        b: SpecialType,
        colorCrystalsActive: Boolean = false
    ): Int {
        val hasCrystal = a == SpecialType.CRYSTAL || b == SpecialType.CRYSTAL
        val hasLt = a == SpecialType.LIGHTNING || b == SpecialType.LIGHTNING
        val hasBomb = a == SpecialType.BOMB || b == SpecialType.BOMB
        return when {
            a == SpecialType.CRYSTAL && b == SpecialType.CRYSTAL -> 165
            a == SpecialType.LIGHTNING && b == SpecialType.LIGHTNING -> 160
            colorCrystalsActive && hasCrystal && (hasLt || hasBomb) -> 150
            hasLt && hasBomb -> 145
            colorCrystalsActive && hasCrystal -> 138
            hasLt -> 135
            a == SpecialType.BOMB && b == SpecialType.BOMB -> 125
            hasBomb -> 118
            hasCrystal -> 100
            else -> 105
        }
    }

    private fun maxLineInSet(coords: Set<CellCoord>, horizontal: Boolean): Int {
        var best = 0
        val grouped = if (horizontal) coords.groupBy { it.row } else coords.groupBy { it.col }
        for ((_, list) in grouped) {
            val sorted = if (horizontal) list.map { it.col }.sorted() else list.map { it.row }.sorted()
            var cur = 1
            for (i in 1 until sorted.size) {
                if (sorted[i] == sorted[i - 1] + 1) {
                    cur++
                } else {
                    if (cur > best) best = cur
                    cur = 1
                }
            }
            if (cur > best) best = cur
        }
        return best
    }

    private fun pickGeometricCenter(coords: Set<CellCoord>): CellCoord {
        val avgR = coords.map { it.row }.average()
        val avgC = coords.map { it.col }.average()
        return coords.minBy {
            val dr = it.row - avgR
            val dc = it.col - avgC
            dr * dr + dc * dc
        }
    }
}
