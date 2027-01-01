package com.example

import com.example.model.ModeConfidenceStatus
import com.example.vision.LoadoutDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadoutDetectorTest {

    @Test
    fun detectsBoosterAndTwoPerksIncludingMiniBandit() {
        val det = LoadoutDetector.detectFromText(
            rawLoadoutText = "Doctor Color | Mini Bandit | Hammer",
            boosterReady = true
        )
        assertEquals("doctor_color", det.booster.item?.id)
        assertEquals(ModeConfidenceStatus.CONFIDENT, det.booster.status)
        assertEquals(true, det.boosterReady)
        val perkIds = setOfNotNull(det.perk1.item?.id, det.perk2.item?.id)
        assertTrue("Expected mini_bandit in $perkIds", "mini_bandit" in perkIds)
        assertNotNull(det.perk1.item)
        assertNotNull(det.perk2.item)
    }

    @Test
    fun rejectsNumericNoiseWithoutGuessing() {
        val det = LoadoutDetector.detectFromText("12345 67:89")
        assertNull(det.booster.item)
        assertNull(det.perk1.item)
        assertNull(det.perk2.item)
        assertEquals(ModeConfidenceStatus.UNKNOWN, det.booster.status)
        assertEquals(false, det.autoUpdated)
    }

    @Test
    fun manualPinAlwaysWinsOverOcrText() {
        val det = LoadoutDetector.detectFromText(
            rawLoadoutText = "Doctor Color Hammer",
            manualBoosterId = "el_magneto",
            manualPerk1Id = "mini_bandit"
        )
        assertTrue(det.isManuallyPinned)
        assertEquals("el_magneto", det.booster.item?.id)
        assertEquals("mini_bandit", det.perk1.item?.id)
        assertEquals(100, det.booster.confidencePercent)
    }

    @Test
    fun marksAutoUpdatedOnFirstDetectionAndOnLobbyChange() {
        val first = LoadoutDetector.detectFromText("Doctor Color Hammer")
        assertTrue("First valid loadout detection must set autoUpdated = true", first.autoUpdated)
        val second = LoadoutDetector.detectFromText("All Aboard Mini Bandit", previous = first)
        assertTrue(second.autoUpdated)
        assertEquals("all_aboard", second.booster.item?.id)
    }

    @Test
    fun mergesOcrChargeAndVisualTrayAvailability() {
        val charge = com.example.vision.BoosterChargeReading(current = 4, target = 7)
        val visual = com.example.vision.HudVisualScanResult(
            hasBottomTrayVisible = true,
            visualBoosterReady = false,
            boosterTierHint = com.example.model.BoosterTier.GOLD,
            perk1Available = true,
            perk2Available = false
        )
        val det = LoadoutDetector.detectFromText(
            rawLoadoutText = "Vinnie Valentine | Teleport | Hammer",
            boosterCharge = charge,
            visual = visual
        )
        assertEquals("vinnie_valentine", det.booster.item?.id)
        assertEquals(4, det.boosterChargeCurrent)
        assertEquals(7, det.boosterChargeTarget)
        assertEquals(true, det.perk1Available)
        assertEquals(false, det.perk2Available)
    }

    @Test
    fun boosterStabilityTrackerHysteresisAndOcrActivation() {
        val tracker = com.example.vision.BoosterStabilityTracker()
        val chargingVis = com.example.vision.HudVisualScanResult(hasBottomTrayVisible = true, visualBoosterReady = false)
        val readyVis = com.example.vision.HudVisualScanResult(hasBottomTrayVisible = true, visualBoosterReady = true)

        val init = tracker.observe(chargingVis, com.example.vision.BoosterChargeReading(3, 7), manualLocked = false, manualReadyValue = false)
        assertEquals(false, init.boosterReady)

        // Single ready sparkle frame does not flip visual-only state
        val f1 = tracker.observe(readyVis, ocrCharge = null, manualLocked = false, manualReadyValue = false)
        assertEquals(false, f1.boosterReady)
        val f2 = tracker.observe(readyVis, ocrCharge = null, manualLocked = false, manualReadyValue = false)
        assertEquals(true, f2.boosterReady)

        // Immediate activation flip on strong OCR drop from ready -> 0/7
        val activated = tracker.observe(chargingVis, com.example.vision.BoosterChargeReading(0, 7), manualLocked = false, manualReadyValue = false)
        assertEquals(false, activated.boosterReady)
        assertTrue(activated.activationDetected)
    }
}

