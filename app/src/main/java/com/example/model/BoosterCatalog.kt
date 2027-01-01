package com.example.model

/**
 * Complete 40-booster Match Masters catalog (Bronze 3, Silver 3, Gold 6,
 * Diamond T1 4 / T2 5 / T3 5, Legendary 6, SE 8) grounded in Riset §5 & §22.
 *
 * All community costs/effects and unverified Solo rebalance entries carry
 * explicit VerificationStatus tags so TimingAdvisor & PairRecommender never
 * fabricate numbers.
 */
enum class BoosterTier(val displayName: String, val shortLabel: String) {
    BRONZE("Bronze", "Brz"),
    SILVER("Silver", "Slv"),
    GOLD("Gold", "Gld"),
    DIAMOND_T1("Diamond T1", "D1"),
    DIAMOND_T2("Diamond T2", "D2"),
    DIAMOND_T3("Diamond T3", "D3"),
    LEGENDARY("Legendary", "Leg"),
    SE("Special Edition", "SE");

    val isDiamond: Boolean get() = this == DIAMOND_T1 || this == DIAMOND_T2 || this == DIAMOND_T3
    val isPremiumLegends: Boolean get() = this == LEGENDARY || this == SE
}

enum class BoosterEffectPrimitive(val label: String) {
    CLEAR_COLORS("Hapus warna penuh"),
    PLAYER_TARGET_AREA("Area/baris/kolom pilihan"),
    CONVERGE_TO_EDGE("Kumpulkan warna ke tepi"),
    RECOLOR("Ubah warna massal"),
    SPAWN_SPECIAL("Tambah special pieces"),
    SPAWN_ZONE("Area interaksi khusus"),
    SPAWN_TOOL("Alat swap/geser"),
    LINE_SWEEP("Sapuan baris/kolom/area"),
    BOARD_TRANSFORM("Salin/putar/susun papan")
}

enum class LossBehavior(val label: String) {
    COOLDOWN_60M("Cooldown 60 mnt saat kalah"),
    COOLDOWN_240M("Cooldown 240 mnt saat kalah"),
    LOST_UNLESS_SHIELD("Hangus saat kalah kecuali Shield")
}

enum class VerificationStatus(val label: String) {
    VERIFIED_KOMUNITAS("Terverifikasi komunitas"),
    ESTIMATED("ESTIMATED"),
    UNKNOWN("UNKNOWN")
}

data class BoosterEntry(
    val id: String,
    val name: String,
    val shortName: String,
    val tier: BoosterTier,
    val chargeCostBlue: Int,
    val effectPrimitive: BoosterEffectPrimitive,
    val secondaryPrimitives: Set<BoosterEffectPrimitive> = emptySet(),
    val summaryHint: String,
    val activationPatternNote: String? = null,
    val animationLengthSeconds: Float = 2.0f,
    val hasPowerUpVersion: Boolean = false,
    val soloEffectNote: String? = null,
    val soloStatus: VerificationStatus = VerificationStatus.UNKNOWN,
    val status: VerificationStatus = VerificationStatus.VERIFIED_KOMUNITAS,
    val lossBehavior: LossBehavior = when (tier) {
        BoosterTier.BRONZE -> LossBehavior.COOLDOWN_60M
        BoosterTier.SILVER -> LossBehavior.COOLDOWN_240M
        else -> LossBehavior.LOST_UNLESS_SHIELD
    },
    val conflictWithColorCrush: Boolean = false,
    val snowballSelfCharge: Boolean = false,
    val chargingFillerBias: Double = 1.15,
    val boardReadinessThreshold: Double = 2.0
)

object BoosterCatalog {

    val allBoosters: List<BoosterEntry> = listOf(
        // ─── BRONZE (3) — cost 6/6/7 ───
        BoosterEntry(
            id = "firecracker", name = "Firecracker", shortName = "Firecrkr",
            tier = BoosterTier.BRONZE, chargeCostBlue = 6,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            summaryHint = "Fireworks jatuh acak meledak kecil; biaya 6 biru.",
            animationLengthSeconds = 1.8f
        ),
        BoosterEntry(
            id = "rubber_ducky", name = "Quack Attack", shortName = "Quack",
            tier = BoosterTier.BRONZE, chargeCostBlue = 6,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            summaryHint = "Bebek menyusuri baris tengah menghapus jalurnya; biaya 6 biru (alias: Rubber Ducky).",
            animationLengthSeconds = 1.9f
        ),
        BoosterEntry(
            id = "paint_bucket", name = "Paint Bucket", shortName = "Paint",
            tier = BoosterTier.BRONZE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.RECOLOR,
            summaryHint = "Mewarnai keping acak menjadi warna acak untuk setup Match 4/5 (alias: Color Splash).",
            animationLengthSeconds = 1.7f
        ),

        // ─── SILVER (3) ───
        BoosterEntry(
            id = "the_jelly", name = "The Jelly", shortName = "Jelly",
            tier = BoosterTier.SILVER, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.PLAYER_TARGET_AREA,
            summaryHint = "Pilih sel asal; jelly menyebar acak menghapus keping tertutup.",
            animationLengthSeconds = 2.1f
        ),
        BoosterEntry(
            id = "crazy_rocket", name = "Crazy Rocket", shortName = "Rocket",
            tier = BoosterTier.SILVER, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            summaryHint = "Ledakan roket di area acak menghapus keping sekitar.",
            animationLengthSeconds = 1.8f
        ),
        BoosterEntry(
            id = "mystery_hat", name = "Mystery Hat", shortName = "Hat",
            tier = BoosterTier.SILVER, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_SPECIAL,
            summaryHint = "Menambah special yang hanya hidup di giliran yang sama.",
            animationLengthSeconds = 1.6f
        ),

        // ─── GOLD (6) ───
        BoosterEntry(
            id = "laser_beam", name = "Laser Beam", shortName = "Laser",
            tier = BoosterTier.GOLD, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.PLAYER_TARGET_AREA,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.LINE_SWEEP),
            summaryHint = "Hapus 1 baris + 1 kolom pilihan pemain.",
            animationLengthSeconds = 1.5f
        ),
        BoosterEntry(
            id = "magic_wand", name = "Magic Wand", shortName = "Wand",
            tier = BoosterTier.GOLD, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.CLEAR_COLORS,
            summaryHint = "Hapus semua keping 1 warna pilihan (kuat di Rainbow/Hot Color).",
            animationLengthSeconds = 1.8f
        ),
        BoosterEntry(
            id = "balloon_blast", name = "Balloon Blast!", shortName = "Balloon",
            tier = BoosterTier.GOLD, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            summaryHint = "3 balon naik menghapus kolom acak penuh.",
            animationLengthSeconds = 2.2f
        ),
        BoosterEntry(
            id = "sweep_it", name = "Sweep It!", shortName = "Sweep It",
            tier = BoosterTier.GOLD, chargeCostBlue = 6,
            effectPrimitive = BoosterEffectPrimitive.CONVERGE_TO_EDGE,
            summaryHint = "Sapu 1 warna ke tepi papan; biaya 6 biru.",
            animationLengthSeconds = 1.9f
        ),
        BoosterEntry(
            id = "mastermind", name = "Mastermind", shortName = "MstMind",
            tier = BoosterTier.GOLD, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.BOARD_TRANSFORM,
            summaryHint = "Burung hantu menemukan dan membuatkan match.",
            animationLengthSeconds = 2.0f
        ),
        BoosterEntry(
            id = "lil_dragon", name = "Lil' Dragon", shortName = "Dragon",
            tier = BoosterTier.GOLD, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            summaryHint = "Match berikutnya membakar searah match.",
            animationLengthSeconds = 1.7f
        ),

        // ─── DIAMOND T1 (4) ───
        BoosterEntry(
            id = "high_voltage", name = "High Voltage", shortName = "Voltage",
            tier = BoosterTier.DIAMOND_T1, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.PLAYER_TARGET_AREA,
            summaryHint = "Kaitkan semua sewarna di baris+kolom pilihan (min. 2 sewarna).",
            animationLengthSeconds = 1.9f
        ),
        BoosterEntry(
            id = "crazy_clovers", name = "Crazy Clovers", shortName = "Clovers",
            tier = BoosterTier.DIAMOND_T1, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.RECOLOR,
            summaryHint = "Semanggi mengubah keping menjadi hijau saat bergerak.",
            animationLengthSeconds = 2.2f
        ),
        BoosterEntry(
            id = "mr_appleberry", name = "Mr. Appleberry", shortName = "Applebr",
            tier = BoosterTier.DIAMOND_T1, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.PLAYER_TARGET_AREA,
            summaryHint = "Buah dimakan beserta seluruh keping di antara buah.",
            animationLengthSeconds = 2.3f
        ),
        BoosterEntry(
            id = "colonel_mcquack", name = "Colonel McQuack", shortName = "McQuack",
            tier = BoosterTier.DIAMOND_T1, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_SPECIAL,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.LINE_SWEEP),
            summaryHint = "Kirim special lalu bebek menyapu baris memicu special.",
            animationLengthSeconds = 2.5f
        ),

        // ─── DIAMOND T2 (5) ───
        BoosterEntry(
            id = "ufo", name = "UFO", shortName = "UFO",
            tier = BoosterTier.DIAMOND_T2, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.CLEAR_COLORS,
            summaryHint = "Hapus 2 warna acak penuh; siklus cepat untuk Cosmic Rush.",
            snowballSelfCharge = true,
            animationLengthSeconds = 2.1f,
            chargingFillerBias = 1.25
        ),
        BoosterEntry(
            id = "butler_bot", name = "Butler Bot", shortName = "Butler",
            tier = BoosterTier.DIAMOND_T2, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.BOARD_TRANSFORM,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.SPAWN_SPECIAL),
            summaryHint = "Membalik/memutar keping untuk membuatkan match.",
            animationLengthSeconds = 2.2f
        ),
        BoosterEntry(
            id = "all_aboard", name = "All Aboard", shortName = "Aboard",
            tier = BoosterTier.DIAMOND_T2, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            summaryHint = "Kereta menyapu dari keping kuning (wajib ada kuning di papan).",
            animationLengthSeconds = 2.4f
        ),
        BoosterEntry(
            id = "queen_cobra", name = "Queen Cobra", shortName = "Cobra",
            tier = BoosterTier.DIAMOND_T2, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.BOARD_TRANSFORM,
            summaryHint = "Menyalin satu kolom dan menempatkannya bersebelahan.",
            animationLengthSeconds = 2.0f
        ),
        BoosterEntry(
            id = "foxy_roxy", name = "Foxy Roxy", shortName = "Foxy",
            tier = BoosterTier.DIAMOND_T2, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.RECOLOR,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.SPAWN_SPECIAL),
            summaryHint = "Spray-paint mengubah warna keping membentuk match panjang/special.",
            animationLengthSeconds = 2.1f
        ),

        // ─── DIAMOND T3 (5) ───
        BoosterEntry(
            id = "doctor_color", name = "Doctor Color", shortName = "DrColor",
            tier = BoosterTier.DIAMOND_T3, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.RECOLOR,
            summaryHint = "Mengubah 1 warna acak menjadi warna lain untuk thinning/cascade.",
            animationLengthSeconds = 2.1f
        ),
        BoosterEntry(
            id = "vinnie_valentine", name = "Valentine Vinnie", shortName = "Vinnie",
            tier = BoosterTier.DIAMOND_T3, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_TOOL,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.CLEAR_COLORS),
            summaryHint = "Panah heart menghapus seluruh keping sewarna saat di-match.",
            conflictWithColorCrush = true,
            soloEffectNote = "Solo di-rebalance (jumlah hati berbeda — UNKNOWN persis).",
            animationLengthSeconds = 2.3f
        ),
        BoosterEntry(
            id = "woolly_workout", name = "Woolly Workout", shortName = "Woolly",
            tier = BoosterTier.DIAMOND_T3, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.PLAYER_TARGET_AREA,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.RECOLOR),
            summaryHint = "Pilih warna; sewarna menyebar mengubah tetangga jadi warna pilihan.",
            animationLengthSeconds = 2.4f
        ),
        BoosterEntry(
            id = "el_magneto", name = "El Magneto", shortName = "Magneto",
            tier = BoosterTier.DIAMOND_T3, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.CONVERGE_TO_EDGE,
            summaryHint = "Tarik 3 warna acak ke tepi; keping tepi menjadi special.",
            animationLengthSeconds = 2.5f
        ),
        BoosterEntry(
            id = "checkmate_charles", name = "Checkmate Charles", shortName = "Charles",
            tier = BoosterTier.DIAMOND_T3, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.SPAWN_TOOL),
            summaryHint = "Hapus garis acak + spawn knights melompat menghapus acak.",
            animationLengthSeconds = 2.6f
        ),

        // ─── LEGENDARY (6) ───
        BoosterEntry(
            id = "froggy_fu", name = "Froggy Fu", shortName = "Froggy",
            tier = BoosterTier.LEGENDARY, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_ZONE,
            activationPatternNote = "2 lotus aktivasi pertama, 1 berikutnya di giliran sama",
            summaryHint = "Lotus kumpulkan 1 warna (H2/O3/U4/K5; mengganda di Rainbow).",
            snowballSelfCharge = true,
            animationLengthSeconds = 2.7f,
            chargingFillerBias = 1.25
        ),
        BoosterEntry(
            id = "monkey_joojoo", name = "Monkey Joojoo", shortName = "Monkey",
            tier = BoosterTier.LEGENDARY, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_TOOL,
            summaryHint = "Skull menghapus searah cahaya sesuai warna keping pendaratan.",
            soloEffectNote = "Solo di-rebalance (UNKNOWN persis).",
            animationLengthSeconds = 2.6f
        ),
        BoosterEntry(
            id = "billie_boom", name = "Billie Boom", shortName = "Billie",
            tier = BoosterTier.LEGENDARY, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.CLEAR_COLORS,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.SPAWN_SPECIAL),
            hasPowerUpVersion = true,
            summaryHint = "Hapus 2 warna (Power Up 3) + bombs berantai tiap match.",
            animationLengthSeconds = 3.2f,
            boardReadinessThreshold = 2.6
        ),
        BoosterEntry(
            id = "brocco_boogie", name = "Brocco Boogie", shortName = "Brocco",
            tier = BoosterTier.LEGENDARY, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_TOOL,
            summaryHint = "3 Disco Ball hapus warna target tanpa memakai langkah.",
            soloEffectNote = "Solo di-rebalance (UNKNOWN persis).",
            animationLengthSeconds = 2.9f
        ),
        BoosterEntry(
            id = "cleo_cadabra", name = "Cleo Cadabra", shortName = "Cleo",
            tier = BoosterTier.LEGENDARY, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_TOOL,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.BOARD_TRANSFORM),
            activationPatternNote = "2 scarab aktivasi pertama, 1 berikutnya di giliran sama",
            summaryHint = "Scarab menyalin keping (termasuk special/mushroom) tersebar acak.",
            animationLengthSeconds = 2.8f
        ),
        BoosterEntry(
            id = "mixy_meow", name = "Mixy Meow", shortName = "Mixy",
            tier = BoosterTier.LEGENDARY, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_ZONE,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.RECOLOR),
            activationPatternNote = "3 warna pertama, 2 berikutnya di giliran sama",
            summaryHint = "Area berbingkai auto-match + konversi warna terdaftar.",
            animationLengthSeconds = 2.9f
        ),

        // ─── SE / SPECIAL EDITION (8) ───
        BoosterEntry(
            id = "jelly_se", name = "Jelly SE", shortName = "JellySE",
            tier = BoosterTier.SE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_ZONE,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.RECOLOR),
            activationPatternNote = "Area ke-2 muncul setelah match di area pertama",
            summaryHint = "Match di area jelly mengubah seluruh area jadi warna tersebut (biru tetap charge).",
            snowballSelfCharge = true,
            animationLengthSeconds = 2.6f
        ),
        BoosterEntry(
            id = "sweep_it_se", name = "Sweep It SE", shortName = "SweepSE",
            tier = BoosterTier.SE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.CONVERGE_TO_EDGE,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.SPAWN_TOOL),
            activationPatternNote = "2 broom pertama, 1 berikutnya di giliran sama",
            summaryHint = "Sapu warna ke tepi + broom sesuai arah swap.",
            animationLengthSeconds = 2.5f,
            chargingFillerBias = 1.25
        ),
        BoosterEntry(
            id = "el_magneto_se", name = "El Magneto SE", shortName = "MagSE",
            tier = BoosterTier.SE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.CONVERGE_TO_EDGE,
            summaryHint = "Tarik 4 warna acak ke tepi membentuk special.",
            animationLengthSeconds = 2.8f
        ),
        BoosterEntry(
            id = "all_aboard_se", name = "All Aboard SE", shortName = "AboardSE",
            tier = BoosterTier.SE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.SPAWN_TOOL),
            hasPowerUpVersion = true,
            summaryHint = "Kereta + bandits menjatuhkan dynamite (utamakan biru/merah).",
            soloEffectNote = "Solo di-rebalance (UNKNOWN persis).",
            animationLengthSeconds = 3.1f,
            boardReadinessThreshold = 2.5
        ),
        BoosterEntry(
            id = "doctor_color_se", name = "Doctor Color SE", shortName = "DrClrSE",
            tier = BoosterTier.SE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.RECOLOR,
            summaryHint = "Ubah 2 warna (selain biru/merah) diterapkan 2× berturut.",
            animationLengthSeconds = 2.6f
        ),
        BoosterEntry(
            id = "ufo_se", name = "UFO SE", shortName = "UFO SE",
            tier = BoosterTier.SE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.CLEAR_COLORS,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.SPAWN_TOOL),
            activationPatternNote = "2 extractor pertama, 1 berikutnya di giliran sama",
            hasPowerUpVersion = true,
            snowballSelfCharge = true,
            summaryHint = "Hapus 2 warna acak + extractor hapus warna yg di-match (termasuk biru mengisi ulang bar!).",
            animationLengthSeconds = 2.8f,
            chargingFillerBias = 1.25
        ),
        BoosterEntry(
            id = "vinnie_valentine_se", name = "Valentine Vinnie SE", shortName = "VinnieSE",
            tier = BoosterTier.SE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_TOOL,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.CLEAR_COLORS),
            hasPowerUpVersion = true,
            conflictWithColorCrush = true,
            soloEffectNote = "Solo di-rebalance (UNKNOWN persis).",
            summaryHint = "Hearts dua warna; dua hearts dapat menghapus hingga 4 warna.",
            animationLengthSeconds = 2.9f
        ),
        BoosterEntry(
            id = "foxy_roxy_se", name = "Foxy Roxy SE", shortName = "FoxySE",
            tier = BoosterTier.SE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.SPAWN_TOOL,
            secondaryPrimitives = setOf(BoosterEffectPrimitive.RECOLOR),
            hasPowerUpVersion = true,
            summaryHint = "2 spray cans mewarnai baris/kolom hingga tepi (Power Up berpola).",
            animationLengthSeconds = 2.7f
        )
    )

    const val CATALOG_SNAPSHOT_DATE = "31 Des 2026"

    private val byId: Map<String, BoosterEntry> = allBoosters.associateBy { it.id }

    fun findById(id: String?): BoosterEntry? = id?.let { byId[it] }

    fun effectiveChargeCost(booster: BoosterEntry?, params: EventParameters): Int {
        val base = booster?.chargeCostBlue ?: 7
        val boostedDelta = if (params.hasModifier(ModifierId.BOOSTED)) -1 else 0
        val roundActivations = maxOf(params.boosterActivationsThisRound, params.boosterActivationsThisTurn)
        val rampUpDelta = if (params.hasModifier(ModifierId.RAMP_UP)) {
            if (params.hasModifier(ModifierId.LIMITED_ACTIVATIONS)) roundActivations.coerceAtMost(2) else roundActivations
        } else 0
        val raw = (base + boostedDelta + rampUpDelta).coerceAtLeast(3)
        return if (params.hasModifier(ModifierId.SUPER_SPRINT)) ((raw + 1) / 2).coerceAtLeast(2) else raw
    }

    fun genericFallback(id: String): BoosterEntry = BoosterEntry(
        id = id,
        name = "Booster Tak Dikenal ($id)",
        shortName = "Unknown",
        tier = BoosterTier.BRONZE,
        chargeCostBlue = 7,
        effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
        summaryHint = "Entri belum terdaftar — evaluasi generik konservatif.",
        soloStatus = VerificationStatus.UNKNOWN,
        status = VerificationStatus.UNKNOWN
    )
}
