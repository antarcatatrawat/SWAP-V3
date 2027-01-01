# Match Masters Advisor — Status Revisi & Audit

## Ringkasan Perbaikan Audit (31 Des 2026)

1. **Manifest, Metadata, & Pembersihan Kode Mati**:
   - Menghapus fitur spekulatif / UI mati (`NightBalanceGuard`, `ActionMirror`, `MatchRecap`, toggle dead kill-switch `enableOnlineCalibration`/`enableNightBalanceGuard`, drawer Setup Wizard usang, serta `AutoLoopCaptureStub`).
   - Memastikan manifest tetap offline & read-only tanpa `INTERNET`, `ACCESS_NETWORK_STATE`, maupun `AccessibilityService`, serta menambah cache snapshot in-memory `@Volatile` pada `CalibrationStore`.
2. **Perbaikan Engine (`MatchDetector`, `RecommendationEngineV2`, `MonteCarloRefill`)**:
   - Mengganti BFS 4-tetangga pada `MatchDetector` menjadi graf keterhubungan internal per bentuk (*shape-internal adjacency*) sehingga dua run paralel/terpisah yang bersentuhan tepi tidak pernah bergabung menjadi `BOMB` palsu.
   - Menambahkan logika giliran 2 langkah PvP (`keepsTurnBaseline` & `keepsTurnAfterMove`) yang turut menjadi bagian dari `SimCacheKey`, mengaktifkan evaluasi 2-Ply Beam saat sisa langkah terverifikasi `>= 2` dan menunda penalti PvP denial hingga langkah terakhir (`m == 1`).
3. **Isolasi Overlay & Eksklusi HUD (`OverlayMarkerView`, `HudVisualScanner`, `HudOcrReader`, `BoardSampler`)**:
   - Menghapus titik ghost cascade pada overlay dan membatasi sorotan swap primer ke bingkai tepi luar sel (`r >= 0.85`) plus panah/diamond di batas antar-sel agar sampling cincin warna `BoardSampler` tidak tercemar.
   - Mempublikasikan batas persegi panjang semua pil overlay (`markerExcludeRects`) bersama posisi bar kontrol melayang (`controlWindowRect`), memakai `NormalizedRoi.isValidExclude()`, lalu memblokirnya baik pada pemindai piksel HUD maupun pada crop & blok teks OCR ML Kit.
4. **Modularisasi Layanan Tangkapan & Gerbang Giliran Lawan**:
   - Memecah `LiveCaptureService` menjadi koordinator terpisah (`LiveCaptureService`, `LiveCaptureOverlayCoordinator`, `LiveCaptureHudCoordinator`, `LiveCaptureFrameProcessor`, dan `AutoLoopController`).
   - Menegakkan gerbang keras giliran lawan / layar non-game / `movesRemaining == 0` / `BLOCKED_SECURE` (`isHardBlockedForEvaluation` dan `canTriggerForceRecalcOnNullFrame`) pada seluruh jalur evaluasi, *force-recalc*, dan publikasi rekomendasi.
5. **Penguatan Audit Total (Memori, Fisika Kaskade, Defensive Bounds, & Rollback Overlay)**:
   - Menjaga penutupan aman `hudCoordinator.close()` di `LiveCaptureService.onDestroy()` serta memastikan daur ulang bitmap aman saat penghentian mendadak.
   - Menambahkan rollback atomik di `LiveCaptureOverlayCoordinator.attachOverlays()` agar tidak terjadi *ghost overlay* jika penempelan jendela kontrol gagal.
   - Menambahkan *defensive zero-dimension & buffer bounds guard* di `BoardSampler`, `SpecialDetector`, `PipReader`, `HsvClassifier`, dan `RecommendationEngineV2`.
   - Menyelaraskan arah ledakan kolom *Drillin' Down* terhadap *Anti-Gravity* serta memperluas penanganan kombo *Color Crystals* di `CascadeSimulator`.

## Verifikasi

- `testDebugUnitTest`: **171 tes, 0 gagal, 0 error, 0 dilewati** (termasuk `PerkTacticalAdvisorTest`, uji batas 0x0, fisika *Anti-Gravity Drillin' Down*, serta unit test & Robolectric SDK 36 sebelumnya).
- Kompilasi APK debug penuh terverifikasi lewat Gradle (`compile_applet`).
- Manifest gabungan tidak mendeklarasikan `INTERNET` maupun `ACCESS_NETWORK_STATE`; model OCR ML Kit tetap bundled offline di perangkat.

## Batas yang Masih Ada

- Aturan yang diberikan belum menetapkan angka skor tiap mode, efek rinci semua booster/perk, atau peluang refill; ranking menggunakan bobot heuristik dan bukan skor resmi game.
- Tidak dilakukan uji instrumentasi visual pada perangkat Android fisik/emulator interaktif; alur dialog izin dan tampilan overlay pada resolusi tertentu tetap perlu ditinjau di perangkat.
- Build yang diverifikasi adalah konfigurasi `debug` dengan `debug.keystore` lokal untuk pengembangan.
