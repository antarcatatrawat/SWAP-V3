package com.example

import com.example.engine.PairRecommender
import com.example.model.BoosterCatalog
import com.example.model.BoosterTier
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.PerkCatalog
import com.example.model.UserInventoryProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogAndPairRecommenderTest {

    @Test
    fun boosterCatalogHasExactly40BoostersWithValidTierCounts() {
        val all = BoosterCatalog.allBoosters
        assertEquals(40, all.size)
        assertEquals(40, all.map { it.id }.toSet().size)
        assertEquals(3, all.count { it.tier == BoosterTier.BRONZE })
        assertEquals(3, all.count { it.tier == BoosterTier.SILVER })
        assertEquals(6, all.count { it.tier == BoosterTier.GOLD })
        assertEquals(4, all.count { it.tier == BoosterTier.DIAMOND_T1 })
        assertEquals(5, all.count { it.tier == BoosterTier.DIAMOND_T2 })
        assertEquals(5, all.count { it.tier == BoosterTier.DIAMOND_T3 })
        assertEquals(6, all.count { it.tier == BoosterTier.LEGENDARY })
        assertEquals(8, all.count { it.tier == BoosterTier.SE })
        assertTrue(all.all { it.chargeCostBlue == 6 || it.chargeCostBlue == 7 })
    }

    @Test
    fun perkCatalogHas14UniquePerksIncludingMiniBandit() {
        val all = PerkCatalog.allPerks
        assertEquals(14, all.size)
        assertEquals(14, all.map { it.id }.toSet().size)
        assertNotNull(all.firstOrNull { it.id == "mini_bandit" })
        assertFalse(all.any { it.id == "checkerboard" })
    }

    @Test
    fun pairRecommenderTop3EnforcesDistinctBoosters() {
        val results = PairRecommender.recommend(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(),
            inventory = UserInventoryProfile(isConfigured = false, trophyCount = 30_000),
            filterByInventory = false,
            maxResults = 3
        )
        assertEquals(3, results.size)
        assertEquals(3, results.map { it.booster.id }.toSet().size)
    }

    @Test
    fun economyWarningAppearsWithoutShieldOnHighStakes() {
        val results = PairRecommender.recommend(
            mode = GameMode.GOLD_RUSH,
            params = EventParameters(stakesMultiplier = 4, shieldActive = false),
            inventory = UserInventoryProfile(
                isConfigured = false,
                trophyCount = 30_000,
                shieldActive = false,
                stakesMultiplier = 4
            ),
            filterByInventory = false,
            maxResults = 3
        )
        val hasPremium = results.any { it.booster.tier.isPremiumLegends }
        if (hasPremium) {
            assertTrue(results.first { it.booster.tier.isPremiumLegends }.economyWarning != null)
        }
    }

    @Test
    fun trophyGatingRestrictsPerksWhenFilteredByInventory() {
        val inv = UserInventoryProfile(
            isConfigured = true,
            trophyCount = 500,
            ownedBoosterIds = BoosterCatalog.allBoosters.filter { it.tier == BoosterTier.BRONZE }.map { it.id }.toSet()
        )
        val results = PairRecommender.recommend(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "energized"),
            inventory = inv,
            filterByInventory = true,
            maxResults = 3
        )
        assertTrue(results.isNotEmpty())
        val unlocked = PerkCatalog.unlockedAt(500)
        assertTrue(results.all { it.perk1.id in unlocked && it.perk2.id in unlocked })
    }
}
