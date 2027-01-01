package com.example.vision

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Bundled offline ML Kit Latin text recognizer reading strictly the HUD bands
 * above/below the board ROI so board letters or decorations never pollute OCR,
 * while masking out advisor overlay pills and the floating control bar.
 */
data class HudOcrBundle(
    val snapshot: HudSnapshot,
    val bannerText: String = "",
    val loadoutText: String = "",
    val boosterCharge: BoosterChargeReading? = null,
    val leftHudText: String = "",
    val centerHudText: String = "",
    val rightHudText: String = ""
)

class HudOcrReader : AutoCloseable {

    internal data class OcrTokenSample(
        val text: String,
        val confidence: Float,
        val heightPx: Int
    )

    private val recognizerLock = Any()
    private var recognizerInstance: com.google.mlkit.vision.text.TextRecognizer? = null
    private val inFlightTasks = AtomicInteger(0)
    private val closeRequested = AtomicBoolean(false)

    private val maskPaint = Paint().apply {
        color = MASK_COLOR_ARGB
        style = Paint.Style.FILL
    }

    private fun acquireRecognizer(): com.google.mlkit.vision.text.TextRecognizer? {
        if (closeRequested.get()) return null
        return synchronized(recognizerLock) {
            if (closeRequested.get()) return null
            recognizerInstance ?: TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).also {
                recognizerInstance = it
            }
        }
    }

    private fun closeRecognizerNow() {
        synchronized(recognizerLock) {
            recognizerInstance?.let { rec ->
                try {
                    rec.close()
                } catch (e: Exception) {
                    Log.w(TAG, "Gagal menutup OCR recognizer: ${e.message}")
                }
                recognizerInstance = null
            }
        }
    }

    private fun recycleOwnedBitmaps(ownedBitmaps: List<Bitmap>, recycledFlag: AtomicBoolean) {
        if (recycledFlag.compareAndSet(false, true)) {
            for (bmp in ownedBitmaps) {
                if (!bmp.isRecycled) bmp.recycle()
            }
        }
    }

    private fun finishTaskAndMaybeClose(ownedBitmaps: List<Bitmap>, recycledFlag: AtomicBoolean) {
        recycleOwnedBitmaps(ownedBitmaps, recycledFlag)
        if (inFlightTasks.decrementAndGet() <= 0 && closeRequested.get()) {
            closeRecognizerNow()
        }
    }

    suspend fun readHudBundle(
        fullFrame: Bitmap,
        roi: NormalizedRoi,
        isPvP: Boolean,
        isHpMode: Boolean,
        readLoadoutBand: Boolean,
        excludeRects: List<NormalizedRoi> = emptyList()
    ): HudOcrBundle {
        if (closeRequested.get() || fullFrame.isRecycled || fullFrame.width <= 0 || fullFrame.height <= 0) {
            return HudOcrBundle(
                snapshot = HudOcrParser.parse("", isPvP = isPvP, isHpMode = isHpMode),
                bannerText = "",
                loadoutText = "",
                boosterCharge = null
            )
        }
        val validExcludes = excludeRects.filter { it.isValidExclude() }
        val bands = HudVisualScanner.computeHudAnchorBands(fullFrame.width, fullFrame.height, roi)
        val statusBarSkip = (fullFrame.height * 0.042f).toInt().coerceIn(0, fullFrame.height / 6)
        val topEnd = ((roi.top - 0.01f) * fullFrame.height).toInt().coerceIn(statusBarSkip, fullFrame.height)
        val topHeight = (topEnd - statusBarSkip).coerceAtLeast(0)
        val bottomStart = ((roi.bottom + 0.01f) * fullFrame.height).toInt().coerceIn(0, fullFrame.height)
        val bottomHeight = (fullFrame.height - bottomStart).coerceAtLeast(0)

        val textParts = mutableListOf<String>()
        var bannerText = ""
        var loadoutText = ""
        var boosterCharge: BoosterChargeReading? = null
        var leftHudText = ""
        var centerHudText = ""
        var rightHudText = ""

        if (topHeight >= 32 && !closeRequested.get()) {
            val rawTopCrop = Bitmap.createBitmap(fullFrame, 0, statusBarSkip, fullFrame.width, topHeight)
            val maskedOrEnhancedTop = prepareOcrTargetCrop(
                rawCrop = rawTopCrop,
                cropTopPx = statusBarSkip,
                fullWidth = fullFrame.width,
                fullHeight = fullFrame.height,
                excludeRects = validExcludes
            )
            val topTarget = maskedOrEnhancedTop ?: rawTopCrop
            val ownedTopBitmaps = buildList {
                if (maskedOrEnhancedTop != null && maskedOrEnhancedTop !== rawTopCrop && maskedOrEnhancedTop !== fullFrame) {
                    add(maskedOrEnhancedTop)
                }
                if (rawTopCrop !== fullFrame) {
                    add(rawTopCrop)
                }
            }
            val parsedTop = recognizeTopBlocks(
                bitmap = topTarget,
                ownedBitmaps = ownedTopBitmaps,
                cropTopPx = statusBarSkip,
                fullWidth = fullFrame.width,
                fullHeight = fullFrame.height,
                excludeRects = validExcludes,
                leftMaxFrac = bands.leftMaxFrac,
                rightMinFrac = bands.rightMinFrac
            )
            bannerText = parsedTop.fullText
            leftHudText = parsedTop.leftText
            centerHudText = parsedTop.centerText
            rightHudText = parsedTop.rightText
            if (parsedTop.fullText.isNotBlank()) {
                textParts += parsedTop.fullText
            }
        }

        // Scan bottom tray for booster charge (x/y) & short loadout labels without polluting PvP scores
        if (bottomHeight >= 24 && !closeRequested.get()) {
            val rawBottomCrop = Bitmap.createBitmap(fullFrame, 0, bottomStart, fullFrame.width, bottomHeight)
            val maskedOrEnhancedBottom = prepareOcrTargetCrop(
                rawCrop = rawBottomCrop,
                cropTopPx = bottomStart,
                fullWidth = fullFrame.width,
                fullHeight = fullFrame.height,
                excludeRects = validExcludes
            )
            val bottomTarget = maskedOrEnhancedBottom ?: rawBottomCrop
            val ownedBottomBitmaps = buildList {
                if (maskedOrEnhancedBottom != null && maskedOrEnhancedBottom !== rawBottomCrop && maskedOrEnhancedBottom !== fullFrame) {
                    add(maskedOrEnhancedBottom)
                }
                if (rawBottomCrop !== fullFrame) {
                    add(rawBottomCrop)
                }
            }
            val txt = recognizeBottomBitmap(
                bitmap = bottomTarget,
                ownedBitmaps = ownedBottomBitmaps,
                cropTopPx = bottomStart,
                fullWidth = fullFrame.width,
                fullHeight = fullFrame.height,
                excludeRects = validExcludes
            )
            if (txt.isNotBlank()) {
                boosterCharge = HudOcrParser.parseBoosterCharge(txt)
                // Expose loadout text whenever lobby OR bottom tray contains identifiable names
                if (readLoadoutBand || txt.any { it.isLetter() }) {
                    loadoutText = txt
                }
                if (!isPvP) {
                    val explicitTarget = Regex("""\b\d{1,3}(?:[.,]\d{3})*\s*/\s*\d{2,7}\b""").find(txt)?.value
                    if (explicitTarget != null) {
                        val den = HudOcrParser.parseLocaleInt(explicitTarget.substringAfter('/'))
                        if (den != null && den >= 25) {
                            textParts += explicitTarget
                        }
                    }
                }
            }
        }

        val combined = textParts.joinToString("\n")
        var snapshot = HudOcrParser.parse(combined, isPvP = isPvP, isHpMode = isHpMode)

        // Refine PvP player vs opponent scores using Left/Right bounding-box separation (accepts 0..9 scores)
        if (isPvP && !isHpMode && (leftHudText.isNotBlank() || rightHudText.isNotBlank())) {
            val leftSnap = if (leftHudText.isNotBlank()) {
                HudOcrParser.parse(leftHudText, isPvP = false, isHpMode = false, allowSingleDigitScore = true)
            } else null
            val rightSnap = if (rightHudText.isNotBlank()) {
                HudOcrParser.parse(rightHudText, isPvP = false, isHpMode = false, allowSingleDigitScore = true)
            } else null
            val pScore = leftSnap?.currentScore
            val oScore = rightSnap?.currentScore
            if (pScore != null || oScore != null) {
                snapshot = snapshot.copy(
                    currentScore = pScore ?: snapshot.currentScore,
                    opponentScore = oScore ?: snapshot.opponentScore
                )
            }
        }

        return HudOcrBundle(
            snapshot = snapshot,
            bannerText = bannerText,
            loadoutText = loadoutText,
            boosterCharge = boosterCharge,
            leftHudText = leftHudText,
            centerHudText = centerHudText,
            rightHudText = rightHudText
        )
    }

    private fun prepareOcrTargetCrop(
        rawCrop: Bitmap,
        cropTopPx: Int,
        fullWidth: Int,
        fullHeight: Int,
        excludeRects: List<NormalizedRoi>
    ): Bitmap? {
        val rectsPx = computeCropMaskRects(
            cropWidth = rawCrop.width,
            cropHeight = rawCrop.height,
            cropTopPx = cropTopPx,
            fullWidth = fullWidth,
            fullHeight = fullHeight,
            excludeRects = excludeRects
        )
        val cw = rawCrop.width
        val ch = rawCrop.height
        val shouldEnhance = cw * ch in 256..1_200_000
        if (rectsPx.isEmpty() && !shouldEnhance) return null
        val mutable = rawCrop.copy(Bitmap.Config.ARGB_8888, true) ?: return null
        if (shouldEnhance) {
            val px = IntArray(cw * ch)
            mutable.getPixels(px, 0, cw, 0, 0, cw, ch)
            val enhanced = preprocessCropPixels(px, cw, ch)
            mutable.setPixels(enhanced, 0, cw, 0, 0, cw, ch)
        }
        if (rectsPx.isNotEmpty()) {
            val canvas = Canvas(mutable)
            for (rect in rectsPx) {
                canvas.drawRect(
                    rect[0].toFloat(),
                    rect[1].toFloat(),
                    rect[2].toFloat(),
                    rect[3].toFloat(),
                    maskPaint
                )
            }
        }
        return mutable
    }

    private data class TopBlocksResult(
        val fullText: String,
        val leftText: String,
        val centerText: String,
        val rightText: String
    )

    private suspend fun recognizeTopBlocks(
        bitmap: Bitmap,
        ownedBitmaps: List<Bitmap>,
        cropTopPx: Int,
        fullWidth: Int,
        fullHeight: Int,
        excludeRects: List<NormalizedRoi>,
        leftMaxFrac: Float = 0.36f,
        rightMinFrac: Float = 0.64f
    ): TopBlocksResult =
        suspendCancellableCoroutine { cont ->
            val recycledFlag = AtomicBoolean(false)
            val rec = acquireRecognizer()
            if (rec == null || bitmap.isRecycled) {
                recycleOwnedBitmaps(ownedBitmaps, recycledFlag)
                if (cont.isActive) cont.resume(TopBlocksResult("", "", "", ""))
                return@suspendCancellableCoroutine
            }

            cont.invokeOnCancellation {
                // Keep crop bitmaps alive until ML Kit finishes in addOnCompleteListener
            }

            inFlightTasks.incrementAndGet()
            try {
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                val w = bitmap.width.coerceAtLeast(1).toFloat()
                rec.process(inputImage)
                    .addOnSuccessListener { result ->
                        val allAllowed = mutableListOf<String>()
                        val left = mutableListOf<String>()
                        val center = mutableListOf<String>()
                        val right = mutableListOf<String>()
                        for (block in result.textBlocks) {
                            val t = extractConfidentBlockText(block)
                            if (t.isEmpty()) continue
                            val box = block.boundingBox
                            if (box != null && isCropBoxExcluded(
                                    cxPx = box.exactCenterX(),
                                    cyPx = box.exactCenterY(),
                                    cropTopPx = cropTopPx,
                                    fullWidth = fullWidth,
                                    fullHeight = fullHeight,
                                    excludeRects = excludeRects,
                                    boxLeftPx = box.left.toFloat(),
                                    boxTopPx = box.top.toFloat(),
                                    boxRightPx = box.right.toFloat(),
                                    boxBottomPx = box.bottom.toFloat()
                                )
                            ) {
                                continue
                            }
                            allAllowed += t
                            if (box == null) {
                                center += t
                            } else {
                                val cxFrac = box.exactCenterX() / w
                                when {
                                    cxFrac < leftMaxFrac -> left += t
                                    cxFrac > rightMinFrac -> right += t
                                    else -> center += t
                                }
                            }
                        }
                        if (cont.isActive) {
                            cont.resume(
                                TopBlocksResult(
                                    fullText = allAllowed.joinToString("\n"),
                                    leftText = left.joinToString(" "),
                                    centerText = center.joinToString(" "),
                                    rightText = right.joinToString(" ")
                                )
                            )
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "ML Kit OCR gagal: ${e.message}")
                        if (cont.isActive) cont.resume(TopBlocksResult("", "", "", ""))
                    }
                    .addOnCanceledListener {
                        if (cont.isActive) cont.resume(TopBlocksResult("", "", "", ""))
                    }
                    .addOnCompleteListener {
                        finishTaskAndMaybeClose(ownedBitmaps, recycledFlag)
                    }
            } catch (e: Exception) {
                Log.w(TAG, "ML Kit OCR exception: ${e.message}")
                finishTaskAndMaybeClose(ownedBitmaps, recycledFlag)
                if (cont.isActive) cont.resume(TopBlocksResult("", "", "", ""))
            }
        }

    private suspend fun recognizeBottomBitmap(
        bitmap: Bitmap,
        ownedBitmaps: List<Bitmap>,
        cropTopPx: Int,
        fullWidth: Int,
        fullHeight: Int,
        excludeRects: List<NormalizedRoi>
    ): String =
        suspendCancellableCoroutine { cont ->
            val recycledFlag = AtomicBoolean(false)
            val rec = acquireRecognizer()
            if (rec == null || bitmap.isRecycled) {
                recycleOwnedBitmaps(ownedBitmaps, recycledFlag)
                if (cont.isActive) cont.resume("")
                return@suspendCancellableCoroutine
            }

            cont.invokeOnCancellation {
                // Keep crop bitmaps alive until ML Kit finishes in addOnCompleteListener
            }

            inFlightTasks.incrementAndGet()
            try {
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                rec.process(inputImage)
                    .addOnSuccessListener { result ->
                        val allowed = ArrayList<String>(result.textBlocks.size)
                        for (block in result.textBlocks) {
                            val t = extractConfidentBlockText(block)
                            if (t.isEmpty()) continue
                            val box = block.boundingBox
                            if (box != null && isCropBoxExcluded(
                                    cxPx = box.exactCenterX(),
                                    cyPx = box.exactCenterY(),
                                    cropTopPx = cropTopPx,
                                    fullWidth = fullWidth,
                                    fullHeight = fullHeight,
                                    excludeRects = excludeRects,
                                    boxLeftPx = box.left.toFloat(),
                                    boxTopPx = box.top.toFloat(),
                                    boxRightPx = box.right.toFloat(),
                                    boxBottomPx = box.bottom.toFloat()
                                )
                            ) {
                                continue
                            }
                            allowed += t
                        }
                        if (cont.isActive) cont.resume(allowed.joinToString("\n"))
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "ML Kit OCR gagal: ${e.message}")
                        if (cont.isActive) cont.resume("")
                    }
                    .addOnCanceledListener {
                        if (cont.isActive) cont.resume("")
                    }
                    .addOnCompleteListener {
                        finishTaskAndMaybeClose(ownedBitmaps, recycledFlag)
                    }
            } catch (e: Exception) {
                Log.w(TAG, "ML Kit OCR exception: ${e.message}")
                finishTaskAndMaybeClose(ownedBitmaps, recycledFlag)
                if (cont.isActive) cont.resume("")
            }
        }

    override fun close() {
        closeRequested.set(true)
        if (inFlightTasks.get() <= 0) {
            closeRecognizerNow()
        }
    }

    companion object {
        private const val TAG = "HudOcrReader"
        private const val MASK_COLOR_ARGB = 0xFF0E1116.toInt()

        internal fun computeCropMaskRects(
            cropWidth: Int,
            cropHeight: Int,
            cropTopPx: Int,
            fullWidth: Int,
            fullHeight: Int,
            excludeRects: List<NormalizedRoi>
        ): List<IntArray> {
            if (cropWidth <= 0 || cropHeight <= 0 || fullWidth <= 0 || fullHeight <= 0 || excludeRects.isEmpty()) {
                return emptyList()
            }
            val cropBottomPx = cropTopPx + cropHeight
            val out = mutableListOf<IntArray>()
            for (r in excludeRects) {
                if (!r.isValidExclude()) continue
                val l = (r.left * fullWidth).toInt().coerceIn(0, cropWidth)
                val t = (r.top * fullHeight).toInt()
                val right = (r.right * fullWidth).toInt().coerceIn(0, cropWidth)
                val b = (r.bottom * fullHeight).toInt()
                val localT = (t - cropTopPx).coerceIn(0, cropHeight)
                val localB = (b - cropTopPx).coerceIn(0, cropHeight)
                if (right > l && localB > localT && b > cropTopPx && t < cropBottomPx) {
                    out += intArrayOf(l, localT, right, localB)
                }
            }
            return out
        }

        /**
         * Pure-JVM luminance contrast stretch + gentle 3x3 unsharp boost on HUD crops
         * so gold-on-blue `4/7` charges and stylized numerals read crisply in OCR.
         */
        internal fun preprocessCropPixels(pixels: IntArray, w: Int, h: Int): IntArray {
            if (w < 3 || h < 3 || pixels.size < w * h) return pixels.copyOf()
            val n = w * h
            val lum = IntArray(n)
            var minL = 255
            var maxL = 0
            for (i in 0 until n) {
                val px = pixels[i]
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF
                val y = (r * 77 + g * 150 + b * 29) ushr 8
                lum[i] = y
                if (y < minL) minL = y
                if (y > maxL) maxL = y
            }
            val span = (maxL - minL).coerceAtLeast(1)
            val doStretch = span in 24..210
            val out = pixels.copyOf()
            val invSpan = 255f / span
            for (y in 1 until h - 1) {
                val rowOff = y * w
                for (x in 1 until w - 1) {
                    val idx = rowOff + x
                    val centerL = lum[idx]
                    val avgNeighbor = (
                        lum[idx - w - 1] + lum[idx - w] + lum[idx - w + 1] +
                            lum[idx - 1] + lum[idx + 1] +
                            lum[idx + w - 1] + lum[idx + w] + lum[idx + w + 1]
                        ) ushr 3
                    val sharpDelta = ((centerL - avgNeighbor) * 0.45f).toInt().coerceIn(-48, 48)
                    val px = pixels[idx]
                    var r = (px ushr 16) and 0xFF
                    var g = (px ushr 8) and 0xFF
                    var b = px and 0xFF
                    if (doStretch) {
                        r = (((r - minL) * invSpan)).toInt()
                        g = (((g - minL) * invSpan)).toInt()
                        b = (((b - minL) * invSpan)).toInt()
                    }
                    r = (r + sharpDelta).coerceIn(0, 255)
                    g = (g + sharpDelta).coerceIn(0, 255)
                    b = (b + sharpDelta).coerceIn(0, 255)
                    out[idx] = (px and (0xFF shl 24)) or (r shl 16) or (g shl 8) or b
                }
            }
            return out
        }

        internal fun filterOcrElementTokens(tokens: List<OcrTokenSample>): List<String> {
            if (tokens.isEmpty()) return emptyList()
            val validHeights = tokens.mapNotNull { t -> t.heightPx.takeIf { it > 0 } }.sorted()
            val refH = if (validHeights.isNotEmpty()) {
                validHeights[((validHeights.size * 3) / 5).coerceAtMost(validHeights.lastIndex)]
            } else 0
            val out = ArrayList<String>(tokens.size)
            for (t in tokens) {
                val text = t.text.trim()
                if (text.isEmpty()) continue
                if (text.length <= 1 && t.confidence > 0f && t.confidence < 0.45f) continue
                if (refH >= 12 && t.heightPx in 1 until (refH * 0.42f).toInt()) {
                    val keepTiny = text.any { it.isDigit() || it == '/' } && t.confidence >= 0.72f
                    if (!keepTiny) continue
                }
                out += text
            }
            return out
        }

        internal fun extractConfidentBlockText(block: com.google.mlkit.vision.text.Text.TextBlock): String {
            if (block.lines.isEmpty()) return block.text.trim()
            val keptLines = ArrayList<String>(block.lines.size)
            for (line in block.lines) {
                if (line.elements.isEmpty()) {
                    val lt = line.text.trim()
                    if (lt.isNotEmpty()) keptLines += lt
                    continue
                }
                val samples = line.elements.map { el ->
                    OcrTokenSample(
                        text = el.text,
                        confidence = el.confidence,
                        heightPx = el.boundingBox?.height() ?: 0
                    )
                }
                val keptEls = filterOcrElementTokens(samples)
                if (keptEls.isNotEmpty()) {
                    keptLines += keptEls.joinToString(" ")
                }
            }
            return keptLines.joinToString("\n").trim()
        }

        internal fun isCropBoxExcluded(
            cxPx: Float,
            cyPx: Float,
            cropTopPx: Int,
            fullWidth: Int,
            fullHeight: Int,
            excludeRects: List<NormalizedRoi>,
            boxLeftPx: Float? = null,
            boxTopPx: Float? = null,
            boxRightPx: Float? = null,
            boxBottomPx: Float? = null
        ): Boolean {
            if (fullWidth <= 0 || fullHeight <= 0 || excludeRects.isEmpty()) return false
            val nx = cxPx / fullWidth.toFloat()
            val ny = (cropTopPx + cyPx) / fullHeight.toFloat()
            for (r in excludeRects) {
                if (!r.isValidExclude()) continue
                if (nx in r.left..r.right && ny in r.top..r.bottom) return true
                if (boxLeftPx != null && boxTopPx != null && boxRightPx != null && boxBottomPx != null) {
                    val bl = boxLeftPx / fullWidth.toFloat()
                    val br = boxRightPx / fullWidth.toFloat()
                    val bt = (cropTopPx + boxTopPx) / fullHeight.toFloat()
                    val bb = (cropTopPx + boxBottomPx) / fullHeight.toFloat()
                    val bArea = ((br - bl) * (bb - bt)).coerceAtLeast(0f)
                    if (bArea > 1e-6f) {
                        val ixL = maxOf(bl, r.left)
                        val ixT = maxOf(bt, r.top)
                        val ixR = minOf(br, r.right)
                        val ixB = minOf(bb, r.bottom)
                        if (ixR > ixL && ixB > ixT) {
                            val overlapFrac = ((ixR - ixL) * (ixB - ixT)) / bArea
                            if (overlapFrac >= 0.35f) return true
                        }
                    }
                }
            }
            return false
        }
    }
}
