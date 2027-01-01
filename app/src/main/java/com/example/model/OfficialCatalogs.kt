package com.example.model

/**
 * Katalog resmi lengkap Candivore (snapshot riset 31 Desember 2026):
 * - 47 Daily Modes (B1–B47), termasuk 10 Studio (200–3.500 trofi)
 * - 8 Solo Events (C1–C8), dengan catatan rebalance Solo hanya pada C1–C6
 * - 3 Format non-Daily/non-Solo (PvP Standar, Match Rumble & Booster Clash)
 * - 31 Modifier resmi (D1–D31) dengan 9 irisan Daily ∩ Modifier serta penjaga konflik
 */
enum class ModeCategoryTab(val displayName: String) {
    SOLO("Solo (8)"),
    SPECIAL_FORMAT("Format Khusus"),
    STUDIO("Studio (10)"),
    DAILY("Daily (47)")
}

enum class CatalogVerification(val badgeLabel: String) {
    RESMI("RESMI"),
    RESMI_PARSIAL("RESMI (angka dasar BELUM)"),
    KOMUNITAS("KOMUNITAS"),
    ESTIMATED("ESTIMATED"),
    BELUM_TERVERIFIKASI("BELUM TERVERIFIKASI")
}

enum class ModifierConflictGroup {
    NONE,
    PALETTE_SIZE,
    RED_ENERGY,
    ROUND_STRUCTURE
}

enum class ContextualInputKind {
    HOT_COLOR,
    ENERGIZED_COLORS,
    EXTRA_MOVES_X,
    TARGET_COLUMN,
    VEGAS_SPOTS,
    COSMIC_OXYGEN,
    KNOCKOUT_HP,
    ROUNDS,
    COLUMN_MULTIPLIERS
}

data class OfficialModeEntry(
    val id: String,
    val code: String,
    val displayName: String,
    val categoryGroup: ContextGroup,
    val isDailyMode: Boolean,
    val isSoloEvent: Boolean,
    val isSpecialFormat: Boolean = false,
    val isStudio: Boolean = false,
    val studioUnlockTrophies: Int? = null,
    val unlockBadge: String,
    val baseEngineMode: GameMode,
    val hasMoveLimit: Boolean,
    val isPvP: Boolean,
    val isIndependentBoard: Boolean = false,
    val isRoundBased: Boolean = false,
    val isHpMode: Boolean = false,
    val timerRule: TimerPauseRule = TimerPauseRule.PAUSES_ON_ANIMATION,
    val hardZeroSecondLockout: Boolean = false,
    val capsScoreAtCheckpoint: Boolean = false,
    val overlappingModifierId: ModifierId? = null,
    val hasSoloRebalanceNotice: Boolean = false,
    val verificationStatus: CatalogVerification = CatalogVerification.RESMI,
    val shortRuleText: String,
    val strategyTag: String,
    val antiConfusionNote: String? = null,
    val unverifiedNote: String? = null,
    val contextualInputs: Set<ContextualInputKind> = emptySet()
)

data class OfficialModifierEntry(
    val id: ModifierId,
    val code: String,
    val displayName: String,
    val shortRuleText: String,
    val conflictGroup: ModifierConflictGroup = ModifierConflictGroup.NONE,
    val overlappingDailyModeId: String? = null,
    val verificationStatus: CatalogVerification = CatalogVerification.RESMI,
    val contextualInputs: Set<ContextualInputKind> = emptySet(),
    val unverifiedNote: String? = null
)

object OfficialModeCatalog {

    val allModes: List<OfficialModeEntry> = listOf(
        // ─── C1–C8: 8 SOLO EVENTS ───
        OfficialModeEntry(
            id = "perfect_heist", code = "C1", displayName = "Perfect Heist",
            categoryGroup = ContextGroup.SOLO, isDailyMode = false, isSoloEvent = true,
            unlockBadge = "Master (jendela 25 mnt)", baseEngineMode = GameMode.PERFECT_HEIST,
            hasMoveLimit = true, isPvP = false, hasSoloRebalanceNotice = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Kumpulkan semua brankas (Safe) sebelum langkah habis (25 menit, tanpa animasi star).",
            strategyTag = "Kontrol presisi & extra move menuju Safe"
        ),
        OfficialModeEntry(
            id = "score_rally", code = "C2", displayName = "Score Rally",
            categoryGroup = ContextGroup.SOLO, isDailyMode = false, isSoloEvent = true,
            unlockBadge = "Grand Master (25 mnt)", baseEngineMode = GameMode.SCORE_RALLY,
            hasMoveLimit = true, isPvP = false, capsScoreAtCheckpoint = true,
            hasSoloRebalanceNotice = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Skor melebihi checkpoint terbuang; mencapai checkpoint me-refresh langkah.",
            strategyTag = "Plafon checkpoint (jangan overshoot)"
        ),
        OfficialModeEntry(
            id = "cosmic_rush", code = "C3", displayName = "Cosmic Rush",
            categoryGroup = ContextGroup.SOLO, isDailyMode = false, isSoloEvent = true,
            unlockBadge = "Supreme Master", baseEngineMode = GameMode.COSMIC_RUSH,
            hasMoveLimit = false, isPvP = false,
            timerRule = TimerPauseRule.OXYGEN_BOOSTER_PAUSE_ONLY, hardZeroSecondLockout = true,
            hasSoloRebalanceNotice = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Tanpa batas langkah; Match 4+ menambah oksigen. O₂ berhenti hanya saat aktivasi booster.",
            strategyTag = "Match 4+ & booster self-charge cepat",
            contextualInputs = setOf(ContextualInputKind.COSMIC_OXYGEN)
        ),
        OfficialModeEntry(
            id = "speed_solo", code = "C4", displayName = "Speed Solo",
            categoryGroup = ContextGroup.SOLO, isDailyMode = false, isSoloEvent = true,
            unlockBadge = "Legends League", baseEngineMode = GameMode.SPEED_SOLO,
            hasMoveLimit = false, isPvP = false,
            timerRule = TimerPauseRule.RUNS_DURING_ANIMATION, hasSoloRebalanceNotice = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Timer dinamis cepat; rencanakan langkah berikutnya saat animasi berjalan.",
            strategyTag = "Animasi pendek & tempo cepat"
        ),
        OfficialModeEntry(
            id = "mutation_lab_solo", code = "C5", displayName = "Mutation Lab (Solo)",
            categoryGroup = ContextGroup.SOLO, isDailyMode = false, isSoloEvent = true,
            unlockBadge = "Solo Event", baseEngineMode = GameMode.MUTATION_LAB,
            hasMoveLimit = true, isPvP = false, hasSoloRebalanceNotice = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Setiap mutation point memberi +3 langkah dan mutasi dapat ditumpuk.",
            strategyTag = "Akumulasi DNA (+3 langkah/titik)",
            antiConfusionNote = "4 wajah Mutation Lab (Solo / Daily / PvP / Rumble): pilih varian di bawah."
        ),
        OfficialModeEntry(
            id = "solo_quest", code = "C6", displayName = "Solo Quest",
            categoryGroup = ContextGroup.SOLO, isDailyMode = false, isSoloEvent = true,
            unlockBadge = "Legends League", baseEngineMode = GameMode.SOLO_QUEST,
            hasMoveLimit = true, isPvP = false, hasSoloRebalanceNotice = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Rangkaian level Solo berurutan hingga puncak; sub-mode berganti tiap level.",
            strategyTag = "Ikuti sub-mode level aktif",
            antiConfusionNote = "Pilih sub-mode level saat ini (Cosmic Rush / Heist / Rally / Mutation Lab / Speed)."
        ),
        OfficialModeEntry(
            id = "booster_run", code = "C7", displayName = "Booster Run",
            categoryGroup = ContextGroup.SOLO, isDailyMode = false, isSoloEvent = true,
            unlockBadge = "Event multi-level", baseEngineMode = GameMode.BOOSTER_RUN,
            hasMoveLimit = true, isPvP = false, hasSoloRebalanceNotice = false,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Booster & multi-perk gratis dengan 3 nyawa; gagal level kehilangan 1 nyawa (tanpa star/task).",
            strategyTag = "Konservatif menjaga 3 nyawa"
        ),
        OfficialModeEntry(
            id = "gold_rush", code = "C8", displayName = "Gold Rush",
            categoryGroup = ContextGroup.SOLO, isDailyMode = false, isSoloEvent = true,
            unlockBadge = "Event grup", baseEngineMode = GameMode.GOLD_RUSH,
            hasMoveLimit = true, isPvP = false, hasSoloRebalanceNotice = false,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Raih Top 3 grup agar booster aman; skor seri dimenangkan yang lebih dulu mencapainya.",
            strategyTag = "Cepat tembus Top 3 grup"
        ),

        // ─── 2 STANDALONE NON-DAILY / NON-SOLO FORMATS ───
        OfficialModeEntry(
            id = "pvp_standard", code = "A1", displayName = "PvP Standar",
            categoryGroup = ContextGroup.SPECIAL_FORMAT, isDailyMode = false, isSoloEvent = false,
            isSpecialFormat = true, unlockBadge = "Standar",
            baseEngineMode = GameMode.PVP_STANDARD, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Papan bersama bergantian; biru charge bar sendiri, timer berhenti saat animasi.",
            strategyTag = "Seimbang (charge biru & cegah peluang lawan)"
        ),
        OfficialModeEntry(
            id = "match_rumble", code = "E1", displayName = "Match Rumble",
            categoryGroup = ContextGroup.SPECIAL_FORMAT, isDailyMode = false, isSoloEvent = false,
            isSpecialFormat = true, unlockBadge = "Supreme Master",
            baseEngineMode = GameMode.MATCH_RUMBLE, hasMoveLimit = false, isPvP = true,
            isRoundBased = true, timerRule = TimerPauseRule.RUNS_DURING_ANIMATION,
            hardZeroSecondLockout = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Hindari zona merah tiap ronde; timer TAK pernah berhenti & pada 0d booster tak bisa aktif.",
            strategyTag = "Timer keras 0d & booster animasi pendek",
            antiConfusionNote = "Format khusus di luar 47 Daily Mode; hanya Top 3 final round menyimpan booster.",
            contextualInputs = setOf(ContextualInputKind.ROUNDS)
        ),
        OfficialModeEntry(
            id = "booster_clash", code = "E2", displayName = "Booster Clash",
            categoryGroup = ContextGroup.SPECIAL_FORMAT, isDailyMode = false, isSoloEvent = false,
            isSpecialFormat = true, unlockBadge = "Format Kompetitif",
            baseEngineMode = GameMode.BOOSTER_CLASH, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Duel booster setier sama — pemenang mengambil booster milik lawan.",
            strategyTag = "Konservatif • lindungi booster & cegah balasan",
            antiConfusionNote = "Risiko tinggi: kekalahan dapat kehilangan booster (gunakan Shield bila tersedia)."
        ),

        // ─── B1–B47: 47 DAILY MODES RESMI ───
        OfficialModeEntry(
            id = "five_colors", code = "B1", displayName = "5 Colors",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, overlappingModifierId = ModifierId.FIVE_COLORS,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Hanya lima warna di papan sehingga cascade & special jauh lebih sering.",
            strategyTag = "Palet 5 warna (rantai panjang)"
        ),
        OfficialModeEntry(
            id = "anti_gravity", code = "B2", displayName = "Anti Gravity",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, overlappingModifierId = ModifierId.ANTI_GRAVITY,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Kepingan jatuh dari bawah ke atas; prioritas baris ekstra move & tie-break terbalik.",
            strategyTag = "Gravitasi bawah→atas"
        ),
        OfficialModeEntry(
            id = "arcade_man", code = "B3", displayName = "Arcade Man",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Setiap match meledakkan seluruh baris atau kolom sesuai arah match.",
            strategyTag = "Sapuan baris/kolom penuh tiap match"
        ),
        OfficialModeEntry(
            id = "best_turn_wins", code = "B4", displayName = "Best Turn Wins",
            categoryGroup = ContextGroup.SPECIAL_FORMAT, isDailyMode = true, isSoloEvent = false,
            isSpecialFormat = true, unlockBadge = "Daily Mode",
            baseEngineMode = GameMode.BEST_TURN_WINS, hasMoveLimit = true, isPvP = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Skor akhir adalah skor 1 giliran terbaik Anda, bukan total akumulasi.",
            strategyTag = "Oportunistik (burst 1 giliran maksimal)"
        ),
        OfficialModeEntry(
            id = "blow_em_up", code = "B5", displayName = "Blow 'Em Up",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, overlappingModifierId = ModifierId.BLOW_EM_UP,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Special piece langsung meledak seketika saat terbentuk.",
            strategyTag = "Ledakan special instan (jangan simpan Detonator)"
        ),
        OfficialModeEntry(
            id = "bombs_away", code = "B6", displayName = "Bombs Away",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 1_300, unlockBadge = "Studio 1.300",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Bom jatuh saat papan di-refill; picu sebelum dimanfaatkan lawan.",
            strategyTag = "Rantai bom refill",
            unverifiedNote = "Jumlah bom per refill & radius persis BELUM TERVERIFIKASI (ESTIMATED 3×3)."
        ),
        OfficialModeEntry(
            id = "bullseye_bash", code = "B7", displayName = "Bullseye Bash",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Kepingan bullseye & mixer ditambahkan; skor bullseye naik setelah tiap langkah.",
            strategyTag = "Nilai bullseye naik tiap langkah",
            unverifiedNote = "Mekanik mixer & angka kenaikan bullseye BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "candy_world", code = "B8", displayName = "Candy World",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 1_600, unlockBadge = "Studio 1.600",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Jelly bean dapat di-match dengan keping merah maupun biru sekaligus.",
            strategyTag = "Jembatan jelly bean merah + biru",
            unverifiedNote = "Aturan charge internal jelly bean sendiri BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "color_climb", code = "B9", displayName = "Color Climb",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Dua warna tertentu menaikkan pengali skor saat di-match.",
            strategyTag = "Bangun pengali lewat 2 warna legenda",
            unverifiedNote = "Identitas 2 warna pengali & tabel nilainya BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "color_crush", code = "B10", displayName = "Color Crush",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Match meledakkan semua keping sewarna di papan, kecuali biru dan merah.",
            strategyTag = "Hapus warna non-energi terbanyak"
        ),
        OfficialModeEntry(
            id = "color_crystals", code = "B11", displayName = "Color Crystals",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 3_000, unlockBadge = "Studio 3.000",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            overlappingModifierId = ModifierId.COLOR_CRYSTALS,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Crystal meledakkan semua kepingan yang warnanya sama dengan crystal.",
            strategyTag = "Picu crystal pada warna dominan",
            antiConfusionNote = "Beda dari Gem Grab (Studio 2.000): di sini crystal meledakkan warna sejenis."
        ),
        OfficialModeEntry(
            id = "column_mania", code = "B12", displayName = "Column Mania",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Pengali kolom naik pada setiap match.",
            strategyTag = "Fokus kolom berpengali tinggi",
            contextualInputs = setOf(ContextualInputKind.COLUMN_MULTIPLIERS),
            unverifiedNote = "Skala kenaikan pengali per kolom BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "crazy_columns", code = "B13", displayName = "Crazy Columns",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Setiap kolom memiliki nilai skor berbeda (baca legenda skor di layar game).",
            strategyTag = "Targetkan kolom bernilai tertinggi",
            contextualInputs = setOf(ContextualInputKind.COLUMN_MULTIPLIERS),
            unverifiedNote = "Tabel nilai per kolom resmi BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "drillin_down", code = "B14", displayName = "Drillin' Down",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Match juga meledakkan seluruh kepingan di bawahnya dalam kolom yang sama.",
            strategyTag = "Match baris atas → sapu bawah"
        ),
        OfficialModeEntry(
            id = "dustville_duel", code = "B15", displayName = "Dustville Duel",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 400, unlockBadge = "Studio 400",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Match kepingan bandit khusus untuk memicunya sebelum dimanfaatkan lawan.",
            strategyTag = "Picu bandit secepatnya",
            unverifiedNote = "Besaran/pola ledakan bandit persis BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "energized", code = "B16", displayName = "Energized",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "2 warna acak mengisi bar booster; warna berganti setelah salah satunya di-match.",
            strategyTag = "Kejar 2 warna pengisi booster aktif",
            antiConfusionNote = "Hanya Daily Mode (BUKAN bagian dari 31 Modifier resmi).",
            contextualInputs = setOf(ContextualInputKind.ENERGIZED_COLORS),
            unverifiedNote = "Aturan rotasi & keikutsertaan merah/biru BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "extra_moves", code = "B17", displayName = "Extra Moves",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Match sejumlah X kepingan memberi extra move (default X dapat disesuaikan manual).",
            strategyTag = "Bentuk match ukuran ≥ X",
            contextualInputs = setOf(ContextualInputKind.EXTRA_MOVES_X),
            unverifiedNote = "Nilai X resmi Candivore tidak diterbitkan (BELUM TERVERIFIKASI)."
        ),
        OfficialModeEntry(
            id = "fireworks_festival", code = "B18", displayName = "Fireworks Festival",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Match kepingan fireworks untuk mengirimnya terbang melintasi papan.",
            strategyTag = "Lepas fireworks di papan padat",
            unverifiedNote = "Pola lintasan fireworks persis BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "frozen_feud", code = "B19", displayName = "Frozen Feud",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Match kepingan beku untuk mencairkannya dan membuka ruang papan.",
            strategyTag = "Cairkan keping beku pembatas ruang",
            unverifiedNote = "Jumlah match cair penuh BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "funky_tiles", code = "B20", displayName = "Funky Tiles",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 700, unlockBadge = "Studio 700",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Match funky tiles ikut meledakkan tetangganya.",
            strategyTag = "Picu funky tiles di area padat",
            unverifiedNote = "Radius ortogonal vs diagonal BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "gem_grab", code = "B21", displayName = "Gem Grab",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 2_000, unlockBadge = "Studio 2.000",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Skor crystal terus naik setiap kali crystal di-match.",
            strategyTag = "Tumbuhkan & panen crystal bernilai",
            antiConfusionNote = "Beda dari Color Crystals (Studio 3.000): di sini nilai skor crystal bertumbuh.",
            unverifiedNote = "Nilai awal & kenaikan crystal BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "hot_color", code = "B22", displayName = "Hot Color",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 2_500, unlockBadge = "Studio 2.500",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Satu warna Hot bernilai lebih tinggi dan langsung berganti setelah di-match.",
            strategyTag = "Targetkan warna Hot aktif sebelum berganti",
            antiConfusionNote = "Hanya Daily Mode (BUKAN bagian dari 31 Modifier resmi).",
            contextualInputs = setOf(ContextualInputKind.HOT_COLOR),
            unverifiedNote = "Tabel nilai Hot per warna & aturan rotasi BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "jungle_jam", code = "B23", displayName = "Jungle Jam",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 200, unlockBadge = "Studio 200",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Green leaves bernilai 3 poin per keping (RESMI).",
            strategyTag = "Prioritaskan green leaves (3 poin)"
        ),
        OfficialModeEntry(
            id = "knockout", code = "B24", displayName = "Knockout",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isSpecialFormat = true, unlockBadge = "Legends League",
            baseEngineMode = GameMode.KNOCKOUT, hasMoveLimit = false, isPvP = true,
            isHpMode = true, overlappingModifierId = ModifierId.KNOCKOUT,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Skor langsung menjadi damage HP lawan; bubble langkah di atas timer; Landslide ≥ 30% HP.",
            strategyTag = "Burst damage HP & kontrol bubble langkah",
            contextualInputs = setOf(ContextualInputKind.KNOCKOUT_HP)
        ),
        OfficialModeEntry(
            id = "laser_matches", code = "B25", displayName = "Laser Matches",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Match meledakkan segala sesuatu di jalurnya sampai mencapai kepingan sewarna berikutnya.",
            strategyTag = "Pilih match jarak terjauh ke keping sewarna"
        ),
        OfficialModeEntry(
            id = "lights_up", code = "B26", displayName = "Lights Up",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Naikkan pengali dengan match pada 1 kolom khusus yang berganti tiap langkah/giliran.",
            strategyTag = "Sentuh kolom khusus aktif tiap giliran",
            contextualInputs = setOf(ContextualInputKind.TARGET_COLUMN),
            unverifiedNote = "Angka kenaikan pengali per giliran BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "match_and_hatch", code = "B27", displayName = "Match & Hatch",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Setiap extra move menciptakan special piece acak (termasuk booster pieces & board specials).",
            strategyTag = "Nilai ganda extra move → spawn special"
        ),
        OfficialModeEntry(
            id = "merge_2", code = "B28", displayName = "Merge 2",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode (v5.9)", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Menggabungkan 2 keping sewarna yang bersebelahan langsung memberi extra move.",
            strategyTag = "Panen pasangan 2 sewarna (0 netto)"
        ),
        OfficialModeEntry(
            id = "mighty_mushrooms", code = "B29", displayName = "Mighty Mushrooms",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Setiap warna mushroom punya pengali skor berbeda.",
            strategyTag = "Picu mushroom warna pengali tertinggi",
            antiConfusionNote = "Berbeda dari Multiplier Mushrooms (Studio 3.500) & modifier Mushrooms (D15).",
            unverifiedNote = "Tabel pengali per warna mushroom BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "moves_multiplier", code = "B30", displayName = "Moves Multiplier",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, isRoundBased = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Pengali naik tiap langkah dan me-reset di akhir ronde (pada game >1 ronde).",
            strategyTag = "Simpan ledakan besar untuk langkah akhir ronde",
            contextualInputs = setOf(ContextualInputKind.ROUNDS),
            unverifiedNote = "Angka kenaikan pengali per langkah BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "multiplier_madness", code = "B31", displayName = "Multiplier Madness",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Match kepingan UNGU untuk menaikkan pengali skor Anda.",
            strategyTag = "Fokus match keping ungu pengangkat pengali",
            unverifiedNote = "Besaran kenaikan pengali per match ungu BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "multiplier_mushrooms", code = "B32", displayName = "Multiplier Mushrooms",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 3_500, unlockBadge = "Studio 3.500",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Match mushroom berwarna untuk menaikkan pengali skor sebelum ledakan besar.",
            strategyTag = "Match mushroom naikkan pengali",
            antiConfusionNote = "Berbeda dari Mighty Mushrooms (B29) & modifier Mushrooms (D15).",
            unverifiedNote = "Nilai pengali per mushroom BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "mutation_lab_daily", code = "B33", displayName = "Mutation Lab (Daily)",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.MUTATION_LAB,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Mutasi mengubah aturan permainan dan dapat ditumpuk.",
            strategyTag = "Sesuaikan mutasi aktif + varian format",
            antiConfusionNote = "Pilih varian (Daily / Solo / PvP / Rumble) bila aturan ronde berubah."
        ),
        OfficialModeEntry(
            id = "party", code = "B34", displayName = "Party",
            categoryGroup = ContextGroup.SPECIAL_FORMAT, isDailyMode = true, isSoloEvent = false,
            isSpecialFormat = true, unlockBadge = "Supreme/Ultimate Legends",
            baseEngineMode = GameMode.PARTY, hasMoveLimit = false, isPvP = true,
            timerRule = TimerPauseRule.RUNS_DURING_ANIMATION,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Top 50% (Zona Hijau) mempertahankan booster; timer TIDAK berhenti selama animasi.",
            strategyTag = "Amankan Zona Hijau & booster animasi cepat"
        ),
        OfficialModeEntry(
            id = "plunder_pirates", code = "B35", displayName = "Plunder Pirates",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            isStudio = true, studioUnlockTrophies = 1_000, unlockBadge = "Studio 1.000",
            baseEngineMode = GameMode.PVP_DAILY, hasMoveLimit = false, isPvP = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Turunkan peti harta ke dasar papan untuk charge booster: +5 PvP / +3 Solo-Party-Showdown-Rumble.",
            strategyTag = "Turunkan peti ke dasar (+5/+3 charge)"
        ),
        OfficialModeEntry(
            id = "rainbow", code = "B36", displayName = "Rainbow",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, overlappingModifierId = ModifierId.RAINBOW,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Setiap warna bernilai skor berbeda sesuai legenda skor di layar game.",
            strategyTag = "Prioritaskan warna bernilai tertinggi",
            unverifiedNote = "Tabel nilai resmi per warna tidak diterbitkan (ESTIMATED)."
        ),
        OfficialModeEntry(
            id = "rounds_multiplier", code = "B37", displayName = "Rounds Multiplier",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, isRoundBased = true,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Pengali skor naik di tiap ronde — ledakan besar terbaik dipanen pada ronde akhir.",
            strategyTag = "Panen ledakan & booster di ronde akhir",
            contextualInputs = setOf(ContextualInputKind.ROUNDS),
            unverifiedNote = "Angka kenaikan pengali antar-ronde BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "score_market", code = "B38", displayName = "Score Market",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Skor warna terus naik semakin lama warna tersebut tidak di-match.",
            strategyTag = "Tahan warna potensial lalu panen sekaligus",
            unverifiedNote = "Laju kenaikan & plafon harga warna BELUM TERVERIFIKASI."
        ),
        OfficialModeEntry(
            id = "showdown", code = "B39", displayName = "Showdown",
            categoryGroup = ContextGroup.SPECIAL_FORMAT, isDailyMode = true, isSoloEvent = false,
            isSpecialFormat = true, unlockBadge = "Legends League",
            baseEngineMode = GameMode.SHOWDOWN, hasMoveLimit = true, isPvP = false,
            isIndependentBoard = true, timerRule = TimerPauseRule.RUNS_DURING_ANIMATION,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Simultan di papan independen dengan waktu sama; timer TAK berhenti & tanpa giliran lawan.",
            strategyTag = "Papan independen • animasi cepat & burst murni"
        ),
        OfficialModeEntry(
            id = "square_match", code = "B40", displayName = "Square Match",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, overlappingModifierId = ModifierId.SQUARE_MATCH,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Match 4 keping membentuk kotak 2×2 memberi extra move + Crosshair special.",
            strategyTag = "Formasi 2×2 → Crosshair + extra move"
        ),
        OfficialModeEntry(
            id = "super_sized", code = "B41", displayName = "Super Sized",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, overlappingModifierId = ModifierId.SUPER_SIZED,
            verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Papan permainan berukuran lebih besar — lebih banyak kandidat match & setup.",
            strategyTag = "Papan besar • utamakan Match 4+/5",
            unverifiedNote = "Dimensi pasti Super Sized BELUM TERVERIFIKASI (deteksi grid otomatis)."
        ),
        OfficialModeEntry(
            id = "tap_or_swap", code = "B42", displayName = "Tap or Swap",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode (Update 6.0)", baseEngineMode = GameMode.TAP_OR_SWAP,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI_PARSIAL,
            shortRuleText = "Special piece jatuh ke papan dan dapat diaktifkan manual via tap atau swipe.",
            strategyTag = "Aktifkan special jatuh di posisi padat",
            unverifiedNote = "Frekuensi & jenis special jatuh BELUM TERVERIFIKASI (ESTIMATED)."
        ),
        OfficialModeEntry(
            id = "the_floor_is_lava", code = "B43", displayName = "The Floor Is Lava",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Match dua kali pada kolom yang sama untuk menghancurkan kolom tersebut.",
            strategyTag = "Ulangi match pada kolom target ke-2×",
            contextualInputs = setOf(ContextualInputKind.TARGET_COLUMN)
        ),
        OfficialModeEntry(
            id = "vegas_views", code = "B44", displayName = "Vegas Views",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Langkah/match pada spot yang di-highlight melipatgandakan skor 3× pada spot itu.",
            strategyTag = "Arahkan match & ledakan ke spot ×3",
            contextualInputs = setOf(ContextualInputKind.VEGAS_SPOTS)
        ),
        OfficialModeEntry(
            id = "vertical_rush", code = "B45", displayName = "Vertical Rush",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Match vertikal menaikkan pengali skor; match horizontal me-reset pengali ke awal.",
            strategyTag = "Utamakan vertikal, hindari reset horizontal"
        ),
        OfficialModeEntry(
            id = "win_by_rounds", code = "B46", displayName = "Win by Rounds",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.WIN_BY_ROUNDS,
            hasMoveLimit = true, isPvP = true, isRoundBased = true,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Menangkan jumlah ronde terbanyak untuk menang (bukan akumulasi margin poin).",
            strategyTag = "Amankan kemenangan tiap ronde",
            contextualInputs = setOf(ContextualInputKind.ROUNDS)
        ),
        OfficialModeEntry(
            id = "zany_zappers", code = "B47", displayName = "Zany Zappers",
            categoryGroup = ContextGroup.PVP_DAILY, isDailyMode = true, isSoloEvent = false,
            unlockBadge = "Daily Mode", baseEngineMode = GameMode.PVP_DAILY,
            hasMoveLimit = false, isPvP = true, overlappingModifierId = ModifierId.ZANY_ZAPPERS,
            verificationStatus = CatalogVerification.RESMI,
            shortRuleText = "Match zappers hingga counter nol untuk menyambar horizontal + vertikal.",
            strategyTag = "Turunkan counter Zapper ke 0"
        )
    )

    const val CATALOG_SNAPSHOT_DATE = "31 Des 2026"

    private val byId: Map<String, OfficialModeEntry> = allModes.associateBy { it.id }

    val dailyModes: List<OfficialModeEntry> = allModes.filter { it.isDailyMode }
    val soloEvents: List<OfficialModeEntry> = allModes.filter { it.isSoloEvent }
    val studioModes: List<OfficialModeEntry> = allModes.filter { it.isStudio }.sortedBy { it.studioUnlockTrophies ?: 0 }
    val specialFormatModes: List<OfficialModeEntry> = allModes.filter { it.isSpecialFormat }

    fun findById(id: String?): OfficialModeEntry? = id?.let { byId[it] }

    fun defaultEntryFor(gameMode: GameMode): OfficialModeEntry = when (gameMode) {
        GameMode.PERFECT_HEIST -> byId.getValue("perfect_heist")
        GameMode.SCORE_RALLY -> byId.getValue("score_rally")
        GameMode.COSMIC_RUSH -> byId.getValue("cosmic_rush")
        GameMode.SPEED_SOLO -> byId.getValue("speed_solo")
        GameMode.MUTATION_LAB -> byId.getValue("mutation_lab_solo")
        GameMode.SOLO_QUEST -> byId.getValue("solo_quest")
        GameMode.BOOSTER_RUN -> byId.getValue("booster_run")
        GameMode.GOLD_RUSH -> byId.getValue("gold_rush")
        GameMode.PVP_STANDARD -> byId.getValue("pvp_standard")
        GameMode.PVP_DAILY -> byId.getValue("five_colors")
        GameMode.KNOCKOUT -> byId.getValue("knockout")
        GameMode.WIN_BY_ROUNDS -> byId.getValue("win_by_rounds")
        GameMode.TAP_OR_SWAP -> byId.getValue("tap_or_swap")
        GameMode.PARTY -> byId.getValue("party")
        GameMode.MATCH_RUMBLE -> byId.getValue("match_rumble")
        GameMode.SHOWDOWN -> byId.getValue("showdown")
        GameMode.BEST_TURN_WINS -> byId.getValue("best_turn_wins")
        GameMode.BOOSTER_CLASH -> byId.getValue("booster_clash")
    }

    fun filterForTab(tab: ModeCategoryTab, query: String): List<OfficialModeEntry> {
        val q = query.trim().lowercase()
        val base = when (tab) {
            ModeCategoryTab.SOLO -> soloEvents
            ModeCategoryTab.SPECIAL_FORMAT -> specialFormatModes
            ModeCategoryTab.STUDIO -> studioModes
            ModeCategoryTab.DAILY -> dailyModes
        }
        if (q.isEmpty()) return base
        // When searching across all modes or inside tab, include matching entries in tab first
        return allModes.filter { entry ->
            val tabMatches = when (tab) {
                ModeCategoryTab.SOLO -> entry.isSoloEvent
                ModeCategoryTab.SPECIAL_FORMAT -> entry.isSpecialFormat
                ModeCategoryTab.STUDIO -> entry.isStudio
                ModeCategoryTab.DAILY -> entry.isDailyMode
            }
            val textMatches = entry.displayName.lowercase().contains(q) ||
                entry.shortRuleText.lowercase().contains(q) ||
                entry.strategyTag.lowercase().contains(q) ||
                entry.unlockBadge.lowercase().contains(q)
            if (q.length >= 2) textMatches else (tabMatches && textMatches)
        }.sortedByDescending { entry ->
            when (tab) {
                ModeCategoryTab.SOLO -> if (entry.isSoloEvent) 1 else 0
                ModeCategoryTab.SPECIAL_FORMAT -> if (entry.isSpecialFormat) 1 else 0
                ModeCategoryTab.STUDIO -> if (entry.isStudio) 1 else 0
                ModeCategoryTab.DAILY -> if (entry.isDailyMode) 1 else 0
            }
        }
    }
}

object OfficialModifierCatalog {

    val allModifiers: List<OfficialModifierEntry> = listOf(
        OfficialModifierEntry(
            id = ModifierId.FOUR_ROUNDS, code = "D1", displayName = "4 Rounds",
            shortRuleText = "Pertandingan berjalan empat ronde.",
            conflictGroup = ModifierConflictGroup.ROUND_STRUCTURE,
            contextualInputs = setOf(ContextualInputKind.ROUNDS)
        ),
        OfficialModifierEntry(
            id = ModifierId.FIVE_COLORS, code = "D2", displayName = "5 Colors",
            shortRuleText = "Hanya lima warna di papan.",
            conflictGroup = ModifierConflictGroup.PALETTE_SIZE,
            overlappingDailyModeId = "five_colors"
        ),
        OfficialModifierEntry(
            id = ModifierId.FIVE_ROUNDS, code = "D3", displayName = "5 Rounds",
            shortRuleText = "Pertandingan berjalan lima ronde.",
            conflictGroup = ModifierConflictGroup.ROUND_STRUCTURE,
            contextualInputs = setOf(ContextualInputKind.ROUNDS)
        ),
        OfficialModifierEntry(
            id = ModifierId.SEVEN_COLORS, code = "D4", displayName = "7 Colors",
            shortRuleText = "Kepingan putih ditambahkan menjadi total 7 warna di papan.",
            conflictGroup = ModifierConflictGroup.PALETTE_SIZE
        ),
        OfficialModifierEntry(
            id = ModifierId.ANTI_GRAVITY, code = "D5", displayName = "Anti Gravity",
            shortRuleText = "Kepingan jatuh dari bawah ke atas.",
            overlappingDailyModeId = "anti_gravity"
        ),
        OfficialModifierEntry(
            id = ModifierId.ANY_MOVE, code = "D6", displayName = "Any Move",
            shortRuleText = "Swap bebas di mana saja tanpa syarat match langsung."
        ),
        OfficialModifierEntry(
            id = ModifierId.BLOW_EM_UP, code = "D7", displayName = "Blow 'Em Up",
            shortRuleText = "Special piece meledak seketika saat terbentuk.",
            overlappingDailyModeId = "blow_em_up"
        ),
        OfficialModifierEntry(
            id = ModifierId.BOOSTED, code = "D8", displayName = "Boosted",
            shortRuleText = "Aktivasi booster berharga 1 keping lebih murah."
        ),
        OfficialModifierEntry(
            id = ModifierId.COLOR_CRYSTALS, code = "D9", displayName = "Color Crystals",
            shortRuleText = "Crystal meledakkan semua kepingan yang warnanya sama.",
            overlappingDailyModeId = "color_crystals"
        ),
        OfficialModifierEntry(
            id = ModifierId.GIMME_GREENS, code = "D10", displayName = "Gimme Greens",
            shortRuleText = "Setiap kepingan hijau bernilai 5 poin."
        ),
        OfficialModifierEntry(
            id = ModifierId.KNOCKOUT, code = "D11", displayName = "Knockout",
            shortRuleText = "Poin yang dicetak memberi damage ke health bar lawan.",
            overlappingDailyModeId = "knockout",
            contextualInputs = setOf(ContextualInputKind.KNOCKOUT_HP)
        ),
        OfficialModifierEntry(
            id = ModifierId.LIGHTNING_STRIKE, code = "D12", displayName = "Lightning Strike",
            shortRuleText = "Semua match special menciptakan kepingan Lightning."
        ),
        OfficialModifierEntry(
            id = ModifierId.LIMITED_ACTIVATIONS, code = "D13", displayName = "Limited Activations",
            shortRuleText = "Aktivasi booster dibatasi maksimum 2 per ronde."
        ),
        OfficialModifierEntry(
            id = ModifierId.MONKEY_SKULLS, code = "D14", displayName = "Monkey Joojoo's Skulls",
            shortRuleText = "Skulls melintasi papan, menghapus semua kepingan di jalurnya.",
            verificationStatus = CatalogVerification.RESMI_PARSIAL
        ),
        OfficialModifierEntry(
            id = ModifierId.MUSHROOMS, code = "D15", displayName = "Mushrooms",
            shortRuleText = "Match mushroom berwarna untuk menaikkan pengali skor."
        ),
        OfficialModifierEntry(
            id = ModifierId.PERK_RELOAD, code = "D16", displayName = "Perk Reload",
            shortRuleText = "Perk terisi ulang di awal setiap ronde."
        ),
        OfficialModifierEntry(
            id = ModifierId.RAINBOW, code = "D17", displayName = "Rainbow",
            shortRuleText = "Tiap warna bernilai skor berbeda (tabel nilai resmi BELUM TERVERIFIKASI).",
            overlappingDailyModeId = "rainbow",
            verificationStatus = CatalogVerification.RESMI_PARSIAL
        ),
        OfficialModifierEntry(
            id = ModifierId.RAINBOW_ENERGY, code = "D18", displayName = "Rainbow Energy",
            shortRuleText = "Tiap warna mengisi Booster berbeda, tidak termasuk merah/biru.",
            verificationStatus = CatalogVerification.RESMI_PARSIAL
        ),
        OfficialModifierEntry(
            id = ModifierId.RAMP_UP, code = "D19", displayName = "Ramp Up",
            shortRuleText = "Setiap aktivasi booster menaikkan biaya aktivasi berikutnya."
        ),
        OfficialModifierEntry(
            id = ModifierId.RED_ALERT, code = "D20", displayName = "Red Alert",
            shortRuleText = "Match merah mengisi bar booster lawan.",
            conflictGroup = ModifierConflictGroup.RED_ENERGY
        ),
        OfficialModifierEntry(
            id = ModifierId.SHARED_ENERGY, code = "D21", displayName = "Shared Energy",
            shortRuleText = "Biru dan merah sama-sama mengisi bar booster sendiri.",
            conflictGroup = ModifierConflictGroup.RED_ENERGY
        ),
        OfficialModifierEntry(
            id = ModifierId.SPECIAL_O_RAMA, code = "D22", displayName = "Special O Rama",
            shortRuleText = "Setiap match menciptakan special piece."
        ),
        OfficialModifierEntry(
            id = ModifierId.SPRINT, code = "D23", displayName = "Sprint",
            shortRuleText = "Tiga ronde, dua giliran per ronde.",
            conflictGroup = ModifierConflictGroup.ROUND_STRUCTURE,
            contextualInputs = setOf(ContextualInputKind.ROUNDS)
        ),
        OfficialModifierEntry(
            id = ModifierId.SQUARE_MATCH, code = "D24", displayName = "Square Match",
            shortRuleText = "Match 4 keping kotak 2×2 menciptakan extra move + Crosshair.",
            overlappingDailyModeId = "square_match"
        ),
        OfficialModifierEntry(
            id = ModifierId.SUPER_SIZED, code = "D25", displayName = "Super Sized",
            shortRuleText = "Papan permainan berukuran lebih besar.",
            overlappingDailyModeId = "super_sized"
        ),
        OfficialModifierEntry(
            id = ModifierId.SUPER_SPRINT, code = "D26", displayName = "Super Sprint",
            shortRuleText = "Dua ronde, dua giliran; biaya aktivasi booster setengah energi.",
            conflictGroup = ModifierConflictGroup.ROUND_STRUCTURE,
            contextualInputs = setOf(ContextualInputKind.ROUNDS)
        ),
        OfficialModifierEntry(
            id = ModifierId.TRIPLE_SPRINT, code = "D27", displayName = "Triple Sprint",
            shortRuleText = "Dua ronde, tiga langkah per ronde.",
            conflictGroup = ModifierConflictGroup.ROUND_STRUCTURE,
            contextualInputs = setOf(ContextualInputKind.ROUNDS)
        ),
        OfficialModifierEntry(
            id = ModifierId.TRICKY_TRIPLES, code = "D28", displayName = "Tricky Triples",
            shortRuleText = "Tiga ronde, tiga langkah per ronde.",
            conflictGroup = ModifierConflictGroup.ROUND_STRUCTURE,
            contextualInputs = setOf(ContextualInputKind.ROUNDS)
        ),
        OfficialModifierEntry(
            id = ModifierId.VINNIE_HEARTS, code = "D29", displayName = "Vinnie Valentine's Hearts",
            shortRuleText = "Match hearts warna-warni untuk menghapus semua kepingan sewarna."
        ),
        OfficialModifierEntry(
            id = ModifierId.YUMMY_YELLOWS, code = "D30", displayName = "Yummy Yellows",
            shortRuleText = "Hanya kepingan kuning yang mencetak poin."
        ),
        OfficialModifierEntry(
            id = ModifierId.ZANY_ZAPPERS, code = "D31", displayName = "Zany Zappers",
            shortRuleText = "Match zappers turunkan counter ke nol → menyambar horizontal + vertikal.",
            overlappingDailyModeId = "zany_zappers"
        )
    )

    private val byId: Map<ModifierId, OfficialModifierEntry> = allModifiers.associateBy { it.id }

    fun findById(id: ModifierId): OfficialModifierEntry? = byId[id]

    /**
     * Toggles a modifier while:
     * 1) Protecting the 9 Daily ∩ Modifier intersections (active via Step 1 Mode, doesn't take one of the 3 extra slots)
     * 2) Automatically swapping mutually exclusive conflict groups (5/7 Colors, Red Alert/Shared Energy, Round structures)
     * 3) Capping additional modifiers at 3 (official Candivore maximum).
     */
    fun applyModifierToggle(
        current: Set<ModifierId>,
        toggled: ModifierId,
        overlappingModeModifier: ModifierId?
    ): Set<ModifierId> {
        if (toggled == overlappingModeModifier) {
            return current - toggled
        }
        if (toggled in current) {
            return current - toggled
        }
        val entry = byId[toggled] ?: return current
        val next = current.toMutableSet()
        if (entry.conflictGroup != ModifierConflictGroup.NONE) {
            allModifiers.filter { it.conflictGroup == entry.conflictGroup }.forEach { conflict ->
                next.remove(conflict.id)
            }
        }
        // Keep only valid extra official modifiers (max 3)
        if (next.count { it != overlappingModeModifier && byId.containsKey(it) } >= 3) {
            return current
        }
        next.add(toggled)
        return next
    }
}
