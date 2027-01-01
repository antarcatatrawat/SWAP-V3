package com.example

import com.example.engine.CascadeSimulator
import com.example.engine.EvaluationResult
import com.example.engine.MatchDetector
import com.example.engine.RecommendationEngineV2
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.ColorBlindAssistOption
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import com.example.vision.BoardSampler
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HudFingerprint
import com.example.vision.ModeClassifier
import com.example.vision.NormalizedRoi
import com.example.vision.PipReader
import com.example.vision.SpecialDetector
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Debug-only offline replay accuracy benchmark across 18 deterministic scenarios.
 * Zero network, zero cloud dependencies, zero device permissions.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReplayAccuracyBenchmarkTest {

    @Test
    fun runOfflineReplayBenchmark() {
        val raw = javaClass.classLoader!!.getResourceAsStream("replay_benchmark_fixtures.json")
            ?.bufferedReader()
            ?.use { it.readText() }
            ?: error("Missing replay_benchmark_fixtures.json")

        val root = JSONObject(raw)
        val scenarios = root.getJSONArray("scenarios")
        assertEquals("Expected 18 replay benchmark scenarios", 18, scenarios.length())

        var cellCorrect = 0
        var cellTotal = 0
        var falseSpecials = 0
        var specialCasesTotal = 0
        var specialCasesPassed = 0

        var legalSwapTotal = 0
        var legalSwapPassed = 0

        var simTotal = 0
        var simPassed = 0

        var moveCountTotal = 0
        var moveCountExact = 0

        var modeFallbackTotal = 0
        var modeFallbackExact = 0

        var evalTotal = 0
        var top1Match = 0
        var top3Match = 0

        for (i in 0 until scenarios.length()) {
            val sc = scenarios.getJSONObject(i)
            val id = sc.getString("id")
            when (val cat = sc.getString("category")) {
                "move_count" -> {
                    moveCountTotal++
                    val totalSlots = sc.getInt("totalSlots")
                    val activeSlots = sc.getInt("activeSlots")
                    val expected = sc.getInt("expectedMoves")
                    val reading = runPipScenario(totalSlots, activeSlots)
                    if (reading != null && reading.filledCount == expected) {
                        moveCountExact++
                    } else {
                        println("FAIL move_count [$id]: expected=$expected got=${reading?.filledCount}")
                    }
                }
                "mode_fallback" -> {
                    modeFallbackTotal++
                    val fallback = GameMode.valueOf(sc.getString("userFallbackMode"))
                    val expected = GameMode.valueOf(sc.getString("expectedMode"))
                    val res = ModeClassifier.classify(
                        bannerText = "",
                        hud = HudFingerprint(),
                        previousLocked = null,
                        userFallbackMode = fallback
                    )
                    if (res.mode == expected) {
                        modeFallbackExact++
                    } else {
                        println("FAIL mode_fallback [$id]: expected=$expected got=${res.mode}")
                    }
                }
                "match_orientation" -> {
                    simTotal++
                    val board = parseBoard(sc)
                    val swap = parseSwap(sc.getJSONArray("swap"))
                    val expectedType = SpecialType.valueOf(sc.getString("expectedSpawnSpecial"))
                    val local = MatchDetector.analyzeSwapLocal(board, swap.a, swap.b)
                    val detected = MatchDetector.detect(board.swapped(swap))
                    val ok = local?.expectedSpecial == expectedType &&
                        detected.any { it.spawnSpecial == expectedType }
                    if (ok) {
                        simPassed++
                    } else {
                        println("FAIL match_orientation [$id]: expected=$expectedType local=${local?.expectedSpecial} detect=${detected.map { it.spawnSpecial }}")
                    }
                }
                "simulation" -> {
                    simTotal++
                    val board = parseBoard(sc)
                    val swap = parseSwap(sc.getJSONArray("swap"))
                    val mode = GameMode.valueOf(sc.getString("mode"))
                    val mods = parseModifiers(sc.optJSONArray("modifiers"))
                    val params = EventParameters(
                        selectedOfficialModeId = sc.optString("officialModeId").ifBlank { null },
                        activeModifiers = mods
                    )
                    val sim = CascadeSimulator.simulateSwap(
                        board = board,
                        pair = swap,
                        mode = mode,
                        params = params,
                        maxCascadeDepth = 1,
                        refillRng = null
                    )
                    var ok = true
                    if (sc.has("expectedIsCombo") && sim.isSpecialComboSwap != sc.getBoolean("expectedIsCombo")) ok = false
                    if (sc.has("expectedEstimated") && sim.cascadeEstimated != sc.getBoolean("expectedEstimated")) ok = false
                    if (sc.has("expectedGuaranteedWaves") && sim.guaranteedCascadeWaves != sc.getInt("expectedGuaranteedWaves")) ok = false
                    if (sc.has("expectedThawedFrozen") && sim.thawedFrozenCount != sc.getInt("expectedThawedFrozen")) ok = false
                    if (sc.has("expectedClearedExact") && sim.clearedCoords.size != sc.getInt("expectedClearedExact")) ok = false
                    if (sc.has("expectedMinCleared") && sim.clearedCoords.size < sc.getInt("expectedMinCleared")) ok = false
                    if (sc.has("expectedChargeUpperGtLower") && sc.getBoolean("expectedChargeUpperGtLower") && sim.chargeBlueUpper <= sim.chargeBlueLower) ok = false
                    if (sc.has("expectedMinOppRed") && sim.opponentRedCharge < sc.getInt("expectedMinOppRed")) ok = false
                    if (sc.has("expectedPreservedCoord")) {
                        val pc = sc.getJSONArray("expectedPreservedCoord")
                        val coord = CellCoord(pc.getInt(0), pc.getInt(1))
                        val cell = sim.finalBoard.cellAt(coord)
                        if (coord in sim.clearedCoords || cell !is CellContent.ColorPiece || cell.blocker.frozen) {
                            ok = false
                        }
                    }
                    if (ok) simPassed++ else println("FAIL simulation [$id]: sim=$sim")
                }
                "blocker_legal_and_sim" -> {
                    val board = parseBoard(sc)
                    val illegal = parseSwap(sc.getJSONArray("illegalSwap"))
                    legalSwapTotal++
                    if (MatchDetector.analyzeSwapLocal(board, illegal.a, illegal.b) == null) {
                        legalSwapPassed++
                    } else {
                        println("FAIL illegalSwap [$id]: should be rejected")
                    }

                    simTotal++
                    val swap = parseSwap(sc.getJSONArray("swap"))
                    val mode = GameMode.valueOf(sc.getString("mode"))
                    val sim = CascadeSimulator.simulateSwap(
                        board = board,
                        pair = swap,
                        mode = mode,
                        params = EventParameters(),
                        maxCascadeDepth = 1,
                        refillRng = null
                    )
                    var ok = true
                    if (sc.has("expectedMinBlockerHits") && sim.clearedBlockersCount < sc.getInt("expectedMinBlockerHits")) ok = false
                    if (sc.has("expectedUnlockedCoord")) {
                        val uc = sc.getJSONArray("expectedUnlockedCoord")
                        val cell = sim.finalBoard.cellAt(uc.getInt(0), uc.getInt(1))
                        if (cell !is CellContent.ColorPiece || cell.blocker.locked) ok = false
                    }
                    if (sc.has("expectedAnchoredCoord")) {
                        val ac = sc.getJSONArray("expectedAnchoredCoord")
                        val cell = sim.finalBoard.cellAt(ac.getInt(0), ac.getInt(1))
                        if (cell !is CellContent.ColorPiece || !cell.blocker.covered) ok = false
                    }
                    if (sc.has("expectedAboveCoordUnmoved")) {
                        val ab = sc.getJSONArray("expectedAboveCoordUnmoved")
                        val before = board.cellAt(ab.getInt(0), ab.getInt(1)) as? CellContent.ColorPiece
                        val after = sim.finalBoard.cellAt(ab.getInt(0), ab.getInt(1)) as? CellContent.ColorPiece
                        if (before == null || after == null || before.color != after.color) ok = false
                    }
                    if (ok) simPassed++ else println("FAIL blocker_legal_and_sim [$id]")
                }
                "vision_color" -> {
                    val rows = sc.getInt("rows")
                    val cols = sc.getInt("cols")
                    val gainR = sc.getDouble("warmGainR").toFloat()
                    val gainG = sc.getDouble("warmGainG").toFloat()
                    val gainB = sc.getDouble("warmGainB").toFloat()
                    val expectedArr = sc.getJSONArray("expectedColors")
                    val tileSize = 64
                    val imgW = cols * tileSize
                    val imgH = rows * tileSize
                    val pixels = IntArray(imgW * imgH) { 0xFF1B1C22.toInt() }
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val color = PieceColor.valueOf(expectedArr.getString(r * cols + c))
                            val (br, bg, bb) = baseRgbFor(color)
                            val wr = (br * gainR).toInt().coerceIn(0, 255)
                            val wg = (bg * gainG).toInt().coerceIn(0, 255)
                            val wb = (bb * gainB).toInt().coerceIn(0, 255)
                            val argb = (0xFF shl 24) or (wr shl 16) or (wg shl 8) or wb
                            drawRoundedCell(pixels, imgW, c * tileSize, r * tileSize, tileSize, argb)
                        }
                    }
                    val analysis = BoardSampler.analyzeGrid(
                        argbPixels = pixels,
                        imageWidth = imgW,
                        imageHeight = imgH,
                        roi = NormalizedRoi(0f, 0f, 1f, 1f),
                        rows = rows,
                        cols = cols,
                        activePalette = PieceColor.PALETTE_6,
                        normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
                        assistPrototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
                        assistOption = ColorBlindAssistOption.OFF,
                        currentProfile = ColorProfileKind.NORMAL,
                        enableSpecialDetector = true,
                        enableAdaptiveLab = true
                    )
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            cellTotal++
                            val expected = PieceColor.valueOf(expectedArr.getString(r * cols + c))
                            val cell = analysis.board.cellAt(r, c)
                            if (cell is CellContent.ColorPiece && cell.color == expected) {
                                cellCorrect++
                            } else if (cell is CellContent.SpecialPiece) {
                                falseSpecials++
                            }
                        }
                    }
                }
                "vision_special" -> {
                    specialCasesTotal++
                    val s = sc.getInt("tileSize")
                    val px = buildCrosshairTile(s)
                    val suppressed = SpecialDetector.detect(
                        argbPixels = px,
                        imageWidth = s,
                        imageHeight = s,
                        left = 0,
                        top = 0,
                        cellW = s,
                        cellH = s,
                        baseColor = PieceColor.BLUE,
                        detectMushrooms = false,
                        excludeRects = listOf(NormalizedRoi(0f, 0f, 1f, 1f))
                    )
                    val outside = SpecialDetector.detect(
                        argbPixels = px,
                        imageWidth = s,
                        imageHeight = s,
                        left = 0,
                        top = 0,
                        cellW = s,
                        cellH = s,
                        baseColor = PieceColor.BLUE,
                        detectMushrooms = false,
                        excludeRects = emptyList()
                    )
                    val expected = SpecialType.valueOf(sc.getString("expectedOutsideSpecial"))
                    if (suppressed.type == null && outside.type == expected) {
                        specialCasesPassed++
                    } else {
                        println("FAIL vision_special [$id]: suppressed=$suppressed outside=$outside")
                    }
                }
                "engine_eval" -> {
                    evalTotal++
                    RecommendationEngineV2.clearCache()
                    val board = parseBoard(sc)
                    val mode = GameMode.valueOf(sc.getString("mode"))
                    val movesSource = if (sc.has("movesSource")) MoveSource.valueOf(sc.getString("movesSource")) else MoveSource.SETUP
                    val params = EventParameters(
                        currentScore = sc.getInt("currentScore"),
                        targetScore = sc.getInt("targetScore"),
                        movesRemaining = sc.getInt("movesRemaining"),
                        movesSource = movesSource
                    )
                    val res = RecommendationEngineV2.evaluate(
                        board = board,
                        mode = mode,
                        params = params,
                        killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED),
                        thermalLevel = ThermalLevel.NORMAL,
                        maxSuggestions = 3
                    ) as EvaluationResult.Recommendations
                    val expectedSwap = parseSwap(sc.getJSONArray("expectedTopSwap")).canonical()
                    val top1 = res.moves.firstOrNull()
                    val okTop1 = top1 != null && top1.swap.canonical() == expectedSwap &&
                        (!sc.optBoolean("requireTop1Combo", false) || top1.isSpecialCombo) &&
                        (!sc.has("expectEarlyExit") || res.telemetry.earlyExit == sc.getBoolean("expectEarlyExit"))
                    if (okTop1) top1Match++ else println("FAIL top1 [$id]: got=${top1?.swap} combo=${top1?.isSpecialCombo} earlyExit=${res.telemetry.earlyExit}")
                    if (res.moves.take(3).any { it.swap.canonical() == expectedSwap }) top3Match++
                }
                else -> error("Unknown benchmark category: $cat")
            }
        }

        val cellAcc = if (cellTotal > 0) cellCorrect.toDouble() / cellTotal else 0.0
        val falseSpecialRate = if (cellTotal > 0) falseSpecials.toDouble() / cellTotal else 0.0
        val legalSwapRate = if (legalSwapTotal > 0) legalSwapPassed.toDouble() / legalSwapTotal else 0.0
        val simFidelity = if (simTotal > 0) simPassed.toDouble() / simTotal else 0.0
        val moveExactRate = if (moveCountTotal > 0) moveCountExact.toDouble() / moveCountTotal else 0.0
        val modeExactRate = if (modeFallbackTotal > 0) modeFallbackExact.toDouble() / modeFallbackTotal else 0.0
        val top1Rate = if (evalTotal > 0) top1Match.toDouble() / evalTotal else 0.0
        val top3Rate = if (evalTotal > 0) top3Match.toDouble() / evalTotal else 0.0

        println(
            "REPLAY_BENCHMARK: cellAcc=%.2f%% falseSpecial=%.2f%% specialExclude=%d/%d legalSwap=%.2f%% simFidelity=%.2f%% moveExact=%.2f%% modeFallback=%.2f%% top1=%.2f%% top3=%.2f%%"
                .format(
                    cellAcc * 100,
                    falseSpecialRate * 100,
                    specialCasesPassed,
                    specialCasesTotal,
                    legalSwapRate * 100,
                    simFidelity * 100,
                    moveExactRate * 100,
                    modeExactRate * 100,
                    top1Rate * 100,
                    top3Rate * 100
                )
        )

        assertTrue("Cell read accuracy too low: $cellAcc", cellAcc >= 0.90)
        assertTrue("False-special rate too high: $falseSpecialRate", falseSpecialRate <= 0.05)
        assertEquals(specialCasesTotal, specialCasesPassed)
        assertEquals("Illegal blocker swap rate must be 100% rejected", 1.0, legalSwapRate, 1e-6)
        assertEquals("Wave-1 simulation fidelity must be 100%", 1.0, simFidelity, 1e-6)
        assertEquals("Pip move-count exact match must be 100%", 1.0, moveExactRate, 1e-6)
        assertEquals("Mode fallback must be 100%", 1.0, modeExactRate, 1e-6)
        assertEquals("Top-1 agreement must be 100%", 1.0, top1Rate, 1e-6)
        assertEquals("Top-3 agreement must be 100%", 1.0, top3Rate, 1e-6)
    }

    private fun parseBoard(sc: JSONObject): BoardState {
        val rows = sc.getInt("rows")
        val cols = sc.getInt("cols")
        val gridArr = sc.getJSONArray("grid")
        val gridStr = (0 until gridArr.length()).joinToString("\n") { gridArr.getString(it) }
        var board = BoardState.fromTokens(rows, cols, gridStr)
        val blockers = sc.optJSONArray("blockers")
        if (blockers != null) {
            for (i in 0 until blockers.length()) {
                val b = blockers.getJSONObject(i)
                val r = b.getInt("row")
                val c = b.getInt("col")
                val state = BlockerState(
                    frozen = b.optBoolean("frozen", false),
                    locked = b.optBoolean("locked", false),
                    covered = b.optBoolean("covered", false)
                )
                val updated = when (val cell = board.cellAt(r, c)) {
                    is CellContent.ColorPiece -> cell.copy(blocker = state)
                    is CellContent.SpecialPiece -> cell.copy(blocker = state)
                    else -> cell
                }
                board = board.withCell(r, c, updated)
            }
        }
        return board
    }

    private fun parseSwap(arr: JSONArray): SwapPair =
        SwapPair(CellCoord(arr.getInt(0), arr.getInt(1)), CellCoord(arr.getInt(2), arr.getInt(3)))

    private fun parseModifiers(arr: JSONArray?): Set<ModifierId> {
        if (arr == null) return emptySet()
        return buildSet {
            for (i in 0 until arr.length()) add(ModifierId.valueOf(arr.getString(i)))
        }
    }

    private fun runPipScenario(totalSlots: Int, activeSlots: Int): com.example.vision.PipReading? {
        val w = 360
        val h = 720
        val pixels = IntArray(w * h) { 0xFF181C24.toInt() }
        val r = 9
        val pitch = 32
        val startX = (w - (totalSlots - 1) * pitch) / 2
        val cy = (h * 0.22f).toInt()
        val gold = 0xFFFFC107.toInt()
        val dimSocket = 0xFF5A4E30.toInt()
        for (i in 0 until totalSlots) {
            val cx = startX + i * pitch
            val argb = if (i < activeSlots) gold else dimSocket
            for (y in (cy - r)..(cy + r)) {
                for (x in (cx - r)..(cx + r)) {
                    val dx = x - cx
                    val dy = y - cy
                    if (dx * dx + dy * dy <= r * r) {
                        pixels[y * w + x] = argb
                    }
                }
            }
        }
        val strip = PipReader.autoLocateStrip(pixels, w, h, NormalizedRoi(0.05f, 0.30f, 0.95f, 0.85f))
        assertNotNull("Expected autoLocateStrip to find $totalSlots-pip strip", strip)
        return PipReader.readStrip(pixels, w, h, strip!!)
    }

    private fun baseRgbFor(color: PieceColor): Triple<Int, Int, Int> = when (color) {
        PieceColor.RED -> Triple(220, 48, 48)
        PieceColor.GREEN -> Triple(44, 186, 86)
        PieceColor.BLUE -> Triple(46, 128, 232)
        PieceColor.YELLOW -> Triple(232, 204, 48)
        PieceColor.ORANGE -> Triple(235, 134, 40)
        PieceColor.PURPLE -> Triple(162, 72, 214)
        PieceColor.WHITE -> Triple(238, 238, 240)
    }

    private fun drawRoundedCell(pixels: IntArray, imgW: Int, ox: Int, oy: Int, size: Int, argb: Int) {
        val margin = size / 8
        for (y in margin until size - margin) {
            val rowOff = (oy + y) * imgW
            for (x in margin until size - margin) {
                pixels[rowOff + ox + x] = argb
            }
        }
    }

    private fun buildCrosshairTile(size: Int): IntArray {
        val px = IntArray(size * size)
        val white = 0xFFFFFFFF.toInt()
        val dark = 0xFF14161C.toInt()
        val blue = 0xFF1E88E5.toInt()
        val cx = size / 2f
        val cy = size / 2f
        val rad = size / 2f
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = (x + 0.5f - cx) / rad
                val dy = (y + 0.5f - cy) / rad
                val rSq = dx * dx + dy * dy
                px[y * size + x] = when {
                    kotlin.math.abs(dy) < 0.15f && kotlin.math.abs(dx) in 0.26f..0.82f -> white
                    kotlin.math.abs(dx) < 0.15f && kotlin.math.abs(dy) in 0.26f..0.82f -> white
                    rSq in 0.42f..0.72f -> dark
                    rSq < 0.16f -> blue
                    else -> blue
                }
            }
        }
        return px
    }
}
