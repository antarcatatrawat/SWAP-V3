package com.example.engine

import com.example.model.BoosterCatalog
import com.example.model.BoosterEffectPrimitive
import com.example.model.BoosterEntry
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.PerkCatalog
import com.example.model.PerkEntry

/**
 * Resolves active Booster + 2 Perks + detected charge state into concrete
 * engine scoring biases and tactical flags.
 */
data class LoadoutStrategyContext(
    val booster: BoosterEntry?,
    val effectiveChargeTarget: Int,
    val chargeCurrent: Int?,
    val remainingChargeNeeded: Int,
    val perk1: PerkEntry?,
    val perk2: PerkEntry?,
    val availablePerkIds: Set<String>,
    val isRecolorOrTransformBooster: Boolean,
    val snowballSelfCharge: Boolean,
    val boosterFillerBias: Double,
    val conflictWithColorCrush: Boolean,
    val isChargeEstimated: Boolean = false
) {
    val hasEnergyBoost: Boolean get() = "energy_boost" in availablePerkIds
    val hasDetonator: Boolean get() = "detonator" in availablePerkIds

    fun summaryTag(strategy: StrategyProfile): String = buildString {
        append(booster?.shortName ?: paramsTierFallback())
        if (perk1 != null || perk2 != null) {
            append(" + ")
            append(listOfNotNull(perk1?.shortName, perk2?.shortName).joinToString("/"))
        }
        if (snowballSelfCharge) append(" • Snowball")
        if (hasEnergyBoost) append(" • EnBoost")
        if (hasDetonator && !strategy.autoExplodeSpecials) append(" • Deton")
    }

    private fun paramsTierFallback(): String = "Booster"

    companion object {
        fun from(
            mode: GameMode,
            params: EventParameters,
            strategy: StrategyProfile
        ): LoadoutStrategyContext {
            val knownBooster = BoosterCatalog.findById(params.activeBoosterId)
            val booster = knownBooster ?: params.activeBoosterId?.let { BoosterCatalog.genericFallback(it) }
            val catalogCost = BoosterCatalog.effectiveChargeCost(booster, params)
            val detectedTarget = params.boosterChargeTarget?.takeIf { it in 2..14 }
            val targetCost = if (knownBooster != null) {
                catalogCost
            } else {
                detectedTarget ?: catalogCost
            }
            val current = when {
                params.isBoosterReady -> targetCost
                else -> params.boosterChargeCurrent?.coerceIn(0, (targetCost - 1).coerceAtLeast(0))
            }
            val remaining = if (params.isBoosterReady) {
                0
            } else {
                (targetCost - (current ?: 0)).coerceAtLeast(1)
            }

            val p1 = params.selectedPerkIds?.first?.let { PerkCatalog.findById(it) }
            val p2 = params.selectedPerkIds?.second?.let { PerkCatalog.findById(it) }
            val avail = buildSet {
                if (p1 != null && params.perk1Available) add(p1.id)
                if (p2 != null && params.perk2Available) add(p2.id)
            }

            val prim = booster?.effectPrimitive
            val isTransform = prim == BoosterEffectPrimitive.RECOLOR ||
                prim == BoosterEffectPrimitive.BOARD_TRANSFORM ||
                prim == BoosterEffectPrimitive.CONVERGE_TO_EDGE ||
                prim == BoosterEffectPrimitive.SPAWN_ZONE

            return LoadoutStrategyContext(
                booster = booster,
                effectiveChargeTarget = targetCost,
                chargeCurrent = current,
                remainingChargeNeeded = remaining,
                perk1 = p1,
                perk2 = p2,
                availablePerkIds = avail,
                isRecolorOrTransformBooster = isTransform,
                snowballSelfCharge = booster?.snowballSelfCharge == true,
                boosterFillerBias = booster?.chargingFillerBias ?: 1.0,
                conflictWithColorCrush = booster?.conflictWithColorCrush == true && strategy.colorCrushNonEnergy,
                isChargeEstimated = params.isBoosterChargeEstimated && !params.isBoosterReady
            )
        }
    }
}
