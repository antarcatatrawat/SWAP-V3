package com.example

import com.example.capture.AutoLoopController
import com.example.capture.LiveCaptureHudCoordinator
import com.example.model.CalibrationStore
import com.example.model.GameMode
import com.example.model.ModeConfidenceStatus
import com.example.model.MoveSource
import com.example.vision.HudFingerprint
import com.example.vision.ModeClassifier
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.PipReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase1AccuracyTest {

    private fun drawDisc(
        pixels: IntArray,
        w: Int,
        h: Int,
        cx: Int,
        cy: Int,
        r: Int,
        argb: Int
    ) {
        for (y in (cy - r)..(cy + r)) {
            if (y !in 0 until h) continue
            for (x in (cx - r)..(cx + r)) {
                if (x !in 0 until w) continue
                val dx = x - cx
                val dy = y - cy
                if (dx * dx + dy * dy <= r * r) {
                    pixels[y * w + x] = argb
                }
            }
        }
    }

    @Test
    fun modeClassifier_usesUserFallbackMode_insteadOfDefaultPvpDaily() {
        val result = ModeClassifier.classify(
            bannerText = "",
            hud = HudFingerprint(),
            previousLocked = null,
            userFallbackMode = GameMode.SCORE_RALLY
        )
        assertEquals(GameMode.SCORE_RALLY, result.mode)
        assertEquals(ModeConfidenceStatus.UNKNOWN, result.status)
        assertEquals("score_rally", result.officialModeId)
    }

    @Test
    fun modeClassifier_strongHudOverridesUserFallbackMode() {
        val result = ModeClassifier.classify(
            bannerText = "",
            hud = HudFingerprint(hasOxygenBar = true),
            previousLocked = null,
            userFallbackMode = GameMode.SCORE_RALLY
        )
        assertEquals(GameMode.COSMIC_RUSH, result.mode)
    }

    @Test
    fun modeClassifier_replacesUnknownPreviousWithUserFallbackMode() {
        val unknownPrev = ModeClassifier.classify(
            bannerText = "",
            hud = HudFingerprint(),
            previousLocked = null,
            userFallbackMode = null
        )
        val result = ModeClassifier.classify(
            bannerText = "",
            hud = HudFingerprint(),
            previousLocked = unknownPrev,
            userFallbackMode = GameMode.SOLO_QUEST
        )
        assertEquals(GameMode.SOLO_QUEST, result.mode)
        assertEquals(ModeConfidenceStatus.UNKNOWN, result.status)
    }

    @Test
    fun pipReader_autoLocatesTwoPipPvpStrip_andReadsCount() {
        val w = 360
        val h = 720
        val pixels = IntArray(w * h) { 0xFF181C24.toInt() }
        val roi = NormalizedRoi(0.05f, 0.30f, 0.95f, 0.85f)
        val y = (h * 0.22f).toInt()
        val r = 10
        val gold = 0xFFFFC107.toInt()
        val dimSocket = 0xFF5A4E30.toInt()
        drawDisc(pixels, w, h, 160, y, r, gold)
        drawDisc(pixels, w, h, 192, y, r, dimSocket)

        val strip = PipReader.autoLocateStrip(pixels, w, h, roi)
        assertNotNull("Expected 2-pip PvP strip to be located", strip)
        assertEquals(2, strip!!.totalSlots)
        val reading = PipReader.readStrip(pixels, w, h, strip)
        assertEquals(1, reading.filledCount)
        assertEquals(2, reading.totalSlots)
    }

    @Test
    fun pipReader_autoLocatesThreePipTripleStrip_andReadsCount() {
        val w = 360
        val h = 720
        val pixels = IntArray(w * h) { 0xFF181C24.toInt() }
        val roi = NormalizedRoi(0.05f, 0.30f, 0.95f, 0.85f)
        val y = (h * 0.22f).toInt()
        val r = 9
        val cyan = 0xFF00D4FF.toInt()
        drawDisc(pixels, w, h, 148, y, r, cyan)
        drawDisc(pixels, w, h, 180, y, r, cyan)
        drawDisc(pixels, w, h, 212, y, r, cyan)

        val strip = PipReader.autoLocateStrip(pixels, w, h, roi)
        assertNotNull("Expected 3-pip Triple strip to be located", strip)
        assertEquals(3, strip!!.totalSlots)
        val reading = PipReader.readStrip(pixels, w, h, strip)
        assertEquals(3, reading.filledCount)
    }

    @Test
    fun pipReader_rejectsMismatchedTwoHudIconsAndFlatWhiteGlare() {
        val w = 360
        val h = 720
        val roi = NormalizedRoi(0.05f, 0.30f, 0.95f, 0.85f)
        val y = (h * 0.22f).toInt()

        // Test 1: Two differently colored icons (gold coin + cyan badge) must not form a 2-pip strip
        val diffColorPixels = IntArray(w * h) { 0xFF181C24.toInt() }
        drawDisc(diffColorPixels, w, h, 160, y, 10, 0xFFFFC107.toInt())
        drawDisc(diffColorPixels, w, h, 192, y, 10, 0xFF00D4FF.toInt())
        assertNull(PipReader.autoLocateStrip(diffColorPixels, w, h, roi))

        // Test 2: Flat white HUD text/glare blobs must not be detected as pips
        val whitePixels = IntArray(w * h) { 0xFF181C24.toInt() }
        drawDisc(whitePixels, w, h, 150, y, 9, 0xFFFFFFFF.toInt())
        drawDisc(whitePixels, w, h, 182, y, 9, 0xFFFFFFFF.toInt())
        drawDisc(whitePixels, w, h, 214, y, 9, 0xFFFFFFFF.toInt())
        assertNull(PipReader.autoLocateStrip(whitePixels, w, h, roi))

        // Test 3: readStrip rejects pure white glare slot while accepting white core with colored rim
        val strip = NormalizedPipStrip(0.35f, 0.22f, 0.65f, 0.22f, totalSlots = 2, dotRadiusFrac = 0.03f)
        val readPixels = IntArray(w * h) { 0xFF181C24.toInt() }
        val (x0, y0) = strip.dotCenter(0)
        val (x1, y1) = strip.dotCenter(1)
        // Slot 0: pure white text/glare -> must NOT count as filled
        drawDisc(readPixels, w, h, (x0 * w).toInt(), (y0 * h).toInt(), 9, 0xFFFFFFFF.toInt())
        // Slot 1: colored gold halo + white center glow -> MUST count as filled
        drawDisc(readPixels, w, h, (x1 * w).toInt(), (y1 * h).toInt(), 9, 0xFFFFC107.toInt())
        drawDisc(readPixels, w, h, (x1 * w).toInt(), (y1 * h).toInt(), 4, 0xFFFFFFFF.toInt())
        val reading = PipReader.readStrip(readPixels, w, h, strip)
        assertFalse(reading.slotFilled[0])
        assertTrue(reading.slotFilled[1])
        assertEquals(1, reading.filledCount)
    }

    @Test
    fun moveTransitionGuard_rejectsSuspiciousUpwardJump_untilConfirmedOrSignaled() {
        val ctx = RuntimeEnvironment.getApplication()
        val hud = LiveCaptureHudCoordinator(CalibrationStore(ctx), AutoLoopController())

        assertEquals(2, hud.evaluateZeroMovesGuard(2, false, MoveSource.PIPS, 0.05f))
        // Unconfirmed jump 2 -> 4 stays held at 2 for 2 frames
        assertEquals(2, hud.evaluateZeroMovesGuard(4, false, MoveSource.PIPS, 0.05f))
        assertEquals(2, hud.evaluateZeroMovesGuard(4, false, MoveSource.PIPS, 0.05f))
        // 3rd consistent frame confirms it
        assertEquals(4, hud.evaluateZeroMovesGuard(4, false, MoveSource.PIPS, 0.05f))

        // Valid Score Rally checkpoint refill jumps immediately
        assertEquals(1, hud.evaluateZeroMovesGuard(1, false, MoveSource.OCR, 0.05f))
        assertEquals(
            5,
            hud.evaluateZeroMovesGuard(
                5, false, MoveSource.OCR, 0.05f,
                checkpointRefillSignal = true
            )
        )

        // Valid extra move (+1) jumps immediately
        assertEquals(2, hud.evaluateZeroMovesGuard(2, false, MoveSource.PIPS, 0.05f))
        assertEquals(
            3,
            hud.evaluateZeroMovesGuard(
                3, false, MoveSource.PIPS, 0.05f,
                extraMoveSignal = true
            )
        )

        // Round advance jumps immediately
        assertEquals(1, hud.evaluateZeroMovesGuard(1, false, MoveSource.PIPS, 0.05f, currentRound = 1))
        assertEquals(
            4,
            hud.evaluateZeroMovesGuard(
                4, false, MoveSource.PIPS, 0.05f,
                previousRound = 1, currentRound = 2
            )
        )
    }
}
