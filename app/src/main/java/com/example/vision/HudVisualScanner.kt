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
    val hasBottomTrayVisible: Boolean = false,
    val boosterIconSig: IconVisualSignature? = null,
    val perk1IconSig: IconVisualSignature? = null,
    val perk2IconSig: IconVisualSignature? = null
)

data class HudAnchorBands(
    val leftMinFrac: Float,
    val leftMaxFrac: Float,
    val centerMinFrac: Float,
    val centerMaxFrac: Float,
    val rightMinFrac: Float,
    val rightMaxFrac: Float,
    val trayMinFrac: Float,
    val trayMaxFrac: Float
)

object HudVisualScanner {

    /**
     * Computes adaptive normalized horizontal HUD bands anchored to the detected board ROI.
     * Preserves standard 20:9 portrait phone bounds while keeping tablet/foldable letterboxed
     * score cards and bottom trays tightly aligned with the board edges.
     */
    fun computeHudAnchorBands(
        imageWidth: Int,
        imageHeight: Int,
        roi: NormalizedRoi
    ): HudAnchorBands {
        val aspect = if (imageHeight > 0) imageWidth.toFloat() / imageHeight.toFloat() else 0.5f
        val roiW = (roi.right - roi.left).coerceIn(0.25f, 1.0f)
        // Standard phones (~9:16..20:9) fill nearly full width; wide tablets letterbox the board
        val isWideOrLetterboxed = aspect >= 0.68f || roiW < 0.78f
        if (!isWideOrLetterboxed) {
            return HudAnchorBands(
                leftMinFrac = 0.04f,
                leftMaxFrac = 0.36f,
                centerMinFrac = 0.37f,
                centerMaxFrac = 0.63f,
                rightMinFrac = 0.64f,
                rightMaxFrac = 0.96f,
                trayMinFrac = 0.06f,
                trayMaxFrac = 0.94f
            )
        }
        val pad = (roiW * 0.05f).coerceIn(0.01f, 0.04f)
        val bandL = (roi.left - pad).coerceIn(0.02f, 0.45f)
        val bandR = (roi.right + pad).coerceIn(bandL + 0.35f, 0.98f)
        val span = bandR - bandL
        return HudAnchorBands(
            leftMinFrac = bandL,
            leftMaxFrac = (bandL + span * 0.34f).coerceIn(bandL + 0.10f, 0.48f),
            centerMinFrac = (bandL + span * 0.35f).coerceIn(0.20f, 0.60f),
            centerMaxFrac = (bandL + span * 0.65f).coerceIn(0.40f, 0.80f),
            rightMinFrac = (bandL + span * 0.66f).coerceIn(0.52f, bandR - 0.10f),
            rightMaxFrac = bandR,
            trayMinFrac = bandL,
            trayMaxFrac = bandR
        )
    }

    fun scan(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        roi: NormalizedRoi,
        excludeRect: NormalizedRoi? = null,
        excludeRects: List<NormalizedRoi> = emptyList(),
        isColorBlindAssist: Boolean = false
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

        val bands = computeHudAnchorBands(imageWidth, imageHeight, roi)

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
            val leftStats = scanRegionStats(argbPixels, imageWidth, imageHeight, (bands.leftMinFrac * imageWidth).toInt(), statusSkipY, (bands.leftMaxFrac * imageWidth).toInt(), topEndY, exBounds)
            val centerStats = scanRegionStats(argbPixels, imageWidth, imageHeight, (bands.centerMinFrac * imageWidth).toInt(), statusSkipY, (bands.centerMaxFrac * imageWidth).toInt(), topEndY, exBounds)
            val rightStats = scanRegionStats(argbPixels, imageWidth, imageHeight, (bands.rightMinFrac * imageWidth).toInt(), statusSkipY, (bands.rightMaxFrac * imageWidth).toInt(), topEndY, exBounds)

            // Dual score cards: strong UI activity on BOTH left and right sides
            hasDualCards = leftStats.vibrantOrBrightRatio >= 0.14f &&
                rightStats.vibrantOrBrightRatio >= 0.14f &&
                centerStats.cyanRatio < 0.30f

            // Solo single bar: horizontal bar stretching across center-top
            hasSingleBar = !hasDualCards && (centerStats.vibrantOrBrightRatio >= 0.18f || leftStats.vibrantOrBrightRatio >= 0.16f)

            // Cosmic Rush Oxygen bar: wide bright cyan concentration across top HUD
            val spanL = ((bands.leftMinFrac + 0.10f * (bands.rightMaxFrac - bands.leftMinFrac)) * imageWidth).toInt()
            val spanR = ((bands.rightMaxFrac - 0.10f * (bands.rightMaxFrac - bands.leftMinFrac)) * imageWidth).toInt()
            val topSpanStats = scanRegionStats(argbPixels, imageWidth, imageHeight, spanL, statusSkipY, spanR, topEndY, exBounds)
            hasOxygen = topSpanStats.cyanRatio >= 0.14f

            // Knockout Dual HP bars: green left + red right
            hasHpBars = leftStats.greenRatio >= 0.10f && rightStats.redRatio >= 0.10f

            // Visual turn highlight in PvP: glowing/bright frame stronger on right than left,
            // guarded against floating bar / marker occlusion (excludes) on BOTH cards.
            if (hasDualCards && leftStats.sampleCount >= 12 && rightStats.sampleCount >= 12 &&
                leftStats.vibrantOrBrightRatio >= 0.14f && rightStats.brightGlowRatio >= 0.20f
            ) {
                val leftBarOverlap = rectOverlapFraction(
                    excludes,
                    bands.leftMinFrac,
                    statusSkipY.toFloat() / imageHeight,
                    bands.leftMaxFrac,
                    topEndY.toFloat() / imageHeight
                )
                val rightBarOverlap = rectOverlapFraction(
                    excludes,
                    bands.rightMinFrac,
                    statusSkipY.toFloat() / imageHeight,
                    bands.rightMaxFrac,
                    topEndY.toFloat() / imageHeight
                )
                if (leftBarOverlap < 0.25f && rightBarOverlap < 0.25f) {
                    val leftActivity = leftStats.brightGlowRatio + leftStats.goldRatio * 0.8f
                    val rightActivity = rightStats.brightGlowRatio + rightStats.goldRatio * 0.8f
                    oppTurnVisual = rightActivity > leftActivity + 0.28f &&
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
                val swL = (bands.centerMinFrac + 0.03f).coerceAtMost(0.45f)
                val swR = (bands.centerMaxFrac - 0.03f).coerceAtLeast(swL + 0.10f)
                hotColorHint = detectDominantColorSwatch(
                    argbPixels, imageWidth, imageHeight,
                    (swL * imageWidth).toInt(), swatchTop,
                    (swR * imageWidth).toInt(), topEndY,
                    exBounds,
                    isColorBlindAssist = isColorBlindAssist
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
        var boosterIconSig: IconVisualSignature? = null
        var perk1IconSig: IconVisualSignature? = null
        var perk2IconSig: IconVisualSignature? = null

        if (bottomEndY - bottomStartY >= 16) {
            val trayH = bottomEndY - bottomStartY
            val traySpan = (bands.trayMaxFrac - bands.trayMinFrac).coerceAtLeast(0.40f)
            fun trayX(rel: Float): Int = ((bands.trayMinFrac + rel * traySpan) * imageWidth).toInt()

            val barBandTop = bottomStartY + (trayH * 0.08f).toInt()
            val barBandBot = bottomStartY + (trayH * 0.78f).toInt()
            val boosterStats = scanRegionStats(
                argbPixels, imageWidth, imageHeight,
                trayX(0.02f), barBandTop,
                trayX(0.45f), barBandBot,
                exBounds
            )

            // Scan horizontal charge bar strip along bottom track (shifted right of left icon rim to prevent artwork bleed)
            val chargeStripTop = bottomStartY + (trayH * 0.58f).toInt()
            val chargeStripBot = bottomStartY + (trayH * 0.90f).toInt()
            val chargeScan = scanBoosterChargeBar(
                argbPixels, imageWidth, imageHeight,
                trayX(0.14f), chargeStripTop,
                trayX(0.45f), chargeStripBot,
                exBounds
            )
            boosterFill = chargeScan.fillRatio
            visualReady = chargeScan.isFullReadyGlow ||
                (boosterFill >= 0.92f && (boosterStats.goldRatio >= 0.12f || boosterStats.brightCyanOrBlueRatio >= 0.38f))

            tierHint = classifyTierFromTrayStats(boosterStats)

            val perkTop = bottomStartY + (trayH * 0.12f).toInt()
            val perkBot = bottomStartY + (trayH * 0.82f).toInt()
            val p1L = trayX(0.54f)
            val p1R = trayX(0.75f)
            val p2L = trayX(0.78f)
            val p2R = trayX(0.99f)
            val perk1Stats = scanRegionStats(argbPixels, imageWidth, imageHeight, p1L, perkTop, p1R, perkBot, exBounds)
            val perk2Stats = scanRegionStats(argbPixels, imageWidth, imageHeight, p2L, perkTop, p2R, perkBot, exBounds)

            trayVisible = boosterStats.sampleCount > 0 && (boosterStats.vibrantOrBrightRatio >= 0.06f || boosterFill > 0f || perk1Stats.vibrantOrBrightRatio >= 0.06f)
            if (trayVisible) {
                perk1Avail = classifyPerkSlotAvailability(perk1Stats)
                perk2Avail = classifyPerkSlotAvailability(perk2Stats)
                boosterIconSig = VisualLoadoutMatcher.extractSignature(
                    argbPixels, imageWidth, imageHeight,
                    trayX(0.02f), barBandTop, trayX(0.28f), barBandBot, exBounds
                ).takeIf { it.validSamples >= 12 }
                perk1IconSig = VisualLoadoutMatcher.extractSignature(
                    argbPixels, imageWidth, imageHeight,
                    p1L, perkTop, p1R, perkBot, exBounds
                ).takeIf { it.validSamples >= 8 }
                perk2IconSig = VisualLoadoutMatcher.extractSignature(
                    argbPixels, imageWidth, imageHeight,
                    p2L, perkTop, p2R, perkBot, exBounds
                ).takeIf { it.validSamples >= 8 }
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
            hasBottomTrayVisible = trayVisible,
            boosterIconSig = boosterIconSig,
            perk1IconSig = perk1IconSig,
            perk2IconSig = perk2IconSig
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
        var activeCols = 0
        var blueCols = 0
        var goldGlowCols = 0
        var contiguousPrefix = 0
        var gapUsed = false
        var stopped = false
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
                val isBlue = blueHits * 3 >= samples
                val isGold = goldHits * 3 >= samples
                if (isBlue) blueCols++
                if (isGold) goldGlowCols++
                if (!stopped) {
                    if (isBlue || isGold) {
                        contiguousPrefix++
                        gapUsed = false
                    } else if (!gapUsed && contiguousPrefix > 0) {
                        gapUsed = true
                    } else {
                        stopped = true
                    }
                }
            }
        }
        val ratio = if (activeCols == 0) 0f else (contiguousPrefix.toFloat() / activeCols).coerceIn(0f, 1f)
        val readyGlow = (activeCols >= 6 && (goldGlowCols.toFloat() / activeCols) >= 0.45f) ||
            (activeCols >= 6 && ratio >= 0.92f && (blueCols >= activeCols * 0.85f || goldGlowCols >= 2))
        return ChargeBarScan(ratio, readyGlow)
    }

    private fun classifyPerkSlotAvailability(stats: RegionStats): Boolean? {
        if (stats.sampleCount < 6) return null
        if (stats.meanSaturation >= 0.20f && stats.vibrantOrBrightRatio >= 0.14f) return true
        // Blank black shadow/loading tray -> uncertain (null) rather than latching "Used"
        if (stats.meanValue < 0.14f || (stats.meanValue < 0.22f && stats.meanSaturation < 0.08f)) return null
        // Clear dimmed greyed socket -> Used (false)
        if (stats.meanValue >= 0.15f && stats.vibrantOrBrightRatio < 0.12f) return false
        return null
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
        exBounds: IntArray,
        isColorBlindAssist: Boolean = false
    ): PieceColor? {
        val x0 = left.coerceIn(0, w - 1)
        val x1 = right.coerceIn(x0 + 1, w)
        val y0 = top.coerceIn(0, h - 1)
        val y1 = bottom.coerceIn(y0 + 1, h)
        val stepX = maxOf(1, (x1 - x0) / 14)
        val stepY = maxOf(1, (y1 - y0) / 6)

        val protos = if (isColorBlindAssist) {
            HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
        } else {
            HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        }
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
                            prototypes = protos,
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
