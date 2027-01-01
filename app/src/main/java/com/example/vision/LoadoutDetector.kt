package com.example.vision

import com.example.model.BoosterCatalog
import com.example.model.BoosterEntry
import com.example.model.BoosterTier
import com.example.model.ModeConfidenceStatus
import com.example.model.PerkCatalog
import com.example.model.PerkEntry

data class DetectedItem<T>(
    val item: T?,
    val confidencePercent: Int,
    val status: ModeConfidenceStatus,
    val matchedText: String? = null
)

data class LoadoutDetection(
    val booster: DetectedItem<BoosterEntry>,
    val perk1: DetectedItem<PerkEntry>,
    val perk2: DetectedItem<PerkEntry>,
    val boosterReady: Boolean? = null,
    val isManuallyPinned: Boolean = false,
    val autoUpdated: Boolean = false,
    val boosterChargeCurrent: Int? = null,
    val boosterChargeTarget: Int? = null,
    val boosterTierHint: BoosterTier? = null,
    val perk1Available: Boolean? = null,
    val perk2Available: Boolean? = null
) {
    val summaryText: String
        get() {
            val b = booster.item?.shortName ?: boosterTierHint?.let { "Tier ${it.shortLabel}" } ?: "Booster?"
            val p1 = perk1.item?.shortName ?: "Perk1?"
            val p2 = perk2.item?.shortName ?: "Perk2?"
            return "$b • $p1 + $p2"
        }

    val hasAnyConfident: Boolean
        get() = booster.status == ModeConfidenceStatus.CONFIDENT ||
            perk1.status == ModeConfidenceStatus.CONFIDENT ||
            perk2.status == ModeConfidenceStatus.CONFIDENT
}

/**
 * Pure-JVM fuzzy loadout matcher for lobby OCR + mid-match bottom tray fusion.
 * Matches all 40 boosters in BoosterCatalog and all 14 perks in PerkCatalog
 * (including Mini Bandit). Fuses bottom-tray charge `x/y`, visual readiness glow,
 * tier rim color, and perk availability while keeping PvP score OCR isolated.
 */
object LoadoutDetector {

    const val CONFIDENT_THRESHOLD = 74
    const val PERKIRAAN_THRESHOLD = 52

    private val BOOSTER_ALIASES: Map<String, List<String>> = mapOf(
        "doctor_color" to listOf("doctor color", "dr color", "dokter warna"),
        "all_aboard" to listOf("all aboard", "kereta"),
        "the_jelly" to listOf("the jelly", "jelly"),
        "sweep_it" to listOf("sweep it", "sapu"),
        "el_magneto" to listOf("el magneto", "magneto", "magnet"),
        "foxy_roxy" to listOf("foxy roxy", "foxy"),
        "vinnie_valentine" to listOf("valentine vinnie", "vinnie valentine", "vinnie"),
        "monkey_joojoo" to listOf("monkey joojoo", "monkey joo joo", "joojoo"),
        "mr_appleberry" to listOf("mr appleberry", "appleberry"),
        "colonel_mcquack" to listOf("colonel mcquack", "mcquack"),
        "high_voltage" to listOf("high voltage", "tegangan tinggi"),
        "magic_wand" to listOf("magic wand", "tongkat sihir"),
        "laser_beam" to listOf("laser beam", "sinar laser"),
        "balloon_blast" to listOf("balloon blast!", "balloon blast", "balon"),
        "crazy_rocket" to listOf("crazy rocket", "roket gila"),
        "paint_bucket" to listOf("paint bucket", "color splash", "ember cat"),
        "rubber_ducky" to listOf("quack attack", "rubber ducky", "bebek karet")
    )

    private val PERK_ALIASES: Map<String, List<String>> = mapOf(
        "mini_bandit" to listOf("mini bandit", "bandit"),
        "mini_mastermind" to listOf("mini mastermind", "mini master"),
        "bomb_delivery" to listOf("bomb delivery", "kirim bom"),
        "create_lightning" to listOf("create lightning", "buat petir", "lightning perk"),
        "energy_boost" to listOf("energy boost", "tambahan energi", "boost energi"),
        "remove_cross" to listOf("remove cross", "hapus silang"),
        "star_maker" to listOf("star maker", "pembuat bintang"),
        "mini_wand" to listOf("mini wand", "tongkat mini"),
        "mini_cobra" to listOf("mini cobra", "kobra mini"),
        "mini_cleo" to listOf("mini cleo", "cleo mini"),
        "hammer" to listOf("hammer", "palu"),
        "shuffle" to listOf("shuffle", "acak"),
        "detonator" to listOf("detonator", "peledak"),
        "teleport" to listOf("teleport", "teleportasi")
    )

    fun detectFromText(
        rawLoadoutText: String,
        previous: LoadoutDetection? = null,
        boosterReady: Boolean? = null,
        manualBoosterId: String? = null,
        manualPerk1Id: String? = null,
        manualPerk2Id: String? = null,
        boosterCharge: BoosterChargeReading? = null,
        visual: HudVisualScanResult? = null
    ): LoadoutDetection {
        val resolvedReady = when {
            boosterReady != null -> boosterReady
            boosterCharge != null -> boosterCharge.isReady
            visual != null && visual.hasBottomTrayVisible -> visual.visualBoosterReady
            else -> previous?.boosterReady
        }
        val resolvedCur = boosterCharge?.current ?: previous?.boosterChargeCurrent
        val resolvedTarget = boosterCharge?.target ?: previous?.boosterChargeTarget
        val resolvedTier = visual?.boosterTierHint ?: previous?.boosterTierHint
        val resolvedP1Avail = visual?.perk1Available ?: previous?.perk1Available
        val resolvedP2Avail = visual?.perk2Available ?: previous?.perk2Available

        // Manual pin ALWAYS wins for identity, while still updating live charge/ready/perk status
        if (manualBoosterId != null || manualPerk1Id != null || manualPerk2Id != null) {
            val mb = manualBoosterId?.let { BoosterCatalog.findById(it) }
            val mp1 = manualPerk1Id?.let { PerkCatalog.findById(it) }
            val mp2 = manualPerk2Id?.let { PerkCatalog.findById(it) }
            return LoadoutDetection(
                booster = if (mb != null) DetectedItem(mb, 100, ModeConfidenceStatus.CONFIDENT, "Manual")
                else previous?.booster ?: unknownItem(),
                perk1 = if (mp1 != null) DetectedItem(mp1, 100, ModeConfidenceStatus.CONFIDENT, "Manual")
                else previous?.perk1 ?: unknownItem(),
                perk2 = if (mp2 != null) DetectedItem(mp2, 100, ModeConfidenceStatus.CONFIDENT, "Manual")
                else previous?.perk2 ?: unknownItem(),
                boosterReady = resolvedReady,
                isManuallyPinned = true,
                autoUpdated = false,
                boosterChargeCurrent = resolvedCur,
                boosterChargeTarget = resolvedTarget,
                boosterTierHint = mb?.tier ?: resolvedTier,
                perk1Available = resolvedP1Avail,
                perk2Available = resolvedP2Avail
            )
        }

        val norm = ModeClassifier.normalizeText(rawLoadoutText)
        val isNoiseOnly = norm.length < 4 || norm.all { it.isDigit() || it.isWhitespace() || it == ':' }
        if (isNoiseOnly) {
            val base = previous ?: LoadoutDetection(unknownItem(), unknownItem(), unknownItem())
            return base.copy(
                boosterReady = resolvedReady,
                autoUpdated = false,
                boosterChargeCurrent = resolvedCur,
                boosterChargeTarget = resolvedTarget,
                boosterTierHint = resolvedTier,
                perk1Available = resolvedP1Avail,
                perk2Available = resolvedP2Avail
            )
        }

        val matchedBooster = matchBooster(norm)
        val matchedPerks = matchPerks(norm)
        val p1 = matchedPerks.getOrNull(0) ?: unknownItem()
        val p2 = matchedPerks.getOrNull(1) ?: unknownItem()

        val resolvedBooster = if (matchedBooster.status != ModeConfidenceStatus.UNKNOWN) matchedBooster else previous?.booster ?: matchedBooster
        val resolvedP1 = if (p1.status != ModeConfidenceStatus.UNKNOWN) p1 else previous?.perk1 ?: p1
        val resolvedP2 = if (p2.status != ModeConfidenceStatus.UNKNOWN && p2.item?.id != resolvedP1.item?.id) {
            p2
        } else {
            previous?.perk2?.takeIf { it.item?.id != resolvedP1.item?.id } ?: unknownItem()
        }

        val hasAnyDetected = resolvedBooster.item != null || resolvedP1.item != null || resolvedP2.item != null
        val changed = if (previous == null) {
            hasAnyDetected
        } else {
            resolvedBooster.item?.id != previous.booster.item?.id ||
                resolvedP1.item?.id != previous.perk1.item?.id ||
                resolvedP2.item?.id != previous.perk2.item?.id
        }

        return LoadoutDetection(
            booster = resolvedBooster,
            perk1 = resolvedP1,
            perk2 = resolvedP2,
            boosterReady = resolvedReady,
            isManuallyPinned = false,
            autoUpdated = changed,
            boosterChargeCurrent = resolvedCur,
            boosterChargeTarget = resolvedTarget,
            boosterTierHint = resolvedBooster.item?.tier ?: resolvedTier,
            perk1Available = resolvedP1Avail,
            perk2Available = resolvedP2Avail
        )
    }

    private fun matchBooster(norm: String): DetectedItem<BoosterEntry> {
        var bestEntry: BoosterEntry? = null
        var bestScore = 0.0
        var bestAlias: String? = null
        for (entry in BoosterCatalog.allBoosters) {
            val aliases = buildList {
                add(ModeClassifier.normalizeText(entry.name))
                add(ModeClassifier.normalizeText(entry.shortName))
                add(ModeClassifier.normalizeText(entry.id.replace('_', ' ')))
                BOOSTER_ALIASES[entry.id]?.forEach { add(ModeClassifier.normalizeText(it)) }
            }.distinct()
            for (alias in aliases) {
                if (alias.length < 4) continue
                val sim = if (!alias.contains(' ') && alias.length <= 8) {
                    ModeClassifier.tokenBoundarySimilarity(norm, alias)
                } else {
                    ModeClassifier.fuzzyContainsSimilarity(norm, alias)
                }
                if (sim > bestScore) {
                    bestScore = sim
                    bestEntry = entry
                    bestAlias = alias
                }
            }
        }
        val pct = (bestScore * 100.0).toInt().coerceIn(0, 100)
        return when {
            bestEntry != null && pct >= CONFIDENT_THRESHOLD ->
                DetectedItem(bestEntry, pct, ModeConfidenceStatus.CONFIDENT, bestAlias)
            bestEntry != null && pct >= PERKIRAAN_THRESHOLD ->
                DetectedItem(bestEntry, pct, ModeConfidenceStatus.PERKIRAAN, bestAlias)
            else -> unknownItem(pct)
        }
    }

    private fun matchPerks(norm: String): List<DetectedItem<PerkEntry>> {
        val hits = mutableListOf<DetectedItem<PerkEntry>>()
        for (entry in PerkCatalog.allPerks) {
            val aliases = buildList {
                add(ModeClassifier.normalizeText(entry.name))
                add(ModeClassifier.normalizeText(entry.shortName))
                add(ModeClassifier.normalizeText(entry.id.replace('_', ' ')))
                PERK_ALIASES[entry.id]?.forEach { add(ModeClassifier.normalizeText(it)) }
            }.distinct()
            var bestScore = 0.0
            var bestAlias: String? = null
            for (alias in aliases) {
                if (alias.length < 4) continue
                val isShortSingleWord = !alias.contains(' ') && alias.length <= 9
                val sim = if (isShortSingleWord) {
                    ModeClassifier.tokenBoundarySimilarity(norm, alias)
                } else {
                    ModeClassifier.fuzzyContainsSimilarity(norm, alias)
                }
                if (sim > bestScore) {
                    bestScore = sim
                    bestAlias = alias
                }
            }
            val pct = (bestScore * 100.0).toInt().coerceIn(0, 100)
            val minThreshold = 64
            if (pct >= minThreshold) {
                val status = if (pct >= CONFIDENT_THRESHOLD) ModeConfidenceStatus.CONFIDENT else ModeConfidenceStatus.PERKIRAAN
                hits += DetectedItem(entry, pct, status, bestAlias)
            }
        }
        return hits.sortedByDescending { it.confidencePercent }.distinctBy { it.item?.id }.take(2)
    }

    private fun <T> unknownItem(percent: Int = 0): DetectedItem<T> =
        DetectedItem(item = null, confidencePercent = percent, status = ModeConfidenceStatus.UNKNOWN)
}

/**
 * 2-frame anti-flicker hysteresis for bottom-tray booster ready & charge state.
 * Prevents single-frame sparkle/animation glitches from falsely toggling booster readiness
 * or prematurely incrementing Ramp Up / Limited Activations counters.
 */
data class StabilizedBoosterStatus(
    val boosterReady: Boolean,
    val chargeCurrent: Int?,
    val chargeTarget: Int?,
    val activationDetected: Boolean,
    val isEstimatedFromBar: Boolean = false
)

class BoosterStabilityTracker {
    private var committedReady: Boolean? = null
    private var pendingReady: Boolean? = null
    private var pendingCount: Int = 0
    private var committedCharge: BoosterChargeReading? = null

    fun observe(
        visual: HudVisualScanResult?,
        ocrCharge: BoosterChargeReading?,
        manualLocked: Boolean,
        manualReadyValue: Boolean,
        expectedTargetCost: Int? = null
    ): StabilizedBoosterStatus {
        val authoritativeTarget = expectedTargetCost?.coerceIn(2, 14)

        if (manualLocked) {
            committedReady = manualReadyValue
            pendingReady = null
            pendingCount = 0
            val target = authoritativeTarget ?: ocrCharge?.target ?: committedCharge?.target
            val cur = when {
                manualReadyValue -> target
                ocrCharge != null && !ocrCharge.isReady -> ocrCharge.current
                committedCharge != null && !committedCharge!!.isReady -> committedCharge!!.current
                visual != null && visual.hasBottomTrayVisible && target != null ->
                    kotlin.math.round(visual.boosterChargeFillRatio.coerceIn(0f, 0.94f) * target)
                        .toInt()
                        .coerceIn(0, (target - 1).coerceAtLeast(0))
                target != null -> 0
                else -> null
            }
            val est = !manualReadyValue && ocrCharge == null &&
                (committedCharge == null || committedCharge!!.isReady) &&
                visual != null && visual.hasBottomTrayVisible
            return StabilizedBoosterStatus(
                boosterReady = manualReadyValue,
                chargeCurrent = cur,
                chargeTarget = target,
                activationDetected = false,
                isEstimatedFromBar = est
            )
        }

        val ocrMatchesExpected = ocrCharge != null && (
            authoritativeTarget == null ||
                ocrCharge.target == authoritativeTarget ||
                kotlin.math.abs(ocrCharge.target - authoritativeTarget) <= 1
            )
        if (ocrCharge != null && (ocrMatchesExpected || !ocrCharge.isReady)) {
            committedCharge = ocrCharge
        }

        val rawReady: Boolean? = when {
            ocrCharge != null && (ocrMatchesExpected || !ocrCharge.isReady) -> ocrCharge.isReady
            visual != null && visual.hasBottomTrayVisible -> visual.visualBoosterReady
            else -> null
        }

        if (rawReady == null) {
            return buildOutput(
                ready = committedReady ?: false,
                ocrCharge = ocrCharge,
                visual = visual,
                authoritativeTarget = authoritativeTarget,
                activationDetected = false
            )
        }

        if (committedReady == null) {
            committedReady = rawReady
            pendingReady = null
            pendingCount = 0
            return buildOutput(
                ready = rawReady,
                ocrCharge = ocrCharge,
                visual = visual,
                authoritativeTarget = authoritativeTarget,
                activationDetected = false
            )
        }

        if (rawReady == committedReady) {
            pendingReady = null
            pendingCount = 0
            return buildOutput(
                ready = rawReady,
                ocrCharge = ocrCharge,
                visual = visual,
                authoritativeTarget = authoritativeTarget,
                activationDetected = false
            )
        }

        if (pendingReady == rawReady) {
            pendingCount++
        } else {
            pendingReady = rawReady
            pendingCount = 1
        }

        // Exact OCR x/y matching plausible target confirms immediately; suspicious tiny fractions (e.g. 2/2, 3/3 when target=7) require 2 frames
        val strongOcrFlip = ocrCharge != null && ocrMatchesExpected && (
            (rawReady && ocrCharge.target >= 4 && ocrCharge.current >= ocrCharge.target) ||
                (!rawReady && ocrCharge.current <= 2)
            )
        return if (pendingCount >= 2 || strongOcrFlip) {
            val wasReady = committedReady == true
            committedReady = rawReady
            pendingReady = null
            pendingCount = 0
            val activationDetected = wasReady && !rawReady
            if (activationDetected && (ocrCharge == null || ocrCharge.isReady)) {
                committedCharge = null
            }
            buildOutput(
                ready = rawReady,
                ocrCharge = ocrCharge,
                visual = visual,
                authoritativeTarget = authoritativeTarget,
                activationDetected = activationDetected
            )
        } else {
            buildOutput(
                ready = committedReady == true,
                ocrCharge = ocrCharge,
                visual = visual,
                authoritativeTarget = authoritativeTarget,
                activationDetected = false
            )
        }
    }

    private fun buildOutput(
        ready: Boolean,
        ocrCharge: BoosterChargeReading?,
        visual: HudVisualScanResult?,
        authoritativeTarget: Int?,
        activationDetected: Boolean
    ): StabilizedBoosterStatus {
        if (!ready && committedCharge?.isReady == true) {
            committedCharge = null
        }
        val target = authoritativeTarget ?: committedCharge?.target ?: ocrCharge?.target
        if (ready) {
            return StabilizedBoosterStatus(
                boosterReady = true,
                chargeCurrent = target ?: committedCharge?.current,
                chargeTarget = target,
                activationDetected = activationDetected,
                isEstimatedFromBar = false
            )
        }
        val freshExact = committedCharge?.takeIf { !it.isReady }
        if (freshExact != null) {
            val maxCur = (target ?: freshExact.target) - 1
            return StabilizedBoosterStatus(
                boosterReady = false,
                chargeCurrent = freshExact.current.coerceIn(0, maxCur.coerceAtLeast(0)),
                chargeTarget = target ?: freshExact.target,
                activationDetected = activationDetected,
                isEstimatedFromBar = false
            )
        }
        // Fallback: estimate current charge from calibrated visual fillRatio when OCR x/y is absent
        if (visual != null && visual.hasBottomTrayVisible) {
            val estTarget = target ?: 7
            val estCur = kotlin.math.round(visual.boosterChargeFillRatio.coerceIn(0f, 0.94f) * estTarget)
                .toInt()
                .coerceIn(0, (estTarget - 1).coerceAtLeast(0))
            return StabilizedBoosterStatus(
                boosterReady = false,
                chargeCurrent = estCur,
                chargeTarget = target,
                activationDetected = activationDetected,
                isEstimatedFromBar = true
            )
        }
        return StabilizedBoosterStatus(
            boosterReady = false,
            chargeCurrent = if (activationDetected) 0 else null,
            chargeTarget = target,
            activationDetected = activationDetected,
            isEstimatedFromBar = false
        )
    }

    fun reset() {
        committedReady = null
        pendingReady = null
        pendingCount = 0
        committedCharge = null
    }
}

/**
 * Anti-flicker hysteresis + per-match `Terpakai` (used) latch for Perk 1 & Perk 2.
 * Requires [DIM_CONFIRM_FRAMES] (5) consecutive valid dim frames before latching `Terpakai`,
 * while ignoring/decaying dim streaks on dark or obscured/shaking frames.
 */
data class StabilizedPerkStatus(
    val perk1Available: Boolean,
    val perk2Available: Boolean,
    val perk1LatchedUsed: Boolean,
    val perk2LatchedUsed: Boolean
)

class PerkStabilityTracker {
    private var p1Committed = true
    private var p2Committed = true
    private var p1LatchedUsed = false
    private var p2LatchedUsed = false
    private var p1Pending: Boolean? = null
    private var p1PendingStreak = 0
    private var p2Pending: Boolean? = null
    private var p2PendingStreak = 0

    fun observe(
        visual: HudVisualScanResult?,
        isVeryDark: Boolean = false,
        isBoardShaking: Boolean = false
    ): StabilizedPerkStatus {
        if (visual == null || !visual.hasBottomTrayVisible || isVeryDark || isBoardShaking) {
            if (p1Pending == false && p1PendingStreak > 0) p1PendingStreak--
            if (p2Pending == false && p2PendingStreak > 0) p2PendingStreak--
            return snapshot()
        }
        visual.perk1Available?.let { raw1 ->
            if (!p1LatchedUsed) {
                val threshold = if (!raw1) DIM_CONFIRM_FRAMES else RESTORE_CONFIRM_FRAMES
                if (raw1 == p1Committed) {
                    p1Pending = null
                    p1PendingStreak = 0
                } else if (p1Pending == raw1) {
                    p1PendingStreak++
                    if (p1PendingStreak >= threshold) {
                        p1Committed = raw1
                        if (!raw1) p1LatchedUsed = true
                        p1Pending = null
                        p1PendingStreak = 0
                    }
                } else {
                    p1Pending = raw1
                    p1PendingStreak = 1
                }
            }
        }
        visual.perk2Available?.let { raw2 ->
            if (!p2LatchedUsed) {
                val threshold = if (!raw2) DIM_CONFIRM_FRAMES else RESTORE_CONFIRM_FRAMES
                if (raw2 == p2Committed) {
                    p2Pending = null
                    p2PendingStreak = 0
                } else if (p2Pending == raw2) {
                    p2PendingStreak++
                    if (p2PendingStreak >= threshold) {
                        p2Committed = raw2
                        if (!raw2) p2LatchedUsed = true
                        p2Pending = null
                        p2PendingStreak = 0
                    }
                } else {
                    p2Pending = raw2
                    p2PendingStreak = 1
                }
            }
        }
        return snapshot()
    }

    companion object {
        private const val DIM_CONFIRM_FRAMES = 5
        private const val RESTORE_CONFIRM_FRAMES = 2
    }

    fun setManual(slotIndex: Int, available: Boolean) {
        if (slotIndex == 0) {
            p1Committed = available
            p1LatchedUsed = !available
            p1Pending = null
            p1PendingStreak = 0
        } else {
            p2Committed = available
            p2LatchedUsed = !available
            p2Pending = null
            p2PendingStreak = 0
        }
    }

    fun reset() {
        p1Committed = true
        p2Committed = true
        p1LatchedUsed = false
        p2LatchedUsed = false
        p1Pending = null
        p1PendingStreak = 0
        p2Pending = null
        p2PendingStreak = 0
    }

    fun snapshot(): StabilizedPerkStatus = StabilizedPerkStatus(
        perk1Available = p1Committed,
        perk2Available = p2Committed,
        perk1LatchedUsed = p1LatchedUsed,
        perk2LatchedUsed = p2LatchedUsed
    )
}

