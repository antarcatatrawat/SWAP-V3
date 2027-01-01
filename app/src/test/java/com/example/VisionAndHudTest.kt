package com.example

import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.ColorBlindAssistOption
import com.example.model.HudLocks
import com.example.model.PieceColor
import com.example.model.UserInventoryProfile
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.HudOcrParser
import com.example.vision.HudOcrSmoother
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.BoardSampler
import com.example.vision.HudOcrReader
import com.example.vision.HudVisualScanner
import com.example.vision.OnlineCalibrator
import com.example.vision.PipReader
import com.example.vision.PipReading
import com.example.vision.PipStabilityTracker
import com.example.capture.BoardStabilityTracker
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.isCaptureEvaluationCurrent
import com.example.model.BoardState
import com.example.model.CellContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisionAndHudTest {

    @Test
    fun staleOrStoppedCaptureEvaluationIsRejected() {
        val signature = 472901L
        assertTrue(isCaptureEvaluationCurrent(signature, signature, serviceRunning = true, stopHandled = false))
        assertTrue(!isCaptureEvaluationCurrent(signature, signature + 1, serviceRunning = true, stopHandled = false))
        assertTrue(!isCaptureEvaluationCurrent(signature, null, serviceRunning = true, stopHandled = false))
        assertTrue(!isCaptureEvaluationCurrent(signature, signature, serviceRunning = false, stopHandled = false))
        assertTrue(!isCaptureEvaluationCurrent(signature, signature, serviceRunning = true, stopHandled = true))
    }

    @Test
    fun hsvClassifierHandlesDualProfilesAndWhite() {
        val normalRed = HsvClassifier.classify(
            hsv = HsvColor(5f, 0.80f, 0.88f),
            activePalette = PieceColor.PALETTE_7,
            prototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        )
        assertEquals(PieceColor.RED, normalRed.color)

        val whitePiece = HsvClassifier.classify(
            hsv = HsvColor(120f, 0.06f, 0.94f),
            activePalette = PieceColor.PALETTE_7,
            prototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        )
        assertEquals(PieceColor.WHITE, whitePiece.color)

        val assistGreen = HsvClassifier.classify(
            hsv = HsvColor(162f, 0.86f, 0.66f),
            activePalette = PieceColor.PALETTE_6,
            prototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
        )
        assertEquals(PieceColor.GREEN, assistGreen.color)
    }

    @Test
    fun onlineCalibratorCapsDriftAndIsolatesProfiles() {
        val cal = OnlineCalibrator()
        val beforeAssist = cal.assistPrototypes().getValue(PieceColor.RED)
        // Attempt extreme blue hue drift on RED
        cal.learnFromUserCorrection(ColorProfileKind.NORMAL, PieceColor.RED, HsvColor(210f, 0.9f, 0.9f))
        val afterNormal = cal.normalPrototypes().getValue(PieceColor.RED)
        val afterAssist = cal.assistPrototypes().getValue(PieceColor.RED)

        // Assist profile untouched
        assertEquals(beforeAssist.h, afterAssist.h, 1e-4f)
        // Normal RED stays within drift cap from default anchor
        assertTrue(HsvClassifier.circularHueDist(afterNormal.h, HsvClassifier.DEFAULT_NORMAL_PROTOTYPES.getValue(PieceColor.RED).h) <= 32.1f)
    }

    @Test
    fun pipStabilityTrackerHandlesAntiFlickerAndUpwardReset() {
        val tracker = PipStabilityTracker()
        val r7 = PipReading(filledCount = 7, totalSlots = 8, confidence = 0.9f, slotFilled = List(8) { it < 7 })
        val first = tracker.observe(r7, manualLocked = false)
        assertNull(first.acceptedCount)
        val second = tracker.observe(r7, manualLocked = false)
        assertEquals(7, second.acceptedCount)

        // Upward reset (+3 Mutation Lab or Score Rally refill) accepted after 2 stable frames
        val r8 = PipReading(filledCount = 8, totalSlots = 8, confidence = 0.9f, slotFilled = List(8) { true })
        tracker.observe(r8, manualLocked = false)
        val resetResult = tracker.observe(r8, manualLocked = false)
        assertEquals(8, resetResult.acceptedCount)
        assertTrue(resetResult.upwardResetDetected)

        // Manual lock blocks overwrite
        val r2 = PipReading(filledCount = 2, totalSlots = 8, confidence = 0.95f, slotFilled = List(8) { it < 2 })
        tracker.observe(r2, manualLocked = true)
        val locked = tracker.observe(r2, manualLocked = true)
        assertEquals(8, locked.acceptedCount)
    }

    @Test
    fun pipReaderReadsSynthesizedGoldStrip() {
        val w = 200
        val h = 100
        val pixels = IntArray(w * h) { 0xFF101018.toInt() }
        val strip = NormalizedPipStrip(0.15f, 0.50f, 0.85f, 0.50f, totalSlots = 5, dotRadiusFrac = 0.03f)
        // Paint first 3 dots bright gold (#FFD000), leave last 2 dark
        for (i in 0 until 3) {
            val (fx, fy) = strip.dotCenter(i)
            val cx = (fx * w).toInt()
            val cy = (fy * h).toInt()
            for (dy in -6..6) {
                for (dx in -6..6) {
                    val x = (cx + dx).coerceIn(0, w - 1)
                    val y = (cy + dy).coerceIn(0, h - 1)
                    pixels[y * w + x] = 0xFFFFD000.toInt()
                }
            }
        }
        val reading = PipReader.readStrip(pixels, w, h, strip)
        assertEquals(3, reading.filledCount)
        assertEquals(5, reading.totalSlots)
    }

    @Test
    fun hudOcrParserSupportsMultiLocaleAndLocks() {
        val parsed = HudOcrParser.parse("1.250/2.000  0:42  Round 2/5  4 moves left")
        assertEquals(1250, parsed.currentScore)
        assertEquals(2000, parsed.targetScore)
        assertEquals(42, parsed.timerSeconds)
        assertEquals(2, parsed.currentRound)
        assertEquals(5, parsed.totalRounds)
        assertEquals(4, parsed.movesRemaining)

        val smoother = HudOcrSmoother()
        smoother.smooth(parsed, HudLocks(scoreLocked = true), pipsActive = true)
        val smoothed = smoother.smooth(parsed, HudLocks(scoreLocked = true), pipsActive = true)
        assertNull(smoothed.currentScore) // locked
        assertNull(smoothed.movesRemaining) // pips take priority
        assertEquals(2000, smoothed.targetScore)
    }

    @Test
    fun calibrationJsonCodecRoundTripsCleanly() {
        val orig = CalibrationSnapshot(
            roiPortrait = NormalizedRoi(0.05f, 0.24f, 0.95f, 0.78f),
            pipStrip = NormalizedPipStrip(0.12f, 0.18f, 0.88f, 0.18f, 8, 0.02f),
            assistOption = ColorBlindAssistOption.ON,
            inventory = UserInventoryProfile(
                isConfigured = true,
                trophyCount = 12_500,
                ownedBoosterIds = setOf("rocket", "ufo"),
                shieldActive = true,
                stakesMultiplier = 3
            ),
            fairPlayAcknowledged = true
        )
        val encoded = CalibrationJsonCodec.encode(orig)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(ColorBlindAssistOption.ON, decoded!!.assistOption)
        assertEquals(12_500, decoded.inventory.trophyCount)
        assertTrue(decoded.inventory.shieldActive)
        assertEquals(3, decoded.inventory.stakesMultiplier)
        assertEquals(8, decoded.pipStrip?.totalSlots)
        assertTrue(decoded.fairPlayAcknowledged)
    }

    @Test
    fun colorBlindAssistWithSymbolStillRecognizesBaseColor() {
        // Red piece: 0xFFDC2626 (Vivid Red). White symbol: 0xFFFFFFFF (Pure White)
        // A cell with 8 red pixels and 4 white symbol pixels
        val redPx = 0xFFDC2626.toInt()
        val whitePx = 0xFFFFFFFF.toInt()
        val mixedPixels = listOf(redPx, redPx, redPx, redPx, redPx, redPx, redPx, redPx, whitePx, whitePx, whitePx, whitePx)
        val med = HsvClassifier.medianHsv(mixedPixels)
        val res = HsvClassifier.classify(
            hsv = med,
            activePalette = PieceColor.PALETTE_6,
            prototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
        )
        assertEquals(PieceColor.RED, res.color)
        assertTrue("Confidence must be solid for color-blind piece", res.confidence >= 0.58f)
    }

    @Test
    fun boardStabilityTrackerShimmerTolerant() {
        val tracker = BoardStabilityTracker()
        val baseCells = List(49) { CellContent.ColorPiece(PieceColor.BLUE) }
        val board1 = BoardState(7, 7, baseCells)

        // Frame 1
        val d1 = tracker.observeFrame(board1, isVeryDarkFrame = false, detectedProfile = ColorProfileKind.NORMAL, profileMargin = 0f)
        org.junit.Assert.assertFalse("1st frame not yet stable", d1.isStable)

        // Frame 2 has 2 cells slightly changed due to animation/shimmer
        val modCells = baseCells.toMutableList()
        modCells[0] = CellContent.ColorPiece(PieceColor.RED)
        modCells[1] = CellContent.ColorPiece(PieceColor.YELLOW)
        val board2 = BoardState(7, 7, modCells)

        val d2 = tracker.observeFrame(board2, isVeryDarkFrame = false, detectedProfile = ColorProfileKind.NORMAL, profileMargin = 0f)
        org.junit.Assert.assertFalse("Single altered frame must not emit without repeat verification", d2.isStable)
        val d3 = tracker.observeFrame(board2, isVeryDarkFrame = false, detectedProfile = ColorProfileKind.NORMAL, profileMargin = 0f)
        assertTrue("Repeated altered board stabilizes cleanly", d3.isStable)
    }

    @Test
    fun instantScanTriggersImmediateRecalc() {
        val triggerBefore = LiveCaptureSessionBus.state.value.forceRecalcTrigger
        LiveCaptureSessionBus.forceInstantScan()
        val triggerAfter = LiveCaptureSessionBus.state.value.forceRecalcTrigger
        assertTrue("Instant scan must update forceRecalcTrigger", triggerAfter > triggerBefore)
    }

    @Test
    fun hudOcrParserPreservesScoreOverTargetCheckpointWhileRejectingBoosterBars() {
        val crossed = HudOcrParser.parse("650/600  5/7  0:25")
        assertEquals(650, crossed.currentScore)
        assertEquals(600, crossed.targetScore)
        assertEquals(25, crossed.timerSeconds)

        val boosterOnly = HudOcrParser.parse("6/7")
        assertNull(boosterOnly.currentScore)
        assertNull(boosterOnly.targetScore)

        val charge = HudOcrParser.parseBoosterCharge("4/7")
        assertNotNull(charge)
        assertEquals(4, charge?.current)
        assertEquals(7, charge?.target)
        assertTrue(charge?.isReady == false)

        val readyCharge = HudOcrParser.parseBoosterCharge("7/7")
        assertNotNull(readyCharge)
        assertTrue(readyCharge?.isReady == true)
    }

    @Test
    fun hudVisualScannerDetectsOxygenBarDualCardsOpponentTurnAndBottomTray() {
        val w = 200
        val h = 400
        val pixels = IntArray(w * h) { 0xFF10141C.toInt() }
        val roi = NormalizedRoi(0.05f, 0.24f, 0.95f, 0.74f)

        // Paint left HUD card moderate & right HUD card glowing bright gold (opponent turn)
        for (y in 24 until 75) {
            for (x in 16 until 65) {
                pixels[y * w + x] = 0xFF2E5C9A.toInt()
            }
            for (x in 135 until 184) {
                pixels[y * w + x] = 0xFFFFD84A.toInt()
            }
        }
        // Paint bottom tray: booster ready gold/cyan bar (x=0.12..0.46, y=0.78..0.94), perk1 vibrant, perk2 grey/dim
        for (y in 312 until 376) {
            for (x in 24 until 92) {
                pixels[y * w + x] = if (y in 332..374) 0xFF38D4FF.toInt() else 0xFFFFD000.toInt()
            }
            for (x in 110 until 142) {
                pixels[y * w + x] = 0xFF9B59B6.toInt() // lit Perk 1
            }
            for (x in 152 until 184) {
                pixels[y * w + x] = 0xFF3A3F47.toInt() // dimmed/used Perk 2
            }
        }
        val scan = com.example.vision.HudVisualScanner.scan(pixels, w, h, roi)
        assertTrue(scan.hasDualScoreCards)
        assertTrue(scan.isOpponentTurnVisual)
        assertTrue(scan.hasBottomTrayVisible)
        assertTrue(scan.visualBoosterReady)
        assertEquals(true, scan.perk1Available)
        assertEquals(false, scan.perk2Available)

        // Paint wide cyan Oxygen bar in top HUD
        val oxyPixels = IntArray(w * h) { 0xFF10141C.toInt() }
        for (y in 30 until 65) {
            for (x in 35 until 165) {
                oxyPixels[y * w + x] = 0xFF00E5FF.toInt()
            }
        }
        val oxyScan = com.example.vision.HudVisualScanner.scan(oxyPixels, w, h, roi)
        assertTrue(oxyScan.hasOxygenBar)
    }

    @Test
    fun hudVisualScannerExcludesOverlayPillsFromOpponentTurnAndTray() {
        val w = 200
        val h = 400
        val pixels = IntArray(w * h) { 0xFF10141C.toInt() }
        val roi = NormalizedRoi(0.05f, 0.24f, 0.95f, 0.74f)

        // Left HUD has normal calm blue score card; Right HUD has calm dim card PLUS a bright gold overlay pill inside pill1Rect
        for (y in 24 until 75) {
            for (x in 16 until 65) {
                pixels[y * w + x] = 0xFF2E5C9A.toInt()
            }
            for (x in 135 until 184) {
                pixels[y * w + x] = 0xFF2E5C9A.toInt()
            }
        }
        val rightPillRect = NormalizedRoi(0.66f, 0.05f, 0.93f, 0.20f)
        for (y in (rightPillRect.top * h).toInt() until (rightPillRect.bottom * h).toInt()) {
            for (x in (rightPillRect.left * w).toInt() until (rightPillRect.right * w).toInt()) {
                pixels[y * w + x] = 0xFFFFD84A.toInt()
            }
        }

        // Bottom tray has a glowing overlay booster-advice pill covering the bottom booster charge bar
        val bottomPillRect = NormalizedRoi(0.11f, 0.77f, 0.47f, 0.95f)
        for (y in (bottomPillRect.top * h).toInt() until (bottomPillRect.bottom * h).toInt()) {
            for (x in (bottomPillRect.left * w).toInt() until (bottomPillRect.right * w).toInt()) {
                pixels[y * w + x] = 0xFF38D4FF.toInt()
            }
        }

        val polluted = HudVisualScanner.scan(pixels, w, h, roi)
        assertTrue(polluted.isOpponentTurnVisual || polluted.visualBoosterReady)

        val isolated = HudVisualScanner.scan(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = roi,
            excludeRects = listOf(rightPillRect, bottomPillRect)
        )
        assertFalse("Overlay pill on right HUD must not trigger false opponent turn", isolated.isOpponentTurnVisual)
        assertFalse("Overlay pill on bottom tray must not trigger false booster-ready", isolated.visualBoosterReady)
    }

    @Test
    fun hudOcrReaderComputesCropMaskRectsAndFiltersExcludedBoxes() {
        val fullW = 1000
        val fullH = 2000
        val topCropTop = 84
        val topCropH = 380
        val excludes = listOf(
            NormalizedRoi(0.10f, 0.06f, 0.45f, 0.14f), // inside top crop (y=120..280)
            NormalizedRoi(0.15f, 0.80f, 0.65f, 0.90f)  // outside top crop (in bottom crop)
        )

        val topRects = HudOcrReader.computeCropMaskRects(
            cropWidth = fullW,
            cropHeight = topCropH,
            cropTopPx = topCropTop,
            fullWidth = fullW,
            fullHeight = fullH,
            excludeRects = excludes
        )
        assertEquals(1, topRects.size)
        assertEquals(100, topRects[0][0])
        assertEquals(120 - topCropTop, topRects[0][1])
        assertEquals(450, topRects[0][2])
        assertEquals(280 - topCropTop, topRects[0][3])

        assertTrue(
            HudOcrReader.isCropBoxExcluded(
                cxPx = 250f,
                cyPx = (200 - topCropTop).toFloat(),
                cropTopPx = topCropTop,
                fullWidth = fullW,
                fullHeight = fullH,
                excludeRects = excludes
            )
        )
        assertFalse(
            HudOcrReader.isCropBoxExcluded(
                cxPx = 750f,
                cyPx = (200 - topCropTop).toFloat(),
                cropTopPx = topCropTop,
                fullWidth = fullW,
                fullHeight = fullH,
                excludeRects = excludes
            )
        )
    }

    @Test
    fun boardSamplerPerimeterHighlightDoesNotCorruptCellColorOrConfidence() {
        val cellPx = 40
        val grid = 2
        val w = cellPx * grid
        val h = cellPx * grid
        val cellColors = listOf(
            0xFFE53935.toInt() to PieceColor.RED,
            0xFF1E88E5.toInt() to PieceColor.BLUE,
            0xFF43A047.toInt() to PieceColor.GREEN,
            0xFFFDD835.toInt() to PieceColor.YELLOW
        )
        val pixels = IntArray(w * h)
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val argb = cellColors[r * grid + c].first
                for (y in r * cellPx until (r + 1) * cellPx) {
                    for (x in c * cellPx until (c + 1) * cellPx) {
                        pixels[y * w + x] = argb
                    }
                }
            }
        }
        val clean = BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = NormalizedRoi(0f, 0f, 1f, 1f),
            rows = grid,
            cols = grid,
            activePalette = PieceColor.PALETTE_6,
            normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            assistPrototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
            assistOption = ColorBlindAssistOption.OFF,
            currentProfile = ColorProfileKind.NORMAL,
            enableSpecialDetector = false
        )

        // Draw bright neon green edge-only perimeter frame strictly along outer 2px (norm radius >= 0.85)
        val framedPixels = pixels.copyOf()
        val neonFrame = 0xFF00E676.toInt()
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val x0 = c * cellPx
                val y0 = r * cellPx
                val x1 = x0 + cellPx - 1
                val y1 = y0 + cellPx - 1
                for (y in y0..y1) {
                    for (x in x0..x1) {
                        if (x - x0 < 2 || x1 - x < 2 || y - y0 < 2 || y1 - y < 2) {
                            framedPixels[y * w + x] = neonFrame
                        }
                    }
                }
            }
        }
        val withPerimeter = BoardSampler.analyzeGrid(
            argbPixels = framedPixels,
            imageWidth = w,
            imageHeight = h,
            roi = NormalizedRoi(0f, 0f, 1f, 1f),
            rows = grid,
            cols = grid,
            activePalette = PieceColor.PALETTE_6,
            normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            assistPrototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
            assistOption = ColorBlindAssistOption.OFF,
            currentProfile = ColorProfileKind.NORMAL,
            enableSpecialDetector = false
        )

        for (i in 0 until 4) {
            val expectedColor = cellColors[i].second
            val cleanPiece = clean.cellDetails[i].content as? CellContent.ColorPiece
            val framedPiece = withPerimeter.cellDetails[i].content as? CellContent.ColorPiece
            assertEquals(expectedColor, cleanPiece?.color)
            assertEquals(expectedColor, framedPiece?.color)
            assertTrue("Framed cell $i confidence ${withPerimeter.cellDetails[i].confidence} stayed strong", withPerimeter.cellDetails[i].confidence >= 0.65f)
        }
    }
}

