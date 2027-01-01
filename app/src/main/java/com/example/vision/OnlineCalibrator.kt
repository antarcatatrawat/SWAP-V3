package com.example.vision

import com.example.model.PieceColor
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Online drift-capped moving-average HSV prototype learner.
 * Maintains completely isolated maps for [ColorProfileKind.NORMAL] and [ColorProfileKind.ASSIST]
 * so switching Color Blind Assist never pollutes the other profile.
 */
class OnlineCalibrator(
    initialNormal: Map<PieceColor, HsvColor> = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
    initialAssist: Map<PieceColor, HsvColor> = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
) {
    private val lock = Any()
    private val normalMap = initialNormal.toMutableMap()
    private val assistMap = initialAssist.toMutableMap()
    private val manualCorrectedNormal = mutableSetOf<PieceColor>()
    private val manualCorrectedAssist = mutableSetOf<PieceColor>()

    fun normalPrototypes(): Map<PieceColor, HsvColor> = synchronized(lock) { normalMap.toMap() }

    fun assistPrototypes(): Map<PieceColor, HsvColor> = synchronized(lock) { assistMap.toMap() }

    fun manualCorrectedNormalColors(): Set<PieceColor> = synchronized(lock) { manualCorrectedNormal.toSet() }

    fun manualCorrectedAssistColors(): Set<PieceColor> = synchronized(lock) { manualCorrectedAssist.toSet() }

    /**
     * Stronger supervised update triggered when a user taps a frozen cell and picks its true color.
     */
    fun learnFromUserCorrection(
        profile: ColorProfileKind,
        color: PieceColor,
        sample: HsvColor
    ): Boolean = synchronized(lock) {
        val updated = applyDriftCappedUpdate(profile, color, sample, alpha = 0.35f, maxHueDriftDeg = 32f, minAnchorSepDeg = 12f)
        if (updated) {
            if (profile == ColorProfileKind.ASSIST) manualCorrectedAssist += color
            else manualCorrectedNormal += color
        }
        updated
    }

    /**
     * Conservative semi-supervised calibration from a stable, high-confidence board frame.
     * - Strictly isolated between NORMAL and ASSIST profiles.
     * - Never overwrites colors manually corrected by the user in this session.
     * - Uses a gentle learning rate and tight drift cap so arena skins/night-light adapt safely.
     */
    fun learnFromStableFrame(
        profile: ColorProfileKind,
        observations: List<Triple<PieceColor, HsvColor, Pair<Float, Float>>>,
        boardUnknownRatio: Float,
        minConfidence: Float = 0.80f,
        minMargin: Float = 0.14f,
        minSamplesPerColor: Int = 3
    ): Int = synchronized(lock) {
        if (boardUnknownRatio > 0.15f || observations.isEmpty()) return 0
        val manualSet = if (profile == ColorProfileKind.ASSIST) manualCorrectedAssist else manualCorrectedNormal
        val grouped = HashMap<PieceColor, MutableList<HsvColor>>(8)
        for ((color, hsv, confMargin) in observations) {
            if (color in manualSet) continue
            if (hsv.v < 0.25f) continue
            if (confMargin.first >= minConfidence && confMargin.second >= minMargin) {
                grouped.getOrPut(color) { mutableListOf() }.add(hsv)
            }
        }
        var updatedColors = 0
        for ((color, samples) in grouped) {
            if (samples.size < minSamplesPerColor) continue
            val avgSample = circularMeanHsv(samples)
            if (applyDriftCappedUpdate(profile, color, avgSample, alpha = 0.08f, maxHueDriftDeg = 16f, minAnchorSepDeg = 16f)) {
                updatedColors++
            }
        }
        updatedColors
    }

    private fun applyDriftCappedUpdate(
        profile: ColorProfileKind,
        color: PieceColor,
        sample: HsvColor,
        alpha: Float,
        maxHueDriftDeg: Float,
        minAnchorSepDeg: Float = 12f
    ): Boolean {
        if (sample.v < 0.22f) return false
        val targetMap = if (profile == ColorProfileKind.ASSIST) assistMap else normalMap
        val anchorMap = if (profile == ColorProfileKind.ASSIST) {
            HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
        } else {
            HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        }
        val current = targetMap[color] ?: anchorMap.getValue(color)
        val anchor = anchorMap.getValue(color)

        val blendedH = blendHueCircular(current.h, sample.h, alpha)
        val clampedH = if (color == PieceColor.WHITE) {
            blendedH
        } else {
            clampHueAroundAnchor(blendedH, anchor.h, maxHueDriftDeg)
        }

        val blendedS = (current.s * (1f - alpha) + sample.s * alpha)
            .coerceIn((anchor.s - 0.22f).coerceAtLeast(0.0f), (anchor.s + 0.22f).coerceAtMost(1.0f))
        val blendedV = (current.v * (1f - alpha) + sample.v * alpha)
            .coerceIn((anchor.v - 0.22f).coerceAtLeast(0.25f), (anchor.v + 0.22f).coerceAtMost(1.0f))

        // Prevent chromatic prototypes from colliding with either another color's anchor or active adapted target
        if (color != PieceColor.WHITE) {
            val tooCloseToOther = anchorMap.any { (otherColor, anchorProto) ->
                if (otherColor == color || otherColor == PieceColor.WHITE) {
                    false
                } else {
                    val activeProto = targetMap[otherColor]
                    HsvClassifier.circularHueDist(clampedH, anchorProto.h) < minAnchorSepDeg ||
                        (activeProto != null && HsvClassifier.circularHueDist(clampedH, activeProto.h) < minAnchorSepDeg)
                }
            }
            if (tooCloseToOther) return false
        }

        targetMap[color] = HsvColor(clampedH, blendedS, blendedV)
        return true
    }

    fun resetProfile(profile: ColorProfileKind) = synchronized(lock) {
        if (profile == ColorProfileKind.ASSIST) {
            assistMap.clear()
            assistMap.putAll(HsvClassifier.DEFAULT_ASSIST_PROTOTYPES)
            manualCorrectedAssist.clear()
        } else {
            normalMap.clear()
            normalMap.putAll(HsvClassifier.DEFAULT_NORMAL_PROTOTYPES)
            manualCorrectedNormal.clear()
        }
    }

    fun resetAll() = synchronized(lock) {
        resetProfile(ColorProfileKind.NORMAL)
        resetProfile(ColorProfileKind.ASSIST)
    }

    fun loadFrom(
        normal: Map<PieceColor, HsvColor>?,
        assist: Map<PieceColor, HsvColor>?,
        manualNormal: Set<PieceColor> = emptySet(),
        manualAssist: Set<PieceColor> = emptySet()
    ) = synchronized(lock) {
        if (!normal.isNullOrEmpty()) {
            normalMap.clear()
            normalMap.putAll(HsvClassifier.DEFAULT_NORMAL_PROTOTYPES)
            normalMap.putAll(normal)
        }
        if (!assist.isNullOrEmpty()) {
            assistMap.clear()
            assistMap.putAll(HsvClassifier.DEFAULT_ASSIST_PROTOTYPES)
            assistMap.putAll(assist)
        }
        manualCorrectedNormal.clear()
        manualCorrectedNormal.addAll(manualNormal)
        manualCorrectedAssist.clear()
        manualCorrectedAssist.addAll(manualAssist)
    }

    private fun circularMeanHsv(samples: List<HsvColor>): HsvColor {
        if (samples.isEmpty()) return HsvColor(0f, 0f, 0f)
        // Pass 1: saturation-weighted circular mean
        val pass1 = weightedCircularMean(samples)
        if (samples.size < 4) return pass1
        // Pass 2: trim strong hue or saturation/value outliers before computing final mean
        val inliers = samples.filter { item ->
            HsvClassifier.circularHueDist(item.h, pass1.h) <= 28f &&
                abs(item.s - pass1.s) <= 0.28f &&
                abs(item.v - pass1.v) <= 0.28f
        }
        return if (inliers.size >= 2) weightedCircularMean(inliers) else pass1
    }

    private fun weightedCircularMean(samples: List<HsvColor>): HsvColor {
        var sinSum = 0.0
        var cosSum = 0.0
        var sSum = 0.0
        var vSum = 0.0
        var wSum = 0.0
        for (item in samples) {
            val weight = (0.3f + item.s).toDouble()
            val rad = Math.toRadians(item.h.toDouble())
            sinSum += sin(rad) * weight
            cosSum += cos(rad) * weight
            sSum += item.s * weight
            vSum += item.v * weight
            wSum += weight
        }
        val denom = wSum.coerceAtLeast(1e-6)
        val avgH = ((Math.toDegrees(atan2(sinSum / denom, cosSum / denom)).toFloat()) + 360f) % 360f
        return HsvColor(avgH, (sSum / denom).toFloat(), (vSum / denom).toFloat())
    }

    private fun blendHueCircular(h1: Float, h2: Float, alpha: Float): Float {
        val r1 = Math.toRadians(h1.toDouble())
        val r2 = Math.toRadians(h2.toDouble())
        val x = cos(r1) * (1.0 - alpha) + cos(r2) * alpha
        val y = sin(r1) * (1.0 - alpha) + sin(r2) * alpha
        return ((Math.toDegrees(atan2(y, x)).toFloat()) + 360f) % 360f
    }

    private fun clampHueAroundAnchor(candidateH: Float, anchorH: Float, maxDrift: Float): Float {
        val rawDiff = ((candidateH - anchorH + 540f) % 360f) - 180f
        if (abs(rawDiff) <= maxDrift) return candidateH
        val clamped = anchorH + rawDiff.coerceIn(-maxDrift, maxDrift)
        return (clamped + 360f) % 360f
    }
}
