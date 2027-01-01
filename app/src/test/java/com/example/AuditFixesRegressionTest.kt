package com.example

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureService
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayMarkerView
import com.example.engine.BoosterTargetRecommendation
import com.example.engine.BoosterTargetType
import com.example.engine.EvaluationResult
import com.example.model.AutoLoopState
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.QuickPreset
import com.example.model.SpecialType
import com.example.ui.SoloAdvisorViewModel
import com.example.vision.CalibrationResult
import com.example.vision.NormalizedRoi
import com.example.vision.RoiTracker
import com.example.vision.RoiTrackingStatus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuditFixesRegressionTest {

    @Before
    @After
    fun resetBus() {
        LiveCaptureSessionBus.markServiceStopped(null)
    }

    @Test
    fun liveCaptureService_retriesForegroundPromotionOnlyWhenNotYetStarted() {
        assertTrue(LiveCaptureService.shouldRetryForegroundPromotion(fgStarted = false))
        assertFalse(LiveCaptureService.shouldRetryForegroundPromotion(fgStarted = true))
    }

    @Test
    fun overlayMarkerView_cellCrossDiamondStaysOutsideCenterAndPublishesExcludeRect() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val w = 420
        val h = 700
        val roi = NormalizedRoi(0.10f, 0.20f, 0.90f, 0.80f)
        val board = BoardState(7, 7, List(49) { CellContent.ColorPiece(PieceColor.BLUE) })
        val marker = OverlayMarkerView(context)
        marker.syncDisplayBounds(w, h, preferCapturedBounds = true)
        marker.render(
            newState = LiveCaptureState(
                isServiceRunning = true,
                autoLoopState = AutoLoopState.SHOW_RECOMMENDATION,
                roiTrackingStatus = RoiTrackingStatus.LOCKED,
                roi = roi,
                lastCapturedBoard = board,
                effectiveParams = EventParameters(isBoosterReady = true),
                lastEvaluation = EvaluationResult.DeadBoard(
                    boosterTarget = BoosterTargetRecommendation(
                        boosterId = "laser_beam",
                        boosterShortName = "Laser",
                        targetType = BoosterTargetType.CELL_CROSS,
                        readinessScore = 90,
                        readinessThreshold = 55,
                        isReadyToActivate = true,
                        shortLabel = "Laser D4",
                        detailReason = "Baris & kolom",
                        targetRow = 3,
                        targetCol = 3,
                        targetCells = listOf(CellCoord(3, 3))
                    )
                )
            ),
            newConfig = LiveCaptureConfig(rows = 7, cols = 7, showBoosterTargetOverlay = true)
        )
        marker.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        marker.layout(0, 0, w, h)

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.RED)
        marker.draw(Canvas(bmp))

        val roiL = roi.left * w
        val roiT = roi.top * h
        val cellW = (roi.right - roi.left) * w / 7f
        val cellH = (roi.bottom - roi.top) * h / 7f
        val cx = (roiL + 3.5f * cellW).toInt()
        val cy = (roiT + 3.5f * cellH).toInt()
        assertEquals(
            "CELL_CROSS center pixel must remain clear for BoardSampler",
            Color.RED,
            bmp.getPixel(cx, cy)
        )

        val cornerXNorm = (roiL + 3.86f * cellW) / w
        val cornerYNorm = (roiT + 3.14f * cellH) / h
        val excludes = marker.lastExcludeRectsSnapshot()
        assertTrue(
            "CELL_CROSS corner diamond must publish an exclude rect covering ($cornerXNorm, $cornerYNorm), got $excludes",
            excludes.any { r ->
                cornerXNorm in r.left..r.right && cornerYNorm in r.top..r.bottom
            }
        )
    }

    @Test
    fun overlayMarkerView_preferCapturedBoundsResistsDisplayOverwriteUntilCleared() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val capturedW = 600
        val capturedH = 900
        val marker = OverlayMarkerView(context)
        val roi = NormalizedRoi(0.10f, 0.20f, 0.90f, 0.80f)
        val board = BoardState(7, 7, List(49) { CellContent.ColorPiece(PieceColor.GREEN) })

        marker.syncDisplayBounds(capturedW, capturedH, preferCapturedBounds = true)
        marker.refreshDisplayBounds() // must not overwrite while captured bounds mode is active
        marker.render(
            newState = LiveCaptureState(
                isServiceRunning = true,
                autoLoopState = AutoLoopState.SHOW_RECOMMENDATION,
                roiTrackingStatus = RoiTrackingStatus.LOCKED,
                roi = roi,
                lastCapturedBoard = board,
                effectiveParams = EventParameters(isBoosterReady = true),
                lastEvaluation = EvaluationResult.DeadBoard(
                    boosterTarget = BoosterTargetRecommendation(
                        boosterId = "laser_beam",
                        boosterShortName = "Laser",
                        targetType = BoosterTargetType.CELL_CROSS,
                        readinessScore = 90,
                        readinessThreshold = 55,
                        isReadyToActivate = true,
                        shortLabel = "Laser",
                        detailReason = "Test",
                        targetRow = 0,
                        targetCol = 6,
                        targetCells = listOf(CellCoord(0, 6))
                    )
                )
            ),
            newConfig = LiveCaptureConfig(rows = 7, cols = 7, showBoosterTargetOverlay = true)
        )
        marker.measure(
            View.MeasureSpec.makeMeasureSpec(capturedW, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(capturedH, View.MeasureSpec.EXACTLY)
        )
        marker.layout(0, 0, capturedW, capturedH)

        val bmp = Bitmap.createBitmap(capturedW, capturedH, Bitmap.Config.ARGB_8888)
        marker.draw(Canvas(bmp))

        val expectedNormX = roi.left + (6.86f / 7f) * (roi.right - roi.left)
        val expectedNormY = roi.top + (0.14f / 7f) * (roi.bottom - roi.top)
        val excludes = marker.lastExcludeRectsSnapshot()
        assertTrue(
            "Captured bounds (600x900) must stay active across refreshDisplayBounds(); excludes=$excludes",
            excludes.any { r -> expectedNormX in r.left..r.right && expectedNormY in r.top..r.bottom }
        )

        marker.clearCapturedBounds()
        // Re-drawing after clearing should safely fall back to physical display metrics without throwing
        marker.draw(Canvas(bmp))
    }

    @Test
    fun roiTracker_unifiesGridBoundsToSixThroughNine() {
        val roi = NormalizedRoi(0.08f, 0.18f, 0.92f, 0.72f)
        val tracker = RoiTracker(initialRoi = roi, initialRows = 5, initialCols = 11)
        val manual = tracker.observe(
            result = CalibrationResult(false, null, reason = "test"),
            autoEnabled = false,
            nowMs = 1_000L
        )
        assertEquals(RoiTracker.MIN_GRID_DIM, manual.rows)
        assertEquals(RoiTracker.MAX_GRID_DIM, manual.cols)

        tracker.syncManualRoi(roi, rows = 4, cols = 12)
        val afterSync = tracker.observe(
            result = CalibrationResult(false, null, reason = "test"),
            autoEnabled = false,
            nowMs = 2_000L
        )
        assertEquals(RoiTracker.MIN_GRID_DIM, afterSync.rows)
        assertEquals(RoiTracker.MAX_GRID_DIM, afterSync.cols)

        val clampedObserve = tracker.observe(
            result = CalibrationResult(true, roi, estimatedRows = 6, estimatedCols = 6, confidence = 90, reason = "ok"),
            autoEnabled = true,
            nowMs = 3_000L,
            expectedRows = 6,
            expectedCols = 6
        )
        assertEquals(6, clampedObserve.rows)
        assertEquals(6, clampedObserve.cols)
    }

    @Test
    fun quickPresetJsonCodec_roundTripsExtendedFieldsAndHandlesLegacyJson() {
        val preset = QuickPreset(
            id = "usr_ext",
            label = "Hot Super",
            officialModeId = "super_sized",
            boosterId = "laser_beam",
            perk1Id = "star_maker",
            perk2Id = "mini_cleaver",
            gridDim = 8,
            modifiers = setOf(ModifierId.SUPER_SIZED, ModifierId.RED_ALERT),
            hotColor = PieceColor.YELLOW,
            totalRounds = 7
        )
        val encoded = CalibrationJsonCodec.encode(CalibrationSnapshot(quickPresets = listOf(preset)))
        val decoded = CalibrationJsonCodec.decode(encoded)!!
        assertEquals(1, decoded.quickPresets.size)
        val rt = decoded.quickPresets.first()
        assertEquals(preset.modifiers, rt.modifiers)
        assertEquals(PieceColor.YELLOW, rt.hotColor)
        assertEquals(7, rt.totalRounds)

        val legacyJson = """
            {"version":3,"quickPresets":[{"id":"old_1","label":"Legacy","modeId":"five_colors","boosterId":null,"perk1Id":null,"perk2Id":null,"gridDim":7}]}
        """.trimIndent()
        val legacyDecoded = CalibrationJsonCodec.decode(legacyJson)!!
        val oldPreset = legacyDecoded.quickPresets.first()
        assertEquals(emptySet<ModifierId>(), oldPreset.modifiers)
        assertNull(oldPreset.hotColor)
        assertNull(oldPreset.totalRounds)
    }

    @Test
    fun manualBoardEditor_attachesBlockerStateToPaintedColorAndSpecialCells() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = SoloAdvisorViewModel(app)
        vm.setManualBrushColor(PieceColor.PURPLE)
        vm.toggleManualBrushBlocker("frozen")
        vm.toggleManualBrushBlocker("counter")
        vm.paintManualCell(CellCoord(0, 0))

        val colorCell = vm.uiState.value.manualBoard.cellAt(CellCoord(0, 0)) as CellContent.ColorPiece
        assertEquals(PieceColor.PURPLE, colorCell.color)
        assertEquals(BlockerState(frozen = true, counter = 1), colorCell.blocker)

        vm.setManualBrushSpecial(SpecialType.CRYSTAL)
        vm.toggleManualBrushBlocker("locked")
        vm.paintManualCell(CellCoord(0, 1))
        val specialCell = vm.uiState.value.manualBoard.cellAt(CellCoord(0, 1)) as CellContent.SpecialPiece
        assertEquals(SpecialType.CRYSTAL, specialCell.type)
        assertEquals(BlockerState(frozen = true, locked = true, counter = 1), specialCell.blocker)

        vm.toggleManualBrushBlocker("clear")
        vm.paintManualCell(CellCoord(0, 2))
        val cleanSpecial = vm.uiState.value.manualBoard.cellAt(CellCoord(0, 2)) as CellContent.SpecialPiece
        assertTrue(cleanSpecial.blocker.isNone)
    }
}
