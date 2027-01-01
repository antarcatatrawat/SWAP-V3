package com.example.vision

import com.example.model.PieceColor
import com.example.model.SpecialType

/**
 * Lightweight facade over pluggable [TileClassifier] (defaults to [TemplateEdgeTileClassifier]).
 * A future offline tiny-CNN INT8 model (LiteRT/TFLite) can be installed via [setClassifier]
 * without changing any callers.
 */
data class SpecialDetection(
    val type: SpecialType?,
    val confidence: Float
)

object SpecialDetector {

    private val templateClassifier = TemplateEdgeTileClassifier()
    private val ensembleClassifier = EnsembleTileClassifier(
        primary = templateClassifier,
        secondary = StructuralShapeTileChecker()
    )

    @Volatile
    private var customClassifier: TileClassifier? = null

    @Volatile
    private var activeClassifier: TileClassifier = templateClassifier

    fun setClassifier(classifier: TileClassifier) {
        customClassifier = classifier
        activeClassifier = classifier
    }

    fun setNeuralBackend(backend: Int8TileModelBackend, useEnsembleCrossCheck: Boolean = true) {
        val neural = Int8TileClassifierPlugin(backend = backend)
        val resolved = if (useEnsembleCrossCheck) {
            EnsembleTileClassifier(primary = neural, secondary = StructuralShapeTileChecker())
        } else {
            neural
        }
        customClassifier = resolved
        activeClassifier = resolved
    }

    fun enableEnsembleCrossCheck(enabled: Boolean = true) {
        customClassifier = null
        activeClassifier = if (enabled) ensembleClassifier else templateClassifier
    }

    fun resetToDefaultClassifier() {
        customClassifier = null
        activeClassifier = templateClassifier
    }

    fun activeClassifierName(): String = activeClassifier.name

    fun detect(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        left: Int,
        top: Int,
        cellW: Int,
        cellH: Int,
        baseColor: PieceColor?,
        detectMushrooms: Boolean,
        excludeRects: List<NormalizedRoi> = emptyList(),
        enableFrozenFeudDetection: Boolean = false,
        isColorBlindAssist: Boolean = false,
        enableCrossCheckOverride: Boolean? = null
    ): SpecialDetection = detectTile(
        argbPixels = argbPixels,
        imageWidth = imageWidth,
        imageHeight = imageHeight,
        left = left,
        top = top,
        cellW = cellW,
        cellH = cellH,
        baseColor = baseColor,
        detectMushrooms = detectMushrooms,
        excludeBounds = toExcludeBounds(excludeRects, imageWidth, imageHeight),
        enableFrozenFeudDetection = enableFrozenFeudDetection,
        isColorBlindAssist = isColorBlindAssist,
        enableCrossCheckOverride = enableCrossCheckOverride
    ).special

    fun detectTile(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        left: Int,
        top: Int,
        cellW: Int,
        cellH: Int,
        baseColor: PieceColor?,
        detectMushrooms: Boolean,
        excludeBounds: IntArray = IntArray(0),
        enableFrozenFeudDetection: Boolean = false,
        isColorBlindAssist: Boolean = false,
        enableCrossCheckOverride: Boolean? = null
    ): TileClassificationResult {
        val classifier = customClassifier ?: when (enableCrossCheckOverride) {
            true -> ensembleClassifier
            false -> templateClassifier
            null -> activeClassifier
        }
        return classifier.classifyTile(
            TileCropInput(
                argbPixels = argbPixels,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
                left = left,
                top = top,
                cellW = cellW,
                cellH = cellH,
                baseColor = baseColor,
                detectMushrooms = detectMushrooms,
                enableFrozenFeudDetection = enableFrozenFeudDetection,
                isColorBlindAssist = isColorBlindAssist,
                excludeBounds = excludeBounds
            )
        )
    }

    private fun toExcludeBounds(
        excludeRects: List<NormalizedRoi>,
        imageWidth: Int,
        imageHeight: Int
    ): IntArray {
        val validCount = excludeRects.count { it.isValidExclude() }
        if (validCount == 0 || imageWidth <= 0 || imageHeight <= 0) return IntArray(0)
        val arr = IntArray(validCount * 4)
        var k = 0
        for (er in excludeRects) {
            if (!er.isValidExclude()) continue
            arr[k++] = (er.left * imageWidth).toInt()
            arr[k++] = (er.top * imageHeight).toInt()
            arr[k++] = (er.right * imageWidth).toInt()
            arr[k++] = (er.bottom * imageHeight).toInt()
        }
        return arr
    }
}
