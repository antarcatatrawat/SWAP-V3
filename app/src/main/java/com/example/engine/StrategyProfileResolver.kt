package com.example.engine

import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.MutationLabVariant
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModeEntry
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.RiskProfile
import com.example.model.TimerPauseRule

/**
 * Single centralized strategy resolver translating (OfficialModeEntry, EventParameters,
 * Modifier[], Booster, 2 Perks) into unified physics, scoring weights, opponent/timer
 * rules, booster charge costs, and honesty badges across MatchDetector, CascadeSimulator,
 * MonteCarloRefill, RecommendationEngineV2, TimingAdvisor, PairRecommender, and Live Overlay.
 */
data class StrategyProfile(
    val officialMode: OfficialModeEntry,
    val effectiveModeId: String,
    val baseEngineMode: GameMode,
    val effectiveModifiers: Set<ModifierId>,
    val paletteSize: Int,
    val antiGravity: Boolean,
    val anyMove: Boolean,
    val squareMatchEnabled: Boolean,
    val merge2Enabled: Boolean,
    val extraMoveMinMatch: Int,
    val autoExplodeSpecials: Boolean,
    val lightningStrike: Boolean,
    val arcadeLineBlast: Boolean,
    val drillDownBlast: Boolean,
    val laserMatchBlast: Boolean,
    val floorIsLavaEnabled: Boolean,
    val colorCrushNonEnergy: Boolean,
    val specialORama: Boolean,
    val verticalRushEnabled: Boolean,
    val matchAndHatchEnabled: Boolean,
    val multiplierMadnessPurple: Boolean,
    val candyWorldDualEnergy: Boolean,
    val frozenFeudEnabled: Boolean,
    val fireworksFestivalEnabled: Boolean,
    val funkyTilesEnabled: Boolean,
    val lightsUpEnabled: Boolean,
    val vegasViewsEnabled: Boolean,
    val colorClimbEnabled: Boolean,
    val scoreMarketEnabled: Boolean,
    val bullseyeBashEnabled: Boolean,
    val gemGrabEnabled: Boolean,
    val bombsAwayEnabled: Boolean,
    val dustvilleDuelEnabled: Boolean,
    val tapOrSwapEnabled: Boolean,
    val jungleJamLeafValue: Int?,
    val blunderOrChestChargeValue: Int?,
    val mushroomsEnabled: Boolean,
    val mightyMushroomsColorVariance: Boolean,
    val effectiveFillerColors: Set<PieceColor>,
    val sharedEnergyRed: Boolean,
    val redAlertActive: Boolean,
    val isIndependentBoard: Boolean,
    val useOpponentExpectimax: Boolean,
    val hasMoveLimit: Boolean,
    val movesPerTurn: Int = 2,
    val isRoundBased: Boolean,
    val isHpMode: Boolean,
    val timerRule: TimerPauseRule,
    val hardZeroSecondLockout: Boolean,
    val capsScoreAtCheckpoint: Boolean,
    val isBestTurnWins: Boolean,
    val lateMultiplierBonus: Boolean,
    val winByRounds: Boolean,
    val hasSoloRebalanceNotice: Boolean,
    val maxActivationsPerRound: Int?,
    val boosterCostDelta: Int,
    val boosterCostHalf: Boolean,
    val defaultRiskProfile: RiskProfile,
    val strategySummaryTag: String,
    val honestyBadges: List<String>
) {
    val isPvpOpponentActive: Boolean
        get() = officialMode.isPvP && !isIndependentBoard

    val isTimerContinuous: Boolean
        get() = timerRule == TimerPauseRule.RUNS_DURING_ANIMATION
}

object StrategyProfileResolver {

    fun resolve(
        mode: GameMode,
        params: EventParameters,
        officialModeOverride: OfficialModeEntry? = null
    ): StrategyProfile {
        val baseEntry = officialModeOverride
            ?: OfficialModeCatalog.findById(params.selectedOfficialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(mode)

        // Resolve Solo Quest active sub-mode or Mutation Lab 4-variant behavior
        val effectiveEntry = resolveEffectiveEntry(baseEntry, params)
        val effId = effectiveEntry.id

        val effectiveMods = buildSet {
            addAll(params.activeModifiers)
            effectiveEntry.overlappingModifierId?.let { add(it) }
            if (mode == GameMode.KNOCKOUT && effId == "knockout") add(ModifierId.KNOCKOUT)
        }

        val paletteSize = when {
            ModifierId.SEVEN_COLORS in effectiveMods -> 7
            ModifierId.FIVE_COLORS in effectiveMods -> 5
            else -> 6
        }

        val isIndependentBoard = effectiveEntry.isIndependentBoard || mode == GameMode.SHOWDOWN
        val mutationVariantHasMoveLimit = when {
            baseEntry.id == "mutation_lab_solo" || baseEntry.id == "mutation_lab_daily" ->
                params.mutationLabVariant == MutationLabVariant.SOLO
            else -> effectiveEntry.hasMoveLimit
        }
        val effectiveIsPvP = when {
            baseEntry.id == "mutation_lab_solo" || baseEntry.id == "mutation_lab_daily" ->
                params.mutationLabVariant != MutationLabVariant.SOLO
            else -> effectiveEntry.isPvP
        }
        val effectiveTimerRule = when {
            (baseEntry.id == "mutation_lab_solo" || baseEntry.id == "mutation_lab_daily") &&
                params.mutationLabVariant == MutationLabVariant.RUMBLE -> TimerPauseRule.RUNS_DURING_ANIMATION
            else -> effectiveEntry.timerRule
        }
        val effectiveHardLockout = effectiveEntry.hardZeroSecondLockout ||
            ((baseEntry.id == "mutation_lab_solo" || baseEntry.id == "mutation_lab_daily") &&
                params.mutationLabVariant == MutationLabVariant.RUMBLE)

        val isSharedEnergy = ModifierId.SHARED_ENERGY in effectiveMods
        val isRedAlert = ModifierId.RED_ALERT in effectiveMods
        val fillerColors = when {
            effId == "energized" && params.energizedColors.isNotEmpty() ->
                if (isSharedEnergy) params.energizedColors + PieceColor.RED else params.energizedColors
            isSharedEnergy -> setOf(PieceColor.BLUE, PieceColor.RED)
            else -> params.boosterFillerColors
        }

        val chestCharge = if (effId == "plunder_pirates") {
            val reducedFormat = !effectiveIsPvP ||
                isIndependentBoard ||
                baseEntry.id == "party" ||
                baseEntry.id == "showdown" ||
                baseEntry.id == "match_rumble" ||
                (baseEntry.id == "mutation_lab_daily" && params.mutationLabVariant == MutationLabVariant.RUMBLE)
            if (reducedFormat) 3 else 5
        } else null

        val extraMinMatch = if (effId == "extra_moves") params.extraMoveMinMatch.coerceIn(3, 6) else 4

        val lateMult = effId == "moves_multiplier" ||
            effId == "rounds_multiplier" ||
            effId == "bullseye_bash" ||
            effId == "score_market"

        val defaultRisk = when {
            effId == "best_turn_wins" -> RiskProfile.OPPORTUNISTIC
            effId == "booster_clash" -> RiskProfile.CONSERVATIVE
            effId == "booster_run" && params.isBoosterRunLastLife -> RiskProfile.CONSERVATIVE
            effId == "score_rally" && (params.nextCheckpointGap() ?: 999) <= 20 -> RiskProfile.CONSERVATIVE
            else -> RiskProfile.BALANCED
        }

        val badges = buildList {
            add(effectiveEntry.verificationStatus.badgeLabel)
            if (effectiveEntry.hasSoloRebalanceNotice) add("Solo rebalance (C1–C6)")
            if (effId == "booster_clash") add("Taruhan booster setier sama")
            if (isIndependentBoard) add("Papan independen (tanpa giliran lawan)")
            if (effectiveHardLockout) add("Batas keras 0 detik")
            if (effId == "extra_moves") add("Ambang X=$extraMinMatch (BELUM TERVERIFIKASI)")
            if (ModifierId.RAINBOW in effectiveMods) add("Tabel Rainbow ESTIMATED")
            if (effId == "hot_color") add("Nilai Hot Color BELUM TERVERIFIKASI")
            if (effId == "color_climb") add("2 warna pengali BELUM TERVERIFIKASI")
        }.distinct()

        return StrategyProfile(
            officialMode = effectiveEntry,
            effectiveModeId = effId,
            baseEngineMode = effectiveEntry.baseEngineMode,
            effectiveModifiers = effectiveMods,
            paletteSize = paletteSize,
            antiGravity = ModifierId.ANTI_GRAVITY in effectiveMods || effId == "anti_gravity",
            anyMove = ModifierId.ANY_MOVE in effectiveMods,
            squareMatchEnabled = ModifierId.SQUARE_MATCH in effectiveMods || effId == "square_match",
            merge2Enabled = effId == "merge_2",
            extraMoveMinMatch = extraMinMatch,
            autoExplodeSpecials = ModifierId.BLOW_EM_UP in effectiveMods ||
                effId == "blow_em_up" ||
                PermanentMutation.AUTO_EXPLODE_SPECIALS in params.activeMutations,
            lightningStrike = ModifierId.LIGHTNING_STRIKE in effectiveMods,
            arcadeLineBlast = effId == "arcade_man",
            drillDownBlast = effId == "drillin_down",
            laserMatchBlast = effId == "laser_matches",
            floorIsLavaEnabled = effId == "the_floor_is_lava",
            colorCrushNonEnergy = effId == "color_crush",
            specialORama = ModifierId.SPECIAL_O_RAMA in effectiveMods,
            verticalRushEnabled = effId == "vertical_rush",
            matchAndHatchEnabled = effId == "match_and_hatch",
            multiplierMadnessPurple = effId == "multiplier_madness",
            candyWorldDualEnergy = effId == "candy_world",
            frozenFeudEnabled = effId == "frozen_feud",
            fireworksFestivalEnabled = effId == "fireworks_festival",
            funkyTilesEnabled = effId == "funky_tiles",
            lightsUpEnabled = effId == "lights_up",
            vegasViewsEnabled = effId == "vegas_views",
            colorClimbEnabled = effId == "color_climb",
            scoreMarketEnabled = effId == "score_market",
            bullseyeBashEnabled = effId == "bullseye_bash",
            gemGrabEnabled = effId == "gem_grab",
            bombsAwayEnabled = effId == "bombs_away",
            dustvilleDuelEnabled = effId == "dustville_duel",
            tapOrSwapEnabled = effId == "tap_or_swap",
            jungleJamLeafValue = if (effId == "jungle_jam") 3 else null,
            blunderOrChestChargeValue = chestCharge,
            mushroomsEnabled = ModifierId.MUSHROOMS in effectiveMods ||
                effId == "mighty_mushrooms" ||
                effId == "multiplier_mushrooms",
            mightyMushroomsColorVariance = effId == "mighty_mushrooms",
            effectiveFillerColors = fillerColors,
            sharedEnergyRed = isSharedEnergy,
            redAlertActive = isRedAlert,
            isIndependentBoard = isIndependentBoard,
            useOpponentExpectimax = effectiveIsPvP && !isIndependentBoard,
            hasMoveLimit = mutationVariantHasMoveLimit ||
                ModifierId.SPRINT in effectiveMods ||
                ModifierId.SUPER_SPRINT in effectiveMods ||
                ModifierId.TRIPLE_SPRINT in effectiveMods ||
                ModifierId.TRICKY_TRIPLES in effectiveMods,
            movesPerTurn = if (ModifierId.TRICKY_TRIPLES in effectiveMods || ModifierId.TRIPLE_SPRINT in effectiveMods) 3 else 2,
            isRoundBased = effectiveEntry.isRoundBased ||
                ModifierId.FOUR_ROUNDS in effectiveMods ||
                ModifierId.FIVE_ROUNDS in effectiveMods ||
                ModifierId.SPRINT in effectiveMods ||
                ModifierId.SUPER_SPRINT in effectiveMods ||
                ModifierId.TRIPLE_SPRINT in effectiveMods ||
                ModifierId.TRICKY_TRIPLES in effectiveMods,
            isHpMode = effectiveEntry.isHpMode || ModifierId.KNOCKOUT in effectiveMods,
            timerRule = effectiveTimerRule,
            hardZeroSecondLockout = effectiveHardLockout,
            capsScoreAtCheckpoint = effectiveEntry.capsScoreAtCheckpoint,
            isBestTurnWins = effId == "best_turn_wins",
            lateMultiplierBonus = lateMult,
            winByRounds = effId == "win_by_rounds",
            hasSoloRebalanceNotice = effectiveEntry.hasSoloRebalanceNotice,
            maxActivationsPerRound = if (ModifierId.LIMITED_ACTIVATIONS in effectiveMods) 2 else null,
            boosterCostDelta = (if (ModifierId.BOOSTED in effectiveMods) -1 else 0) +
                (if (ModifierId.RAMP_UP in effectiveMods) {
                    val roundActs = maxOf(params.boosterActivationsThisRound, params.boosterActivationsThisTurn)
                    if (ModifierId.LIMITED_ACTIVATIONS in effectiveMods) {
                        roundActs.coerceAtMost(2)
                    } else {
                        roundActs
                    }
                } else 0),
            boosterCostHalf = ModifierId.SUPER_SPRINT in effectiveMods,
            defaultRiskProfile = defaultRisk,
            strategySummaryTag = effectiveEntry.strategyTag,
            honestyBadges = badges
        )
    }

    private fun resolveEffectiveEntry(
        baseEntry: OfficialModeEntry,
        params: EventParameters
    ): OfficialModeEntry {
        if (baseEntry.id == "solo_quest" && !params.soloQuestSubModeId.isNullOrBlank()) {
            OfficialModeCatalog.findById(params.soloQuestSubModeId)?.let { sub ->
                return sub.copy(
                    displayName = "Solo Quest → ${sub.displayName}",
                    hasSoloRebalanceNotice = true
                )
            }
        }
        return baseEntry
    }
}
