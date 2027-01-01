package com.example.model

/**
 * Mode contexts, 31 official Candivore modifiers, mutations, move zones,
 * HUD authority sources, kill-switches, and thermal adaptation profiles.
 */
enum class ContextGroup(val displayName: String) {
    SOLO("Solo"),
    PVP_DAILY("PvP Harian"),
    SPECIAL_FORMAT("Format Khusus")
}

enum class TimerPauseRule(val displayName: String) {
    PAUSES_ON_ANIMATION("Timer berhenti saat animasi"),
    RUNS_DURING_ANIMATION("Timer berjalan terus"),
    OXYGEN_BOOSTER_PAUSE_ONLY("Oksigen berhenti hanya saat aktivasi booster")
}

enum class GameMode(
    val displayName: String,
    val shortBadge: String,
    val group: ContextGroup,
    val hasMoveLimit: Boolean,
    val isPvP: Boolean,
    val isRoundBased: Boolean = false,
    val isHpMode: Boolean = false,
    val timerRule: TimerPauseRule = TimerPauseRule.PAUSES_ON_ANIMATION,
    val capsScoreAtCheckpoint: Boolean = false,
    val prefersSpeedWhenLowTime: Boolean = false,
    val description: String = ""
) {
    // ─── SOLO EVENTS (8 resmi) ───
    PERFECT_HEIST("Perfect Heist", "Heist", ContextGroup.SOLO, true, false, description = "Kumpulkan semua Safe dalam batas langkah."),
    SCORE_RALLY("Score Rally", "Rally", ContextGroup.SOLO, true, false, capsScoreAtCheckpoint = true, description = "Poin di atas checkpoint mubazir; checkpoint isi ulang langkah."),
    COSMIC_RUSH("Cosmic Rush", "Cosmic", ContextGroup.SOLO, false, false, timerRule = TimerPauseRule.OXYGEN_BOOSTER_PAUSE_ONLY, prefersSpeedWhenLowTime = true, description = "Extra move tambah oksigen; oksigen berhenti hanya saat aktivasi booster."),
    SPEED_SOLO("Solo Speed", "Speed", ContextGroup.SOLO, false, false, timerRule = TimerPauseRule.RUNS_DURING_ANIMATION, prefersSpeedWhenLowTime = true, description = "Timer cepat; rencanakan langkah saat animasi berjalan."),
    MUTATION_LAB("Mutation Lab", "MutLab", ContextGroup.SOLO, true, false, description = "Mutation point memberi +3 langkah; DNA terakumulasi."),
    SOLO_QUEST("Solo Quest", "Quest", ContextGroup.SOLO, true, false, description = "Rangkaian level Solo berurutan dengan hadiah puncak."),
    BOOSTER_RUN("Booster Run", "BRun", ContextGroup.SOLO, true, false, description = "3 nyawa; main lebih konservatif untuk hemat nyawa."),
    GOLD_RUSH("Gold Rush", "Gold", ContextGroup.SOLO, true, false, description = "Kejar skor Top 3 grup agar booster tidak hangus."),

    // ─── PVP HARIAN ───
    PVP_STANDARD("PvP Standar", "PvP", ContextGroup.PVP_DAILY, false, true, description = "Papan bersama; timer berhenti selama animasi."),
    PVP_DAILY("Daily PvP", "Daily", ContextGroup.PVP_DAILY, false, true, description = "Mode harian dengan hingga 3 modifier aktif."),
    KNOCKOUT("Knockout", "KO", ContextGroup.PVP_DAILY, false, true, isHpMode = true, description = "Skor menjadi damage HP lawan."),
    WIN_BY_ROUNDS("Win by Rounds", "Rounds", ContextGroup.PVP_DAILY, true, true, isRoundBased = true, description = "Menang ronde lebih penting daripada margin besar."),
    TAP_OR_SWAP("Tap or Swap", "Tap/Swp", ContextGroup.PVP_DAILY, false, true, description = "Mode terbaru update Candivore; evaluasi konservatif (ESTIMATED)."),

    // ─── FORMAT KHUSUS ───
    PARTY("Party", "Party", ContextGroup.SPECIAL_FORMAT, false, true, timerRule = TimerPauseRule.RUNS_DURING_ANIMATION, prefersSpeedWhenLowTime = true, description = "Zona hijau top 50%; timer berjalan saat animasi."),
    MATCH_RUMBLE("Match Rumble", "Rumble", ContextGroup.SPECIAL_FORMAT, false, true, isRoundBased = true, timerRule = TimerPauseRule.RUNS_DURING_ANIMATION, prefersSpeedWhenLowTime = true, description = "Eliminasi zona merah tiap ronde; timer berjalan terus."),
    SHOWDOWN("Showdown", "Shwdwn", ContextGroup.SPECIAL_FORMAT, false, false, timerRule = TimerPauseRule.RUNS_DURING_ANIMATION, prefersSpeedWhenLowTime = true, description = "Papan independen & waktu sama; timer tidak berhenti."),
    BEST_TURN_WINS("Best Turn Wins", "BestTrn", ContextGroup.SPECIAL_FORMAT, true, true, description = "Kejar satu giliran skor ledakan terbesar (oportunistik)."),
    BOOSTER_CLASH("Booster Clash", "Clash", ContextGroup.SPECIAL_FORMAT, false, true, description = "Duel booster setier sama; pemenang mengambil booster lawan.")
}

enum class ModifierId(val displayName: String, val isSupportedExplicitly: Boolean = true) {
    FOUR_ROUNDS("4 Rounds"),
    FIVE_ROUNDS("5 Rounds"),
    FIVE_COLORS("5 Colors"),
    SEVEN_COLORS("7 Colors"),
    ANTI_GRAVITY("Anti Gravity"),
    ANY_MOVE("Any Move"),
    BLOW_EM_UP("Blow 'Em Up"),
    BOOSTED("Boosted"),
    COLOR_CRYSTALS("Color Crystals"),
    GIMME_GREENS("Gimme Greens"),
    KNOCKOUT("Knockout"),
    LIGHTNING_STRIKE("Lightning Strike"),
    LIMITED_ACTIVATIONS("Limited Activations"),
    MONKEY_SKULLS("Monkey Joojoo's Skulls"),
    MUSHROOMS("Mushrooms"),
    PERK_RELOAD("Perk Reload"),
    RAINBOW("Rainbow"),
    RAINBOW_ENERGY("Rainbow Energy"),
    RAMP_UP("Ramp Up"),
    RED_ALERT("Red Alert"),
    SHARED_ENERGY("Shared Energy"),
    SPECIAL_O_RAMA("Special O Rama"),
    SPRINT("Sprint"),
    SQUARE_MATCH("Square Match"),
    SUPER_SIZED("Super Sized"),
    SUPER_SPRINT("Super Sprint"),
    TRIPLE_SPRINT("Triple Sprint"),
    TRICKY_TRIPLES("Tricky Triples"),
    VINNIE_HEARTS("Vinnie Valentine's Hearts"),
    YUMMY_YELLOWS("Yummy Yellows"),
    ZANY_ZAPPERS("Zany Zappers"),
    UNKNOWN_MODIFIER("Modifier Tak Dikenal", isSupportedExplicitly = false)
}

enum class PermanentMutation(val displayName: String, val shortTag: String) {
    BOMBS_ON_REFILL("Bombs on Refill", "BomRefill"),
    BOMBS_BIGGER_BLAST("Bombs Explode Further", "BomLuas"),
    AUTO_EXPLODE_SPECIALS("Specials Auto-Explode", "AutoSpec"),
    HORIZONTAL_ROW_BLAST("Horizontal → Ledak Baris", "H→Baris"),
    VERTICAL_COL_BLAST("Vertical → Ledak Kolom", "V→Kolom"),
    COLOR_EXTRA_VALUE("Warna +2/+3 Poin", "Warna+"),
    COLOR_BONUS_ENERGY("Warna → Energi Ekstra", "Warna⚡"),
    COLOR_SPAWN_SPECIAL("Warna → Special", "Warna★")
}

enum class MoveSource(val badge: String) {
    MANUAL("Manual"),
    PIPS("Titik"),
    OCR("OCR"),
    LOCAL_ESTIMATE("Perkiraan"),
    SETUP("Setup")
}

enum class MoveZone(val label: String, val shortBadge: String) {
    NORMAL("Normal", ""),
    CRITICAL("Kritis", "KRITIS"),
    LAST("Terakhir", "LAST!"),
    OUT_OF_MOVES("Habis", "HABIS")
}

enum class ColorBlindAssistOption(val label: String) {
    AUTO("Otomatis"),
    ON("On"),
    OFF("Off")
}

enum class RiskProfile(val label: String) {
    CONSERVATIVE("Konservatif"),
    BALANCED("Seimbang"),
    OPPORTUNISTIC("Oportunistik")
}

enum class EngineSpeedPreset(
    val label: String,
    val budgetMs: Long,
    val mcRound1Samples: Int,
    val mcRound2Samples: Int,
    val finalists: Int,
    val beamTopK: Int,
    val pvpTopK: Int,
    val mcBeamR1Samples: Int = 0,
    val mcBeamR2Samples: Int = 0
) {
    BALANCED("Seimbang ≤550 ms", 550L, 10, 26, 5, 10, 6, mcBeamR1Samples = 4, mcBeamR2Samples = 10),
    FLASH("Kilat ≤250 ms", 250L, 0, 0, 0, 3, 2, mcBeamR1Samples = 0, mcBeamR2Samples = 0),
    DEEP("Dalam ≤1.1 s", 1100L, 16, 44, 6, 12, 8, mcBeamR1Samples = 8, mcBeamR2Samples = 20)
}

enum class ThermalLevel(
    val label: String,
    val mcRound1Samples: Int,
    val mcRound2Samples: Int,
    val finalists: Int,
    val timeBudgetMs: Long,
    val budgetScale: Double = 1.0,
    val mcScale: Double = 1.0
) {
    NORMAL("Normal", 8, 20, 4, 480L, budgetScale = 1.0, mcScale = 1.0),
    LIGHT("Hangat Ringan", 4, 12, 3, 360L, budgetScale = 0.75, mcScale = 0.60),
    MODERATE("Panas Sedang", 3, 8, 2, 260L, budgetScale = 0.55, mcScale = 0.40),
    SEVERE("Panas Tinggi", 0, 0, 0, 140L, budgetScale = 0.30, mcScale = 0.0);

    fun effectiveBudgetMs(preset: EngineSpeedPreset): Long =
        kotlin.math.round(preset.budgetMs * budgetScale).toLong().coerceAtLeast(100L)

    fun effectiveMcR1(preset: EngineSpeedPreset): Int =
        if (this == SEVERE || preset.mcRound1Samples <= 0) 0
        else kotlin.math.round(preset.mcRound1Samples * mcScale).toInt().coerceAtLeast(1)

    fun effectiveMcR2(preset: EngineSpeedPreset): Int =
        if (this == SEVERE || preset.mcRound2Samples <= 0) 0
        else kotlin.math.round(preset.mcRound2Samples * mcScale).toInt().coerceAtLeast(1)

    fun effectiveFinalists(preset: EngineSpeedPreset): Int =
        if (this == SEVERE || preset.finalists <= 0) 0
        else kotlin.math.round(preset.finalists * budgetScale).toInt().coerceAtLeast(1)
}

data class KillSwitchConfig(
    val enableMonteCarlo: Boolean = true,
    val enableBeam2Ply: Boolean = true,
    val enableOpponentExpectimax: Boolean = true,
    val enableTimingAdvisor: Boolean = true,
    val enableSpecialDetector: Boolean = true,
    val enableSpecialCrossCheck: Boolean = true,
    val enableAutoHideNonGame: Boolean = true,
    val enableHapticTurnAlert: Boolean = false,
    val autoFlashOnTimerMode: Boolean = true,
    val speedPreset: EngineSpeedPreset = EngineSpeedPreset.DEEP
)

data class HudLocks(
    val movesLocked: Boolean = false,
    val scoreLocked: Boolean = false,
    val targetLocked: Boolean = false,
    val opponentScoreLocked: Boolean = false,
    val hpLocked: Boolean = false,
    val timerLocked: Boolean = false,
    val boosterLocked: Boolean = false
) {
    val anyLocked: Boolean
        get() = movesLocked || scoreLocked || targetLocked || opponentScoreLocked || hpLocked || timerLocked || boosterLocked
}

enum class MutationLabVariant(val displayName: String, val shortLabel: String) {
    SOLO("Solo (25 mnt • +3 langkah)", "Solo"),
    DAILY("Daily Mode (PvP + Mutasi)", "Daily"),
    PVP("PvP (Mutasi tiap ronde)", "PvP"),
    RUMBLE("Rumble (Semua pemain)", "Rumble")
}

data class LastSetupSnapshot(
    val officialModeId: String,
    val modifiers: Set<ModifierId> = emptySet(),
    val boosterId: String? = null,
    val perk1Id: String? = null,
    val perk2Id: String? = null,
    val hotColor: PieceColor? = null,
    val energizedColors: Set<PieceColor> = emptySet(),
    val extraMoveMinMatch: Int = 4,
    val mutationLabVariant: MutationLabVariant = MutationLabVariant.SOLO,
    val soloQuestSubModeId: String? = null,
    val activeTargetColumn: Int? = null,
    val activeMutations: Set<PermanentMutation> = emptySet(),
    val totalRounds: Int? = null
)

data class EventParameters(
    val currentScore: Int = 0,
    val targetScore: Int? = 600,
    val checkpoints: List<Int> = emptyList(),
    val movesRemaining: Int? = 7,
    val movesSource: MoveSource = MoveSource.SETUP,
    val oxygenSeconds: Int? = null,
    val turnSecondsRemaining: Int? = 30,
    val opponentScore: Int? = null,
    val playerHp: Int? = null,
    val opponentHp: Int? = null,
    val currentRound: Int = 1,
    val totalRounds: Int = 5,
    val inPartyGreenZone: Boolean = true,
    val isPlayerTurn: Boolean = true,
    val activeModifiers: Set<ModifierId> = emptySet(),
    val activeMutations: Set<PermanentMutation> = emptySet(),
    val activeBoosterId: String? = null,
    val isBoosterReady: Boolean = false,
    val boosterActivationsThisTurn: Int = 0,
    val boosterActivationsThisRound: Int = 0,
    val boosterFillerColors: Set<PieceColor> = setOf(PieceColor.BLUE),
    val hotColor: PieceColor? = null,
    val hotColorValues: Map<PieceColor, Int> = mapOf(
        PieceColor.GREEN to 2,
        PieceColor.ORANGE to 3,
        PieceColor.PURPLE to 4,
        PieceColor.YELLOW to 5
    ),
    val rainbowColorValues: Map<PieceColor, Int> = mapOf(
        PieceColor.GREEN to 2,
        PieceColor.ORANGE to 3,
        PieceColor.PURPLE to 4,
        PieceColor.YELLOW to 5,
        PieceColor.BLUE to 1,
        PieceColor.RED to 1,
        PieceColor.WHITE to 1
    ),
    val columnMultipliers: Map<Int, Float> = emptyMap(),
    val activeMushroomMultiplier: Float = 1f,
    val isFinalCheckpoint: Boolean = false,
    val isBoosterRunLastLife: Boolean = false,
    val stakesMultiplier: Int = 1,
    val shieldActive: Boolean = false,
    val selectedOfficialModeId: String? = null,
    val mutationLabVariant: MutationLabVariant = MutationLabVariant.SOLO,
    val soloQuestSubModeId: String? = null,
    val energizedColors: Set<PieceColor> = emptySet(),
    val extraMoveMinMatch: Int = 4,
    val activeTargetColumn: Int? = null,
    val floorIsLavaHits: Map<Int, Int> = emptyMap(),
    val highlightedSpots: Set<CellCoord> = emptySet(),
    val selectedPerkIds: Pair<String?, String?>? = null,
    val boosterChargeCurrent: Int? = null,
    val boosterChargeTarget: Int? = null,
    val isBoosterChargeEstimated: Boolean = false,
    val boosterTierHint: BoosterTier? = null,
    val perk1Available: Boolean = true,
    val perk2Available: Boolean = true,
    val activeBoosterIsPowerUp: Boolean = false
) {
    fun hasModifier(id: ModifierId): Boolean = id in activeModifiers

    fun isAntiGravity(): Boolean =
        hasModifier(ModifierId.ANTI_GRAVITY) || selectedOfficialModeId == "anti_gravity"

    fun isSquareMatch(): Boolean =
        hasModifier(ModifierId.SQUARE_MATCH) || selectedOfficialModeId == "square_match"

    fun isAnyMove(): Boolean = hasModifier(ModifierId.ANY_MOVE)

    fun isColorCrush(): Boolean =
        selectedOfficialModeId == "color_crush"

    fun isHotColor(): Boolean =
        selectedOfficialModeId == "hot_color" && hotColor != null

    fun isRainbow(): Boolean =
        hasModifier(ModifierId.RAINBOW) || selectedOfficialModeId == "rainbow"

    fun isGimmeGreens(): Boolean = hasModifier(ModifierId.GIMME_GREENS)
    fun isYummyYellows(): Boolean = hasModifier(ModifierId.YUMMY_YELLOWS)
    fun isRedAlert(): Boolean = hasModifier(ModifierId.RED_ALERT)
    fun isSharedEnergy(): Boolean = hasModifier(ModifierId.SHARED_ENERGY)

    fun isBlowEmUp(): Boolean =
        hasModifier(ModifierId.BLOW_EM_UP) || selectedOfficialModeId == "blow_em_up"

    fun isLightningStrike(): Boolean = hasModifier(ModifierId.LIGHTNING_STRIKE)

    fun isMushrooms(): Boolean =
        hasModifier(ModifierId.MUSHROOMS) ||
            selectedOfficialModeId == "mighty_mushrooms" ||
            selectedOfficialModeId == "multiplier_mushrooms"

    fun nextCheckpointGap(): Int? {
        val next = checkpoints.firstOrNull { it > currentScore } ?: targetScore ?: return null
        return (next - currentScore).coerceAtLeast(0)
    }

    fun moveZone(mode: GameMode): MoveZone {
        val officialEntry = OfficialModeCatalog.findById(selectedOfficialModeId)
        val effectiveHasMoveLimit = officialEntry?.let {
            if (it.id == "mutation_lab_daily" || it.id == "mutation_lab_solo") {
                mutationLabVariant == MutationLabVariant.SOLO
            } else if (it.id == "solo_quest" && soloQuestSubModeId != null) {
                OfficialModeCatalog.findById(soloQuestSubModeId)?.hasMoveLimit ?: it.hasMoveLimit
            } else {
                it.hasMoveLimit
            }
        } ?: mode.hasMoveLimit

        val hasStepLimit = effectiveHasMoveLimit ||
            hasModifier(ModifierId.SPRINT) ||
            hasModifier(ModifierId.SUPER_SPRINT) ||
            hasModifier(ModifierId.TRIPLE_SPRINT) ||
            hasModifier(ModifierId.TRICKY_TRIPLES)
        if (!hasStepLimit) return MoveZone.NORMAL
        val m = movesRemaining ?: return MoveZone.NORMAL
        return when {
            m <= 0 -> MoveZone.OUT_OF_MOVES
            m == 1 -> MoveZone.LAST
            m <= 3 -> MoveZone.CRITICAL
            else -> MoveZone.NORMAL
        }
    }

    fun isOxygenCritical(mode: GameMode): Boolean {
        val isCosmic = mode == GameMode.COSMIC_RUSH ||
            selectedOfficialModeId == "cosmic_rush" ||
            (selectedOfficialModeId == "solo_quest" && soloQuestSubModeId == "cosmic_rush")
        return isCosmic && (oxygenSeconds ?: 999) <= 12
    }

    fun isHpCritical(mode: GameMode): Boolean {
        val isHp = OfficialModeCatalog.findById(selectedOfficialModeId)?.isHpMode == true ||
            mode.isHpMode ||
            hasModifier(ModifierId.KNOCKOUT)
        return isHp && (playerHp ?: 999) <= 80
    }

    fun isFinalRound(mode: GameMode): Boolean {
        val isRounds = OfficialModeCatalog.findById(selectedOfficialModeId)?.isRoundBased == true ||
            mode.isRoundBased ||
            hasModifier(ModifierId.FOUR_ROUNDS) ||
            hasModifier(ModifierId.FIVE_ROUNDS) ||
            hasModifier(ModifierId.SPRINT) ||
            hasModifier(ModifierId.SUPER_SPRINT) ||
            hasModifier(ModifierId.TRIPLE_SPRINT) ||
            hasModifier(ModifierId.TRICKY_TRIPLES)
        return isRounds && currentRound >= totalRounds
    }

    fun scoreValueFor(color: PieceColor): Int = when {
        isYummyYellows() -> if (color == PieceColor.YELLOW) 3 else 0
        isGimmeGreens() && color == PieceColor.GREEN -> 5
        isHotColor() && color == hotColor -> hotColorValues[color] ?: 4
        isRainbow() -> rainbowColorValues[color] ?: color.defaultRainbowScore
        else -> 1
    }

    /**
     * Separate key for physical simulation caching (excludes HUD-only parameters like score/target/moves).
     */
    fun physicalModifierHash(): Int {
        var h = 17
        h = 31 * h + (selectedOfficialModeId?.hashCode() ?: 0)
        h = 31 * h + mutationLabVariant.ordinal
        h = 31 * h + (soloQuestSubModeId?.hashCode() ?: 0)
        h = 31 * h + isAntiGravity().hashCode()
        h = 31 * h + isSquareMatch().hashCode()
        h = 31 * h + isAnyMove().hashCode()
        h = 31 * h + isLightningStrike().hashCode()
        h = 31 * h + isBlowEmUp().hashCode()
        h = 31 * h + isColorCrush().hashCode()
        h = 31 * h + isRainbow().hashCode()
        h = 31 * h + isHotColor().hashCode()
        h = 31 * h + isGimmeGreens().hashCode()
        h = 31 * h + isYummyYellows().hashCode()
        h = 31 * h + isRedAlert().hashCode()
        h = 31 * h + isSharedEnergy().hashCode()
        h = 31 * h + isMushrooms().hashCode()
        h = 31 * h + hasModifier(ModifierId.BOOSTED).hashCode()
        h = 31 * h + hasModifier(ModifierId.SPECIAL_O_RAMA).hashCode()
        h = 31 * h + (hotColor?.ordinal ?: -1)
        h = 31 * h + energizedColors.hashCode()
        h = 31 * h + extraMoveMinMatch
        h = 31 * h + (activeTargetColumn ?: -1)
        h = 31 * h + floorIsLavaHits.hashCode()
        h = 31 * h + highlightedSpots.hashCode()
        h = 31 * h + activeMushroomMultiplier.toBits()
        h = 31 * h + columnMultipliers.hashCode()
        h = 31 * h + boosterFillerColors.hashCode()
        h = 31 * h + hotColorValues.hashCode()
        h = 31 * h + rainbowColorValues.hashCode()
        h = 31 * h + activeModifiers.sortedBy { it.ordinal }.hashCode()
        h = 31 * h + activeMutations.hashCode()
        return h
    }
}

data class UtilityWeights(
    val directPointWeight: Double = 1.6,
    val destroyedPieceWeight: Double = 2.0,
    val cascadeBonusWeight: Double = 4.5,
    val specialCreatedWeight: Double = 14.0,
    val specialTriggeredWeight: Double = 12.0,
    val extraMoveWeight: Double = 22.0,
    val boosterChargeWeight: Double = 9.0,
    val mushroomWeight: Double = 16.0,
    val setupBonusWeight: Double = 5.0,
    val opponentOpportunityPenalty: Double = 1.15,
    val opponentSpecialPenalty: Double = 18.0,
    val redAlertPenalty: Double = 12.0,
    val speedPenaltyPerWave: Double = 4.5,
    val breakSpecialComboPenalty: Double = 45.0,
    val breakMatch4Penalty: Double = 22.0,
    val deadBoardPenalty: Double = 28.0
)

/**
 * User inventory & economic profile for PairRecommender and TimingAdvisor.
 */
data class UserInventoryProfile(
    val isConfigured: Boolean = false,
    val trophyCount: Int = 4000,
    val ownedBoosterIds: Set<String> = emptySet(),
    val ownedPerkIds: Set<String> = emptySet(),
    val powerUpBoosterIds: Set<String> = emptySet(),
    val shieldActive: Boolean = false,
    val stakesMultiplier: Int = 1,
    val lastUsedByMode: Map<GameMode, Triple<String?, String?, String?>> = emptyMap()
) {
    val isLegendsLeague: Boolean get() = trophyCount >= 30_000
}
