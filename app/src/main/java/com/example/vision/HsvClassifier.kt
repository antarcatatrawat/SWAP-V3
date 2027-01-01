package com.example.vision

import com.example.model.CellBelief
import com.example.model.ColorBlindAssistOption
import com.example.model.PieceColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Kotlin RGB->HSV + CIE Lab (CIEDE2000 & Delta-E76) classifier supporting dual profiles
 * (Normal vs Color Blind Assist), weighted circular HSV + perceptual CIEDE2000 distance,
 * geometric-median patch estimation, per-color variance scaling, palette-collapse protection,
 * gentle per-frame white-balance compensation, and Top-2 CellBelief posterior probabilities.
 */
data class HsvColor(val h: Float, val s: Float, val v: Float)

data class LabColor(val l: Float, val a: Float, val b: Float)

data class ColorClassification(
    val color: PieceColor?,
    val confidence: Float,
    val secondMargin: Float,
    val hsv: HsvColor
)

data class ColorClassificationResult(
    val color: PieceColor?,
    val confidence: Float,
    val secondMargin: Float,
    val hsv: HsvColor,
    val belief: CellBelief,
    val paletteCollapsePenalty: Float = 0f
) {
    fun toColorClassification(): ColorClassification = ColorClassification(color, confidence, secondMargin, hsv)
}

enum class ColorProfileKind(val displayName: String) {
    NORMAL("Normal"),
    ASSIST("Color Blind Assist")
}

object HsvClassifier {

    // Calibrated against real Match Masters 1268x2756 board tiles (dark crimson red, bright lime green, violet purple)
    val DEFAULT_NORMAL_PROTOTYPES: Map<PieceColor, HsvColor> = mapOf(
        PieceColor.RED to HsvColor(355f, 0.82f, 0.62f),
        PieceColor.ORANGE to HsvColor(25f, 0.84f, 0.84f),
        PieceColor.YELLOW to HsvColor(56f, 0.70f, 0.98f),
        PieceColor.GREEN to HsvColor(103f, 0.86f, 0.85f),
        PieceColor.BLUE to HsvColor(199f, 0.79f, 0.96f),
        PieceColor.PURPLE to HsvColor(273f, 0.74f, 0.86f),
        PieceColor.WHITE to HsvColor(200f, 0.08f, 0.92f)
    )

    // Okabe-Ito-inspired higher-contrast shifted defaults; refined online per device (Riset G.6)
    val DEFAULT_ASSIST_PROTOTYPES: Map<PieceColor, HsvColor> = mapOf(
        PieceColor.RED to HsvColor(18f, 0.92f, 0.84f),
        PieceColor.ORANGE to HsvColor(38f, 0.94f, 0.90f),
        PieceColor.YELLOW to HsvColor(56f, 0.75f, 0.95f),
        PieceColor.GREEN to HsvColor(162f, 0.88f, 0.65f),
        PieceColor.BLUE to HsvColor(202f, 0.92f, 0.72f),
        PieceColor.PURPLE to HsvColor(324f, 0.45f, 0.80f),
        PieceColor.WHITE to HsvColor(210f, 0.05f, 0.97f)
    )

    fun rgbToHsv(argb: Int): HsvColor {
        val r = ((argb shr 16) and 0xFF) / 255f
        val g = ((argb shr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        val h = when {
            delta < 1e-4f -> 0f
            maxC == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
            maxC == g -> 60f * ((b - r) / delta + 2f)
            else -> 60f * ((r - g) / delta + 4f)
        }
        val s = if (maxC < 1e-4f) 0f else delta / maxC
        return HsvColor(h, s, maxC)
    }

    fun circularHueDist(h1: Float, h2: Float): Float {
        val diff = abs(h1 - h2) % 360f
        return if (diff > 180f) 360f - diff else diff
    }

    fun hsvToRgb(hsv: HsvColor): Triple<Float, Float, Float> {
        val h = ((hsv.h % 360f) + 360f) % 360f
        val s = hsv.s.coerceIn(0f, 1f)
        val v = hsv.v.coerceIn(0f, 1f)
        val c = v * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = v - c
        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Triple(r1 + m, g1 + m, b1 + m)
    }

    private fun srgbToLinear(c: Float): Double {
        val cc = c.coerceIn(0f, 1f).toDouble()
        return if (cc <= 0.04045) cc / 12.92 else ((cc + 0.055) / 1.055).pow(2.4)
    }

    private fun labPivot(t: Double): Double =
        if (t > 0.008856) cbrt(t) else (7.787 * t) + (16.0 / 116.0)

    fun rgbFloatToLab(r: Float, g: Float, b: Float): LabColor {
        val rl = srgbToLinear(r)
        val gl = srgbToLinear(g)
        val bl = srgbToLinear(b)
        // sRGB -> XYZ (D65)
        val x = (rl * 0.4124564 + gl * 0.3575761 + bl * 0.1804375) / 0.95047
        val y = (rl * 0.2126729 + gl * 0.7151522 + bl * 0.0721750) / 1.00000
        val z = (rl * 0.0193339 + gl * 0.1191920 + bl * 0.9503041) / 1.08883
        val fx = labPivot(x)
        val fy = labPivot(y)
        val fz = labPivot(z)
        return LabColor(
            l = (116.0 * fy - 16.0).toFloat(),
            a = (500.0 * (fx - fy)).toFloat(),
            b = (200.0 * (fy - fz)).toFloat()
        )
    }

    fun rgbToLab(argb: Int): LabColor {
        val r = ((argb shr 16) and 0xFF) / 255f
        val g = ((argb shr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        return rgbFloatToLab(r, g, b)
    }

    fun hsvToLab(hsv: HsvColor): LabColor {
        val (r, g, b) = hsvToRgb(hsv)
        return rgbFloatToLab(r, g, b)
    }

    private fun invLabPivot(t: Double): Double =
        if (t > 0.2068965517) t * t * t else (t - 16.0 / 116.0) / 7.787

    private fun linearToSrgb(c: Double): Float {
        val cc = c.coerceIn(0.0, 1.0)
        return if (cc <= 0.0031308) {
            (12.92 * cc).toFloat()
        } else {
            (1.055 * cc.pow(1.0 / 2.4) - 0.055).toFloat()
        }
    }

    fun labToRgb(lab: LabColor): Triple<Float, Float, Float> {
        val fy = (lab.l.toDouble() + 16.0) / 116.0
        val fx = fy + (lab.a.toDouble() / 500.0)
        val fz = fy - (lab.b.toDouble() / 200.0)
        val x = 0.95047 * invLabPivot(fx)
        val y = 1.00000 * invLabPivot(fy)
        val z = 1.08883 * invLabPivot(fz)
        val rl = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z
        val gl = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z
        val bl = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z
        return Triple(linearToSrgb(rl), linearToSrgb(gl), linearToSrgb(bl))
    }

    fun labToHsv(lab: LabColor): HsvColor {
        val (r, g, b) = labToRgb(lab)
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        val h = when {
            delta < 1e-4f -> 0f
            maxC == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
            maxC == g -> 60f * ((b - r) / delta + 2f)
            else -> 60f * ((r - g) / delta + 4f)
        }
        val s = if (maxC < 1e-4f) 0f else delta / maxC
        return HsvColor(h, s, maxC)
    }

    fun deltaE76(c1: LabColor, c2: LabColor): Float {
        val dl = c1.l - c2.l
        val da = c1.a - c2.a
        val db = c1.b - c2.b
        return sqrt(dl * dl + da * da + db * db)
    }

    /**
     * Full Sharma-Wu-Dalal CIEDE2000 color difference (kL = kC = kH = 1).
     * Eliminates blue-violet and warm red-orange non-uniformities of Euclidean Lab.
     */
    fun deltaE2000(c1: LabColor, c2: LabColor): Float {
        val l1 = c1.l.toDouble()
        val a1 = c1.a.toDouble()
        val b1 = c1.b.toDouble()
        val l2 = c2.l.toDouble()
        val a2 = c2.a.toDouble()
        val b2 = c2.b.toDouble()

        val c1Star = sqrt(a1 * a1 + b1 * b1)
        val c2Star = sqrt(a2 * a2 + b2 * b2)
        val cBar = 0.5 * (c1Star + c2Star)
        val cBar7 = cBar.pow(7)
        val twentyFive7 = 6103515625.0 // 25^7
        val g = 0.5 * (1.0 - sqrt(cBar7 / (cBar7 + twentyFive7)))

        val a1Prime = (1.0 + g) * a1
        val a2Prime = (1.0 + g) * a2
        val c1Prime = sqrt(a1Prime * a1Prime + b1 * b1)
        val c2Prime = sqrt(a2Prime * a2Prime + b2 * b2)

        val h1Prime = huePrimeDeg(b1, a1Prime)
        val h2Prime = huePrimeDeg(b2, a2Prime)

        val deltaLPrime = l2 - l1
        val deltaCPrime = c2Prime - c1Prime

        val deltahPrime = when {
            c1Prime * c2Prime == 0.0 -> 0.0
            abs(h2Prime - h1Prime) <= 180.0 -> h2Prime - h1Prime
            (h2Prime - h1Prime) > 180.0 -> (h2Prime - h1Prime) - 360.0
            else -> (h2Prime - h1Prime) + 360.0
        }
        val deltaHPrime = 2.0 * sqrt(c1Prime * c2Prime) * sin(Math.toRadians(deltahPrime * 0.5))

        val lBarPrime = 0.5 * (l1 + l2)
        val cBarPrime = 0.5 * (c1Prime + c2Prime)
        val hBarPrime = when {
            c1Prime * c2Prime == 0.0 -> h1Prime + h2Prime
            abs(h1Prime - h2Prime) <= 180.0 -> 0.5 * (h1Prime + h2Prime)
            (h1Prime + h2Prime) < 360.0 -> 0.5 * (h1Prime + h2Prime + 360.0)
            else -> 0.5 * (h1Prime + h2Prime - 360.0)
        }

        val t = 1.0 -
            0.17 * cos(Math.toRadians(hBarPrime - 30.0)) +
            0.24 * cos(Math.toRadians(2.0 * hBarPrime)) +
            0.32 * cos(Math.toRadians(3.0 * hBarPrime + 6.0)) -
            0.20 * cos(Math.toRadians(4.0 * hBarPrime - 63.0))

        val deltaTheta = 30.0 * exp(-((hBarPrime - 275.0) / 25.0).pow(2))
        val cBarPrime7 = cBarPrime.pow(7)
        val rC = 2.0 * sqrt(cBarPrime7 / (cBarPrime7 + twentyFive7))
        val lBarMinus50Sq = (lBarPrime - 50.0) * (lBarPrime - 50.0)
        val sL = 1.0 + (0.015 * lBarMinus50Sq) / sqrt(20.0 + lBarMinus50Sq)
        val sC = 1.0 + 0.045 * cBarPrime
        val sH = 1.0 + 0.015 * cBarPrime * t
        val rT = -sin(Math.toRadians(2.0 * deltaTheta)) * rC

        val lTerm = deltaLPrime / sL
        val cTerm = deltaCPrime / sC
        val hTerm = deltaHPrime / sH
        return sqrt(lTerm * lTerm + cTerm * cTerm + hTerm * hTerm + rT * cTerm * hTerm).toFloat()
    }

    private fun huePrimeDeg(b: Double, aPrime: Double): Double {
        if (b == 0.0 && aPrime == 0.0) return 0.0
        val deg = atan2(b, aPrime) * 180.0 / PI
        return if (deg >= 0.0) deg else deg + 360.0
    }

    /**
     * Mild chromaticity shift estimate (da, db) in CIE Lab to compensate warm night-light /
     * eye-comfort display tints across the entire board. Strictly capped so real hues remain intact.
     */
    fun estimateWhiteBalanceLabShift(
        samples: List<HsvColor>,
        wbStrength: Float = 0.45f
    ): Pair<Float, Float> {
        if (samples.size < 12) return 0f to 0f
        val brightNeutrals = ArrayList<LabColor>()
        var sumA = 0f
        var sumB = 0f
        var validCount = 0
        for (s in samples) {
            if (s.v < 0.25f) continue
            val lab = hsvToLab(s)
            sumA += lab.a
            sumB += lab.b
            validCount++
            if (s.s <= 0.26f && s.v >= 0.70f) {
                brightNeutrals += lab
            }
        }
        val rawA: Float
        val rawB: Float
        when {
            brightNeutrals.size >= 3 -> {
                rawA = brightNeutrals.map { it.a }.average().toFloat()
                rawB = brightNeutrals.map { it.b }.average().toFloat()
            }
            validCount >= 18 -> {
                // Gray-world soft bias only when a pronounced systematic warm/cool tint is present
                val avgA = sumA / validCount
                val avgB = sumB / validCount
                rawA = if (abs(avgA) > 10f) avgA * 0.35f else 0f
                rawB = if (abs(avgB) > 12f) avgB * 0.35f else 0f
            }
            else -> return 0f to 0f
        }
        val corrA = (rawA * wbStrength).coerceIn(-12f, 12f)
        val corrB = (rawB * wbStrength).coerceIn(-18f, 18f)
        return corrA to corrB
    }

    /**
     * Drift-bounded adaptive palette clustering in CIE Lab for the active 5/6/7-color palette,
     * seeded exclusively from the active profile's prototypes (NORMAL or ASSIST).
     */
    fun adaptLabPrototypes(
        samples: List<HsvColor>,
        activePalette: List<PieceColor>,
        basePrototypes: Map<PieceColor, HsvColor>,
        wbShiftLab: Pair<Float, Float> = 0f to 0f,
        maxDriftLab: Float = 22f
    ): Map<PieceColor, LabColor> {
        val anchorLabs = activePalette.associateWith { color ->
            hsvToLab(basePrototypes[color] ?: DEFAULT_NORMAL_PROTOTYPES[color] ?: FALLBACK_ZERO_HSV)
        }
        if (samples.size < 16 || activePalette.size < 4) return anchorLabs

        val sampleLabs = samples.mapNotNull { hsv ->
            if (hsv.v < 0.22f) null else {
                val raw = hsvToLab(hsv)
                LabColor(raw.l, raw.a - wbShiftLab.first, raw.b - wbShiftLab.second)
            }
        }
        if (sampleLabs.size < 12) return anchorLabs

        val centers = anchorLabs.toMutableMap()
        repeat(3) {
            val sumsL = HashMap<PieceColor, Float>(activePalette.size)
            val sumsA = HashMap<PieceColor, Float>(activePalette.size)
            val sumsB = HashMap<PieceColor, Float>(activePalette.size)
            val counts = HashMap<PieceColor, Int>(activePalette.size)

            for (pt in sampleLabs) {
                var bestColor: PieceColor? = null
                var bestDist = Float.MAX_VALUE
                var secondDist = Float.MAX_VALUE
                for (color in activePalette) {
                    val c = centers.getValue(color)
                    val d = deltaE2000(pt, c)
                    if (d < bestDist) {
                        secondDist = bestDist
                        bestDist = d
                        bestColor = color
                    } else if (d < secondDist) {
                        secondDist = d
                    }
                }
                if (bestColor != null && bestDist <= 34f && (secondDist - bestDist) >= 4.0f) {
                    sumsL[bestColor] = (sumsL[bestColor] ?: 0f) + pt.l
                    sumsA[bestColor] = (sumsA[bestColor] ?: 0f) + pt.a
                    sumsB[bestColor] = (sumsB[bestColor] ?: 0f) + pt.b
                    counts[bestColor] = (counts[bestColor] ?: 0) + 1
                }
            }

            for (color in activePalette) {
                val n = counts[color] ?: 0
                if (n < 3) continue
                val anchor = anchorLabs.getValue(color)
                val meanL = sumsL.getValue(color) / n
                val meanA = sumsA.getValue(color) / n
                val meanB = sumsB.getValue(color) / n
                // Blend gently toward cluster mean while bounding drift from profile anchor
                val blend = (n.toFloat() / 8f).coerceIn(0.25f, 0.55f)
                var nextL = anchor.l * (1f - blend) + meanL * blend
                var nextA = anchor.a * (1f - blend) + meanA * blend
                var nextB = anchor.b * (1f - blend) + meanB * blend
                val drift = deltaE76(LabColor(nextL, nextA, nextB), anchor)
                if (drift > maxDriftLab && drift > 1e-4f) {
                    val scale = maxDriftLab / drift
                    nextL = anchor.l + (nextL - anchor.l) * scale
                    nextA = anchor.a + (nextA - anchor.a) * scale
                    nextB = anchor.b + (nextB - anchor.b) * scale
                }
                val candidate = LabColor(nextL, nextA, nextB)
                // Guard against collapsing two chromatic clusters together in CIEDE2000 space
                val tooClose = activePalette.any { other ->
                    other != color && other != PieceColor.WHITE && color != PieceColor.WHITE &&
                        deltaE2000(candidate, centers.getValue(other)) < 14f
                }
                if (!tooClose) {
                    centers[color] = candidate
                }
            }
        }
        return centers
    }

    fun classify(
        hsv: HsvColor,
        activePalette: List<PieceColor>,
        prototypes: Map<PieceColor, HsvColor>,
        confidenceThreshold: Float = 0.72f,
        brightnessScale: Float = 1f,
        labPrototypes: Map<PieceColor, LabColor>? = null,
        wbShiftLab: Pair<Float, Float>? = null,
        colorVarianceScales: Map<PieceColor, Float>? = null
    ): ColorClassification = classifyWithBelief(
        hsv = hsv,
        activePalette = activePalette,
        prototypes = prototypes,
        confidenceThreshold = confidenceThreshold,
        brightnessScale = brightnessScale,
        labPrototypes = labPrototypes,
        wbShiftLab = wbShiftLab,
        colorVarianceScales = colorVarianceScales
    ).toColorClassification()

    /**
     * Full classification with CIEDE2000 + weighted HSV, per-color variance scaling,
     * palette-collapse penalty, and temperature-scaled Top-2 CellBelief probabilities.
     */
    fun classifyWithBelief(
        hsv: HsvColor,
        activePalette: List<PieceColor>,
        prototypes: Map<PieceColor, HsvColor>,
        confidenceThreshold: Float = 0.72f,
        brightnessScale: Float = 1f,
        labPrototypes: Map<PieceColor, LabColor>? = null,
        wbShiftLab: Pair<Float, Float>? = null,
        colorVarianceScales: Map<PieceColor, Float>? = null
    ): ColorClassificationResult {
        val adjustedV = (hsv.v * brightnessScale).coerceIn(0f, 1f)
        val norm = HsvColor(hsv.h, hsv.s, adjustedV)

        if (norm.v < 0.20f) {
            return ColorClassificationResult(null, 0f, 0f, norm, CellBelief())
        }

        val sampleLab = if (labPrototypes != null) {
            val raw = hsvToLab(norm)
            val da = wbShiftLab?.first ?: 0f
            val db = wbShiftLab?.second ?: 0f
            LabColor(raw.l, raw.a - da, raw.b - db)
        } else null

        // Palette-collapse guard: detect when any chromatic prototype pair sits dangerously close in ΔE00
        var minPairwiseDe00 = Float.MAX_VALUE
        if (labPrototypes != null && activePalette.size >= 2) {
            for (i in activePalette.indices) {
                val c1 = activePalette[i]
                if (c1 == PieceColor.WHITE) continue
                val l1 = labPrototypes[c1] ?: continue
                for (j in i + 1 until activePalette.size) {
                    val c2 = activePalette[j]
                    if (c2 == PieceColor.WHITE) continue
                    val l2 = labPrototypes[c2] ?: continue
                    val d = deltaE2000(l1, l2)
                    if (d < minPairwiseDe00) minPairwiseDe00 = d
                }
            }
        }
        val collapsePenalty = if (minPairwiseDe00 < 14f) ((14f - minPairwiseDe00) / 14f * 0.22f).coerceIn(0f, 0.22f) else 0f

        val dists = FloatArray(activePalette.size)
        var bestColor: PieceColor? = null
        var bestDist = Float.MAX_VALUE
        var secondColor: PieceColor? = null
        var secondDist = Float.MAX_VALUE

        for (i in activePalette.indices) {
            val color = activePalette[i]
            val proto = prototypes[color] ?: DEFAULT_NORMAL_PROTOTYPES[color] ?: FALLBACK_ZERO_HSV
            val hsvDist = weightedDistance(norm, color, proto)
            val rawDist = if (sampleLab != null && labPrototypes != null) {
                val protoLab = labPrototypes[color] ?: hsvToLab(proto)
                val de00 = deltaE2000(sampleLab, protoLab)
                val labNorm = (de00 / 72f).coerceIn(0f, 1.5f)
                val labWeight = if (color == PieceColor.WHITE) 0.48f else 0.40f
                (hsvDist * (1f - labWeight) + labNorm * labWeight).coerceIn(0f, 1.5f)
            } else {
                hsvDist
            }
            val varScale = colorVarianceScales?.get(color)?.coerceIn(0.75f, 1.45f) ?: 1f
            val dist = (rawDist / varScale).coerceIn(0f, 1.5f)
            dists[i] = dist
            if (dist < bestDist) {
                secondDist = bestDist
                secondColor = bestColor
                bestDist = dist
                bestColor = color
            } else if (dist < secondDist) {
                secondDist = dist
                secondColor = color
            }
        }
        if (bestColor == null) return ColorClassificationResult(null, 0f, 0f, norm, CellBelief())
        val second = if (secondDist == Float.MAX_VALUE) 1f else secondDist

        // Temperature-scaled softmax over negative distances for well-calibrated Top-2 belief
        val invTemp = 6.5
        var sumExp = 0.0
        var topExp = 0.0
        var secondExp = 0.0
        for (i in activePalette.indices) {
            val e = exp(-(dists[i] - bestDist) * invTemp)
            sumExp += e
            val col = activePalette[i]
            if (col == bestColor) topExp = e
            else if (col == secondColor) secondExp = e
        }
        val topProb = if (sumExp > 1e-9) (topExp / sumExp).toFloat().coerceIn(0f, 1f) else 1f
        val runnerUpProb = if (sumExp > 1e-9 && secondColor != null) (secondExp / sumExp).toFloat().coerceIn(0f, 1f) else 0f
        val belief = CellBelief(
            topColor = bestColor,
            topProb = topProb,
            runnerUpColor = secondColor,
            runnerUpProb = runnerUpProb
        )

        val rawConfidence = (1f - bestDist).coerceIn(0f, 1f)
        val margin = (second - bestDist).coerceIn(0f, 1f)
        val blendedConf = ((rawConfidence * 0.78f + (margin * 3.0f).coerceIn(0f, 1f) * 0.22f) - collapsePenalty).coerceIn(0f, 1f)

        val effectiveThreshold = if (margin >= 0.16f) (confidenceThreshold - 0.12f).coerceAtLeast(0.56f) else confidenceThreshold

        return if (blendedConf >= effectiveThreshold) {
            ColorClassificationResult(bestColor, blendedConf, margin, norm, belief, collapsePenalty)
        } else {
            ColorClassificationResult(null, blendedConf, margin, norm, belief, collapsePenalty)
        }
    }

    private val FALLBACK_ZERO_HSV = HsvColor(0f, 0f, 0f)

    private fun weightedDistance(sample: HsvColor, color: PieceColor, proto: HsvColor): Float {
        return if (color == PieceColor.WHITE) {
            // WHITE is defined by low saturation & high value rather than hue
            val sDiff = abs(sample.s - proto.s)
            val vDiff = abs(sample.v - proto.v)
            (sDiff * 1.45f + vDiff * 0.90f).coerceIn(0f, 1.5f)
        } else {
            // Reject neutral grays/whites from matching vivid chromatic pieces;
            // keep value weight gentle so darker crimson red & shaded cells classify reliably
            val hDiff = circularHueDist(sample.h, proto.h) / 180f
            val sDiff = abs(sample.s - proto.s)
            val vDiff = abs(sample.v - proto.v)
            val neutralPenalty = if (sample.s < 0.16f) 0.55f else 0f
            (hDiff * 2.00f + sDiff * 0.40f + vDiff * 0.10f + neutralPenalty).coerceIn(0f, 1.5f)
        }
    }

    /**
     * Whole-board assignment margin comparing Normal vs Assist prototypes.
     * Callers apply 2-frame hysteresis before flipping profile mid-match.
     */
    fun chooseProfileForSamples(
        samples: List<HsvColor>,
        activePalette: List<PieceColor>,
        normalPrototypes: Map<PieceColor, HsvColor>,
        assistPrototypes: Map<PieceColor, HsvColor>,
        userOption: ColorBlindAssistOption,
        currentProfile: ColorProfileKind
    ): Pair<ColorProfileKind, Float> {
        when (userOption) {
            ColorBlindAssistOption.ON -> return ColorProfileKind.ASSIST to 1f
            ColorBlindAssistOption.OFF -> return ColorProfileKind.NORMAL to 1f
            ColorBlindAssistOption.AUTO -> Unit
        }
        if (samples.size < 20) return currentProfile to 0f
        val normalScore = samples.map { classify(it, activePalette, normalPrototypes, 0f).confidence }.average().toFloat()
        val assistScore = samples.map { classify(it, activePalette, assistPrototypes, 0f).confidence }.average().toFloat()
        val diff = assistScore - normalScore
        val chosen = when {
            diff > 0.085f -> ColorProfileKind.ASSIST
            diff < -0.085f -> ColorProfileKind.NORMAL
            else -> currentProfile
        }
        return chosen to abs(diff)
    }

    fun medianHsv(pixels: List<Int>): HsvColor {
        if (pixels.isEmpty()) return HsvColor(0f, 0f, 0f)
        val arr = IntArray(pixels.size)
        for (i in pixels.indices) arr[i] = pixels[i]
        return medianHsv(arr, arr.size)
    }

    /**
     * Shadow- & highlight-resistant median HSV using reusable primitive scratch arrays
     * to avoid per-pixel HsvColor allocations inside BoardSampler.
     */
    fun medianHsv(
        pixels: IntArray,
        count: Int,
        scratchH: FloatArray = FloatArray(maxOf(count, 1)),
        scratchS: FloatArray = FloatArray(maxOf(count, 1)),
        scratchV: FloatArray = FloatArray(maxOf(count, 1)),
        scratchRel: FloatArray = FloatArray(maxOf(count, 1))
    ): HsvColor {
        if (count <= 0) return HsvColor(0f, 0f, 0f)
        var filteredCount = 0
        var vividCount = 0
        for (i in 0 until count) {
            val argb = pixels[i]
            val r = ((argb shr 16) and 0xFF) / 255f
            val g = ((argb shr 8) and 0xFF) / 255f
            val b = (argb and 0xFF) / 255f
            val maxC = max(r, max(g, b))
            if (maxC < 0.20f) continue
            val minC = min(r, min(g, b))
            val delta = maxC - minC
            val h = when {
                delta < 1e-4f -> 0f
                maxC == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
                maxC == g -> 60f * ((b - r) / delta + 2f)
                else -> 60f * ((r - g) / delta + 4f)
            }
            val s = delta / maxC
            scratchH[filteredCount] = h
            scratchS[filteredCount] = s
            scratchV[filteredCount] = maxC
            filteredCount++
            if (s >= 0.24f && maxC >= 0.26f) vividCount++
        }
        if (filteredCount == 0) {
            return averageHsv(pixels, count)
        }
        var poolCount = filteredCount
        if (filteredCount >= 4 && vividCount >= 3 && vividCount * 4 >= filteredCount) {
            var w = 0
            for (i in 0 until filteredCount) {
                if (scratchS[i] >= 0.24f && scratchV[i] >= 0.26f) {
                    scratchH[w] = scratchH[i]
                    scratchS[w] = scratchS[i]
                    scratchV[w] = scratchV[i]
                    w++
                }
            }
            poolCount = w
        }

        // Compute rough circular mean BEFORE sorting scratchS/scratchV (note scratchH holds hue in 0 until poolCount)
        var sinSum = 0.0
        var cosSum = 0.0
        for (i in 0 until poolCount) {
            val rad = Math.toRadians(scratchH[i].toDouble())
            sinSum += kotlin.math.sin(rad)
            cosSum += kotlin.math.cos(rad)
        }
        val roughH = ((Math.toDegrees(kotlin.math.atan2(sinSum, cosSum)).toFloat()) + 360f) % 360f
        for (i in 0 until poolCount) {
            var d = scratchH[i] - roughH
            while (d > 180f) d -= 360f
            while (d < -180f) d += 360f
            scratchRel[i] = d
        }

        insertionSortPrefix(scratchS, poolCount)
        insertionSortPrefix(scratchV, poolCount)
        insertionSortPrefix(scratchRel, poolCount)
        val mid = poolCount / 2
        val medS = scratchS[mid]
        val medV = scratchV[mid]
        val medH = (roughH + scratchRel[mid] + 360f) % 360f
        return HsvColor(medH, medS, medV)
    }

    /**
     * Weiszfeld geometric median in RGB space (outlier-immune against single-pixel sparkles/edges),
     * filtering out dark shadow pixels and returning the resulting HSV color.
     */
    fun geometricMedianHsv(
        pixels: IntArray,
        count: Int,
        iterations: Int = 5
    ): HsvColor {
        if (count <= 0) return HsvColor(0f, 0f, 0f)
        val rs = FloatArray(count)
        val gs = FloatArray(count)
        val bs = FloatArray(count)
        var valid = 0
        var vivid = 0
        for (i in 0 until count) {
            val argb = pixels[i]
            val r = ((argb shr 16) and 0xFF) / 255f
            val g = ((argb shr 8) and 0xFF) / 255f
            val b = (argb and 0xFF) / 255f
            val v = max(r, max(g, b))
            if (v < 0.20f) continue
            val delta = v - min(r, min(g, b))
            val s = delta / v
            rs[valid] = r
            gs[valid] = g
            bs[valid] = b
            valid++
            if (s >= 0.24f && v >= 0.26f) vivid++
        }
        if (valid == 0) return averageHsv(pixels, count)

        // Prefer vivid chromatic core when >=25% of valid patch pixels are chromatic (rejects specular white highlights)
        var poolLen = valid
        if (valid >= 4 && vivid >= 3 && vivid * 4 >= valid) {
            var w = 0
            for (i in 0 until valid) {
                val r = rs[i]
                val g = gs[i]
                val b = bs[i]
                val v = max(r, max(g, b))
                val s = (v - min(r, min(g, b))) / v.coerceAtLeast(1e-4f)
                if (s >= 0.24f && v >= 0.26f) {
                    rs[w] = r
                    gs[w] = g
                    bs[w] = b
                    w++
                }
            }
            poolLen = w
        }

        // Initialize Weiszfeld estimator at coordinate mean
        var mx = 0.0
        var my = 0.0
        var mz = 0.0
        for (i in 0 until poolLen) {
            mx += rs[i]
            my += gs[i]
            mz += bs[i]
        }
        mx /= poolLen
        my /= poolLen
        mz /= poolLen

        repeat(iterations.coerceIn(1, 10)) {
            var numX = 0.0
            var numY = 0.0
            var numZ = 0.0
            var wSum = 0.0
            for (i in 0 until poolLen) {
                val dx = rs[i] - mx
                val dy = gs[i] - my
                val dz = bs[i] - mz
                val dist = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(1e-5)
                val weight = 1.0 / dist
                numX += rs[i] * weight
                numY += gs[i] * weight
                numZ += bs[i] * weight
                wSum += weight
            }
            if (wSum > 1e-9) {
                mx = numX / wSum
                my = numY / wSum
                mz = numZ / wSum
            }
        }
        val mr = mx.toFloat().coerceIn(0f, 1f)
        val mg = my.toFloat().coerceIn(0f, 1f)
        val mb = mz.toFloat().coerceIn(0f, 1f)
        val maxC = max(mr, max(mg, mb))
        val minC = min(mr, min(mg, mb))
        val delta = maxC - minC
        val h = when {
            delta < 1e-4f -> 0f
            maxC == mr -> (60f * (((mg - mb) / delta) % 6f) + 360f) % 360f
            maxC == mg -> 60f * ((mb - mr) / delta + 2f)
            else -> 60f * ((mr - mg) / delta + 4f)
        }
        val s = if (maxC < 1e-4f) 0f else delta / maxC
        return HsvColor(h, s, maxC)
    }

    private fun insertionSortPrefix(arr: FloatArray, len: Int) {
        for (i in 1 until len) {
            val key = arr[i]
            var j = i - 1
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j]
                j--
            }
            arr[j + 1] = key
        }
    }

    fun averageHsv(pixels: List<Int>): HsvColor {
        if (pixels.isEmpty()) return HsvColor(0f, 0f, 0f)
        val arr = IntArray(pixels.size)
        for (i in pixels.indices) arr[i] = pixels[i]
        return averageHsv(arr, arr.size)
    }

    private fun averageHsv(pixels: IntArray, len: Int): HsvColor {
        if (len <= 0) return HsvColor(0f, 0f, 0f)
        var sinSum = 0.0
        var cosSum = 0.0
        var sSum = 0.0
        var vSum = 0.0
        var count = 0
        for (i in 0 until len) {
            val argb = pixels[i]
            val r = ((argb shr 16) and 0xFF) / 255f
            val g = ((argb shr 8) and 0xFF) / 255f
            val b = (argb and 0xFF) / 255f
            val maxC = max(r, max(g, b))
            if (maxC < 0.18f) continue
            val minC = min(r, min(g, b))
            val delta = maxC - minC
            val h = when {
                delta < 1e-4f -> 0f
                maxC == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
                maxC == g -> 60f * ((b - r) / delta + 2f)
                else -> 60f * ((r - g) / delta + 4f)
            }
            val s = delta / maxC
            val rad = Math.toRadians(h.toDouble())
            sinSum += kotlin.math.sin(rad)
            cosSum += kotlin.math.cos(rad)
            sSum += s
            vSum += maxC
            count++
        }
        if (count == 0) return HsvColor(0f, 0f, 0f)
        val avgH = ((Math.toDegrees(kotlin.math.atan2(sinSum / count, cosSum / count)).toFloat()) + 360f) % 360f
        return HsvColor(avgH, (sSum / count).toFloat(), (vSum / count).toFloat())
    }
}
