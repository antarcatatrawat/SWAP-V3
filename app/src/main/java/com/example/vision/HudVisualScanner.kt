package com.example.vision

import com.example.model.BoosterTier
import com.example.model.PieceColor

/**
 * Pure-JVM pixel-based scanner for Match Masters Top HUD and Bottom Booster/Perk Tray.
 * Zero Android imports so it executes deterministically inside unit tests.
 */
data class HudVisualScanResult(
    val hasDualScoreCards: Boolean = false,
    val hasSingleProgressBar: Boolean = false,
    val hasOxygenBar: Boolean = false,
    val hasOpponentHpBar: Boolean = false,
    val isOpponentTurnVisual: Boolean = false,
    val inGreenZoneHint: Boolean? = null,
    val detectedHotColorHint: PieceColor? = null,
    val boosterChargeFillRatio: Float = 0f,
    val visualBoosterReady: Boolean = false,
    val boosterTierHint: BoosterTier? = null,
    val perk1Available: Boolean? = null,
    val perk2Available: Boolean? = null,
    val hasBottomTrayVisible: Boolean = false
)

object HudVisualScanner {

    fun scan(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        roi: NormalizedRoi,
        excludeRect: NormalizedRoi? = null,
        excludeRects: List<NormalizedRoi> = emptyList()
    ): HudVisualScanResult {
        if (imageWidth <= 8 || imageHeight <= 8 || argbPixels.size < imageWidth * imageHeight) {
            return HudVisualScanResult()
        }

        val excludes = buildList {
            if (excludeRect != null && excludeRect.isValidExclude()) add(excludeRect)
            for (r in excludeRects) {
                if (r.isValidExclude()) add(r)
            }
        }

        val statusSkipY = (imageHeight * 0.042f).toInt().coerceIn(0, imageHeight / 6)
        val topEndY = ((roi.top - 0.01f) * imageHeight).toInt().coerceIn(statusSkipY, imageHeight)
        val bottomStartY = ((roi.bottom + 0.01f) * imageHeight).toInt().coerceIn(0, imageHeight)
        val bottomEndY = (imageHeight * 0.97f).toInt().coerceIn(bottomStartY, imageHeight)

        val exBounds = toFlatPixelBounds(excludes, imageWidth, imageHeight)

        // ─── 1. TOP HUD SCAN ───
        var hasDualCards = false
        var hasSingleBar = false
        var hasOxygen = false
        var hasHpBars = false
        var oppTurnVisual = false
        var greenZoneHint: Boolean? = null
        var hotColorHint: PieceColor? = null

        if (topEndY - statusSkipY >= 12) {
            val topMidY = statusSkipY + ((topEndY - statusSkipY) * 0.65f).toInt()
            val leftStats = scanRegionStats(argbPixels, imageWidth, imageHeight, (0.04f * imageWidth).toInt(), statusSkipY, (0.36f * imageWidth).toInt(), topEndY, exBounds)
            val centerStats = scanRegionStats(argbPixels, imageWidth, imageHeight, (0.37f * imageWidth).toInt(), statusSkipY, (0.63f * imageWidth).toInt(), topEndY, exBounds)
            val rightStats = scanRegionStats(argbPixels, imageWidth, imageHeight, (0.64f * imageWidth).toInt(), statusSkipY, (0.96f * imageWidth).toInt(), topEndY, exBounds)

            // Dual score cards: strong UI activity on BOTH left and right sides
            hasDualCards = leftStats.vibrantOrBrightRatio >= 0.14f &&
                rightStats.vibrantOrBrightRatio >= 0.14f &&
                centerStats.cyanRatio < 0.30f

            // Solo single bar: horizontal bar stretching across center-top
            hasSingleBar = !hasDualCards && (centerStats.vibrantOrBrightRatio >= 0.18f || leftStats.vibrantOrBrightRatio >= 0.16f)

            // Cosmic Rush Oxygen bar: wide bright cyan concentration across top HUD
            val topSpanStats = scanRegionStats(argbPixels, imageWidth, imageHeight, (0.14f * imageWidth).toInt(), statusSkipY, (0.86f * imageWidth).toInt(), topEndY, exBounds)
            hasOxygen = topSpanStats.cyanRatio >= 0.14f

            // Knockout Dual HP bars: green left + red right
            hasHpBars = leftStats.greenRatio >= 0.10f && rightStats.redRatio >= 0.10f

            // Visual turn highlight in PvP: glowing/bright frame stronger on right than left,
            // guarded against floating bar / marker occlusion (excludes) on the left portrait card.
            if (hasDualCards && leftStats.sampleCount >= 12 && rightStats.sampleCount >= 12) {
                val leftBarOverlap = rectOverlapFraction(
                    excludes,
                    0.04f,
                    statusSkipY.toFloat() / imageHeight,
                    0.36f,
                    topEndY.toFloat() / imageHeight
                )
                if (leftBarOverlap < 0.25f) {
                    val leftActivity = leftStats.brightGlowRatio + leftStats.goldRatio * 0.8f
                    val rightActivity = rightStats.brightGlowRatio + rightStats.goldRatio * 0.8f
                    oppTurnVisual = rightActivity > leftActivity + 0.24f &&
                        rightActivity >= 0.30f &&
                        leftActivity < 0.28f
                }
            }

            // Party / Match Rumble green vs red zone hint
            if (topSpanStats.greenRatio >= 0.14f && !hasHpBars) {
                greenZoneHint = true
            } else if (topSpanStats.redRatio >= 0.14f && !hasHpBars) {
                greenZoneHint = false
            }

            // Dynamic Hot Color swatch near lower-center of top HUD (narrowed to avoid portraits)
            val swatchTop = (topEndY - ((topEndY - statusSkipY) * 0.34f).toInt()).coerceAtLeast(topMidY)
            if (topEndY - swatchTop >= 6) {
                hotColorHint = detectDominantColorSwatch(
                    argbPixels, imageWidth, imageHeight,
                    (0.40f * imageWidth).toInt(), swatchTop,
                    (0.60f * imageWidth).toInt(), topEndY,
                    exBounds
                )
            }
        }

        // ─── 2. BOTTOM BOOSTER & PERK TRAY SCAN ───
        var boosterFill = 0f
        var visualReady = false
        var tierHint: BoosterTier? = null
        var perk1Avail: Boolean? = null
        var perk2Avail: Boolean? = null
        var trayVisible = false

        if (bottomEndY - bottomStartY >= 16) {
            val trayH = bottomEndY - bottomStartY
            val barBandTop = bottomStartY + (trayH * 0.08f).toInt()
            val barBandBot = bottomStartY + (trayH * 0.78f).toInt()
            val boosterStats = scanRegionStats(
                argbPixels, imageWidth, imageHeight,
                (0.08f * imageWidth).toInt(), barBandTop,
                (0.46f * imageWidth).toInt(), barBandBot,
                exBounds
            )

            // Scan horizontal charge bar strip (approx x=0.14..0.46, lower/mid tray)
            val chargeStripTop = bottomStartY + (trayH * 0.35f).toInt()
            val chargeStripBot = bottomStartY + (trayH * 0.85f).toInt()
            val chargeScan = scanBoosterChargeBar(
                argbPixels, imageWidth, imageHeight,
                (0.12f * imageWidth).toInt(), chargeStripTop,
                (0.46f * imageWidth).toInt(), chargeStripBot,
                exBounds
            )
            boosterFill = chargeScan.fillRatio
            visualReady = chargeScan.isFullReadyGlow ||
                (boosterFill >= 0.88f && (boosterStats.goldRatio >= 0.08f || boosterStats.brightCyanOrBlueRatio >= 0.25f))

            tierHint = classifyTierFromTrayStats(boosterStats)

            // Perk 1 (~0.54..0.73) & Perk 2 (~0.74..0.93)
            val perkTop = bottomStartY + (trayH * 0.12f).toInt()
            val perkBot = bottomStartY + (trayH * 0.82f).toInt()
            val perk1Stats = scanRegionStats(argbPixels, imageWidth, imageHeight, (0.54f * imageWidth).toInt(), perkTop, (0.72f * imageWidth).toInt(), perkBot, exBounds)
            val perk2Stats = scanRegionStats(argbPixels, imageWidth, imageHeight, (0.75f * imageWidth).toInt(), perkTop, (0.93f * imageWidth).toInt(), perkBot, exBounds)

            trayVisible = boosterStats.sampleCount > 0 && (boosterStats.vibrantOrBrightRatio >= 0.06f || boosterFill > 0f || perk1Stats.vibrantOrBrightRatio >= 0.06f)
            if (trayVisible) {
                perk1Avail = perk1Stats.meanSaturation >= 0.20f && perk1Stats.vibrantOrBrightRatio >= 0.14f
                perk2Avail = perk2Stats.meanSaturation >= 0.20f && perk2Stats.vibrantOrBrightRatio >= 0.14f
            }
        }

        return HudVisualScanResult(
            hasDualScoreCards = hasDualCards,
            hasSingleProgressBar = hasSingleBar,
            hasOxygenBar = hasOxygen,
            hasOpponentHpBar = hasHpBars,
            isOpponentTurnVisual = oppTurnVisual,
            inGreenZoneHint = greenZoneHint,
            detectedHotColorHint = hotColorHint,
            boosterChargeFillRatio = boosterFill,
            visualBoosterReady = visualReady,
            boosterTierHint = tierHint,
            perk1Available = perk1Avail,
            perk2Available = perk2Avail,
            hasBottomTrayVisible = trayVisible
        )
    }

    private data class RegionStats(
        val sampleCount: Int,
        val meanSaturation: Float,
        val meanValue: Float,
        val vibrantOrBrightRatio: Float,
        val brightGlowRatio: Float,
        val cyanRatio: Float,
        val brightCyanOrBlueRatio: Float,
        val greenRatio: Float,
        val redRatio: Float,
        val goldRatio: Float,
        val purpleRatio: Float,
        val copperRatio: Float,
        val silverRatio: Float
    )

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
            if (x in flatBounds[i]..flatBounds[i + 2] && y in flatBounds[i + 1]..flatBounds[i + 3]) {
                return true
            }
            i += 4
        }
        return false
    }

    private inline fun decodeHsv(argb: Int, block: (h: Float, s: Float, v: Float) -> Unit) {
        val r = ((argb shr 16) and 0xFF) / 255f
        val g = ((argb shr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val maxC = maxOf(r, maxOf(g, b))
        val minC = minOf(r, minOf(g, b))
        val delta = maxC - minC
        val h = when {
            delta < 1e-4f -> 0f
            maxC == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
            maxC == g -> 60f * ((b - r) / delta + 2f)
            else -> 60f * ((r - g) / delta + 4f)
        }
        val s = if (maxC < 1e-4f) 0f else delta / maxC
        block(h, s, maxC)
    }

    private fun scanRegionStats(
        pixels: IntArray,
        w: Int,
        h: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        exBounds: IntArray
    ): RegionStats {
        val x0 = left.coerceIn(0, w - 1)
        val x1 = right.coerceIn(x0 + 1, w)
        val y0 = top.coerceIn(0, h - 1)
        val y1 = bottom.coerceIn(y0 + 1, h)
        val stepX = maxOf(1, (x1 - x0) / 18)
        val stepY = maxOf(1, (y1 - y0) / 12)

        var count = 0
        var sumS = 0f
        var sumV = 0f
        var vibrant = 0
        var glow = 0
        var cyan = 0
        var blueOrCyan = 0
        var green = 0
        var red = 0
        var gold = 0
        var purple = 0
        var copper = 0
        var silver = 0

        for (y in y0 until y1 step stepY) {
            val rowOff = y * w
            for (x in x0 until x1 step stepX) {
                if (exBounds.isNotEmpty() && isExcludedPixel(x, y, exBounds)) continue
                decodeHsv(pixels[rowOff + x]) { hh, ss, vv ->
                    count++
                    sumS += ss
                    sumV += vv
                    if ((ss >= 0.35f && vv >= 0.35f) || vv >= 0.72f) vibrant++
                    if (vv >= 0.78f && ss >= 0.32f) glow++
                    if (hh in 176f..212f && ss >= 0.45f && vv >= 0.48f) cyan++
                    if (hh in 185f..235f && ss >= 0.45f && vv >= 0.48f) blueOrCyan++
                    if (hh in 95f..155f && ss >= 0.42f && vv >= 0.42f) green++
                    if ((hh >= 340f || hh <= 16f) && ss >= 0.48f && vv >= 0.42f) red++
                    if (hh in 38f..58f && ss >= 0.52f && vv >= 0.62f) gold++
                    if (hh in 268f..325f && ss >= 0.45f && vv >= 0.48f) purple++
                    if (hh in 18f..37f && ss in 0.36f..0.82f && vv in 0.32f..0.72f) copper++
                    if (ss < 0.16f && vv in 0.58f..0.90f) silver++
                }
            }
        }
        if (count == 0) {
            return RegionStats(0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
        }
        val f = count.toFloat()
        return RegionStats(
            sampleCount = count,
            meanSaturation = sumS / f,
            meanValue = sumV / f,
            vibrantOrBrightRatio = vibrant / f,
            brightGlowRatio = glow / f,
            cyanRatio = cyan / f,
            brightCyanOrBlueRatio = blueOrCyan / f,
            greenRatio = green / f,
            redRatio = red / f,
            goldRatio = gold / f,
            purpleRatio = purple / f,
            copperRatio = copper / f,
            silverRatio = silver / f
        )
    }

    private data class ChargeBarScan(val fillRatio: Float, val isFullReadyGlow: Boolean)

    private fun scanBoosterChargeBar(
        pixels: IntArray,
        w: Int,
        h: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        exBounds: IntArray
    ): ChargeBarScan {
        val x0 = left.coerceIn(0, w - 1)
        val x1 = right.coerceIn(x0 + 2, w)
        val y0 = top.coerceIn(0, h - 1)
        val y1 = bottom.coerceIn(y0 + 2, h)

        val cols = 16
        val colW = ((x1 - x0) / cols.toFloat()).coerceAtLeast(1f)
        var filledCols = 0
        var activeCols = 0
        var goldGlowCols = 0
        val stepY = maxOf(1, (y1 - y0) / 8)

        for (c in 0 until cols) {
            val cx = (x0 + (c + 0.5f) * colW).toInt().coerceIn(x0, x1 - 1)
            var blueHits = 0
            var goldHits = 0
            var samples = 0
            for (y in y0 until y1 step stepY) {
                if (exBounds.isNotEmpty() && isExcludedPixel(cx, y, exBounds)) continue
                samples++
                decodeHsv(pixels[y * w + cx]) { hh, ss, vv ->
                    if (hh in 182f..235f && ss >= 0.48f && vv >= 0.48f) blueHits++
                    if (hh in 38f..58f && ss >= 0.55f && vv >= 0.68f) goldHits++
                }
            }
            if (samples > 0) {
                activeCols++
                if (blueHits * 3 >= samples) filledCols++
                if (goldHits * 3 >= samples) goldGlowCols++
            }
        }
        val ratio = if (activeCols == 0) 0f else (filledCols.toFloat() / activeCols).coerceIn(0f, 1f)
        val readyGlow = (activeCols >= 6 && (goldGlowCols.toFloat() / activeCols) >= 0.45f) || ratio >= 0.90f
        return ChargeBarScan(ratio, readyGlow)
    }

    private fun classifyTierFromTrayStats(stats: RegionStats): BoosterTier? {
        if (stats.sampleCount < 8) return null
        return when {
            stats.goldRatio >= 0.16f && stats.hasMoreGoldThanCopper() -> BoosterTier.GOLD
            stats.purpleRatio >= 0.14f -> BoosterTier.LEGENDARY
            stats.cyanRatio >= 0.24f -> BoosterTier.DIAMOND_T2
            stats.redRatio >= 0.16f -> BoosterTier.SE
            stats.copperRatio >= 0.16f -> BoosterTier.BRONZE
            stats.silverRatio >= 0.30f && stats.meanSaturation < 0.22f -> BoosterTier.SILVER
            else -> null
        }
    }

    private fun RegionStats.hasMoreGoldThanCopper(): Boolean = goldRatio > copperRatio

    private fun detectDominantColorSwatch(
        pixels: IntArray,
        w: Int,
        h: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        exBounds: IntArray
    ): PieceColor? {
        val x0 = left.coerceIn(0, w - 1)
        val x1 = right.coerceIn(x0 + 1, w)
        val y0 = top.coerceIn(0, h - 1)
        val y1 = bottom.coerceIn(y0 + 1, h)
        val stepX = maxOf(1, (x1 - x0) / 14)
        val stepY = maxOf(1, (y1 - y0) / 6)

        val counts = IntArray(PieceColor.entries.size)
        var total = 0
        for (y in y0 until y1 step stepY) {
            val rowOff = y * w
            for (x in x0 until x1 step stepX) {
                if (exBounds.isNotEmpty() && isExcludedPixel(x, y, exBounds)) continue
                total++
                decodeHsv(pixels[rowOff + x]) { hh, ss, vv ->
                    if (ss >= 0.58f && vv >= 0.52f) {
                        val res = HsvClassifier.classify(
                            hsv = HsvColor(hh, ss, vv),
                            activePalette = PieceColor.PALETTE_6,
                            prototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
                            confidenceThreshold = 0.74f
                        )
                        val c = res.color
                        if (c != null && c != PieceColor.WHITE) {
                            counts[c.ordinal]++
                        }
                    }
                }
            }
        }
        if (total < 14) return null
        var topIdx = -1
        var topCount = 0
        var secondCount = 0
        for (i in counts.indices) {
            val cnt = counts[i]
            if (cnt > topCount) {
                secondCount = topCount
                topCount = cnt
                topIdx = i
            } else if (cnt > secondCount) {
                secondCount = cnt
            }
        }
        if (topIdx < 0) return null
        return if (topCount >= maxOf(6, total / 4) && topCount >= secondCount * 3) {
            PieceColor.entries[topIdx]
        } else {
            null
        }
    }

    private fun rectOverlapFraction(
        excludes: List<NormalizedRoi>,
        l: Float,
        t: Float,
        r: Float,
        b: Float
    ): Float {
        if (excludes.isEmpty() || r <= l || b <= t) return 0f
        if (excludes.size == 1) {
            val ex = excludes[0]
            val area = (r - l) * (b - t)
            if (area <= 1e-5f) return 0f
            val ixL = maxOf(l, ex.left)
            val ixT = maxOf(t, ex.top)
            val ixR = minOf(r, ex.right)
            val ixB = minOf(b, ex.bottom)
            if (ixR <= ixL || ixB <= ixT) return 0f
            return (((ixR - ixL) * (ixB - ixT)) / area).coerceIn(0f, 1f)
        }
        // Sampled union overlap avoids double-counting when multiple overlay pills intersect
        val grid = 8
        var hit = 0
        val dx = (r - l) / grid
        val dy = (b - t) / grid
        for (gy in 0 until grid) {
            val py = t + (gy + 0.5f) * dy
            for (gx in 0 until grid) {
                val px = l + (gx + 0.5f) * dx
                if (excludes.any { px in it.left..it.right && py in it.top..it.bottom }) {
                    hit++
                }
            }
        }
        return (hit.toFloat() / (grid * grid)).coerceIn(0f, 1f)
    }
}
