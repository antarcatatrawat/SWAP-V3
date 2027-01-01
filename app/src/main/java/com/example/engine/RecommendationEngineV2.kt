package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EngineTelemetry
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.MoveSource
import com.example.model.MoveZone
import com.example.model.RiskProfile
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import com.example.model.UtilityWeights
import java.util.LinkedHashMap

/**
 * Recommendation Engine v2 — Chain-Aware, CRN Monte Carlo, Successive Halving,
 * Expectimax PvP, Risk-Adjusted Utility (P25/EV/P90), and separated Simulation
 * Cache vs Context Re-Scoring (< 5 ms on HUD-only changes).
 */
data class MoveRecommendation(
    val rank: Int,
    val swap: SwapPair,
    val priorityTier: Int,
    val utilityScore: Double,
    val riskProfile: RiskProfile,
    val badgeTag: String,
    val reasons: List<String>,
    val uncertainties: List<String>,
    val uncertainInputCells: Int,
    val netMoveCost: Int,
    val cascadeEstimated: Boolean,
    val isSpecialCombo: Boolean,
    val clearedCoords: Set<CellCoord>,
    val pointsP25: Double?,
    val pointsEv: Double?,
    val pointsP90: Double?,
    val chainDepthMean: Double?,
    val chainDepthP90: Double?,
    val specialChainMean: Double?,
    val extraMoveChainEv: Double?,
    val deadBoardRisk: Double?,
    val chargeRange: IntRange,
    val simulation: SimulationResult,
    val extraCascadeProbability: Double? = null,
    val mcSampleCount: Int? = null,
    val beam2PlyBonus: Double = 0.0,
    val pvpDenialPenalty: Double = 0.0,
    val engineTags: List<String> = emptyList(),
    val scoreBreakdown: String = "",
    val uncertainInputPenalty: Double = 0.0,
    val winProbability: Double? = null
)

sealed interface EvaluationResult {
    data class Recommendations(
        val moves: List<MoveRecommendation>,
        val timingAdvice: TimingAdvice,
        val riskProfile: RiskProfile,
        val elapsedMs: Long,
        val degradedReason: String? = null,
        val usedCache: Boolean = false,
        val telemetry: EngineTelemetry = EngineTelemetry(),
        val perkAdvice: PerkTacticalAdvice? = null,
        val loadoutSummary: String? = null,
        val boosterTarget: BoosterTargetRecommendation? = null
    ) : EvaluationResult

    data class OutOfMoves(val message: String = "0 langkah — Game Over") : EvaluationResult
    data class DeadBoard(
        val message: String = "Papan buntu — tidak ada langkah legal. Pakai Shuffle.",
        val perkAdvice: PerkTacticalAdvice? = null,
        val boosterTarget: BoosterTargetRecommendation? = null
    ) : EvaluationResult
    data class InsufficientBoard(val message: String = "Terlalu banyak sel tidak yakin — menunggu papan stabil.") : EvaluationResult
}

object RecommendationEngineV2 {

    private data class SimCacheKey(
        val boardSig: Long,
        val confidenceSig: Long,
        val physicalModHash: Int,
        val modeName: String,
        val killSwitch: KillSwitchConfig,
        val thermalLevel: ThermalLevel,
        val weightsHash: Int,
        val refillHash: Int,
        val capGapKey: Int,
        val pvpKeepsTurnBaseline: Boolean
    )
    private data class BaseCandidate(
        val pair: SwapPair,
        val sim: SimulationResult,
        val priorityTier: Int,
        val baseUtility: Double,
        val breaksSpecialCombo: Boolean,
        val breaksMatch4: Boolean,
        val fillerScore: Int,
        val isExtraMove: Boolean,
        val reasons: List<String>,
        val uncertainties: List<String>,
        val uncertainInputCells: Int,
        val mc: MonteCarloMetrics? = null,
        val beam2PlyBonus: Double = 0.0,
        val pvpDenialPenalty: Double = 0.0,
        val positionalBonus: Double = 0.0,
        val isDoubleMatch: Boolean = false,
        val uncertainInputPenalty: Double = 0.0
    )

    private data class DeadCacheKey(
        val simKey: SimCacheKey,
        val activeBoosterId: String?,
        val isBoosterReady: Boolean,
        val perkIds: Pair<String?, String?>?,
        val perk1Avail: Boolean,
        val perk2Avail: Boolean,
        val movesRemaining: Int?,
        val hysteresisPrevSig: Int
    )

    // Lean LRU simulation cache (64 entries) separated strictly from HUD context re-scoring (<5 ms)
    private const val MAX_CACHE_ENTRIES = 64
    private const val MAX_DEAD_CACHE_ENTRIES = 16
    private val simCache = object : LinkedHashMap<SimCacheKey, List<BaseCandidate>>(MAX_CACHE_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<SimCacheKey, List<BaseCandidate>>?): Boolean =
            size > MAX_CACHE_ENTRIES
    }
    private val deadBoardCache = object : LinkedHashMap<DeadCacheKey, EvaluationResult.DeadBoard>(MAX_DEAD_CACHE_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<DeadCacheKey, EvaluationResult.DeadBoard>?): Boolean =
            size > MAX_DEAD_CACHE_ENTRIES
    }

    fun clearCache() {
        synchronized(simCache) { simCache.clear() }
        synchronized(deadBoardCache) { deadBoardCache.clear() }
    }

    internal fun specialValueMultiplier(type: SpecialType): Double = when (type) {
        SpecialType.LIGHTNING -> 2.2
        SpecialType.CROSSHAIR, SpecialType.ZAPPER -> 1.7
        SpecialType.BOMB -> 1.5
        SpecialType.CRYSTAL, SpecialType.MUSHROOM, SpecialType.FIREWORK -> 1.15
        SpecialType.ARROW_H, SpecialType.ARROW_V -> 1.0
        else -> 1.0
    }

    internal fun keepsTurnBaseline(
        strategy: StrategyProfile,
        params: EventParameters
    ): Boolean {
        if (!strategy.isPvpOpponentActive) return true
        val m = params.movesRemaining ?: return false
        val maxTurnMoves = strategy.movesPerTurn.coerceIn(1, 3)
        if (params.movesSource == MoveSource.SETUP && !strategy.hasMoveLimit) return false
        return if (strategy.isBestTurnWins) {
            params.movesSource != MoveSource.SETUP && m in 2..maxTurnMoves
        } else {
            val isVerifiedTurnCounter = (strategy.hasMoveLimit && m <= maxTurnMoves) ||
                (params.movesSource != MoveSource.SETUP && m in 1..maxTurnMoves)
            isVerifiedTurnCounter && m >= 2
        }
    }

    internal fun keepsTurnAfterMove(
        strategy: StrategyProfile,
        params: EventParameters,
        sim: SimulationResult
    ): Boolean = sim.extraMoveCount > 0 || keepsTurnBaseline(strategy, params)

    fun evaluate(
        board: BoardState,
        mode: GameMode,
        params: EventParameters,
        weights: UtilityWeights = UtilityWeights(),
        killSwitch: KillSwitchConfig = KillSwitchConfig(),
        thermalLevel: ThermalLevel = ThermalLevel.NORMAL,
        refillDistribution: RefillDistribution = RefillDistribution(),
        maxSuggestions: Int = 5,
        boosterHysteresis: BoosterTargetHysteresis? = null
    ): EvaluationResult {
        val startNanos = System.nanoTime()
        val strategy = StrategyProfileResolver.resolve(mode, params)
        val moveZone = params.moveZone(mode)

        // L = 0 -> never publish a fake swap (genuine Game Over / Out of Moves)
        if (moveZone == MoveZone.OUT_OF_MOVES) {
            return EvaluationResult.OutOfMoves()
        }

        if (board.rows <= 0 || board.cols <= 0 || board.cells.isEmpty() ||
            board.unknownRatio() > com.example.model.BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO
        ) {
            return EvaluationResult.InsufficientBoard()
        }

        val isTimerMode = strategy.isTimerContinuous || strategy.hardZeroSecondLockout ||
            params.oxygenSeconds != null || mode == GameMode.SPEED_SOLO
        val activePreset = if (killSwitch.autoFlashOnTimerMode && isTimerMode) {
            EngineSpeedPreset.FLASH
        } else {
            killSwitch.speedPreset
        }
        val effectiveBudgetMs = thermalLevel.effectiveBudgetMs(activePreset)
        val effectiveMcR1 = thermalLevel.effectiveMcR1(activePreset)
        val effectiveMcR2 = thermalLevel.effectiveMcR2(activePreset)
        val effectiveFinalists = thermalLevel.effectiveFinalists(activePreset)
        val deadlineNanos = startNanos + effectiveBudgetMs * 1_000_000L

        val boardSig = board.signature()
        val confidenceSig = confidenceSignature(board)
        val capGapKey = if (strategy.capsScoreAtCheckpoint) (params.nextCheckpointGap() ?: -1) else -2
        val cacheKey = SimCacheKey(
            boardSig = boardSig,
            confidenceSig = confidenceSig,
            physicalModHash = params.physicalModifierHash(),
            modeName = "${mode.name}:${strategy.effectiveModeId}:${activePreset.name}",
            killSwitch = killSwitch,
            thermalLevel = thermalLevel,
            weightsHash = weights.hashCode(),
            refillHash = if (refillDistribution.isLearned) refillDistribution.counts.hashCode() else 0,
            capGapKey = capGapKey,
            pvpKeepsTurnBaseline = keepsTurnBaseline(strategy, params)
        )
        val cachedBase = synchronized(simCache) { simCache[cacheKey] }
        val usedCache = cachedBase != null

        val loadout = LoadoutStrategyContext.from(mode, params, strategy)
        val transpositionTable = if (!usedCache) ZobristTranspositionTable(512) else null
        val opponentSkillModel = when {
            strategy.effectiveModeId == "booster_clash" || params.stakesMultiplier >= 3 -> OpponentSkillModel.COMPETITIVE
            strategy.effectiveModeId == "party" -> OpponentSkillModel.CASUAL
            else -> OpponentSkillModel.STANDARD
        }
        var degradedReason: String? = null
        var depthReached = 1
        var earlyExit = false
        var candidates = if (cachedBase != null) {
            if (cachedBase.any { it.beam2PlyBonus > 0.0 || (it.mc?.beam2PlyEv ?: 0.0) > 0.0 }) {
                depthReached = 2
            }
            cachedBase
        } else {
            val (built, timedOutDuringBase) = buildBaseCandidates(board, mode, params, weights, strategy, deadlineNanos)
            if (timedOutDuringBase) {
                degradedReason = "Batas waktu ${effectiveBudgetMs} ms tercapai saat bangun kandidat"
            }
            if (built.isEmpty()) {
                if (!timedOutDuringBase) {
                    synchronized(simCache) { simCache[cacheKey] = emptyList() }
                }
                val deadKey = DeadCacheKey(
                    simKey = cacheKey,
                    activeBoosterId = params.activeBoosterId,
                    isBoosterReady = params.isBoosterReady,
                    perkIds = params.selectedPerkIds,
                    perk1Avail = params.perk1Available,
                    perk2Avail = params.perk2Available,
                    movesRemaining = params.movesRemaining,
                    hysteresisPrevSig = boosterHysteresis?.previous?.hashCode() ?: 0
                )
                synchronized(deadBoardCache) { deadBoardCache[deadKey] }?.let { return it }
                val deadPerk = PerkTacticalAdvisor.analyze(board, mode, params, strategy, loadout, emptyList(), isDeadBoard = true)
                val deadBoosterTarget = if (params.isBoosterReady) {
                    BoosterTargetSolver.solve(
                        board = board,
                        params = params,
                        strategy = strategy,
                        loadout = loadout,
                        bestSwapPoints = null,
                        isDeadBoard = true,
                        hysteresis = boosterHysteresis
                    )?.copy(isPreviewOnly = false)
                } else null
                val deadMsg = when {
                    deadBoosterTarget != null && deadBoosterTarget.isReadyToActivate -> deadBoosterTarget.detailReason
                    else -> deadPerk?.detail ?: "Papan buntu — tidak ada langkah legal. Pakai Shuffle."
                }
                val deadResult = EvaluationResult.DeadBoard(
                    message = deadMsg,
                    perkAdvice = deadPerk,
                    boosterTarget = deadBoosterTarget
                )
                if (!timedOutDuringBase) {
                    synchronized(deadBoardCache) { deadBoardCache[deadKey] = deadResult }
                }
                return deadResult
            }
            built
        }

        if (candidates.isEmpty()) {
            val deadKey = DeadCacheKey(
                simKey = cacheKey,
                activeBoosterId = params.activeBoosterId,
                isBoosterReady = params.isBoosterReady,
                perkIds = params.selectedPerkIds,
                perk1Avail = params.perk1Available,
                perk2Avail = params.perk2Available,
                movesRemaining = params.movesRemaining,
                hysteresisPrevSig = boosterHysteresis?.previous?.hashCode() ?: 0
            )
            synchronized(deadBoardCache) { deadBoardCache[deadKey] }?.let { return it }
            val deadPerk = PerkTacticalAdvisor.analyze(board, mode, params, strategy, loadout, emptyList(), isDeadBoard = true)
            val deadBoosterTarget = if (params.isBoosterReady) {
                BoosterTargetSolver.solve(
                    board = board,
                    params = params,
                    strategy = strategy,
                    loadout = loadout,
                    bestSwapPoints = null,
                    isDeadBoard = true,
                    hysteresis = boosterHysteresis
                )?.copy(isPreviewOnly = false)
            } else null
            val deadMsg = when {
                deadBoosterTarget != null && deadBoosterTarget.isReadyToActivate -> deadBoosterTarget.detailReason
                else -> deadPerk?.detail ?: "Papan buntu — tidak ada langkah legal. Pakai Shuffle."
            }
            val deadResult = EvaluationResult.DeadBoard(
                message = deadMsg,
                perkAdvice = deadPerk,
                boosterTarget = deadBoosterTarget
            )
            if (degradedReason == null) {
                synchronized(deadBoardCache) { deadBoardCache[deadKey] = deadResult }
            }
            return deadResult
        }

        val sortedBase = candidates.sortedWith(baseComparator(mode, params, moveZone, strategy))
        val top1Base = sortedBase.first()
        val top2Base = sortedBase.getOrNull(1)
        val gapToTarget = params.nextCheckpointGap()
        val isInstantWinLast = moveZone == MoveZone.LAST && gapToTarget != null &&
            gapToTarget > 0 && top1Base.uncertainInputCells == 0 &&
            top1Base.sim.cappedCheckpointPoints >= gapToTarget &&
            (top2Base == null || top2Base.sim.cappedCheckpointPoints < gapToTarget)
        val hasSmallCheckpointGap = strategy.capsScoreAtCheckpoint && gapToTarget != null && gapToTarget in 1..40
        val isPvpFinalTurnMove = strategy.useOpponentExpectimax && params.movesRemaining == 1
        val hasDeadBoardRisk = !MatchDetector.hasAnyLegalSwap(
            board = top1Base.sim.finalBoard,
            squareMatchEnabled = strategy.squareMatchEnabled,
            merge2Enabled = strategy.merge2Enabled
        )
        val isDominantCombo = top1Base.sim.isSpecialComboSwap &&
            top1Base.uncertainInputCells == 0 &&
            !hasSmallCheckpointGap &&
            !isPvpFinalTurnMove &&
            !hasDeadBoardRisk &&
            (top2Base == null || !top2Base.sim.isSpecialComboSwap) &&
            (top2Base == null || top1Base.baseUtility - top2Base.baseUtility >= 35.0)
        val shouldEarlyExit = !usedCache && (sortedBase.size == 1 || isInstantWinLast || isDominantCombo)

        if (shouldEarlyExit) {
            earlyExit = true
            // Do not cache HUD-dependent isInstantWinLast Stage-1 skips on non-Score-Rally modes
            if (degradedReason == null && !isInstantWinLast) {
                synchronized(simCache) { simCache[cacheKey] = candidates }
            }
        } else if (!usedCache) {
            // Stage 2: Lean deterministic 2-Ply (and opportunistic 3-Ply) Beam with Zobrist TT
            if (killSwitch.enableBeam2Ply && System.nanoTime() < deadlineNanos) {
                val beamTargets = sortedBase.take(activePreset.beamTopK)
                val beamMap = HashMap<SwapPair, Double>(beamTargets.size)
                var beamCompleted = true
                val allow3Ply = activePreset == EngineSpeedPreset.DEEP
                for (cand in beamTargets) {
                    if (System.nanoTime() >= deadlineNanos) {
                        degradedReason = "Batas waktu ${effectiveBudgetMs} ms (2-Ply)"
                        beamCompleted = false
                        break
                    }
                    if (keepsTurnAfterMove(strategy, params, cand.sim)) {
                        val (bonus, reached3Ply) = computeLeanBeamBonus(
                            cand = cand,
                            mode = mode,
                            params = params,
                            strategy = strategy,
                            deadlineNanos = deadlineNanos,
                            totalBudgetMs = effectiveBudgetMs,
                            allow3Ply = allow3Ply,
                            tt = transpositionTable
                        )
                        beamMap[cand.pair.canonical()] = bonus
                        if (reached3Ply) depthReached = maxOf(depthReached, 3)
                    }
                }
                if (beamMap.isNotEmpty()) {
                    depthReached = maxOf(depthReached, 2)
                    candidates = candidates.map { c ->
                        val b = beamMap[c.pair.canonical()]
                        if (b != null) c.copy(beam2PlyBonus = b) else c
                    }
                    if (!beamCompleted && degradedReason == null) {
                        degradedReason = "2-Ply terpotong (${effectiveBudgetMs} ms)"
                    }
                }
            }

            // Stage 3: Stratified + Antithetic Successive Halving Monte Carlo with UCB/LCB Racing
            val canRunMc = killSwitch.enableMonteCarlo && effectiveMcR1 > 0 && System.nanoTime() < deadlineNanos
            if (canRunMc) {
                val mcBeamR1 = if (killSwitch.enableBeam2Ply) minOf(activePreset.mcBeamR1Samples, effectiveMcR1) else 0
                val mcBeamR2 = if (killSwitch.enableBeam2Ply) minOf(activePreset.mcBeamR2Samples, effectiveMcR2) else 0
                val mcBeamFollowLimit = if (activePreset == EngineSpeedPreset.DEEP) 8 else 5
                val mcExpectimaxActive = killSwitch.enableOpponentExpectimax && strategy.useOpponentExpectimax
                val mcExpectimaxR1 = if (mcExpectimaxActive) minOf(4, effectiveMcR1) else 0
                val mcExpectimaxR2 = if (mcExpectimaxActive) minOf(8, effectiveMcR2) else 0

                val prePool = candidates
                    .sortedWith(searchComparator(strategy, weights))
                    .take(8)
                val round1 = ArrayList<BaseCandidate>(prePool.size)
                for (cand in prePool) {
                    if (System.nanoTime() >= deadlineNanos) {
                        degradedReason = "Batas waktu ${effectiveBudgetMs} ms (MC R1)"
                        break
                    }
                    val m = MonteCarloRefill.evaluateCandidate(
                        board = board,
                        boardSignature = boardSig,
                        pair = cand.pair,
                        mode = mode,
                        params = params,
                        sampleCount = effectiveMcR1,
                        refillDistribution = refillDistribution,
                        enableBeam2Ply = mcBeamR1 > 0,
                        enableExpectimaxPvP = mcExpectimaxR1 > 0,
                        strategyProfile = strategy,
                        deadlineNanos = deadlineNanos,
                        maxBeamSamples = mcBeamR1,
                        maxBeamFollowCheck = mcBeamFollowLimit,
                        maxExpectimaxSamples = mcExpectimaxR1,
                        transpositionTable = transpositionTable,
                        opponentSkillModel = opponentSkillModel
                    )
                    if (m.sampleCount != effectiveMcR1) {
                        degradedReason = "Batas waktu ${effectiveBudgetMs} ms (MC R1)"
                        break
                    }
                    if (m.beam2PlyEv > 0.0) depthReached = maxOf(depthReached, 2)
                    round1 += cand.copy(mc = m)
                }

                if (round1.size == prePool.size && effectiveMcR2 > 0 && effectiveFinalists > 0) {
                    val sortedR1 = round1.sortedWith(searchComparator(strategy, weights))
                    val finalists = sortedR1.take(effectiveFinalists.coerceAtLeast(2))
                    val round2 = ArrayList<BaseCandidate>(finalists.size)
                    var completedAll = true
                    // Track LCB of confirmed #1 finalist for UCB/LCB racing early termination on inferior options
                    var top1LcbScore = Double.NEGATIVE_INFINITY
                    for ((idx, cand) in finalists.withIndex()) {
                        if (System.nanoTime() >= deadlineNanos) {
                            degradedReason = "Batas waktu ${effectiveBudgetMs} ms (MC R2)"
                            completedAll = false
                            break
                        }
                        if (idx >= 2 && top1LcbScore.isFinite()) {
                            val r1Mc = cand.mc
                            if (r1Mc != null) {
                                val r1UcbUnified = computeCoreUtility(cand, strategy, weights, mcOverride = r1Mc.copy(pointsMean = r1Mc.ucb90))
                                if (r1UcbUnified + 6.0 < top1LcbScore) {
                                    // UCB of remaining candidate sits cleanly below confirmed R2 LCB of #1: preserve R1 precision & race out
                                    round2 += cand
                                    continue
                                }
                            }
                        }
                        val m2 = MonteCarloRefill.evaluateCandidate(
                            board = board,
                            boardSignature = boardSig,
                            pair = cand.pair,
                            mode = mode,
                            params = params,
                            sampleCount = effectiveMcR2,
                            refillDistribution = refillDistribution,
                            enableBeam2Ply = mcBeamR2 > 0,
                            enableExpectimaxPvP = mcExpectimaxR2 > 0,
                            strategyProfile = strategy,
                            deadlineNanos = deadlineNanos,
                            maxBeamSamples = mcBeamR2,
                            maxBeamFollowCheck = mcBeamFollowLimit,
                            maxExpectimaxSamples = mcExpectimaxR2,
                            transpositionTable = transpositionTable,
                            opponentSkillModel = opponentSkillModel
                        )
                        if (m2.sampleCount != effectiveMcR2) {
                            degradedReason = "Batas waktu ${effectiveBudgetMs} ms (MC R2)"
                            completedAll = false
                            break
                        }
                        if (m2.beam2PlyEv > 0.0) depthReached = maxOf(depthReached, 2)
                        val updated = cand.copy(mc = m2)
                        round2 += updated
                        val candLcbUnified = computeCoreUtility(updated, strategy, weights, mcOverride = m2.copy(pointsMean = m2.lcb90))
                        if (candLcbUnified > top1LcbScore) top1LcbScore = candLcbUnified
                    }
                    // Preserve Round 1 MC stats for non-finalists while overlaying higher-sample Round 2 finalists
                    val mergedMap = LinkedHashMap<SwapPair, BaseCandidate>(round1.size)
                    for (c1 in round1) mergedMap[c1.pair.canonical()] = c1
                    if (completedAll) {
                        for (c2 in round2) mergedMap[c2.pair.canonical()] = c2
                    }
                    candidates = candidates.map { mergedMap[it.pair.canonical()] ?: it }
                } else if (round1.isNotEmpty()) {
                    val mergedMap = round1.associateBy { it.pair.canonical() }
                    candidates = candidates.map { mergedMap[it.pair.canonical()] ?: it }
                    if (round1.size < prePool.size) {
                        degradedReason = degradedReason ?: "Degradasi ke jalur deterministik (${activePreset.label})"
                    }
                }
            } else if (killSwitch.enableMonteCarlo && activePreset != EngineSpeedPreset.FLASH && effectiveMcR1 == 0) {
                degradedReason = "Adaptasi termal aktif — jalur deterministik"
            }

            // Stage 4: Fast deterministic PvP Denial check (Top-K only, runs even on Flash preset)
            if (killSwitch.enableOpponentExpectimax && strategy.useOpponentExpectimax && System.nanoTime() < deadlineNanos) {
                val pvpTargets = candidates
                    .sortedWith(searchComparator(strategy, weights))
                    .take(activePreset.pvpTopK)
                val denialMap = HashMap<SwapPair, Double>(pvpTargets.size)
                for (cand in pvpTargets) {
                    if (System.nanoTime() >= deadlineNanos) {
                        degradedReason = degradedReason ?: "Batas waktu ${effectiveBudgetMs} ms (PvP)"
                        break
                    }
                    if (!keepsTurnAfterMove(strategy, params, cand.sim) &&
                        (cand.mc?.opponentExpectimaxPenalty ?: 0.0) <= 0.0
                    ) {
                        denialMap[cand.pair.canonical()] = computeFastPvpDenialPenalty(
                            cand = cand,
                            mode = mode,
                            params = params,
                            strategy = strategy,
                            deadlineNanos = deadlineNanos,
                            tt = transpositionTable,
                            opponentSkillModel = opponentSkillModel
                        )
                    }
                }
                if (denialMap.isNotEmpty()) {
                    candidates = candidates.map { c ->
                        val p = denialMap[c.pair.canonical()]
                        if (p != null) c.copy(pvpDenialPenalty = p) else c
                    }
                }
            }

            if (degradedReason == null) {
                synchronized(simCache) { simCache[cacheKey] = candidates }
            }
        }

        // Fast context re-scoring (< 5 ms when using cache!)
        val riskProfile = determineRiskProfile(mode, params, moveZone, strategy)
        val mcBaseline = candidates.mapNotNull { c ->
            val m = c.mc ?: return@mapNotNull null
            if (m.sampleCount <= 0) return@mapNotNull null
            val ref = if (strategy.capsScoreAtCheckpoint) c.sim.cappedCheckpointPoints.toDouble() else c.sim.directPoints.toDouble()
            (m.pointsMean - ref).coerceIn(-40.0, 120.0) * 0.9 - m.deadBoardRisk * weights.deadBoardPenalty
        }
        val mcUnmeasuredAdjustment = if (mcBaseline.isNotEmpty()) {
            mcBaseline.average().coerceAtMost(0.0)
        } else {
            null
        }
        val boosterProfile = if (params.isBoosterReady) {
            BoosterStrategyRegistry.profileFor(loadout.booster?.id)
        } else null
        val readinessBefore = if (boosterProfile != null) {
            BoosterTargetSolver.computeReadinessScore(board, params, strategy, boosterProfile)
        } else 0.0

        val scored = candidates.map { cand ->
            scoreWithContext(
                cand = cand,
                mode = mode,
                params = params,
                weights = weights,
                zone = moveZone,
                riskProfile = riskProfile,
                strategy = strategy,
                loadout = loadout,
                mcUnmeasuredAdjustment = mcUnmeasuredAdjustment,
                boosterProfile = boosterProfile,
                readinessBefore = readinessBefore
            )
        }

        val sorted = scored.sortedWith(finalComparator(mode, params, moveZone, strategy))
        val topList = sorted.take(maxSuggestions.coerceIn(1, 5)).mapIndexed { idx, item ->
            item.copy(rank = idx + 1)
        }

        val top1 = topList.firstOrNull()
        val top2 = topList.getOrNull(1)
        val marginDelta = if (top1 != null && top2 != null) {
            (top1.utilityScore - top2.utilityScore).coerceAtLeast(0.0)
        } else {
            0.0
        }
        val marginLabel = when {
            top2 == null -> "Tunggal"
            marginDelta >= 12.0 -> "Dominan"
            else -> "Tipis"
        }

        val specialCount = board.cells.count { it is CellContent.SpecialPiece && it.type.isCombinableSpecial }
        val perkAdvice = PerkTacticalAdvisor.analyze(board, mode, params, strategy, loadout, topList, isDeadBoard = false)
        val rawBoosterTarget = if (params.isBoosterReady) {
            BoosterTargetSolver.solve(
                board = board,
                params = params,
                strategy = strategy,
                loadout = loadout,
                bestSwapPoints = top1?.simulation?.directPoints,
                isDeadBoard = false,
                hysteresis = boosterHysteresis
            )
        } else null
        val advice = if (killSwitch.enableTimingAdvisor) {
            TimingAdvisor.advise(
                mode = mode,
                params = params,
                topSim = top1?.simulation,
                specialCountOnBoard = specialCount,
                moveZone = moveZone,
                strategyProfile = strategy,
                loadoutContext = loadout,
                perkAdvice = perkAdvice,
                boosterTarget = rawBoosterTarget,
                topMcEv = top1?.pointsEv,
                topWinProb = top1?.winProbability
            )
        } else {
            TimingAdvice("Timing: Nonaktif", "Di-nonaktifkan via pengaturan kill-switch.")
        }
        val finalBoosterTarget = rawBoosterTarget?.copy(
            isPreviewOnly = advice.actionKind != com.example.model.BoosterActionKind.ACTIVATE_NOW
        )

        val elapsedMs = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(0L)
        val maxMcSamples = topList.maxOfOrNull { it.mcSampleCount ?: 0 } ?: 0
        val telemetry = EngineTelemetry(
            elapsedMs = elapsedMs,
            budgetMs = effectiveBudgetMs,
            presetLabel = if (activePreset == EngineSpeedPreset.FLASH) "Kilat" else activePreset.label.substringBefore(" "),
            depthReached = depthReached,
            mcSamples = maxMcSamples,
            cacheHit = usedCache,
            earlyExit = earlyExit,
            marginDelta = marginDelta.toInt(),
            marginLabel = marginLabel,
            degradedReason = degradedReason
        )
        return EvaluationResult.Recommendations(
            moves = topList,
            timingAdvice = advice,
            riskProfile = riskProfile,
            elapsedMs = elapsedMs,
            degradedReason = degradedReason,
            usedCache = usedCache,
            telemetry = telemetry,
            perkAdvice = perkAdvice,
            loadoutSummary = loadout.summaryTag(strategy),
            boosterTarget = finalBoosterTarget
        )
    }

    private fun computeLeanBeamBonus(
        cand: BaseCandidate,
        mode: GameMode,
        params: EventParameters,
        strategy: StrategyProfile,
        deadlineNanos: Long,
        totalBudgetMs: Long,
        allow3Ply: Boolean,
        tt: ZobristTranspositionTable?
    ): Pair<Double, Boolean> {
        val boardSig = cand.sim.finalBoard.signature()
        val modHash = params.physicalModifierHash()
        val ttKey = tt?.makeKey(boardSig, modHash, 10)
        val cached = if (ttKey != null) tt.get(ttKey) else null
        if (cached != null) return cached to false

        val followSwaps = MonteCarloRefill.enumeratePrioritizedLegalSwaps(
            board = cand.sim.finalBoard,
            squareMatchEnabled = strategy.squareMatchEnabled,
            extraMoveMinMatch = strategy.extraMoveMinMatch,
            merge2Enabled = strategy.merge2Enabled,
            maxCheck = 5
        )
        if (followSwaps.isEmpty()) {
            if (ttKey != null) tt.put(ttKey, 0.0)
            return 0.0 to false
        }
        var best = 0.0
        var bestFollowSim: SimulationResult? = null
        for (follow in followSwaps) {
            if (System.nanoTime() >= deadlineNanos) break
            val fSim = CascadeSimulator.simulateSwap(
                board = cand.sim.finalBoard,
                pair = follow,
                mode = mode,
                params = params,
                maxCascadeDepth = 2,
                refillRng = null,
                strategyProfile = strategy,
                deadlineNanos = deadlineNanos
            )
            val pts = if (strategy.capsScoreAtCheckpoint) fSim.cappedCheckpointPoints else fSim.directPoints
            val specialVal = fSim.createdSpecials.sumOf { 14.0 * specialValueMultiplier(it) }
            val score = pts + fSim.extraMoveCount * 18.0 + specialVal +
                if (fSim.isSpecialComboSwap) 32.0 else 0.0
            if (score > best) {
                best = score
                bestFollowSim = fSim
            }
        }
        var total = best * 0.35
        var reached3Ply = false
        val remainingMs = (deadlineNanos - System.nanoTime()) / 1_000_000L
        if (allow3Ply && bestFollowSim != null &&
            bestFollowSim.extraMoveCount > 0 &&
            remainingMs > (totalBudgetMs * 0.38).toLong()
        ) {
            val ply3Swaps = MonteCarloRefill.enumeratePrioritizedLegalSwaps(
                board = bestFollowSim.finalBoard,
                squareMatchEnabled = strategy.squareMatchEnabled,
                extraMoveMinMatch = strategy.extraMoveMinMatch,
                merge2Enabled = strategy.merge2Enabled,
                maxCheck = 3
            )
            var best3 = 0.0
            for (p3 in ply3Swaps) {
                if (System.nanoTime() >= deadlineNanos) break
                val s3 = CascadeSimulator.simulateSwap(
                    board = bestFollowSim.finalBoard,
                    pair = p3,
                    mode = mode,
                    params = params,
                    maxCascadeDepth = 1,
                    refillRng = null,
                    strategyProfile = strategy,
                    deadlineNanos = deadlineNanos
                )
                val pts3 = if (strategy.capsScoreAtCheckpoint) s3.cappedCheckpointPoints else s3.directPoints
                val v3 = pts3 + s3.extraMoveCount * 16.0 + if (s3.isSpecialComboSwap) 28.0 else 0.0
                if (v3 > best3) best3 = v3
            }
            if (best3 > 0.0) {
                total += best3 * 0.14
                reached3Ply = true
            }
        }
        if (ttKey != null && !reached3Ply) tt.put(ttKey, total)
        return total to reached3Ply
    }

    private fun computeFastPvpDenialPenalty(
        cand: BaseCandidate,
        mode: GameMode,
        params: EventParameters,
        strategy: StrategyProfile,
        deadlineNanos: Long,
        tt: ZobristTranspositionTable? = null,
        opponentSkillModel: OpponentSkillModel = OpponentSkillModel.STANDARD
    ): Double {
        val sig = cand.sim.finalBoard.signature()
        val ttKey = tt?.makeKey(sig, params.physicalModifierHash(), 20)
        val cached = if (ttKey != null) tt.get(ttKey) else null
        if (cached != null) return cached * PVP_DENIAL_WEIGHT

        val oppSwaps = MonteCarloRefill.enumeratePrioritizedLegalSwaps(
            board = cand.sim.finalBoard,
            squareMatchEnabled = strategy.squareMatchEnabled,
            extraMoveMinMatch = strategy.extraMoveMinMatch,
            merge2Enabled = strategy.merge2Enabled,
            maxCheck = 4
        )
        if (oppSwaps.isEmpty()) {
            if (ttKey != null) tt.put(ttKey, 0.0)
            return 0.0
        }
        val dangers = ArrayList<Double>(oppSwaps.size)
        for (opp in oppSwaps) {
            if (System.nanoTime() >= deadlineNanos) break
            val oSim = CascadeSimulator.simulateSwap(
                board = cand.sim.finalBoard,
                pair = opp,
                mode = mode,
                params = params,
                maxCascadeDepth = 2,
                refillRng = null,
                strategyProfile = strategy,
                deadlineNanos = deadlineNanos
            )
            dangers += computeOpponentDangerScore(oSim, strategy)
        }
        val combined = opponentSkillModel.combineReplies(dangers.sortedDescending())
        if (ttKey != null) tt.put(ttKey, combined)
        return combined * PVP_DENIAL_WEIGHT
    }

    internal const val PVP_DENIAL_WEIGHT = 0.30

    internal fun computeOpponentDangerScore(oSim: SimulationResult, strategy: StrategyProfile): Double {
        val specialVal = oSim.createdSpecials.sumOf { 12.0 * specialValueMultiplier(it) }
        val oppRedGain = if (strategy.redAlertActive) {
            oSim.opponentRedCharge * 5.0
        } else {
            oSim.clearedRedCount * 5.0
        }
        return oSim.directPoints + oSim.extraMoveCount * 22.0 +
            oSim.triggeredSpecials.size * 12.0 + specialVal + oppRedGain +
            if (oSim.isSpecialComboSwap) 34.0 else 0.0
    }

    private fun buildBaseCandidates(
        board: BoardState,
        mode: GameMode,
        params: EventParameters,
        weights: UtilityWeights,
        strategy: StrategyProfile,
        deadlineNanos: Long
    ): Pair<List<BaseCandidate>, Boolean> {
        val allLegal = mutableListOf<Triple<SwapPair, SimulationResult, Boolean>>()
        val comboCoords = mutableSetOf<CellCoord>()
        val match4Coords = mutableSetOf<CellCoord>()
        var timedOut = false

        // Stage 1a: Ultra-fast O(1)-per-pair full-board pre-scan sorted by tactical priority.
        // Guarantees Combos, 5-match Lightning, T/L Bombs, 2x2 Squares, Arrows, and Double-Matches
        // are always simulated first even under tight Flash/thermal time budgets.
        val colorCrystalsActive = com.example.model.ModifierId.COLOR_CRYSTALS in strategy.effectiveModifiers ||
            strategy.effectiveModeId == "color_crystals"
        val prioritizedShapes = MatchDetector.enumeratePrioritizedSwapShapes(
            board = board,
            squareMatchEnabled = strategy.squareMatchEnabled,
            extraMoveMinMatch = strategy.extraMoveMinMatch,
            merge2Enabled = strategy.merge2Enabled,
            colorCrystalsActive = colorCrystalsActive,
            antiGravity = strategy.antiGravity
        )
        val seenPairs = if (strategy.anyMove) HashSet<SwapPair>(prioritizedShapes.size * 2 + 8) else null
        for (shape in prioritizedShapes) {
            if (System.nanoTime() >= deadlineNanos && allLegal.isNotEmpty()) {
                timedOut = true
                break
            }
            val pair = shape.pair
            seenPairs?.add(pair.canonical())
            val sim = CascadeSimulator.simulateSwap(
                board = board,
                pair = pair,
                mode = mode,
                params = params,
                maxCascadeDepth = CascadeSimulator.MAX_CASCADE_DEPTH,
                refillRng = null,
                strategyProfile = strategy,
                deadlineNanos = deadlineNanos
            )
            val isLegal = shape.isSpecialCombo || sim.destroyedCount > 0 || strategy.anyMove
            if (isLegal) {
                if (shape.isSpecialCombo) {
                    comboCoords.add(pair.a)
                    comboCoords.add(pair.b)
                }
                if (sim.extraMoveCount > 0) {
                    match4Coords.add(pair.a)
                    match4Coords.add(pair.b)
                    match4Coords.addAll(sim.clearedCoords)
                }
                allLegal += Triple(pair, sim, shape.isDoubleMatch)
            }
        }

        // Stage 1b: Any-Move modifier fallback when no higher-priority match swap exists (or budget allows)
        if (strategy.anyMove && allLegal.isEmpty() && !timedOut) {
            val rowOrder = buildInterleavedRowOrder(board.rows)
            outerAny@ for (r in rowOrder) {
                for (c in 0 until board.cols) {
                    if (System.nanoTime() >= deadlineNanos && allLegal.isNotEmpty()) {
                        timedOut = true
                        break@outerAny
                    }
                    val a = CellCoord(r, c)
                    if (!board.isMovable(a)) continue
                    for (b in listOf(CellCoord(r, c + 1), CellCoord(r + 1, c))) {
                        if (!board.inBounds(b.row, b.col) || !board.isMovable(b)) continue
                        val pair = SwapPair(a, b)
                        if (seenPairs != null && !seenPairs.add(pair.canonical())) continue
                        val sim = CascadeSimulator.simulateSwap(
                            board = board,
                            pair = pair,
                            mode = mode,
                            params = params,
                            maxCascadeDepth = CascadeSimulator.MAX_CASCADE_DEPTH,
                            refillRng = null,
                            strategyProfile = strategy,
                            deadlineNanos = deadlineNanos
                        )
                        allLegal += Triple(pair, sim, false)
                        if (allLegal.size >= 8) break@outerAny
                    }
                }
            }
        }

        if (allLegal.isEmpty()) return emptyList<BaseCandidate>() to timedOut

        val baseAdjacentSpecialPairs = countAdjacentSpecialPairs(board)
        return allLegal.map { (pair, sim, isDoubleMatch) ->
            val touchesCombo = pair.a in comboCoords || pair.b in comboCoords ||
                sim.clearedCoords.any { it in comboCoords }
            val breaksCombo = comboCoords.isNotEmpty() && !sim.isSpecialComboSwap && touchesCombo
            val touchesMatch4 = pair.a in match4Coords || pair.b in match4Coords ||
                sim.clearedCoords.any { it in match4Coords }
            val breaksMatch4 = match4Coords.isNotEmpty() && sim.extraMoveCount == 0 && !sim.isSpecialComboSwap &&
                sim.createdSpecials.isEmpty() && touchesMatch4

            val posBonus = computePositionalSetupBonus(
                baseAdjacentSpecialPairs = baseAdjacentSpecialPairs,
                boardAfter = sim.finalBoard,
                sim = sim,
                params = params,
                strategy = strategy
            )

            val tier = computePriorityTier(sim, strategy, params)
            val reasons = mutableListOf<String>()
            val uncertainties = mutableListOf<String>()
            val affectedInputCoords = (listOf(pair.a, pair.b) + sim.clearedCoords).distinct()
            val uncertainInputCoords = affectedInputCoords.filter { coord ->
                isLowConfidenceInput(board.cellAt(coord))
            }
            val uncertainWeightedPenalty = if (uncertainInputCoords.isEmpty()) {
                0.0
            } else {
                val directMatchCoords = if (!sim.isSpecialComboSwap) {
                    MatchDetector.detect(
                        board = board.swapped(pair),
                        squareMatchEnabled = strategy.squareMatchEnabled,
                        preferredSpawnCells = setOf(pair.a, pair.b),
                        extraMoveMinMatch = strategy.extraMoveMinMatch,
                        merge2Enabled = strategy.merge2Enabled
                    ).flatMapTo(HashSet()) { it.cells }
                } else {
                    emptySet()
                }
                uncertainInputCoords.sumOf { coord ->
                    val deficit = confidenceDeficit(board.cellAt(coord))
                    val roleWeight = if (coord == pair.a || coord == pair.b || coord in directMatchCoords) {
                        MATCH_FORMING_UNCERTAINTY_WEIGHT
                    } else {
                        INCIDENTAL_BLAST_UNCERTAINTY_WEIGHT
                    }
                    deficit * roleWeight
                }
            }

            if (sim.isSpecialComboSwap) reasons += "Kombo 2 special"
            if (isDoubleMatch) reasons += "Match ganda (2 grup sekaligus)"
            if (sim.extraMoveCount > 0) {
                reasons += when {
                    strategy.merge2Enabled && sim.destroyedCount == 2 -> "Merge 2 (extra move)"
                    strategy.effectiveModeId == "extra_moves" -> "Match ${strategy.extraMoveMinMatch}+ (extra move)"
                    else -> "Match 4+ (extra move)"
                }
            }
            if (sim.createdSpecials.isNotEmpty()) {
                reasons += "Buat ${sim.createdSpecials.joinToString("+") { it.displayName }}"
            }
            if (sim.specialChainCount > 0) reasons += "Rantai ${sim.specialChainCount} special"
            if (sim.cascadeWaves >= 2) reasons += "${sim.cascadeWaves} gelombang cascade"
            if (sim.chargeBlueLower > 0) {
                reasons += if (sim.includesBonusColorEnergy) {
                    "+${sim.chargeBlueLower} energi (+warna mutasi)"
                } else {
                    "+${sim.chargeBlueLower} energi"
                }
            }
            if (posBonus >= 12.0) reasons += "Siapkan kombo 2 special"
            if (posBonus <= -12.0) reasons += "Waspada: buka kombo lawan"
            if (reasons.isEmpty() && sim.destroyedCount > 0) reasons += "Match biasa (${sim.destroyedCount} keping)"
            if (reasons.isEmpty() && strategy.anyMove) reasons += "Swap bebas (Any Move)"
            if (sim.cascadeEstimated) uncertainties += "Cascade bergantung refill acak (ESTIMATED)"
            if (uncertainInputCoords.isNotEmpty()) {
                uncertainties += "Pembacaan sel kurang yakin: ${uncertainInputCoords.joinToString { it.label() }} (cek bingkai oranye)"
            }

            val createdSpecialVal = sim.createdSpecials.sumOf {
                weights.specialCreatedWeight * specialValueMultiplier(it)
            }
            val baseUtil = sim.directPoints * weights.directPointWeight +
                sim.destroyedCount * weights.destroyedPieceWeight +
                (sim.cascadeWaves - 1).coerceAtLeast(0) * weights.cascadeBonusWeight +
                createdSpecialVal +
                sim.triggeredSpecials.size * weights.specialTriggeredWeight +
                sim.extraMoveCount * weights.extraMoveWeight +
                sim.chargeBlueLower * weights.boosterChargeWeight +
                sim.mushroomsTriggered * weights.mushroomWeight +
                (if (isDoubleMatch) 6.0 else 0.0) -
                (if (strategy.useOpponentExpectimax) sim.opponentRedCharge * weights.opponentOpportunityPenalty else 0.0) -
                (if (breaksCombo) weights.breakSpecialComboPenalty else 0.0) -
                (if (breaksMatch4) weights.breakMatch4Penalty else 0.0)

            BaseCandidate(
                pair = pair,
                sim = sim,
                priorityTier = tier,
                baseUtility = baseUtil,
                breaksSpecialCombo = breaksCombo,
                breaksMatch4 = breaksMatch4,
                fillerScore = sim.chargeBlueLower,
                isExtraMove = sim.extraMoveCount > 0,
                reasons = reasons,
                uncertainties = uncertainties,
                uncertainInputCells = uncertainInputCoords.size,
                positionalBonus = posBonus,
                isDoubleMatch = isDoubleMatch,
                uncertainInputPenalty = uncertainWeightedPenalty
            )
        } to timedOut
    }

    private fun countAdjacentSpecialPairs(board: BoardState): Int {
        var count = 0
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val cell = board.cellAt(r, c)
                if (cell !is CellContent.SpecialPiece || !cell.type.isCombinableSpecial || cell.blocker.isImmovable) continue
                if (c + 1 < board.cols) {
                    val right = board.cellAt(r, c + 1)
                    if (right is CellContent.SpecialPiece && right.type.isCombinableSpecial && !right.blocker.isImmovable) {
                        count++
                    }
                }
                if (r + 1 < board.rows) {
                    val down = board.cellAt(r + 1, c)
                    if (down is CellContent.SpecialPiece && down.type.isCombinableSpecial && !down.blocker.isImmovable) {
                        count++
                    }
                }
            }
        }
        return count
    }

    private fun computePositionalSetupBonus(
        baseAdjacentSpecialPairs: Int,
        boardAfter: BoardState,
        sim: SimulationResult,
        params: EventParameters,
        strategy: StrategyProfile
    ): Double {
        if (sim.isSpecialComboSwap) return 0.0
        val afterAdjacent = countAdjacentSpecialPairs(boardAfter)
        val deltaPairs = afterAdjacent - baseAdjacentSpecialPairs
        if (deltaPairs <= 0) return 0.0
        val keepsTurn = keepsTurnAfterMove(strategy, params, sim)
        return if (keepsTurn) {
            (deltaPairs * 22.0).coerceAtMost(44.0)
        } else {
            // In PvP without extra move on the last turn move, leaving newly adjacent combinable specials hands a huge combo to opponent
            -(deltaPairs * 20.0).coerceAtMost(40.0)
        }
    }

    private fun buildInterleavedRowOrder(rows: Int): IntArray {
        val out = IntArray(rows)
        var idx = 0
        var step = 0
        while (idx < rows) {
            val mid = rows / 2
            val candidateA = mid + step
            if (candidateA in 0 until rows) out[idx++] = candidateA
            if (step > 0 && idx < rows) {
                val candidateB = mid - step
                if (candidateB in 0 until rows) out[idx++] = candidateB
            }
            step++
        }
        return out
    }

    private fun computePriorityTier(
        sim: SimulationResult,
        strategy: StrategyProfile,
        params: EventParameters
    ): Int {
        val maxCap = strategy.maxActivationsPerRound
        val roundActivations = maxOf(params.boosterActivationsThisRound, params.boosterActivationsThisTurn)
        val canActivateMore = maxCap == null || roundActivations < maxCap
        val wantsCharge = (!params.isBoosterReady && canActivateMore) ||
            (com.example.model.ModifierId.RAMP_UP in strategy.effectiveModifiers && canActivateMore)
        val highValueCreated = sim.createdSpecials.any {
            it == SpecialType.LIGHTNING || it == SpecialType.BOMB || it == SpecialType.CROSSHAIR || it == SpecialType.ZAPPER
        }
        return when {
            sim.extraMoveCount > 0 -> 2
            sim.isSpecialComboSwap || highValueCreated || sim.lavaTriggeredCols.isNotEmpty() ||
                ((sim.chargeBlueLower + sim.chestChargeBonus) > 0 && wantsCharge) -> 3
            sim.createdSpecials.isNotEmpty() || sim.triggeredSpecials.isNotEmpty() ||
                sim.mushroomsTriggered > 0 || sim.chestChargeBonus > 0 -> 4
            sim.destroyedCount > 0 || sim.cascadeWaves > 1 || sim.thawedFrozenCount > 0 ||
                (strategy.verticalRushEnabled && sim.touchedVerticalOnly) -> 5
            else -> 7
        }
    }

    private fun determineRiskProfile(
        mode: GameMode,
        params: EventParameters,
        zone: MoveZone,
        strategy: StrategyProfile
    ): RiskProfile {
        if (strategy.isBestTurnWins) return RiskProfile.OPPORTUNISTIC
        if (strategy.defaultRiskProfile == RiskProfile.CONSERVATIVE) return RiskProfile.CONSERVATIVE
        if (zone == MoveZone.LAST) return RiskProfile.OPPORTUNISTIC
        if (strategy.isPvpOpponentActive && params.opponentScore != null) {
            val diff = params.currentScore - params.opponentScore
            if (diff < -120) return RiskProfile.OPPORTUNISTIC
            if (diff > 150) return RiskProfile.CONSERVATIVE
        }
        return strategy.defaultRiskProfile
    }

    private fun scoreWithContext(
        cand: BaseCandidate,
        mode: GameMode,
        params: EventParameters,
        weights: UtilityWeights,
        zone: MoveZone,
        riskProfile: RiskProfile,
        strategy: StrategyProfile,
        loadout: LoadoutStrategyContext,
        mcUnmeasuredAdjustment: Double? = null,
        boosterProfile: BoosterStrategyProfile? = null,
        readinessBefore: Double = 0.0
    ): MoveRecommendation {
        val sim = cand.sim
        val modAdj = ModifierRegistry.evaluateAdjustments(mode, params, sim, strategy)

        // Score Rally capped + carryover evaluation
        val baseScore = if (strategy.capsScoreAtCheckpoint) {
            cand.baseUtility - (sim.directPoints - sim.cappedCheckpointPoints).coerceAtLeast(0) * weights.directPointWeight
        } else {
            cand.baseUtility
        }

        // Risk-Adjusted Utility (P25 / EV / P90) — compare against capped base points on Score Rally
        val mc = cand.mc
        val mcBonus = if (mc != null && mc.sampleCount > 0) {
            val refPts = if (strategy.capsScoreAtCheckpoint) sim.cappedCheckpointPoints.toDouble() else sim.directPoints.toDouble()
            val evPts = mc.pointsMean
            val riskTerm = when (riskProfile) {
                RiskProfile.OPPORTUNISTIC -> 0.38 * (mc.pointsP90 - evPts)
                RiskProfile.CONSERVATIVE -> 0.38 * (mc.pointsP25 - evPts)
                RiskProfile.BALANCED -> 0.10 * (mc.pointsP90 - evPts) + 0.08 * (mc.pointsP25 - evPts)
            }
            val deadMult = if (riskProfile == RiskProfile.CONSERVATIVE) 1.5 else 1.0
            val deadPenalty = mc.deadBoardRisk * weights.deadBoardPenalty * deadMult
            (evPts - refPts).coerceIn(-40.0, 120.0) * 0.9 + riskTerm - deadPenalty
        } else {
            // Prevent un-evaluated candidates (#9+) from unfairly leapfrogging MC-evaluated finalists
            mcUnmeasuredAdjustment ?: 0.0
        }

        val totalMcOppPenalty = (mc?.opponentExpectimaxPenalty ?: 0.0) * PVP_DENIAL_WEIGHT
        val keepsTurn = keepsTurnAfterMove(strategy, params, sim)
        val rawPvpPenalty = if (strategy.useOpponentExpectimax && !keepsTurn) {
            maxOf(totalMcOppPenalty, cand.pvpDenialPenalty)
        } else {
            0.0
        }
        val riskMultiplier = if (!params.shieldActive && params.stakesMultiplier >= 3 && loadout.booster?.tier?.isPremiumLegends == true) {
            1.15
        } else {
            1.0
        }
        val effectivePvpPenalty = rawPvpPenalty * riskMultiplier

        val effectiveBeamBonus = if (keepsTurn) {
            maxOf(cand.beam2PlyBonus, mc?.beam2PlyEv ?: 0.0)
        } else {
            0.0
        }

        // When booster bar is already full (or round activation cap reached), redundant energy gain loses value
        val maxCap = strategy.maxActivationsPerRound
        val roundActivations = maxOf(params.boosterActivationsThisRound, params.boosterActivationsThisTurn)
        val canActivateMore = maxCap == null || roundActivations < maxCap
        val hasMoreChargeValue = canActivateMore &&
            (com.example.model.ModifierId.RAMP_UP in strategy.effectiveModifiers ||
                com.example.model.ModifierId.LIMITED_ACTIVATIONS in strategy.effectiveModifiers)
        val redundantPenaltyScale = boosterProfile?.redundantEnergyPenaltyScale ?: 1.0
        val redundantChargePenalty = if (
            sim.chargeBlueLower > 0 &&
            (!canActivateMore || (params.isBoosterReady && !hasMoreChargeValue))
        ) {
            sim.chargeBlueLower * weights.boosterChargeWeight * 0.85 * redundantPenaltyScale
        } else {
            0.0
        }

        // Adaptive Loadout Strategy delta (adapts swap ranking to Booster charge breakpoint, tier bias & equipped Perks)
        var loadoutAdj = 0.0
        val loadoutReasons = mutableListOf<String>()
        val isRampUpActive = com.example.model.ModifierId.RAMP_UP in strategy.effectiveModifiers
        if (!params.isBoosterReady) {
            val remaining = loadout.remainingChargeNeeded
            val effectiveChargeGain = sim.chargeBlueLower + sim.chestChargeBonus
            if (effectiveChargeGain >= remaining) {
                val breakBonus = if (loadout.snowballSelfCharge || remaining <= 3) 26.0 else 18.0
                loadoutAdj += breakBonus * (if (loadout.conflictWithColorCrush) 0.55 else 1.0)
                loadoutReasons += "Penuhi bar ${loadout.booster?.shortName ?: "booster"}"
            }
            if (effectiveChargeGain > 0) {
                loadoutAdj += (loadout.boosterFillerBias - 1.0) * sim.chargeBlueLower * weights.boosterChargeWeight
                if (effectiveChargeGain < remaining) {
                    val progressFraction = minOf(effectiveChargeGain, remaining).toDouble() / maxOf(1, remaining)
                    loadoutAdj += progressFraction * 8.0
                    loadoutReasons += "Isi bar ${loadout.booster?.shortName ?: "booster"}"
                }
            }
            if (loadout.hasEnergyBoost && sim.destroyedCount >= maxOf(5, remaining) && effectiveChargeGain < remaining) {
                loadoutAdj += 16.0
                loadoutReasons += "Cocok Energy Boost (+penuh)"
            }
        } else {
            if (isRampUpActive && sim.chargeBlueLower > 0) {
                val rampTarget = maxOf(1, params.boosterChargeTarget ?: loadout.booster?.chargeCostBlue ?: 7)
                val progressFraction = minOf(sim.chargeBlueLower, rampTarget).toDouble() / rampTarget
                loadoutAdj += progressFraction * 8.0
                loadoutReasons += "Ramp Up bar ${loadout.booster?.shortName ?: "booster"}"
            } else if (loadout.isRecolorOrTransformBooster && (sim.createdSpecials.isNotEmpty() || sim.extraMoveCount > 0)) {
                loadoutAdj += 8.0
                loadoutReasons += "Amankan setup sebelum ${loadout.booster?.shortName ?: "booster"}"
            }
            // Per-booster post-swap readiness delta (rewards preserving/improving booster target setup)
            if (boosterProfile != null) {
                val readinessAfter = BoosterTargetSolver.computeReadinessScore(sim.finalBoard, params, strategy, boosterProfile)
                val delta = (readinessAfter - readinessBefore).coerceIn(-40.0, 40.0)
                val scaled = delta * boosterProfile.readinessDeltaWeight
                loadoutAdj += scaled
                val bName = loadout.booster?.shortName ?: "booster"
                if (delta >= 6.0 && !loadoutReasons.any { it.contains(bName) }) {
                    loadoutReasons += "Jaga setup $bName"
                } else if (delta <= -12.0) {
                    loadoutReasons += "Kurangi setup $bName"
                }
                if (boosterProfile.weakBoardRescueBonus > 0.0 && sim.directPoints <= 6 && sim.extraMoveCount == 0 && !sim.isSpecialComboSwap) {
                    loadoutReasons += "Opsi lemah — cocok $bName"
                }
            }
        }
        if (loadout.hasDetonator && !strategy.autoExplodeSpecials && sim.createdSpecials.isNotEmpty()) {
            loadoutAdj += 8.0 * sim.createdSpecials.size
            loadoutReasons += "Setup Detonator"
        }

        // Continuous mode-aware extra-move urgency delta (smoother than rigid tier cliffs)
        val extraMoveUrgencyDelta = if (sim.extraMoveCount > 0) {
            val movesLeft = params.movesRemaining
            when {
                movesLeft == 1 || zone == MoveZone.LAST -> 16.0
                movesLeft == 2 || zone == MoveZone.CRITICAL -> 10.0
                movesLeft != null && movesLeft >= 6 -> -6.0
                else -> 0.0
            }
        } else {
            0.0
        }

        val mcChainTailBonus = if (mc != null && mc.sampleCount > 0) {
            (mc.specialChainMean * 3.5 + mc.extraMoveChainEv * 8.0 + (mc.chainDepthMean - 1.0).coerceAtLeast(0.0) * 1.8)
        } else 0.0

        val winProbEv = if (strategy.capsScoreAtCheckpoint) {
            maxOf(mc?.pointsMean ?: 0.0, sim.directPoints.toDouble())
        } else {
            mc?.pointsMean ?: sim.directPoints.toDouble()
        }
        val winProbability = computeEndgameWinProbability(
            mode = mode,
            params = params,
            strategy = strategy,
            evPoints = winProbEv,
            stdDev = mc?.pointsStdDev ?: 8.0,
            oppDanger = effectivePvpPenalty / PVP_DENIAL_WEIGHT.coerceAtLeast(0.01),
            hasExtraMove = sim.extraMoveCount > 0
        )
        val endgameWinProbBonus = if (winProbability != null && (zone == MoveZone.LAST || zone == MoveZone.CRITICAL)) {
            (winProbability - 0.5) * 22.0
        } else 0.0

        val totalUtility = baseScore + modAdj.utilityDelta + mcBonus + mcChainTailBonus + cand.positionalBonus +
            effectiveBeamBonus + loadoutAdj + extraMoveUrgencyDelta + endgameWinProbBonus - effectivePvpPenalty - redundantChargePenalty
        val netMoveCost = if (sim.extraMoveCount > 0) 0 else 1

        val gap = params.nextCheckpointGap()
        val reachesTarget = gap != null && sim.cappedCheckpointPoints >= gap && gap > 0

        val badge = when {
            zone == MoveZone.LAST && reachesTarget -> "LAST! ✓"
            zone == MoveZone.LAST && netMoveCost == 0 -> "LAST! 0 netto"
            zone == MoveZone.LAST -> "LAST!"
            zone == MoveZone.CRITICAL && netMoveCost == 0 -> "0 netto"
            sim.isSpecialComboSwap -> "Combo"
            strategy.merge2Enabled && sim.extraMoveCount > 0 && sim.destroyedCount == 2 -> "Merge 2"
            strategy.effectiveModeId == "extra_moves" && sim.extraMoveCount > 0 -> "Match ${strategy.extraMoveMinMatch}+"
            sim.extraMoveCount > 0 -> "Match 4+"
            sim.destroyedCount == 0 && strategy.anyMove -> "Any Move"
            else -> ""
        }

        val baseTier = computePriorityTier(sim, strategy, params)
        val tier = if ((zone == MoveZone.LAST || zone == MoveZone.CRITICAL) && (reachesTarget || netMoveCost == 0)) {
            1
        } else if (params.isOxygenCritical(mode) && netMoveCost == 0) {
            1
        } else if (params.isHpCritical(mode) && (reachesTarget || sim.directPoints >= 15)) {
            1
        } else if (params.isFinalRound(mode) && netMoveCost == 0) {
            1
        } else {
            baseTier
        }

        val allReasons = (cand.reasons + modAdj.reasons + loadoutReasons).toMutableList()
        if (mc != null && mc.sampleCount > 0) {
            if (mc.chainDepthP90 >= 2.5) allReasons += "Ekor chain P90: %.1f".format(mc.chainDepthP90)
            if (mc.opponentExpectimaxPenalty >= 25.0 && strategy.useOpponentExpectimax) allReasons += "Waspada balasan lawan"
        }
        if (winProbability != null && (zone == MoveZone.LAST || zone == MoveZone.CRITICAL)) {
            allReasons += "Peluang menang %.0f%%".format(winProbability * 100.0)
        }
        val allUncertainties = (cand.uncertainties + modAdj.uncertainties).distinct()

        val engineTags = buildList {
            add("Det")
            if (cand.isDoubleMatch) add("Ganda")
            if (kotlin.math.abs(cand.positionalBonus) >= 3.0) add("Posisi")
            if (effectiveBeamBonus > 1.0) add("2-Ply")
            if (mc != null && mc.sampleCount > 0) add("MC:${mc.sampleCount}")
            if (effectivePvpPenalty > 1.0) add("PvP")
            if (kotlin.math.abs(loadoutAdj) >= 6.0) add("Loadout")
            if (winProbability != null && (zone == MoveZone.LAST || zone == MoveZone.CRITICAL)) add("P(win)")
        }
        val breakdown = buildString {
            append("Dasar %.0f".format(baseScore))
            if (modAdj.utilityDelta != 0.0) append(" | Mod %+.0f".format(modAdj.utilityDelta))
            if (kotlin.math.abs(loadoutAdj) >= 3.0) append(" | Loadout %+.0f".format(loadoutAdj))
            if (kotlin.math.abs(cand.positionalBonus) >= 3.0) append(" | Posisi %+.0f".format(cand.positionalBonus))
            if (effectiveBeamBonus > 1.0) append(" | 2-Ply +%.0f".format(effectiveBeamBonus))
            if (mc != null && mc.sampleCount > 0) append(" | EV %.0f (EST)".format(mc.pointsMean))
            if (effectivePvpPenalty > 1.0) append(" | Denial -%.0f".format(effectivePvpPenalty))
        }

        return MoveRecommendation(
            rank = 0,
            swap = cand.pair,
            priorityTier = tier,
            utilityScore = totalUtility,
            riskProfile = riskProfile,
            badgeTag = badge,
            reasons = allReasons.distinct(),
            uncertainties = allUncertainties,
            uncertainInputCells = cand.uncertainInputCells,
            netMoveCost = netMoveCost,
            cascadeEstimated = sim.cascadeEstimated || (mc != null && mc.sampleCount > 0),
            isSpecialCombo = sim.isSpecialComboSwap,
            clearedCoords = sim.clearedCoords,
            pointsP25 = mc?.pointsP25,
            pointsEv = mc?.pointsMean,
            pointsP90 = mc?.pointsP90,
            chainDepthMean = mc?.chainDepthMean,
            chainDepthP90 = mc?.chainDepthP90,
            specialChainMean = mc?.specialChainMean,
            extraMoveChainEv = mc?.extraMoveChainEv,
            deadBoardRisk = mc?.deadBoardRisk,
            chargeRange = sim.chargeBlueLower..sim.chargeBlueUpper,
            simulation = sim,
            extraCascadeProbability = mc?.takeIf { it.sampleCount > 0 }?.extraCascadeProbability,
            mcSampleCount = mc?.takeIf { it.sampleCount > 0 }?.sampleCount,
            beam2PlyBonus = effectiveBeamBonus,
            pvpDenialPenalty = effectivePvpPenalty,
            engineTags = engineTags,
            scoreBreakdown = breakdown,
            uncertainInputPenalty = cand.uncertainInputPenalty,
            winProbability = winProbability
        )
    }

    private fun computeCoreUtility(
        cand: BaseCandidate,
        strategy: StrategyProfile,
        weights: UtilityWeights,
        mcOverride: MonteCarloMetrics? = cand.mc
    ): Double {
        val refPts = if (strategy.capsScoreAtCheckpoint) cand.sim.cappedCheckpointPoints.toDouble() else cand.sim.directPoints.toDouble()
        val base = if (strategy.capsScoreAtCheckpoint) {
            cand.baseUtility - (cand.sim.directPoints - cand.sim.cappedCheckpointPoints).coerceAtLeast(0) * weights.directPointWeight
        } else cand.baseUtility
        val mcAdj = mcOverride?.takeIf { it.sampleCount > 0 }?.let { m ->
            (m.pointsMean - refPts).coerceIn(-40.0, 120.0) * 0.9 -
                m.deadBoardRisk * weights.deadBoardPenalty +
                m.specialChainMean * 3.5 +
                m.extraMoveChainEv * 8.0 +
                (m.chainDepthMean - 1.0).coerceAtLeast(0.0) * 1.8
        } ?: 0.0
        return base + cand.positionalBonus + cand.beam2PlyBonus + mcAdj
    }

    internal fun computeEndgameWinProbability(
        mode: GameMode,
        params: EventParameters,
        strategy: StrategyProfile,
        evPoints: Double,
        stdDev: Double,
        oppDanger: Double,
        hasExtraMove: Boolean
    ): Double? {
        val spread = stdDev.coerceAtLeast(6.0)
        val movesLeft = params.movesRemaining
        val gap = params.nextCheckpointGap()
        if (gap != null && gap > 0 && (strategy.capsScoreAtCheckpoint || movesLeft != null)) {
            val remainingMovesAfter = ((movesLeft ?: 5) - if (hasExtraMove) 0 else 1).coerceAtLeast(0)
            val futureExpected = remainingMovesAfter * 14.0
            val z = (evPoints + futureExpected - gap.toDouble()) / (spread * 1.35 + remainingMovesAfter * 5.0)
            return (1.0 / (1.0 + kotlin.math.exp(-z.coerceIn(-6.0, 6.0)))).coerceIn(0.02, 0.98)
        }
        val oppScore = params.opponentScore
        if (strategy.isPvpOpponentActive && oppScore != null) {
            val futureMargin = (params.currentScore + evPoints - oppScore - oppDanger * 0.55)
            val scale = (spread * 1.5 + 18.0)
            val z = futureMargin / scale
            return (1.0 / (1.0 + kotlin.math.exp(-z.coerceIn(-6.0, 6.0)))).coerceIn(0.02, 0.98)
        }
        val oppHp = params.opponentHp
        val playerHp = params.playerHp
        if (strategy.isHpMode && oppHp != null && playerHp != null) {
            val dmgMargin = evPoints - oppHp
            val z = dmgMargin / (spread + 14.0)
            return (1.0 / (1.0 + kotlin.math.exp(-z.coerceIn(-6.0, 6.0)))).coerceIn(0.02, 0.98)
        }
        return null
    }

    private fun searchComparator(
        strategy: StrategyProfile,
        weights: UtilityWeights
    ): Comparator<BaseCandidate> =
        Comparator { a, b ->
            val scoreA = computeCoreUtility(a, strategy, weights)
            val scoreB = computeCoreUtility(b, strategy, weights)

            // Transitive continuous rank key: gentle tactical tier nudge + confidence-deficit weighted penalty
            val adjA = scoreA - a.priorityTier * TIER_SCORE_WEIGHT - a.uncertainInputPenalty
            val adjB = scoreB - b.priorityTier * TIER_SCORE_WEIGHT - b.uncertainInputPenalty
            val u = adjB.compareTo(adjA)
            if (u != 0) return@Comparator u
            val rawCmp = scoreB.compareTo(scoreA)
            if (rawCmp != 0) return@Comparator rawCmp
            compareRowTieBreak(a.pair, b.pair, a.isExtraMove, b.isExtraMove, strategy.antiGravity)
        }

    private fun baseComparator(
        mode: GameMode,
        params: EventParameters,
        zone: MoveZone,
        strategy: StrategyProfile
    ): Comparator<BaseCandidate> =
        Comparator { a, b ->
            val capPenaltyA = if (strategy.capsScoreAtCheckpoint) {
                (a.sim.directPoints - a.sim.cappedCheckpointPoints).coerceAtLeast(0) * 1.6
            } else 0.0
            val capPenaltyB = if (strategy.capsScoreAtCheckpoint) {
                (b.sim.directPoints - b.sim.cappedCheckpointPoints).coerceAtLeast(0) * 1.6
            } else 0.0
            val uA = a.baseUtility - capPenaltyA + a.positionalBonus
            val uB = b.baseUtility - capPenaltyB + b.positionalBonus
            val adjA = uA - a.priorityTier * TIER_SCORE_WEIGHT - a.uncertainInputPenalty
            val adjB = uB - b.priorityTier * TIER_SCORE_WEIGHT - b.uncertainInputPenalty
            val u = adjB.compareTo(adjA)
            if (u != 0) return@Comparator u
            val rawCmp = uB.compareTo(uA)
            if (rawCmp != 0) return@Comparator rawCmp
            compareRowTieBreak(a.pair, b.pair, a.isExtraMove, b.isExtraMove, strategy.antiGravity)
        }

    private fun finalComparator(
        mode: GameMode,
        params: EventParameters,
        zone: MoveZone,
        strategy: StrategyProfile
    ): Comparator<MoveRecommendation> =
        Comparator { a, b ->
            // 1. Safety class (LAST! / CRITICAL / Oxygen / HP / Final Round)
            val gap = params.nextCheckpointGap()
            val safetyA = safetyClass(a, mode, params, zone, gap)
            val safetyB = safetyClass(b, mode, params, zone, gap)
            if (safetyA != safetyB) return@Comparator safetyA - safetyB

            // 2. Transitive risk-adjusted ranking combining continuous EV utility, gentle tier nudge, and weighted input certainty
            val adjA = a.utilityScore - a.priorityTier * TIER_SCORE_WEIGHT - a.uncertainInputPenalty
            val adjB = b.utilityScore - b.priorityTier * TIER_SCORE_WEIGHT - b.uncertainInputPenalty
            val adjCmp = adjB.compareTo(adjA)
            if (adjCmp != 0) return@Comparator adjCmp

            // 3. Raw utility tie-break
            val u = b.utilityScore.compareTo(a.utilityScore)
            if (u != 0) return@Comparator u

            // 4. Cleaner board reading tie-break
            if (a.uncertainInputCells != b.uncertainInputCells) {
                return@Comparator a.uncertainInputCells - b.uncertainInputCells
            }

            // 5. Explicit Blue Star / filler tie-break
            val fillerDiff = b.chargeRange.first - a.chargeRange.first
            if (fillerDiff != 0) return@Comparator fillerDiff

            // 6. Row tie-break (Match 4+/5+ top first; Match 3 bottom first; reversed on Anti-Gravity)
            val rowCmp = compareRowTieBreak(a.swap, b.swap, a.netMoveCost == 0, b.netMoveCost == 0, strategy.antiGravity)
            if (rowCmp != 0) return@Comparator rowCmp

            // 7. Deterministic symmetric coordinate tie-break across all coordinates
            val minRA = minOf(a.swap.a.row, a.swap.b.row)
            val minRB = minOf(b.swap.a.row, b.swap.b.row)
            if (minRA != minRB) return@Comparator minRA - minRB

            val minCA = minOf(a.swap.a.col, a.swap.b.col)
            val minCB = minOf(b.swap.a.col, b.swap.b.col)
            if (minCA != minCB) return@Comparator minCA - minCB

            val maxRA = maxOf(a.swap.a.row, a.swap.b.row)
            val maxRB = maxOf(b.swap.a.row, b.swap.b.row)
            if (maxRA != maxRB) return@Comparator maxRA - maxRB

            maxOf(a.swap.a.col, a.swap.b.col) - maxOf(b.swap.a.col, b.swap.b.col)
        }

    private fun safetyClass(
        rec: MoveRecommendation,
        mode: GameMode,
        params: EventParameters,
        zone: MoveZone,
        gap: Int?
    ): Int {
        val hitsTarget = gap != null && rec.simulation.cappedCheckpointPoints >= gap && gap > 0
        if (zone == MoveZone.LAST) {
            return when {
                hitsTarget -> 0
                rec.netMoveCost == 0 -> 1
                else -> 2
            }
        }
        if (params.isOxygenCritical(mode) && rec.netMoveCost == 0) return 0
        if (params.isHpCritical(mode) && (hitsTarget || rec.simulation.directPoints >= 15)) return 0
        if (params.isFinalRound(mode) && rec.netMoveCost == 0) return 0
        if (zone == MoveZone.CRITICAL && (hitsTarget || rec.netMoveCost == 0)) return 0
        return 1
    }

    private fun compareRowTieBreak(
        swapA: SwapPair,
        swapB: SwapPair,
        aExtraMove: Boolean,
        bExtraMove: Boolean,
        antiGravity: Boolean
    ): Int {
        if (aExtraMove != bExtraMove) {
            return if (aExtraMove) -1 else 1
        }
        val rowA = minOf(swapA.a.row, swapA.b.row)
        val rowB = minOf(swapB.a.row, swapB.b.row)
        return if (aExtraMove) {
            // Higher row first so lower setups stay intact (reversed on Anti-Gravity)
            if (antiGravity) rowB - rowA else rowA - rowB
        } else {
            // Match 3: lower row first for normal gravity cascade (reversed on Anti-Gravity)
            if (antiGravity) rowA - rowB else rowB - rowA
        }
    }

    private fun isLowConfidenceInput(content: CellContent): Boolean = when (content) {
        is CellContent.ColorPiece -> content.uncertainKind || !content.confidence.isFinite() ||
            content.confidence < MIN_RECOMMENDATION_CONFIDENCE
        is CellContent.SpecialPiece -> content.uncertainKind || !content.confidence.isFinite() ||
            content.confidence < MIN_RECOMMENDATION_CONFIDENCE
        CellContent.Empty, CellContent.Unknown -> true
    }

    private fun confidenceDeficit(content: CellContent): Double = when (content) {
        is CellContent.ColorPiece -> {
            val base = if (!content.confidence.isFinite()) 0.35 else (MIN_RECOMMENDATION_CONFIDENCE - content.confidence).toDouble()
            val beliefRisk = content.belief?.let { b ->
                if (b.runnerUpColor != null && b.runnerUpProb >= 0.14f) b.entropyProxy.toDouble() * 0.55 else 0.0
            } ?: 0.0
            maxOf(base, if (content.uncertainKind) 0.18 else 0.05, beliefRisk).coerceIn(0.05, 0.48)
        }
        is CellContent.SpecialPiece -> {
            val base = if (!content.confidence.isFinite()) 0.35 else (MIN_RECOMMENDATION_CONFIDENCE - content.confidence).toDouble()
            val beliefRisk = content.belief?.let { b -> (1.0f - b.specialProb).coerceIn(0f, 0.35f).toDouble() * 0.4 } ?: 0.0
            maxOf(base, if (content.uncertainKind) 0.16 else 0.05, beliefRisk).coerceIn(0.05, 0.48)
        }
        CellContent.Empty, CellContent.Unknown -> 0.35
    }

    private fun confidenceSignature(board: BoardState): Long {
        var hash = -0x340d631b7bdddcdbL
        val prime = 0x100000001b3L
        for (cell in board.cells) {
            val code = when (cell) {
                is CellContent.ColorPiece -> {
                    val bCode = cell.belief?.let { ((it.runnerUpProb * 100f).toInt().toLong() shl 4) xor (it.runnerUpColor?.ordinal?.toLong() ?: 0L) } ?: 0L
                    cell.confidence.toBits().toLong() xor
                        (if (cell.uncertainKind) 0x4000000000000000L else 0L) xor bCode
                }
                is CellContent.SpecialPiece -> cell.confidence.toBits().toLong() xor
                    (if (cell.uncertainKind) 0x6000000000000000L else 0x2000000000000000L)
                CellContent.Empty -> 1L
                CellContent.Unknown -> 2L
            }
            hash = (hash xor code) * prime
        }
        return hash
    }

    private const val MIN_RECOMMENDATION_CONFIDENCE = 0.72f
    private const val TIER_SCORE_WEIGHT = 4.0
    private const val MATCH_FORMING_UNCERTAINTY_WEIGHT = 14.0
    private const val INCIDENTAL_BLAST_UNCERTAINTY_WEIGHT = 5.0
}
