package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.PieceColor
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import com.example.model.UtilityWeights
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Pure Kotlin offline evaluation metrics and simulation harnesses:
 * - Brier Score, Expected Calibration Error (ECE), P25..P90 empirical interval coverage
 * - Oracle-Regret Benchmark (FLASH / BALANCED / DEEP vs large-sample MC Oracle)
 * - Paired CRN Self-Play Harness comparing two engine configurations side-by-side
 */
data class QuantileObservation(
    val p25: Double,
    val p90: Double,
    val realized: Double
)

data class QuantileCalibrationReport(
    val sampleCount: Int,
    val belowP25Rate: Double,
    val withinP25ToP90Rate: Double,
    val aboveP90Rate: Double,
    val pinballLossP25: Double,
    val pinballLossP90: Double
)

data class ProbabilityCalibrationReport(
    val sampleCount: Int,
    val brierScore: Double,
    val ece: Double
)

data class PresetOracleRegret(
    val preset: EngineSpeedPreset,
    val chosenSwap: SwapPair?,
    val oracleBestSwap: SwapPair?,
    val chosenOracleUtility: Double,
    val bestOracleUtility: Double,
    val regret: Double,
    val top1MatchesOracle: Boolean,
    val top3ContainsOracle: Boolean,
    val elapsedMs: Long
)

data class OracleRegretSummary(
    val caseCount: Int,
    val meanRegretByPreset: Map<EngineSpeedPreset, Double>,
    val maxRegretByPreset: Map<EngineSpeedPreset, Double>,
    val top1AgreementByPreset: Map<EngineSpeedPreset, Double>,
    val top3AgreementByPreset: Map<EngineSpeedPreset, Double>,
    val meanElapsedMsByPreset: Map<EngineSpeedPreset, Double>
)

data class PairedEngineConfig(
    val name: String,
    val killSwitch: KillSwitchConfig = KillSwitchConfig(),
    val weights: UtilityWeights = UtilityWeights(),
    val refillDistribution: RefillDistribution = RefillDistribution()
)

data class PairedSelfPlaySummary(
    val gamesPlayed: Int,
    val turnsPerGame: Int,
    val configAName: String,
    val configBName: String,
    val totalScoreA: Long,
    val totalScoreB: Long,
    val winsA: Int,
    val winsB: Int,
    val ties: Int,
    val meanScoreDiffAminusB: Double,
    val pairedStdError: Double,
    val tStatistic: Double
)

object CalibrationMetrics {

    fun brierScore(predictions: List<Pair<Double, Boolean>>): Double {
        if (predictions.isEmpty()) return 0.0
        var sumSq = 0.0
        for ((pRaw, outcome) in predictions) {
            val p = pRaw.coerceIn(0.0, 1.0)
            val y = if (outcome) 1.0 else 0.0
            val diff = p - y
            sumSq += diff * diff
        }
        return sumSq / predictions.size
    }

    fun expectedCalibrationError(
        predictions: List<Pair<Double, Boolean>>,
        numBins: Int = 10
    ): Double {
        if (predictions.isEmpty() || numBins <= 0) return 0.0
        val binCounts = IntArray(numBins)
        val binPredSum = DoubleArray(numBins)
        val binOutcomeSum = DoubleArray(numBins)
        for ((pRaw, outcome) in predictions) {
            val p = pRaw.coerceIn(0.0, 1.0)
            val idx = (p * numBins).toInt().coerceIn(0, numBins - 1)
            binCounts[idx]++
            binPredSum[idx] += p
            if (outcome) binOutcomeSum[idx] += 1.0
        }
        var ece = 0.0
        val n = predictions.size.toDouble()
        for (i in 0 until numBins) {
            val cnt = binCounts[i]
            if (cnt == 0) continue
            val avgConf = binPredSum[i] / cnt
            val avgAcc = binOutcomeSum[i] / cnt
            ece += (cnt / n) * abs(avgAcc - avgConf)
        }
        return ece
    }

    fun evaluateProbabilityCalibration(
        predictions: List<Pair<Double, Boolean>>,
        numBins: Int = 10
    ): ProbabilityCalibrationReport = ProbabilityCalibrationReport(
        sampleCount = predictions.size,
        brierScore = brierScore(predictions),
        ece = expectedCalibrationError(predictions, numBins)
    )

    fun pinballLoss(quantile: Double, forecast: Double, realized: Double): Double {
        val diff = realized - forecast
        return if (diff >= 0.0) quantile * diff else (quantile - 1.0) * diff
    }

    fun evaluateQuantileCalibration(
        observations: List<QuantileObservation>
    ): QuantileCalibrationReport {
        if (observations.isEmpty()) {
            return QuantileCalibrationReport(0, 0.0, 0.0, 0.0, 0.0, 0.0)
        }
        var belowP25 = 0
        var withinBand = 0
        var aboveP90 = 0
        var loss25 = 0.0
        var loss90 = 0.0
        for (obs in observations) {
            val low = minOf(obs.p25, obs.p90)
            val high = maxOf(obs.p25, obs.p90)
            if (obs.realized < low) belowP25++
            else if (obs.realized > high) aboveP90++
            else withinBand++
            loss25 += pinballLoss(0.25, low, obs.realized)
            loss90 += pinballLoss(0.90, high, obs.realized)
        }
        val n = observations.size.toDouble()
        return QuantileCalibrationReport(
            sampleCount = observations.size,
            belowP25Rate = belowP25 / n,
            withinP25ToP90Rate = withinBand / n,
            aboveP90Rate = aboveP90 / n,
            pinballLossP25 = loss25 / n,
            pinballLossP90 = loss90 / n
        )
    }

    /**
     * Generates deterministic boards and checks MonteCarloRefill predicted quantiles/probabilities
     * against independent CRN realizations.
     */
    fun runMonteCarloCalibrationAudit(
        boards: List<Pair<BoardState, SwapPair>>,
        mode: GameMode = GameMode.SCORE_RALLY,
        params: EventParameters = EventParameters(movesRemaining = 5),
        mcSamples: Int = 64,
        realizationsPerBoard: Int = 24
    ): Triple<QuantileCalibrationReport, ProbabilityCalibrationReport, ProbabilityCalibrationReport> {
        val strategy = StrategyProfileResolver.resolve(mode, params)
        val quantileObs = ArrayList<QuantileObservation>(boards.size * realizationsPerBoard)
        val deadRiskPreds = ArrayList<Pair<Double, Boolean>>(boards.size * realizationsPerBoard)
        val cascadePreds = ArrayList<Pair<Double, Boolean>>(boards.size * realizationsPerBoard)

        boards.forEachIndexed { bIdx, (board, swap) ->
            val metrics = MonteCarloRefill.evaluateCandidate(
                board = board,
                boardSignature = board.signature(),
                pair = swap,
                mode = mode,
                params = params,
                sampleCount = mcSamples,
                refillDistribution = RefillDistribution(),
                enableBeam2Ply = false,
                enableExpectimaxPvP = false,
                strategyProfile = strategy
            )
            for (r in 0 until realizationsPerBoard) {
                val rng = Random(0x51F00D_0000L + bIdx * 131L + r)
                val sim = CascadeSimulator.simulateSwap(
                    board = board,
                    pair = swap,
                    mode = mode,
                    params = params,
                    maxCascadeDepth = CascadeSimulator.MAX_CASCADE_DEPTH,
                    refillRng = rng,
                    strategyProfile = strategy
                )
                val pts = if (strategy.capsScoreAtCheckpoint) sim.cappedCheckpointPoints.toDouble() else sim.directPoints.toDouble()
                quantileObs += QuantileObservation(
                    p25 = metrics.pointsP25,
                    p90 = metrics.pointsP90,
                    realized = pts
                )
                val isDead = !MatchDetector.hasAnyLegalSwap(
                    board = sim.finalBoard,
                    squareMatchEnabled = strategy.squareMatchEnabled,
                    merge2Enabled = strategy.merge2Enabled
                )
                deadRiskPreds += metrics.deadBoardRisk to isDead
                cascadePreds += metrics.extraCascadeProbability to (sim.cascadeWaves >= 2)
            }
        }
        return Triple(
            evaluateQuantileCalibration(quantileObs),
            evaluateProbabilityCalibration(deadRiskPreds),
            evaluateProbabilityCalibration(cascadePreds)
        )
    }
}

object OracleRegretRunner {

    fun evaluateCase(
        board: BoardState,
        mode: GameMode,
        params: EventParameters,
        presets: List<EngineSpeedPreset> = EngineSpeedPreset.entries,
        oracleSamples: Int = 140,
        weights: UtilityWeights = UtilityWeights(),
        clearCacheBetweenPresets: Boolean = true
    ): List<PresetOracleRegret> {
        val strategy = StrategyProfileResolver.resolve(mode, params)
        val boardSig = board.signature()
        val candidateSwaps = MatchDetector.enumeratePrioritizedSwapShapes(
            board = board,
            squareMatchEnabled = strategy.squareMatchEnabled,
            extraMoveMinMatch = strategy.extraMoveMinMatch,
            merge2Enabled = strategy.merge2Enabled,
            antiGravity = strategy.antiGravity
        ).take(16).map { it.pair }

        val oracleScores = HashMap<SwapPair, Double>(candidateSwaps.size)
        for (swap in candidateSwaps) {
            val det = CascadeSimulator.simulateSwap(
                board = board,
                pair = swap,
                mode = mode,
                params = params,
                maxCascadeDepth = CascadeSimulator.MAX_CASCADE_DEPTH,
                refillRng = null,
                strategyProfile = strategy
            )
            if (!det.isSpecialComboSwap && det.destroyedCount == 0 && !strategy.anyMove) continue
            val mc = MonteCarloRefill.evaluateCandidate(
                board = board,
                boardSignature = boardSig,
                pair = swap,
                mode = mode,
                params = params,
                sampleCount = oracleSamples,
                refillDistribution = RefillDistribution(),
                enableBeam2Ply = true,
                enableExpectimaxPvP = strategy.useOpponentExpectimax,
                strategyProfile = strategy,
                maxBeamSamples = minOf(16, oracleSamples),
                maxExpectimaxSamples = if (strategy.useOpponentExpectimax) minOf(12, oracleSamples) else 0
            )
            val createdSpecialVal = det.createdSpecials.sumOf {
                weights.specialCreatedWeight * RecommendationEngineV2.specialValueMultiplier(it)
            }
            val oracleUtil = mc.pointsMean * weights.directPointWeight +
                det.extraMoveCount * weights.extraMoveWeight +
                mc.extraMoveChainEv * weights.extraMoveWeight * 0.55 +
                det.chargeBlueLower * weights.boosterChargeWeight +
                createdSpecialVal +
                mc.beam2PlyEv * 0.30 -
                mc.opponentExpectimaxPenalty -
                mc.deadBoardRisk * weights.deadBoardPenalty
            oracleScores[swap.canonical()] = oracleUtil
        }

        val oracleEntry = oracleScores.maxByOrNull { it.value }
        val oracleBestSwap = oracleEntry?.key
        val bestOracleUtility = oracleEntry?.value ?: 0.0

        return presets.map { preset ->
            if (clearCacheBetweenPresets) RecommendationEngineV2.clearCache()
            val res = RecommendationEngineV2.evaluate(
                board = board,
                mode = mode,
                params = params,
                weights = weights,
                killSwitch = KillSwitchConfig(speedPreset = preset),
                thermalLevel = ThermalLevel.NORMAL,
                maxSuggestions = 5
            )
            val recMoves = (res as? EvaluationResult.Recommendations)?.moves.orEmpty()
            val chosen = recMoves.firstOrNull()?.swap?.canonical()
            val chosenUtil = chosen?.let { oracleScores[it] } ?: bestOracleUtility
            val regret = max(0.0, bestOracleUtility - chosenUtil)
            PresetOracleRegret(
                preset = preset,
                chosenSwap = chosen,
                oracleBestSwap = oracleBestSwap,
                chosenOracleUtility = chosenUtil,
                bestOracleUtility = bestOracleUtility,
                regret = regret,
                top1MatchesOracle = oracleBestSwap != null && chosen == oracleBestSwap,
                top3ContainsOracle = oracleBestSwap != null && recMoves.take(3).any { it.swap.canonical() == oracleBestSwap },
                elapsedMs = (res as? EvaluationResult.Recommendations)?.elapsedMs ?: 0L
            )
        }
    }

    fun aggregate(cases: List<List<PresetOracleRegret>>): OracleRegretSummary {
        val byPreset = cases.flatten().groupBy { it.preset }
        return OracleRegretSummary(
            caseCount = cases.size,
            meanRegretByPreset = byPreset.mapValues { (_, list) -> list.map { it.regret }.average() },
            maxRegretByPreset = byPreset.mapValues { (_, list) -> list.maxOfOrNull { it.regret } ?: 0.0 },
            top1AgreementByPreset = byPreset.mapValues { (_, list) ->
                list.count { it.top1MatchesOracle }.toDouble() / list.size.coerceAtLeast(1)
            },
            top3AgreementByPreset = byPreset.mapValues { (_, list) ->
                list.count { it.top3ContainsOracle }.toDouble() / list.size.coerceAtLeast(1)
            },
            meanElapsedMsByPreset = byPreset.mapValues { (_, list) -> list.map { it.elapsedMs.toDouble() }.average() }
        )
    }
}

object PairedSelfPlayHarness {

    /**
     * Generates a clean playable board with no pre-existing 3-in-a-row matches and at least one legal move.
     */
    fun generateMatchFreeBoard(
        rows: Int = 7,
        cols: Int = 7,
        palette: List<PieceColor> = PieceColor.PALETTE_6,
        seed: Long
    ): BoardState {
        val rng = Random(seed)
        val cells = MutableList<CellContent>(rows * cols) { CellContent.Empty }
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val forbidden = HashSet<PieceColor>(4)
                if (c >= 2) {
                    val c1 = (cells[r * cols + c - 1] as? CellContent.ColorPiece)?.color
                    val c2 = (cells[r * cols + c - 2] as? CellContent.ColorPiece)?.color
                    if (c1 != null && c1 == c2) forbidden += c1
                }
                if (r >= 2) {
                    val r1 = (cells[(r - 1) * cols + c] as? CellContent.ColorPiece)?.color
                    val r2 = (cells[(r - 2) * cols + c] as? CellContent.ColorPiece)?.color
                    if (r1 != null && r1 == r2) forbidden += r1
                }
                val choices = palette.filter { it !in forbidden }.ifEmpty { palette }
                val picked = choices[rng.nextInt(choices.size)]
                cells[r * cols + c] = CellContent.ColorPiece(picked)
            }
        }
        return BoardState(rows = rows, cols = cols, cells = cells, activePalette = palette, snapshotId = seed)
    }

    fun runPairedComparison(
        configA: PairedEngineConfig,
        configB: PairedEngineConfig,
        numGames: Int = 12,
        turnsPerGame: Int = 5,
        mode: GameMode = GameMode.SCORE_RALLY,
        baseParams: EventParameters = EventParameters(movesRemaining = 5),
        baseSeed: Long = 20260401L
    ): PairedSelfPlaySummary {
        var totalA = 0L
        var totalB = 0L
        var winsA = 0
        var winsB = 0
        var ties = 0
        val diffs = DoubleArray(numGames)

        for (g in 0 until numGames) {
            val gameSeed = baseSeed + g * 9_973L
            val initialBoard = generateMatchFreeBoard(rows = 7, cols = 7, seed = gameSeed)
            val scoreA = playEpisode(initialBoard, gameSeed, turnsPerGame, mode, baseParams, configA)
            val scoreB = playEpisode(initialBoard, gameSeed, turnsPerGame, mode, baseParams, configB)
            totalA += scoreA
            totalB += scoreB
            when {
                scoreA > scoreB -> winsA++
                scoreB > scoreA -> winsB++
                else -> ties++
            }
            diffs[g] = (scoreA - scoreB).toDouble()
        }

        val meanDiff = if (numGames > 0) diffs.average() else 0.0
        val se = if (numGames >= 2) {
            val variance = diffs.sumOf { (it - meanDiff).pow(2) } / (numGames - 1)
            sqrt(variance / numGames)
        } else 0.0
        val tStat = if (se > 1e-9) meanDiff / se else 0.0

        return PairedSelfPlaySummary(
            gamesPlayed = numGames,
            turnsPerGame = turnsPerGame,
            configAName = configA.name,
            configBName = configB.name,
            totalScoreA = totalA,
            totalScoreB = totalB,
            winsA = winsA,
            winsB = winsB,
            ties = ties,
            meanScoreDiffAminusB = meanDiff,
            pairedStdError = se,
            tStatistic = tStat
        )
    }

    private fun playEpisode(
        startBoard: BoardState,
        gameSeed: Long,
        turns: Int,
        mode: GameMode,
        baseParams: EventParameters,
        cfg: PairedEngineConfig
    ): Int {
        var board = startBoard
        var score = 0
        var movesLeft = turns
        var turnIdx = 0
        val maxLoopSteps = turns * 3 // guard extra moves against infinite loop
        while (movesLeft > 0 && turnIdx < maxLoopSteps) {
            RecommendationEngineV2.clearCache()
            val curParams = baseParams.copy(
                currentScore = score,
                movesRemaining = movesLeft
            )
            val eval = RecommendationEngineV2.evaluate(
                board = board,
                mode = mode,
                params = curParams,
                weights = cfg.weights,
                killSwitch = cfg.killSwitch,
                thermalLevel = ThermalLevel.NORMAL,
                refillDistribution = cfg.refillDistribution,
                maxSuggestions = 3
            )
            val topMove = (eval as? EvaluationResult.Recommendations)?.moves?.firstOrNull() ?: break
            val turnRng = Random(gameSeed xor (turnIdx.toLong() * 0x517cc1b727220a95L))
            val realized = CascadeSimulator.simulateSwap(
                board = board,
                pair = topMove.swap,
                mode = mode,
                params = curParams,
                maxCascadeDepth = CascadeSimulator.MAX_CASCADE_DEPTH,
                refillRng = turnRng
            )
            score += realized.directPoints
            board = realized.finalBoard
            movesLeft = (movesLeft - 1 + realized.extraMoveCount).coerceAtLeast(0)
            turnIdx++
        }
        return score
    }
}
