package com.example

import com.example.capture.AutoLoopController
import com.example.model.AutoLoopState
import com.example.model.AutoLoopStopReason
import com.example.model.GameMode
import com.example.model.HapticCue
import com.example.model.ModeConfidenceStatus
import com.example.model.MoveSource
import com.example.vision.HudFingerprint
import com.example.vision.ModeClassifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoLoopControllerTest {

    @Test
    fun walksFullHappyPathAndClearsStaleAdviceOnBoardChange() {
        val ctrl = AutoLoopController(nonGameHideThreshold = 3)
        assertEquals(AutoLoopState.IDLE, ctrl.current().state)

        assertEquals(AutoLoopState.WAIT_CONSENT, ctrl.startSession().state)
        assertEquals(AutoLoopState.CALIBRATING, ctrl.onConsentGranted().state)
        assertEquals(AutoLoopState.LOCK_CONTEXT, ctrl.onRoiCalibrated(isLobbyScreen = false).state)

        val mode = ModeClassifier.classify("Score Rally", HudFingerprint(hasCheckpointLabel = true, isLobbyScreen = true))
        assertEquals(AutoLoopState.WAIT_TURN, ctrl.onContextLocked(mode).state)

        val ready = ctrl.onFrameEvaluatedReadiness(
            boardSignature = 100L,
            unknownRatio = 0.05f,
            isBoardStable = true,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 7,
            currentScore = 100,
            boosterReady = false,
            nowMs = 1000L
        )
        assertEquals(AutoLoopState.EVALUATE, ready.state)

        val shown = ctrl.onRecommendationReady(
            boardSignature = 100L,
            primarySwapLabel = "(0,0)→(0,1)",
            expectedPoints = 60,
            elapsedMs = 140L,
            movesSource = MoveSource.PIPS,
            unknownRatio = 0.05f,
            movesRemaining = 7
        )
        assertEquals(AutoLoopState.SHOW_RECOMMENDATION, shown.state)
        assertTrue(shown.markerVisible)

        // Board changes after user followed recommendation (scoreDelta ~ expected)
        val changed = ctrl.onFrameEvaluatedReadiness(
            boardSignature = 200L,
            unknownRatio = 0.04f,
            isBoardStable = true,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 6,
            currentScore = 165,
            boosterReady = false,
            nowMs = 2000L
        )
        assertEquals(AutoLoopState.WAIT_BOARD_CHANGE, changed.state)
        assertFalse(changed.markerVisible)
        assertTrue(changed.clearRecommendations)
        assertEquals(0, changed.boosterActivationsThisTurn)
    }

    @Test
    fun tracksBoosterActivationOnFrameTransition() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)
        ctrl.onFrameEvaluatedReadiness(1L, 0.0f, true, false, false, 5, 100, boosterReady = true, nowMs = 10L)
        ctrl.onRecommendationReady(1L, "(1,1)→(1,2)", expectedPoints = 40, elapsedMs = 120L, MoveSource.OCR, 0.0f, 5)

        val boosterUsed = ctrl.onFrameEvaluatedReadiness(2L, 0.0f, true, false, false, 5, 220, boosterReady = false, nowMs = 20L)
        assertEquals(1, boosterUsed.boosterActivationsThisTurn)
        assertEquals(AutoLoopState.WAIT_BOARD_CHANGE, boosterUsed.state)
        assertTrue(boosterUsed.clearRecommendations)
    }

    @Test
    fun hidesOverlayOnOpponentTurnZeroMovesAndNonGameScreens() {
        val ctrl = AutoLoopController(nonGameHideThreshold = 3)
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)

        // Opponent turn hides marker and queues TURN_READY on recovery
        val opp = ctrl.onFrameEvaluatedReadiness(10L, 0f, true, isOpponentTurn = true, isPaused = false, 5, 0, false)
        assertFalse(opp.markerVisible)
        assertTrue(opp.clearRecommendations)
        val backToPlayer = ctrl.onFrameEvaluatedReadiness(10L, 0f, true, isOpponentTurn = false, isPaused = false, 5, 0, false)
        assertEquals(HapticCue.TURN_READY, backToPlayer.pendingHapticCue)

        // L == 0 hides marker
        val zeroMoves = ctrl.onFrameEvaluatedReadiness(11L, 0f, true, isOpponentTurn = false, isPaused = false, 0, 0, false)
        assertFalse(zeroMoves.markerVisible)
        assertTrue(zeroMoves.clearRecommendations)

        // Auto-hide after 3 non-game frames + recovery on game frame
        assertFalse(ctrl.onFrameGameVisibility(false, true).isNonGameHidden)
        assertFalse(ctrl.onFrameGameVisibility(false, true).isNonGameHidden)
        val hidden = ctrl.onFrameGameVisibility(false, true)
        assertTrue(hidden.isNonGameHidden)
        assertFalse(hidden.markerVisible)
        val recovered = ctrl.onFrameGameVisibility(true, true)
        assertFalse(recovered.isNonGameHidden)
    }

    @Test
    fun emitsLastMoveHapticOnceAndExitsCleanly() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)

        val last1 = ctrl.onFrameEvaluatedReadiness(50L, 0f, true, false, false, 1, 100, false)
        assertEquals(HapticCue.LAST_MOVE, last1.pendingHapticCue)
        ctrl.consumeHapticCue()
        val last2 = ctrl.onFrameEvaluatedReadiness(50L, 0f, true, false, false, 1, 100, false)
        assertNull(last2.pendingHapticCue)

        ctrl.onRecommendationReady(50L, "(0,0)→(0,1)", 50, 95L, MoveSource.PIPS, 0f, 1)
        val exited = ctrl.onCleanExit(AutoLoopStopReason.FLAG_SECURE)
        assertEquals(AutoLoopState.IDLE, exited.state)
        assertFalse(exited.markerVisible)
        assertTrue(exited.clearRecommendations)
        assertEquals(AutoLoopStopReason.FLAG_SECURE, exited.stopReason)
    }

    @Test
    fun discardsStaleRecommendationWhenBoardSignatureMovedOn() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)
        ctrl.onFrameEvaluatedReadiness(100L, 0f, true, false, false, 5, 0, false)
        ctrl.onFrameEvaluatedReadiness(200L, 0f, true, false, false, 4, 50, false)
        val stale = ctrl.onRecommendationReady(100L, "(0,0)→(0,1)", 50, 120L, MoveSource.OCR, 0f, 5)
        assertFalse(stale.markerVisible)
        assertTrue(stale.clearRecommendations)
        assertEquals(AutoLoopState.WAIT_BOARD_CHANGE, stale.state)
    }

    @Test
    fun onContextLockedPreservesActiveRecommendationUnlessAutoSwitched() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)
        val mode = ModeClassifier.classify("Score Rally", HudFingerprint(hasCheckpointLabel = true, isLobbyScreen = true))
        ctrl.onContextLocked(mode)
        ctrl.onFrameEvaluatedReadiness(300L, 0f, true, false, false, 7, 100, false)
        val shown = ctrl.onRecommendationReady(300L, "(2,2)→(2,3)", 75, 110L, MoveSource.PIPS, 0f, 7)
        assertEquals(AutoLoopState.SHOW_RECOMMENDATION, shown.state)
        assertTrue(shown.markerVisible)

        val refreshedSame = ctrl.onContextLocked(mode, autoSwitched = false)
        assertEquals(AutoLoopState.SHOW_RECOMMENDATION, refreshedSame.state)
        assertTrue(refreshedSame.markerVisible)
        assertFalse(refreshedSame.clearRecommendations)

        val switched = ModeClassifier.classify("Perfect Heist", HudFingerprint(hasSafeLabel = true, isLobbyScreen = true))
        val afterSwitch = ctrl.onContextLocked(switched, autoSwitched = true)
        assertEquals(AutoLoopState.WAIT_TURN, afterSwitch.state)
        assertFalse(afterSwitch.markerVisible)
        assertTrue(afterSwitch.clearRecommendations)
    }

    @Test
    fun manualPinPopulatesClassificationWhenNullAndResetsToAuto() {
        com.example.capture.LiveCaptureSessionBus.markServiceStopped()
        com.example.capture.LiveCaptureSessionBus.updateState {
            it.copy(modeClassification = null, isAutoModePinned = false)
        }
        com.example.capture.LiveCaptureSessionBus.pinManualMode(GameMode.PERFECT_HEIST, "perfect_heist")
        val pinned = com.example.capture.LiveCaptureSessionBus.state.value
        assertTrue(pinned.isAutoModePinned)
        assertNotNull(pinned.modeClassification)
        assertEquals("perfect_heist", pinned.modeClassification?.officialModeId)
        assertEquals(ModeConfidenceStatus.CONFIDENT, pinned.modeClassification?.status)
        assertEquals(100, pinned.modeClassification?.confidencePercent)

        com.example.capture.LiveCaptureSessionBus.resetModeToAuto()
        val unpinned = com.example.capture.LiveCaptureSessionBus.state.value
        assertFalse(unpinned.isAutoModePinned)
        assertFalse(unpinned.modeClassification?.isManuallyPinned == true)
    }

    @Test
    fun delayedHudUpdateTracksBoosterAndNewMatchTransitions() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)
        ctrl.onFrameEvaluatedReadiness(100L, 0.02f, true, false, false, 7, 100, boosterReady = true, nowMs = 1000L)
        ctrl.onRecommendationReady(100L, "(2,2)→(2,3)", expectedPoints = 80, elapsedMs = 95L, MoveSource.PIPS, 0.02f, 7)

        // Frame T+320ms: board signature changes BEFORE throttled OCR/Pip updates score or moves
        val changed = ctrl.onFrameEvaluatedReadiness(200L, 0.02f, true, false, false, 7, 100, boosterReady = true, nowMs = 1320L)
        assertFalse(changed.markerVisible)
        assertTrue(changed.clearRecommendations)
        assertEquals(0, changed.boosterActivationsThisTurn)

        // Frame T+1300ms: HUD reports booster activation & updated score via onHudUpdated
        val settled = ctrl.onHudUpdated(movesRemaining = 6, currentScore = 185, boosterReady = false, unknownRatio = 0.02f, nowMs = 2300L)
        assertEquals(1, settled.boosterActivationsThisTurn)
        assertFalse(settled.isNewMatchDetected)
        assertTrue(settled.clearRecommendations)

        // Single sharp score drop waits for 2nd consecutive HUD cycle before triggering new match reset
        val firstDrop = ctrl.onHudUpdated(movesRemaining = 7, currentScore = 0, boosterReady = false, unknownRatio = 0.02f, nowMs = 3000L)
        assertFalse(firstDrop.isNewMatchDetected)
        assertEquals(1, firstDrop.boosterActivationsThisTurn)

        // Second consecutive sharp score drop confirms new match and resets boosterActivationsThisTurn
        val newMatch = ctrl.onHudUpdated(movesRemaining = 7, currentScore = 0, boosterReady = false, unknownRatio = 0.02f, nowMs = 4200L)
        assertTrue(newMatch.isNewMatchDetected)
        assertEquals(0, newMatch.boosterActivationsThisTurn)
    }

    @Test
    fun adjustTimerSyncsCosmicRushOxygenAndPinManualModeCleansPip() {
        com.example.capture.LiveCaptureSessionBus.updateState {
            it.copy(isServiceRunning = true)
        }
        try {
            com.example.capture.LiveCaptureSessionBus.pinManualMode(GameMode.COSMIC_RUSH, "cosmic_rush")
            val pinned = com.example.capture.LiveCaptureSessionBus.state.value
            assertNull("Non-move-limit mode must clear pipStrip", pinned.pipStrip)
            assertEquals(40, pinned.effectiveParams.oxygenSeconds)

            com.example.capture.LiveCaptureSessionBus.adjustTimer(-10)
            val afterAdjust = com.example.capture.LiveCaptureSessionBus.state.value
            assertEquals(30, afterAdjust.effectiveParams.turnSecondsRemaining)
            assertEquals(30, afterAdjust.effectiveParams.oxygenSeconds)
        } finally {
            com.example.capture.LiveCaptureSessionBus.markServiceStopped(null)
        }
    }

    @Test
    fun tracksBoosterActivationsAndEmitsBoosterReadyCueOncePerBoard() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)

        // Not ready -> Ready emits HapticCue.BOOSTER_READY once
        ctrl.onFrameEvaluatedReadiness(10L, 0f, true, false, false, 7, 100, boosterReady = false, nowMs = 100L)
        val readyCue = ctrl.onFrameEvaluatedReadiness(10L, 0f, true, false, false, 7, 100, boosterReady = true, nowMs = 200L)
        assertEquals(HapticCue.BOOSTER_READY, readyCue.pendingHapticCue)
        ctrl.consumeHapticCue()
        val repeated = ctrl.onFrameEvaluatedReadiness(10L, 0f, true, false, false, 7, 100, boosterReady = true, nowMs = 300L)
        assertNull(repeated.pendingHapticCue)

        // Ready -> Used increments boosterActivationsThisTurn
        ctrl.onRecommendationReady(10L, "(1,1)→(1,2)", 50, 80L, MoveSource.PIPS, 0f, 7)
        val afterUse = ctrl.onFrameEvaluatedReadiness(11L, 0f, true, false, false, 7, 220, boosterReady = false, nowMs = 400L)
        assertEquals(1, afterUse.boosterActivationsThisTurn)

        // Opponent turn resets per-turn activation count
        val onOpp = ctrl.onFrameEvaluatedReadiness(11L, 0f, true, isOpponentTurn = true, isPaused = false, 7, 220, boosterReady = false, nowMs = 500L)
        assertEquals(0, onOpp.boosterActivationsThisTurn)
    }
}

