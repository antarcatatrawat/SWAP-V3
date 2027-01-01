package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.MatchContextLockController
import com.example.capture.MatchLockPhase
import com.example.model.BoosterCatalog
import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.LastSetupSnapshot
import com.example.model.ModeCategoryTab
import com.example.model.ModifierId
import com.example.model.PermanentMutation
import com.example.model.PerkCatalog
import com.example.model.PieceColor
import com.example.ui.SetupStep
import com.example.ui.SoloAdvisorViewModel
import com.example.vision.HudFingerprint
import com.example.vision.LoadoutDetector
import com.example.vision.ModeClassifier
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SetupManualAuditRegressionTest {

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("solo_advisor_calibration_v1", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        LiveCaptureSessionBus.updateConfig(preserveLiveParams = false, overrideLockedFields = true) { LiveCaptureConfig() }
        LiveCaptureSessionBus.updateState { LiveCaptureState() }
    }

    @After
    fun tearDown() {
        LiveCaptureSessionBus.updateConfig(preserveLiveParams = false, overrideLockedFields = true) { LiveCaptureConfig() }
        LiveCaptureSessionBus.updateState { LiveCaptureState() }
    }

    @Test
    fun matchContextLock_fullManualLockSurvivesLobbyAndNewMatchUntilReset() {
        val controller = MatchContextLockController()
        controller.resetForNewSession(
            initialMode = GameMode.SCORE_RALLY,
            initialOfficialModeId = "score_rally",
            isPinned = true,
            isLoadoutPinned = true,
            nowMs = 1_000L
        )
        controller.syncManualPin(
            mode = GameMode.SCORE_RALLY,
            officialModeId = "score_rally",
            modifiers = setOf(ModifierId.BOOSTED),
            boosterId = "doctor_color",
            perk1Id = "teleport",
            perk2Id = "hammer",
            pinMode = true,
            pinLoadout = true,
            nowMs = 1_500L
        )
        assertEquals(MatchLockPhase.HARD_LOCKED, controller.current().phase)

        // Lobby and new-match transitions MUST NOT drop full manual lock
        controller.onLobbyEntered()
        assertEquals(MatchLockPhase.HARD_LOCKED, controller.current().phase)
        assertEquals("score_rally", controller.current().lockedOfficialModeId)

        controller.onNewMatchReset()
        assertEquals(MatchLockPhase.HARD_LOCKED, controller.current().phase)
        assertEquals("doctor_color", controller.current().lockedBoosterId)

        val competingLobbyMode = ModeClassifier.classify(
            bannerText = "Perfect Heist",
            hud = HudFingerprint(hasSafeLabel = true, isLobbyScreen = true)
        )
        val competingLoadout = LoadoutDetector.detectFromText("All Aboard | Shuffle | Mini Bandit")
        val observed = controller.observe(
            isLobbyScreen = true,
            isBoardVisible = false,
            rawModeClass = competingLobbyMode,
            rawLoadout = competingLoadout,
            observedDistinctColors = 5,
            nowMs = 4_000L
        )
        assertEquals(MatchLockPhase.HARD_LOCKED, observed.snapshot.phase)
        assertEquals("score_rally", observed.effectiveModeClass.officialModeId)
        assertEquals("doctor_color", observed.effectiveLoadout.booster.item?.id)

        // Explicit reset unlocks cleanly
        controller.syncManualPin(
            mode = null,
            officialModeId = null,
            modifiers = emptySet(),
            boosterId = null,
            perk1Id = null,
            perk2Id = null,
            pinMode = false,
            pinLoadout = false,
            nowMs = 5_000L
        )
        assertEquals(MatchLockPhase.UNLOCKED, controller.current().phase)
    }

    @Test
    fun liveCaptureSessionBus_lockWizardBaselineLocksModeAndLoadoutAndCleansConfig() {
        val booster = BoosterCatalog.allBoosters.first()
        val p1 = PerkCatalog.allPerks[0]
        val p2 = PerkCatalog.allPerks[1]
        val params = EventParameters(
            selectedOfficialModeId = "five_colors",
            activeModifiers = setOf(ModifierId.FIVE_COLORS, ModifierId.SUPER_SIZED),
            activeBoosterId = booster.id,
            selectedPerkIds = p1.id to p2.id
        )

        LiveCaptureSessionBus.lockWizardBaseline(GameMode.PVP_DAILY, params)

        val state = LiveCaptureSessionBus.state.value
        val cfg = LiveCaptureSessionBus.config.value
        assertTrue(state.isAutoModePinned)
        assertTrue(state.isAutoLoadoutPinned)
        assertEquals(MatchLockPhase.HARD_LOCKED, state.matchLockPhase)
        assertEquals("five_colors", state.effectiveParams.selectedOfficialModeId)
        assertFalse(ModifierId.FIVE_COLORS in state.effectiveParams.activeModifiers)
        assertTrue(ModifierId.SUPER_SIZED in state.effectiveParams.activeModifiers)
        assertEquals(8, cfg.rows)
        assertEquals(8, cfg.cols)
        assertEquals(5, cfg.paletteSize)

        LiveCaptureSessionBus.resetModeToAuto()
        assertFalse(LiveCaptureSessionBus.state.value.isAutoModePinned)
        assertTrue(LiveCaptureSessionBus.state.value.isAutoLoadoutPinned)
        assertEquals(MatchLockPhase.HARD_LOCKED, LiveCaptureSessionBus.state.value.matchLockPhase)

        LiveCaptureSessionBus.resetLoadoutToAuto()
        assertFalse(LiveCaptureSessionBus.state.value.isAutoLoadoutPinned)
        assertEquals(MatchLockPhase.UNLOCKED, LiveCaptureSessionBus.state.value.matchLockPhase)

        LiveCaptureSessionBus.lockWizardBaseline(GameMode.PVP_DAILY, params)
        LiveCaptureSessionBus.unlockMatchIdentity()
        val afterUnlock = LiveCaptureSessionBus.state.value
        assertFalse(afterUnlock.isAutoModePinned)
        assertFalse(afterUnlock.isAutoLoadoutPinned)
        assertNull(afterUnlock.wizardBaselineHash)
        assertFalse(afterUnlock.setupChangedInOverlay)
    }

    @Test
    fun viewModel_selectOfficialModeCleansStaleContextualParamsAndSyncsTab() {
        val vm = SoloAdvisorViewModel(app)

        vm.selectOfficialMode("solo_quest")
        vm.setSoloQuestSubMode("cosmic_rush")
        assertEquals(40, vm.uiState.value.params.oxygenSeconds)

        // Select Lights Up + Super Sized to seed activeTargetColumn = 7
        vm.selectOfficialMode("lights_up")
        vm.toggleWizardModifier(ModifierId.SUPER_SIZED)
        vm.updateParams { it.copy(activeTargetColumn = 7) }
        assertEquals(7, vm.uiState.value.params.activeTargetColumn)
        assertNull(vm.uiState.value.params.soloQuestSubModeId)
        assertNull(vm.uiState.value.params.oxygenSeconds)

        // Select Hot Color (Studio) with ORANGE and then switch to 5 Colors (Daily):
        // tab must sync to DAILY and ORANGE hotColor must be cleaned
        vm.selectOfficialMode("hot_color")
        vm.updateParams { it.copy(hotColor = PieceColor.ORANGE) }
        assertEquals(ModeCategoryTab.STUDIO, vm.uiState.value.setupWizard.selectedTab)
        assertEquals(PieceColor.ORANGE, vm.uiState.value.params.hotColor)
        assertNull(vm.uiState.value.params.activeTargetColumn)

        vm.selectOfficialMode("five_colors")
        val afterSwitch = vm.uiState.value
        assertEquals(ModeCategoryTab.DAILY, afterSwitch.setupWizard.selectedTab)
        assertNull(afterSwitch.params.hotColor)

        vm.confirmNoModifiers()
        assertEquals(7, vm.uiState.value.manualBoard.rows)
    }

    @Test
    fun viewModel_wizardCompletionAndApplyLastSetupSnapshotRestoresFullContext() {
        val vm = SoloAdvisorViewModel(app)
        vm.selectOfficialMode("lights_up")
        vm.confirmModeStep()
        vm.toggleWizardModifier(ModifierId.SUPER_SIZED)
        vm.updateParams { it.copy(activeTargetColumn = 7, totalRounds = 3) }
        vm.toggleMutation(PermanentMutation.BOMBS_ON_REFILL)
        vm.confirmModifierStep()

        val pair = vm.uiState.value.pairResults.first()
        vm.selectWizardPair(pair)

        val afterConfirm = vm.uiState.value
        assertTrue(afterConfirm.setupWizard.canStartOverlay)
        assertEquals(8, afterConfirm.manualBoard.rows)
        val savedSnap = afterConfirm.calibration.lastSetupSnapshot
        assertNotNull(savedSnap)
        assertEquals(7, savedSnap!!.activeTargetColumn)
        assertEquals(3, savedSnap.totalRounds)
        assertTrue(PermanentMutation.BOMBS_ON_REFILL in savedSnap.activeMutations)

        // Reload in a new ViewModel and apply last snapshot
        val vm2 = SoloAdvisorViewModel(app)
        vm2.applyLastSetupSnapshot()
        val restored = vm2.uiState.value
        assertTrue(restored.setupWizard.modeConfirmed)
        assertTrue(restored.setupWizard.modifierConfirmed)
        assertEquals(SetupStep.PAIR, restored.setupWizard.currentStep)
        assertEquals("lights_up", restored.setupWizard.selectedOfficialModeId)
        assertEquals(8, restored.manualBoard.rows)
        assertEquals(7, restored.params.activeTargetColumn)
        assertEquals(3, restored.params.totalRounds)
        assertTrue(PermanentMutation.BOMBS_ON_REFILL in restored.params.activeMutations)
    }

    @Test
    fun calibrationJsonCodec_lastSetupSnapshotRoundTripsAndSanitizesStaleReferences() {
        val snapshot = CalibrationSnapshot(
            lastSetupSnapshot = LastSetupSnapshot(
                officialModeId = "five_colors",
                modifiers = setOf(
                    ModifierId.FIVE_COLORS,
                    ModifierId.BOOSTED,
                    ModifierId.SPRINT,
                    ModifierId.ANY_MOVE,
                    ModifierId.GIMME_GREENS,
                    ModifierId.UNKNOWN_MODIFIER
                ),
                boosterId = BoosterCatalog.allBoosters.first().id,
                perk1Id = PerkCatalog.allPerks[0].id,
                perk2Id = PerkCatalog.allPerks[1].id,
                hotColor = PieceColor.ORANGE, // invalid for 5 Colors and non-HotColor mode
                energizedColors = setOf(PieceColor.ORANGE, PieceColor.BLUE),
                extraMoveMinMatch = 5,
                activeTargetColumn = 7, // invalid without SUPER_SIZED / TARGET_COLUMN mode
                activeMutations = setOf(PermanentMutation.COLOR_BONUS_ENERGY),
                totalRounds = 4,
                soloQuestSubModeId = "cosmic_rush" // invalid outside solo_quest
            )
        )

        val encoded = CalibrationJsonCodec.encode(snapshot)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        val decodedLast = decoded!!.lastSetupSnapshot!!
        assertEquals(7, decodedLast.activeTargetColumn)
        assertEquals(setOf(PermanentMutation.COLOR_BONUS_ENERGY), decodedLast.activeMutations)
        assertEquals(4, decodedLast.totalRounds)

        val store = CalibrationStore(app)
        store.save(decoded)
        val (sanitized, changes) = store.sanitizeNow()
        assertTrue(changes > 0)
        val cleanLast = sanitized.lastSetupSnapshot!!
        assertFalse(ModifierId.FIVE_COLORS in cleanLast.modifiers)
        assertFalse(ModifierId.UNKNOWN_MODIFIER in cleanLast.modifiers)
        assertTrue(cleanLast.modifiers.size <= 3)
        assertNull(cleanLast.hotColor)
        assertNull(cleanLast.activeTargetColumn)
        assertNull(cleanLast.soloQuestSubModeId)

        // Legacy JSON missing new fields still decodes cleanly
        val legacyJson = """
            {
              "version": 3,
              "lastSetup": {
                "modeId": "score_rally",
                "modifiers": ["BOOSTED"],
                "extraMoveX": 4
              }
            }
        """.trimIndent()
        val legacyDecoded = CalibrationJsonCodec.decode(legacyJson)
        assertNotNull(legacyDecoded?.lastSetupSnapshot)
        val legacyLast = legacyDecoded!!.lastSetupSnapshot!!
        assertNull(legacyLast.activeTargetColumn)
        assertNull(legacyLast.totalRounds)
        assertTrue(legacyLast.activeMutations.isEmpty())
    }
}
