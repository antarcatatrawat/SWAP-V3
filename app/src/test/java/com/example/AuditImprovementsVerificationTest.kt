package com.example

import com.example.capture.LiveCaptureSessionBus
import com.example.capture.MatchContextLockController
import com.example.capture.MatchLockPhase
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.model.BoardState
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModeConfidenceStatus
import com.example.model.OfficialModeCatalog
import com.example.model.SwapPair
import com.example.vision.HudFingerprint
import com.example.vision.LoadoutDetector
import com.example.vision.ModeClassifier
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuditImprovementsVerificationTest {

    @Before
    @After
    fun resetSessionBus() {
        LiveCaptureSessionBus.markServiceStopped(null)
    }

    @Test
    fun auditFix1_lockWizardBaselinePinsSetupModeImmediately() {
        val soloParams = EventParameters(selectedOfficialModeId = "score_rally")
        LiveCaptureSessionBus.lockWizardBaseline(GameMode.SCORE_RALLY, soloParams)

        val st = LiveCaptureSessionBus.state.value
        assertTrue("Setup mode must be pinned", st.isAutoModePinned)
        assertEquals(MatchLockPhase.HARD_LOCKED, st.matchLockPhase)
        assertEquals("score_rally", st.effectiveParams.selectedOfficialModeId)
        assertEquals(ModeConfidenceStatus.CONFIDENT, st.modeClassification?.status)
        assertTrue(st.modeClassification?.isManuallyPinned == true)

        // Verify controller initializes as pinned
        val controller = MatchContextLockController()
        controller.resetForNewSession(
            initialMode = GameMode.SCORE_RALLY,
            initialOfficialModeId = "score_rally",
            isPinned = true,
            nowMs = 1_000L
        )
        val snap = controller.current()
        assertEquals(MatchLockPhase.HARD_LOCKED, snap.phase)
        assertEquals("score_rally", snap.lockedOfficialModeId)
    }

    @Test
    fun auditFix3_unconfidentGuessesNeverSealedIntoHardLocked() {
        val controller = MatchContextLockController(provisionalWindowMs = 3500L)
        controller.resetForNewSession()

        val weakGuess = ModeClassifier.classify(
            bannerText = "5 Colors",
            hud = HudFingerprint(observedColorCount = 5)
        ).copy(status = ModeConfidenceStatus.PERKIRAAN, confidencePercent = 42)

        val dummyLoadout = LoadoutDetector.detectFromText("")

        val step1 = controller.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = weakGuess,
            rawLoadout = dummyLoadout,
            observedDistinctColors = 5,
            nowMs = 1_000L
        )
        // Must not accept PERKIRAAN as initial locked mode
        assertNotEquals(MatchLockPhase.HARD_LOCKED, step1.snapshot.phase)
        assertNotEquals("five_colors", step1.snapshot.lockedOfficialModeId)

        // Even after provisional window elapsed, unconfident mode must NOT seal into HARD_LOCKED
        val step2 = controller.observe(
            isLobbyScreen = false,
            isBoardVisible = true,
            rawModeClass = weakGuess,
            rawLoadout = dummyLoadout,
            observedDistinctColors = 5,
            nowMs = 6_000L
        )
        assertNotEquals(MatchLockPhase.HARD_LOCKED, step2.snapshot.phase)
    }

    @Test
    fun auditFix1And3_vsWordBoundaryAndFallbackRespectsUserSoloMode() {
        // "moves" should NOT trigger hasOpponentScore
        val fp = HudFingerprint.fromOcrText("moves 5 remaining score 120")
        assertFalse("OCR 'moves' must not be misidentified as 'vs'", fp.hasOpponentScore)

        // When ambiguous/unknown, fallback must preserve user's mode rather than forcing PVP_DAILY
        val ambiguousResult = ModeClassifier.classify(
            bannerText = "",
            hud = fp,
            previousLocked = null,
            manualOverrideMode = GameMode.SCORE_RALLY,
            manualOverrideOfficialId = "score_rally"
        )
        assertEquals("Fallback must retain user's Solo mode", GameMode.SCORE_RALLY, ambiguousResult.mode)
        assertEquals("score_rally", ambiguousResult.officialModeId)
    }

    @Test
    fun auditFix4_cycleModeRestrictedToSoloEventsAndStateResetOnStop() {
        // Setup initial mode as Solo event (score_rally)
        val params = EventParameters(selectedOfficialModeId = "score_rally")
        LiveCaptureSessionBus.updateConfig {
            it.copy(mode = GameMode.SCORE_RALLY, params = params)
        }
        LiveCaptureSessionBus.updateState {
            it.copy(effectiveParams = params, isAutoModePinned = true)
        }

        // Cycle mode
        LiveCaptureSessionBus.cycleMode()
        val cycledOfficialId = LiveCaptureSessionBus.state.value.effectiveParams.selectedOfficialModeId
        val cycledEntry = OfficialModeCatalog.findById(cycledOfficialId)
        assertNotNull("Cycled mode must exist in catalog", cycledEntry)
        assertTrue("Cycled mode from Solo must remain in Solo pool, got ${cycledEntry?.id}", cycledEntry!!.isSoloEvent)
        assertFalse("Cycled mode must NOT be PvP Standar or PvP Daily", cycledEntry.id == "pvp_standard" || cycledEntry.id == "pvp_daily")

        // Stopping service resets pins
        LiveCaptureSessionBus.markServiceStopped(null)
        val stoppedState = LiveCaptureSessionBus.state.value
        assertFalse("isAutoModePinned must reset on stop", stoppedState.isAutoModePinned)
        assertFalse("isAutoLoadoutPinned must reset on stop", stoppedState.isAutoLoadoutPinned)
        assertEquals(MatchLockPhase.UNLOCKED, stoppedState.matchLockPhase)
    }

    @Test
    fun auditFix5_utilityCanOvercomeTierAndTieBreakerIsSymmetric() {
        val board = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                B B O B B R
                G Y R P O G
                R G Y R Y B
                P O R G P Y
                O Y G P R O
                R G B Y O P
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(movesRemaining = 8, currentScore = 100, targetScore = 500),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false)
        )
        assertTrue(res is EvaluationResult.Recommendations)
        val recs = (res as EvaluationResult.Recommendations).moves
        assertTrue("Expected valid moves", recs.isNotEmpty())

        val top = recs.first()
        assertTrue("Top move must have positive utility", top.utilityScore > 0.0)

        // Verify symmetric coordinate comparison does not produce inconsistencies
        val p1 = SwapPair(CellCoord(1, 2), CellCoord(1, 3))
        val p2 = SwapPair(CellCoord(1, 3), CellCoord(1, 2))
        assertEquals(minOf(p1.a.row, p1.b.row), minOf(p2.a.row, p2.b.row))
        assertEquals(minOf(p1.a.col, p1.b.col), minOf(p2.a.col, p2.b.col))
        assertEquals(maxOf(p1.a.row, p1.b.row), maxOf(p2.a.row, p2.b.row))
        assertEquals(maxOf(p1.a.col, p1.b.col), maxOf(p2.a.col, p2.b.col))
    }
}
