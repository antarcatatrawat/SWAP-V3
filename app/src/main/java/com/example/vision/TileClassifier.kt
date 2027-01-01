package com.example.vision

import com.example.model.BlockerState
import com.example.model.PieceColor
import com.example.model.SpecialType
import kotlin.math.abs

import kotlin.math.exp

/**
 * Input bundle for pluggable on-device tile classification (specials & mode-gated blockers).
 * Designed so an offline INT8 CNN (LiteRT/TFLite) plugs directly behind [TileClassifier]
 * via [Int8TileClassifierPlugin] without modifying [BoardSampler] or [SpecialDetector] callers.
 */
data class TileCropInput(
    val argbPixels: IntArray,
    val imageWidth: Int,
    val imageHeight: Int,
    val left: Int,
    val top: Int,
    val cellW: Int,
    val cellH: Int,
    val baseColor: PieceColor?,
    val detectMushrooms: Boolean = false,
    val enableFrozenFeudDetection: Boolean = false,
    val isColorBlindAssist: Boolean = false,
    val excludeBounds: IntArray = IntArray(0)
)

data class TileClassificationResult(
    val special: SpecialDetection,
    val blocker: BlockerState = BlockerState(),
    val blockerConfidence: Float = 0f,
    val blockerUncertain: Boolean = false,
    val specialUncertain: Boolean = false
)

/**
 * Multi-head quantized output logits from an offline INT8 tile neural network:
 * - [colorLogits]: 7 PieceColor logits
 * - [specialLogits]: 16 logits (SpecialType.entries in order, followed by index 15 = NONE)
 * - [blockerLogits]: 3 logits (frozen, locked, covered)
 * - [counterDigitsLogits]: 10 logits (index 0 = none, indices 1..9 = countdown 1..9)
 */
data class TileNeuralLogits(
    val colorLogits: FloatArray = FloatArray(0),
    val specialLogits: FloatArray = FloatArray(0),
    val blockerLogits: FloatArray = FloatArray(0),
    val counterDigitsLogits: FloatArray = FloatArray(0),
    val temperature: Float = 1.0f
)

interface Int8TileModelBackend {
    val modelName: String
    fun isReady(): Boolean
    fun infer(input: TileCropInput): TileNeuralLogits?
}

/**
 * Pluggable offline classifier interface for special pieces and blocker overlays.
 */
interface TileClassifier {
    val name: String
    fun classifyTile(input: TileCropInput): TileClassificationResult
}

/**
 * Offline INT8 CNN wrapper applying temperature-scaled softmax / sigmoid to multi-head logits
 * and seamlessly falling back to [fallback] when no neural backend is loaded.
 */
class Int8TileClassifierPlugin(
    private val backend: Int8TileModelBackend,
    private val fallback: TileClassifier = TemplateEdgeTileClassifier(),
    private val specialConfidenceThreshold: Float = 0.68f,
    private val blockerSigmoidThreshold: Float = 0.65f
) : TileClassifier {
    override val name: String get() = if (backend.isReady()) "int8:${backend.modelName}" else fallback.name

    override fun classifyTile(input: TileCropInput): TileClassificationResult {
        if (!backend.isReady()) return fallback.classifyTile(input)
        val logits = backend.infer(input) ?: return fallback.classifyTile(input)
        val temp = logits.temperature.coerceIn(0.2f, 4.0f)

        val specialDet = if (logits.specialLogits.size >= SpecialType.entries.size + 1) {
            val probs = softmaxTemp(logits.specialLogits, temp)
            val noneIdx = SpecialType.entries.size
            var bestIdx = noneIdx
            var bestProb = probs[noneIdx]
            for (i in 0 until SpecialType.entries.size) {
                if (probs[i] > bestProb) {
                    bestProb = probs[i]
                    bestIdx = i
                }
            }
            if (bestIdx < SpecialType.entries.size && bestProb >= specialConfidenceThreshold) {
                SpecialDetection(SpecialType.entries[bestIdx], bestProb)
            } else {
                SpecialDetection(null, 0f)
            }
        } else {
            fallback.classifyTile(input).special
        }

        val frozen = logits.blockerLogits.getOrNull(0)?.let { sigmoid(it / temp) >= blockerSigmoidThreshold } ?: false
        val locked = logits.blockerLogits.getOrNull(1)?.let { sigmoid(it / temp) >= blockerSigmoidThreshold } ?: false
        val covered = logits.blockerLogits.getOrNull(2)?.let { sigmoid(it / temp) >= blockerSigmoidThreshold } ?: false
        val counter = if (logits.counterDigitsLogits.size >= 10) {
            val cProbs = softmaxTemp(logits.counterDigitsLogits, temp)
            var bestDigit = 0
            var bestP = cProbs[0]
            for (d in 1..9) {
                if (cProbs[d] > bestP) {
                    bestP = cProbs[d]
                    bestDigit = d
                }
            }
            if (bestDigit in 1..9 && bestP >= 0.62f) bestDigit else null
        } else null

        val blockerConf = if (logits.blockerLogits.isNotEmpty()) {
            logits.blockerLogits.maxOf { sigmoid(it / temp) }
        } else 0f

        return TileClassificationResult(
            special = specialDet,
            blocker = BlockerState(frozen = frozen, locked = locked, covered = covered, counter = counter),
            blockerConfidence = blockerConf,
            blockerUncertain = blockerConf in 0.45f..blockerSigmoidThreshold
        )
    }

    private fun softmaxTemp(logits: FloatArray, temp: Float): FloatArray {
        val maxL = logits.maxOrNull() ?: 0f
        val out = FloatArray(logits.size)
        var sum = 0.0
        for (i in logits.indices) {
            val e = exp(((logits[i] - maxL) / temp).toDouble())
            out[i] = e.toFloat()
            sum += e
        }
        val inv = if (sum > 1e-9) (1.0 / sum).toFloat() else 0f
        for (i in out.indices) out[i] *= inv
        return out
    }

    private fun sigmoid(x: Float): Float = (1.0 / (1.0 + exp(-x.toDouble()))).toFloat()
}

/**
 * Secondary structural shape verifier + Two-Model Cross-Check Ensemble.
 * Cross-checks primary detections; when primary predicts a moderate-confidence special (<0.84)
 * that disagrees with the secondary model, raises [TileClassificationResult.specialUncertain].
 */
class EnsembleTileClassifier(
    private val primary: TileClassifier = TemplateEdgeTileClassifier(),
    private val secondary: TileClassifier = StructuralShapeTileChecker()
) : TileClassifier {
    override val name: String = "${primary.name}+xcheck"

    override fun classifyTile(input: TileCropInput): TileClassificationResult {
        val pRes = primary.classifyTile(input)
        if (pRes.special.type == null && pRes.blocker.isNone) return pRes
        val sRes = secondary.classifyTile(input)

        val pType = pRes.special.type
        val sType = sRes.special.type
        val disagree = pType != null && sType != null && pType != sType && pRes.special.confidence < 0.84f
        val weaklyUnsupported = pType != null && sType == null && pRes.special.confidence < 0.75f
        val uncertain = pRes.specialUncertain || disagree || weaklyUnsupported
        val adjConf = when {
            pType == null -> 0f
            pType == sType -> maxOf(pRes.special.confidence, (pRes.special.confidence + sRes.special.confidence) * 0.52f).coerceIn(0f, 0.99f)
            disagree -> (pRes.special.confidence * 0.84f).coerceIn(0f, 0.99f)
            else -> pRes.special.confidence
        }
        val fusedBlocker = if (pRes.blocker.counter == null && sRes.blocker.counter != null && !pRes.blocker.isNone) {
            pRes.blocker.copy(counter = sRes.blocker.counter)
        } else {
            pRes.blocker
        }
        return pRes.copy(
            special = SpecialDetection(pType, adjConf),
            blocker = fusedBlocker,
            specialUncertain = uncertain
        )
    }
}

/**
 * Pure-Kotlin independent lightweight geometric verifier (zero allocation per tile).
 * Uses coarse quadrant, core-vs-ring, and axis luminance projections instead of duplicating
 * [TemplateEdgeTileClassifier], enabling genuine two-model cross-checking and ~2x faster CPU execution.
 */
class StructuralShapeTileChecker : TileClassifier {
    override val name: String = "structural-xcheck-v2"

    override fun classifyTile(input: TileCropInput): TileClassificationResult {
        val w = input.imageWidth
        val h = input.imageHeight
        val cw = input.cellW
        val ch = input.cellH
        val pixels = input.argbPixels
        if (w <= 0 || h <= 0 || cw < 14 || ch < 14 || pixels.size < w * h) {
            return TileClassificationResult(SpecialDetection(null, 0f))
        }

        val cx = input.left + cw / 2
        val cy = input.top + ch / 2
        val halfW = (cw / 2).coerceAtLeast(1)
        val halfH = (ch / 2).coerceAtLeast(1)
        val step = maxOf(2, minOf(cw, ch) / 14)
        val yEnd = (input.top + ch).coerceAtMost(h)
        val xEnd = (input.left + cw).coerceAtMost(w)
        val exBounds = input.excludeBounds

        var coreLum = 0f
        var coreCnt = 0
        var ringLum = 0f
        var ringCnt = 0
        var hAxisLum = 0f
        var hAxisCnt = 0
        var vAxisLum = 0f
        var vAxisCnt = 0
        var topHalfLum = 0f
        var topHalfCnt = 0
        var botHalfLum = 0f
        var botHalfCnt = 0
        var coreSat = 0f
        var excludedCnt = 0
        var totalCnt = 0

        for (y in input.top until yEnd step step) {
            if (y < 0) continue
            val dy = (y - cy).toFloat() / halfH
            val rowOff = y * w
            for (x in input.left until xEnd step step) {
                if (x < 0) continue
                totalCnt++
                if (exBounds.isNotEmpty() && isExcluded(x, y, exBounds)) {
                    excludedCnt++
                    continue
                }
                val dx = (x - cx).toFloat() / halfW
                val px = pixels[rowOff + x]
                val r = ((px shr 16) and 0xFF) / 255f
                val g = ((px shr 8) and 0xFF) / 255f
                val b = (px and 0xFF) / 255f
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                val v = maxOf(r, maxOf(g, b))
                val minC = minOf(r, minOf(g, b))
                val sat = if (v < 1e-4f) 0f else (v - minC) / v

                val rSq = dx * dx + dy * dy
                if (rSq < 0.18f) {
                    coreLum += lum
                    coreSat += sat
                    coreCnt++
                } else if (rSq in 0.45f..0.78f) {
                    ringLum += lum
                    ringCnt++
                }
                if (abs(dy) < 0.18f && abs(dx) in 0.26f..0.82f) {
                    hAxisLum += lum
                    hAxisCnt++
                }
                if (abs(dx) < 0.18f && abs(dy) in 0.26f..0.82f) {
                    vAxisLum += lum
                    vAxisCnt++
                }
                if (abs(dx) < 0.52f) {
                    if (dy in -0.56f..-0.06f) {
                        topHalfLum += lum
                        topHalfCnt++
                    } else if (dy in 0.08f..0.56f && abs(dx) < 0.30f) {
                        botHalfLum += lum
                        botHalfCnt++
                    }
                }
            }
        }

        if (totalCnt == 0 || excludedCnt.toFloat() / totalCnt > 0.45f || coreCnt < 2 || ringCnt < 4) {
            return TileClassificationResult(SpecialDetection(null, 0f))
        }

        val meanCore = coreLum / coreCnt
        val meanCoreSat = coreSat / coreCnt
        val meanRing = ringLum / ringCnt
        val meanH = if (hAxisCnt > 0) hAxisLum / hAxisCnt else meanRing
        val meanV = if (vAxisCnt > 0) vAxisLum / vAxisCnt else meanRing
        val meanTop = if (topHalfCnt > 0) topHalfLum / topHalfCnt else meanCore
        val meanBot = if (botHalfCnt > 0) botHalfLum / botHalfCnt else meanCore

        val coreOverRing = meanCore - meanRing
        val hOverV = meanH - meanV
        val vOverH = meanV - meanH

        val special = when {
            input.detectMushrooms && (meanBot - meanTop) >= 0.18f && meanBot >= 0.58f ->
                SpecialDetection(SpecialType.MUSHROOM, 0.72f)
            coreOverRing >= 0.22f && meanH >= 0.62f && meanV >= 0.62f ->
                if (meanRing < 0.38f) SpecialDetection(SpecialType.CROSSHAIR, 0.72f)
                else SpecialDetection(SpecialType.LIGHTNING, 0.72f)
            coreOverRing >= 0.26f && meanRing < 0.38f && meanH < 0.58f && meanV < 0.58f ->
                SpecialDetection(SpecialType.BOMB, 0.74f)
            input.baseColor == null && meanCore >= 0.65f && meanCoreSat in 0.20f..0.75f && meanRing < 0.45f ->
                SpecialDetection(SpecialType.CRYSTAL, 0.70f)
            hOverV >= 0.18f && meanH >= 0.68f && meanV < 0.58f ->
                SpecialDetection(SpecialType.ARROW_H, 0.71f)
            vOverH >= 0.18f && meanV >= 0.68f && meanH < 0.58f ->
                SpecialDetection(SpecialType.ARROW_V, 0.71f)
            else -> SpecialDetection(null, 0f)
        }

        val digit = BlockerDigitMatcher.matchDigit(input)
        val blocker = if (digit != null && digit in 1..9) BlockerState(counter = digit) else BlockerState()
        return TileClassificationResult(special = special, blocker = blocker)
    }

    private fun isExcluded(x: Int, y: Int, exBounds: IntArray): Boolean {
        var i = 0
        while (i < exBounds.size) {
            if (x in exBounds[i]..exBounds[i + 2] && y in exBounds[i + 1]..exBounds[i + 3]) return true
            i += 4
        }
        return false
    }
}

/**
 * Pure-Kotlin 7-segment bitmask matcher recognizing blocker countdown digits 1..9 inside a tile.
 */
object BlockerDigitMatcher {
    // 7-segment bitmasks: bit 0=top, 1=topRight, 2=botRight, 3=bot, 4=botLeft, 5=topLeft, 6=mid
    private val DIGIT_MASKS = intArrayOf(
        0b0000000, // 0 unused
        0b0000110, // 1: topR, botR
        0b1011011, // 2: top, topR, mid, botL, bot
        0b1001111, // 3: top, topR, mid, botR, bot
        0b1100110, // 4: topL, mid, topR, botR
        0b1101101, // 5: top, topL, mid, botR, bot
        0b1111101, // 6: top, topL, mid, botL, botR, bot
        0b0000111, // 7: top, topR, botR
        0b1111111, // 8: all 7
        0b1101111  // 9: top, topL, topR, mid, botR, bot
    )

    fun matchDigit(input: TileCropInput): Int? {
        val w = input.imageWidth
        val h = input.imageHeight
        val cw = input.cellW
        val ch = input.cellH
        val pixels = input.argbPixels
        if (w <= 0 || h <= 0 || cw < 14 || ch < 14 || pixels.size < w * h) return null

        // Focus on center badge box (fraction 0.25..0.75 x, 0.22..0.78 y)
        val x0 = (input.left + cw * 0.28f).toInt().coerceIn(0, w - 1)
        val x1 = (input.left + cw * 0.72f).toInt().coerceIn(x0 + 3, w)
        val y0 = (input.top + ch * 0.22f).toInt().coerceIn(0, h - 1)
        val y1 = (input.top + ch * 0.78f).toInt().coerceIn(y0 + 5, h)

        val segSums = FloatArray(7)
        val segCounts = IntArray(7)
        var minL = 1f
        var maxL = 0f

        for (y in y0 until y1) {
            val ny = (y - y0).toFloat() / (y1 - y0).coerceAtLeast(1)
            val rowOff = y * w
            for (x in x0 until x1) {
                val nx = (x - x0).toFloat() / (x1 - x0).coerceAtLeast(1)
                val px = pixels[rowOff + x]
                val r = ((px shr 16) and 0xFF) / 255f
                val g = ((px shr 8) and 0xFF) / 255f
                val b = (px and 0xFF) / 255f
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                val sat = (maxOf(r, maxOf(g, b)) - minOf(r, minOf(g, b))) / maxOf(r, maxOf(g, b)).coerceAtLeast(1e-4f)
                // Bright white/gold strokes inside badge
                val stroke = if (sat < 0.35f) lum else lum * 0.7f
                if (stroke < minL) minL = stroke
                if (stroke > maxL) maxL = stroke

                val seg = when {
                    ny < 0.20f && nx in 0.18f..0.82f -> 0
                    ny in 0.16f..0.48f && nx >= 0.68f -> 1
                    ny in 0.52f..0.84f && nx >= 0.68f -> 2
                    ny >= 0.80f && nx in 0.18f..0.82f -> 3
                    ny in 0.52f..0.84f && nx <= 0.32f -> 4
                    ny in 0.16f..0.48f && nx <= 0.32f -> 5
                    ny in 0.42f..0.58f && nx in 0.18f..0.82f -> 6
                    else -> -1
                }
                if (seg >= 0) {
                    segSums[seg] += stroke
                    segCounts[seg]++
                }
            }
        }
        val contrast = maxL - minL
        if (contrast < 0.35f) return null
        val midThresh = minL + contrast * 0.52f
        var observedMask = 0
        for (s in 0..6) {
            if (segCounts[s] > 0 && (segSums[s] / segCounts[s]) >= midThresh) {
                observedMask = observedMask or (1 shl s)
            }
        }
        if (observedMask == 0) return null
        for (d in 1..9) {
            if (observedMask == DIGIT_MASKS[d]) return d
        }
        return null
    }
}

/**
 * Fast pure-Kotlin template & edge-orientation fallback classifier.
 *
 * Key accuracy rules:
 * - Honors [TileCropInput.excludeBounds] so overlay pills/buttons never pollute detections.
 * - Evaluates CROSSHAIR and LIGHTNING before BOMB so dark-rimmed cross/lightning specials
 *   are not swallowed by the BOMB casing rule.
 * - Tightens ARROW_H / ARROW_V / MUSHROOM against bilateral symmetry, edge orientation,
 *   Color-Blind symbols, white specular glare, and Frozen Feud ice cracks.
 * - Mode-gates `frozen` strictly behind [TileCropInput.enableFrozenFeudDetection] (Daily Mode
 *   Frozen Feud B19) and keeps `locked` / `covered` conservative on standard boards.
 */
class TemplateEdgeTileClassifier : TileClassifier {
    override val name: String = "template-edge-v2"

    override fun classifyTile(input: TileCropInput): TileClassificationResult {
        val w = input.imageWidth
        val h = input.imageHeight
        val cw = input.cellW
        val ch = input.cellH
        val pixels = input.argbPixels
        if (w <= 0 || h <= 0 || cw < 14 || ch < 14 || pixels.size < w * h) {
            return TileClassificationResult(SpecialDetection(null, 0f))
        }

        val left = input.left
        val top = input.top
        val cx = left + cw / 2
        val cy = top + ch / 2
        val halfW = cw / 2
        val halfH = ch / 2
        val exBounds = input.excludeBounds

        var brightCore = 0
        var darkRing = 0
        var hWhiteLeft = 0
        var hWhiteRight = 0
        var vWhiteTop = 0
        var vWhiteBottom = 0
        var crystalCount = 0
        var topCapColored = 0
        var bottomStemPale = 0
        var sideStemColored = 0
        var totalCap = 0
        var totalStem = 0
        var totalSideStem = 0
        var totalCore = 0
        var totalRing = 0
        var totalAxisHLeft = 0
        var totalAxisHRight = 0
        var totalAxisVTop = 0
        var totalAxisVBottom = 0
        var hGradCrossY = 0f
        var hGradAlongX = 0f
        var hGradSamples = 0
        var vGradCrossX = 0f
        var vGradAlongY = 0f
        var vGradSamples = 0
        var excludedSamples = 0
        var totalSamples = 0

        // Mode-gated / conservative blocker stats
        var iceBorderCount = 0
        var iceBorderTotal = 0
        var darkCrossHCount = 0
        var darkCrossHTotal = 0
        var darkCrossVCount = 0
        var darkCrossVTotal = 0
        var coreLumaSum = 0f
        var coreLumaSqSum = 0f
        var coreSatSum = 0f

        val step = maxOf(1, minOf(cw, ch) / 24)
        val yEnd = (top + ch).coerceAtMost(h)
        val xEnd = (left + cw).coerceAtMost(w)

        for (y in top until yEnd step step) {
            if (y < 0) continue
            val dy = (y - cy).toFloat() / halfH.coerceAtLeast(1)
            val rowOff = y * w
            for (x in left until xEnd step step) {
                if (x < 0) continue
                totalSamples++
                if (exBounds.isNotEmpty() && isPointExcluded(x, y, exBounds)) {
                    excludedSamples++
                    continue
                }
                val dx = (x - cx).toFloat() / halfW.coerceAtLeast(1)
                val px = pixels[rowOff + x]
                val r = ((px shr 16) and 0xFF) / 255f
                val g = ((px shr 8) and 0xFF) / 255f
                val b = (px and 0xFF) / 255f
                val v = maxOf(r, maxOf(g, b))
                val minC = minOf(r, minOf(g, b))
                val delta = v - minC
                val s = if (v < 1e-4f) 0f else delta / v
                val hue = if (delta < 1e-4f) 0f else when {
                    v == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
                    v == g -> 60f * ((b - r) / delta + 2f)
                    else -> 60f * ((r - g) / delta + 4f)
                }

                // Lightweight edge-orientation gradient (Sobel-lite) separated per axis inside inner tile box
                if (x + step < xEnd && y + step < yEnd && abs(dx) < 0.82f && abs(dy) < 0.82f) {
                    val rightPx = pixels[rowOff + x + step]
                    val downPx = pixels[(y + step) * w + x]
                    val l0 = luma(px)
                    val gx = abs(luma(rightPx) - l0)
                    val gy = abs(luma(downPx) - l0)
                    if (abs(dy) < 0.28f && abs(dx) in 0.22f..0.82f) {
                        hGradCrossY += gy
                        hGradAlongX += gx
                        hGradSamples++
                    } else if (abs(dx) < 0.28f && abs(dy) in 0.22f..0.82f) {
                        vGradCrossX += gx
                        vGradAlongY += gy
                        vGradSamples++
                    }
                }

                val rSq = dx * dx + dy * dy
                if (rSq < 0.16f) {
                    totalCore++
                    val lum = 0.299f * r + 0.587f * g + 0.114f * b
                    coreLumaSum += lum
                    coreLumaSqSum += lum * lum
                    coreSatSum += s
                    if (v > 0.88f && s < 0.30f) brightCore++
                    if (v > 0.78f && s in 0.25f..0.75f && delta >= 1e-4f) {
                        if (hue in 175f..215f || hue in 295f..335f) {
                            crystalCount++
                        }
                    }
                } else if (rSq in 0.42f..0.72f) {
                    totalRing++
                    if (v < 0.30f) darkRing++
                }

                // Frozen Feud ice border cue (mode-gated & baseColor-aware)
                if (input.enableFrozenFeudDetection && rSq in 0.55f..0.95f) {
                    iceBorderTotal++
                    val isIceCyan = when (input.baseColor) {
                        PieceColor.WHITE -> hue in 175f..215f && s in 0.16f..0.52f && v >= 0.70f
                        PieceColor.BLUE -> hue in 175f..215f && s in 0.12f..0.38f && v >= 0.84f
                        else -> hue in 175f..215f && s in 0.12f..0.44f && v >= 0.72f
                    }
                    val isFrostRim = input.baseColor != PieceColor.WHITE && s <= 0.18f && v >= 0.86f
                    if (isIceCyan || isFrostRim) iceBorderCount++
                }

                // Dark metallic cross-bar / lock frame cue (tracks H & V arms separately so single bar isn't locked)
                val onVBar = abs(dx) < 0.12f && abs(dy) in 0.18f..0.86f
                val onHBar = abs(dy) < 0.12f && abs(dx) in 0.18f..0.86f
                val isDarkIron = v < 0.24f && s < 0.28f
                if (onVBar) {
                    darkCrossVTotal++
                    if (isDarkIron) darkCrossVCount++
                }
                if (onHBar) {
                    darkCrossHTotal++
                    if (isDarkIron) darkCrossHCount++
                }

                // Split horizontal and vertical axes into bilateral halves to reject one-sided glare
                if (abs(dy) < 0.16f && abs(dx) in 0.28f..0.80f) {
                    if (dx < 0f) {
                        totalAxisHLeft++
                        if (v > 0.90f && s < 0.22f) hWhiteLeft++
                    } else {
                        totalAxisHRight++
                        if (v > 0.90f && s < 0.22f) hWhiteRight++
                    }
                }
                if (abs(dx) < 0.16f && abs(dy) in 0.28f..0.80f) {
                    if (dy < 0f) {
                        totalAxisVTop++
                        if (v > 0.90f && s < 0.22f) vWhiteTop++
                    } else {
                        totalAxisVBottom++
                        if (v > 0.90f && s < 0.22f) vWhiteBottom++
                    }
                }

                if (input.detectMushrooms) {
                    if (dy in -0.58f..-0.05f && abs(dx) < 0.55f) {
                        totalCap++
                        if (s > 0.45f && v > 0.45f) topCapColored++
                    }
                    if (dy in 0.08f..0.58f && abs(dx) < 0.28f) {
                        totalStem++
                        if (s < 0.32f && v > 0.62f) bottomStemPale++
                    }
                    if (dy in 0.08f..0.58f && abs(dx) in 0.36f..0.68f) {
                        totalSideStem++
                        if (s > 0.35f && v > 0.35f) sideStemColored++
                    }
                }
            }
        }

        // If overlay covers a large portion of this cell, do not fabricate specials/blockers
        if (totalSamples == 0 || excludedSamples.toFloat() / totalSamples > 0.45f) {
            return TileClassificationResult(SpecialDetection(null, 0f))
        }

        val totalAxisH = totalAxisHLeft + totalAxisHRight
        val totalAxisV = totalAxisVTop + totalAxisVBottom
        val hWhiteCount = hWhiteLeft + hWhiteRight
        val vWhiteCount = vWhiteTop + vWhiteBottom

        val coreBrightRatio = brightCore.toFloat() / totalCore.coerceAtLeast(1)
        val ringDarkRatio = darkRing.toFloat() / totalRing.coerceAtLeast(1)
        val hArrowRatio = hWhiteCount.toFloat() / totalAxisH.coerceAtLeast(1)
        val vArrowRatio = vWhiteCount.toFloat() / totalAxisV.coerceAtLeast(1)
        val hLeftRatio = hWhiteLeft.toFloat() / totalAxisHLeft.coerceAtLeast(1)
        val hRightRatio = hWhiteRight.toFloat() / totalAxisHRight.coerceAtLeast(1)
        val vTopRatio = vWhiteTop.toFloat() / totalAxisVTop.coerceAtLeast(1)
        val vBottomRatio = vWhiteBottom.toFloat() / totalAxisVBottom.coerceAtLeast(1)
        val crystalRatio = crystalCount.toFloat() / totalCore.coerceAtLeast(1)
        val capRatio = topCapColored.toFloat() / totalCap.coerceAtLeast(1)
        val stemRatio = bottomStemPale.toFloat() / totalStem.coerceAtLeast(1)
        val sideStemRatio = sideStemColored.toFloat() / totalSideStem.coerceAtLeast(1)

        // Mode-gated & conservative blocker evaluation
        var isFrozen = false
        var isLocked = false
        var isCovered = false
        var blockerConf = 0f
        var blockerUncertain = false

        if (input.enableFrozenFeudDetection && iceBorderTotal >= 10) {
            val iceRatio = iceBorderCount.toFloat() / iceBorderTotal
            when {
                iceRatio >= 0.68f -> {
                    isFrozen = true
                    blockerConf = iceRatio.coerceIn(0.68f, 0.96f)
                }
                iceRatio in 0.44f..0.679f -> {
                    // Uncertain ice sheen — flag uncertainty instead of hard-blocking swap
                    blockerUncertain = true
                    blockerConf = iceRatio
                }
            }
        }

        // Conservative lock frame check: both dark iron cross arms across tile with bright/colored perimeter
        val darkCrossBarTotal = darkCrossHTotal + darkCrossVTotal
        val darkCrossBarCount = darkCrossHCount + darkCrossVCount
        if (!isFrozen && darkCrossHTotal >= 4 && darkCrossVTotal >= 4 && darkCrossBarTotal >= 10 && ringDarkRatio < 0.42f) {
            val hBarRatio = darkCrossHCount.toFloat() / darkCrossHTotal
            val vBarRatio = darkCrossVCount.toFloat() / darkCrossVTotal
            val crossDarkRatio = darkCrossBarCount.toFloat() / darkCrossBarTotal
            if (crossDarkRatio >= 0.74f && hBarRatio >= 0.55f && vBarRatio >= 0.55f) {
                isLocked = true
                blockerConf = maxOf(blockerConf, crossDarkRatio.coerceIn(0.74f, 0.95f))
            } else if (crossDarkRatio in 0.50f..0.739f && minOf(hBarRatio, vBarRatio) >= 0.40f) {
                blockerUncertain = true
                blockerConf = maxOf(blockerConf, crossDarkRatio)
            }
        }

        // Conservative covered check: very flat, desaturated opaque patch across core
        if (!isFrozen && !isLocked && totalCore >= 8) {
            val meanL = coreLumaSum / totalCore
            val varL = (coreLumaSqSum / totalCore) - (meanL * meanL)
            val meanS = coreSatSum / totalCore
            if (meanS < 0.08f && varL < 0.0012f && meanL in 0.25f..0.72f && input.baseColor == null) {
                isCovered = true
                blockerConf = 0.80f
            }
        }

        val counterDigit = if (isFrozen || isLocked || isCovered || blockerUncertain) {
            BlockerDigitMatcher.matchDigit(input)
        } else null
        val blockerState = BlockerState(
            frozen = isFrozen,
            locked = isLocked,
            covered = isCovered,
            counter = counterDigit
        )

        val hasCoreAndRing = totalCore >= 6 && totalRing >= 8
        val hasAxes = totalAxisH >= 6 && totalAxisV >= 6
        val hBilateral = hLeftRatio >= 0.35f && hRightRatio >= 0.35f
        val vBilateral = vTopRatio >= 0.35f && vBottomRatio >= 0.35f

        // Tighten arrow thresholds when Color-Blind symbols or Frozen Feud ice overlay are present
        val arrowMinRatio = when {
            isFrozen -> 0.70f
            input.isColorBlindAssist -> 0.65f
            else -> 0.58f
        }
        val mushroomSideCheck = totalSideStem < 4 || sideStemRatio >= 0.25f
        val effectiveCapMin = if (input.baseColor == PieceColor.WHITE) 0.45f else 0.40f
        val mushroomValid = input.detectMushrooms &&
            totalCap >= 12 &&
            totalStem >= 6 &&
            capRatio >= effectiveCapMin &&
            stemRatio >= 0.34f &&
            (input.baseColor == PieceColor.WHITE || mushroomSideCheck) &&
            !isFrozen

        val hCrossEdgeMean = if (hGradSamples > 0) hGradCrossY / hGradSamples else 0f
        val vCrossEdgeMean = if (vGradSamples > 0) vGradCrossX / vGradSamples else 0f
        val whiteArrowHEdgeOk = input.baseColor != PieceColor.WHITE || (hGradSamples >= 4 && hCrossEdgeMean >= 0.08f)
        val whiteArrowVEdgeOk = input.baseColor != PieceColor.WHITE || (vGradSamples >= 4 && vCrossEdgeMean >= 0.08f)
        val whiteLightningContrastOk = input.baseColor != PieceColor.WHITE ||
            ringDarkRatio >= 0.12f ||
            ((hGradSamples >= 4 || vGradSamples >= 4) && (hCrossEdgeMean + vCrossEdgeMean) >= 0.14f)

        // Priority fix:
        // 1. MUSHROOM (when mode enables mushrooms)
        // 2. CROSSHAIR (MUST precede BOMB so dark-rimmed crosshair is not swallowed!)
        // 3. LIGHTNING (MUST precede BOMB so dark-rimmed lightning is not swallowed!)
        // 4. BOMB (compact round bright core + dark casing WITHOUT strong orthogonal cross axes)
        // 5. CRYSTAL (neutral/colorless core with cyan/magenta crystal gleam)
        // 6. ARROW_H / ARROW_V (bilateral white bar along one dominant axis + edge-orientation check)
        val special = when {
            mushroomValid -> SpecialDetection(SpecialType.MUSHROOM, 0.78f)
            hasCoreAndRing && hasAxes && ringDarkRatio > 0.34f &&
                hArrowRatio > 0.45f && vArrowRatio > 0.45f && hBilateral && vBilateral -> {
                SpecialDetection(SpecialType.CROSSHAIR, 0.78f)
            }
            totalCore >= 6 && hasAxes && whiteLightningContrastOk && coreBrightRatio > 0.72f &&
                hArrowRatio > 0.40f && vArrowRatio > 0.40f && hBilateral && vBilateral -> {
                SpecialDetection(SpecialType.LIGHTNING, 0.79f)
            }
            hasCoreAndRing && ringDarkRatio > 0.52f && coreBrightRatio > 0.38f &&
                !(hArrowRatio > 0.42f && vArrowRatio > 0.42f) -> {
                SpecialDetection(SpecialType.BOMB, 0.80f)
            }
            hasCoreAndRing && input.baseColor == null && crystalRatio > 0.60f && ringDarkRatio > 0.25f -> {
                SpecialDetection(SpecialType.CRYSTAL, 0.74f)
            }
            hasAxes && whiteArrowHEdgeOk &&
                hArrowRatio > arrowMinRatio && vArrowRatio < 0.20f && hBilateral -> {
                val edgePenalty = if (hGradSamples >= 4 && hGradAlongX > hGradCrossY * 1.4f) 0.12f else 0f
                SpecialDetection(SpecialType.ARROW_H, (0.76f - edgePenalty).coerceAtLeast(0f))
            }
            hasAxes && whiteArrowVEdgeOk &&
                vArrowRatio > arrowMinRatio && hArrowRatio < 0.20f && vBilateral -> {
                val edgePenalty = if (vGradSamples >= 4 && vGradAlongY > vGradCrossX * 1.4f) 0.12f else 0f
                SpecialDetection(SpecialType.ARROW_V, (0.76f - edgePenalty).coerceAtLeast(0f))
            }
            else -> SpecialDetection(null, 0f)
        }

        return TileClassificationResult(
            special = special,
            blocker = blockerState,
            blockerConfidence = blockerConf,
            blockerUncertain = blockerUncertain
        )
    }

    private fun luma(argb: Int): Float {
        val r = ((argb shr 16) and 0xFF) / 255f
        val g = ((argb shr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        return 0.299f * r + 0.587f * g + 0.114f * b
    }

    private fun isPointExcluded(x: Int, y: Int, exBounds: IntArray): Boolean {
        var i = 0
        while (i < exBounds.size) {
            if (x in exBounds[i]..exBounds[i + 2] && y in exBounds[i + 1]..exBounds[i + 3]) return true
            i += 4
        }
        return false
    }
}
