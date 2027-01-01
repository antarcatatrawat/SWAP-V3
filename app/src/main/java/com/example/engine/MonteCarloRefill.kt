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
        return observeTransitionInternal(prev, recommendedSwap = null, board = board, minConfidence = minConfidence)
    }

    /**
     * Transition-aware refill observer: isolates refill inference to columns truly disrupted
     * by [recommendedSwap] (if provided) and excludes low-confidence/uncertain tiles.
     */
    @Synchronized
    fun observeBoardTransition(
        preBoard: BoardState,
        recommendedSwap: SwapPair?,
        postBoard: BoardState,
        sessionKey: String,
        minConfidence: Float = 0.78f
    ): RefillDistribution {
        if (lastSessionKey != sessionKey) {
            lastSessionKey = sessionKey
            distribution = RefillDistribution()
        }
        previousBoard = postBoard
        if (preBoard.rows != postBoard.rows || preBoard.cols != postBoard.cols) {
            return distribution
        }
        return observeTransitionInternal(preBoard, recommendedSwap, postBoard, minConfidence)
    }

    private fun observeTransitionInternal(
        prev: BoardState,
        recommendedSwap: SwapPair?,
        board: BoardState,
        minConfidence: Float
    ): RefillDistribution {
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

        // If a swap is known, check the swapped columns cleanly first (also allowing multi-col chains)
        val expectedMinCols = if (recommendedSwap != null) {
            setOf(recommendedSwap.a.col, recommendedSwap.b.col)
        } else emptySet()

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
            var ambiguousInCol = 0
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
                    } else {
                        ambiguousInCol++
                    }
                }
            }
            if (recommendedSwap != null && c !in expectedMinCols && ambiguousInCol >= 2) {
                // Skip off-swap columns with multiple ambiguous reads to avoid polluting refill empirical priors
                continue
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

    companion object {
        fun buildSessionKey(strategy: StrategyProfile, profileKind: String): String {
            val mods = strategy.effectiveModifiers.sortedBy { it.ordinal }.joinToString(",") { it.name }
            return "${strategy.effectiveModeId}:${strategy.paletteSize}:$mods:$profileKind"
        }
    }
}

enum class OpponentSkillModel(
    val top1Weight: Double,
    val top2Weight: Double,
    val top3Weight: Double
) {
    CASUAL(0.55, 0.30, 0.15),
    STANDARD(0.76, 0.18, 0.06),
    COMPETITIVE(0.88, 0.10, 0.02);

    fun combineReplies(sortedDescDangers: List<Double>): Double {
        if (sortedDescDangers.isEmpty()) return 0.0
        if (sortedDescDangers.size == 1) return sortedDescDangers[0]
        val d1 = sortedDescDangers[0]
        val d2 = sortedDescDangers.getOrElse(1) { d1 }
        val d3 = sortedDescDangers.getOrElse(2) { d2 }
        return d1 * top1Weight + d2 * top2Weight + d3 * top3Weight
    }
}

/**
 * Compact per-evaluation Zobrist-keyed transposition table avoiding redundant 2-ply Beam
 * and Opponent Expectimax rollouts on equivalent post-swap boards.
 */
class ZobristTranspositionTable(private val maxEntries: Int = 512) {
    private val map = LinkedHashMap<Long, Double>(maxEntries, 0.75f, true)

    fun makeKey(boardSignature: Long, modHash: Int, turnFlag: Int): Long {
        var z = boardSignature xor (modHash.toLong() * -0x61c8864680b583ebL) xor (turnFlag.toLong() * -0x40a7b892e31b1a47L)
        z = (z xor (z ushr 30)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 27)
    }

    fun get(key: Long): Double? = map[key]

    fun put(key: Long, value: Double) {
        if (map.size >= maxEntries && !map.containsKey(key)) {
            val it = map.entries.iterator()
            if (it.hasNext()) {
                it.next()
                it.remove()
            }
        }
        map[key] = value
    }

    val size: Int get() = map.size
}

/**
 * Chain-aware Monte Carlo distribution metrics computed with stratified + antithetic
 * Common Random Numbers (CRN) and confidence intervals.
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
    val isLearnedRefill: Boolean,
    val pointsStdDev: Double = 0.0,
    val pointsStdErr: Double = 0.0,
    val lcb90: Double = pointsMean,
    val ucb90: Double = pointsMean
)

object MonteCarloRefill {

    /**
     * Evaluates a single candidate swap across [sampleCount] stratified + antithetic
     * Common Random Numbers (CRN) sequences keyed by `(boardSignature, sampleIndex)`.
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
        maxExpectimaxSamples: Int = if (enableExpectimaxPvP) sampleCount else 0,
        transpositionTable: ZobristTranspositionTable? = null,
        opponentSkillModel: OpponentSkillModel = OpponentSkillModel.STANDARD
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
        val modHash = params.physicalModifierHash()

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
        val useAntithetic = sampleCount >= 2

        for (i in 0 until sampleCount) {
            if (System.nanoTime() >= deadlineNanos) break
            // Antithetic CRN pairing: (0,1), (2,3), ... share base CRN index with mirrored u <-> 1-u
            val baseSampleIdx = if (useAntithetic) i ushr 1 else i
            val antithetic = useAntithetic && (i and 1) == 1
            val seed = (boardSignature xor (baseSampleIdx.toLong() * -0x61c8864680b583ebL) xor (if (antithetic) 0x5555555555555555L else 0L))
            val rng = Random(seed)
            val crnProvider: (Int, Int, Int, List<PieceColor>, Map<PieceColor, Double>?) -> PieceColor =
                { wave, col, slot, p, _ ->
                    sampleCrnColorFast(
                        boardSig = boardSignature,
                        sampleIdx = baseSampleIdx,
                        wave = wave,
                        col = col,
                        slot = slot,
                        palette = p,
                        cumWeights = cumWeights,
                        totalWeight = totalWeight,
                        antithetic = antithetic,
                        stratumCount = maxOf(1, sampleCount / 2)
                    )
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
                val finalSig = sim.finalBoard.signature()
                val turnFlag = if (canUseBeamThisSample) 1 else 2
                val ttKey = transpositionTable?.makeKey(finalSig, modHash, turnFlag)
                val cachedFollow = if (ttKey != null) transpositionTable.get(ttKey) else null
                if (cachedFollow != null) {
                    if (cachedFollow < 0.0) {
                        deadBoards++
                    } else if (canUseBeamThisSample) {
                        sampleBeam = cachedFollow
                        ranBeam = true
                    } else if (canUseExpectimaxThisSample) {
                        sampleOppReply = cachedFollow
                        ranExpectimax = true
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
                        if (ttKey != null) transpositionTable.put(ttKey, -1.0)
                    } else {
                        var bestFollowVal = 0.0
                        val oppDangers = if (canUseExpectimaxThisSample) ArrayList<Double>(3) else null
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
                            if (oppDangers != null) {
                                val danger = RecommendationEngineV2.computeOpponentDangerScore(fSim, strategy)
                                oppDangers += danger
                            }
                        }
                        if (sampleInterrupted) break
                        if (canUseBeamThisSample) {
                            sampleBeam = bestFollowVal * 0.45
                            ranBeam = true
                            if (ttKey != null) transpositionTable.put(ttKey, sampleBeam)
                        }
                        if (canUseExpectimaxThisSample && oppDangers != null) {
                            val topSorted = oppDangers.sortedDescending()
                            sampleOppReply = opponentSkillModel.combineReplies(topSorted)
                            ranExpectimax = true
                            if (ttKey != null) transpositionTable.put(ttKey, sampleOppReply)
                        }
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
        val meanPts = completedPoints.average()
        val variance = if (completedSamples > 1) {
            var sumSq = 0.0
            for (v in completedPoints) {
                val d = v - meanPts
                sumSq += d * d
            }
            sumSq / (completedSamples - 1)
        } else 0.0
        val stdDev = kotlin.math.sqrt(variance)
        val stdErr = if (completedSamples > 0) stdDev / kotlin.math.sqrt(completedSamples.toDouble()) else 0.0

        return MonteCarloMetrics(
            sampleCount = completedSamples,
            pointsP25 = p25,
            pointsMean = meanPts,
            pointsP90 = p90,
            chainDepthMean = completedDepths.average(),
            chainDepthP90 = depthP90,
            specialChainMean = specialChainsSum / completedSamples,
            extraMoveChainEv = extraMovesSum / completedSamples,
            deadBoardRisk = deadBoards.toDouble() / completedSamples,
            beam2PlyEv = if (beamSamplesDone > 0) beamSum / beamSamplesDone else 0.0,
            opponentExpectimaxPenalty = if (oppSamplesDone > 0) oppReplySum / oppSamplesDone else 0.0,
            extraCascadeProbability = extraCascadeSamples.toDouble() / completedSamples,
            isLearnedRefill = refillDistribution.isLearned,
            pointsStdDev = stdDev,
            pointsStdErr = stdErr,
            lcb90 = meanPts - 1.645 * stdErr,
            ucb90 = meanPts + 1.645 * stdErr
        )
    }

    internal fun sampleCrnColorFast(
        boardSig: Long,
        sampleIdx: Int,
        wave: Int,
        col: Int,
        slot: Int,
        palette: List<PieceColor>,
        cumWeights: DoubleArray?,
        totalWeight: Double,
        antithetic: Boolean = false,
        stratumCount: Int = 1
    ): PieceColor {
        // SplitMix64 coordinate-keyed mixer + primary-slot stratification + antithetic pairing
        var z = boardSig +
            sampleIdx.toLong() * 0x9E3779B97F4A7C15UL.toLong() +
            wave.toLong() * 0xBF58476D1CE4E5B9UL.toLong() +
            col.toLong() * 0x94D049BB133111EBUL.toLong() +
            slot.toLong() * 0x517CC1B727220A95UL.toLong()
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        z = z xor (z ushr 31)
        val rawU = ((z ushr 11) and 0x1FFFFFFFFFFFFFL).toDouble() / (1L shl 53).toDouble()
        val stratifiedU = if (wave == 1 && slot == 0 && stratumCount > 1) {
            val stratum = ((sampleIdx + col * 3) % stratumCount).toDouble()
            ((stratum + rawU) / stratumCount.toDouble()).coerceIn(0.0, 0.999999999999)
        } else {
            rawU
        }
        val u = if (antithetic) (1.0 - stratifiedU).coerceIn(0.0, 0.999999999999) else stratifiedU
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
        maxCheck: Int,
        colorCrystalsActive: Boolean = false,
        antiGravity: Boolean = false
    ): List<SwapPair> = MatchDetector.enumeratePrioritizedSwapShapes(
        board = board,
        squareMatchEnabled = squareMatchEnabled,
        extraMoveMinMatch = extraMoveMinMatch,
        merge2Enabled = merge2Enabled,
        maxCheck = maxCheck,
        colorCrystalsActive = colorCrystalsActive,
        antiGravity = antiGravity
    ).map { it.pair }
}
