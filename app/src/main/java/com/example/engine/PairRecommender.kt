package com.example.engine

import com.example.model.BoosterCatalog
import com.example.model.BoosterEffectPrimitive
import com.example.model.BoosterEntry
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.OfficialModeEntry
import com.example.model.PerkCatalog
import com.example.model.PerkEntry
import com.example.model.TimerPauseRule
import com.example.model.UserInventoryProfile
import com.example.model.VerificationStatus

/**
 * Pre-match PairRecommender scoring all 40 × C(14, 2) = 3.640 combinations
 * using catalog primitives, StrategyProfile mode/modifier rules, perk synergies,
 * inventory/trophy filtering, economic stakes/shield warnings, and a Top-3 diversity
 * constraint (distinct boosters unless user locks one booster).
 */
data class PairRecommendation(
    val rank: Int,
    val booster: BoosterEntry,
    val perk1: PerkEntry,
    val perk2: PerkEntry,
    val score: Double,
    val reason: String,
    val confidenceLabel: String,
    val targetHint: String?,
    val isIdealUnowned: Boolean,
    val economyWarning: String? = null
)

object PairRecommender {

    fun recommend(
        mode: GameMode,
        params: EventParameters,
        inventory: UserInventoryProfile,
        filterByInventory: Boolean = inventory.isConfigured,
        lockedBoosterId: String? = null,
        maxResults: Int = 3,
        officialMode: OfficialModeEntry? = null,
        strategyProfile: StrategyProfile? = null,
        personalOutcomeStats: Map<String, Pair<Int, Double>> = emptyMap()
    ): List<PairRecommendation> {
        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params, officialMode)
        val unlockedPerks = PerkCatalog.unlockedAt(inventory.trophyCount)
        val boosterPool = if (lockedBoosterId != null) {
            listOfNotNull(BoosterCatalog.findById(lockedBoosterId))
        } else {
            BoosterCatalog.allBoosters
        }
        val perkList = PerkCatalog.allPerks

        val candidates = mutableListOf<PairRecommendation>()
        val blueBlockedForCharge = ModifierId.RAINBOW_ENERGY in strategy.effectiveModifiers ||
            strategy.effectiveModeId == "energized"

        for (booster in boosterPool) {
            val hasExplicitOwnedBoosters = inventory.ownedBoosterIds.isNotEmpty()
            val isBoosterOwnedInInv = if (hasExplicitOwnedBoosters) {
                booster.id in inventory.ownedBoosterIds
            } else {
                !inventory.isConfigured || booster.tier.ordinal <= 1
            }
            val boosterOwned = !filterByInventory || isBoosterOwnedInInv

            if (filterByInventory && inventory.isConfigured && !boosterOwned) {
                continue
            }

            val baseBScore = scoreBoosterForContext(booster, mode, params, inventory, strategy)
            val bayesBonus = personalOutcomeStats[booster.id]?.let { (games, meanExcess) ->
                if (games > 0 && meanExcess.isFinite()) {
                    val shrinkWeight = games.toDouble() / (games.toDouble() + 8.0)
                    (shrinkWeight * (meanExcess / 12.0)).coerceIn(-8.0, 8.0)
                } else 0.0
            } ?: 0.0
            val bScore = baseBScore + bayesBonus

            for (i in perkList.indices) {
                val p1 = perkList[i]
                val isP1OwnedInInv = p1.id in unlockedPerks &&
                    (p1.isFreeUnlimited || inventory.ownedPerkIds.isEmpty() || p1.id in inventory.ownedPerkIds)
                val p1Ok = !filterByInventory || isP1OwnedInInv
                if (!p1Ok) continue

                for (j in i + 1 until perkList.size) {
                    val p2 = perkList[j]
                    val isP2OwnedInInv = p2.id in unlockedPerks &&
                        (p2.isFreeUnlimited || inventory.ownedPerkIds.isEmpty() || p2.id in inventory.ownedPerkIds)
                    val p2Ok = !filterByInventory || isP2OwnedInInv
                    if (!p2Ok) continue

                    val pScore = scorePerkPairForContext(p1, p2, booster, mode, params, blueBlockedForCharge, strategy)
                    val total = bScore + pScore
                    val targetHint = listOfNotNull(p1.targetInstruction, p2.targetInstruction)
                        .takeIf { it.isNotEmpty() }
                        ?.joinToString(" • ")

                    val confidence = when {
                        strategy.hasSoloRebalanceNotice && booster.soloStatus == VerificationStatus.UNKNOWN ->
                            "Rendah (Solo rebalance UNKNOWN)"
                        booster.status == VerificationStatus.ESTIMATED ||
                            p1.status == VerificationStatus.ESTIMATED ||
                            p2.status == VerificationStatus.ESTIMATED -> "Sedang (ESTIMATED)"
                        else -> "Tinggi (komunitas)"
                    }

                    val economyWarning = if (
                        !inventory.shieldActive &&
                        (strategy.effectiveModeId == "booster_clash" ||
                            (booster.tier.isPremiumLegends &&
                                (strategy.effectiveModeId == "booster_run" ||
                                    strategy.effectiveModeId == "gold_rush" ||
                                    inventory.stakesMultiplier >= 3)))
                    ) {
                        if (strategy.effectiveModeId == "booster_clash") {
                            "Risiko tinggi: di Booster Clash kalah tanpa Shield kehilangan booster (${booster.tier.displayName})."
                        } else {
                            "Risiko: ${booster.tier.displayName} hangus bila kalah tanpa Shield (Stakes x${inventory.stakesMultiplier})."
                        }
                    } else null

                    val isIdealUnowned = !filterByInventory && inventory.isConfigured &&
                        (!isBoosterOwnedInInv || !isP1OwnedInInv || !isP2OwnedInInv)
                    candidates += PairRecommendation(
                        rank = 0,
                        booster = booster,
                        perk1 = p1,
                        perk2 = p2,
                        score = total,
                        reason = buildReason(booster, p1, p2, mode, params, strategy),
                        confidenceLabel = confidence,
                        targetHint = targetHint,
                        isIdealUnowned = isIdealUnowned,
                        economyWarning = economyWarning
                    )
                }
            }
        }

        // Enforce diversity constraint across Top 3: distinct boosters unless user locked one
        val sorted = candidates.sortedWith(
            compareByDescending<PairRecommendation> { it.score }
                .thenBy { it.booster.id }
                .thenBy { it.perk1.id }
        )

        val picked = mutableListOf<PairRecommendation>()
        val usedBoosters = mutableSetOf<String>()
        for (item in sorted) {
            if (lockedBoosterId == null && item.booster.id in usedBoosters) continue
            picked += item.copy(rank = picked.size + 1)
            usedBoosters += item.booster.id
            if (picked.size >= maxResults) break
        }
        return picked
    }

    private fun scoreBoosterForContext(
        b: BoosterEntry,
        mode: GameMode,
        params: EventParameters,
        inventory: UserInventoryProfile,
        strategy: StrategyProfile
    ): Double {
        var score = 10.0 + b.tier.ordinal * 1.1
        val prims = setOf(b.effectPrimitive) + b.secondaryPrimitives
        val effId = strategy.effectiveModeId

        if (b.id in inventory.powerUpBoosterIds && b.hasPowerUpVersion) score += 14.0
        if (b.chargeCostBlue == 6) score += 3.5
        if (b.snowballSelfCharge) score += 4.5

        // Super Sprint (½ charge cost) & Boosted (-1 cost) uplift heavier boosters
        if (strategy.boosterCostHalf && b.chargeCostBlue >= 7) score += 6.5
        if (strategy.boosterCostDelta < 0) score += 2.0
        if (strategy.maxActivationsPerRound != null && BoosterEffectPrimitive.CLEAR_COLORS in prims) score += 6.0

        // Palette & color modifiers
        if (ModifierId.RAINBOW in strategy.effectiveModifiers || effId == "rainbow" ||
            effId == "hot_color"
        ) {
            if (BoosterEffectPrimitive.CLEAR_COLORS in prims || BoosterEffectPrimitive.RECOLOR in prims) score += 14.0
            if (b.id == "froggy_fu" && (ModifierId.RAINBOW in strategy.effectiveModifiers || effId == "rainbow")) score += 18.0
        }
        if (strategy.mushroomsEnabled) {
            if (BoosterEffectPrimitive.SPAWN_SPECIAL in prims || b.id == "cleo_cadabra" || b.id == "brocco_boogie") score += 12.0
        }
        if (strategy.multiplierMadnessPurple) {
            if (BoosterEffectPrimitive.RECOLOR in prims || BoosterEffectPrimitive.CLEAR_COLORS in prims) score += 12.0
            if (b.id == "vinnie_valentine" || b.id == "doctor_color") score += 7.0
        }
        if (strategy.matchAndHatchEnabled || strategy.merge2Enabled) {
            if (BoosterEffectPrimitive.SPAWN_SPECIAL in prims || b.snowballSelfCharge) score += 10.0
        }
        if (strategy.floorIsLavaEnabled || strategy.lightsUpEnabled || strategy.vegasViewsEnabled ||
            strategy.blunderOrChestChargeValue != null || strategy.frozenFeudEnabled
        ) {
            if (BoosterEffectPrimitive.PLAYER_TARGET_AREA in prims || BoosterEffectPrimitive.LINE_SWEEP in prims) score += 11.0
        }

        // Continuous timer modes strictly penalize long animations
        if (strategy.timerRule == TimerPauseRule.RUNS_DURING_ANIMATION || strategy.timerRule == TimerPauseRule.OXYGEN_BOOSTER_PAUSE_ONLY) {
            if (b.animationLengthSeconds <= 2.3f) score += 10.0
            if (b.animationLengthSeconds >= 2.8f) score -= 7.0
            if (b.snowballSelfCharge) score += 9.0
        }

        when (effId) {
            "cosmic_rush", "speed_solo" -> {
                if (b.snowballSelfCharge || b.id == "ufo_se" || b.id == "ufo") score += 15.0
            }
            "score_rally" -> {
                if (BoosterEffectPrimitive.RECOLOR in prims || b.id == "vinnie_valentine" || b.id == "doctor_color") score += 11.0
            }
            "best_turn_wins" -> {
                if (b.id == "billie_boom" || b.id == "all_aboard_se" || b.id == "all_aboard") score += 16.0
                if (BoosterEffectPrimitive.CLEAR_COLORS in prims) score += 8.0
            }
            "perfect_heist", "solo_quest" -> {
                if (BoosterEffectPrimitive.PLAYER_TARGET_AREA in prims || BoosterEffectPrimitive.LINE_SWEEP in prims) score += 10.0
                if (b.chargeCostBlue == 6) score += 4.0
            }
            "mutation_lab_solo", "mutation_lab_daily" -> {
                if (BoosterEffectPrimitive.SPAWN_SPECIAL in prims || b.snowballSelfCharge) score += 11.0
            }
            "knockout" -> {
                if (BoosterEffectPrimitive.CLEAR_COLORS in prims || BoosterEffectPrimitive.LINE_SWEEP in prims) score += 10.0
            }
            "win_by_rounds" -> {
                if (b.chargeCostBlue == 6 || b.animationLengthSeconds <= 2.2f) score += 8.0
                if (BoosterEffectPrimitive.SPAWN_SPECIAL in prims) score += 6.0
            }
            "vertical_rush", "arcade_man", "drillin_down", "laser_matches" -> {
                if (BoosterEffectPrimitive.LINE_SWEEP in prims || BoosterEffectPrimitive.SPAWN_SPECIAL in prims) score += 9.0
            }
            "jungle_jam", "gimme_greens" -> {
                if (BoosterEffectPrimitive.CLEAR_COLORS in prims || BoosterEffectPrimitive.PLAYER_TARGET_AREA in prims) score += 9.0
            }
        }
        if (strategy.bombsAwayEnabled || strategy.funkyTilesEnabled || strategy.dustvilleDuelEnabled) {
            if (BoosterEffectPrimitive.LINE_SWEEP in prims || BoosterEffectPrimitive.PLAYER_TARGET_AREA in prims) score += 10.0
        }

        // Conflicts
        if (b.conflictWithColorCrush && strategy.colorCrushNonEnergy) score -= 20.0

        // Economy protection for high-stakes / Booster Run / Gold Rush without Shield
        if (!inventory.shieldActive && (effId == "booster_run" || effId == "gold_rush")) {
            if (b.tier.isPremiumLegends) score -= 7.0
        }

        // Remember last used booster for this mode as slight tie-break boost
        if (inventory.lastUsedByMode[mode]?.first == b.id) score += 2.5

        return score
    }

    private fun scorePerkPairForContext(
        p1: PerkEntry,
        p2: PerkEntry,
        booster: BoosterEntry,
        mode: GameMode,
        params: EventParameters,
        blueBlocked: Boolean,
        strategy: StrategyProfile
    ): Double {
        val ids = setOf(p1.id, p2.id)
        val prims = setOf(booster.effectPrimitive) + booster.secondaryPrimitives
        val effId = strategy.effectiveModeId
        var score = 0.0

        // Documented high-synergy pairs
        if ("star_maker" in ids && "mini_cleo" in ids && !blueBlocked) score += 24.0
        if ("create_lightning" in ids && "detonator" in ids && !strategy.autoExplodeSpecials) score += 22.0
        if ("energy_boost" in ids && "star_maker" in ids && !blueBlocked) score += 14.0
        if ("energy_boost" in ids && "mini_cleo" in ids) score += 13.0
        if ("teleport" in ids && "create_lightning" in ids) score += 14.0
        if ("teleport" in ids && "detonator" in ids) score += 12.0
        if ("mini_cobra" in ids && "mini_cleo" in ids) score += 15.0
        if ("remove_cross" in ids && "hammer" in ids && (effId == "perfect_heist" || effId == "solo_quest" || effId == "plunder_pirates")) score += 14.0
        if ("mini_wand" in ids && "energy_boost" in ids) score += 12.0
        if ("mini_mastermind" in ids && "shuffle" in ids) score += 6.0

        // Individual perk utility in context
        if ("energy_boost" in ids && (BoosterEffectPrimitive.CLEAR_COLORS in prims || BoosterEffectPrimitive.LINE_SWEEP in prims)) score += 10.0
        if ("star_maker" in ids && !blueBlocked) score += 5.0
        if ("mini_cleo" in ids && (strategy.mushroomsEnabled || strategy.matchAndHatchEnabled)) score += 11.0
        if ("mini_cobra" in ids && (ModifierId.RAINBOW in strategy.effectiveModifiers || effId == "rainbow" || effId == "hot_color" || strategy.multiplierMadnessPurple)) score += 9.0
        if ("teleport" in ids && (strategy.isBestTurnWins || strategy.matchAndHatchEnabled || strategy.merge2Enabled)) score += 9.0
        if ("create_lightning" in ids && (strategy.isHpMode || strategy.matchAndHatchEnabled)) score += 8.0
        if ("hammer" in ids && (effId == "perfect_heist" || effId == "solo_quest" || strategy.floorIsLavaEnabled || strategy.lightsUpEnabled || strategy.vegasViewsEnabled || strategy.blunderOrChestChargeValue != null)) score += 8.0
        if (effId == "cosmic_rush" && "star_maker" in ids && !blueBlocked) score += 8.0
        if (strategy.isTimerContinuous && ("mini_wand" in ids || "detonator" in ids || "energy_boost" in ids)) score += 6.0
        if (ModifierId.PERK_RELOAD in strategy.effectiveModifiers && ("create_lightning" in ids || "detonator" in ids || "teleport" in ids)) score += 6.0
        if ((strategy.bombsAwayEnabled || strategy.dustvilleDuelEnabled) && ("hammer" in ids || "remove_cross" in ids)) score += 10.0

        // Modifier conflicts
        if (blueBlocked && "star_maker" in ids) score -= 16.0
        if (strategy.autoExplodeSpecials && "detonator" in ids) score -= 15.0

        return score
    }

    private fun buildReason(
        b: BoosterEntry,
        p1: PerkEntry,
        p2: PerkEntry,
        mode: GameMode,
        params: EventParameters,
        strategy: StrategyProfile
    ): String {
        val ids = setOf(p1.id, p2.id)
        val effId = strategy.effectiveModeId
        val blueBlocked = ModifierId.RAINBOW_ENERGY in strategy.effectiveModifiers ||
            effId == "energized"
        val synergy = when {
            strategy.boosterCostHalf && b.chargeCostBlue >= 7 -> "Super Sprint (½ biaya) membuat ${b.shortName} sangat cepat aktif"
            "star_maker" in ids && "mini_cleo" in ids && !blueBlocked ->
                "Charge tercepat untuk ${strategy.officialMode.displayName} (Star Maker + Mini Cleo)"
            "create_lightning" in ids && "detonator" in ids && !strategy.autoExplodeSpecials ->
                "Rantai special terjamin (2 Lightning + Detonator)"
            "teleport" in ids && "create_lightning" in ids ->
                "Dekatkan Lightning untuk kombo papan penuh"
            "mini_cobra" in ids && "mini_cleo" in ids ->
                "Duplikasi warna/special bernilai tinggi"
            (ModifierId.RAINBOW in strategy.effectiveModifiers || effId == "rainbow") && b.id == "froggy_fu" ->
                "Lotus Froggy Fu mengganda di Rainbow"
            effId == "cosmic_rush" && b.snowballSelfCharge ->
                "Siklus cepat menjaga oksigen Cosmic Rush"
            effId == "score_rally" ->
                "Kontrol warna & poin terukur ke checkpoint Score Rally"
            strategy.isHpMode ->
                "Burst damage tinggi untuk menguras HP di ${strategy.officialMode.displayName}"
            strategy.frozenFeudEnabled ->
                "Area ledakan membantu mencairkan es Frozen Feud"
            strategy.redAlertActive ->
                "Hindari memberi merah ke lawan pada mode Red Alert"
            strategy.isBestTurnWins ->
                "Burst 1 giliran maksimal (${b.effectPrimitive.label})"
            strategy.isIndependentBoard ->
                "Animasi cepat ${b.animationLengthSeconds}d cocok untuk Showdown independen"
            strategy.hardZeroSecondLockout ->
                "Animasi pendek (${b.animationLengthSeconds}d) aman dari batas 0d ${strategy.officialMode.displayName}"
            effId == "perfect_heist" || effId == "plunder_pirates" ->
                "Kontrol kolom & target presisi untuk ${strategy.officialMode.displayName}"
            strategy.verticalRushEnabled ->
                "Dukung pengali vertikal & ledakan garis"
            else -> "${b.effectPrimitive.label} cocok untuk ${strategy.officialMode.displayName}"
        }
        return "$synergy."
    }
}
