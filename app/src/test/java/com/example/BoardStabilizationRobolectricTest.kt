package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayControlView
import com.example.capture.OverlayMarkerView
import com.example.model.AutoLoopState
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.ColorBlindAssistOption
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.PieceColor
import com.example.vision.BoardSampler
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.NormalizedRoi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BoardStabilizationRobolectricTest {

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
    fun unpauseClearsStaleAdviceAndEntersStabilizing() {
        try {
            LiveCaptureSessionBus.updateState {
                it.copy(
                    isServiceRunning = true,
                    isPaused = true,
                    status = CaptureStatus.PAUSED,
                    forceRecalcTrigger = 0L,
                    primaryRecommendation = null
                )
            }
            LiveCaptureSessionBus.togglePaused()
            val resumed = LiveCaptureSessionBus.state.value
            assertFalse(resumed.isPaused)
            assertEquals(CaptureStatus.STABILIZING, resumed.status)
            assertNull(resumed.primaryRecommendation)
            assertTrue(resumed.recommendations.isEmpty())
            assertTrue(resumed.forceRecalcTrigger != 0L)
        } finally {
            LiveCaptureSessionBus.markServiceStopped(null)
        }
    }

    @Test
    fun updateStateIfCurrentCaptureEvaluationAcceptsNoiseOnlyBoardChange() {
        val base = BoardState(7, 7, List(49) { CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.90f) })
        val noisy = BoardState(7, 7, List(49) { CellContent.ColorPiece(PieceColor.BLUE, confidence = 0.82f, uncertainKind = it == 3) })
        val realChanged = base.withCell(0, 0, CellContent.ColorPiece(PieceColor.RED))
        try {
            LiveCaptureSessionBus.updateState {
                it.copy(isServiceRunning = true, lastCapturedBoard = noisy)
            }
            val accepted = LiveCaptureSessionBus.updateStateIfCurrentCaptureEvaluation(
                evaluationBoardSignature = base.structuralSignature(),
                stopHandled = false
            ) { it.copy(statusLine = "Diterima") }
            assertTrue("Noise-only confidence/uncertainKind change must still accept evaluation", accepted)

            LiveCaptureSessionBus.updateState { it.copy(lastCapturedBoard = realChanged) }
            val rejected = LiveCaptureSessionBus.updateStateIfCurrentCaptureEvaluation(
                evaluationBoardSignature = base.structuralSignature(),
                stopHandled = false
            ) { it.copy(statusLine = "Seharusnya ditolak") }
            assertFalse("Real structural board change must reject stale evaluation", rejected)
        } finally {
            LiveCaptureSessionBus.markServiceStopped(null)
        }
    }

    @Test
    fun overlayControlViewShowsTruthfulStatusWhileStabilizingAndOverlayMarkerStaysHidden() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val control = OverlayControlView(
            context = context,
            onDragMoved = { _, _ -> },
            onDragFinished = {},
            onStopRequested = {},
            onPanelToggled = {}
        )
        val stabilizingState = LiveCaptureState(
            isServiceRunning = true,
            status = CaptureStatus.STABILIZING,
            autoLoopState = AutoLoopState.WAIT_BOARD_CHANGE,
            isScorePanelExpanded = true,
            activeOverlayTab = 0,
            statusLine = "Animasi papan berlangsung — menunggu stabil...",
            effectiveParams = EventParameters(movesRemaining = 6)
        )
        val cfg = LiveCaptureConfig(mode = GameMode.SCORE_RALLY)
        control.render(stabilizingState, cfg)
        val texts = collectTextViews(control).map { it.text?.toString().orEmpty() }
        assertTrue(texts.any { it.contains("Animasi papan berlangsung") && !it.contains("Pilihan Utama:") })

        // Verify OverlayMarkerView stays hard-hidden and syncDisplayBounds runs safely
        val marker = OverlayMarkerView(context)
        marker.layout(0, 0, 720, 1280)
        marker.syncDisplayBounds(720, 1280)
        marker.render(stabilizingState, cfg)
        val bitmap = Bitmap.createBitmap(720, 1280, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        marker.draw(canvas)
        assertEquals("STABILIZING must leave overlay canvas fully transparent", 0, bitmap.getPixel(360, 640))
        bitmap.recycle()
    }

    @Test
    fun boardSamplerHighMarginTileMatchesEffectiveThresholdWithoutFalseUncertain() {
        val w = 140
        val h = 140
        // Slightly darker crimson red matching high-margin prototype distance (~0.60..0.64 confidence range)
        val pixels = IntArray(w * h) { 0xFFB82424.toInt() }
        val res = BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = NormalizedRoi(0f, 0f, 1f, 1f),
            rows = 7,
            cols = 7,
            activePalette = PieceColor.PALETTE_6,
            normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            assistPrototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
            assistOption = ColorBlindAssistOption.OFF,
            currentProfile = ColorProfileKind.NORMAL,
            enableSpecialDetector = false
        )
        assertTrue(res.board.unknownRatio() == 0f)
        val first = res.board.cellAt(0, 0) as CellContent.ColorPiece
        assertEquals(PieceColor.RED, first.color)
        assertFalse("Clear high-margin red piece must not oscillate as uncertain", first.uncertainKind)
    }
}
