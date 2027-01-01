package com.example.model

import android.content.Context
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi

data class QuickPreset(
    val id: String,
    val label: String,
    val officialModeId: String,
    val boosterId: String? = null,
    val perk1Id: String? = null,
    val perk2Id: String? = null,
    val gridDim: Int = 7,
    val modifiers: Set<ModifierId> = emptySet(),
    val hotColor: PieceColor? = null,
    val totalRounds: Int? = null,
    val mutationLabVariant: MutationLabVariant = MutationLabVariant.SOLO,
    val soloQuestSubModeId: String? = null,
    val energizedColors: Set<PieceColor> = emptySet(),
    val extraMoveMinMatch: Int = 4
) {
    companion object {
        val defaultTemplates: List<QuickPreset> = listOf(
            QuickPreset(id = "tpl_score_rally", label = "Score Rally", officialModeId = "score_rally"),
            QuickPreset(id = "tpl_pvp_daily", label = "5 Colors (Daily)", officialModeId = "five_colors"),
            QuickPreset(id = "tpl_super_sized", label = "Super Sized 8×8", officialModeId = "super_sized", gridDim = 8)
        )
    }
}

/**
 * Complete lightweight persisted state (SharedPreferences + SAF JSON export/import).
 * Zero Room database, zero network permissions.
 */
data class CalibrationSnapshot(
    val version: Int = CURRENT_VERSION,
    val roiPortrait: NormalizedRoi = NormalizedRoi.DEFAULT_PORTRAIT,
    val pipStrip: NormalizedPipStrip? = null,
    val controlXFrac: Float = 0.72f,
    val controlYFrac: Float = 0.14f,
    val overlayMarkerAlpha: Float = 0.68f,
    val overlayBarScale: Float = 1.0f,
    val showBoosterTargetOverlay: Boolean = true,
    val assistOption: ColorBlindAssistOption = ColorBlindAssistOption.AUTO,
    val boardRows: Int = 7,
    val boardCols: Int = 7,
    val superSizedGridSize: Int = 8,
    val paletteSize: Int = 6,
    val normalPrototypes: Map<PieceColor, HsvColor> = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
    val assistPrototypes: Map<PieceColor, HsvColor> = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
    val inventory: UserInventoryProfile = UserInventoryProfile(),
    val killSwitch: KillSwitchConfig = KillSwitchConfig(),
    val fairPlayAcknowledged: Boolean = false,
    val onboardingCollapsed: Boolean = false,
    val autoTrackRoiEnabled: Boolean = true,
    val roiProfiles: Map<String, NormalizedRoi> = emptyMap(),
    val lastSetupSnapshot: LastSetupSnapshot? = null,
    val quickPresets: List<QuickPreset> = QuickPreset.defaultTemplates,
    val manualCorrectedNormal: Set<PieceColor> = emptySet(),
    val manualCorrectedAssist: Set<PieceColor> = emptySet(),
    val optInLocalDatasetLogging: Boolean = false
) {
    fun roiForProfile(profileKey: String): NormalizedRoi =
        roiProfiles[profileKey]?.takeIf { it.isValid() }?.clamped() ?: roiPortrait.clamped()

    companion object {
        const val CURRENT_VERSION = 3
        fun resolutionKey(width: Int, height: Int): String {
            val orient = if (height >= width) "portrait" else "landscape"
            return "${orient}_${width}x${height}"
        }
    }
}

/**
 * Pure Kotlin JSON codec for [CalibrationSnapshot] so SAF export/import round-trips
 * identically on both Android devices and plain JVM unit tests (no org.json stub errors).
 */
object CalibrationJsonCodec {

    fun encode(data: CalibrationSnapshot): String = buildString {
        append('{')
        append("\"version\":").append(data.version).append(',')
        append("\"roi\":[").append(data.roiPortrait.left).append(',').append(data.roiPortrait.top).append(',')
            .append(data.roiPortrait.right).append(',').append(data.roiPortrait.bottom).append("],")
        append("\"pip\":")
        val p = data.pipStrip
        if (p == null) {
            append("null")
        } else {
            append('[').append(p.startX).append(',').append(p.startY).append(',')
                .append(p.endX).append(',').append(p.endY).append(',')
                .append(p.totalSlots).append(',').append(p.dotRadiusFrac).append(']')
        }
        append(',')
        append("\"controlX\":").append(data.controlXFrac).append(',')
        append("\"controlY\":").append(data.controlYFrac).append(',')
        append("\"overlayAlpha\":").append(data.overlayMarkerAlpha).append(',')
        append("\"overlayScale\":").append(data.overlayBarScale).append(',')
        append("\"showBoosterTarget\":").append(data.showBoosterTargetOverlay).append(',')
        append("\"assist\":\"").append(data.assistOption.name).append("\",")
        append("\"rows\":").append(data.boardRows).append(',')
        append("\"cols\":").append(data.boardCols).append(',')
        append("\"superSizedSize\":").append(data.superSizedGridSize).append(',')
        append("\"paletteSize\":").append(data.paletteSize).append(',')
        append("\"fairPlayAck\":").append(data.fairPlayAcknowledged).append(',')
        append("\"onboardingCollapsed\":").append(data.onboardingCollapsed).append(',')
        append("\"autoTrackRoi\":").append(data.autoTrackRoiEnabled).append(',')
        append("\"roiProfiles\":").append(encodeRoiProfiles(data.roiProfiles)).append(',')
        append("\"normalProto\":").append(encodePrototypes(data.normalPrototypes)).append(',')
        append("\"assistProto\":").append(encodePrototypes(data.assistPrototypes)).append(',')
        append("\"inventory\":").append(encodeInventory(data.inventory)).append(',')
        append("\"killSwitch\":").append(encodeKillSwitch(data.killSwitch)).append(',')
        append("\"lastSetup\":").append(encodeLastSetup(data.lastSetupSnapshot)).append(',')
        append("\"quickPresets\":").append(encodeQuickPresets(data.quickPresets)).append(',')
        append("\"manualNormal\":").append(encodeStringSet(data.manualCorrectedNormal.map { it.name }.toSet())).append(',')
        append("\"manualAssist\":").append(encodeStringSet(data.manualCorrectedAssist.map { it.name }.toSet())).append(',')
        append("\"optInDatasetLog\":").append(data.optInLocalDatasetLogging)
        append('}')
    }

    private fun encodeQuickPresets(presets: List<QuickPreset>): String = buildString {
        append('[')
        presets.forEachIndexed { idx, preset ->
            if (idx > 0) append(',')
            append('{')
            append("\"id\":\"").append(escapeJson(preset.id)).append("\",")
            append("\"label\":\"").append(escapeJson(preset.label)).append("\",")
            append("\"modeId\":\"").append(escapeJson(preset.officialModeId)).append("\",")
            append("\"boosterId\":").append(preset.boosterId?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"perk1Id\":").append(preset.perk1Id?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"perk2Id\":").append(preset.perk2Id?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"gridDim\":").append(preset.gridDim).append(',')
            append("\"modifiers\":").append(encodeStringSet(preset.modifiers.map { it.name }.toSet())).append(',')
            append("\"hotColor\":").append(preset.hotColor?.let { "\"${it.name}\"" } ?: "null").append(',')
            append("\"totalRounds\":").append(preset.totalRounds?.toString() ?: "null").append(',')
            append("\"mutVariant\":\"").append(preset.mutationLabVariant.name).append("\",")
            append("\"questSub\":").append(preset.soloQuestSubModeId?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"energized\":").append(encodeStringSet(preset.energizedColors.map { it.name }.toSet())).append(',')
            append("\"extraX\":").append(preset.extraMoveMinMatch)
            append('}')
        }
        append(']')
    }

    private fun encodeLastSetup(setup: LastSetupSnapshot?): String {
        if (setup == null) return "null"
        return buildString {
            append('{')
            append("\"modeId\":\"").append(escapeJson(setup.officialModeId)).append("\",")
            append("\"modifiers\":").append(encodeStringSet(setup.modifiers.map { it.name }.toSet())).append(',')
            append("\"boosterId\":").append(setup.boosterId?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"perk1Id\":").append(setup.perk1Id?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"perk2Id\":").append(setup.perk2Id?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"hotColor\":").append(setup.hotColor?.let { "\"${it.name}\"" } ?: "null").append(',')
            append("\"energized\":").append(encodeStringSet(setup.energizedColors.map { it.name }.toSet())).append(',')
            append("\"extraX\":").append(setup.extraMoveMinMatch).append(',')
            append("\"mutVariant\":\"").append(setup.mutationLabVariant.name).append("\",")
            append("\"questSub\":").append(setup.soloQuestSubModeId?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
            append("\"targetCol\":").append(setup.activeTargetColumn?.toString() ?: "null").append(',')
            append("\"mutations\":").append(encodeStringSet(setup.activeMutations.map { it.name }.toSet())).append(',')
            append("\"totalRounds\":").append(setup.totalRounds?.toString() ?: "null")
            append('}')
        }
    }

    private fun encodeRoiProfiles(map: Map<String, NormalizedRoi>): String = buildString {
        append('{')
        var first = true
        for ((key, roi) in map) {
            if (!roi.isValid()) continue
            if (!first) append(',')
            first = false
            append('"').append(escapeJson(key)).append("\":[")
                .append(roi.left).append(',').append(roi.top).append(',')
                .append(roi.right).append(',').append(roi.bottom).append(']')
        }
        append('}')
    }

    private fun encodePrototypes(map: Map<PieceColor, HsvColor>): String = buildString {
        append('{')
        var first = true
        for ((color, hsv) in map) {
            if (!first) append(',')
            first = false
            append('"').append(color.name).append("\":[")
                .append(hsv.h).append(',').append(hsv.s).append(',').append(hsv.v).append(']')
        }
        append('}')
    }

    private fun encodeStringSet(set: Set<String>): String =
        set.joinToString(prefix = "[", postfix = "]") { "\"${escapeJson(it)}\"" }

    private fun encodeInventory(inv: UserInventoryProfile): String = buildString {
        append('{')
        append("\"configured\":").append(inv.isConfigured).append(',')
        append("\"trophies\":").append(inv.trophyCount).append(',')
        append("\"shield\":").append(inv.shieldActive).append(',')
        append("\"stakes\":").append(inv.stakesMultiplier).append(',')
        append("\"ownedBoosters\":").append(encodeStringSet(inv.ownedBoosterIds)).append(',')
        append("\"ownedPerks\":").append(encodeStringSet(inv.ownedPerkIds)).append(',')
        append("\"powerUps\":").append(encodeStringSet(inv.powerUpBoosterIds)).append(',')
        append("\"lastUsed\":{")
        var first = true
        for ((mode, triple) in inv.lastUsedByMode) {
            if (!first) append(',')
            first = false
            append('"').append(mode.name).append("\":[")
                .append(triple.first?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
                .append(triple.second?.let { "\"${escapeJson(it)}\"" } ?: "null").append(',')
                .append(triple.third?.let { "\"${escapeJson(it)}\"" } ?: "null")
                .append(']')
        }
        append("}}")
    }

    private fun encodeKillSwitch(ks: KillSwitchConfig): String = buildString {
        append('{')
        append("\"mc\":").append(ks.enableMonteCarlo).append(',')
        append("\"beam\":").append(ks.enableBeam2Ply).append(',')
        append("\"exp\":").append(ks.enableOpponentExpectimax).append(',')
        append("\"timing\":").append(ks.enableTimingAdvisor).append(',')
        append("\"spec\":").append(ks.enableSpecialDetector).append(',')
        append("\"specXCheck\":").append(ks.enableSpecialCrossCheck).append(',')
        append("\"autoHide\":").append(ks.enableAutoHideNonGame).append(',')
        append("\"hapticTurn\":").append(ks.enableHapticTurnAlert).append(',')
        append("\"autoFlashTimer\":").append(ks.autoFlashOnTimerMode).append(',')
        append("\"speedPreset\":\"").append(ks.speedPreset.name).append('"')
        append('}')
    }

    private const val MAX_JSON_CHARS = 512 * 1024
    private const val MAX_JSON_DEPTH = 16
    const val MAX_QUICK_PRESETS = 25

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

    private fun parseFiniteRoi(raw: List<Any?>?): NormalizedRoi? {
        if (raw == null || raw.size != 4) return null
        val l = (raw[0] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        val t = (raw[1] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        val r = (raw[2] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        val b = (raw[3] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: return null
        val candidate = NormalizedRoi(l, t, r, b)
        return if (candidate.isValid()) candidate.clamped() else null
    }

    @Suppress("UNCHECKED_CAST")
    fun decode(json: String): CalibrationSnapshot? = runCatching {
        if (json.length > MAX_JSON_CHARS) return null
        val parsed = MiniJsonParser(json, MAX_JSON_DEPTH).parseRootValue() as? Map<String, Any?> ?: return null
        val roi = parseFiniteRoi(parsed["roi"] as? List<Any?>) ?: NormalizedRoi.DEFAULT_PORTRAIT

        val pipArr = parsed["pip"] as? List<Any?>
        val pip = if (pipArr != null && pipArr.size >= 5) {
            val sx = (pipArr[0] as? Number)?.toFloat()?.takeIf { it.isFinite() }
            val sy = (pipArr[1] as? Number)?.toFloat()?.takeIf { it.isFinite() }
            val ex = (pipArr[2] as? Number)?.toFloat()?.takeIf { it.isFinite() }
            val ey = (pipArr[3] as? Number)?.toFloat()?.takeIf { it.isFinite() }
            val slots = (pipArr[4] as? Number)?.toInt()
            val dotR = (pipArr.getOrNull(5) as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: 0.018f
            if (sx != null && sy != null && ex != null && ey != null && slots != null) {
                NormalizedPipStrip(
                    startX = sx,
                    startY = sy,
                    endX = ex,
                    endY = ey,
                    totalSlots = slots,
                    dotRadiusFrac = dotR
                ).clamped()
            } else null
        } else null

        val assistOpt = (parsed["assist"] as? String)?.let { name ->
            ColorBlindAssistOption.entries.firstOrNull { it.name == name }
        } ?: ColorBlindAssistOption.AUTO

        val normalProtos = decodePrototypes(parsed["normalProto"] as? Map<String, Any?>, HsvClassifier.DEFAULT_NORMAL_PROTOTYPES)
        val assistProtos = decodePrototypes(parsed["assistProto"] as? Map<String, Any?>, HsvClassifier.DEFAULT_ASSIST_PROTOTYPES)

        val invMap = parsed["inventory"] as? Map<String, Any?>
        val lastUsedMap = mutableMapOf<GameMode, Triple<String?, String?, String?>>()
        (invMap?.get("lastUsed") as? Map<String, Any?>)?.forEach { (k, v) ->
            val mode = GameMode.entries.firstOrNull { it.name == k }
            val arr = v as? List<Any?>
            if (mode != null && arr != null && arr.size == 3) {
                lastUsedMap[mode] = Triple(arr[0] as? String, arr[1] as? String, arr[2] as? String)
            }
        }
        val inventory = if (invMap != null) {
            UserInventoryProfile(
                isConfigured = (invMap["configured"] as? Boolean) ?: false,
                trophyCount = ((invMap["trophies"] as? Number)?.toInt() ?: 4000).coerceIn(0, 200_000),
                ownedBoosterIds = decodeStringSet(invMap["ownedBoosters"]),
                ownedPerkIds = decodeStringSet(invMap["ownedPerks"]),
                powerUpBoosterIds = decodeStringSet(invMap["powerUps"]),
                shieldActive = (invMap["shield"] as? Boolean) ?: false,
                stakesMultiplier = ((invMap["stakes"] as? Number)?.toInt() ?: 1).coerceIn(1, 5),
                lastUsedByMode = lastUsedMap
            )
        } else UserInventoryProfile()

        val ksMap = parsed["killSwitch"] as? Map<String, Any?>
        val killSwitch = if (ksMap != null) {
            val preset = (ksMap["speedPreset"] as? String)?.let { name ->
                EngineSpeedPreset.entries.firstOrNull { it.name == name }
            } ?: EngineSpeedPreset.BALANCED
            KillSwitchConfig(
                enableMonteCarlo = (ksMap["mc"] as? Boolean) ?: true,
                enableBeam2Ply = (ksMap["beam"] as? Boolean) ?: true,
                enableOpponentExpectimax = (ksMap["exp"] as? Boolean) ?: true,
                enableTimingAdvisor = (ksMap["timing"] as? Boolean) ?: true,
                enableSpecialDetector = (ksMap["spec"] as? Boolean) ?: true,
                enableSpecialCrossCheck = (ksMap["specXCheck"] as? Boolean) ?: true,
                enableAutoHideNonGame = (ksMap["autoHide"] as? Boolean) ?: true,
                enableHapticTurnAlert = (ksMap["hapticTurn"] as? Boolean) ?: false,
                autoFlashOnTimerMode = (ksMap["autoFlashTimer"] as? Boolean) ?: true,
                speedPreset = preset
            )
        } else KillSwitchConfig()

        val decodedVersion = (parsed["version"] as? Number)?.toInt() ?: 1
        val rawRows = ((parsed["rows"] as? Number)?.toInt() ?: 7).coerceIn(5, 9)
        val rawCols = ((parsed["cols"] as? Number)?.toInt() ?: 7).coerceIn(5, 9)
        val safeSuperSized = ((parsed["superSizedSize"] as? Number)?.toInt() ?: 8).let { if (it >= 9) 9 else 8 }
        // Legacy snapshots (< v3) or non-square detections (e.g. 8x7) normalize permanently back to 7x7
        val normalizedGrid = if (decodedVersion < CalibrationSnapshot.CURRENT_VERSION || rawRows != rawCols || rawRows !in listOf(7, 8, 9)) {
            7 to 7
        } else {
            rawRows to rawCols
        }

        CalibrationSnapshot(
            version = CalibrationSnapshot.CURRENT_VERSION,
            roiPortrait = roi,
            pipStrip = pip,
            controlXFrac = ((parsed["controlX"] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: 0.72f).coerceIn(0.02f, 0.90f),
            controlYFrac = ((parsed["controlY"] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: 0.14f).coerceIn(0.04f, 0.86f),
            overlayMarkerAlpha = ((parsed["overlayAlpha"] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: 0.68f).coerceIn(0.30f, 1.0f),
            overlayBarScale = ((parsed["overlayScale"] as? Number)?.toFloat()?.takeIf { it.isFinite() } ?: 1.0f).coerceIn(0.85f, 1.25f),
            showBoosterTargetOverlay = (parsed["showBoosterTarget"] as? Boolean) ?: true,
            assistOption = assistOpt,
            boardRows = normalizedGrid.first,
            boardCols = normalizedGrid.second,
            superSizedGridSize = safeSuperSized,
            paletteSize = ((parsed["paletteSize"] as? Number)?.toInt() ?: 6).coerceIn(5, 7),
            normalPrototypes = normalProtos,
            assistPrototypes = assistProtos,
            inventory = inventory,
            killSwitch = killSwitch,
            fairPlayAcknowledged = (parsed["fairPlayAck"] as? Boolean) ?: false,
            onboardingCollapsed = (parsed["onboardingCollapsed"] as? Boolean) ?: false,
            autoTrackRoiEnabled = (parsed["autoTrackRoi"] as? Boolean) ?: true,
            roiProfiles = decodeRoiProfiles(parsed["roiProfiles"] as? Map<String, Any?>),
            lastSetupSnapshot = decodeLastSetup(parsed["lastSetup"] as? Map<String, Any?>),
            quickPresets = decodeQuickPresets(parsed["quickPresets"] as? List<Any?>),
            manualCorrectedNormal = decodeStringSet(parsed["manualNormal"]).mapNotNull { n ->
                PieceColor.entries.firstOrNull { it.name == n }
            }.toSet(),
            manualCorrectedAssist = decodeStringSet(parsed["manualAssist"]).mapNotNull { n ->
                PieceColor.entries.firstOrNull { it.name == n }
            }.toSet(),
            optInLocalDatasetLogging = (parsed["optInDatasetLog"] as? Boolean) ?: false
        )
    }.getOrNull()

    @Suppress("UNCHECKED_CAST")
    private fun decodeQuickPresets(raw: List<Any?>?): List<QuickPreset> {
        if (raw == null) return QuickPreset.defaultTemplates
        val out = ArrayList<QuickPreset>(minOf(raw.size, MAX_QUICK_PRESETS))
        for (item in raw) {
            if (out.size >= MAX_QUICK_PRESETS) break
            val map = item as? Map<String, Any?> ?: continue
            val id = map["id"] as? String ?: continue
            val label = (map["label"] as? String)?.trim()?.take(28)?.takeIf { it.isNotEmpty() } ?: continue
            val modeId = map["modeId"] as? String ?: continue
            val dim = ((map["gridDim"] as? Number)?.toInt() ?: 7).let { if (it in listOf(7, 8, 9)) it else 7 }
            val modifiers = decodeStringSet(map["modifiers"]).mapNotNull { name ->
                ModifierId.entries.firstOrNull { it.name == name }
            }.toSet()
            val hotColor = (map["hotColor"] as? String)?.let { name ->
                PieceColor.entries.firstOrNull { it.name == name }
            }
            val totalRounds = (map["totalRounds"] as? Number)?.toInt()?.coerceIn(1, 20)
            val mutVariant = (map["mutVariant"] as? String)?.let { name ->
                MutationLabVariant.entries.firstOrNull { it.name == name }
            } ?: MutationLabVariant.SOLO
            val questSub = (map["questSub"] as? String)?.takeIf { it.isNotBlank() }
            val energized = decodeStringSet(map["energized"]).mapNotNull { name ->
                PieceColor.entries.firstOrNull { it.name == name }
            }.take(2).toSet()
            val extraX = ((map["extraX"] as? Number)?.toInt() ?: 4).coerceIn(3, 6)
            out += QuickPreset(
                id = id,
                label = label,
                officialModeId = modeId,
                boosterId = map["boosterId"] as? String,
                perk1Id = map["perk1Id"] as? String,
                perk2Id = map["perk2Id"] as? String,
                gridDim = dim,
                modifiers = modifiers,
                hotColor = hotColor,
                totalRounds = totalRounds,
                mutationLabVariant = mutVariant,
                soloQuestSubModeId = questSub,
                energizedColors = energized,
                extraMoveMinMatch = extraX
            )
        }
        return out
    }

    private fun decodeLastSetup(raw: Map<String, Any?>?): LastSetupSnapshot? {
        val modeId = raw?.get("modeId") as? String ?: return null
        val mods = decodeStringSet(raw["modifiers"]).mapNotNull { n ->
            ModifierId.entries.firstOrNull { it.name == n }
        }.toSet()
        val hot = (raw["hotColor"] as? String)?.let { n -> PieceColor.entries.firstOrNull { it.name == n } }
        val energized = decodeStringSet(raw["energized"]).mapNotNull { n ->
            PieceColor.entries.firstOrNull { it.name == n }
        }.take(2).toSet()
        val variant = (raw["mutVariant"] as? String)?.let { n ->
            MutationLabVariant.entries.firstOrNull { it.name == n }
        } ?: MutationLabVariant.SOLO
        val targetCol = (raw["targetCol"] as? Number)?.toInt()?.takeIf { it in 0..8 }
        val mutations = decodeStringSet(raw["mutations"]).mapNotNull { n ->
            PermanentMutation.entries.firstOrNull { it.name == n }
        }.toSet()
        val totalRounds = (raw["totalRounds"] as? Number)?.toInt()?.coerceIn(1, 20)
        return LastSetupSnapshot(
            officialModeId = modeId,
            modifiers = mods,
            boosterId = raw["boosterId"] as? String,
            perk1Id = raw["perk1Id"] as? String,
            perk2Id = raw["perk2Id"] as? String,
            hotColor = hot,
            energizedColors = energized,
            extraMoveMinMatch = ((raw["extraX"] as? Number)?.toInt() ?: 4).coerceIn(3, 6),
            mutationLabVariant = variant,
            soloQuestSubModeId = raw["questSub"] as? String,
            activeTargetColumn = targetCol,
            activeMutations = mutations,
            totalRounds = totalRounds
        )
    }

    private fun decodeRoiProfiles(raw: Map<String, Any?>?): Map<String, NormalizedRoi> {
        val out = LinkedHashMap<String, NormalizedRoi>()
        raw?.forEach { (k, v) ->
            parseFiniteRoi(v as? List<Any?>)?.let { out[k] = it }
        }
        return out
    }

    private fun decodePrototypes(
        raw: Map<String, Any?>?,
        fallback: Map<PieceColor, HsvColor>
    ): Map<PieceColor, HsvColor> {
        val out = fallback.toMutableMap()
        raw?.forEach { (k, v) ->
            val color = PieceColor.entries.firstOrNull { it.name == k }
            val arr = v as? List<Any?>
            if (color != null && arr != null && arr.size == 3) {
                val hv = (arr[0] as? Number)?.toFloat()?.takeIf { it.isFinite() }
                val sv = (arr[1] as? Number)?.toFloat()?.takeIf { it.isFinite() }
                val vv = (arr[2] as? Number)?.toFloat()?.takeIf { it.isFinite() }
                if (hv != null && sv != null && vv != null) {
                    out[color] = HsvColor(
                        hv.coerceIn(0f, 360f),
                        sv.coerceIn(0f, 1f),
                        vv.coerceIn(0f, 1f)
                    )
                }
            }
        }
        return out
    }

    private fun decodeStringSet(raw: Any?): Set<String> =
        (raw as? List<Any?>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()

    /**
     * Minimal RFC-8259 recursive-descent JSON parser (~90 lines, zero deps).
     */
    private class MiniJsonParser(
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

        fun parseValue(): Any? {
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
            if (!src.startsWith(literal, startIndex = pos)) {
                error("Invalid literal at $pos")
            }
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
                pos++ // '{'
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
                    val value = parseValue()
                    map[key] = value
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
                pos++ // '['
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
            if (pos >= src.length || src[pos] != '"') error("Expected string at $pos")
            pos++ // '"'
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
                            if (pos + 4 <= src.length) {
                                val hex = src.substring(pos, pos + 4)
                                val code = hex.toIntOrNull(16) ?: error("Invalid unicode escape")
                                sb.append(code.toChar())
                                pos += 4
                            } else {
                                error("Incomplete unicode escape")
                            }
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
            if (pos == start) error("Expected number at $pos")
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

/**
 * Lightweight SharedPreferences-backed calibration store (strictly no Room DB).
 */
class CalibrationStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    @Volatile
    private var cachedSnapshot: CalibrationSnapshot? = null

    fun load(): CalibrationSnapshot = synchronized(storeLock) {
        cachedSnapshot?.let { return it }
        val raw = prefs.getString(KEY_SNAPSHOT_JSON, null)
        if (raw == null) {
            return CalibrationSnapshot().also { cachedSnapshot = it }
        }
        val decoded = CalibrationJsonCodec.decode(raw)
        if (decoded == null) {
            return CalibrationSnapshot().also { cachedSnapshot = it }
        }
        val base = if (decoded.version < CalibrationSnapshot.CURRENT_VERSION) {
            // Migrate v1 -> current: refresh default colors while preserving Fair-Play ack, inventory,
            // bar position, kill-switch, and valid existing pipStrip / roiProfiles.
            decoded.copy(
                version = CalibrationSnapshot.CURRENT_VERSION,
                normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
                pipStrip = decoded.pipStrip?.clamped(),
                roiProfiles = decoded.roiProfiles.filterValues { it.isValid() }
            )
        } else {
            decoded
        }
        val (sanitized, changes) = sanitizeCatalogReferences(base)
        return if (decoded.version < CalibrationSnapshot.CURRENT_VERSION || changes > 0) {
            saveLocked(sanitized)
            sanitized
        } else {
            cachedSnapshot = sanitized
            sanitized
        }
    }

    private fun saveLocked(snapshot: CalibrationSnapshot) {
        cachedSnapshot = snapshot
        prefs.edit().putString(KEY_SNAPSHOT_JSON, CalibrationJsonCodec.encode(snapshot)).apply()
    }

    fun save(snapshot: CalibrationSnapshot) = synchronized(storeLock) {
        saveLocked(snapshot)
    }

    fun update(transform: (CalibrationSnapshot) -> CalibrationSnapshot): CalibrationSnapshot = synchronized(storeLock) {
        val next = transform(load())
        saveLocked(next)
        next
    }

    fun resetProfile(profile: ColorProfileKind): CalibrationSnapshot = update { cur ->
        if (profile == ColorProfileKind.ASSIST) {
            cur.copy(
                assistPrototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
                manualCorrectedAssist = emptySet()
            )
        } else {
            cur.copy(
                normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
                manualCorrectedNormal = emptySet()
            )
        }
    }

    fun resetRoiAndPip(): CalibrationSnapshot = update { cur ->
        cur.copy(roiPortrait = NormalizedRoi.DEFAULT_PORTRAIT, pipStrip = null)
    }

    fun resetAll(): CalibrationSnapshot = synchronized(storeLock) {
        val fresh = CalibrationSnapshot(fairPlayAcknowledged = load().fairPlayAcknowledged)
        saveLocked(fresh)
        fresh
    }

    fun sanitizeNow(): Pair<CalibrationSnapshot, Int> = synchronized(storeLock) {
        val (sanitized, changes) = sanitizeCatalogReferences(load())
        if (changes > 0) {
            saveLocked(sanitized)
        }
        sanitized to changes
    }

    fun exportJson(): String = CalibrationJsonCodec.encode(load())

    fun importJson(json: String): CalibrationSnapshot? = synchronized(storeLock) {
        val decoded = CalibrationJsonCodec.decode(json) ?: return null
        val (sanitized, _) = sanitizeCatalogReferences(decoded)
        saveLocked(sanitized)
        sanitized
    }

    companion object {
        private val storeLock = Any()
        private const val PREFS_NAME = "match_masters_advisor_cal_v1"
        private const val KEY_SNAPSHOT_JSON = "snapshot_json"

        private val LEGACY_MODE_MAP: Map<String, String> = mapOf(
            "pvp_daily" to "pvp_standard"
        )

        private val LEGACY_PERK_MAP: Map<String, String> = mapOf(
            "checkerboard" to "mini_bandit"
        )

        private fun normalizeModeId(id: String): Pair<String, Boolean> {
            val mapped = LEGACY_MODE_MAP[id]
            if (mapped != null) return mapped to true
            return if (OfficialModeCatalog.findById(id) != null) {
                id to false
            } else {
                "pvp_standard" to true
            }
        }

        private fun normalizePerkId(id: String?): Pair<String?, Boolean> {
            if (id == null) return null to false
            val mapped = LEGACY_PERK_MAP[id]
            if (mapped != null) return mapped to true
            return if (PerkCatalog.findById(id) != null) {
                id to false
            } else {
                null to true
            }
        }

        private fun normalizeBoosterId(id: String?): Pair<String?, Boolean> {
            if (id == null) return null to false
            return if (BoosterCatalog.findById(id) != null) {
                id to false
            } else {
                null to true
            }
        }

        /**
         * Migrates retired or alias catalog IDs (e.g. checkerboard -> mini_bandit,
         * pvp_daily -> pvp_standard) and strips unknown IDs without losing user settings.
         */
        fun sanitizeCatalogReferences(snapshot: CalibrationSnapshot): Pair<CalibrationSnapshot, Int> {
            var changes = 0

            val inv = snapshot.inventory
            val cleanBoosters = inv.ownedBoosterIds.filter { id ->
                val ok = BoosterCatalog.findById(id) != null
                if (!ok) changes++
                ok
            }.toSet()
            val cleanPowerUps = inv.powerUpBoosterIds.filter { id ->
                val ok = BoosterCatalog.findById(id)?.hasPowerUpVersion == true
                if (!ok) changes++
                ok
            }.toSet()
            val cleanPerks = inv.ownedPerkIds.mapNotNull { id ->
                val (norm, changed) = normalizePerkId(id)
                if (changed) changes++
                norm
            }.toSet()
            val cleanLastUsed = inv.lastUsedByMode.mapValues { (_, triple) ->
                val (b, bc) = normalizeBoosterId(triple.first)
                val (p1, p1c) = normalizePerkId(triple.second)
                val (p2, p2c) = normalizePerkId(triple.third)
                if (bc) changes++
                if (p1c) changes++
                if (p2c) changes++
                Triple(b, p1, p2)
            }
            val cleanInventory = inv.copy(
                ownedBoosterIds = cleanBoosters,
                ownedPerkIds = cleanPerks,
                powerUpBoosterIds = cleanPowerUps,
                lastUsedByMode = cleanLastUsed
            )

            val cleanLastSetup = snapshot.lastSetupSnapshot?.let { setup ->
                val (modeId, mc) = normalizeModeId(setup.officialModeId)
                val entry = OfficialModeCatalog.findById(modeId)
                val (subId, sc) = if (modeId == "solo_quest") {
                    setup.soloQuestSubModeId?.let { normalizeModeId(it) } ?: (null to false)
                } else {
                    null to (setup.soloQuestSubModeId != null)
                }
                val (bId, bc) = normalizeBoosterId(setup.boosterId)
                val (p1, p1c) = normalizePerkId(setup.perk1Id)
                val (p2, p2c) = normalizePerkId(setup.perk2Id)
                val cleanMods = sanitizeModifierSet(setup.modifiers, entry?.overlappingModifierId)
                if (cleanMods != setup.modifiers) changes++
                val palSize = when {
                    ModifierId.SEVEN_COLORS in cleanMods -> 7
                    ModifierId.FIVE_COLORS in cleanMods || entry?.overlappingModifierId == ModifierId.FIVE_COLORS -> 5
                    else -> 6
                }
                val validPalette = PieceColor.defaultForSize(palSize).toSet()
                val cleanHot = setup.hotColor?.takeIf { it in validPalette }
                if (cleanHot != setup.hotColor) changes++
                val cleanEnergized = setup.energizedColors.filter { it in validPalette }.take(2).toSet()
                if (cleanEnergized != setup.energizedColors) changes++
                val maxCols = if (ModifierId.SUPER_SIZED in cleanMods || modeId == "super_sized") 9 else 7
                val cleanCol = setup.activeTargetColumn?.takeIf { it in 0 until maxCols }
                if (cleanCol != setup.activeTargetColumn) changes++
                if (mc) changes++
                if (sc) changes++
                if (bc) changes++
                if (p1c) changes++
                if (p2c) changes++
                setup.copy(
                    officialModeId = modeId,
                    soloQuestSubModeId = subId,
                    boosterId = bId,
                    perk1Id = p1,
                    perk2Id = p2,
                    modifiers = cleanMods,
                    hotColor = cleanHot,
                    energizedColors = cleanEnergized,
                    activeTargetColumn = cleanCol
                )
            }

            val cleanPresets = snapshot.quickPresets.map { preset ->
                val (modeId, mc) = normalizeModeId(preset.officialModeId)
                val entry = OfficialModeCatalog.findById(modeId)
                val (subId, sc) = preset.soloQuestSubModeId?.let { normalizeModeId(it) } ?: (null to false)
                val (bId, bc) = normalizeBoosterId(preset.boosterId)
                val (p1, p1c) = normalizePerkId(preset.perk1Id)
                val (p2, p2c) = normalizePerkId(preset.perk2Id)
                val cleanMods = sanitizeModifierSet(preset.modifiers, entry?.overlappingModifierId)
                if (cleanMods != preset.modifiers) changes++
                if (mc) changes++
                if (sc) changes++
                if (bc) changes++
                if (p1c) changes++
                if (p2c) changes++
                preset.copy(
                    officialModeId = modeId,
                    soloQuestSubModeId = subId,
                    boosterId = bId,
                    perk1Id = p1,
                    perk2Id = p2,
                    modifiers = cleanMods
                )
            }

            val result = snapshot.copy(
                inventory = cleanInventory,
                lastSetupSnapshot = cleanLastSetup,
                quickPresets = cleanPresets
            )
            return result to changes
        }

        private fun sanitizeModifierSet(
            modifiers: Set<ModifierId>,
            overlappingModeModifier: ModifierId?
        ): Set<ModifierId> {
            val out = LinkedHashSet<ModifierId>()
            for (mod in modifiers) {
                if (mod == overlappingModeModifier) continue
                val entry = OfficialModifierCatalog.findById(mod) ?: continue
                if (entry.conflictGroup != ModifierConflictGroup.NONE) {
                    out.removeAll { existing ->
                        OfficialModifierCatalog.findById(existing)?.conflictGroup == entry.conflictGroup
                    }
                }
                if (out.size < 3) {
                    out.add(mod)
                }
            }
            return out
        }
    }
}
