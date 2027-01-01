package com.example

import com.example.capture.LiveCaptureSessionBus
import com.example.capture.MatchContextLockController
import com.example.capture.MatchLockPhase
import com.example.model.GameMode
import com.example.model.ModeConfidenceStatus
import com.example.model.ModifierId
import com.example.vision.CalibrationResult
import com.example.vision.HudFingerprint
import com.example.vision.HudVisualScanResult
import com.example.vision.HudVisualScanner
import com.example.vision.LoadoutDetector
import com.example.vision.ModeClassifier
import com.example.vision.NormalizedRoi
import com.example.vision.PerkStabilityTracker
import com.example.vision.PipReading
import com.example.vision.PipStabilityTracker
import com.example.vision.RoiTracker
import com.example.vision.RoiTrackingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchContextLockAndContinuityTest {

    @Test
    fun twoPhaseMatchLockFreezesModeAndPerksUntilLobbyOrManualUnlock() {
        val lock = MatchContextLockController(provisionalWindowMs = 3500L, toastDurationMs = 3000L)
        val lobbyMode = ModeClassifier.classify(
            bannerText = "Score Rally",
            hud = HudFingerprint(hasCheckpointLabel = true, isLobbyScreen = true)
        )
        val lobbyLoadout = LoadoutDetector.detectFromText("Doctor Color | Teleport | Hammer")

        // Lobby phase captures full context without hard lock yet
        val lobbyStep = lock.observe(
            isLobbyScreen = true,
            isBoardVisible = false,
            rawModeClass = lobbyMode,
            rawLoadout = lobbyLoadout,
            observedDistinctColors = null,
            nowMs = 1_000L
        )
        assertEquals(MatchLockPhase.UNLOCKED, lobbyStep.snapshot.phase)

        // Entering active board locks immediately with 3-second toast
        val boardStart = lock.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = lobbyMode.copy(lockedByLobby = true),
            rawLoadout = lobbyLoadout,
            observedDistinctColors = 6,
            nowMs = 2_000L
        )
        assertEquals(MatchLockPhase.HARD_LOCKED, boardStart.snapshot.phase)
        assertEquals("score_rally", boardStart.snapshot.lockedOfficialModeId)
        assertEquals("doctor_color", boardStart.snapshot.lockedBoosterId)
        assertNotNull(boardStart.justLockedToast)
        assertTrue(boardStart.justLockedToast!!.contains("Terkunci"))
        assertEquals(5_000L, boardStart.toastUntilMs)

        // Noisy mid-game frame trying to switch mode & perks MUST be ignored while HARD_LOCKED
        val noisyMode = ModeClassifier.classify(
            bannerText = "Perfect Heist",
            hud = HudFingerprint(hasSafeLabel = true, isLobbyScreen = false)
        )
        val noisyLoadout = LoadoutDetector.detectFromText("All Aboard | Shuffle | Mini Bandit")
        val midMatchStep = lock.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = noisyMode,
            rawLoadout = noisyLoadout,
            observedDistinctColors = 5,
            nowMs = 4_000L
        )
        assertEquals("score_rally", midMatchStep.effectiveModeClass.officialModeId)
        assertFalse(midMatchStep.effectiveModeClass.autoSwitched)
        assertEquals("doctor_color", midMatchStep.effectiveLoadout.booster.item?.id)
        assertFalse(ModifierId.FIVE_COLORS in midMatchStep.effectiveModeClass.detectedModifierIds)

        // Returning to lobby after gameplay unlocks cleanly
        val backLobby = lock.observe(
            isLobbyScreen = true,
            isBoardVisible = false,
            rawModeClass = noisyMode.copy(lockedByLobby = false),
            rawLoadout = noisyLoadout,
            observedDistinctColors = null,
            nowMs = 15_000L
        )
        assertEquals(MatchLockPhase.UNLOCKED, backLobby.snapshot.phase)
    }

    @Test
    fun midMatchStartProvisionalFillsMissingSlotThenSeals() {
        val lock = MatchContextLockController(provisionalWindowMs = 3500L, toastDurationMs = 3000L)
        val midMode = ModeClassifier.classify(
            bannerText = "",
            hud = HudFingerprint(hasOxygenBar = true, isLobbyScreen = false)
        )
        val partialLoadout = LoadoutDetector.detectFromText("Vinnie Valentine | Teleport")

        val step1 = lock.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = midMode,
            rawLoadout = partialLoadout,
            observedDistinctColors = 6,
            nowMs = 10_000L
        )
        assertEquals(MatchLockPhase.PROVISIONAL, step1.snapshot.phase)
        assertEquals("cosmic_rush", step1.snapshot.lockedOfficialModeId)

        // Empty slot fills monotonically during provisional window, then seals after >=3.5s
        val fullLoadout = LoadoutDetector.detectFromText("Vinnie Valentine | Teleport | Hammer")
        val step2 = lock.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = midMode,
            rawLoadout = fullLoadout,
            observedDistinctColors = 6,
            nowMs = 13_600L
        )
        assertEquals(MatchLockPhase.HARD_LOCKED, step2.snapshot.phase)
        assertEquals("hammer", step2.snapshot.lockedPerk2Id)
        assertNotNull(step2.justLockedToast)
    }

    @Test
    fun maxObservedSixColorsBlocksTransientFiveColorsSwitch() {
        val fp = HudFingerprint.fromOcrText(
            rawText = "200 180",
            observedColorCount = 5,
            maxObservedColorsInMatch = 6
        )
        assertEquals(6, fp.observedColorCount)
        assertFalse(ModifierId.FIVE_COLORS in fp.detectedModifiers)
    }

    @Test
    fun perkStabilityTrackerAntiFlickerAndUsedLatch() {
        val tracker = PerkStabilityTracker()
        val dim1 = HudVisualScanResult(hasBottomTrayVisible = true, perk1Available = false, perk2Available = true)
        val lit = HudVisualScanResult(hasBottomTrayVisible = true, perk1Available = true, perk2Available = true)

        // 1..4 dim frames do NOT flip/latch yet (5-frame threshold)
        repeat(4) {
            val f = tracker.observe(dim1)
            assertTrue(f.perk1Available)
            assertFalse(f.perk1LatchedUsed)
        }

        // Dark frame decays pending streak rather than latching
        val dark = tracker.observe(dim1, isVeryDark = true)
        assertTrue(dark.perk1Available)
        assertFalse(dark.perk1LatchedUsed)

        // 2 more consecutive dim frames reach 5-frame confirmation and latch Perk 1 as Terpakai
        tracker.observe(dim1)
        val latched = tracker.observe(dim1)
        assertFalse(latched.perk1Available)
        assertTrue(latched.perk1LatchedUsed)

        // Sparkle/lit frame cannot undo the latch
        val fAfterLit = tracker.observe(lit)
        assertFalse(fAfterLit.perk1Available)
        assertTrue(fAfterLit.perk1LatchedUsed)

        // Manual correction from Koreksi tab can restore Aktif
        tracker.setManual(0, true)
        val restored = tracker.observe(lit)
        assertTrue(restored.perk1Available)
        assertFalse(restored.perk1LatchedUsed)
    }

    @Test
    fun excludeRectOverLeftCardDoesNotTriggerFalseOpponentTurn() {
        val w = 200
        val h = 400
        val pixels = IntArray(w * h) { 0xFF10141C.toInt() }
        val roi = NormalizedRoi(0.05f, 0.24f, 0.95f, 0.74f)
        // Equal glowing cards left and right, EXCEPT floating bar covers left card
        for (y in 24 until 75) {
            for (x in 16 until 65) pixels[y * w + x] = 0xFF38BDF8.toInt()
            for (x in 135 until 184) pixels[y * w + x] = 0xFFFFD84A.toInt()
        }
        val barOverLeftCard = NormalizedRoi(0.02f, 0.05f, 0.36f, 0.20f)
        val scan = HudVisualScanner.scan(pixels, w, h, roi, excludeRect = barOverLeftCard)
        assertFalse("Left card overlap by floating bar must never trigger false opponent turn", scan.isOpponentTurnVisual)
    }

    @Test
    fun pipTrackerResistsSuddenZeroDropAndRoiHoldToleratesBlastMisses() {
        val pipTracker = PipStabilityTracker()
        val five = PipReading(5, 7, 0.92f, List(7) { it < 5 })
        val zero = PipReading(0, 7, 0.90f, List(7) { false })
        pipTracker.observe(five, manualLocked = false)
        pipTracker.observe(five, manualLocked = false)

        // 2 zero frames are NOT enough when jumping from 5 -> 0
        pipTracker.observe(zero, manualLocked = false)
        val after2Zero = pipTracker.observe(zero, manualLocked = false)
        assertEquals(5, after2Zero.acceptedCount)

        // ROI active-match miss tolerance keeps HOLDING through 6 explosion frames
        val roiTracker = RoiTracker()
        val board = CalibrationResult(true, NormalizedRoi(0.05f, 0.24f, 0.95f, 0.74f), 7, 7, 90, "ok")
        val miss = CalibrationResult(false, null, confidence = 0, reason = "blast")
        roiTracker.observe(board, autoEnabled = true, nowMs = 100L, holdMissLimit = 8)
        roiTracker.observe(board, autoEnabled = true, nowMs = 400L, holdMissLimit = 8)
        repeat(6) { idx ->
            val d = roiTracker.observe(miss, autoEnabled = true, nowMs = 1_000L + idx * 500L, holdMissLimit = 8)
            assertEquals(RoiTrackingStatus.HOLDING, d.status)
            assertFalse(d.shouldClearRecommendations)
        }
    }

    @Test
    fun loadoutNoiseWordsDoNotFalselyMatchShortPerks() {
        val det = LoadoutDetector.detectFromText("READY PLAY 4/7 BONUS SCORE TOP")
        assertEquals(ModeConfidenceStatus.UNKNOWN, det.booster.status)
        assertEquals(ModeConfidenceStatus.UNKNOWN, det.perk1.status)
        assertEquals(ModeConfidenceStatus.UNKNOWN, det.perk2.status)
    }

    @Test
    fun sessionBusQuickCorrectionsAndMinimizeWorkCleanly() {
        LiveCaptureSessionBus.markServiceStopped(null)
        LiveCaptureSessionBus.toggleBarMinimized()
        assertTrue(LiveCaptureSessionBus.state.value.isBarMinimized)
        LiveCaptureSessionBus.toggleScorePanel()
        assertFalse(LiveCaptureSessionBus.state.value.isBarMinimized)
        assertTrue(LiveCaptureSessionBus.state.value.isScorePanelExpanded)

        LiveCaptureSessionBus.setActiveOverlayTab(1)
        assertEquals(1, LiveCaptureSessionBus.state.value.activeOverlayTab)

        LiveCaptureSessionBus.cycleBooster()
        val b1 = LiveCaptureSessionBus.state.value.effectiveParams.activeBoosterId
        LiveCaptureSessionBus.cycleBooster()
        val b2 = LiveCaptureSessionBus.state.value.effectiveParams.activeBoosterId
        assertNotEquals(b1, b2)

        LiveCaptureSessionBus.cyclePerk(0)
        LiveCaptureSessionBus.cyclePerk(1)
        val perks = LiveCaptureSessionBus.state.value.effectiveParams.selectedPerkIds
        assertNotNull(perks?.first)
        assertNotNull(perks?.second)
        assertNotEquals(perks?.first, perks?.second)

        LiveCaptureSessionBus.togglePerkAvailability(0)
        assertFalse(LiveCaptureSessionBus.state.value.effectiveParams.perk1Available)
        LiveCaptureSessionBus.unlockMatchIdentity()
        assertEquals(MatchLockPhase.UNLOCKED, LiveCaptureSessionBus.state.value.matchLockPhase)
        assertFalse(LiveCaptureSessionBus.state.value.isAutoModePinned)
        assertFalse(LiveCaptureSessionBus.state.value.isAutoLoadoutPinned)
        assertTrue(LiveCaptureSessionBus.state.value.effectiveParams.perk1Available)
        LiveCaptureSessionBus.dismissMatchToast()
    }
}
