package com.example

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureService
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayControlView
import com.example.capture.OverlayMarkerView
import com.example.engine.BoosterTargetRecommendation
import com.example.engine.BoosterTargetType
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.PieceColor
import com.example.vision.HudOcrReader
import com.example.vision.NormalizedRoi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuditRobolectricRemediationTest {

    @Before
    @After
    fun resetBus() {
        LiveCaptureSessionBus.markServiceStopped(null)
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
    fun overlayControlView_fits320dpWidthAt125ScaleAndKeeps48dpTouchTargets() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val metrics = context.resources.displayMetrics
        val origW = metrics.widthPixels
        metrics.widthPixels = (320 * metrics.density).toInt().coerceAtLeast(320)
        try {
            val view = OverlayControlView(
                context = context,
                onDragMoved = { _, _ -> },
                onDragFinished = {},
                onStopRequested = {},
                onPanelToggled = {}
            )
            view.render(
                LiveCaptureState(isServiceRunning = true),
                LiveCaptureConfig(mode = GameMode.SCORE_RALLY, overlayBarScale = 1.25f)
            )
            val specW = View.MeasureSpec.makeMeasureSpec(metrics.widthPixels * 2, View.MeasureSpec.AT_MOST)
            val specH = View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.AT_MOST)
            view.measure(specW, specH)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)

            assertTrue(
                "Overlay bar width (${view.measuredWidth}) must stay within 320dp screen width (${metrics.widthPixels})",
                view.measuredWidth <= metrics.widthPixels
            )
            val minPx = (48 * metrics.density).toInt()
            val clickables = collectTextViews(view).filter { it.hasOnClickListeners() }
            assertTrue(clickables.isNotEmpty())
            assertTrue(clickables.all { it.minimumHeight >= minPx || it.minHeight >= minPx })
        } finally {
            metrics.widthPixels = origW
        }
    }

    @Test
    fun overlayMarkerView_boosterTargetDrawsPerimeterWithoutFillingCellCenter() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val w = 280
        val h = 420
        val marker = OverlayMarkerView(context)
        val board = BoardState(7, 7, List(49) { CellContent.ColorPiece(PieceColor.RED) })
        val roi = NormalizedRoi(0.10f, 0.20f, 0.90f, 0.80f)

        val targets = listOf(
            BoosterTargetRecommendation(
                boosterId = "laser_beam",
                boosterShortName = "Laser",
                targetType = BoosterTargetType.CELL_CROSS,
                readinessScore = 85,
                readinessThreshold = 55,
                isReadyToActivate = true,
                shortLabel = "Laser D4",
                detailReason = "Baris & kolom",
                targetCells = listOf(CellCoord(3, 3))
            ),
            BoosterTargetRecommendation(
                boosterId = "row_sweep",
                boosterShortName = "Row",
                targetType = BoosterTargetType.ROW,
                readinessScore = 85,
                readinessThreshold = 55,
                isReadyToActivate = true,
                shortLabel = "Baris 3",
                detailReason = "Baris",
                targetRow = 2
            ),
            BoosterTargetRecommendation(
                boosterId = "col_sweep",
                boosterShortName = "Col",
                targetType = BoosterTargetType.COL,
                readinessScore = 85,
                readinessThreshold = 55,
                isReadyToActivate = true,
                shortLabel = "Kolom E",
                detailReason = "Kolom",
                targetCol = 4
            )
        )

        for (target in targets) {
            marker.render(
                newState = LiveCaptureState(
                    isServiceRunning = true,
                    roi = roi,
                    lastCapturedBoard = board,
                    effectiveParams = EventParameters(isBoosterReady = true),
                    lastEvaluation = com.example.engine.EvaluationResult.DeadBoard(boosterTarget = target)
                ),
                newConfig = LiveCaptureConfig(rows = 7, cols = 7, showBoosterTargetOverlay = true)
            )
            marker.measure(
                View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
            )
            marker.layout(0, 0, w, h)

            val outBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            outBmp.eraseColor(Color.RED)
            marker.draw(Canvas(outBmp))

            val cellW = (roi.right - roi.left) * w / 7f
            val cellH = (roi.bottom - roi.top) * h / 7f
            val checkR = target.targetRow ?: target.targetCells.firstOrNull()?.row ?: 0
            val checkC = target.targetCol ?: target.targetCells.firstOrNull()?.col ?: 0
            // Check off-center point along the highlighted row/col (avoiding targetCoord's own small center icon)
            val offCol = if (checkC == 0) 1 else 0
            val sampleX = (roi.left * w + (offCol + 0.5f) * cellW).toInt()
            val sampleY = (roi.top * h + (checkR + 0.5f) * cellH).toInt()
            assertEquals(
                "Booster perimeter overlay must NOT tint interior cell center (${target.targetType})",
                Color.RED,
                outBmp.getPixel(sampleX, sampleY)
            )
            outBmp.recycle()
        }
    }

    @Test
    fun hudOcrReader_closeBeforeOrAfterEmptyReadIsSafe() = runBlocking {
        val reader = HudOcrReader()
        val emptyBmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        emptyBmp.recycle()
        val bundle = try {
            reader.readHudBundle(emptyBmp, NormalizedRoi.DEFAULT_PORTRAIT, isPvP = true, isHpMode = false, readLoadoutBand = false)
        } catch (ce: CancellationException) {
            throw ce
        }
        assertTrue(bundle.snapshot.isEmpty())
        reader.close()
        // Calling close twice is idempotent
        reader.close()
    }

    @Test
    fun manifestAndActionStopFollowSecurityHardeningAndAppIdPrefix() {
        assertTrue(LiveCaptureService.ACTION_STOP.startsWith("com.aistudio.soloadvisor.kqvxmt."))
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        assertEquals(0, pkgInfo.applicationInfo!!.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertFalse("INTERNET must stay removed", "android.permission.INTERNET" in perms)
        assertFalse("ACCESS_NETWORK_STATE must stay removed", "android.permission.ACCESS_NETWORK_STATE" in perms)
    }
}
