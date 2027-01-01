package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayControlView
import com.example.capture.OverlayMarkerView
import com.example.engine.BoosterTargetHysteresis
import com.example.engine.BoosterTargetRecommendation
import com.example.engine.BoosterTargetSolver
import com.example.engine.BoosterTargetType
import com.example.engine.CascadeSimulator
import com.example.engine.EvaluationResult
import com.example.engine.LoadoutStrategyContext
import com.example.engine.MatchDetector
import com.example.engine.MoveRecommendation
import com.example.engine.PairRecommender
import com.example.engine.RecommendationEngineV2
import com.example.engine.SimulationResult
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvice
import com.example.model.AutoLoopState
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.BoosterCatalog
import com.example.model.BoosterTier
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.PieceColor
import com.example.model.RiskProfile
import com.example.model.SwapPair
import com.example.model.UserInventoryProfile
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.HudVisualScanResult
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import com.example.vision.PerkStabilityTracker
import com.example.vision.RoiTrackingStatus
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuditRound2RemediationTest {

    @Before
    @After
    fun resetBus() {
        LiveCaptureSessionBus.markServiceStopped(null)
    }

    private fun solidBoard(color: PieceColor = PieceColor.BLUE): BoardState =
        BoardState(7, 7, List(49) { CellContent.ColorPiece(color, confidence = 0.95f) })

    private fun sampleMove(rank: Int, a: CellCoord, b: CellCoord, pts: Int): MoveRecommendation {
        val sim = SimulationResult(
            finalBoard = solidBoard(),
            directPoints = pts,
            cappedCheckpointPoints = pts,
            destroyedCount = 3,
            cascadeWaves = 1,
            createdSpecials = emptyList(),
            triggeredSpecials = emptyList(),
            specialChainCount = 0,
            extraMoveCount = 0,
            chargeBlueLower = 0,
            chargeBlueUpper = 0,
            opponentRedCharge = 0,
            mushroomsTriggered = 0,
            clearedCoords = emptySet(),
            cascadeEstimated = false,
            isSpecialComboSwap = false
        )
        return MoveRecommendation(
            rank = rank,
            swap = SwapPair(a, b),
            priorityTier = 5,
            utilityScore = pts.toDouble(),
            riskProfile = RiskProfile.BALANCED,
            badgeTag = "",
            reasons = listOf("Skor tinggi #$rank"),
            uncertainties = emptyList(),
            uncertainInputCells = 0,
            netMoveCost = 1,
            cascadeEstimated = false,
            isSpecialCombo = false,
            clearedCoords = emptySet(),
            pointsP25 = pts.toDouble(),
            pointsEv = pts.toDouble(),
            pointsP90 = pts.toDouble(),
            chainDepthMean = 1.0,
            chainDepthP90 = 1.0,
            specialChainMean = 0.0,
            extraMoveChainEv = 0.0,
            deadBoardRisk = 0.0,
            chargeRange = 0..0,
            simulation = sim
        )
    }

    private fun collectTextViews(root: View): List<TextView> {
        val out = mutableListOf<TextView>()
        if (root is TextView) out += root
        if (root is android.view.ViewGroup) {
            for (i in 0 until root.childCount) {
                out += collectTextViews(root.getChildAt(i))
            }
        }
        return out
    }

    @Test
    fun onlineCalibrator_concurrentReadersAndWritersStayConsistentWithoutCME() {
        val calibrator = OnlineCalibrator()
        val error = AtomicReference<Throwable?>(null)
        val latch = CountDownLatch(4)
        val sampleRed = HsvColor(h = 6f, s = 0.90f, v = 0.90f)
        val sampleBlue = HsvColor(h = 212f, s = 0.85f, v = 0.88f)

        val workers = listOf(
            Thread {
                runCatching {
                    repeat(200) {
                        calibrator.learnFromUserCorrection(ColorProfileKind.NORMAL, PieceColor.RED, sampleRed)
                        calibrator.learnFromUserCorrection(ColorProfileKind.ASSIST, PieceColor.BLUE, sampleBlue)
                    }
                }.onFailure { error.compareAndSet(null, it) }
                latch.countDown()
            },
            Thread {
                runCatching {
                    repeat(200) {
                        val n = calibrator.normalPrototypes()
                        val a = calibrator.assistPrototypes()
                        assertEquals(HsvClassifier.DEFAULT_NORMAL_PROTOTYPES.size, n.size)
                        assertEquals(HsvClassifier.DEFAULT_ASSIST_PROTOTYPES.size, a.size)
                    }
                }.onFailure { error.compareAndSet(null, it) }
                latch.countDown()
            },
            Thread {
                runCatching {
                    repeat(50) {
                        calibrator.resetProfile(ColorProfileKind.ASSIST)
                    }
                }.onFailure { error.compareAndSet(null, it) }
                latch.countDown()
            },
            Thread {
                runCatching {
                    repeat(150) {
                        calibrator.loadFrom(
                            HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
                            HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
                        )
                    }
                }.onFailure { error.compareAndSet(null, it) }
                latch.countDown()
            }
        )
        workers.forEach { it.start() }
        assertTrue(latch.await(10, TimeUnit.SECONDS))
        assertNull("Concurrent OnlineCalibrator threw unexpected exception", error.get())
    }

    @Test
    fun perkStabilityTracker_latchesDimOnlyAfterFiveFramesAndDecaysDuringDarkFrames() {
        val tracker = PerkStabilityTracker()
        val dimVisual = HudVisualScanResult(
            hasBottomTrayVisible = true,
            perk1Available = false,
            perk2Available = true
        )

        // 4 dim frames stay below DIM_CONFIRM_FRAMES (= 5)
        repeat(4) {
            val s = tracker.observe(dimVisual)
            assertTrue("Should not latch dim after only ${it + 1} frames", s.perk1Available)
            assertFalse(s.perk1LatchedUsed)
        }

        // Very dark frames decay pending streak toward recovery
        repeat(2) {
            val s = tracker.observe(dimVisual, isVeryDark = true)
            assertTrue(s.perk1Available)
            assertFalse(s.perk1LatchedUsed)
        }

        // Now even 2 more dim frames must not latch because streak decayed
        repeat(2) {
            val s = tracker.observe(dimVisual)
            assertTrue(s.perk1Available)
        }

        // Reaching 5 un-decayed dim frames finally latches perk1 as used
        var latched = tracker.observe(dimVisual)
        assertFalse("5th streak frame should commit dim state", latched.perk1Available)
        assertTrue(latched.perk1LatchedUsed)
        assertTrue(latched.perk2Available)
    }

    @Test
    fun boosterTargetSolver_hysteresisHoldsTargetWithinMarginAndFlipsWhenStronger() {
        val params = EventParameters(
            selectedOfficialModeId = "pvp_standard",
            activeBoosterId = "rubber_ducky",
            isBoosterReady = true
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)
        // Board where row 1 has a slight advantage (2 blue tiles, rest mixed) -> initial solve
        val board1 = BoardState.fromTokens(
            7, 7,
            """
                R G Y P O R G
                B B R G Y P O
                O P R G Y B R
                Y R G P O R G
                G Y P O R G Y
                P O Y R G Y P
                R G O P Y O R
            """.trimIndent()
        )
        val initial = BoosterTargetSolver.solve(board1, params, strategy, loadout)
        assertNotNull(initial)
        val hysteresis = BoosterTargetHysteresis(
            boosterId = "rubber_ducky",
            rows = 7,
            cols = 7,
            antiGravity = false,
            previous = initial!!.copy(rawScore = 100.0)
        )
        // Marginally different board where computed score < 110 -> hysteresis retains previous target
        val held = BoosterTargetSolver.solve(board1, params, strategy, loadout, hysteresis = hysteresis)
        assertNotNull(held)
        assertEquals(initial.targetRow, held!!.targetRow)
        assertEquals(initial.shortLabel, held.shortLabel)

        // Stronger new board where rawScore easily exceeds 110% of a tiny previous rawScore=5 -> flips to new best row (row 4)
        val strongRowBoard = board1
            .withCell(4, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(4, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(4, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(4, 3, CellContent.ColorPiece(PieceColor.RED))
        val weakPrevHyst = hysteresis.copy(
            previous = initial.copy(targetRow = 0, rawScore = 5.0)
        )
        val flipped = BoosterTargetSolver.solve(strongRowBoard, params, strategy, loadout, hysteresis = weakPrevHyst)
        assertNotNull(flipped)
        assertTrue(flipped!!.rawScore > 5.5)
    }

    @Test
    fun recommendationEngine_cachesDeadBoardAndRespectsBestTurnWinsTurnBaseline() {
        RecommendationEngineV2.clearCache()
        // Checkerboard-like 7x7 board with no adjacent legal swaps (DeadBoard)
        val palette = listOf(PieceColor.RED, PieceColor.BLUE, PieceColor.GREEN)
        val deadCells = List(49) { idx ->
            val r = idx / 7
            val c = idx % 7
            CellContent.ColorPiece(palette[(r * 2 + c) % palette.size])
        }
        val deadBoard = BoardState(7, 7, deadCells)
        val params = EventParameters(selectedOfficialModeId = "pvp_standard", movesRemaining = 6)

        val first = RecommendationEngineV2.evaluate(deadBoard, GameMode.PVP_STANDARD, params)
        assertTrue(first is EvaluationResult.DeadBoard)
        val second = RecommendationEngineV2.evaluate(deadBoard, GameMode.PVP_STANDARD, params)
        assertEquals(first, second)

        // Best Turn Wins must NOT keep turn baseline when movesRemaining=6 (only 2..movesPerTurn from live source)
        val btwParamsHigh = EventParameters(
            selectedOfficialModeId = "best_turn_wins",
            movesRemaining = 6,
            movesSource = MoveSource.PIPS
        )
        val btwStrategy = StrategyProfileResolver.resolve(GameMode.BEST_TURN_WINS, btwParamsHigh)
        assertFalse(
            "At 6 moves remaining in Best Turn Wins, PvP opponent denial must stay active",
            RecommendationEngineV2.keepsTurnBaseline(btwStrategy, btwParamsHigh)
        )
        assertTrue(
            "At 2 moves remaining from live HUD in Best Turn Wins, baseline keeps turn",
            RecommendationEngineV2.keepsTurnBaseline(btwStrategy, btwParamsHigh.copy(movesRemaining = 2))
        )

        // Tricky Triples (movesPerTurn=3) keeps turn at movesRemaining=3 but drops at movesRemaining=6
        val tripleParams = EventParameters(
            selectedOfficialModeId = "tricky_triples",
            activeModifiers = setOf(ModifierId.TRICKY_TRIPLES),
            movesRemaining = 3,
            movesSource = MoveSource.PIPS
        )
        val tripleStrategy = StrategyProfileResolver.resolve(GameMode.PVP_DAILY, tripleParams)
        assertEquals(3, tripleStrategy.movesPerTurn)
        assertTrue(RecommendationEngineV2.keepsTurnBaseline(tripleStrategy, tripleParams))
        assertFalse(RecommendationEngineV2.keepsTurnBaseline(tripleStrategy, tripleParams.copy(movesRemaining = 6)))
    }

    @Test
    fun cascadeSimulator_coveredUncoversTileIntactAndCounterDecrementsBeforeClear() {
        val base = BoardState.fromTokens(
            5, 5,
            """
                R G Y P O
                B B O B Y
                G Y P O R
                O P R G Y
                Y O G P R
            """.trimIndent()
        )
            // Covered GREEN tile directly below the swapped BLUE match at (1,2)
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.GREEN, blocker = BlockerState(covered = true)))
            // Counter=2 PURPLE tile directly below the swapped match at (1,1)
            .withCell(2, 1, CellContent.ColorPiece(PieceColor.PURPLE, blocker = BlockerState(counter = 2)))

        // Covered tile cannot be swapped or matched directly
        val illegalCoveredSwap = MatchDetector.analyzeSwapLocal(base, CellCoord(2, 2), CellCoord(2, 1))
        assertNull(illegalCoveredSwap)

        // Swap (0,2)=Y and (1,2)=O? No: row 1 is B B O B Y -> swap (1,3)=B with (1,2)=O forms B B B at (1,0),(1,1),(1,2)!
        // Match touches (2,1) [counter=2] and (2,2) [covered=true] orthogonally!
        val swap = SwapPair(CellCoord(1, 3), CellCoord(1, 2))
        val sim = CascadeSimulator.simulateSwap(
            board = base,
            pair = swap,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )

        val postUncover = sim.finalBoard.cellAt(2, 2) as? CellContent.ColorPiece
        assertNotNull("Covered GREEN tile must remain on board uncovered", postUncover)
        assertEquals(PieceColor.GREEN, postUncover!!.color)
        assertFalse("covered blocker should now be false", postUncover.blocker.covered)

        val postCounter = sim.finalBoard.cellAt(2, 1) as? CellContent.ColorPiece
        assertNotNull("Counter=2 PURPLE tile must decrement to 1 and remain", postCounter)
        assertEquals(PieceColor.PURPLE, postCounter!!.color)
        assertEquals(1, postCounter.blocker.counter)
        assertEquals(2, sim.clearedBlockersCount)
    }

    @Test
    fun pairRecommender_setsIsIdealUnownedForConfiguredInventoryWhenFilteringOff() {
        val configuredBronzeOnly = UserInventoryProfile(
            isConfigured = true,
            trophyCount = 30_000,
            ownedBoosterIds = BoosterCatalog.allBoosters
                .filter { it.tier == BoosterTier.BRONZE }
                .map { it.id }
                .toSet()
        )
        val idealResults = PairRecommender.recommend(
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(selectedOfficialModeId = "pvp_standard"),
            inventory = configuredBronzeOnly,
            filterByInventory = false,
            maxResults = 3
        )
        assertEquals(3, idealResults.size)
        assertTrue(
            "Ideal mode on Bronze-only configured inventory should mark non-Bronze boosters as isIdealUnowned",
            idealResults.any { it.isIdealUnowned }
        )

        val ownedOnly = PairRecommender.recommend(
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(selectedOfficialModeId = "pvp_standard"),
            inventory = configuredBronzeOnly,
            filterByInventory = true,
            maxResults = 3
        )
        assertTrue(ownedOnly.all { !it.isIdealUnowned })
    }

    @Test
    fun overlayControlView_stopButtonStaysOutsideScrollRowAndRankSummaryTracksSelection() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val view = OverlayControlView(
            context = context,
            onDragMoved = { _, _ -> },
            onDragFinished = {},
            onStopRequested = {},
            onPanelToggled = {}
        )
        val barContainer = view.getChildAt(0) as LinearLayout
        val directChildren = (0 until barContainer.childCount).map { barContainer.getChildAt(it) }
        assertTrue(
            "barContainer should host a HorizontalScrollView for scrollable buttons",
            directChildren.any { it is HorizontalScrollView }
        )
        val fixedStop = directChildren.filterIsInstance<TextView>().firstOrNull { it.text == "Stop" }
        assertNotNull("Stop button must sit directly inside barContainer outside HorizontalScrollView", fixedStop)

        val m1 = sampleMove(1, CellCoord(0, 0), CellCoord(0, 1), 110)
        val m2 = sampleMove(2, CellCoord(2, 1), CellCoord(2, 2), 95)
        val eval = EvaluationResult.Recommendations(
            moves = listOf(m1, m2),
            timingAdvice = TimingAdvice("Pakai", "Test"),
            riskProfile = RiskProfile.BALANCED,
            elapsedMs = 4L
        )
        view.render(
            LiveCaptureState(
                isServiceRunning = true,
                isScorePanelExpanded = true,
                selectedRecommendationRank = 2,
                primaryRecommendation = m2,
                recommendations = listOf(m1, m2),
                lastEvaluation = eval
            ),
            LiveCaptureConfig()
        )
        val allTexts = collectTextViews(view).map { it.text.toString() }
        assertTrue(
            "Summary must reflect non-primary selection 'Pilihan #2'",
            allTexts.any { it.contains("Pilihan #2:") }
        )
    }

    @Test
    fun overlayMarkerView_rendersOutsideRoiAndEnforcesOpaquePillAlphaWhenBoardAlphaIsMinimum() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val w = 320
        val h = 480
        val marker = OverlayMarkerView(context)
        val board = solidBoard()
        val roi = NormalizedRoi(0.10f, 0.25f, 0.90f, 0.75f)
        val m1 = sampleMove(1, CellCoord(3, 3), CellCoord(3, 4), 120)
        val eval = EvaluationResult.Recommendations(
            moves = listOf(m1),
            timingAdvice = TimingAdvice("Aktifkan", "Target siap"),
            riskProfile = RiskProfile.BALANCED,
            elapsedMs = 5L
        )

        marker.syncDisplayBounds(w, h)
        marker.render(
            newState = LiveCaptureState(
                isServiceRunning = true,
                autoLoopState = AutoLoopState.SHOW_RECOMMENDATION,
                roiTrackingStatus = RoiTrackingStatus.LOCKED,
                roi = roi,
                lastCapturedBoard = board,
                effectiveParams = EventParameters(movesRemaining = 6),
                primaryRecommendation = m1,
                recommendations = listOf(m1),
                lastEvaluation = eval
            ),
            newConfig = LiveCaptureConfig(overlayMarkerAlpha = 0.30f)
        )
        marker.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        marker.layout(0, 0, w, h)

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.TRANSPARENT)
        marker.draw(Canvas(bmp))
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        val excludes = marker.lastExcludeRectsSnapshot()
        assertTrue("OverlayMarkerView should record drawn pill exclude rects", excludes.isNotEmpty())
        assertTrue(
            "Top move pill must be positioned outside/above board ROI top (${roi.top})",
            excludes.any { it.bottom <= roi.top + 0.02f }
        )
        assertTrue(
            "Bottom timing pill must be positioned outside/below board ROI bottom (${roi.bottom})",
            excludes.any { it.top >= roi.bottom - 0.02f }
        )
        val pillAlphaAtMinBoardAlpha = Color.alpha(marker.effectivePillColor(Color.argb(236, 9, 12, 17)))
        assertTrue(
            "Pill alpha ($pillAlphaAtMinBoardAlpha) must stay >= 217 (~0.85) even when board alpha is 0.30f",
            pillAlphaAtMinBoardAlpha >= 217
        )
        bmp.recycle()
    }
}
