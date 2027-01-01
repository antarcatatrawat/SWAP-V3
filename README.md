# Match Masters Advisor

Pendamping strategi **offline dan baca-saja** untuk Match Masters. Aplikasi membaca papan yang terlihat dan memberi saran; Anda tetap melakukan swap sendiri. Tidak ada auto-tap, AccessibilityService, API, cloud, atau analytics.

## Mulai cepat

1. **Mulai atau sesuaikan mode (opsional).** Overlay otomatis membaca mode, papan, modifier, dan HUD begitu pertandingan dimulai. Jika ingin mengunci konteks secara manual, buka **Setup Manual (opsional)** lalu pilih mode/event dan maksimal tiga modifier aktif (atau **Tanpa Modifier**).
2. **Pilih konteks Booster & Perk (opsional).** Pilih satu paket dari saran bila ingin menyesuaikan konteks analisis Advisor—tidak mengaktifkan apa pun di dalam game. Atur inventaris lalu gunakan filter **Milikku** bila ingin membatasi saran ke item yang Anda miliki.
3. **Mulai Overlay.** Tombol utama akan meminta izin yang masih kurang: izin tampil di atas aplikasi lalu izin tangkapan layar Android. Setujui tangkapan layar, kembali ke Match Masters, dan tunggu papan stabil.
4. **Gunakan saran sendiri.** Bingkai tepi dan panah #1 menunjukkan swap pilihan model; overlay otomatis sembunyi saat giliran lawan, layar non-game, atau sisa langkah = 0. Lakukan swap secara manual di game. Untuk berhenti, kembali ke Advisor atau tekan **Stop** pada bar melayang.

## Memahami hasil

- **Pilihan utama** adalah ranking Advisor, bukan jaminan menang.
- Alasan langkah merangkum efek yang dikenali engine, seperti extra move, special, charge, atau chain.
- **Mean, P25, dan P90** adalah ringkasan sampel Monte Carlo, bukan skor resmi atau kepastian hasil. Refill acak bisa menghasilkan papan berbeda; jumlah sampel ditampilkan.
- Gelombang yang pasti dari papan yang terbaca dibedakan dari cascade lanjutan yang bergantung pada refill. Label `ESTIMATED` berarti hasil refill belum diketahui.
- Skor tiap mode, efek rinci semua booster/perk, dan peluang refill tidak tersedia lengkap dalam aturan yang disertakan. Karena itu beberapa nilai ranking bersifat heuristik. Jangan menafsirkan angka simulasi sebagai angka resmi game.

## Jika hasil tampak salah

- Pastikan mode, modifier, ukuran papan, dan konteks pertandingan sesuai.
- Pada pratinjau papan, bingkai oranye menandai sel yang kurang yakin. Ketuk sel untuk mengoreksi pembacaan (atau bekukan papan sementara dari bar melayang).
- Bila panah tidak muncul, periksa izin overlay dan tangkapan layar. Coba **Uji Screenshot**, lalu gunakan Kalibrasi bila ROI papan atau area titik langkah tidak pas.
- Tangkapan layar beberapa halaman sensitif bisa diblokir Android (`FLAG_SECURE`); gunakan screenshot yang diizinkan atau papan Manual. Aplikasi tidak membaca memori game.

## Build lokal

Buka folder proyek dengan Android Studio, gunakan JDK 21 dan Android SDK (proyek ini memakai `compileSdk`/`targetSdk = 37` dan `foojay-resolver-convention:1.0.0`), lalu jalankan konfigurasi `debug`. Di lingkungan AI Studio, `debug.keystore`, SDK 37, dan resolver JDK sudah disediakan otomatis; untuk clone GitHub mandiri, pastikan SDK 37 (atau sesuaikan konfigurasi lokal) serta keystore debug lokal tersedia. OCR memakai model ML Kit bundled di perangkat. `debug.keystore` hanya untuk signing debug; jangan gunakan untuk build release.
