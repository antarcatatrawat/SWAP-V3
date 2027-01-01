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
            val maskedTopCrop = maskCropForExcludes(
                rawCrop = rawTopCrop,
                cropTopPx = statusBarSkip,
                fullWidth = fullFrame.width,
                fullHeight = fullFrame.height,
                excludeRects = validExcludes
            )
            val topTarget = maskedTopCrop ?: rawTopCrop
            val ownedTopBitmaps = buildList {
                if (maskedTopCrop != null && maskedTopCrop !== rawTopCrop && maskedTopCrop !== fullFrame) {
                    add(maskedTopCrop)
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
                excludeRects = validExcludes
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
            val maskedBottomCrop = maskCropForExcludes(
                rawCrop = rawBottomCrop,
                cropTopPx = bottomStart,
                fullWidth = fullFrame.width,
                fullHeight = fullFrame.height,
                excludeRects = validExcludes
            )
            val bottomTarget = maskedBottomCrop ?: rawBottomCrop
            val ownedBottomBitmaps = buildList {
                if (maskedBottomCrop != null && maskedBottomCrop !== rawBottomCrop && maskedBottomCrop !== fullFrame) {
                    add(maskedBottomCrop)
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
                    textParts += txt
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

    private fun maskCropForExcludes(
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
        if (rectsPx.isEmpty()) return null
        val mutable = rawCrop.copy(Bitmap.Config.ARGB_8888, true) ?: return null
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
        excludeRects: List<NormalizedRoi>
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
                            val t = block.text.trim()
                            if (t.isEmpty()) continue
                            val box = block.boundingBox
                            if (box != null && isCropBoxExcluded(
                                    cxPx = box.exactCenterX(),
                                    cyPx = box.exactCenterY(),
                                    cropTopPx = cropTopPx,
                                    fullWidth = fullWidth,
                                    fullHeight = fullHeight,
                                    excludeRects = excludeRects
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
                                    cxFrac < 0.36f -> left += t
                                    cxFrac > 0.64f -> right += t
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
                            val t = block.text.trim()
                            if (t.isEmpty()) continue
                            val box = block.boundingBox
                            if (box != null && isCropBoxExcluded(
                                    cxPx = box.exactCenterX(),
                                    cyPx = box.exactCenterY(),
                                    cropTopPx = cropTopPx,
                                    fullWidth = fullWidth,
                                    fullHeight = fullHeight,
                                    excludeRects = excludeRects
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

        internal fun isCropBoxExcluded(
            cxPx: Float,
            cyPx: Float,
            cropTopPx: Int,
            fullWidth: Int,
            fullHeight: Int,
            excludeRects: List<NormalizedRoi>
        ): Boolean {
            if (fullWidth <= 0 || fullHeight <= 0 || excludeRects.isEmpty()) return false
            val nx = cxPx / fullWidth.toFloat()
            val ny = (cropTopPx + cyPx) / fullHeight.toFloat()
            return excludeRects.any { r -> r.isValidExclude() && nx in r.left..r.right && ny in r.top..r.bottom }
        }
    }
}
