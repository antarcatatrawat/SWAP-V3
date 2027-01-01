package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayMarkerView
import com.example.engine.BoosterTargetRecommendation
import com.example.engine.BoosterTargetType
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.engine.TimingAdvice
import com.example.model.BoardState
import com.example.model.BoosterActionKind
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.LocalTrainingDataset
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.TurnOutcomeSample
import com.example.ui.CalibrationAuditCalculator
import com.example.vision.EnsembleTileClassifier
import com.example.vision.NormalizedRoi
import com.example.vision.PhysicsDiffValidator
import com.example.vision.RoiTrackingStatus
import com.example.vision.SpecialDetection
import com.example.vision.SpecialDetector
import com.example.vision.StructuralShapeTileChecker
import com.example.vision.TileClassificationResult
import com.example.vision.TileClassifier
import com.example.vision.TileCropInput
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class Stage6AuditRemediationTest {

    @Test
    fun structuralShapeTileChecker_isIndependentAndFlagsEnsembleDisagreement() {
        val size = 48
        val pixels = IntArray(size * size)
        val cx = size / 2f
        val cy = size / 2f
        val half = size / 2f
        // Synthetic bright horizontal arrow bar across dark background
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dy = kotlin.math.abs((y - cy) / half)
                val dx = kotlin.math.abs((x - cx) / half)
                pixels[y * size + x] = if (dy < 0.14f && dx < 0.85f) 0xFFFFFFFF.toInt() else 0xFF1E3A5F.toInt()
            }
        }
        val input = TileCropInput(
            argbPixels = pixels,
            imageWidth = size,
            imageHeight = size,
            left = 0,
            top = 0,
            cellW = size,
            cellH = size,
            baseColor = PieceColor.BLUE
        )
        val secondary = StructuralShapeTileChecker().classifyTile(input)
        assertEquals(SpecialType.ARROW_H, secondary.special.type)

        // Primary disagrees by returning BOMB at moderate confidence (< 0.84)
        val disagreePrimary = object : TileClassifier {
            override val name = "stub-primary"
            override fun classifyTile(input: TileCropInput) =
                TileClassificationResult(SpecialDetection(SpecialType.BOMB, 0.78f))
        }
        val fused = EnsembleTileClassifier(disagreePrimary, StructuralShapeTileChecker()).classifyTile(input)
        assertTrue("Expected EnsembleTileClassifier to flag specialUncertain on real disagreement", fused.specialUncertain)
        assertTrue("Expected damped confidence < 0.78f, got ${fused.special.confidence}", fused.special.confidence < 0.78f)
    }

    @Test
    fun specialDetector_perCallOverrideDoesNotMutateDefaultClassifier() {
        SpecialDetector.resetToDefaultClassifier()
        val before = SpecialDetector.activeClassifierName()
        val size = 32
        val pixels = IntArray(size * size) { 0xFF3366CC.toInt() }
        val r = SpecialDetector.detectTile(
            argbPixels = pixels,
            imageWidth = size,
            imageHeight = size,
            left = 0,
            top = 0,
            cellW = size,
            cellH = size,
            baseColor = PieceColor.BLUE,
            detectMushrooms = false,
            enableCrossCheckOverride = true
        )
        assertNull(r.special.type)
        assertEquals("Global activeClassifierName must stay untouched", before, SpecialDetector.activeClassifierName())
    }

    @Test
    fun physicsDiffValidator_alternateMoveGuardAvoidsFalseBlockers() {
        val pre = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B G Y P O R
                G Y R B O P G
                B B R B Y R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent(),
            palette = PieceColor.PALETTE_6
        )
        // User ignored recommended swap (2,2)<->(2,3) and changed 4 unrelated cells at bottom-right
        val post = pre
            .withCell(6, 3, CellContent.ColorPiece(PieceColor.PURPLE))
            .withCell(6, 4, CellContent.ColorPiece(PieceColor.YELLOW))
            .withCell(6, 5, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(6, 6, CellContent.ColorPiece(PieceColor.ORANGE))

        val report = PhysicsDiffValidator.auditTransition(
            preBoard = pre,
            recommendedSwap = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            postBoard = post,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(selectedOfficialModeId = "pvp_standard", movesRemaining = 5)
        )
        assertTrue("Alternate move should not be flagged as physics mismatch", report.isPhysicsConsistent)
        assertTrue("Alternate move must not create false-blocker flags", report.flaggedFalseBlockers.isEmpty())
        assertFalse("Alternate move should not be treated as reliable for refill learning", report.isReliableForLearning)
    }

    @Test
    fun overlayMarkerView_placesAllRimPillsWithoutOverlapOnTightTopMargin() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val view = OverlayMarkerView(context)
        view.syncDisplayBounds(1080, 1920, preferCapturedBounds = true)
        view.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY)
        )
        view.layout(0, 0, 1080, 1920)

        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B G Y P O R
                G Y R B O P G
                B B R B Y R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent(),
            palette = PieceColor.PALETTE_6
        )
        val recEval = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "daily_default", movesRemaining = 1),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false, enableBeam2Ply = false)
        ) as EvaluationResult.Recommendations
        val enhanced = recEval.copy(
            timingAdvice = TimingAdvice(
                shortChip = "AKTIFKAN",
                detail = "Siap",
                actionKind = BoosterActionKind.ACTIVATE_NOW,
                pillLabel = "Booster Siap",
                chargeProgressText = "Penuh"
            ),
            boosterTarget = BoosterTargetRecommendation(
                boosterId = "row_clear",
                boosterShortName = "Baris",
                targetType = BoosterTargetType.ROW,
                readinessScore = 88,
                readinessThreshold = 70,
                isReadyToActivate = true,
                shortLabel = "Baris 3",
                detailReason = "Nilai tinggi pada baris 3",
                targetRow = 2
            )
        )
        val state = LiveCaptureState(
            status = CaptureStatus.RUNNING,
            roi = NormalizedRoi(0.05f, 0.14f, 0.95f, 0.66f),
            roiTrackingStatus = RoiTrackingStatus.LOCKED,
            effectiveParams = EventParameters(selectedOfficialModeId = "daily_default", movesRemaining = 1),
            lastCapturedBoard = board,
            lastEvaluation = enhanced,
            recommendations = enhanced.moves,
            primaryRecommendation = enhanced.moves.first()
        )
        view.render(state, LiveCaptureConfig(mode = GameMode.PVP_DAILY, rows = 7, cols = 7))
        val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bmp))

        val excludes = view.lastExcludeRectsSnapshot()
        assertTrue("Expected >= 4 rim pill exclude rects, got ${excludes.size}", excludes.size >= 4)
        assertTrue(excludes.all { it.isValidExclude() })
        // Check no pair of pills heavily overlaps (with small allowance for the shared pad=0.004f)
        for (i in excludes.indices) {
            for (j in i + 1 until excludes.size) {
                val a = excludes[i]
                val b = excludes[j]
                val overlapW = minOf(a.right, b.right) - maxOf(a.left, b.left)
                val overlapH = minOf(a.bottom, b.bottom) - maxOf(a.top, b.top)
                val heavilyOverlaps = overlapW > 0.015f && overlapH > 0.012f
                assertFalse("Pill $i ($a) heavily overlaps pill $j ($b)", heavilyOverlaps)
            }
        }
    }

    @Test
    fun calibrationAuditCalculator_handlesFiveColorPaletteAndQuickBenchmarkPreservesValidOutput() {
        val fiveRows = listOf(
            "R B G Y O R B",
            "G Y O R B G Y",
            "B G R O Y B G",
            "O R B G R Y O",
            "Y O G B Y R G",
            "R B Y O G B Y",
            "G Y R B O G R"
        )
        val turn = TurnOutcomeSample(
            timestampMs = 100L,
            mode = GameMode.PVP_STANDARD,
            officialModeId = "pvp_standard",
            rows = 7,
            cols = 7,
            paletteSize = 5,
            preBoardTokens = fiveRows,
            expectedEv = 90.0,
            expectedP25 = 60.0,
            expectedP90 = 130.0,
            predictedDeadRisk = 0.08,
            observedScoreDelta = 95,
            observedPostBoardTokens = fiveRows
        )
        val summary = CalibrationAuditCalculator.compute(LocalTrainingDataset(turnOutcomes = listOf(turn)))
        assertEquals(1, summary.deadRiskReport?.sampleCount)
        assertTrue(summary.deadRiskReport!!.brierScore in 0.0..1.0)

        val bench = CalibrationAuditCalculator.runQuickOracleBenchmark(oracleSamples = 12)
        assertEquals(2, bench.caseCount)
        assertEquals(3, bench.meanRegretByPreset.size)
        // Confirm StructuralShapeTileChecker bomb silhouette sanity (non-crashing)
        val bSize = 40
        val bombPx = IntArray(bSize * bSize)
        val c = bSize / 2f
        for (y in 0 until bSize) {
            for (x in 0 until bSize) {
                val dist = hypot((x - c).toDouble(), (y - c).toDouble()) / c
                bombPx[y * bSize + x] = when {
                    dist < 0.36 -> 0xFFFFFFFF.toInt()
                    dist < 0.85 -> 0xFF1A1A1A.toInt()
                    else -> 0xFF2B6CB0.toInt()
                }
            }
        }
        val bombRes = StructuralShapeTileChecker().classifyTile(
            TileCropInput(bombPx, bSize, bSize, 0, 0, bSize, bSize, PieceColor.BLUE)
        )
        assertEquals(SpecialType.BOMB, bombRes.special.type)
    }
}
