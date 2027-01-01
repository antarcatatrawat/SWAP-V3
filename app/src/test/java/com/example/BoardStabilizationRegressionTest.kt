package com.example

import com.example.capture.AutoLoopController
import com.example.capture.BoardStabilityTracker
import com.example.capture.CaptureStatus
import com.example.capture.FrameStabilityDecision
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureState
import com.example.capture.canTriggerForceRecalcOnNullFrame
import com.example.capture.computeFrameDigestKey
import com.example.capture.isForceInstantEvalAllowed
import com.example.capture.shouldApplyShimmerGrace
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.model.AutoLoopState
import com.example.model.BlockerState
import com.example.model.BoardStabilityThresholds
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.ColorBlindAssistOption
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.MoveSource
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.vision.ColorProfileKind
import com.example.vision.NormalizedRoi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardStabilizationRegressionTest {

    private fun solidBoard(color: PieceColor = PieceColor.BLUE, confidence: Float = 0.90f): BoardState =
        BoardState(7, 7, List(49) { CellContent.ColorPiece(color, confidence = confidence) })

    @Test
    fun structuralHelpersIgnoreConfidenceNoiseAndUncertainWobble() {
        val b1 = solidBoard(PieceColor.BLUE, confidence = 0.91f)
        val noisyCells = b1.cells.mapIndexed { idx, cell ->
            val cp = cell as CellContent.ColorPiece
            cp.copy(
                confidence = if (idx % 2 == 0) 0.87f else 0.95f,
                uncertainKind = idx == 4
            )
        }
        val b2 = b1.copy(cells = noisyCells)

        assertEquals(0, b1.structuralDifferenceCount(b2))
        assertEquals(b1.structuralSignature(), b2.structuralSignature())
        assertTrue("Legacy raw differenceCount would have seen noise", b1.differenceCount(b2) > 4)

        val blockerChanged = b1.withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE, BlockerState(frozen = true)))
        assertEquals(1, b1.structuralDifferenceCount(blockerChanged))
        assertNotEquals(b1.structuralSignature(), blockerChanged.structuralSignature())

        val specialChanged = b1.withCell(2, 2, CellContent.SpecialPiece(SpecialType.BOMB, PieceColor.RED))
        assertEquals(1, b1.structuralDifferenceCount(specialChanged))
        assertNotEquals(b1.structuralSignature(), specialChanged.structuralSignature())
    }

    @Test
    fun stabilityTrackerSurvivesConfidenceNoiseAndRejectsRealSwap() {
        val tracker = BoardStabilityTracker()
        val cells = List(49) { idx ->
            val color = if (idx == 0) PieceColor.RED else if (idx == 1) PieceColor.GREEN else PieceColor.BLUE
            CellContent.ColorPiece(color, confidence = 0.90f)
        }
        val frame1 = BoardState(7, 7, cells)
        assertFalse(tracker.observeFrame(frame1, false, ColorProfileKind.NORMAL, 0f).isStable)

        // Frame 2: heavy float confidence noise on every cell + 1 uncertainKind wobble -> still stable!
        val noisyFrame2 = BoardState(
            7, 7,
            cells.mapIndexed { idx, cell ->
                val cp = cell as CellContent.ColorPiece
                cp.copy(confidence = 0.75f + (idx % 5) * 0.04f, uncertainKind = idx == 12)
            }
        )
        val stableDecision = tracker.observeFrame(noisyFrame2, false, ColorProfileKind.NORMAL, 0f)
        assertTrue("Confidence noise must never trap stability tracker", stableDecision.isStable)
        assertEquals(0, stableDecision.structuralDiff)

        // Frame 3: adjacent swap (0)<->(1) RED and GREEN exchange places -> rejected as unstable animation!
        val swappedCells = cells.toMutableList()
        swappedCells[0] = CellContent.ColorPiece(PieceColor.GREEN, confidence = 0.90f)
        swappedCells[1] = CellContent.ColorPiece(PieceColor.RED, confidence = 0.90f)
        val swappedFrame = BoardState(7, 7, swappedCells)
        assertTrue(swappedFrame.isLikelySwapTransition(noisyFrame2))
        val swapDecision = tracker.observeFrame(swappedFrame, false, ColorProfileKind.NORMAL, 0f)
        assertFalse("Real 2-tile adjacent swap must not be treated as stable", swapDecision.isStable)
        assertTrue(swapDecision.isLikelySwap)
        assertTrue(swapDecision.reason.contains("Animasi", ignoreCase = true))
    }

    @Test
    fun stabilityTrackerResetsStreakOnProfileFlipAndUnknownJump() {
        val tracker = BoardStabilityTracker()
        val board = solidBoard(PieceColor.GREEN)
        tracker.observeFrame(board, false, ColorProfileKind.NORMAL, 0f)
        assertTrue(tracker.observeFrame(board, false, ColorProfileKind.NORMAL, 0f).isStable)

        // 1st Assist frame only queues pending profile
        assertTrue(tracker.observeFrame(board, false, ColorProfileKind.ASSIST, 0.12f).isStable)
        // 2nd Assist frame flips committedProfile and must reset stability streak
        val flipped = tracker.observeFrame(board, false, ColorProfileKind.ASSIST, 0.12f)
        assertEquals(ColorProfileKind.ASSIST, flipped.profileToUse)
        assertTrue(flipped.profileFlipped)
        assertFalse("Profile flip must require re-stabilization", flipped.isStable)

        // Re-stabilize cleanly
        assertFalse(tracker.observeFrame(board, false, ColorProfileKind.ASSIST, 0.12f).isStable)
        assertTrue(tracker.observeFrame(board, false, ColorProfileKind.ASSIST, 0.12f).isStable)

        // Sudden unknownRatio jump >= 0.10 (6/49 = 0.122) must break stability even if diff is small/gradual
        val jumpCells = board.cells.toMutableList()
        for (i in 0 until 6) jumpCells[i] = CellContent.Unknown
        val jumped = tracker.observeFrame(BoardState(7, 7, jumpCells), false, ColorProfileKind.ASSIST, 0f)
        assertFalse(jumped.isStable)
        assertTrue(jumped.unknownJump >= BoardStabilityThresholds.MAX_SHIMMER_UNKNOWN_JUMP)
    }

    @Test
    fun stabilityTrackerHandlesTransientDarkFrameAndRecoversCleanly() {
        val tracker = BoardStabilityTracker()
        val board = solidBoard(PieceColor.YELLOW)
        tracker.observeFrame(board, false, ColorProfileKind.NORMAL, 0f)
        assertTrue(tracker.observeFrame(board, false, ColorProfileKind.NORMAL, 0f).isStable)

        val dark1 = tracker.observeFrame(BoardState.unknownBoard(), true, ColorProfileKind.NORMAL, 0f)
        assertFalse(dark1.isStable)
        assertFalse(dark1.isBlockedOrBlack)

        val dark2 = tracker.observeFrame(BoardState.unknownBoard(), true, ColorProfileKind.NORMAL, 0f)
        assertFalse(dark2.isStable)
        assertTrue(dark2.isBlockedOrBlack)

        // Recovery requires 2 clean readable frames
        assertFalse(tracker.observeFrame(board, false, ColorProfileKind.NORMAL, 0f).isStable)
        assertTrue(tracker.observeFrame(board, false, ColorProfileKind.NORMAL, 0f).isStable)
    }

    @Test
    fun autoLoopRejectsUnapprovedRecommendationAndOverThresholdUnknownRatio() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)

        // Calling onRecommendationReady without prior approved EVALUATE must be rejected
        val unapproved = ctrl.onRecommendationReady(
            boardSignature = 500L,
            primarySwapLabel = "(0,0)→(0,1)",
            expectedPoints = 50,
            elapsedMs = 80L,
            movesSource = MoveSource.PIPS,
            unknownRatio = 0.05f,
            movesRemaining = 6
        )
        assertEquals(AutoLoopState.WAIT_BOARD_CHANGE, unapproved.state)
        assertFalse(unapproved.markerVisible)
        assertTrue(unapproved.clearRecommendations)

        // Custom stabilizing reason propagates
        val waiting = ctrl.onFrameEvaluatedReadiness(
            boardSignature = 501L,
            unknownRatio = 0.12f,
            isBoardStable = false,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 6,
            currentScore = 10,
            boosterReady = false,
            stabilizingReason = "Animasi papan berlangsung — menunggu stabil..."
        )
        assertEquals("Animasi papan berlangsung — menunggu stabil...", waiting.statusMessage)

        // After unstable frame clears pendingEvalSignature, stale eval must still be rejected
        val rejectedAfterUnstable = ctrl.onRecommendationReady(
            boardSignature = 501L,
            primarySwapLabel = "(0,0)→(0,1)",
            expectedPoints = 50,
            elapsedMs = 80L,
            movesSource = MoveSource.PIPS,
            unknownRatio = 0.12f,
            movesRemaining = 6
        )
        assertFalse(rejectedAfterUnstable.markerVisible)
        assertTrue(rejectedAfterUnstable.clearRecommendations)

        // Even after EVALUATE, unknownRatio > MAX_READABLE_UNKNOWN_RATIO must be rejected
        ctrl.onFrameEvaluatedReadiness(502L, 0.10f, true, false, false, 6, 10, false)
        val overThreshold = ctrl.onRecommendationReady(
            boardSignature = 502L,
            primarySwapLabel = "(0,0)→(0,1)",
            expectedPoints = 50,
            elapsedMs = 80L,
            movesSource = MoveSource.PIPS,
            unknownRatio = 0.70f,
            movesRemaining = 6
        )
        assertFalse(overThreshold.markerVisible)
        assertTrue(overThreshold.clearRecommendations)
    }

    @Test
    fun frameProcessorGuardsEnforceThresholdsAndSwapRejection() {
        val stableDecision = FrameStabilityDecision(
            isStable = true,
            isBlockedOrBlack = false,
            isLobbyOrMenu = false,
            shouldAutoUnlockManualLocks = false,
            profileToUse = ColorProfileKind.NORMAL
        )
        assertTrue(isForceInstantEvalAllowed(false, 123L, false, 0.40f, stableDecision))
        assertFalse(isForceInstantEvalAllowed(false, 123L, false, 0.67f, stableDecision))
        assertFalse(isForceInstantEvalAllowed(false, 123L, false, 0.40f, stableDecision.copy(isStable = false)))
        assertFalse(isForceInstantEvalAllowed(false, 123L, false, 0.40f, stableDecision.copy(isLikelySwap = true)))
        assertFalse(isForceInstantEvalAllowed(true, 123L, false, 0.20f, stableDecision))

        val mildUnstable = stableDecision.copy(isStable = false, structuralDiff = 1, unknownJump = 0.02f)
        assertTrue(shouldApplyShimmerGrace(mildUnstable, 1, false, false, false, 0.20f, true))
        assertFalse(shouldApplyShimmerGrace(mildUnstable.copy(isLikelySwap = true), 1, false, false, false, 0.20f, true))
        assertFalse(shouldApplyShimmerGrace(mildUnstable.copy(structuralDiff = 3), 1, false, false, false, 0.20f, true))
        assertFalse(shouldApplyShimmerGrace(mildUnstable.copy(unknownJump = 0.12f), 1, false, false, false, 0.20f, true))
        assertFalse(shouldApplyShimmerGrace(mildUnstable, 1, false, false, false, 0.50f, true))
        assertFalse(shouldApplyShimmerGrace(mildUnstable, 2, false, false, false, 0.20f, true))

        // Null-frame force recalc rejects unreadable board (> 0.65f)
        val unreadableCells = MutableList<CellContent>(49) { CellContent.Unknown }
        for (i in 0 until 15) unreadableCells[i] = CellContent.ColorPiece(PieceColor.RED)
        val unreadableState = LiveCaptureState(
            isServiceRunning = true,
            status = CaptureStatus.RUNNING,
            autoLoopState = AutoLoopState.SHOW_RECOMMENDATION,
            lastCapturedBoard = BoardState(7, 7, unreadableCells),
            effectiveParams = EventParameters(movesRemaining = 5, movesSource = MoveSource.PIPS),
            forceRecalcTrigger = 99L
        )
        assertFalse(canTriggerForceRecalcOnNullFrame(unreadableState))

        // Engine aligns InsufficientBoard to unified 0.65f threshold
        val engineRes = RecommendationEngineV2.evaluate(
            board = BoardState(7, 7, unreadableCells),
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(movesRemaining = 5)
        )
        assertTrue("Board with 34/49 (0.69) unknown must return InsufficientBoard", engineRes is EvaluationResult.InsufficientBoard)
    }

    @Test
    fun frameDigestKeyChangesWhenConfigChangesOnStaticPixels() {
        val w = 160
        val h = 240
        val pixels = IntArray(w * h) { 0xFF336699.toInt() }
        val baseCfg = LiveCaptureConfig(
            rows = 7,
            cols = 7,
            paletteSize = 6,
            assistOption = ColorBlindAssistOption.AUTO,
            roi = NormalizedRoi.DEFAULT_PORTRAIT
        )
        val base = computeFrameDigestKey(pixels, w, h, baseCfg, null)
        assertNotEquals(base, computeFrameDigestKey(pixels, w, h, baseCfg.copy(rows = 8, cols = 8), null))
        assertNotEquals(base, computeFrameDigestKey(pixels, w, h, baseCfg.copy(paletteSize = 7), null))
        assertNotEquals(base, computeFrameDigestKey(pixels, w, h, baseCfg.copy(assistOption = ColorBlindAssistOption.ON), null))
        assertNotEquals(base, computeFrameDigestKey(pixels, w, h, baseCfg.copy(roi = baseCfg.roi.shifted(0.02f, 0f)), null))
    }
}
