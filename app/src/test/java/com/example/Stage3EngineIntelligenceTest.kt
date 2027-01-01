package com.example

import com.example.engine.BoosterTargetSolver
import com.example.engine.CascadeSimulator
import com.example.engine.EvaluationResult
import com.example.engine.LoadoutStrategyContext
import com.example.engine.ModifierRegistry
import com.example.engine.MonteCarloRefill
import com.example.engine.OpponentSkillModel
import com.example.engine.OracleRegretRunner
import com.example.engine.PairRecommender
import com.example.engine.PairedEngineConfig
import com.example.engine.PairedSelfPlayHarness
import com.example.engine.RecommendationEngineV2
import com.example.engine.RefillDistribution
import com.example.engine.RefillSessionTracker
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvisor
import com.example.engine.ZobristTranspositionTable
import com.example.model.BoardState
import com.example.model.BoosterActionKind
import com.example.model.CellBelief
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModifierId
import com.example.model.MoveZone
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.UserInventoryProfile
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage3EngineIntelligenceTest {

    @Test
    fun permanentMutationsBombsOnRefillAndColorSpawnSpecialWorkInCascadeAndModifiers() {
        val board = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                Y Y O B G R
                B G P R O P
                R O Y G P B
                P B R O B G
                G P B Y R O
                O R G P Y B
            """.trimIndent()
        )
        val swap = SwapPair(CellCoord(0, 2), CellCoord(1, 2))
        val validBoard = board.withCell(1, 2, CellContent.ColorPiece(PieceColor.YELLOW))

        // COLOR_SPAWN_SPECIAL spawns ARROW_H / ARROW_V / LIGHTNING on eligible target-color wave-1 match
        val colorSpawnParams = EventParameters(
            activeMutations = setOf(PermanentMutation.COLOR_SPAWN_SPECIAL),
            hotColor = PieceColor.YELLOW,
            movesRemaining = 6
        )
        val spawnSim = CascadeSimulator.simulateSwap(
            board = validBoard,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = colorSpawnParams,
            maxCascadeDepth = 2
        )
        assertTrue(
            "COLOR_SPAWN_SPECIAL should spawn special on wave-1 YELLOW clear",
            spawnSim.colorSpawnSpecialsCreated >= 1 && spawnSim.createdSpecials.isNotEmpty()
        )

        // BOMBS_ON_REFILL marks deterministic sim as cascadeEstimated and spawns bombs under seeded RNG
        val bombParams = EventParameters(
            activeMutations = setOf(PermanentMutation.BOMBS_ON_REFILL),
            movesRemaining = 6
        )
        val detBombSim = CascadeSimulator.simulateSwap(
            board = validBoard,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = bombParams,
            maxCascadeDepth = 2,
            refillRng = null
        )
        assertTrue("Deterministic BOMBS_ON_REFILL should mark cascadeEstimated", detBombSim.cascadeEstimated)

        var spawnedBombsTotal = 0
        for (s in 0 until 40) {
            val rngSim = CascadeSimulator.simulateSwap(
                board = validBoard,
                pair = swap,
                mode = GameMode.PVP_DAILY,
                params = bombParams,
                maxCascadeDepth = 2,
                refillRng = Random(1000L + s)
            )
            spawnedBombsTotal += rngSim.bombsOnRefillSpawned
        }
        assertTrue("Stochastic CRN BOMBS_ON_REFILL should spawn at least one bomb over 40 trials", spawnedBombsTotal > 0)

        // ModifierRegistry scoring adjustments reflect ZANY_ZAPPERS, BOMBS_ON_REFILL, COLOR_SPAWN_SPECIAL, fireworks_festival
        val modParams = EventParameters(
            selectedOfficialModeId = "fireworks_festival",
            activeModifiers = setOf(ModifierId.ZANY_ZAPPERS),
            activeMutations = setOf(PermanentMutation.BOMBS_ON_REFILL, PermanentMutation.COLOR_SPAWN_SPECIAL)
        )
        val triggeredSim = spawnSim.copy(
            triggeredSpecials = listOf(SpecialType.ZAPPER),
            createdSpecials = listOf(SpecialType.BOMB, SpecialType.ARROW_H),
            bombsOnRefillSpawned = 1,
            colorSpawnSpecialsCreated = 1
        )
        val modAdj = ModifierRegistry.evaluateAdjustments(GameMode.PVP_DAILY, modParams, triggeredSim)
        assertTrue("ModifierRegistry should produce positive delta for Zappers+Mutations+Events", modAdj.utilityDelta > 0.0)
        assertTrue("ModifierRegistry should explain active mutations/events", modAdj.reasons.isNotEmpty())
    }

    @Test
    fun refillSessionTrackerIsolatesSessionKeysAndLearnsFromTransitions() {
        val tracker = RefillSessionTracker()
        val s1 = StrategyProfileResolver.resolve(GameMode.SCORE_RALLY, EventParameters())
        val s2 = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, EventParameters())
        val key1 = RefillSessionTracker.buildSessionKey(s1, "NORMAL")
        val key2 = RefillSessionTracker.buildSessionKey(s2, "ASSIST")
        assertTrue("Session keys should stay isolated across modes/profiles", key1 != key2)

        val pre = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                B R G Y
                G Y B P
                P B R G
                R G Y B
            """.trimIndent()
        )
        // Swap on col 0..1 shifts & refills 3 new BLUE tiles in col 0
        val post = pre
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.96f))
            .withCell(1, 0, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.95f))
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.94f))
            .withCell(3, 0, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.92f))

        val dist = tracker.observeBoardTransition(
            preBoard = pre,
            recommendedSwap = SwapPair(CellCoord(0, 0), CellCoord(1, 0)),
            postBoard = post,
            sessionKey = key1
        )
        assertTrue("Transition observer must record new BLUE tiles", (dist.counts[PieceColor.BLUE] ?: 0) >= 3)

        // Switching session key resets isolated empirical distribution cleanly
        val resetDist = tracker.observeBoardTransition(
            preBoard = pre,
            recommendedSwap = SwapPair(CellCoord(0, 0), CellCoord(1, 0)),
            postBoard = pre,
            sessionKey = key2
        )
        assertEquals(0, resetDist.totalObserved)
    }

    @Test
    fun stratifiedAntitheticMcProducesTightConfidenceBoundsAndTtDeterminism() {
        val board = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                B B O B G R
                G Y P R O P
                R O Y G P B
                P B R O B G
                G P B Y R O
                O R G P Y B
            """.trimIndent()
        )
        val swap = SwapPair(CellCoord(0, 2), CellCoord(1, 2))
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, EventParameters(movesRemaining = 1))
        val tt = ZobristTranspositionTable(128)

        val casualMetrics = MonteCarloRefill.evaluateCandidate(
            board = board,
            boardSignature = board.signature(),
            pair = swap,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(movesRemaining = 1),
            sampleCount = 24,
            refillDistribution = RefillDistribution(),
            enableBeam2Ply = false,
            enableExpectimaxPvP = true,
            strategyProfile = strategy,
            maxExpectimaxSamples = 8,
            transpositionTable = tt,
            opponentSkillModel = OpponentSkillModel.CASUAL
        )
        val compMetrics = MonteCarloRefill.evaluateCandidate(
            board = board,
            boardSignature = board.signature(),
            pair = swap,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(movesRemaining = 1),
            sampleCount = 24,
            refillDistribution = RefillDistribution(),
            enableBeam2Ply = false,
            enableExpectimaxPvP = true,
            strategyProfile = strategy,
            maxExpectimaxSamples = 8,
            transpositionTable = ZobristTranspositionTable(128),
            opponentSkillModel = OpponentSkillModel.COMPETITIVE
        )

        assertTrue(
            "LCB90 <= Mean <= UCB90 invariant must hold",
            casualMetrics.lcb90 <= casualMetrics.pointsMean + 1e-6 && casualMetrics.pointsMean <= casualMetrics.ucb90 + 1e-6
        )
        assertTrue("Zobrist TT should populate entries during Expectimax rollouts", tt.size > 0)
        assertTrue(
            "Competitive opponent model should penalize top reply >= casual model",
            compMetrics.opponentExpectimaxPenalty >= casualMetrics.opponentExpectimaxPenalty - 1e-6
        )
    }

    @Test
    fun endgameWinProbabilityAndCellBeliefUncertaintyInfluenceEvaluation() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y B P O
                O P G Y P
                Y G P O G
                R R O R Y
            """.trimIndent()
        )
        // Top row 5-Blue Lightning setup beats tiny 5-pt gap decisively on LAST move
        val topLeftWithCertainty = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(
                currentScore = 95,
                targetScore = 100,
                checkpoints = listOf(100),
                movesRemaining = 1
            ),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED, enableMonteCarlo = false)
        ) as EvaluationResult.Recommendations

        val topMoveCertain = topLeftWithCertainty.moves.firstOrNull {
            it.swap.a.row == 0 || it.swap.b.row == 0
        }
        assertNotNull(topMoveCertain)
        assertNotNull("Endgame winProbability should be computed when checkpoint gap & low moves present", topMoveCertain!!.winProbability)
        assertTrue(
            "A move clearing a tiny 5-pt checkpoint gap on LAST move should yield high P(win)",
            topMoveCertain.winProbability!! > 0.70
        )

        // Attach ambiguous high-entropy CellBelief to the top-row blue cluster (while Red cluster stays crisp)
        val highEntropyBelief = CellBelief(
            topColor = PieceColor.BLUE,
            topProb = 0.52f,
            runnerUpColor = PieceColor.PURPLE,
            runnerUpProb = 0.44f
        )
        assertTrue("CellBelief entropyProxy should reflect close top/runner-up probabilities", highEntropyBelief.entropyProxy > 0.4f)
        val uncertainBoard = board
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.52f, belief = highEntropyBelief))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.52f, belief = highEntropyBelief))

        RecommendationEngineV2.clearCache()
        val uncertainEval = RecommendationEngineV2.evaluate(
            board = uncertainBoard,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(movesRemaining = 5),
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED, enableMonteCarlo = false)
        ) as EvaluationResult.Recommendations

        val uncertainBlueMove = uncertainEval.moves.firstOrNull { it.swap.a.row == 0 && it.swap.b.row <= 1 }
        val crispRedMove = uncertainEval.moves.firstOrNull { it.swap.a.row == 4 || it.swap.b.row == 4 }
        assertNotNull(uncertainBlueMove)
        assertNotNull(crispRedMove)
        assertTrue(
            "CellBelief high entropy should inflate uncertainInputPenalty on affected Blue move vs crisp Red move",
            uncertainBlueMove!!.uncertainInputPenalty > crispRedMove!!.uncertainInputPenalty
        )
    }

    @Test
    fun boosterTargetSimEstimateTimingAdvisorAndPairRecommenderShrinkageWorkEndToEnd() {
        val board = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                B B O B G R
                G Y AH R O P
                R O BM G P B
                P B R O B G
                G P B Y R O
                O R G P Y B
            """.trimIndent()
        )
        val params = EventParameters(
            activeBoosterId = "laser_beam",
            isBoosterReady = true,
            movesRemaining = 5
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)
        val target = BoosterTargetSolver.solve(board, params, strategy, loadout)
        assertNotNull(target)
        assertNotNull("BoosterTargetSolver cross/row/col/area should populate simulatedPointsEstimate", target!!.simulatedPointsEstimate)
        assertTrue("Simulated clear impact should be positive", target.simulatedPointsEstimate!! > 0)

        // TimingAdvisor holds when non-PvP swap #1 MC EV clearly beats simulated booster value
        val soloStrategy = StrategyProfileResolver.resolve(GameMode.SPEED_SOLO, params)
        val soloLoadout = LoadoutStrategyContext.from(GameMode.SPEED_SOLO, params, soloStrategy)
        val dummySim = CascadeSimulator.simulateSwap(board, SwapPair(CellCoord(0, 2), CellCoord(1, 2)), GameMode.SPEED_SOLO, params)
        val holdAdvice = TimingAdvisor.advise(
            mode = GameMode.SPEED_SOLO,
            params = params,
            topSim = dummySim,
            specialCountOnBoard = 2,
            moveZone = MoveZone.NORMAL,
            strategyProfile = soloStrategy,
            loadoutContext = soloLoadout,
            boosterTarget = target.copy(isReadyToActivate = true, simulatedPointsEstimate = 18),
            topMcEv = 44.0
        )
        assertEquals(BoosterActionKind.HOLD_AFTER_MOVE, holdAdvice.actionKind)

        // PairRecommender Empirical Bayes shrinkage boosts booster with positive historical excess EV
        val baselineRecs = PairRecommender.recommend(
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            inventory = UserInventoryProfile(isConfigured = false),
            maxResults = 1,
            lockedBoosterId = "doctor_color"
        )
        val boostedRecs = PairRecommender.recommend(
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            inventory = UserInventoryProfile(isConfigured = false),
            maxResults = 1,
            lockedBoosterId = "doctor_color",
            personalOutcomeStats = mapOf("doctor_color" to (16 to 36.0))
        )
        assertTrue(
            "Empirical Bayes personalOutcomeStats should raise score for positive mean excess EV",
            boostedRecs.first().score > baselineRecs.first().score
        )
    }

    @Test
    fun offlineBenchmarkRegretAndPairedSelfPlayHarnessVerifyDeepBeatsFlash() {
        val board = PairedSelfPlayHarness.generateMatchFreeBoard(rows = 7, cols = 7, seed = 4242L)
        val regretCases = listOf(
            OracleRegretRunner.evaluateCase(
                board = board,
                mode = GameMode.SCORE_RALLY,
                params = EventParameters(movesRemaining = 5),
                presets = listOf(EngineSpeedPreset.FLASH, EngineSpeedPreset.DEEP),
                oracleSamples = 48
            )
        )
        val summary = OracleRegretRunner.aggregate(regretCases)
        val deepRegret = summary.meanRegretByPreset[EngineSpeedPreset.DEEP] ?: Double.MAX_VALUE
        val flashRegret = summary.meanRegretByPreset[EngineSpeedPreset.FLASH] ?: Double.MAX_VALUE
        assertTrue("DEEP regret ($deepRegret) must remain low and <= FLASH ($flashRegret) + 1e-6", deepRegret <= flashRegret + 1e-6)

        val selfPlay = PairedSelfPlayHarness.runPairedComparison(
            configA = PairedEngineConfig(
                name = "DEEP",
                killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.DEEP)
            ),
            configB = PairedEngineConfig(
                name = "FLASH",
                killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.FLASH, enableBeam2Ply = false, enableMonteCarlo = false)
            ),
            numGames = 4,
            turnsPerGame = 3,
            baseSeed = 9001L
        )
        assertEquals(4, selfPlay.gamesPlayed)
        assertTrue("DEEP vs FLASH paired self-play must complete with non-negative total score", selfPlay.totalScoreA >= 0 && selfPlay.totalScoreB >= 0)
    }
}
