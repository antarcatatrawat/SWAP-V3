package com.example.engine

import com.example.model.BoardState
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.PieceColor
import com.example.model.SwapPair
import kotlin.math.ceil
import kotlin.random.Random

/**
 * Dirichlet-smoothed empirical refill distribution learned per color profile
 * (Normal vs Assist) from real sessions. Falls back to uniform (ESTIMATED)
 * when sample counts are low so no color ever gets zero probability.
 */
data class RefillDistribution(
    val counts: Map<PieceColor, Int> = emptyMap(),
    val alphaPrior: Double = 3.0
) {
    val totalObserved: Int get() = counts.values.sum()
    val isLearned: Boolean get() = totalObserved >= 30

    fun weightsFor(palette: List<PieceColor>): Map<PieceColor, Double> =
        palette.associateWith { (counts[it] ?: 0) + alphaPrior }

    fun observe(colors: Iterable<PieceColor>): RefillDistribution {
        val next = counts.toMutableMap()
        for (c in colors) next[c] = (next[c] ?: 0) + 1
        return copy(counts = next)
    }
}

/**
 * Stateful observer that learns empirical refill colors across consecutive stable
 * boards using per-column multiset color increases (immune to pure gravity shifts).
 * Isolated by [sessionKey] (mode + color profile) so stats never bleed across modes.
 */
class RefillSessionTracker {
    private var lastSessionKey: String? = null
    private var previousBoard: BoardState? = null
    private var distribution: RefillDistribution = RefillDistribution()

    @Synchronized
    fun current(): RefillDistribution = distribution

    @Synchronized
    fun reset() {
        previousBoard = null
        distribution = RefillDistribution()
        lastSessionKey = null
    }

    @Synchronized
    fun observeStableBoard(
        board: BoardState,
        sessionKey: String,
        minConfidence: Float = 0.78f
    ): RefillDistribution {
        if (lastSessionKey != sessionKey) {
            lastSessionKey = sessionKey
            previousBoard = board
            distribution = RefillDistribution()
            return distribution
        }
        val prev = previousBoard
        previousBoard = board
        if (prev == null || prev.rows != board.rows || prev.cols != board.cols) {
            return distribution
        }

        val totalCells = board.rows * board.cols
        if (totalCells <= 0) return distribution

        var changedCells = 0
        for (i in 0 until totalCells) {
            if (prev.cells[i] != board.cells[i]) changedCells++
        }
        // Ignore static boards (no refill) and full-board resets / new rounds (>65% diff)
        if (changedCells < 2 || changedCells > (totalCells * 0.65f).toInt()) {
            return distribution
        }

        val observedNewColors = ArrayList<PieceColor>()
        for (c in 0 until board.cols) {
            var colChanged = false
            for (r in 0 until board.rows) {
                if (prev.cellAt(r, c) != board.cellAt(r, c)) {
                    colChanged = true
                    break
                }
            }
            if (!colChanged) continue

            val prevCounts = HashMap<PieceColor, Int>(8)
            val curCounts = HashMap<PieceColor, Int>(8)
            val curHighConfCounts = HashMap<PieceColor, Int>(8)
            for (r in 0 until board.rows) {
                val pCell = prev.cellAt(r, c)
                if (pCell is com.example.model.CellContent.ColorPiece) {
                    prevCounts[pCell.color] = (prevCounts[pCell.color] ?: 0) + 1
                }
                val cCell = board.cellAt(r, c)
                if (cCell is com.example.model.CellContent.ColorPiece) {
                    curCounts[cCell.color] = (curCounts[cCell.color] ?: 0) + 1
                    if (!cCell.uncertainKind && cCell.confidence >= minConfidence) {
                        curHighConfCounts[cCell.color] = (curHighConfCounts[cCell.color] ?: 0) + 1
                    }
                }
            }
            for ((color, nowCnt) in curCounts) {
                val prevCnt = prevCounts[color] ?: 0
                val delta = nowCnt - prevCnt
                if (delta > 0) {
                    val reliableCap = curHighConfCounts[color] ?: 0
                    val toAdd = minOf(delta, reliableCap)
                    repeat(toAdd) { observedNewColors += color }
                }
            }
        }
        if (observedNewColors.isNotEmpty()) {
            distribution = distribution.observe(observedNewColors)
        }
        return distribution
    }
}

/**
 * Chain-aware Monte Carlo distribution metrics computed with Common Random Numbers (CRN).
 */
data class MonteCarloMetrics(
    val sampleCount: Int,
    val pointsP25: Double,
    val pointsMean: Double,
    val pointsP90: Double,
    val chainDepthMean: Double,
    val chainDepthP90: Double,
    val specialChainMean: Double,
    val extraMoveChainEv: Double,
    val deadBoardRisk: Double,
    val beam2PlyEv: Double,
    val opponentExpectimaxPenalty: Double,
    val extraCascadeProbability: Double,
    val isLearnedRefill: Boolean
)

object MonteCarloRefill {

    /**
     * Evaluates a single candidate swap across [sampleCount] Common Random Numbers (CRN)
     * sequences keyed by `(boardSignature, sampleIndex)` so all candidates share the
     * exact same refill streams (variance reduction + full determinism).
     */
    fun evaluateCandidate(
        board: BoardState,
        boardSignature: Long,
        pair: SwapPair,
        mode: GameMode,
        params: EventParameters,
        sampleCount: Int,
        refillDistribution: RefillDistribution,
        enableBeam2Ply: Boolean,
        enableExpectimaxPvP: Boolean,
        strategyProfile: StrategyProfile? = null,
        maxCascadeDepth: Int = CascadeSimulator.MAX_CASCADE_DEPTH,
        deadlineNanos: Long = Long.MAX_VALUE,
        maxBeamSamples: Int = if (enableBeam2Ply) sampleCount else 0,
        maxBeamFollowCheck: Int = 6,
        maxExpectimaxSamples: Int = if (enableExpectimaxPvP) sampleCount else 0
    ): MonteCarloMetrics {
        if (sampleCount <= 0) {
            return MonteCarloMetrics(
                sampleCount = 0, pointsP25 = 0.0, pointsMean = 0.0, pointsP90 = 0.0,
                chainDepthMean = 0.0, chainDepthP90 = 0.0, specialChainMean = 0.0,
                extraMoveChainEv = 0.0, deadBoardRisk = 0.0, beam2PlyEv = 0.0,
                opponentExpectimaxPenalty = 0.0, extraCascadeProbability = 0.0,
                isLearnedRefill = refillDistribution.isLearned
            )
        }

        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        val palette = board.activePalette
        val weights = if (refillDistribution.isLearned) {
            refillDistribution.weightsFor(palette)
        } else {
            null
        }
        val cumWeights: DoubleArray? = if (weights != null && palette.isNotEmpty()) {
            DoubleArray(palette.size).also { arr ->
                var acc = 0.0
                for (pIdx in palette.indices) {
                    acc += (weights[palette[pIdx]] ?: 1.0).coerceAtLeast(0.05)
                    arr[pIdx] = acc
                }
            }
        } else null
        val totalWeight = cumWeights?.lastOrNull() ?: 0.0

        val pointsList = DoubleArray(sampleCount)
        val depths = DoubleArray(sampleCount)
        var completedSamples = 0
        var extraCascadeSamples = 0
        var specialChainsSum = 0.0
        var extraMovesSum = 0.0
        var deadBoards = 0
        var beamSum = 0.0
        var beamSamplesDone = 0
        var oppReplySum = 0.0
        var oppSamplesDone = 0

        for (i in 0 until sampleCount) {
            if (System.nanoTime() >= deadlineNanos) break
            // CRN seed: strictly determined by board signature + sample index
            val seed = (boardSignature xor (i.toLong() * -0x61c8864680b583ebL))
            val rng = Random(seed)
            val crnProvider: (Int, Int, Int, List<PieceColor>, Map<PieceColor, Double>?) -> PieceColor =
                { wave, col, slot, p, _ ->
                    sampleCrnColorFast(boardSignature, i, wave, col, slot, p, cumWeights, totalWeight)
                }
            val sim = CascadeSimulator.simulateSwap(
                board = board,
                pair = pair,
                mode = mode,
                params = params,
                maxCascadeDepth = maxCascadeDepth,
                refillRng = rng,
                refillWeights = weights,
                crnRefillProvider = crnProvider,
                strategyProfile = strategy,
                deadlineNanos = deadlineNanos
            )
            if (System.nanoTime() >= deadlineNanos) break
            val pts = if (strategy.capsScoreAtCheckpoint) sim.cappedCheckpointPoints.toDouble() else sim.directPoints.toDouble()

            val keepsTurn = RecommendationEngineV2.keepsTurnAfterMove(strategy, params, sim)
            val canUseBeamThisSample = enableBeam2Ply && i < maxBeamSamples && keepsTurn
            val canUseExpectimaxThisSample = enableExpectimaxPvP && i < maxExpectimaxSamples &&
                strategy.useOpponentExpectimax && !keepsTurn
            var sampleBeam = 0.0
            var sampleOppReply = 0.0
            var ranBeam = false
            var ranExpectimax = false
            if (!canUseBeamThisSample && !canUseExpectimaxThisSample) {
                if (!hasAnyLegalSwap(
                        board = sim.finalBoard,
                        squareMatchEnabled = strategy.squareMatchEnabled,
                        merge2Enabled = strategy.merge2Enabled
                    )
                ) {
                    deadBoards++
                }
            } else {
                val followLimit = if (canUseExpectimaxThisSample) maxOf(6, maxBeamFollowCheck) else maxBeamFollowCheck.coerceIn(2, 8)
                val followSwaps = enumeratePrioritizedLegalSwaps(
                    board = sim.finalBoard,
                    squareMatchEnabled = strategy.squareMatchEnabled,
                    extraMoveMinMatch = strategy.extraMoveMinMatch,
                    merge2Enabled = strategy.merge2Enabled,
                    maxCheck = followLimit
                )
                if (System.nanoTime() >= deadlineNanos) break
                if (followSwaps.isEmpty()) {
                    deadBoards++
                } else {
                    var bestFollowVal = 0.0
                    var bestOppDanger = 0.0
                    var sampleInterrupted = false
                    for (follow in followSwaps) {
                        if (System.nanoTime() >= deadlineNanos) {
                            sampleInterrupted = true
                            break
                        }
                        val fSim = CascadeSimulator.simulateSwap(
                            board = sim.finalBoard,
                            pair = follow,
                            mode = mode,
                            params = params,
                            maxCascadeDepth = 2,
                            refillRng = null,
                            refillWeights = null,
                            strategyProfile = strategy,
                            deadlineNanos = deadlineNanos
                        )
                        if (System.nanoTime() >= deadlineNanos) {
                            sampleInterrupted = true
                            break
                        }
                        val basePts = if (strategy.capsScoreAtCheckpoint) fSim.cappedCheckpointPoints else fSim.directPoints
                        val comboBonus = if (fSim.isSpecialComboSwap) 30.0 else 0.0
                        val specialVal = fSim.createdSpecials.sumOf {
                            12.0 * RecommendationEngineV2.specialValueMultiplier(it)
                        }
                        val valScore = basePts + fSim.extraMoveCount * 18.0 + specialVal + comboBonus
                        if (valScore > bestFollowVal) bestFollowVal = valScore
                        if (canUseExpectimaxThisSample) {
                            val danger = RecommendationEngineV2.computeOpponentDangerScore(fSim, strategy)
                            if (danger > bestOppDanger) bestOppDanger = danger
                        }
                    }
                    if (sampleInterrupted) break
                    if (canUseBeamThisSample) {
                        sampleBeam = bestFollowVal * 0.45
                        ranBeam = true
                    }
                    if (canUseExpectimaxThisSample) {
                        sampleOppReply = bestOppDanger
                        ranExpectimax = true
                    }
                }
            }

            pointsList[completedSamples] = pts
            depths[completedSamples] = sim.cascadeWaves.toDouble()
            if (sim.cascadeWaves > 1) extraCascadeSamples++
            specialChainsSum += sim.specialChainCount
            extraMovesSum += sim.extraMoveCount
            if (ranBeam) {
                beamSum += sampleBeam
                beamSamplesDone++
            }
            if (ranExpectimax) {
                oppReplySum += sampleOppReply
                oppSamplesDone++
            }
            completedSamples++
        }

        if (completedSamples == 0) {
            return MonteCarloMetrics(
                sampleCount = 0, pointsP25 = 0.0, pointsMean = 0.0, pointsP90 = 0.0,
                chainDepthMean = 0.0, chainDepthP90 = 0.0, specialChainMean = 0.0,
                extraMoveChainEv = 0.0, deadBoardRisk = 0.0, beam2PlyEv = 0.0,
                opponentExpectimaxPenalty = 0.0, extraCascadeProbability = 0.0,
                isLearnedRefill = refillDistribution.isLearned
            )
        }
        val completedPoints = pointsList.copyOf(completedSamples).apply { sort() }
        val completedDepths = depths.copyOf(completedSamples).apply { sort() }
        val p25 = percentile(completedPoints, 0.25)
        val p90 = percentile(completedPoints, 0.90)
        val depthP90 = percentile(completedDepths, 0.90)

        return MonteCarloMetrics(
            sampleCount = completedSamples,
            pointsP25 = p25,
            pointsMean = completedPoints.average(),
            pointsP90 = p90,
            chainDepthMean = completedDepths.average(),
            chainDepthP90 = depthP90,
            specialChainMean = specialChainsSum / completedSamples,
            extraMoveChainEv = extraMovesSum / completedSamples,
            deadBoardRisk = deadBoards.toDouble() / completedSamples,
            beam2PlyEv = if (beamSamplesDone > 0) beamSum / beamSamplesDone else 0.0,
            opponentExpectimaxPenalty = if (oppSamplesDone > 0) oppReplySum / oppSamplesDone else 0.0,
            extraCascadeProbability = extraCascadeSamples.toDouble() / completedSamples,
            isLearnedRefill = refillDistribution.isLearned
        )
    }

    private fun sampleCrnColorFast(
        boardSig: Long,
        sampleIdx: Int,
        wave: Int,
        col: Int,
        slot: Int,
        palette: List<PieceColor>,
        cumWeights: DoubleArray?,
        totalWeight: Double
    ): PieceColor {
        // SplitMix64 deterministic coordinate-keyed mixer so every swap sees identical refill streams
        var z = boardSig +
            sampleIdx.toLong() * 0x9E3779B97F4A7C15UL.toLong() +
            wave.toLong() * 0xBF58476D1CE4E5B9UL.toLong() +
            col.toLong() * 0x94D049BB133111EBUL.toLong() +
            slot.toLong() * 0x517CC1B727220A95UL.toLong()
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        z = z xor (z ushr 31)
        val u = ((z ushr 11) and 0x1FFFFFFFFFFFFFL).toDouble() / (1L shl 53).toDouble()
        if (cumWeights == null || totalWeight <= 0.0 || cumWeights.size != palette.size) {
            val idx = (u * palette.size).toInt().coerceIn(0, palette.size - 1)
            return palette[idx]
        }
        val pick = u * totalWeight
        for (i in cumWeights.indices) {
            if (pick <= cumWeights[i]) return palette[i]
        }
        return palette.last()
    }

    private fun percentile(sorted: DoubleArray, q: Double): Double {
        if (sorted.isEmpty()) return 0.0
        val idx = (ceil(q * sorted.size).toInt() - 1).coerceIn(0, sorted.size - 1)
        return sorted[idx]
    }

    internal fun hasAnyLegalSwap(
        board: BoardState,
        squareMatchEnabled: Boolean,
        merge2Enabled: Boolean
    ): Boolean = MatchDetector.hasAnyLegalSwap(
        board = board,
        squareMatchEnabled = squareMatchEnabled,
        merge2Enabled = merge2Enabled
    )

    internal fun enumeratePrioritizedLegalSwaps(
        board: BoardState,
        squareMatchEnabled: Boolean,
        extraMoveMinMatch: Int,
        merge2Enabled: Boolean,
        maxCheck: Int
    ): List<SwapPair> = MatchDetector.enumeratePrioritizedSwapShapes(
        board = board,
        squareMatchEnabled = squareMatchEnabled,
        extraMoveMinMatch = extraMoveMinMatch,
        merge2Enabled = merge2Enabled,
        maxCheck = maxCheck
    ).map { it.pair }
}
