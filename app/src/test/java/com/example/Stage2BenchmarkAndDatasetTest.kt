package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.engine.CalibrationMetrics
import com.example.engine.OracleRegretRunner
import com.example.engine.PairedEngineConfig
import com.example.engine.PairedSelfPlayHarness
import com.example.engine.QuantileObservation
import com.example.model.BoardState
import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.CellCoord
import com.example.model.CellPatchSample
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.LocalDatasetJsonCodec
import com.example.model.LocalTrainingDatasetStore
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.SwapPair
import com.example.model.TurnOutcomeSample
import com.example.model.toCompactTokenRows
import com.example.vision.HsvColor
import com.example.vision.LabColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Stage2BenchmarkAndDatasetTest {

    @Test
    fun calibrationSnapshotPersistsOptInDatasetFlag() {
        val snap = CalibrationSnapshot(optInLocalDatasetLogging = true)
        val encoded = CalibrationJsonCodec.encode(snap)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertTrue(decoded!!.optInLocalDatasetLogging)

        val defaultSnap = CalibrationJsonCodec.decode(CalibrationJsonCodec.encode(CalibrationSnapshot()))
        assertNotNull(defaultSnap)
        assertFalse(defaultSnap!!.optInLocalDatasetLogging)
    }

    @Test
    fun localDatasetStoreRespectsOptInRingBufferSafExportAndClear() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = LocalTrainingDatasetStore(app, maxCellSamples = 3, maxTurnSamples = 2)
        store.clearAll()

        val sampleCell = CellPatchSample(
            timestampMs = 1000L,
            profile = "NORMAL",
            row = 2,
            col = 3,
            rows = 7,
            cols = 7,
            rawHsv = HsvColor(355f, 0.8f, 0.6f),
            wbCorrectedHsv = HsvColor(356f, 0.81f, 0.62f),
            patchLab = LabColor(42f, 58f, 31f),
            predictedColor = PieceColor.ORANGE,
            predictedConfidence = 0.62f,
            secondMargin = 0.04f,
            correctedColor = PieceColor.RED
        )
        // Must ignore when opt-in is disabled
        assertFalse(store.recordCellCorrection(sampleCell, optInEnabled = false))
        assertEquals(0, store.stats().totalSamples)

        // When opt-in enabled, enforce bounded ring buffer (max 3 cell, max 2 turn)
        for (i in 0 until 5) {
            assertTrue(store.recordCellCorrection(sampleCell.copy(timestampMs = 1000L + i, row = i), optInEnabled = true))
        }
        val board = PairedSelfPlayHarness.generateMatchFreeBoard(rows = 7, cols = 7, seed = 42L)
        for (t in 0 until 4) {
            assertTrue(
                store.recordTurnOutcome(
                    TurnOutcomeSample(
                        timestampMs = 2000L + t,
                        mode = GameMode.SCORE_RALLY,
                        officialModeId = "score_rally",
                        modifiers = setOf(ModifierId.RED_ALERT),
                        rows = 7,
                        cols = 7,
                        paletteSize = 6,
                        preBoardTokens = board.toCompactTokenRows(),
                        recommendedSwap = SwapPair(CellCoord(0, 0), CellCoord(0, 1)),
                        expectedDirectPoints = 30,
                        expectedEv = 36.5 + t,
                        expectedP25 = 24.0,
                        expectedP90 = 58.0,
                        predictedDeadRisk = 0.02,
                        predictedExtraCascadeProb = 0.35,
                        observedScoreDelta = 40 + t * 10,
                        observedPostBoardTokens = board.toCompactTokenRows()
                    ),
                    optInEnabled = true
                )
            )
        }

        val stats = store.stats()
        assertEquals(3, stats.cellSampleCount)
        assertEquals(2, stats.turnSampleCount)

        val exportedJson = store.exportJson()
        val decoded = LocalDatasetJsonCodec.decode(exportedJson)
        assertNotNull(decoded)
        assertEquals(3, decoded!!.cellPatches.size)
        assertEquals(listOf(2, 3, 4), decoded.cellPatches.map { it.row })
        assertEquals(2, decoded.turnOutcomes.size)
        assertEquals(listOf(60, 70), decoded.turnOutcomes.map { it.observedScoreDelta })
        assertEquals(setOf(ModifierId.RED_ALERT), decoded.turnOutcomes.first().modifiers)

        val cleared = store.clearAll()
        assertEquals(0, cleared.totalSamples)
        assertEquals(0, store.stats().totalSamples)
    }

    @Test
    fun oracleRegretBenchmarkMeasuresAllPresetsSensibly() {
        val boards = (1L..4L).map { seed ->
            PairedSelfPlayHarness.generateMatchFreeBoard(rows = 7, cols = 7, seed = 700L + seed)
        }
        val params = EventParameters(movesRemaining = 5, currentScore = 100, targetScore = 800)
        val results = boards.map { board ->
            OracleRegretRunner.evaluateCase(
                board = board,
                mode = GameMode.SCORE_RALLY,
                params = params,
                presets = EngineSpeedPreset.entries,
                oracleSamples = 64
            )
        }
        val summary = OracleRegretRunner.aggregate(results)
        assertEquals(4, summary.caseCount)
        val flashRegret = summary.meanRegretByPreset[EngineSpeedPreset.FLASH] ?: Double.MAX_VALUE
        val deepRegret = summary.meanRegretByPreset[EngineSpeedPreset.DEEP] ?: Double.MAX_VALUE
        assertTrue("DEEP mean regret ($deepRegret) should be finite & non-negative", deepRegret >= 0.0)
        assertTrue("FLASH mean regret ($flashRegret) should be finite & non-negative", flashRegret >= 0.0)
        val deepTop3 = summary.top3AgreementByPreset[EngineSpeedPreset.DEEP] ?: 0.0
        assertTrue("DEEP should place oracle swap in Top-3 >= 50% (was $deepTop3)", deepTop3 >= 0.50)
    }

    @Test
    fun pairedSelfPlayCrnHasZeroDiffForIdenticalConfigsAndRunsComparatively() {
        val fullCfg = PairedEngineConfig(
            name = "BALANCED_FULL",
            killSwitch = KillSwitchConfig(speedPreset = EngineSpeedPreset.BALANCED)
        )
        val identicalCheck = PairedSelfPlayHarness.runPairedComparison(
            configA = fullCfg,
            configB = fullCfg,
            numGames = 4,
            turnsPerGame = 3
        )
        assertEquals(4, identicalCheck.ties)
        assertEquals(0.0, identicalCheck.meanScoreDiffAminusB, 1e-6)
        assertTrue(identicalCheck.totalScoreA > 0L)

        val greedyCfg = PairedEngineConfig(
            name = "NO_MC_NO_BEAM",
            killSwitch = KillSwitchConfig(
                enableMonteCarlo = false,
                enableBeam2Ply = false,
                speedPreset = EngineSpeedPreset.FLASH
            )
        )
        val comparison = PairedSelfPlayHarness.runPairedComparison(
            configA = fullCfg,
            configB = greedyCfg,
            numGames = 6,
            turnsPerGame = 4
        )
        assertEquals(6, comparison.gamesPlayed)
        assertTrue(comparison.totalScoreA > 0L && comparison.totalScoreB > 0L)
    }

    @Test
    fun calibrationMetricsBrierEceAndMcAuditWorkAccurately() {
        val perfectPreds = listOf(0.0 to false, 0.0 to false, 1.0 to true, 1.0 to true)
        assertEquals(0.0, CalibrationMetrics.brierScore(perfectPreds), 1e-6)
        assertEquals(0.0, CalibrationMetrics.expectedCalibrationError(perfectPreds), 1e-6)

        val syntheticQuantiles = listOf(
            QuantileObservation(p25 = 20.0, p90 = 60.0, realized = 15.0),
            QuantileObservation(p25 = 20.0, p90 = 60.0, realized = 35.0),
            QuantileObservation(p25 = 20.0, p90 = 60.0, realized = 45.0),
            QuantileObservation(p25 = 20.0, p90 = 60.0, realized = 70.0)
        )
        val qReport = CalibrationMetrics.evaluateQuantileCalibration(syntheticQuantiles)
        assertEquals(0.25, qReport.belowP25Rate, 1e-6)
        assertEquals(0.50, qReport.withinP25ToP90Rate, 1e-6)
        assertEquals(0.25, qReport.aboveP90Rate, 1e-6)

        // Empirical audit of MonteCarloRefill vs fresh CRN realizations
        val testBoard = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B R Y P O G
                G R Y B O P Y
                B G O P Y R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent(),
            palette = PieceColor.PALETTE_6
        )
        val legalSwap = com.example.engine.MatchDetector.enumeratePrioritizedSwapShapes(testBoard).first().pair
        val (mcQuantile, mcDead, mcCascade) = CalibrationMetrics.runMonteCarloCalibrationAudit(
            boards = listOf(testBoard to legalSwap),
            mcSamples = 48,
            realizationsPerBoard = 20
        )
        assertEquals(20, mcQuantile.sampleCount)
        assertTrue("Dead risk Brier must be well below 0.25 (was ${mcDead.brierScore})", mcDead.brierScore <= 0.25)
        assertTrue("Cascade ECE must be bounded (was ${mcCascade.ece})", mcCascade.ece <= 0.40)
    }
}
