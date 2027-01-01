package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayControlView
import com.example.capture.OverlayMarkerView
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.engine.TimingAdvice
import com.example.model.AutoLoopState
import com.example.model.BoardState
import com.example.model.BoosterActionKind
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.PieceColor
import com.example.model.RiskProfile
import com.example.model.SwapPair
import com.example.vision.HudOcrParser
import com.example.vision.NormalizedRoi
import com.example.vision.RoiTrackingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Stage8OverlayDepthAndOcrTest {

    private fun collectTextViews(view: View): List<TextView> {
        val out = mutableListOf<TextView>()
        if (view is TextView) out.add(view)
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                out.addAll(collectTextViews(view.getChildAt(i)))
            }
        }
        return out
    }

    @Test
    fun killSwitchDefaultsToDeepAndScalesStrictlyAboveBalancedAndFlash() {
        val ks = KillSwitchConfig()
        assertEquals(EngineSpeedPreset.DEEP, ks.speedPreset)
        assertTrue(EngineSpeedPreset.DEEP.budgetMs > EngineSpeedPreset.BALANCED.budgetMs)
        assertTrue(EngineSpeedPreset.DEEP.mcRound2Samples > EngineSpeedPreset.BALANCED.mcRound2Samples)
        assertTrue(EngineSpeedPreset.DEEP.beamTopK > EngineSpeedPreset.BALANCED.beamTopK)
        assertTrue(EngineSpeedPreset.DEEP.mcBeamR2Samples > EngineSpeedPreset.BALANCED.mcBeamR2Samples)
        assertTrue(EngineSpeedPreset.BALANCED.mcRound2Samples > EngineSpeedPreset.FLASH.mcRound2Samples)
    }

    @Test
    fun hudOcrParser_recoversLookalikeDigitsInMovesRoundAndTimeLeft() {
        val movesOcr = HudOcrParser.parse("Moves: 1l Score: 450", isPvP = false)
        assertEquals(11, movesOcr.movesRemaining)

        val movesSuffixOcr = HudOcrParser.parse("S left", isPvP = false)
        assertEquals(5, movesSuffixOcr.movesRemaining)

        val roundOcr = HudOcrParser.parse("Round I/S", isPvP = false)
        assertEquals(1, roundOcr.currentRound)
        assertEquals(5, roundOcr.totalRounds)

        val timeLeftOcr = HudOcrParser.parse("Time Left: 1O2", isPvP = false)
        assertEquals(102, timeLeftOcr.timerSeconds)
    }

    @Test
    fun overlayControlView_displaysClearOpponentTurnStatus() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val control = OverlayControlView(
            context = ctx,
            onDragMoved = { _, _ -> },
            onDragFinished = {},
            onPanelToggled = {},
            onStopRequested = {}
        )
        val cfg = LiveCaptureConfig(mode = GameMode.PVP_DAILY)
        val oppState = LiveCaptureState(
            isServiceRunning = true,
            status = CaptureStatus.OPPONENT_TURN,
            autoLoopState = AutoLoopState.WAIT_TURN
        )
        control.render(oppState, cfg)
        val texts = collectTextViews(control).map { it.text?.toString().orEmpty() }
        assertTrue("Expected opponent-turn bar badge", texts.any { it.contains("⏳ Lawan") })
        assertTrue("Expected opponent-turn capsule banner", texts.any { it.contains("GILIRAN LAWAN") })
    }

    @Test
    fun overlayMarkerView_rendersEnhancedComboAndArrowAndClearsOnOpponentTurn() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val view = OverlayMarkerView(ctx)
        view.layout(0, 0, 1080, 2400)
        view.syncDisplayBounds(1080, 2400, preferCapturedBounds = true)

        val board = BoardState.fromTokens(
            7, 7,
            """
            R B G Y P O R
            G Y R B O P G
            B B R B Y R B
            O P Y G B O Y
            Y O R P G Y O
            P R O B R G P
            B Y G R O B R
            """.trimIndent(),
            PieceColor.PALETTE_6
        )
        val rawEval = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "daily_default", movesRemaining = 7),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false, enableBeam2Ply = false)
        ) as EvaluationResult.Recommendations
        val rec = rawEval.moves.first().copy(
            badgeTag = "Kombo Bom",
            isSpecialCombo = true,
            engineTags = listOf("2-Ply")
        )
        val eval = rawEval.copy(
            moves = listOf(rec),
            timingAdvice = TimingAdvice(
                shortChip = "AKTIFKAN",
                detail = "Siap digunakan",
                actionKind = BoosterActionKind.ACTIVATE_NOW,
                pillLabel = "Booster!",
                chargeProgressText = "Penuh"
            )
        )
        val state = LiveCaptureState(
            isServiceRunning = false,
            status = CaptureStatus.RUNNING,
            roi = NormalizedRoi(0.05f, 0.25f, 0.95f, 0.72f),
            roiTrackingStatus = RoiTrackingStatus.LOCKED,
            effectiveParams = EventParameters(selectedOfficialModeId = "daily_default", movesRemaining = 7),
            lastCapturedBoard = board,
            lastEvaluation = eval,
            primaryRecommendation = rec,
            recommendations = listOf(rec)
        )
        val cfg = LiveCaptureConfig(mode = GameMode.PVP_DAILY, rows = 7, cols = 7)
        val bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        view.render(state, cfg)
        view.draw(canvas)
        assertTrue(view.lastExcludeRectsSnapshot().isNotEmpty())

        view.render(state.copy(status = CaptureStatus.OPPONENT_TURN), cfg)
        view.draw(canvas)
        assertTrue(view.lastExcludeRectsSnapshot().isEmpty())
        bmp.recycle()
    }
}
