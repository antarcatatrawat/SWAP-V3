package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.capture.AutoLoopController
import com.example.capture.LiveCaptureHudCoordinator
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.CalibrationStore
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModeConfidenceStatus
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.vision.BlockerDigitMatcher
import com.example.vision.DetectedItem
import com.example.vision.EnsembleTileClassifier
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.HudOcrReader
import com.example.vision.HudVisualScanner
import com.example.vision.Int8TileClassifierPlugin
import com.example.vision.Int8TileModelBackend
import com.example.vision.LabColor
import com.example.vision.LoadoutDetection
import com.example.vision.NormalizedRoi
import com.example.vision.PhysicsDiffValidator
import com.example.vision.SpecialDetection
import com.example.vision.TemporalLabEma
import com.example.vision.TileClassificationResult
import com.example.vision.TileClassifier
import com.example.vision.TileCropInput
import com.example.vision.TileNeuralLogits
import com.example.vision.VisualLoadoutMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Stage4VisionAndMlTest {

    @Test
    fun ciede2000_geometricMedian_andCellBelief_behaveAccurately() {
        // Official Sharma-Wu-Dalal CIEDE2000 reference pair #1: (50, 2.6772, -79.7751) vs (50, 0.0, -82.7485) -> 2.0425
        val refDe00 = HsvClassifier.deltaE2000(
            LabColor(50f, 2.6772f, -79.7751f),
            LabColor(50f, 0f, -82.7485f)
        )
        assertEquals(2.0425f, refDe00, 0.005f)

        // CIEDE2000 compresses hue distortion in blue/violet vs deltaE76
        val blueLab = HsvClassifier.hsvToLab(HsvColor(205f, 0.85f, 0.90f))
        val slightShiftLab = HsvClassifier.hsvToLab(HsvColor(210f, 0.84f, 0.89f))
        val redLab = HsvClassifier.hsvToLab(HsvColor(356f, 0.86f, 0.72f))
        val deSame = HsvClassifier.deltaE2000(blueLab, slightShiftLab)
        val deDiff = HsvClassifier.deltaE2000(blueLab, redLab)
        assertTrue("Similar blues should have low ΔE00 ($deSame)", deSame < 10f)
        assertTrue("Blue vs Red should have large ΔE00 ($deDiff)", deDiff > 40f)

        // Geometric median rejects outlier white sparkles inside a vivid green patch
        val greenArgb = (0xFF shl 24) or (35 shl 16) or (210 shl 8) or 50
        val sparkleArgb = (0xFF shl 24) or (255 shl 16) or (255 shl 8) or 255
        val pixels = IntArray(20) { i -> if (i < 3) sparkleArgb else greenArgb }
        val med = HsvClassifier.geometricMedianHsv(pixels, pixels.size)
        assertTrue("Geometric median hue should stay near green (${med.h})", med.h in 100f..145f)
        assertTrue("Geometric median saturation should stay high (${med.s})", med.s >= 0.65f)

        // Top-2 CellBelief sums <= 1 with distinct runner-up
        val res = HsvClassifier.classifyWithBelief(
            hsv = HsvColor(36f, 0.80f, 0.90f),
            activePalette = PieceColor.PALETTE_6,
            prototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        )
        assertTrue(res.belief.topProb in 0.40f..1.0f)
        assertTrue(res.belief.topProb + res.belief.runnerUpProb <= 1.001f)
        assertNotNull(res.belief.runnerUpColor)

        // Palette collapse guard penalizes confidence when two chromatic prototypes collapse < 14 ΔE00
        val collapsedLabs = mapOf(
            PieceColor.RED to LabColor(50f, 60f, 30f),
            PieceColor.ORANGE to LabColor(51f, 58f, 31f),
            PieceColor.YELLOW to LabColor(90f, -5f, 85f),
            PieceColor.GREEN to LabColor(70f, -60f, 55f),
            PieceColor.BLUE to LabColor(55f, -5f, -45f),
            PieceColor.PURPLE to LabColor(48f, 45f, -45f)
        )
        val penalized = HsvClassifier.classifyWithBelief(
            hsv = HsvColor(20f, 0.82f, 0.84f),
            activePalette = PieceColor.PALETTE_6,
            prototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            labPrototypes = collapsedLabs
        )
        assertTrue("Collapsed prototypes must incur collapse penalty", penalized.paletteCollapsePenalty > 0f)
    }

    @Test
    fun temporalLabEma_dampensShimmer_andSnapsOnSwap() {
        val ema = TemporalLabEma(alpha = 0.35f, snapDeltaE2000 = 20f)
        val base = HsvColor(200f, 0.82f, 0.92f)
        val first = ema.filterHsv(7, 7, 2, 3, base)
        assertEquals(base.h, first.h, 0.01f)

        // Slight frame shimmer (±4 deg) is damped toward prior
        val shimmer = HsvColor(205f, 0.80f, 0.90f)
        val damped = ema.filterHsv(7, 7, 2, 3, shimmer)
        assertTrue("Damped hue (${damped.h}) should lie strictly between base and shimmer", damped.h < shimmer.h && damped.h >= base.h)

        // Real swap to vivid red (> 20 ΔE00) snaps immediately without muddy averaging
        val red = HsvColor(356f, 0.88f, 0.72f)
        val snapped = ema.filterHsv(7, 7, 2, 3, red)
        assertTrue(
            "Swap hue (${snapped.h}) should snap to red without blending through green",
            HsvClassifier.circularHueDist(snapped.h, red.h) < 5f
        )
    }

    @Test
    fun int8TilePlugin_andEnsembleCrossCheck_handleReadyFallbackAndDisagreement() {
        val dummyPixels = IntArray(40 * 40) { (0xFF shl 24) or (20 shl 16) or (120 shl 8) or 220 }
        val input = TileCropInput(dummyPixels, 40, 40, 0, 0, 40, 40, PieceColor.BLUE)

        val unreadyBackend = object : Int8TileModelBackend {
            override val modelName: String = "unbundled"
            override fun isReady(): Boolean = false
            override fun infer(input: TileCropInput): TileNeuralLogits? = null
        }
        val unreadyPlugin = Int8TileClassifierPlugin(unreadyBackend)
        assertEquals("template-edge-v2", unreadyPlugin.name)
        val fallbackOut = unreadyPlugin.classifyTile(input)
        assertNull(fallbackOut.special.type)

        val readyBackend = object : Int8TileModelBackend {
            override val modelName: String = "tiles-v1-int8"
            override fun isReady(): Boolean = true
            override fun infer(input: TileCropInput): TileNeuralLogits {
                val sp = FloatArray(SpecialType.entries.size + 1) { -6f }
                sp[SpecialType.BOMB.ordinal] = 4.5f
                val bl = floatArrayOf(-5f, 3.2f, -5f) // locked = true
                val digits = FloatArray(10) { -5f }.apply { this[4] = 4.0f }
                return TileNeuralLogits(
                    specialLogits = sp,
                    blockerLogits = bl,
                    counterDigitsLogits = digits
                )
            }
        }
        val plugin = Int8TileClassifierPlugin(readyBackend)
        assertEquals("int8:tiles-v1-int8", plugin.name)
        val nnOut = plugin.classifyTile(input)
        assertEquals(SpecialType.BOMB, nnOut.special.type)
        assertTrue(nnOut.blocker.locked)
        assertEquals(4, nnOut.blocker.counter)

        // Two-model disagreement below 0.84 confidence must flag specialUncertain = true
        val primary = object : TileClassifier {
            override val name = "p"
            override fun classifyTile(input: TileCropInput) =
                TileClassificationResult(SpecialDetection(SpecialType.ARROW_H, 0.76f))
        }
        val secondary = object : TileClassifier {
            override val name = "s"
            override fun classifyTile(input: TileCropInput) =
                TileClassificationResult(SpecialDetection(SpecialType.BOMB, 0.72f))
        }
        val ensemble = EnsembleTileClassifier(primary, secondary)
        val ensRes = ensemble.classifyTile(input)
        assertTrue("Disagreement should raise specialUncertain", ensRes.specialUncertain)
        assertTrue(ensRes.special.confidence < 0.76f)
    }

    @Test
    fun blockerDigitMatcher_recognizes7SegmentDigits_insideTileCrop() {
        fun renderDigitTile(segmentsOn: Set<Int>): TileCropInput {
            val w = 60
            val h = 60
            val px = IntArray(w * h) { (0xFF shl 24) or (25 shl 16) or (25 shl 8) or 30 }
            val x0 = (w * 0.28f).toInt()
            val x1 = (w * 0.72f).toInt()
            val y0 = (h * 0.22f).toInt()
            val y1 = (h * 0.78f).toInt()
            val white = (0xFF shl 24) or (250 shl 16) or (250 shl 8) or 250
            for (y in y0 until y1) {
                val ny = (y - y0).toFloat() / (y1 - y0)
                for (x in x0 until x1) {
                    val nx = (x - x0).toFloat() / (x1 - x0)
                    val seg = when {
                        ny < 0.20f && nx in 0.18f..0.82f -> 0
                        ny in 0.16f..0.48f && nx >= 0.68f -> 1
                        ny in 0.52f..0.84f && nx >= 0.68f -> 2
                        ny >= 0.80f && nx in 0.18f..0.82f -> 3
                        ny in 0.52f..0.84f && nx <= 0.32f -> 4
                        ny in 0.16f..0.48f && nx <= 0.32f -> 5
                        ny in 0.42f..0.58f && nx in 0.18f..0.82f -> 6
                        else -> -1
                    }
                    if (seg in segmentsOn) {
                        px[y * w + x] = white
                    }
                }
            }
            return TileCropInput(px, w, h, 0, 0, w, h, null)
        }

        // Digit 3: segs 0,1,2,3,6; Digit 5: segs 0,5,6,2,3; Digit 7: segs 0,1,2
        assertEquals(3, BlockerDigitMatcher.matchDigit(renderDigitTile(setOf(0, 1, 2, 3, 6))))
        assertEquals(5, BlockerDigitMatcher.matchDigit(renderDigitTile(setOf(0, 5, 6, 2, 3))))
        assertEquals(7, BlockerDigitMatcher.matchDigit(renderDigitTile(setOf(0, 1, 2))))
    }

    @Test
    fun visualLoadoutMatcher_recoversMissingOcrBoosterAndPerks() {
        val w = 120
        val h = 60
        // Bright gold core slot ~ hue 48 (matches Golden tier / Colonel McQuack / Rocket)
        val goldPx = IntArray(w * h) { (0xFF shl 24) or (240 shl 16) or (200 shl 8) or 30 }
        val boosterSig = VisualLoadoutMatcher.extractSignature(goldPx, w, h, 0, 0, w, h)
        // Vivid green slot ~ hue 120 (matches Shuffle perk)
        val greenPx = IntArray(w * h) { (0xFF shl 24) or (35 shl 16) or (220 shl 8) or 50 }
        val perkSig = VisualLoadoutMatcher.extractSignature(greenPx, w, h, 0, 0, w, h)

        val unknownOcr = LoadoutDetection(
            booster = DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN, ""),
            perk1 = DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN, ""),
            perk2 = DetectedItem(null, 0, ModeConfidenceStatus.UNKNOWN, "")
        )
        val fused = VisualLoadoutMatcher.fuseDetectionWithVisual(
            ocrDetection = unknownOcr,
            boosterSig = boosterSig,
            perk1Sig = perkSig,
            perk2Sig = null
        )
        assertNotNull("Visual fusion should fill unknown booster", fused.booster.item)
        assertNotNull("Visual fusion should fill unknown perk 1", fused.perk1.item)
        assertTrue(fused.autoUpdated)
    }

    @Test
    fun physicsDiffValidator_detectsConsistentCascadeVsFullBoardReset() {
        val pre = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B G Y O P R
                G O B R Y G O
                R R Y B G P R
                O Y R G B O Y
                B G O P R Y B
                P R B O G R P
                Y O G R P B Y
            """.trimIndent()
        )
        // Swap (2,2)=Y with (3,2)=R -> matches R at (2,0),(2,1),(2,2)
        val swap = SwapPair(CellCoord(2, 2), CellCoord(3, 2))

        val postConsistent = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                G O B Y O P R
                Y P G R Y G O
                O B B B G P R
                O Y Y G B O Y
                B G O P R Y B
                P R B O G R P
                Y O G R P B Y
            """.trimIndent()
        )
        val reportGood = PhysicsDiffValidator.auditTransition(
            preBoard = pre,
            recommendedSwap = swap,
            postBoard = postConsistent,
            mode = GameMode.PVP_DAILY,
            params = EventParameters()
        )
        assertTrue(reportGood.isPhysicsConsistent)
        assertTrue(reportGood.isReliableForLearning)
        assertTrue(reportGood.clearedCoordsVerified >= 3)

        // Unchanged board at swap coords with a newly locked post cell triggers false blocker flag
        val postBlocked = pre.withCell(
            2,
            0,
            CellContent.ColorPiece(PieceColor.RED, blocker = BlockerState(locked = true))
        )
        val reportBad = PhysicsDiffValidator.auditTransition(
            preBoard = pre,
            recommendedSwap = swap,
            postBoard = postBlocked,
            mode = GameMode.PVP_DAILY,
            params = EventParameters()
        )
        assertFalse(reportBad.isPhysicsConsistent)
        assertFalse(reportBad.isReliableForLearning)
        assertTrue(reportBad.flaggedFalseBlockers.isNotEmpty())
    }

    @Test
    fun hudAdaptiveAnchors_ocrFiltering_andMultiCueOpponentTurn_workCorrectly() {
        // 1. Wide tablet adaptive HUD anchoring hugs board ROI instead of screen corners
        val phoneBands = HudVisualScanner.computeHudAnchorBands(1080, 2400, NormalizedRoi(0.04f, 0.25f, 0.96f, 0.77f))
        assertEquals(0.04f, phoneBands.leftMinFrac, 0.001f)
        assertEquals(0.96f, phoneBands.rightMaxFrac, 0.001f)

        val tabletBands = HudVisualScanner.computeHudAnchorBands(1600, 1200, NormalizedRoi(0.25f, 0.20f, 0.75f, 0.80f))
        assertTrue("Tablet left band (${tabletBands.leftMinFrac}) should align near board ROI left", tabletBands.leftMinFrac > 0.18f)
        assertTrue("Tablet right band (${tabletBands.rightMaxFrac}) should align near board ROI right", tabletBands.rightMaxFrac < 0.82f)

        // 2. OCR pixel preprocessing boosts contrast on low-contrast input without overflow
        val w = 12
        val h = 6
        val lowContrast = IntArray(w * h) { i ->
            val v = if (i % 3 == 0) 140 else 80
            (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        }
        val enhanced = HudOcrReader.preprocessCropPixels(lowContrast, w, h)
        assertEquals(lowContrast.size, enhanced.size)
        val centerLumaHigh = ((enhanced[2 * w + 3] shr 16) and 0xFF)
        val centerLumaLow = ((enhanced[2 * w + 4] shr 16) and 0xFF)
        assertTrue("Stretched contrast should widen delta ($centerLumaHigh vs $centerLumaLow)", centerLumaHigh - centerLumaLow > 60)

        // 3. OCR element noise filter drops tiny low-confidence water specks while keeping numerals
        val tokens = listOf(
            HudOcrReader.OcrTokenSample("SCORE", 0.95f, 24),
            HudOcrReader.OcrTokenSample("1,250", 0.92f, 26),
            HudOcrReader.OcrTokenSample("'", 0.30f, 6),
            HudOcrReader.OcrTokenSample("x", 0.55f, 7),
            HudOcrReader.OcrTokenSample("4/7", 0.88f, 10)
        )
        val kept = HudOcrReader.filterOcrElementTokens(tokens)
        assertTrue(kept.contains("SCORE"))
        assertTrue(kept.contains("1,250"))
        assertTrue(kept.contains("4/7"))
        assertFalse(kept.contains("'"))
        assertFalse(kept.contains("x"))

        // 4. Multi-frame visual opponent turn requires 2 non-dark frames and stops on dark frame
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val coordinator = LiveCaptureHudCoordinator(
            store = CalibrationStore(ctx),
            autoLoop = AutoLoopController()
        )
        assertFalse(coordinator.updateOpponentTurnState(isVeryDark = false, isOpponentTurnVisual = true, isPvpOpponentActive = true, nowMs = 1000L))
        assertTrue(coordinator.updateOpponentTurnState(isVeryDark = false, isOpponentTurnVisual = true, isPvpOpponentActive = true, nowMs = 1400L))
        assertFalse(coordinator.updateOpponentTurnState(isVeryDark = true, isOpponentTurnVisual = true, isPvpOpponentActive = true, nowMs = 1800L))
    }
}
