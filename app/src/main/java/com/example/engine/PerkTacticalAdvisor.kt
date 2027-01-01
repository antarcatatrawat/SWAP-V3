package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.MoveZone
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import kotlin.math.abs

data class PerkTacticalAdvice(
    val perkId: String,
    val perkName: String,
    val shortBadge: String,
    val detail: String,
    val useBeforePrimarySwap: Boolean = false,
    val targetCells: List<CellCoord> = emptyList()
)

/**
 * Evaluates equipped & available Perks against the live board and top move candidates
 * so Autoplay surfaces actionable perk triggers on both the floating pill bar and board overlay.
 */
object PerkTacticalAdvisor {

    fun analyze(
        board: BoardState,
        mode: GameMode,
        params: EventParameters,
        strategy: StrategyProfile,
        loadout: LoadoutStrategyContext,
        topMoves: List<MoveRecommendation>,
        isDeadBoard: Boolean = false
    ): PerkTacticalAdvice? {
        if (loadout.availablePerkIds.isEmpty()) return null
        val moveZone = params.moveZone(mode)
        val best = topMoves.firstOrNull()

        // 1. DeadBoard emergency perks
        if (isDeadBoard) {
            if ("shuffle" in loadout.availablePerkIds) {
                return PerkTacticalAdvice(
                    perkId = "shuffle",
                    perkName = "Shuffle",
                    shortBadge = "Shuffle!",
                    detail = "Papan buntu — pakai Shuffle untuk acak ulang papan tanpa buang kesempatan.",
                    useBeforePrimarySwap = true
                )
            }
            if ("star_maker" in loadout.availablePerkIds) {
                return PerkTacticalAdvice(
                    perkId = "star_maker",
                    perkName = "Star Maker",
                    shortBadge = "StarMkr!",
                    detail = "Papan buntu — Star Maker menambah biru untuk membuka match baru.",
                    useBeforePrimarySwap = true
                )
            }
            if ("hammer" in loadout.availablePerkIds) {
                val specialOrCenter = findBestHammerTarget(board) ?: listOf(CellCoord(board.rows / 2, board.cols / 2))
                return PerkTacticalAdvice(
                    perkId = "hammer",
                    perkName = "Hammer",
                    shortBadge = "Hammer!",
                    detail = "Papan buntu — pukul target untuk memicu perubahan papan.",
                    useBeforePrimarySwap = true,
                    targetCells = specialOrCenter
                )
            }
        }

        // 2. Energy Boost right before a huge non-blue blast that fills remaining charge
        if (!params.isBoosterReady && loadout.hasEnergyBoost && best != null) {
            val sim = best.simulation
            val remaining = loadout.remainingChargeNeeded
            if (sim.destroyedCount >= maxOf(5, remaining) && sim.chargeBlueLower < remaining) {
                return PerkTacticalAdvice(
                    perkId = "energy_boost",
                    perkName = "Energy Boost",
                    shortBadge = "EnBoost→#1",
                    detail = "Aktifkan Energy Boost sebelum #1 — ${sim.destroyedCount} keping terhapus mengisi bar booster!",
                    useBeforePrimarySwap = true,
                    targetCells = listOf(best.swap.a, best.swap.b)
                )
            }
        }

        // 3. Teleport setting up an adjacent 2-special combo validated by post-teleport simulation
        if ("teleport" in loadout.availablePerkIds && best != null && !best.isSpecialCombo) {
            findTeleportComboPair(board)?.let { (c1, c2) ->
                val teleBoard = board.swapped(SwapPair(c1, c2))
                val partner = listOf(
                    CellCoord(c2.row - 1, c2.col),
                    CellCoord(c2.row + 1, c2.col),
                    CellCoord(c2.row, c2.col - 1),
                    CellCoord(c2.row, c2.col + 1)
                ).firstOrNull { adj ->
                    teleBoard.inBounds(adj.row, adj.col) &&
                        adj != c1 &&
                        (teleBoard.cellAt(adj) as? CellContent.SpecialPiece)?.type?.isCombinableSpecial == true
                }
                val teleSim = if (partner != null) {
                    CascadeSimulator.simulateSwap(
                        board = teleBoard,
                        pair = SwapPair(c2, partner),
                        mode = mode,
                        params = params,
                        maxCascadeDepth = 2,
                        strategyProfile = strategy
                    )
                } else {
                    null
                }
                if (teleSim != null && (teleSim.isSpecialComboSwap || teleSim.directPoints > best.simulation.directPoints)) {
                    return PerkTacticalAdvice(
                        perkId = "teleport",
                        perkName = "Teleport",
                        shortBadge = "Tele→Kombo",
                        detail = "Teleport kedua special bertanda memicu kombo dahsyat (~${teleSim.directPoints} pts).",
                        useBeforePrimarySwap = true,
                        targetCells = listOf(c1, c2)
                    )
                }
            }
        }

        // 4. Detonator when >= 2 combinable specials sit un-triggered on board (simulation verified)
        if ("detonator" in loadout.availablePerkIds && !strategy.autoExplodeSpecials) {
            val specials = collectCombinableSpecials(board)
            val bestTriggersSpecials = best?.simulation?.triggeredSpecials?.isNotEmpty() == true
            if (specials.size >= 2 && (!bestTriggersSpecials || moveZone == MoveZone.LAST || strategy.isBestTurnWins)) {
                val simGain = BoosterTargetSolver.simulateClearImpact(board, specials, params, strategy)
                if (simGain >= 10 || specials.size >= 3) {
                    return PerkTacticalAdvice(
                        perkId = "detonator",
                        perkName = "Detonator",
                        shortBadge = "Deton (${specials.size}★)",
                        detail = "Ada ${specials.size} special di papan — Detonator memicu ledakan serentak (~${simGain} pts)!",
                        useBeforePrimarySwap = moveZone == MoveZone.LAST || specials.size >= 3,
                        targetCells = specials.take(4)
                    )
                }
            }
        }

        // 5. Remove Cross on high-density special/mushroom intersection (simulation-backed gain check)
        if ("remove_cross" in loadout.availablePerkIds) {
            findBestCrossIntersection(board, strategy)?.let { (coord, score) ->
                val crossCoords = buildList {
                    for (cc in 0 until board.cols) add(CellCoord(coord.row, cc))
                    for (rr in 0 until board.rows) if (rr != coord.row) add(CellCoord(rr, coord.col))
                }
                val simGain = BoosterTargetSolver.simulateClearImpact(board, crossCoords, params, strategy)
                if ((score >= 8.0 || simGain >= 18) && (moveZone == MoveZone.LAST || moveZone == MoveZone.CRITICAL || best == null || best.simulation.directPoints < 12)) {
                    return PerkTacticalAdvice(
                        perkId = "remove_cross",
                        perkName = "Remove Cross",
                        shortBadge = "Cross (${coord.row + 1},${coord.col + 1})",
                        detail = "Remove Cross di titik (${coord.row + 1},${coord.col + 1}) menyapu special/target (~${simGain} pts).",
                        useBeforePrimarySwap = true,
                        targetCells = listOf(coord)
                    )
                }
            }
        }

        // 6. Hammer breaking 1 cell blocking a 2-special combo (gravity-verified)
        if ("hammer" in loadout.availablePerkIds && best != null && !best.isSpecialCombo) {
            findHammerUnblockTarget(board)?.let { blockerCoord ->
                val simGain = BoosterTargetSolver.simulateClearImpact(board, listOf(blockerCoord), params, strategy)
                if (simGain >= 0) {
                    return PerkTacticalAdvice(
                        perkId = "hammer",
                        perkName = "Hammer",
                        shortBadge = "Hammer→★",
                        detail = "Hammer sel bertanda agar 2 special di kolom/baris sama langsung turun berdekatan.",
                        useBeforePrimarySwap = true,
                        targetCells = listOf(blockerCoord)
                    )
                }
            }
        }

        // 7. Mini Cobra on special/mushroom-heavy column
        if ("mini_cobra" in loadout.availablePerkIds) {
            findBestCobraColumn(board, strategy)?.let { (col, colTargets) ->
                return PerkTacticalAdvice(
                    perkId = "mini_cobra",
                    perkName = "Mini Cobra",
                    shortBadge = "Cobra K${col + 1}",
                    detail = "Salin kolom ${col + 1} yang kaya special/target ke sebelahnya.",
                    useBeforePrimarySwap = moveZone == MoveZone.CRITICAL || moveZone == MoveZone.LAST,
                    targetCells = colTargets
                )
            }
        }

        // 8. Mini Cleo on high-value special/mushroom
        if ("mini_cleo" in loadout.availablePerkIds && (moveZone == MoveZone.CRITICAL || moveZone == MoveZone.LAST || strategy.isBestTurnWins)) {
            val topTarget = collectHighValuePieces(board, strategy).firstOrNull()
            if (topTarget != null) {
                return PerkTacticalAdvice(
                    perkId = "mini_cleo",
                    perkName = "Mini Cleo",
                    shortBadge = "Cleo→★",
                    detail = "Salin keping special/jamur bertanda dengan Mini Cleo.",
                    useBeforePrimarySwap = moveZone == MoveZone.LAST,
                    targetCells = listOf(topTarget)
                )
            }
        }

        // 8b. Mini Bandit (official v6.0 perk): places bandit pieces that steal red & blue energy when matched
        if ("mini_bandit" in loadout.availablePerkIds &&
            strategy.officialMode.isPvP &&
            !params.isBoosterReady &&
            (strategy.redAlertActive || strategy.effectiveModeId == "booster_clash" || loadout.remainingChargeNeeded in 1..4)
        ) {
            val denseEnergyCell = findMiniBanditEnergyTarget(board)
            return PerkTacticalAdvice(
                perkId = "mini_bandit",
                perkName = "Mini Bandit",
                shortBadge = "Bandit⚡",
                detail = "Pasang Mini Bandit dekat keping mudah di-match untuk mencuri energi merah & biru lawan.",
                useBeforePrimarySwap = strategy.redAlertActive || strategy.effectiveModeId == "booster_clash",
                targetCells = denseEnergyCell?.let { listOf(it) } ?: emptyList()
            )
        }

        // 9. Instant spark perks when board options are weak and time/moves critical
        if (best != null && best.simulation.directPoints < 8 && best.netMoveCost > 0 && !params.isBoosterReady &&
            (moveZone == MoveZone.CRITICAL || params.isOxygenCritical(mode))
        ) {
            val fallbackId = listOf("create_lightning", "bomb_delivery", "mini_wand", "mini_mastermind", "star_maker", "mini_bandit")
                .firstOrNull { it in loadout.availablePerkIds }
            if (fallbackId != null) {
                val entry = com.example.model.PerkCatalog.findById(fallbackId)
                return PerkTacticalAdvice(
                    perkId = fallbackId,
                    perkName = entry?.name ?: fallbackId,
                    shortBadge = entry?.shortName ?: "Perk!",
                    detail = "Swap papan lemah di situasi kritis — pertimbangkan pakai ${entry?.shortName ?: fallbackId}."
                )
            }
        }

        return null
    }

    private fun findMiniBanditEnergyTarget(board: BoardState): CellCoord? {
        var bestCoord: CellCoord? = null
        var bestScore = -1
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                if (!board.isMovable(CellCoord(r, c))) continue
                var score = 0
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr !in 0 until board.rows || nc !in 0 until board.cols) continue
                        val cell = board.cellAt(nr, nc)
                        if (cell is CellContent.ColorPiece &&
                            (cell.color == PieceColor.BLUE || cell.color == PieceColor.RED)
                        ) {
                            score += 2
                        }
                    }
                }
                if (score > bestScore) {
                    bestScore = score
                    bestCoord = CellCoord(r, c)
                }
            }
        }
        return if (bestScore > 0) bestCoord else null
    }

    private fun collectCombinableSpecials(board: BoardState): List<CellCoord> = buildList {
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val cell = board.cellAt(r, c)
                if (cell is CellContent.SpecialPiece && cell.type.isCombinableSpecial) {
                    add(CellCoord(r, c))
                }
            }
        }
    }

    private fun collectHighValuePieces(board: BoardState, strategy: StrategyProfile): List<CellCoord> {
        val scored = mutableListOf<Pair<CellCoord, Int>>()
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val cell = board.cellAt(r, c)
                val valScore = when (cell) {
                    is CellContent.SpecialPiece -> when (cell.type) {
                        SpecialType.LIGHTNING -> 10
                        SpecialType.MUSHROOM -> 9
                        SpecialType.BOMB, SpecialType.CROSSHAIR -> 8
                        else -> 6
                    }
                    is CellContent.ColorPiece -> if (cell.color == PieceColor.BLUE && strategy.effectiveFillerColors.contains(PieceColor.BLUE)) 2 else 0
                    else -> 0
                }
                if (valScore >= 6) scored += CellCoord(r, c) to valScore
            }
        }
        return scored.sortedByDescending { it.second }.map { it.first }
    }

    private fun findTeleportComboPair(board: BoardState): Pair<CellCoord, CellCoord>? {
        val specials = collectCombinableSpecials(board)
        if (specials.size < 2) return null
        for (i in specials.indices) {
            for (j in i + 1 until specials.size) {
                val a = specials[i]
                val b = specials[j]
                val dist = abs(a.row - b.row) + abs(a.col - b.col)
                if (dist == 2) {
                    // Two specials one cell apart can be bridged via Teleport (swap one neighbor into adjacency)
                    val targetCandidates = if (a.row == b.row) {
                        listOf(CellCoord(a.row, (a.col + b.col) / 2))
                    } else if (a.col == b.col) {
                        listOf(CellCoord((a.row + b.row) / 2, a.col))
                    } else {
                        listOf(CellCoord(a.row, b.col), CellCoord(b.row, a.col))
                    }
                    if (board.isMovable(a)) {
                        val validTarget = targetCandidates.firstOrNull { slot ->
                            board.isMovable(slot) && board.cellAt(slot) !is CellContent.SpecialPiece
                        }
                        if (validTarget != null) {
                            return a to validTarget
                        }
                    }
                }
            }
        }
        return null
    }

    private fun findHammerUnblockTarget(board: BoardState): CellCoord? {
        for (c in 0 until board.cols) {
            for (r in 0 until board.rows - 2) {
                val top = board.cellAt(r, c)
                val mid = board.cellAt(r + 1, c)
                val bot = board.cellAt(r + 2, c)
                if (top is CellContent.SpecialPiece && top.type.isCombinableSpecial &&
                    bot is CellContent.SpecialPiece && bot.type.isCombinableSpecial &&
                    mid !is CellContent.SpecialPiece &&
                    mid != CellContent.Empty && mid != CellContent.Unknown
                ) {
                    return CellCoord(r + 1, c)
                }
            }
        }
        return null
    }

    private fun findBestHammerTarget(board: BoardState): List<CellCoord>? {
        val specials = collectCombinableSpecials(board)
        if (specials.isNotEmpty()) return listOf(specials.first())
        return null
    }

    private fun findBestCrossIntersection(board: BoardState, strategy: StrategyProfile): Pair<CellCoord, Double>? {
        var bestCoord: CellCoord? = null
        var bestScore = 0.0
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                var s = 0.0
                for (cc in 0 until board.cols) {
                    s += cellCrossValue(board.cellAt(r, cc), strategy)
                }
                for (rr in 0 until board.rows) {
                    if (rr != r) s += cellCrossValue(board.cellAt(rr, c), strategy)
                }
                if (s > bestScore) {
                    bestScore = s
                    bestCoord = CellCoord(r, c)
                }
            }
        }
        return bestCoord?.let { it to bestScore }
    }

    private fun cellCrossValue(cell: CellContent, strategy: StrategyProfile): Double = when (cell) {
        is CellContent.SpecialPiece -> when (cell.type) {
            SpecialType.MUSHROOM, SpecialType.LIGHTNING -> 3.5
            SpecialType.BOMB, SpecialType.CROSSHAIR, SpecialType.ZAPPER -> 3.0
            SpecialType.CHEST, SpecialType.LEAF -> 2.8
            SpecialType.ARROW_H, SpecialType.ARROW_V -> 2.5
            else -> 2.0
        }
        is CellContent.ColorPiece -> if (cell.color in strategy.effectiveFillerColors) 0.7 else 0.3
        else -> 0.0
    }

    private fun findBestCobraColumn(board: BoardState, strategy: StrategyProfile): Pair<Int, List<CellCoord>>? {
        if (board.cols <= 0) return null
        val colScores = DoubleArray(board.cols)
        val colHits = Array(board.cols) { mutableListOf<CellCoord>() }
        for (c in 0 until board.cols) {
            var s = 0.0
            for (r in 0 until board.rows) {
                when (val cell = board.cellAt(r, c)) {
                    is CellContent.SpecialPiece -> {
                        s += 3.0
                        colHits[c] += CellCoord(r, c)
                    }
                    is CellContent.ColorPiece -> if (cell.color in strategy.effectiveFillerColors) s += 0.6
                    else -> {}
                }
            }
            colScores[c] = s
        }
        var bestCol = -1
        var bestNetScore = 0.0
        var bestCoords = emptyList<CellCoord>()
        for (c in 0 until board.cols) {
            if (colHits[c].size < 2) continue
            val adjCols = buildList {
                if (c > 0) add(c - 1)
                if (c + 1 < board.cols) add(c + 1)
            }
            val overwriteLoss = adjCols.minOfOrNull { colScores[it] * 0.85 } ?: 0.0
            val net = colScores[c] - overwriteLoss
            if (net > bestNetScore) {
                bestNetScore = net
                bestCol = c
                bestCoords = colHits[c]
            }
        }
        return if (bestCol >= 0) bestCol to bestCoords else null
    }
}
