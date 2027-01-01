package com.example.model

import android.content.Context
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.LabColor
import java.io.File

/**
 * Opt-in, 100% offline local training dataset storage inside app-private filesDir.
 * Stores bounded ring-buffers of user-corrected cell patches and observed turn transitions
 * for SAF JSON export or one-tap deletion. Zero network, zero storage permissions.
 */
data class CellPatchSample(
    val timestampMs: Long,
    val profile: String,
    val row: Int,
    val col: Int,
    val rows: Int,
    val cols: Int,
    val rawHsv: HsvColor,
    val wbCorrectedHsv: HsvColor,
    val patchLab: LabColor,
    val predictedColor: PieceColor?,
    val predictedConfidence: Float,
    val secondMargin: Float,
    val correctedColor: PieceColor
)

data class TurnOutcomeSample(
    val timestampMs: Long,
    val mode: GameMode,
    val officialModeId: String? = null,
    val modifiers: Set<ModifierId> = emptySet(),
    val rows: Int,
    val cols: Int,
    val paletteSize: Int,
    val preBoardTokens: List<String>,
    val recommendedSwap: SwapPair? = null,
    val expectedDirectPoints: Int? = null,
    val expectedEv: Double? = null,
    val expectedP25: Double? = null,
    val expectedP90: Double? = null,
    val predictedDeadRisk: Double? = null,
    val predictedExtraCascadeProb: Double? = null,
    val observedScoreDelta: Int,
    val observedPostBoardTokens: List<String>? = null
)

data class LocalTrainingDataset(
    val version: Int = CURRENT_VERSION,
    val cellPatches: List<CellPatchSample> = emptyList(),
    val turnOutcomes: List<TurnOutcomeSample> = emptyList()
) {
    companion object {
        const val CURRENT_VERSION = 1
    }
}

data class LocalDatasetStats(
    val cellSampleCount: Int = 0,
    val turnSampleCount: Int = 0,
    val totalBytes: Long = 0L
) {
    val totalSamples: Int get() = cellSampleCount + turnSampleCount
}

fun BoardState.toCompactTokenRows(): List<String> = (0 until rows).map { r ->
    (0 until cols).joinToString(" ") { c ->
        when (val cell = cellAt(r, c)) {
            is CellContent.ColorPiece -> buildString {
                if (cell.blocker.frozen) append('F')
                if (cell.blocker.locked) append('L')
                if (cell.blocker.covered) append('C')
                if (cell.blocker.counter != null) append('#').append(cell.blocker.counter)
                if (!cell.blocker.isNone) append(':')
                append(cell.color.symbol)
            }
            is CellContent.SpecialPiece -> buildString {
                append(cell.type.shortCode)
                cell.baseColor?.let { append(':').append(it.symbol) }
            }
            CellContent.Empty -> "_"
            CellContent.Unknown -> "?"
        }
    }
}

object LocalDatasetJsonCodec {

    const val MAX_JSON_CHARS = 1024 * 1024
    private const val MAX_JSON_DEPTH = 12

    fun encode(dataset: LocalTrainingDataset): String = buildString {
        append('{')
        append("\"version\":").append(dataset.version).append(',')
        append("\"cellPatches\":[")
        dataset.cellPatches.forEachIndexed { idx, s ->
            if (idx > 0) append(',')
            append('{')
            append("\"ts\":").append(s.timestampMs).append(',')
            append("\"profile\":\"").append(escapeJson(s.profile)).append("\",")
            append("\"r\":").append(s.row).append(',')
            append("\"c\":").append(s.col).append(',')
            append("\"rows\":").append(s.rows).append(',')
            append("\"cols\":").append(s.cols).append(',')
            append("\"rawHsv\":[").append(s.rawHsv.h).append(',').append(s.rawHsv.s).append(',').append(s.rawHsv.v).append("],")
            append("\"wbHsv\":[").append(s.wbCorrectedHsv.h).append(',').append(s.wbCorrectedHsv.s).append(',').append(s.wbCorrectedHsv.v).append("],")
            append("\"lab\":[").append(s.patchLab.l).append(',').append(s.patchLab.a).append(',').append(s.patchLab.b).append("],")
            append("\"pred\":").append(s.predictedColor?.let { "\"${it.name}\"" } ?: "null").append(',')
            append("\"conf\":").append(s.predictedConfidence).append(',')
            append("\"margin\":").append(s.secondMargin).append(',')
            append("\"truth\":\"").append(s.correctedColor.name).append('"')
            append('}')
        }
        append("],\"turnOutcomes\":[")
        dataset.turnOutcomes.forEachIndexed { idx, t ->
            if (idx > 0) append(',')
            append('{')
            append("\"ts\":").append(t.timestampMs).append(',')
            append("\"mode\":\"").append(t.mode.name).append("\",")
            append("\"officialModeId\":").append(t.officialModeId?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"modifiers\":").append(t.modifiers.joinToString(prefix = "[", postfix = "]") { "\"${it.name}\"" }).append(',')
            append("\"rows\":").append(t.rows).append(',')
            append("\"cols\":").append(t.cols).append(',')
            append("\"paletteSize\":").append(t.paletteSize).append(',')
            append("\"preBoard\":").append(t.preBoardTokens.joinToString(prefix = "[", postfix = "]") { "\"${escapeJson(it)}\"" }).append(',')
            append("\"swap\":").append(
                t.recommendedSwap?.let { "[${it.a.row},${it.a.col},${it.b.row},${it.b.col}]" } ?: "null"
            ).append(',')
            append("\"expDirect\":").append(t.expectedDirectPoints?.toString() ?: "null").append(',')
            append("\"expEv\":").append(t.expectedEv?.takeIf { it.isFinite() }?.toString() ?: "null").append(',')
            append("\"expP25\":").append(t.expectedP25?.takeIf { it.isFinite() }?.toString() ?: "null").append(',')
            append("\"expP90\":").append(t.expectedP90?.takeIf { it.isFinite() }?.toString() ?: "null").append(',')
            append("\"predDeadRisk\":").append(t.predictedDeadRisk?.takeIf { it.isFinite() }?.toString() ?: "null").append(',')
            append("\"predExtraCascade\":").append(t.predictedExtraCascadeProb?.takeIf { it.isFinite() }?.toString() ?: "null").append(',')
            append("\"scoreDelta\":").append(t.observedScoreDelta).append(',')
            append("\"postBoard\":").append(
                t.observedPostBoardTokens?.joinToString(prefix = "[", postfix = "]") { "\"${escapeJson(it)}\"" } ?: "null"
            )
            append('}')
        }
        append("]}")
    }

    @Suppress("UNCHECKED_CAST")
    fun decode(json: String): LocalTrainingDataset? = runCatching {
        if (json.length > MAX_JSON_CHARS) return null
        val root = DatasetMiniJsonParser(json, MAX_JSON_DEPTH).parseRootValue() as? Map<String, Any?> ?: return null
        val version = (root["version"] as? Number)?.toInt() ?: 1

        val cellPatches = (root["cellPatches"] as? List<Any?>).orEmpty().mapNotNull { item ->
            val m = item as? Map<String, Any?> ?: return@mapNotNull null
            val rawArr = m["rawHsv"] as? List<Any?> ?: return@mapNotNull null
            val wbArr = m["wbHsv"] as? List<Any?> ?: rawArr
            val labArr = m["lab"] as? List<Any?>
            val truthName = m["truth"] as? String ?: return@mapNotNull null
            val truth = PieceColor.entries.firstOrNull { it.name == truthName } ?: return@mapNotNull null
            val rawHsv = parseHsv(rawArr) ?: return@mapNotNull null
            val wbHsv = parseHsv(wbArr) ?: rawHsv
            val lab = parseLab(labArr) ?: HsvClassifier.hsvToLab(wbHsv)
            val pred = (m["pred"] as? String)?.let { p -> PieceColor.entries.firstOrNull { it.name == p } }
            CellPatchSample(
                timestampMs = (m["ts"] as? Number)?.toLong() ?: 0L,
                profile = (m["profile"] as? String) ?: "NORMAL",
                row = (m["r"] as? Number)?.toInt() ?: 0,
                col = (m["c"] as? Number)?.toInt() ?: 0,
                rows = (m["rows"] as? Number)?.toInt() ?: 7,
                cols = (m["cols"] as? Number)?.toInt() ?: 7,
                rawHsv = rawHsv,
                wbCorrectedHsv = wbHsv,
                patchLab = lab,
                predictedColor = pred,
                predictedConfidence = (m["conf"] as? Number)?.toFloat() ?: 0f,
                secondMargin = (m["margin"] as? Number)?.toFloat() ?: 0f,
                correctedColor = truth
            )
        }

        val turnOutcomes = (root["turnOutcomes"] as? List<Any?>).orEmpty().mapNotNull { item ->
            val m = item as? Map<String, Any?> ?: return@mapNotNull null
            val modeName = m["mode"] as? String ?: return@mapNotNull null
            val mode = GameMode.entries.firstOrNull { it.name == modeName } ?: return@mapNotNull null
            val preBoard = (m["preBoard"] as? List<Any?>)?.mapNotNull { it as? String } ?: return@mapNotNull null
            val mods = (m["modifiers"] as? List<Any?>).orEmpty().mapNotNull { rawMod ->
                (rawMod as? String)?.let { mn -> ModifierId.entries.firstOrNull { it.name == mn } }
            }.toSet()
            val swapArr = m["swap"] as? List<Any?>
            val swap = if (swapArr != null && swapArr.size == 4) {
                val r1 = (swapArr[0] as? Number)?.toInt()
                val c1 = (swapArr[1] as? Number)?.toInt()
                val r2 = (swapArr[2] as? Number)?.toInt()
                val c2 = (swapArr[3] as? Number)?.toInt()
                if (r1 != null && c1 != null && r2 != null && c2 != null) {
                    SwapPair(CellCoord(r1, c1), CellCoord(r2, c2))
                } else null
            } else null
            val postBoard = (m["postBoard"] as? List<Any?>)?.mapNotNull { it as? String }
            TurnOutcomeSample(
                timestampMs = (m["ts"] as? Number)?.toLong() ?: 0L,
                mode = mode,
                officialModeId = m["officialModeId"] as? String,
                modifiers = mods,
                rows = (m["rows"] as? Number)?.toInt() ?: 7,
                cols = (m["cols"] as? Number)?.toInt() ?: 7,
                paletteSize = (m["paletteSize"] as? Number)?.toInt() ?: 6,
                preBoardTokens = preBoard,
                recommendedSwap = swap,
                expectedDirectPoints = (m["expDirect"] as? Number)?.toInt(),
                expectedEv = (m["expEv"] as? Number)?.toDouble(),
                expectedP25 = (m["expP25"] as? Number)?.toDouble(),
                expectedP90 = (m["expP90"] as? Number)?.toDouble(),
                predictedDeadRisk = (m["predDeadRisk"] as? Number)?.toDouble(),
                predictedExtraCascadeProb = (m["predExtraCascade"] as? Number)?.toDouble(),
                observedScoreDelta = (m["scoreDelta"] as? Number)?.toInt() ?: 0,
                observedPostBoardTokens = postBoard
            )
        }

        LocalTrainingDataset(
            version = version,
            cellPatches = cellPatches,
            turnOutcomes = turnOutcomes
        )
    }.getOrNull()

    private fun parseHsv(raw: List<Any?>?): HsvColor? {
        if (raw == null || raw.size != 3) return null
        val h = (raw[0] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        val s = (raw[1] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        val v = (raw[2] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        return HsvColor(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), v.coerceIn(0f, 1f))
    }

    private fun parseLab(raw: List<Any?>?): LabColor? {
        if (raw == null || raw.size != 3) return null
        val l = (raw[0] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        val a = (raw[1] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        val b = (raw[2] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        return LabColor(l, a, b)
    }

    private fun escapeJson(s: String): String = buildString(s.length) {
        for (ch in s) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                else -> if (ch.code < 0x20) {
                    append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                } else {
                    append(ch)
                }
            }
        }
    }

    private class DatasetMiniJsonParser(
        private val src: String,
        private val maxDepth: Int
    ) {
        private var pos = 0
        private var depth = 0

        fun parseRootValue(): Any? {
            val value = parseValue()
            skipWs()
            if (pos < src.length) error("Trailing content at $pos")
            return value
        }

        private fun parseValue(): Any? {
            skipWs()
            if (pos >= src.length) error("Unexpected EOF")
            return when (src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> expectLiteral("true", true)
                'f' -> expectLiteral("false", false)
                'n' -> expectLiteral("null", null)
                else -> parseNumber()
            }
        }

        private fun expectLiteral(literal: String, value: Any?): Any? {
            if (!src.startsWith(literal, startIndex = pos)) error("Invalid literal at $pos")
            pos += literal.length
            return value
        }

        private fun enterContainer() {
            depth++
            if (depth > maxDepth) error("JSON nesting too deep")
        }

        private fun parseObject(): Map<String, Any?> {
            enterContainer()
            try {
                pos++
                val map = LinkedHashMap<String, Any?>()
                skipWs()
                if (pos < src.length && src[pos] == '}') { pos++; return map }
                while (pos < src.length) {
                    skipWs()
                    if (pos >= src.length || src[pos] != '"') error("Expected '\"' at $pos")
                    val key = parseString()
                    skipWs()
                    if (pos >= src.length || src[pos] != ':') error("Expected ':' at $pos")
                    pos++
                    map[key] = parseValue()
                    skipWs()
                    if (pos >= src.length) error("Unterminated object")
                    if (src[pos] == '}') { pos++; return map }
                    if (src[pos] != ',') error("Expected ',' at $pos")
                    pos++
                }
                error("Unterminated object")
            } finally {
                depth--
            }
        }

        private fun parseArray(): List<Any?> {
            enterContainer()
            try {
                pos++
                val list = ArrayList<Any?>()
                skipWs()
                if (pos < src.length && src[pos] == ']') { pos++; return list }
                while (pos < src.length) {
                    list += parseValue()
                    skipWs()
                    if (pos >= src.length) error("Unterminated array")
                    if (src[pos] == ']') { pos++; return list }
                    if (src[pos] != ',') error("Expected ',' at $pos")
                    pos++
                }
                error("Unterminated array")
            } finally {
                depth--
            }
        }

        private fun parseString(): String {
            pos++
            val sb = StringBuilder()
            while (pos < src.length) {
                val c = src[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\' && pos < src.length) {
                    val esc = src[pos++]
                    when (esc) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val hex = src.substring(pos, (pos + 4).coerceAtMost(src.length))
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            error("Unterminated string")
        }

        private fun parseNumber(): Number {
            val start = pos
            while (pos < src.length && src[pos] in "0123456789+-.eE") pos++
            val token = src.substring(start, pos)
            return if (token.contains('.') || token.contains('e') || token.contains('E')) {
                val d = token.toDouble()
                if (!d.isFinite()) error("Non-finite number at $start")
                d
            } else {
                token.toLong()
            }
        }

        private fun skipWs() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }
    }
}

class LocalTrainingDatasetStore(
    context: Context,
    private val maxCellSamples: Int = DEFAULT_MAX_CELL_SAMPLES,
    private val maxTurnSamples: Int = DEFAULT_MAX_TURN_SAMPLES
) {
    private val datasetFile = File(context.applicationContext.filesDir, DATASET_FILENAME)

    fun loadDataset(): LocalTrainingDataset = synchronized(fileLock) {
        if (!datasetFile.exists()) return LocalTrainingDataset()
        val raw = runCatching { datasetFile.readText(Charsets.UTF_8) }.getOrNull()
            ?: return LocalTrainingDataset()
        LocalDatasetJsonCodec.decode(raw) ?: LocalTrainingDataset()
    }

    fun stats(): LocalDatasetStats = synchronized(fileLock) {
        val ds = loadDataset()
        val bytes = if (datasetFile.exists()) datasetFile.length() else 0L
        LocalDatasetStats(
            cellSampleCount = ds.cellPatches.size,
            turnSampleCount = ds.turnOutcomes.size,
            totalBytes = bytes
        )
    }

    fun recordCellCorrection(sample: CellPatchSample, optInEnabled: Boolean): Boolean {
        if (!optInEnabled) return false
        synchronized(fileLock) {
            val cur = loadDataset()
            val bounded = (cur.cellPatches + sample).takeLast(maxCellSamples.coerceAtLeast(1))
            val next = cur.copy(cellPatches = bounded)
            writeLocked(next)
            return true
        }
    }

    fun recordTurnOutcome(sample: TurnOutcomeSample, optInEnabled: Boolean): Boolean {
        if (!optInEnabled) return false
        synchronized(fileLock) {
            val cur = loadDataset()
            val bounded = (cur.turnOutcomes + sample).takeLast(maxTurnSamples.coerceAtLeast(1))
            val next = cur.copy(turnOutcomes = bounded)
            writeLocked(next)
            return true
        }
    }

    fun exportJson(): String = synchronized(fileLock) {
        LocalDatasetJsonCodec.encode(loadDataset())
    }

    fun clearAll(): LocalDatasetStats = synchronized(fileLock) {
        if (datasetFile.exists()) {
            runCatching { datasetFile.delete() }
        }
        LocalDatasetStats(0, 0, 0L)
    }

    private fun writeLocked(dataset: LocalTrainingDataset) {
        val encoded = LocalDatasetJsonCodec.encode(dataset)
        if (encoded.length <= LocalDatasetJsonCodec.MAX_JSON_CHARS) {
            datasetFile.writeText(encoded, Charsets.UTF_8)
        } else {
            // Trim oldest entries if somehow exceeding char limit
            val trimmed = dataset.copy(
                cellPatches = dataset.cellPatches.takeLast(dataset.cellPatches.size / 2),
                turnOutcomes = dataset.turnOutcomes.takeLast(dataset.turnOutcomes.size / 2)
            )
            datasetFile.writeText(LocalDatasetJsonCodec.encode(trimmed), Charsets.UTF_8)
        }
    }

    companion object {
        private val fileLock = Any()
        private const val DATASET_FILENAME = "local_training_dataset.json"
        const val DEFAULT_MAX_CELL_SAMPLES = 250
        const val DEFAULT_MAX_TURN_SAMPLES = 150
    }
}
