package com.example

import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.vision.SpecialDetector
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecialDetectorTest {

    private val size = 40
    private val cx = size / 2
    private val cy = size / 2
    private val half = size / 2

    private inline fun buildCellPixels(
        bgArgb: Int,
        pixelFn: (x: Int, y: Int, dx: Float, dy: Float, rSq: Float) -> Int
    ): IntArray {
        val pixels = IntArray(size * size) { bgArgb }
        for (y in 0 until size) {
            val dy = (y - cy).toFloat() / half
            for (x in 0 until size) {
                val dx = (x - cx).toFloat() / half
                val rSq = dx * dx + dy * dy
                pixels[y * size + x] = pixelFn(x, y, dx, dy, rSq)
            }
        }
        return pixels
    }

    @Test
    fun detectsAllSupportedSpecialPieceSignatures() {
        val white = 0xFFFFFFFF.toInt()
        val dark = 0xFF181A20.toInt()
        val red = 0xFFE53935.toInt()
        val cream = 0xFFF2ECE4.toInt()
        val blue = 0xFF1E88E5.toInt()
        val cyanCrystal = 0xFF5CE6FF.toInt()

        // 1. MUSHROOM (colored top cap + pale lower stem)
        val mushroomPixels = buildCellPixels(blue) { _, _, dx, dy, _ ->
            when {
                dy in -0.58f..-0.05f && abs(dx) < 0.55f -> red
                dy in 0.08f..0.58f && abs(dx) < 0.28f -> cream
                else -> blue
            }
        }
        val mushroom = SpecialDetector.detect(mushroomPixels, size, size, 0, 0, size, size, PieceColor.RED, detectMushrooms = true)
        assertEquals(SpecialType.MUSHROOM, mushroom.type)
        assertTrue(mushroom.confidence >= 0.72f)

        // 2. BOMB (dark outer casing + bright specular core)
        val bombPixels = buildCellPixels(red) { _, _, _, _, rSq ->
            when {
                rSq < 0.16f -> white
                rSq in 0.42f..0.72f -> dark
                else -> 0xFF282C34.toInt()
            }
        }
        val bomb = SpecialDetector.detect(bombPixels, size, size, 0, 0, size, size, PieceColor.RED, detectMushrooms = false)
        assertEquals(SpecialType.BOMB, bomb.type)

        // 3. CROSSHAIR (darker rim + bright orthogonal axes, non-bright core so Bomb does not pre-empt)
        val crosshairPixels = buildCellPixels(red) { _, _, dx, dy, rSq ->
            when {
                rSq < 0.16f -> red
                rSq in 0.42f..0.72f -> dark
                abs(dy) < 0.16f && abs(dx) in 0.28f..0.80f -> white
                abs(dx) < 0.16f && abs(dy) in 0.28f..0.80f -> white
                else -> blue
            }
        }
        val crosshair = SpecialDetector.detect(crosshairPixels, size, size, 0, 0, size, size, PieceColor.BLUE, detectMushrooms = false)
        assertEquals(SpecialType.CROSSHAIR, crosshair.type)

        // 4. LIGHTNING (bright glowing core + bright cross axes on vibrant background without dark rim)
        val lightningPixels = buildCellPixels(blue) { _, _, dx, dy, rSq ->
            when {
                rSq < 0.16f -> white
                abs(dy) < 0.16f && abs(dx) in 0.28f..0.80f -> white
                abs(dx) < 0.16f && abs(dy) in 0.28f..0.80f -> white
                else -> blue
            }
        }
        val lightning = SpecialDetector.detect(lightningPixels, size, size, 0, 0, size, size, PieceColor.BLUE, detectMushrooms = false)
        assertEquals(SpecialType.LIGHTNING, lightning.type)

        // 5. CRYSTAL (neutral/null baseColor with cyan gleam core and darker casing)
        val crystalPixels = buildCellPixels(dark) { _, _, _, _, rSq ->
            when {
                rSq < 0.16f -> cyanCrystal
                rSq in 0.42f..0.72f -> dark
                else -> 0xFF3A4454.toInt()
            }
        }
        val crystal = SpecialDetector.detect(crystalPixels, size, size, 0, 0, size, size, baseColor = null, detectMushrooms = false)
        assertEquals(SpecialType.CRYSTAL, crystal.type)

        // 6. ARROW_H (bright white bar exclusively along horizontal axis)
        val arrowHPixels = buildCellPixels(red) { _, _, dx, dy, _ ->
            if (abs(dy) < 0.16f && abs(dx) in 0.28f..0.80f) white else red
        }
        val arrowH = SpecialDetector.detect(arrowHPixels, size, size, 0, 0, size, size, PieceColor.RED, detectMushrooms = false)
        assertEquals(SpecialType.ARROW_H, arrowH.type)

        // 7. ARROW_V (bright white bar exclusively along vertical axis)
        val arrowVPixels = buildCellPixels(blue) { _, _, dx, dy, _ ->
            if (abs(dx) < 0.16f && abs(dy) in 0.28f..0.80f) white else blue
        }
        val arrowV = SpecialDetector.detect(arrowVPixels, size, size, 0, 0, size, size, PieceColor.BLUE, detectMushrooms = false)
        assertEquals(SpecialType.ARROW_V, arrowV.type)
    }

    @Test
    fun skipsTooSmallCellsWhitePiecesAndPlainColorTiles() {
        val white = 0xFFFFFFFF.toInt()
        val red = 0xFFE53935.toInt()

        // Cell smaller than 14px returns null safely
        val tinyPixels = IntArray(12 * 12) { white }
        assertNull(SpecialDetector.detect(tinyPixels, 12, 12, 0, 0, 12, 12, PieceColor.RED, detectMushrooms = true).type)

        // Plain uniform white or washed-out glare tile is not misclassified as arrow or mushroom
        val uniformWhitePixels = IntArray(size * size) { white }
        assertNull(SpecialDetector.detect(uniformWhitePixels, size, size, 0, 0, size, size, PieceColor.WHITE, detectMushrooms = true).type)

        val offWhiteGlarePixels = buildCellPixels(0xFFF6F6F6.toInt()) { _, _, dx, dy, _ ->
            if (abs(dy) < 0.16f && abs(dx) in 0.28f..0.80f) white else 0xFFF3F3F3.toInt()
        }
        assertNull(SpecialDetector.detect(offWhiteGlarePixels, size, size, 0, 0, size, size, PieceColor.WHITE, detectMushrooms = false).type)

        // Real WHITE-base mushroom & contrasting WHITE-base arrow are detected accurately (7-color mode)
        val whiteBaseArrowH = buildCellPixels(0xFF424A56.toInt()) { _, _, dx, dy, _ ->
            if (abs(dy) < 0.16f && abs(dx) in 0.28f..0.80f) white else 0xFF424A56.toInt()
        }
        assertEquals(
            SpecialType.ARROW_H,
            SpecialDetector.detect(whiteBaseArrowH, size, size, 0, 0, size, size, PieceColor.WHITE, detectMushrooms = false).type
        )

        val mushroomPixels = buildCellPixels(0xFF1E88E5.toInt()) { _, _, dx, dy, _ ->
            when {
                dy in -0.58f..-0.05f && abs(dx) < 0.55f -> red
                dy in 0.08f..0.58f && abs(dx) < 0.28f -> 0xFFF2ECE4.toInt()
                else -> 0xFF1E88E5.toInt()
            }
        }
        assertEquals(
            SpecialType.MUSHROOM,
            SpecialDetector.detect(mushroomPixels, size, size, 0, 0, size, size, PieceColor.WHITE, detectMushrooms = true).type
        )

        // Plain uniform color tile is never misclassified as a special
        val plainPixels = IntArray(size * size) { red }
        assertNull(SpecialDetector.detect(plainPixels, size, size, 0, 0, size, size, PieceColor.RED, detectMushrooms = true).type)
    }
}
