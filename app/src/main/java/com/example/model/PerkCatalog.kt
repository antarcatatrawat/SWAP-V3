package com.example.model

/**
 * Complete 14-perk Match Masters catalog (Mini Bandit replaces Checkerboard).
 * Trophy thresholds sourced from community guides (ESTIMATED).
 */
enum class PerkActivationType(val label: String) {
    INSTANT("Instan"),
    TARGETED("Bertarget"),
    TIMED_TARGET("Bertarget-waktu")
}

data class PerkEntry(
    val id: String,
    val name: String,
    val shortName: String,
    val effectSummary: String,
    val activationType: PerkActivationType,
    val unlockTrophies: Int,
    val isFreeUnlimited: Boolean = false,
    val targetInstruction: String? = null,
    val status: VerificationStatus = VerificationStatus.VERIFIED_KOMUNITAS
)

object PerkCatalog {

    val allPerks: List<PerkEntry> = listOf(
        PerkEntry(
            id = "hammer", name = "Hammer", shortName = "Hammer",
            effectSummary = "Hapus 1 keping pilihan (termasuk special).",
            activationType = PerkActivationType.TARGETED, unlockTrophies = 0, isFreeUnlimited = true,
            targetInstruction = "Targetkan bom/bandit atau penghalang Match 4+."
        ),
        PerkEntry(
            id = "shuffle", name = "Shuffle", shortName = "Shuffle",
            effectSummary = "Acak ulang seluruh papan.",
            activationType = PerkActivationType.INSTANT, unlockTrophies = 0, isFreeUnlimited = true
        ),
        PerkEntry(
            id = "mini_mastermind", name = "Mini Mastermind", shortName = "MMind",
            effectSummary = "Tukar sebagian keping membentuk match (kadang special).",
            activationType = PerkActivationType.INSTANT, unlockTrophies = 675
        ),
        PerkEntry(
            id = "bomb_delivery", name = "Bomb Delivery", shortName = "BombDel",
            effectSummary = "Bom di tengah papan meledak di sekitarnya (ESTIMATED 3×3).",
            activationType = PerkActivationType.INSTANT, unlockTrophies = 900,
            status = VerificationStatus.ESTIMATED
        ),
        PerkEntry(
            id = "create_lightning", name = "Create Lightning", shortName = "CLight",
            effectSummary = "Tambahkan 2 Lightning acak ke papan.",
            activationType = PerkActivationType.INSTANT, unlockTrophies = 1_500
        ),
        PerkEntry(
            id = "detonator", name = "Detonator", shortName = "Deton",
            effectSummary = "Ledakkan semua special di papan (perlu minimal 1).",
            activationType = PerkActivationType.INSTANT, unlockTrophies = 1_950
        ),
        PerkEntry(
            id = "mini_wand", name = "Mini Wand", shortName = "MWand",
            effectSummary = "Hapus satu warna acak penuh dari papan.",
            activationType = PerkActivationType.INSTANT, unlockTrophies = 2_425
        ),
        PerkEntry(
            id = "remove_cross", name = "Remove Cross", shortName = "Cross",
            effectSummary = "Hapus 1 baris + 1 kolom keping pilihan (chest ikut jatuh).",
            activationType = PerkActivationType.TARGETED, unlockTrophies = 2_950,
            targetInstruction = "Targetkan perpotongan baris & kolom paling padat / berisi special."
        ),
        PerkEntry(
            id = "energy_boost", name = "Energy Boost", shortName = "EnBoost",
            effectSummary = "Match berikutnya mengisi bar sebesar semua keping terhapus (semua warna).",
            activationType = PerkActivationType.TIMED_TARGET, unlockTrophies = 3_400,
            targetInstruction = "Aktifkan tepat sebelum ledakan besar / combo special."
        ),
        PerkEntry(
            id = "star_maker", name = "Star Maker", shortName = "StarMkr",
            effectSummary = "Tambahkan keping biru ke papan (dapat membentuk Match 4+ biru).",
            activationType = PerkActivationType.INSTANT, unlockTrophies = 4_000
        ),
        PerkEntry(
            id = "teleport", name = "Teleport", shortName = "Teleprt",
            effectSummary = "Tukar posisi 2 keping pilihan.",
            activationType = PerkActivationType.TARGETED, unlockTrophies = 6_000,
            targetInstruction = "Dekatkan 2 special untuk combo atau selesaikan bentuk Match 5."
        ),
        PerkEntry(
            id = "mini_cobra", name = "Mini Cobra", shortName = "MCobra",
            effectSummary = "Salin kolom pilihan ke kanannya (tepi kanan: ke kiri).",
            activationType = PerkActivationType.TARGETED, unlockTrophies = 10_000,
            targetInstruction = "Targetkan kolom yang berisi special, mushroom, atau banyak warna target."
        ),
        PerkEntry(
            id = "mini_bandit", name = "Mini Bandit", shortName = "MBandit",
            effectSummary = "Pasang keping bandit khusus; saat di-match mencuri energi merah & biru (pengganti resmi Checkerboard v6.0).",
            activationType = PerkActivationType.TARGETED, unlockTrophies = 16_000,
            targetInstruction = "Letakkan di area padat dekat match mudah untuk mencuri energi merah & biru.",
            status = VerificationStatus.VERIFIED_KOMUNITAS
        ),
        PerkEntry(
            id = "mini_cleo", name = "Mini Cleo", shortName = "MCleo",
            effectSummary = "Scarab menyalin jenis keping pilihan ke titik lain (termasuk special/mushroom).",
            activationType = PerkActivationType.TARGETED, unlockTrophies = 30_000,
            targetInstruction = "Salin keping biru, special, mushroom, atau warna bernilai tertinggi."
        )
    )

    private val byId: Map<String, PerkEntry> = allPerks.associateBy { it.id }

    fun findById(id: String?): PerkEntry? = id?.let { byId[it] }

    fun unlockedAt(trophies: Int): Set<String> =
        allPerks.filter { it.isFreeUnlimited || trophies >= it.unlockTrophies }.map { it.id }.toSet()
}
