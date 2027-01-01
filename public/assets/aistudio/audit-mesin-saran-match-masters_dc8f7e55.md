# Audit Mesin Saran — Match Masters Autoplay Advisor

**Tanggal:** 31 Desember 2026
**Sumber:** `match-masters-autoplay-advisor.zip` (analisis statis kode Kotlin)
**Status:** Kode belum diubah. Tes otomatis belum dijalankan (JDK/Gradle tidak tersedia). Semua temuan adalah hasil pembacaan kode dan perlu dikonfirmasi lewat uji di overlay.

---

## 1. Ringkasan

Saran langkah bisa tidak sesuai harapan karena dua kelompok penyebab utama:

1. **Mode yang salah dipakai.** Mesin bisa menghitung saran dengan profil PvP, padahal Anda sedang bermain Solo.
2. **Aturan ranking.** Jenis langkah tertentu dinilai lebih dulu daripada skornya.

---

## 2. Temuan audit awal

| # | Temuan | Dampak |
| --- | --- | --- |
| 1 | Mode awal aplikasi adalah **PvP Standar**. Mode yang tidak terbaca jatuh ke **PvP Harian**, dan teks OCR "vs" dianggap tanda ada lawan. | Penalti PvP merusak saran di mode Solo. |
| 2 | `RecommendationEngineV2` mengurutkan langkah **berdasarkan tier tetap lebih dulu, baru skor**. Match-4/extra move, energi biru, dan jenis special tertentu bisa mengalahkan langkah yang lebih bernilai. | Langkah #1 tidak selalu yang terbaik. |
| 3 | Sel yang terbaca dengan confidence rendah (ambang rekomendasi 0,72) **menurunkan peringkat** langkah yang melibatkannya, sebelum nilai langkah dibandingkan. | Pembacaan papan yang buruk membuat saran lebih jelek. |
| 4 | Score Rally dan mode lain punya penalti atau penyesuaian khusus situasi, misalnya checkpoint dan bar booster yang sudah penuh. | Saran bisa terasa "aneh" di situasi tertentu. |
| 5 | Pemecah seri (tie-break) tampaknya hanya memeriksa jenis langkah A. | Urutan saran bisa tidak konsisten. |

---

## 3. Penelusuran alur mode Solo

**Alur per frame:** OCR/HUD → `ModeClassifier` → `ModeStabilityTracker` → `MatchContextLock` → parameter strategi → `StrategyProfileResolver`

Temuan:

- **Pilihan Solo di setup hanya nilai awal dan tidak dikunci.** `resetForNewSession()` memulai kunci pertandingan dalam keadaan kosong, jadi mode dari setup tidak dipakai sebagai patokan awal.
- **Fallback ke PvP.** Kalau mode tidak terbaca, `ModeClassifier` jatuh ke `PVP_DAILY` (sekitar baris 551), yang di katalog memakai ID `five_colors` / tampil sebagai **"5 Colors"** (`OfficialCatalogs.kt`, sekitar baris 660).
- **Tebakan lemah bisa terkunci.** `MatchContextLock` menerima tebakan berstatus PERKIRAAN (mulai sekitar 32%) selama belum terkunci. Tebakan itu bisa menjadi `HARD_LOCKED` setelah sekitar 3,5 detik dan bertahan sampai kembali ke lobi. Dua frame perkiraan di atas sekitar 56% juga bisa memindahkan mode utama.
- **Profil yang dipakai bisa berbeda dari yang tampil.** `LiveCaptureService` menulis ID mode hasil klasifikasi ke parameter di setiap frame selama mode tidak di-pin, termasuk hasil yang belum yakin (sekitar baris 1082). Resolver strategi lebih mengutamakan ID dari parameter, sehingga mode utama bisa tetap Solo sementara profil PvP yang diterapkan.
- **State lama terbawa.** Parameter sesi live ditulis kembali ke ViewModel dan tetap ada setelah overlay berhenti. Setup bisa menampilkan Solo, tapi yang terkirim ID PvP lama. Pin manual juga tidak direset saat layanan berhenti.
- **`cycleMode` melewati 17 mode**, termasuk PvP, dan langsung mem-pin mode yang terpilih.

---

## 4. Cara membaca overlay

Nama di **tombol Mode** diambil dari `StrategyProfileResolver.resolve(...)`, yaitu profil yang benar-benar dipakai untuk menghitung saran (`OverlayControlView.kt`, sekitar baris 690–720).

| Ikon | Arti |
| --- | --- |
| `📌` | Mode dipilih manual |
| `🔒` | Terkunci sampai kembali ke lobi |
| `⏳` | Kalibrasi awal (sekitar 3,5 detik pertama) |
| `✓` | Terdeteksi dengan yakin |
| `~` | Perkiraan (masih tebakan) |

Tanda bahaya: nama mode bukan mode Solo (misalnya **PvP Standar** atau **5 Colors**), muncul baris **Lawan**, atau ada badge **[PvP]** di saran.

Kontrol yang berguna:
- Ketuk tombol Mode untuk membuka tab **Wizard Katalog**.
- Tombol `Mode: …` untuk memilih mode secara manual.
- **Auto Lagi** untuk kembali ke deteksi otomatis.

---

## 5. Urutan uji untuk memastikan akurasi

Jalankan berurutan. Lanjut ke uji berikutnya hanya kalau uji sebelumnya lolos, dan pakai mode yang sama di semua uji.

1. **Mode benar.** Mainkan 3 pertandingan Solo tanpa menyentuh tombol Mode.
   - Lolos kalau ketiganya menampilkan mode Solo yang benar, tanpa baris Lawan dan tanpa [PvP].
   - Kalau gagal, pin mode manual di semua uji berikutnya.
2. **Papan terbaca.** Ambil 5 screenshot saat panah saran muncul.
   - Ukuran papan dan baris `ROI:` harus cocok dengan papan asli, dan panah harus menunjuk langkah yang valid.
3. **Angka HUD.** Selama 2 pertandingan, bandingkan sisa langkah, skor, dan target dengan yang tertera di game.
   - Kalau ada yang salah, perbaiki lalu kunci dengan 🔒.
4. **Booster dan perk.** Atur `Bst`, `P1`, dan `P2` sesuai yang Anda bawa, lalu ubah status perk menjadi Terpakai setelah dipakai.
5. **Kualitas saran.** Catat 20 giliran dengan tabel di bawah.

| No | Langkah #1 saran | Jenis (match-3/4/5, special, energi, extra move) | Pilihan Anda | Alasan | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | | | | | |

**Cara membaca hasil uji 5:**
- Kalau sebagian besar saran yang meleset adalah match-4, extra move, energi biru, atau special, penyebabnya aturan prioritas tier di kode.
- Kalau saran yang meleset tidak berpola, kembali ke uji 2.

**Patokan akhir:** setidaknya 16 dari 20 langkah #1 sama dengan pilihan Anda atau sama bagusnya.

Jumlah 3 pertandingan, 5 screenshot, dan 20 giliran adalah usulan minimum, bukan aturan dari aplikasinya.

### Uji tambahan: state lama terbawa

1. Hentikan overlay, biarkan setup menampilkan Solo, lalu konfirmasi.
2. Jalankan lagi overlay tanpa mengetuk tombol Mode.
3. Kalau tombol Mode langsung menunjukkan mode dari sesi sebelumnya, atau 📌 masih ada, berarti state lama ikut terbawa.

### Lembar catatan

| Uji | Mode Solo sebenarnya | Tombol Mode + ikon | Ada Lawan/[PvP]? | Saran sesuai? |
| --- | --- | --- | --- | --- |
| A (otomatis) | | | | |
| B (📌 manual) | | | | |
| C (state lama) | | | | |

---

## 6. Saran pemakaian tanpa mengubah kode

1. Pin mode Solo secara manual (📌) di setiap pertandingan, dan ketuk **Auto Lagi** setelah selesai main.
2. Isi booster dan perk dengan benar, lalu tandai perk yang sudah dipakai sebagai **Terpakai**.
3. Jaga pembacaan papan tetap bagus:
   - Pastikan `ROI:` cocok dengan papan; kalau tidak, pakai **Reset ke Otomatis & Pindai Ulang**.
   - Matikan filter cahaya biru atau mode malam di HP.
   - Biarkan **Kalibrasi Warna Otomatis** tetap aktif.
4. Periksa angka HUD dan kunci dengan 🔒 kalau ada yang salah.
5. Jaga HP tetap dingin: tutup aplikasi lain dan hindari bermain sambil mengisi daya.
6. Ikuti saran hanya setelah papan berhenti bergerak dan panah muncul lagi.

---

## 7. Usulan perbaikan kode (belum diterapkan)

1. Pin mode yang dikonfirmasi di setup sejak overlay mulai berjalan.
2. Tulis ID mode ke parameter hanya saat pergantiannya berstatus CONFIDENT.
3. Jangan terima atau kunci mode berstatus UNKNOWN atau PERKIRAAN; pakai pilihan Solo pengguna sebagai fallback, bukan PvP Harian.
4. Batasi `cycleMode` hanya ke mode Solo, dan reset pin serta parameter saat overlay berhenti.
5. Ubah ranking supaya skor/utilitas ikut menentukan urutan, bukan hanya tier tetap, dan perbaiki tie-break agar memeriksa kedua sel langkah.

Setiap perbaikan perlu disertai tes untuk kasus-kasus di atas.
