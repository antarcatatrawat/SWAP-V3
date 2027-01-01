# Audit Total: Match Masters Advisor

Tanggal: 31 Desember 2026
Objek: `match-masters-autoplay-advisor__1_.zip` (Android, Kotlin/Compose)
Konteks: dipakai untuk testing. Kebijakan fair-play tidak dinilai, sesuai permintaan.

## 1. Kesimpulan

**Proyek ini belum siap diuji dengan andal.** Gagasan dasarnya (offline, hanya membaca layar, tanpa auto-tap) terlaksana, tetapi beberapa fitur di UI hanya cangkang, test suite tidak bisa dikompilasi, dan ada cacat logika yang membuat saran bisa salah.

Empat hal yang paling mendesak:

1. `AutoLoopController` adalah stub. Getar, sembunyikan otomatis, "Action Mirror", dan rekap sesi tidak berfungsi.
2. Panah saran tetap bisa muncul saat giliran lawan.
3. Overlay sendiri ikut tertangkap layar dan dapat mengotori pembacaan papan.
4. Logika PvP menganggap setiap swap tanpa extra move menyerahkan giliran, padahal tiap giliran punya 2 langkah.

### Cakupan dan batasan

- Ini audit **statis**: membaca kode dan riset web. Saya **tidak** mengompilasi, menjalankan tes, atau mencoba di HP.
- Jalur utama (capture, engine, detektor, penyimpanan) dibaca pada bagian intinya. UI Compose, katalog, dan sebagian vision hanya diperiksa lewat pencarian terarah. Bukan setiap baris.
- Label **[Pasti]** berarti terlihat langsung di kode. Label **[Perlu uji]** berarti dugaan kuat yang harus dibuktikan di perangkat.

---

## 2. Temuan kritis (P0)

### 2.1 Controller inti hanya stub [Pasti]

`capture/AutoLoopCaptureStub.kt` hanya mengganti status. `onHudUpdated` dan `onFrameGameVisibility` tidak melakukan apa-apa. Salinan yang sama ada lagi di `model/CommonAdvisorModels.kt`.

| Yang dijanjikan | Kenyataan |
|---|---|
| Getar giliran / LAST! (toggle) | `pendingHapticCue` tidak pernah diisi |
| Sembunyikan overlay di luar game (toggle) | `isNonGameHidden` selalu `false` |
| Action Mirror | selalu kosong |
| Peringatan anomali | selalu kosong |
| "Ringkasan Sesi Lokal" (disebut di Panduan) | angka tidak pernah dihitung, dan saya tidak menemukan kartunya di UI |
| Batas aktivasi booster per giliran | penghitung selalu 0 |
| Reset saat ronde/pertandingan baru via controller | kode tidak pernah terpicu |

Sebagian penyembunyian di lobi masih terjadi lewat status "papan tidak stabil", tetapi bukan lewat toggle tersebut.

### 2.2 Test suite tidak bisa dikompilasi [Pasti]

- `AutoLoopControllerTest.kt` mengimpor `com.example.capture.AutoLoopStopReason`, yang tidak ada di paket itu.
- Tes memanggil `onRoiCalibrated(isLobbyScreen = …)`, sedangkan parameternya bernama `isLobby`.
- Tes mengharapkan rekap, mirror, dan getar yang tidak dikerjakan stub.

Satu file rusak menggagalkan seluruh `testDebugUnitTest`. Klaim di `STATUS.md` ("51 tes, 0 gagal") sudah basi: sekarang ada 159 anotasi `@Test`. Polanya menunjukkan implementasi asli pernah ada lalu tertimpa stub. Cek riwayat versi Anda.

### 2.3 Saran muncul saat giliran lawan [Pasti di kode, perlu uji]

Di `LiveCaptureService.kt` (sekitar baris 1400), syarat untuk berhenti lebih awal tidak memeriksa `isOpponentTurnNow`. Bila papan stabil saat giliran lawan, evaluasi tetap jalan, status menjadi `RUNNING`, dan panah digambar.

**Perbaikan:** jadikan giliran lawan sebagai syarat keras sebelum evaluasi, dan hapus rekomendasi lama.

### 2.4 Aplikasi membaca overlay-nya sendiri [Perlu uji, keyakinan tinggi]

- Capture seluruh layar menyertakan overlay aplikasi.
- Yang dikecualikan hanya jendela panel kontrol, bukan lapisan penanda layar penuh.
- Titik "ghost cascade" (`OverlayMarkerView.kt` ±253) beradius 0,28 dari setengah sel, tepat di dalam area sampel tengah (< 0,32), jadi menutupi sekitar tiga perempat area itu dengan semburat biru.
- Panah, lingkaran, dan teks seperti "L:7" juga bisa ikut terbaca oleh sampler atau OCR.

Akibat yang mungkin: warna salah baca, rekomendasi berkedip, dan kalibrasi otomatis mempelajari warna yang tercemar.

**Perbaikan (pilih salah satu):**
- Gunakan [berbagi satu aplikasi](https://developer.android.com/media/grow/media-projection) (Android 14+) yang hanya menangkap isi aplikasi terpilih, lalu sesuaikan pemetaan koordinat.
- Atau gambar penanda hanya di tepi sel, buang ghost dots, dan masking semua area overlay.

### 2.5 Logika giliran PvP salah [Pasti di kode]

Tiap pemain mendapat [2 langkah per ronde](https://www.talkandroid.com/9244-match-masters-guide-tips-tricks-and-strategies/). Engine hanya melihat `extraMoveCount`, tidak melihat `movesRemaining`:

- `RecommendationEngineV2.kt` baris 280, 783, 904
- `MonteCarloRefill.kt` baris 138

Pada langkah pertama dari dua, engine tetap memberi penalti "membuka peluang lawan" dan tidak mencari setup untuk langkah kedua. Ini kemungkinan sumber saran buruk terbesar.

**Perbaikan:** `giliranTetap = extraMove > 0 || movesRemaining >= 2`, lalu pakai itu di semua tempat. Sesuaikan dengan modifier Sprint.

---

## 3. WAJIB DIHAPUS

| # | Fitur / kode | Alasan |
|---|---|---|
| H1 | Action Mirror, Peringatan Anomali, Rekap Sesi, teks Panduan terkait | Tidak berfungsi dan tidak penting untuk memberi saran |
| H2 | Salah satu dari dua `AutoLoopController` / `AutoLoopSnapshot` | Duplikat. Sisakan satu, implementasi asli |
| H3 | Titik "ghost cascade" di overlay | Mengotori sampel papan (2.4) |
| H4 | Kalibrasi warna **otomatis** | Belajar dari bacaannya sendiri lalu disimpan permanen. Pertahankan koreksi manual oleh pengguna |
| H5 | "Learned refill distribution" | Tidak ada kode yang pernah mengisinya (hanya reset dan impor), jadi praktis tidak pernah aktif |
| H6 | `NightBalanceGuard` + toggle (bersyarat) | Lihat catatan di bawah |
| H7 | Label "Autoplay", "Action Mirror", `SERVER_SIDE_GEMINI_API` di `metadata.json`; `.env.example` Gemini | Bertentangan dengan klaim offline dan tanpa auto-tap |
| H8 | Plugin `google-services`, `secrets`, `ksp`; dependency yang dikomentari; task `exportApkZipToXplore` | Tidak dipakai aplikasi (task itu hanya menyalin APK bernama `.zip`) |
| H9 | Fungsi mati: `readHud`, `prototypesFor`, `applyManualPin`, `resumeAuto`, `selectMode`, `promptCompleteWizard`, `toggleModifierDrawer`, `byTier`, `byGroup` | Tidak ada pemanggil di kode utama |

**Catatan H6:** Night Light Android diterapkan lewat [color transform di Hardware Composer](https://source.android.com/docs/core/display/night-light), yaitu tahap keluaran layar. Menurut inferensi saya, hasil capture umumnya tidak ikut kuning, sehingga "kompensasi" ini malah bisa menggeser warna papan yang memang hangat. Filter OEM bisa berbeda. **Uji:** ambil screenshot dengan Night Light/Eye Comfort menyala. Bila warnanya normal, hapus.

### Kandidat hapus (ukur dulu)

| Fitur | Kekhawatiran | Kriteria hapus |
|---|---|---|
| Deteksi otomatis Booster/Perk via OCR | Mencocokkan **nama** dari teks, sedangkan HUD bisa jadi hanya ikon | Akurasi rendah pada 30 screenshot nyata. Ganti dengan pilih manual |
| Rekomendasi pasangan Booster/Perk ("Inventaris") | Heuristik tanpa data hasil pertandingan | Tidak ada data untuk memvalidasi |
| TimingAdvisor, PerkTacticalAdvisor, BoosterTargetSolver untuk 40 booster | Mahal dirawat, game sering berubah, efek rinci belum terverifikasi (diakui di README) | Sisakan 5–8 booster yang benar-benar Anda pakai |
| Quick Presets | Tumpang tindih dengan Setup Wizard | Gabungkan menjadi "pakai setup terakhir" |

---

## 4. WAJIB DIPERKUAT

| Prioritas | Fitur | Tindakan | Selesai bila |
|---|---|---|---|
| P0 | Test suite | Pulihkan controller, rapikan tes | `testDebugUnitTest` hijau |
| P0 | Gating giliran | Lawan, lobi, pause, L=0: tanpa panah | Tes + rekaman 10 pertandingan latihan, 0 panah salah waktu |
| P0 | Isolasi overlay | Lihat 2.4 | Bacaan papan identik dengan overlay hidup vs mati |
| P0 | Logika 2 langkah | Lihat 2.5 | Tes untuk langkah 1, langkah 2, extra move, Sprint |
| P1 | Deteksi papan dan warna | Buat dataset screenshot berlabel (beberapa resolusi, skin, mode) | Akurasi per sel dilaporkan; target usulan ≥ 99% |
| P1 | Deteksi keping special | `SpecialDetector` memakai ambang piksel buatan tangan dan **tidak punya tes**. Ganti dengan template matching atau model kecil | Presisi/recall per jenis terukur |
| P1 | Aturan match | Perbaiki bug bentuk L/T (di bawah) | Tes kasus dua run bersebelahan |
| P1 | Bobot ranking | Bandingkan saran dengan hasil nyata; sederhanakan tier yang tidak terbukti membantu | Ada benchmark papan tetap |
| P2 | Layanan capture | Pecah `LiveCaptureService` (1.823 baris) menjadi capture, HUD, gating, publish | Tiap bagian bisa dites sendiri |
| P2 | Performa | `store.load()` mem-parsing JSON di tiap evaluasi; simpan di memori | p95 latensi diukur di HP, bukan diklaim |
| P2 | Dokumentasi | Samakan README, STATUS, Panduan dengan fitur nyata | Tidak ada klaim tanpa kode |
| Nanti | Build rilis (tidak perlu untuk testing) | Aktifkan R8 + shrink resources (saat ini mati, padahal memakai `material-icons-extended`); buat keystore rilis | APK rilis lolos uji asap |

### Bug tambahan

- **Bom palsu [Pasti di kode]:** `MatchDetector.kt` menggabungkan sel sewarna yang sekadar bersebelahan. Run horizontal 3 dan run vertikal 3 yang menempel tanpa berbagi sel dianggap bentuk L/T (bom + extra move). Syaratkan ada sel perpotongan. Paling mungkin muncul saat cascade.
- **Tombol kembali ke game [Pasti di kode]:** `MainActivity` memanggil `getLaunchIntentForPackage("com.funtomic.matchmasters")`, tetapi manifest tidak punya `<queries>`. Di Android 11+ hasilnya `null`, sehingga aplikasi hanya diminimalkan.

---

## 5. PERTAHANKAN

- Tanpa `INTERNET` dan tanpa AccessibilityService (sudah diperiksa di manifest sumber). Jangan tambahkan auto-tap.
- Persetujuan MediaProjection sekali pakai, penanganan layar mati, resize, dan adaptasi termal.
- Penanda sel berkeyakinan rendah dan koreksi manual.
- Label jujur "Estimasi model" / "ESTIMATED".
- Uji Foto dan Papan Manual: cara tercepat menguji engine dan detektor secara berulang.
- ML Kit OCR bundled `text-recognition 16.0.1`, yang [sudah mendukung halaman 16 KB](https://developers.google.cn/ml-kit/release-notes?authuser=8).

---

## 6. Urutan kerja yang disarankan

1. **Hijaukan build:** perbaiki stub dan tes (H1, H2).
2. **Uji offline:** perbaiki logika 2 langkah dan bug L/T, lalu buktikan dengan unit test dan Papan Manual.
3. **Ukur pembacaan:** kumpulkan screenshot berlabel dan jalankan lewat Uji Foto.
4. **Uji overlay di HP:** perbaiki gating giliran (2.3) dan isolasi overlay (2.4).
5. **Bersihkan:** H3–H9, lalu putuskan kandidat hapus dari hasil ukur.

### Skenario uji di HP

| Skenario | Lulus bila |
|---|---|
| Papan sama, overlay hidup vs mati | Bacaan tiap sel identik |
| Giliran lawan, lobi, pause, L=0 | Tidak ada panah |
| Langkah 1 dari 2 | Tidak ada penalti "peluang lawan" |
| Night Light menyala vs mati | Bacaan warna sama |
| Rotasi layar dan layar mati | Sesi pulih atau berhenti dengan rapi |

**Alat bantu yang layak ditambah:** log lokal opsional berisi frame, papan hasil baca, saran, dan waktu evaluasi. Dengan itu setiap saran yang salah bisa diputar ulang sebagai tes.
