package com.example

import com.example.model.ColorBlindAssistOption
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.vision.BoardSampler
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import com.example.vision.SpecialDetection
import com.example.vision.SpecialDetector
import com.example.vision.TileClassificationResult
import com.example.vision.TileClassifier
import com.example.vision.TileCropInput
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2VisionAccuracyTest {

    private fun buildCell(size: Int, bgArgb: Int, fn: (dx: Float, dy: Float, rSq: Float) -> Int): IntArray {
        val pixels = IntArray(size * size) { bgArgb }
        val c = size / 2
        val half = size / 2f
        for (y in 0 until size) {
            val dy = (y - c) / half
            for (x in 0 until size) {
                val dx = (x - c) / half
                pixels[y * size + x] = fn(dx, dy, dx * dx + dy * dy)
            }
        }
        return pixels
    }

    @Test
    fun cieLabAdaptiveClustering_handlesWarmNightLightShift() {
        val palette = PieceColor.defaultForSize(6)
        val base = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        // Simulate a warm amber night-light shift across all tiles
        val samples = mutableListOf<HsvColor>()
        for (color in palette) {
            val p = base.getValue(color)
            val shifted = if (color == PieceColor.WHITE) {
                HsvColor(38f, 0.18f, 0.90f)
            } else {
                HsvColor((p.h + 10f) % 360f, (p.s * 0.92f).coerceIn(0f, 1f), p.v)
            }
            repeat(4) { samples += shifted }
        }
        val wb = HsvClassifier.estimateWhiteBalanceLabShift(samples)
        val adapted = HsvClassifier.adaptLabPrototypes(samples, palette, base, wb)
        assertEquals(palette.size, adapted.size)

        // Check that shifted green/blue tiles classify accurately with Lab+WB enabled
        val warmBlue = HsvColor(209f, 0.73f, 0.94f)
        val res = HsvClassifier.classify(
            hsv = warmBlue,
            activePalette = palette,
            prototypes = base,
            confidenceThreshold = 0.62f,
            labPrototypes = adapted,
            wbShiftLab = wb
        )
        assertEquals(PieceColor.BLUE, res.color)
        assertTrue(res.confidence >= 0.65f)
    }

    @Test
    fun onlineCalibrator_semiSupervised_isIsolatedAndRespectsManualCorrection() {
        val cal = OnlineCalibrator()
        val origAssistBlue = cal.assistPrototypes().getValue(PieceColor.BLUE)
        val userRed = HsvColor(10f, 0.85f, 0.70f)
        assertTrue(cal.learnFromUserCorrection(ColorProfileKind.NORMAL, PieceColor.RED, userRed))
        val lockedRedAfterManual = cal.normalPrototypes().getValue(PieceColor.RED)

        // Semi-supervised observations include RED (should be ignored because manually corrected)
        // and BLUE (should drift gently toward 208° within 16° cap)
        val obs = buildList {
            repeat(4) { add(Triple(PieceColor.RED, HsvColor(340f, 0.80f, 0.65f), 0.92f to 0.25f)) }
            repeat(4) { add(Triple(PieceColor.BLUE, HsvColor(235f, 0.82f, 0.90f), 0.90f to 0.25f)) }
        }
        val updated = cal.learnFromStableFrame(ColorProfileKind.NORMAL, obs, boardUnknownRatio = 0.05f)
        assertEquals(1, updated)
        // Manually corrected RED was preserved untouched
        assertEquals(lockedRedAfterManual.h, cal.normalPrototypes().getValue(PieceColor.RED).h, 0.01f)
        // ASSIST profile was completely untouched
        assertEquals(origAssistBlue.h, cal.assistPrototypes().getValue(PieceColor.BLUE).h, 0.01f)
        // NORMAL BLUE drifted gently toward 235° but stayed well inside ±16° cap
        val normalBlueH = cal.normalPrototypes().getValue(PieceColor.BLUE).h
        assertTrue(normalBlueH > 199f && normalBlueH <= 215.1f)
    }

    @Test
    fun specialDetector_prioritizesCrosshairAndLightningOverBomb_andRejectsOneSidedGlare() {
        val size = 40
        val white = 0xFFFFFFFF.toInt()
        val dark = 0xFF14161C.toInt()
        val blue = 0xFF1E88E5.toInt()

        // Dark-rimmed CROSSHAIR (with bright center AND dark casing!) must be CROSSHAIR, not BOMB
        val crosshairWithDarkRim = buildCell(size, blue) { dx, dy, rSq ->
            when {
                abs(dy) < 0.15f && abs(dx) in 0.26f..0.82f -> white
                abs(dx) < 0.15f && abs(dy) in 0.26f..0.82f -> white
                rSq in 0.42f..0.72f -> dark
                rSq < 0.16f -> blue
                else -> blue
            }
        }
        val crossRes = SpecialDetector.detect(crosshairWithDarkRim, size, size, 0, 0, size, size, PieceColor.BLUE, detectMushrooms = false)
        assertEquals(SpecialType.CROSSHAIR, crossRes.type)

        // Bright-core LIGHTNING with strong cross axes even on dark background
        val lightningDark = buildCell(size, dark) { dx, dy, rSq ->
            when {
                rSq < 0.18f -> white
                abs(dy) < 0.16f && abs(dx) in 0.26f..0.82f -> white
                abs(dx) < 0.16f && abs(dy) in 0.26f..0.82f -> white
                else -> blue
            }
        }
        val lightRes = SpecialDetector.detect(lightningDark, size, size, 0, 0, size, size, PieceColor.BLUE, detectMushrooms = false)
        assertEquals(SpecialType.LIGHTNING, lightRes.type)

        // One-sided white glare on right half ONLY must NOT trigger ARROW_H
        val oneSidedGlare = buildCell(size, 0xFFE53935.toInt()) { dx, dy, _ ->
            if (abs(dy) < 0.16f && dx in 0.28f..0.80f) white else 0xFFE53935.toInt()
        }
        val glareRes = SpecialDetector.detect(oneSidedGlare, size, size, 0, 0, size, size, PieceColor.RED, detectMushrooms = false)
        assertNull(glareRes.type)
    }

    @Test
    fun blockerDetection_frozenIsStrictlyModeGated_andOverlayExcludeRectIsHonored() {
        val size = 40
        val red = 0xFFE53935.toInt()
        val iceCyan = 0xFFC5F4FF.toInt()

        // Tile surrounded by icy pale-cyan rim (Frozen Feud style)
        val icyTile = buildCell(size, red) { _, _, rSq ->
            if (rSq in 0.55f..0.95f) iceCyan else red
        }

        // On STANDARD Match Masters board (enableFrozenFeudDetection = false), frozen MUST be false!
        val stdRes = SpecialDetector.detectTile(
            icyTile, size, size, 0, 0, size, size,
            baseColor = PieceColor.RED, detectMushrooms = false,
            enableFrozenFeudDetection = false
        )
        assertFalse("Frozen must never trigger on standard boards", stdRes.blocker.frozen)

        // When Frozen Feud B19 is active, frozen IS detected
        val ffRes = SpecialDetector.detectTile(
            icyTile, size, size, 0, 0, size, size,
            baseColor = PieceColor.RED, detectMushrooms = false,
            enableFrozenFeudDetection = true
        )
        assertTrue("Expected frozen flag under Frozen Feud mode", ffRes.blocker.frozen)

        // Overlay excludeRect covering a fake arrow inside a board cell prevents false special detection
        val w = 140
        val h = 140
        val pixels = IntArray(w * h) { 0xFFD83030.toInt() }
        // Draw fake horizontal white bar in cell (0,0) of a 2x2 grid covering [0..70, 0..70]
        for (y in 31..39) for (x in 8..62) pixels[y * w + x] = 0xFFFFFFFF.toInt()
        val excludeOverlay = NormalizedRoi(0.04f, 0.18f, 0.48f, 0.34f)
        val boardRes = BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = NormalizedRoi(0f, 0f, 1f, 1f),
            rows = 2,
            cols = 2,
            activePalette = PieceColor.defaultForSize(6),
            normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            assistPrototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
            assistOption = ColorBlindAssistOption.OFF,
            currentProfile = ColorProfileKind.NORMAL,
            enableSpecialDetector = true,
            excludeRects = listOf(excludeOverlay)
        )
        assertEquals(0, boardRes.detectedSpecialsCount)
    }

    @Test
    fun tileClassifier_supportsPluggableCustomImplementation() {
        val prev = SpecialDetector.activeClassifierName()
        try {
            SpecialDetector.setClassifier(object : TileClassifier {
                override val name = "mock-cnn-int8"
                override fun classifyTile(input: TileCropInput): TileClassificationResult =
                    TileClassificationResult(SpecialDetection(SpecialType.FIREWORK, 0.99f))
            })
            assertEquals("mock-cnn-int8", SpecialDetector.activeClassifierName())
            val res = SpecialDetector.detect(IntArray(40 * 40), 40, 40, 0, 0, 40, 40, null, false)
            assertEquals(SpecialType.FIREWORK, res.type)
        } finally {
            SpecialDetector.resetToDefaultClassifier()
            assertEquals(prev, SpecialDetector.activeClassifierName())
        }
    }
}
