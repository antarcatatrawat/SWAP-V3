package com.example.vision

import com.example.model.MoveSource
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin pitch-consistency move-pip strip locator and reader.
 * Detects rows of uniform circular move pips (gold/amber ring or bright blue hue 180..215°)
 * rejecting isolated round icons (coins, avatars, booster badges).
 */
data class NormalizedPipStrip(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val totalSlots: Int,
    val dotRadiusFrac: Float = 0.018f
) {
    fun clamped(): NormalizedPipStrip = copy(
        startX = startX.coerceIn(0.02f, 0.90f),
        endX = endX.coerceIn((startX + 0.035f).coerceAtMost(0.98f), 0.98f),
        startY = startY.coerceIn(0.02f, 0.96f),
        endY = endY.coerceIn(0.02f, 0.96f),
        totalSlots = totalSlots.coerceIn(2, 15),
        dotRadiusFrac = dotRadiusFrac.coerceIn(0.008f, 0.045f)
    )

    fun dotCenter(index: Int): Pair<Float, Float> {
        val t = if (totalSlots <= 1) 0.5f else index.toFloat() / (totalSlots - 1)
        val x = startX + (endX - startX) * t
        val y = startY + (endY - startY) * t
        return x to y
    }

    fun shifted(dx: Float, dy: Float): NormalizedPipStrip = copy(
        startX = (startX + dx).coerceIn(0.02f, 0.90f),
        endX = (endX + dx).coerceIn(0.10f, 0.98f),
        startY = (startY + dy).coerceIn(0.02f, 0.96f),
        endY = (endY + dy).coerceIn(0.02f, 0.96f)
    )
}

data class PipReading(
    val filledCount: Int,
    val totalSlots: Int,
    val confidence: Float,
    val slotFilled: List<Boolean>
)

data class PipStabilityResult(
    val acceptedCount: Int?,
    val acceptedTotal: Int?,
    val source: MoveSource,
    val upwardResetDetected: Boolean,
    val stabilized: Boolean
)

object PipReader {

    private data class CandidateDot(
        val x: Int,
        val y: Int,
        val radius: Float,
        val isBright: Boolean,
        val hasColoredFill: Boolean = false,
        val aspect: Float = 1f,
        val avgHue: Float = -1f,
        val avgSat: Float = 0f,
        val avgVal: Float = 0f
    )

    /**
     * Automatically locates a horizontal pip strip outside the main board ROI
     * (scans top band above ROI and bottom band below ROI).
     */
    fun autoLocateStrip(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        roi: NormalizedRoi,
        excludeRects: List<NormalizedRoi> = emptyList()
    ): NormalizedPipStrip? {
        if (imageWidth < 60 || imageHeight < 80) return null

        val exBounds = toFlatPixelBounds(excludeRects.filter { it.isValidExclude() }, imageWidth, imageHeight)
        val topBandEnd = ((roi.top - 0.01f) * imageHeight).toInt().coerceIn(0, imageHeight - 1)
        val topBandStart = ((roi.top - 0.24f) * imageHeight).toInt().coerceIn((imageHeight * 0.03f).toInt(), topBandEnd)

        // Priority 1: Scan strictly the Match Masters HUD strip just above the board ROI
        val candidatesNearTop = if (topBandEnd - topBandStart > imageHeight * 0.04f) {
            findBrightDotsInBand(argbPixels, imageWidth, imageHeight, topBandStart, topBandEnd, exBounds)
        } else emptyList()
        val bestNearTop = selectPitchConsistentChain(candidatesNearTop, imageWidth, imageHeight, preferBottomY = true)

        val chosen = if (bestNearTop != null) {
            bestNearTop
        } else {
            // Fallback 1: scan full top band above ROI
            val candidatesTop = if (topBandEnd > imageHeight * 0.06f) {
                findBrightDotsInBand(argbPixels, imageWidth, imageHeight, (imageHeight * 0.03f).toInt(), topBandEnd, exBounds)
            } else emptyList()
            val bestTop = selectPitchConsistentChain(candidatesTop, imageWidth, imageHeight, preferBottomY = true)
            if (bestTop != null) {
                bestTop
            } else {
                // Fallback 2: bottom band below ROI
                val botBandStart = ((roi.bottom + 0.01f) * imageHeight).toInt().coerceIn(0, imageHeight - 1)
                val botBandEnd = (imageHeight * 0.94f).toInt().coerceIn(botBandStart, imageHeight - 1)
                val candidatesBot = if (botBandEnd - botBandStart > imageHeight * 0.04f) {
                    findBrightDotsInBand(argbPixels, imageWidth, imageHeight, botBandStart, botBandEnd, exBounds)
                } else emptyList()
                selectPitchConsistentChain(candidatesBot, imageWidth, imageHeight, preferBottomY = false)
            }
        } ?: return null

        val sorted = chosen.sortedBy { it.x }
        if (sorted.none { it.isBright }) return null
        if (sorted.size <= 3 && sorted.none { it.hasColoredFill }) return null
        val first = sorted.first()
        val last = sorted.last()
        val avgY = sorted.map { it.y }.average().toFloat()
        val avgRadius = sorted.map { it.radius }.average().toFloat()
        return NormalizedPipStrip(
            startX = (first.x.toFloat() / imageWidth).coerceIn(0.02f, 0.90f),
            startY = (avgY / imageHeight).coerceIn(0.02f, 0.96f),
            endX = (last.x.toFloat() / imageWidth).coerceIn(0.06f, 0.98f),
            endY = (avgY / imageHeight).coerceIn(0.02f, 0.96f),
            totalSlots = sorted.size.coerceIn(2, 15),
            dotRadiusFrac = (avgRadius / imageWidth).coerceIn(0.012f, 0.036f)
        ).clamped()
    }

    /**
     * Reads each slot along a known [NormalizedPipStrip] checking gold/amber or bright blue
     * active fill versus dimmed/neutral empty socket.
     */
    fun readStrip(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        strip: NormalizedPipStrip,
        excludeRects: List<NormalizedRoi> = emptyList()
    ): PipReading {
        if (imageWidth <= 0 || imageHeight <= 0 || strip.totalSlots <= 0 || argbPixels.size < imageWidth * imageHeight) {
            val count = maxOf(1, strip.totalSlots)
            return PipReading(0, count, 0f, List(count) { false })
        }
        val exBounds = toFlatPixelBounds(excludeRects.filter { it.isValidExclude() }, imageWidth, imageHeight)
        val radiusPx = (strip.dotRadiusFrac * imageWidth * 0.72f).toInt().coerceIn(2, 22)

        // Pass 1: find dominant colored-active pip hue across all slots to reject off-hue HUD icons
        var stripHueSin = 0.0
        var stripHueCos = 0.0
        var stripColoredCount = 0
        for (i in 0 until strip.totalSlots) {
            val (fx, fy) = strip.dotCenter(i)
            val cx = (fx * imageWidth).toInt().coerceIn(0, imageWidth - 1)
            val cy = (fy * imageHeight).toInt().coerceIn(0, imageHeight - 1)
            for (dy in -radiusPx..radiusPx step max(1, radiusPx / 3)) {
                val y = cy + dy
                if (y !in 0 until imageHeight) continue
                val rowOff = y * imageWidth
                for (dx in -radiusPx..radiusPx step max(1, radiusPx / 3)) {
                    val x = cx + dx
                    if (x !in 0 until imageWidth) continue
                    if (hypot(dx.toFloat(), dy.toFloat()) > radiusPx) continue
                    if (exBounds.isNotEmpty() && isExcludedPixel(x, y, exBounds)) continue
                    val hsv = HsvClassifier.rgbToHsv(argbPixels[rowOff + x])
                    if (isColoredActivePipPixel(hsv)) {
                        val rad = Math.toRadians(hsv.h.toDouble())
                        stripHueSin += kotlin.math.sin(rad)
                        stripHueCos += kotlin.math.cos(rad)
                        stripColoredCount++
                    }
                }
            }
        }
        val dominantHue = if (stripColoredCount >= 4) {
            val deg = Math.toDegrees(kotlin.math.atan2(stripHueSin, stripHueCos)).toFloat()
            if (deg < 0f) deg + 360f else deg
        } else null

        val slotFilled = ArrayList<Boolean>(strip.totalSlots)
        val slotScores = ArrayList<Float>(strip.totalSlots)
        var validSampleSlots = 0

        for (i in 0 until strip.totalSlots) {
            val (fx, fy) = strip.dotCenter(i)
            val cx = (fx * imageWidth).toInt().coerceIn(0, imageWidth - 1)
            val cy = (fy * imageHeight).toInt().coerceIn(0, imageHeight - 1)

            var coloredActiveSamples = 0
            var offHueActiveSamples = 0
            var whiteCoreSamples = 0
            var totalSamples = 0
            for (dy in -radiusPx..radiusPx step max(1, radiusPx / 3)) {
                val y = cy + dy
                if (y !in 0 until imageHeight) continue
                val rowOff = y * imageWidth
                for (dx in -radiusPx..radiusPx step max(1, radiusPx / 3)) {
                    val x = cx + dx
                    if (x !in 0 until imageWidth) continue
                    if (hypot(dx.toFloat(), dy.toFloat()) > radiusPx) continue
                    if (exBounds.isNotEmpty() && isExcludedPixel(x, y, exBounds)) continue
                    val hsv = HsvClassifier.rgbToHsv(argbPixels[rowOff + x])
                    when {
                        isColoredActivePipPixel(hsv) -> {
                            if (dominantHue == null || angularHueDiff(hsv.h, dominantHue) <= 55f) {
                                coloredActiveSamples++
                            } else {
                                offHueActiveSamples++
                            }
                        }
                        isWhiteCorePipPixel(hsv) -> whiteCoreSamples++
                    }
                    totalSamples++
                }
            }
            if (totalSamples > 0) validSampleSlots++
            // Only credit bright white core glow when accompanied by a dominant-hue colored pip rim/halo;
            // bare flat white text or flash glare or mismatched-hue icons must not read as active.
            val hasColoredHalo = totalSamples > 0 &&
                coloredActiveSamples >= 1 &&
                coloredActiveSamples.toFloat() / totalSamples >= 0.08f
            val effectiveActiveSamples = if (hasColoredHalo) {
                coloredActiveSamples + whiteCoreSamples
            } else {
                coloredActiveSamples
            }
            val ratio = if (totalSamples > 0) effectiveActiveSamples.toFloat() / totalSamples else 0f
            val mostlyOffHue = offHueActiveSamples > coloredActiveSamples * 2
            val filled = !mostlyOffHue && ratio >= 0.34f
            slotFilled += filled
            val whiteOnlyGlare = !hasColoredHalo && totalSamples > 0 &&
                whiteCoreSamples.toFloat() / totalSamples >= 0.30f
            val rawMargin = abs(ratio - 0.34f).coerceAtMost(0.4f) / 0.4f
            slotScores += when {
                totalSamples == 0 -> 0f
                mostlyOffHue -> rawMargin * 0.25f
                whiteOnlyGlare -> rawMargin * 0.35f
                else -> rawMargin
            }
        }

        val filledCount = slotFilled.count { it }
        val avgConf = if (validSampleSlots > 0 && slotScores.isNotEmpty()) {
            val coverage = validSampleSlots.toFloat() / strip.totalSlots.coerceAtLeast(1)
            ((0.55f + 0.45f * slotScores.average().toFloat()) * coverage).coerceIn(0f, 1f)
        } else 0f

        return PipReading(
            filledCount = filledCount,
            totalSlots = strip.totalSlots,
            confidence = avgConf,
            slotFilled = slotFilled
        )
    }

    internal fun isColoredActivePipPixel(hsv: HsvColor): Boolean {
        // Active pips: bright gold/amber, cyan-blue, pink/magenta (opponent/PvP), or green
        val isGold = hsv.h in 26f..64f && hsv.s >= 0.42f && hsv.v >= 0.62f
        val isBrightBlue = hsv.h in 180f..218f && hsv.s >= 0.45f && hsv.v >= 0.62f
        val isBrightGreen = hsv.h in 95f..150f && hsv.s >= 0.48f && hsv.v >= 0.68f
        val isBrightPink = hsv.h in 300f..352f && hsv.s >= 0.42f && hsv.v >= 0.60f
        return isGold || isBrightBlue || isBrightGreen || isBrightPink
    }

    private fun isWhiteCorePipPixel(hsv: HsvColor): Boolean =
        hsv.s <= 0.14f && hsv.v >= 0.94f

    internal fun isActivePipPixel(hsv: HsvColor, allowWhiteCore: Boolean = false): Boolean =
        isColoredActivePipPixel(hsv) || (allowWhiteCore && isWhiteCorePipPixel(hsv))

    private fun findBrightDotsInBand(
        argbPixels: IntArray,
        w: Int,
        h: Int,
        yStart: Int,
        yEnd: Int,
        exBounds: IntArray = IntArray(0)
    ): List<CandidateDot> {
        val stepX = max(2, w / 140)
        val stepY = max(2, h / 260)
        val visited = HashSet<Long>()
        val dots = mutableListOf<CandidateDot>()

        for (y in yStart until yEnd step stepY) {
            val rowOff = y * w
            for (x in (w * 0.05f).toInt() until (w * 0.95f).toInt() step stepX) {
                if (exBounds.isNotEmpty() && isExcludedPixel(x, y, exBounds)) continue
                val key = (y.toLong() shl 20) or x.toLong()
                if (key in visited) continue
                val hsv = HsvClassifier.rgbToHsv(argbPixels[rowOff + x])
                if (!isCandidateSocketPixel(hsv)) continue

                // Simple bounding cluster flood on grid step
                val queue = ArrayDeque<Pair<Int, Int>>()
                queue.add(x to y)
                visited.add(key)
                var minX = x; var maxX = x; var minY = y; var maxY = y
                var sumX = 0L; var sumY = 0L; var count = 0
                var coloredBrightCount = 0; var whiteCoreCount = 0
                var sumHueSin = 0.0; var sumHueCos = 0.0; var hueWeightCount = 0
                var sumSat = 0f; var sumVal = 0f

                while (queue.isNotEmpty() && count < 120) {
                    val (cx, cy) = queue.removeFirst()
                    sumX += cx; sumY += cy; count++
                    val chsv = HsvClassifier.rgbToHsv(argbPixels[cy * w + cx])
                    if (isColoredActivePipPixel(chsv)) {
                        coloredBrightCount++
                        val rad = Math.toRadians(chsv.h.toDouble())
                        sumHueSin += kotlin.math.sin(rad)
                        sumHueCos += kotlin.math.cos(rad)
                        hueWeightCount++
                    } else if (isWhiteCorePipPixel(chsv)) {
                        whiteCoreCount++
                    } else if (chsv.s >= 0.18f) {
                        val rad = Math.toRadians(chsv.h.toDouble())
                        sumHueSin += kotlin.math.sin(rad) * 0.5
                        sumHueCos += kotlin.math.cos(rad) * 0.5
                        hueWeightCount++
                    }
                    sumSat += chsv.s
                    sumVal += chsv.v
                    minX = min(minX, cx); maxX = max(maxX, cx)
                    minY = min(minY, cy); maxY = max(maxY, cy)

                    for ((dx, dy) in listOf(stepX to 0, -stepX to 0, 0 to stepY, 0 to -stepY)) {
                        val nx = cx + dx
                        val ny = cy + dy
                        if (nx !in 0 until w || ny !in yStart until yEnd) continue
                        if (exBounds.isNotEmpty() && isExcludedPixel(nx, ny, exBounds)) continue
                        val nk = (ny.toLong() shl 20) or nx.toLong()
                        if (nk in visited) continue
                        val nhsv = HsvClassifier.rgbToHsv(argbPixels[ny * w + nx])
                        if (isCandidateSocketPixel(nhsv)) {
                            visited.add(nk)
                            queue.add(nx to ny)
                        }
                    }
                }

                val bw = maxX - minX + stepX
                val bh = maxY - minY + stepY
                val maxDim = max(bw, bh).toFloat()
                val minDim = min(bw, bh).toFloat().coerceAtLeast(1f)
                val aspect = maxDim / minDim
                val maxAllowed = w * 0.085f
                val minAllowed = w * 0.015f

                val hasColoredFill = coloredBrightCount > 0
                val isBright = hasColoredFill || (whiteCoreCount > 0 && coloredBrightCount > 0)
                val avgHue = if (hueWeightCount > 0) {
                    val deg = Math.toDegrees(kotlin.math.atan2(sumHueSin, sumHueCos)).toFloat()
                    if (deg < 0f) deg + 360f else deg
                } else -1f

                // Accept compact circular/oval sockets only (reject pure white text blobs without colored rim)
                if (count >= 2 && aspect <= 1.75f && maxDim in minAllowed..maxAllowed && (hasColoredFill || whiteCoreCount < count)) {
                    dots += CandidateDot(
                        x = (sumX / count).toInt(),
                        y = (sumY / count).toInt(),
                        radius = maxDim * 0.5f,
                        isBright = isBright,
                        hasColoredFill = hasColoredFill,
                        aspect = aspect,
                        avgHue = avgHue,
                        avgSat = if (count > 0) sumSat / count else 0f,
                        avgVal = if (count > 0) sumVal / count else 0f
                    )
                }
            }
        }
        return dots
    }

    private fun toFlatPixelBounds(excludes: List<NormalizedRoi>, w: Int, h: Int): IntArray {
        if (excludes.isEmpty()) return IntArray(0)
        val out = IntArray(excludes.size * 4)
        for (i in excludes.indices) {
            val r = excludes[i]
            val base = i * 4
            out[base] = (r.left * w).toInt()
            out[base + 1] = (r.top * h).toInt()
            out[base + 2] = (r.right * w).toInt()
            out[base + 3] = (r.bottom * h).toInt()
        }
        return out
    }

    private fun isExcludedPixel(x: Int, y: Int, flatBounds: IntArray): Boolean {
        var i = 0
        while (i < flatBounds.size) {
            if (x in flatBounds[i]..flatBounds[i + 2] && y in flatBounds[i + 1]..flatBounds[i + 3]) return true
            i += 4
        }
        return false
    }

    private fun isCandidateSocketPixel(hsv: HsvColor): Boolean {
        if (isColoredActivePipPixel(hsv)) return true
        // Empty dimmed socket inside golden/metallic rim or neutral dark-gray empty ring
        val isAmberRim = hsv.h in 25f..60f && hsv.s in 0.20f..0.60f && hsv.v in 0.25f..0.62f
        val isNeutralEmptySocket = hsv.s < 0.20f && hsv.v in 0.16f..0.48f
        return isAmberRim || isNeutralEmptySocket
    }

    private fun angularHueDiff(a: Float, b: Float): Float {
        if (a < 0f || b < 0f) return 180f
        val d = abs(a - b) % 360f
        return if (d > 180f) 360f - d else d
    }

    private fun isSocketColorConsistent(chain: List<CandidateDot>): Boolean {
        val coloredDots = chain.filter { it.hasColoredFill }
        if (coloredDots.isEmpty()) return false
        // Active colored pips must share a consistent fill hue (prevents pairing a coin + blue icon)
        if (coloredDots.size >= 2) {
            val refHue = coloredDots.first().avgHue
            if (coloredDots.any { angularHueDiff(it.avgHue, refHue) > 32f }) return false
        }
        // Empty sockets paired with active pips must look like neutral/amber dimmed sockets
        val emptyDots = chain.filter { !it.hasColoredFill }
        if (emptyDots.any { it.avgVal > 0.68f || it.avgSat > 0.65f }) return false
        return true
    }

    private fun selectPitchConsistentChain(
        candidates: List<CandidateDot>,
        imageWidth: Int,
        imageHeight: Int,
        preferBottomY: Boolean = false
    ): List<CandidateDot>? {
        if (candidates.size < 2) return null
        val yTol = (imageHeight * 0.018f).coerceAtLeast(6f)
        val sortedByY = candidates.sortedBy { it.y }

        var bestChain: List<CandidateDot>? = null
        val usedRows = mutableListOf<List<CandidateDot>>()

        // Group into horizontal bands within Δy tolerance
        for (dot in sortedByY) {
            val idx = usedRows.indexOfFirst { row -> abs(row.first().y - dot.y) <= yTol }
            if (idx >= 0) {
                usedRows[idx] = usedRows[idx] + dot
            } else {
                usedRows += listOf(dot)
            }
        }

        for (row in usedRows) {
            if (row.size < 2) continue
            val sortedX = row.sortedBy { it.x }
            // Deduplicate overlapping clusters
            val dedup = mutableListOf<CandidateDot>()
            for (d in sortedX) {
                val prev = dedup.lastOrNull()
                if (prev == null || d.x - prev.x > imageWidth * 0.025f) {
                    dedup += d
                } else if (d.hasColoredFill && !prev.hasColoredFill) {
                    dedup[dedup.lastIndex] = d
                }
            }
            if (dedup.size < 2) continue

            // Search for longest contiguous subsequence with uniform pitch (±14%, tighter for 2-3 pips)
            for (i in 0 until dedup.size - 1) {
                val pitch = (dedup[i + 1].x - dedup[i].x).toFloat()
                if (pitch < imageWidth * 0.035f || pitch > imageWidth * 0.16f) continue
                val chain = mutableListOf(dedup[i], dedup[i + 1])
                var lastX = dedup[i + 1].x
                for (k in i + 2 until dedup.size) {
                    val gap = dedup[k].x - lastX
                    if (abs(gap - pitch) <= pitch * 0.14f) {
                        chain += dedup[k]
                        lastX = dedup[k].x
                    } else if (gap > pitch * 1.15f) {
                        break
                    }
                }
                val isValid = if (chain.size >= 4) {
                    chain.any { it.isBright }
                } else if (chain.size in 2..3) {
                    // Stricter geometry, spacing, aspect, and socket color checks for 2-3 pip strips
                    // (PvP 2-move and Tricky Triples/Triple Sprint 3-move) to reject HUD icons
                    val minR = chain.minOf { it.radius }.coerceAtLeast(1f)
                    val maxR = chain.maxOf { it.radius }
                    val minY = chain.minOf { it.y }
                    val maxY = chain.maxOf { it.y }
                    val strictYTol = (imageHeight * 0.010f).coerceAtLeast(4f)
                    val spacingTight = if (chain.size == 3) {
                        val g1 = chain[1].x - chain[0].x
                        val g2 = chain[2].x - chain[1].x
                        abs(g1 - g2) <= max(g1, g2) * 0.10f
                    } else true
                    val pitchInStrictRange = pitch in (imageWidth * 0.042f)..(imageWidth * 0.135f)
                    val aspectOk = chain.all { it.aspect <= 1.40f }
                    val sizeOk = maxR / minR <= 1.28f
                    val yOk = (maxY - minY) <= strictYTol
                    pitchInStrictRange && spacingTight && aspectOk && sizeOk && yOk && isSocketColorConsistent(chain)
                } else false

                if (isValid) {
                    val curBest = bestChain
                    val chainY = chain.map { it.y }.average()
                    val bestY = curBest?.map { it.y }?.average() ?: -1.0
                    val better = when {
                        curBest == null -> true
                        chain.size >= 4 && curBest.size < 4 -> true
                        chain.size < 4 && curBest.size >= 4 -> false
                        chain.size > curBest.size -> true
                        preferBottomY && chain.size == curBest.size && chainY > bestY + imageHeight * 0.025 -> true
                        else -> false
                    }
                    if (better) bestChain = chain
                }
            }
        }

        return bestChain
    }
}

/**
 * 2-frame anti-flicker stability tracker for move pip readings.
 * Immediately allows valid upward resets (extra move, Score Rally checkpoint refill, Mutation Lab +3).
 */
class PipStabilityTracker {
    private var pendingCount: Int? = null
    private var pendingTotal: Int? = null
    private var pendingStreak: Int = 0
    private var lastAcceptedCount: Int? = null
    private var lastAcceptedTotal: Int? = null

    fun reset() {
        pendingCount = null
        pendingTotal = null
        pendingStreak = 0
        lastAcceptedCount = null
        lastAcceptedTotal = null
    }

    fun observe(reading: PipReading, manualLocked: Boolean): PipStabilityResult {
        if (manualLocked) {
            return PipStabilityResult(
                acceptedCount = lastAcceptedCount,
                acceptedTotal = lastAcceptedTotal,
                source = MoveSource.MANUAL,
                upwardResetDetected = false,
                stabilized = false
            )
        }
        if (reading.confidence < 0.62f) {
            pendingCount = null
            pendingTotal = null
            pendingStreak = 0
            return PipStabilityResult(
                acceptedCount = lastAcceptedCount,
                acceptedTotal = lastAcceptedTotal,
                source = MoveSource.PIPS,
                upwardResetDetected = false,
                stabilized = false
            )
        }

        if (pendingCount == reading.filledCount && pendingTotal == reading.totalSlots) {
            pendingStreak++
        } else {
            pendingCount = reading.filledCount
            pendingTotal = reading.totalSlots
            pendingStreak = 1
        }

        val prev = lastAcceptedCount
        val isSuddenZeroJump = reading.filledCount == 0 && prev != null && prev >= 2
        val neededStreak = if (isSuddenZeroJump) 4 else 2
        if (pendingStreak >= neededStreak) {
            val upwardReset = prev != null && reading.filledCount > prev
            lastAcceptedCount = reading.filledCount
            lastAcceptedTotal = reading.totalSlots
            return PipStabilityResult(
                acceptedCount = reading.filledCount,
                acceptedTotal = reading.totalSlots,
                source = MoveSource.PIPS,
                upwardResetDetected = upwardReset,
                stabilized = true
            )
        }

        return PipStabilityResult(
            acceptedCount = lastAcceptedCount,
            acceptedTotal = lastAcceptedTotal,
            source = MoveSource.PIPS,
            upwardResetDetected = false,
            stabilized = false
        )
    }
}
