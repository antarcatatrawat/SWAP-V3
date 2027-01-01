package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.LivePhysicsAuditStats
import com.example.capture.OverlayMarkerView
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.engine.TimingAdvice
import com.example.model.BoardState
import com.example.model.BoosterActionKind
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.CellPatchSample
import com.example.model.EngineTelemetry
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.LocalTrainingDataset
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.TurnOutcomeSample
import com.example.ui.CalibrationAuditCalculator
import com.example.vision.BoardSampler
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.LabColor
import com.example.vision.NormalizedRoi
import com.example.vision.RoiTrackingStatus
import com.example.vision.SampledCellInfo
import com.example.vision.SpecialDetection
import com.example.vision.SpecialDetector
import com.example.vision.TileClassificationResult
import com.example.vision.TileClassifier
import com.example.vision.TileCropInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class Stage5CrossCheckAuditAndOverlayTest {

    @Test
    fun killSwitchEnableSpecialCrossCheck_defaultsTrueAndRoundTripsFalse() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = CalibrationStore(context)
        assertTrue(KillSwitchConfig().enableSpecialCrossCheck)

        val saved = CalibrationSnapshot(
            killSwitch = KillSwitchConfig(enableSpecialCrossCheck = false)
        )
        store.save(saved)
        val reloaded = store.load()
        assertFalse(reloaded.killSwitch.enableSpecialCrossCheck)

        val exported = store.exportJson()
        assertTrue(exported.contains("\"specXCheck\":false"))
        val imported = store.importJson(exported)
        assertNotNull(imported)
        assertFalse(imported!!.killSwitch.enableSpecialCrossCheck)

        // Clean back to true default
        store.save(CalibrationSnapshot(killSwitch = KillSwitchConfig(enableSpecialCrossCheck = true)))
        assertTrue(store.load().killSwitch.enableSpecialCrossCheck)
    }

    @Test
    fun boardSampler_propagatesSpecialUncertainToSpecialAndColorPieces() {
        val w = 140
        val h = 140
        val pixels = IntArray(w * h) { 0xFF1E88E5.toInt() } // Solid blue
        val stub = object : TileClassifier {
            override val name: String = "test_uncertain_stub"
            override fun classifyTile(input: TileCropInput): TileClassificationResult {
                return if (input.left < w / 3 && input.top < h / 3) {
                    TileClassificationResult(
                        special = SpecialDetection(SpecialType.BOMB, 0.85f),
                        specialUncertain = true
                    )
                } else {
                    TileClassificationResult(
                        special = SpecialDetection(null, 0f),
                        specialUncertain = true
                    )
                }
            }
        }
        SpecialDetector.setClassifier(stub)
        try {
            val result = BoardSampler.analyzeGrid(
                argbPixels = pixels,
                imageWidth = w,
                imageHeight = h,
                roi = NormalizedRoi(0f, 0f, 1f, 1f),
                rows = 3,
                cols = 3,
                activePalette = PieceColor.PALETTE_6,
                normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
                assistPrototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
                assistOption = com.example.model.ColorBlindAssistOption.OFF,
                currentProfile = ColorProfileKind.NORMAL,
                enableSpecialDetector = true,
                detectMushrooms = false
            )
            val specialCell = result.board.cellAt(0, 0)
            assertTrue("Expected SpecialPiece at (0,0), got $specialCell", specialCell is CellContent.SpecialPiece)
            val sp = specialCell as CellContent.SpecialPiece
            assertTrue("Expected uncertainKind=true on disagreed SpecialPiece", sp.uncertainKind)
            assertTrue("Expected damped confidence < 0.85f, got ${sp.confidence}", sp.confidence < 0.85f)

            val colorCell = result.board.cellAt(1, 1)
            assertTrue("Expected ColorPiece at (1,1), got $colorCell", colorCell is CellContent.ColorPiece)
            assertTrue("Expected uncertainKind=true on disagreed ColorPiece", (colorCell as CellContent.ColorPiece).uncertainKind)
        } finally {
            SpecialDetector.resetToDefaultClassifier()
        }
    }

    @Test
    fun uncertainCellsOf_andEngine_recognizeSpecialPieceUncertainKind() {
        val baseBoard = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B G Y P O R
                G Y R B O P G
                B B R G Y R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent(),
            palette = PieceColor.PALETTE_6
        )
        val boardWithUncertainSpecial = baseBoard.withCell(
            2, 2,
            CellContent.SpecialPiece(
                type = SpecialType.BOMB,
                baseColor = PieceColor.BLUE,
                confidence = 0.82f,
                uncertainKind = true
            )
        )
        val details = listOf(
            SampledCellInfo(
                coord = CellCoord(2, 2),
                content = boardWithUncertainSpecial.cellAt(2, 2),
                confidence = 0.82f,
                sampledHsv = HsvColor(210f, 0.8f, 0.8f),
                secondMargin = 0.25f
            )
        )
        val uncertain = LiveCaptureSessionBus.uncertainCellsOf(boardWithUncertainSpecial, details)
        assertTrue(CellCoord(2, 2) in uncertain)

        val evalSure = RecommendationEngineV2.evaluate(
            board = baseBoard.withCell(
                2, 2,
                CellContent.SpecialPiece(
                    type = SpecialType.BOMB,
                    baseColor = PieceColor.BLUE,
                    confidence = 0.82f,
                    uncertainKind = false
                )
            ),
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(selectedOfficialModeId = "pvp_standard", movesRemaining = 5),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false, enableBeam2Ply = false)
        )
        val evalUnsure = RecommendationEngineV2.evaluate(
            board = boardWithUncertainSpecial,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(selectedOfficialModeId = "pvp_standard", movesRemaining = 5),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false, enableBeam2Ply = false)
        )
        assertTrue("Expected Recommendations for evalSure, got $evalSure", evalSure is EvaluationResult.Recommendations)
        assertTrue("Expected Recommendations for evalUnsure, got $evalUnsure", evalUnsure is EvaluationResult.Recommendations)
        val sureList = (evalSure as EvaluationResult.Recommendations).moves
        val unsureList = (evalUnsure as EvaluationResult.Recommendations).moves
        val bombMoveUnsure = unsureList.firstOrNull { CellCoord(2, 2) in listOf(it.swap.a, it.swap.b) || CellCoord(2, 2) in it.clearedCoords }
        assertNotNull("Expected a recommendation involving the BOMB at (2,2)", bombMoveUnsure)
        assertTrue("Expected uncertainInputCells > 0 when BOMB has uncertainKind=true", bombMoveUnsure!!.uncertainInputCells > 0)
        val bombMoveSure = sureList.firstOrNull { it.swap == bombMoveUnsure.swap }
        assertNotNull("Expected matching swap in sure evaluation", bombMoveSure)
        assertTrue(
            "Expected sure bomb move to have fewer uncertain inputs than unsure (${bombMoveSure!!.uncertainInputCells} vs ${bombMoveUnsure.uncertainInputCells})",
            bombMoveSure.uncertainInputCells < bombMoveUnsure.uncertainInputCells
        )
    }

    @Test
    fun calibrationAuditCalculator_computesAccuracyConfusionQuantilesAndPhysics() {
        val patches = listOf(
            CellPatchSample(1L, "NORMAL", 0, 0, 7, 7, HsvColor(0f, 1f, 1f), HsvColor(0f, 1f, 1f), LabColor(50f, 50f, 30f), PieceColor.RED, 0.9f, 0.2f, PieceColor.RED),
            CellPatchSample(2L, "NORMAL", 0, 1, 7, 7, HsvColor(0f, 1f, 1f), HsvColor(0f, 1f, 1f), LabColor(50f, 50f, 30f), PieceColor.ORANGE, 0.6f, 0.05f, PieceColor.RED),
            CellPatchSample(3L, "NORMAL", 0, 2, 7, 7, HsvColor(0f, 1f, 1f), HsvColor(0f, 1f, 1f), LabColor(50f, 50f, 30f), PieceColor.ORANGE, 0.65f, 0.04f, PieceColor.RED),
            CellPatchSample(4L, "NORMAL", 1, 0, 7, 7, HsvColor(210f, 1f, 1f), HsvColor(210f, 1f, 1f), LabColor(50f, -10f, -40f), PieceColor.BLUE, 0.95f, 0.3f, PieceColor.BLUE)
        )
        val postRows = listOf(
            "R B G Y P O R",
            "G Y R B O P G",
            "B G B O Y R B",
            "O P Y G B O Y",
            "Y O R P G Y O",
            "P R O B R G P",
            "B Y G R O B R"
        )
        val turns = listOf(
            TurnOutcomeSample(
                timestampMs = 10L,
                mode = GameMode.PVP_STANDARD,
                officialModeId = "pvp_standard",
                rows = 7,
                cols = 7,
                paletteSize = 6,
                preBoardTokens = postRows,
                expectedEv = 100.0,
                expectedP25 = 70.0,
                expectedP90 = 150.0,
                predictedDeadRisk = 0.05,
                observedScoreDelta = 110,
                observedPostBoardTokens = postRows
            ),
            TurnOutcomeSample(
                timestampMs = 20L,
                mode = GameMode.PVP_STANDARD,
                officialModeId = "pvp_standard",
                rows = 7,
                cols = 7,
                paletteSize = 6,
                preBoardTokens = postRows,
                expectedEv = 120.0,
                expectedP25 = 90.0,
                expectedP90 = 160.0,
                predictedDeadRisk = 0.10,
                observedScoreDelta = 80,
                observedPostBoardTokens = postRows
            )
        )
        val physics = LivePhysicsAuditStats(
            consistentCount = 3,
            mismatchCount = 1,
            lastPrecision = 0.75f,
            flaggedCoords = listOf(CellCoord(2, 3)),
            totalFlaggedFalseBlockers = 1,
            totalFlaggedFalseSpecials = 2
        )
        val summary = CalibrationAuditCalculator.compute(
            LocalTrainingDataset(cellPatches = patches, turnOutcomes = turns),
            physics
        )
        assertEquals(4, summary.cellSampleCount)
        assertEquals(0.5f, summary.overallColorAccuracy!!, 0.001f)
        assertEquals(PieceColor.ORANGE, summary.topConfusionPair?.predicted)
        assertEquals(PieceColor.RED, summary.topConfusionPair?.actual)
        assertEquals(2, summary.topConfusionPair?.count)
        assertEquals(-15.0, summary.meanEvError!!, 0.01)
        assertNotNull(summary.quantileReport)
        assertEquals(0.5, summary.quantileReport!!.withinP25ToP90Rate, 0.01)
        assertNotNull(summary.deadRiskReport)
        assertEquals(2, summary.deadRiskReport!!.sampleCount)
        assertEquals(4, summary.physicsStats.totalAudits)
    }

    @Test
    fun calibrationAuditCalculator_quickOracleBenchmark_returnsAllThreePresets() {
        val summary = CalibrationAuditCalculator.runQuickOracleBenchmark(oracleSamples = 16)
        assertEquals(2, summary.caseCount)
        assertEquals(3, summary.meanRegretByPreset.size)
        assertTrue(summary.meanRegretByPreset.values.all { it >= 0.0 && it.isFinite() })
    }

    @Test
    fun overlayMarkerView_drawsMiniHudSwapEvAndPhysicsFlagsAndRecordsExcludes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val view = OverlayMarkerView(context)
        view.syncDisplayBounds(1080, 2400, preferCapturedBounds = true)
        view.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY)
        )
        view.layout(0, 0, 1080, 2400)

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
        val eval = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "daily_default", movesRemaining = 7),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false, enableBeam2Ply = false)
        )
        assertTrue("Expected Recommendations, got $eval", eval is EvaluationResult.Recommendations)
        val recEval = eval as EvaluationResult.Recommendations
        val enhancedEval = recEval.copy(
            timingAdvice = TimingAdvice(
                shortChip = "AKTIFKAN",
                detail = "Nilai tinggi",
                actionKind = BoosterActionKind.ACTIVATE_NOW,
                pillLabel = "Booster Siap",
                chargeProgressText = "Penuh"
            )
        )
        val best = enhancedEval.moves.firstOrNull()
        assertNotNull(best)

        val details = listOf(
            SampledCellInfo(
                coord = best!!.swap.a,
                content = board.cellAt(best.swap.a.row, best.swap.a.col),
                confidence = 0.94f,
                sampledHsv = HsvColor(0f, 0.9f, 0.9f),
                secondMargin = 0.3f
            ),
            SampledCellInfo(
                coord = CellCoord(5, 5),
                content = CellContent.SpecialPiece(SpecialType.BOMB, PieceColor.BLUE, confidence = 0.80f, uncertainKind = true),
                confidence = 0.80f,
                sampledHsv = HsvColor(210f, 0.9f, 0.9f),
                secondMargin = 0.25f
            )
        )

        val state = LiveCaptureState(
            status = CaptureStatus.RUNNING,
            isServiceRunning = false,
            roi = NormalizedRoi(0.08f, 0.26f, 0.92f, 0.72f),
            roiTrackingStatus = RoiTrackingStatus.LOCKED,
            effectiveParams = EventParameters(selectedOfficialModeId = "daily_default", movesRemaining = 7),
            lastCapturedBoard = board,
            lastAnalysisDetails = details,
            lastEvaluation = enhancedEval,
            recommendations = enhancedEval.moves,
            primaryRecommendation = best,
            engineTelemetry = EngineTelemetry(presetLabel = "Seimbang", elapsedMs = 24L),
            physicsAuditStats = LivePhysicsAuditStats(
                consistentCount = 2,
                mismatchCount = 1,
                lastPrecision = 0.65f,
                flaggedCoords = listOf(CellCoord(4, 4))
            )
        )
        val cfg = LiveCaptureConfig(mode = GameMode.PVP_DAILY, rows = 7, cols = 7)
        view.render(state, cfg)

        val bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        view.draw(canvas)

        val excludes = view.lastExcludeRectsSnapshot()
        assertTrue("Expected mini-HUD, move pill, EV pill, and bottom booster pill excludes (>=3), got ${excludes.size}", excludes.size >= 3)
        assertTrue("All exclude rects must be valid normalized ROIs", excludes.all { it.isValidExclude() })

        // Verify hidden/opponent state clears excludes safely
        view.render(state.copy(status = CaptureStatus.OPPONENT_TURN), cfg)
        view.draw(canvas)
        assertTrue(view.lastExcludeRectsSnapshot().isEmpty())
    }
}
