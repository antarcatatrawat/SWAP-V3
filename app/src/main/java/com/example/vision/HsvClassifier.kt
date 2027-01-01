package com.example.vision

import com.example.model.ColorBlindAssistOption
import com.example.model.PieceColor
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Pure Kotlin RGB->HSV + CIE Lab (Delta-E76) classifier supporting dual profiles
 * (Normal vs Color Blind Assist), weighted circular HSV + perceptual Lab distance,
 * gentle per-frame white-balance compensation, adaptive 5/6/7-color clustering,
 * and whole-board margin hysteresis.
 */
data class HsvColor(val h: Float, val s: Float, val v: Float)

data class LabColor(val l: Float, val a: Float, val b: Float)

data class ColorClassification(
    val color: PieceColor?,
    val confidence: Float,
    val secondMargin: Float,
    val hsv: HsvColor
)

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

    fun deltaE76(c1: LabColor, c2: LabColor): Float {
        val dl = c1.l - c2.l
        val da = c1.a - c2.a
        val db = c1.b - c2.b
        return sqrt(dl * dl + da * da + db * db)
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
                    val d = deltaE76(pt, c)
                    if (d < bestDist) {
                        secondDist = bestDist
                        bestDist = d
                        bestColor = color
                    } else if (d < secondDist) {
                        secondDist = d
                    }
                }
                if (bestColor != null && bestDist <= 42f && (secondDist - bestDist) >= 5.5f) {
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
                // Guard against collapsing two chromatic clusters together
                val tooClose = activePalette.any { other ->
                    other != color && other != PieceColor.WHITE && color != PieceColor.WHITE &&
                        deltaE76(candidate, centers.getValue(other)) < 18f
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
        wbShiftLab: Pair<Float, Float>? = null
    ): ColorClassification {
        val adjustedV = (hsv.v * brightnessScale).coerceIn(0f, 1f)
        val norm = HsvColor(hsv.h, hsv.s, adjustedV)

        // Reject very dark empty frames / shadows
        if (norm.v < 0.20f) {
            return ColorClassification(null, 0f, 0f, norm)
        }

        val sampleLab = if (labPrototypes != null) {
            val raw = hsvToLab(norm)
            val da = wbShiftLab?.first ?: 0f
            val db = wbShiftLab?.second ?: 0f
            LabColor(raw.l, raw.a - da, raw.b - db)
        } else null

        var bestColor: PieceColor? = null
        var bestDist = Float.MAX_VALUE
        var secondDist = Float.MAX_VALUE
        for (i in activePalette.indices) {
            val color = activePalette[i]
            val proto = prototypes[color] ?: DEFAULT_NORMAL_PROTOTYPES[color] ?: FALLBACK_ZERO_HSV
            val hsvDist = weightedDistance(norm, color, proto)
            val dist = if (sampleLab != null && labPrototypes != null) {
                val protoLab = labPrototypes[color] ?: hsvToLab(proto)
                val labNorm = (deltaE76(sampleLab, protoLab) / 110f).coerceIn(0f, 1.5f)
                // Combine perceptual Lab Delta-E with circular HSV distance for warm/night-light resilience
                val labWeight = if (color == PieceColor.WHITE) 0.45f else 0.35f
                (hsvDist * (1f - labWeight) + labNorm * labWeight).coerceIn(0f, 1.5f)
            } else {
                hsvDist
            }
            if (dist < bestDist) {
                secondDist = bestDist
                bestDist = dist
                bestColor = color
            } else if (dist < secondDist) {
                secondDist = dist
            }
        }
        if (bestColor == null) return ColorClassification(null, 0f, 0f, norm)
        val second = if (secondDist == Float.MAX_VALUE) 1f else secondDist

        val rawConfidence = (1f - bestDist).coerceIn(0f, 1f)
        val margin = (second - bestDist).coerceIn(0f, 1f)
        val blendedConf = (rawConfidence * 0.78f + (margin * 3.0f).coerceIn(0f, 1f) * 0.22f).coerceIn(0f, 1f)

        // Tiered threshold: if top candidate has a clear margin from 2nd best, allow lower threshold down to 0.56f
        val effectiveThreshold = if (margin >= 0.16f) (confidenceThreshold - 0.12f).coerceAtLeast(0.56f) else confidenceThreshold

        return if (blendedConf >= effectiveThreshold) {
            ColorClassification(bestColor, blendedConf, margin, norm)
        } else {
            ColorClassification(null, blendedConf, margin, norm)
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
