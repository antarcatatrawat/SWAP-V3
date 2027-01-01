package com.example

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayControlView
import com.example.engine.BoosterStrategyRegistry
import com.example.engine.EvaluationResult
import com.example.engine.LoadoutStrategyContext
import com.example.engine.MoveRecommendation
import com.example.engine.PairRecommender
import com.example.engine.PerkTacticalAdvisor
import com.example.engine.SimulationResult
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvice
import com.example.model.BoardState
import com.example.model.BoosterCatalog
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.LastSetupSnapshot
import com.example.model.ModifierId
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModifierCatalog
import com.example.model.PerkCatalog
import com.example.model.PieceColor
import com.example.model.QuickPreset
import com.example.model.RiskProfile
import com.example.model.SwapPair
import com.example.model.UserInventoryProfile
import com.example.vision.LoadoutDetector
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CatalogSyncAndParityTest {

    @After
    fun tearDown() {
        LiveCaptureSessionBus.updateState { LiveCaptureState() }
    }

    private fun collectTextViews(root: View): List<TextView> {
        val out = mutableListOf<TextView>()
        if (root is TextView) out += root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                out += collectTextViews(root.getChildAt(i))
            }
        }
        return out
    }

    @Test
    fun catalogsHaveExactOfficialCountsAndOneToOneBoosterStrategyParity() {
        assertEquals(40, BoosterCatalog.allBoosters.size)
        assertEquals(14, PerkCatalog.allPerks.size)
        assertEquals(58, OfficialModeCatalog.allModes.size)
        assertEquals(31, OfficialModifierCatalog.allModifiers.size)
        assertEquals(32, ModifierId.entries.size) // 31 official + UNKNOWN_MODIFIER fallback

        // Verify official aligned names
        assertEquals("Quack Attack", BoosterCatalog.findById("rubber_ducky")?.name)
        assertEquals("Paint Bucket", BoosterCatalog.findById("paint_bucket")?.name)
        assertEquals("Balloon Blast!", BoosterCatalog.findById("balloon_blast")?.name)
        assertEquals("Valentine Vinnie", BoosterCatalog.findById("vinnie_valentine")?.name)
        assertEquals("Valentine Vinnie SE", BoosterCatalog.findById("vinnie_valentine_se")?.name)

        // Verify every single official booster has a dedicated strategy profile
        for (booster in BoosterCatalog.allBoosters) {
            val profile = BoosterStrategyRegistry.profileFor(booster.id)
            assertNotNull("Missing strategy profile for ${booster.id}", profile)
            assertEquals("Strategy mismatch for ${booster.id}", booster.id, profile!!.boosterId)
            assertTrue("Invalid threshold for ${booster.id}", profile.soloReadinessThreshold in 1..100)
        }

        // Retired Checkerboard must stay gone from catalog & OCR detection
        assertNull(PerkCatalog.findById("checkerboard"))
        val checkerOcr = LoadoutDetector.detectFromText("checkerboard")
        assertNull(checkerOcr.perk1.item)

        // Official aliases resolve accurately
        val quackOcr = LoadoutDetector.detectFromText("Quack Attack")
        assertEquals("rubber_ducky", quackOcr.booster.item?.id)
        val vinnieOcr = LoadoutDetector.detectFromText("Valentine Vinnie")
        assertEquals("vinnie_valentine", vinnieOcr.booster.item?.id)

        // Every default QuickPreset must point to a real OfficialModeCatalog entry
        for (tpl in QuickPreset.defaultTemplates) {
            assertNotNull("Broken default preset ${tpl.id} -> ${tpl.officialModeId}", OfficialModeCatalog.findById(tpl.officialModeId))
        }
    }

    @Test
    fun boosterClashUsesConservativeStrategyAndWarnsWithoutShield() {
        val params = EventParameters(selectedOfficialModeId = "booster_clash", shieldActive = false)
        val strategy = StrategyProfileResolver.resolve(GameMode.BOOSTER_CLASH, params)
        assertEquals("booster_clash", strategy.effectiveModeId)
        assertEquals(RiskProfile.CONSERVATIVE, strategy.defaultRiskProfile)
        assertTrue(strategy.honestyBadges.any { it.contains("Taruhan booster", ignoreCase = true) })

        val recs = PairRecommender.recommend(
            mode = GameMode.BOOSTER_CLASH,
            params = params,
            inventory = UserInventoryProfile(isConfigured = false, shieldActive = false, trophyCount = 30_000),
            filterByInventory = false,
            maxResults = 3
        )
        assertTrue(recs.isNotEmpty())
        assertTrue(recs.all { it.economyWarning?.contains("Booster Clash") == true })
    }

    @Test
    fun miniBanditAdvisorTriggersForPvpRedAlertEnergySteal() {
        val cells = List(49) { idx ->
            val color = if (idx % 2 == 0) PieceColor.BLUE else PieceColor.RED
            CellContent.ColorPiece(color)
        }
        val board = BoardState(rows = 7, cols = 7, cells = cells)
        val params = EventParameters(
            selectedOfficialModeId = "pvp_standard",
            activeModifiers = setOf(ModifierId.RED_ALERT),
            selectedPerkIds = "mini_bandit" to null,
            perk1Available = true,
            isBoosterReady = false,
            boosterChargeCurrent = 5,
            boosterChargeTarget = 7
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_STANDARD, params, strategy)
        val advice = PerkTacticalAdvisor.analyze(board, GameMode.PVP_STANDARD, params, strategy, loadout, emptyList())

        assertNotNull(advice)
        assertEquals("mini_bandit", advice!!.perkId)
        assertTrue(advice.detail.contains("merah", ignoreCase = true))
        assertTrue(advice.detail.contains("biru", ignoreCase = true))
        assertTrue(advice.useBeforePrimarySwap)
        assertTrue(advice.targetCells.isNotEmpty())
    }

    @Test
    fun sanitizeCatalogReferencesMigratesLegacyIdsSafely() {
        val dirty = CalibrationSnapshot(
            inventory = UserInventoryProfile(
                ownedBoosterIds = setOf("firecracker", "fake_booster_99"),
                ownedPerkIds = setOf("checkerboard", "hammer", "fake_perk"),
                powerUpBoosterIds = setOf("ufo_se", "firecracker") // firecracker has no Power Up version
            ),
            lastSetupSnapshot = LastSetupSnapshot(
                officialModeId = "pvp_daily",
                modifiers = setOf(ModifierId.FIVE_COLORS, ModifierId.UNKNOWN_MODIFIER),
                boosterId = "fake_booster",
                perk1Id = "checkerboard",
                perk2Id = "hammer"
            ),
            quickPresets = listOf(
                QuickPreset(id = "old1", label = "Old", officialModeId = "pvp_daily", perk1Id = "checkerboard"),
                QuickPreset(id = "old2", label = "Ghost", officialModeId = "does_not_exist", boosterId = "ghost_b")
            )
        )

        val (clean, changes) = CalibrationStore.sanitizeCatalogReferences(dirty)
        assertTrue(changes >= 7)
        assertEquals(setOf("firecracker"), clean.inventory.ownedBoosterIds)
        assertEquals(setOf("mini_bandit", "hammer"), clean.inventory.ownedPerkIds)
        assertEquals(setOf("ufo_se"), clean.inventory.powerUpBoosterIds)
        assertEquals("pvp_standard", clean.lastSetupSnapshot?.officialModeId)
        assertEquals("mini_bandit", clean.lastSetupSnapshot?.perk1Id)
        assertNull(clean.lastSetupSnapshot?.boosterId)
        assertEquals(setOf(ModifierId.FIVE_COLORS), clean.lastSetupSnapshot?.modifiers)
        assertEquals("pvp_standard", clean.quickPresets[0].officialModeId)
        assertEquals("mini_bandit", clean.quickPresets[0].perk1Id)
        assertEquals("pvp_standard", clean.quickPresets[1].officialModeId)
        assertNull(clean.quickPresets[1].boosterId)

        // Second pass is idempotent (0 changes)
        val (_, secondChanges) = CalibrationStore.sanitizeCatalogReferences(clean)
        assertEquals(0, secondChanges)
    }

    @Test
    fun minimizedCapsuleShowsActiveRecommendationRank() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sim = SimulationResult(
            finalBoard = BoardState(rows = 7, cols = 7, cells = List(49) { CellContent.Empty }),
            directPoints = 90,
            cappedCheckpointPoints = 90,
            destroyedCount = 3,
            cascadeWaves = 1,
            createdSpecials = emptyList(),
            triggeredSpecials = emptyList(),
            specialChainCount = 0,
            extraMoveCount = 0,
            chargeBlueLower = 0,
            chargeBlueUpper = 0,
            opponentRedCharge = 0,
            mushroomsTriggered = 0,
            clearedCoords = emptySet(),
            cascadeEstimated = false,
            isSpecialComboSwap = false,
            guaranteedCascadeWaves = 1
        )
        val m1 = MoveRecommendation(
            rank = 1, swap = SwapPair(CellCoord(0, 0), CellCoord(0, 1)), priorityTier = 1,
            utilityScore = 90.0, riskProfile = RiskProfile.BALANCED, badgeTag = "",
            reasons = listOf("M1"), uncertainties = emptyList(), uncertainInputCells = 0,
            netMoveCost = 1, cascadeEstimated = false, isSpecialCombo = false, clearedCoords = emptySet(),
            pointsP25 = 90.0, pointsEv = 90.0, pointsP90 = 90.0, chainDepthMean = 1.0,
            chainDepthP90 = 1.0, specialChainMean = 0.0, extraMoveChainEv = 0.0,
            deadBoardRisk = 0.0, chargeRange = 0..0, simulation = sim
        )
        val m2 = m1.copy(rank = 2, swap = SwapPair(CellCoord(1, 0), CellCoord(1, 1)), reasons = listOf("M2"))
        val eval = EvaluationResult.Recommendations(
            moves = listOf(m1, m2),
            timingAdvice = TimingAdvice("Tahan", "Test"),
            riskProfile = RiskProfile.BALANCED,
            elapsedMs = 2L
        )
        val view = OverlayControlView(
            context = context,
            onDragMoved = { _, _ -> },
            onDragFinished = {},
            onStopRequested = {},
            onPanelToggled = {}
        )
        view.render(
            LiveCaptureState(
                isServiceRunning = true,
                isBarMinimized = true,
                lastEvaluation = eval,
                recommendations = eval.moves,
                primaryRecommendation = m2,
                selectedRecommendationRank = 2
            ),
            LiveCaptureConfig(mode = GameMode.BOOSTER_CLASH)
        )
        val texts = collectTextViews(view).map { it.text?.toString().orEmpty() }
        assertTrue(texts.any { it.contains("Booster Clash #2") })
        assertFalse(texts.any { it.contains("pvp_daily") })
    }
}
