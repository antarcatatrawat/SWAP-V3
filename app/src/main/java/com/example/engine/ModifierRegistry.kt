package com.example.engine

import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.TimerPauseRule

/**
 * Data-driven registry evaluating all 31 official Candivore modifiers and
 * mode-specific rules without duplicating Daily Modes as modifiers. Unknown
 * modifiers fall back safely to generic scoring with an explicit uncertainty label.
 */
data class ModifierAdjustment(
    val utilityDelta: Double,
    val reasons: List<String>,
    val uncertainties: List<String>
)

object ModifierRegistry {

    fun evaluateAdjustments(
        mode: GameMode,
        params: EventParameters,
        sim: SimulationResult,
        strategyProfile: StrategyProfile? = null
    ): ModifierAdjustment {
        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        var delta = 0.0
        val reasons = mutableListOf<String>()
        val uncertainties = mutableListOf<String>()

        for (mod in strategy.effectiveModifiers) {
            when (mod) {
                ModifierId.GIMME_GREENS -> {
                    if (sim.clearedGreenCount > 0) {
                        delta += sim.clearedGreenCount * 0.6
                        reasons += "Fokus hijau (+${sim.clearedGreenCount})"
                    }
                }
                ModifierId.YUMMY_YELLOWS -> {
                    if (sim.clearedYellowCount > 0) {
                        delta += sim.clearedYellowCount * 0.5
                        reasons += "Fokus kuning (+${sim.clearedYellowCount})"
                    }
                }
                ModifierId.MUSHROOMS -> {
                    if (sim.mushroomsTriggered > 0) {
                        delta += sim.mushroomsTriggered * 14.0
                        reasons += "Picu ${sim.mushroomsTriggered} jamur"
                    }
                }
                ModifierId.RED_ALERT -> {
                    if (sim.opponentRedCharge > 0) {
                        // Penalty is applied once in RecommendationEngineV2.baseUtil to avoid double stacking
                        uncertainties += "Red Alert: merah isi bar lawan"
                    }
                }
                ModifierId.SHARED_ENERGY -> {
                    if (sim.chargeBlueLower > 0) reasons += "Shared Energy: merah+biru charge"
                }
                ModifierId.RAINBOW -> {
                    uncertainties += "Nilai warna Rainbow ESTIMATED"
                }
                ModifierId.BLOW_EM_UP -> {
                    if (sim.createdSpecials.isNotEmpty()) {
                        delta += sim.createdSpecials.size * 10.0
                        reasons += "Special langsung meledak"
                    }
                }
                ModifierId.LIGHTNING_STRIKE -> {
                    if (sim.createdSpecials.isNotEmpty()) {
                        delta += sim.createdSpecials.size * 8.0
                        reasons += "Semua special → Lightning"
                    }
                }
                ModifierId.SPECIAL_O_RAMA -> {
                    if (sim.createdSpecials.isNotEmpty() || sim.triggeredSpecials.isNotEmpty()) {
                        delta += sim.createdSpecials.size * 5.0 + sim.triggeredSpecials.size * 6.0
                        reasons += "Special O Rama aktif"
                    }
                }
                ModifierId.BOOSTED -> {
                    if (sim.chargeBlueLower > 0) delta += sim.chargeBlueLower * 1.5
                }
                ModifierId.LIMITED_ACTIVATIONS -> {
                    if (params.boosterActivationsThisTurn >= 2) {
                        uncertainties += "Batas 2 aktivasi booster/ronde tercapai"
                    }
                }
                ModifierId.SQUARE_MATCH -> {
                    if (com.example.model.SpecialType.CROSSHAIR in sim.createdSpecials) {
                        delta += 12.0
                        reasons += "Square Match → Crosshair"
                    }
                }
                ModifierId.ANTI_GRAVITY -> {
                    reasons += "Anti Gravity aktif"
                }
                ModifierId.ANY_MOVE -> {
                    if (sim.destroyedCount == 0 && !sim.isSpecialComboSwap) {
                        delta -= 12.0
                        reasons += "Swap bebas (Any Move)"
                    }
                }
                ModifierId.COLOR_CRYSTALS -> {
                    if (sim.specialChainCount > 0 || sim.cascadeWaves >= 2) delta += 6.0
                    reasons += "Color Crystals: ledak warna sama"
                }
                ModifierId.RAINBOW_ENERGY -> {
                    uncertainties += "Warna pengisi booster berubah dinamis"
                }
                ModifierId.UNKNOWN_MODIFIER -> {
                    uncertainties += "Modifier tak dikenal — penilaian generik"
                }
                ModifierId.FOUR_ROUNDS, ModifierId.FIVE_ROUNDS -> {
                    if (params.isFinalRound(mode) && sim.extraMoveCount > 0) {
                        delta += 10.0
                        reasons += "Ronde akhir: prioritaskan extra move"
                    }
                }
                ModifierId.FIVE_COLORS -> {
                    if (sim.cascadeWaves >= 2) delta += 3.5
                    reasons += "5 warna: peluang cascade lebih tinggi"
                }
                ModifierId.SEVEN_COLORS -> {
                    if (sim.createdSpecials.isNotEmpty()) delta += 5.0
                    uncertainties += "7 warna: match lebih sulit, jaga setup"
                }
                ModifierId.KNOCKOUT -> {
                    if (sim.directPoints >= 15) {
                        delta += 8.0
                        reasons += "Knockout: burst damage HP tinggi"
                    }
                }
                ModifierId.MONKEY_SKULLS -> {
                    if (sim.specialChainCount > 0) delta += 6.0
                    uncertainties += "Posisi Monkey Skull ESTIMATED"
                }
                ModifierId.PERK_RELOAD -> {
                    if (sim.chargeBlueLower > 0) delta += sim.chargeBlueLower * 1.2
                    reasons += "Perk Reload aktif tiap ronde"
                }
                ModifierId.RAMP_UP -> {
                    val maxCap = strategy.maxActivationsPerRound
                    val roundActivations = maxOf(params.boosterActivationsThisRound, params.boosterActivationsThisTurn)
                    val canActivateMore = maxCap == null || roundActivations < maxCap
                    if (canActivateMore && !params.isBoosterReady && sim.chargeBlueLower >= 3) {
                        delta += 6.0
                        reasons += "Ramp Up: butuh lebih banyak biru tiap aktivasi"
                    }
                }
                ModifierId.SPRINT, ModifierId.SUPER_SPRINT, ModifierId.TRIPLE_SPRINT -> {
                    if (sim.extraMoveCount > 0) {
                        delta += 12.0
                        reasons += if (mod == ModifierId.SUPER_SPRINT) {
                            "Super Sprint: extra move & booster ½ biaya"
                        } else {
                            "Mode Sprint: extra move sangat bernilai"
                        }
                    }
                }
                ModifierId.SUPER_SIZED -> {
                    if (sim.destroyedCount >= 5) delta += 4.5
                }
                ModifierId.TRICKY_TRIPLES -> {
                    if (sim.cascadeWaves >= 2 || sim.extraMoveCount > 0) delta += 7.0
                    reasons += "Tricky Triples: hindari buang langkah"
                }
                ModifierId.VINNIE_HEARTS -> {
                    if (sim.specialChainCount > 0) delta += 5.0
                    uncertainties += "Efek Vinnie Hearts ESTIMATED"
                }
                ModifierId.ZANY_ZAPPERS -> {
                    if (sim.triggeredSpecials.isNotEmpty()) delta += 5.5
                    reasons += "Turunkan counter Zapper"
                }
            }
        }

        // Mode-specific strategic rules driven cleanly from StrategyProfile
        if (strategy.arcadeLineBlast && sim.destroyedCount >= 6) {
            delta += 8.0
            reasons += "Arcade Man: sapuan baris/kolom penuh"
        }
        if (strategy.drillDownBlast && sim.destroyedCount >= 5) {
            delta += 6.0
            reasons += "Drillin' Down: sapu ke bawah kolom"
        }
        if (strategy.laserMatchBlast && sim.destroyedCount >= 5) {
            delta += 6.0
            reasons += "Laser Matches: tembus keping sewarna"
        }
        if (strategy.merge2Enabled && sim.extraMoveCount > 0) {
            delta += 14.0
            reasons += "Merge 2: extra move 2 keping"
        }
        if (strategy.effectiveModeId == "extra_moves" && sim.extraMoveCount > 0) {
            reasons += "Extra Moves (ambang ${strategy.extraMoveMinMatch})"
            uncertainties += "Ambang X=${strategy.extraMoveMinMatch} BELUM TERVERIFIKASI"
        }
        if (strategy.floorIsLavaEnabled) {
            if (sim.lavaTriggeredCols.isNotEmpty()) {
                delta += sim.lavaTriggeredCols.size * 16.0
                reasons += "Floor Is Lava: ledak kolom ke-2×"
            } else if (params.floorIsLavaHits.isEmpty() && params.activeTargetColumn == null) {
                reasons += "Floor Is Lava: siapkan hit pertama kolom"
            }
        }
        if (strategy.colorCrushNonEnergy && sim.destroyedCount >= 5) {
            delta += 7.0
            reasons += "Color Crush: hapus warna non-energi"
        }
        if (strategy.verticalRushEnabled) {
            if (sim.touchedVerticalOnly) {
                delta += 18.0
                reasons += "Vertical Rush: naikkan pengali"
            } else if (sim.touchedHorizontalOnly) {
                delta -= 16.0
                uncertainties += "Vertical Rush: match horizontal me-reset pengali!"
            }
        }
        if (strategy.multiplierMadnessPurple && sim.clearedPurpleCount > 0) {
            delta += sim.clearedPurpleCount * 3.5
            reasons += "Multiplier Madness: +${sim.clearedPurpleCount} ungu"
        }
        if (strategy.matchAndHatchEnabled && sim.extraMoveCount > 0) {
            delta += 18.0
            reasons += "Match & Hatch: extra move → spawn special acak"
            uncertainties += "Jenis special Match & Hatch acak (ESTIMATED)"
        }
        if (strategy.lightsUpEnabled) {
            if (sim.lightsUpHit) {
                delta += 12.0
                reasons += "Lights Up: sentuh kolom khusus"
            } else if (params.activeTargetColumn == null) {
                uncertainties += "Kolom khusus Lights Up belum dipilih"
            }
        }
        if (strategy.vegasViewsEnabled) {
            if (params.highlightedSpots.any { it in sim.clearedCoords }) {
                delta += 14.0
                reasons += "Vegas Views: kena spot 3×"
            } else if (params.highlightedSpots.isEmpty()) {
                uncertainties += "Spot 3× Vegas Views belum ditandai"
            }
        }
        if (strategy.blunderOrChestChargeValue != null && sim.chestChargeBonus > 0) {
            delta += sim.chestChargeBonus * 6.0
            reasons += "Plunder Pirates: +${sim.chestChargeBonus} charge peti"
        }
        if (strategy.jungleJamLeafValue != null && sim.clearedLeafCount > 0) {
            delta += sim.clearedLeafCount * strategy.jungleJamLeafValue.toDouble()
            reasons += "Jungle Jam: +${sim.clearedLeafCount * strategy.jungleJamLeafValue} poin leaf"
        }
        if (strategy.frozenFeudEnabled && sim.thawedFrozenCount > 0) {
            delta += sim.thawedFrozenCount * 10.0
            reasons += "Frozen Feud: cairkan ${sim.thawedFrozenCount} keping es"
        }
        if (strategy.candyWorldDualEnergy) {
            reasons += "Candy World: jelly bean merah+biru"
            uncertainties += "Charge internal jelly bean BELUM TERVERIFIKASI"
        }
        if (strategy.effectiveModeId == "hot_color") {
            params.hotColor?.let { reasons += "Hot Color: ${it.displayName} (${it.symbol})" }
            uncertainties += "Nilai Hot Color & rotasi BELUM TERVERIFIKASI"
        }
        if (strategy.effectiveModeId == "energized") {
            if (params.energizedColors.isNotEmpty()) {
                reasons += "Energized: ${params.energizedColors.joinToString("/") { it.symbol }}"
            } else {
                uncertainties += "2 warna Energized belum dipilih"
            }
            uncertainties += "Warna pengisi booster berubah dinamis"
        }
        if (strategy.effectiveModeId == "crazy_columns" || strategy.effectiveModeId == "column_mania") {
            if (params.columnMultipliers.isNotEmpty()) {
                reasons += "Bonus multiplier kolom aktif"
            } else {
                uncertainties += "Multiplier kolom belum diisi"
            }
        }
        if (strategy.colorClimbEnabled) {
            if (sim.cascadeWaves >= 2) delta += 4.5
            uncertainties += "2 warna pengali Color Climb BELUM TERVERIFIKASI"
        }
        if (strategy.scoreMarketEnabled) {
            if (sim.directPoints >= 10) delta += 3.5
            uncertainties += "Harga warna Score Market BELUM TERVERIFIKASI"
        }
        if (strategy.bombsAwayEnabled && sim.specialChainCount > 0) {
            delta += 8.0
        }
        if (strategy.funkyTilesEnabled) {
            if (sim.destroyedCount >= 4) delta += 3.0
            uncertainties += "Radius Funky Tiles ESTIMATED"
        }
        if (strategy.dustvilleDuelEnabled) {
            if (sim.specialChainCount > 0) delta += 5.0
            uncertainties += "Pola bandit Dustville Duel BELUM TERVERIFIKASI"
        }
        if (strategy.effectiveModeId == "booster_clash") {
            if (sim.opponentRedCharge >= 3 && sim.directPoints < 12) {
                delta -= 4.0
            }
            reasons += "Booster Clash: risiko booster setier sama"
        }
        if (strategy.lateMultiplierBonus) {
            val isLate = params.isFinalRound(mode) || (params.movesRemaining ?: 99) <= 2
            if (!isLate && sim.createdSpecials.isNotEmpty()) {
                delta += sim.createdSpecials.size * 5.0
                reasons += "Bangun special untuk pengali akhir"
            } else if (isLate && sim.directPoints >= 12) {
                delta += sim.directPoints * 0.25
                reasons += "Panen pengali tinggi di akhir!"
            }
        }
        if (strategy.winByRounds && (params.isFinalRound(mode) || (params.movesRemaining ?: 99) <= 2)) {
            if (sim.extraMoveCount > 0) delta += 8.0
            reasons += "Win by Rounds: amankan ronde ini"
        }
        if (strategy.isIndependentBoard) {
            reasons += "Showdown: papan independen"
        }

        if (ModifierId.ZANY_ZAPPERS in strategy.effectiveModifiers) {
            val zapTriggered = sim.triggeredSpecials.count {
                it == com.example.model.SpecialType.ZAPPER || it == com.example.model.SpecialType.CROSSHAIR
            }
            if (zapTriggered > 0) delta += zapTriggered * 4.5
        }
        if (com.example.model.PermanentMutation.BOMBS_ON_REFILL in params.activeMutations) {
            val bombEv = sim.bombsOnRefillSpawned * 10.0 + if (sim.bombsOnRefillSpawned == 0 && sim.destroyedCount >= 5) 4.0 else 0.0
            delta += bombEv
            reasons += "Mutasi Bombs on Refill (peluang bomb)"
        }
        if (com.example.model.PermanentMutation.COLOR_SPAWN_SPECIAL in params.activeMutations) {
            if (sim.colorSpawnSpecialsCreated > 0) {
                delta += sim.colorSpawnSpecialsCreated * 9.0
                reasons += "Mutasi Warna→Special (+${sim.colorSpawnSpecialsCreated} arrow)"
            }
        }
        if (strategy.fireworksFestivalEnabled && sim.createdSpecials.isNotEmpty()) {
            delta += sim.createdSpecials.size * 3.5
            reasons += "Fireworks Festival: nilai special naik"
        }
        if (strategy.gemGrabEnabled && sim.cascadeWaves >= 2) {
            delta += 4.5
            reasons += "Gem Grab: cascade isi peti permata"
        }
        if (strategy.bullseyeBashEnabled && (sim.createdSpecials.isNotEmpty() || sim.directPoints >= 12)) {
            delta += 3.0
        }

        // Timer-vs-animation penalty strictly differentiates Standard PvP vs Party/Rumble/Showdown vs Cosmic
        val timeLeft = if (strategy.effectiveModeId == "cosmic_rush") params.oxygenSeconds else params.turnSecondsRemaining
        if (strategy.timerRule == TimerPauseRule.RUNS_DURING_ANIMATION && timeLeft != null && timeLeft <= 12) {
            val animPenalty = sim.cascadeWaves * 6.5 + sim.specialChainCount * 4.0
            delta -= animPenalty
            if (sim.cascadeWaves >= 2) uncertainties += "Waktu menipis — cascade panjang berisiko"
        }

        // Tap or Swap / recent unverified modes honesty note
        if (strategy.effectiveModeId == "tap_or_swap") {
            uncertainties += "Mode Tap or Swap: ESTIMATED konservatif"
        }

        // Score Rally overshoot honesty note
        if (strategy.capsScoreAtCheckpoint && sim.directPoints > sim.cappedCheckpointPoints) {
            val wasted = sim.directPoints - sim.cappedCheckpointPoints
            uncertainties += "Kelebihan $wasted poin di atas checkpoint mubazir"
        }

        // Uncertainty on cascade booster charge
        if (sim.chargeBlueUpper > sim.chargeBlueLower) {
            uncertainties += "Charge cascade ${sim.chargeBlueLower}–${sim.chargeBlueUpper} (ESTIMATED)"
        }

        return ModifierAdjustment(delta, reasons.distinct(), uncertainties.distinct())
    }
}
