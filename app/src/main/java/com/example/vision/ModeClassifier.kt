package com.example.vision

import com.example.model.ContextGroup
import com.example.model.GameMode
import com.example.model.ModeConfidenceStatus
import com.example.model.ModifierId
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModeEntry
import com.example.model.OfficialModifierCatalog
import com.example.model.PieceColor
import kotlin.math.max
import kotlin.math.min

/**
 * Structured HUD + board fingerprint cues extracted from a frame, visual HUD scan, or OCR text.
 * All fields have safe defaults so unit tests and callers remain backwards-compatible.
 */
data class HudFingerprint(
    val hasPipStrip: Boolean = false,
    val hasOxygenBar: Boolean = false,
    val hasRoundTimer: Boolean = false,
    val hasOpponentHpBar: Boolean = false,
    val hasOpponentScore: Boolean = false,
    val hasScoreLabel: Boolean = false,
    val hasTargetLabel: Boolean = false,
    val hasCheckpointLabel: Boolean = false,
    val hasSafeLabel: Boolean = false,
    val hasMoveRefreshLabel: Boolean = false,
    val hasScoreCapLabel: Boolean = false,
    val hasTop3Lives: Boolean = false,
    val hasMovesNumber: Boolean = false,
    val detectedModifiers: Set<ModifierId> = emptySet(),
    val isLobbyScreen: Boolean = false,
    val hasDualScoreCards: Boolean = false,
    val hasSingleProgressBar: Boolean = false,
    val observedColorCount: Int? = null,
    val gridRows: Int? = null,
    val gridCols: Int? = null,
    val hasMushroomsOnBoard: Boolean = false,
    val detectedHotColor: PieceColor? = null,
    val inGreenZoneHint: Boolean? = null
) {
    fun signalLabels(): List<String> = buildList {
        if (isLobbyScreen) add("Lobby")
        if (hasPipStrip) add("Titik langkah")
        if (hasMovesNumber) add("Angka langkah")
        if (hasOxygenBar) add("Bar oksigen")
        if (hasRoundTimer) add("Timer ronde")
        if (hasOpponentHpBar) add("HP lawan")
        if (hasOpponentScore || hasDualScoreCards) add("Skor PvP")
        if (hasSingleProgressBar) add("Bar Solo")
        if (hasScoreLabel) add("Skor")
        if (hasTargetLabel) add("Target")
        if (hasCheckpointLabel) add("Checkpoint")
        if (hasSafeLabel) add("Safe")
        if (hasMoveRefreshLabel) add("Refresh langkah")
        if (hasScoreCapLabel) add("Plafon skor")
        if (hasTop3Lives) add("Nyawa Top-3")
        if (observedColorCount == 5 || observedColorCount == 7) add("${observedColorCount} warna")
        if ((gridRows ?: 7) > 7 || (gridCols ?: 7) > 7) add("Grid ${gridRows}x${gridCols}")
        if (hasMushroomsOnBoard) add("Jamur")
        if (detectedHotColor != null) add("Hot:${detectedHotColor.symbol}")
        if (detectedModifiers.isNotEmpty()) {
            add("Modifier:${detectedModifiers.size}")
        }
    }

    companion object {
        fun fromOcrText(
            rawText: String,
            hasPipStrip: Boolean = false,
            isLobbyScreen: Boolean = false,
            visual: HudVisualScanResult? = null,
            observedColorCount: Int? = null,
            gridRows: Int? = null,
            gridCols: Int? = null,
            hasMushroomsOnBoard: Boolean = false,
            maxObservedColorsInMatch: Int? = null
        ): HudFingerprint {
            val norm = ModeClassifier.normalizeText(rawText)
            val safeColorCount = if ((maxObservedColorsInMatch ?: 0) >= 6 && observedColorCount == 5) {
                maxObservedColorsInMatch
            } else {
                observedColorCount
            }
            val inferredMods = buildSet {
                if (safeColorCount == 5) add(ModifierId.FIVE_COLORS)
                if (safeColorCount == 7) add(ModifierId.SEVEN_COLORS)
                if ((gridRows ?: 7) > 7 || (gridCols ?: 7) > 7) add(ModifierId.SUPER_SIZED)
                if (hasMushroomsOnBoard) add(ModifierId.MUSHROOMS)
            }
            return HudFingerprint(
                hasPipStrip = hasPipStrip,
                hasOxygenBar = norm.containsAny("oxygen", "oksigen", "o2") || (visual?.hasOxygenBar == true),
                hasRoundTimer = Regex("""\b\d{1,2}:\d{2}\b""").containsMatchIn(norm) ||
                    norm.containsAny("round", "ronde", "timer", "waktu"),
                hasOpponentHpBar = norm.containsAny("hp", "health", "darah", "nyawa lawan") || (visual?.hasOpponentHpBar == true),
                hasOpponentScore = norm.containsAny("opponent", "lawan") ||
                    Regex("""\b(vs|versus)\b""").containsMatchIn(norm) ||
                    (visual?.hasDualScoreCards == true),
                hasScoreLabel = norm.containsAny("score", "skor", "pts", "poin"),
                hasTargetLabel = norm.containsAny("target", "goal", "sasaran"),
                hasCheckpointLabel = norm.containsAny("checkpoint", "pos pemeriksaan", "check point"),
                hasSafeLabel = norm.containsAny("safe", "brankas", "vault"),
                hasMoveRefreshLabel = norm.containsAny("refresh", "bonus moves", "tambah langkah", "extra moves", "moves reset"),
                hasScoreCapLabel = norm.containsAny("cap", "max score", "plafon", "batas skor"),
                hasTop3Lives = norm.containsAny("lives", "nyawa", "top 3", "top3"),
                hasMovesNumber = norm.containsAny("moves", "langkah", "left", "sisa"),
                detectedModifiers = inferredMods,
                isLobbyScreen = isLobbyScreen,
                hasDualScoreCards = visual?.hasDualScoreCards == true,
                hasSingleProgressBar = visual?.hasSingleProgressBar == true,
                observedColorCount = safeColorCount,
                gridRows = gridRows,
                gridCols = gridCols,
                hasMushroomsOnBoard = hasMushroomsOnBoard,
                detectedHotColor = visual?.detectedHotColorHint,
                inGreenZoneHint = visual?.inGreenZoneHint
            )
        }

        private fun String.containsAny(vararg keywords: String): Boolean {
            if (this.isBlank()) return false
            return keywords.any { kw ->
                Regex("""\b${Regex.escape(kw)}\b""").containsMatchIn(this)
            }
        }
    }
}

data class ModeCandidateScore(
    val entry: OfficialModeEntry?,
    val mode: GameMode,
    val score: Double,
    val bannerMatchScore: Double,
    val hudMatchScore: Double,
    val signals: List<String>
)

data class ModeClassification(
    val mode: GameMode,
    val officialModeId: String?,
    val displayName: String,
    val categoryGroup: ContextGroup,
    val confidencePercent: Int,
    val status: ModeConfidenceStatus,
    val signals: List<String>,
    val isAmbiguousOverlap: Boolean = false,
    val lockedByLobby: Boolean = false,
    val autoSwitched: Boolean = false,
    val isManuallyPinned: Boolean = false,
    val detectedModifierIds: Set<ModifierId> = emptySet(),
    val reasoning: String = ""
) {
    val isReliable: Boolean get() = status == ModeConfidenceStatus.CONFIDENT
}

/**
 * Weighted multi-signal game mode classifier combining:
 *  (a) Fuzzy EN/ID OCR matching against all 47 Daily Modes + 8 Solo Events +
 *      Party / Showdown / Knockout / Match Rumble + 31 official modifiers.
 *  (b) HUD fingerprint cues (pip strip, oxygen bar, round timer, HP bar,
 *      score/target/checkpoint/Safe labels, Top-3 lives).
 *
 * Explicitly respects known ambiguities:
 *  - 9 names shared between Daily Mode and Modifier cannot be decided from
 *    board state alone — banner/screen context decides, otherwise PERKIRAAN/UNKNOWN.
 *  - Perfect Heist vs Score Rally separated by Safe vs checkpoint/refresh/cap.
 *  - Manual pin override ALWAYS wins.
 */
object ModeClassifier {

    const val CONFIDENT_THRESHOLD_PERCENT = 68
    const val PERKIRAAN_THRESHOLD_PERCENT = 32

    // Canonical normalized names of the Daily ∩ Modifier overlaps
    val DAILY_MODIFIER_OVERLAPS: Set<String> = setOf(
        "5 colors",
        "anti gravity",
        "blow em up",
        "color crystals",
        "knockout",
        "mushrooms",
        "rainbow",
        "square match",
        "super sized",
        "zany zappers"
    )

    private val EN_ID_MODE_ALIASES: Map<String, List<String>> = mapOf(
        "perfect_heist" to listOf("perfect heist", "perampokan sempurna", "heist", "brankas"),
        "score_rally" to listOf("score rally", "reli skor", "rally"),
        "match_rumble" to listOf("match rumble", "rumble"),
        "pvp_standard" to listOf("pvp", "showdown", "duel", "pertarungan", "battle", "head to head"),
        "knockout" to listOf("knockout", "sistem gugur", "gugur", "elimination"),
        "party" to listOf("party", "partai", "pesta"),
        "solo_score_target" to listOf("score target", "target skor", "solo target"),
        "solo_oxygen" to listOf("oxygen", "oksigen", "solo oxygen"),
        "solo_speed" to listOf("speed", "cepat", "sprint", "timer", "waktu"),
        "solo_mutation" to listOf("mutation", "mutasi", "mutation lab", "lab mutasi"),
        "solo_quest" to listOf("quest", "misi", "tantangan"),
        "anti_gravity" to listOf("anti gravity", "antigravity", "anti gravitasi"),
        "blow_em_up" to listOf("blow em up", "ledakkan semua", "bom"),
        "color_crystals" to listOf("color crystals", "kristal warna"),
        "five_colors" to listOf("5 colors", "five colors", "5 warna"),
        "rainbow" to listOf("rainbow", "pelangi"),
        "square_match" to listOf("square match", "match kotak", "kotak 2x2"),
        "super_sized" to listOf("super sized", "super besar", "supersized"),
        "zany_zappers" to listOf("zany zappers", "zappers", "petir liar")
    )

    private val EXTRA_FORMAT_ALIASES: List<Triple<String, GameMode, String>> = listOf(
        Triple("party", GameMode.PARTY, "Party"),
        Triple("partai", GameMode.PARTY, "Party"),
        Triple("showdown", GameMode.SHOWDOWN, "Showdown"),
        Triple("pertarungan", GameMode.SHOWDOWN, "Showdown"),
        Triple("knockout", GameMode.KNOCKOUT, "Knockout"),
        Triple("sistem gugur", GameMode.KNOCKOUT, "Knockout"),
        Triple("match rumble", GameMode.MATCH_RUMBLE, "Match Rumble"),
        Triple("rumble", GameMode.MATCH_RUMBLE, "Match Rumble")
    )

    fun classify(
        bannerText: String?,
        hud: HudFingerprint,
        previousLocked: ModeClassification? = null,
        manualOverrideMode: GameMode? = null,
        manualOverrideOfficialId: String? = null,
        userFallbackMode: GameMode? = null
    ): ModeClassification {
        val signals = hud.signalLabels().toMutableList()
        val normBanner = normalizeText(bannerText.orEmpty())
        if (normBanner.isNotBlank()) {
            signals.add(0, "Banner:\"${bannerText?.trim()?.take(28)}\"")
        }

        // Manual override ALWAYS wins
        if (manualOverrideMode != null || manualOverrideOfficialId != null) {
            val entry = OfficialModeCatalog.findById(manualOverrideOfficialId)
                ?: manualOverrideMode?.let { OfficialModeCatalog.defaultEntryFor(it) }
            val resolvedMode = manualOverrideMode ?: entry?.baseEngineMode ?: GameMode.SCORE_RALLY
            return ModeClassification(
                mode = resolvedMode,
                officialModeId = entry?.id,
                displayName = entry?.displayName ?: resolvedMode.displayName,
                categoryGroup = entry?.categoryGroup ?: resolvedMode.group,
                confidencePercent = 100,
                status = ModeConfidenceStatus.CONFIDENT,
                signals = (listOf("Override manual") + signals).distinct(),
                lockedByLobby = previousLocked?.lockedByLobby == true,
                isManuallyPinned = true,
                detectedModifierIds = detectModifierIds(normBanner) + hud.detectedModifiers,
                reasoning = "Dikunci oleh pilihan manual pengguna."
            )
        }

        val detectedMods = detectModifierIds(normBanner) + hud.detectedModifiers
        val overlapHit = findDailyModifierOverlap(normBanner)

        // Special ambiguity guard: if banner only names one of the 9 Daily∩Modifier overlaps
        // without lobby/mode-screen confirmation and without strong disambiguating HUD cues
        val hasBoardProofForOverlap = when (overlapHit) {
            "five colors", "5 colors" -> hud.observedColorCount == 5
            "super sized" -> (hud.gridRows ?: 7) > 7 || (hud.gridCols ?: 7) > 7
            "mushrooms" -> hud.hasMushroomsOnBoard
            else -> false
        }
        val hasDisambiguatingContext = hud.isLobbyScreen ||
            normBanner.contains("daily") ||
            normBanner.contains("harian") ||
            normBanner.contains("mode") ||
            normBanner.contains("event") ||
            hud.hasOpponentScore ||
            hud.hasOpponentHpBar ||
            hud.hasTop3Lives ||
            hud.hasRoundTimer ||
            hasBoardProofForOverlap

        if (overlapHit != null && !hasDisambiguatingContext) {
            val fallbackEntry = OfficialModeCatalog.allModes.firstOrNull {
                normalizeText(it.displayName) == overlapHit
            }
            return ModeClassification(
                mode = fallbackEntry?.baseEngineMode ?: GameMode.PVP_DAILY,
                officialModeId = fallbackEntry?.id,
                displayName = fallbackEntry?.displayName ?: overlapHit.replaceFirstChar { it.uppercase() },
                categoryGroup = fallbackEntry?.categoryGroup ?: ContextGroup.PVP_DAILY,
                confidencePercent = 42,
                status = ModeConfidenceStatus.PERKIRAAN,
                signals = (signals + "Irisan Daily∩Modifier: $overlapHit").distinct(),
                isAmbiguousOverlap = true,
                lockedByLobby = false,
                detectedModifierIds = detectedMods,
                reasoning = "Nama '$overlapHit' ada di daftar Daily Mode sekaligus Modifier — butuh judul/konteks layar lobby untuk memastikan."
            )
        }

        // Check Perfect Heist vs Score Rally direct HUD disambiguation
        val heistScore = computePerfectHeistScore(normBanner, hud)
        val rallyScore = computeScoreRallyScore(normBanner, hud)

        // Evaluate all official catalog entries
        val ranked = ArrayList<ModeCandidateScore>(OfficialModeCatalog.allModes.size + 4)
        val isCurrentHotColor = previousLocked?.officialModeId == "hot_color"
        for (entry in OfficialModeCatalog.allModes) {
            val bannerSim = computeBannerSimilarity(normBanner, entry)
            val hudScore = computeHudAffinity(entry, hud, normBanner, isCurrentHotColor)
            var total = if (normBanner.isNotBlank()) {
                bannerSim * 0.65 + hudScore * 0.35
            } else {
                // Mid-match with zero banner text: let strong HUD & board fingerprint carry classification!
                hudScore
            }
            if (entry.id == "perfect_heist") total = max(total, heistScore)
            if (entry.id == "score_rally") total = max(total, rallyScore)
            // Small boost for lobby match context lock
            if (hud.isLobbyScreen && bannerSim >= 0.72) total += 0.14
            // Penalty when an overlap mode has zero banner proof AND zero confirming board/HUD signal
            val hasOverlapBoardProof = (entry.id == "five_colors" && hud.observedColorCount == 5) ||
                (entry.id == "super_sized" && ((hud.gridRows ?: 7) > 7 || (hud.gridCols ?: 7) > 7)) ||
                (entry.id == "knockout" && hud.hasOpponentHpBar)
            if (isOverlapEntry(entry) && bannerSim < 0.50 && !hud.isLobbyScreen && !hasOverlapBoardProof) {
                total *= 0.60
            }
            ranked += ModeCandidateScore(
                entry = entry,
                mode = entry.baseEngineMode,
                score = total.coerceIn(0.0, 1.0),
                bannerMatchScore = bannerSim,
                hudMatchScore = hudScore,
                signals = signals
            )
        }

        // Extra format aliases (Party / Showdown / Knockout / Match Rumble)
        if (normBanner.isNotBlank()) {
            for ((alias, gm, label) in EXTRA_FORMAT_ALIASES) {
                val sim = fuzzyContainsSimilarity(normBanner, alias)
                if (sim >= 0.74) {
                    val existing = OfficialModeCatalog.defaultEntryFor(gm)
                    val hudBoost = if (gm == GameMode.MATCH_RUMBLE && hud.hasTop3Lives) 0.25 else 0.10
                    val total = (sim * 0.78 + hudBoost).coerceIn(0.0, 1.0)
                    ranked += ModeCandidateScore(
                        entry = existing,
                        mode = gm,
                        score = total,
                        bannerMatchScore = sim,
                        hudMatchScore = hudBoost,
                        signals = signals + "Alias:$label"
                    )
                }
            }
        }

        // Check generic Solo/PvP HUD-only fallback when banner is empty
        val best = ranked.maxByOrNull { it.score }

        // If previously locked in lobby and current frame is mid-match without a new lobby banner,
        // keep the locked context and passively strengthen confidence with HUD cues.
        if (previousLocked != null &&
            previousLocked.lockedByLobby &&
            !hud.isLobbyScreen &&
            normBanner.isBlank() &&
            !hasContradictingHud(previousLocked, hud)
        ) {
            val boostedConf = max(
                previousLocked.confidencePercent,
                min(96, ((best?.score ?: 0.5) * 100.0).toInt())
            )
            return previousLocked.copy(
                confidencePercent = boostedConf,
                signals = (previousLocked.signals + hud.signalLabels()).distinct(),
                detectedModifierIds = previousLocked.detectedModifierIds + detectedMods,
                autoSwitched = false,
                reasoning = "Konteks terkunci dari lobby & diperkuat sinyal HUD."
            )
        }

        val reliablePrev = previousLocked?.takeIf {
            it.status != ModeConfidenceStatus.UNKNOWN && it.officialModeId != null
        }
        val fallbackUserMode = manualOverrideMode ?: reliablePrev?.mode ?: userFallbackMode ?: previousLocked?.mode
        val fallbackUserOfficialId = when {
            manualOverrideOfficialId != null -> manualOverrideOfficialId
            manualOverrideMode != null -> OfficialModeCatalog.defaultEntryFor(manualOverrideMode).id
            reliablePrev?.officialModeId != null -> reliablePrev.officialModeId
            userFallbackMode != null -> OfficialModeCatalog.defaultEntryFor(userFallbackMode).id
            else -> previousLocked?.officialModeId
        }

        val bestPercent = ((best?.score ?: 0.0) * 100.0).toInt().coerceIn(0, 100)
        if (best == null || bestPercent < PERKIRAAN_THRESHOLD_PERCENT) {
            // Very ambiguous / empty input -> UNKNOWN rather than fabricating a mode
            val fallbackMode = inferConservativeFallbackMode(hud, fallbackUserMode)
            val fallbackEntry = if (fallbackMode == fallbackUserMode) {
                fallbackUserOfficialId?.let { OfficialModeCatalog.findById(it) }
                    ?: OfficialModeCatalog.defaultEntryFor(fallbackMode)
            } else {
                OfficialModeCatalog.defaultEntryFor(fallbackMode)
            }
            val usedUserFallback = fallbackUserMode != null && fallbackMode == fallbackUserMode
            return ModeClassification(
                mode = fallbackMode,
                officialModeId = if (usedUserFallback) fallbackEntry.id else null,
                displayName = if (usedUserFallback) fallbackEntry.displayName else "Belum Teridentifikasi",
                categoryGroup = fallbackEntry.categoryGroup,
                confidencePercent = bestPercent,
                status = ModeConfidenceStatus.UNKNOWN,
                signals = signals,
                detectedModifierIds = detectedMods,
                reasoning = if (usedUserFallback && userFallbackMode != null && reliablePrev == null) {
                    "Sinyal banner/HUD belum cukup kuat — mempertahankan mode setup pengguna (${fallbackEntry.displayName})."
                } else {
                    "Sinyal banner/HUD belum cukup kuat untuk memastikan mode."
                }
            )
        }

        // Check ambiguity between top two non-identical modes
        val secondDistinct = ranked
            .filter { it.entry?.id != best.entry?.id && it.mode != best.mode }
            .maxByOrNull { it.score }
        val secondPercent = ((secondDistinct?.score ?: 0.0) * 100.0).toInt()
        val isTooClose = secondDistinct != null && (bestPercent - secondPercent) < 8 && bestPercent < 82
        val isHeistRallyConflict =
            ((best.entry?.id == "perfect_heist" && secondDistinct?.entry?.id == "score_rally") ||
                (best.entry?.id == "score_rally" && secondDistinct?.entry?.id == "perfect_heist")) &&
                !hud.hasSafeLabel && !hud.hasCheckpointLabel && !hud.hasMoveRefreshLabel && !hud.hasScoreCapLabel &&
                best.bannerMatchScore < 0.78

        val status = when {
            isHeistRallyConflict || isTooClose -> ModeConfidenceStatus.PERKIRAAN
            bestPercent >= CONFIDENT_THRESHOLD_PERCENT -> ModeConfidenceStatus.CONFIDENT
            else -> ModeConfidenceStatus.PERKIRAAN
        }

        val isDifferentFromPrevious = if (previousLocked == null) {
            true
        } else {
            !previousLocked.isManuallyPinned &&
                (previousLocked.officialModeId != best.entry?.id ||
                    previousLocked.mode != best.mode ||
                    previousLocked.status == ModeConfidenceStatus.UNKNOWN)
        }
        val autoSwitched = isDifferentFromPrevious &&
            (hud.isLobbyScreen || status == ModeConfidenceStatus.CONFIDENT)

        val reason = when {
            isHeistRallyConflict -> "Perfect Heist vs Score Rally masih ambigu — butuh label Safe atau checkpoint/refresh langkah."
            isTooClose -> "Dua kandidat mode berdekatan (${best.entry?.displayName ?: best.mode.displayName} vs ${secondDistinct.entry?.displayName ?: secondDistinct.mode.displayName})."
            status == ModeConfidenceStatus.CONFIDENT && hud.isLobbyScreen -> "Cocok kuat dari banner lobby + sidik HUD; dikunci untuk sesi."
            status == ModeConfidenceStatus.CONFIDENT -> "Cocok dari gabungan teks banner & sidik jari HUD."
            else -> "Keyakinan di bawah ambang (${bestPercent}%) — gunakan status Perkiraan atau override manual."
        }

        return ModeClassification(
            mode = best.mode,
            officialModeId = best.entry?.id,
            displayName = best.entry?.displayName ?: best.mode.displayName,
            categoryGroup = best.entry?.categoryGroup ?: best.mode.group,
            confidencePercent = bestPercent,
            status = status,
            signals = signals.distinct(),
            isAmbiguousOverlap = (best.entry?.let { isOverlapEntry(it) } == true && status != ModeConfidenceStatus.CONFIDENT) ||
                isHeistRallyConflict,
            lockedByLobby = hud.isLobbyScreen && status == ModeConfidenceStatus.CONFIDENT,
            autoSwitched = autoSwitched,
            detectedModifierIds = detectedMods,
            reasoning = reason
        )
    }

    private fun hasContradictingHud(locked: ModeClassification, hud: HudFingerprint): Boolean {
        val lockedEntry = OfficialModeCatalog.findById(locked.officialModeId) ?: return false
        if (lockedEntry.isPvP && hud.hasOxygenBar && !hud.hasOpponentScore) return true
        if (lockedEntry.id == "perfect_heist" && hud.hasCheckpointLabel && hud.hasMoveRefreshLabel && !hud.hasSafeLabel) return true
        if (lockedEntry.id == "score_rally" && hud.hasSafeLabel && !hud.hasCheckpointLabel) return true
        return false
    }

    private fun computePerfectHeistScore(normBanner: String, hud: HudFingerprint): Double {
        var score = 0.0
        if (normBanner.contains("perfect heist") || normBanner.contains("perampokan sempurna")) score += 0.72
        else if (normBanner.contains("heist")) score += 0.45
        if (hud.hasSafeLabel) score += 0.55
        if (hud.hasMovesNumber || hud.hasPipStrip) score += 0.14
        if (hud.hasCheckpointLabel || hud.hasMoveRefreshLabel) score -= 0.35
        return score.coerceIn(0.0, 1.0)
    }

    private fun computeScoreRallyScore(normBanner: String, hud: HudFingerprint): Double {
        var score = 0.0
        if (normBanner.contains("score rally") || normBanner.contains("reli skor")) score += 0.72
        else if (normBanner.contains("rally")) score += 0.40
        if (hud.hasCheckpointLabel) score += 0.36
        if (hud.hasMoveRefreshLabel) score += 0.28
        if (hud.hasScoreCapLabel) score += 0.22
        if (hud.hasSafeLabel) score -= 0.40
        return score.coerceIn(0.0, 1.0)
    }

    private fun computeHudAffinity(
        entry: OfficialModeEntry,
        hud: HudFingerprint,
        normBanner: String,
        isCurrentHotColor: Boolean = false
    ): Double {
        var score = 0.0
        var maxWeight = 0.0

        fun check(weight: Double, matches: Boolean) {
            maxWeight += weight
            if (matches) score += weight
        }

        if (hud.hasPipStrip || hud.hasMovesNumber) {
            check(0.35, entry.hasMoveLimit)
        }
        if (hud.hasOxygenBar) {
            check(0.75, entry.baseEngineMode == GameMode.COSMIC_RUSH || entry.id.contains("oxygen"))
        }
        if (hud.hasOpponentHpBar) {
            check(0.75, entry.isHpMode)
        }
        if (hud.hasOpponentScore || hud.hasDualScoreCards) {
            check(0.50, entry.isPvP)
        }
        if (hud.hasSingleProgressBar && !hud.hasDualScoreCards && !hud.hasOpponentScore) {
            check(0.45, entry.isSoloEvent)
        }
        if (hud.hasRoundTimer) {
            check(0.30, entry.isRoundBased || entry.timerRule.name.contains("RUNS") || entry.isPvP)
        }
        if (hud.hasTop3Lives) {
            check(0.65, entry.baseEngineMode == GameMode.MATCH_RUMBLE || entry.isSpecialFormat)
        }
        if (hud.inGreenZoneHint != null && !hud.hasOpponentHpBar) {
            check(0.55, entry.baseEngineMode == GameMode.PARTY || entry.baseEngineMode == GameMode.MATCH_RUMBLE)
        }
        if (hud.hasTargetLabel || hud.hasScoreLabel) {
            check(0.20, entry.isSoloEvent || entry.hasMoveLimit)
        }
        if (hud.hasSafeLabel) {
            check(0.75, entry.id == "perfect_heist")
        }
        if (hud.hasCheckpointLabel || hud.hasScoreCapLabel || hud.hasMoveRefreshLabel) {
            check(0.65, entry.capsScoreAtCheckpoint || entry.id == "score_rally")
        }
        if (hud.observedColorCount == 5) {
            check(0.55, entry.id == "five_colors")
        }
        if ((hud.gridRows ?: 7) > 7 || (hud.gridCols ?: 7) > 7) {
            check(0.65, entry.id == "super_sized")
        }
        val hotConfirmed = hud.detectedHotColor != null && (normBanner.contains("hot") || isCurrentHotColor)
        if (hotConfirmed) {
            check(0.55, entry.id == "hot_color")
        }
        if (hud.hasMushroomsOnBoard) {
            check(0.45, entry.id == "mighty_mushrooms" || entry.id == "multiplier_mushrooms")
        }
        // Baseline tie-breaker so clean PvP dual-card + timer prefers PvP Standar over niche unverified Daily modes when banner is blank
        if (normBanner.isBlank() && hud.hasDualScoreCards && !hud.hasOpponentHpBar && !hud.hasTop3Lives &&
            hud.observedColorCount != 5 && (hud.gridRows ?: 7) <= 7 && !hotConfirmed && !hud.hasMushroomsOnBoard
        ) {
            check(0.32, entry.id == "pvp_standard")
        }
        if (normBanner.contains("solo") && entry.isSoloEvent) {
            score += 0.25
            maxWeight += 0.25
        }
        if (normBanner.contains("pvp") && entry.isPvP) {
            score += 0.25
            maxWeight += 0.25
        }
        return if (maxWeight <= 0.0) 0.0 else (score / maxWeight).coerceIn(0.0, 1.0)
    }

    private fun computeBannerSimilarity(normBanner: String, entry: OfficialModeEntry): Double {
        if (normBanner.isBlank()) return 0.0
        val candidates = buildList {
            add(normalizeText(entry.displayName))
            add(normalizeText(entry.id.replace('_', ' ')))
            EN_ID_MODE_ALIASES[entry.id]?.forEach { add(normalizeText(it)) }
        }
        return candidates.maxOfOrNull { alias -> fuzzyContainsSimilarity(normBanner, alias) } ?: 0.0
    }

    private fun inferConservativeFallbackMode(
        hud: HudFingerprint,
        userFallbackMode: GameMode? = null
    ): GameMode = when {
        hud.hasOxygenBar -> GameMode.COSMIC_RUSH
        hud.hasTop3Lives -> GameMode.MATCH_RUMBLE
        hud.hasOpponentHpBar -> GameMode.KNOCKOUT
        hud.hasOpponentScore -> GameMode.PVP_STANDARD
        hud.hasSafeLabel -> GameMode.PERFECT_HEIST
        hud.hasCheckpointLabel -> GameMode.SCORE_RALLY
        userFallbackMode != null -> userFallbackMode
        else -> GameMode.PVP_DAILY
    }

    private fun findDailyModifierOverlap(normBanner: String): String? {
        if (normBanner.isBlank()) return null
        return DAILY_MODIFIER_OVERLAPS.firstOrNull { overlap ->
            fuzzyContainsSimilarity(normBanner, overlap) >= 0.80
        }
    }

    private fun isOverlapEntry(entry: OfficialModeEntry): Boolean =
        entry.overlappingModifierId != null || normalizeText(entry.displayName) in DAILY_MODIFIER_OVERLAPS

    fun detectModifierIds(normText: String): Set<ModifierId> {
        if (normText.isBlank()) return emptySet()
        val hits = mutableSetOf<ModifierId>()
        for (mod in OfficialModifierCatalog.allModifiers) {
            val target = normalizeText(mod.displayName)
            if (target.length < 4) continue
            val isSingleShortToken = !target.contains(' ') && target.length <= 8
            val threshold = if (isSingleShortToken) 0.90 else 0.84
            val sim = if (isSingleShortToken) tokenBoundarySimilarity(normText, target) else fuzzyContainsSimilarity(normText, target)
            if (sim >= threshold) {
                hits += mod.id
            }
        }
        return hits
    }

    internal fun normalizeText(raw: String): String =
        raw.lowercase()
            .replace('\'', ' ')
            .replace(Regex("""[^a-z0-9:\s]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()

    internal fun tokenBoundarySimilarity(haystack: String, needle: String): Double {
        if (haystack.isBlank() || needle.isBlank()) return 0.0
        val hTokens = haystack.split(' ').filter { it.isNotBlank() }
        val nTokens = needle.split(' ').filter { it.isNotBlank() }
        if (hTokens.isEmpty() || nTokens.isEmpty()) return 0.0
        if (nTokens.size == 1) {
            val target = nTokens.first()
            return hTokens.maxOfOrNull { tok ->
                if (tok == target) 1.0 else if (tok.length >= 4) normalizedLevenshtein(tok, target) else 0.0
            } ?: 0.0
        }
        val winLen = min(hTokens.size, nTokens.size)
        if (hTokens.size < nTokens.size) return 0.0
        var best = 0.0
        for (start in 0..(hTokens.size - winLen)) {
            val slice = hTokens.subList(start, start + winLen).joinToString(" ")
            val sim = normalizedLevenshtein(slice, needle)
            if (sim > best) best = sim
        }
        return best
    }

    internal fun fuzzyContainsSimilarity(haystack: String, needle: String): Double {
        if (haystack.isBlank() || needle.isBlank()) return 0.0
        if (haystack == needle) return 1.0
        if (haystack.contains(needle)) {
            val coverage = (needle.length.toDouble() / haystack.length.toDouble()).coerceIn(0.0, 1.0)
            return (0.86 + 0.14 * coverage).coerceAtMost(1.0)
        }
        val hTokens = haystack.split(' ').filter { it.isNotBlank() }
        val nTokens = needle.split(' ').filter { it.isNotBlank() }
        if (hTokens.isEmpty() || nTokens.isEmpty()) return 0.0

        // Best sliding window of length nTokens over haystack tokens
        val winLen = min(hTokens.size, nTokens.size)
        var best = 0.0
        for (start in 0..(hTokens.size - winLen)) {
            val slice = hTokens.subList(start, start + winLen).joinToString(" ")
            val sim = normalizedLevenshtein(slice, needle)
            if (sim > best) best = sim
        }
        // Also compare whole strings for short noisy banners
        val whole = normalizedLevenshtein(haystack, needle)
        return max(best, whole)
    }

    internal fun normalizedLevenshtein(a: String, b: String): Double {
        if (a == b) return 1.0
        val maxLen = max(a.length, b.length)
        if (maxLen == 0) return 1.0
        val dist = levenshtein(a, b)
        return (1.0 - dist.toDouble() / maxLen.toDouble()).coerceIn(0.0, 1.0)
    }

    private fun levenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        val prev = IntArray(n + 1) { it }
        val curr = IntArray(n + 1)
        for (i in 1..m) {
            curr[0] = i
            val ca = a[i - 1]
            for (j in 1..n) {
                val cost = if (ca == b[j - 1]) 0 else 1
                curr[j] = min(min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            System.arraycopy(curr, 0, prev, 0, n + 1)
        }
        return prev[n]
    }
}

/**
 * 2-frame anti-flicker hysteresis for mid-match mode switching.
 * Confident lobby classifications lock immediately; mid-match visual switches require
 * 2 consistent frames before applying.
 */
class ModeStabilityTracker {
    private var pendingKey: String? = null
    private var pendingCount: Int = 0
    private var committedKey: String? = null

    fun observe(
        classification: ModeClassification,
        currentActiveMode: GameMode,
        currentActiveOfficialId: String?
    ): ModeClassification {
        if (classification.isManuallyPinned || classification.status == ModeConfidenceStatus.UNKNOWN) {
            pendingKey = null
            pendingCount = 0
            return classification.copy(autoSwitched = false)
        }

        val activeKey = "${currentActiveOfficialId ?: ""}:${currentActiveMode.name}"
        val candidateKey = "${classification.officialModeId ?: ""}:${classification.mode.name}"

        if (candidateKey == activeKey) {
            committedKey = candidateKey
            pendingKey = null
            pendingCount = 0
            return classification.copy(autoSwitched = false)
        }

        // Immediate commit on confident lobby banner OR 2-frame confirmation mid-match
        if (classification.lockedByLobby && classification.status == ModeConfidenceStatus.CONFIDENT) {
            committedKey = candidateKey
            pendingKey = null
            pendingCount = 0
            return classification.copy(autoSwitched = true)
        }

        if (pendingKey == candidateKey) {
            pendingCount++
        } else {
            pendingKey = candidateKey
            pendingCount = 1
        }

        val requiredFrames = if (classification.status == ModeConfidenceStatus.CONFIDENT) 2 else 3
        return if (pendingCount >= requiredFrames && classification.confidencePercent >= 56) {
            committedKey = candidateKey
            pendingKey = null
            pendingCount = 0
            classification.copy(autoSwitched = true)
        } else {
            classification.copy(autoSwitched = false)
        }
    }

    fun reset() {
        pendingKey = null
        pendingCount = 0
        committedKey = null
    }
}
