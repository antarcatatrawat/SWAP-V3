package com.example

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayControlView
import com.example.engine.EvaluationResult
import com.example.engine.MoveRecommendation
import com.example.engine.SimulationResult
import com.example.engine.TimingAdvice
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.GameMode
import com.example.model.RiskProfile
import com.example.model.SwapPair
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FeatureSynergyTest {

    @After
    fun tearDown() {
        LiveCaptureSessionBus.updateState { LiveCaptureState() }
    }

    private fun collectTextViews(root: View): List<TextView> {
        val out = mutableListOf<TextView>()
        if (root is TextView) out += root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                out += collectTextViews(root.getChildAt(i))
            }
        }
        return out
    }

    private fun makeMove(rank: Int, from: CellCoord, to: CellCoord, points: Int): MoveRecommendation {
        val sim = SimulationResult(
            finalBoard = BoardState(rows = 7, cols = 7, cells = List(49) { CellContent.Empty }),
            directPoints = points,
            cappedCheckpointPoints = points,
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
            clearedCoords = setOf(from, to),
            cascadeEstimated = false,
            isSpecialComboSwap = false,
            guaranteedCascadeWaves = 1
        )
        return MoveRecommendation(
            rank = rank,
            swap = SwapPair(from, to),
            priorityTier = rank,
            utilityScore = points.toDouble(),
            riskProfile = RiskProfile.BALANCED,
            badgeTag = if (rank == 1) "Top" else "",
            reasons = listOf("Langkah uji peringkat $rank"),
            uncertainties = emptyList(),
            uncertainInputCells = 0,
            netMoveCost = 1,
            cascadeEstimated = false,
            isSpecialCombo = false,
            clearedCoords = setOf(from, to),
            pointsP25 = points.toDouble(),
            pointsEv = points.toDouble(),
            pointsP90 = points.toDouble(),
            chainDepthMean = 1.0,
            chainDepthP90 = 1.0,
            specialChainMean = 0.0,
            extraMoveChainEv = 0.0,
            deadBoardRisk = 0.0,
            chargeRange = 0..0,
            simulation = sim
        )
    }

    private fun makeEval(moves: List<MoveRecommendation>): EvaluationResult.Recommendations =
        EvaluationResult.Recommendations(
            moves = moves,
            timingAdvice = TimingAdvice(
                shortChip = "Tahan",
                detail = "Uji sinkronisasi"
            ),
            riskProfile = RiskProfile.BALANCED,
            elapsedMs = 4L
        )

    @Test
    fun overlayRankSwitcherSyncsBusAndPrimaryMoveWith48dpTargets() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val m1 = makeMove(1, CellCoord(0, 0), CellCoord(0, 1), 120)
        val m2 = makeMove(2, CellCoord(1, 0), CellCoord(1, 1), 95)
        val m3 = makeMove(3, CellCoord(2, 0), CellCoord(2, 1), 80)
        val eval = makeEval(listOf(m1, m2, m3))

        val initialState = LiveCaptureState(
            isServiceRunning = true,
            isScorePanelExpanded = true,
            activeOverlayTab = 0,
            lastEvaluation = eval,
            recommendations = eval.moves,
            primaryRecommendation = m1,
            selectedRecommendationRank = 1
        )
        LiveCaptureSessionBus.updateState { initialState }

        val view = OverlayControlView(
            context = context,
            onDragMoved = { _, _ -> },
            onDragFinished = {},
            onStopRequested = {},
            onPanelToggled = { LiveCaptureSessionBus.toggleScorePanel() }
        )
        val cfg = LiveCaptureConfig(mode = GameMode.SCORE_RALLY)
        view.render(initialState, cfg)

        val chip1 = collectTextViews(view).firstOrNull { it.text.toString() == "#1 • 120pt" }
        val chip2 = collectTextViews(view).firstOrNull { it.text.toString() == "#2 • 95pt" }
        val chip3 = collectTextViews(view).firstOrNull { it.text.toString() == "#3 • 80pt" }
        assertNotNull(chip1)
        assertNotNull(chip2)
        assertNotNull(chip3)
        assertEquals(View.VISIBLE, (chip1!!.parent as View).visibility)

        val density = context.resources.displayMetrics.density
        val minPx = (48 * density).toInt()
        assertTrue(chip1.minimumHeight >= minPx || chip1.minHeight >= minPx)
        assertTrue(chip2!!.minimumHeight >= minPx || chip2.minHeight >= minPx)
        assertTrue(chip3!!.minimumHeight >= minPx || chip3.minHeight >= minPx)

        // Tap #2 on the floating overlay
        chip2.performClick()
        val afterTap = LiveCaptureSessionBus.state.value
        assertEquals(2, afterTap.selectedRecommendationRank)
        assertEquals(m2.swap, afterTap.primaryRecommendation?.swap)

        // Re-render and verify summary updates to move #2
        view.render(afterTap, cfg)
        val updatedTexts = collectTextViews(view).map { it.text?.toString().orEmpty() }
        assertTrue(updatedTexts.any { it.contains("Langkah uji peringkat 2") })
    }

    @Test
    fun overlayRankSwitcherHidesWhenSingleMoveOrOpponentTurn() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val m1 = makeMove(1, CellCoord(0, 0), CellCoord(0, 1), 120)
        val m2 = makeMove(2, CellCoord(1, 0), CellCoord(1, 1), 95)

        val view = OverlayControlView(
            context = context,
            onDragMoved = { _, _ -> },
            onDragFinished = {},
            onStopRequested = {},
            onPanelToggled = {}
        )
        val cfg = LiveCaptureConfig(mode = GameMode.SCORE_RALLY)

        // Only 1 move -> rank row hidden
        view.render(
            LiveCaptureState(
                isServiceRunning = true,
                isScorePanelExpanded = true,
                activeOverlayTab = 0,
                lastEvaluation = makeEval(listOf(m1)),
                recommendations = listOf(m1),
                primaryRecommendation = m1
            ),
            cfg
        )
        val chip1Single = collectTextViews(view).firstOrNull { it.contentDescription?.toString()?.startsWith("Pilih rekomendasi peringkat 1") == true }
        assertNotNull(chip1Single)
        assertEquals(View.GONE, (chip1Single!!.parent as View).visibility)

        // 2 moves during opponent turn -> rank row hidden
        view.render(
            LiveCaptureState(
                isServiceRunning = true,
                isScorePanelExpanded = true,
                activeOverlayTab = 0,
                status = CaptureStatus.OPPONENT_TURN,
                lastEvaluation = makeEval(listOf(m1, m2)),
                recommendations = listOf(m1, m2),
                primaryRecommendation = m1
            ),
            cfg
        )
        assertEquals(View.GONE, (chip1Single.parent as View).visibility)
    }

    @Test
    fun selectRecommendationRankClampsOutOfRangeValues() {
        val m1 = makeMove(1, CellCoord(0, 0), CellCoord(0, 1), 120)
        val m2 = makeMove(2, CellCoord(1, 0), CellCoord(1, 1), 95)
        val m3 = makeMove(3, CellCoord(2, 0), CellCoord(2, 1), 80)
        val eval = makeEval(listOf(m1, m2, m3))

        LiveCaptureSessionBus.updateState {
            LiveCaptureState(
                isServiceRunning = true,
                lastEvaluation = eval,
                recommendations = eval.moves,
                primaryRecommendation = m1,
                selectedRecommendationRank = 1
            )
        }

        LiveCaptureSessionBus.selectRecommendationRank(0)
        assertEquals(1, LiveCaptureSessionBus.state.value.selectedRecommendationRank)
        assertEquals(m1.swap, LiveCaptureSessionBus.state.value.primaryRecommendation?.swap)

        LiveCaptureSessionBus.selectRecommendationRank(99)
        assertEquals(3, LiveCaptureSessionBus.state.value.selectedRecommendationRank)
        assertEquals(m3.swap, LiveCaptureSessionBus.state.value.primaryRecommendation?.swap)

        LiveCaptureSessionBus.selectRecommendationRank(2)
        assertEquals(2, LiveCaptureSessionBus.state.value.selectedRecommendationRank)
        assertEquals(m2.swap, LiveCaptureSessionBus.state.value.primaryRecommendation?.swap)
    }
}
