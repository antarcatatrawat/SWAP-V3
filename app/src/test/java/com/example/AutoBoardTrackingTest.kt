package com.example

import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.vision.AutoBoardCalibrator
import com.example.vision.CalibrationResult
import com.example.vision.NormalizedRoi
import com.example.vision.RoiTracker
import com.example.vision.RoiTrackingStatus
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoBoardTrackingTest {

    private val tileColors = intArrayOf(
        0xFFE53935.toInt(), // Red
        0xFF1E88E5.toInt(), // Blue
        0xFF43A047.toInt(), // Green
        0xFFFDD835.toInt(), // Yellow
        0xFF8E24AA.toInt(), // Purple
        0xFFFB8C00.toInt()  // Orange
    )

    private fun paintBoard(
        pixels: IntArray,
        w: Int,
        h: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        rows: Int = 7,
        cols: Int = 7,
        gapPx: Int = 3,
        palette: IntArray = tileColors
    ) {
        val cw = (right - left).toFloat() / cols
        val ch = (bottom - top).toFloat() / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val color = palette[(r * 3 + c * 2) % palette.size]
                val x0 = (left + c * cw).toInt() + gapPx
                val y0 = (top + r * ch).toInt() + gapPx
                val x1 = (left + (c + 1) * cw).toInt() - gapPx
                val y1 = (top + (r + 1) * ch).toInt() - gapPx
                for (y in y0.coerceAtLeast(0) until y1.coerceAtMost(h)) {
                    val off = y * w
                    for (x in x0.coerceAtLeast(0) until x1.coerceAtMost(w)) {
                        pixels[off + x] = color
                    }
                }
            }
        }
    }

    private fun fillRect(pixels: IntArray, w: Int, h: Int, l: Int, t: Int, r: Int, b: Int, color: Int) {
        for (y in t.coerceAtLeast(0) until b.coerceAtMost(h)) {
            val off = y * w
            for (x in l.coerceAtLeast(0) until r.coerceAtMost(w)) {
                pixels[off + x] = color
            }
        }
    }

    @Test
    fun detectsBoardAccuratelyDespiteBrightHudAndAvatars() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF1A2230.toInt() }

        // Noisy vivid HUD avatars/banners at top and bottom boosters outside board
        fillRect(pixels, w, h, 8, 28, 90, 96, 0xFFFF2266.toInt())
        fillRect(pixels, w, h, 260, 28, 352, 96, 0xFF22DDFF.toInt())
        fillRect(pixels, w, h, 18, 665, 115, 735, 0xFFFFCC00.toInt())
        fillRect(pixels, w, h, 240, 665, 345, 735, 0xFF44FF55.toInt())

        // Actual centered 7x7 Match Masters board
        val bl = 24
        val bt = 200
        val br = 336
        val bb = 512
        paintBoard(pixels, w, h, bl, bt, br, bb, rows = 7, cols = 7, gapPx = 3)

        val res = AutoBoardCalibrator.calibrate(pixels, w, h, allowGridEstimation = true)
        assertTrue("Expected board to be found: ${res.reason}", res.found)
        val roi = res.roi
        assertNotNull(roi)
        assertTrue("Confidence should be solid: ${res.confidence}", res.confidence >= 55)
        assertTrue("left off: ${roi!!.left}", abs(roi.left - bl.toFloat() / w) < 0.06f)
        assertTrue("right off: ${roi.right}", abs(roi.right - br.toFloat() / w) < 0.06f)
        assertTrue("top off: ${roi.top}", abs(roi.top - bt.toFloat() / h) < 0.06f)
        assertTrue("bottom off: ${roi.bottom}", abs(roi.bottom - bb.toFloat() / h) < 0.06f)
    }

    @Test
    fun rejectsHorizontalRainbowBanner() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF141821.toInt() }
        // Wide thin rainbow banner (aspect ~4.5:1)
        for (i in 0 until 6) {
            fillRect(pixels, w, h, 10 + i * 56, 260, 64 + i * 56, 336, tileColors[i])
        }
        val res = AutoBoardCalibrator.calibrate(pixels, w, h)
        assertFalse("Banner should be rejected", res.found)
    }

    @Test
    fun detectsDarkThemedBoardWithWhiteEdgeTiles() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF0E121B.toInt() }
        val themedPalette = intArrayOf(
            0xFF396B99.toInt(),
            0xFF2F8A6E.toInt(),
            0xFF8C3B5E.toInt(),
            0xFF9C7B32.toInt(),
            0xFF5D4696.toInt(),
            0xFFEBEFF5.toInt() // White tile
        )
        paintBoard(pixels, w, h, 28, 220, 332, 524, rows = 7, cols = 7, gapPx = 3, palette = themedPalette)
        val res = AutoBoardCalibrator.calibrate(pixels, w, h)
        assertTrue("Themed dark board should still be detected: ${res.reason}", res.found)
    }

    @Test
    fun ignoresSelfOcclusionMaskOverCorner() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF181E2A.toInt() }
        paintBoard(pixels, w, h, 24, 210, 336, 522, rows = 7, cols = 7, gapPx = 3)
        // Bright floating overlay bar overlapping top-right of screen/board edge
        fillRect(pixels, w, h, 220, 175, 355, 238, 0xFFFBBF24.toInt())
        val mask = NormalizedRoi(220f / w, 175f / h, 355f / w, 238f / h)
        val res = AutoBoardCalibrator.calibrate(pixels, w, h, excludeRect = mask)
        assertTrue("Board should be found despite masked overlay bar: ${res.reason}", res.found)
        assertTrue("top should stay near board top: ${res.roi!!.top}", abs(res.roi.top - 210f / h) < 0.07f)
    }

    @Test
    fun trackerFollowsBoardShiftAndHoldsDuringBriefPopupThenClearsInLobby() {
        val tracker = RoiTracker(NormalizedRoi(0.05f, 0.15f, 0.95f, 0.55f))
        val boardA = CalibrationResult(true, NormalizedRoi(0.06f, 0.25f, 0.94f, 0.65f), 7, 7, 88, "ok")
        val boardB = CalibrationResult(true, NormalizedRoi(0.06f, 0.42f, 0.94f, 0.82f), 7, 7, 90, "ok")
        val miss = CalibrationResult(false, null, confidence = 0, reason = "Menunggu papan")

        // Initial lock takes 2 frames
        val d1 = tracker.observe(boardA, autoEnabled = true, nowMs = 1_000L)
        assertEquals(RoiTrackingStatus.TRACKING, d1.status)
        val d2 = tracker.observe(boardA, autoEnabled = true, nowMs = 1_400L)
        assertEquals(RoiTrackingStatus.LOCKED, d2.status)
        assertTrue("Initial large shift should trigger reset signal", d2.roiShiftedSignificantly)
        assertTrue("Initial lock should persist", d2.shouldPersist)

        // Board shifts 17% down -> confirmed in 2 frames
        val s1 = tracker.observe(boardB, autoEnabled = true, nowMs = 3_000L)
        assertEquals(RoiTrackingStatus.TRACKING, s1.status)
        val s2 = tracker.observe(boardB, autoEnabled = true, nowMs = 3_400L)
        assertEquals(RoiTrackingStatus.LOCKED, s2.status)
        assertTrue("Shifted ROI should follow boardB", abs(s2.roi.top - 0.42f) < 0.03f)
        assertTrue(s2.roiShiftedSignificantly)

        // Brief popup misses (1..3) -> HOLDING, arrows not cleared yet
        val h1 = tracker.observe(miss, autoEnabled = true, nowMs = 4_000L)
        assertEquals(RoiTrackingStatus.HOLDING, h1.status)
        assertFalse(h1.shouldClearRecommendations)
        tracker.observe(miss, autoEnabled = true, nowMs = 4_400L)
        tracker.observe(miss, autoEnabled = true, nowMs = 4_800L)

        // 4th consecutive miss -> SEARCHING and stale arrows cleared
        val lost = tracker.observe(miss, autoEnabled = true, nowMs = 5_200L)
        assertEquals(RoiTrackingStatus.SEARCHING, lost.status)
        assertTrue(lost.shouldClearRecommendations)
    }

    @Test
    fun trackerAntiPingPongResistsLowerScoreCompetingCandidateDuringCooldown() {
        val tracker = RoiTracker()
        val main = CalibrationResult(true, NormalizedRoi(0.06f, 0.25f, 0.94f, 0.65f), 7, 7, 92, "ok")
        val decoy = CalibrationResult(true, NormalizedRoi(0.10f, 0.40f, 0.90f, 0.80f), 7, 7, 65, "decoy")

        tracker.observe(main, autoEnabled = true, nowMs = 1_000L)
        val locked = tracker.observe(main, autoEnabled = true, nowMs = 1_400L)
        assertEquals(RoiTrackingStatus.LOCKED, locked.status)

        // Lower-score decoy during 900ms cooldown must NOT steal lock
        val resisted = tracker.observe(decoy, autoEnabled = true, nowMs = 1_800L)
        assertEquals(RoiTrackingStatus.LOCKED, resisted.status)
        assertTrue(abs(resisted.roi.top - 0.25f) < 0.02f)
    }

    @Test
    fun extremeAndNanInputsDoNotCrash() {
        val empty = AutoBoardCalibrator.calibrate(IntArray(0), 0, 0)
        assertFalse(empty.found)

        val black = AutoBoardCalibrator.calibrate(IntArray(200 * 300) { 0xFF000000.toInt() }, 200, 300)
        assertFalse(black.found)

        val badRoi = NormalizedRoi(Float.NaN, 0.9f, Float.POSITIVE_INFINITY, 0.1f).clamped()
        assertTrue(badRoi.isValid())
        assertTrue(badRoi.left < badRoi.right)
        assertTrue(badRoi.top < badRoi.bottom)
    }

    @Test
    fun calibrationCodecRoundTripsAutoTrackAndResolutionProfiles() {
        val key = CalibrationSnapshot.resolutionKey(1080, 2400)
        val orig = CalibrationSnapshot(
            autoTrackRoiEnabled = false,
            roiProfiles = mapOf(
                key to NormalizedRoi(0.05f, 0.23f, 0.95f, 0.74f),
                "landscape_2400x1080" to NormalizedRoi(0.28f, 0.12f, 0.72f, 0.88f)
            )
        )
        val encoded = CalibrationJsonCodec.encode(orig)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertFalse(decoded!!.autoTrackRoiEnabled)
        assertEquals(2, decoded.roiProfiles.size)
        assertEquals(0.23f, decoded.roiForProfile(key).top, 0.001f)
    }

    @Test
    fun hudOcrParserReadsTimeLeftWithoutLeakingIntoMoves() {
        val parsed = com.example.vision.HudOcrParser.parse("0   0   Time Left: 102", isPvP = true)
        assertEquals(102, parsed.timerSeconds)
        assertEquals(null, parsed.movesRemaining)
    }

    @Test
    fun realMatchMastersScreenshotDetectsExactLatticePipsAndColors() {
        val candidates = listOf(
            java.io.File("../public/assets/aistudio/Screenshot_2026-12-30-16-04-56-611_com.funtomic.matchmasters_07f95c7d.jpg"),
            java.io.File("public/assets/aistudio/Screenshot_2026-12-30-16-04-56-611_com.funtomic.matchmasters_07f95c7d.jpg")
        )
        val file = candidates.firstOrNull { it.exists() }
        org.junit.Assume.assumeTrue("Fixture screenshot not present", file != null)
        val img = javax.imageio.ImageIO.read(file!!)
        val w = img.width
        val h = img.height
        val pixels = IntArray(w * h)
        img.getRGB(0, 0, w, h, pixels, 0, w)

        val cal = AutoBoardCalibrator.calibrate(pixels, w, h, allowGridEstimation = true)
        println("REAL SCREENSHOT CAL: found=${cal.found} roi=${cal.roi} grid=${cal.estimatedRows}x${cal.estimatedCols} conf=${cal.confidence} reason=${cal.reason}")
        assertTrue("Real screenshot board must be found: ${cal.reason}", cal.found)
        val roi = cal.roi!!
        assertEquals(7, cal.estimatedRows)
        assertEquals(7, cal.estimatedCols)
        assertTrue("left off: ${roi.left}", abs(roi.left - 0.022f) < 0.02f)
        assertTrue("right off: ${roi.right}", abs(roi.right - 0.976f) < 0.02f)
        assertTrue("top off: ${roi.top}", abs(roi.top - 0.494f) < 0.02f)
        assertTrue("bottom off: ${roi.bottom}", abs(roi.bottom - 0.932f) < 0.02f)

        val pipStrip = com.example.vision.PipReader.autoLocateStrip(pixels, w, h, roi)
        println("REAL SCREENSHOT PIP STRIP: $pipStrip")
        assertNotNull("Cyan move pip strip must be located above Time Left", pipStrip)
        val pipRead = com.example.vision.PipReader.readStrip(pixels, w, h, pipStrip!!)
        println("REAL SCREENSHOT PIP READ: filled=${pipRead.filledCount}/${pipRead.totalSlots} conf=${pipRead.confidence}")
        assertEquals(6, pipRead.totalSlots)
        assertEquals(6, pipRead.filledCount)

        val analysis = com.example.vision.BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = roi,
            rows = 7,
            cols = 7,
            activePalette = com.example.model.PieceColor.PALETTE_6,
            normalPrototypes = com.example.vision.HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            assistPrototypes = com.example.vision.HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
            assistOption = com.example.model.ColorBlindAssistOption.OFF,
            currentProfile = com.example.vision.ColorProfileKind.NORMAL,
            enableSpecialDetector = false
        )
        val unknowns = analysis.board.cells.count { it is com.example.model.CellContent.Unknown }
        println("REAL SCREENSHOT BOARD unknowns=$unknowns/49")
        for (r in 0 until 7) {
            val rowStr = (0 until 7).joinToString(" ") { c ->
                when (val cell = analysis.board.cellAt(r, c)) {
                    is com.example.model.CellContent.ColorPiece -> cell.color.symbol
                    else -> "?"
                }
            }
            println("ROW $r: $rowStr")
        }
        assertTrue("At least 47/49 tiles should be classified accurately, unknowns=$unknowns", unknowns <= 2)
    }

    @Test
    fun goldenMatchMastersSyntheticFrameDetectsRoiCyanPipsAndColors() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF151923.toInt() }
        // Player/Opponent top HUD avatars
        fillRect(pixels, w, h, 14, 24, 92, 86, 0xFF28559A.toInt())
        fillRect(pixels, w, h, 268, 24, 346, 86, 0xFF8C2D4A.toInt())
        // 6-slot cyan pip strip at y = 0.24 * h above board
        val pipR = 8
        val pipPitch = 28
        val pipStartX = (w - 5 * pipPitch) / 2
        val pipCy = (h * 0.24f).toInt()
        val cyanBright = 0xFF18D6FF.toInt()
        val cyanDim = 0xFF383E44.toInt()
        for (i in 0 until 6) {
            val cx = pipStartX + i * pipPitch
            val c = if (i < 4) cyanBright else cyanDim
            for (y in (pipCy - pipR)..(pipCy + pipR)) {
                for (x in (cx - pipR)..(cx + pipR)) {
                    val dx = x - cx
                    val dy = y - pipCy
                    if (dx * dx + dy * dy <= pipR * pipR) pixels[y * w + x] = c
                }
            }
        }
        // Golden 7x7 board
        val bl = 18
        val bt = 310
        val br = 342
        val bb = 634
        paintBoard(pixels, w, h, bl, bt, br, bb, rows = 7, cols = 7, gapPx = 3)

        val cal = AutoBoardCalibrator.calibrate(pixels, w, h, allowGridEstimation = true)
        assertTrue("Golden frame board must be detected: ${cal.reason}", cal.found)
        val roi = cal.roi!!
        assertEquals(7, cal.estimatedRows)
        assertEquals(7, cal.estimatedCols)

        val strip = com.example.vision.PipReader.autoLocateStrip(pixels, w, h, roi)
        assertNotNull("Cyan pip strip must be located", strip)
        val pipRead = com.example.vision.PipReader.readStrip(pixels, w, h, strip!!)
        assertEquals(6, pipRead.totalSlots)
        assertEquals(4, pipRead.filledCount)

        val analysis = com.example.vision.BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = roi,
            rows = 7,
            cols = 7,
            activePalette = com.example.model.PieceColor.PALETTE_6,
            normalPrototypes = com.example.vision.HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            assistPrototypes = com.example.vision.HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
            assistOption = com.example.model.ColorBlindAssistOption.OFF,
            currentProfile = com.example.vision.ColorProfileKind.NORMAL,
            enableSpecialDetector = false
        )
        assertEquals("Golden synthetic board should have 0 unknowns", 0, analysis.board.unknownCount())
    }
}
