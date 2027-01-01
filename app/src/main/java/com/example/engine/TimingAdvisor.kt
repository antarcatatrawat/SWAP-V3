package com.example.engine

import com.example.model.BoosterActionKind
import com.example.model.BoosterCatalog
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.MoveZone
import com.example.model.SpecialType
import com.example.model.TimerPauseRule
import com.example.model.VerificationStatus

/**
 * Generates short, honest tactical advice chips for booster timing (Hold / Use Now /
 * Use After Move), charge progress & robustness, animation timer safety,
 * economic risk (Power Up / Shield / Stakes), and quick perk hints.
 */
data class TimingAdvice(
    val shortChip: String,
    val detail: String,
    val isFragileChargeEstimate: Boolean = false,
    val actionKind: BoosterActionKind = BoosterActionKind.HOLD_CHARGING,
    val pillLabel: String = "Tahan",
    val chargeProgressText: String? = null
)

object TimingAdvisor {

    fun advise(
        mode: GameMode,
        params: EventParameters,
        topSim: SimulationResult?,
        specialCountOnBoard: Int,
        moveZone: MoveZone,
        strategyProfile: StrategyProfile? = null,
        loadoutContext: LoadoutStrategyContext? = null,
        perkAdvice: PerkTacticalAdvice? = null,
        boosterTarget: BoosterTargetRecommendation? = null,
        topMcEv: Double? = null,
        topWinProb: Double? = null
    ): TimingAdvice {
        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        val loadout = loadoutContext ?: LoadoutStrategyContext.from(mode, params, strategy)
        val booster = loadout.booster
        val cost = loadout.effectiveChargeTarget
        val curCharge = loadout.chargeCurrent
        val estPrefix = if (loadout.isChargeEstimated) "~" else ""
        val progressLabel = when {
            params.isBoosterReady -> "Siap ($cost/$cost)"
            curCharge != null -> "$estPrefix$curCharge/$cost"
            else -> "?/$cost"
        }

        val timeLeft = if (strategy.effectiveModeId == "cosmic_rush") {
            params.oxygenSeconds
        } else {
            params.turnSecondsRemaining
        }

        // Limited Activations cap (max 2 activations per round)
        val cap = strategy.maxActivationsPerRound
        val roundActs = maxOf(params.boosterActivationsThisRound, params.boosterActivationsThisTurn)
        if (cap != null && roundActs >= cap) {
            return TimingAdvice(
                shortChip = "Booster: Batas $cap/ronde",
                detail = "Limited Activations — batas $cap aktivasi booster pada ronde ini sudah tercapai.",
                actionKind = BoosterActionKind.LOCKED_OUT,
                pillLabel = "Batas $cap/$cap",
                chargeProgressText = progressLabel
            )
        }

        // Hard 0-second lockout check (Match Rumble, Cosmic Rush, Mutation Lab Rumble)
        if (strategy.hardZeroSecondLockout && params.isBoosterReady && timeLeft != null) {
            if (timeLeft <= 0) {
                return TimingAdvice(
                    shortChip = "Booster: Terkunci (0d)",
                    detail = "Pada 0 detik di ${strategy.officialMode.displayName}, booster tidak dapat diaktifkan.",
                    actionKind = BoosterActionKind.LOCKED_OUT,
                    pillLabel = "0d Kunci",
                    chargeProgressText = progressLabel
                )
            }
            if (strategy.isTimerContinuous && timeLeft <= 3) {
                val animSec = booster?.animationLengthSeconds ?: 2.2f
                val name = booster?.shortName ?: "Booster"
                return if (timeLeft < animSec) {
                    TimingAdvice(
                        shortChip = "Tahan: Waktu tipis (0d)",
                        detail = "Animasi $name (±${animSec}s) melewati batas keras 0 detik ${strategy.officialMode.displayName}.",
                        actionKind = BoosterActionKind.HOLD_TIMER_OR_CAP,
                        pillLabel = "Tahan (0d)",
                        chargeProgressText = progressLabel
                    )
                } else {
                    TimingAdvice(
                        shortChip = "TEKAN SEKARANG! (0d)",
                        detail = "Timer ${strategy.officialMode.displayName} mengunci di 0 detik — tekan booster sebelum habis!",
                        actionKind = BoosterActionKind.ACTIVATE_NOW,
                        pillLabel = "Aktifkan!",
                        chargeProgressText = progressLabel
                    )
                }
            }
        }

        // Safety override: LAST! or oxygen critical beats snowball/economy holding
        if (moveZone == MoveZone.LAST && params.isBoosterReady) {
            val targetSuffix = boosterTarget?.shortLabel?.takeIf { boosterTarget.readinessScore > 0 }?.let { " ($it)" } ?: ""
            return TimingAdvice(
                shortChip = "TEKAN SEKARANG$targetSuffix",
                detail = "LAST! — keselamatan langkah terakhir mengalahkan pertimbangan menahan booster.",
                actionKind = BoosterActionKind.ACTIVATE_NOW,
                pillLabel = "Aktifkan!",
                chargeProgressText = progressLabel
            )
        }
        if (params.isOxygenCritical(mode) && params.isBoosterReady) {
            return TimingAdvice(
                shortChip = "TEKAN: Jeda O2",
                detail = "Oksigen kritis — tekan booster sekarang untuk menjeda konsumsi O2 sementara.",
                actionKind = BoosterActionKind.ACTIVATE_NOW,
                pillLabel = "Aktif Jeda O2",
                chargeProgressText = progressLabel
            )
        }

        // Ready booster timing (when ready, adaptively decide ACTIVATE_NOW vs HOLD_AFTER_MOVE vs HOLD_TIMER_OR_CAP)
        if (params.isBoosterReady) {
            val animSec = booster?.animationLengthSeconds ?: 2.2f
            if (strategy.timerRule == TimerPauseRule.RUNS_DURING_ANIMATION && timeLeft != null && timeLeft <= 7 && animSec >= 2.5f) {
                return TimingAdvice(
                    shortChip = "Tahan: Waktu tipis",
                    detail = "${booster?.shortName ?: "Booster"} beranimasi ±${animSec}s — timer terus berjalan di ${strategy.officialMode.displayName}.",
                    actionKind = BoosterActionKind.HOLD_TIMER_OR_CAP,
                    pillLabel = "Tahan (Waktu)",
                    chargeProgressText = progressLabel
                )
            }
            if (boosterTarget?.missingRequirementWarning != null && boosterTarget.readinessScore == 0) {
                return TimingAdvice(
                    shortChip = "Tahan: ${boosterTarget.missingRequirementWarning}",
                    detail = boosterTarget.detailReason,
                    actionKind = BoosterActionKind.HOLD_CHARGING,
                    pillLabel = boosterTarget.missingRequirementWarning,
                    chargeProgressText = progressLabel
                )
            }
            val swapEv = topMcEv ?: topSim?.directPoints?.toDouble()
            val boosterSimPts = boosterTarget?.simulatedPointsEstimate?.toDouble()
            val topBlueGain = (topSim?.chargeBlueLower ?: 0) + (topSim?.chestChargeBonus ?: 0)
            val canRechargeAnother = cap == null || (roundActs + 1) < cap
            val hasExtraMove = (topSim?.extraMoveCount ?: 0) > 0
            val criticalWinUrgent = moveZone == MoveZone.CRITICAL &&
                boosterTarget?.isReadyToActivate == true &&
                boosterSimPts != null &&
                swapEv != null &&
                boosterSimPts >= swapEv + 22.0 &&
                (topWinProb == null || topWinProb < 0.48)

            // Hold when Swap #1 grants an Extra Move or safely creates a special without wiping it via booster
            val safeToKeepCreatedSpecial = !strategy.isPvpOpponentActive || hasExtraMove
            val heavySnowballOverflow = topBlueGain >= 4 && canRechargeAnother && booster?.snowballSelfCharge == true && !hasExtraMove
            if (!criticalWinUrgent && topSim != null && !heavySnowballOverflow && (hasExtraMove || (topSim.createdSpecials.isNotEmpty() && safeToKeepCreatedSpecial))) {
                val pattern = booster?.activationPatternNote?.let { " ($it)" } ?: ""
                val extraReason = when {
                    hasExtraMove && loadout.isRecolorOrTransformBooster ->
                        "Swap #1 memberi Extra Move — geser #1 dulu agar setup tidak terhapus ${booster?.shortName ?: "booster"}$pattern."
                    hasExtraMove ->
                        "Swap #1 memberi Extra Move — mainkan #1 dulu sebelum menekan ${booster?.shortName ?: "booster"}$pattern."
                    loadout.isRecolorOrTransformBooster ->
                        "Ambil Match 4+/Special #1 dulu agar tidak terhapus efek ${booster?.shortName ?: "booster"}$pattern."
                    else ->
                        "Manfaatkan setup/special #1 dulu sebelum aktifkan ${booster?.shortName ?: "booster"}$pattern."
                }
                return TimingAdvice(
                    shortChip = if (hasExtraMove) "Tahan: Extra Move #1" else "Tahan: Sesudah #1",
                    detail = extraReason,
                    actionKind = BoosterActionKind.HOLD_AFTER_MOVE,
                    pillLabel = "Sesudah #1",
                    chargeProgressText = progressLabel
                )
            }

            val preventMassiveOverflow = topBlueGain >= 4 &&
                canRechargeAnother &&
                !hasExtraMove &&
                boosterTarget != null &&
                boosterTarget.readinessScore >= (boosterTarget.readinessThreshold - 15).coerceAtLeast(35)

            val isUnmappedNoneFallback = boosterTarget != null &&
                boosterTarget.targetType == BoosterTargetType.NONE &&
                boosterTarget.isEstimated &&
                booster?.id !in setOf("mastermind", "butler_bot")

            if (boosterTarget != null && !boosterTarget.isReadyToActivate && !preventMassiveOverflow && !isUnmappedNoneFallback) {
                val missing = boosterTarget.missingRequirementWarning?.let { " • $it" } ?: ""
                return TimingAdvice(
                    shortChip = "Tahan: Setup belum siap",
                    detail = "${boosterTarget.detailReason} (Skor siap ${boosterTarget.readinessScore}/${boosterTarget.readinessThreshold})$missing",
                    actionKind = BoosterActionKind.HOLD_AFTER_MOVE,
                    pillLabel = "Sesudah #1",
                    chargeProgressText = progressLabel
                )
            }

            // In non-PvP modes, if MC EV of swap #1 cleanly beats simulated booster clear and booster isn't snowballing, take swap #1 first
            if (!criticalWinUrgent &&
                !strategy.isPvpOpponentActive &&
                moveZone != MoveZone.CRITICAL &&
                booster?.snowballSelfCharge != true &&
                !preventMassiveOverflow &&
                swapEv != null &&
                boosterSimPts != null &&
                swapEv >= boosterSimPts + 18.0
            ) {
                return TimingAdvice(
                    shortChip = "Tahan: Swap #1 lebih unggul",
                    detail = "Swap #1 (~${swapEv.toInt()} pts) melampaui simulasi booster (~${boosterSimPts.toInt()} pts) — ambil swap #1 dulu.",
                    actionKind = BoosterActionKind.HOLD_AFTER_MOVE,
                    pillLabel = "Sesudah #1",
                    chargeProgressText = progressLabel
                )
            }

            val soloNote = if (!strategy.officialMode.isPvP && booster?.soloStatus == VerificationStatus.UNKNOWN) {
                " • efek Solo belum terkonfirmasi (konservatif)"
            } else ""
            val economyNote = if (!params.shieldActive && params.stakesMultiplier >= 3 && booster?.tier?.isPremiumLegends == true) {
                " • Stakes x${params.stakesMultiplier} tanpa Shield"
            } else ""
            val antiWasteAlert = topBlueGain >= 3 && canRechargeAnother
            val readyDetail = buildString {
                if (antiWasteAlert) {
                    append("Swap #1 menghasilkan +$topBlueGain energi — tekan booster dulu agar pengisian tidak terbuang! • ")
                }
                if (boosterTarget != null) {
                    append(boosterTarget.detailReason)
                    if (boosterSimPts != null && swapEv != null) {
                        append(" • Sim booster ~${boosterSimPts.toInt()} vs Swap #1 ~${swapEv.toInt()}")
                    }
                    if (boosterTarget.isEstimated) append(" (ESTIMATED)")
                    append(" • ")
                }
                append("${booster?.shortName ?: "Booster"} siap: ")
                append(
                    when {
                        booster?.snowballSelfCharge == true -> "berpotensi mengisi ulang bar sendiri — tekan sekarang!"
                        booster != null -> booster.summaryHint
                        else -> "tekan sebelum giliran berakhir."
                    }
                )
                if (topWinProb != null && moveZone == MoveZone.CRITICAL) {
                    append(" • P(win) ~${(topWinProb * 100.0).toInt()}%")
                }
                if (params.boosterActivationsThisTurn == 0 && booster?.activationPatternNote != null) {
                    append(" • ").append(booster.activationPatternNote)
                }
                append(soloNote)
                append(economyNote)
            }
            val activeChip = when {
                antiWasteAlert -> "TEKAN: Anti-buang +$topBlueGain"
                boosterTarget != null && boosterTarget.shortLabel.isNotBlank() -> "TEKAN: ${boosterTarget.shortLabel}"
                else -> "TEKAN BOOSTER SEKARANG"
            }
            return TimingAdvice(
                shortChip = activeChip,
                detail = readyDetail,
                actionKind = BoosterActionKind.ACTIVATE_NOW,
                pillLabel = boosterTarget?.shortLabel?.take(14)?.let { "Aktif: $it" } ?: "Aktifkan!",
                chargeProgressText = progressLabel
            )
        }

        // Charging phase: evaluate remaining charge needed against #1 lower vs upper cascade range
        val remaining = loadout.remainingChargeNeeded
        val holdTag = if (curCharge != null) "Tahan $estPrefix$curCharge/$cost" else "Tahan"
        if (perkAdvice != null && perkAdvice.useBeforePrimarySwap) {
            return TimingAdvice(
                shortChip = "Perk: ${perkAdvice.shortBadge}",
                detail = perkAdvice.detail,
                isFragileChargeEstimate = loadout.isChargeEstimated,
                actionKind = BoosterActionKind.HOLD_CHARGING,
                pillLabel = perkAdvice.shortBadge,
                chargeProgressText = progressLabel
            )
        }
        if (topSim != null) {
            val costTag = if (strategy.boosterCostHalf) " (½ Super Sprint)" else if (strategy.boosterCostDelta < 0) " (Boosted)" else ""
            val low = topSim.chargeBlueLower + topSim.chestChargeBonus
            val high = topSim.chargeBlueUpper + topSim.chestChargeBonus
            if (high >= remaining && low < remaining) {
                return TimingAdvice(
                    shortChip = "Isi $progressLabel: Rapuh ($low–$high / butuh $remaining)",
                    detail = "Butuh $remaining energi lagi — bergantung refill/cascade (target $cost$costTag, ESTIMATED).",
                    isFragileChargeEstimate = true,
                    actionKind = BoosterActionKind.HOLD_CHARGING,
                    pillLabel = holdTag,
                    chargeProgressText = progressLabel
                )
            }
            if (low >= remaining) {
                return TimingAdvice(
                    shortChip = "Isi $progressLabel: Penuh sesudah #1 ($low+)",
                    detail = "Swap #1 langsung memenuhi sisa kebutuhan ($remaining/$cost$costTag) — siap ditekan giliran ini!",
                    isFragileChargeEstimate = loadout.isChargeEstimated,
                    actionKind = BoosterActionKind.HOLD_CHARGING,
                    pillLabel = if (curCharge != null) "Isi→Aktif $estPrefix$curCharge/$cost" else "Isi→Aktif!",
                    chargeProgressText = progressLabel
                )
            }
            if (specialCountOnBoard >= 2 && topSim.triggeredSpecials.isEmpty() && !loadout.hasDetonator) {
                return TimingAdvice(
                    shortChip = "Tahan ($progressLabel)",
                    detail = "Ada $specialCountOnBoard special di papan; kumpulkan sisa $remaining energi dulu.",
                    isFragileChargeEstimate = loadout.isChargeEstimated,
                    actionKind = BoosterActionKind.HOLD_CHARGING,
                    pillLabel = holdTag,
                    chargeProgressText = progressLabel
                )
            }
            if (topSim.createdSpecials.any { it == SpecialType.LIGHTNING || it == SpecialType.BOMB }) {
                return TimingAdvice(
                    shortChip = "Tahan ($progressLabel)",
                    detail = "Ambil special besar dari langkah #1 sambil mengisi sisa $remaining energi.",
                    isFragileChargeEstimate = loadout.isChargeEstimated,
                    actionKind = BoosterActionKind.HOLD_CHARGING,
                    pillLabel = holdTag,
                    chargeProgressText = progressLabel
                )
            }
        }

        return TimingAdvice(
            shortChip = "Tahan ($progressLabel)",
            detail = if (booster != null) {
                "Kumpulkan $remaining energi lagi untuk ${booster.shortName} (progress $progressLabel${if (loadout.isChargeEstimated) ", estimasi bar visual" else ""})."
            } else {
                "Kumpulkan energi untuk mengisi bar booster ($progressLabel${if (loadout.isChargeEstimated) ", estimasi bar visual" else ""})."
            },
            isFragileChargeEstimate = loadout.isChargeEstimated,
            actionKind = BoosterActionKind.HOLD_CHARGING,
            pillLabel = holdTag,
            chargeProgressText = progressLabel
        )
    }
}
