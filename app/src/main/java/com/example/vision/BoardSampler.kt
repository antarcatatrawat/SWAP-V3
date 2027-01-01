package com.example.vision

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.ColorBlindAssistOption
import com.example.model.PieceColor
import kotlin.math.hypot

/**
 * Normalized board Region Of Interest (0f..1f).
 */
data class NormalizedRoi(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = if (right.isFinite() && left.isFinite()) (right - left).coerceAtLeast(0.05f) else 0.5f
    val height: Float get() = if (bottom.isFinite() && top.isFinite()) (bottom - top).coerceAtLeast(0.05f) else 0.5f
    val centerX: Float get() = (left + right) * 0.5f
    val centerY: Float get() = (top + bottom) * 0.5f

    fun isValid(): Boolean =
        left.isFinite() && top.isFinite() && right.isFinite() && bottom.isFinite() &&
            left in 0f..1f && top in 0f..1f && right in 0f..1f && bottom in 0f..1f &&
            (right - left) >= 0.10f && (bottom - top) >= 0.10f

    fun isValidExclude(): Boolean =
        left.isFinite() && top.isFinite() && right.isFinite() && bottom.isFinite() &&
            left in 0f..1f && top in 0f..1f && right in 0f..1f && bottom in 0f..1f &&
            (right - left) >= 0.002f && (bottom - top) >= 0.002f

    fun clamped(): NormalizedRoi {
        val sl = if (left.isFinite()) left else DEFAULT_PORTRAIT.left
        val st = if (top.isFinite()) top else DEFAULT_PORTRAIT.top
        val sr = if (right.isFinite()) right else DEFAULT_PORTRAIT.right
        val sb = if (bottom.isFinite()) bottom else DEFAULT_PORTRAIT.bottom
        val minL = minOf(sl, sr)
        val maxR = maxOf(sl, sr)
        val minT = minOf(st, sb)
        val maxB = maxOf(st, sb)
        val l = minL.coerceIn(0f, 0.85f)
        val t = minT.coerceIn(0f, 0.85f)
        val r = maxR.coerceIn(l + 0.15f, 1f)
        val b = maxB.coerceIn(t + 0.15f, 1f)
        return NormalizedRoi(l, t, r, b)
    }

    fun shifted(dx: Float, dy: Float): NormalizedRoi {
        val safe = clamped()
        val sdx = if (dx.isFinite()) dx else 0f
        val sdy = if (dy.isFinite()) dy else 0f
        val w = safe.width.coerceAtMost(1f)
        val h = safe.height.coerceAtMost(1f)
        val nl = (safe.left + sdx).coerceIn(0f, (1f - w).coerceAtLeast(0f))
        val nt = (safe.top + sdy).coerceIn(0f, (1f - h).coerceAtLeast(0f))
        return NormalizedRoi(nl, nt, nl + w, nt + h).clamped()
    }

    fun maxEdgeDelta(other: NormalizedRoi): Float = maxOf(
        kotlin.math.abs(left - other.left),
        kotlin.math.abs(top - other.top),
        kotlin.math.abs(right - other.right),
        kotlin.math.abs(bottom - other.bottom)
    )

    fun lerpTo(target: NormalizedRoi, alpha: Float): NormalizedRoi {
        val a = alpha.coerceIn(0f, 1f)
        return NormalizedRoi(
            left = left + (target.left - left) * a,
            top = top + (target.top - top) * a,
            right = right + (target.right - right) * a,
            bottom = bottom + (target.bottom - bottom) * a
        ).clamped()
    }

    companion object {
        val DEFAULT_PORTRAIT = NormalizedRoi(0.04f, 0.25f, 0.96f, 0.77f)
    }
}

data class SampledCellInfo(
    val coord: CellCoord,
    val content: CellContent,
    val confidence: Float,
    val sampledHsv: HsvColor,
    val secondMargin: Float = 0f
)

data class BoardAnalysisResult(
    val board: BoardState,
    val cellDetails: List<SampledCellInfo>,
    val detectedProfile: ColorProfileKind,
    val profileMargin: Float,
    val observedDistinctColors: Int = 0,
    val detectedMushroomsCount: Int = 0,
    val detectedSpecialsCount: Int = 0
)

object BoardSampler {

    fun analyzeGrid(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        roi: NormalizedRoi,
        rows: Int,
        cols: Int,
        activePalette: List<PieceColor>,
        normalPrototypes: Map<PieceColor, HsvColor>,
        assistPrototypes: Map<PieceColor, HsvColor>,
        assistOption: ColorBlindAssistOption,
        currentProfile: ColorProfileKind,
        confidenceThreshold: Float = 0.65f,
        enableSpecialDetector: Boolean = true,
        detectMushrooms: Boolean = false,
        excludeRects: List<NormalizedRoi> = emptyList(),
        enableFrozenFeudDetection: Boolean = false,
        enableAdaptiveLab: Boolean = true
    ): BoardAnalysisResult {
        if (imageWidth <= 0 || imageHeight <= 0 || rows <= 0 || cols <= 0 || argbPixels.size < imageWidth * imageHeight) {
            val safeRows = maxOf(1, rows)
            val safeCols = maxOf(1, cols)
            return BoardAnalysisResult(
                board = BoardState(safeRows, safeCols, List(safeRows * safeCols) { CellContent.Unknown }, activePalette),
                cellDetails = emptyList(),
                detectedProfile = currentProfile,
                profileMargin = 0f,
                observedDistinctColors = 0,
                detectedMushroomsCount = 0,
                detectedSpecialsCount = 0
            )
        }

        val roiL = (roi.left * imageWidth).toInt().coerceIn(0, imageWidth - 1)
        val roiT = (roi.top * imageHeight).toInt().coerceIn(0, imageHeight - 1)
        val roiR = (roi.right * imageWidth).toInt().coerceIn(roiL + 1, imageWidth)
        val roiB = (roi.bottom * imageHeight).toInt().coerceIn(roiT + 1, imageHeight)

        val validExCount = excludeRects.count { it.isValidExclude() }
        val exBounds = if (validExCount == 0) {
            IntArray(0)
        } else {
            IntArray(validExCount * 4).also { arr ->
                var k = 0
                for (er in excludeRects) {
                    if (!er.isValidExclude()) continue
                    arr[k++] = (er.left * imageWidth).toInt()
                    arr[k++] = (er.top * imageHeight).toInt()
                    arr[k++] = (er.right * imageWidth).toInt()
                    arr[k++] = (er.bottom * imageHeight).toInt()
                }
            }
        }

        val cellW = (roiR - roiL).toFloat() / cols
        val cellH = (roiB - roiT).toFloat() / rows

        // 1. Sample outer ring (radius 0.45..0.82) + center patch fallback per cell
        val ringHsvList = ArrayList<HsvColor>(rows * cols)
        val patchHsvList = ArrayList<HsvColor>(rows * cols)
        var ringBuf = IntArray(64)
        var patchBuf = IntArray(64)
        var scratchH = FloatArray(64)
        var scratchS = FloatArray(64)
        var scratchV = FloatArray(64)
        var scratchRel = FloatArray(64)
        var borderLumaSum = 0f
        var borderLumaCount = 0

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cLeft = (roiL + c * cellW).toInt()
                val cTop = (roiT + r * cellH).toInt()
                val cw = cellW.toInt().coerceAtLeast(4)
                val ch = cellH.toInt().coerceAtLeast(4)
                val cx = cLeft + cw / 2f
                val cy = cTop + ch / 2f
                val half = minOf(cw, ch) * 0.5f

                var ringCount = 0
                var patchCount = 0
                val step = maxOf(1, minOf(cw, ch) / 10)
                for (y in cTop until minOf(imageHeight, cTop + ch) step step) {
                    val rowOff = y * imageWidth
                    for (x in cLeft until minOf(imageWidth, cLeft + cw) step step) {
                        if (exBounds.isNotEmpty() && isPointExcluded(x, y, exBounds)) continue
                        val px = argbPixels[rowOff + x]
                        val distNorm = hypot(x - cx, y - cy) / half.coerceAtLeast(1f)
                        if (distNorm in 0.45f..0.82f) {
                            if (ringCount == ringBuf.size) ringBuf = ringBuf.copyOf(ringBuf.size * 2)
                            ringBuf[ringCount++] = px
                        } else if (distNorm < 0.32f) {
                            if (patchCount == patchBuf.size) patchBuf = patchBuf.copyOf(patchBuf.size * 2)
                            patchBuf[patchCount++] = px
                        }
                        if (distNorm > 0.85f && borderLumaCount < 120) {
                            val pr = (px shr 16) and 0xFF
                            val pg = (px shr 8) and 0xFF
                            val pb = px and 0xFF
                            borderLumaSum += maxOf(pr, maxOf(pg, pb)) / 255f
                            borderLumaCount++
                        }
                    }
                }
                val maxNeed = maxOf(ringCount, patchCount)
                if (maxNeed > scratchH.size) {
                    scratchH = FloatArray(maxNeed)
                    scratchS = FloatArray(maxNeed)
                    scratchV = FloatArray(maxNeed)
                    scratchRel = FloatArray(maxNeed)
                }
                ringHsvList += HsvClassifier.medianHsv(ringBuf, ringCount, scratchH, scratchS, scratchV, scratchRel)
                patchHsvList += HsvClassifier.medianHsv(patchBuf, patchCount, scratchH, scratchS, scratchV, scratchRel)
            }
        }

        // Gentle brightness compensation for dimmed displays / dark skins or washed-out bright arenas
        val brightnessScale = if (borderLumaCount > 0) {
            val avgV = borderLumaSum / borderLumaCount
            when {
                avgV in 0.05f..0.30f -> 1.10f
                avgV > 0.78f -> 0.95f
                else -> 1.0f
            }
        } else 1.0f

        val (profile, profileMargin) = HsvClassifier.chooseProfileForSamples(
            samples = ringHsvList,
            activePalette = activePalette,
            normalPrototypes = normalPrototypes,
            assistPrototypes = assistPrototypes,
            userOption = assistOption,
            currentProfile = currentProfile
        )
        val protos = if (profile == ColorProfileKind.ASSIST) assistPrototypes else normalPrototypes
        val wbShiftLab = if (enableAdaptiveLab) HsvClassifier.estimateWhiteBalanceLabShift(ringHsvList) else null
        val adaptedLabProtos = if (enableAdaptiveLab && wbShiftLab != null) {
            HsvClassifier.adaptLabPrototypes(ringHsvList, activePalette, protos, wbShiftLab)
        } else null

        val cells = ArrayList<CellContent>(rows * cols)
        val details = ArrayList<SampledCellInfo>(rows * cols)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val idx = r * cols + c
                val ring = HsvClassifier.classify(
                    ringHsvList[idx], activePalette, protos, confidenceThreshold, brightnessScale,
                    labPrototypes = adaptedLabProtos, wbShiftLab = wbShiftLab
                )
                val patch = HsvClassifier.classify(
                    patchHsvList[idx], activePalette, protos, confidenceThreshold, brightnessScale,
                    labPrototypes = adaptedLabProtos, wbShiftLab = wbShiftLab
                )

                val agreedColor: PieceColor?
                val finalConf: Float
                val finalMargin: Float
                var centerDisagreement = false
                when {
                    ring.color != null && patch.color == ring.color -> {
                        agreedColor = ring.color
                        finalConf = maxOf(ring.confidence, patch.confidence)
                        finalMargin = maxOf(ring.secondMargin, patch.secondMargin)
                    }
                    ring.color != null && patch.color == null -> {
                        // Inner ring avoids Color-Blind symbols / icons over center
                        agreedColor = ring.color
                        finalConf = ring.confidence
                        finalMargin = ring.secondMargin
                    }
                    ring.color == null && patch.color != null && patch.confidence >= confidenceThreshold + 0.05f -> {
                        agreedColor = patch.color
                        finalConf = patch.confidence * 0.92f
                        finalMargin = patch.secondMargin
                    }
                    ring.color != null && patch.color != null && ring.color != patch.color -> {
                        // Strong center occlusion/symbol (or unclassified special icon) over distinct base ring
                        centerDisagreement = patch.confidence >= confidenceThreshold
                        val ringConfidence = ring.confidence * 0.92f
                        agreedColor = if (ringConfidence >= (confidenceThreshold - 0.08f)) ring.color else null
                        finalConf = ringConfidence
                        finalMargin = ring.secondMargin
                    }
                    else -> {
                        agreedColor = null
                        finalConf = maxOf(ring.confidence, patch.confidence)
                        finalMargin = 0f
                    }
                }

                val cLeft = (roiL + c * cellW).toInt()
                val cTop = (roiT + r * cellH).toInt()
                val cw = cellW.toInt().coerceAtLeast(4)
                val ch = cellH.toInt().coerceAtLeast(4)

                // Run TileClassifier (SpecialDetector) even when agreedColor is null so dark/neutral specials are detected;
                // always pass exBounds so overlays never pollute special/blocker readings.
                val tileResult = if (enableSpecialDetector || enableFrozenFeudDetection) {
                    SpecialDetector.detectTile(
                        argbPixels = argbPixels,
                        imageWidth = imageWidth,
                        imageHeight = imageHeight,
                        left = cLeft,
                        top = cTop,
                        cellW = cw,
                        cellH = ch,
                        baseColor = agreedColor,
                        detectMushrooms = detectMushrooms,
                        excludeBounds = exBounds,
                        enableFrozenFeudDetection = enableFrozenFeudDetection,
                        isColorBlindAssist = (profile == ColorProfileKind.ASSIST)
                    )
                } else {
                    TileClassificationResult(SpecialDetection(null, 0f))
                }
                val special = if (enableSpecialDetector) tileResult.special else SpecialDetection(null, 0f)
                val blocker = tileResult.blocker
                val adjustedConf = if (tileResult.blockerUncertain) (finalConf * 0.85f) else finalConf

                val content = when {
                    special.type != null && special.confidence >= 0.72f -> {
                        CellContent.SpecialPiece(
                            type = special.type,
                            baseColor = agreedColor,
                            blocker = blocker,
                            confidence = if (tileResult.blockerUncertain) special.confidence * 0.90f else special.confidence
                        )
                    }
                    agreedColor != null -> {
                        val effectiveUncertainThreshold = if (finalMargin >= 0.16f) {
                            (confidenceThreshold - 0.12f).coerceAtLeast(0.56f)
                        } else {
                            confidenceThreshold
                        }
                        CellContent.ColorPiece(
                            color = agreedColor,
                            blocker = blocker,
                            confidence = adjustedConf,
                            uncertainKind = tileResult.blockerUncertain ||
                                centerDisagreement ||
                                adjustedConf < effectiveUncertainThreshold ||
                                finalMargin < 0.06f
                        )
                    }
                    else -> CellContent.Unknown
                }

                cells += content
                details += SampledCellInfo(
                    coord = CellCoord(r, c),
                    content = content,
                    confidence = adjustedConf,
                    sampledHsv = ringHsvList[idx],
                    secondMargin = finalMargin
                )
            }
        }

        val board = BoardState(rows, cols, cells, activePalette)
        val colorHistogram = HashMap<PieceColor, Int>(8)
        var mushroomCount = 0
        var specialCount = 0
        for (detail in details) {
            when (val content = detail.content) {
                is CellContent.ColorPiece -> {
                    if (!content.uncertainKind && detail.confidence >= confidenceThreshold) {
                        colorHistogram[content.color] = (colorHistogram[content.color] ?: 0) + 1
                    }
                }
                is CellContent.SpecialPiece -> {
                    specialCount++
                    if (content.type == com.example.model.SpecialType.MUSHROOM) mushroomCount++
                }
                else -> {}
            }
        }
        val distinctColors = colorHistogram.count { it.value >= 2 }

        return BoardAnalysisResult(
            board = board,
            cellDetails = details,
            detectedProfile = profile,
            profileMargin = profileMargin,
            observedDistinctColors = distinctColors,
            detectedMushroomsCount = mushroomCount,
            detectedSpecialsCount = specialCount
        )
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
