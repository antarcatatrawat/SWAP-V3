package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.SpecialType
import kotlin.math.abs

/**
 * Actionable booster target recommendation shared across RecommendationEngineV2,
 * TimingAdvisor, MainScreen cards, DeadBoard rescue, and OverlayMarkerView.
 */
data class BoosterTargetRecommendation(
    val boosterId: String,
    val boosterShortName: String,
    val targetType: BoosterTargetType,
    /** Readiness score 0..100 against the booster's effective threshold. */
    val readinessScore: Int,
    /** Effective threshold 22..88 factoring Power Up, PvP risk, activation decay & modifiers. */
    val readinessThreshold: Int,
    val isReadyToActivate: Boolean,
    val shortLabel: String,
    val detailReason: String,
    val targetCells: List<CellCoord> = emptyList(),
    val targetRow: Int? = null,
    val targetCol: Int? = null,
    val targetColor: PieceColor? = null,
    val convergeToTopEdge: Boolean = false,
    val uncertainTargetRatio: Float = 0f,
    val isPreviewOnly: Boolean = false,
    val isEstimated: Boolean = false,
    val missingRequirementWarning: String? = null,
    val simulatedPointsEstimate: Int? = null,
    /** Raw internal numeric score used for 10% anti-flicker hysteresis comparison. */
    internal val rawScore: Double = 0.0
) {
    val isTargetUncertain: Boolean get() = uncertainTargetRatio >= 0.30f
}

/**
 * Lightweight anti-flicker hysteresis memory for live booster target selection.
 * Automatically resets whenever boosterId, grid dimensions, or antiGravity flips.
 */
data class BoosterTargetHysteresis(
    val boosterId: String,
    val rows: Int,
    val cols: Int,
    val antiGravity: Boolean,
    val previous: BoosterTargetRecommendation
)

object BoosterTargetSolver {

    private const val HYSTERESIS_RATIO = 1.10
    private const val LOW_CONF_THRESHOLD = 0.72f

    fun solve(
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        loadout: LoadoutStrategyContext,
        bestSwapPoints: Int? = null,
        isDeadBoard: Boolean = false,
        hysteresis: BoosterTargetHysteresis? = null
    ): BoosterTargetRecommendation? {
        val booster = loadout.booster ?: return null
        val profile = BoosterStrategyRegistry.profileFor(booster.id) ?: return null
        val threshold = BoosterStrategyRegistry.effectiveThreshold(profile, booster, params, strategy)
        val estimated = profile.isRandomEstimated

        if (profile.targetType == BoosterTargetType.NONE &&
            profile.boosterId !in setOf("mastermind", "butler_bot")
        ) {
            return BoosterTargetRecommendation(
                boosterId = booster.id,
                boosterShortName = booster.shortName,
                targetType = BoosterTargetType.NONE,
                readinessScore = 50,
                readinessThreshold = threshold,
                isReadyToActivate = false,
                shortLabel = booster.shortName,
                detailReason = profile.strategyNote,
                isEstimated = true,
                rawScore = 0.0
            )
        }

        val computed = when (profile.targetType) {
            BoosterTargetType.NONE -> solveRescueBooster(booster.id, booster.shortName, profile, board, bestSwapPoints, isDeadBoard, threshold)
            BoosterTargetType.CELL_CROSS -> solveCellCross(booster.id, booster.shortName, profile, board, params, strategy, threshold)
            BoosterTargetType.ROW -> solveBestRow(booster.id, booster.shortName, profile, board, params, strategy, threshold)
            BoosterTargetType.COL -> solveBestCol(booster.id, booster.shortName, profile, board, params, strategy, threshold)
            BoosterTargetType.COPY_COL -> solveQueenCobraCol(booster.id, booster.shortName, profile, board, params, strategy, threshold)
            BoosterTargetType.COLOR -> solveBestColor(booster.id, booster.shortName, profile, board, params, strategy, threshold)
            BoosterTargetType.CONVERGE_EDGE -> solveConvergeEdge(booster.id, booster.shortName, profile, board, params, strategy, threshold)
            BoosterTargetType.SPECIAL_COPY -> solveSpecialCopy(booster.id, booster.shortName, profile, board, strategy, threshold)
            BoosterTargetType.AREA_CLUSTER -> solveAreaCluster(booster.id, booster.shortName, profile, board, params, strategy, threshold)
            BoosterTargetType.LONGEST_MATCH_SWAP -> solveLongestMatchHint(booster.id, booster.shortName, profile, board, bestSwapPoints, threshold)
        }

        // Apply 10% anti-flicker hysteresis only if boosterId, grid dimensions, and antiGravity still match
        val prev = hysteresis?.previous
        val finalTarget = if (
            hysteresis != null &&
            prev != null &&
            hysteresis.boosterId == booster.id &&
            hysteresis.rows == board.rows &&
            hysteresis.cols == board.cols &&
            hysteresis.antiGravity == strategy.antiGravity &&
            prev.targetType == computed.targetType &&
            isStillValidTarget(prev, board, profile) &&
            computed.rawScore < prev.rawScore * HYSTERESIS_RATIO
        ) {
            prev.copy(
                readinessThreshold = threshold,
                isReadyToActivate = prev.readinessScore >= threshold,
                isEstimated = estimated || prev.isEstimated
            )
        } else {
            computed
        }

        return finalTarget.copy(isEstimated = estimated || finalTarget.isEstimated)
    }

    /**
     * Fast post-swap readiness delta (`readinessAfter - readinessBefore`) computed from the
     * simulation's already-available [boardAfter] so moves that protect or improve booster setup
     * are rewarded without re-running MC simulations.
     */
    fun computeReadinessScore(
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        profile: BoosterStrategyProfile
    ): Double {
        if (profile.requiredColor != null) {
            val reqCount = countColor(board, profile.requiredColor)
            val specialBonus = countCombinableSpecials(board) * 8.0
            return if (reqCount == 0) 0.0 else (reqCount * 10.0 + specialBonus).coerceAtMost(100.0)
        }
        var score = 0.0
        if (profile.preservesSpecials) {
            score += countCombinableSpecials(board) * 16.0
        }
        if (profile.preservesDominantColor) {
            val bestCount = dominantSafeColorCount(board, strategy, profile.avoidsRedOnRedAlert)
            score += bestCount * 6.5
        }
        if (profile.targetType == BoosterTargetType.COPY_COL || profile.targetType == BoosterTargetType.ROW || profile.targetType == BoosterTargetType.CELL_CROSS) {
            score += countModeObjectiveTiles(board, params, strategy) * 5.0
        }
        return score.coerceIn(0.0, 100.0)
    }

    private fun isStillValidTarget(
        prev: BoosterTargetRecommendation,
        board: BoardState,
        profile: BoosterStrategyProfile
    ): Boolean {
        if (prev.targetRow != null && prev.targetRow !in 0 until board.rows) return false
        if (prev.targetCol != null && prev.targetCol !in 0 until board.cols) return false
        if (prev.targetColor != null && countColor(board, prev.targetColor) == 0) return false
        if (profile.targetType == BoosterTargetType.SPECIAL_COPY && prev.targetCells.isNotEmpty()) {
            val c = prev.targetCells.first()
            if (!board.inBounds(c.row, c.col)) return false
            if (board.cellAt(c) !is CellContent.SpecialPiece) return false
        }
        return true
    }

    private fun solveRescueBooster(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        bestSwapPoints: Int?,
        isDeadBoard: Boolean,
        threshold: Int
    ): BoosterTargetRecommendation {
        val weakness = when {
            isDeadBoard -> 95
            bestSwapPoints == null -> 50
            bestSwapPoints <= 4 -> 86
            bestSwapPoints <= 7 -> 68
            bestSwapPoints <= 11 -> 44
            else -> 24
        }
        val label = if (isDeadBoard || weakness >= threshold) "$shortName: Pakai!" else "$shortName: Simpan"
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.NONE,
            readinessScore = weakness,
            readinessThreshold = threshold,
            isReadyToActivate = isDeadBoard || weakness >= threshold,
            shortLabel = label.take(20),
            detailReason = if (isDeadBoard) {
                "Papan buntu — $shortName dapat membuka match baru tanpa pakai Perk."
            } else if (weakness >= threshold) {
                "Opsi swap papan lemah — cocok memakai $shortName untuk susun ulang."
            } else {
                "Swap papan masih kuat — simpan $shortName untuk papan sulit."
            },
            uncertainTargetRatio = board.unknownRatio(),
            isEstimated = true,
            rawScore = weakness.toDouble()
        )
    }

    private fun solveCellCross(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        threshold: Int
    ): BoosterTargetRecommendation {
        val isHighVoltage = id == "high_voltage"
        var bestR = board.rows / 2
        var bestC = board.cols / 2
        var bestScore = -1.0
        var bestCells = emptyList<CellCoord>()

        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val crossCoords = ArrayList<CellCoord>(board.rows + board.cols - 1)
                for (cc in 0 until board.cols) crossCoords.add(CellCoord(r, cc))
                for (rr in 0 until board.rows) if (rr != r) crossCoords.add(CellCoord(rr, c))

                val score = if (isHighVoltage) {
                    // High Voltage chains only colors appearing >= 2 times across the chosen row + col
                    val colorCounts = mutableMapOf<PieceColor, Int>()
                    var objBonus = 0.0
                    for (coord in crossCoords) {
                        val col = board.colorOf(coord)
                        if (col != null) colorCounts[col] = (colorCounts[col] ?: 0) + 1
                        objBonus += cellObjectiveValue(board, coord, params, strategy) * 0.6
                    }
                    val chained = colorCounts.entries.sumOf { (col, cnt) ->
                        if (cnt < 2) 0.0
                        else if (strategy.redAlertActive && col == PieceColor.RED) cnt * 0.1
                        else cnt * 1.4
                    }
                    chained + objBonus
                } else {
                    // Laser Beam: sum unique cells in row + col WITHOUT double-counting center (r, c)
                    var s = 0.0
                    for (coord in crossCoords) {
                        s += cellObjectiveValue(board, coord, params, strategy)
                    }
                    s
                }
                if (score > bestScore) {
                    bestScore = score
                    bestR = r
                    bestC = c
                    bestCells = crossCoords
                }
            }
        }

        val simEst = simulateClearImpact(board, bestCells, params, strategy)
        val uncertainRatio = uncertainRatioOf(board, bestCells)
        val normalizedReadiness = (bestScore * 3.8).toInt().coerceIn(0, 100)
        val qMark = if (uncertainRatio >= 0.30f) "?" else ""
        val label = "$shortName B${bestR + 1}+K${bestC + 1}$qMark".take(20)
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.CELL_CROSS,
            readinessScore = normalizedReadiness,
            readinessThreshold = threshold,
            isReadyToActivate = normalizedReadiness >= threshold,
            shortLabel = label,
            detailReason = if (isHighVoltage) {
                "Persimpangan B${bestR + 1}+K${bestC + 1} memaksimalkan rantai ≥2 warna sama (~${simEst} pts)."
            } else {
                "Persimpangan B${bestR + 1}+K${bestC + 1} menyapu special/target terbanyak (~${simEst} pts)."
            },
            targetCells = listOf(CellCoord(bestR, bestC)),
            targetRow = bestR,
            targetCol = bestC,
            uncertainTargetRatio = uncertainRatio,
            simulatedPointsEstimate = simEst,
            rawScore = bestScore
        )
    }

    private fun solveBestRow(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        threshold: Int
    ): BoosterTargetRecommendation {
        val fixedMiddle = id == "rubber_ducky"
        var bestR = board.rows / 2
        var bestScore = -1.0
        var bestCoords = emptyList<CellCoord>()

        val candidateRows = if (fixedMiddle) listOf(board.rows / 2) else (0 until board.rows).toList()
        for (r in candidateRows) {
            val coords = (0 until board.cols).map { c -> CellCoord(r, c) }
            val s = coords.sumOf { cellObjectiveValue(board, it, params, strategy) }
            if (s > bestScore) {
                bestScore = s
                bestR = r
                bestCoords = coords
            }
        }
        val simEst = simulateClearImpact(board, bestCoords, params, strategy)
        val uncertainRatio = uncertainRatioOf(board, bestCoords)
        val readiness = ((bestScore * 6.0) + simEst * 0.6).toInt().coerceIn(0, 100)
        val qMark = if (uncertainRatio >= 0.30f) "?" else ""
        val label = if (fixedMiddle) "Quack B${bestR + 1}$qMark" else "$shortName B${bestR + 1}$qMark"
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.ROW,
            readinessScore = readiness,
            readinessThreshold = threshold,
            isReadyToActivate = readiness >= threshold,
            shortLabel = label.take(20),
            detailReason = if (fixedMiddle) {
                "Baris tengah B${bestR + 1} jadi jalur utama Quack Attack (~${simEst} pts)."
            } else {
                "Baris B${bestR + 1} punya kepadatan target/special terbaik (~${simEst} pts)."
            },
            targetCells = bestCoords.take(board.cols),
            targetRow = bestR,
            uncertainTargetRatio = uncertainRatio,
            simulatedPointsEstimate = simEst,
            rawScore = bestScore + simEst * 0.2
        )
    }

    private fun solveBestCol(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        threshold: Int
    ): BoosterTargetRecommendation {
        var bestC = board.cols / 2
        var bestScore = -1.0
        var bestCoords = emptyList<CellCoord>()
        for (c in 0 until board.cols) {
            val coords = (0 until board.rows).map { r -> CellCoord(r, c) }
            val s = coords.sumOf { cellObjectiveValue(board, it, params, strategy) }
            if (s > bestScore) {
                bestScore = s
                bestC = c
                bestCoords = coords
            }
        }
        val simEst = simulateClearImpact(board, bestCoords, params, strategy)
        val uncertainRatio = uncertainRatioOf(board, bestCoords)
        val readiness = ((bestScore * 6.0) + simEst * 0.6).toInt().coerceIn(0, 100)
        val qMark = if (uncertainRatio >= 0.30f) "?" else ""
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.COL,
            readinessScore = readiness,
            readinessThreshold = threshold,
            isReadyToActivate = readiness >= threshold,
            shortLabel = "$shortName K${bestC + 1}$qMark".take(20),
            detailReason = "Kolom K${bestC + 1} paling padat target/special (~${simEst} pts).",
            targetCells = bestCoords,
            targetCol = bestC,
            uncertainTargetRatio = uncertainRatio,
            simulatedPointsEstimate = simEst,
            rawScore = bestScore + simEst * 0.2
        )
    }

    private fun solveQueenCobraCol(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        threshold: Int
    ): BoosterTargetRecommendation {
        // Queen Cobra copies column c onto an adjacent neighbor target col (c-1 or c+1), overwriting it.
        // Maximize copied column value minus the lost value of the weaker adjacent column being overwritten.
        val colScores = DoubleArray(board.cols) { c ->
            (0 until board.rows).sumOf { r ->
                val coord = CellCoord(r, c)
                val base = cellObjectiveValue(board, coord, params, strategy)
                val specialExtra = if (board.cellAt(coord) is CellContent.SpecialPiece) 2.2 else 0.0
                base + specialExtra
            }
        }
        var bestC = 0
        var bestOverwriteCol = if (board.cols > 1) 1 else 0
        var bestCombined = Double.NEGATIVE_INFINITY
        for (c in 0 until board.cols) {
            val adjCols = buildList {
                if (c > 0) add(c - 1)
                if (c + 1 < board.cols) add(c + 1)
            }
            val overwriteTarget = adjCols.minByOrNull { colScores[it] } ?: c
            val netGain = if (adjCols.isEmpty()) colScores[c] else colScores[c] - colScores[overwriteTarget] * 0.85
            if (netGain > bestCombined) {
                bestCombined = netGain
                bestC = c
                bestOverwriteCol = overwriteTarget
            }
        }
        val coords = (0 until board.rows).map { r -> CellCoord(r, bestC) }
        val uncertainRatio = uncertainRatioOf(board, coords)
        val rawGainReadiness = ((colScores[bestC] + bestCombined.coerceAtLeast(0.0)) * 3.2).toInt()
        val readiness = rawGainReadiness.coerceIn(0, 100)
        val qMark = if (uncertainRatio >= 0.30f) "?" else ""
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.COPY_COL,
            readinessScore = readiness,
            readinessThreshold = threshold,
            isReadyToActivate = readiness >= threshold,
            shortLabel = "Cobra K${bestC + 1}→K${bestOverwriteCol + 1}$qMark".take(20),
            detailReason = "Salin kolom K${bestC + 1} timpa kolom K${bestOverwriteCol + 1} untuk net nilai tertinggi.",
            targetCells = coords,
            targetCol = bestC,
            uncertainTargetRatio = uncertainRatio,
            rawScore = bestCombined
        )
    }

    private fun solveBestColor(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        threshold: Int
    ): BoosterTargetRecommendation {
        val required = profile.requiredColor
        if (required != null) {
            val coords = collectColorCoords(board, required)
            if (coords.isEmpty()) {
                return BoosterTargetRecommendation(
                    boosterId = id,
                    boosterShortName = shortName,
                    targetType = BoosterTargetType.COLOR,
                    readinessScore = 0,
                    readinessThreshold = threshold,
                    isReadyToActivate = false,
                    shortLabel = "Butuh kuning!",
                    detailReason = "Tidak ada keping kuning di papan — tahan $shortName dulu!",
                    targetColor = required,
                    missingRequirementWarning = "Butuh kuning!",
                    rawScore = 0.0
                )
            }
            val uncertainRatio = uncertainRatioOf(board, coords)
            val readiness = (coords.size * 11 + countCombinableSpecials(board) * 10).coerceIn(0, 100)
            val qMark = if (uncertainRatio >= 0.30f) "?" else ""
            return BoosterTargetRecommendation(
                boosterId = id,
                boosterShortName = shortName,
                targetType = BoosterTargetType.COLOR,
                readinessScore = readiness,
                readinessThreshold = threshold,
                isReadyToActivate = readiness >= threshold,
                shortLabel = "Kuning (${coords.size})$qMark".take(20),
                detailReason = "Ada ${coords.size} keping kuning sebagai jalur sapuan $shortName.",
                targetCells = coords,
                targetColor = required,
                uncertainTargetRatio = uncertainRatio,
                missingRequirementWarning = if (coords.size <= 2) "Kuning tipis (${coords.size})" else null,
                rawScore = coords.size * 2.0
            )
        }

        val counts = mutableMapOf<PieceColor, MutableList<CellCoord>>()
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val coord = CellCoord(r, c)
                val col = board.colorOf(coord) ?: continue
                counts.getOrPut(col) { mutableListOf() }.add(coord)
            }
        }
        val redBlocked = profile.avoidsRedOnRedAlert && strategy.redAlertActive
        val candidates = counts.entries
            .filter { (color, _) -> !(redBlocked && color == PieceColor.RED && counts.size > 1) }
            .ifEmpty { counts.entries.toList() }

        val best = candidates.maxByOrNull { (color, coords) ->
            val baseVal = params.scoreValueFor(color).toDouble()
            val fillerBonus = if (color in strategy.effectiveFillerColors && !params.isBoosterReady) 0.4 else 0.0
            val greenSynergy = if (id == "crazy_clovers" && ModifierId.GIMME_GREENS in strategy.effectiveModifiers && color == PieceColor.GREEN) 1.0 else 0.0
            val docSkipPenalty = if (id == "doctor_color_se" && color in strategy.effectiveFillerColors) -1.2 else 0.0
            val froggyRainbowBonus = if (id == "froggy_fu" && ModifierId.RAINBOW in strategy.effectiveModifiers) 1.0 else 0.0
            coords.size * (baseVal + 1.0 + fillerBonus + greenSynergy + docSkipPenalty + froggyRainbowBonus)
        }
        if (best == null) {
            return BoosterTargetRecommendation(
                boosterId = id,
                boosterShortName = shortName,
                targetType = BoosterTargetType.COLOR,
                readinessScore = 0,
                readinessThreshold = threshold,
                isReadyToActivate = false,
                shortLabel = shortName,
                detailReason = "Warna papan belum terbaca jelas.",
                isEstimated = true
            )
        }
        val color = best.key
        val coords = best.value
        val uncertainRatio = uncertainRatioOf(board, coords)
        val readiness = (coords.size * 7 + if (ModifierId.RAINBOW in strategy.effectiveModifiers) 14 else 0).coerceIn(0, 100)
        val qMark = if (uncertainRatio >= 0.30f) "?" else ""
        val redWarn = if (redBlocked && color == PieceColor.RED) " • Waspada Red Alert!" else ""
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.COLOR,
            readinessScore = readiness,
            readinessThreshold = threshold,
            isReadyToActivate = readiness >= threshold,
            shortLabel = "${shortName.take(6)}: ${color.displayName.take(5)} (${coords.size})$qMark".take(20),
            detailReason = "Target ${color.displayName} (${coords.size} keping) memberi nilai tertinggi$redWarn",
            targetCells = coords,
            targetColor = color,
            uncertainTargetRatio = uncertainRatio,
            rawScore = coords.size * (params.scoreValueFor(color) + 1.0)
        )
    }

    private fun solveConvergeEdge(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        threshold: Int
    ): BoosterTargetRecommendation {
        val colorRec = solveBestColor(id, shortName, profile, board, params, strategy, threshold)
        val edgeRow = if (strategy.antiGravity) 0 else board.rows - 1
        val edgeLabel = if (strategy.antiGravity) "Atas" else "Bawah"
        val qMark = if (colorRec.isTargetUncertain) "?" else ""
        val short = colorRec.targetColor?.let { "${it.displayName.take(5)}→$edgeLabel$qMark" } ?: "$shortName→$edgeLabel"
        return colorRec.copy(
            targetType = BoosterTargetType.CONVERGE_EDGE,
            targetRow = edgeRow,
            convergeToTopEdge = strategy.antiGravity,
            shortLabel = short.take(20),
            detailReason = "${colorRec.detailReason} • Arah tepi: $edgeLabel (${if (strategy.antiGravity) "Anti-Gravity" else "Normal"})."
        )
    }

    private fun solveSpecialCopy(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        strategy: StrategyProfile,
        threshold: Int
    ): BoosterTargetRecommendation {
        var bestCoord: CellCoord? = null
        var bestVal = 0.0
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val coord = CellCoord(r, c)
                val cell = board.cellAt(coord)
                if (cell is CellContent.SpecialPiece) {
                    val v = when (cell.type) {
                        SpecialType.LIGHTNING -> 10.0
                        SpecialType.MUSHROOM -> 9.0
                        SpecialType.CROSSHAIR, SpecialType.ZAPPER -> 8.5
                        SpecialType.BOMB -> 8.0
                        SpecialType.ARROW_H, SpecialType.ARROW_V -> 6.0
                        else -> 4.0
                    }
                    if (v > bestVal) {
                        bestVal = v
                        bestCoord = coord
                    }
                }
            }
        }
        val targets = listOfNotNull(bestCoord)
        val uncertainRatio = if (bestCoord != null) uncertainRatioOf(board, targets) else 0f
        val specialCount = countCombinableSpecials(board)
        val readiness = if (bestCoord != null) (bestVal * 7.5 + specialCount * 8).toInt().coerceIn(0, 100) else 25
        val qMark = if (uncertainRatio >= 0.30f) "?" else ""
        val label = bestCoord?.let { "Cleo (${it.row + 1},${it.col + 1})$qMark" } ?: "Cleo: Cari ★"
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.SPECIAL_COPY,
            readinessScore = readiness,
            readinessThreshold = threshold,
            isReadyToActivate = readiness >= threshold,
            shortLabel = label.take(20),
            detailReason = if (bestCoord != null) {
                "Salin special bernilai tinggi di (${bestCoord.row + 1},${bestCoord.col + 1})."
            } else {
                "Belum ada special/jamur tinggi — buat special dulu sebelum $shortName."
            },
            targetCells = targets,
            uncertainTargetRatio = uncertainRatio,
            rawScore = bestVal + specialCount * 1.5
        )
    }

    private fun solveAreaCluster(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        params: EventParameters,
        strategy: StrategyProfile,
        threshold: Int
    ): BoosterTargetRecommendation {
        var bestR = board.rows / 2
        var bestC = board.cols / 2
        var bestScore = -1.0
        var bestWindow = emptyList<CellCoord>()
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                var s = 0.0
                val window = mutableListOf<CellCoord>()
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val nr = r + dr
                        val nc = c + dc
                        if (board.inBounds(nr, nc)) {
                            val coord = CellCoord(nr, nc)
                            window += coord
                            s += cellObjectiveValue(board, coord, params, strategy)
                        }
                    }
                }
                if (s > bestScore) {
                    bestScore = s
                    bestR = r
                    bestC = c
                    bestWindow = window
                }
            }
        }
        val simEst = simulateClearImpact(board, bestWindow, params, strategy)
        val uncertainRatio = uncertainRatioOf(board, bestWindow)
        val readiness = (bestScore * 4.2 + simEst * 0.5 + countCombinableSpecials(board) * 6).toInt().coerceIn(0, 100)
        val qMark = if (uncertainRatio >= 0.30f) "?" else ""
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.AREA_CLUSTER,
            readinessScore = readiness,
            readinessThreshold = threshold,
            isReadyToActivate = readiness >= threshold,
            shortLabel = "$shortName (${bestR + 1},${bestC + 1})$qMark".take(20),
            detailReason = "Kluster padat sekitar (${bestR + 1},${bestC + 1}) (~${simEst} pts) • ${profile.strategyNote}",
            targetCells = listOf(CellCoord(bestR, bestC)),
            targetRow = bestR,
            targetCol = bestC,
            uncertainTargetRatio = uncertainRatio,
            isEstimated = true,
            simulatedPointsEstimate = simEst,
            rawScore = bestScore + simEst * 0.2
        )
    }

    private fun solveLongestMatchHint(
        id: String,
        shortName: String,
        profile: BoosterStrategyProfile,
        board: BoardState,
        bestSwapPoints: Int?,
        threshold: Int
    ): BoosterTargetRecommendation {
        val pts = bestSwapPoints ?: 6
        val readiness = (pts * 5 + countCombinableSpecials(board) * 8).coerceIn(0, 100)
        return BoosterTargetRecommendation(
            boosterId = id,
            boosterShortName = shortName,
            targetType = BoosterTargetType.LONGEST_MATCH_SWAP,
            readinessScore = readiness,
            readinessThreshold = threshold,
            isReadyToActivate = readiness >= threshold,
            shortLabel = if (readiness >= threshold) "$shortName→Match!" else "$shortName: Tahan",
            detailReason = "Aktifkan sebelum match terpanjang agar semburan api maksimal.",
            uncertainTargetRatio = board.unknownRatio(),
            isEstimated = false,
            rawScore = pts.toDouble()
        )
    }

    private fun cellObjectiveValue(
        board: BoardState,
        coord: CellCoord,
        params: EventParameters,
        strategy: StrategyProfile
    ): Double {
        val cell = board.cellAt(coord)
        var s = when (cell) {
            is CellContent.SpecialPiece -> when (cell.type) {
                SpecialType.LIGHTNING -> 4.0
                SpecialType.MUSHROOM -> 3.8
                SpecialType.CROSSHAIR, SpecialType.ZAPPER -> 3.5
                SpecialType.BOMB -> 3.2
                SpecialType.CHEST -> (strategy.blunderOrChestChargeValue ?: 3).toDouble()
                SpecialType.LEAF -> (strategy.jungleJamLeafValue ?: 3).toDouble()
                SpecialType.ARROW_H, SpecialType.ARROW_V -> 2.8
                else -> 2.0
            }
            is CellContent.ColorPiece -> {
                val base = params.scoreValueFor(cell.color).toDouble()
                val filler = if (cell.color in strategy.effectiveFillerColors && !params.isBoosterReady) 0.5 else 0.0
                val redPenalty = if (strategy.redAlertActive && cell.color == PieceColor.RED) -0.8 else 0.0
                val frozenBonus = if (cell.blocker.frozen) 2.5 else 0.0
                (base + filler + redPenalty + frozenBonus).coerceAtLeast(0.1)
            }
            else -> 0.0
        }
        val colMult = params.columnMultipliers[coord.col] ?: 1f
        s *= colMult
        if (strategy.floorIsLavaEnabled && (params.floorIsLavaHits[coord.col] ?: 0) >= 1) s += 2.6
        if (strategy.lightsUpEnabled && params.activeTargetColumn == coord.col) s += 1.8
        if (strategy.vegasViewsEnabled && coord in params.highlightedSpots) s += 3.0
        return s
    }

    private fun countModeObjectiveTiles(board: BoardState, params: EventParameters, strategy: StrategyProfile): Int {
        var count = 0
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val coord = CellCoord(r, c)
                val cell = board.cellAt(coord)
                if (cell is CellContent.SpecialPiece && (cell.type == SpecialType.LEAF || cell.type == SpecialType.CHEST || cell.type == SpecialType.MUSHROOM)) count++
                if (cell is CellContent.ColorPiece && cell.blocker.frozen) count++
                if (strategy.vegasViewsEnabled && coord in params.highlightedSpots) count++
                if (strategy.floorIsLavaEnabled && (params.floorIsLavaHits[c] ?: 0) >= 1) count++
            }
        }
        return count
    }

    private fun countCombinableSpecials(board: BoardState): Int =
        board.cells.count { it is CellContent.SpecialPiece && it.type.isCombinableSpecial }

    private fun countColor(board: BoardState, color: PieceColor): Int =
        board.cells.count { (it as? CellContent.ColorPiece)?.color == color }

    private fun collectColorCoords(board: BoardState, color: PieceColor): List<CellCoord> = buildList {
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val coord = CellCoord(r, c)
                if (board.colorOf(coord) == color) add(coord)
            }
        }
    }

    private fun dominantSafeColorCount(board: BoardState, strategy: StrategyProfile, avoidsRed: Boolean): Int {
        val counts = mutableMapOf<PieceColor, Int>()
        for (cell in board.cells) {
            val c = (cell as? CellContent.ColorPiece)?.color ?: continue
            if (avoidsRed && strategy.redAlertActive && c == PieceColor.RED) continue
            counts[c] = (counts[c] ?: 0) + 1
        }
        return counts.values.maxOrNull() ?: 0
    }

    private fun uncertainRatioOf(board: BoardState, coords: List<CellCoord>): Float {
        if (coords.isEmpty()) return 0f
        var uncertain = 0
        for (coord in coords) {
            if (!board.inBounds(coord.row, coord.col)) continue
            when (val cell = board.cellAt(coord)) {
                is CellContent.ColorPiece -> if (cell.uncertainKind || !cell.confidence.isFinite() || cell.confidence < LOW_CONF_THRESHOLD) uncertain++
                is CellContent.SpecialPiece -> if (!cell.confidence.isFinite() || cell.confidence < LOW_CONF_THRESHOLD) uncertain++
                CellContent.Empty, CellContent.Unknown -> uncertain++
            }
        }
        return uncertain.toFloat() / coords.size.toFloat()
    }

    /**
     * Lightweight real-physics booster impact estimator: expands any hit specials via BFS,
     * drops surviving tiles under normal/anti-gravity, and awards guaranteed post-drop cascades.
     */
    internal fun simulateClearImpact(
        board: BoardState,
        targetCoords: Collection<CellCoord>,
        params: EventParameters,
        strategy: StrategyProfile
    ): Int {
        if (targetCoords.isEmpty()) return 0
        val cleared = HashSet<CellCoord>(targetCoords.size * 2)
        val queue = ArrayDeque<CellCoord>()
        for (c in targetCoords) {
            if (board.inBounds(c.row, c.col) && cleared.add(c)) queue.add(c)
        }
        var points = 0.0
        var lightningHits = 0
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            val cell = board.cellAt(cur)
            if (cell is CellContent.SpecialPiece && !cell.blocker.isImmovable) {
                when (cell.type) {
                    SpecialType.ARROW_H -> {
                        for (cc in 0 until board.cols) {
                            val tc = CellCoord(cur.row, cc)
                            if (cleared.add(tc)) queue.add(tc)
                        }
                    }
                    SpecialType.ARROW_V -> {
                        for (rr in 0 until board.rows) {
                            val tc = CellCoord(rr, cur.col)
                            if (cleared.add(tc)) queue.add(tc)
                        }
                    }
                    SpecialType.BOMB -> {
                        for (rr in (cur.row - 1)..(cur.row + 1)) {
                            for (cc in (cur.col - 1)..(cur.col + 1)) {
                                if (board.inBounds(rr, cc)) {
                                    val tc = CellCoord(rr, cc)
                                    if (cleared.add(tc)) queue.add(tc)
                                }
                            }
                        }
                    }
                    SpecialType.CROSSHAIR, SpecialType.ZAPPER -> {
                        for (cc in 0 until board.cols) {
                            val tc = CellCoord(cur.row, cc)
                            if (cleared.add(tc)) queue.add(tc)
                        }
                        for (rr in 0 until board.rows) {
                            val tc = CellCoord(rr, cur.col)
                            if (cleared.add(tc)) queue.add(tc)
                        }
                    }
                    SpecialType.LIGHTNING -> lightningHits++
                    else -> Unit
                }
            }
        }
        for (tc in cleared) {
            val col = board.colorOf(tc)
            val mult = (params.columnMultipliers[tc.col] ?: 1f) * params.activeMushroomMultiplier.coerceAtLeast(1f)
            points += if (col != null) params.scoreValueFor(col).toDouble() * mult else 2.0 * mult
        }
        points += lightningHits * 11.0

        // Drop remaining cells and detect guaranteed wave-1 cascade matches (unknown refills stay Unknown)
        val afterCells = MutableList<CellContent>(board.rows * board.cols) { CellContent.Empty }
        for (c in 0 until board.cols) {
            if (!strategy.antiGravity) {
                var writeR = board.rows - 1
                for (r in board.rows - 1 downTo 0) {
                    val coord = CellCoord(r, c)
                    val cell = board.cellAt(r, c)
                    if (coord !in cleared && cell != CellContent.Empty) {
                        afterCells[board.indexOf(writeR, c)] = cell
                        writeR--
                    }
                }
                while (writeR >= 0) {
                    afterCells[board.indexOf(writeR, c)] = CellContent.Unknown
                    writeR--
                }
            } else {
                var writeR = 0
                for (r in 0 until board.rows) {
                    val coord = CellCoord(r, c)
                    val cell = board.cellAt(r, c)
                    if (coord !in cleared && cell != CellContent.Empty) {
                        afterCells[board.indexOf(writeR, c)] = cell
                        writeR++
                    }
                }
                while (writeR < board.rows) {
                    afterCells[board.indexOf(writeR, c)] = CellContent.Unknown
                    writeR++
                }
            }
        }
        val droppedBoard = board.copy(cells = afterCells)
        val postMatches = MatchDetector.detect(
            board = droppedBoard,
            squareMatchEnabled = strategy.squareMatchEnabled,
            extraMoveMinMatch = strategy.extraMoveMinMatch,
            merge2Enabled = strategy.merge2Enabled
        )
        for (g in postMatches) {
            points += g.cells.size * (params.scoreValueFor(g.color) + 0.5)
            if (g.grantsExtraMove) points += 8.0
        }
        return kotlin.math.round(points).toInt().coerceAtLeast(0)
    }
}
