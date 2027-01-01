package com.example.vision

import com.example.model.BoosterCatalog
import com.example.model.BoosterEntry
import com.example.model.BoosterTier
import com.example.model.ModeConfidenceStatus
import com.example.model.PerkCatalog
import com.example.model.PerkEntry
import kotlin.math.abs

/**
 * Lightweight perceptual icon & badge signature matcher covering all 40 Boosters
 * and all 14 Perks from [BoosterCatalog] / [PerkCatalog]. Works on pure JVM IntArray
 * crops so bottom-tray / lobby badges reinforce or substitute missing OCR labels.
 */
data class IconVisualSignature(
    val dominantHue: Float,
    val meanSat: Float,
    val meanVal: Float,
    val coreBrightRatio: Float,
    val warmRatio: Float,
    val coolRatio: Float,
    val purpleRatio: Float,
    val goldRatio: Float,
    val validSamples: Int
)

object VisualLoadoutMatcher {

    fun extractSignature(
        pixels: IntArray,
        w: Int,
        h: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        exBounds: IntArray = IntArray(0)
    ): IconVisualSignature {
        if (w <= 0 || h <= 0 || pixels.size < w * h) {
            return IconVisualSignature(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0)
        }
        val x0 = left.coerceIn(0, w - 1)
        val x1 = right.coerceIn(x0 + 1, w)
        val y0 = top.coerceIn(0, h - 1)
        val y1 = bottom.coerceIn(y0 + 1, h)
        val stepX = maxOf(1, (x1 - x0) / 14)
        val stepY = maxOf(1, (y1 - y0) / 14)
        val cx = (x0 + x1) * 0.5f
        val cy = (y0 + y1) * 0.5f
        val half = maxOf(1f, minOf(x1 - x0, y1 - y0) * 0.5f)

        var n = 0
        var coreN = 0
        var coreBright = 0
        var warm = 0
        var cool = 0
        var purple = 0
        var gold = 0
        var sumS = 0f
        var sumV = 0f
        var sinH = 0.0
        var cosH = 0.0

        for (y in y0 until y1 step stepY) {
            val off = y * w
            for (x in x0 until x1 step stepX) {
                if (isExcluded(x, y, exBounds)) continue
                val px = pixels[off + x]
                val hsv = HsvClassifier.rgbToHsv(px)
                n++
                sumS += hsv.s
                sumV += hsv.v
                val rNorm = kotlin.math.hypot((x - cx).toDouble(), (y - cy).toDouble()) / half
                if (rNorm < 0.45) {
                    coreN++
                    if (hsv.v >= 0.72f) coreBright++
                }
                if (hsv.s >= 0.25f && hsv.v >= 0.28f) {
                    val rad = Math.toRadians(hsv.h.toDouble())
                    sinH += kotlin.math.sin(rad) * hsv.s
                    cosH += kotlin.math.cos(rad) * hsv.s
                }
                if ((hsv.h <= 42f || hsv.h >= 335f) && hsv.s >= 0.42f && hsv.v >= 0.40f) warm++
                if (hsv.h in 175f..240f && hsv.s >= 0.38f && hsv.v >= 0.42f) cool++
                if (hsv.h in 262f..325f && hsv.s >= 0.38f && hsv.v >= 0.40f) purple++
                if (hsv.h in 40f..58f && hsv.s >= 0.50f && hsv.v >= 0.58f) gold++
            }
        }
        if (n == 0) return IconVisualSignature(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0)
        val domH = ((Math.toDegrees(kotlin.math.atan2(sinH, cosH)).toFloat()) + 360f) % 360f
        return IconVisualSignature(
            dominantHue = domH,
            meanSat = sumS / n,
            meanVal = sumV / n,
            coreBrightRatio = if (coreN > 0) coreBright.toFloat() / coreN else 0f,
            warmRatio = warm.toFloat() / n,
            coolRatio = cool.toFloat() / n,
            purpleRatio = purple.toFloat() / n,
            goldRatio = gold.toFloat() / n,
            validSamples = n
        )
    }

    // Representative expected visual hue/band (degree + expected warmth/tier bias) per booster keyword
    private fun expectedBoosterHue(entry: BoosterEntry): Float = when {
        entry.id in setOf("doctor_color", "paint_bucket", "the_jelly", "magic_wand") -> 208f
        entry.id in setOf("high_voltage", "laser_beam", "ufo", "cyber_owl") -> 192f
        entry.id in setOf("foxy_roxy", "vinnie_valentine", "phoenix", "se_dragon", "fire_spirit") -> 14f
        entry.id in setOf("all_aboard", "colonel_mcquack", "crazy_rocket", "rubber_ducky", "billie_boom") -> 46f
        entry.id in setOf("el_magneto", "diamond_cleo", "queen_cobra", "mystic_monk", "arcane_hat") -> 286f
        entry.tier == BoosterTier.LEGENDARY -> 285f
        entry.tier == BoosterTier.GOLD -> 48f
        entry.tier == BoosterTier.DIAMOND_T2 -> 196f
        entry.tier == BoosterTier.SE -> 10f
        entry.tier == BoosterTier.BRONZE -> 28f
        else -> 210f
    }

    private fun expectedPerkHue(entry: PerkEntry): Float = when (entry.id) {
        "hammer" -> 28f
        "shuffle" -> 125f
        "teleport" -> 280f
        "detonator" -> 12f
        "energy_boost" -> 205f
        "create_lightning" -> 50f
        "bomb_delivery" -> 18f
        "remove_cross" -> 352f
        "star_maker" -> 48f
        "mini_wand" -> 270f
        "mini_cobra" -> 115f
        "mini_cleo" -> 44f
        "mini_mastermind" -> 200f
        "mini_bandit" -> 22f
        else -> 180f
    }

    fun matchBoosterFromVisual(
        sig: IconVisualSignature,
        tierHint: BoosterTier? = null,
        candidates: List<BoosterEntry> = BoosterCatalog.allBoosters
    ): DetectedItem<BoosterEntry>? {
        if (sig.validSamples < 12 || sig.meanVal < 0.16f || sig.meanSat < 0.14f) return null
        var best: BoosterEntry? = null
        var bestScore = 0.0
        for (entry in candidates) {
            val expHue = expectedBoosterHue(entry)
            val hueDiff = HsvClassifier.circularHueDist(sig.dominantHue, expHue)
            var score = (1.0 - hueDiff / 180.0).coerceIn(0.0, 1.0) * 65.0
            if (tierHint != null && entry.tier == tierHint) score += 22.0
            else if (tierHint != null && entry.tier != tierHint) score -= 12.0
            if (sig.coreBrightRatio >= 0.35f) score += 8.0
            if (score > bestScore) {
                bestScore = score
                best = entry
            }
        }
        val pct = bestScore.toInt().coerceIn(0, 88)
        return if (best != null && pct >= 54) {
            DetectedItem(best, pct, ModeConfidenceStatus.PERKIRAAN, "visual:${best.shortName}")
        } else null
    }

    fun matchPerkFromVisual(
        sig: IconVisualSignature,
        candidates: List<PerkEntry> = PerkCatalog.allPerks
    ): DetectedItem<PerkEntry>? {
        if (sig.validSamples < 8 || sig.meanVal < 0.16f || sig.meanSat < 0.14f) return null
        var best: PerkEntry? = null
        var bestScore = 0.0
        for (entry in candidates) {
            val expHue = expectedPerkHue(entry)
            val hueDiff = HsvClassifier.circularHueDist(sig.dominantHue, expHue)
            val score = ((1.0 - hueDiff / 180.0).coerceIn(0.0, 1.0) * 76.0) +
                (sig.coreBrightRatio * 12.0)
            if (score > bestScore) {
                bestScore = score
                best = entry
            }
        }
        val pct = bestScore.toInt().coerceIn(0, 86)
        return if (best != null && pct >= 54) {
            DetectedItem(best, pct, ModeConfidenceStatus.PERKIRAAN, "visual:${best.shortName}")
        } else null
    }

    fun fuseDetectionWithVisual(
        ocrDetection: LoadoutDetection,
        boosterSig: IconVisualSignature?,
        perk1Sig: IconVisualSignature?,
        perk2Sig: IconVisualSignature?
    ): LoadoutDetection {
        var resolvedBooster = ocrDetection.booster
        if (resolvedBooster.status == ModeConfidenceStatus.UNKNOWN && boosterSig != null) {
            matchBoosterFromVisual(boosterSig, ocrDetection.boosterTierHint)?.let { vis ->
                resolvedBooster = vis
            }
        } else if (resolvedBooster.item != null && boosterSig != null) {
            val vis = matchBoosterFromVisual(boosterSig, ocrDetection.boosterTierHint, listOf(resolvedBooster.item!!))
            if (vis != null) {
                val boostedPct = (resolvedBooster.confidencePercent + 8).coerceAtMost(100)
                resolvedBooster = resolvedBooster.copy(
                    confidencePercent = boostedPct,
                    status = if (boostedPct >= LoadoutDetector.CONFIDENT_THRESHOLD) ModeConfidenceStatus.CONFIDENT else resolvedBooster.status
                )
            }
        }

        var resolvedP1 = ocrDetection.perk1
        if (resolvedP1.status == ModeConfidenceStatus.UNKNOWN && perk1Sig != null) {
            matchPerkFromVisual(perk1Sig)?.let { vis -> resolvedP1 = vis }
        }
        var resolvedP2 = ocrDetection.perk2
        if (resolvedP2.status == ModeConfidenceStatus.UNKNOWN && perk2Sig != null) {
            val remaining = if (resolvedP1.item != null) {
                PerkCatalog.allPerks.filter { it.id != resolvedP1.item!!.id }
            } else {
                PerkCatalog.allPerks
            }
            matchPerkFromVisual(perk2Sig, remaining)?.let { vis -> resolvedP2 = vis }
        }

        return ocrDetection.copy(
            booster = resolvedBooster,
            perk1 = resolvedP1,
            perk2 = resolvedP2,
            autoUpdated = ocrDetection.autoUpdated ||
                (resolvedBooster.item?.id != ocrDetection.booster.item?.id) ||
                (resolvedP1.item?.id != ocrDetection.perk1.item?.id) ||
                (resolvedP2.item?.id != ocrDetection.perk2.item?.id)
        )
    }

    private fun isExcluded(x: Int, y: Int, flatBounds: IntArray): Boolean {
        var i = 0
        while (i + 3 < flatBounds.size) {
            if (x in flatBounds[i]..flatBounds[i + 2] && y in flatBounds[i + 1]..flatBounds[i + 3]) {
                return true
            }
            i += 4
        }
        return false
    }
}
