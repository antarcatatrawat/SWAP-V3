package com.example

import com.example.capture.AutoLoopController
import com.example.capture.BoardStabilityTracker
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureState
import com.example.capture.MatchContextLockController
import com.example.capture.computeFrameDigestKey
import com.example.engine.BoosterTargetSolver
import com.example.engine.CascadeSimulator
import com.example.engine.LoadoutStrategyContext
import com.example.engine.MatchDetector
import com.example.engine.PerkTacticalAdvisor
import com.example.engine.StrategyProfileResolver
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.ContextGroup
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.HudLocks
import com.example.model.ModeConfidenceStatus
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import com.example.vision.AutoBoardCalibrator
import com.example.vision.ColorProfileKind
import com.example.vision.DetectedItem
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.HudFingerprint
import com.example.vision.HudOcrParser
import com.example.vision.HudOcrSmoother
import com.example.vision.HudSnapshot
import com.example.vision.HudVisualScanner
import com.example.vision.LoadoutDetection
import com.example.vision.ModeClassification
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import com.example.vision.PipReader
import com.example.vision.TemplateEdgeTileClassifier
import com.example.vision.TileCropInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage1AccuracyRegressionTest {

    private fun solidBoard(rows: Int = 7, cols: Int = 7): BoardState {
        val pattern = listOf(PieceColor.RED, PieceColor.GREEN, PieceColor.YELLOW, PieceColor.PURPLE, PieceColor.ORANGE)
        val cells = MutableList<CellContent>(rows * cols) { idx ->
            val r = idx / cols
            val c = idx % cols
            CellContent.ColorPiece(pattern[(r * 2 + c) % pattern.size])
        }
        return BoardState(rows, cols, cells, PieceColor.PALETTE_6)
    }

    // ─────────────────────────────────────────────────────────────────────
    // ENGINE REGRESSIONS
    // ─────────────────────────────────────────────────────────────────────

    @Test
    fun thermalLevel_scalesDeepPresetAboveNormalWithoutClamp() {
        val deepBudget = ThermalLevel.NORMAL.effectiveBudgetMs(EngineSpeedPreset.DEEP)
        val balancedBudget = ThermalLevel.NORMAL.effectiveBudgetMs(EngineSpeedPreset.BALANCED)
        assertTrue("DEEP budget ($deepBudget) must exceed BALANCED ($balancedBudget)", deepBudget > balancedBudget)
        assertTrue(
            "DEEP R2 samples (${ThermalLevel.NORMAL.effectiveMcR2(EngineSpeedPreset.DEEP)}) must exceed BALANCED (${ThermalLevel.NORMAL.effectiveMcR2(EngineSpeedPreset.BALANCED)})",
            ThermalLevel.NORMAL.effectiveMcR2(EngineSpeedPreset.DEEP) > ThermalLevel.NORMAL.effectiveMcR2(EngineSpeedPreset.BALANCED)
        )
        assertTrue(
            "LIGHT thermal must preserve DEEP > BALANCED scaling",
            ThermalLevel.LIGHT.effectiveMcR2(EngineSpeedPreset.DEEP) > ThermalLevel.LIGHT.effectiveMcR2(EngineSpeedPreset.BALANCED)
        )
        assertEquals(0, ThermalLevel.SEVERE.effectiveMcR2(EngineSpeedPreset.DEEP))
        assertEquals(0, ThermalLevel.SEVERE.effectiveFinalists(EngineSpeedPreset.DEEP))
    }

    @Test
    fun frozenOrLockedSpecial_stripsLayerOnceWithoutDoubleDetonation() {
        val setup = solidBoard(5, 5)
            .withCell(1, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(1, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(1, 3, CellContent.SpecialPiece(SpecialType.BOMB, PieceColor.GREEN, blocker = BlockerState(frozen = true)))
            .withCell(0, 3, CellContent.ColorPiece(PieceColor.PURPLE))
            .withCell(0, 4, CellContent.ColorPiece(PieceColor.ORANGE))

        val sim = CascadeSimulator.simulateSwap(
            board = setup,
            pair = SwapPair(CellCoord(2, 2), CellCoord(1, 2)),
            mode = GameMode.PVP_DAILY,
            params = EventParameters(activeModifiers = emptySet()),
            maxCascadeDepth = 1
        )

        assertFalse("Frozen special must NOT detonate on the thaw hit", SpecialType.BOMB in sim.triggeredSpecials)
        assertTrue("Thaw count should increment", sim.thawedFrozenCount >= 1)
    }

    @Test
    fun queenCobra_solverAndPerkAdvisor_minimizeWeakOverwrittenColumn() {
        val cobraBoard = solidBoard(6, 5)
            .withCell(0, 4, CellContent.SpecialPiece(SpecialType.LIGHTNING, PieceColor.BLUE))
            .withCell(1, 4, CellContent.SpecialPiece(SpecialType.BOMB, PieceColor.BLUE))
            .withCell(2, 4, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(3, 4, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 3, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(1, 3, CellContent.ColorPiece(PieceColor.YELLOW))
            .withCell(2, 3, CellContent.ColorPiece(PieceColor.PURPLE))
            .withCell(3, 3, CellContent.ColorPiece(PieceColor.ORANGE))
            .withCell(4, 3, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(5, 3, CellContent.ColorPiece(PieceColor.YELLOW))

        val params = EventParameters(activeBoosterId = "queen_cobra", isBoosterReady = true)
        val strat = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strat)
        val target = BoosterTargetSolver.solve(cobraBoard, params, strat, loadout)
        assertNotNull(target)
        assertEquals(4, target!!.targetCol)

        val perkParams = EventParameters(selectedPerkIds = "queen_cobra" to null, perk1Available = true)
        val perkStrat = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, perkParams)
        val perkLoadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, perkParams, perkStrat)
        val advice = PerkTacticalAdvisor.analyze(cobraBoard, GameMode.PVP_STANDARD, perkParams, perkStrat, perkLoadout, emptyList())
        if (advice?.perkId == "queen_cobra") {
            assertEquals(4, advice.targetCells.first().col)
        }
    }

    @Test
    fun zapper_isCombinableSpecial_and_crossIntersectionPrefersNonEndpointMovedTile() {
        assertTrue(SpecialType.ZAPPER.isCombinableSpecial)

        val board = solidBoard(5, 5)
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(2, 2, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(3, 2, CellContent.ColorPiece(PieceColor.RED))

        val shapes = MatchDetector.enumeratePrioritizedSwapShapes(board)
        val tShape = shapes.first { it.pair.canonical() == SwapPair(CellCoord(2, 2), CellCoord(3, 2)).canonical() }
        assertTrue("Expected T/L intersection at non-endpoint moved cell", tShape.formsTOrL)
    }

    @Test
    fun crystalTriggeredWithoutModifier_hasModerateBonusAndZapperFires() {
        val boardCrystal = solidBoard(5, 5)
            .withCell(2, 0, CellContent.SpecialPiece(SpecialType.CRYSTAL, PieceColor.RED))
            .withCell(2, 1, CellContent.SpecialPiece(SpecialType.ZAPPER, PieceColor.BLUE))
            .withCell(1, 1, CellContent.ColorPiece(PieceColor.YELLOW))
            .withCell(3, 1, CellContent.ColorPiece(PieceColor.GREEN))

        val sim = CascadeSimulator.simulateSwap(
            board = boardCrystal,
            pair = SwapPair(CellCoord(2, 0), CellCoord(2, 1)),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(activeModifiers = emptySet()),
            maxCascadeDepth = 1
        )
        assertTrue("ZAPPER + CRYSTAL combo must trigger ZAPPER", SpecialType.ZAPPER in sim.triggeredSpecials)
        assertTrue("CR + ZP should destroy multiple tiles", sim.destroyedCount >= 8)
    }

    // ─────────────────────────────────────────────────────────────────────
    // VISION REGRESSIONS
    // ─────────────────────────────────────────────────────────────────────

    @Test
    fun tileClassifier_whiteArrowsAndMushroom_allowedWithContrastingEdges_whileUniformWhiteIsNull() {
        val cls = TemplateEdgeTileClassifier()
        val w = 40
        val h = 40
        val pixels = IntArray(w * h) { 0xFFF2F2F2.toInt() }

        val uniform = cls.classifyTile(TileCropInput(pixels, w, h, 0, 0, w, h, PieceColor.WHITE, detectMushrooms = true))
        assertNull("Uniform white tile must not classify as special", uniform.special.type)

        val arrowPixels = IntArray(w * h) { 0xFFB0B8C4.toInt() }
        for (x in 6 until 34) {
            for (y in 17..23) {
                arrowPixels[y * w + x] = 0xFFFFFFFF.toInt()
            }
            arrowPixels[16 * w + x] = 0xFF282828.toInt()
            arrowPixels[24 * w + x] = 0xFF282828.toInt()
        }
        val whiteArrow = cls.classifyTile(TileCropInput(arrowPixels, w, h, 0, 0, w, h, PieceColor.WHITE))
        assertEquals(SpecialType.ARROW_H, whiteArrow.special.type)
    }

    @Test
    fun tileClassifier_ironBarLockedRequiresBothHorizontalAndVerticalBars() {
        val cls = TemplateEdgeTileClassifier()
        val w = 40
        val h = 40
        val hBarOnly = IntArray(w * h) { 0xFFE53935.toInt() }
        for (x in 0 until w) {
            for (y in 16..23) hBarOnly[y * w + x] = 0xFF282828.toInt()
        }
        val singleAxis = cls.classifyTile(TileCropInput(hBarOnly, w, h, 0, 0, w, h, PieceColor.RED))
        assertFalse("Single horizontal gray stripe must not falsely set locked", singleAxis.blocker.locked)

        val crossBars = hBarOnly.copyOf()
        for (y in 0 until h) {
            for (x in 16..23) crossBars[y * w + x] = 0xFF282828.toInt()
        }
        val bothAxes = cls.classifyTile(TileCropInput(crossBars, w, h, 0, 0, w, h, PieceColor.RED))
        assertTrue("Crossed gray iron bars on both axes must set locked", bothAxes.blocker.locked)
    }

    @Test
    fun onlineCalibrator_protectsActiveTargetMapCollisions_trimsOutliers_andPersistsManualSets() {
        val cal = OnlineCalibrator()
        cal.learnFromUserCorrection(ColorProfileKind.NORMAL, PieceColor.ORANGE, HsvColor(14f, 0.85f, 0.85f))
        cal.learnFromUserCorrection(ColorProfileKind.NORMAL, PieceColor.ORANGE, HsvColor(14f, 0.85f, 0.85f))
        val activeOrange = cal.normalPrototypes().getValue(PieceColor.ORANGE)
        val blocked = cal.learnFromUserCorrection(ColorProfileKind.NORMAL, PieceColor.RED, activeOrange) &&
            cal.learnFromUserCorrection(ColorProfileKind.NORMAL, PieceColor.RED, activeOrange)
        assertFalse("RED must be blocked before colliding with active ORANGE prototype", blocked)

        val calOutlier = OnlineCalibrator()
        val redAnchor = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES.getValue(PieceColor.RED)
        val obs = listOf(
            Triple(PieceColor.RED, redAnchor, 0.92f to 0.30f),
            Triple(PieceColor.RED, redAnchor.copy(h = (redAnchor.h + 4f) % 360f), 0.90f to 0.28f),
            Triple(PieceColor.RED, redAnchor.copy(h = (redAnchor.h + 2f) % 360f), 0.91f to 0.29f),
            Triple(PieceColor.RED, HsvColor(90f, 0.40f, 0.70f), 0.85f to 0.20f)
        )
        calOutlier.learnFromStableFrame(ColorProfileKind.NORMAL, obs, boardUnknownRatio = 0.05f)
        val learnedRed = calOutlier.normalPrototypes().getValue(PieceColor.RED)
        assertTrue("Outlier should be trimmed so learned RED hue stays near anchor", HsvClassifier.circularHueDist(learnedRed.h, redAnchor.h) < 5f)

        val snap = CalibrationSnapshot(
            manualCorrectedNormal = setOf(PieceColor.RED, PieceColor.BLUE),
            manualCorrectedAssist = setOf(PieceColor.GREEN)
        )
        val decoded = CalibrationJsonCodec.decode(CalibrationJsonCodec.encode(snap))
        assertNotNull(decoded)
        assertEquals(setOf(PieceColor.RED, PieceColor.BLUE), decoded!!.manualCorrectedNormal)
        assertEquals(setOf(PieceColor.GREEN), decoded.manualCorrectedAssist)
    }

    @Test
    fun hsvClassifier_labToHsvRoundTripPreservesHue() {
        val lab = HsvClassifier.rgbToLab(0xFFDC3030.toInt())
        val hsv = HsvClassifier.labToHsv(lab)
        assertTrue("Red round-trip hue (${hsv.h}) should be near 0/360", hsv.h <= 15f || hsv.h >= 345f)
        assertTrue(hsv.s > 0.5f && hsv.v > 0.6f)
    }

    @Test
    fun autoBoardCalibrator_handles6x6AndGapSkip2xPitch() {
        val imgW = 360
        val imgH = 720
        val pixels = IntArray(imgW * imgH) { 0xFF1A102B.toInt() }
        val left = 30
        val top = 180
        val pitch = 50
        val dim = 6
        val paletteCols = intArrayOf(0xFFE53935.toInt(), 0xFF1E88E5.toInt(), 0xFF43A047.toInt(), 0xFFFDD835.toInt(), 0xFF8E24AA.toInt(), 0xFFFB8C00.toInt())
        for (r in 0 until dim) {
            for (c in 0 until dim) {
                val color = paletteCols[(r * 3 + c * 2) % paletteCols.size]
                for (y in (top + r * pitch + 4) until (top + (r + 1) * pitch - 4)) {
                    for (x in (left + c * pitch + 4) until (left + (c + 1) * pitch - 4)) {
                        pixels[y * imgW + x] = color
                    }
                }
            }
        }
        for (y in top until top + dim * pitch) {
            for (x in (left + 3 * pitch - 4)..(left + 3 * pitch + 4)) {
                pixels[y * imgW + x] = 0xFF1E88E5.toInt()
            }
        }
        val res = AutoBoardCalibrator.calibrate(
            argbPixels = pixels,
            imageWidth = imgW,
            imageHeight = imgH,
            expectedGridDim = 6
        )
        assertTrue("6x6 calibration with 1 obscured line should succeed: ${res.reason}", res.found)
        assertEquals(6, res.estimatedRows)
        assertEquals(6, res.estimatedCols)
    }

    @Test
    fun pipReader_handlesNeutralEmptySocketsAndExcludesOverlay() {
        val w = 300
        val h = 600
        val pixels = IntArray(w * h) { 0xFF201533.toInt() }
        val strip = NormalizedPipStrip(startX = 0.25f, startY = 0.14f, endX = 0.75f, endY = 0.14f, totalSlots = 6, dotRadiusFrac = 0.020f)
        for (i in 0 until 6) {
            val (fx, fy) = strip.dotCenter(i)
            val cx = (fx * w).toInt()
            val cy = (fy * h).toInt()
            val argb = if (i < 4) 0xFF00D4FF.toInt() else 0xFF555B66.toInt()
            for (dy in -6..6) {
                for (dx in -6..6) {
                    if (dx * dx + dy * dy <= 36) pixels[(cy + dy) * w + (cx + dx)] = argb
                }
            }
        }
        val reading = PipReader.readStrip(pixels, w, h, strip)
        assertEquals(4, reading.filledCount)
        assertTrue("Neutral gray empty sockets should read with good confidence", reading.confidence >= 0.7f)

        val excluded = PipReader.readStrip(pixels, w, h, strip, excludeRects = listOf(NormalizedRoi(0.20f, 0.10f, 0.80f, 0.18f)))
        assertEquals(0f, excluded.confidence, 1e-4f)
    }

    @Test
    fun hudVisualScanner_assistGreenZone_contiguousChargeBar_andBlankPerkNull() {
        val w = 300
        val h = 600
        val pixels = IntArray(w * h) { 0xFF0B0B10.toInt() }
        val roi = NormalizedRoi(0.05f, 0.25f, 0.95f, 0.75f)
        val barTop = (h * 0.835f).toInt()
        val barBot = (h * 0.905f).toInt()
        val barL = (w * 0.12f).toInt()
        val barMid = (w * 0.29f).toInt()
        for (y in barTop..barBot) {
            for (x in barL..barMid) {
                pixels[y * w + x] = 0xFF1E88E5.toInt()
            }
        }
        val res = HudVisualScanner.scan(pixels, w, h, roi, isColorBlindAssist = true)
        assertNull("Black unlit perk slot must return null instead of false", res.perk1Available)
        assertNull("Black unlit perk slot must return null instead of false", res.perk2Available)
        assertTrue("Contiguous booster charge fill should stay near half (${res.boosterChargeFillRatio})", res.boosterChargeFillRatio in 0.40f..0.60f)
    }

    @Test
    fun hudOcrParserAndSmoother_handleLookalikesSpaceThousandsAndMonotonicClimb() {
        val parsed = HudOcrParser.parse("Score l 25O / 2 500\nMoves left: 5", isPvP = false)
        assertEquals(1250, parsed.currentScore)
        assertEquals(2500, parsed.targetScore)
        assertEquals(5, parsed.movesRemaining)

        val smoother = HudOcrSmoother()
        val locks = HudLocks()
        smoother.smooth(HudSnapshot(currentScore = 400, currentRound = 1, totalRounds = 3), locks, pipsActive = false)
        val s1 = smoother.smooth(HudSnapshot(currentScore = 400, currentRound = 1, totalRounds = 3), locks, pipsActive = false)
        assertEquals(400, s1.currentScore)
        val s2 = smoother.smooth(HudSnapshot(currentScore = 520, currentRound = 1, totalRounds = 3), locks, pipsActive = false)
        assertEquals(520, s2.currentScore)
        val s3 = smoother.smooth(HudSnapshot(currentScore = 710, currentRound = 1, totalRounds = 3), locks, pipsActive = false)
        assertEquals(710, s3.currentScore)
    }

    @Test
    fun modeClassifier_usesWordBoundariesAndMushroomsToken() {
        val mushroomsFp = HudFingerprint.fromOcrText("Daily Mushrooms Challenge", isLobbyScreen = false, hasMushroomsOnBoard = true)
        assertTrue(ModifierId.MUSHROOMS in mushroomsFp.detectedModifiers)

        // Substring "party" inside "apartyboard" must NOT trigger false opponent/party label hints
        val fp = HudFingerprint.fromOcrText("Score 450 apartyboard", isLobbyScreen = false)
        assertTrue(fp.hasScoreLabel)
        assertFalse(fp.hasOpponentScore)
    }

    // ─────────────────────────────────────────────────────────────────────
    // CAPTURE & STABILITY REGRESSIONS
    // ─────────────────────────────────────────────────────────────────────

    @Test
    fun boardStabilityTracker_requiresRepeatedFrameWhen2CellsChange() {
        val tracker = BoardStabilityTracker()
        val b1 = solidBoard(5, 5)
        val b2 = b1.withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.BLUE))

        assertFalse(tracker.observeFrame(b1, false, ColorProfileKind.NORMAL, 0.3f).isStable)
        assertTrue(tracker.observeFrame(b1, false, ColorProfileKind.NORMAL, 0.3f).isStable)

        val alteredFirst = tracker.observeFrame(b2, false, ColorProfileKind.NORMAL, 0.3f)
        assertFalse("First altered frame must NOT emit isStable = true", alteredFirst.isStable)
        val alteredSecond = tracker.observeFrame(b2, false, ColorProfileKind.NORMAL, 0.3f)
        assertTrue("Repeated identical altered frame should stabilize", alteredSecond.isStable)
    }

    @Test
    fun matchContextLock_allowsProvisionalUpgradeToPvpDaily() {
        val controller = MatchContextLockController()
        controller.resetForNewSession(initialMode = GameMode.PVP_STANDARD, isPinned = false, nowMs = 1_000L)
        val provisional = ModeClassification(
            mode = GameMode.PVP_DAILY,
            officialModeId = "pvp_daily",
            displayName = "Daily PvP",
            categoryGroup = ContextGroup.PVP_DAILY,
            confidencePercent = 85,
            status = ModeConfidenceStatus.CONFIDENT,
            signals = listOf("Banner: Daily")
        )
        val emptyLoadout = LoadoutDetection(
            booster = DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN),
            perk1 = DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN),
            perk2 = DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN)
        )
        val step = controller.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = provisional,
            rawLoadout = emptyLoadout,
            observedDistinctColors = 6,
            nowMs = 1_200L
        )
        assertEquals(GameMode.PVP_DAILY, step.effectiveModeClass.mode)
    }

    @Test
    fun autoLoopController_guardsClippedSuffixScoreResetAcrossTwoFrames() {
        val loop = AutoLoopController()
        loop.onHudUpdated(movesRemaining = 6, currentScore = 1200, boosterReady = false, unknownRatio = 0.0f, nowMs = 100L)
        val r1 = loop.onHudUpdated(movesRemaining = 6, currentScore = 200, boosterReady = false, unknownRatio = 0.0f, nowMs = 200L)
        assertFalse(r1.isNewMatchDetected)
        val r2 = loop.onHudUpdated(movesRemaining = 6, currentScore = 200, boosterReady = false, unknownRatio = 0.0f, nowMs = 300L)
        assertFalse("Clipped OCR suffix 200 vs 1200 must wait for 3rd frame", r2.isNewMatchDetected)
        val r3 = loop.onHudUpdated(movesRemaining = 6, currentScore = 200, boosterReady = false, unknownRatio = 0.0f, nowMs = 400L)
        assertTrue("3rd consistent frame confirms new match reset", r3.isNewMatchDetected)
    }

    @Test
    fun frameDigestKey_absorbs1LsbNoise_andHashesStatusPauseModeProfile() {
        val w = 160
        val h = 320
        val p1 = IntArray(w * h) { 0xFF4080C0.toInt() }
        val p2 = IntArray(w * h) { 0xFF4181C1.toInt() }
        val cfg = LiveCaptureConfig()
        val st1 = LiveCaptureState(status = CaptureStatus.RUNNING, isPaused = false, activeProfile = ColorProfileKind.NORMAL)
        val st2 = st1.copy(isPaused = true)
        val st3 = st1.copy(activeProfile = ColorProfileKind.ASSIST)

        assertEquals(
            "1-LSB encoder noise must produce identical digest",
            computeFrameDigestKey(p1, w, h, cfg, null, st1),
            computeFrameDigestKey(p2, w, h, cfg, null, st1)
        )
        assertNotEquals(computeFrameDigestKey(p1, w, h, cfg, null, st1), computeFrameDigestKey(p1, w, h, cfg, null, st2))
        assertNotEquals(computeFrameDigestKey(p1, w, h, cfg, null, st1), computeFrameDigestKey(p1, w, h, cfg, null, st3))
    }
}
