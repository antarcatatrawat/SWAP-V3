package com.example.vision

import com.example.model.BlockerState
import com.example.model.PieceColor
import com.example.model.SpecialType
import kotlin.math.abs

/**
 * Input bundle for pluggable on-device tile classification (specials & mode-gated blockers).
 * Designed so a future offline INT8 CNN (LiteRT/TFLite) can plug in behind [TileClassifier]
 * without modifying [BoardSampler] or [SpecialDetector] callers.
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
    val blockerUncertain: Boolean = false
)

/**
 * Pluggable offline classifier interface for special pieces and blocker overlays.
 */
interface TileClassifier {
    val name: String
    fun classifyTile(input: TileCropInput): TileClassificationResult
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
        var gradAbsX = 0f
        var gradAbsY = 0f
        var gradSamples = 0
        var excludedSamples = 0
        var totalSamples = 0

        // Mode-gated / conservative blocker stats
        var iceBorderCount = 0
        var iceBorderTotal = 0
        var darkCrossBarCount = 0
        var darkCrossBarTotal = 0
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

                // Lightweight edge-orientation gradient (Sobel-lite) inside inner tile box
                if (x + step < xEnd && y + step < yEnd && abs(dx) < 0.82f && abs(dy) < 0.82f) {
                    val rightPx = pixels[rowOff + x + step]
                    val downPx = pixels[(y + step) * w + x]
                    val l0 = luma(px)
                    val gx = abs(luma(rightPx) - l0)
                    val gy = abs(luma(downPx) - l0)
                    if (abs(dy) < 0.28f && abs(dx) in 0.22f..0.82f) {
                        gradAbsY += gy
                        gradAbsX += gx
                        gradSamples++
                    } else if (abs(dx) < 0.28f && abs(dy) in 0.22f..0.82f) {
                        gradAbsY += gy
                        gradAbsX += gx
                        gradSamples++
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

                // Frozen Feud ice border cue (mode-gated downstream)
                if (input.enableFrozenFeudDetection && rSq in 0.55f..0.95f) {
                    iceBorderTotal++
                    val isIceCyan = hue in 175f..215f && s in 0.12f..0.44f && v >= 0.72f
                    val isFrostRim = s <= 0.18f && v >= 0.86f
                    if (isIceCyan || isFrostRim) iceBorderCount++
                }

                // Dark metallic cross-bar / lock frame cue (for conservative `locked` detection)
                val onCrossBand = (abs(dx) < 0.12f && abs(dy) in 0.18f..0.86f) ||
                    (abs(dy) < 0.12f && abs(dx) in 0.18f..0.86f)
                if (onCrossBand) {
                    darkCrossBarTotal++
                    if (v < 0.24f && s < 0.28f) darkCrossBarCount++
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

        // Conservative lock frame check: dark iron cross bands across tile with visible bright/colored core
        if (!isFrozen && darkCrossBarTotal >= 10 && ringDarkRatio < 0.42f) {
            val crossDarkRatio = darkCrossBarCount.toFloat() / darkCrossBarTotal
            if (crossDarkRatio >= 0.72f) {
                isLocked = true
                blockerConf = maxOf(blockerConf, crossDarkRatio.coerceIn(0.72f, 0.95f))
            } else if (crossDarkRatio in 0.50f..0.719f) {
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

        val blockerState = BlockerState(
            frozen = isFrozen,
            locked = isLocked,
            covered = isCovered,
            counter = null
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
        val mushroomValid = input.detectMushrooms &&
            totalCap >= 12 &&
            totalStem >= 6 &&
            capRatio >= 0.40f &&
            stemRatio >= 0.34f &&
            mushroomSideCheck &&
            input.baseColor != PieceColor.WHITE &&
            !isFrozen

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
            totalCore >= 6 && hasAxes && coreBrightRatio > 0.72f &&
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
            hasAxes && input.baseColor != PieceColor.WHITE &&
                hArrowRatio > arrowMinRatio && vArrowRatio < 0.20f && hBilateral -> {
                val edgePenalty = if (gradSamples >= 6 && gradAbsX > gradAbsY * 1.4f) 0.12f else 0f
                SpecialDetection(SpecialType.ARROW_H, (0.76f - edgePenalty).coerceAtLeast(0f))
            }
            hasAxes && input.baseColor != PieceColor.WHITE &&
                vArrowRatio > arrowMinRatio && hArrowRatio < 0.20f && vBilateral -> {
                val edgePenalty = if (gradSamples >= 6 && gradAbsY > gradAbsX * 1.4f) 0.12f else 0f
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
