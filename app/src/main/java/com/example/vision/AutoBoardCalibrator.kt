package com.example.vision

import com.example.model.PieceColor
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Automatic Match Masters board ROI and grid calibrator.
 *
 * Strategy 1 (Primary — High Precision): Periodic Dark-Gap Lattice Detector.
 * Match Masters boards have a razor-sharp square lattice of dark cell borders
 * separated by a uniform pitch P (e.g. ~176px on 1268x2756). Detecting this exact
 * periodic dark-line comb locks precisely onto the outer 6x6..9x9 tile boundaries,
 * completely ignoring vivid purple HUD banners ("Time Left") above and the
 * "Score legend" + perk buttons below.
 *
 * Strategy 2 (Fallback): Multi-factor tile-density band detector with 2D 3x3
 * sub-block occupancy check and snap-to-grid edge refinement.
 */
data class CalibrationResult(
    val found: Boolean,
    val roi: NormalizedRoi?,
    val estimatedRows: Int = 7,
    val estimatedCols: Int = 7,
    val confidence: Int = 0,
    val reason: String
)

object AutoBoardCalibrator {

    private data class Span(val start: Int, val end: Int) {
        val length: Int get() = (end - start).coerceAtLeast(0)
    }

    private data class ScoredCandidate(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val score: Float,
        val estRows: Int,
        val estCols: Int,
        val rejectReason: String?
    )

    private data class DarkLine(val pos: Int, val start: Int, val end: Int, val width: Int, val depth: Float)

    fun calibrate(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        allowGridEstimation: Boolean = false,
        activePalette: List<PieceColor> = PieceColor.PALETTE_6,
        excludeTopFrac: Float = 0.08f,
        excludeRect: NormalizedRoi? = null,
        expectedGridDim: Int = 7,
        excludeRects: List<NormalizedRoi> = emptyList()
    ): CalibrationResult {
        val targetDim = expectedGridDim.coerceIn(6, 9)
        if (imageWidth < 120 || imageHeight < 120 || argbPixels.size < imageWidth * imageHeight) {
            return CalibrationResult(false, null, estimatedRows = targetDim, estimatedCols = targetDim, confidence = 0, reason = "Resolusi gambar terlalu kecil")
        }

        val allMasks = buildList {
            excludeRect?.takeIf { it.isValidExclude() }?.let { r ->
                val ml = (r.left * imageWidth).toInt().coerceIn(0, imageWidth - 1)
                val mt = (r.top * imageHeight).toInt().coerceIn(0, imageHeight - 1)
                val mr = (r.right * imageWidth).toInt().coerceIn(ml, imageWidth)
                val mb = (r.bottom * imageHeight).toInt().coerceIn(mt, imageHeight)
                add(intArrayOf(ml, mt, mr, mb))
            }
            for (r in excludeRects) {
                if (!r.isValidExclude()) continue
                val ml = (r.left * imageWidth).toInt().coerceIn(0, imageWidth - 1)
                val mt = (r.top * imageHeight).toInt().coerceIn(0, imageHeight - 1)
                val mr = (r.right * imageWidth).toInt().coerceIn(ml, imageWidth)
                val mb = (r.bottom * imageHeight).toInt().coerceIn(mt, imageHeight)
                add(intArrayOf(ml, mt, mr, mb))
            }
        }
        val flatMasks = if (allMasks.isEmpty()) null else {
            IntArray(allMasks.size * 4).also { arr ->
                var idx = 0
                for (m in allMasks) {
                    arr[idx++] = m[0]
                    arr[idx++] = m[1]
                    arr[idx++] = m[2]
                    arr[idx++] = m[3]
                }
            }
        }

        // Strategy 1: Exact Periodic Dark-Gap Lattice Detector (matches real Match Masters boards ±2px)
        val latticeResult = detectPeriodicLattice(
            argbPixels = argbPixels,
            w = imageWidth,
            h = imageHeight,
            excludeTopFrac = excludeTopFrac,
            mask = flatMasks,
            allowGridEstimation = allowGridEstimation,
            expectedGridDim = targetDim
        )
        if (latticeResult != null) {
            return latticeResult
        }

        // Strategy 2: Fallback multi-factor tile-density detector (for borderless/bright arenas)
        return detectByDensityFallback(
            argbPixels = argbPixels,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            allowGridEstimation = allowGridEstimation,
            excludeTopFrac = excludeTopFrac,
            mask = flatMasks,
            expectedGridDim = targetDim
        )
    }

    /**
     * Detects the exact N×M (6..9) Match Masters board using horizontal & vertical dark
     * cell-border periodicity.
     * Note: real tiles have a dark double-bezel pair at each internal boundary (e.g. +152px, +176px).
     * Merging nearby dark valleys (within 32% of expected pitch) yields crisp single grid boundaries!
     */
    private fun detectPeriodicLattice(
        argbPixels: IntArray,
        w: Int,
        h: Int,
        excludeTopFrac: Float,
        mask: IntArray?,
        allowGridEstimation: Boolean,
        expectedGridDim: Int
    ): CalibrationResult? {
        val safeTopFrac = if (excludeTopFrac.isFinite()) excludeTopFrac.coerceIn(0.03f, 0.25f) else 0.08f
        val yStart = (h * safeTopFrac).toInt().coerceIn(1, h - 2)
        val yEnd = (h * 0.985f).toInt().coerceIn(yStart + 10, h - 1)
        val minDim = minOf(w, h)
        val xScanL = (w * 0.015f).toInt().coerceIn(0, w - 2)
        val xScanR = (w * 0.985f).toInt().coerceIn(xScanL + 10, w - 1)
        val xStep = maxOf(2, (xScanR - xScanL) / 96)

        fun isMasked(x: Int, y: Int): Boolean {
            if (mask == null) return false
            var idx = 0
            while (idx < mask.size) {
                if (x >= mask[idx] && x <= mask[idx + 2] && y >= mask[idx + 1] && y <= mask[idx + 3]) return true
                idx += 4
            }
            return false
        }

        // 1. Compute horizontal average HSV Value (brightness) profile across board-width span
        val rowV = FloatArray(h) { 1f }
        for (y in yStart until yEnd) {
            val rowOff = y * w
            var vSum = 0f
            var cnt = 0
            for (x in xScanL until xScanR step xStep) {
                if (isMasked(x, y)) continue
                val px = argbPixels[rowOff + x]
                val mx = maxOf((px shr 16) and 0xFF, maxOf((px shr 8) and 0xFF, px and 0xFF))
                vSum += mx / 255f
                cnt++
            }
            if (cnt > 0) rowV[y] = vSum / cnt
        }

        // Adaptive dark-valley threshold resilient to bright/themed arenas and dimmed screens
        val hThresh = adaptiveValleyThreshold(rowV, yStart, yEnd, fallback = 0.30f)
        val hValleysRaw = findDarkValleys(rowV, yStart, yEnd, thresh = hThresh, minWidth = 1)
        if (hValleysRaw.size < 5) return null

        // Merge double-border dark lines (like Match Masters twin cell bevels) within minMergePx
        val mergeDistY = maxOf(6, (minDim * 0.042f).toInt())
        val hLines = mergeNearbyLines(hValleysRaw, mergeDistY)
        if (hLines.size < 6) return null

        // 2. Search for the strongest uniformly-spaced horizontal line chain (N = 6..9 rows => N+1 borders)
        var bestLattice: CalibrationResult? = null
        var bestTotalScore = 0f

        for (i in 0 until hLines.size - 3) {
            for (j in (i + 1) until minOf(hLines.size, i + 4)) {
                val pitch = (hLines[j].pos - hLines[i].pos).toFloat()
                // A cell pitch in portrait/landscape fits 6..9 columns across ~minDim
                if (pitch < minDim * 0.075f || pitch > minDim * 0.22f) continue

                val chainY = mutableListOf(hLines[i], hLines[j])
                var lastY = hLines[j].pos
                var usedSyntheticYGap = false
                for (k in (j + 1) until hLines.size) {
                    val gap = hLines[k].pos - lastY
                    if (abs(gap - pitch) <= pitch * 0.16f) {
                        chainY += hLines[k]
                        lastY = hLines[k].pos
                    } else if (!usedSyntheticYGap &&
                        chainY.size < 10 &&
                        gap.toFloat() in (pitch * 1.84f)..(pitch * 2.16f)
                    ) {
                        val midY = (lastY + hLines[k].pos) / 2
                        chainY += DarkLine(pos = midY, start = midY - 1, end = midY + 1, width = 2, depth = 0.05f)
                        chainY += hLines[k]
                        lastY = hLines[k].pos
                        usedSyntheticYGap = true
                    } else if (gap > pitch * 1.18f) {
                        break
                    }
                }
                val rows = chainY.size - 1
                if (allowGridEstimation) {
                    if (rows !in 6..9) continue
                } else {
                    if (rows != expectedGridDim) continue
                }

                val bTop = if (chainY.first().width > pitch * 0.25f) {
                    minOf(chainY.first().end, (chainY.first().pos + pitch * 0.35f).roundToInt())
                } else chainY.first().pos
                val bBot = if (chainY.last().width > pitch * 0.25f) {
                    maxOf(chainY.last().start, (chainY.last().pos - pitch * 0.35f).roundToInt())
                } else chainY.last().pos
                val boardH = (bBot - bTop).toFloat()
                if (boardH < minDim * 0.55f || boardH > h * 0.90f) continue

                // 3. Measure vertical brightness profile STRICTLY inside [bTop, bBot] (ignores ALL HUD above & below!)
                val colV = FloatArray(w) { 1f }
                val yStep = maxOf(2, (bBot - bTop) / 80)
                val maxYSamples = maxOf(1, (bBot - bTop + yStep - 1) / yStep)
                val minValidYSamples = maxOf(4, maxYSamples / 3)
                for (x in 0 until w) {
                    var vSum = 0f
                    var cnt = 0
                    for (y in bTop until bBot step yStep) {
                        if (isMasked(x, y)) continue
                        val px = argbPixels[y * w + x]
                        val mx = maxOf((px shr 16) and 0xFF, maxOf((px shr 8) and 0xFF, px and 0xFF))
                        vSum += mx / 255f
                        cnt++
                    }
                    if (cnt >= minValidYSamples) colV[x] = vSum / cnt
                }

                val vThresh = adaptiveValleyThreshold(colV, 0, w, fallback = 0.30f)
                val vValleysRaw = findDarkValleys(colV, 0, w, thresh = vThresh, minWidth = 1)
                val mergeDistX = maxOf(6, (pitch * 0.34f).toInt())
                // Also expose inner edge positions of wide outer margins as virtual border candidates
                val vLinesRaw = mergeNearbyLines(vValleysRaw, mergeDistX).toMutableList()
                val firstWide = vLinesRaw.firstOrNull()
                if (firstWide != null && firstWide.start <= 4 && firstWide.end < w * 0.25f) {
                    vLinesRaw[0] = firstWide.copy(pos = firstWide.end)
                }
                val lastWide = vLinesRaw.lastOrNull()
                if (lastWide != null && lastWide.end >= w - 4 && lastWide.start > w * 0.75f) {
                    vLinesRaw[vLinesRaw.lastIndex] = lastWide.copy(pos = lastWide.start)
                }
                if (vLinesRaw.size < 6) continue

                // Find best uniformly-spaced vertical border chain matching ~pitch and preferring square cells
                val bestXChain = findBestXChain(
                    vLines = vLinesRaw,
                    targetPitch = pitch,
                    minDim = minDim,
                    w = w,
                    targetRows = rows,
                    strictTargetCols = if (allowGridEstimation) null else expectedGridDim
                ) ?: continue
                val cols = bestXChain.size - 1
                val bLeft = bestXChain.first().pos
                val bRight = bestXChain.last().pos
                val boardW = (bRight - bLeft).toFloat()
                val aspect = boardW / boardH.coerceAtLeast(1f)
                if (aspect < 0.74f || aspect > 1.32f) continue
                val cellAspect = (boardW / cols) / (boardH / rows).coerceAtLeast(1f)
                if (cellAspect < 0.78f || cellAspect > 1.25f) continue

                // Validate internal color diversity + 2D occupancy inside [bLeft..bRight, bTop..bBot]
                val scored = scoreCandidate(
                    argbPixels = argbPixels,
                    imageWidth = w,
                    imageHeight = h,
                    left = bLeft,
                    top = bTop,
                    right = bRight,
                    bottom = bBot,
                    allowGridEstimation = false,
                    mask = mask
                )
                if (scored.rejectReason != null || scored.score < 0.38f) continue

                // Periodicity regularity bonus for both axes + coverage so a sub-grid never beats the full lattice
                val yReg = computeLineRegularity(chainY, pitch)
                val xReg = computeLineRegularity(bestXChain, boardW / cols)
                val aspectBonus = (1f - abs(cellAspect - 1f) / 0.20f).coerceIn(0f, 1f)
                val spanCoverage = ((boardW / minDim).coerceIn(0f, 1f) + (boardH / minDim).coerceIn(0f, 1f)) * 0.5f
                val countBonus = when {
                    rows == expectedGridDim && cols == expectedGridDim -> 1.0f
                    rows == cols -> 0.88f + (rows / 9f) * 0.10f
                    else -> 0.72f
                }
                val totalScore = (
                    (yReg + xReg) * 0.18f +
                        scored.score * 0.28f +
                        aspectBonus * 0.10f +
                        spanCoverage * 0.16f +
                        countBonus * 0.10f
                    ).coerceIn(0f, 0.99f)

                if (totalScore > bestTotalScore) {
                    bestTotalScore = totalScore
                    val roi = NormalizedRoi(
                        left = bLeft.toFloat() / w,
                        top = bTop.toFloat() / h,
                        right = bRight.toFloat() / w,
                        bottom = bBot.toFloat() / h
                    ).clamped()
                    val conf = (totalScore * 100f).roundToInt().coerceIn(60, 99)
                    val outDim = if (allowGridEstimation && rows == cols && rows in 6..9) rows else expectedGridDim
                    bestLattice = CalibrationResult(
                        found = true,
                        roi = roi,
                        estimatedRows = outDim,
                        estimatedCols = outDim,
                        confidence = conf,
                        reason = "Papan terkunci (${outDim}×${outDim})"
                    )
                }
            }
        }

        return bestLattice
    }

    private fun adaptiveValleyThreshold(profile: FloatArray, from: Int, to: Int, fallback: Float): Float {
        val safeFrom = from.coerceIn(0, profile.size)
        val safeTo = to.coerceIn(safeFrom, profile.size)
        if (safeTo - safeFrom < 12) return fallback
        val sample = ArrayList<Float>((safeTo - safeFrom) / 2 + 1)
        val step = maxOf(1, (safeTo - safeFrom) / 120)
        for (i in safeFrom until safeTo step step) {
            val v = profile[i]
            if (v.isFinite()) sample += v
        }
        if (sample.size < 8) return fallback
        sample.sort()
        val median = sample[sample.size / 2]
        // Match Masters dark twin-borders sit near ~45-60% of median board brightness
        return (median * 0.58f).coerceIn(0.20f, 0.48f)
    }

    private fun findBestXChain(
        vLines: List<DarkLine>,
        targetPitch: Float,
        minDim: Int,
        w: Int,
        targetRows: Int,
        strictTargetCols: Int? = null
    ): List<DarkLine>? {
        var best: List<DarkLine>? = null
        var bestScore = -1f
        for (i in 0 until vLines.size - 3) {
            for (j in (i + 1) until minOf(vLines.size, i + 4)) {
                val p = (vLines[j].pos - vLines[i].pos).toFloat()
                if (abs(p - targetPitch) > targetPitch * 0.18f) continue
                val chain = mutableListOf(vLines[i], vLines[j])
                var lastX = vLines[j].pos
                var usedSyntheticXGap = false
                for (k in (j + 1) until vLines.size) {
                    val gap = vLines[k].pos - lastX
                    if (abs(gap - p) <= p * 0.16f) {
                        chain += vLines[k]
                        lastX = vLines[k].pos
                    } else if (!usedSyntheticXGap &&
                        chain.size < 10 &&
                        gap.toFloat() in (p * 1.84f)..(p * 2.16f)
                    ) {
                        val midX = (lastX + vLines[k].pos) / 2
                        chain += DarkLine(pos = midX, start = midX - 1, end = midX + 1, width = 2, depth = 0.05f)
                        chain += vLines[k]
                        lastX = vLines[k].pos
                        usedSyntheticXGap = true
                    } else if (gap > p * 1.18f) {
                        break
                    }
                }
                val cols = chain.size - 1
                if (strictTargetCols != null) {
                    if (cols != strictTargetCols) continue
                } else {
                    if (cols !in 6..9) continue
                }
                val span = (chain.last().pos - chain.first().pos).toFloat()
                if (span < minDim * 0.55f || span > w * 0.99f) continue
                val meanPitch = span / cols
                val reg = computeLineRegularity(chain, meanPitch)
                val cx = (chain.first().pos + chain.last().pos) * 0.5f / w.coerceAtLeast(1)
                val center = (1f - abs(cx - 0.5f) / 0.35f).coerceIn(0.4f, 1f)
                val squareBonus = if (cols == targetRows) 0.18f else if (abs(cols - targetRows) == 1) 0.04f else 0f
                val sc = reg * 0.46f + (cols / 9f) * 0.22f + center * 0.14f + squareBonus
                if (sc > bestScore) {
                    bestScore = sc
                    best = chain
                }
            }
        }
        return best
    }

    private fun findDarkValleys(profile: FloatArray, from: Int, to: Int, thresh: Float, minWidth: Int): List<DarkLine> {
        val out = ArrayList<DarkLine>()
        var inV = false
        var s = 0
        var minV = 1f
        var minFirst = 0
        var minLast = 0
        val safeFrom = from.coerceIn(0, profile.size)
        val safeTo = to.coerceIn(safeFrom, profile.size)
        for (i in safeFrom until safeTo) {
            val v = profile[i]
            if (v.isFinite() && v <= thresh) {
                if (!inV) {
                    inV = true
                    s = i
                    minV = v
                    minFirst = i
                    minLast = i
                } else if (v < minV - 1e-4f) {
                    minV = v
                    minFirst = i
                    minLast = i
                } else if (abs(v - minV) <= 1e-4f) {
                    minLast = i
                }
            } else if (inV) {
                val width = i - s
                if (width >= minWidth) {
                    val centerPos = (minFirst + minLast) / 2
                    out += DarkLine(pos = centerPos, start = s, end = i, width = width, depth = (thresh - minV).coerceAtLeast(0f))
                }
                inV = false
            }
        }
        if (inV) {
            val width = safeTo - s
            if (width >= minWidth) {
                val centerPos = (minFirst + minLast) / 2
                out += DarkLine(pos = centerPos, start = s, end = safeTo, width = width, depth = (thresh - minV).coerceAtLeast(0f))
            }
        }
        return out
    }

    /**
     * Merges twin dark border lines belonging to the same cell gap (average position weighted by depth).
     */
    private fun mergeNearbyLines(lines: List<DarkLine>, maxDistPx: Int): List<DarkLine> {
        if (lines.isEmpty()) return emptyList()
        val out = ArrayList<DarkLine>()
        var group = mutableListOf(lines[0])
        for (i in 1 until lines.size) {
            val cur = lines[i]
            if (cur.pos - group.last().pos <= maxDistPx) {
                group += cur
            } else {
                out += mergeGroup(group)
                group = mutableListOf(cur)
            }
        }
        out += mergeGroup(group)
        return out
    }

    private fun mergeGroup(group: List<DarkLine>): DarkLine {
        if (group.size == 1) return group[0]
        var wPos = 0f
        var wSum = 0f
        var maxDepth = 0f
        for (g in group) {
            val wt = g.depth + 0.05f
            wPos += g.pos * wt
            wSum += wt
            if (g.depth > maxDepth) maxDepth = g.depth
        }
        return DarkLine(
            pos = (wPos / wSum.coerceAtLeast(0.01f)).roundToInt(),
            start = group.first().start,
            end = group.last().end,
            width = group.last().end - group.first().start,
            depth = maxDepth
        )
    }

    private fun computeLineRegularity(lines: List<DarkLine>, expectedPitch: Float): Float {
        if (lines.size < 3 || expectedPitch <= 1f) return 0.5f
        var errSum = 0f
        for (i in 1 until lines.size) {
            val d = (lines[i].pos - lines[i - 1].pos).toFloat()
            errSum += abs(d - expectedPitch) / expectedPitch
        }
        val meanErr = errSum / (lines.size - 1)
        return (1f - meanErr * 2.4f).coerceIn(0f, 1f)
    }

    private fun detectByDensityFallback(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        allowGridEstimation: Boolean,
        excludeTopFrac: Float,
        mask: IntArray?,
        expectedGridDim: Int
    ): CalibrationResult {
        val minDim = minOf(imageWidth, imageHeight)
        val safeTopFrac = if (excludeTopFrac.isFinite()) excludeTopFrac.coerceIn(0.03f, 0.25f) else 0.08f
        val startY = (imageHeight * safeTopFrac).toInt().coerceIn(1, imageHeight - 2)
        val endY = (imageHeight * 0.96f).toInt().coerceIn(startY + 1, imageHeight - 1)
        val step = maxOf(2, minDim / 150)

        fun isMasked(x: Int, y: Int): Boolean {
            if (mask == null) return false
            var idx = 0
            while (idx < mask.size) {
                if (x >= mask[idx] && x <= mask[idx + 2] && y >= mask[idx + 1] && y <= mask[idx + 3]) return true
                idx += 4
            }
            return false
        }

        val rowScores = FloatArray(imageHeight)
        val rowHasData = BooleanArray(imageHeight)
        var globalLumaSum = 0f
        var globalSampleCount = 0

        for (y in startY until endY step step) {
            val rowOff = y * imageWidth
            var tileCount = 0
            var sampleCount = 0
            var prevLuma = -1f
            for (x in step until (imageWidth - step) step step) {
                if (isMasked(x, y)) {
                    prevLuma = -1f
                    continue
                }
                val px = argbPixels[rowOff + x]
                val luma = pixelLuma(px)
                val edge = if (prevLuma >= 0f) abs(luma - prevLuma) else 0f
                prevLuma = luma
                globalLumaSum += luma
                globalSampleCount++
                sampleCount++
                if (isTileLikePixel(px, edge)) tileCount++
            }
            if (sampleCount > 0) {
                rowScores[y] = tileCount.toFloat() / sampleCount
                rowHasData[y] = true
            }
        }

        val avgGlobalLuma = if (globalSampleCount > 0) globalLumaSum / globalSampleCount else 0f
        if (avgGlobalLuma < 0.04f) {
            return CalibrationResult(false, null, confidence = 0, reason = "Layar gelap / kosong")
        }

        var lastVal = 0f
        for (y in startY until endY) {
            if (rowHasData[y]) lastVal = rowScores[y] else rowScores[y] = lastVal
        }

        val maxGapRows = maxOf(step * 4, (minDim * 0.048f).toInt())
        val minBandHeight = (minDim * 0.36f).toInt()
        val bands = findContiguousSpans(rowScores, startY, endY, 0.23f, maxGapRows, minBandHeight)
        if (bands.isEmpty()) {
            return CalibrationResult(false, null, confidence = 0, reason = "Menunggu papan terbuka")
        }

        var bestCandidate: ScoredCandidate? = null
        var lastRejectReason = "Area papan belum sesuai"
        for (band in bands.sortedByDescending { it.length }.take(4)) {
            val colScores = FloatArray(imageWidth)
            val colHasData = BooleanArray(imageWidth)
            val bandStepY = maxOf(step, band.length / 64)
            for (x in step until (imageWidth - step) step step) {
                var tileCount = 0
                var sampleCount = 0
                var prevLuma = -1f
                for (y in band.start until band.end step bandStepY) {
                    if (isMasked(x, y)) {
                        prevLuma = -1f
                        continue
                    }
                    val px = argbPixels[y * imageWidth + x]
                    val luma = pixelLuma(px)
                    val edge = if (prevLuma >= 0f) abs(luma - prevLuma) else 0f
                    prevLuma = luma
                    sampleCount++
                    if (isTileLikePixel(px, edge)) tileCount++
                }
                if (sampleCount > 0) {
                    colScores[x] = tileCount.toFloat() / sampleCount
                    colHasData[x] = true
                }
            }
            var lastColVal = 0f
            for (x in 0 until imageWidth) {
                if (colHasData[x]) lastColVal = colScores[x] else colScores[x] = lastColVal
            }

            val maxGapCols = maxOf(step * 4, (minDim * 0.048f).toInt())
            val minSpanWidth = (minDim * 0.36f).toInt()
            val colThreshold = maxOf(0.22f, (colScores.maxOrNull() ?: 0f) * 0.32f)
            val hSpans = findContiguousSpans(colScores, 0, imageWidth, colThreshold, maxGapCols, minSpanWidth)

            for (hSpan in hSpans.sortedByDescending { it.length }.take(3)) {
                val refined = refineEdgesSnapToGrid(argbPixels, imageWidth, imageHeight, hSpan.start, band.start, hSpan.end, band.end, mask)
                val scored = scoreCandidate(argbPixels, imageWidth, imageHeight, refined[0], refined[1], refined[2], refined[3], allowGridEstimation, mask)
                if (scored.rejectReason != null) lastRejectReason = scored.rejectReason
                if (bestCandidate == null || scored.score > bestCandidate.score) bestCandidate = scored
            }
        }

        val winner = bestCandidate
        if (winner == null || winner.score < 0.48f || winner.rejectReason != null) {
            return CalibrationResult(false, null, confidence = ((winner?.score ?: 0f) * 100f).roundToInt().coerceIn(0, 99), reason = winner?.rejectReason ?: lastRejectReason)
        }

        return CalibrationResult(
            found = true,
            roi = NormalizedRoi(
                left = winner.left.toFloat() / imageWidth,
                top = winner.top.toFloat() / imageHeight,
                right = winner.right.toFloat() / imageWidth,
                bottom = winner.bottom.toFloat() / imageHeight
            ).clamped(),
            estimatedRows = expectedGridDim,
            estimatedCols = expectedGridDim,
            confidence = (winner.score * 100f).roundToInt().coerceIn(50, 99),
            reason = "Papan terkunci (${expectedGridDim}×${expectedGridDim})"
        )
    }

    private fun isTileLikePixel(argb: Int, neighborEdge: Float): Boolean {
        val r = ((argb shr 16) and 0xFF) / 255f
        val g = ((argb shr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val v = maxOf(r, maxOf(g, b))
        if (v < 0.28f) return false
        val minC = minOf(r, minOf(g, b))
        val s = (v - minC) / v
        if (s > 0.30f) return true
        if (s > 0.20f && v > 0.42f && neighborEdge > 0.08f) return true
        if (v > 0.78f && s < 0.20f && neighborEdge > 0.14f) return true
        return false
    }

    private fun pixelLuma(argb: Int): Float {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return (r * 0.299f + g * 0.587f + b * 0.114f) / 255f
    }

    private fun findContiguousSpans(
        values: FloatArray,
        from: Int,
        to: Int,
        threshold: Float,
        maxGap: Int,
        minLength: Int
    ): List<Span> {
        val out = ArrayList<Span>()
        val safeFrom = from.coerceIn(0, values.size)
        val safeTo = to.coerceIn(safeFrom, values.size)
        var start = -1
        var lastActive = -1
        for (i in safeFrom until safeTo) {
            val active = values[i].isFinite() && values[i] >= threshold
            if (active) {
                if (start == -1) start = i
                lastActive = i
            } else if (start != -1 && (i - lastActive) > maxGap) {
                if (lastActive - start >= minLength) out += Span(start, lastActive)
                start = -1
                lastActive = -1
            }
        }
        if (start != -1 && lastActive - start >= minLength) out += Span(start, lastActive)
        return out
    }

    private fun refineEdgesSnapToGrid(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        rawLeft: Int,
        rawTop: Int,
        rawRight: Int,
        rawBottom: Int,
        mask: IntArray?
    ): IntArray {
        val l0 = rawLeft.coerceIn(0, imageWidth - 2)
        val t0 = rawTop.coerceIn(0, imageHeight - 2)
        val r0 = rawRight.coerceIn(l0 + 1, imageWidth - 1)
        val b0 = rawBottom.coerceIn(t0 + 1, imageHeight - 1)
        val w = r0 - l0
        val h = b0 - t0
        if (w < 40 || h < 40) return intArrayOf(l0, t0, r0, b0)

        fun masked(x: Int, y: Int): Boolean {
            if (mask == null) return false
            var idx = 0
            while (idx < mask.size) {
                if (x >= mask[idx] && x <= mask[idx + 2] && y >= mask[idx + 1] && y <= mask[idx + 3]) return true
                idx += 4
            }
            return false
        }

        val trimX = (w * 0.06f).toInt().coerceAtLeast(2)
        val trimY = (h * 0.06f).toInt().coerceAtLeast(2)
        val stepX = maxOf(2, w / 28)
        val stepY = maxOf(2, h / 28)

        fun colTileDensity(x: Int): Float {
            var tile = 0; var total = 0
            for (y in t0 until b0 step stepY) {
                if (masked(x, y)) continue
                total++
                if (isTileLikePixel(argbPixels[y * imageWidth + x], 0.12f)) tile++
            }
            return if (total > 0) tile.toFloat() / total else 0.5f
        }

        fun rowTileDensity(y: Int): Float {
            var tile = 0; var total = 0
            val off = y * imageWidth
            for (x in l0 until r0 step stepX) {
                if (masked(x, y)) continue
                total++
                if (isTileLikePixel(argbPixels[off + x], 0.12f)) tile++
            }
            return if (total > 0) tile.toFloat() / total else 0.5f
        }

        var l = l0
        while (l < l0 + trimX && colTileDensity(l) < 0.24f) l++
        var r = r0
        while (r > r0 - trimX && colTileDensity(r) < 0.24f) r--
        var t = t0
        while (t < t0 + trimY && rowTileDensity(t) < 0.24f) t++
        var b = b0
        while (b > b0 - trimY && rowTileDensity(b) < 0.24f) b--

        return if (r - l < w * 0.7f || b - t < h * 0.7f) intArrayOf(l0, t0, r0, b0) else intArrayOf(l, t, r, b)
    }

    private fun scoreCandidate(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        allowGridEstimation: Boolean,
        mask: IntArray?
    ): ScoredCandidate {
        val w = (right - left).toFloat()
        val h = (bottom - top).toFloat()
        val minDim = minOf(imageWidth, imageHeight).toFloat()
        if (w < minDim * 0.36f || h < minDim * 0.36f) {
            return ScoredCandidate(left, top, right, bottom, 0f, 7, 7, "Area papan terlalu kecil")
        }

        val aspect = w / h.coerceAtLeast(1f)
        if (aspect < 0.68f || aspect > 1.42f) {
            return ScoredCandidate(left, top, right, bottom, 0.1f, 7, 7, "Rasio bukan persegi (kemungkinan banner/lobi)")
        }

        fun masked(x: Int, y: Int): Boolean {
            if (mask == null) return false
            var idx = 0
            while (idx < mask.size) {
                if (x >= mask[idx] && x <= mask[idx + 2] && y >= mask[idx + 1] && y <= mask[idx + 3]) return true
                idx += 4
            }
            return false
        }

        val subTileCount = IntArray(9)
        val subTotalCount = IntArray(9)
        val hueBins = IntArray(12)
        var vividTotal = 0
        var whiteEdgeTotal = 0
        var totalSamples = 0
        val sx = maxOf(2, (right - left) / 36)
        val sy = maxOf(2, (bottom - top) / 36)

        for (y in top until bottom step sy) {
            val rowOff = y * imageWidth
            val br = (((y - top) * 3) / (bottom - top).coerceAtLeast(1)).coerceIn(0, 2)
            var prevLuma = -1f
            for (x in left until right step sx) {
                if (masked(x, y)) {
                    prevLuma = -1f
                    continue
                }
                val px = argbPixels[rowOff + x]
                val luma = pixelLuma(px)
                val edge = if (prevLuma >= 0f) abs(luma - prevLuma) else 0f
                prevLuma = luma
                val bc = (((x - left) * 3) / (right - left).coerceAtLeast(1)).coerceIn(0, 2)
                val bIdx = br * 3 + bc
                subTotalCount[bIdx]++
                totalSamples++
                val r = ((px shr 16) and 0xFF) / 255f
                val g = ((px shr 8) and 0xFF) / 255f
                val b = (px and 0xFF) / 255f
                val v = maxOf(r, maxOf(g, b))
                val minC = minOf(r, minOf(g, b))
                val delta = v - minC
                val s = if (v < 1e-4f) 0f else delta / v
                if (s > 0.30f && v > 0.28f) {
                    subTileCount[bIdx]++
                    vividTotal++
                    val h = if (delta < 1e-4f) {
                        0f
                    } else when {
                        v == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
                        v == g -> 60f * ((b - r) / delta + 2f)
                        else -> 60f * ((r - g) / delta + 4f)
                    }
                    hueBins[(h / 30f).toInt().coerceIn(0, 11)]++
                } else if (v > 0.78f && s < 0.20f && edge > 0.14f) {
                    subTileCount[bIdx]++
                    whiteEdgeTotal++
                }
            }
        }

        if (totalSamples < 16) return ScoredCandidate(left, top, right, bottom, 0f, 7, 7, "Sampel area papan kurang")

        val distinctHues = hueBins.count { it >= maxOf(3, vividTotal / 36) }
        if (distinctHues < 3) {
            return ScoredCandidate(left, top, right, bottom, 0.15f, 7, 7, "Warna belum cukup beragam (masih di lobi)")
        }

        var filledBlocks = 0
        var measurableBlocks = 0
        for (i in 0 until 9) {
            if (subTotalCount[i] >= 3) {
                measurableBlocks++
                if (subTileCount[i].toFloat() / subTotalCount[i] >= 0.20f) filledBlocks++
            }
        }
        val occupancyRatio = if (measurableBlocks > 0) filledBlocks.toFloat() / measurableBlocks else 0f
        if (occupancyRatio < 0.72f) {
            return ScoredCandidate(left, top, right, bottom, 0.22f, 7, 7, "Pola kisi 2D belum penuh (dialog/banner)")
        }

        val aspectScore = (1f - abs(aspect - 1f) / 0.42f).coerceIn(0f, 1f)
        val cx = (left + right) * 0.5f / imageWidth.coerceAtLeast(1)
        val centerScore = (1f - abs(cx - 0.5f) / 0.40f).coerceIn(0.35f, 1f)
        val areaFrac = (w * h) / (imageWidth.toFloat() * imageHeight.toFloat()).coerceAtLeast(1f)
        val sizeScore = ((areaFrac - 0.14f) / 0.40f).coerceIn(0.25f, 1f)
        val densityScore = ((vividTotal + whiteEdgeTotal).toFloat() / totalSamples / 0.65f).coerceIn(0f, 1f)
        val hueScore = (distinctHues / 6f).coerceIn(0.3f, 1f)

        val (estCols, colRegScore) = if (allowGridEstimation) {
            estimateGridLines(argbPixels, imageWidth, left, right, top, bottom, horizontal = true)
        } else 7 to 0.65f
        val (estRows, rowRegScore) = if (allowGridEstimation) {
            estimateGridLines(argbPixels, imageWidth, left, right, top, bottom, horizontal = false)
        } else 7 to 0.65f
        val gridScore = (colRegScore + rowRegScore) * 0.5f

        val finalScore = (
            aspectScore * 0.24f +
                occupancyRatio * 0.20f +
                densityScore * 0.18f +
                hueScore * 0.14f +
                gridScore * 0.12f +
                centerScore * 0.06f +
                sizeScore * 0.06f
            ).coerceIn(0f, 1f)

        return ScoredCandidate(left, top, right, bottom, finalScore, estRows, estCols, null)
    }

    private fun estimateGridLines(
        argbPixels: IntArray,
        imageWidth: Int,
        left: Int,
        right: Int,
        top: Int,
        bottom: Int,
        horizontal: Boolean
    ): Pair<Int, Float> {
        val span = if (horizontal) right - left else bottom - top
        val crossStart = if (horizontal) top else left
        val crossEnd = if (horizontal) bottom else right
        if (span < 70 || crossEnd <= crossStart) return 7 to 0.45f

        val profile = FloatArray(span)
        val crossStep = maxOf(2, (crossEnd - crossStart) / 24)
        for (i in 0 until span) {
            var lumaSum = 0f; var cnt = 0
            for (c in crossStart until crossEnd step crossStep) {
                val x = if (horizontal) left + i else c
                val y = if (horizontal) c else top + i
                lumaSum += pixelLuma(argbPixels[y * imageWidth + x])
                cnt++
            }
            profile[i] = if (cnt > 0) lumaSum / cnt else 1f
        }

        val avg = profile.average().toFloat()
        if (!avg.isFinite() || avg <= 0.01f) return 7 to 0.4f

        val rawValleys = findDarkValleys(profile, span / 14, span - span / 14, avg * 0.72f, 1)
        val merged = mergeNearbyLines(rawValleys, maxOf(4, span / 18))
        val cells = merged.size + 1
        if (cells !in 6..9) return 7 to 0.42f
        return cells to computeLineRegularity(merged, span.toFloat() / cells)
    }

    fun isRoughlyConsistent(a: NormalizedRoi, b: NormalizedRoi, tol: Float = 0.045f): Boolean =
        abs(a.left - b.left) <= tol &&
            abs(a.top - b.top) <= tol &&
            abs(a.right - b.right) <= tol &&
            abs(a.bottom - b.bottom) <= tol
}
