package com.example

import com.example.capture.AutoLoopController
import com.example.engine.BoosterTargetRecommendation
import com.example.engine.BoosterTargetSolver
import com.example.engine.BoosterTargetType
import com.example.engine.LoadoutStrategyContext
import com.example.engine.SimulationResult
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvisor
import com.example.model.BoardState
import com.example.model.BoosterActionKind
import com.example.model.BoosterCatalog
import com.example.model.CellContent
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.MoveZone
import com.example.model.PieceColor
import com.example.vision.BoosterChargeReading
import com.example.vision.BoosterStabilityTracker
import com.example.vision.HudVisualScanResult
import com.example.vision.HudVisualScanner
import com.example.vision.NormalizedRoi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoosterChargeAndHoldAuditTest {

    private fun sampleBoard(): BoardState {
        val pattern = listOf(
            PieceColor.RED, PieceColor.GREEN, PieceColor.YELLOW,
            PieceColor.PURPLE, PieceColor.BLUE, PieceColor.ORANGE
        )
        val cells = MutableList<CellContent>(49) { idx ->
            val r = idx / 7
            val c = idx % 7
            CellContent.ColorPiece(pattern[(r * 2 + c) % pattern.size])
        }
        return BoardState(rows = 7, cols = 7, cells = cells)
    }

    private fun simWith(
        directPoints: Int = 10,
        chargeBlueLower: Int = 0,
        chargeBlueUpper: Int = chargeBlueLower,
        chestChargeBonus: Int = 0,
        extraMoveCount: Int = 0
    ): SimulationResult = SimulationResult(
        finalBoard = sampleBoard(),
        directPoints = directPoints,
        cappedCheckpointPoints = directPoints,
        destroyedCount = 3,
        cascadeWaves = 1,
        createdSpecials = emptyList(),
        triggeredSpecials = emptyList(),
        specialChainCount = 0,
        extraMoveCount = extraMoveCount,
        chargeBlueLower = chargeBlueLower,
        chargeBlueUpper = chargeBlueUpper,
        opponentRedCharge = 0,
        mushroomsTriggered = 0,
        clearedCoords = emptySet(),
        cascadeEstimated = false,
        isSpecialComboSwap = false,
        chestChargeBonus = chestChargeBonus
    )

    @Test
    fun boosterStabilityTracker_rejectsStrayFractionClearsStaleChargeAndEstimatesFromBar() {
        val tracker = BoosterStabilityTracker()
        val midBarVis = HudVisualScanResult(
            hasBottomTrayVisible = true,
            visualBoosterReady = false,
            boosterChargeFillRatio = 0.58f
        )
        // Visual-only frame estimates ~4/7 when catalog target is 7
        val estStatus = tracker.observe(
            visual = midBarVis,
            ocrCharge = null,
            manualLocked = false,
            manualReadyValue = false,
            expectedTargetCost = 7
        )
        assertFalse(estStatus.boosterReady)
        assertEquals(4, estStatus.chargeCurrent)
        assertEquals(7, estStatus.chargeTarget)
        assertTrue(estStatus.isEstimatedFromBar)

        // Stray 1-frame tiny OCR fraction (2/2 when authoritative target = 7) must NOT flip ready in 1 frame
        val stray = tracker.observe(
            visual = midBarVis,
            ocrCharge = BoosterChargeReading(current = 2, target = 2),
            manualLocked = false,
            manualReadyValue = false,
            expectedTargetCost = 7
        )
        assertFalse("1-frame mismatched 2/2 OCR must not flip booster ready", stray.boosterReady)

        // Valid 7/7 OCR immediately flips ready
        val ready = tracker.observe(
            visual = HudVisualScanResult(hasBottomTrayVisible = true, visualBoosterReady = true, boosterChargeFillRatio = 1f),
            ocrCharge = BoosterChargeReading(current = 7, target = 7),
            manualLocked = false,
            manualReadyValue = false,
            expectedTargetCost = 7
        )
        assertTrue(ready.boosterReady)
        assertEquals(7, ready.chargeCurrent)
        assertFalse(ready.isEstimatedFromBar)

        // Ready -> 2 frames of empty visual bar (without OCR text) clears stale 7/7 and marks activationDetected
        val emptyVis = HudVisualScanResult(hasBottomTrayVisible = true, visualBoosterReady = false, boosterChargeFillRatio = 0f)
        val afterUse1 = tracker.observe(emptyVis, ocrCharge = null, manualLocked = false, manualReadyValue = false, expectedTargetCost = 7)
        assertTrue(afterUse1.boosterReady)
        val afterUse2 = tracker.observe(emptyVis, ocrCharge = null, manualLocked = false, manualReadyValue = false, expectedTargetCost = 7)
        assertFalse(afterUse2.boosterReady)
        assertTrue(afterUse2.activationDetected)
        assertEquals("Stale 7/7 committedCharge must clear on activation", 0, afterUse2.chargeCurrent)

        // Manual lock override reflects manual ready state immediately
        val manualReady = tracker.observe(emptyVis, ocrCharge = null, manualLocked = true, manualReadyValue = true, expectedTargetCost = 7)
        assertTrue(manualReady.boosterReady)
        assertEquals(7, manualReady.chargeCurrent)
        val manualOff = tracker.observe(emptyVis, ocrCharge = null, manualLocked = true, manualReadyValue = false, expectedTargetCost = 7)
        assertFalse(manualOff.boosterReady)
        assertEquals(0, manualOff.chargeCurrent)
    }

    @Test
    fun hudVisualScanner_ignoresLeftIconBlueBleedIntoChargeBar() {
        val w = 200
        val h = 300
        val pixels = IntArray(w * h) { 0xFF121822.toInt() }
        val roi = NormalizedRoi(0.08f, 0.25f, 0.92f, 0.72f)
        val trayTop = (h * 0.74f).toInt()
        val trayBottom = (h * 0.94f).toInt()
        val roiLeftPx = (roi.left * w).toInt()
        val roiRightPx = (roi.right * w).toInt()
        val roiWidthPx = roiRightPx - roiLeftPx

        // Paint bright blue ONLY on far-left icon badge area (0%..11% of ROI width), leaving charge bar strip (14%..45%) dark
        val iconRightPx = roiLeftPx + (roiWidthPx * 0.11f).toInt()
        for (y in trayTop until trayBottom) {
            for (x in roiLeftPx until iconRightPx) {
                pixels[y * w + x] = 0xFF1E90FF.toInt()
            }
        }

        val scan = HudVisualScanner.scan(pixels, w, h, roi)
        assertFalse("Blue booster icon artwork on far left must not trigger visualBoosterReady", scan.visualBoosterReady)
        assertTrue("Charge fill ratio must stay low when bar strip itself is dark (${scan.boosterChargeFillRatio})", scan.boosterChargeFillRatio < 0.20f)
    }

    @Test
    fun autoLoopController_roundActivationPersistsAcrossOpponentTurnAndGovernsRampUpAndCap() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(false)

        // Activation 1 in Round 1
        ctrl.onFrameEvaluatedReadiness(10L, 0f, true, isOpponentTurn = false, isPaused = false, 6, 100, boosterReady = true, currentRound = 1)
        val act1 = ctrl.onFrameEvaluatedReadiness(11L, 0f, true, isOpponentTurn = false, isPaused = false, 6, 180, boosterReady = false, currentRound = 1)
        assertEquals(1, act1.boosterActivationsThisTurn)
        assertEquals(1, act1.boosterActivationsThisRound)

        // Opponent turn resets per-turn counter to 0, but round counter remains 1!
        val opp = ctrl.onFrameEvaluatedReadiness(11L, 0f, true, isOpponentTurn = true, isPaused = false, 6, 180, boosterReady = false, currentRound = 1)
        assertEquals(0, opp.boosterActivationsThisTurn)
        assertEquals(1, opp.boosterActivationsThisRound)

        // Activation 2 in Round 1 -> round counter reaches 2
        ctrl.onFrameEvaluatedReadiness(12L, 0f, true, isOpponentTurn = false, isPaused = false, 5, 200, boosterReady = true, currentRound = 1)
        val act2 = ctrl.onFrameEvaluatedReadiness(13L, 0f, true, isOpponentTurn = false, isPaused = false, 5, 310, boosterReady = false, currentRound = 1)
        assertEquals(1, act2.boosterActivationsThisTurn)
        assertEquals(2, act2.boosterActivationsThisRound)

        // With 2 round activations & opponent turn clearing turn counter, Ramp Up & Limited Activations still use round count = 2
        val booster = BoosterCatalog.findById("laser_beam")!! // base cost 7
        val limitedParams = EventParameters(
            activeBoosterId = "laser_beam",
            isBoosterReady = true,
            activeModifiers = setOf(ModifierId.LIMITED_ACTIVATIONS, ModifierId.RAMP_UP),
            boosterActivationsThisTurn = opp.boosterActivationsThisTurn,
            boosterActivationsThisRound = act2.boosterActivationsThisRound
        )
        assertEquals(9, BoosterCatalog.effectiveChargeCost(booster, limitedParams))
        val advice = TimingAdvisor.advise(
            mode = GameMode.PVP_STANDARD,
            params = limitedParams,
            topSim = null,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL
        )
        assertEquals(BoosterActionKind.LOCKED_OUT, advice.actionKind)

        // Advancing to Round 2 resets round activation counter to 0
        val round2 = ctrl.onFrameEvaluatedReadiness(20L, 0f, true, isOpponentTurn = false, isPaused = false, 6, 310, boosterReady = false, currentRound = 2)
        assertEquals(0, round2.boosterActivationsThisRound)
    }

    @Test
    fun loadoutStrategyContext_and_timingAdvisor_handleEstimatedVisualChargeAndChestBonus() {
        val estParams = EventParameters(
            activeBoosterId = "magic_wand",
            isBoosterReady = false,
            boosterChargeCurrent = 4,
            boosterChargeTarget = 7,
            isBoosterChargeEstimated = true,
            movesRemaining = 6
        )
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, estParams)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, estParams, strat)
        assertTrue(loadout.isChargeEstimated)
        assertEquals(3, loadout.remainingChargeNeeded)

        val estAdvice = TimingAdvisor.advise(
            mode = GameMode.PERFECT_HEIST,
            params = estParams,
            topSim = null,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL,
            strategyProfile = strat,
            loadoutContext = loadout
        )
        assertEquals("~4/7", estAdvice.chargeProgressText)
        assertTrue(estAdvice.isFragileChargeEstimate)
        assertEquals("Tahan ~4/7", estAdvice.pillLabel)

        // Chest charge bonus + blue charge completes bar after swap #1 (5/7, remaining = 2, 1 blue + 2 chest = 3 >= 2)
        val chestParams = estParams.copy(boosterChargeCurrent = 5, isBoosterChargeEstimated = false)
        val chestLoadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, chestParams, strat)
        val chestAdvice = TimingAdvisor.advise(
            mode = GameMode.PERFECT_HEIST,
            params = chestParams,
            topSim = simWith(chargeBlueLower = 1, chestChargeBonus = 2),
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL,
            strategyProfile = strat,
            loadoutContext = chestLoadout
        )
        assertTrue("Chest bonus should satisfy remaining charge", chestAdvice.shortChip.contains("Penuh sesudah #1"))
    }

    @Test
    fun timingAdvisor_adaptiveExtraMoveHoldVsAntiBlueWastePress() {
        val readyTarget = BoosterTargetRecommendation(
            boosterId = "magic_wand",
            boosterShortName = "Wand",
            targetType = BoosterTargetType.COLOR,
            readinessScore = 76,
            readinessThreshold = 58,
            isReadyToActivate = true,
            shortLabel = "Wand: Hijau (12)",
            detailReason = "Target Hijau bernilai tinggi",
            simulatedPointsEstimate = 24
        )
        val params = EventParameters(
            activeBoosterId = "magic_wand",
            isBoosterReady = true,
            movesRemaining = 6
        )
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)

        // Case 1: Swap #1 grants Extra Move -> HOLD_AFTER_MOVE
        val extraMoveAdvice = TimingAdvisor.advise(
            mode = GameMode.PERFECT_HEIST,
            params = params,
            topSim = simWith(directPoints = 14, chargeBlueLower = 4, extraMoveCount = 1),
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL,
            strategyProfile = strat,
            boosterTarget = readyTarget
        )
        assertEquals(BoosterActionKind.HOLD_AFTER_MOVE, extraMoveAdvice.actionKind)
        assertTrue(extraMoveAdvice.shortChip.contains("Extra Move"))

        // Case 2: Swap #1 has heavy blue waste (+4) and no Extra Move -> ACTIVATE_NOW anti-waste
        val antiWasteAdvice = TimingAdvisor.advise(
            mode = GameMode.PERFECT_HEIST,
            params = params,
            topSim = simWith(directPoints = 12, chargeBlueLower = 4, extraMoveCount = 0),
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL,
            strategyProfile = strat,
            boosterTarget = readyTarget
        )
        assertEquals(BoosterActionKind.ACTIVATE_NOW, antiWasteAdvice.actionKind)
        assertTrue(antiWasteAdvice.shortChip.contains("Anti-buang +4"))
    }
}
