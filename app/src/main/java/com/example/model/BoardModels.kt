package com.example.model

/**
 * Pure JVM board and tile models for Match Masters Advisor.
 * Zero Android framework imports so engine & vision tests run fast on JVM.
 */
object BoardStabilityThresholds {
    /** Max unknown/empty ratio where mild shimmer grace is allowed. */
    const val MAX_SHIMMER_UNKNOWN_RATIO = 0.45f
    /** Unified max unknown/empty ratio for readable board, visibility lock, force-eval, and engine. */
    const val MAX_READABLE_UNKNOWN_RATIO = 0.65f
    /** Conservative threshold separating non-game/lobby screens from heavily occluded boards. */
    const val LOBBY_UNKNOWN_RATIO = 0.78f
    /** Max structural cell delta considered benign shimmer on a readable board. */
    const val SHIMMER_DIFF_TOLERANCE = 2
    /** Max unknown-ratio jump allowed before immediately invalidating shimmer grace. */
    const val MAX_SHIMMER_UNKNOWN_JUMP = 0.10f
    /** Max margin below effective HSV threshold before hysteresis flips uncertainKind. */
    const val UNCERTAIN_HYSTERESIS_BAND = 0.04f
}

enum class PieceColor(
    val displayName: String,
    val symbol: String,
    val isEnergyColor: Boolean,
    val defaultRainbowScore: Int,
    val normalPreviewArgb: Long,
    val assistPreviewArgb: Long
) {
    RED("Merah", "M", isEnergyColor = true, defaultRainbowScore = 1, normalPreviewArgb = 0xFFE53935, assistPreviewArgb = 0xFFD55E00),
    ORANGE("Oranye", "O", isEnergyColor = false, defaultRainbowScore = 3, normalPreviewArgb = 0xFFFB8C00, assistPreviewArgb = 0xFFE69F00),
    YELLOW("Kuning", "K", isEnergyColor = false, defaultRainbowScore = 5, normalPreviewArgb = 0xFFFDD835, assistPreviewArgb = 0xFFF0E442),
    GREEN("Hijau", "H", isEnergyColor = false, defaultRainbowScore = 2, normalPreviewArgb = 0xFF43A047, assistPreviewArgb = 0xFF009E73),
    BLUE("Biru", "B", isEnergyColor = true, defaultRainbowScore = 1, normalPreviewArgb = 0xFF1E88E5, assistPreviewArgb = 0xFF0072B2),
    PURPLE("Ungu", "U", isEnergyColor = false, defaultRainbowScore = 4, normalPreviewArgb = 0xFF8E24AA, assistPreviewArgb = 0xFFCC79A7),
    WHITE("Putih", "P", isEnergyColor = false, defaultRainbowScore = 1, normalPreviewArgb = 0xFFECEFF1, assistPreviewArgb = 0xFFFFFFFF);

    fun previewArgb(colorBlindAssist: Boolean): Long =
        if (colorBlindAssist) assistPreviewArgb else normalPreviewArgb

    companion object {
        val PALETTE_5 = listOf(RED, YELLOW, GREEN, BLUE, PURPLE)
        val PALETTE_6 = listOf(RED, ORANGE, YELLOW, GREEN, BLUE, PURPLE)
        val PALETTE_7 = listOf(RED, ORANGE, YELLOW, GREEN, BLUE, PURPLE, WHITE)

        fun defaultForSize(size: Int): List<PieceColor> = when (size) {
            5 -> PALETTE_5
            7 -> PALETTE_7
            else -> PALETTE_6
        }
    }
}

enum class SpecialType(val shortCode: String, val displayName: String) {
    ARROW_H("AH", "Arrow ↔"),
    ARROW_V("AV", "Arrow ↕"),
    BOMB("BM", "Bomb"),
    LIGHTNING("LT", "Lightning"),
    CROSSHAIR("CH", "Crosshair"),
    MUSHROOM("MS", "Jamur"),
    CRYSTAL("CR", "Crystal"),
    LEAF("LF", "Leaf"),
    BANDIT("BD", "Bandit"),
    FIREWORK("FW", "Firework"),
    ZAPPER("ZP", "Zapper"),
    HEART("HT", "Heart"),
    SKULL("SK", "Skull"),
    CHEST("CS", "Chest"),
    CANDY("CD", "Candy");

    val isCombinableSpecial: Boolean
        get() = this == ARROW_H || this == ARROW_V || this == BOMB ||
            this == LIGHTNING || this == CROSSHAIR || this == ZAPPER ||
            this == FIREWORK || this == CRYSTAL
}

data class BlockerState(
    val frozen: Boolean = false,
    val locked: Boolean = false,
    val covered: Boolean = false,
    val counter: Int? = null
) {
    val isImmovable: Boolean get() = locked || frozen || covered
    val isNone: Boolean get() = !frozen && !locked && !covered && counter == null
}

data class CellBelief(
    val topColor: PieceColor? = null,
    val topProb: Float = 1f,
    val runnerUpColor: PieceColor? = null,
    val runnerUpProb: Float = 0f,
    val topSpecial: SpecialType? = null,
    val specialProb: Float = 0f
) {
    val entropyProxy: Float
        get() = if (runnerUpProb <= 0.01f) 0f else (runnerUpProb / (topProb + runnerUpProb).coerceAtLeast(0.01f)).coerceIn(0f, 0.5f)
}

sealed interface CellContent {
    data class ColorPiece(
        val color: PieceColor,
        val blocker: BlockerState = BlockerState(),
        val confidence: Float = 1f,
        val uncertainKind: Boolean = false,
        val belief: CellBelief? = null
    ) : CellContent

    data class SpecialPiece(
        val type: SpecialType,
        val baseColor: PieceColor? = null,
        val blocker: BlockerState = BlockerState(),
        val confidence: Float = 1f,
        val belief: CellBelief? = null,
        val uncertainKind: Boolean = false
    ) : CellContent

    data object Empty : CellContent
    data object Unknown : CellContent
}

data class CellCoord(val row: Int, val col: Int) {
    fun label(): String = "R${row + 1}C${col + 1}"
}

data class SwapPair(val a: CellCoord, val b: CellCoord) {
    fun directionLabel(): String = when {
        b.col > a.col -> "${a.label()} → Kanan"
        b.col < a.col -> "${a.label()} → Kiri"
        b.row > a.row -> "${a.label()} → Bawah"
        b.row < a.row -> "${a.label()} → Atas"
        else -> a.label()
    }

    fun canonical(): SwapPair {
        val compare = if (a.row != b.row) a.row - b.row else a.col - b.col
        return if (compare <= 0) this else SwapPair(b, a)
    }

    fun isAdjacent(): Boolean {
        val dr = kotlin.math.abs(a.row - b.row)
        val dc = kotlin.math.abs(a.col - b.col)
        return (dr == 1 && dc == 0) || (dr == 0 && dc == 1)
    }
}

data class BoardState(
    val rows: Int,
    val cols: Int,
    val cells: List<CellContent>,
    val activePalette: List<PieceColor> = PieceColor.PALETTE_6,
    val snapshotId: Long = 0L
) {
    init {
        require(rows > 0 && cols > 0) { "Board dimensions must be positive" }
        require(cells.size == rows * cols) { "Expected ${rows * cols} cells, got ${cells.size}" }
    }

    fun indexOf(row: Int, col: Int): Int = row * cols + col

    fun inBounds(row: Int, col: Int): Boolean = row in 0 until rows && col in 0 until cols

    fun cellAt(row: Int, col: Int): CellContent = cells[indexOf(row, col)]

    fun cellAt(coord: CellCoord): CellContent = cellAt(coord.row, coord.col)

    fun withCell(row: Int, col: Int, content: CellContent): BoardState {
        val mutable = cells.toMutableList()
        mutable[indexOf(row, col)] = content
        return copy(cells = mutable)
    }

    fun swapped(pair: SwapPair): BoardState {
        val mutable = cells.toMutableList()
        val ia = indexOf(pair.a.row, pair.a.col)
        val ib = indexOf(pair.b.row, pair.b.col)
        val tmp = mutable[ia]
        mutable[ia] = mutable[ib]
        mutable[ib] = tmp
        return copy(cells = mutable)
    }

    fun unknownCount(): Int = cells.count { it is CellContent.Unknown || it is CellContent.Empty }

    fun unknownRatio(): Float = unknownCount().toFloat() / (rows * cols).coerceAtLeast(1)

    fun differenceCount(other: BoardState): Int {
        if (rows != other.rows || cols != other.cols) return Int.MAX_VALUE
        var diff = 0
        val n = minOf(cells.size, other.cells.size)
        for (i in 0 until n) {
            if (cells[i] != other.cells[i]) diff++
        }
        return diff
    }

    /**
     * Counts cells whose structural identity changed (color, special type, baseColor,
     * blocker, or Empty/Unknown), ignoring floating-point confidence noise and
     * uncertainKind flag flicker.
     */
    fun structuralDifferenceCount(other: BoardState): Int {
        if (rows != other.rows || cols != other.cols) return Int.MAX_VALUE
        var diff = 0
        val n = minOf(cells.size, other.cells.size)
        for (i in 0 until n) {
            if (!cellsStructurallyEqual(cells[i], other.cells[i])) diff++
        }
        return diff
    }

    /**
     * Detects a probable real 2-tile adjacent swap (exactly 2 adjacent cells changed
     * and their colors/types swapped places) so shimmer tolerance never treats a
     * freshly-started swap as a stable board.
     */
    fun isLikelySwapTransition(other: BoardState): Boolean {
        if (rows != other.rows || cols != other.cols) return false
        var d1 = -1
        var d2 = -1
        val n = minOf(cells.size, other.cells.size)
        for (i in 0 until n) {
            if (!cellsStructurallyEqual(cells[i], other.cells[i])) {
                if (d1 == -1) {
                    d1 = i
                } else if (d2 == -1) {
                    d2 = i
                } else {
                    return false
                }
            }
        }
        if (d1 == -1 || d2 == -1) return false
        val r1 = d1 / cols
        val c1 = d1 % cols
        val r2 = d2 / cols
        val c2 = d2 % cols
        val adjacent = (kotlin.math.abs(r1 - r2) + kotlin.math.abs(c1 - c2)) == 1
        if (!adjacent) return false
        return cellsStructurallyEqual(cells[d1], other.cells[d2]) &&
            cellsStructurallyEqual(cells[d2], other.cells[d1])
    }

    fun colorOf(coord: CellCoord): PieceColor? = when (val c = cellAt(coord)) {
        is CellContent.ColorPiece -> c.color
        is CellContent.SpecialPiece -> c.baseColor
        else -> null
    }

    fun isMovable(coord: CellCoord): Boolean = when (val c = cellAt(coord)) {
        is CellContent.ColorPiece -> !c.blocker.isImmovable
        is CellContent.SpecialPiece -> !c.blocker.isImmovable
        else -> false
    }

    /**
     * Deterministic FNV-1a 64-bit hash suitable for board stability checks,
     * Zobrist-style simulation caching, and Common Random Numbers (CRN) seeding.
     */
    fun signature(): Long {
        var hash = -0x340d631b7bdddcdbL
        val prime = 0x100000001b3L
        hash = (hash xor rows.toLong()) * prime
        hash = (hash xor cols.toLong()) * prime
        for (p in activePalette) {
            hash = (hash xor (p.ordinal.toLong() + 1L)) * prime
        }
        for (cell in cells) {
            val code = when (cell) {
                is CellContent.ColorPiece -> {
                    val b = cell.blocker
                    100L + cell.color.ordinal * 32L +
                        (if (b.frozen) 1L else 0L) +
                        (if (b.locked) 2L else 0L) +
                        (if (b.covered) 4L else 0L) +
                        ((b.counter ?: -1).toLong() + 1L) * 8L +
                        (if (cell.uncertainKind) 256L else 0L)
                }
                is CellContent.SpecialPiece -> {
                    val b = cell.blocker
                    10_000L + cell.type.ordinal * 256L +
                        ((cell.baseColor?.ordinal ?: -1) + 1) * 16L +
                        (if (b.frozen) 1L else 0L) +
                        (if (b.locked) 2L else 0L) +
                        (if (b.covered) 4L else 0L) +
                        ((b.counter ?: -1).toLong() + 1L) * 8L
                }
                CellContent.Empty -> 1L
                CellContent.Unknown -> 2L
            }
            hash = (hash xor code) * prime
        }
        return hash
    }

    /**
     * Structural FNV-1a 64-bit hash ignoring floating-point confidence and borderline
     * uncertainKind wobble so stability tracking and overlay state do not flicker on
     * compression noise. Engine caching continues to use [signature] + confidence hash.
     */
    fun structuralSignature(): Long {
        var hash = -0x340d631b7bdddcdbL
        val prime = 0x100000001b3L
        hash = (hash xor rows.toLong()) * prime
        hash = (hash xor cols.toLong()) * prime
        for (p in activePalette) {
            hash = (hash xor (p.ordinal.toLong() + 1L)) * prime
        }
        for (cell in cells) {
            val code = when (cell) {
                is CellContent.ColorPiece -> {
                    val b = cell.blocker
                    100L + cell.color.ordinal * 32L +
                        (if (b.frozen) 1L else 0L) +
                        (if (b.locked) 2L else 0L) +
                        (if (b.covered) 4L else 0L) +
                        ((b.counter ?: -1).toLong() + 1L) * 8L
                }
                is CellContent.SpecialPiece -> {
                    val b = cell.blocker
                    10_000L + cell.type.ordinal * 256L +
                        ((cell.baseColor?.ordinal ?: -1) + 1) * 16L +
                        (if (b.frozen) 1L else 0L) +
                        (if (b.locked) 2L else 0L) +
                        (if (b.covered) 4L else 0L) +
                        ((b.counter ?: -1).toLong() + 1L) * 8L
                }
                CellContent.Empty -> 1L
                CellContent.Unknown -> 2L
            }
            hash = (hash xor code) * prime
        }
        return hash
    }

    fun toAsciiCompact(): String = buildString {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val tok = when (val cell = cellAt(r, c)) {
                    is CellContent.ColorPiece -> cell.color.symbol
                    is CellContent.SpecialPiece -> cell.type.shortCode
                    CellContent.Empty -> "."
                    CellContent.Unknown -> "?"
                }
                append(tok.padEnd(2))
                if (c < cols - 1) append(' ')
            }
            if (r < rows - 1) append('\n')
        }
    }

    companion object {
        fun unknownBoard(rows: Int = 7, cols: Int = 7, palette: List<PieceColor> = PieceColor.PALETTE_6): BoardState =
            BoardState(rows, cols, List(rows * cols) { CellContent.Unknown }, palette)

        fun fromTokens(rows: Int, cols: Int, tokenGrid: String, palette: List<PieceColor> = PieceColor.PALETTE_6): BoardState {
            val tokens = tokenGrid.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            require(tokens.size == rows * cols) { "Expected ${rows * cols} tokens, got ${tokens.size}" }
            val parsed = tokens.map { raw ->
                val t = raw.uppercase()
                when (t) {
                    "." -> CellContent.Empty
                    "?" -> CellContent.Unknown
                    "R", "M" -> CellContent.ColorPiece(PieceColor.RED)
                    "O" -> CellContent.ColorPiece(PieceColor.ORANGE)
                    "Y", "K" -> CellContent.ColorPiece(PieceColor.YELLOW)
                    "G", "H" -> CellContent.ColorPiece(PieceColor.GREEN)
                    "B" -> CellContent.ColorPiece(PieceColor.BLUE)
                    "P", "U" -> CellContent.ColorPiece(PieceColor.PURPLE)
                    "W" -> CellContent.ColorPiece(PieceColor.WHITE)
                    "AH" -> CellContent.SpecialPiece(SpecialType.ARROW_H)
                    "AV" -> CellContent.SpecialPiece(SpecialType.ARROW_V)
                    "BM" -> CellContent.SpecialPiece(SpecialType.BOMB)
                    "LT" -> CellContent.SpecialPiece(SpecialType.LIGHTNING)
                    "CH" -> CellContent.SpecialPiece(SpecialType.CROSSHAIR)
                    "MS" -> CellContent.SpecialPiece(SpecialType.MUSHROOM)
                    "CR" -> CellContent.SpecialPiece(SpecialType.CRYSTAL)
                    else -> {
                        // Support e.g. "AH:B" or "MS:G"
                        val parts = t.split(":")
                        val sp = SpecialType.entries.firstOrNull { it.shortCode == parts[0] }
                        val col = parts.getOrNull(1)?.let { c ->
                            when (c) {
                                "R", "M" -> PieceColor.RED
                                "O" -> PieceColor.ORANGE
                                "Y", "K" -> PieceColor.YELLOW
                                "G", "H" -> PieceColor.GREEN
                                "B" -> PieceColor.BLUE
                                "P", "U" -> PieceColor.PURPLE
                                "W" -> PieceColor.WHITE
                                else -> null
                            }
                        }
                        if (sp != null) CellContent.SpecialPiece(sp, col) else CellContent.Unknown
                    }
                }
            }
            return BoardState(rows, cols, parsed, palette)
        }

        fun cellsStructurallyEqual(a: CellContent, b: CellContent): Boolean = when {
            a is CellContent.ColorPiece && b is CellContent.ColorPiece ->
                a.color == b.color && a.blocker == b.blocker
            a is CellContent.SpecialPiece && b is CellContent.SpecialPiece ->
                a.type == b.type && a.baseColor == b.baseColor && a.blocker == b.blocker
            a === b -> true
            else -> false
        }
    }
}
