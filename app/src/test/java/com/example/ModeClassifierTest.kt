package com.example

import com.example.model.GameMode
import com.example.model.ModeConfidenceStatus
import com.example.vision.HudFingerprint
import com.example.vision.ModeClassifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModeClassifierTest {

    @Test
    fun detectsEnglishAndIndonesianBanners() {
        val party = ModeClassifier.classify(
            bannerText = "Party",
            hud = HudFingerprint(hasRoundTimer = true, isLobbyScreen = true)
        )
        assertEquals(GameMode.PARTY, party.mode)
        assertEquals(ModeConfidenceStatus.CONFIDENT, party.status)

        val knockoutId = ModeClassifier.classify(
            bannerText = "Sistem Gugur",
            hud = HudFingerprint(hasOpponentHpBar = true, isLobbyScreen = true)
        )
        assertEquals(GameMode.KNOCKOUT, knockoutId.mode)
        assertEquals(ModeConfidenceStatus.CONFIDENT, knockoutId.status)

        val rumble = ModeClassifier.classify(
            bannerText = "Match Rumble",
            hud = HudFingerprint(hasTop3Lives = true, hasRoundTimer = true, isLobbyScreen = true)
        )
        assertEquals(GameMode.MATCH_RUMBLE, rumble.mode)
        assertEquals(ModeConfidenceStatus.CONFIDENT, rumble.status)
    }

    @Test
    fun separatesPerfectHeistAndScoreRallyByHudCues() {
        val heist = ModeClassifier.classify(
            bannerText = "",
            hud = HudFingerprint(hasSafeLabel = true, hasPipStrip = true, hasMovesNumber = true)
        )
        assertEquals("perfect_heist", heist.officialModeId)
        assertTrue(heist.confidencePercent >= ModeClassifier.PERKIRAAN_THRESHOLD_PERCENT)

        val rally = ModeClassifier.classify(
            bannerText = "Score Rally",
            hud = HudFingerprint(hasCheckpointLabel = true, hasMoveRefreshLabel = true, hasScoreCapLabel = true)
        )
        assertEquals("score_rally", rally.officialModeId)
        assertEquals(ModeConfidenceStatus.CONFIDENT, rally.status)
    }

    @Test
    fun dailyModifierOverlapsStayPerkiraanWithoutLobbyOrDisambiguatingContext() {
        val overlaps = listOf(
            "5 Colors",
            "Anti Gravity",
            "Blow 'Em Up",
            "Color Crystals",
            "Knockout",
            "Rainbow",
            "Square Match",
            "Super Sized",
            "Zany Zappers"
        )
        for (name in overlaps) {
            val res = ModeClassifier.classify(
                bannerText = name,
                hud = HudFingerprint(hasScoreLabel = true)
            )
            assertEquals(
                "Overlap '$name' must be PERKIRAAN without lobby/context",
                ModeConfidenceStatus.PERKIRAAN,
                res.status
            )
            assertTrue("Overlap '$name' should flag isAmbiguousOverlap", res.isAmbiguousOverlap)
        }
    }

    @Test
    fun emptyOrNoisyInputReturnsUnknown() {
        val res = ModeClassifier.classify(
            bannerText = "123 456",
            hud = HudFingerprint()
        )
        assertEquals(ModeConfidenceStatus.UNKNOWN, res.status)
        assertFalse(res.isReliable)
    }

    @Test
    fun autoSwitchesOnLobbyReturnUnlessManuallyPinned() {
        val lockedHeist = ModeClassifier.classify(
            bannerText = "Perfect Heist",
            hud = HudFingerprint(hasSafeLabel = true, isLobbyScreen = true)
        )
        assertTrue(lockedHeist.lockedByLobby)

        val switched = ModeClassifier.classify(
            bannerText = "Score Rally",
            hud = HudFingerprint(hasCheckpointLabel = true, isLobbyScreen = true),
            previousLocked = lockedHeist
        )
        assertEquals("score_rally", switched.officialModeId)
        assertTrue(switched.autoSwitched)

        val pinned = ModeClassifier.classify(
            bannerText = "Score Rally",
            hud = HudFingerprint(hasCheckpointLabel = true, isLobbyScreen = true),
            previousLocked = lockedHeist,
            manualOverrideMode = GameMode.PERFECT_HEIST,
            manualOverrideOfficialId = "perfect_heist"
        )
        assertEquals(GameMode.PERFECT_HEIST, pinned.mode)
        assertEquals("perfect_heist", pinned.officialModeId)
        assertEquals(100, pinned.confidencePercent)
        assertTrue(pinned.isManuallyPinned)
        assertFalse(pinned.autoSwitched)
    }

    @Test
    fun midMatchBannerlessClassificationUsesHudVisualAndBoardCues() {
        val cosmicVisual = com.example.vision.HudVisualScanResult(hasOxygenBar = true)
        val cosmicFp = HudFingerprint.fromOcrText(
            rawText = "",
            hasPipStrip = false,
            isLobbyScreen = false,
            visual = cosmicVisual
        )
        val cosmic = ModeClassifier.classify(bannerText = "", hud = cosmicFp, previousLocked = null)
        assertEquals(GameMode.COSMIC_RUSH, cosmic.mode)
        assertEquals("cosmic_rush", cosmic.officialModeId)
        assertTrue("First confident detection must auto-switch", cosmic.autoSwitched)

        val fiveColorsFp = HudFingerprint.fromOcrText(
            rawText = "240 180",
            hasPipStrip = true,
            isLobbyScreen = false,
            visual = com.example.vision.HudVisualScanResult(hasDualScoreCards = true),
            observedColorCount = 5
        )
        val fiveColors = ModeClassifier.classify(bannerText = "", hud = fiveColorsFp, previousLocked = null)
        assertEquals("five_colors", fiveColors.officialModeId)
        assertTrue(fiveColors.confidencePercent >= ModeClassifier.CONFIDENT_THRESHOLD_PERCENT)

        val superSizedFp = HudFingerprint.fromOcrText(
            rawText = "",
            hasPipStrip = true,
            isLobbyScreen = false,
            visual = com.example.vision.HudVisualScanResult(hasDualScoreCards = true),
            gridRows = 8,
            gridCols = 8
        )
        val superSized = ModeClassifier.classify(bannerText = "", hud = superSizedFp, previousLocked = null)
        assertEquals("super_sized", superSized.officialModeId)
        assertEquals(ModeConfidenceStatus.CONFIDENT, superSized.status)
    }

    @Test
    fun modeStabilityTrackerRequiresTwoFramesMidMatchButSwitchesImmediatelyInLobby() {
        val tracker = com.example.vision.ModeStabilityTracker()
        val midMatchCosmic = ModeClassifier.classify(
            bannerText = "",
            hud = HudFingerprint.fromOcrText(
                rawText = "",
                isLobbyScreen = false,
                visual = com.example.vision.HudVisualScanResult(hasOxygenBar = true)
            )
        )
        val frame1 = tracker.observe(midMatchCosmic, GameMode.PVP_STANDARD, "pvp_standard")
        assertFalse("1st mid-match frame must not switch yet", frame1.autoSwitched)
        val frame2 = tracker.observe(midMatchCosmic, GameMode.PVP_STANDARD, "pvp_standard")
        assertTrue("2nd consistent mid-match frame commits switch", frame2.autoSwitched)

        val lobbyHeist = ModeClassifier.classify(
            bannerText = "Perfect Heist",
            hud = HudFingerprint(hasSafeLabel = true, isLobbyScreen = true)
        )
        val lobbyRes = tracker.observe(lobbyHeist, GameMode.COSMIC_RUSH, "cosmic_rush")
        assertTrue("Confident lobby banner switches immediately", lobbyRes.autoSwitched)
    }
}

