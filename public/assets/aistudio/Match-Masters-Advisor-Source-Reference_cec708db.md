# Match Masters Advisor — Acuan Sumber Lengkap (Source Reference)

## 1. Header

- **Nama zip:** `Match-Masters-Advisor-source.zip`
- **Path sumber (tidak diubah):** `/tmp/opencode/openchamber/297f86b558299c66/Match-Masters-Advisor-source.zip`
- **SHA-256 zip:** `d30f3bce12091bc7a1f9ca2a149b35d5465bac1899e65da12762ab5f56430668` (dihitung dengan `sha256sum` pada file sumber)
- **Tanggal acuan:** 30 Desember 2026
- **Total entri zip:** 122 ( 88 file + 34 direktori ) — catatan: baris total `unzip -l` melaporkan 122, yang mencakup direktori sebagai entri
- **Ukuran total tak terkompresi:** 1535717 byte (±1499.7 KiB) untuk seluruh entri termasuk direktori (ukuran direktori 0); ukuran file saja 1535717 byte
- **Ukuran zip terkompresi:** 811824 byte
- **Proyek:** Kotlin/Android Compose, root zip berisi `settings.gradle.kts` + wrapper Gradle + modul `app/` (tanpa `.git`, tanpa folder `build/`).
- **Cara membaca dokumen ini:** §1–§10 adalah ringkasan setia dari isi file yang benar-benar dibaca/digrep; §11 adalah lampiran isi lengkap verbatim semua file teks sehingga dokumen ini mandiri menjadi acuan. File biner hanya diinventaris (§2, §7, §11).
- **Redaksi secret:** tidak ditemukan `.env` di zip (pencarian `.env*` kosong) dan tidak ditemukan nilai secret sungguhan; satu-satunya password literal adalah password default debug keystore publik `android` pada signingConfig debug (§3) yang memang boleh disebut apa adanya. Password release dibaca dari environment variable (`STORE_PASSWORD`/`KEY_PASSWORD`) sehingga tidak ada nilai yang perlu diredaksi.

### Hitungan file per kelompok (saling lepas, total 88 file)

| Kelompok | Jumlah | Keterangan |
|---|---:|---|
| Kotlin main (`app/src/main/java/com/example/**`) | 39 | model 6, engine 8, vision 9, capture 5, ui 7, ui/theme 3, MainActivity 1 |
| Kotlin test unit (`app/src/test/java/com/example/`) | 6 | + 1 resource `robolectric.properties` dihitung terpisah di bawah |
| Kotlin androidTest (`app/src/androidTest/java/com/example/`) | 1 | ExampleInstrumentedTest |
| Build config teks | 9 | 3× `.kts` (settings, root build, app build), `gradle/libs.versions.toml`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`, `app/proguard-rules.pro`, 2× `.gitignore` |
| Skrip shell wrapper | 1 | `gradlew` (teks; masuk lampiran) |
| Resource XML | 10 | AndroidManifest 1, drawable 2, mipmap-anydpi-v26 2, values 3, xml 2 |
| Font `.ttf` | 4 | di `res/font/` |
| Gambar | 11 | 10× `.png` mipmap + 1× `.jpg` drawable |
| Dokumen/data | 4 | README.md, STATUS.md, engine-comparison.txt, metadata.json |
| Resource tes | 1 | `app/src/test/resources/robolectric.properties` |
| Biner lain | 2 | `gradle/wrapper/gradle-wrapper.jar`, `debug.keystore` |
| **Total file** | **88** | +34 direktori = 122 entri zip |

## 2. Pohon file lengkap (dari `unzip -l`, ukuran byte per entri)

Dikelompokkan per direktori mengikuti urutan kemunculan di zip. Direktori ukuran 0 dicantumkan agar total entri 122 dapat diverifikasi.

### Direktori `.`

| Ukuran (byte) | Entri |
|---:|---|
| 331 | `metadata.json` |
### Direktori `app`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/` |
| 5014 | `app/build.gradle.kts` |
| 7 | `app/.gitignore` |
| 751 | `app/proguard-rules.pro` |
### Direktori `app/src`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/` |
### Direktori `app/src/androidTest`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/androidTest/` |
### Direktori `app/src/androidTest/java`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/androidTest/java/` |
### Direktori `app/src/androidTest/java/com`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/androidTest/java/com/` |
### Direktori `app/src/androidTest/java/com/example`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/androidTest/java/com/example/` |
| 643 | `app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt` |
### Direktori `app/src/main`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/` |
| 1899 | `app/src/main/AndroidManifest.xml` |
### Direktori `app/src/main/java`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/` |
### Direktori `app/src/main/java/com`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/com/` |
### Direktori `app/src/main/java/com/example`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/com/example/` |
| 6583 | `app/src/main/java/com/example/MainActivity.kt` |
### Direktori `app/src/main/java/com/example/ui`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/com/example/ui/` |
| 47957 | `app/src/main/java/com/example/ui/SoloAdvisorViewModel.kt` |
### Direktori `app/src/main/java/com/example/ui/theme`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/com/example/ui/theme/` |
| 561 | `app/src/main/java/com/example/ui/theme/Color.kt` |
| 1393 | `app/src/main/java/com/example/ui/theme/Theme.kt` |
| 2668 | `app/src/main/java/com/example/ui/theme/Type.kt` |
### Direktori `app/src/main/java/com/example/ui`

| Ukuran (byte) | Entri |
|---:|---|
| 11721 | `app/src/main/java/com/example/ui/ManualBoardPanel.kt` |
| 41306 | `app/src/main/java/com/example/ui/Sheets.kt` |
| 14343 | `app/src/main/java/com/example/ui/BoardPreviewCard.kt` |
| 44125 | `app/src/main/java/com/example/ui/MainScreen.kt` |
| 16625 | `app/src/main/java/com/example/ui/GuideSheet.kt` |
| 45746 | `app/src/main/java/com/example/ui/SetupWizardCard.kt` |
### Direktori `app/src/main/java/com/example/model`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/com/example/model/` |
| 11433 | `app/src/main/java/com/example/model/BoardModels.kt` |
| 18120 | `app/src/main/java/com/example/model/GameContext.kt` |
| 21828 | `app/src/main/java/com/example/model/BoosterCatalog.kt` |
| 5542 | `app/src/main/java/com/example/model/PerkCatalog.kt` |
| 23278 | `app/src/main/java/com/example/model/CalibrationStore.kt` |
| 54015 | `app/src/main/java/com/example/model/OfficialCatalogs.kt` |
### Direktori `app/src/main/java/com/example/engine`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/com/example/engine/` |
| 10833 | `app/src/main/java/com/example/engine/MatchDetector.kt` |
| 15840 | `app/src/main/java/com/example/engine/ModifierRegistry.kt` |
| 12802 | `app/src/main/java/com/example/engine/MonteCarloRefill.kt` |
| 7697 | `app/src/main/java/com/example/engine/TimingAdvisor.kt` |
| 16881 | `app/src/main/java/com/example/engine/PairRecommender.kt` |
| 34994 | `app/src/main/java/com/example/engine/CascadeSimulator.kt` |
| 28987 | `app/src/main/java/com/example/engine/RecommendationEngineV2.kt` |
| 12644 | `app/src/main/java/com/example/engine/StrategyProfileResolver.kt` |
### Direktori `app/src/main/java/com/example/vision`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/com/example/vision/` |
| 9328 | `app/src/main/java/com/example/vision/HsvClassifier.kt` |
| 34449 | `app/src/main/java/com/example/vision/AutoBoardCalibrator.kt` |
| 15805 | `app/src/main/java/com/example/vision/PipReader.kt` |
| 11177 | `app/src/main/java/com/example/vision/BoardSampler.kt` |
| 12253 | `app/src/main/java/com/example/vision/HudOcrParser.kt` |
| 5343 | `app/src/main/java/com/example/vision/SpecialDetector.kt` |
| 3449 | `app/src/main/java/com/example/vision/HudOcrReader.kt` |
| 5237 | `app/src/main/java/com/example/vision/OnlineCalibrator.kt` |
| 11555 | `app/src/main/java/com/example/vision/RoiTracker.kt` |
### Direktori `app/src/main/java/com/example/capture`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/java/com/example/capture/` |
| 19344 | `app/src/main/java/com/example/capture/LiveCaptureSessionBus.kt` |
| 4823 | `app/src/main/java/com/example/capture/BoardStabilityTracker.kt` |
| 46221 | `app/src/main/java/com/example/capture/LiveCaptureService.kt` |
| 22588 | `app/src/main/java/com/example/capture/OverlayControlView.kt` |
| 13866 | `app/src/main/java/com/example/capture/OverlayMarkerView.kt` |
### Direktori `app/src/main/res`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/` |
### Direktori `app/src/main/res/drawable`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/drawable/` |
| 299 | `app/src/main/res/drawable/ic_launcher_foreground.xml` |
| 183 | `app/src/main/res/drawable/ic_launcher_background.xml` |
| 313098 | `app/src/main/res/drawable/solo_advisor_icon_1798542246559.jpg` |
### Direktori `app/src/main/res/font`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/font/` |
| 57404 | `app/src/main/res/font/jetbrains_mono.ttf` |
| 56724 | `app/src/main/res/font/ibm_plex_sans.ttf` |
| 31964 | `app/src/main/res/font/space_grotesk.ttf` |
| 29468 | `app/src/main/res/font/plus_jakarta_sans.ttf` |
### Direktori `app/src/main/res/mipmap-anydpi-v26`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/mipmap-anydpi-v26/` |
| 344 | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` |
| 344 | `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` |
### Direktori `app/src/main/res/mipmap-hdpi`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/mipmap-hdpi/` |
| 11331 | `app/src/main/res/mipmap-hdpi/ic_launcher.png` |
| 11704 | `app/src/main/res/mipmap-hdpi/ic_launcher_round.png` |
### Direktori `app/src/main/res/mipmap-mdpi`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/mipmap-mdpi/` |
| 9314 | `app/src/main/res/mipmap-mdpi/ic_launcher.png` |
| 9574 | `app/src/main/res/mipmap-mdpi/ic_launcher_round.png` |
### Direktori `app/src/main/res/mipmap-xhdpi`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/mipmap-xhdpi/` |
| 13734 | `app/src/main/res/mipmap-xhdpi/ic_launcher.png` |
| 14217 | `app/src/main/res/mipmap-xhdpi/ic_launcher_round.png` |
### Direktori `app/src/main/res/mipmap-xxhdpi`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/mipmap-xxhdpi/` |
| 20422 | `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` |
| 20833 | `app/src/main/res/mipmap-xxhdpi/ic_launcher_round.png` |
### Direktori `app/src/main/res/mipmap-xxxhdpi`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/mipmap-xxxhdpi/` |
| 29955 | `app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png` |
| 30472 | `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` |
### Direktori `app/src/main/res/values`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/values/` |
| 4274 | `app/src/main/res/values/strings.xml` |
| 441 | `app/src/main/res/values/colors.xml` |
| 381 | `app/src/main/res/values/themes.xml` |
### Direktori `app/src/main/res/xml`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/main/res/xml/` |
| 479 | `app/src/main/res/xml/backup_rules.xml` |
| 552 | `app/src/main/res/xml/data_extraction_rules.xml` |
### Direktori `app/src/test`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/test/` |
### Direktori `app/src/test/resources`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/test/resources/` |
| 102 | `app/src/test/resources/robolectric.properties` |
### Direktori `app/src/test/java`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/test/java/` |
### Direktori `app/src/test/java/com`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/test/java/com/` |
### Direktori `app/src/test/java/com/example`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `app/src/test/java/com/example/` |
| 8216 | `app/src/test/java/com/example/MatchAndCascadeTest.kt` |
| 3722 | `app/src/test/java/com/example/CatalogAndPairRecommenderTest.kt` |
| 9750 | `app/src/test/java/com/example/VisionAndHudTest.kt` |
| 9060 | `app/src/test/java/com/example/EngineV2Test.kt` |
| 13217 | `app/src/test/java/com/example/AutoBoardTrackingTest.kt` |
| 17701 | `app/src/test/java/com/example/OfficialCatalogWizardAndStrategyTest.kt` |
### Direktori `.`

| Ukuran (byte) | Entri |
|---:|---|
| 271 | `.gitignore` |
| 745 | `build.gradle.kts` |
### Direktori `gradle`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `gradle/` |
| 6863 | `gradle/libs.versions.toml` |
### Direktori `gradle/wrapper`

| Ukuran (byte) | Entri |
|---:|---|
| 0 | `gradle/wrapper/` |
| 252 | `gradle/wrapper/gradle-wrapper.properties` |
| 46175 | `gradle/wrapper/gradle-wrapper.jar` |
### Direktori `.`

| Ukuran (byte) | Entri |
|---:|---|
| 558 | `settings.gradle.kts` |
| 1414 | `gradle.properties` |
| 8618 | `gradlew` |
| 2893 | `README.md` |
| 2650 | `debug.keystore` |
| 3618 | `STATUS.md` |
| 376 | `engine-comparison.txt` |

## 3. Sistem build

Nilai berikut diambil persis dari file konfigurasi (isi lengkapnya di §11). Ringkasan setia:

- **`settings.gradle.kts`:** `pluginManagement` membatasi google() hanya untuk grup `com.android.*`, `com.google.*`, `androidx.*` (regex), lalu mavenCentral()+gradlePluginPortal(); plugin `org.gradle.toolchains.foojay-resolver-convention` versi `1.0.0`; `dependencyResolutionManagement` mode `FAIL_ON_PROJECT_REPOS` dengan google()+mavenCentral(); `rootProject.name = "Solo Advisor (Uji)"`; `include(":app")`.
- **`build.gradle.kts` (root):** plugin android.application, kotlin.compose, google.devtools.ksp semuanya `apply false`; task kustom `exportApkZipToXplore` (`dependsOn :app:assembleDebug`, menyalin `app/build/outputs/apk/debug/app-debug.apk` ke `xplore/match_masters_advisor.zip`, menghapus zip lama di folder xplore).
- **`app/build.gradle.kts`:** namespace `com.example`, compileSdk release(37) minorApiLevel 0, minSdk 26, targetSdk 37, versionCode 1, versionName `1.0`, applicationId `com.aistudio.soloadvisor.kqvxmt`, testInstrumentationRunner AndroidJUnitRunner. compose+buildConfig features aktif, compileOptions Java 11, testOptions unitTests.includeAndroidResources=true, dependenciesInfo exclude dari APK/include di bundle.
- **Namespace vs applicationId BEDA:** namespace (R class/package sumber) `com.example` sedangkan applicationId terpasang `com.aistudio.soloadvisor.kqvxmt` — karena itu Manifest memakai `.MainActivity` relatif namespace, sedangkan paket terpasang berbeda.
- **Signing debug (`debugConfig`):** `storeFile=${rootDir}/debug.keystore`, storePassword `android`, keyAlias `androiddebugkey`, keyPassword `android` — password default publik Android, boleh disebut apa adanya. File `debug.keystore` (2.650 byte) ikut di zip.
- **Signing release (`release`):** `storeFile=file(System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks")`, `storePassword=System.getenv("STORE_PASSWORD")`, `keyAlias="upload"`, `keyPassword=System.getenv("KEY_PASSWORD")`. File `my-upload-key.jks` **tidak ada** di zip (dan tidak ada `.jks` lain); build release mensyaratkan env tersebut. buildType release: `isCrunchPngs=false`, `isMinifyEnabled=false`, proguardFiles default optimize + `proguard-rules.pro`. buildType debug memakai `debugConfig`. Komentar kode melarang mengubah signing AI Studio ini.
- **`gradle.properties`:** `org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8`, `org.gradle.parallel=true`, `kotlin.code.style=official`, `android.nonTransitiveRClass=true`, `org.gradle.caching=true`, `org.gradle.configuration-cache=true`, `org.gradle.workers.max=4`, `kotlin.compiler.execution.strategy=in-process`.
- **`gradle/wrapper/gradle-wrapper.properties`:** distribusi `gradle-9.3.1-bin.zip` dari services.gradle.org, networkTimeout 10000, validateDistributionUrl=true, basis GRADLE_USER_HOME.
- **`app/proguard-rules.pro`:** template bawaan Android Studio yang seluruhnya komentar (tidak ada aturan keep aktif).
- **`.gitignore` root:** `*.iml`, `.gradle`, `.kotlin`, `/local.properties`, cache/library/module/workspace/navEditor/assetWizardSettings `.idea`, `.DS_Store`, `/build`, `/captures`, `.externalNativeBuild`, `.cxx`, `local.properties`, `.env`, `debug.keystore`, `.android-preview/`. `app/.gitignore`: `/build`.

### Semua versi di `gradle/libs.versions.toml` — bagian `[versions]`

| Key | Versi |
|---|---|
| agp | 9.1.1 |
| coreKtx | 1.18.0 |
| junit | 4.13.2 |
| junitVersion | 1.3.0 |
| espressoCore | 3.7.0 |
| lifecycleRuntimeKtx | 2.8.7 |
| lifecycleViewmodelCompose | 2.8.7 |
| lifecycleRuntimeCompose | 2.8.7 |
| activityCompose | 1.10.1 |
| kotlin | 2.4.21 |
| composeBom | 2026.06.01 |
| googleDevtoolsKsp | 2.3.14 |
| navigationCompose | 2.8.9 |
| roomRuntime | 2.7.0 |
| roomKtx | 2.7.0 |
| roomCompiler | 2.7.0 |
| kotlinxCoroutinesTest | 1.10.2 |
| core | 1.6.1 |
| runner | 1.6.2 |
| coilCompose | 2.7.0 |
| retrofit | 2.12.0 |
| converterMoshi | 2.12.0 |
| kotlinxCoroutinesAndroid | 1.10.2 |
| kotlinxCoroutinesCore | 1.10.2 |
| accompanistPermissions | 0.37.3 |
| playServicesLocation | 21.3.0 |
| cameraCamera2 | 1.5.0 |
| cameraLifecycle | 1.5.0 |
| cameraView | 1.5.0 |
| cameraCore | 1.5.0 |
| loggingInterceptor | 4.10.0 |
| okhttp | 4.10.0 |
| moshiKotlin | 1.15.2 |
| moshiKotlinCodegen | 1.15.2 |
| datastorePreferences | 1.1.7 |
| robolectric | 4.16.1 |
| firebaseBom | 35.1.0 |
| credentials | 1.5.0 |
| googleid | 1.1.1 |
| mlkitTextRecognition | 16.0.1 |

Khususnya: **AGP 9.1.1** (`agp`), **Kotlin 2.4.21** (`kotlin`, dipakai plugin kotlin-compose), **Compose BOM 2026.06.01** (`composeBom`), **KSP google-devtools 2.3.14**, **ML Kit text-recognition 16.0.1** (`mlkitTextRecognition`), Robolectric 4.16.1. Daftar `[libraries]` dan `[plugins]` lengkap ada di lampiran §11 (file `gradle/libs.versions.toml`).

### Dependensi `app` yang aktif dari `app/build.gradle.kts` (yang dikomentari tidak dihitung)

- `implementation(platform(libs.androidx.compose.bom))`
- `implementation(libs.androidx.activity.compose)`
- `implementation(libs.androidx.compose.material.icons.core)`
- `implementation(libs.androidx.compose.material.icons.extended)`
- `implementation(libs.androidx.compose.material3)`
- `implementation(libs.androidx.compose.ui)`
- `implementation(libs.androidx.compose.ui.graphics)`
- `implementation(libs.androidx.compose.ui.tooling.preview)`
- `implementation(libs.androidx.core.ktx)`
- `implementation(libs.androidx.lifecycle.runtime.compose)`
- `implementation(libs.androidx.lifecycle.runtime.ktx)`
- `implementation(libs.androidx.lifecycle.viewmodel.compose)`
- `implementation(libs.kotlinx.coroutines.android)`
- `implementation(libs.kotlinx.coroutines.core)`
- `implementation(libs.mlkit.text.recognition)`
- `testImplementation(libs.androidx.compose.ui.test.junit4)`
- `testImplementation(libs.androidx.core)`
- `testImplementation(libs.androidx.junit)`
- `testImplementation(libs.junit)`
- `testImplementation(libs.kotlinx.coroutines.test)`
- `testImplementation(libs.robolectric)`
- `androidTestImplementation(platform(libs.androidx.compose.bom))`
- `androidTestImplementation(libs.androidx.compose.ui.test.junit4)`
- `androidTestImplementation(libs.androidx.espresso.core)`
- `androidTestImplementation(libs.androidx.junit)`
- `androidTestImplementation(libs.androidx.runner)`
- `debugImplementation(libs.androidx.compose.ui.test.manifest)`
- `debugImplementation(libs.androidx.compose.ui.tooling)`

Dependensi tidak aktif (dikomentari di file, dicantumkan agar tidak dikira dipakai): Firebase BOM/AI/Firestore/Auth/AppCheck, Accompanist permissions, CameraX (camera2/core/lifecycle/view), DataStore preferences, Navigation Compose, Room (runtime/ktx/compiler), Coil Compose, Moshi, OkHttp, Retrofit, Play Services Location, Credentials/GoogleId. Komentar file menyatakan dependensi tak terpakai sengaja dikomentari agar mudah ditambahkan kembali. Plugin KSP dinyatakan di plugins block tetapi tidak ada dependensi `ksp(...)` aktif (baris ksp Room/Moshi ikut dikomentari).

## 4. AndroidManifest.xml

File: `app/src/main/AndroidManifest.xml` (isi lengkap §11). Komponen yang dideklarasikan:

- **Activity (1):** `.MainActivity` (`exported=true`, label `@string/app_name`, tema `@style/Theme.MyApplication`) dengan intent-filter MAIN + LAUNCHER.
- **Service (1):** `.capture.LiveCaptureService` (`enabled=true`, `exported=false`, `foregroundServiceType=mediaProjection`).
- **Receiver:** tidak ada `<receiver>` yang dideklarasikan di Manifest (receiver ACTION_SCREEN_OFF di LiveCaptureService didaftarkan runtime). Provider: tidak ada.

Permission — daftar persis seperti tertulis:

1. `android.permission.INTERNET` dengan `tools:node="remove"` — **dihapus eksplisit** dari manifest gabungan.
2. `android.permission.ACCESS_NETWORK_STATE` dengan `tools:node="remove"` — **dihapus eksplisit**.
3. `android.permission.SYSTEM_ALERT_WINDOW` (overlay)
4. `android.permission.FOREGROUND_SERVICE`
5. `android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION`
6. `android.permission.POST_NOTIFICATIONS`

**Catatan INTERNET:** TIDAK ada izin INTERNET efektif — penulis sengaja menulis `<uses-permission INTERNET tools:node="remove"/>` agar dependensi apa pun yang menyuntikkan INTERNET ke manifest gabungan ikut terhapus. Komentar di file: "Strictly NO AccessibilityService and NO INTERNET permission". Atribut aplikasi: allowBackup=true, dataExtractionRules=@xml/data_extraction_rules, fullBackupContent=@xml/backup_rules, icon=@mipmap/ic_launcher, roundIcon=@mipmap/ic_launcher_round, supportsRtl=true.

## 5. Referensi per file sumber Kotlin (semua 46 file .kt)

Urutan: `model/`, `engine/`, `vision/`, `capture/`, `ui/` (+ `ui/theme/`), `MainActivity.kt`, lalu tes. Baris dihitung dari jumlah baris teks file (splitlines). Tanda tangan deklarasi tingkat atas digrep dari file; tujuan/alur dibaca dari header KDoc dan badan fungsi, bukan dari nama file.

### 5.1 model/

#### `app/src/main/java/com/example/model/BoardModels.kt` — 282 baris, 11433 byte
- **Package:** `com.example.model`
- **Deklarasi tingkat atas:** L7: enum class PieceColor(; L39: enum class SpecialType(val shortCode: String, val displayName: String) {; L61: data class BlockerState(; L71: sealed interface CellContent {; L90: data class CellCoord(val row: Int, val col: Int) {; L94: data class SwapPair(val a: CellCoord, val b: CellCoord) {; L115: data class BoardState(
- **Tujuan:** Model papan murni JVM tanpa import Android: warna ubin, special, blocker, isi sel, koordinat, pasangan swap, dan BoardState immutable beserta signature deterministik.
- **Konstanta/enum kunci:** PALETTE_5/6/7; kode FNV pada signature(); default BoardState.unknownBoard 7x7.
- **Alur logika utama:** PieceColor: RED,Merah/M (energy), ORANGE/O, YELLOW/K, GREEN/H, BLUE/B (energy), PURPLE/U, WHITE/P putih simbol P; PALETTE_5/6/7 dan defaultForSize(5->5,7->7,else 6); previewArgb normal vs assist (Okabe-Ito). SpecialType 15 entri (ARROW_H..CANDY) dengan isCombinableSpecial untuk ARROW_H/ARROW_V/BOMB/LIGHTNING/CROSSHAIR/FIREWORK. CellContent sealed: ColorPiece(color,blocker,confidence=1f,uncertainKind), SpecialPiece(type,baseColor,...), Empty, Unknown. BoardState(rows,cols,cells,activePalette,snapshotId) memvalidasi cells.size==rows*cols; swapped()/withCell() mengembalikan copy; signature() FNV-1a 64-bit (hash awal -0x340d631b7bdddcdbL, prima 0x100000001b3L) untuk stabilitas/cache/CRN; fromTokens mem-parsing grid token termasuk bentuk special:warna mis. 'AH:B'.
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/model/GameContext.kt` — 423 baris, 18120 byte
- **Package:** `com.example.model`
- **Deklarasi tingkat atas:** L7: enum class ContextGroup(val displayName: String) {; L13: enum class TimerPauseRule(val displayName: String) {; L19: enum class GameMode(; L60: enum class ModifierId(val displayName: String, val isSupportedExplicitly: Boolean = true) {; L106: enum class PermanentMutation(val displayName: String, val shortTag: String) {; L117: enum class MoveSource(val badge: String) {; L125: enum class MoveZone(val label: String, val shortBadge: String) {; L132: enum class ColorBlindAssistOption(val label: String) {; L138: enum class RiskProfile(val label: String) {; L144: enum class ThermalLevel(; L157: data class KillSwitchConfig(; L166: data class HudLocks(; L178: enum class MutationLabVariant(val displayName: String, val shortLabel: String) {; L185: data class LastSetupSnapshot(; L198: data class EventParameters(; L390: data class UtilityWeights(; L412: data class UserInventoryProfile(
- **Tujuan:** Konteks permainan: kelompok mode, 17 GameMode (8 Solo, 5 PvP Harian, 4 Format Khusus), ModifierId, mutasi permanen, zona langkah, sumber HUD, kill-switch, profil termal, parameter event, dan bobot utilitas.
- **Konstanta/enum kunci:** Default EventParameters: targetScore=600, movesRemaining=7, turnSecondsRemaining=30, totalRounds=5, extraMoveMinMatch=4; KillSwitchConfig semua true secara default.
- **Alur logika utama:** ModifierId 42 entri: 31 resmi (FOUR_ROUNDS..ZANY_ZAPPERS) + 10 populer harian (HOT_COLOR,COLOR_CRUSH,CRAZY_COLUMNS,COLUMN_MANIA,ENERGIZED,COLOR_CLIMB,SCORE_MARKET,BOMBS_AWAY,FUNKY_TILES,DUSTVILLE_DUEL) + UNKNOWN_MODIFIER(isSupportedExplicitly=false). EventParameters memuat skor/target/checkpoint/moves/oxygen/opponent/HP/ronde/modifier/mutasi/booster/hotColor/peta nilai rainbow & hot-color/selectedOfficialModeId/mutationLabVariant/extraMoveMinMatch/dll, dengan helper hasModifier/isAntiGravity/isSquareMatch/isAnyMove/isColorCrush/dst, moveZone(), isOxygenCritical/isHpCritical/isFinalRound, scoreValueFor, physicalModifierHash. ThermalLevel: NORMAL(8,24,6,900ms) LIGHT(6,16,4,650) MODERATE(4,10,4,420) SEVERE(0,0,0,180).
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/model/BoosterCatalog.kt` — 444 baris, 21828 byte
- **Package:** `com.example.model`
- **Deklarasi tingkat atas:** L11: enum class BoosterTier(val displayName: String, val shortLabel: String) {; L25: enum class BoosterEffectPrimitive(val label: String) {; L37: enum class LossBehavior(val label: String) {; L43: enum class VerificationStatus(val label: String) {; L49: data class BoosterEntry(; L75: object BoosterCatalog {
- **Tujuan:** Katalog 40 booster (Bronze 3, Silver 3, Gold 6, Diamond T1 4/T2 5/T3 5, Legendary 6, SE 8 menurut header) dengan tier, primitif efek, perilaku kehilangan, dan status verifikasi eksplisit agar TimingAdvisor/PairRecommender tidak mengarang angka.
- **Konstanta/enum kunci:** VerificationStatus dan BoosterTier dipakai lintas engine; jangan menafsirkan biaya komunitas sebagai angka resmi (header file sendiri memberi label).
- **Alur logika utama:** BoosterEntry berisi id/tier/efek primitif/charge cost/loss behavior/verification. ID yang ada (40): firecracker, rubber_ducky, paint_bucket, the_jelly, crazy_rocket, mystery_hat, laser_beam, magic_wand, balloon_blast, sweep_it, mastermind, lil_dragon, high_voltage, crazy_clovers, mr_appleberry, colonel_mcquack, ufo, butler_bot, all_aboard, queen_cobra, foxy_roxy, doctor_color, vinnie_valentine, woolly_workout, el_magneto, checkmate_charles, froggy_fu, monkey_joojoo, billie_boom, brocco_boogie, cleo_cadabra, mixy_meow, jelly_se, sweep_it_se, el_magneto_se, all_aboard_se, doctor_color_se, ufo_se, vinnie_valentine_se, foxy_roxy_se. Helper: findById, byTier, effectiveChargeCost(booster,params) menghormati modifier, genericFallback(id) untuk id tak dikenal.
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/model/PerkCatalog.kt` — 114 baris, 5542 byte
- **Package:** `com.example.model`
- **Deklarasi tingkat atas:** L7: enum class PerkActivationType(val label: String) {; L13: data class PerkEntry(; L25: object PerkCatalog {
- **Tujuan:** Katalog 14 perk lengkap; Mini Bandit menggantikan Checkerboard menurut header; ambang trofi bersumber panduan komunitas berlabel ESTIMATED.
- **Konstanta/enum kunci:** 14 perk unik (diverifikasi tes CatalogAndPairRecommenderTest).
- **Alur logika utama:** PerkEntry(id,...); ID (14): hammer, shuffle, mini_mastermind, bomb_delivery, create_lightning, detonator, mini_wand, remove_cross, energy_boost, star_maker, teleport, mini_cobra, mini_bandit, mini_cleo. PerkActivationType membedakan tipe aktivasi. Helper findById dan unlockedAt(trophies): Set<String>.
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/model/OfficialCatalogs.kt` — 896 baris, 54015 byte
- **Package:** `com.example.model`
- **Deklarasi tingkat atas:** L10: enum class ModeCategoryTab(val displayName: String) {; L17: enum class CatalogVerification(val badgeLabel: String) {; L25: enum class ModifierConflictGroup {; L32: enum class ContextualInputKind {; L44: data class OfficialModeEntry(; L74: data class OfficialModifierEntry(; L86: object OfficialModeCatalog {; L703: object OfficialModifierCatalog {
- **Tujuan:** Katalog resmi Candivore snapshot riset 30 Desember 2026 (header file): 47 Daily Modes B1-B47 termasuk 10 Studio (200-3.500 trofi), 8 Solo Events C1-C8 (rebalance Solo hanya C1-C6), 2 format non-Daily/non-Solo (PvP Standar & Match Rumble), dan 31 Modifier resmi D1-D31 dengan 9 irisan Daily∩Modifier serta penjaga konflik.
- **Konstanta/enum kunci:** Hitungan header: 47+8+2 mode, 31 modifier. Mode id contoh: perfect_heist, score_rally, ..., pvp_standard, match_rumble, anti_gravity, arcade_man, the_floor_is_lava, merge_2, color_crush, zany_zappers (daftar lengkap di lampiran).
- **Alur logika utama:** OfficialModeEntry dan OfficialModifierEntry sebagai data; OfficialModeCatalog menyediakan daftar mode (57 entri id terdaftar di file: 8 solo + pvp_standard/match_rumble + 47 daily), findById, defaultEntryFor(GameMode), filterForTab(tab,query). OfficialModifierCatalog: findById(ModifierId) dan applyModifierToggle yang menegakkan maks. 3 modifier dan auto-swap konflik (diuji di OfficialCatalogWizardAndStrategyTest). ModeCategoryTab (DAILY/SOLO/STUDIO/SPECIAL_FORMAT dst sesuai enum), CatalogVerification, ModifierConflictGroup, ContextualInputKind adalah enum pendukungnya.
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/model/CalibrationStore.kt` — 522 baris, 23278 byte
- **Package:** `com.example.model`
- **Deklarasi tingkat atas:** L16: data class CalibrationSnapshot(; L54: object CalibrationJsonCodec {; L449: class CalibrationStore(context: Context) {
- **Tujuan:** Penyimpanan kalibrasi ringan: CalibrationSnapshot lengkap disimpan di SharedPreferences sebagai JSON (codec JSON ditulis manual murni Kotlin, tanpa Room/org.json), plus ekspor/impor JSON via SAF.
- **Konstanta/enum kunci:** VERSION: CalibrationSnapshot.CURRENT_VERSION=2; PREFS_NAME='match_masters_advisor_cal_v1'; KEY_SNAPSHOT_JSON='snapshot_json'.
- **Alur logika utama:** Snapshot: roiPortrait (default NormalizedRoi.DEFAULT_PORTRAIT), pipStrip, controlXFrac=0.72/controlYFrac=0.14, assistOption=AUTO, board 7x7 paletteSize=6, normal/assist prototypes HSV default, refillNormal/refillAssist RefillDistribution, inventory, killSwitch, fairPlayAcknowledged, onboardingCollapsed, autoTrackRoiEnabled=true, roiProfiles per resolutionKey ('portrait_WxH'/'landscape_WxH'), lastSetupSnapshot. CalibrationJsonCodec.encode/decode (+parser JSON internal parseValue/parseObject/parseArray/parseString/parseNumber) round-trip untuk perangkat & JVM test. CalibrationStore(context): load/save/update/resetProfile/resetRoiAndPip/resetAll/exportJson/importJson, tersinkronisasi synchronized(storeLock).
- **Dependensi internal proyek:** ColorProfileKind, HsvClassifier, HsvColor, NormalizedPipStrip, NormalizedRoi, RefillDistribution (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Android SDK, Java stdlib

### 5.2 engine/

#### `app/src/main/java/com/example/engine/MatchDetector.kt` — 267 baris, 10833 byte
- **Package:** `com.example.engine`
- **Deklarasi tingkat atas:** L14: data class MatchGroup(; L26: object MatchDetector {
- **Tujuan:** Detektor bentuk match berbasis connected-component yang mencegah double-counting pada irisan T/L/5-in-a-row/2x2 dan menghitung koordinat spawn special secara eksak (memprioritaskan sel yang digerakkan pemain bila termasuk grup).
- **Konstanta/enum kunci:** Tidak ada konstanta publik menonjol di tingkat atas selain struktur MatchGroup.
- **Alur logika utama:** detect(board, movedCell?, params/strategy...) menemukan run horizontal/vertikal >=3, menggabungkan komponen yang tumpang-tindih, mengklasifikasikan bentuk (garis5->Lightning, T->Bomb, square 2x2 bila modifier square aktif->Crosshair, dst menurut kode), memilih pusat geometris/spawn cell. Helper matchableColor, maxLineInSet, pickGeometricCenter. Dipakai CascadeSimulator dan RecommendationEngineV2.
- **Dependensi internal proyek:** BoardState, CellContent, CellCoord, PieceColor, SpecialType (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/engine/CascadeSimulator.kt` — 759 baris, 34994 byte
- **Package:** `com.example.engine`
- **Deklarasi tingkat atas:** L27: data class SimulationResult(; L55: object CascadeSimulator {
- **Tujuan:** Simulator cascade deterministik/MC: propagasi rantai special BFS dengan pengawal visited, kombo 2-special (termasuk Lightning x2), refill normal & anti-gravity, fisika mode/modifier resmi (Arcade Man, Drillin' Down, Laser Matches, Floor Is Lava, Color Crush, Color Crystals, Special O Rama, Merge 2, Extra Moves X, Jungle Jam Leaf, Plunder Pirates Chest, Vegas Views 3x, Lights Up, Frozen Feud menurut header), refill deterministik eksplisit Unknown ATAU CRN Random mode MC, charge booster berbasis rentang (lower=direct blue, upper=all cleared blue), capping Score Rally + carryover.
- **Konstanta/enum kunci:** MAX_CASCADE_DEPTH=8.
- **Alur logika utama:** simulateSwap(...) adalah pintu utama; expandSingleSpecial/expandComboEffects memperluas efek special secara BFS; applyGravityAndRefill + refillCell mengisi sel kosong; validTargetCoords untuk efek bertarget; avgBoardTileValue. SimulationResult membawa waves/points/charge dsb. Kedalaman historis dibatasi MAX_CASCADE_DEPTH=8 (tes membandingkan depth 2 vs 8 pada seed refill yang sama).
- **Dependensi internal proyek:** BoardState, CellContent, CellCoord, EventParameters, GameMode, ModifierId, PermanentMutation, PieceColor, SpecialType, SwapPair (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Kotlin stdlib

#### `app/src/main/java/com/example/engine/MonteCarloRefill.kt` — 297 baris, 12802 byte
- **Package:** `com.example.engine`
- **Deklarasi tingkat atas:** L18: data class RefillDistribution(; L38: data class MonteCarloMetrics(; L54: object MonteCarloRefill {
- **Tujuan:** Monte Carlo chain-aware dengan Common Random Numbers (CRN): distribusi refill empiris per profil warna (Normal vs Assist) yang dihaluskan Dirichlet sehingga tidak ada warna berprobabilitas nol; fallback uniform berlabel ESTIMATED bila sampel sedikit.
- **Konstanta/enum kunci:** Metrik yang dihasilkan: mean points/waves, P25/P90, extra-cascade rate (label ESTIMATED untuk refill tak diketahui).
- **Alur logika utama:** RefillDistribution(counts, observe(), weightsFor(palette) dengan smoothing); MonteCarloMetrics; evaluateCandidate menjalankan simulasi CRN (seed diturunkan dari boardSignature+sampleIndex, lihat engine-comparison.txt), sampleCrnColor, percentile untuk P25/P90, enumeratePrioritizedLegalSwaps. Tes EngineV2Test memeriksa determinisme CRN ketat, deadline kedaluwarsa tidak melaporkan sampel belum selesai, dan smoothing tidak pernah nol.
- **Dependensi internal proyek:** BoardState, CellContent, CellCoord, EventParameters, GameMode, PieceColor, SwapPair (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Kotlin stdlib

#### `app/src/main/java/com/example/engine/ModifierRegistry.kt` — 342 baris, 15840 byte
- **Package:** `com.example.engine`
- **Deklarasi tingkat atas:** L13: data class ModifierAdjustment(; L19: object ModifierRegistry {
- **Tujuan:** Registry data-driven untuk 31 modifier resmi Candivore + mode harian populer; modifier tak dikenal jatuh aman ke scoring generik dengan label ketidakpastian eksplisit, tanpa meng-hardcode struktur pencarian swap.
- **Konstanta/enum kunci:** ModifierAdjustment adalah data class hasil evaluasi.
- **Alur logika utama:** evaluateAdjustments(params/mode...) mengembalikan ModifierAdjustment yang dipakai RecommendationEngineV2 untuk menyesuaikan skor/aturan per modifier; StrategyProfileResolver juga menerjemahkan modifier yang sama. Tes OfficialCatalogWizardAndStrategyTest.modifierRegistryDifferentiatesVerticalRushAndMatchAndHatch memeriksa diferensiasi antar-mode.
- **Dependensi internal proyek:** EventParameters, GameMode, ModifierId, TimerPauseRule (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/engine/StrategyProfileResolver.kt` — 270 baris, 12644 byte
- **Package:** `com.example.engine`
- **Deklarasi tingkat atas:** L20: data class StrategyProfile(; L88: object StrategyProfileResolver {
- **Tujuan:** Resolver strategi terpusat tunggal: menerjemahkan (OfficialModeEntry, EventParameters, modifier[], booster, 2 perk) menjadi fisika terpadu, bobot skor, aturan lawan/timer, biaya charge booster, dan badge kejujuran untuk MatchDetector, CascadeSimulator, MonteCarloRefill, RecommendationEngineV2, TimingAdvisor, PairRecommender, dan overlay live (header file).
- **Konstanta/enum kunci:** StrategyProfile adalah satu-satunya sumber terjemahan mode->fisika; perubahan aturan mode harus lewat sini.
- **Alur logika utama:** resolve(mode,params,officialEntry?) -> StrategyProfile (data class L20 berisi mis. paletteSize, hasMoveLimit, isPvpOpponentActive, isHpMode, mushroomsEnabled, officialMode — nama field persis di lampiran); resolveEffectiveEntry memilih entri resmi efektif. Dipakai ViewModel, LiveCaptureService (strategy.hasMoveLimit untuk PipReader, strategy.officialMode.isPvP untuk OCR), OverlayControlView, dan PairRecommender.
- **Dependensi internal proyek:** EventParameters, GameMode, ModifierId, MutationLabVariant, OfficialModeCatalog, OfficialModeEntry, PermanentMutation, PieceColor, RiskProfile, TimerPauseRule (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/engine/RecommendationEngineV2.kt` — 648 baris, 28987 byte
- **Package:** `com.example.engine`
- **Deklarasi tingkat atas:** L22: data class MoveRecommendation(; L50: sealed interface EvaluationResult {; L65: object RecommendationEngineV2 {
- **Tujuan:** Mesin rekomendasi utama: chain-aware, Monte Carlo CRN + successive halving, expectimax PvP, utilitas sadar-risiko (P25/EV/P90), serta pemisahan Simulation Cache vs Context Re-Scoring (klaim header: <5 ms untuk perubahan HUD saja).
- **Konstanta/enum kunci:** MAX_CACHE_ENTRIES=24; MIN_RECOMMENDATION_CONFIDENCE=0.72f; ThermalLevel mengatur anggaran sampel MC.
- **Alur logika utama:** evaluate(board,mode,params,killSwitch,thermalLevel,refillDistribution): membangun BaseCandidate lewat buildBaseCandidates (semua swap legal via CascadeSimulator), memberi tier prioritas (computePriorityTier), profil risiko (determineRiskProfile), lalu scoreWithContext/comparator (baseComparator/finalComparator, safetyClass, compareRowTieBreak). Cache simulasi LRU terpisah dari re-scoring konteks; cache key memasukkan confidenceSignature(board) sehingga papan dengan keyakinan sel berbeda tidak memakai ulang hasil (per STATUS.md). Hasil disentuh sebagai sealed EvaluationResult: Recommendations(moves,degradedReason), OutOfMoves('0 langkah — Game Over'), DeadBoard, InsufficientBoard. isLowConfidenceInput menandai swap yang bergantung sel berbingkai oranye.
- **Dependensi internal proyek:** BoardState, CellContent, CellCoord, EventParameters, GameMode, KillSwitchConfig, MoveZone, RiskProfile, SpecialType, SwapPair, ThermalLevel, UtilityWeights (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Java stdlib

#### `app/src/main/java/com/example/engine/PairRecommender.kt` — 330 baris, 16881 byte
- **Package:** `com.example.engine`
- **Deklarasi tingkat atas:** L22: data class PairRecommendation(; L35: object PairRecommender {
- **Tujuan:** Rekomendasi pasangan pra-pertandingan: menilai 40 booster x C(14,2)=3.640 kombinasi memakai primitif katalog, aturan mode/modifier StrategyProfile, sinergi perk, filter inventaris/trofi, peringatan ekonomi stakes/shield, dengan kendala keberagaman Top-3 (booster berbeda kecuali satu booster dikunci pengguna) — header file.
- **Konstanta/enum kunci:** 40 x C(14,2)=3.640 kombinasi dinilai (header).
- **Alur logika utama:** recommend(mode,params,inventory,filterByInventory,officialMode,maxResults): scoreBoosterForContext + scorePerkPairForContext + buildReason menghasilkan PairRecommendation (booster, perk1, perk2, skor, alasan, peringatan). Dipakai wizard setup (langkah 3) dan rotate refresh di ViewModel (refreshPairRecommendations). Tes memeriksa Top-3 booster berbeda, peringatan ekonomi tanpa shield pada stakes tinggi, dan gating trofi perk.
- **Dependensi internal proyek:** BoosterCatalog, BoosterEffectPrimitive, BoosterEntry, EventParameters, GameMode, ModifierId, OfficialModeEntry, PerkCatalog, PerkEntry, TimerPauseRule, UserInventoryProfile, VerificationStatus (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/engine/TimingAdvisor.kt` — 164 baris, 7697 byte
- **Package:** `com.example.engine`
- **Deklarasi tingkat atas:** L16: data class TimingAdvice(; L22: object TimingAdvisor {
- **Tujuan:** Chip saran taktis singkat dan jujur: timing booster (Hold/Use Now/Use After Move), ketahanan charge (bounds bawah vs atas cascade), keamanan timer animasi, risiko ekonomi Power Up/Shield/Stakes, dan petunjuk perk cepat (header).
- **Konstanta/enum kunci:** TimingAdvice berisi daftar chip teks + tingkat kepercayaan/verification booster yang relevan.
- **Alur logika utama:** advise(...) -> TimingAdvice dari konteks booster/EventParameters; antara lain menghormati cap Limited Activations (maks 2 aktivasi per ronde menurut komentar kode) dan biaya charge efektif BoosterCatalog.effectiveChargeCost. Diuji bersama Super Sprint di OfficialCatalogWizardAndStrategyTest.timingAdvisorAndBoosterCostFollowSuperSprintAndLimitedActivations.
- **Dependensi internal proyek:** BoosterCatalog, EventParameters, GameMode, MoveZone, SpecialType, TimerPauseRule, VerificationStatus (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** (tidak ada)

### 5.3 vision/

#### `app/src/main/java/com/example/vision/BoardSampler.kt` — 267 baris, 11177 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L13: data class NormalizedRoi(; L78: data class SampledCellInfo(; L86: data class BoardAnalysisResult(; L93: object BoardSampler {
- **Tujuan:** NormalizedRoi (ROI papan 0f..1f: left/top/right/bottom) dan sampling grid: analyzeGrid membaca piksel tiap sel dari Bitmap/pixel array, mengklasifikasikan warna via HsvClassifier (dua profil + assist), optionally mendeteksi special via SpecialDetector, dan mengembalikan BoardState + detail per sel.
- **Konstanta/enum kunci:** ROI ternormalisasi 0..1; DEFAULT_PORTRAIT adalah ROI awal snapshot kalibrasi.
- **Alur logika utama:** NormalizedRoi.isValid/clamped/shifted/maxEdgeDelta/lerpTo + companion DEFAULT_PORTRAIT (nilai persis di lampiran). SampledCellInfo menyimpan koordinat, konten, HSV sampel, confidence, margin kedua. BoardAnalysisResult(board,cellDetails,detectedProfile,profileMargin). analyzeGrid adalah satu-satunya pintu; dipakai LiveCaptureService.processFrame dan ViewModel.runAnalysisOnBitmap.
- **Dependensi internal proyek:** BoardState, CellContent, CellCoord, ColorBlindAssistOption, PieceColor (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Kotlin stdlib

#### `app/src/main/java/com/example/vision/HsvClassifier.kt` — 225 baris, 9328 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L14: data class HsvColor(val h: Float, val s: Float, val v: Float); L16: data class ColorClassification(; L23: enum class ColorProfileKind(val displayName: String) {; L28: object HsvClassifier {
- **Tujuan:** Classifier RGB->HSV murni Kotlin dua profil (Normal vs Color Blind Assist): jarak HSV sirkular berbobot (warna jenuh dinilai dari hue, WHITE dari S rendah/V tinggi), offset white-balance ringan per frame, dan histeresis margin satu papan. Kalibrasi header: ubin nyata 1268x2756 (crimson gelap, lime terang, violet), assist memakai palet lebih kontras terinspirasi Okabe-Ito yang disempurnakan online per perangkat.
- **Konstanta/enum kunci:** Enum ColorProfileKind(NORMAL, ASSIST) dengan displayName.
- **Alur logika utama:** rgbToHsv, circularHueDist, classify(sample,prototypes,...) memilih PieceColor terdekat via weightedDistance, chooseProfileForSamples memilih profil papan, medianHsv/averageHsv untuk prototipe. DEFAULT_NORMAL_PROTOTYPES/DEFAULT_ASSIST_PROTOTYPES menjadi default CalibrationSnapshot. OnlineCalibrator memperbaruinya secara drift-capped.
- **Dependensi internal proyek:** ColorBlindAssistOption, PieceColor (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Kotlin stdlib

#### `app/src/main/java/com/example/vision/SpecialDetector.kt` — 129 baris, 5343 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L12: data class SpecialDetection(; L17: object SpecialDetector {
- **Tujuan:** Heuristik crop ringan untuk special utama (Arrow H/V, Bomb, Lightning, Crosshair, Mushroom); crop tak yakin jatuh aman ke null (warna dasar + flag uncertainKind) ketimbang menebak (header).
- **Konstanta/enum kunci:** Fallback null + uncertainKind adalah perilaku resmi bila tak yakin.
- **Alur logika utama:** object SpecialDetector.detect(...) -> SpecialDetection? menilik pola piksel crop sel (mis. panah arah, bentuk bom) setelah klasifikasi warna dasar. Dipakai BoardSampler hanya bila killSwitch.enableSpecialDetector aktif (jalur live/screenshot), dengan deteksi mushroom tambahan bila StrategyProfile.mushroomsEnabled / params.isMushrooms().
- **Dependensi internal proyek:** PieceColor, SpecialType (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Kotlin stdlib

#### `app/src/main/java/com/example/vision/AutoBoardCalibrator.kt` — 816 baris, 34449 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L20: data class CalibrationResult(; L29: object AutoBoardCalibrator {
- **Tujuan:** Kalibrator ROI/grid otomatis. Strategi 1 (primer, presisi tinggi): detektor lattice celah-gelap periodik — papan Match Masters adalah lattice persegi garis batas sel gelap tajam dengan pitch uniform P (mis. ~176px pada 1268x2756); comb garis gelap periodik ini mengunci batas luar ubin 6x6..9x9 sambil mengabaikan banner HUD ungu di atas dan tombol perk di bawah. Strategi 2 (fallback): detektor band tile-density multi-faktor dengan occupancy sub-blok 2D 3x3 dan snap-to-grid.
- **Konstanta/enum kunci:** Toleransi konsistensi default 0,045; pitch contoh header ~176px pada 1268x2756 (bukan konstanta kode).
- **Alur logika utama:** calibrate(argbPixels,imageWidth,imageHeight,allowGridEstimation,activePalette,excludeRect?,excludeTopFrac) -> CalibrationResult(roi,estimatedRows/Cols,confidence,reason,found). Internal: detectPeriodicLattice (findBestXChain, findDarkValleys+adaptiveValleyThreshold, mergeNearbyLines/mergeGroup, computeLineRegularity), detectByDensityFallback (isTileLikePixel, findContiguousSpans, refineEdgesSnapToGrid, scoreCandidate), estimateGridLines, isRoughlyConsistent(a,b,tol=0.045f). Mask menutupi rect overlay sendiri (self-occlusion) dan area atas. Dipakai service (throttled) dan ViewModel screenshot; hasilnya diteruskan ke RoiTracker.
- **Dependensi internal proyek:** PieceColor (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Kotlin stdlib

#### `app/src/main/java/com/example/vision/RoiTracker.kt` — 288 baris, 11555 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L6: enum class RoiTrackingStatus(val label: String) {; L14: data class RoiTrackingDecision(; L34: class RoiTracker(
- **Tujuan:** Pelacak ROI temporal multi-frame: konfirmasi 2 frame sebelum lock/jump besar, EMA untuk drift lembut tanpa jitter, histeresis anti-ping-pong + cooldown melawan kandidat pesaing, toleransi HOLD singkat selama animasi/popup sebelum kembali SEARCHING dan membersihkan panah usang, serta sinyal persist throttled (hanya saat LOCKED dan bergerak berarti) — header file.
- **Konstanta/enum kunci:** Konfirmasi 2 frame; persist hanya LOCKED.
- **Alur logika utama:** observe(CalibrationResult,autoEnabled,nowMs) -> RoiTrackingDecision(status,roi,rows,cols,confidence,reason,shouldPersist,shouldClearRecommendations,roiShiftedSignificantly). syncManualRoi/resumeAuto/reset untuk mode manual. shouldPersistNow men-throttle penyimpanan ke CalibrationStore.roiProfiles per resolutionKey. Status: RoiTrackingStatus SEARCHING/CONFIRMING/LOCKED/HOLD/MANUAL (label persis di lampiran).
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/vision/PipReader.kt` — 397 baris, 15805 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L14: data class NormalizedPipStrip(; L46: data class PipReading(; L53: data class PipStabilityResult(; L61: object PipReader {; L329: class PipStabilityTracker {
- **Tujuan:** Pembaca titik sisa langkah murni Kotlin: melocasi strip pip lingkaran uniform (cincin emas/amber atau hue biru terang 180..215°) dan menolak ikon bulat terisolasi (koin/avatar/badge booster); otoritas pip lebih tinggi daripada OCR untuk jumlah langkah (dipakai service).
- **Konstanta/enum kunci:** Jumlah slot & confidence pip dipakai ViewModel hanya bila confidence >=0.65f pada jalur screenshot.
- **Alur logika utama:** NormalizedPipStrip(startX,startY,endX,endY,totalSlots,dotRadiusFrac) dengan dotCenter/clamped/shifted. PipReader.autoLocateStrip(pixels,w,h,roi) -> strip?, readStrip(...) -> PipReading(filledCount,totalSlots,confidence,...). Heuristik internal: isActivePipPixel, findBrightDotsInBand, isCandidateSocketPixel, selectPitchConsistentChain (konsistensi pitch antar titik). PipStabilityTracker.observe(reading,manualLocked) -> PipStabilityResult anti-flicker dengan reset ke atas (upward) segera.
- **Dependensi internal proyek:** MoveSource (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Kotlin stdlib

#### `app/src/main/java/com/example/vision/HudOcrParser.kt` — 265 baris, 12253 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L11: data class HudSnapshot(; L30: object HudOcrParser {; L190: class HudOcrSmoother {
- **Tujuan:** Parser OCR HUD multi-locale murni Kotlin (mis. '1.250','1,250','450/1200', timer '0:42', skor lawan, HP, ronde, fallback jumlah langkah) plus HudOcrSmoother anti-flicker 2-of-3 frame yang menghormati HudLocks manual (header).
- **Konstanta/enum kunci:** Smoother 2-dari-3 frame; kunci manual (HudLocks) tidak pernah ditimpa OCR.
- **Alur logika utama:** HudSnapshot(currentScore,targetScore,opponentScore,playerHp,opponentHp,timerSeconds,currentRound,totalRounds,movesRemaining,...) dengan isEmpty(). HudOcrParser.parse(rawText,isPvP,isHpMode), parseLocaleInt(token) memperbaiki digit lookalike OCR hanya di dalam token numerik. HudOcrSmoother.smooth(raw,locks,pipsActive): pushAndSmooth/majorityOf aggregasi antrian; reset().
- **Dependensi internal proyek:** HudLocks, MoveSource (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/vision/HudOcrReader.kt` — 90 baris, 3449 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L15: class HudOcrReader : AutoCloseable {
- **Tujuan:** Recognizer teks Latin ML Kit offline-terbundel yang membaca ketat band HUD di atas/bawah ROI papan agar huruf/dekorasi papan tidak mencemari OCR (header).
- **Konstanta/enum kunci:** TAG='HudOcrReader'. OCR offline on-device (model bundled disebut README/STATUS; tidak ada dependensi jaringan).
- **Alur logika utama:** class HudOcrReader: AutoCloseable. suspend readHud(bitmap,roi,isPvP,isHpMode): crop band atas selalu; band bawah hanya mode Solo (PvP band bawah berisi bar booster/perk yang mencemari angka skor — komentar kode). Eksekusi via suspendCancellableCoroutine ke TextRecognition ML Kit (recognizeBitmap). Hasil string diteruskan HudOcrParser + HudOcrSmoother di service.
- **Dependensi eksternal menonjol:** Android SDK, ML Kit, Coroutines, Kotlin stdlib

#### `app/src/main/java/com/example/vision/OnlineCalibrator.kt` — 137 baris, 5237 byte
- **Package:** `com.example.vision`
- **Deklarasi tingkat atas:** L14: class OnlineCalibrator(
- **Tujuan:** Pembelajar prototipe HSV online dengan moving-average drift-capped; memelihara map benar-benar terisolasi untuk NORMAL dan ASSIST agar beralih Color Blind Assist tidak mencemari profil lain (header).
- **Konstanta/enum kunci:** Isolasi profil NORMAL vs ASSIST adalah invarian kunci.
- **Alur logika utama:** observeHighConfidence(profile,color,sample,confidence,margin) update lembut dari observasi live berkualifikasi tinggi (gate margin+confidence di pemanggil); learnFromUserCorrection(...) update tersupervisi lebih kuat saat pengguna mengetuk sel beku dan memilih warna benar (jalur koreksi ViewModel). applyDriftCappedUpdate membatasi hue bergeser (clampHueAroundAnchor, blendHueCircular). prototypesFor/normalPrototypes/assistPrototypes, loadFrom/resetProfile/resetAll terhubung CalibrationStore. Service memanggilnya throttled tiap >=10 detik pada sel ColorPiece confidence>=0.93f.
- **Dependensi internal proyek:** PieceColor (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Kotlin stdlib

### 5.4 capture/

#### `app/src/main/java/com/example/capture/LiveCaptureSessionBus.kt` — 496 baris, 19344 byte
- **Package:** `com.example.capture`
- **Deklarasi tingkat atas:** L35: enum class CaptureStatus(val label: String) {; L46: data class LiveCaptureConfig(; L61: data class LiveCaptureState(; L100: object LiveCaptureSessionBus {
- **Tujuan:** Single source of truth yang menghubungkan MainActivity/ViewModel, LiveCaptureService, OverlayMarkerView, dan OverlayControlView; memegang token consent MediaProjection satu kali secara atomik (header). Berisi CaptureStatus, LiveCaptureConfig, LiveCaptureState, fungsi bebas isCaptureEvaluationCurrent, dan object LiveCaptureSessionBus berbasis StateFlow config/state.
- **Konstanta/enum kunci:** CaptureStatus: IDLE,WAITING_CONSENT,RUNNING,PAUSED,STABILIZING,OPPONENT_TURN,BLOCKED_SECURE,ERROR. Posisi kontrol default 0.72/0.14 sama dengan CalibrationStore.
- **Alur logika utama:** Consent: stageOneTimeConsent/consumeOneTimeConsent (AtomicReference getAndSet)/clearConsent. lockWizardBaseline(mode,params) menyimpan setupSignature=31*params.physicalModifierHash()+mode.ordinal untuk mendeteksi perubahan setup dari overlay. updateConfig(preserveLiveParams) & updateState(transform) adalah pintu mutasi; updateStateIfCurrentCaptureEvaluation menolak hasil evaluasi usang (signature berubah / service berhenti / stopHandled). Aksi overlay: togglePaused/toggleMarkerHidden/toggleScorePanel, setControlPosition, adjustMoves/Score/OpponentScore/Timer, toggleMutation/toggleModifier (dengan physicalModifierHash), setHotColor, toggleBoosterReady, cycleMode, nudgeRoi, setAutoTrackRoi/resumeAutoTrackRoi, forceOcr/forceInstantScan, toggleShowCalibrationOverlay, requestRecalibrate, resetControlPosition, releaseAllLocks, markServiceStopped. Jalan pintas isCaptureEvaluationCurrent diuji VisionAndHudTest.staleOrStoppedCaptureEvaluationIsRejected.
- **Dependensi internal proyek:** BoardState, ColorBlindAssistOption, ColorProfileKind, EvaluationResult, EventParameters, GameMode, HudLocks, HudSnapshot, KillSwitchConfig, MoveRecommendation, MoveSource, NormalizedPipStrip, NormalizedRoi, PermanentMutation, PieceColor, RoiTrackingStatus, SampledCellInfo, ThermalLevel (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Android SDK, Coroutines, Java stdlib

#### `app/src/main/java/com/example/capture/BoardStabilityTracker.kt` — 148 baris, 4823 byte
- **Package:** `com.example.capture`
- **Deklarasi tingkat atas:** L11: class BoardStabilityTracker {; L110: data class FrameStabilityDecision(; L122: class OverlayRecommendationStabilizer {
- **Tujuan:** Penjaga frame animasi, layar lobi, frame hitam FLAG_SECURE, dan flicker profil warna mid-match; juga histeresis panah #1 overlay (header).
- **Konstanta/enum kunci:** Tidak ada konstanta publik; ambang ada di badan fungsi (lampiran).
- **Alur logika utama:** BoardStabilityTracker.observeFrame(board,isVeryDarkFrame,detectedProfile,profileMargin) -> FrameStabilityDecision(isStable,isBlockedOrBlack,isLobbyOrMenu,profileToUse,shouldAutoUnlockManualLocks) — keputusan dipakai service untuk menahan evaluasi sampai papan stabil, membuka kunci manual pada papan baru, atau menandai BLOCKED_SECURE. OverlayRecommendationStabilizer.stabilize(boardSig,ranked) menahan #1 dari berganti-ganti (hysteresis) selama signature papan sama. reset() keduanya.
- **Dependensi internal proyek:** BoardState, ColorProfileKind, MoveRecommendation (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** (tidak ada)

#### `app/src/main/java/com/example/capture/LiveCaptureService.kt` — 1055 baris, 46221 byte
- **Package:** `com.example.capture`
- **Deklarasi tingkat atas:** L66: class LiveCaptureService : Service() {
- **Tujuan:** Foreground service baca-saja ketat berbasis MediaProjection (header): meregistrasi MediaProjection.Callback SEBELUM createVirtualDisplay, VirtualDisplay tunggal dengan resize(), overlay marker+kontrol WindowManager TYPE_APPLICATION_OVERLAY, anggaran Monte Carlo adaptif termal (API29+), berhenti rapi pada ACTION_SCREEN_OFF/pencabutan izin overlay, dan mencatat semua error.
- **Konstanta/enum kunci:** TAG='LiveCaptureService', NOTIF_ID=2041, ACTION_STOP='com.example.action.STOP_CAPTURE' (publik, dipakai MainActivity). Interval OCR 1300ms; interval kalibrasi per termal 950/1300/1750/2400ms saat LOCKED.
- **Alur logika utama:** onStartCommand mengonsumsi consent satu kali dari LiveCaptureSessionBus (token tak tersedia -> log peringatan 'Token izin MediaProjection tidak tersedia...'), startForegroundNotification (NOTIF_ID=2041, channel dari R.string.notification_channel_name, tombol Stop ACTION_STOP), attachOverlays (marker non-touch + control touch), startObserversAndLoop: (a) combine(state,config).collectLatest -> marker/control.render + reposisi controlView dibatasi layar; (b) loop analisis while isServiceRunning: guard Settings.canDrawOverlays tiap iterasi, hormati isPaused (delay 350ms), acquireLatestBitmap dari ImageReader (copyPixelsFromBuffer, padding stride dibuang, bitmap reusable), processFrame(frame,cfg,st), interval frame adaptif termal 320/420/550/750ms (NORMAL/LIGHT/MODERATE/SEVERE). processFrame: hitung luma rerata (isVeryDark<0.03 => FLAG_SECURE/transisi), digest frame penuh dikecualikan rect overlay sendiri agar gerakan di luar ROI lama tetap memicu proses, sinkron kalibrasi bila calibrationVersion berubah, persist toggle autoTrack/manual ROI, AutoBoardCalibrator throttled per ThermalLevel -> RoiTracker.observe -> updateConfig/updateState (+persist roiProfiles bila shouldPersist; return awal bila shouldClearRecommendations), StrategyProfileResolver.resolve, PipReader.autoLocateStrip/readStrip+PipStabilityTracker bila hasMoveLimit (autoritas di atas OCR), HudOcrReader throttled 1300ms/forced -> HudOcrParser+Smoother -> effectiveParams (prioritas kunci manual > pip > OCR), skip bila digest sama & rekomendasi ada, BoardSampler.analyzeGrid, BoardStabilityTracker.observeFrame (BLOCKED_SECURE/STABILIZING), online calibration throttled >=10s pada confidence>=0.93f, RecommendationEngineV2.evaluate dengan RefillDistribution profil aktif, applyEvaluation menstabilkan #1 via OverlayRecommendationStabilizer dan hanya menerbitkan via updateStateIfCurrentCaptureEvaluation. Thermal listener (API>=Q) memetakan THERMAL_STATUS_* ke ThermalLevel. stopSelfCleanly melepas overlay/display/reader/notifikasi; onDestroy cancel scope.
- **Dependensi internal proyek:** AutoBoardCalibrator, BoardSampler, CalibrationSnapshot, CalibrationStore, ColorProfileKind, EvaluationResult, HudOcrReader, HudOcrSmoother, MainActivity, MoveSource, NormalizedRoi, OnlineCalibrator, PieceColor, PipReader, PipStabilityTracker, R, RecommendationEngineV2, RoiTracker, RoiTrackingStatus, ThermalLevel (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Android SDK, Coroutines

#### `app/src/main/java/com/example/capture/OverlayMarkerView.kt` — 365 baris, 13866 byte
- **Package:** `com.example.capture`
- **Deklarasi tingkat atas:** L30: class OverlayMarkerView(context: Context) : View(context) {
- **Tujuan:** View overlay non-touchable di atas papan Match Masters: outline double-stroke (#0E1116 luar + #38BDF8/#FBBF24/#FB923C dalam) dengan bentuk aman-buta-warna: ○->▶ untuk swap normal, ◆<->◆ untuk kombo 2-special, titik ghost-cascade halus, dan ring sudut LAST! bila moves==1 (header).
- **Konstanta/enum kunci:** Warna dalam #38BDF8 (cyan, #1), #FBBF24 (amber, #2 dst), #FB923C (oranye) per header; ring LAST! saat movesRemaining==1.
- **Alur logika utama:** render(state,config) menyimpan state lalu invalidate; onDraw menggambar ROI frame tipis (drawThinRoiFrame), grid kalibrasi bila diaktifkan (drawCalibrationGrid), pip strip (drawPipOverlay dari NormalizedPipStrip: titik terisi/kosong), panah swap #1 (drawArrowHead memakai atan2/cos/sin, kepala panah ▶), diamond untuk kombo special (drawDiamond), ring LAST (drawCornerRing). Refresh batas display pada attach/configuration change (DisplayManager). Warna status dihindari merah/hijau (selaras palet tema). Pasangan kelasnya OverlayControlView (touchable) dipasang berdampingan di Service.attachOverlays.
- **Dependensi internal proyek:** MoveZone, NormalizedPipStrip, RoiTrackingStatus (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Android SDK, Kotlin stdlib

#### `app/src/main/java/com/example/capture/OverlayControlView.kt` — 503 baris, 22588 byte
- **Package:** `com.example.capture`
- **Deklarasi tingkat atas:** L34: class OverlayControlView(
- **Tujuan:** Bar kontrol overlay touchable yang bisa diseret dan menempel di luar ROI papan, dengan strip aksi 1-tap ringkas (Jeda, Peek, Mode, Skor, Stop) dan Score Panel yang dapat diperluas menampilkan ringkasan rekomendasi #1 live, adjuster HUD +/-, indikator kunci, mutasi permanen cepat, dan nudge ROI (header). Hanya View Android klasik (bukan Compose) agar bisa dipasang sebagai WindowManager overlay.
- **Konstanta/enum kunci:** Tidak ada konstanta publik; label chip bahasa Indonesia di badan file.
- **Alur logika utama:** render(state,config) me-rebuild isi panel dari LiveCaptureState (chips dibuat makeChipButton/makePanelChipButton, stepper HUD addStepperRow untuk langkah/skor/lawan/timer -> LiveCaptureSessionBus.adjust*). handleDragTouch menangani MotionEvent drag dan melaporkan rect jendela (setControlWindowRect) agar service mengecualikannya dari digest/self-occlusion saat kalibrasi. Panel menampilkan primaryRecommendation EvaluationResult.Recommendations, status ROI RoiTrackingStatus, indikator kunci HudLocks, dan toggle mutasi/modifier (OfficialModifierCatalog, BoosterCatalog/PerkCatalog untuk konteks). onMeasure mengukur tinggi panel sesuai isi. dp() mengonversi densitas.
- **Dependensi internal proyek:** BoosterCatalog, EvaluationResult, ModifierId, OfficialModifierCatalog, PerkCatalog, PermanentMutation, PieceColor, RoiTrackingStatus, StrategyProfileResolver (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Android SDK, Kotlin stdlib

### 5.5 ui/

#### `app/src/main/java/com/example/ui/SoloAdvisorViewModel.kt` — 1187 baris, 47957 byte
- **Package:** `com.example.ui`
- **Deklarasi tingkat atas:** L55: enum class ActiveSheet {; L65: enum class SetupStep(val stepNumber: Int, val label: String) {; L71: data class SetupWizardState(; L86: data class AdvisorUiState(; L131: class SoloAdvisorViewModel(application: Application) : AndroidViewModel(application) {
- **Tujuan:** AndroidViewModel pusat UI: memuat CalibrationStore, memelihara AdvisorUiState (mode/params/wizard/kalibrasi/liveState/sheet/preview/manual/pair), menyinkronkan config ke LiveCaptureSessionBus, mengoleksi state live, dan menjalankan analisis screenshot/manual/pair secara async di Dispatchers.Default.
- **Konstanta/enum kunci:** TAG='SoloAdvisorViewModel'; ActiveSheet NONE/GUIDE/CALIBRATION/MANUAL/PAIR/PERMISSIONS/SETTINGS; SetupStep MODE(1)/MODIFIER(2)/PAIR(3); SetupWizardState.canStartOverlay = modeConfirmed&&modifierConfirmed&&pairConfirmed&&selectedPair!=null. defaultStarterManualBoard dari fromTokens 7x7 PALETTE_6.
- **Alur logika utama:** init: load snapshot, onlineCalibrator.loadFrom, bangun initialParams dari saved LastSetupSnapshot (mode resmi default pvp_standard bila kosong), StrategyProfileResolver.resolve untuk paletteSize, PairRecommender.recommend(maxResults=3) awal, _uiState.update, syncConfigToBus; lalu dua collector viewModelScope: bus.state -> preview board/details/profile/evaluation mengikuti live (bila tidak sedang koreksi sel beku) dan reset wizard saat service baru berhenti; bus.config -> perbarui mode/kalibrasi saat service jalan. Aksi wizard (61 fungsi): selectWizardTab/setModeSearchQuery/selectOfficialMode/setMutationLabVariant/setSoloQuestSubMode/confirmModeStep/toggleWizardModifier(applyModifierToggle -> maks3+auto-swap konflik)/confirmNoModifiers/confirmModifierStep/selectWizardPair/applyLastSetupSnapshot/jumpToWizardStep/promptCompleteWizard. Aksi params: selectMode/toggleModifier/toggleMutation/updateParams/setAssistOption/updateKillSwitch. Kalibrasi: updateRoi/setAutoTrackRoi/resumeAutoTrackRoi/updatePipStrip/updateGridSize. Screenshot: loadTestScreenshot(uri)->decodeScaledBitmap(maxWidth)->runAnalysisOnBitmap(bitmap,autoLocate): AutoBoardCalibrator bila autoLocate, PipReader bila hasMoveLimit, BoardSampler.analyzeGrid, RecommendationEngineV2.evaluate, persist ROI/strip/rows/cols + syncConfigToBus. Koreksi: applyCellCorrection -> OnlineCalibrator.learnFromUserCorrection + store.update + notifyCalibrationChanged + evaluateBoardAsync. Manual: paintManualCell/evaluateManualBoard. Pair/inventory: updateInventory/setPairFilterOwned/setPairLockedBooster/refreshPairRecommendations. Persisten: export/importCalibrationToUri (ContentResolver), resetColorProfile/resetRoiAndPip/resetAllCalibration membatalkan evalJob. onCleared membatalkan job.
- **Dependensi internal proyek:** AutoBoardCalibrator, BoardSampler, BoardState, CalibrationSnapshot, CalibrationStore, CellContent, CellCoord, ColorBlindAssistOption, ColorProfileKind, EvaluationResult, EventParameters, GameMode, KillSwitchConfig, LastSetupSnapshot, LiveCaptureSessionBus, LiveCaptureState, ModeCategoryTab, ModifierId, MoveRecommendation, MoveSource, MutationLabVariant, NormalizedPipStrip, NormalizedRoi, OfficialModeCatalog, OfficialModifierCatalog, OnlineCalibrator, PairRecommendation, PairRecommender, PermanentMutation, PieceColor, PipReader, RecommendationEngineV2, SampledCellInfo, SpecialType, StrategyProfileResolver, UserInventoryProfile (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Android SDK, AndroidX, Coroutines

#### `app/src/main/java/com/example/ui/MainScreen.kt` — 901 baris, 44125 byte
- **Package:** `com.example.ui`
- **Deklarasi tingkat atas:** L73: @Composable fun MainScreen(; L74: fun MainScreen(; L297: @Composable private fun MainHeader(; L387: @Composable private fun OnboardingCard(; L463: @Composable private fun PreviewAndHudSection(; L652: @Composable private fun PrimaryActionSection(; L746: @Composable private fun RecommendationsSection(state: AdvisorUiState) {; L791: @Composable private fun RecommendationCard(rec: MoveRecommendation) {; L886: @Composable private fun StatusNoticeCard(message: String) {
- **Tujuan:** Layar utama Compose: header, dialog fair-play, kartu onboarding, wizard setup, preview+HUD, aksi utama overlay, dan daftar rekomendasi Top3/expanded.
- **Konstanta/enum kunci:** Tidak ada konstanta tingkat atas; label & tag test diambil dari R.string/Modifier.testTag di badan file.
- **Alur logika utama:** MainScreen(state,overlayGranted,notificationsGranted,callbacks...,viewModel) sebagai root Scaffold+ModalBottomSheet: memanggil MainHeader, SetupWizardCard (bila wizard expanded), PreviewAndHudSection (BoardPreviewCard + HUD locks/chips), PrimaryActionSection (tombol kontekstual: wizardReady->Mulai Overlay, running->Hentikan Overlay, plus 'Ke Game'/'Kalibrasi'/'Papan Manual'/'Inventaris' dibaca dari R.string), RecommendationsSection (RecommendationCard per MoveRecommendation: urutan swap arah, alasan efek, label Estimasi model mean/P25/P90 & jumlah sampel, penanda ESTIMATED), StatusNoticeCard untuk EvaluationResult non-rekomendasi (OutOfMoves/DeadBoard/InsufficientBoard), OnboardingCard. Sheet aktif (ActiveSheet) memetakan ke CalibrationSheetContent/PairSheetContent/PermissionsSheetContent/SettingsSheetContent/GuideSheetContent/ManualBoardPanel dalam ModalBottomSheet.
- **Dependensi internal proyek:** BoosterCatalog, EvaluationResult, GameMode, MoveRecommendation, PermanentMutation, PieceColor, R, StrategyProfileResolver (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Compose, AndroidX

#### `app/src/main/java/com/example/ui/SetupWizardCard.kt` — 991 baris, 45746 byte
- **Package:** `com.example.ui`
- **Deklarasi tingkat atas:** L61: @Composable fun SetupWizardCard(; L62: fun SetupWizardCard(; L213: @Composable private fun ConfirmedSummaryBanner(; L295: @Composable private fun WizardStepModeContent(; L522: @Composable private fun WizardStepModifierContent(; L761: @Composable private fun ColorChoiceStrip(; L801: @Composable private fun WizardStepPairContent(; L898: @Composable private fun WizardPairOptionCard(
- **Tujuan:** Wizard setup pra-pertandingan wajib 3 langkah (header): 1) Mode (47 Daily termasuk 10 Studio, 8 Solo, PvP Standar, Match Rumble), 2) Modifier (konfirmasi Tanpa Modifier atau maks 3 dari 31 modifier resmi + input kontekstual), 3) Booster & 2 Perk (pilih 1 dari Top-3 rekomendasi booster berbeda).
- **Konstanta/enum kunci:** Wizard mengunci gerbang overlay: ViewModel.SetupWizardState.canStartOverlay harus true (3 langkah terkonfirmasi).
- **Alur logika utama:** SetupWizardCard(state wizard, callbacks dari ViewModel): WizardStepModeContent dengan tab ModeCategoryTab + pencarian teks (OfficialModeCatalog.filterForTab), WizardStepModifierContent dengan chip OfficialModifierCatalog + input kontekstual per ContextualInputKind (mis. hotColor via ColorChoiceStrip, extraMoveMinMatch stepper, MutationLabVariant untuk mode Mutation Lab), WizardStepPairContent + WizardPairOptionCard menampilkan PairRecommendation (booster/perk/alasan/peringatan ekonomi). ConfirmedSummaryBanner merangkum pilihan terkonfirmasi. Tombol konfirmasi per langkah memanggil confirmModeStep/confirmNoModifiers|confirmModifierStep/selectWizardPair di ViewModel; promptCompleteWizard mengarahkan pengguna ke langkah belum selesai dari tombol utama Overlay.
- **Dependensi internal proyek:** ContextualInputKind, ModeCategoryTab, ModifierId, MutationLabVariant, OfficialModeCatalog, OfficialModeEntry, OfficialModifierCatalog, PairRecommendation, PermanentMutation, PieceColor, StrategyProfileResolver (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Compose, AndroidX

#### `app/src/main/java/com/example/ui/BoardPreviewCard.kt` — 310 baris, 14343 byte
- **Package:** `com.example.ui`
- **Deklarasi tingkat atas:** L56: @Composable fun BoardPreviewCard(; L57: fun BoardPreviewCard(; L287: @Composable private fun ColorPickChip(
- **Tujuan:** Pratinjau papan snapshot interaktif: simbol ubin aman-buta-warna, border keyakinan (sel < ambang berbingkai oranye), sel langkah #1 tersorot, dan dialog tap-to-correct sel beku (header).
- **Konstanta/enum kunci:** Ambang bingkai oranye selaras MIN_RECOMMENDATION_CONFIDENCE engine (0,72f).
- **Alur logika utama:** @Composable BoardPreviewCard(board,details,profile,evaluation,selectedFreezeCoord,onSelectCell,onCorrectColor,...): grid sel memakai PieceColor.previewArgb(profile==ASSIST) + simbol huruf PieceColor.symbol; confidence dari SampledCellInfo/CellContent ditampilkan sebagai border oranye bila < ambang tampilan (ambang yang sama dirujuk engine untuk flag low-confidence); sel swap primaryRecommendation diberi penanda arah. Ketuk sel membuka AlertDialog pemilih ColorPickChip -> onCorrectColor(coord,color) yang di ViewModel memicu OnlineCalibrator.learnFromUserCorrection. Tombol 'Muat Contoh Papan' (R.string.action_load_demo) memanggil loadSampleBoardDemo.
- **Dependensi internal proyek:** BoardState, CellContent, CellCoord, ColorProfileKind, MoveRecommendation, PieceColor, R, SampledCellInfo (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Compose, AndroidX

#### `app/src/main/java/com/example/ui/ManualBoardPanel.kt` — 280 baris, 11721 byte
- **Package:** `com.example.ui`
- **Deklarasi tingkat atas:** L47: @Composable fun ManualBoardPanel(; L48: fun ManualBoardPanel(; L241: @Composable fun CompactStepper(; L242: fun CompactStepper(
- **Tujuan:** Editor papan manual interaktif dengan palet Normal/Color Blind Assist aktif, simbol huruf berbeda, dan pemilih brush special (header).
- **Konstanta/enum kunci:** CompactStepper adalah @Composable publik kedua di file ini.
- **Alur logika utama:** @Composable ManualBoardPanel(manualBoard,brushColor,brushSpecial,assistOption,onPaintCell,onBrushColor,onBrushSpecial,onCompute): grid 7x7 (ukuran dari board.rows/cols) dapat diklik untuk paintManualCell di ViewModel; baris brush warna PieceColor + brush SpecialType (termasuk null=tanpa special); CompactStepper untuk stepper kecil (baris/kolom manual); tombol R.string.action_compute_top5 -> evaluateManualBoard(), R.string.action_cancel menutup sheet. Simbol sel dari PieceColor.symbol/SpecialType.shortCode agar tetap terbaca tanpa warna.
- **Dependensi internal proyek:** CellContent, CellCoord, ColorProfileKind, PieceColor, R, SpecialType (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Compose, AndroidX

#### `app/src/main/java/com/example/ui/Sheets.kt` — 916 baris, 41306 byte
- **Package:** `com.example.ui`
- **Deklarasi tingkat atas:** L67: @Composable fun CalibrationSheetContent(; L68: fun CalibrationSheetContent(; L470: @Composable fun PairSheetContent(; L471: fun PairSheetContent(; L686: @Composable fun PermissionsSheetContent(; L687: fun PermissionsSheetContent(; L778: @Composable private fun PermissionRow(; L815: @Composable fun SettingsSheetContent(; L816: fun SettingsSheetContent(; L906: @Composable private fun KillSwitchRow(title: String, checked: Boolean, onToggle: () -> Unit) {
- **Tujuan:** Kumpulan isi bottom-sheet: CalibrationSheetContent (kalibrasi ROI/pip manual manual, uji screenshot, reset, ekspor/impor JSON), PairSheetContent (inventaris & daftar PairRecommendation), PermissionsSheetContent (dialog fair-play + baris izin overlay/notifikasi/tangkap layar), SettingsSheetContent (assist, kill-switch, grid kalibrasi overlay, posisi bar kontrol, reset).
- **Konstanta/enum kunci:** Empat @Composable publik: CalibrationSheetContent, PairSheetContent, PermissionsSheetContent, SettingsSheetContent (+ privat PermissionRow/KillSwitchRow).
- **Alur logika utama:** CalibrationSheetContent menggambar demo ROI draggable/corner-resizable via Canvas+detectDragGestures dari NormalizedRoi, tombol R.string.action_test_screenshot/action_export_backup/action_import_backup, dan aksi reset ViewModel; PairSheetContent menampilkan daftar PairRecommendation + filter 'Milikku' (setPairFilterOwned) + kunci booster (setPairLockedBooster); PermissionsSheetContent PermissionRow untuk tiap izin dengan status granted dari MainActivity; SettingsSheetContent KillSwitchRow untuk enam flag KillSwitchConfig + tombol R.string.action_reset_control_pos/action_reset_confirm. Semua membaca/menulis lewat SoloAdvisorViewModel.
- **Dependensi internal proyek:** BoosterCatalog, BoosterTier, ColorBlindAssistOption, ColorProfileKind, NormalizedRoi, PerkCatalog, R (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Android SDK, Compose, AndroidX, Kotlin stdlib

#### `app/src/main/java/com/example/ui/GuideSheet.kt` — 369 baris, 16625 byte
- **Package:** `com.example.ui`
- **Deklarasi tingkat atas:** L58: @Composable fun GuideSheetContent(; L59: fun GuideSheetContent(; L158: @Composable private fun GuidePagePermissions(overlayGranted: Boolean, onOpenPermissions: () -> Unit) {; L197: @Composable private fun GuidePageCalibrationDemo(; L324: @Composable private fun GuidePageOverlayControls() {; L336: @Composable private fun GuidePageModePairAndFaq(onOpenPair: () -> Unit) {; L353: @Composable private fun GuideCard(title: String, body: String) {
- **Tujuan:** Panduan visual interaktif 4 halaman (header): Izin, Kalibrasi Papan/Pip (demo papan draggable + corner-resizable), Simbol/Kontrol Overlay dalam game, Mode/Pair & FAQ/troubleshooting.
- **Konstanta/enum kunci:** 4 halaman; indeks halaman di-clamp 0..3 oleh ViewModel.openGuide.
- **Alur logika utama:** GuideSheetContent(page,onPageChange,onOpenPermissions,onOpenPair,...): GuidePagePermissions(overlayGranted,onOpenPermissions), GuidePageCalibrationDemo dengan Canvas demo NormalizedRoi yang bisa diseret sudutnya (detectDragGestures, hypot untuk jarak sentuh), GuidePageOverlayControls menjelaskan simbol OverlayMarkerView (panah, diamond kombo, LAST!) dan chip OverlayControlView, GuidePageModePairAndFaq + GuideCard generik. Halaman dipilih dari AdvisorUiState.guidePage (0..3, di-clamp openGuide).
- **Dependensi internal proyek:** NormalizedRoi, PieceColor (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Compose, AndroidX, Kotlin stdlib

### 5.5b ui/theme/

#### `app/src/main/java/com/example/ui/theme/Color.kt` — 19 baris, 561 byte
- **Package:** `com.example.ui.theme`
- **Deklarasi tingkat atas:** L8: val ObsidianBg = Color(0xFF0E1116); L9: val TacticalSurface = Color(0xFF171C24); L10: val TacticalElevated = Color(0xFF212834); L11: val TacticalBorder = Color(0xFF2E3746); L13: val ElectricCyan = Color(0xFF38BDF8); L14: val ElectricCyanDark = Color(0xFF0284C7); L15: val WarmAmber = Color(0xFFFBBF24); L16: val VividOrange = Color(0xFFFB923C); L17: val ChalkWhite = Color(0xFFF1F5F9); L18: val MutedSlate = Color(0xFF94A3B8); L19: val DarkInk = Color(0xFF0E1116)
- **Tujuan:** Palet gelap kontras-tinggi taktis tanpa semantik status merah/hijau (header): warna latar/surface/border/aksen yang dipakai seluruh Compose theme.
- **Konstanta/enum kunci:** Lihat daftar val di atas; ElectricCyan adalah aksen utama yang sama dengan outline overlay.
- **Alur logika utama:** Sebelas val Color(0xFF...) tingkat atas: ObsidianBg #0E1116, TacticalSurface #171C24, TacticalElevated #212834, TacticalBorder #2E3746, ElectricCyan #38BDF8, ElectricCyanDark #0284C7, WarmAmber #FBBF24, VividOrange #FB923C, ChalkWhite #F1F5F9, MutedSlate #94A3B8, DarkInk #0E1116. Nilai sama dengan colors.xml values (obsidian_bg dst) untuk resource non-Compose.
- **Dependensi eksternal menonjol:** Compose, AndroidX

#### `app/src/main/java/com/example/ui/theme/Theme.kt` — 49 baris, 1393 byte
- **Package:** `com.example.ui.theme`
- **Deklarasi tingkat atas:** L39: @Composable fun MatchMastersAdvisorTheme(; L40: fun MatchMastersAdvisorTheme(
- **Tujuan:** Tema Material3 gelap aplikasi: darkColorScheme dari palet Color.kt + bentuk RoundedCornerShape besaran tetap, membungkus konten Compose dari MainActivity.
- **Konstanta/enum kunci:** Shapes memakai RoundedCornerShape dp tetap (lampiran).
- **Alur logika utama:** @Composable MatchMastersAdvisorTheme(content) { MaterialTheme(colorScheme=darkColorScheme(... dari ObsidianBg.., primary=ElectricCyan, secondary=WarmAmber ...), typography=AdvisorTypography, shapes=Shapes(...), content) } — field persis colorScheme di lampiran. Dipakai tepat sekali di MainActivity.setContent.
- **Dependensi eksternal menonjol:** Compose, AndroidX

#### `app/src/main/java/com/example/ui/theme/Type.kt` — 93 baris, 2668 byte
- **Package:** `com.example.ui.theme`
- **Deklarasi tingkat atas:** L11: val SpaceGrotesk = FontFamily(; L17: val PlusJakartaSans = FontFamily(; L23: val JetBrainsMono = FontFamily(; L29: val AdvisorTypography = Typography(
- **Tujuan:** Tipografi Compose: tiga FontFamily dari font bundled di res/font (SpaceGrotesk untuk display/headline, PlusJakartaSans untuk body, JetBrainsMono untuk mono/angka) membentuk AdvisorTypography.
- **Konstanta/enum kunci:** Empat val tingkat atas: SpaceGrotesk, PlusJakartaSans, JetBrainsMono, AdvisorTypography.
- **Alur logika utama:** SpaceGrotesk=Font(R.font.space_grotesk Bold/SemiBold/Medium); PlusJakartaSans=Font(R.font.plus_jakarta_sans Normal/Medium/SemiBold); JetBrainsMono=Font(R.font.jetbrains_mono Normal/Medium/Bold). AdvisorTypography adalah Typography Material3 yang memetakan slot display/headline/title/body/label ke family & ukuran sp tersebut (detail per slot di lampiran). Font ibm_plex_sans.ttf ikut di res/font tetapi tidak direferensikan Type.kt (inventaris §7).
- **Dependensi internal proyek:** R (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Compose, AndroidX

### 5.6 MainActivity.kt (akar package com.example)

#### `app/src/main/java/com/example/MainActivity.kt` — 182 baris, 6583 byte
- **Package:** `com.example`
- **Deklarasi tingkat atas:** L29: class MainActivity : ComponentActivity() {
- **Tujuan:** Titik masuk aplikasi (`ComponentActivity`): memasang Compose, memegang `SoloAdvisorViewModel` via `by viewModels()`, dan menjadi pemilik semua launcher aktivitas (izin overlay, izin notifikasi, MediaProjection, Photo Picker, SAF ekspor/impor JSON).
- **Konstanta/enum kunci:** overlayGranted/notificationsGranted sebagai mutableState Compose di Activity; refreshPermissions membaca Settings.canDrawOverlays dan (API>=TIRAMISU) POST_NOTIFICATIONS.
- **Alur logika utama:** onCreate: enableEdgeToEdge + refreshPermissions lalu setContent MatchMastersAdvisorTheme { MainScreen(...) } dengan state dari viewModel.uiState.collectAsStateWithLifecycle(). requestStartOverlayFlow(): bila wizard belum lengkap -> viewModel.promptCompleteWizard(); bila overlay belum diizinkan -> buka sheet PERMISSIONS; selain itu launch createScreenCaptureIntent(). Hasil MediaProjection sukses: LiveCaptureSessionBus.lockWizardBaseline(mode,params) + stageOneTimeConsent(resultCode,data) lalu ContextCompat.startForegroundService(LiveCaptureService). stopOverlayService mengirim intent ACTION_STOP. moveTaskToGameOrBackground mencoba launch intent paket com.funtomic.matchmasters, gagal -> moveTaskToBack(true). Photo Picker (PickVisualMedia ImageOnly) -> viewModel.loadTestScreenshot(uri) + openSheet(CALIBRATION). Ekspor SAF CreateDocument('application/json') -> exportCalibrationToUri; impor OpenDocument -> importCalibrationFromUri.
- **Dependensi internal proyek:** ActiveSheet, LiveCaptureService, LiveCaptureSessionBus, MainScreen, MatchMastersAdvisorTheme, SoloAdvisorViewModel (dari import `com.example.*`)
- **Dependensi eksternal menonjol:** Android SDK, Compose, AndroidX

### 5.7 Tes (unit di `app/src/test`, instrumentasi di `app/src/androidTest`)

#### `app/src/test/java/com/example/AutoBoardTrackingTest.kt` — 294 baris, 13217 byte
- **Package:** `com.example`; kelas tes: `AutoBoardTrackingTest`; jumlah `@Test`: **10**
- **Metode tes:** `detectsBoardAccuratelyDespiteBrightHudAndAvatars`, `rejectsHorizontalRainbowBanner`, `detectsDarkThemedBoardWithWhiteEdgeTiles`, `ignoresSelfOcclusionMaskOverCorner`, `trackerFollowsBoardShiftAndHoldsDuringBriefPopupThenClearsInLobby`, `trackerAntiPingPongResistsLowerScoreCompetingCandidateDuringCooldown`, `extremeAndNanInputsDoNotCrash`, `calibrationCodecRoundTripsAutoTrackAndResolutionProfiles`, `hudOcrParserReadsTimeLeftWithoutLeakingIntoMoves`, `realMatchMastersScreenshotDetectsExactLatticePipsAndColors`
- **Cakupan:** AutoBoardCalibrator (lattice periodik vs banner rainbow horizontal, papan tema gelap tepi putih, mask oklusi-diri di sudut), RoiTracker (ikuti geser papan, HOLD saat popup singkat lalu clear di lobi, anti-ping-pong saat cooldown), input ekstrem/NaN tidak crash, round-trip CalibrationJsonCodec untuk autoTrack+profil resolusi, HudOcrParser membaca 'Time Left' tanpa bocor ke moves, dan satu tes screenshot asli yang mendeteksi lattice/pip/warna eksak (data sintetis digambar paintBoard/fillRect di dalam tes).
- **Dependensi internal proyek:** AutoBoardCalibrator, CalibrationJsonCodec, CalibrationResult, CalibrationSnapshot, NormalizedRoi, RoiTracker, RoiTrackingStatus
- **Dependensi eksternal menonjol:** Kotlin stdlib, JUnit

#### `app/src/test/java/com/example/CatalogAndPairRecommenderTest.kt` — 95 baris, 3722 byte
- **Package:** `com.example`; kelas tes: `CatalogAndPairRecommenderTest`; jumlah `@Test`: **5**
- **Metode tes:** `boosterCatalogHasExactly40BoostersWithValidTierCounts`, `perkCatalogHas14UniquePerksIncludingMiniBandit`, `pairRecommenderTop3EnforcesDistinctBoosters`, `economyWarningAppearsWithoutShieldOnHighStakes`, `trophyGatingRestrictsPerksWhenFilteredByInventory`
- **Cakupan:** BoosterCatalog tepat 40 dengan hitungan tier valid, PerkCatalog 14 unik termasuk mini_bandit, PairRecommender Top-3 booster berbeda, peringatan ekonomi muncul tanpa shield pada stakes tinggi, dan gating trofi perk saat filter inventaris aktif.
- **Dependensi internal proyek:** BoosterCatalog, BoosterTier, EventParameters, GameMode, ModifierId, PairRecommender, PerkCatalog, UserInventoryProfile
- **Dependensi eksternal menonjol:** JUnit

#### `app/src/test/java/com/example/EngineV2Test.kt` — 256 baris, 9060 byte
- **Package:** `com.example`; kelas tes: `EngineV2Test`; jumlah `@Test`: **9**
- **Metode tes:** `zeroMovesReturnsOutOfMovesInsteadOfFakeSwap`, `deadBoardReturnsDeadBoardWithoutFakeSwap`, `anyMoveAllowsNonMatchingSwapOnDeadBoard`, `lastMovePrefersExtraMoveOverOrdinaryMatch3`, `cacheHitReScoresContextChangesQuickly`, `uncertainBoardEvidenceIsFlaggedAndConfidenceChangesMissCache`, `crnMonteCarloIsStrictlyDeterministic`, `expiredMonteCarloDeadlineDoesNotReportUnfinishedSamples`, `dirichletSmoothingNeverProducesZeroWeight`
- **Cakupan:** RecommendationEngineV2: moves=0 -> OutOfMoves (bukan swap palsu), papan buntu -> DeadBoard, Any Move mengizinkan swap non-matching di papan buntu, langkah terakhir memprioritaskan extra move di atas match-3 biasa, cache hit me-rescore perubahan konteks dengan cepat, papan tak yakin ditandai & perubahan confidence melewatkan cache, Monte Carlo CRN deterministik ketat, deadline MC kedaluwarsa tidak melaporkan sampel belum selesai, smoothing Dirichlet tidak pernah berbobot nol.
- **Dependensi internal proyek:** BoardState, CellCoord, EvaluationResult, EventParameters, GameMode, KillSwitchConfig, ModifierId, MonteCarloRefill, PieceColor, RecommendationEngineV2, RefillDistribution, SwapPair, ThermalLevel
- **Dependensi eksternal menonjol:** JUnit

#### `app/src/test/java/com/example/MatchAndCascadeTest.kt` — 220 baris, 8216 byte
- **Package:** `com.example`; kelas tes: `MatchAndCascadeTest`; jumlah `@Test`: **7**
- **Metode tes:** `detectsFiveInARowAsLightningAtMovedCell`, `detectsTShapeAsBombWithoutDoubleCounting`, `detectsSquareMatchAsCrosshairWhenModifierActive`, `bfsChainPropagationHandlesAdjacentSpecialsWithoutLooping`, `repeatedRefillCascadeIsCappedAtEightEvenWhenCallerRequestsMore`, `historicalDepthsAndEightWaveEngineCompareOnSameBoardAndRefillSeed`, `antiGravityAndScoreRallyCapWorkProperly`
- **Cakupan:** MatchDetector (lima-sebaris->Lightning di sel bergerak, bentuk T->Bomb tanpa hitung ganda, square->Crosshair bila modifier aktif) dan CascadeSimulator (propagasi rantai BFS special berdekatan tanpa loop, cascade refill berulang dibatasi 8 walau pemanggil meminta lebih, kedalaman historis 2 vs 8 gelombang pada papan+seed refill yang sama — sumber engine-comparison.txt, anti-gravity dan cap Score Rally).
- **Dependensi internal proyek:** BoardState, CascadeSimulator, CellContent, CellCoord, EventParameters, GameMode, MatchDetector, ModifierId, PieceColor, SpecialType, SwapPair
- **Dependensi eksternal menonjol:** Java stdlib, JUnit

#### `app/src/test/java/com/example/OfficialCatalogWizardAndStrategyTest.kt` — 456 baris, 17701 byte
- **Package:** `com.example`; kelas tes: `OfficialCatalogWizardAndStrategyTest`; jumlah `@Test`: **10**
- **Metode tes:** `officialCatalogMatchesExactCandivoreCounts`, `modifierToggleEnforcesMaxThreeAndConflictAutoSwaps`, `strategyProfileResolverTranslatesSpecialModePhysics`, `arcadeManClearsRowAndSpecialORamaCreatesSpecialOnMatch`, `floorIsLavaExplodesSecondHitAndExtraMovesHonorsCustomX`, `merge2DetectsSize2PairOnlyWhenTouchingSwappedCells`, `colorCrushClearsNonEnergyAndPreservesBlue`, `timingAdvisorAndBoosterCostFollowSuperSprintAndLimitedActivations`, `modifierRegistryDifferentiatesVerticalRushAndMatchAndHatch`, `pairRecommenderAdaptsTop3PerOfficialModeAndWizardGateRequiresAllThreeSteps`
- **Cakupan:** Hitungan katalog resmi Candivore eksak, toggle modifier menegakkan maks. 3 + auto-swap konflik, StrategyProfileResolver menerjemahkan fisika mode khusus, fisika per-modifier (Arcade Man membersihkan baris, Special O Rama membuat special on-match, Floor Is Lava ledakan hit kedua, Extra Moves X kustom, Merge 2 hanya pair size-2 menyentuh sel swap, Color Crush menghapus non-energy & menjaga biru), TimingAdvisor + biaya booster mengikuti Super Sprint & Limited Activations, ModifierRegistry membedakan Vertical Rush vs Match and Hatch, dan PairRecommender Top-3 per mode resmi + gerbang wizard mewajibkan ketiga langkah (termasuk LiveCaptureSessionBus).
- **Dependensi internal proyek:** BoardState, BoosterCatalog, CalibrationSnapshot, CascadeSimulator, CellContent, CellCoord, EventParameters, GameMode, LastSetupSnapshot, LiveCaptureSessionBus, MatchDetector, ModifierId, ModifierRegistry, MoveZone, MutationLabVariant, OfficialModeCatalog, OfficialModifierCatalog, PairRecommender, PieceColor, RiskProfile, SetupStep, SetupWizardState, StrategyProfileResolver, SwapPair, TimingAdvisor, UserInventoryProfile
- **Dependensi eksternal menonjol:** JUnit

#### `app/src/test/java/com/example/VisionAndHudTest.kt` — 217 baris, 9750 byte
- **Package:** `com.example`; kelas tes: `VisionAndHudTest`; jumlah `@Test`: **10**
- **Metode tes:** `staleOrStoppedCaptureEvaluationIsRejected`, `hsvClassifierHandlesDualProfilesAndWhite`, `onlineCalibratorCapsDriftAndIsolatesProfiles`, `pipStabilityTrackerHandlesAntiFlickerAndUpwardReset`, `pipReaderReadsSynthesizedGoldStrip`, `hudOcrParserSupportsMultiLocaleAndLocks`, `calibrationJsonCodecRoundTripsCleanly`, `colorBlindAssistWithSymbolStillRecognizesBaseColor`, `boardStabilityTrackerShimmerTolerant`, `instantScanTriggersImmediateRecalc`
- **Cakupan:** isCaptureEvaluationCurrent menolak evaluasi usang/berhenti, HsvClassifier dual-profil + putih, OnlineCalibrator membatasi drift & mengisolasi profil, PipStabilityTracker anti-flicker + reset ke atas, PipReader membaca strip emas sintetis, HudOcrParser multi-locale + locks, CalibrationJsonCodec round-trip bersih, Color Blind Assist bersimbol tetap mengenali warna dasar, BoardStabilityTracker toleran shimmer, dan forceInstantScan memicu kalkulasi ulang segera.
- **Dependensi internal proyek:** BoardStabilityTracker, BoardState, CalibrationJsonCodec, CalibrationSnapshot, CellContent, ColorBlindAssistOption, ColorProfileKind, HsvClassifier, HsvColor, HudLocks, HudOcrParser, HudOcrSmoother, LiveCaptureSessionBus, NormalizedPipStrip, NormalizedRoi, OnlineCalibrator, PieceColor, PipReader, PipReading, PipStabilityTracker, UserInventoryProfile, isCaptureEvaluationCurrent
- **Dependensi eksternal menonjol:** JUnit

#### `app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt` — 22 baris, 643 byte
- **Package:** `com.example`; kelas tes: `ExampleInstrumentedTest`; jumlah `@Test`: **1**
- **Metode tes:** `useAppContext`
- **Cakupan:** Tes instrumentasi default Android Studio: memastikan InstrumentationRegistry menargetkan package aplikasi yang benar (useAppContext). Satu-satunya tes androidTest; tidak menguji logika Advisor.
- **Dependensi eksternal menonjol:** AndroidX, JUnit, AndroidX Test

## 6. Peta arsitektur & alur data (berdasarkan kode sebenarnya)


```
MainActivity (LAUNCHER, izin+launcher MediaProjection/PhotoPicker/SAF)
  └─ SoloAdvisorViewModel (AndroidViewModel, AdvisorUiState)
       ├─ CalibrationStore (SharedPreferences JSON, §5 model)
       ├─ PairRecommender / StrategyProfileResolver / RecommendationEngineV2  (jalur screenshot & manual)
       └─ LiveCaptureSessionBus  <── StateFlow config/state + consent token ──┐
LiveCaptureService (foregroundServiceType=mediaProjection)                       │
  ├─ MediaProjection.Callback -> VirtualDisplay tunggal + ImageReader           │
  ├─ processFrame(): digest/dark-check -> AutoBoardCalibrator -> RoiTracker     │
  │     -> PipReader+PipStabilityTracker (prioritas moves)                      │
  │     -> HudOcrReader(ML Kit) -> HudOcrParser -> HudOcrSmoother (1300ms)      │
  │     -> BoardSampler.analyzeGrid (HsvClassifier+OnlineCalibrator+SpecialDetector)
  │     -> BoardStabilityTracker -> RecommendationEngineV2.evaluate            │
  │          └─ MatchDetector + CascadeSimulator + MonteCarloRefill(CRN)        │
  │             + ModifierRegistry + StrategyProfileResolver (engine)           │
  ├─ OverlayMarkerView (panah/diamond/pip/ring LAST!, non-touch)  <── render(state,config)
  └─ OverlayControlView (bar sentuh: pause/peek/mode/skor/stop, stepper HUD)──▶ SessionBus aksi
Hasil terbit HANYA via updateStateIfCurrentCaptureEvaluation (signature papan harus masih sama).
```

- **Titik masuk:** `MainActivity.onCreate` (§5.6) — tidak ada entry point lain; satu Activity, semua layar adalah Compose sheet di dalam `MainScreen`.
- **ViewModel:** `SoloAdvisorViewModel` (§5.5) adalah pemilik state UI dan satu-satunya penghubung UI<->bus<->store; ia mengoleksi `LiveCaptureSessionBus.state/config` dan memantulkannya ke `AdvisorUiState` (preview mengikuti board live kecuali saat pengguna sedang mengoreksi sel beku).
- **SessionBus/Service:** `LiveCaptureSessionBus` (object singleton, StateFlow) memegang config/state/consent; `LiveCaptureService` mengonsumsi consent sekali pakai, menjalankan loop frame, dan menerbitkan hasil hanya bila evaluasi masih mutakhir (`isCaptureEvaluationCurrent`). Perubahan setup dari overlay dibandingkan dengan `lockWizardBaseline` hash agar wizard UI tahu setup berubah.
- **Pipeline vision (urutan nyata di `processFrame`):** (1) bitmap>=120px -> pixel array + luma/digest (rect overlay sendiri dikecualikan); (2) bila dark -> BLOCKED_SECURE; (3) `AutoBoardCalibrator.calibrate` throttled termal -> `RoiTracker.observe` (persist bila LOCKED & bergerak berarti); (4) `StrategyProfileResolver.resolve` -> `PipReader.autoLocateStrip/readStrip`+`PipStabilityTracker` bila mode ber-batas langkah; (5) OCR ML Kit throttled 1300 ms -> `HudOcrParser`+`HudOcrSmoother`, prioritas movesRemaining: kunci manual > pip > OCR > nilai sebelumnya; (6) `BoardSampler.analyzeGrid` (HSV dua profil, `OnlineCalibrator` prototipe, `SpecialDetector` bila kill-switch aktif); (7) `BoardStabilityTracker.observeFrame` menahan frame animasi/lobi; (8) belajar online throttled >=10 s pada confidence>=0.93f, persist ke `CalibrationStore`. Jalur screenshot di ViewModel (`runAnalysisOnBitmap`) memakai potongan pipeline yang sama tanpa OCR/service.
- **Engine:** `RecommendationEngineV2.evaluate` membangun kandidat swap dengan `MatchDetector`+`CascadeSimulator` (BFS special, depth<=8), menilai refill dengan `MonteCarloRefill` CRN/Dirichlet sesuai `ThermalLevel`, menyesuaikan konteks dengan `ModifierRegistry`+`StrategyProfileResolver`+`UtilityWeights`, lalu mengurutkan dengan comparator sadar tier/risiko/keyakinan. `PairRecommender` dan `TimingAdvisor` melayani konteks pra-pasang (wizard & chip timing), bukan jalur frame live.
- **Overlay:** `OverlayMarkerView` menggambar rekomendasi (#1 panah ▶ / kombo ◆); `OverlayControlView` adalah satu-satunya permukaan sentuh overlay dan menulis kembali ke SessionBus (adjust*). Keduanya di-render ulang dari `combine(state,config).collectLatest` di service, dan posisi controlView dibatasi tetap di layar.
- **Penyimpanan kalibrasi:** `CalibrationStore` menyimpan satu JSON di SharedPreferences (`match_masters_advisor_cal_v1`/`snapshot_json`, versi 2) berisi ROI(+profil per resolusi), pipStrip, posisi kontrol, assist, ukuran papan, prototipe HSV normal/assist, distribusi refill normal/assist, inventaris, killSwitch, flag fair-play/onboarding, autoTrack, dan LastSetupSnapshot. Ekspor/impor JSON lewat SAF di MainActivity->ViewModel->codec yang sama. Tidak ada Room, tidak ada jaringan.
- **Jalur manual:** `ManualBoardPanel` -> `paintManualCell` -> `evaluateManualBoard` -> `evaluateBoardAsync` (engine yang sama, tanpa vision). Jalur koreksi screenshot: `BoardPreviewCard` tap -> `applyCellCorrection` -> `OnlineCalibrator.learnFromUserCorrection` + persist prototipe + re-evaluasi.

## 7. Resource

### 7.1 Drawable XML

- `res/drawable/ic_launcher_background.xml` (183 byte): `<shape>` persegi solid `#101519`.
- `res/drawable/ic_launcher_foreground.xml` (299 byte): `<layer-list>` 66dp×66dp menempatkan `@drawable/solo_advisor_icon_1798542246559` (JPG) di tengah — inilah satu-satunya referensi kode ke gambar JPG tersebut.

### 7.2 Mipmap launcher

- `res/mipmap-anydpi-v26/ic_launcher.xml` dan `ic_launcher_round.xml` (masing-masing 344 byte): adaptive-icon dengan background=foreground drawable di atas dan monochrome=foreground yang sama.
- PNG per densitas (10 file, ukuran di §2): hdpi 11.331/11.704, mdpi 9.314/9.574, xhdpi 13.734/14.217, xxhdpi 20.422/20.833, xxxhdpi (round) 29.955 / (normal) 30.472 byte. Manifest menunjuk `@mipmap/ic_launcher` & `@mipmap/ic_launcher_round`.

### 7.3 Font (nama + ukuran; biner tidak dibaca isinya)

- `ibm_plex_sans.ttf` — 56724 byte
- `jetbrains_mono.ttf` — 57404 byte
- `plus_jakarta_sans.ttf` — 29468 byte
- `space_grotesk.ttf` — 31964 byte

Pemakaian (Type.kt): space_grotesk (Bold/SemiBold/Medium), plus_jakarta_sans (Normal/Medium/SemiBold), jetbrains_mono (Normal/Medium/Bold) direferensikan sebagai `R.font.*`. `ibm_plex_sans.ttf` (56.724 byte) adalah satu-satunya font yang **tidak** direferensikan kode Kotlin mana pun (pencarian `R.font.ibm_plex_sans` kosong).

### 7.4 Gambar JPG/PNG (inventaris saja)

- `res/drawable/solo_advisor_icon_1798542246559.jpg` — 313.098 byte, peran: gambar foreground layer-list launcher (§7.1).
- 10× `res/mipmap-*/ic_launcher*.png` — peran: ikon launcher legacy per densitas (§7.2). Isi piksel tidak dianalisis.

### 7.5 `values/strings.xml` — semua key + isi (53 string)

| Key | Isi |
|---|---|
| app_name | Match Masters Advisor |
| app_tagline | Pendamping baca-saja untuk Solo, PvP Harian, dan Format Khusus |
| cd_app_logo | Ikon Match Masters Advisor |
| cd_permissions_icon | Izin dan risiko fair-play |
| cd_settings_icon | Pengaturan lanjutan |
| cd_close_sheet | Tutup panel |
| cd_board_preview | Pratinjau papan terakhir |
| cd_toggle_lock | Kunci nilai manual |
| cd_increment_value | Tambah nilai |
| cd_decrement_value | Kurangi nilai |
| cd_peek_overlay | Sembunyikan sementara penanda overlay |
| cd_drag_control | Geser posisi kontrol overlay |
| cd_pick_screenshot | Uji screenshot dari galeri |
| action_start_overlay | Mulai Overlay |
| action_start_overlay_locked | Mulai Overlay (Terkunci) |
| wizard_locked_banner | Lengkapi Wizard (%1$s) sebelum Mulai Overlay |
| action_complete_wizard | Lengkapi |
| action_stop_overlay | Hentikan Overlay |
| action_calibrate | Kalibrasi |
| action_manual | Papan Manual |
| action_pair | Inventaris |
| action_test_screenshot | Uji Screenshot |
| action_export_backup | Ekspor JSON |
| action_import_backup | Impor JSON |
| action_release_all_locks | Lepas Semua Kunci |
| action_apply_and_learn | Terapkan & Latih |
| action_cancel | Batal |
| action_understand | Saya Mengerti |
| action_compute_top5 | Hitung Top 5 |
| action_reset_confirm | Reset Kalibrasi |
| fair_play_title | Pemberitahuan Fair-Play |
| fair_play_body | Match Masters Advisor hanya membaca layar (MediaProjection & Photo Picker). Tidak ada auto-tap, tidak ada pembacaan memori game, tidak ada AccessibilityService, dan tidak ada izin INTERNET. Kebijakan Candivore melarang perangkat lunak pihak ketiga yang memanipulasi gameplay; penggunaan tetap menjadi keputusan Anda, terutama pada mode PvP. |
| status_waiting_board | Menunggu papan terbuka… |
| status_waiting_turn | Menunggu giliran pemain… |
| status_game_over | 0 langkah — Game Over |
| status_dead_board | Papan buntu — gabung special atau pakai Shuffle |
| status_flag_secure | Tangkapan gelap/diblokir (FLAG_SECURE). Gunakan Manual atau Uji Screenshot. |
| msg_no_recommendations | Belum ada rekomendasi. Mulai Overlay, uji 1 screenshot, atau buka panel Manual. |
| msg_pair_ideal_default | Inventaris belum diatur — menampilkan pasangan ideal terbaik. |
| msg_backup_exported | Cadangan kalibrasi JSON berhasil diekspor. |
| msg_backup_imported | Cadangan kalibrasi JSON berhasil dipulihkan. |
| msg_backup_failed | Gagal memproses file cadangan JSON. |
| msg_reset_done | Kalibrasi berhasil direset ke nilai bawaan. |
| notification_channel_name | Tangkapan Layar Aktif |
| notification_title | Match Masters Advisor aktif |
| notification_text | Membaca papan secara lokal (baca-saja). |
| btn_stop_overlay | Stop |
| action_open_guide | Panduan Visual |
| action_load_demo | Muat Contoh Papan |
| action_go_to_game | Ke Game |
| action_reset_control_pos | Reset Posisi Bar Melayang |
| msg_demo_loaded | Contoh papan 7×7 dimuat. Ketuk sel manapun untuk latihan koreksi. |
| msg_control_pos_reset | Posisi bar kontrol melayang dikembalikan ke kanan atas. |

### 7.6 `values/colors.xml` dan `values/themes.xml`

- colors.xml (441 byte): obsidian_bg `#0E1116`, surface_base `#171C24`, surface_elevated `#212834`, accent_cyan `#38BDF8`, accent_amber `#FBBF24`, accent_orange `#FB923C`, text_primary `#F1F5F9`, text_muted `#94A3B8` — selaras palet Compose di `ui/theme/Color.kt`.
- themes.xml (381 byte): satu style `Theme.MyApplication` parent `android:Theme.Material.NoActionBar`, windowBackground `#0E1116`, statusBarColor & navigationBarColor transparan. Dipakai Manifest untuk activity & application.

### 7.7 `res/xml/` backup rules

- `backup_rules.xml` (479 byte): `<full-backup-content>` kosong (include/exclude masih komentar contoh) — namun Manifest `fullBackupContent` menunjuk ke file ini.
- `data_extraction_rules.xml` (552 byte): `<data-extraction-rules><cloud-backup>` kosong (TODO komentar), device-transfer ikut dikomentari. File lengkap verbatim di §11.

## 8. Tes

Unit test di `app/src/test/java/com/example/` (6 file, 51 metode @Test menurut hitungan grep di bawah) + resources `robolectric.properties` (`sdk=36`, komentar: Robolectric 4.16.1 mendukung s.d. API 36, pin SDK sampai API 37 didukung) + 1 androidTest. Hitungan per file diverifikasi dengan grep `@Test` saat perakitan dokumen ini; klaim STATUS.md "51 tes" cocok dengan total ini (10+5+9+7+10+10=51).

### `app/src/test/java/com/example/AutoBoardTrackingTest.kt` — kelas `AutoBoardTrackingTest`, 10 metode @Test

- `detectsBoardAccuratelyDespiteBrightHudAndAvatars`
- `rejectsHorizontalRainbowBanner`
- `detectsDarkThemedBoardWithWhiteEdgeTiles`
- `ignoresSelfOcclusionMaskOverCorner`
- `trackerFollowsBoardShiftAndHoldsDuringBriefPopupThenClearsInLobby`
- `trackerAntiPingPongResistsLowerScoreCompetingCandidateDuringCooldown`
- `extremeAndNanInputsDoNotCrash`
- `calibrationCodecRoundTripsAutoTrackAndResolutionProfiles`
- `hudOcrParserReadsTimeLeftWithoutLeakingIntoMoves`
- `realMatchMastersScreenshotDetectsExactLatticePipsAndColors`
- Cakupan: AutoBoardCalibrator (lattice periodik vs banner rainbow horizontal, papan tema gelap tepi putih, mask oklusi-diri di sudut), RoiTracker (ikuti geser papan, HOLD saat popup singkat lalu clear di lobi, anti-ping-pong saat cooldown), input ekstrem/NaN tidak crash, round-trip CalibrationJsonCodec untuk autoTrack+profil resolusi, HudOcrParser membaca 'Time Left' tanpa bocor ke moves, dan satu tes screenshot asli yang mendeteksi lattice/pip/warna eksak (data sintetis digambar paintBoard/fillRect di dalam tes).

### `app/src/test/java/com/example/CatalogAndPairRecommenderTest.kt` — kelas `CatalogAndPairRecommenderTest`, 5 metode @Test

- `boosterCatalogHasExactly40BoostersWithValidTierCounts`
- `perkCatalogHas14UniquePerksIncludingMiniBandit`
- `pairRecommenderTop3EnforcesDistinctBoosters`
- `economyWarningAppearsWithoutShieldOnHighStakes`
- `trophyGatingRestrictsPerksWhenFilteredByInventory`
- Cakupan: BoosterCatalog tepat 40 dengan hitungan tier valid, PerkCatalog 14 unik termasuk mini_bandit, PairRecommender Top-3 booster berbeda, peringatan ekonomi muncul tanpa shield pada stakes tinggi, dan gating trofi perk saat filter inventaris aktif.

### `app/src/test/java/com/example/EngineV2Test.kt` — kelas `EngineV2Test`, 9 metode @Test

- `zeroMovesReturnsOutOfMovesInsteadOfFakeSwap`
- `deadBoardReturnsDeadBoardWithoutFakeSwap`
- `anyMoveAllowsNonMatchingSwapOnDeadBoard`
- `lastMovePrefersExtraMoveOverOrdinaryMatch3`
- `cacheHitReScoresContextChangesQuickly`
- `uncertainBoardEvidenceIsFlaggedAndConfidenceChangesMissCache`
- `crnMonteCarloIsStrictlyDeterministic`
- `expiredMonteCarloDeadlineDoesNotReportUnfinishedSamples`
- `dirichletSmoothingNeverProducesZeroWeight`
- Cakupan: RecommendationEngineV2: moves=0 -> OutOfMoves (bukan swap palsu), papan buntu -> DeadBoard, Any Move mengizinkan swap non-matching di papan buntu, langkah terakhir memprioritaskan extra move di atas match-3 biasa, cache hit me-rescore perubahan konteks dengan cepat, papan tak yakin ditandai & perubahan confidence melewatkan cache, Monte Carlo CRN deterministik ketat, deadline MC kedaluwarsa tidak melaporkan sampel belum selesai, smoothing Dirichlet tidak pernah berbobot nol.

### `app/src/test/java/com/example/MatchAndCascadeTest.kt` — kelas `MatchAndCascadeTest`, 7 metode @Test

- `detectsFiveInARowAsLightningAtMovedCell`
- `detectsTShapeAsBombWithoutDoubleCounting`
- `detectsSquareMatchAsCrosshairWhenModifierActive`
- `bfsChainPropagationHandlesAdjacentSpecialsWithoutLooping`
- `repeatedRefillCascadeIsCappedAtEightEvenWhenCallerRequestsMore`
- `historicalDepthsAndEightWaveEngineCompareOnSameBoardAndRefillSeed`
- `antiGravityAndScoreRallyCapWorkProperly`
- Cakupan: MatchDetector (lima-sebaris->Lightning di sel bergerak, bentuk T->Bomb tanpa hitung ganda, square->Crosshair bila modifier aktif) dan CascadeSimulator (propagasi rantai BFS special berdekatan tanpa loop, cascade refill berulang dibatasi 8 walau pemanggil meminta lebih, kedalaman historis 2 vs 8 gelombang pada papan+seed refill yang sama — sumber engine-comparison.txt, anti-gravity dan cap Score Rally).

### `app/src/test/java/com/example/OfficialCatalogWizardAndStrategyTest.kt` — kelas `OfficialCatalogWizardAndStrategyTest`, 10 metode @Test

- `officialCatalogMatchesExactCandivoreCounts`
- `modifierToggleEnforcesMaxThreeAndConflictAutoSwaps`
- `strategyProfileResolverTranslatesSpecialModePhysics`
- `arcadeManClearsRowAndSpecialORamaCreatesSpecialOnMatch`
- `floorIsLavaExplodesSecondHitAndExtraMovesHonorsCustomX`
- `merge2DetectsSize2PairOnlyWhenTouchingSwappedCells`
- `colorCrushClearsNonEnergyAndPreservesBlue`
- `timingAdvisorAndBoosterCostFollowSuperSprintAndLimitedActivations`
- `modifierRegistryDifferentiatesVerticalRushAndMatchAndHatch`
- `pairRecommenderAdaptsTop3PerOfficialModeAndWizardGateRequiresAllThreeSteps`
- Cakupan: Hitungan katalog resmi Candivore eksak, toggle modifier menegakkan maks. 3 + auto-swap konflik, StrategyProfileResolver menerjemahkan fisika mode khusus, fisika per-modifier (Arcade Man membersihkan baris, Special O Rama membuat special on-match, Floor Is Lava ledakan hit kedua, Extra Moves X kustom, Merge 2 hanya pair size-2 menyentuh sel swap, Color Crush menghapus non-energy & menjaga biru), TimingAdvisor + biaya booster mengikuti Super Sprint & Limited Activations, ModifierRegistry membedakan Vertical Rush vs Match and Hatch, dan PairRecommender Top-3 per mode resmi + gerbang wizard mewajibkan ketiga langkah (termasuk LiveCaptureSessionBus).

### `app/src/test/java/com/example/VisionAndHudTest.kt` — kelas `VisionAndHudTest`, 10 metode @Test

- `staleOrStoppedCaptureEvaluationIsRejected`
- `hsvClassifierHandlesDualProfilesAndWhite`
- `onlineCalibratorCapsDriftAndIsolatesProfiles`
- `pipStabilityTrackerHandlesAntiFlickerAndUpwardReset`
- `pipReaderReadsSynthesizedGoldStrip`
- `hudOcrParserSupportsMultiLocaleAndLocks`
- `calibrationJsonCodecRoundTripsCleanly`
- `colorBlindAssistWithSymbolStillRecognizesBaseColor`
- `boardStabilityTrackerShimmerTolerant`
- `instantScanTriggersImmediateRecalc`
- Cakupan: isCaptureEvaluationCurrent menolak evaluasi usang/berhenti, HsvClassifier dual-profil + putih, OnlineCalibrator membatasi drift & mengisolasi profil, PipStabilityTracker anti-flicker + reset ke atas, PipReader membaca strip emas sintetis, HudOcrParser multi-locale + locks, CalibrationJsonCodec round-trip bersih, Color Blind Assist bersimbol tetap mengenali warna dasar, BoardStabilityTracker toleran shimmer, dan forceInstantScan memicu kalkulasi ulang segera.

### `app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt` — kelas `ExampleInstrumentedTest`, 1 metode @Test

- `useAppContext`
- Cakupan: Tes instrumentasi default Android Studio: memastikan InstrumentationRegistry menargetkan package aplikasi yang benar (useAppContext). Satu-satunya tes androidTest; tidak menguji logika Advisor.

## 9. Dokumen dalam zip

Ringkasan berikut diberi label "menurut dokumen dalam zip" untuk klaim yang berasal dari dokumen itu sendiri, bukan verifikasi dokumen acuan ini.

### 9.1 `README.md` (menurut dokumen dalam zip)

- Judul & janji produk: aplikasi strategi offline baca-saja untuk Match Masters; membaca papan yang terlihat dan memberi saran, pengguna tetap swap sendiri; tanpa auto-tap/AccessibilityService/API/cloud/analytics.
- Mulai cepat 5 langkah: samakan mode di kartu "Siapkan Advisor"; atur modifier (maks. 3, ada tombol Tanpa Modifier); pilih paket Booster & Perk (konteks analisis saja, hanya membatasi bila filter Milikku); Mulai Overlay (urutan izin: overlay -> setup -> tangkapan layar Android); lakukan swap manual dari penanda #1, berhenti dari tombol Hentikan Overlay.
- Memahami hasil: pilihan utama adalah ranking model bukan jaminan menang; Mean/P25/P90 adalah ringkasan sampel Monte Carlo bukan skor resmi; gelombang pasti dari papan terbaca dibedakan dari cascade refill berlabel ESTIMATED; angka skor mode/efek booster-perk/peluang refill tidak tersedia lengkap sehingga sebagian ranking heuristik.
- Troubleshooting: bingkai oranye = sel kurang yakin (ketuk untuk koreksi di preview screenshot), pemeriksaan izin overlay/tangkap layar, Uji Foto, Kalibrasi ROI/pip bila tak pas, tangkapan halaman sensitif dapat diblokir FLAG_SECURE sehingga disediakan jalur Manual/foto.
- Build lokal (menurut dokumen): Android Studio + JDK 21 + Android SDK, konfigurasi debug; OCR ML Kit bundled on-device; `debug.keystore` disertakan hanya untuk signing debug, jangan untuk release.

### 9.2 `STATUS.md` (menurut dokumen dalam zip)

- Perbaikan engine: rekomendasi bergantung sel berbingkai oranye diberi penanda; dalam kelas prioritas & keselamatan yang sama saran dari bukti lebih jelas didahulukan (prioritas mode tidak ditimpa keyakinan OCR); signature keyakinan sel masuk cache rekomendasi sedangkan Monte Carlo tetap memakai signature papan yang sama demi CRN deterministik.
- Perbaikan UX: alur pemula eksplisit (mode -> modifier/Tanpa Modifier -> paket Booster/Perk -> overlay); tombol utama mengarahkan ke hal berikutnya yang kurang; "Pair"->"Inventaris", "Manual"->"Papan Manual"; hasil awal dipadatkan ke 3 saran dengan opsi membuka sisanya; tier T2/T3 disembunyikan; #1 disebut "Pilihan Utama"; statistik dilabeli "Estimasi model" (jumlah sampel, frekuensi cascade tambahan, gelombang pasti).
- **Klaim verifikasi di dokumen (menurut dokumen dalam zip, tidak diverifikasi ulang di sini):** build APK debug final berhasil dengan JDK 21; `testDebugUnitTest` 51 tes, 0 gagal/error/dilewati; SHA-256 APK terbaru `146aa414a8cc059c2323a546eea687ca41bb7db648ed146fa4595fc83da09817`; tanda tangan APK terverifikasi; manifest gabungan tidak mendeklarasikan INTERNET/ACCESS_NETWORK_STATE; aset model OCR ML Kit bundled ditemukan di APK.
- Perbandingan fixture (menurut dokumen): signature papan `-3564970374743809808`; refill deterministik merah memberi 2 gelombang pada depth historis 2 dan 8 gelombang pada depth 8; MC depth 4 vs 8 masing-masing 8 sampel: mean points 3.0, mean waves 1.0, P90 waves 1.0, extra-cascade rate 0.0 — dinyatakan hanya fixture kecil.
- Batas yang diakui dokumen: aturan yang diberikan belum menetapkan skor per mode/efek rinci/peluang refill; sebagian ranking heuristik; bukan kalibrasi semua bobot; tidak ada uji instrumentasi visual pada perangkat; artefak yang disediakan APK debug bukan release.
- Artefak (menurut dokumen): `Match-Masters-Advisor-debug.apk`, `Match-Masters-Advisor-source.zip` (zip ini), `engine-comparison.txt`.

### 9.3 `engine-comparison.txt` (376 byte, isi ringkas)

Enam baris data mentah: `boardSignature=-3564970374743809808`; catatan seed refill (MERAH konstan untuk jalur deterministik; seed CRN diturunkan dari boardSignature+sampleIndex untuk MC); deterministic waves historical-depth-2=2 dan eight-wave=8; MC depth 4 dan depth 8 masing-masing samples=8, meanPoints=3.0, meanWaves=1.0, p90Waves=1.0, extraCascadeRate=0.0. Isi lengkap verbatim §11.

### 9.4 `metadata.json` (331 byte)

Objek JSON dari Google AI Studio: `name`="Match Masters Advisor"; `description` menyebut pendamping visual offline baca-saja untuk Solo/PvP Harian/Format Khusus dengan PipReader, mesin CRN/Expectimax berbatas waktu, Color Blind Assist, dan PairRecommender; `requestFramePermissions`=[] (array kosong).

## 10. Catatan kondisi zip


- `gradlew` ada (8.618 byte, dapat dieksekusi) tetapi **`gradlew.bat` tidak ada** — build dari Windows cmd langsung tidak bisa memakai wrapper bat; harus via Git Bash/Android Studio.
- `debug.keystore` ikut di zip (2.650 byte) **meski `.gitignore` root mencantumkannya**; file ini adalah keystore debug dengan password default publik `android` (bukan secret).
- File `my-upload-key.jks` yang dirujuk signing release **tidak ada** di zip dan tidak ada `.jks` lain; juga tidak ada `.env` (pencarian `.env*` di seluruh ekstrak kosong).
- Tidak ada artefak build/cache: tidak ada direktori `build/`, `.gradle/`, `.kotlin/`, tidak ada `.apk`/`.aab`, tidak ada folder `.git`/`local.properties`. Sesuai tujuan zip sumber (STATUS.md).
- Ikon JPG `solo_advisor_icon_1798542246559.jpg` (313.098 byte) adalah file terberat kedua setelah seluruh Kotlin; ia satu-satunya gambar di `drawable/` non-XML dan dirujuk layer-list foreground launcher.
- Font `ibm_plex_sans.ttf` ikut tanpa dirujuk kode (§7.3).
- `rootProject.name` adalah "Solo Advisor (Uji)" (nama lama "Solo Advisor") sedangkan nama produk/applicationId sudah Match Masters Advisor — sisa penamaan internal AI Studio, bukan kesalahan isi.
- Semua file teks terbaca UTF-8 tanpa pemulihan; tidak ditemukan file tak terbaca/encoding aneh; tidak ditemukan triple-backtick di dalam file teks (tetap dipakai fence 4-backtick di lampiran).
- File `gradle/wrapper/gradle-wrapper.jar` (46.175 byte) dan `debug.keystore` adalah biner yang hanya diinventaris (§11 daftarnya).

## 11. LAMPIRAN — Isi lengkap verbatim semua file teks


Diurutkan mengikuti pohon direktori. Fence memakai empat backtick agar isi file yang mengandung backtick tidak merusak blok. Isi disalin oleh skrip dari folder ekstrak persis byte teksnya (decode UTF-8). Password `android` pada signing debug muncul apa adanya karena itu default publik (lihat §3/§10); tidak ada secret lain yang diredaksi. File biner TIDAK disertakan isinya: daftar inventarisnya ada di akhir bagian ini.

### `.gitignore`

````text
*.iml
.gradle
.kotlin
/local.properties
/.idea/caches
/.idea/libraries
/.idea/modules.xml
/.idea/workspace.xml
/.idea/navEditor.xml
/.idea/assetWizardSettings.xml
.DS_Store
/build
/captures
.externalNativeBuild
.cxx
local.properties
.env
debug.keystore
.android-preview/
````

### `README.md`

````markdown
# Match Masters Advisor

Pendamping strategi **offline dan baca-saja** untuk Match Masters. Aplikasi membaca papan yang terlihat dan memberi saran; Anda tetap melakukan swap sendiri. Tidak ada auto-tap, AccessibilityService, API, cloud, atau analytics.

## Mulai cepat

1. **Samakan mode.** Di kartu “Siapkan Advisor”, pilih mode/event yang sedang tampil di game. Jika tidak tahu nama mode, cari teksnya atau mulai dari PvP Standard. Pilihan mode yang keliru bisa membuat simulasi langkah kurang tepat.
2. **Atur modifier.** Pilih hanya modifier yang memang aktif di pertandingan. Jika tidak ada, tekan **Tanpa Modifier**. Maksimal tiga modifier tambahan.
3. **Pilih konteks Booster & Perk.** Pilih satu paket dari saran. Ini hanya mengatur konteks analisis Advisor—tidak mengaktifkan apa pun di dalam game. Atur inventaris lalu gunakan filter **Milikku** bila ingin membatasi saran ke item yang Anda miliki.
4. **Mulai Overlay.** Tombol utama akan meminta izin yang masih kurang: izin tampil di atas aplikasi, penyelesaian setup, lalu izin tangkapan layar Android. Setujui tangkapan layar, kembali ke Match Masters, dan tunggu papan stabil.
5. **Gunakan saran sendiri.** Panah/penanda #1 menunjukkan swap pilihan model. Lakukan swap secara manual di game. Untuk berhenti, kembali ke Advisor dan tekan **Hentikan Overlay**.

## Memahami hasil

- **Pilihan utama** adalah ranking Advisor, bukan jaminan menang.
- Alasan langkah merangkum efek yang dikenali engine, seperti extra move, special, charge, atau chain.
- **Mean, P25, dan P90** adalah ringkasan sampel Monte Carlo, bukan skor resmi atau kepastian hasil. Refill acak bisa menghasilkan papan berbeda; jumlah sampel ditampilkan.
- Gelombang yang pasti dari papan yang terbaca dibedakan dari cascade lanjutan yang bergantung pada refill. Label `ESTIMATED` berarti hasil refill belum diketahui.
- Skor tiap mode, efek rinci semua booster/perk, dan peluang refill tidak tersedia lengkap dalam aturan yang disertakan. Karena itu beberapa nilai ranking bersifat heuristik. Jangan menafsirkan angka simulasi sebagai angka resmi game.

## Jika hasil tampak salah

- Pastikan mode, modifier, ukuran papan, dan konteks pertandingan sesuai.
- Pada preview screenshot, bingkai oranye menandai sel yang kurang yakin. Ketuk sel untuk mengoreksi pembacaan.
- Bila panah tidak muncul, periksa izin overlay dan tangkapan layar. Coba **Uji Foto**, lalu gunakan Kalibrasi bila ROI papan atau area titik langkah tidak pas.
- Tangkapan layar beberapa halaman sensitif bisa diblokir Android; gunakan foto/preview yang diizinkan atau papan Manual. Aplikasi tidak membaca memori game.

## Build lokal

Buka folder proyek dengan Android Studio, gunakan JDK 21 dan Android SDK, lalu jalankan konfigurasi `debug`. OCR memakai model ML Kit bundled di perangkat. `debug.keystore` yang disertakan hanya untuk signing debug; jangan gunakan untuk build release.
````

### `STATUS.md`

````markdown
# Match Masters Advisor — status revisi UX/engine

## Yang diperbaiki

- Engine kini memberi penanda pada rekomendasi yang swap/match-nya bergantung pada sel berbingkai oranye (keyakinan baca di bawah ambang yang sama dengan pratinjau). Dalam kelas prioritas dan kondisi keselamatan yang sama, saran dari bukti papan yang lebih jelas didahulukan; prioritas mode tidak ditimpa oleh keyakinan OCR.
- Cache rekomendasi memasukkan signature keyakinan sel, sehingga hasil dari bacaan papan yang berbeda keyakinannya tidak dipakai ulang. Simulasi Monte Carlo tetap memakai signature papan yang sama untuk menjaga CRN deterministik.
- Alur pemula dibuat eksplisit: pilih mode yang sama dengan event, pilih modifier yang benar-benar aktif atau “Tanpa Modifier”, pilih paket Booster/Perk, lalu mulai overlay dan setujui tangkapan layar Android.
- Tombol utama kini mengarahkan ke hal berikutnya: izin overlay, langkah setup yang belum selesai, mulai overlay, atau kembali ke game saat overlay aktif. Tombol start dipindah sebelum pratinjau teknis di tampilan ponsel.
- “Pair” diganti “Inventaris”, “Manual” menjadi “Papan Manual”. Panduan tidak lagi menyebut kombo special selalu menjadi langkah terbaik.
- Daftar hasil awal dipadatkan ke tiga saran, dengan opsi membuka sisanya. Tier internal T2/T3 disembunyikan. Ranking #1 disebut “Pilihan Utama”.
- Statistik diberi label “Estimasi model”: ditampilkan jumlah sampel, frekuensi cascade tambahan yang teramati pada sampel, serta gelombang yang pasti dari papan terlihat. Penjelasan menegaskan bahwa itu bukan skor resmi atau jaminan refill.
- README diganti dengan panduan penggunaan, interpretasi hasil, dan troubleshooting dalam Bahasa Indonesia.

## Verifikasi

Build APK debug final berhasil dengan JDK 21. `testDebugUnitTest`: **51 tes, 0 gagal, 0 error, 0 dilewati**. APK terbaru SHA-256: `146aa414a8cc059c2323a546eea687ca41bb7db648ed146fa4595fc83da09817`. APK terverifikasi tanda tangannya. Manifest gabungan tidak mendeklarasikan `INTERNET` maupun `ACCESS_NETWORK_STATE`; aset model OCR ML Kit bundled ditemukan di APK. Proyek tetap offline dan read-only, tanpa auto-tap atau AccessibilityService.

Perbandingan engine fixture sebelumnya tetap sama: signature papan `-3564970374743809808`; refill deterministik merah tetap memberi 2 gelombang pada depth historis 2 dan 8 gelombang pada depth 8. Untuk MC depth 4 vs 8, masing-masing 8 sampel: mean points 3.0, mean waves 1.0, P90 waves 1.0, extra-cascade rate 0.0. Ini hanya hasil fixture kecil dan bukan klaim peluang refill umum.

## Batas yang masih ada

- Aturan yang diberikan belum menetapkan angka skor tiap mode, efek rinci semua booster/perk, atau peluang refill. Ranking tertentu menggunakan bobot heuristik; angka estimasi bukan skor resmi. Tidak ada angka/fakta game baru yang dikarang dalam revisi ini.
- Peningkatan engine ini memperhitungkan keyakinan pembacaan sel untuk menghindari saran yang tampak pasti saat inputnya meragukan; ini bukan kalibrasi semua bobot atau jaminan hasil pertandingan.
- Tidak dilakukan uji instrumentasi visual pada perangkat Android. Build dan unit test lulus, tetapi jarak/layout/flow dialog izin tetap perlu ditinjau pada ponsel pengguna.
- Yang disediakan adalah APK debug, bukan APK release. Keystore yang disertakan hanya untuk signing debug.

## Artefak

- `Match-Masters-Advisor-debug.apk` — APK final revisi.
- `Match-Masters-Advisor-source.zip` — source Kotlin/Compose, README penggunaan, tes, laporan pembanding, status revisi, konfigurasi build, tanpa artefak/cache build.
- `engine-comparison.txt` — data pembanding mentah.
````

### `app/.gitignore`

````text
/build
````

### `app/build.gradle.kts`

````kotlin
plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
}

android {
  namespace = "com.example"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.aistudio.soloadvisor.kqvxmt"
    minSdk = 26
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  // implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  // implementation(libs.androidx.room.ktx)
  // implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.mlkit.text.recognition)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  // "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}
````

### `app/proguard-rules.pro`

````text
# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
````

### `app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt`

````kotlin
package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
  @Test
  fun useAppContext() {
    // Context of the app under test.
    val appContext = InstrumentationRegistry.getInstrumentation().targetContext
    assertEquals(BuildConfig.APPLICATION_ID, appContext.packageName)
  }
}
````

### `app/src/main/AndroidManifest.xml`

````xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Special overlay access & foreground MediaProjection service permissions (Stage 3). -->
    <!-- Strictly NO AccessibilityService and NO INTERNET permission. -->
    <uses-permission android:name="android.permission.INTERNET" tools:node="remove" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" tools:node="remove" />
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MyApplication">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.MyApplication">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <service
            android:name=".capture.LiveCaptureService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="mediaProjection" />
    </application>

</manifest>
````

### `app/src/main/java/com/example/MainActivity.kt`

````kotlin
package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capture.LiveCaptureService
import com.example.capture.LiveCaptureSessionBus
import com.example.ui.ActiveSheet
import com.example.ui.MainScreen
import com.example.ui.SoloAdvisorViewModel
import com.example.ui.theme.MatchMastersAdvisorTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SoloAdvisorViewModel by viewModels()

    private var overlayGranted by mutableStateOf(false)
    private var notificationsGranted by mutableStateOf(true)

    private val overlaySettingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshPermissions()
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        refreshPermissions()
    }

    private val mediaProjectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            val st = viewModel.uiState.value
            LiveCaptureSessionBus.lockWizardBaseline(st.mode, st.params)
            LiveCaptureSessionBus.stageOneTimeConsent(result.resultCode, data)
            val svcIntent = Intent(this, LiveCaptureService::class.java)
            ContextCompat.startForegroundService(this, svcIntent)
        } else {
            LiveCaptureSessionBus.markServiceStopped("Izin tangkap layar dibatalkan.")
        }
    }

    // Zero-permission Android Photo Picker
    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.loadTestScreenshot(uri)
            viewModel.openSheet(ActiveSheet.CALIBRATION)
        }
    }

    // SAF JSON Backup / Restore
    private val exportJsonLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportCalibrationToUri(uri)
    }

    private val importJsonLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importCalibrationFromUri(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshPermissions()

        setContent {
            MatchMastersAdvisorTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                MainScreen(
                    state = state,
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    onStartOverlay = { requestStartOverlayFlow() },
                    onStopOverlay = { stopOverlayService() },
                    onRequestOverlayPermission = { openOverlayPermissionSettings() },
                    onRequestNotificationPermission = { requestNotifications() },
                    onPickScreenshot = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onExportJson = {
                        exportJsonLauncher.launch("match_masters_advisor_backup.json")
                    },
                    onImportJson = {
                        importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    onMoveToGame = { moveTaskToGameOrBackground() },
                    viewModel = viewModel
                )
            }
        }
    }

    private fun moveTaskToGameOrBackground() {
        val launchIntent = runCatching {
            packageManager.getLaunchIntentForPackage("com.funtomic.matchmasters")
        }.getOrNull()
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            moveTaskToBack(true)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
    }

    private fun refreshPermissions() {
        overlayGranted = Settings.canDrawOverlays(this)
        notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun requestStartOverlayFlow() {
        if (!viewModel.uiState.value.setupWizard.canStartOverlay) {
            viewModel.promptCompleteWizard()
            return
        }
        refreshPermissions()
        if (!overlayGranted) {
            viewModel.openSheet(ActiveSheet.PERMISSIONS)
            return
        }
        val mpManager = getSystemService(MediaProjectionManager::class.java)
        mediaProjectionLauncher.launch(mpManager.createScreenCaptureIntent())
    }

    private fun stopOverlayService() {
        val stopIntent = Intent(this, LiveCaptureService::class.java).apply {
            action = LiveCaptureService.ACTION_STOP
        }
        startService(stopIntent)
    }

    private fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlaySettingsLauncher.launch(intent)
    }

    private fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
````

### `app/src/main/java/com/example/capture/BoardStabilityTracker.kt`

````kotlin
package com.example.capture

import com.example.engine.MoveRecommendation
import com.example.model.BoardState
import com.example.vision.ColorProfileKind

/**
 * Guards against animation frames, lobby screens, FLAG_SECURE black frames,
 * and mid-match color profile flicker. Also handles hysteresis for the #1 overlay arrow.
 */
class BoardStabilityTracker {
    private var lastBoard: BoardState? = null
    private var lastSignature: Long? = null
    private var stableStreak: Int = 0
    private var darkFrameStreak: Int = 0
    private var lobbyStreak: Int = 0
    private var pendingProfile: ColorProfileKind? = null
    private var pendingProfileStreak: Int = 0
    private var committedProfile: ColorProfileKind = ColorProfileKind.NORMAL

    fun observeFrame(
        board: BoardState,
        isVeryDarkFrame: Boolean,
        detectedProfile: ColorProfileKind,
        profileMargin: Float
    ): FrameStabilityDecision {
        if (isVeryDarkFrame) {
            darkFrameStreak++
            stableStreak = 0
            return FrameStabilityDecision(
                isStable = false,
                isBlockedOrBlack = darkFrameStreak >= 2,
                isLobbyOrMenu = false,
                shouldAutoUnlockManualLocks = false,
                profileToUse = committedProfile
            )
        }
        darkFrameStreak = 0

        val unknownRatio = board.unknownRatio()
        if (unknownRatio > 0.65f) {
            stableStreak = 0
            if (unknownRatio > 0.78f) {
                lobbyStreak++
            } else {
                lobbyStreak = 0
            }
            return FrameStabilityDecision(
                isStable = false,
                isBlockedOrBlack = false,
                isLobbyOrMenu = lobbyStreak >= 2,
                shouldAutoUnlockManualLocks = lobbyStreak == 4,
                profileToUse = committedProfile
            )
        }
        lobbyStreak = 0

        // 2-frame profile hysteresis prevents Normal <-> Assist oscillation
        if (detectedProfile != committedProfile && profileMargin >= 0.045f) {
            if (pendingProfile == detectedProfile) {
                pendingProfileStreak++
                if (pendingProfileStreak >= 2) {
                    committedProfile = detectedProfile
                    pendingProfile = null
                    pendingProfileStreak = 0
                }
            } else {
                pendingProfile = detectedProfile
                pendingProfileStreak = 1
            }
        } else {
            pendingProfile = null
            pendingProfileStreak = 0
        }

        val sig = board.signature()
        val prevBoard = lastBoard
        // Shimmer-tolerant stability: signature matches OR at most 3 cells differ out of total grid
        val isConsistent = sig == lastSignature ||
            (prevBoard != null && board.differenceCount(prevBoard) <= 3)

        if (isConsistent) {
            stableStreak++
        } else {
            stableStreak = 1
        }
        lastBoard = board
        lastSignature = sig

        return FrameStabilityDecision(
            isStable = stableStreak >= 2,
            isBlockedOrBlack = false,
            isLobbyOrMenu = false,
            shouldAutoUnlockManualLocks = false,
            profileToUse = committedProfile
        )
    }

    fun reset() {
        lastBoard = null
        lastSignature = null
        stableStreak = 0
        darkFrameStreak = 0
        lobbyStreak = 0
        pendingProfile = null
        pendingProfileStreak = 0
    }
}

data class FrameStabilityDecision(
    val isStable: Boolean,
    val isBlockedOrBlack: Boolean,
    val isLobbyOrMenu: Boolean,
    val shouldAutoUnlockManualLocks: Boolean,
    val profileToUse: ColorProfileKind
)

/**
 * Hysteresis stabilizer so the #1 overlay marker never flickers between
 * nearly-equal utility candidates across frames.
 */
class OverlayRecommendationStabilizer {
    private var lastBoardSig: Long? = null
    private var lastBest: MoveRecommendation? = null

    fun stabilize(boardSig: Long, ranked: List<MoveRecommendation>): MoveRecommendation? {
        val fresh = ranked.firstOrNull() ?: return null
        val prev = lastBest
        if (boardSig == lastBoardSig && prev != null) {
            val prevInFresh = ranked.firstOrNull { it.swap.canonical() == prev.swap.canonical() }
            if (prevInFresh != null &&
                prevInFresh.priorityTier == fresh.priorityTier &&
                (fresh.utilityScore - prevInFresh.utilityScore) < 3.0
            ) {
                lastBest = prevInFresh
                return prevInFresh
            }
        }
        lastBoardSig = boardSig
        lastBest = fresh
        return fresh
    }

    fun reset() {
        lastBoardSig = null
        lastBest = null
    }
}
````

### `app/src/main/java/com/example/capture/LiveCaptureService.kt`

````kotlin
package com.example.capture

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import com.example.MainActivity
import com.example.R
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.MoveSource
import com.example.model.PieceColor
import com.example.model.ThermalLevel
import com.example.vision.AutoBoardCalibrator
import com.example.vision.BoardSampler
import com.example.vision.ColorProfileKind
import com.example.vision.HudOcrReader
import com.example.vision.HudOcrSmoother
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import com.example.vision.PipReader
import com.example.vision.PipStabilityTracker
import com.example.vision.RoiTracker
import com.example.vision.RoiTrackingStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Strictly read-only foreground capture service using MediaProjection.
 * Registers MediaProjection.Callback BEFORE createVirtualDisplay, uses a single
 * VirtualDisplay with resize(), adapts Monte Carlo budget via thermal status (API 29+),
 * stops cleanly on ACTION_SCREEN_OFF or revoked overlay permission, and logs all errors.
 */
class LiveCaptureService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var store: CalibrationStore
    private lateinit var windowManager: WindowManager
    private lateinit var powerManager: PowerManager

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null

    private var markerView: OverlayMarkerView? = null
    private var controlView: OverlayControlView? = null
    private var controlParams: WindowManager.LayoutParams? = null

    private val ocrReader by lazy { HudOcrReader() }
    private val ocrSmoother = HudOcrSmoother()
    private val pipTracker = PipStabilityTracker()
    private val stabilityTracker = BoardStabilityTracker()
    private val recStabilizer = OverlayRecommendationStabilizer()
    private val onlineCalibrator = OnlineCalibrator()
    private val roiTracker = RoiTracker()

    private var lastOcrTimeMs = 0L
    private var lastCalibrateTimeMs = 0L
    private var lastProtoPersistMs = 0L
    private var lastCalibrationVersion = 0L
    private var lastObservedAutoTrack = true
    private var lastObservedManualRoi: NormalizedRoi? = null
    private var lastFrameDigest = 0L
    private var lastUnknownRatio = 0f
    private var reusablePixels: IntArray? = null
    private var reusableBitmap: Bitmap? = null
    private var screenW = 1080
    private var screenH = 2400
    private var screenDpi = 420
    private var analysisJob: Job? = null
    private var observerJob: Job? = null
    private var thermalListener: Any? = null
    private var screenOffReceiverRegistered = false
    @Volatile
    private var stopHandled = false

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                Log.i(TAG, "Layar mati — menghentikan tangkapan dengan rapi")
                stopSelfCleanly(null)
            }
        }
    }

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            Log.i(TAG, "MediaProjection berhenti dari sistem")
            stopSelfCleanly(null)
        }

        override fun onCapturedContentResize(width: Int, height: Int) {
            if (width > 0 && height > 0 && (width != screenW || height != screenH)) {
                screenW = width
                screenH = height
                reusablePixels = null
                lastFrameDigest = 0L
                val snap = store.load()
                val resRoi = snap.roiForProfile(CalibrationSnapshot.resolutionKey(width, height))
                roiTracker.reset(resRoi)
                LiveCaptureSessionBus.requestRecalibrate()
                LiveCaptureSessionBus.updateState {
                    it.copy(
                        lastCapturedBoard = null,
                        lastEvaluation = null,
                        recommendations = emptyList(),
                        primaryRecommendation = null,
                        status = CaptureStatus.STABILIZING,
                        statusLine = "Orientasi berubah — menstabilkan papan..."
                    )
                }
                recreateSurfaceForResize(width, height)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        store = CalibrationStore(this)
        windowManager = getSystemService(WindowManager::class.java)
        powerManager = getSystemService(PowerManager::class.java)

        updateDisplayMetrics()
        val snap = store.load()
        val resKey = CalibrationSnapshot.resolutionKey(screenW, screenH)
        val initialRoi = snap.roiForProfile(resKey)
        roiTracker.reset(initialRoi)
        if (!snap.autoTrackRoiEnabled) {
            roiTracker.syncManualRoi(initialRoi, snap.boardRows, snap.boardCols)
        }
        onlineCalibrator.loadFrom(snap.normalPrototypes, snap.assistPrototypes)
        LiveCaptureSessionBus.setControlPosition(snap.controlXFrac, snap.controlYFrac)
        LiveCaptureSessionBus.updateConfig { cfg ->
            cfg.copy(
                roi = initialRoi,
                pipStrip = snap.pipStrip,
                rows = snap.boardRows,
                cols = snap.boardCols,
                paletteSize = snap.paletteSize,
                assistOption = snap.assistOption,
                killSwitch = snap.killSwitch,
                autoTrackRoiEnabled = snap.autoTrackRoiEnabled
            )
        }
        registerThermalListener()
        registerScreenOffReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelfCleanly(null)
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            Log.w(TAG, "Izin overlay belum diberikan")
            stopSelfCleanly("Izin Tampil di Atas Aplikasi belum aktif")
            return START_NOT_STICKY
        }

        val consent = LiveCaptureSessionBus.consumeOneTimeConsent()
        if (consent == null) {
            Log.w(TAG, "Token izin MediaProjection tidak tersedia atau sudah terpakai")
            stopSelfCleanly("Izin tangkap layar perlu diminta ulang")
            return START_NOT_STICKY
        }

        startForegroundNotification()
        updateDisplayMetrics()

        try {
            val mpManager = getSystemService(MediaProjectionManager::class.java)
            val projection = mpManager.getMediaProjection(consent.first, consent.second)
            if (projection == null) {
                stopSelfCleanly("Sistem menolak sesi MediaProjection")
                return START_NOT_STICKY
            }
            mediaProjection = projection
            captureThread = HandlerThread("CaptureFrameThread").apply { start() }
            captureHandler = Handler(captureThread!!.looper)

            // CRITICAL: Register callback BEFORE createVirtualDisplay (Android 14+ requirement)
            projection.registerCallback(projectionCallback, captureHandler)

            attachOverlays()
            createOrUpdateVirtualDisplay()

            LiveCaptureSessionBus.updateState {
                it.copy(
                    isServiceRunning = true,
                    isPaused = false,
                    status = CaptureStatus.STABILIZING,
                    statusLine = "Menunggu papan terbuka...",
                    lastErrorReason = null
                )
            }
            startObserversAndLoop()
        } catch (e: Exception) {
            Log.e(TAG, "Gagal memulai LiveCaptureService", e)
            stopSelfCleanly("Gagal memulai tangkapan: ${e.message ?: "kesalahan sistem"}")
        }

        return START_NOT_STICKY
    }

    private fun startForegroundNotification() {
        val channelId = "live_capture_channel"
        val nm = getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(channelId) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, LiveCaptureService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, channelId)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentIntent(openIntent)
            .addAction(
                Notification.Action.Builder(
                    null,
                    getString(R.string.btn_stop_overlay),
                    stopIntent
                ).build()
            )
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun updateDisplayMetrics() {
        val dm = DisplayMetrics()
        val displayManager = getSystemService(DisplayManager::class.java)
        val display = displayManager.getDisplay(android.view.Display.DEFAULT_DISPLAY)
        @Suppress("DEPRECATION")
        display?.getRealMetrics(dm)
        if (dm.widthPixels > 0 && dm.heightPixels > 0) {
            screenW = dm.widthPixels
            screenH = dm.heightPixels
            screenDpi = dm.densityDpi.coerceAtLeast(160)
        }
    }

    private fun createOrUpdateVirtualDisplay() {
        val capW = (screenW / 2).coerceAtLeast(360)
        val capH = (screenH / 2).coerceAtLeast(640)
        val reader = ImageReader.newInstance(capW, capH, PixelFormat.RGBA_8888, 2)
        imageReader?.close()
        imageReader = reader

        val vd = virtualDisplay
        if (vd == null) {
            virtualDisplay = mediaProjection?.createVirtualDisplay(
                "MatchMastersAdvisorVD",
                capW,
                capH,
                screenDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.surface,
                null,
                captureHandler
            )
        } else {
            vd.resize(capW, capH, screenDpi)
            vd.surface = reader.surface
        }
    }

    private fun recreateSurfaceForResize(width: Int, height: Int) {
        try {
            val capW = (width / 2).coerceAtLeast(360)
            val capH = (height / 2).coerceAtLeast(640)
            val newReader = ImageReader.newInstance(capW, capH, PixelFormat.RGBA_8888, 2)
            virtualDisplay?.resize(capW, capH, screenDpi)
            virtualDisplay?.surface = newReader.surface
            imageReader?.close()
            imageReader = newReader
        } catch (e: Exception) {
            Log.e(TAG, "Gagal resize VirtualDisplay", e)
        }
    }

    private fun attachOverlays() {
        val mainHandler = Handler(mainLooper)
        mainHandler.post {
            try {
                if (stopHandled) return@post
                if (!Settings.canDrawOverlays(this@LiveCaptureService)) {
                    stopSelfCleanly("Izin overlay dicabut sebelum overlay dipasang")
                    return@post
                }
                val marker = OverlayMarkerView(this)
                val markerLp = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                windowManager.addView(marker, markerLp)
                markerView = marker

                val snap = store.load()
                val cp = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    x = (snap.controlXFrac * screenW).toInt().coerceIn(8, (screenW - 220).coerceAtLeast(8))
                    y = (snap.controlYFrac * screenH).toInt().coerceIn(48, (screenH - 160).coerceAtLeast(48))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                controlParams = cp

                val control = OverlayControlView(
                    context = this,
                    onDragMoved = { dx, dy ->
                        val params = controlParams ?: return@OverlayControlView
                        val cv = controlView ?: return@OverlayControlView
                        if (!cv.isAttachedToWindow || stopHandled) return@OverlayControlView
                        val maxW = (screenW - cv.width.coerceAtLeast(180) - 8).coerceAtLeast(8)
                        val maxH = (screenH - cv.height.coerceAtLeast(100) - 24).coerceAtLeast(40)
                        params.x = (params.x + dx.toInt()).coerceIn(8, maxW)
                        params.y = (params.y + dy.toInt()).coerceIn(40, maxH)
                        try {
                            windowManager.updateViewLayout(cv, params)
                        } catch (e: Exception) {
                            Log.w(TAG, "Gagal geser overlay control: ${e.message}")
                        }
                    },
                    onDragFinished = {
                        val params = controlParams ?: return@OverlayControlView
                        val fx = params.x.toFloat() / screenW.coerceAtLeast(1)
                        val fy = params.y.toFloat() / screenH.coerceAtLeast(1)
                        LiveCaptureSessionBus.setControlPosition(fx, fy)
                        store.update { it.copy(controlXFrac = fx, controlYFrac = fy) }
                        reportControlWindowBounds()
                    },
                    onStopRequested = { stopSelfCleanly(null) },
                    onPanelToggled = { LiveCaptureSessionBus.toggleScorePanel() }
                )
                control.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                    reportControlWindowBounds()
                }
                windowManager.addView(control, cp)
                controlView = control
                reportControlWindowBounds()
            } catch (e: Exception) {
                Log.e(TAG, "Gagal memasang overlay window", e)
                stopSelfCleanly("Gagal memasang overlay: ${e.message ?: "izin ditolak"}")
            }
        }
    }

    private fun reportControlWindowBounds() {
        val cv = controlView ?: return
        if (!cv.isAttachedToWindow || cv.width <= 0 || cv.height <= 0) return
        val loc = IntArray(2)
        cv.getLocationOnScreen(loc)
        val w = screenW.coerceAtLeast(1).toFloat()
        val h = screenH.coerceAtLeast(1).toFloat()
        val rect = NormalizedRoi(
            left = (loc[0] / w).coerceIn(0f, 0.99f),
            top = (loc[1] / h).coerceIn(0f, 0.99f),
            right = ((loc[0] + cv.width) / w).coerceIn(0.01f, 1f),
            bottom = ((loc[1] + cv.height) / h).coerceIn(0.01f, 1f)
        )
        LiveCaptureSessionBus.setControlWindowRect(rect)
    }

    private fun startObserversAndLoop() {
        observerJob = scope.launch(Dispatchers.Main) {
            combine(LiveCaptureSessionBus.state, LiveCaptureSessionBus.config) { st, cfg -> st to cfg }
                .collectLatest { (st, cfg) ->
                    if (stopHandled) return@collectLatest
                    markerView?.render(st, cfg)
                    controlView?.render(st, cfg)
                    val cp = controlParams
                    val cv = controlView
                    if (cp != null && cv != null && cv.isAttachedToWindow) {
                        val maxW = (screenW - cv.width.coerceAtLeast(180) - 8).coerceAtLeast(8)
                        val maxH = (screenH - cv.height.coerceAtLeast(100) - 24).coerceAtLeast(40)
                        val targetX = (st.controlXFrac * screenW).toInt().coerceIn(8, maxW)
                        val targetY = (st.controlYFrac * screenH).toInt().coerceIn(40, maxH)
                        if (kotlin.math.abs(cp.x - targetX) > 24 || kotlin.math.abs(cp.y - targetY) > 24) {
                            cp.x = targetX
                            cp.y = targetY
                            try {
                                windowManager.updateViewLayout(cv, cp)
                                reportControlWindowBounds()
                            } catch (e: Exception) {
                                Log.w(TAG, "Gagal update posisi overlay: ${e.message}")
                            }
                        }
                    }
                }
        }

        analysisJob = scope.launch {
            var lastRecalcTrigger = 0L
            while (LiveCaptureSessionBus.state.value.isServiceRunning) {
                // Mid-session overlay permission revocation guard
                if (!Settings.canDrawOverlays(this@LiveCaptureService)) {
                    stopSelfCleanly("Izin overlay dicabut saat sesi berjalan")
                    break
                }

                val st = LiveCaptureSessionBus.state.value
                val cfg = LiveCaptureSessionBus.config.value
                if (st.isPaused) {
                    delay(350L)
                    continue
                }

                val frame = acquireLatestBitmap()
                if (frame != null) {
                    try {
                        processFrame(frame, cfg, st)
                    } catch (e: Exception) {
                        Log.e(TAG, "Kesalahan saat memproses frame", e)
                        LiveCaptureSessionBus.updateState {
                            it.copy(lastErrorReason = "Kesalahan frame: ${e.message}")
                        }
                    } finally {
                        if (frame !== reusableBitmap) frame.recycle()
                    }
                } else if (st.forceRecalcTrigger != lastRecalcTrigger && st.lastCapturedBoard != null) {
                    lastRecalcTrigger = st.forceRecalcTrigger
                    val snap = store.load()
                    val refill = if (st.activeProfile == ColorProfileKind.ASSIST) snap.refillAssist else snap.refillNormal
                    val eval = RecommendationEngineV2.evaluate(
                        board = st.lastCapturedBoard,
                        mode = cfg.mode,
                        params = st.effectiveParams,
                        killSwitch = cfg.killSwitch,
                        thermalLevel = st.thermalLevel,
                        refillDistribution = refill
                    )
                    applyEvaluation(st.lastCapturedBoard.signature(), eval)
                }

                // Adapt frame interval dynamically to thermal status
                val intervalMs = when (st.thermalLevel) {
                    ThermalLevel.NORMAL -> 320L
                    ThermalLevel.LIGHT -> 420L
                    ThermalLevel.MODERATE -> 550L
                    ThermalLevel.SEVERE -> 750L
                }
                delay(intervalMs)
            }
        }
    }

    private fun acquireLatestBitmap(): Bitmap? {
        val reader = imageReader ?: return null
        val image = try {
            reader.acquireLatestImage()
        } catch (e: Exception) {
            Log.w(TAG, "acquireLatestImage gagal: ${e.message}")
            return null
        } ?: return null

        return try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * image.width
            val paddedW = image.width + rowPadding / pixelStride
            val h = image.height
            val paddedBitmap = reusableBitmap?.takeIf {
                !it.isRecycled && it.width == paddedW && it.height == h
            } ?: Bitmap.createBitmap(paddedW, h, Bitmap.Config.ARGB_8888).also {
                reusableBitmap?.takeIf { old -> !old.isRecycled }?.recycle()
                reusableBitmap = it
            }
            buffer.rewind()
            paddedBitmap.copyPixelsFromBuffer(buffer)
            if (rowPadding == 0) {
                paddedBitmap
            } else {
                Bitmap.createBitmap(paddedBitmap, 0, 0, image.width, h)
            }
        } finally {
            image.close()
        }
    }

    private suspend fun processFrame(frame: Bitmap, cfg: LiveCaptureConfig, st: LiveCaptureState) {
        val w = frame.width
        val h = frame.height
        if (w < 120 || h < 120) return

        val required = w * h
        val pixels = reusablePixels?.takeIf { it.size == required } ?: IntArray(required).also { reusablePixels = it }
        frame.getPixels(pixels, 0, w, 0, 0, w, h)

        val nowMs = System.currentTimeMillis()
        val mask = st.controlWindowRect

        // Very dark frame check (FLAG_SECURE or black transition)
        var lumaSum = 0L
        var sampleCnt = 0
        val step = maxOf(8, w / 30)
        for (y in h / 6 until (h * 5) / 6 step step) {
            val rowOff = y * w
            for (x in 0 until w step step) {
                val px = pixels[rowOff + x]
                lumaSum += ((px shr 16) and 0xFF) + ((px shr 8) and 0xFF) + (px and 0xFF)
                sampleCnt++
            }
        }
        val avgLuma = if (sampleCnt > 0) lumaSum.toFloat() / (sampleCnt * 765f) else 0f
        val isVeryDark = avgLuma < 0.03f

        // Full-screen digest (excluding self-overlay bar) so movement OUTSIDE old ROI always triggers processing!
        var digest = cfg.mode.ordinal.toLong()
        digest = digest * 31L + (if (cfg.autoTrackRoiEnabled) 1L else 0L)
        val dxStep = maxOf(8, w / 16)
        val dyStep = maxOf(8, h / 22)
        val maskPx = mask?.let {
            intArrayOf((it.left * w).toInt(), (it.top * h).toInt(), (it.right * w).toInt(), (it.bottom * h).toInt())
        }
        for (y in dyStep until h step dyStep) {
            val rowOff = y * w
            for (x in dxStep until w step dxStep) {
                if (maskPx != null && x in maskPx[0]..maskPx[2] && y in maskPx[1]..maskPx[3]) continue
                digest = digest * 31L + pixels[rowOff + x]
            }
        }

        // Continuous Auto-ROI tracking (always active while autoTrackRoiEnabled = true)
        val palette = PieceColor.defaultForSize(cfg.paletteSize)
        var activeRoi = cfg.roi.clamped()
        var activeRows = cfg.rows
        var activeCols = cfg.cols
        var activeStrip = cfg.pipStrip
        val forceRecal = st.recalibrateTrigger != 0L

        // Sync calibration updates triggered from ViewModel (user cell correction, reset, JSON import)
        if (cfg.calibrationVersion != lastCalibrationVersion) {
            lastCalibrationVersion = cfg.calibrationVersion
            val snap = store.load()
            onlineCalibrator.loadFrom(snap.normalPrototypes, snap.assistPrototypes)
            lastFrameDigest = 0L
        }

        // Persist overlay-initiated autoTrack toggle or manual ROI nudges
        if (cfg.autoTrackRoiEnabled != lastObservedAutoTrack ||
            (!cfg.autoTrackRoiEnabled && cfg.roi != lastObservedManualRoi)
        ) {
            lastObservedAutoTrack = cfg.autoTrackRoiEnabled
            lastObservedManualRoi = if (!cfg.autoTrackRoiEnabled) cfg.roi else null
            store.update { snap ->
                snap.copy(
                    autoTrackRoiEnabled = cfg.autoTrackRoiEnabled,
                    roiPortrait = if (!cfg.autoTrackRoiEnabled) cfg.roi else snap.roiPortrait,
                    pipStrip = if (!cfg.autoTrackRoiEnabled) cfg.pipStrip else snap.pipStrip
                )
            }
        }

        if (forceRecal) {
            roiTracker.reset(activeRoi)
            pipTracker.reset()
            ocrSmoother.reset()
            stabilityTracker.reset()
            recStabilizer.reset()
            activeStrip = null
        }

        val calIntervalMs = when (st.thermalLevel) {
            ThermalLevel.NORMAL -> if (st.roiTrackingStatus == RoiTrackingStatus.LOCKED) 950L else 350L
            ThermalLevel.LIGHT -> if (st.roiTrackingStatus == RoiTrackingStatus.LOCKED) 1300L else 480L
            ThermalLevel.MODERATE -> if (st.roiTrackingStatus == RoiTrackingStatus.LOCKED) 1750L else 620L
            ThermalLevel.SEVERE -> if (st.roiTrackingStatus == RoiTrackingStatus.LOCKED) 2400L else 850L
        }
        val shouldRunAutoDetect = cfg.autoTrackRoiEnabled && (
            forceRecal ||
                st.roiTrackingStatus != RoiTrackingStatus.LOCKED ||
                lastUnknownRatio > 0.42f ||
                (nowMs - lastCalibrateTimeMs) >= calIntervalMs
            )

        if (!cfg.autoTrackRoiEnabled) {
            roiTracker.syncManualRoi(activeRoi, activeRows, activeCols)
            if (st.roiTrackingStatus != RoiTrackingStatus.MANUAL) {
                LiveCaptureSessionBus.updateState {
                    it.copy(
                        roiTrackingStatus = RoiTrackingStatus.MANUAL,
                        roiReason = "Pelacakan otomatis dijeda (Manual)"
                    )
                }
            }
        } else if (shouldRunAutoDetect && !isVeryDark) {
            lastCalibrateTimeMs = nowMs
            val cal = AutoBoardCalibrator.calibrate(
                argbPixels = pixels,
                imageWidth = w,
                imageHeight = h,
                allowGridEstimation = true,
                activePalette = palette,
                excludeTopFrac = 0.08f,
                excludeRect = mask
            )
            val decision = roiTracker.observe(cal, autoEnabled = true, nowMs = nowMs)
            activeRoi = decision.roi
            activeRows = decision.rows
            activeCols = decision.cols

            if (decision.roiShiftedSignificantly) {
                activeStrip = null
                pipTracker.reset()
                stabilityTracker.reset()
                recStabilizer.reset()
            }

            val roiChanged = decision.roi.maxEdgeDelta(cfg.roi) > 0.002f ||
                activeRows != cfg.rows || activeCols != cfg.cols ||
                decision.roiShiftedSignificantly
            if (roiChanged) {
                LiveCaptureSessionBus.updateConfig(preserveLiveParams = true) {
                    it.copy(
                        roi = activeRoi,
                        rows = activeRows,
                        cols = activeCols,
                        pipStrip = if (decision.roiShiftedSignificantly) null else it.pipStrip
                    )
                }
            }
            if (decision.shouldPersist) {
                val resKey = CalibrationSnapshot.resolutionKey(screenW, screenH)
                store.update { snap ->
                    val nextProfiles = snap.roiProfiles.toMutableMap().apply { put(resKey, activeRoi) }
                    snap.copy(
                        roiPortrait = activeRoi,
                        boardRows = activeRows,
                        boardCols = activeCols,
                        roiProfiles = nextProfiles,
                        autoTrackRoiEnabled = true
                    )
                }
            }
            LiveCaptureSessionBus.updateState { cur ->
                cur.copy(
                    roi = activeRoi,
                    roiTrackingStatus = decision.status,
                    roiConfidence = decision.confidence,
                    roiReason = decision.reason,
                    pipStrip = if (decision.roiShiftedSignificantly) null else cur.pipStrip,
                    recalibrateTrigger = if (forceRecal) 0L else cur.recalibrateTrigger,
                    recommendations = if (decision.shouldClearRecommendations) emptyList() else cur.recommendations,
                    primaryRecommendation = if (decision.shouldClearRecommendations) null else cur.primaryRecommendation,
                    status = if (decision.shouldClearRecommendations) CaptureStatus.STABILIZING else cur.status,
                    statusLine = if (decision.shouldClearRecommendations) decision.reason else cur.statusLine
                )
            }
            if (decision.shouldClearRecommendations) {
                lastFrameDigest = digest
                return
            }
        } else if (forceRecal) {
            LiveCaptureSessionBus.updateState { it.copy(recalibrateTrigger = 0L) }
        }

        val strategy = com.example.engine.StrategyProfileResolver.resolve(cfg.mode, st.effectiveParams)

        // PipReader (higher authority than OCR for move counts!)
        if (activeStrip == null && strategy.hasMoveLimit && !isVeryDark) {
            val located = PipReader.autoLocateStrip(pixels, w, h, activeRoi)
            if (located != null) {
                activeStrip = located
                LiveCaptureSessionBus.updateConfig(preserveLiveParams = true) { it.copy(pipStrip = located) }
                store.update { it.copy(pipStrip = located) }
            }
        }
        val pipResult = activeStrip?.let { strip ->
            val reading = PipReader.readStrip(pixels, w, h, strip)
            pipTracker.observe(reading, st.hudLocks.movesLocked)
        }

        // Throttled offline ML Kit OCR (every 1300 ms or forced)
        val forceOcr = st.forceOcrTrigger != 0L && (nowMs - lastOcrTimeMs > 300L)
        if (nowMs - lastOcrTimeMs >= 1300L || forceOcr) {
            lastOcrTimeMs = nowMs
            val rawHud = ocrReader.readHud(frame, activeRoi, strategy.isPvpOpponentActive || strategy.officialMode.isPvP, strategy.isHpMode)
            val smoothed = ocrSmoother.smooth(rawHud, st.hudLocks, pipsActive = pipResult?.acceptedCount != null)
            LiveCaptureSessionBus.updateState { cur ->
                val p = cur.effectiveParams
                val nextParams = p.copy(
                    currentScore = if (!cur.hudLocks.scoreLocked && smoothed.currentScore != null) smoothed.currentScore else p.currentScore,
                    targetScore = if (!cur.hudLocks.targetLocked && smoothed.targetScore != null) smoothed.targetScore else p.targetScore,
                    opponentScore = if (!cur.hudLocks.opponentScoreLocked && smoothed.opponentScore != null) smoothed.opponentScore else p.opponentScore,
                    playerHp = if (!cur.hudLocks.hpLocked && smoothed.playerHp != null) smoothed.playerHp else p.playerHp,
                    opponentHp = if (!cur.hudLocks.hpLocked && smoothed.opponentHp != null) smoothed.opponentHp else p.opponentHp,
                    turnSecondsRemaining = if (!cur.hudLocks.timerLocked && smoothed.timerSeconds != null) smoothed.timerSeconds else p.turnSecondsRemaining,
                    currentRound = smoothed.currentRound ?: p.currentRound,
                    totalRounds = smoothed.totalRounds ?: p.totalRounds,
                    movesRemaining = when {
                        cur.hudLocks.movesLocked -> p.movesRemaining
                        pipResult?.acceptedCount != null -> pipResult.acceptedCount
                        smoothed.movesRemaining != null -> smoothed.movesRemaining
                        else -> p.movesRemaining
                    },
                    movesSource = when {
                        cur.hudLocks.movesLocked -> MoveSource.MANUAL
                        pipResult?.acceptedCount != null -> MoveSource.PIPS
                        smoothed.movesRemaining != null -> MoveSource.OCR
                        else -> p.movesSource
                    }
                )
                cur.copy(
                    hudSnapshot = smoothed,
                    pipCount = pipResult?.acceptedCount ?: cur.pipCount,
                    pipTotal = pipResult?.acceptedTotal ?: cur.pipTotal,
                    effectiveParams = nextParams,
                    forceOcrTrigger = 0L
                )
            }
        } else if (pipResult?.stabilized == true && pipResult.acceptedCount != null && !st.hudLocks.movesLocked) {
            LiveCaptureSessionBus.updateState { cur ->
                cur.copy(
                    pipCount = pipResult.acceptedCount,
                    pipTotal = pipResult.acceptedTotal,
                    effectiveParams = cur.effectiveParams.copy(
                        movesRemaining = pipResult.acceptedCount,
                        movesSource = MoveSource.PIPS
                    )
                )
            }
        }

        // Skip re-sampling unchanged frames if we already have stable recommendations
        if (digest == lastFrameDigest && st.forceRecalcTrigger == 0L && !forceRecal && st.recommendations.isNotEmpty()) {
            return
        }
        lastFrameDigest = digest

        val analysis = BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = activeRoi,
            rows = activeRows,
            cols = activeCols,
            activePalette = palette,
            normalPrototypes = onlineCalibrator.normalPrototypes(),
            assistPrototypes = onlineCalibrator.assistPrototypes(),
            assistOption = cfg.assistOption,
            currentProfile = st.activeProfile,
            enableSpecialDetector = cfg.killSwitch.enableSpecialDetector,
            detectMushrooms = strategy.mushroomsEnabled || cfg.params.isMushrooms()
        )
        lastUnknownRatio = analysis.board.unknownRatio()

        val decision = stabilityTracker.observeFrame(
            board = analysis.board,
            isVeryDarkFrame = isVeryDark,
            detectedProfile = analysis.detectedProfile,
            profileMargin = analysis.profileMargin
        )

        if (decision.shouldAutoUnlockManualLocks) {
            LiveCaptureSessionBus.releaseAllLocks()
            ocrSmoother.reset()
            pipTracker.reset()
        }

        if (decision.isBlockedOrBlack) {
            LiveCaptureSessionBus.updateState {
                it.copy(
                    status = CaptureStatus.BLOCKED_SECURE,
                    statusLine = "Layar hitam / dilindungi",
                    primaryRecommendation = null
                )
            }
            return
        }

        val forceInstantEval = st.forceRecalcTrigger != 0L && !isVeryDark && lastUnknownRatio <= 0.68f
        if (!decision.isStable && !forceInstantEval) {
            LiveCaptureSessionBus.updateState {
                it.copy(
                    status = CaptureStatus.STABILIZING,
                    activeProfile = decision.profileToUse,
                    lastCapturedBoard = analysis.board,
                    lastAnalysisDetails = analysis.cellDetails,
                    statusLine = if (decision.isLobbyOrMenu) "Menunggu match..." else "Menstabilkan papan..."
                )
            }
            return
        }

        // Optional gentle online color calibration on stable high-confidence tiles (real margin + throttled persist)
        if (cfg.killSwitch.enableOnlineCalibration && (nowMs - lastProtoPersistMs) >= 10_000L) {
            var changed = false
            for (d in analysis.cellDetails) {
                val content = d.content
                if (content is com.example.model.CellContent.ColorPiece && d.confidence >= 0.93f) {
                    if (onlineCalibrator.observeHighConfidence(
                            profile = analysis.detectedProfile,
                            color = content.color,
                            sample = d.sampledHsv,
                            confidence = d.confidence,
                            margin = d.secondMargin
                        )
                    ) {
                        changed = true
                    }
                }
            }
            if (changed) {
                lastProtoPersistMs = nowMs
                store.update { snap ->
                    snap.copy(
                        normalPrototypes = onlineCalibrator.normalPrototypes(),
                        assistPrototypes = onlineCalibrator.assistPrototypes()
                    )
                }
            }
        }

        val freshState = LiveCaptureSessionBus.state.value
        val snapForRefill = store.load()
        val refillDist = if (decision.profileToUse == ColorProfileKind.ASSIST) {
            snapForRefill.refillAssist
        } else {
            snapForRefill.refillNormal
        }
        val eval = RecommendationEngineV2.evaluate(
            board = analysis.board,
            mode = cfg.mode,
            params = freshState.effectiveParams,
            killSwitch = cfg.killSwitch,
            thermalLevel = freshState.thermalLevel,
            refillDistribution = refillDist
        )

        LiveCaptureSessionBus.updateState {
            it.copy(
                activeProfile = decision.profileToUse,
                lastCapturedBoard = analysis.board,
                lastAnalysisDetails = analysis.cellDetails,
                forceRecalcTrigger = 0L
            )
        }
        applyEvaluation(analysis.board.signature(), eval)
    }

    private fun applyEvaluation(boardSig: Long, eval: EvaluationResult) {
        val best = (eval as? EvaluationResult.Recommendations)
            ?.let { recStabilizer.stabilize(boardSig, it.moves) }
        val published = LiveCaptureSessionBus.updateStateIfCurrentCaptureEvaluation(
            evaluationBoardSignature = boardSig,
            stopHandled = stopHandled
        ) { current ->
            when (eval) {
                is EvaluationResult.Recommendations -> current.copy(
                    status = CaptureStatus.RUNNING,
                    lastEvaluation = eval,
                    recommendations = eval.moves,
                    primaryRecommendation = best,
                    statusLine = best?.let { m -> "#1 ${m.swap.directionLabel()}" } ?: "Siap",
                    lastErrorReason = eval.degradedReason
                )
                is EvaluationResult.OutOfMoves -> current.copy(
                    status = CaptureStatus.RUNNING,
                    lastEvaluation = eval,
                    recommendations = emptyList(),
                    primaryRecommendation = null,
                    statusLine = eval.message
                )
                is EvaluationResult.DeadBoard -> current.copy(
                    status = CaptureStatus.RUNNING,
                    lastEvaluation = eval,
                    recommendations = emptyList(),
                    primaryRecommendation = null,
                    statusLine = eval.message
                )
                is EvaluationResult.InsufficientBoard -> current.copy(
                    status = CaptureStatus.STABILIZING,
                    lastEvaluation = eval,
                    recommendations = emptyList(),
                    primaryRecommendation = null,
                    statusLine = eval.message
                )
            }
        }
        if (!published) {
            Log.d(TAG, "Mengabaikan hasil evaluasi usang atau sesi yang sudah berhenti")
        }
    }

    private fun registerThermalListener() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val listener = PowerManager.OnThermalStatusChangedListener { status ->
                val level = when {
                    status >= PowerManager.THERMAL_STATUS_SEVERE -> ThermalLevel.SEVERE
                    status >= PowerManager.THERMAL_STATUS_MODERATE -> ThermalLevel.MODERATE
                    status >= PowerManager.THERMAL_STATUS_LIGHT -> ThermalLevel.LIGHT
                    else -> ThermalLevel.NORMAL
                }
                LiveCaptureSessionBus.updateState { it.copy(thermalLevel = level) }
            }
            thermalListener = listener
            try {
                powerManager.addThermalStatusListener(listener)
            } catch (e: Exception) {
                Log.w(TAG, "Gagal pasang thermal listener: ${e.message}")
            }
        }
    }

    private fun registerScreenOffReceiver() {
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(screenOffReceiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(screenOffReceiver, filter)
            }
            screenOffReceiverRegistered = true
        } catch (e: Exception) {
            Log.w(TAG, "Gagal daftar screen-off receiver: ${e.message}")
        }
    }

    @Synchronized
    private fun stopSelfCleanly(errorReason: String?) {
        if (stopHandled) return
        stopHandled = true
        analysisJob?.cancel()
        observerJob?.cancel()
        LiveCaptureSessionBus.clearConsent()

        val mainHandler = Handler(mainLooper)
        mainHandler.post {
            try { markerView?.takeIf { it.isAttachedToWindow }?.let { windowManager.removeView(it) } } catch (e: Exception) { Log.w(TAG, "remove marker: ${e.message}") }
            try { controlView?.takeIf { it.isAttachedToWindow }?.let { windowManager.removeView(it) } } catch (e: Exception) { Log.w(TAG, "remove control: ${e.message}") }
            markerView = null
            controlView = null
        }
        LiveCaptureSessionBus.setControlWindowRect(null)

        try { virtualDisplay?.release() } catch (e: Exception) { Log.w(TAG, "release VD: ${e.message}") }
        virtualDisplay = null
        try { imageReader?.close() } catch (e: Exception) { Log.w(TAG, "close reader: ${e.message}") }
        imageReader = null
        try {
            mediaProjection?.unregisterCallback(projectionCallback)
            mediaProjection?.stop()
        } catch (e: Exception) { Log.w(TAG, "stop MP: ${e.message}") }
        mediaProjection = null

        captureThread?.quitSafely()
        captureThread = null
        captureHandler = null

        LiveCaptureSessionBus.markServiceStopped(errorReason)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopSelfCleanly(null)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (thermalListener as? PowerManager.OnThermalStatusChangedListener)?.let {
                try { powerManager.removeThermalStatusListener(it) } catch (_: Exception) {}
            }
        }
        if (screenOffReceiverRegistered) {
            try { unregisterReceiver(screenOffReceiver) } catch (_: Exception) {}
            screenOffReceiverRegistered = false
        }
        ocrReader.close()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "LiveCaptureService"
        private const val NOTIF_ID = 2041
        const val ACTION_STOP = "com.example.action.STOP_CAPTURE"
    }
}
````

### `app/src/main/java/com/example/capture/LiveCaptureSessionBus.kt`

````kotlin
package com.example.capture

import android.content.Intent
import com.example.engine.EvaluationResult
import com.example.engine.MoveRecommendation
import com.example.model.BoardState
import com.example.model.ColorBlindAssistOption
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.HudLocks
import com.example.model.KillSwitchConfig
import com.example.model.MoveSource
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.ThermalLevel
import com.example.vision.ColorProfileKind
import com.example.vision.HudSnapshot
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.RoiTrackingStatus
import com.example.vision.SampledCellInfo
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal fun isCaptureEvaluationCurrent(
    evaluationBoardSignature: Long,
    currentBoardSignature: Long?,
    serviceRunning: Boolean,
    stopHandled: Boolean
): Boolean = !stopHandled && serviceRunning && currentBoardSignature == evaluationBoardSignature

enum class CaptureStatus(val label: String) {
    IDLE("Siap"),
    WAITING_CONSENT("Menunggu Izin"),
    RUNNING("Aktif"),
    PAUSED("Dijeda"),
    STABILIZING("Menstabilkan"),
    OPPONENT_TURN("Giliran Lawan"),
    BLOCKED_SECURE("Layar Terlindungi"),
    ERROR("Kendala")
}

data class LiveCaptureConfig(
    val mode: GameMode = GameMode.PVP_DAILY,
    val params: EventParameters = EventParameters(),
    val rows: Int = 7,
    val cols: Int = 7,
    val paletteSize: Int = 6,
    val roi: NormalizedRoi = NormalizedRoi.DEFAULT_PORTRAIT,
    val pipStrip: NormalizedPipStrip? = null,
    val assistOption: ColorBlindAssistOption = ColorBlindAssistOption.AUTO,
    val killSwitch: KillSwitchConfig = KillSwitchConfig(),
    val showCalibrationOverlay: Boolean = false,
    val autoTrackRoiEnabled: Boolean = true,
    val calibrationVersion: Long = 0L
)

data class LiveCaptureState(
    val status: CaptureStatus = CaptureStatus.IDLE,
    val isServiceRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isMarkerHidden: Boolean = false,
    val isScorePanelExpanded: Boolean = false,
    val controlXFrac: Float = 0.72f,
    val controlYFrac: Float = 0.14f,
    val controlWindowRect: NormalizedRoi? = null,
    val roi: NormalizedRoi = NormalizedRoi.DEFAULT_PORTRAIT,
    val roiTrackingStatus: RoiTrackingStatus = RoiTrackingStatus.SEARCHING,
    val roiConfidence: Int = 0,
    val roiReason: String = "Menunggu papan terbuka",
    val pipStrip: NormalizedPipStrip? = null,
    val pipCount: Int? = null,
    val pipTotal: Int? = null,
    val hudSnapshot: HudSnapshot = HudSnapshot(),
    val hudLocks: HudLocks = HudLocks(),
    val effectiveParams: EventParameters = EventParameters(),
    val activeProfile: ColorProfileKind = ColorProfileKind.NORMAL,
    val thermalLevel: ThermalLevel = ThermalLevel.NORMAL,
    val lastCapturedBoard: BoardState? = null,
    val lastAnalysisDetails: List<SampledCellInfo> = emptyList(),
    val lastEvaluation: EvaluationResult? = null,
    val recommendations: List<MoveRecommendation> = emptyList(),
    val primaryRecommendation: MoveRecommendation? = null,
    val statusLine: String = "Siap mulai",
    val lastErrorReason: String? = null,
    val forceOcrTrigger: Long = 0L,
    val forceRecalcTrigger: Long = 0L,
    val recalibrateTrigger: Long = 0L,
    val wizardBaselineHash: Int? = null,
    val setupChangedInOverlay: Boolean = false
)

/**
 * Single source of truth connecting MainActivity/ViewModel, LiveCaptureService,
 * OverlayMarkerView, and OverlayControlView. Holds the 1-time MediaProjection consent token atomically.
 */
object LiveCaptureSessionBus {

    private data class ConsentToken(val resultCode: Int, val data: Intent)

    private val pendingConsent = AtomicReference<ConsentToken?>(null)

    private val _config = MutableStateFlow(LiveCaptureConfig())
    val config: StateFlow<LiveCaptureConfig> = _config.asStateFlow()

    private val _state = MutableStateFlow(LiveCaptureState())
    val state: StateFlow<LiveCaptureState> = _state.asStateFlow()

    fun stageOneTimeConsent(resultCode: Int, data: Intent) {
        pendingConsent.set(ConsentToken(resultCode, data))
    }

    fun consumeOneTimeConsent(): Pair<Int, Intent>? {
        val token = pendingConsent.getAndSet(null) ?: return null
        return token.resultCode to token.data
    }

    fun clearConsent() {
        pendingConsent.set(null)
    }

    private fun setupSignature(params: EventParameters, mode: GameMode): Int =
        31 * params.physicalModifierHash() + mode.ordinal

    fun lockWizardBaseline(mode: GameMode, params: EventParameters) {
        val sig = setupSignature(params, mode)
        _state.update { s ->
            s.copy(
                wizardBaselineHash = sig,
                setupChangedInOverlay = false
            )
        }
    }

    fun updateConfig(preserveLiveParams: Boolean = false, transform: (LiveCaptureConfig) -> LiveCaptureConfig) {
        _config.update(transform)
        val cfg = _config.value
        _state.update { s ->
            val nextParams = if (preserveLiveParams) {
                s.effectiveParams
            } else {
                val p = s.effectiveParams
                val locks = s.hudLocks
                cfg.params.copy(
                    currentScore = if (locks.scoreLocked) p.currentScore else cfg.params.currentScore,
                    targetScore = if (locks.targetLocked) p.targetScore else cfg.params.targetScore,
                    opponentScore = if (locks.opponentScoreLocked) p.opponentScore else cfg.params.opponentScore,
                    playerHp = if (locks.hpLocked) p.playerHp else cfg.params.playerHp,
                    opponentHp = if (locks.hpLocked) p.opponentHp else cfg.params.opponentHp,
                    turnSecondsRemaining = if (locks.timerLocked) p.turnSecondsRemaining else cfg.params.turnSecondsRemaining,
                    movesRemaining = if (locks.movesLocked) p.movesRemaining else cfg.params.movesRemaining,
                    movesSource = if (locks.movesLocked) p.movesSource else cfg.params.movesSource
                )
            }
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, cfg.mode) } ?: false
            s.copy(
                roi = cfg.roi,
                pipStrip = cfg.pipStrip,
                effectiveParams = nextParams,
                setupChangedInOverlay = changed
            )
        }
    }

    fun notifyCalibrationChanged() {
        _config.update { it.copy(calibrationVersion = System.nanoTime()) }
    }

    fun updateState(transform: (LiveCaptureState) -> LiveCaptureState) {
        _state.update(transform)
    }

    fun updateStateIfCurrentCaptureEvaluation(
        evaluationBoardSignature: Long,
        stopHandled: Boolean,
        transform: (LiveCaptureState) -> LiveCaptureState
    ): Boolean {
        while (true) {
            val current = _state.value
            if (!isCaptureEvaluationCurrent(
                    evaluationBoardSignature = evaluationBoardSignature,
                    currentBoardSignature = current.lastCapturedBoard?.signature(),
                    serviceRunning = current.isServiceRunning,
                    stopHandled = stopHandled
                )
            ) return false
            if (_state.compareAndSet(current, transform(current))) return true
        }
    }

    fun togglePaused() {
        _state.update { s ->
            val next = !s.isPaused
            s.copy(
                isPaused = next,
                status = if (!s.isServiceRunning) s.status else if (next) CaptureStatus.PAUSED else CaptureStatus.RUNNING,
                statusLine = if (next) "Dijeda oleh pengguna" else "Menganalisis..."
            )
        }
    }

    fun toggleMarkerHidden() {
        _state.update { it.copy(isMarkerHidden = !it.isMarkerHidden) }
    }

    fun toggleScorePanel() {
        _state.update { it.copy(isScorePanelExpanded = !it.isScorePanelExpanded) }
    }

    fun setControlPosition(xFrac: Float, yFrac: Float) {
        _state.update {
            it.copy(
                controlXFrac = xFrac.coerceIn(0.02f, 0.90f),
                controlYFrac = yFrac.coerceIn(0.04f, 0.86f)
            )
        }
    }

    fun adjustMoves(delta: Int) {
        _state.update { s ->
            val base = s.effectiveParams.movesRemaining ?: 0
            val next = (base + delta).coerceIn(0, 45)
            val nextParams = s.effectiveParams.copy(movesRemaining = next, movesSource = MoveSource.MANUAL)
            s.copy(
                effectiveParams = nextParams,
                hudLocks = s.hudLocks.copy(movesLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
        _config.update { c ->
            val base = _state.value.effectiveParams.movesRemaining
            c.copy(params = c.params.copy(movesRemaining = base, movesSource = MoveSource.MANUAL))
        }
    }

    fun adjustScore(delta: Int) {
        _state.update { s ->
            val next = (s.effectiveParams.currentScore + delta).coerceAtLeast(0)
            s.copy(
                effectiveParams = s.effectiveParams.copy(currentScore = next),
                hudLocks = s.hudLocks.copy(scoreLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun adjustOpponentScore(delta: Int) {
        _state.update { s ->
            val next = ((s.effectiveParams.opponentScore ?: 0) + delta).coerceAtLeast(0)
            s.copy(
                effectiveParams = s.effectiveParams.copy(opponentScore = next),
                hudLocks = s.hudLocks.copy(opponentScoreLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun adjustTimer(delta: Int) {
        _state.update { s ->
            val next = ((s.effectiveParams.turnSecondsRemaining ?: 30) + delta).coerceIn(0, 300)
            s.copy(
                effectiveParams = s.effectiveParams.copy(turnSecondsRemaining = next),
                hudLocks = s.hudLocks.copy(timerLocked = true),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun toggleMutation(mutation: PermanentMutation) {
        _config.update { c ->
            val next = if (mutation in c.params.activeMutations) {
                c.params.activeMutations - mutation
            } else {
                c.params.activeMutations + mutation
            }
            c.copy(params = c.params.copy(activeMutations = next))
        }
        _state.update { s ->
            val cfg = _config.value
            val nextParams = s.effectiveParams.copy(activeMutations = cfg.params.activeMutations)
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, cfg.mode) } ?: false
            s.copy(
                effectiveParams = nextParams,
                setupChangedInOverlay = changed,
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun toggleModifier(modifier: com.example.model.ModifierId) {
        _config.update { c ->
            val modeEntry = com.example.model.OfficialModeCatalog.findById(c.params.selectedOfficialModeId)
                ?: com.example.model.OfficialModeCatalog.defaultEntryFor(c.mode)
            val next = com.example.model.OfficialModifierCatalog.applyModifierToggle(
                current = c.params.activeModifiers,
                toggled = modifier,
                overlappingModeModifier = modeEntry.overlappingModifierId
            )
            val nextPalette = when {
                com.example.model.ModifierId.SEVEN_COLORS in next -> 7
                com.example.model.ModifierId.FIVE_COLORS in next || modeEntry.overlappingModifierId == com.example.model.ModifierId.FIVE_COLORS -> 5
                else -> 6
            }
            c.copy(
                paletteSize = nextPalette,
                params = c.params.copy(activeModifiers = next)
            )
        }
        _state.update { s ->
            val cfg = _config.value
            val nextParams = s.effectiveParams.copy(activeModifiers = cfg.params.activeModifiers)
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, cfg.mode) } ?: false
            s.copy(
                effectiveParams = nextParams,
                setupChangedInOverlay = changed,
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun setHotColor(color: PieceColor?) {
        _config.update { c -> c.copy(params = c.params.copy(hotColor = color)) }
        _state.update { s ->
            val cfg = _config.value
            val nextParams = s.effectiveParams.copy(hotColor = color)
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, cfg.mode) } ?: false
            s.copy(
                effectiveParams = nextParams,
                setupChangedInOverlay = changed,
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun toggleBoosterReady() {
        val next = !_state.value.effectiveParams.isBoosterReady
        _config.update { c -> c.copy(params = c.params.copy(isBoosterReady = next)) }
        _state.update { s ->
            s.copy(
                effectiveParams = s.effectiveParams.copy(isBoosterReady = next),
                forceRecalcTrigger = System.nanoTime()
            )
        }
    }

    fun cycleMode() {
        val ordered = GameMode.entries
        val curIdx = ordered.indexOf(_config.value.mode)
        val nextMode = ordered[(curIdx + 1) % ordered.size]
        val nextEntry = com.example.model.OfficialModeCatalog.defaultEntryFor(nextMode)
        val curP = _state.value.effectiveParams
        val nextModifiers = nextEntry.overlappingModifierId?.let { curP.activeModifiers - it } ?: curP.activeModifiers
        val prelimParams = curP.copy(
            selectedOfficialModeId = nextEntry.id,
            activeModifiers = nextModifiers,
            oxygenSeconds = if (nextMode == GameMode.COSMIC_RUSH) curP.oxygenSeconds ?: 40 else null,
            playerHp = if (nextMode.isHpMode) curP.playerHp ?: 250 else null,
            opponentHp = if (nextMode.isHpMode) curP.opponentHp ?: 250 else null
        )
        val strategy = com.example.engine.StrategyProfileResolver.resolve(nextMode, prelimParams, nextEntry)
        val nextParams = prelimParams.copy(
            playerHp = if (strategy.isHpMode) prelimParams.playerHp ?: 250 else null,
            opponentHp = if (strategy.isHpMode) prelimParams.opponentHp ?: 250 else null
        )
        _config.update {
            it.copy(
                mode = nextMode,
                paletteSize = strategy.paletteSize,
                params = nextParams,
                pipStrip = if (strategy.hasMoveLimit) it.pipStrip else null
            )
        }
        _state.update { s ->
            val changed = s.wizardBaselineHash?.let { it != setupSignature(nextParams, nextMode) } ?: false
            s.copy(
                effectiveParams = nextParams,
                pipStrip = if (strategy.hasMoveLimit) s.pipStrip else null,
                setupChangedInOverlay = changed,
                forceRecalcTrigger = System.nanoTime(),
                statusLine = strategy.officialMode.displayName
            )
        }
    }

    fun nudgeRoi(dx: Float, dy: Float) {
        _config.update { c ->
            val shifted = c.roi.shifted(dx, dy)
            val shiftedPip = c.pipStrip?.shifted(dx, dy)
            c.copy(roi = shifted, pipStrip = shiftedPip, autoTrackRoiEnabled = false)
        }
        _state.update { s ->
            s.copy(
                roi = _config.value.roi,
                pipStrip = _config.value.pipStrip,
                roiTrackingStatus = RoiTrackingStatus.MANUAL,
                roiReason = "Digeser manual (otomatis dijeda)",
                forceRecalcTrigger = System.nanoTime(),
                statusLine = "Menganalisis ulang..."
            )
        }
    }

    fun setControlWindowRect(rect: NormalizedRoi?) {
        _state.update { it.copy(controlWindowRect = rect?.takeIf { r -> r.isValid() }) }
    }

    fun setAutoTrackRoi(enabled: Boolean) {
        _config.update { it.copy(autoTrackRoiEnabled = enabled) }
        _state.update { s ->
            s.copy(
                roiTrackingStatus = if (enabled) RoiTrackingStatus.SEARCHING else RoiTrackingStatus.MANUAL,
                roiReason = if (enabled) "Pelacakan otomatis aktif" else "Pelacakan otomatis dijeda (Manual)",
                recalibrateTrigger = if (enabled) System.nanoTime() else s.recalibrateTrigger
            )
        }
    }

    fun resumeAutoTrackRoi() {
        setAutoTrackRoi(true)
    }

    fun requestForceOcr() {
        _state.update { it.copy(forceOcrTrigger = System.nanoTime(), statusLine = "Baca ulang OCR...") }
    }

    fun forceInstantScan() {
        _state.update {
            it.copy(
                forceRecalcTrigger = System.nanoTime(),
                status = CaptureStatus.RUNNING,
                statusLine = "Memindai seketika..."
            )
        }
    }

    fun toggleShowCalibrationOverlay() {
        _config.update { it.copy(showCalibrationOverlay = !it.showCalibrationOverlay) }
    }

    fun setShowCalibrationOverlay(show: Boolean) {
        _config.update { it.copy(showCalibrationOverlay = show) }
    }

    fun requestRecalibrate() {
        _config.update { it.copy(pipStrip = null, autoTrackRoiEnabled = true) }
        _state.update {
            it.copy(
                pipStrip = null,
                roiTrackingStatus = RoiTrackingStatus.SEARCHING,
                roiReason = "Memindai ulang papan...",
                recalibrateTrigger = System.nanoTime(),
                forceRecalcTrigger = System.nanoTime(),
                statusLine = "Deteksi ulang papan & titik..."
            )
        }
    }

    fun resetControlPosition() {
        _state.update {
            it.copy(
                controlXFrac = 0.72f,
                controlYFrac = 0.14f,
                statusLine = "Posisi bar melayang direset"
            )
        }
    }

    fun releaseAllLocks() {
        _state.update { s ->
            s.copy(
                hudLocks = HudLocks(),
                effectiveParams = s.effectiveParams.copy(
                    movesSource = if (s.pipCount != null) MoveSource.PIPS else MoveSource.OCR
                ),
                statusLine = "Semua kunci dilepas",
                forceOcrTrigger = System.nanoTime()
            )
        }
    }

    fun markServiceStopped(reason: String? = null) {
        _state.update { s ->
            s.copy(
                isServiceRunning = false,
                isPaused = false,
                isScorePanelExpanded = false,
                status = if (reason != null) CaptureStatus.ERROR else CaptureStatus.IDLE,
                statusLine = reason ?: "Dihentikan",
                lastErrorReason = reason
            )
        }
    }
}
````

### `app/src/main/java/com/example/capture/OverlayControlView.kt`

````kotlin
package com.example.capture

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.engine.EvaluationResult
import com.example.engine.StrategyProfileResolver
import com.example.model.BoosterCatalog
import com.example.model.ModifierId
import com.example.model.OfficialModifierCatalog
import com.example.model.PermanentMutation
import com.example.model.PerkCatalog
import com.example.model.PieceColor
import com.example.vision.RoiTrackingStatus
import kotlin.math.abs

/**
 * Touchable, draggable overlay control bar snapped outside the board ROI,
 * with a compact 1-tap action strip (Jeda, Peek, Mode, Skor, Stop) and an
 * expandable Score Panel displaying the live #1 recommendation summary,
 * HUD +/- adjusters, lock indicators, quick Permanent Mutations, and ROI nudge.
 */
@SuppressLint("SetTextI18n")
class OverlayControlView(
    context: Context,
    private val onDragMoved: (dxPx: Float, dyPx: Float) -> Unit,
    private val onDragFinished: () -> Unit,
    private val onStopRequested: () -> Unit,
    private val onPanelToggled: () -> Unit
) : LinearLayout(context) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Int): Int = (value * density).toInt()

    private val barContainer: LinearLayout
    private val panelScrollView: ScrollView
    private val panelContainer: LinearLayout

    private val pauseBtn: TextView
    private val peekBtn: TextView
    private val scanBtn: TextView
    private val modeBtn: TextView
    private val scoreBtn: TextView
    private val stopBtn: TextView

    private val bestSummaryText: TextView
    private val activeSetupText: TextView
    private val setupWarningText: TextView
    private val singleAppNoticeText: TextView
    private val movesValueText: TextView
    private val scoreValueText: TextView
    private val oppScoreValueText: TextView
    private val timerValueText: TextView
    private val lockHintText: TextView
    private val boosterReadyBtn: TextView
    private val roiGridBtn: TextView
    private val autoTrackBtn: TextView
    private val roiStatusText: TextView
    private val mushroomsChip: TextView
    private val mutationChips = mutableMapOf<PermanentMutation, TextView>()
    private val hotColorChips = mutableMapOf<PieceColor, TextView>()

    private var lastTouchRawX = 0f
    private var lastTouchRawY = 0f
    private var dragging = false

    init {
        orientation = VERTICAL
        gravity = Gravity.END

        // Compact draggable pill bar
        barContainer = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillBg("#E8171C24", "#2E3746", 20f)
            setPadding(dp(6), dp(4), dp(6), dp(4))
        }

        val handle = TextView(context).apply {
            text = "⋮⋮"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 15f
            setPadding(dp(6), dp(8), dp(6), dp(8))
            contentDescription = "Geser bar kontrol overlay"
            setOnTouchListener { _, event -> handleDragTouch(event) }
        }
        barContainer.addView(handle)

        pauseBtn = makeChipButton("Jeda", "#38BDF8") { LiveCaptureSessionBus.togglePaused() }
        peekBtn = makeChipButton("Intip", "#F1F5F9") { LiveCaptureSessionBus.toggleMarkerHidden() }
        scanBtn = makeChipButton("Pindai", "#38BDF8") { LiveCaptureSessionBus.forceInstantScan() }
        modeBtn = makeChipButton("Mode", "#F1F5F9") { LiveCaptureSessionBus.cycleMode() }
        scoreBtn = makeChipButton("Skor", "#FBBF24") { onPanelToggled() }
        stopBtn = makeChipButton("Stop", "#FB923C") { onStopRequested() }

        barContainer.addView(pauseBtn)
        barContainer.addView(peekBtn)
        barContainer.addView(scanBtn)
        barContainer.addView(modeBtn)
        barContainer.addView(scoreBtn)
        barContainer.addView(stopBtn)
        addView(barContainer)

        // Expandable Score / Correction Panel inside vertical ScrollView
        val maxPanelH = (resources.displayMetrics.heightPixels * 0.56f).toInt().coerceAtLeast(dp(260))
        panelScrollView = object : ScrollView(context) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val cappedH = MeasureSpec.makeMeasureSpec(maxPanelH, MeasureSpec.AT_MOST)
                super.onMeasure(widthMeasureSpec, cappedH)
            }
        }.apply {
            isVerticalScrollBarEnabled = true
            visibility = View.GONE
            background = pillBg("#F2171C24", "#2E3746", 16f)
        }
        val panelLp = LayoutParams(dp(300), LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(6)
        }
        panelScrollView.layoutParams = panelLp

        panelContainer = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
        }
        panelScrollView.addView(panelContainer)

        bestSummaryText = TextView(context).apply {
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            text = "#1 Menunggu papan..."
            setPadding(0, 0, 0, dp(4))
        }
        panelContainer.addView(bestSummaryText)

        activeSetupText = TextView(context).apply {
            setTextColor(Color.parseColor("#CBD5E1"))
            textSize = 10.5f
            text = "Setup: -"
            setPadding(0, 0, 0, dp(4))
        }
        panelContainer.addView(activeSetupText)

        setupWarningText = TextView(context).apply {
            setTextColor(Color.parseColor("#FB923C"))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            visibility = View.GONE
            text = "⚠ Setup berubah dari konfirmasi Wizard"
            setPadding(0, 0, 0, dp(4))
        }
        panelContainer.addView(setupWarningText)

        singleAppNoticeText = TextView(context).apply {
            setTextColor(Color.parseColor("#FB923C"))
            textSize = 10.5f
            typeface = Typeface.DEFAULT_BOLD
            visibility = View.GONE
            text = "ℹ Jika layar gelap / saran kosong: pilih Match Masters di dialog Android atau ganti ke Rekam Seluruh Layar"
            setPadding(0, 0, 0, dp(4))
        }
        panelContainer.addView(singleAppNoticeText)

        lockHintText = TextView(context).apply {
            setTextColor(Color.parseColor("#FBBF24"))
            textSize = 11f
            visibility = View.GONE
            setPadding(0, 0, 0, dp(4))
        }
        panelContainer.addView(lockHintText)

        movesValueText = addStepperRow("Langkah", { LiveCaptureSessionBus.adjustMoves(-1) }, { LiveCaptureSessionBus.adjustMoves(1) })
        scoreValueText = addStepperRow("Skor", { LiveCaptureSessionBus.adjustScore(-25) }, { LiveCaptureSessionBus.adjustScore(25) })
        oppScoreValueText = addStepperRow("Lawan", { LiveCaptureSessionBus.adjustOpponentScore(-25) }, { LiveCaptureSessionBus.adjustOpponentScore(25) })
        timerValueText = addStepperRow("Timer", { LiveCaptureSessionBus.adjustTimer(-5) }, { LiveCaptureSessionBus.adjustTimer(5) })

        // Quick actions row: Booster Siap + OCR + Lepas Kunci
        val actionRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(6), 0, dp(4))
        }
        boosterReadyBtn = makeChipButton("Booster", "#94A3B8") { LiveCaptureSessionBus.toggleBoosterReady() }
        val ocrBtn = makeChipButton("OCR", "#38BDF8") { LiveCaptureSessionBus.requestForceOcr() }
        val unlockBtn = makeChipButton("Lepas Kunci", "#FBBF24") { LiveCaptureSessionBus.releaseAllLocks() }
        actionRow.addView(boosterReadyBtn)
        actionRow.addView(ocrBtn)
        actionRow.addView(unlockBtn)
        panelContainer.addView(actionRow)

        // Live ROI tracking diagnostic status
        roiStatusText = TextView(context).apply {
            text = "ROI: Mencari papan..."
            setTextColor(Color.parseColor("#FBBF24"))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(2))
        }
        panelContainer.addView(roiStatusText)

        // Calibration & Re-detect row
        val calRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(2), 0, dp(4))
        }
        autoTrackBtn = makeChipButton("Auto ROI ✓", "#0E1116") {
            val cur = LiveCaptureSessionBus.config.value.autoTrackRoiEnabled
            LiveCaptureSessionBus.setAutoTrackRoi(!cur)
        }
        roiGridBtn = makeChipButton("Grid", "#94A3B8") { LiveCaptureSessionBus.toggleShowCalibrationOverlay() }
        val recalBtn = makeChipButton("Deteksi Ulang", "#38BDF8") { LiveCaptureSessionBus.requestRecalibrate() }
        calRow.addView(autoTrackBtn)
        calRow.addView(roiGridBtn)
        calRow.addView(recalBtn)
        panelContainer.addView(calRow)

        // Short symbol & lock legend for quick reference in-game
        val legendTv = TextView(context).apply {
            text = "Simbol: ○→▶ geser biasa • ◆↔◆ kombo 2 special\nKetuk +/− untuk koreksi & kunci angka manual"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 10f
            setPadding(0, dp(2), 0, dp(4))
        }
        panelContainer.addView(legendTv)

        // Permanent Mutation quick toggles
        val mutLabel = TextView(context).apply {
            text = "Mutasi Aktif"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 11f
            setPadding(0, dp(4), 0, dp(2))
        }
        panelContainer.addView(mutLabel)
        val mutScroll = HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false }
        val mutRow = LinearLayout(context).apply { orientation = HORIZONTAL }
        mushroomsChip = makePanelChipButton("Jamur", "#94A3B8") {
            LiveCaptureSessionBus.toggleModifier(ModifierId.MUSHROOMS)
        }
        mutRow.addView(mushroomsChip)
        val quickMutations = listOf(
            PermanentMutation.BOMBS_ON_REFILL,
            PermanentMutation.BOMBS_BIGGER_BLAST,
            PermanentMutation.AUTO_EXPLODE_SPECIALS,
            PermanentMutation.HORIZONTAL_ROW_BLAST,
            PermanentMutation.VERTICAL_COL_BLAST
        )
        for (m in quickMutations) {
            val chip = makePanelChipButton(m.shortTag, "#94A3B8") { LiveCaptureSessionBus.toggleMutation(m) }
            mutationChips[m] = chip
            mutRow.addView(chip)
        }
        mutScroll.addView(mutRow)
        panelContainer.addView(mutScroll)

        // Hot color quick selector
        val hotLabel = TextView(context).apply {
            text = "Hot Color"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 11f
            setPadding(0, dp(4), 0, dp(2))
        }
        panelContainer.addView(hotLabel)
        val hotRow = LinearLayout(context).apply { orientation = HORIZONTAL }
        for (c in listOf(PieceColor.RED, PieceColor.ORANGE, PieceColor.YELLOW, PieceColor.GREEN, PieceColor.BLUE, PieceColor.PURPLE)) {
            val chip = makeChipButton(c.symbol, "#94A3B8") {
                val cur = LiveCaptureSessionBus.state.value.effectiveParams.hotColor
                LiveCaptureSessionBus.setHotColor(if (cur == c) null else c)
            }
            hotColorChips[c] = chip
            hotRow.addView(chip)
        }
        panelContainer.addView(hotRow)

        // Tiny ROI nudge row
        val nudgeRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, 0)
        }
        nudgeRow.addView(TextView(context).apply {
            text = "ROI:"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 11f
            setPadding(0, 0, dp(4), 0)
        })
        nudgeRow.addView(makeChipButton("↑", "#F1F5F9") { LiveCaptureSessionBus.nudgeRoi(0f, -0.015f) })
        nudgeRow.addView(makeChipButton("↓", "#F1F5F9") { LiveCaptureSessionBus.nudgeRoi(0f, 0.015f) })
        nudgeRow.addView(makeChipButton("←", "#F1F5F9") { LiveCaptureSessionBus.nudgeRoi(-0.015f, 0f) })
        nudgeRow.addView(makeChipButton("→", "#F1F5F9") { LiveCaptureSessionBus.nudgeRoi(0.015f, 0f) })
        panelContainer.addView(nudgeRow)

        addView(panelScrollView)
    }

    private fun handleDragTouch(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchRawX = event.rawX
                lastTouchRawY = event.rawY
                dragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - lastTouchRawX
                val dy = event.rawY - lastTouchRawY
                if (abs(dx) > 4f || abs(dy) > 4f) dragging = true
                if (dragging) {
                    onDragMoved(dx, dy)
                    lastTouchRawX = event.rawX
                    lastTouchRawY = event.rawY
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (dragging) onDragFinished()
                dragging = false
                return true
            }
        }
        return false
    }

    private fun makeChipButton(label: String, textHex: String, onClick: () -> Unit): TextView =
        TextView(context).apply {
            text = label
            setTextColor(Color.parseColor(textHex))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            minHeight = dp(44)
            minWidth = dp(44)
            setPadding(dp(8), dp(6), dp(8), dp(6))
            background = pillBg("#212834", "#2E3746", 10f)
            val lp = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginStart = dp(3)
                marginEnd = dp(3)
            }
            layoutParams = lp
            setOnClickListener { onClick() }
        }

    private fun makePanelChipButton(label: String, textHex: String, onClick: () -> Unit): TextView =
        makeChipButton(label, textHex, onClick).apply {
            minHeight = dp(48)
            minWidth = dp(48)
        }

    private fun addStepperRow(label: String, onMinus: () -> Unit, onPlus: () -> Unit): TextView {
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(2), 0, dp(2))
        }
        val title = TextView(context).apply {
            text = label
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 12f
            layoutParams = LayoutParams(dp(64), LayoutParams.WRAP_CONTENT)
        }
        val valueTv = TextView(context).apply {
            setTextColor(Color.parseColor("#F1F5F9"))
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        }
        val minusBtn = makePanelChipButton("−", "#F1F5F9", onMinus)
        val plusBtn = makePanelChipButton("+", "#38BDF8", onPlus)
        row.addView(title)
        row.addView(minusBtn)
        row.addView(valueTv)
        row.addView(plusBtn)
        panelContainer.addView(row)
        return valueTv
    }

    fun render(state: LiveCaptureState, config: LiveCaptureConfig) {
        pauseBtn.text = if (state.isPaused) "Lanjut" else "Jeda"
        pauseBtn.setTextColor(Color.parseColor(if (state.isPaused) "#FBBF24" else "#38BDF8"))
        peekBtn.text = if (state.isMarkerHidden) "Intip: ON" else "Intip"
        if (state.isMarkerHidden) {
            peekBtn.setTextColor(Color.parseColor("#0E1116"))
            peekBtn.background = pillBg("#FBBF24", "#FBBF24", 10f)
        } else {
            peekBtn.setTextColor(Color.parseColor("#F1F5F9"))
            peekBtn.background = pillBg("#212834", "#2E3746", 10f)
        }
        val p = state.effectiveParams
        val strategy = StrategyProfileResolver.resolve(config.mode, p)
        modeBtn.text = strategy.officialMode.displayName.take(12)

        panelScrollView.visibility = if (state.isScorePanelExpanded) View.VISIBLE else View.GONE

        val best = state.primaryRecommendation
        bestSummaryText.text = if (best != null) {
            val evText = best.pointsEv?.let { " • Rata %.0f".format(it) } ?: ""
            val badge = if (best.badgeTag.isNotEmpty()) " [${best.badgeTag}]" else ""
            val chain = buildString {
                append("Pasti ${best.simulation.guaranteedCascadeWaves} gel.")
                val chance = best.extraCascadeProbability
                val samples = best.mcSampleCount
                if (chance != null && samples != null) {
                    append(" • refill sampel %.0f%% (n=%d)".format(chance * 100.0, samples))
                }
                if (best.chainDepthMean != null) {
                    append(" • kedalaman μ %.1f / P90 %.1f".format(best.chainDepthMean, best.chainDepthP90 ?: best.chainDepthMean))
                }
            }
            val reason = best.reasons.firstOrNull()?.let { "Alasan: $it" } ?: "Alasan: evaluasi papan"
            val timing = (state.lastEvaluation as? EvaluationResult.Recommendations)?.timingAdvice?.shortChip
            "#1 ${best.swap.directionLabel()}$badge$evText\n$chain\n$reason${timing?.let { "\n$it" } ?: ""}"
        } else {
            "#1 ${state.statusLine}"
        }

        val modSummary = if (strategy.effectiveModifiers.isEmpty()) {
            "Tanpa Mod"
        } else {
            strategy.effectiveModifiers.joinToString(", ") { mod ->
                OfficialModifierCatalog.findById(mod)?.displayName ?: mod.displayName
            }
        }
        val boosterName = p.activeBoosterId?.let { BoosterCatalog.findById(it)?.name } ?: "-"
        val perkNames = p.selectedPerkIds?.let { (p1, p2) ->
            val n1 = PerkCatalog.findById(p1)?.name ?: p1
            val n2 = PerkCatalog.findById(p2)?.name ?: p2
            "$n1 + $n2"
        } ?: "-"
        activeSetupText.text = "${strategy.officialMode.displayName} • $modSummary\nBooster: $boosterName • Perk: $perkNames\nStrategi: ${strategy.strategySummaryTag}"
        setupWarningText.visibility = if (state.setupChangedInOverlay) View.VISIBLE else View.GONE
        singleAppNoticeText.visibility = if (state.status == CaptureStatus.BLOCKED_SECURE || state.statusLine.contains("hitam", ignoreCase = true) || state.statusLine.contains("terlindungi", ignoreCase = true)) View.VISIBLE else View.GONE

        val locks = state.hudLocks
        movesValueText.text = "${p.movesRemaining ?: "-"} [${p.movesSource.badge}]${if (locks.movesLocked) " 🔒" else ""}"
        scoreValueText.text = "${p.currentScore}${p.targetScore?.let { "/$it" } ?: ""}${if (locks.scoreLocked) " 🔒" else ""}"
        oppScoreValueText.text = "${p.opponentScore ?: "-"}${if (locks.opponentScoreLocked) " 🔒" else ""}"
        timerValueText.text = "${p.turnSecondsRemaining ?: "-"}d${if (locks.timerLocked) " 🔒" else ""}"

        if (locks.anyLocked) {
            lockHintText.visibility = View.VISIBLE
            lockHintText.text = "Terkunci: koreksi manual aktif (otomatis dilepas saat match baru)"
        } else {
            lockHintText.visibility = View.GONE
        }

        boosterReadyBtn.setTextColor(Color.parseColor(if (p.isBoosterReady) "#38BDF8" else "#94A3B8"))
        boosterReadyBtn.text = if (p.isBoosterReady) "Booster ✓" else "Booster"

        val confSuffix = if (state.roiConfidence > 0) " • ${state.roiConfidence}%" else ""
        roiStatusText.text = "ROI: ${state.roiTrackingStatus.label}$confSuffix (${config.rows}×${config.cols})"
        roiStatusText.setTextColor(
            Color.parseColor(
                when (state.roiTrackingStatus) {
                    RoiTrackingStatus.LOCKED -> "#38BDF8"
                    RoiTrackingStatus.MANUAL -> "#CBD5E1"
                    else -> "#FBBF24"
                }
            )
        )

        autoTrackBtn.text = if (config.autoTrackRoiEnabled) "Auto ROI ✓" else "Auto: OFF"
        autoTrackBtn.setTextColor(Color.parseColor(if (config.autoTrackRoiEnabled) "#0E1116" else "#FBBF24"))
        autoTrackBtn.background = pillBg(if (config.autoTrackRoiEnabled) "#38BDF8" else "#212834", "#2E3746", 10f)

        roiGridBtn.text = if (config.showCalibrationOverlay) "Grid ✓" else "Grid"
        roiGridBtn.setTextColor(Color.parseColor(if (config.showCalibrationOverlay) "#0E1116" else "#94A3B8"))
        roiGridBtn.background = pillBg(if (config.showCalibrationOverlay) "#38BDF8" else "#212834", "#2E3746", 10f)

        val mushroomsActive = p.isMushrooms()
        mushroomsChip.text = if (mushroomsActive) "Jamur ✓" else "Jamur"
        mushroomsChip.setTextColor(Color.parseColor(if (mushroomsActive) "#0E1116" else "#94A3B8"))
        mushroomsChip.background = pillBg(if (mushroomsActive) "#FBBF24" else "#212834", "#2E3746", 10f)

        for ((mut, view) in mutationChips) {
            val active = mut in p.activeMutations
            view.setTextColor(Color.parseColor(if (active) "#0E1116" else "#94A3B8"))
            view.background = pillBg(if (active) "#38BDF8" else "#212834", "#2E3746", 10f)
        }
        for ((color, view) in hotColorChips) {
            val active = p.hotColor == color
            view.setTextColor(Color.parseColor(if (active) "#0E1116" else "#F1F5F9"))
            view.background = pillBg(if (active) "#FBBF24" else "#212834", "#2E3746", 10f)
        }
    }

    private fun pillBg(fillHex: String, strokeHex: String, radiusDp: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            setStroke(dp(1), Color.parseColor(strokeHex))
            cornerRadius = radiusDp * density
        }
}
````

### `app/src/main/java/com/example/capture/OverlayMarkerView.kt`

````kotlin
package com.example.capture

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.util.DisplayMetrics
import android.view.Display
import android.view.View
import com.example.model.MoveZone
import com.example.vision.NormalizedPipStrip
import com.example.vision.RoiTrackingStatus
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Non-touchable tactical overlay marker drawn over the Match Masters board.
 * Uses double-stroke outlines (#0E1116 outer + #38BDF8/#FBBF24/#FB923C inner)
 * with color-blind-safe shapes: ○ → ▶ for normal swaps, ◆ ↔ ◆ for 2-special combos,
 * plus subtle ghost-cascade dots and a LAST! corner ring when moves == 1.
 */
class OverlayMarkerView(context: Context) : View(context) {

    private var state: LiveCaptureState = LiveCaptureState()
    private var config: LiveCaptureConfig = LiveCaptureConfig()

    private val darkStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0E1116")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val innerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8")
        style = Paint.Style.STROKE
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9938BDF8")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    private val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DD0E1116")
        style = Paint.Style.FILL
    }

    private val pillBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F1F5F9")
        textSize = 32f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val arrowPath = Path()
    private val diamondPath = Path()
    private val rectF = RectF()
    private val locOnScreen = IntArray(2)
    private var cachedFullW = 0f
    private var cachedFullH = 0f
    private val thinFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    init {
        alpha = 0.72f
    }

    private fun refreshDisplayBounds() {
        val dm = DisplayMetrics()
        val disp = context.getSystemService(DisplayManager::class.java)?.getDisplay(Display.DEFAULT_DISPLAY)
        @Suppress("DEPRECATION")
        disp?.getRealMetrics(dm)
        cachedFullW = dm.widthPixels.toFloat()
        cachedFullH = dm.heightPixels.toFloat()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        refreshDisplayBounds()
    }

    override fun onConfigurationChanged(newConfig: Configuration?) {
        super.onConfigurationChanged(newConfig)
        refreshDisplayBounds()
    }

    fun render(newState: LiveCaptureState, newConfig: LiveCaptureConfig) {
        state = newState
        config = newConfig
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val viewW = width.toFloat()
        val viewH = height.toFloat()
        if (viewW <= 0f || viewH <= 0f) return

        // Peek toggle hides visuals temporarily without stopping capture
        if (state.isMarkerHidden) return

        // Align normalized 0..1 coordinates to cached FULL physical display (compensating cutout/status bar offset)
        if (cachedFullW <= 0f || cachedFullH <= 0f) {
            refreshDisplayBounds()
        }
        val fullW = if (cachedFullW > 0f) cachedFullW else viewW
        val fullH = if (cachedFullH > 0f) cachedFullH else viewH
        getLocationOnScreen(locOnScreen)
        val offX = locOnScreen[0].toFloat()
        val offY = locOnScreen[1].toFloat()

        val roi = state.roi.clamped()
        val roiL = roi.left * fullW - offX
        val roiT = roi.top * fullH - offY
        val roiR = roi.right * fullW - offX
        val roiB = roi.bottom * fullH - offY
        val cellW = (roiR - roiL) / config.cols.coerceAtLeast(1)
        val cellH = (roiB - roiT) / config.rows.coerceAtLeast(1)

        val moveZone = state.effectiveParams.moveZone(config.mode)
        val roiTrackColor = when (state.roiTrackingStatus) {
            RoiTrackingStatus.LOCKED -> Color.parseColor("#38BDF8")
            RoiTrackingStatus.SEARCHING,
            RoiTrackingStatus.TRACKING,
            RoiTrackingStatus.HOLDING -> Color.parseColor("#FBBF24")
            RoiTrackingStatus.MANUAL -> Color.parseColor("#CBD5E1")
        }

        // Always draw subtle thin ROI frame & corner ticks so user immediately sees LOCKED vs SEARCHING
        drawThinRoiFrame(canvas, roiL, roiT, roiR, roiB, roiTrackColor, dashed = state.roiTrackingStatus != RoiTrackingStatus.LOCKED && state.roiTrackingStatus != RoiTrackingStatus.MANUAL)

        // Optional calibration preview grid + pip markers
        if (config.showCalibrationOverlay) {
            drawCalibrationGrid(canvas, roiL, roiT, roiR, roiB, config.rows, config.cols)
            state.pipStrip?.let { drawPipOverlay(canvas, fullW, fullH, offX, offY, it) }
        }

        val accentHex = when {
            moveZone == MoveZone.LAST -> "#FB923C"
            state.primaryRecommendation?.isSpecialCombo == true -> "#FBBF24"
            moveZone == MoveZone.CRITICAL -> "#FBBF24"
            else -> "#38BDF8"
        }
        val accentColor = Color.parseColor(accentHex)

        // Draw LAST! corner warning ring around ROI
        if (moveZone == MoveZone.LAST) {
            drawCornerRing(canvas, roiL, roiT, roiR, roiB, accentColor)
        }

        // Hide move arrows when paused or searching
        val best = state.primaryRecommendation ?: return
        if (state.status == CaptureStatus.PAUSED ||
            state.status == CaptureStatus.BLOCKED_SECURE ||
            state.roiTrackingStatus == RoiTrackingStatus.SEARCHING
        ) return

        // Subtle ghost-cascade preview dots (never obscuring piece colors)
        fillPaint.color = Color.argb(65, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
        val dotR = min(cellW, cellH) * 0.14f
        for (coord in best.clearedCoords) {
            val cx = roiL + (coord.col + 0.5f) * cellW
            val cy = roiT + (coord.row + 0.5f) * cellH
            canvas.drawCircle(cx, cy, dotR, fillPaint)
        }

        val ax = roiL + (best.swap.a.col + 0.5f) * cellW
        val ay = roiT + (best.swap.a.row + 0.5f) * cellH
        val bx = roiL + (best.swap.b.col + 0.5f) * cellW
        val by = roiT + (best.swap.b.row + 0.5f) * cellH
        val baseR = min(cellW, cellH) * 0.30f

        // Double-stroke connector line
        darkStroke.strokeWidth = 14f
        innerStroke.strokeWidth = 7f
        innerStroke.color = accentColor
        canvas.drawLine(ax, ay, bx, by, darkStroke)
        canvas.drawLine(ax, ay, bx, by, innerStroke)

        if (best.isSpecialCombo) {
            // Double-diamond combo indicator ◆ ↔ ◆
            drawDiamond(canvas, ax, ay, baseR * 0.85f, accentColor)
            drawDiamond(canvas, bx, by, baseR * 0.85f, accentColor)
        } else {
            // Normal swap indicator ○ → ▶
            darkStroke.strokeWidth = 12f
            innerStroke.strokeWidth = 6f
            canvas.drawCircle(ax, ay, baseR * 0.55f, darkStroke)
            canvas.drawCircle(ax, ay, baseR * 0.55f, innerStroke)
            drawArrowHead(canvas, ax, ay, bx, by, baseR * 0.72f, accentColor)
        }

        // Small badge next to the arrow if target-achiever or 0-netto (clamped to viewport)
        if (best.badgeTag.isNotEmpty()) {
            textPaint.textSize = 26f
            val tw = textPaint.measureText(best.badgeTag)
            val halfW = tw / 2f + 14f
            val badgeX = ((ax + bx) * 0.5f).coerceIn(halfW + 8f, (viewW - halfW - 8f).coerceAtLeast(halfW + 8f))
            val badgeY = (min(ay, by) - baseR * 0.95f).coerceIn(40f, (viewH - 18f).coerceAtLeast(40f))
            rectF.set(badgeX - halfW, badgeY - 28f, badgeX + halfW, badgeY + 10f)
            pillBorderPaint.color = accentColor
            canvas.drawRoundRect(rectF, 14f, 14f, pillBgPaint)
            canvas.drawRoundRect(rectF, 14f, 14f, pillBorderPaint)
            canvas.drawText(best.badgeTag, badgeX - tw / 2f, badgeY, textPaint)
        }
    }

    private fun drawThinRoiFrame(
        canvas: Canvas,
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        color: Int,
        dashed: Boolean
    ) {
        rectF.set(l, t, r, b)
        thinFramePaint.color = Color.argb(135, Color.red(color), Color.green(color), Color.blue(color))
        thinFramePaint.strokeWidth = 2.5f
        thinFramePaint.pathEffect = if (dashed) DashPathEffect(floatArrayOf(14f, 10f), 0f) else null
        canvas.drawRect(rectF, thinFramePaint)
        thinFramePaint.pathEffect = null

        // Subtle crisp corner ticks for instant visual lock feedback
        val tick = 24f
        thinFramePaint.color = color
        thinFramePaint.strokeWidth = 5f
        canvas.drawLine(l, t, l + tick, t, thinFramePaint)
        canvas.drawLine(l, t, l, t + tick, thinFramePaint)
        canvas.drawLine(r - tick, t, r, t, thinFramePaint)
        canvas.drawLine(r, t, r, t + tick, thinFramePaint)
        canvas.drawLine(l, b, l + tick, b, thinFramePaint)
        canvas.drawLine(l, b - tick, l, b, thinFramePaint)
        canvas.drawLine(r - tick, b, r, b, thinFramePaint)
        canvas.drawLine(r, b - tick, r, b, thinFramePaint)
    }

    private fun drawCalibrationGrid(
        canvas: Canvas,
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        rows: Int,
        cols: Int
    ) {
        rectF.set(l, t, r, b)
        canvas.drawRect(rectF, dashPaint)
        val cw = (r - l) / cols.coerceAtLeast(1)
        val ch = (b - t) / rows.coerceAtLeast(1)
        for (i in 1 until cols) {
            canvas.drawLine(l + i * cw, t, l + i * cw, b, gridPaint)
        }
        for (j in 1 until rows) {
            canvas.drawLine(l, t + j * ch, r, t + j * ch, gridPaint)
        }
    }

    private fun drawPipOverlay(canvas: Canvas, fullW: Float, fullH: Float, offX: Float, offY: Float, strip: NormalizedPipStrip) {
        val radius = (strip.dotRadiusFrac * fullW).coerceIn(8f, 28f)
        for (i in 0 until strip.totalSlots) {
            val (fx, fy) = strip.dotCenter(i)
            val cx = fx * fullW - offX
            val cy = fy * fullH - offY
            darkStroke.strokeWidth = 6f
            innerStroke.strokeWidth = 3f
            innerStroke.color = Color.parseColor("#FBBF24")
            canvas.drawCircle(cx, cy, radius, darkStroke)
            canvas.drawCircle(cx, cy, radius, innerStroke)
        }
    }

    private fun drawCornerRing(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int) {
        val len = 46f
        darkStroke.strokeWidth = 14f
        innerStroke.strokeWidth = 7f
        innerStroke.color = color
        val corners = listOf(
            floatArrayOf(l, t + len, l, t, l + len, t),
            floatArrayOf(r - len, t, r, t, r, t + len),
            floatArrayOf(l, b - len, l, b, l + len, b),
            floatArrayOf(r - len, b, r, b, r, b - len)
        )
        for (c in corners) {
            val path = Path().apply {
                moveTo(c[0], c[1])
                lineTo(c[2], c[3])
                lineTo(c[4], c[5])
            }
            canvas.drawPath(path, darkStroke)
            canvas.drawPath(path, innerStroke)
        }
    }

    private fun drawDiamond(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        diamondPath.reset()
        diamondPath.moveTo(cx, cy - r)
        diamondPath.lineTo(cx + r, cy)
        diamondPath.lineTo(cx, cy + r)
        diamondPath.lineTo(cx - r, cy)
        diamondPath.close()
        darkStroke.strokeWidth = 12f
        innerStroke.strokeWidth = 5f
        innerStroke.color = color
        fillPaint.color = Color.argb(180, Color.red(color), Color.green(color), Color.blue(color))
        canvas.drawPath(diamondPath, fillPaint)
        canvas.drawPath(diamondPath, darkStroke)
        canvas.drawPath(diamondPath, innerStroke)
    }

    private fun drawArrowHead(
        canvas: Canvas,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float,
        headSize: Float,
        color: Int
    ) {
        val angle = atan2((by - ay).toDouble(), (bx - ax).toDouble())
        val p1x = (bx - headSize * cos(angle - 0.55)).toFloat()
        val p1y = (by - headSize * sin(angle - 0.55)).toFloat()
        val p2x = (bx - headSize * cos(angle + 0.55)).toFloat()
        val p2y = (by - headSize * sin(angle + 0.55)).toFloat()

        arrowPath.reset()
        arrowPath.moveTo(bx, by)
        arrowPath.lineTo(p1x, p1y)
        arrowPath.lineTo(p2x, p2y)
        arrowPath.close()

        fillPaint.color = color
        darkStroke.strokeWidth = 8f
        canvas.drawPath(arrowPath, darkStroke)
        canvas.drawPath(arrowPath, fillPaint)
    }
}
````

### `app/src/main/java/com/example/engine/CascadeSimulator.kt`

````kotlin
package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import kotlin.random.Random

/**
 * Deterministic / MC-capable cascade simulator featuring:
 * - BFS Queue special chain propagation with visited guard (zero infinite loops)
 * - 2-special swap combinations (including Lightning x2 doubling)
 * - Normal & Anti-Gravity refill
 * - Official Daily Mode & Modifier physics (Arcade Man, Drillin' Down, Laser Matches,
 *   The Floor Is Lava, Color Crush, Color Crystals, Special O Rama, Merge 2, Extra Moves X,
 *   Jungle Jam Leaf, Plunder Pirates Chest, Vegas Views 3x, Lights Up, Frozen Feud)
 * - Explicit Unknown refills in deterministic mode OR CRN Random refills in MC mode
 * - Range-based booster charge accounting (lower = direct blue, upper = all cleared blue)
 * - Score Rally checkpoint capping + carryover metrics
 */
data class SimulationResult(
    val finalBoard: BoardState,
    val directPoints: Int,
    val cappedCheckpointPoints: Int,
    val destroyedCount: Int,
    val cascadeWaves: Int,
    val createdSpecials: List<SpecialType>,
    val triggeredSpecials: List<SpecialType>,
    val specialChainCount: Int,
    val extraMoveCount: Int,
    val chargeBlueLower: Int,
    val chargeBlueUpper: Int,
    val opponentRedCharge: Int,
    val mushroomsTriggered: Int,
    val clearedCoords: Set<CellCoord>,
    val cascadeEstimated: Boolean,
    val isSpecialComboSwap: Boolean,
    val lavaTriggeredCols: Set<Int> = emptySet(),
    val chestChargeBonus: Int = 0,
    val thawedFrozenCount: Int = 0,
    val touchedHorizontalOnly: Boolean = false,
    val touchedVerticalOnly: Boolean = false,
    val clearedPurpleCount: Int = 0,
    val lightsUpHit: Boolean = false,
    val clearedLeafCount: Int = 0,
    val guaranteedCascadeWaves: Int = 0
)

object CascadeSimulator {
    const val MAX_CASCADE_DEPTH = 8

    /**
     * Simulates a single swap from [board].
     * If [refillRng] is null, refilled cells are marked [CellContent.Unknown] (honest deterministic path).
     * If [refillRng] is provided (Common Random Numbers in Monte Carlo), refilled cells and Lightning
     * strikes are sampled from [refillWeights] / uniform active palette.
     */
    fun simulateSwap(
        board: BoardState,
        pair: SwapPair,
        mode: GameMode,
        params: EventParameters,
        maxCascadeDepth: Int = MAX_CASCADE_DEPTH,
        refillRng: Random? = null,
        refillWeights: Map<PieceColor, Double>? = null,
        crnRefillProvider: ((wave: Int, col: Int, slotFromEdge: Int, palette: List<PieceColor>, weights: Map<PieceColor, Double>?) -> PieceColor)? = null,
        strategyProfile: StrategyProfile? = null,
        deadlineNanos: Long = Long.MAX_VALUE
    ): SimulationResult {
        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        val originalA = board.cellAt(pair.a)
        val originalB = board.cellAt(pair.b)
        val isCombo = (originalA is CellContent.SpecialPiece && originalA.type.isCombinableSpecial) &&
            (originalB is CellContent.SpecialPiece && originalB.type.isCombinableSpecial)

        val swappedBoard = board.swapped(pair)
        val activeSpecialTrigger = if (isCombo) setOf(pair.a, pair.b) else emptySet()

        // Track cumulative metrics across cascade waves
        var curBoard = swappedBoard
        var totalPoints = 0
        var totalDestroyed = 0
        var waves = 0
        var guaranteedWaves = 0
        var extraMoves = 0
        var chargeLower = 0
        var chargeUpper = 0
        var opponentRed = 0
        var mushrooms = 0
        var specialChains = 0
        var estimated = false
        val createdSpecials = mutableListOf<SpecialType>()
        val triggeredSpecials = mutableListOf<SpecialType>()
        val initialCleared = mutableSetOf<CellCoord>()
        val pendingAutoExplode = mutableSetOf<CellCoord>()

        val lavaHits = params.floorIsLavaHits.toMutableMap()
        val lavaTriggeredCols = mutableSetOf<Int>()
        var chestBonusTotal = 0
        var thawedCount = 0
        var purpleCleared = 0
        var leafCleared = 0
        var lightsUpHit = false
        var firstWaveHasH = false
        var firstWaveHasV = false

        val preferredSpawns = setOf(pair.a, pair.b)
        val bombRadius = if (PermanentMutation.BOMBS_BIGGER_BLAST in params.activeMutations) 2 else 1
        val autoExplodeNewSpecials = strategy.autoExplodeSpecials
        val colorCrystalsActive = ModifierId.COLOR_CRYSTALS in strategy.effectiveModifiers ||
            strategy.effectiveModeId == "color_crystals"
        val hasDeterministicMode = refillRng == null && crnRefillProvider == null

        val cascadeLimit = maxCascadeDepth.coerceIn(1, MAX_CASCADE_DEPTH)
        var firstWave = true
        while (waves < cascadeLimit && System.nanoTime() < deadlineNanos) {
            val matches = MatchDetector.detect(
                board = curBoard,
                squareMatchEnabled = strategy.squareMatchEnabled,
                preferredSpawnCells = if (firstWave) preferredSpawns else emptySet(),
                extraMoveMinMatch = strategy.extraMoveMinMatch,
                merge2Enabled = strategy.merge2Enabled
            )
            val comboActive = firstWave && isCombo
            val hasAutoExplode = pendingAutoExplode.isNotEmpty()
            if (matches.isEmpty() && !comboActive && !hasAutoExplode) break
            val waveStartsFullyKnown = hasDeterministicMode && curBoard.unknownCount() == 0 && !estimated

            waves++
            if (waveStartsFullyKnown) guaranteedWaves++
            val waveSeedToClear = mutableSetOf<CellCoord>()
            val spawns = mutableMapOf<CellCoord, CellContent.SpecialPiece>()

            if (hasAutoExplode) {
                waveSeedToClear.addAll(pendingAutoExplode)
                pendingAutoExplode.clear()
            }

            if (comboActive) {
                waveSeedToClear.addAll(activeSpecialTrigger)
                val spA = (originalA as CellContent.SpecialPiece).type
                val spB = (originalB as CellContent.SpecialPiece).type
                triggeredSpecials.add(spA)
                triggeredSpecials.add(spB)
                val isDoubleLightning = spA == SpecialType.LIGHTNING && spB == SpecialType.LIGHTNING
                expandComboEffects(
                    board = curBoard,
                    center = pair.b,
                    spA = spA,
                    spB = spB,
                    bombRadius = bombRadius,
                    isDoubleLightning = isDoubleLightning,
                    outToClear = waveSeedToClear,
                    rng = refillRng,
                    colorCrystalsActive = colorCrystalsActive
                )
                if (isDoubleLightning || spA == SpecialType.LIGHTNING || spB == SpecialType.LIGHTNING) {
                    if (hasDeterministicMode) estimated = true
                }
            }

            var directBlueThisWave = 0
            var directRedThisWave = 0
            var waveGrantsExtraMove = false
            for (group in matches) {
                waveSeedToClear.addAll(group.cells)
                if (group.grantsExtraMove) waveGrantsExtraMove = true
                if (firstWave) {
                    if (group.isHorizontalRun) firstWaveHasH = true
                    if (group.isVerticalRun) firstWaveHasV = true
                }

                val isDirectBlue = group.color in strategy.effectiveFillerColors ||
                    (strategy.sharedEnergyRed && group.color == PieceColor.RED) ||
                    PermanentMutation.COLOR_BONUS_ENERGY in params.activeMutations
                if (isDirectBlue && firstWave) directBlueThisWave += group.cells.size
                if (strategy.redAlertActive && group.color == PieceColor.RED && firstWave) {
                    directRedThisWave += group.cells.size
                }

                val spawnType = group.spawnSpecial
                if (spawnType != null) {
                    val finalType = if (strategy.lightningStrike) SpecialType.LIGHTNING else spawnType
                    spawns[group.spawnCoord] = CellContent.SpecialPiece(
                        type = finalType,
                        baseColor = group.color
                    )
                    createdSpecials += finalType
                } else if (strategy.specialORama) {
                    val fallbackType = if (strategy.lightningStrike) {
                        SpecialType.LIGHTNING
                    } else if (group.isVerticalRun && !group.isHorizontalRun) {
                        SpecialType.ARROW_V
                    } else {
                        SpecialType.ARROW_H
                    }
                    spawns[group.spawnCoord] = CellContent.SpecialPiece(
                        type = fallbackType,
                        baseColor = group.color
                    )
                    createdSpecials += fallbackType
                }

                // Arcade Man OR Permanent mutation line blasts on match orientation
                if ((strategy.arcadeLineBlast || PermanentMutation.HORIZONTAL_ROW_BLAST in params.activeMutations) && group.isHorizontalRun) {
                    val row = group.spawnCoord.row
                    for (c in 0 until curBoard.cols) waveSeedToClear.add(CellCoord(row, c))
                }
                if ((strategy.arcadeLineBlast || PermanentMutation.VERTICAL_COL_BLAST in params.activeMutations) && group.isVerticalRun) {
                    val col = group.spawnCoord.col
                    for (r in 0 until curBoard.rows) waveSeedToClear.add(CellCoord(r, col))
                }

                // Drillin' Down: match clears everything below each matched cell in the same column
                if (strategy.drillDownBlast) {
                    for (cellCoord in group.cells) {
                        for (rr in (cellCoord.row + 1) until curBoard.rows) {
                            waveSeedToClear.add(CellCoord(rr, cellCoord.col))
                        }
                    }
                }

                // Laser Matches: blast outwards in match direction up to next same-color tile
                if (strategy.laserMatchBlast) {
                    if (group.isHorizontalRun) {
                        val rowsTouched = group.cells.groupBy { it.row }
                        for ((r, rowCells) in rowsTouched) {
                            if (rowCells.size >= 2) {
                                val minC = rowCells.minOf { it.col }
                                val maxC = rowCells.maxOf { it.col }
                                for (c in (minC - 1) downTo 0) {
                                    val tc = CellCoord(r, c)
                                    waveSeedToClear.add(tc)
                                    if (curBoard.colorOf(tc) == group.color) break
                                }
                                for (c in (maxC + 1) until curBoard.cols) {
                                    val tc = CellCoord(r, c)
                                    waveSeedToClear.add(tc)
                                    if (curBoard.colorOf(tc) == group.color) break
                                }
                            }
                        }
                    }
                    if (group.isVerticalRun) {
                        val colsTouched = group.cells.groupBy { it.col }
                        for ((c, colCells) in colsTouched) {
                            if (colCells.size >= 2) {
                                val minR = colCells.minOf { it.row }
                                val maxR = colCells.maxOf { it.row }
                                for (r in (minR - 1) downTo 0) {
                                    val tc = CellCoord(r, c)
                                    waveSeedToClear.add(tc)
                                    if (curBoard.colorOf(tc) == group.color) break
                                }
                                for (r in (maxR + 1) until curBoard.rows) {
                                    val tc = CellCoord(r, c)
                                    waveSeedToClear.add(tc)
                                    if (curBoard.colorOf(tc) == group.color) break
                                }
                            }
                        }
                    }
                }

                // Color Crush: non-energy match blasts all pieces of the same color on board
                if (strategy.colorCrushNonEnergy && group.color != PieceColor.RED && group.color != PieceColor.BLUE) {
                    for (r in 0 until curBoard.rows) {
                        for (c in 0 until curBoard.cols) {
                            val tc = CellCoord(r, c)
                            if (curBoard.colorOf(tc) == group.color) {
                                waveSeedToClear.add(tc)
                            }
                        }
                    }
                }

                // The Floor Is Lava: 2nd hit on the same column explodes the entire column
                if (strategy.floorIsLavaEnabled) {
                    val touchedCols = group.cells.map { it.col }.toSet()
                    for (col in touchedCols) {
                        val prior = lavaHits[col] ?: if (params.activeTargetColumn == col) 1 else 0
                        if (prior >= 1) {
                            for (r in 0 until curBoard.rows) waveSeedToClear.add(CellCoord(r, col))
                            lavaHits[col] = 0
                            lavaTriggeredCols += col
                        } else {
                            lavaHits[col] = 1
                        }
                    }
                }

                // Frozen Feud (or frozen blockers adjacent to matches): thaw neighboring frozen pieces
                if (strategy.frozenFeudEnabled) {
                    val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                    for (cellCoord in group.cells) {
                        for ((dr, dc) in dirs) {
                            val nr = cellCoord.row + dr
                            val nc = cellCoord.col + dc
                            if (curBoard.inBounds(nr, nc)) {
                                val nb = curBoard.cellAt(nr, nc)
                                val isFrozen = (nb is CellContent.ColorPiece && nb.blocker.frozen) ||
                                    (nb is CellContent.SpecialPiece && nb.blocker.frozen)
                                if (isFrozen) {
                                    waveSeedToClear.add(CellCoord(nr, nc))
                                    thawedCount++
                                }
                            }
                        }
                    }
                }
            }
            // Match Masters grants at most 1 extra move per swap turn (no unrealistic stacking)
            if (extraMoves == 0 && waveGrantsExtraMove) extraMoves = 1

            // BFS Queue propagation for any specials caught in waveSeedToClear (anti-loop!)
            val allToClear = mutableSetOf<CellCoord>()
            val visitedSpecials = mutableSetOf<CellCoord>()
            if (comboActive) visitedSpecials.addAll(activeSpecialTrigger)
            val queue = ArrayDeque<CellCoord>()
            for (coord in waveSeedToClear) {
                if (allToClear.add(coord)) queue.add(coord)
            }

            while (queue.isNotEmpty()) {
                val coord = queue.removeFirst()
                val cell = curBoard.cellAt(coord)
                if (cell is CellContent.SpecialPiece && coord !in visitedSpecials) {
                    visitedSpecials.add(coord)
                    triggeredSpecials += cell.type
                    specialChains++
                    if (cell.type == SpecialType.MUSHROOM) mushrooms++
                    val expanded = expandSingleSpecial(
                        board = curBoard,
                        coord = coord,
                        type = cell.type,
                        bombRadius = bombRadius,
                        rng = refillRng,
                        colorCrystalsActive = colorCrystalsActive
                    )
                    if (cell.type == SpecialType.LIGHTNING && hasDeterministicMode) {
                        estimated = true
                    }
                    for (target in expanded) {
                        if (allToClear.add(target)) queue.add(target)
                    }
                }
            }

            if (firstWave) {
                initialCleared.addAll(allToClear)
                chargeLower += directBlueThisWave
            }

            // Compute wave points & charge upper bound
            var waveBlue = 0
            var waveRed = 0
            var wavePoints = 0.0
            var nonEmptyCleared = 0
            var scoredSum = 0.0
            var scoredCount = 0
            val mushroomMult = params.activeMushroomMultiplier.coerceAtLeast(1f)
            val mutationExtra = if (PermanentMutation.COLOR_EXTRA_VALUE in params.activeMutations) 2 else 0
            for (coord in allToClear) {
                val cell = curBoard.cellAt(coord)
                if (cell == CellContent.Empty || cell == CellContent.Unknown) continue
                nonEmptyCleared++
                val color = curBoard.colorOf(coord)
                val colMult = params.columnMultipliers[coord.col] ?: 1f
                val vegasMult = if (strategy.vegasViewsEnabled && coord in params.highlightedSpots) 3.0 else 1.0
                val lightsMult = if (strategy.lightsUpEnabled && params.activeTargetColumn == coord.col) {
                    lightsUpHit = true
                    1.5
                } else {
                    1.0
                }
                if (color != null) {
                    if (color == PieceColor.PURPLE) purpleCleared++
                    val baseVal = params.scoreValueFor(color) + mutationExtra
                    val pts = baseVal * colMult * mushroomMult * vegasMult * lightsMult
                    wavePoints += pts
                    scoredSum += pts
                    scoredCount++
                    val isFiller = color in strategy.effectiveFillerColors ||
                        (strategy.sharedEnergyRed && color == PieceColor.RED) ||
                        PermanentMutation.COLOR_BONUS_ENERGY in params.activeMutations
                    if (isFiller) waveBlue++
                    if (strategy.redAlertActive && color == PieceColor.RED) waveRed++
                } else if (cell is CellContent.SpecialPiece) {
                    val baseSpecialPts = when (cell.type) {
                        SpecialType.LEAF -> {
                            leafCleared++
                            (strategy.jungleJamLeafValue ?: 3).toDouble()
                        }
                        SpecialType.CHEST -> {
                            val chestPts = strategy.blunderOrChestChargeValue
                            if (chestPts != null) {
                                chestBonusTotal += chestPts
                                chargeLower += chestPts
                                waveBlue += chestPts
                            }
                            3.0
                        }
                        else -> 2.0
                    }
                    val pts = baseSpecialPts * colMult * mushroomMult * vegasMult * lightsMult
                    wavePoints += pts
                    scoredSum += pts
                    scoredCount++
                }
            }
            if (comboActive) wavePoints += 6.0 * mushroomMult
            if (lavaTriggeredCols.isNotEmpty() && firstWave) wavePoints += lavaTriggeredCols.size * 6.0

            // Apply deterministic Lightning expected bonus when rng == null (weighted by board's average tile value)
            if (hasDeterministicMode && firstWave) {
                val lightningCount = triggeredSpecials.count { it == SpecialType.LIGHTNING }
                if (lightningCount > 0) {
                    val validBoardTiles = curBoard.cells.count { it !is CellContent.Empty && it !is CellContent.Unknown }
                    val expectedTargets = minOf(13 * lightningCount, validBoardTiles)
                    val estExtra = (expectedTargets - nonEmptyCleared).coerceAtLeast(0)
                    val avgVal = if (scoredCount > 0) (scoredSum / scoredCount) else avgBoardTileValue(curBoard, params, mutationExtra, mushroomMult)
                    wavePoints += estExtra * avgVal
                    totalDestroyed += estExtra
                    estimated = true
                }
            }

            chargeUpper += if (firstWave) maxOf(waveBlue, directBlueThisWave) else waveBlue
            opponentRed += if (firstWave) maxOf(waveRed, directRedThisWave) else waveRed
            totalPoints += wavePoints.toInt()
            totalDestroyed += nonEmptyCleared

            // Track Chest positions before gravity for Plunder Pirates drop-to-bottom bonus
            val prevChestBottomCols = if (strategy.blunderOrChestChargeValue != null) {
                (0 until curBoard.cols).filter { c ->
                    val cell = curBoard.cellAt(curBoard.rows - 1, c)
                    cell is CellContent.SpecialPiece && cell.type == SpecialType.CHEST
                }.toSet()
            } else emptySet()

            // Clear & spawn new specials, then apply gravity
            val clearedCells = curBoard.cells.toMutableList()
            for (coord in allToClear) {
                val idx = curBoard.indexOf(coord.row, coord.col)
                clearedCells[idx] = spawns[coord] ?: CellContent.Empty
            }
            curBoard = applyGravityAndRefill(
                board = curBoard.copy(cells = clearedCells),
                antiGravity = strategy.antiGravity,
                refillRng = refillRng,
                refillWeights = refillWeights,
                wave = waves,
                crnRefillProvider = crnRefillProvider
            )

            // Plunder Pirates: Chest reaching bottom edge grants +5 PvP / +3 Solo-Party-Showdown-Rumble charge
            val chestVal = strategy.blunderOrChestChargeValue
            if (chestVal != null) {
                val dropRow = if (strategy.antiGravity) 0 else curBoard.rows - 1
                for (c in 0 until curBoard.cols) {
                    if (c !in prevChestBottomCols) {
                        val edgeCell = curBoard.cellAt(dropRow, c)
                        if (edgeCell is CellContent.SpecialPiece && edgeCell.type == SpecialType.CHEST) {
                            chestBonusTotal += chestVal
                            chargeLower += chestVal
                            chargeUpper += chestVal
                        }
                    }
                }
            }

            // Queue newly spawned specials to auto-explode when modifier/mutation is active
            if (autoExplodeNewSpecials && spawns.isNotEmpty() && waves < cascadeLimit) {
                val spawnedSet = spawns.values.toSet()
                for (r in 0 until curBoard.rows) {
                    for (c in 0 until curBoard.cols) {
                        val cell = curBoard.cellAt(r, c)
                        if (cell is CellContent.SpecialPiece && cell in spawnedSet) {
                            pendingAutoExplode.add(CellCoord(r, c))
                        }
                    }
                }
            }

            if (hasDeterministicMode && curBoard.unknownCount() > board.unknownCount()) {
                estimated = true
            }
            firstWave = false
        }

        // Enforce official Score Rally cap: points beyond next checkpoint are wasted!
        val cappedPoints = if (strategy.capsScoreAtCheckpoint) {
            val gap = params.nextCheckpointGap()
            if (gap != null) minOf(totalPoints, gap) else totalPoints
        } else {
            totalPoints
        }

        return SimulationResult(
            finalBoard = curBoard,
            directPoints = totalPoints,
            cappedCheckpointPoints = cappedPoints,
            destroyedCount = totalDestroyed,
            cascadeWaves = waves,
            createdSpecials = createdSpecials,
            triggeredSpecials = triggeredSpecials,
            specialChainCount = specialChains,
            extraMoveCount = extraMoves,
            chargeBlueLower = chargeLower,
            chargeBlueUpper = chargeUpper,
            opponentRedCharge = opponentRed,
            mushroomsTriggered = mushrooms,
            clearedCoords = initialCleared,
            cascadeEstimated = estimated,
            isSpecialComboSwap = isCombo,
            lavaTriggeredCols = lavaTriggeredCols,
            chestChargeBonus = chestBonusTotal,
            thawedFrozenCount = thawedCount,
            touchedHorizontalOnly = firstWaveHasH && !firstWaveHasV,
            touchedVerticalOnly = firstWaveHasV && !firstWaveHasH,
            clearedPurpleCount = purpleCleared,
            lightsUpHit = lightsUpHit,
            clearedLeafCount = leafCleared,
            guaranteedCascadeWaves = guaranteedWaves
        )
    }

    private fun avgBoardTileValue(
        board: BoardState,
        params: EventParameters,
        mutationExtra: Int,
        mushroomMult: Float
    ): Double {
        var sum = 0.0
        var count = 0
        for (c in 0 until board.cols) {
            val colMult = params.columnMultipliers[c] ?: 1f
            for (r in 0 until board.rows) {
                val col = board.colorOf(CellCoord(r, c)) ?: continue
                sum += (params.scoreValueFor(col) + mutationExtra) * colMult * mushroomMult
                count++
            }
        }
        return if (count > 0) sum / count else 1.0
    }

    private fun validTargetCoords(board: BoardState): List<CellCoord> = buildList {
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val cell = board.cellAt(r, c)
                if (cell is CellContent.ColorPiece || cell is CellContent.SpecialPiece) {
                    add(CellCoord(r, c))
                }
            }
        }
    }

    private fun expandSingleSpecial(
        board: BoardState,
        coord: CellCoord,
        type: SpecialType,
        bombRadius: Int,
        rng: Random?,
        colorCrystalsActive: Boolean = false
    ): List<CellCoord> {
        val out = mutableListOf<CellCoord>()
        when (type) {
            SpecialType.ARROW_H -> {
                for (c in 0 until board.cols) out += CellCoord(coord.row, c)
            }
            SpecialType.ARROW_V -> {
                for (r in 0 until board.rows) out += CellCoord(r, coord.col)
            }
            SpecialType.BOMB -> {
                for (r in (coord.row - bombRadius)..(coord.row + bombRadius)) {
                    for (c in (coord.col - bombRadius)..(coord.col + bombRadius)) {
                        if (board.inBounds(r, c)) out += CellCoord(r, c)
                    }
                }
            }
            SpecialType.LIGHTNING -> {
                if (rng != null) {
                    val candidates = validTargetCoords(board).shuffled(rng)
                    out.addAll(candidates.take(minOf(13, candidates.size)))
                }
            }
            SpecialType.CROSSHAIR, SpecialType.ZAPPER -> {
                for (c in 0 until board.cols) out += CellCoord(coord.row, c)
                for (r in 0 until board.rows) out += CellCoord(r, coord.col)
            }
            SpecialType.CRYSTAL -> {
                val baseColor = board.colorOf(coord)
                if (colorCrystalsActive && baseColor != null) {
                    for (r in 0 until board.rows) {
                        for (c in 0 until board.cols) {
                            val tc = CellCoord(r, c)
                            if (board.colorOf(tc) == baseColor) out += tc
                        }
                    }
                } else {
                    val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                    for ((dr, dc) in dirs) {
                        val nr = coord.row + dr
                        val nc = coord.col + dc
                        if (board.inBounds(nr, nc)) out += CellCoord(nr, nc)
                    }
                }
            }
            SpecialType.MUSHROOM, SpecialType.FIREWORK -> {
                val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                for ((dr, dc) in dirs) {
                    val nr = coord.row + dr
                    val nc = coord.col + dc
                    if (board.inBounds(nr, nc)) out += CellCoord(nr, nc)
                }
            }
            else -> Unit
        }
        return out
    }

    private fun expandComboEffects(
        board: BoardState,
        center: CellCoord,
        spA: SpecialType,
        spB: SpecialType,
        bombRadius: Int,
        isDoubleLightning: Boolean,
        outToClear: MutableSet<CellCoord>,
        rng: Random?,
        colorCrystalsActive: Boolean = false
    ) {
        if (isDoubleLightning) {
            if (rng != null) {
                val valid = validTargetCoords(board).shuffled(rng)
                outToClear.addAll(valid.take(minOf(26, valid.size)))
            }
            return
        }
        val arrowAndBomb = (spA == SpecialType.BOMB && (spB == SpecialType.ARROW_H || spB == SpecialType.ARROW_V)) ||
            (spB == SpecialType.BOMB && (spA == SpecialType.ARROW_H || spA == SpecialType.ARROW_V))
        if (arrowAndBomb) {
            for (dr in -1..1) {
                val rr = center.row + dr
                if (rr in 0 until board.rows) for (c in 0 until board.cols) outToClear += CellCoord(rr, c)
            }
            for (dc in -1..1) {
                val cc = center.col + dc
                if (cc in 0 until board.cols) for (r in 0 until board.rows) outToClear += CellCoord(r, cc)
            }
            return
        }
        val hasLightning = spA == SpecialType.LIGHTNING || spB == SpecialType.LIGHTNING
        val other = if (spA == SpecialType.LIGHTNING) spB else spA
        if (hasLightning && (other == SpecialType.ARROW_H || other == SpecialType.ARROW_V)) {
            outToClear.addAll(expandSingleSpecial(board, center, SpecialType.CROSSHAIR, bombRadius, rng, colorCrystalsActive))
            if (rng != null) {
                val targets = validTargetCoords(board).shuffled(rng).take(4)
                for (t in targets) {
                    val arrowType = if (rng.nextBoolean()) SpecialType.ARROW_H else SpecialType.ARROW_V
                    outToClear.addAll(expandSingleSpecial(board, t, arrowType, bombRadius, rng, colorCrystalsActive))
                }
            }
            return
        }
        if (hasLightning && other == SpecialType.BOMB) {
            outToClear.addAll(expandSingleSpecial(board, center, SpecialType.BOMB, bombRadius, rng, colorCrystalsActive))
            if (rng != null) {
                val targets = validTargetCoords(board).shuffled(rng).take(3)
                for (t in targets) {
                    outToClear.addAll(expandSingleSpecial(board, t, SpecialType.BOMB, bombRadius, rng, colorCrystalsActive))
                }
            }
            return
        }
        outToClear.addAll(expandSingleSpecial(board, center, spA, bombRadius, rng, colorCrystalsActive))
        outToClear.addAll(expandSingleSpecial(board, center, spB, bombRadius, rng, colorCrystalsActive))
    }

    private fun applyGravityAndRefill(
        board: BoardState,
        antiGravity: Boolean,
        refillRng: Random?,
        refillWeights: Map<PieceColor, Double>?,
        wave: Int,
        crnRefillProvider: ((wave: Int, col: Int, slotFromEdge: Int, palette: List<PieceColor>, weights: Map<PieceColor, Double>?) -> PieceColor)?
    ): BoardState {
        val out = MutableList<CellContent>(board.rows * board.cols) { CellContent.Empty }
        val palette = board.activePalette.ifEmpty { PieceColor.PALETTE_6 }
        for (c in 0 until board.cols) {
            val kept = mutableListOf<CellContent>()
            if (!antiGravity) {
                for (r in board.rows - 1 downTo 0) {
                    val cell = board.cellAt(r, c)
                    if (cell != CellContent.Empty) kept.add(cell)
                }
                var writeR = board.rows - 1
                for (cell in kept) {
                    out[board.indexOf(writeR, c)] = cell
                    writeR--
                }
                var slot = 0
                while (writeR >= 0) {
                    out[board.indexOf(writeR, c)] = refillCell(palette, refillRng, refillWeights, wave, c, slot, crnRefillProvider)
                    writeR--
                    slot++
                }
            } else {
                for (r in 0 until board.rows) {
                    val cell = board.cellAt(r, c)
                    if (cell != CellContent.Empty) kept.add(cell)
                }
                var writeR = 0
                for (cell in kept) {
                    out[board.indexOf(writeR, c)] = cell
                    writeR++
                }
                var slot = 0
                while (writeR < board.rows) {
                    out[board.indexOf(writeR, c)] = refillCell(palette, refillRng, refillWeights, wave, c, slot, crnRefillProvider)
                    writeR++
                    slot++
                }
            }
        }
        return board.copy(cells = out)
    }

    private fun refillCell(
        palette: List<PieceColor>,
        rng: Random?,
        weights: Map<PieceColor, Double>?,
        wave: Int,
        col: Int,
        slot: Int,
        crnRefillProvider: ((wave: Int, col: Int, slotFromEdge: Int, palette: List<PieceColor>, weights: Map<PieceColor, Double>?) -> PieceColor)?
    ): CellContent {
        if (crnRefillProvider != null) {
            return CellContent.ColorPiece(crnRefillProvider(wave, col, slot, palette, weights))
        }
        if (rng == null) return CellContent.Unknown
        if (weights.isNullOrEmpty()) {
            return CellContent.ColorPiece(palette[rng.nextInt(palette.size)])
        }
        val total = palette.sumOf { (weights[it] ?: 1.0).coerceAtLeast(0.05) }
        var pick = rng.nextDouble() * total
        for (color in palette) {
            pick -= (weights[color] ?: 1.0).coerceAtLeast(0.05)
            if (pick <= 0.0) return CellContent.ColorPiece(color)
        }
        return CellContent.ColorPiece(palette.last())
    }
}
````

### `app/src/main/java/com/example/engine/MatchDetector.kt`

````kotlin
package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.PieceColor
import com.example.model.SpecialType

/**
 * Connected-component match shape detector preventing double-counting on
 * overlapping T/L/5-in-a-row/2x2 intersections and computing exact special spawn
 * coordinates (preferring the player's moved cell when part of the group).
 */
data class MatchGroup(
    val color: PieceColor,
    val cells: Set<CellCoord>,
    val spawnSpecial: SpecialType?,
    val spawnCoord: CellCoord,
    val grantsExtraMove: Boolean,
    val isHorizontalRun: Boolean,
    val isVerticalRun: Boolean,
    val isSquareMatch: Boolean,
    val maxLineLength: Int
)

object MatchDetector {

    private data class Run(val color: PieceColor, val cells: List<CellCoord>, val horizontal: Boolean)

    fun detect(
        board: BoardState,
        squareMatchEnabled: Boolean = false,
        preferredSpawnCells: Set<CellCoord> = emptySet(),
        extraMoveMinMatch: Int = 4,
        merge2Enabled: Boolean = false
    ): List<MatchGroup> {
        val runs = mutableListOf<Run>()

        // Horizontal runs >= 3
        for (r in 0 until board.rows) {
            var c = 0
            while (c < board.cols) {
                val col = matchableColor(board.cellAt(r, c))
                if (col == null) {
                    c++
                    continue
                }
                var end = c + 1
                while (end < board.cols && matchableColor(board.cellAt(r, end)) == col) end++
                if (end - c >= 3) {
                    runs += Run(col, (c until end).map { CellCoord(r, it) }, horizontal = true)
                }
                c = end
            }
        }

        // Vertical runs >= 3
        for (c in 0 until board.cols) {
            var r = 0
            while (r < board.rows) {
                val col = matchableColor(board.cellAt(r, c))
                if (col == null) {
                    r++
                    continue
                }
                var end = r + 1
                while (end < board.rows && matchableColor(board.cellAt(end, c)) == col) end++
                if (end - r >= 3) {
                    runs += Run(col, (r until end).map { CellCoord(it, c) }, horizontal = false)
                }
                r = end
            }
        }

        // 2x2 Square Match groups when modifier active
        val squareGroups = mutableListOf<Pair<PieceColor, List<CellCoord>>>()
        if (squareMatchEnabled) {
            for (r in 0 until board.rows - 1) {
                for (c in 0 until board.cols - 1) {
                    val col = matchableColor(board.cellAt(r, c)) ?: continue
                    if (matchableColor(board.cellAt(r, c + 1)) == col &&
                        matchableColor(board.cellAt(r + 1, c)) == col &&
                        matchableColor(board.cellAt(r + 1, c + 1)) == col
                    ) {
                        squareGroups += col to listOf(
                            CellCoord(r, c),
                            CellCoord(r, c + 1),
                            CellCoord(r + 1, c),
                            CellCoord(r + 1, c + 1)
                        )
                    }
                }
            }
        }

        // Merge 2: adjacent pairs of size 2 touching preferredSpawnCells (the moved tiles)
        val merge2Pairs = mutableListOf<Run>()
        if (merge2Enabled && preferredSpawnCells.isNotEmpty()) {
            val occupiedByLargerMatch = mutableSetOf<CellCoord>().apply {
                runs.forEach { addAll(it.cells) }
                squareGroups.forEach { addAll(it.second) }
            }
            for (r in 0 until board.rows) {
                for (c in 0 until board.cols) {
                    val a = CellCoord(r, c)
                    val colA = matchableColor(board.cellAt(a)) ?: continue
                    if (a in occupiedByLargerMatch) continue
                    val right = CellCoord(r, c + 1)
                    if (board.inBounds(right.row, right.col) &&
                        right !in occupiedByLargerMatch &&
                        matchableColor(board.cellAt(right)) == colA &&
                        (a in preferredSpawnCells || right in preferredSpawnCells)
                    ) {
                        merge2Pairs += Run(colA, listOf(a, right), horizontal = true)
                    }
                    val down = CellCoord(r + 1, c)
                    if (board.inBounds(down.row, down.col) &&
                        down !in occupiedByLargerMatch &&
                        matchableColor(board.cellAt(down)) == colA &&
                        (a in preferredSpawnCells || down in preferredSpawnCells)
                    ) {
                        merge2Pairs += Run(colA, listOf(a, down), horizontal = false)
                    }
                }
            }
        }

        if (runs.isEmpty() && squareGroups.isEmpty() && merge2Pairs.isEmpty()) return emptyList()

        // Group same-color overlapping cells into connected components
        val colorCells = mutableMapOf<PieceColor, MutableSet<CellCoord>>()
        val cellHasHRun = mutableSetOf<CellCoord>()
        val cellHasVRun = mutableSetOf<CellCoord>()
        val cellHasSquare = mutableSetOf<CellCoord>()

        for (run in runs) {
            val set = colorCells.getOrPut(run.color) { mutableSetOf() }
            set.addAll(run.cells)
            if (run.horizontal) cellHasHRun.addAll(run.cells) else cellHasVRun.addAll(run.cells)
        }
        for ((col, sq) in squareGroups) {
            colorCells.getOrPut(col) { mutableSetOf() }.addAll(sq)
            cellHasSquare.addAll(sq)
        }

        val minExtra = extraMoveMinMatch.coerceIn(3, 6)
        val result = mutableListOf<MatchGroup>()
        for ((color, allCoords) in colorCells) {
            val unvisited = allCoords.toMutableSet()
            while (unvisited.isNotEmpty()) {
                val start = unvisited.first()
                val component = mutableSetOf<CellCoord>()
                val queue = ArrayDeque<CellCoord>()
                queue.add(start)
                unvisited.remove(start)
                while (queue.isNotEmpty()) {
                    val cur = queue.removeFirst()
                    component.add(cur)
                    val neighbors = listOf(
                        CellCoord(cur.row - 1, cur.col),
                        CellCoord(cur.row + 1, cur.col),
                        CellCoord(cur.row, cur.col - 1),
                        CellCoord(cur.row, cur.col + 1)
                    )
                    for (n in neighbors) {
                        if (n in unvisited) {
                            unvisited.remove(n)
                            queue.add(n)
                        }
                    }
                }

                // Compute max straight line length strictly within this component
                val maxH = maxLineInSet(component, horizontal = true)
                val maxV = maxLineInSet(component, horizontal = false)
                val maxLine = maxOf(maxH, maxV)
                val hasH = component.any { it in cellHasHRun }
                val hasV = component.any { it in cellHasVRun }
                val hasSquare = squareMatchEnabled && component.any { it in cellHasSquare }

                val spawnSpecial = when {
                    maxLine >= 5 -> SpecialType.LIGHTNING
                    hasH && hasV && component.size >= 5 -> SpecialType.BOMB
                    hasSquare && (hasH || hasV) -> SpecialType.CROSSHAIR
                    maxLine == 4 -> if (maxH >= maxV) SpecialType.ARROW_H else SpecialType.ARROW_V
                    hasSquare -> SpecialType.CROSSHAIR
                    else -> null
                }

                val grantsExtraMove = maxLine >= minExtra ||
                    (hasH && hasV && component.size >= maxOf(5, minExtra)) ||
                    hasSquare

                val spawnCoord = preferredSpawnCells.firstOrNull { it in component }
                    ?: pickGeometricCenter(component)

                result += MatchGroup(
                    color = color,
                    cells = component,
                    spawnSpecial = spawnSpecial,
                    spawnCoord = spawnCoord,
                    grantsExtraMove = grantsExtraMove,
                    isHorizontalRun = maxH >= 3,
                    isVerticalRun = maxV >= 3,
                    isSquareMatch = hasSquare,
                    maxLineLength = maxLine
                )
            }
        }

        // Emit Merge 2 groups (isolated size-2 pairs touching swapped coordinates)
        val coveredBy3Plus = result.flatMap { it.cells }.toSet()
        for (m2 in merge2Pairs) {
            if (m2.cells.any { it in coveredBy3Plus }) continue
            val pairSet = m2.cells.toSet()
            val spawn = preferredSpawnCells.firstOrNull { it in pairSet } ?: m2.cells.first()
            result += MatchGroup(
                color = m2.color,
                cells = pairSet,
                spawnSpecial = null,
                spawnCoord = spawn,
                grantsExtraMove = true,
                isHorizontalRun = m2.horizontal,
                isVerticalRun = !m2.horizontal,
                isSquareMatch = false,
                maxLineLength = 2
            )
        }

        return result
    }

    private fun matchableColor(content: CellContent): PieceColor? = when (content) {
        is CellContent.ColorPiece -> if (content.blocker.isImmovable) null else content.color
        is CellContent.SpecialPiece -> if (content.blocker.isImmovable) null else content.baseColor
        else -> null
    }

    private fun maxLineInSet(coords: Set<CellCoord>, horizontal: Boolean): Int {
        var best = 0
        val grouped = if (horizontal) coords.groupBy { it.row } else coords.groupBy { it.col }
        for ((_, list) in grouped) {
            val sorted = if (horizontal) list.map { it.col }.sorted() else list.map { it.row }.sorted()
            var cur = 1
            for (i in 1 until sorted.size) {
                if (sorted[i] == sorted[i - 1] + 1) {
                    cur++
                } else {
                    if (cur > best) best = cur
                    cur = 1
                }
            }
            if (cur > best) best = cur
        }
        return best
    }

    private fun pickGeometricCenter(coords: Set<CellCoord>): CellCoord {
        val avgR = coords.map { it.row }.average()
        val avgC = coords.map { it.col }.average()
        return coords.minBy {
            val dr = it.row - avgR
            val dc = it.col - avgC
            dr * dr + dc * dc
        }
    }
}
````

### `app/src/main/java/com/example/engine/ModifierRegistry.kt`

````kotlin
package com.example.engine

import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.TimerPauseRule

/**
 * Data-driven registry evaluating all 31 official Candivore modifiers + popular
 * daily modes without hardcoding swap-search structure. Unknown modifiers fall
 * back safely to generic scoring with an explicit uncertainty label.
 */
data class ModifierAdjustment(
    val utilityDelta: Double,
    val reasons: List<String>,
    val uncertainties: List<String>
)

object ModifierRegistry {

    fun evaluateAdjustments(
        mode: GameMode,
        params: EventParameters,
        sim: SimulationResult,
        strategyProfile: StrategyProfile? = null
    ): ModifierAdjustment {
        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        var delta = 0.0
        val reasons = mutableListOf<String>()
        val uncertainties = mutableListOf<String>()

        for (mod in strategy.effectiveModifiers) {
            when (mod) {
                ModifierId.GIMME_GREENS -> {
                    delta += sim.directPoints * 0.15
                }
                ModifierId.YUMMY_YELLOWS -> {
                    if (sim.directPoints > 0) reasons += "Fokus kuning (+Yummy)"
                }
                ModifierId.MUSHROOMS -> {
                    if (sim.mushroomsTriggered > 0) {
                        delta += sim.mushroomsTriggered * 14.0
                        reasons += "Picu ${sim.mushroomsTriggered} jamur"
                    }
                }
                ModifierId.RED_ALERT -> {
                    if (sim.opponentRedCharge > 0) {
                        delta -= sim.opponentRedCharge * 8.0
                        uncertainties += "Red Alert: merah isi bar lawan"
                    }
                }
                ModifierId.SHARED_ENERGY -> {
                    if (sim.chargeBlueLower > 0) reasons += "Shared Energy: merah+biru charge"
                }
                ModifierId.RAINBOW -> {
                    uncertainties += "Nilai warna Rainbow ESTIMATED"
                }
                ModifierId.HOT_COLOR -> {
                    params.hotColor?.let { reasons += "Hot Color: ${it.displayName} (${it.symbol})" }
                    uncertainties += "Hot Color berganti setelah di-match"
                }
                ModifierId.BLOW_EM_UP -> {
                    if (sim.createdSpecials.isNotEmpty()) {
                        delta += sim.createdSpecials.size * 10.0
                        reasons += "Special langsung meledak"
                    }
                }
                ModifierId.LIGHTNING_STRIKE -> {
                    if (sim.createdSpecials.isNotEmpty()) {
                        delta += sim.createdSpecials.size * 8.0
                        reasons += "Semua special → Lightning"
                    }
                }
                ModifierId.SPECIAL_O_RAMA -> {
                    if (sim.createdSpecials.isNotEmpty() || sim.triggeredSpecials.isNotEmpty()) {
                        delta += sim.createdSpecials.size * 5.0 + sim.triggeredSpecials.size * 6.0
                        reasons += "Special O Rama aktif"
                    }
                }
                ModifierId.BOOSTED -> {
                    if (sim.chargeBlueLower > 0) delta += sim.chargeBlueLower * 1.5
                }
                ModifierId.LIMITED_ACTIVATIONS -> {
                    if (params.boosterActivationsThisTurn >= 2) {
                        uncertainties += "Batas 2 aktivasi booster/ronde tercapai"
                    }
                }
                ModifierId.SQUARE_MATCH -> {
                    if (com.example.model.SpecialType.CROSSHAIR in sim.createdSpecials) {
                        delta += 12.0
                        reasons += "Square Match → Crosshair"
                    }
                }
                ModifierId.ANTI_GRAVITY -> {
                    reasons += "Anti Gravity aktif"
                }
                ModifierId.ANY_MOVE -> {
                    if (sim.destroyedCount == 0 && !sim.isSpecialComboSwap) {
                        delta -= 12.0
                        reasons += "Swap bebas (Any Move)"
                    }
                }
                ModifierId.COLOR_CRUSH -> {
                    if (sim.cascadeWaves >= 2) delta += 5.0
                }
                ModifierId.COLOR_CRYSTALS -> {
                    if (sim.specialChainCount > 0 || sim.cascadeWaves >= 2) delta += 6.0
                    reasons += "Color Crystals: ledak warna sama"
                }
                ModifierId.ENERGIZED, ModifierId.RAINBOW_ENERGY -> {
                    uncertainties += "Warna pengisi booster berubah dinamis"
                }
                ModifierId.BOMBS_AWAY -> {
                    if (sim.specialChainCount > 0) delta += 8.0
                }
                ModifierId.UNKNOWN_MODIFIER -> {
                    uncertainties += "Modifier tak dikenal — penilaian generik"
                }
                ModifierId.FOUR_ROUNDS, ModifierId.FIVE_ROUNDS -> {
                    if (params.isFinalRound(mode) && sim.extraMoveCount > 0) {
                        delta += 10.0
                        reasons += "Ronde akhir: prioritaskan extra move"
                    }
                }
                ModifierId.FIVE_COLORS -> {
                    if (sim.cascadeWaves >= 2) delta += 3.5
                    reasons += "5 warna: peluang cascade lebih tinggi"
                }
                ModifierId.SEVEN_COLORS -> {
                    if (sim.createdSpecials.isNotEmpty()) delta += 5.0
                    uncertainties += "7 warna: match lebih sulit, jaga setup"
                }
                ModifierId.KNOCKOUT -> {
                    if (sim.directPoints >= 15) {
                        delta += 8.0
                        reasons += "Knockout: burst damage HP tinggi"
                    }
                }
                ModifierId.MONKEY_SKULLS -> {
                    if (sim.specialChainCount > 0) delta += 6.0
                    uncertainties += "Posisi Monkey Skull ESTIMATED"
                }
                ModifierId.PERK_RELOAD -> {
                    if (sim.chargeBlueLower > 0) delta += sim.chargeBlueLower * 1.2
                    reasons += "Perk Reload aktif tiap ronde"
                }
                ModifierId.RAMP_UP -> {
                    if (sim.chargeBlueLower >= 3) {
                        delta += 6.0
                        reasons += "Ramp Up: butuh lebih banyak biru tiap aktivasi"
                    }
                }
                ModifierId.SPRINT, ModifierId.SUPER_SPRINT, ModifierId.TRIPLE_SPRINT -> {
                    if (sim.extraMoveCount > 0) {
                        delta += 12.0
                        reasons += if (mod == ModifierId.SUPER_SPRINT) {
                            "Super Sprint: extra move & booster ½ biaya"
                        } else {
                            "Mode Sprint: extra move sangat bernilai"
                        }
                    }
                }
                ModifierId.SUPER_SIZED -> {
                    if (sim.destroyedCount >= 5) delta += 4.5
                }
                ModifierId.TRICKY_TRIPLES -> {
                    if (sim.cascadeWaves >= 2 || sim.extraMoveCount > 0) delta += 7.0
                    reasons += "Tricky Triples: hindari buang langkah"
                }
                ModifierId.VINNIE_HEARTS -> {
                    if (sim.specialChainCount > 0) delta += 5.0
                    uncertainties += "Efek Vinnie Hearts ESTIMATED"
                }
                ModifierId.ZANY_ZAPPERS -> {
                    if (sim.triggeredSpecials.isNotEmpty()) delta += 5.5
                    reasons += "Turunkan counter Zapper"
                }
                ModifierId.CRAZY_COLUMNS, ModifierId.COLUMN_MANIA -> {
                    if (params.columnMultipliers.isNotEmpty()) {
                        reasons += "Bonus multiplier kolom aktif"
                    } else {
                        uncertainties += "Multiplier kolom belum diisi"
                    }
                }
                ModifierId.COLOR_CLIMB -> {
                    if (sim.cascadeWaves >= 2) delta += 4.5
                    uncertainties += "2 warna pengali Color Climb BELUM TERVERIFIKASI"
                }
                ModifierId.SCORE_MARKET -> {
                    if (sim.directPoints >= 10) delta += 3.5
                    uncertainties += "Harga warna Score Market BELUM TERVERIFIKASI"
                }
                ModifierId.FUNKY_TILES -> {
                    if (sim.destroyedCount >= 4) delta += 3.0
                    uncertainties += "Radius Funky Tiles ESTIMATED"
                }
                ModifierId.DUSTVILLE_DUEL -> {
                    if (sim.specialChainCount > 0) delta += 5.0
                    uncertainties += "Pola bandit Dustville Duel BELUM TERVERIFIKASI"
                }
            }
        }

        // Mode-specific strategic rules driven cleanly from StrategyProfile
        if (strategy.arcadeLineBlast && sim.destroyedCount >= 6) {
            delta += 8.0
            reasons += "Arcade Man: sapuan baris/kolom penuh"
        }
        if (strategy.drillDownBlast && sim.destroyedCount >= 5) {
            delta += 6.0
            reasons += "Drillin' Down: sapu ke bawah kolom"
        }
        if (strategy.laserMatchBlast && sim.destroyedCount >= 5) {
            delta += 6.0
            reasons += "Laser Matches: tembus keping sewarna"
        }
        if (strategy.merge2Enabled && sim.extraMoveCount > 0) {
            delta += 14.0
            reasons += "Merge 2: extra move 2 keping"
        }
        if (strategy.effectiveModeId == "extra_moves" && sim.extraMoveCount > 0) {
            reasons += "Extra Moves (ambang ${strategy.extraMoveMinMatch})"
            uncertainties += "Ambang X=${strategy.extraMoveMinMatch} BELUM TERVERIFIKASI"
        }
        if (strategy.floorIsLavaEnabled) {
            if (sim.lavaTriggeredCols.isNotEmpty()) {
                delta += sim.lavaTriggeredCols.size * 16.0
                reasons += "Floor Is Lava: ledak kolom ke-2×"
            } else if (params.floorIsLavaHits.isEmpty() && params.activeTargetColumn == null) {
                reasons += "Floor Is Lava: siapkan hit pertama kolom"
            }
        }
        if (strategy.colorCrushNonEnergy && sim.destroyedCount >= 5) {
            delta += 7.0
            reasons += "Color Crush: hapus warna non-energi"
        }
        if (strategy.verticalRushEnabled) {
            if (sim.touchedVerticalOnly) {
                delta += 18.0
                reasons += "Vertical Rush: naikkan pengali"
            } else if (sim.touchedHorizontalOnly) {
                delta -= 16.0
                uncertainties += "Vertical Rush: match horizontal me-reset pengali!"
            }
        }
        if (strategy.multiplierMadnessPurple && sim.clearedPurpleCount > 0) {
            delta += sim.clearedPurpleCount * 3.5
            reasons += "Multiplier Madness: +${sim.clearedPurpleCount} ungu"
        }
        if (strategy.matchAndHatchEnabled && sim.extraMoveCount > 0) {
            delta += 18.0
            reasons += "Match & Hatch: extra move → spawn special acak"
            uncertainties += "Jenis special Match & Hatch acak (ESTIMATED)"
        }
        if (strategy.lightsUpEnabled) {
            if (sim.lightsUpHit) {
                delta += 12.0
                reasons += "Lights Up: sentuh kolom khusus"
            } else if (params.activeTargetColumn == null) {
                uncertainties += "Kolom khusus Lights Up belum dipilih"
            }
        }
        if (strategy.vegasViewsEnabled) {
            if (params.highlightedSpots.any { it in sim.clearedCoords }) {
                delta += 14.0
                reasons += "Vegas Views: kena spot 3×"
            } else if (params.highlightedSpots.isEmpty()) {
                uncertainties += "Spot 3× Vegas Views belum ditandai"
            }
        }
        if (strategy.blunderOrChestChargeValue != null && sim.chestChargeBonus > 0) {
            delta += sim.chestChargeBonus * 6.0
            reasons += "Plunder Pirates: +${sim.chestChargeBonus} charge peti"
        }
        if (strategy.jungleJamLeafValue != null && sim.clearedLeafCount > 0) {
            delta += sim.clearedLeafCount * 4.0
            reasons += "Jungle Jam: +${sim.clearedLeafCount * strategy.jungleJamLeafValue} poin leaf"
        }
        if (strategy.frozenFeudEnabled && sim.thawedFrozenCount > 0) {
            delta += sim.thawedFrozenCount * 10.0
            reasons += "Frozen Feud: cairkan ${sim.thawedFrozenCount} keping es"
        }
        if (strategy.candyWorldDualEnergy) {
            reasons += "Candy World: jelly bean merah+biru"
            uncertainties += "Charge internal jelly bean BELUM TERVERIFIKASI"
        }
        if (strategy.effectiveModeId == "hot_color") {
            params.hotColor?.let { reasons += "Hot Color: ${it.displayName} (${it.symbol})" }
            uncertainties += "Nilai Hot Color & rotasi BELUM TERVERIFIKASI"
        }
        if (strategy.effectiveModeId == "energized") {
            if (params.energizedColors.isNotEmpty()) {
                reasons += "Energized: ${params.energizedColors.joinToString("/") { it.symbol }}"
            } else {
                uncertainties += "2 warna Energized belum dipilih"
            }
        }
        if (strategy.lateMultiplierBonus) {
            val isLate = params.isFinalRound(mode) || (params.movesRemaining ?: 99) <= 2
            if (!isLate && sim.createdSpecials.isNotEmpty()) {
                delta += sim.createdSpecials.size * 5.0
                reasons += "Bangun special untuk pengali akhir"
            } else if (isLate && sim.directPoints >= 12) {
                delta += sim.directPoints * 0.25
                reasons += "Panen pengali tinggi di akhir!"
            }
        }
        if (strategy.winByRounds && (params.isFinalRound(mode) || (params.movesRemaining ?: 99) <= 2)) {
            if (sim.extraMoveCount > 0) delta += 8.0
            reasons += "Win by Rounds: amankan ronde ini"
        }
        if (strategy.isIndependentBoard) {
            reasons += "Showdown: papan independen"
        }

        // Timer-vs-animation penalty strictly differentiates Standard PvP vs Party/Rumble/Showdown vs Cosmic
        val timeLeft = if (strategy.effectiveModeId == "cosmic_rush") params.oxygenSeconds else params.turnSecondsRemaining
        if (strategy.timerRule == TimerPauseRule.RUNS_DURING_ANIMATION && timeLeft != null && timeLeft <= 12) {
            val animPenalty = sim.cascadeWaves * 6.5 + sim.specialChainCount * 4.0
            delta -= animPenalty
            if (sim.cascadeWaves >= 2) uncertainties += "Waktu menipis — cascade panjang berisiko"
        }

        // Tap or Swap / recent unverified modes honesty note
        if (strategy.effectiveModeId == "tap_or_swap") {
            uncertainties += "Mode Tap or Swap: ESTIMATED konservatif"
        }

        // Score Rally overshoot honesty note
        if (strategy.capsScoreAtCheckpoint && sim.directPoints > sim.cappedCheckpointPoints) {
            val wasted = sim.directPoints - sim.cappedCheckpointPoints
            uncertainties += "Kelebihan $wasted poin di atas checkpoint mubazir"
        }

        // Uncertainty on cascade booster charge
        if (sim.chargeBlueUpper > sim.chargeBlueLower) {
            uncertainties += "Charge cascade ${sim.chargeBlueLower}–${sim.chargeBlueUpper} (ESTIMATED)"
        }

        return ModifierAdjustment(delta, reasons.distinct(), uncertainties.distinct())
    }
}
````

### `app/src/main/java/com/example/engine/MonteCarloRefill.kt`

````kotlin
package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.PieceColor
import com.example.model.SwapPair
import kotlin.math.ceil
import kotlin.random.Random

/**
 * Dirichlet-smoothed empirical refill distribution learned per color profile
 * (Normal vs Assist) from real sessions. Falls back to uniform (ESTIMATED)
 * when sample counts are low so no color ever gets zero probability.
 */
data class RefillDistribution(
    val counts: Map<PieceColor, Int> = emptyMap(),
    val alphaPrior: Double = 3.0
) {
    val totalObserved: Int get() = counts.values.sum()
    val isLearned: Boolean get() = totalObserved >= 30

    fun weightsFor(palette: List<PieceColor>): Map<PieceColor, Double> =
        palette.associateWith { (counts[it] ?: 0) + alphaPrior }

    fun observe(colors: Iterable<PieceColor>): RefillDistribution {
        val next = counts.toMutableMap()
        for (c in colors) next[c] = (next[c] ?: 0) + 1
        return copy(counts = next)
    }
}

/**
 * Chain-aware Monte Carlo distribution metrics computed with Common Random Numbers (CRN).
 */
data class MonteCarloMetrics(
    val sampleCount: Int,
    val pointsP25: Double,
    val pointsMean: Double,
    val pointsP90: Double,
    val chainDepthMean: Double,
    val chainDepthP90: Double,
    val specialChainMean: Double,
    val extraMoveChainEv: Double,
    val deadBoardRisk: Double,
    val beam2PlyEv: Double,
    val opponentExpectimaxPenalty: Double,
    val extraCascadeProbability: Double,
    val isLearnedRefill: Boolean
)

object MonteCarloRefill {

    /**
     * Evaluates a single candidate swap across [sampleCount] Common Random Numbers (CRN)
     * sequences keyed by `(boardSignature, sampleIndex)` so all candidates share the
     * exact same refill streams (variance reduction + full determinism).
     */
    fun evaluateCandidate(
        board: BoardState,
        boardSignature: Long,
        pair: SwapPair,
        mode: GameMode,
        params: EventParameters,
        sampleCount: Int,
        refillDistribution: RefillDistribution,
        enableBeam2Ply: Boolean,
        enableExpectimaxPvP: Boolean,
        strategyProfile: StrategyProfile? = null,
        maxCascadeDepth: Int = CascadeSimulator.MAX_CASCADE_DEPTH,
        deadlineNanos: Long = Long.MAX_VALUE
    ): MonteCarloMetrics {
        if (sampleCount <= 0) {
            return MonteCarloMetrics(
                sampleCount = 0, pointsP25 = 0.0, pointsMean = 0.0, pointsP90 = 0.0,
                chainDepthMean = 0.0, chainDepthP90 = 0.0, specialChainMean = 0.0,
                extraMoveChainEv = 0.0, deadBoardRisk = 0.0, beam2PlyEv = 0.0,
                opponentExpectimaxPenalty = 0.0, extraCascadeProbability = 0.0,
                isLearnedRefill = refillDistribution.isLearned
            )
        }

        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        val weights = if (refillDistribution.isLearned) {
            refillDistribution.weightsFor(board.activePalette)
        } else {
            null
        }

        val pointsList = DoubleArray(sampleCount)
        val depths = DoubleArray(sampleCount)
        var completedSamples = 0
        var extraCascadeSamples = 0
        var specialChainsSum = 0.0
        var extraMovesSum = 0.0
        var deadBoards = 0
        var beamSum = 0.0
        var oppReplySum = 0.0

        for (i in 0 until sampleCount) {
            if (System.nanoTime() >= deadlineNanos) break
            // CRN seed: strictly determined by board signature + sample index
            val seed = (boardSignature xor (i.toLong() * -0x61c8864680b583ebL))
            val rng = Random(seed)
            val crnProvider: (Int, Int, Int, List<PieceColor>, Map<PieceColor, Double>?) -> PieceColor =
                { wave, col, slot, palette, w ->
                    sampleCrnColor(boardSignature, i, wave, col, slot, palette, w)
                }
            val sim = CascadeSimulator.simulateSwap(
                board = board,
                pair = pair,
                mode = mode,
                params = params,
                maxCascadeDepth = maxCascadeDepth,
                refillRng = rng,
                refillWeights = weights,
                crnRefillProvider = crnProvider,
                strategyProfile = strategy,
                deadlineNanos = deadlineNanos
            )
            if (System.nanoTime() >= deadlineNanos) break
            val pts = if (strategy.capsScoreAtCheckpoint) sim.cappedCheckpointPoints.toDouble() else sim.directPoints.toDouble()

            val canUseBeamThisSample = enableBeam2Ply && (!strategy.isPvpOpponentActive || sim.extraMoveCount > 0)
            val canUseExpectimaxThisSample = enableExpectimaxPvP && strategy.useOpponentExpectimax && sim.extraMoveCount == 0
            val followSwaps = enumeratePrioritizedLegalSwaps(
                board = sim.finalBoard,
                squareMatchEnabled = strategy.squareMatchEnabled,
                extraMoveMinMatch = strategy.extraMoveMinMatch,
                merge2Enabled = strategy.merge2Enabled,
                maxCheck = 16
            )
            if (System.nanoTime() >= deadlineNanos) break
            var sampleBeam = 0.0
            var sampleOppReply = 0.0
            if (followSwaps.isEmpty()) {
                deadBoards++
            } else if (canUseBeamThisSample || canUseExpectimaxThisSample) {
                var bestFollowVal = 0.0
                var bestOppDanger = 0.0
                var sampleInterrupted = false
                for (follow in followSwaps) {
                    if (System.nanoTime() >= deadlineNanos) {
                        sampleInterrupted = true
                        break
                    }
                    val fSim = CascadeSimulator.simulateSwap(
                        board = sim.finalBoard,
                        pair = follow,
                        mode = mode,
                        params = params,
                        maxCascadeDepth = 2,
                        refillRng = null,
                        refillWeights = null,
                        strategyProfile = strategy,
                        deadlineNanos = deadlineNanos
                    )
                    if (System.nanoTime() >= deadlineNanos) {
                        sampleInterrupted = true
                        break
                    }
                    val basePts = if (strategy.capsScoreAtCheckpoint) fSim.cappedCheckpointPoints else fSim.directPoints
                    val valScore = basePts + fSim.extraMoveCount * 18.0 + fSim.createdSpecials.size * 12.0
                    if (valScore > bestFollowVal) bestFollowVal = valScore
                    if (canUseExpectimaxThisSample) {
                        val danger = valScore + fSim.triggeredSpecials.size * 10.0 + fSim.opponentRedCharge * 4.0
                        if (danger > bestOppDanger) bestOppDanger = danger
                    }
                }
                if (sampleInterrupted) break
                if (canUseBeamThisSample) sampleBeam = bestFollowVal * 0.45
                if (canUseExpectimaxThisSample) sampleOppReply = bestOppDanger
            }

            pointsList[completedSamples] = pts
            depths[completedSamples] = sim.cascadeWaves.toDouble()
            if (sim.cascadeWaves > 1) extraCascadeSamples++
            specialChainsSum += sim.specialChainCount
            extraMovesSum += sim.extraMoveCount
            beamSum += sampleBeam
            oppReplySum += sampleOppReply
            completedSamples++
        }

        if (completedSamples == 0) {
            return MonteCarloMetrics(
                sampleCount = 0, pointsP25 = 0.0, pointsMean = 0.0, pointsP90 = 0.0,
                chainDepthMean = 0.0, chainDepthP90 = 0.0, specialChainMean = 0.0,
                extraMoveChainEv = 0.0, deadBoardRisk = 0.0, beam2PlyEv = 0.0,
                opponentExpectimaxPenalty = 0.0, extraCascadeProbability = 0.0,
                isLearnedRefill = refillDistribution.isLearned
            )
        }
        val completedPoints = pointsList.copyOf(completedSamples).apply { sort() }
        val completedDepths = depths.copyOf(completedSamples).apply { sort() }
        val p25 = percentile(completedPoints, 0.25)
        val p90 = percentile(completedPoints, 0.90)
        val depthP90 = percentile(completedDepths, 0.90)

        return MonteCarloMetrics(
            sampleCount = completedSamples,
            pointsP25 = p25,
            pointsMean = completedPoints.average(),
            pointsP90 = p90,
            chainDepthMean = completedDepths.average(),
            chainDepthP90 = depthP90,
            specialChainMean = specialChainsSum / completedSamples,
            extraMoveChainEv = extraMovesSum / completedSamples,
            deadBoardRisk = deadBoards.toDouble() / completedSamples,
            beam2PlyEv = beamSum / completedSamples,
            opponentExpectimaxPenalty = oppReplySum / completedSamples,
            extraCascadeProbability = extraCascadeSamples.toDouble() / completedSamples,
            isLearnedRefill = refillDistribution.isLearned
        )
    }

    private fun sampleCrnColor(
        boardSig: Long,
        sampleIdx: Int,
        wave: Int,
        col: Int,
        slot: Int,
        palette: List<PieceColor>,
        weights: Map<PieceColor, Double>?
    ): PieceColor {
        // SplitMix64 deterministic coordinate-keyed mixer so every swap sees identical refill streams
        var z = boardSig +
            sampleIdx.toLong() * 0x9E3779B97F4A7C15UL.toLong() +
            wave.toLong() * 0xBF58476D1CE4E5B9UL.toLong() +
            col.toLong() * 0x94D049BB133111EBUL.toLong() +
            slot.toLong() * 0x517CC1B727220A95UL.toLong()
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        z = z xor (z ushr 31)
        val u = ((z ushr 11) and 0x1FFFFFFFFFFFFFL).toDouble() / (1L shl 53).toDouble()
        if (weights.isNullOrEmpty()) {
            val idx = (u * palette.size).toInt().coerceIn(0, palette.size - 1)
            return palette[idx]
        }
        val total = palette.sumOf { (weights[it] ?: 1.0).coerceAtLeast(0.05) }
        var pick = u * total
        for (color in palette) {
            pick -= (weights[color] ?: 1.0).coerceAtLeast(0.05)
            if (pick <= 0.0) return color
        }
        return palette.last()
    }

    private fun percentile(sorted: DoubleArray, q: Double): Double {
        if (sorted.isEmpty()) return 0.0
        val idx = (ceil(q * sorted.size).toInt() - 1).coerceIn(0, sorted.size - 1)
        return sorted[idx]
    }

    private fun enumeratePrioritizedLegalSwaps(
        board: BoardState,
        squareMatchEnabled: Boolean,
        extraMoveMinMatch: Int,
        merge2Enabled: Boolean,
        maxCheck: Int
    ): List<SwapPair> {
        val scored = mutableListOf<Pair<SwapPair, Int>>()
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val a = CellCoord(r, c)
                if (!board.isMovable(a)) continue
                for (b in listOf(CellCoord(r, c + 1), CellCoord(r + 1, c))) {
                    if (!board.inBounds(b.row, b.col) || !board.isMovable(b)) continue
                    val ca = board.cellAt(a)
                    val cb = board.cellAt(b)
                    val isCombo = (ca is CellContent.SpecialPiece && ca.type.isCombinableSpecial) &&
                        (cb is CellContent.SpecialPiece && cb.type.isCombinableSpecial)
                    if (isCombo) {
                        scored += SwapPair(a, b) to 100
                    } else {
                        val groups = MatchDetector.detect(
                            board = board.swapped(SwapPair(a, b)),
                            squareMatchEnabled = squareMatchEnabled,
                            preferredSpawnCells = setOf(a, b),
                            extraMoveMinMatch = extraMoveMinMatch,
                            merge2Enabled = merge2Enabled
                        )
                        if (groups.isNotEmpty()) {
                            val priority = groups.sumOf { g ->
                                g.cells.size + (if (g.grantsExtraMove) 20 else 0) + (if (g.spawnSpecial != null) 15 else 0)
                            }
                            scored += SwapPair(a, b) to priority
                        }
                    }
                }
            }
        }
        return scored.sortedByDescending { it.second }.take(maxCheck).map { it.first }
    }
}
````

### `app/src/main/java/com/example/engine/PairRecommender.kt`

````kotlin
package com.example.engine

import com.example.model.BoosterCatalog
import com.example.model.BoosterEffectPrimitive
import com.example.model.BoosterEntry
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.OfficialModeEntry
import com.example.model.PerkCatalog
import com.example.model.PerkEntry
import com.example.model.TimerPauseRule
import com.example.model.UserInventoryProfile
import com.example.model.VerificationStatus

/**
 * Pre-match PairRecommender scoring all 40 × C(14, 2) = 3.640 combinations
 * using catalog primitives, StrategyProfile mode/modifier rules, perk synergies,
 * inventory/trophy filtering, economic stakes/shield warnings, and a Top-3 diversity
 * constraint (distinct boosters unless user locks one booster).
 */
data class PairRecommendation(
    val rank: Int,
    val booster: BoosterEntry,
    val perk1: PerkEntry,
    val perk2: PerkEntry,
    val score: Double,
    val reason: String,
    val confidenceLabel: String,
    val targetHint: String?,
    val isIdealUnowned: Boolean,
    val economyWarning: String? = null
)

object PairRecommender {

    fun recommend(
        mode: GameMode,
        params: EventParameters,
        inventory: UserInventoryProfile,
        filterByInventory: Boolean = inventory.isConfigured,
        lockedBoosterId: String? = null,
        maxResults: Int = 3,
        officialMode: OfficialModeEntry? = null,
        strategyProfile: StrategyProfile? = null
    ): List<PairRecommendation> {
        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params, officialMode)
        val unlockedPerks = PerkCatalog.unlockedAt(inventory.trophyCount)
        val boosterPool = if (lockedBoosterId != null) {
            listOfNotNull(BoosterCatalog.findById(lockedBoosterId))
        } else {
            BoosterCatalog.allBoosters
        }
        val perkList = PerkCatalog.allPerks

        val candidates = mutableListOf<PairRecommendation>()
        val blueBlockedForCharge = ModifierId.ENERGIZED in strategy.effectiveModifiers ||
            ModifierId.RAINBOW_ENERGY in strategy.effectiveModifiers ||
            strategy.effectiveModeId == "energized"

        for (booster in boosterPool) {
            val hasExplicitOwnedBoosters = inventory.ownedBoosterIds.isNotEmpty()
            val boosterOwned = !filterByInventory ||
                (if (hasExplicitOwnedBoosters) {
                    booster.id in inventory.ownedBoosterIds
                } else {
                    !inventory.isConfigured || booster.tier.ordinal <= 1
                })

            if (filterByInventory && inventory.isConfigured && !boosterOwned) {
                continue
            }

            val bScore = scoreBoosterForContext(booster, mode, params, inventory, strategy)

            for (i in perkList.indices) {
                val p1 = perkList[i]
                val p1Ok = !filterByInventory || (p1.id in unlockedPerks && (p1.isFreeUnlimited || inventory.ownedPerkIds.isEmpty() || p1.id in inventory.ownedPerkIds))
                if (!p1Ok) continue

                for (j in i + 1 until perkList.size) {
                    val p2 = perkList[j]
                    val p2Ok = !filterByInventory || (p2.id in unlockedPerks && (p2.isFreeUnlimited || inventory.ownedPerkIds.isEmpty() || p2.id in inventory.ownedPerkIds))
                    if (!p2Ok) continue

                    val pScore = scorePerkPairForContext(p1, p2, booster, mode, params, blueBlockedForCharge, strategy)
                    val total = bScore + pScore
                    val targetHint = listOfNotNull(p1.targetInstruction, p2.targetInstruction)
                        .takeIf { it.isNotEmpty() }
                        ?.joinToString(" • ")

                    val confidence = when {
                        strategy.hasSoloRebalanceNotice && booster.soloStatus == VerificationStatus.UNKNOWN ->
                            "Rendah (Solo rebalance UNKNOWN)"
                        booster.status == VerificationStatus.ESTIMATED ||
                            p1.status == VerificationStatus.ESTIMATED ||
                            p2.status == VerificationStatus.ESTIMATED -> "Sedang (ESTIMATED)"
                        else -> "Tinggi (komunitas)"
                    }

                    val economyWarning = if (
                        !inventory.shieldActive &&
                        booster.tier.isPremiumLegends &&
                        (strategy.effectiveModeId == "booster_run" ||
                            strategy.effectiveModeId == "gold_rush" ||
                            inventory.stakesMultiplier >= 3)
                    ) {
                        "Risiko: ${booster.tier.displayName} hangus bila kalah tanpa Shield (Stakes x${inventory.stakesMultiplier})."
                    } else null

                    val isIdealUnowned = filterByInventory && (!boosterOwned || p1.id !in unlockedPerks || p2.id !in unlockedPerks)
                    candidates += PairRecommendation(
                        rank = 0,
                        booster = booster,
                        perk1 = p1,
                        perk2 = p2,
                        score = total,
                        reason = buildReason(booster, p1, p2, mode, params, strategy),
                        confidenceLabel = confidence,
                        targetHint = targetHint,
                        isIdealUnowned = isIdealUnowned,
                        economyWarning = economyWarning
                    )
                }
            }
        }

        // Enforce diversity constraint across Top 3: distinct boosters unless user locked one
        val sorted = candidates.sortedWith(
            compareByDescending<PairRecommendation> { it.score }
                .thenBy { it.booster.id }
                .thenBy { it.perk1.id }
        )

        val picked = mutableListOf<PairRecommendation>()
        val usedBoosters = mutableSetOf<String>()
        for (item in sorted) {
            if (lockedBoosterId == null && item.booster.id in usedBoosters) continue
            picked += item.copy(rank = picked.size + 1)
            usedBoosters += item.booster.id
            if (picked.size >= maxResults) break
        }
        return picked
    }

    private fun scoreBoosterForContext(
        b: BoosterEntry,
        mode: GameMode,
        params: EventParameters,
        inventory: UserInventoryProfile,
        strategy: StrategyProfile
    ): Double {
        var score = 10.0 + b.tier.ordinal * 1.1
        val prims = setOf(b.effectPrimitive) + b.secondaryPrimitives
        val effId = strategy.effectiveModeId

        if (b.id in inventory.powerUpBoosterIds && b.hasPowerUpVersion) score += 14.0
        if (b.chargeCostBlue == 6) score += 3.5
        if (b.snowballSelfCharge) score += 4.5

        // Super Sprint (½ charge cost) & Boosted (-1 cost) uplift heavier boosters
        if (strategy.boosterCostHalf && b.chargeCostBlue >= 7) score += 6.5
        if (strategy.boosterCostDelta < 0) score += 2.0
        if (strategy.maxActivationsPerRound != null && BoosterEffectPrimitive.CLEAR_COLORS in prims) score += 6.0

        // Palette & color modifiers
        if (ModifierId.RAINBOW in strategy.effectiveModifiers || effId == "rainbow" ||
            effId == "hot_color" || ModifierId.HOT_COLOR in strategy.effectiveModifiers
        ) {
            if (BoosterEffectPrimitive.CLEAR_COLORS in prims || BoosterEffectPrimitive.RECOLOR in prims) score += 14.0
            if (b.id == "froggy_fu" && (ModifierId.RAINBOW in strategy.effectiveModifiers || effId == "rainbow")) score += 18.0
        }
        if (strategy.mushroomsEnabled) {
            if (BoosterEffectPrimitive.SPAWN_SPECIAL in prims || b.id == "cleo_cadabra" || b.id == "brocco_boogie") score += 12.0
        }
        if (strategy.multiplierMadnessPurple) {
            if (BoosterEffectPrimitive.RECOLOR in prims || BoosterEffectPrimitive.CLEAR_COLORS in prims) score += 12.0
            if (b.id == "vinnie_valentine" || b.id == "doctor_color") score += 7.0
        }
        if (strategy.matchAndHatchEnabled || strategy.merge2Enabled) {
            if (BoosterEffectPrimitive.SPAWN_SPECIAL in prims || b.snowballSelfCharge) score += 10.0
        }
        if (strategy.floorIsLavaEnabled || strategy.lightsUpEnabled || strategy.vegasViewsEnabled ||
            strategy.blunderOrChestChargeValue != null || strategy.frozenFeudEnabled
        ) {
            if (BoosterEffectPrimitive.PLAYER_TARGET_AREA in prims || BoosterEffectPrimitive.LINE_SWEEP in prims) score += 11.0
        }

        // Continuous timer modes strictly penalize long animations
        if (strategy.timerRule == TimerPauseRule.RUNS_DURING_ANIMATION || strategy.timerRule == TimerPauseRule.OXYGEN_BOOSTER_PAUSE_ONLY) {
            if (b.animationLengthSeconds <= 2.3f) score += 10.0
            if (b.animationLengthSeconds >= 2.8f) score -= 7.0
            if (b.snowballSelfCharge) score += 9.0
        }

        when (effId) {
            "cosmic_rush", "speed_solo" -> {
                if (b.snowballSelfCharge || b.id == "ufo_se" || b.id == "ufo") score += 15.0
            }
            "score_rally" -> {
                if (BoosterEffectPrimitive.RECOLOR in prims || b.id == "vinnie_valentine" || b.id == "doctor_color") score += 11.0
            }
            "best_turn_wins" -> {
                if (b.id == "billie_boom" || b.id == "all_aboard_se" || b.id == "all_aboard") score += 16.0
                if (BoosterEffectPrimitive.CLEAR_COLORS in prims) score += 8.0
            }
            "perfect_heist", "solo_quest" -> {
                if (BoosterEffectPrimitive.PLAYER_TARGET_AREA in prims || BoosterEffectPrimitive.LINE_SWEEP in prims) score += 10.0
                if (b.chargeCostBlue == 6) score += 4.0
            }
            "mutation_lab_solo", "mutation_lab_daily" -> {
                if (BoosterEffectPrimitive.SPAWN_SPECIAL in prims || b.snowballSelfCharge) score += 11.0
            }
            "knockout" -> {
                if (BoosterEffectPrimitive.CLEAR_COLORS in prims || BoosterEffectPrimitive.LINE_SWEEP in prims) score += 10.0
            }
            "win_by_rounds" -> {
                if (b.chargeCostBlue == 6 || b.animationLengthSeconds <= 2.2f) score += 8.0
                if (BoosterEffectPrimitive.SPAWN_SPECIAL in prims) score += 6.0
            }
            "vertical_rush", "arcade_man", "drillin_down", "laser_matches" -> {
                if (BoosterEffectPrimitive.LINE_SWEEP in prims || BoosterEffectPrimitive.SPAWN_SPECIAL in prims) score += 9.0
            }
            "jungle_jam", "gimme_greens" -> {
                if (BoosterEffectPrimitive.CLEAR_COLORS in prims || BoosterEffectPrimitive.PLAYER_TARGET_AREA in prims) score += 9.0
            }
        }
        if (strategy.bombsAwayEnabled || strategy.funkyTilesEnabled || strategy.dustvilleDuelEnabled) {
            if (BoosterEffectPrimitive.LINE_SWEEP in prims || BoosterEffectPrimitive.PLAYER_TARGET_AREA in prims) score += 10.0
        }

        // Conflicts
        if (b.conflictWithColorCrush && strategy.colorCrushNonEnergy) score -= 20.0

        // Economy protection for high-stakes / Booster Run / Gold Rush without Shield
        if (!inventory.shieldActive && (effId == "booster_run" || effId == "gold_rush")) {
            if (b.tier.isPremiumLegends) score -= 7.0
        }

        // Remember last used booster for this mode as slight tie-break boost
        if (inventory.lastUsedByMode[mode]?.first == b.id) score += 2.5

        return score
    }

    private fun scorePerkPairForContext(
        p1: PerkEntry,
        p2: PerkEntry,
        booster: BoosterEntry,
        mode: GameMode,
        params: EventParameters,
        blueBlocked: Boolean,
        strategy: StrategyProfile
    ): Double {
        val ids = setOf(p1.id, p2.id)
        val prims = setOf(booster.effectPrimitive) + booster.secondaryPrimitives
        val effId = strategy.effectiveModeId
        var score = 0.0

        // Documented high-synergy pairs
        if ("star_maker" in ids && "mini_cleo" in ids && !blueBlocked) score += 24.0
        if ("create_lightning" in ids && "detonator" in ids && !strategy.autoExplodeSpecials) score += 22.0
        if ("energy_boost" in ids && "star_maker" in ids && !blueBlocked) score += 14.0
        if ("energy_boost" in ids && "mini_cleo" in ids) score += 13.0
        if ("teleport" in ids && "create_lightning" in ids) score += 14.0
        if ("teleport" in ids && "detonator" in ids) score += 12.0
        if ("mini_cobra" in ids && "mini_cleo" in ids) score += 15.0
        if ("remove_cross" in ids && "hammer" in ids && (effId == "perfect_heist" || effId == "solo_quest" || effId == "plunder_pirates")) score += 14.0
        if ("mini_wand" in ids && "energy_boost" in ids) score += 12.0
        if ("mini_mastermind" in ids && "shuffle" in ids) score += 6.0

        // Individual perk utility in context
        if ("energy_boost" in ids && (BoosterEffectPrimitive.CLEAR_COLORS in prims || BoosterEffectPrimitive.LINE_SWEEP in prims)) score += 10.0
        if ("star_maker" in ids && !blueBlocked) score += 5.0
        if ("mini_cleo" in ids && (strategy.mushroomsEnabled || strategy.matchAndHatchEnabled)) score += 11.0
        if ("mini_cobra" in ids && (ModifierId.RAINBOW in strategy.effectiveModifiers || effId == "rainbow" || effId == "hot_color" || strategy.multiplierMadnessPurple)) score += 9.0
        if ("teleport" in ids && (strategy.isBestTurnWins || strategy.matchAndHatchEnabled || strategy.merge2Enabled)) score += 9.0
        if ("create_lightning" in ids && (strategy.isHpMode || strategy.matchAndHatchEnabled)) score += 8.0
        if ("hammer" in ids && (effId == "perfect_heist" || effId == "solo_quest" || strategy.floorIsLavaEnabled || strategy.lightsUpEnabled || strategy.vegasViewsEnabled || strategy.blunderOrChestChargeValue != null)) score += 8.0
        if (effId == "cosmic_rush" && "star_maker" in ids && !blueBlocked) score += 8.0
        if (strategy.isTimerContinuous && ("mini_wand" in ids || "detonator" in ids || "energy_boost" in ids)) score += 6.0
        if (ModifierId.PERK_RELOAD in strategy.effectiveModifiers && ("create_lightning" in ids || "detonator" in ids || "teleport" in ids)) score += 6.0
        if ((strategy.bombsAwayEnabled || strategy.dustvilleDuelEnabled) && ("hammer" in ids || "remove_cross" in ids)) score += 10.0

        // Modifier conflicts
        if (blueBlocked && "star_maker" in ids) score -= 16.0
        if (strategy.autoExplodeSpecials && "detonator" in ids) score -= 15.0

        return score
    }

    private fun buildReason(
        b: BoosterEntry,
        p1: PerkEntry,
        p2: PerkEntry,
        mode: GameMode,
        params: EventParameters,
        strategy: StrategyProfile
    ): String {
        val ids = setOf(p1.id, p2.id)
        val effId = strategy.effectiveModeId
        val synergy = when {
            strategy.boosterCostHalf && b.chargeCostBlue >= 7 -> "Super Sprint (½ biaya) membuat ${b.shortName} sangat cepat aktif"
            "star_maker" in ids && "mini_cleo" in ids && !strategy.autoExplodeSpecials ->
                "Charge tercepat untuk ${strategy.officialMode.displayName} (Star Maker + Mini Cleo)"
            "create_lightning" in ids && "detonator" in ids && !strategy.autoExplodeSpecials ->
                "Rantai special terjamin (2 Lightning + Detonator)"
            "teleport" in ids && "create_lightning" in ids ->
                "Dekatkan Lightning untuk kombo papan penuh"
            "mini_cobra" in ids && "mini_cleo" in ids ->
                "Duplikasi warna/special bernilai tinggi"
            (ModifierId.RAINBOW in strategy.effectiveModifiers || effId == "rainbow") && b.id == "froggy_fu" ->
                "Lotus Froggy Fu mengganda di Rainbow"
            effId == "cosmic_rush" && b.snowballSelfCharge ->
                "Siklus cepat menjaga oksigen Cosmic Rush"
            strategy.isBestTurnWins ->
                "Burst 1 giliran maksimal (${b.effectPrimitive.label})"
            strategy.isIndependentBoard ->
                "Animasi cepat ${b.animationLengthSeconds}d cocok untuk Showdown independen"
            strategy.hardZeroSecondLockout ->
                "Animasi pendek (${b.animationLengthSeconds}d) aman dari batas 0d ${strategy.officialMode.displayName}"
            effId == "perfect_heist" || effId == "plunder_pirates" ->
                "Kontrol kolom & target presisi untuk ${strategy.officialMode.displayName}"
            strategy.verticalRushEnabled ->
                "Dukung pengali vertikal & ledakan garis"
            else -> "${b.effectPrimitive.label} cocok untuk ${strategy.officialMode.displayName}"
        }
        return "$synergy."
    }
}
````

### `app/src/main/java/com/example/engine/RecommendationEngineV2.kt`

````kotlin
package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.MoveZone
import com.example.model.RiskProfile
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import com.example.model.UtilityWeights
import java.util.LinkedHashMap

/**
 * Recommendation Engine v2 — Chain-Aware, CRN Monte Carlo, Successive Halving,
 * Expectimax PvP, Risk-Adjusted Utility (P25/EV/P90), and separated Simulation
 * Cache vs Context Re-Scoring (< 5 ms on HUD-only changes).
 */
data class MoveRecommendation(
    val rank: Int,
    val swap: SwapPair,
    val priorityTier: Int,
    val utilityScore: Double,
    val riskProfile: RiskProfile,
    val badgeTag: String,
    val reasons: List<String>,
    val uncertainties: List<String>,
    val uncertainInputCells: Int,
    val netMoveCost: Int,
    val cascadeEstimated: Boolean,
    val isSpecialCombo: Boolean,
    val clearedCoords: Set<CellCoord>,
    val pointsP25: Double?,
    val pointsEv: Double?,
    val pointsP90: Double?,
    val chainDepthMean: Double?,
    val chainDepthP90: Double?,
    val specialChainMean: Double?,
    val extraMoveChainEv: Double?,
    val deadBoardRisk: Double?,
    val chargeRange: IntRange,
    val simulation: SimulationResult,
    val extraCascadeProbability: Double? = null,
    val mcSampleCount: Int? = null
)

sealed interface EvaluationResult {
    data class Recommendations(
        val moves: List<MoveRecommendation>,
        val timingAdvice: TimingAdvice,
        val riskProfile: RiskProfile,
        val elapsedMs: Long,
        val degradedReason: String? = null,
        val usedCache: Boolean = false
    ) : EvaluationResult

    data class OutOfMoves(val message: String = "0 langkah — Game Over") : EvaluationResult
    data class DeadBoard(val message: String = "Papan buntu — tidak ada langkah legal. Pakai Shuffle.") : EvaluationResult
    data class InsufficientBoard(val message: String = "Terlalu banyak sel tidak yakin — menunggu papan stabil.") : EvaluationResult
}

object RecommendationEngineV2 {

    private data class SimCacheKey(
        val boardSig: Long,
        val confidenceSig: Long,
        val physicalModHash: Int,
        val modeName: String,
        val killSwitch: KillSwitchConfig,
        val thermalLevel: ThermalLevel,
        val weightsHash: Int,
        val refillHash: Int,
        val capGapKey: Int
    )
    private data class BaseCandidate(
        val pair: SwapPair,
        val sim: SimulationResult,
        val priorityTier: Int,
        val baseUtility: Double,
        val breaksSpecialCombo: Boolean,
        val breaksMatch4: Boolean,
        val fillerScore: Int,
        val isExtraMove: Boolean,
        val reasons: List<String>,
        val uncertainties: List<String>,
        val uncertainInputCells: Int,
        val mc: MonteCarloMetrics? = null
    )

    // LRU simulation cache separated strictly from HUD context re-scoring
    private const val MAX_CACHE_ENTRIES = 24
    private val simCache = object : LinkedHashMap<SimCacheKey, List<BaseCandidate>>(MAX_CACHE_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<SimCacheKey, List<BaseCandidate>>?): Boolean =
            size > MAX_CACHE_ENTRIES
    }

    fun clearCache() {
        synchronized(simCache) { simCache.clear() }
    }

    fun evaluate(
        board: BoardState,
        mode: GameMode,
        params: EventParameters,
        weights: UtilityWeights = UtilityWeights(),
        killSwitch: KillSwitchConfig = KillSwitchConfig(),
        thermalLevel: ThermalLevel = ThermalLevel.NORMAL,
        refillDistribution: RefillDistribution = RefillDistribution(),
        maxSuggestions: Int = 5
    ): EvaluationResult {
        val startNanos = System.nanoTime()
        val strategy = StrategyProfileResolver.resolve(mode, params)
        val moveZone = params.moveZone(mode)

        // L = 0 -> never publish a fake swap, except if live OCR/Pip glitches on fully visible board
        if (moveZone == MoveZone.OUT_OF_MOVES) {
            val isLiveOcrGlitch = (params.movesSource == com.example.model.MoveSource.OCR || params.movesSource == com.example.model.MoveSource.PIPS) && board.unknownRatio() <= 0.40f
            if (!isLiveOcrGlitch) {
                return EvaluationResult.OutOfMoves()
            }
        }

        if (board.unknownRatio() > 0.72f) {
            return EvaluationResult.InsufficientBoard()
        }

        val boardSig = board.signature()
        val confidenceSig = confidenceSignature(board)
        val capGapKey = if (strategy.capsScoreAtCheckpoint) (params.nextCheckpointGap() ?: -1) else -2
        val cacheKey = SimCacheKey(
            boardSig = boardSig,
            confidenceSig = confidenceSig,
            physicalModHash = params.physicalModifierHash(),
            modeName = "${mode.name}:${strategy.effectiveModeId}",
            killSwitch = killSwitch,
            thermalLevel = thermalLevel,
            weightsHash = weights.hashCode(),
            refillHash = if (refillDistribution.isLearned) refillDistribution.counts.hashCode() else 0,
            capGapKey = capGapKey
        )
        val cachedBase = synchronized(simCache) { simCache[cacheKey] }
        val usedCache = cachedBase != null

        var candidates = if (cachedBase != null) {
            cachedBase
        } else {
            val built = buildBaseCandidates(board, mode, params, weights, strategy)
            if (built.isEmpty()) {
                return EvaluationResult.DeadBoard()
            }
            synchronized(simCache) { simCache[cacheKey] = built }
            built
        }

        if (candidates.isEmpty()) {
            return EvaluationResult.DeadBoard()
        }

        val budgetNanos = thermalLevel.timeBudgetMs * 1_000_000L
        val deadlineNanos = startNanos + budgetNanos
        var degradedReason: String? = null

        // Successive Halving Monte Carlo (CRN) — fair comparison across all finalists
        val canRunMc = killSwitch.enableMonteCarlo && thermalLevel.mcRound1Samples > 0 && !usedCache &&
            System.nanoTime() < deadlineNanos
        if (canRunMc) {
            val prePool = candidates
                .sortedWith(baseComparator(mode, params, moveZone, strategy))
                .take(12)

            val round1 = ArrayList<BaseCandidate>(prePool.size)
            for (cand in prePool) {
                if (System.nanoTime() >= deadlineNanos) {
                    degradedReason = "Budget waktu tercapai (Putaran 1 MC)"
                    break
                }
                val m = MonteCarloRefill.evaluateCandidate(
                    board = board,
                    boardSignature = boardSig,
                    pair = cand.pair,
                    mode = mode,
                    params = params,
                    sampleCount = thermalLevel.mcRound1Samples,
                    refillDistribution = refillDistribution,
                    enableBeam2Ply = false,
                    enableExpectimaxPvP = false,
                    strategyProfile = strategy,
                    deadlineNanos = deadlineNanos
                )
                if (m.sampleCount != thermalLevel.mcRound1Samples) {
                    degradedReason = "Budget waktu tercapai (Putaran 1 MC)"
                    break
                }
                round1 += cand.copy(mc = m)
            }

            if (round1.size == prePool.size) {
                // Halve to top finalists with deeper CRN + 2-ply beam + Expectimax PvP
                val finalists = round1
                    .sortedByDescending { it.baseUtility + (it.mc?.pointsMean ?: 0.0) * 1.4 }
                    .take(thermalLevel.finalists.coerceAtLeast(2))

                val round2 = ArrayList<BaseCandidate>(finalists.size)
                var completedAll = true
                for (cand in finalists) {
                    if (System.nanoTime() >= deadlineNanos) {
                        degradedReason = "Budget waktu tercapai (${thermalLevel.label})"
                        completedAll = false
                        break
                    }
                    val m2 = MonteCarloRefill.evaluateCandidate(
                        board = board,
                        boardSignature = boardSig,
                        pair = cand.pair,
                        mode = mode,
                        params = params,
                        sampleCount = thermalLevel.mcRound2Samples,
                        refillDistribution = refillDistribution,
                        enableBeam2Ply = killSwitch.enableBeam2Ply,
                        enableExpectimaxPvP = killSwitch.enableOpponentExpectimax && strategy.useOpponentExpectimax,
                        strategyProfile = strategy,
                        deadlineNanos = deadlineNanos
                    )
                    if (m2.sampleCount != thermalLevel.mcRound2Samples) {
                        degradedReason = "Budget waktu tercapai (${thermalLevel.label})"
                        completedAll = false
                        break
                    }
                    round2 += cand.copy(mc = m2)
                }

                val mergedMap = (if (completedAll) round2 else round1).associateBy { it.pair.canonical() }
                candidates = candidates.map { mergedMap[it.pair.canonical()] ?: it }
                synchronized(simCache) { simCache[cacheKey] = candidates }
            } else {
                degradedReason = degradedReason ?: "Degradasi ke jalur deterministik (${thermalLevel.label})"
            }
        } else if (killSwitch.enableMonteCarlo && thermalLevel.mcRound1Samples > 0 && !usedCache) {
            degradedReason = if (thermalLevel == ThermalLevel.SEVERE) {
                "Adaptasi termal aktif — jalur deterministik"
            } else {
                "Budget waktu tercapai — jalur deterministik"
            }
        }

        // Fast context re-scoring (< 5 ms when using cache!)
        val riskProfile = determineRiskProfile(mode, params, moveZone, strategy)
        val scored = candidates.map { cand ->
            scoreWithContext(cand, mode, params, weights, moveZone, riskProfile, strategy)
        }

        val sorted = scored.sortedWith(finalComparator(mode, params, moveZone, strategy))
        val topList = sorted.take(maxSuggestions.coerceIn(1, 5)).mapIndexed { idx, item ->
            item.copy(rank = idx + 1)
        }

        val specialCount = board.cells.count { it is CellContent.SpecialPiece && it.type.isCombinableSpecial }
        val advice = if (killSwitch.enableTimingAdvisor) {
            TimingAdvisor.advise(mode, params, topList.firstOrNull()?.simulation, specialCount, moveZone, strategy)
        } else {
            TimingAdvice("Timing: Nonaktif", "Di-nonaktifkan via pengaturan kill-switch.")
        }

        val elapsedMs = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(0L)
        return EvaluationResult.Recommendations(
            moves = topList,
            timingAdvice = advice,
            riskProfile = riskProfile,
            elapsedMs = elapsedMs,
            degradedReason = degradedReason,
            usedCache = usedCache
        )
    }

    private fun buildBaseCandidates(
        board: BoardState,
        mode: GameMode,
        params: EventParameters,
        weights: UtilityWeights,
        strategy: StrategyProfile
    ): List<BaseCandidate> {
        val allLegal = mutableListOf<Pair<SwapPair, SimulationResult>>()
        val comboCoords = mutableSetOf<CellCoord>()
        val match4Coords = mutableSetOf<CellCoord>()

        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val a = CellCoord(r, c)
                if (!board.isMovable(a)) continue
                for (b in listOf(CellCoord(r, c + 1), CellCoord(r + 1, c))) {
                    if (!board.inBounds(b.row, b.col) || !board.isMovable(b)) continue
                    val pair = SwapPair(a, b)
                    val ca = board.cellAt(a)
                    val cb = board.cellAt(b)
                    val isCombo = (ca is CellContent.SpecialPiece && ca.type.isCombinableSpecial) &&
                        (cb is CellContent.SpecialPiece && cb.type.isCombinableSpecial)
                    val sim = CascadeSimulator.simulateSwap(
                        board = board,
                        pair = pair,
                        mode = mode,
                        params = params,
                        maxCascadeDepth = CascadeSimulator.MAX_CASCADE_DEPTH,
                        refillRng = null,
                        strategyProfile = strategy
                    )
                    val isLegal = isCombo || sim.destroyedCount > 0 || strategy.anyMove
                    if (isLegal) {
                        if (isCombo) {
                            comboCoords.add(a)
                            comboCoords.add(b)
                        }
                        if (sim.extraMoveCount > 0) {
                            match4Coords.add(a)
                            match4Coords.add(b)
                            match4Coords.addAll(sim.clearedCoords)
                        }
                        allLegal += pair to sim
                    }
                }
            }
        }

        if (allLegal.isEmpty()) return emptyList()

        return allLegal.map { (pair, sim) ->
            val touchesCombo = pair.a in comboCoords || pair.b in comboCoords ||
                sim.clearedCoords.any { it in comboCoords }
            val breaksCombo = comboCoords.isNotEmpty() && !sim.isSpecialComboSwap && touchesCombo
            val touchesMatch4 = pair.a in match4Coords || pair.b in match4Coords ||
                sim.clearedCoords.any { it in match4Coords }
            val breaksMatch4 = match4Coords.isNotEmpty() && sim.extraMoveCount == 0 && !sim.isSpecialComboSwap &&
                sim.createdSpecials.isEmpty() && touchesMatch4

            val tier = computePriorityTier(sim, strategy)
            val reasons = mutableListOf<String>()
            val uncertainties = mutableListOf<String>()
            val affectedInputCoords = (listOf(pair.a, pair.b) + sim.clearedCoords).distinct()
            val uncertainInputCoords = affectedInputCoords.filter { coord ->
                isLowConfidenceInput(board.cellAt(coord))
            }

            if (sim.isSpecialComboSwap) reasons += "Kombo 2 special"
            if (sim.extraMoveCount > 0) {
                reasons += when {
                    strategy.merge2Enabled && sim.destroyedCount == 2 -> "Merge 2 (extra move)"
                    strategy.effectiveModeId == "extra_moves" -> "Match ${strategy.extraMoveMinMatch}+ (extra move)"
                    else -> "Match 4+ (extra move)"
                }
            }
            if (sim.createdSpecials.isNotEmpty()) {
                reasons += "Buat ${sim.createdSpecials.joinToString("+") { it.displayName }}"
            }
            if (sim.specialChainCount > 0) reasons += "Rantai ${sim.specialChainCount} special"
            if (sim.cascadeWaves >= 2) reasons += "${sim.cascadeWaves} gelombang cascade"
            if (sim.chargeBlueLower > 0) reasons += "+${sim.chargeBlueLower} energi"
            if (reasons.isEmpty() && sim.destroyedCount > 0) reasons += "Match biasa (${sim.destroyedCount} keping)"
            if (reasons.isEmpty() && strategy.anyMove) reasons += "Swap bebas (Any Move)"
            if (sim.cascadeEstimated) uncertainties += "Cascade bergantung refill acak (ESTIMATED)"
            if (uncertainInputCoords.isNotEmpty()) {
                uncertainties += "Pembacaan sel kurang yakin: ${uncertainInputCoords.joinToString { it.label() }} (cek bingkai oranye)"
            }

            val baseUtil = sim.directPoints * weights.directPointWeight +
                sim.destroyedCount * weights.destroyedPieceWeight +
                (sim.cascadeWaves - 1).coerceAtLeast(0) * weights.cascadeBonusWeight +
                sim.createdSpecials.size * weights.specialCreatedWeight +
                sim.triggeredSpecials.size * weights.specialTriggeredWeight +
                sim.extraMoveCount * weights.extraMoveWeight +
                sim.chargeBlueLower * weights.boosterChargeWeight +
                sim.mushroomsTriggered * weights.mushroomWeight -
                (if (strategy.useOpponentExpectimax) sim.opponentRedCharge * weights.opponentOpportunityPenalty else 0.0) -
                (if (breaksCombo) weights.breakSpecialComboPenalty else 0.0) -
                (if (breaksMatch4) weights.breakMatch4Penalty else 0.0)

            BaseCandidate(
                pair = pair,
                sim = sim,
                priorityTier = tier,
                baseUtility = baseUtil,
                breaksSpecialCombo = breaksCombo,
                breaksMatch4 = breaksMatch4,
                fillerScore = sim.chargeBlueLower,
                isExtraMove = sim.extraMoveCount > 0,
                reasons = reasons,
                uncertainties = uncertainties,
                uncertainInputCells = uncertainInputCoords.size
            )
        }
    }

    private fun computePriorityTier(sim: SimulationResult, strategy: StrategyProfile): Int {
        return when {
            sim.extraMoveCount > 0 -> 2
            sim.chargeBlueLower > 0 -> 3
            sim.isSpecialComboSwap || sim.createdSpecials.isNotEmpty() || sim.triggeredSpecials.isNotEmpty() ||
                sim.mushroomsTriggered > 0 || sim.chestChargeBonus > 0 || sim.lavaTriggeredCols.isNotEmpty() -> 4
            sim.destroyedCount > 0 || sim.cascadeWaves > 1 || sim.thawedFrozenCount > 0 ||
                (strategy.verticalRushEnabled && sim.touchedVerticalOnly) -> 5
            else -> 7
        }
    }

    private fun determineRiskProfile(
        mode: GameMode,
        params: EventParameters,
        zone: MoveZone,
        strategy: StrategyProfile
    ): RiskProfile {
        if (strategy.isBestTurnWins) return RiskProfile.OPPORTUNISTIC
        if (strategy.defaultRiskProfile == RiskProfile.CONSERVATIVE) return RiskProfile.CONSERVATIVE
        if (zone == MoveZone.LAST) return RiskProfile.OPPORTUNISTIC
        if (strategy.isPvpOpponentActive && params.opponentScore != null) {
            val diff = params.currentScore - params.opponentScore
            if (diff < -120) return RiskProfile.OPPORTUNISTIC
            if (diff > 150) return RiskProfile.CONSERVATIVE
        }
        return strategy.defaultRiskProfile
    }

    private fun scoreWithContext(
        cand: BaseCandidate,
        mode: GameMode,
        params: EventParameters,
        weights: UtilityWeights,
        zone: MoveZone,
        riskProfile: RiskProfile,
        strategy: StrategyProfile
    ): MoveRecommendation {
        val sim = cand.sim
        val modAdj = ModifierRegistry.evaluateAdjustments(mode, params, sim, strategy)

        // Score Rally capped + carryover evaluation
        val baseScore = if (strategy.capsScoreAtCheckpoint) {
            cand.baseUtility - (sim.directPoints - sim.cappedCheckpointPoints).coerceAtLeast(0) * weights.directPointWeight
        } else {
            cand.baseUtility
        }

        // Risk-Adjusted Utility (P25 / EV / P90) — compare against capped base points on Score Rally
        val mc = cand.mc
        val mcBonus = if (mc != null && mc.sampleCount > 0) {
            val refPts = if (strategy.capsScoreAtCheckpoint) sim.cappedCheckpointPoints.toDouble() else sim.directPoints.toDouble()
            val evPts = mc.pointsMean
            val riskTerm = when (riskProfile) {
                RiskProfile.OPPORTUNISTIC -> 0.40 * (mc.pointsP90 - evPts)
                RiskProfile.CONSERVATIVE -> 0.35 * (mc.pointsP25 - evPts)
                RiskProfile.BALANCED -> 0.12 * (mc.pointsP90 - evPts)
            }
            val deadPenalty = mc.deadBoardRisk * weights.deadBoardPenalty
            val oppPenalty = if (strategy.useOpponentExpectimax) mc.opponentExpectimaxPenalty * 0.35 else 0.0
            val beamTerm = if (!strategy.isPvpOpponentActive || sim.extraMoveCount > 0) mc.beam2PlyEv else 0.0
            (evPts - refPts).coerceIn(-40.0, 120.0) * 0.9 + riskTerm + beamTerm - oppPenalty - deadPenalty
        } else {
            0.0
        }

        val totalUtility = baseScore + modAdj.utilityDelta + mcBonus
        val netMoveCost = if (sim.extraMoveCount > 0) 0 else 1

        val gap = params.nextCheckpointGap()
        val reachesTarget = gap != null && sim.cappedCheckpointPoints >= gap && gap > 0

        val badge = when {
            zone == MoveZone.LAST && reachesTarget -> "LAST! ✓"
            zone == MoveZone.LAST && netMoveCost == 0 -> "LAST! 0 netto"
            zone == MoveZone.LAST -> "LAST!"
            zone == MoveZone.CRITICAL && netMoveCost == 0 -> "0 netto"
            sim.isSpecialComboSwap -> "Combo"
            strategy.merge2Enabled && sim.extraMoveCount > 0 && sim.destroyedCount == 2 -> "Merge 2"
            strategy.effectiveModeId == "extra_moves" && sim.extraMoveCount > 0 -> "Match ${strategy.extraMoveMinMatch}+"
            sim.extraMoveCount > 0 -> "Match 4+"
            sim.destroyedCount == 0 && strategy.anyMove -> "Any Move"
            else -> ""
        }

        val tier = if ((zone == MoveZone.LAST || zone == MoveZone.CRITICAL) && (reachesTarget || netMoveCost == 0)) {
            1
        } else if (params.isOxygenCritical(mode) && netMoveCost == 0) {
            1
        } else if (params.isHpCritical(mode) && (reachesTarget || sim.directPoints >= 15)) {
            1
        } else if (params.isFinalRound(mode) && netMoveCost == 0) {
            1
        } else {
            cand.priorityTier
        }

        val allReasons = (cand.reasons + modAdj.reasons).toMutableList()
        if (mc != null && mc.sampleCount > 0) {
            if (mc.chainDepthP90 >= 2.5) allReasons += "Ekor chain P90: %.1f".format(mc.chainDepthP90)
            if (mc.opponentExpectimaxPenalty >= 25.0 && strategy.useOpponentExpectimax) allReasons += "Waspada balasan lawan"
        }
        val allUncertainties = (cand.uncertainties + modAdj.uncertainties).distinct()

        return MoveRecommendation(
            rank = 0,
            swap = cand.pair,
            priorityTier = tier,
            utilityScore = totalUtility,
            riskProfile = riskProfile,
            badgeTag = badge,
            reasons = allReasons.distinct(),
            uncertainties = allUncertainties,
            uncertainInputCells = cand.uncertainInputCells,
            netMoveCost = netMoveCost,
            cascadeEstimated = sim.cascadeEstimated || (mc != null && mc.sampleCount > 0),
            isSpecialCombo = sim.isSpecialComboSwap,
            clearedCoords = sim.clearedCoords,
            pointsP25 = mc?.pointsP25,
            pointsEv = mc?.pointsMean,
            pointsP90 = mc?.pointsP90,
            chainDepthMean = mc?.chainDepthMean,
            chainDepthP90 = mc?.chainDepthP90,
            specialChainMean = mc?.specialChainMean,
            extraMoveChainEv = mc?.extraMoveChainEv,
            deadBoardRisk = mc?.deadBoardRisk,
            chargeRange = sim.chargeBlueLower..sim.chargeBlueUpper,
            simulation = sim,
            extraCascadeProbability = mc?.takeIf { it.sampleCount > 0 }?.extraCascadeProbability,
            mcSampleCount = mc?.takeIf { it.sampleCount > 0 }?.sampleCount
        )
    }

    private fun baseComparator(
        mode: GameMode,
        params: EventParameters,
        zone: MoveZone,
        strategy: StrategyProfile
    ): Comparator<BaseCandidate> =
        Comparator { a, b ->
            if (a.priorityTier != b.priorityTier) return@Comparator a.priorityTier - b.priorityTier
            if (a.uncertainInputCells != b.uncertainInputCells) {
                return@Comparator a.uncertainInputCells - b.uncertainInputCells
            }
            val u = b.baseUtility.compareTo(a.baseUtility)
            if (u != 0) return@Comparator u
            compareRowTieBreak(a.pair, b.pair, a.isExtraMove, strategy.antiGravity)
        }

    private fun finalComparator(
        mode: GameMode,
        params: EventParameters,
        zone: MoveZone,
        strategy: StrategyProfile
    ): Comparator<MoveRecommendation> =
        Comparator { a, b ->
            // 1. Safety class (LAST! / CRITICAL / Oxygen / HP / Final Round)
            val gap = params.nextCheckpointGap()
            val safetyA = safetyClass(a, mode, params, zone, gap)
            val safetyB = safetyClass(b, mode, params, zone, gap)
            if (safetyA != safetyB) return@Comparator safetyA - safetyB

            // 2. Priority tier strictly BEFORE utility score (fixes old prototype bug!)
            if (a.priorityTier != b.priorityTier) return@Comparator a.priorityTier - b.priorityTier

            // Prefer the move whose visible board evidence is more reliable, without
            // allowing confidence to override mode priority or a safety-class move.
            if (a.uncertainInputCells != b.uncertainInputCells) {
                return@Comparator a.uncertainInputCells - b.uncertainInputCells
            }

            // 3. Risk-adjusted utility
            val u = b.utilityScore.compareTo(a.utilityScore)
            if (u != 0) return@Comparator u

            // 4. Explicit Blue Star / filler tie-break
            val fillerDiff = b.chargeRange.first - a.chargeRange.first
            if (fillerDiff != 0) return@Comparator fillerDiff

            // 5. Row tie-break (Match 4+/5+ top first; Match 3 bottom first; reversed on Anti-Gravity)
            val rowCmp = compareRowTieBreak(a.swap, b.swap, a.netMoveCost == 0, strategy.antiGravity)
            if (rowCmp != 0) return@Comparator rowCmp

            // 6. Deterministic coordinate tie-break
            val rA = minOf(a.swap.a.row, a.swap.b.row)
            val rB = minOf(b.swap.a.row, b.swap.b.row)
            if (rA != rB) return@Comparator rA - rB
            minOf(a.swap.a.col, a.swap.b.col) - minOf(b.swap.a.col, b.swap.b.col)
        }

    private fun safetyClass(
        rec: MoveRecommendation,
        mode: GameMode,
        params: EventParameters,
        zone: MoveZone,
        gap: Int?
    ): Int {
        val hitsTarget = gap != null && rec.simulation.cappedCheckpointPoints >= gap && gap > 0
        if (zone == MoveZone.LAST) {
            return when {
                hitsTarget -> 0
                rec.netMoveCost == 0 -> 1
                else -> 2
            }
        }
        if (params.isOxygenCritical(mode) && rec.netMoveCost == 0) return 0
        if (params.isHpCritical(mode) && (hitsTarget || rec.simulation.directPoints >= 15)) return 0
        if (params.isFinalRound(mode) && rec.netMoveCost == 0) return 0
        if (zone == MoveZone.CRITICAL && (hitsTarget || rec.netMoveCost == 0)) return 0
        return 1
    }

    private fun compareRowTieBreak(
        swapA: SwapPair,
        swapB: SwapPair,
        isExtraMovePair: Boolean,
        antiGravity: Boolean
    ): Int {
        val rowA = minOf(swapA.a.row, swapA.b.row)
        val rowB = minOf(swapB.a.row, swapB.b.row)
        return if (isExtraMovePair) {
            // Higher row first so lower setups stay intact (reversed on Anti-Gravity)
            if (antiGravity) rowB - rowA else rowA - rowB
        } else {
            // Match 3: lower row first for normal gravity cascade (reversed on Anti-Gravity)
            if (antiGravity) rowA - rowB else rowB - rowA
        }
    }

    private fun isLowConfidenceInput(content: CellContent): Boolean = when (content) {
        is CellContent.ColorPiece -> content.uncertainKind || !content.confidence.isFinite() ||
            content.confidence < MIN_RECOMMENDATION_CONFIDENCE
        is CellContent.SpecialPiece -> !content.confidence.isFinite() ||
            content.confidence < MIN_RECOMMENDATION_CONFIDENCE
        CellContent.Empty, CellContent.Unknown -> true
    }

    private fun confidenceSignature(board: BoardState): Long {
        var hash = -0x340d631b7bdddcdbL
        val prime = 0x100000001b3L
        for (cell in board.cells) {
            val code = when (cell) {
                is CellContent.ColorPiece -> cell.confidence.toBits().toLong() xor
                    (if (cell.uncertainKind) 0x4000000000000000L else 0L)
                is CellContent.SpecialPiece -> cell.confidence.toBits().toLong() xor 0x2000000000000000L
                CellContent.Empty -> 1L
                CellContent.Unknown -> 2L
            }
            hash = (hash xor code) * prime
        }
        return hash
    }

    private const val MIN_RECOMMENDATION_CONFIDENCE = 0.72f
}
````

### `app/src/main/java/com/example/engine/StrategyProfileResolver.kt`

````kotlin
package com.example.engine

import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.MutationLabVariant
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModeEntry
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.RiskProfile
import com.example.model.TimerPauseRule

/**
 * Single centralized strategy resolver translating (OfficialModeEntry, EventParameters,
 * Modifier[], Booster, 2 Perks) into unified physics, scoring weights, opponent/timer
 * rules, booster charge costs, and honesty badges across MatchDetector, CascadeSimulator,
 * MonteCarloRefill, RecommendationEngineV2, TimingAdvisor, PairRecommender, and Live Overlay.
 */
data class StrategyProfile(
    val officialMode: OfficialModeEntry,
    val effectiveModeId: String,
    val baseEngineMode: GameMode,
    val effectiveModifiers: Set<ModifierId>,
    val paletteSize: Int,
    val antiGravity: Boolean,
    val anyMove: Boolean,
    val squareMatchEnabled: Boolean,
    val merge2Enabled: Boolean,
    val extraMoveMinMatch: Int,
    val autoExplodeSpecials: Boolean,
    val lightningStrike: Boolean,
    val arcadeLineBlast: Boolean,
    val drillDownBlast: Boolean,
    val laserMatchBlast: Boolean,
    val floorIsLavaEnabled: Boolean,
    val colorCrushNonEnergy: Boolean,
    val specialORama: Boolean,
    val verticalRushEnabled: Boolean,
    val matchAndHatchEnabled: Boolean,
    val multiplierMadnessPurple: Boolean,
    val candyWorldDualEnergy: Boolean,
    val frozenFeudEnabled: Boolean,
    val fireworksFestivalEnabled: Boolean,
    val funkyTilesEnabled: Boolean,
    val lightsUpEnabled: Boolean,
    val vegasViewsEnabled: Boolean,
    val colorClimbEnabled: Boolean,
    val scoreMarketEnabled: Boolean,
    val bullseyeBashEnabled: Boolean,
    val gemGrabEnabled: Boolean,
    val bombsAwayEnabled: Boolean,
    val dustvilleDuelEnabled: Boolean,
    val tapOrSwapEnabled: Boolean,
    val jungleJamLeafValue: Int?,
    val blunderOrChestChargeValue: Int?,
    val mushroomsEnabled: Boolean,
    val mightyMushroomsColorVariance: Boolean,
    val effectiveFillerColors: Set<PieceColor>,
    val sharedEnergyRed: Boolean,
    val redAlertActive: Boolean,
    val isIndependentBoard: Boolean,
    val useOpponentExpectimax: Boolean,
    val hasMoveLimit: Boolean,
    val isRoundBased: Boolean,
    val isHpMode: Boolean,
    val timerRule: TimerPauseRule,
    val hardZeroSecondLockout: Boolean,
    val capsScoreAtCheckpoint: Boolean,
    val isBestTurnWins: Boolean,
    val lateMultiplierBonus: Boolean,
    val winByRounds: Boolean,
    val hasSoloRebalanceNotice: Boolean,
    val maxActivationsPerRound: Int?,
    val boosterCostDelta: Int,
    val boosterCostHalf: Boolean,
    val defaultRiskProfile: RiskProfile,
    val strategySummaryTag: String,
    val honestyBadges: List<String>
) {
    val isPvpOpponentActive: Boolean
        get() = officialMode.isPvP && !isIndependentBoard

    val isTimerContinuous: Boolean
        get() = timerRule == TimerPauseRule.RUNS_DURING_ANIMATION
}

object StrategyProfileResolver {

    fun resolve(
        mode: GameMode,
        params: EventParameters,
        officialModeOverride: OfficialModeEntry? = null
    ): StrategyProfile {
        val baseEntry = officialModeOverride
            ?: OfficialModeCatalog.findById(params.selectedOfficialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(mode)

        // Resolve Solo Quest active sub-mode or Mutation Lab 4-variant behavior
        val effectiveEntry = resolveEffectiveEntry(baseEntry, params)
        val effId = effectiveEntry.id

        val effectiveMods = buildSet {
            addAll(params.activeModifiers)
            effectiveEntry.overlappingModifierId?.let { add(it) }
            if (mode == GameMode.KNOCKOUT && effId == "knockout") add(ModifierId.KNOCKOUT)
        }

        val paletteSize = when {
            ModifierId.SEVEN_COLORS in effectiveMods -> 7
            ModifierId.FIVE_COLORS in effectiveMods -> 5
            else -> 6
        }

        val isIndependentBoard = effectiveEntry.isIndependentBoard || mode == GameMode.SHOWDOWN
        val mutationVariantHasMoveLimit = when {
            baseEntry.id == "mutation_lab_solo" || baseEntry.id == "mutation_lab_daily" ->
                params.mutationLabVariant == MutationLabVariant.SOLO
            else -> effectiveEntry.hasMoveLimit
        }
        val effectiveIsPvP = when {
            baseEntry.id == "mutation_lab_solo" || baseEntry.id == "mutation_lab_daily" ->
                params.mutationLabVariant != MutationLabVariant.SOLO
            else -> effectiveEntry.isPvP
        }
        val effectiveTimerRule = when {
            (baseEntry.id == "mutation_lab_solo" || baseEntry.id == "mutation_lab_daily") &&
                params.mutationLabVariant == MutationLabVariant.RUMBLE -> TimerPauseRule.RUNS_DURING_ANIMATION
            else -> effectiveEntry.timerRule
        }
        val effectiveHardLockout = effectiveEntry.hardZeroSecondLockout ||
            ((baseEntry.id == "mutation_lab_solo" || baseEntry.id == "mutation_lab_daily") &&
                params.mutationLabVariant == MutationLabVariant.RUMBLE)

        val isSharedEnergy = ModifierId.SHARED_ENERGY in effectiveMods
        val isRedAlert = ModifierId.RED_ALERT in effectiveMods
        val fillerColors = when {
            effId == "energized" && params.energizedColors.isNotEmpty() -> params.energizedColors
            isSharedEnergy -> setOf(PieceColor.BLUE, PieceColor.RED)
            else -> params.boosterFillerColors
        }

        val chestCharge = if (effId == "plunder_pirates") {
            val reducedFormat = !effectiveIsPvP ||
                effId == "party" ||
                effId == "showdown" ||
                effId == "match_rumble" ||
                isIndependentBoard ||
                (baseEntry.id == "mutation_lab_daily" && params.mutationLabVariant == MutationLabVariant.RUMBLE)
            if (reducedFormat) 3 else 5
        } else null

        val extraMinMatch = if (effId == "extra_moves") params.extraMoveMinMatch.coerceIn(3, 6) else 4

        val lateMult = effId == "moves_multiplier" ||
            effId == "rounds_multiplier" ||
            effId == "bullseye_bash" ||
            effId == "score_market"

        val defaultRisk = when {
            effId == "best_turn_wins" -> RiskProfile.OPPORTUNISTIC
            effId == "booster_run" && params.isBoosterRunLastLife -> RiskProfile.CONSERVATIVE
            effId == "score_rally" && (params.nextCheckpointGap() ?: 999) <= 20 -> RiskProfile.CONSERVATIVE
            else -> RiskProfile.BALANCED
        }

        val badges = buildList {
            add(effectiveEntry.verificationStatus.badgeLabel)
            if (effectiveEntry.hasSoloRebalanceNotice) add("Solo rebalance (C1–C6)")
            if (isIndependentBoard) add("Papan independen (tanpa giliran lawan)")
            if (effectiveHardLockout) add("Batas keras 0 detik")
            if (effId == "extra_moves") add("Ambang X=$extraMinMatch (BELUM TERVERIFIKASI)")
            if (ModifierId.RAINBOW in effectiveMods) add("Tabel Rainbow ESTIMATED")
            if (effId == "hot_color") add("Nilai Hot Color BELUM TERVERIFIKASI")
            if (effId == "color_climb") add("2 warna pengali BELUM TERVERIFIKASI")
        }.distinct()

        return StrategyProfile(
            officialMode = effectiveEntry,
            effectiveModeId = effId,
            baseEngineMode = effectiveEntry.baseEngineMode,
            effectiveModifiers = effectiveMods,
            paletteSize = paletteSize,
            antiGravity = ModifierId.ANTI_GRAVITY in effectiveMods || effId == "anti_gravity",
            anyMove = ModifierId.ANY_MOVE in effectiveMods,
            squareMatchEnabled = ModifierId.SQUARE_MATCH in effectiveMods || effId == "square_match",
            merge2Enabled = effId == "merge_2",
            extraMoveMinMatch = extraMinMatch,
            autoExplodeSpecials = ModifierId.BLOW_EM_UP in effectiveMods ||
                effId == "blow_em_up" ||
                PermanentMutation.AUTO_EXPLODE_SPECIALS in params.activeMutations,
            lightningStrike = ModifierId.LIGHTNING_STRIKE in effectiveMods,
            arcadeLineBlast = effId == "arcade_man",
            drillDownBlast = effId == "drillin_down",
            laserMatchBlast = effId == "laser_matches",
            floorIsLavaEnabled = effId == "the_floor_is_lava",
            colorCrushNonEnergy = ModifierId.COLOR_CRUSH in effectiveMods || effId == "color_crush",
            specialORama = ModifierId.SPECIAL_O_RAMA in effectiveMods,
            verticalRushEnabled = effId == "vertical_rush",
            matchAndHatchEnabled = effId == "match_and_hatch",
            multiplierMadnessPurple = effId == "multiplier_madness",
            candyWorldDualEnergy = effId == "candy_world",
            frozenFeudEnabled = effId == "frozen_feud",
            fireworksFestivalEnabled = effId == "fireworks_festival",
            funkyTilesEnabled = effId == "funky_tiles",
            lightsUpEnabled = effId == "lights_up",
            vegasViewsEnabled = effId == "vegas_views",
            colorClimbEnabled = effId == "color_climb",
            scoreMarketEnabled = effId == "score_market",
            bullseyeBashEnabled = effId == "bullseye_bash",
            gemGrabEnabled = effId == "gem_grab",
            bombsAwayEnabled = effId == "bombs_away" || ModifierId.BOMBS_AWAY in effectiveMods,
            dustvilleDuelEnabled = effId == "dustville_duel" || ModifierId.DUSTVILLE_DUEL in effectiveMods,
            tapOrSwapEnabled = effId == "tap_or_swap",
            jungleJamLeafValue = if (effId == "jungle_jam") 3 else null,
            blunderOrChestChargeValue = chestCharge,
            mushroomsEnabled = ModifierId.MUSHROOMS in effectiveMods ||
                effId == "mighty_mushrooms" ||
                effId == "multiplier_mushrooms",
            mightyMushroomsColorVariance = effId == "mighty_mushrooms",
            effectiveFillerColors = fillerColors,
            sharedEnergyRed = isSharedEnergy,
            redAlertActive = isRedAlert,
            isIndependentBoard = isIndependentBoard,
            useOpponentExpectimax = effectiveIsPvP && !isIndependentBoard,
            hasMoveLimit = mutationVariantHasMoveLimit ||
                ModifierId.SPRINT in effectiveMods ||
                ModifierId.SUPER_SPRINT in effectiveMods ||
                ModifierId.TRIPLE_SPRINT in effectiveMods ||
                ModifierId.TRICKY_TRIPLES in effectiveMods,
            isRoundBased = effectiveEntry.isRoundBased ||
                ModifierId.FOUR_ROUNDS in effectiveMods ||
                ModifierId.FIVE_ROUNDS in effectiveMods ||
                ModifierId.SPRINT in effectiveMods ||
                ModifierId.SUPER_SPRINT in effectiveMods ||
                ModifierId.TRIPLE_SPRINT in effectiveMods ||
                ModifierId.TRICKY_TRIPLES in effectiveMods,
            isHpMode = effectiveEntry.isHpMode || ModifierId.KNOCKOUT in effectiveMods,
            timerRule = effectiveTimerRule,
            hardZeroSecondLockout = effectiveHardLockout,
            capsScoreAtCheckpoint = effectiveEntry.capsScoreAtCheckpoint,
            isBestTurnWins = effId == "best_turn_wins",
            lateMultiplierBonus = lateMult,
            winByRounds = effId == "win_by_rounds",
            hasSoloRebalanceNotice = effectiveEntry.hasSoloRebalanceNotice,
            maxActivationsPerRound = if (ModifierId.LIMITED_ACTIVATIONS in effectiveMods) 2 else null,
            boosterCostDelta = (if (ModifierId.BOOSTED in effectiveMods) -1 else 0) +
                (if (ModifierId.RAMP_UP in effectiveMods) params.boosterActivationsThisTurn else 0),
            boosterCostHalf = ModifierId.SUPER_SPRINT in effectiveMods,
            defaultRiskProfile = defaultRisk,
            strategySummaryTag = effectiveEntry.strategyTag,
            honestyBadges = badges
        )
    }

    private fun resolveEffectiveEntry(
        baseEntry: OfficialModeEntry,
        params: EventParameters
    ): OfficialModeEntry {
        if (baseEntry.id == "solo_quest" && !params.soloQuestSubModeId.isNullOrBlank()) {
            OfficialModeCatalog.findById(params.soloQuestSubModeId)?.let { sub ->
                return sub.copy(
                    displayName = "Solo Quest → ${sub.displayName}",
                    hasSoloRebalanceNotice = true
                )
            }
        }
        return baseEntry
    }
}
````

### `app/src/main/java/com/example/engine/TimingAdvisor.kt`

````kotlin
package com.example.engine

import com.example.model.BoosterCatalog
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.MoveZone
import com.example.model.SpecialType
import com.example.model.TimerPauseRule
import com.example.model.VerificationStatus

/**
 * Generates short, honest tactical advice chips for booster timing (Hold / Use Now /
 * Use After Move), charge robustness (lower vs upper cascade bounds), animation timer
 * safety, economic risk (Power Up / Shield / Stakes), and quick perk hints.
 */
data class TimingAdvice(
    val shortChip: String,
    val detail: String,
    val isFragileChargeEstimate: Boolean = false
)

object TimingAdvisor {

    fun advise(
        mode: GameMode,
        params: EventParameters,
        topSim: SimulationResult?,
        specialCountOnBoard: Int,
        moveZone: MoveZone,
        strategyProfile: StrategyProfile? = null
    ): TimingAdvice {
        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        val booster = BoosterCatalog.findById(params.activeBoosterId)
            ?: params.activeBoosterId?.let { BoosterCatalog.genericFallback(it) }

        val timeLeft = if (strategy.effectiveModeId == "cosmic_rush") {
            params.oxygenSeconds
        } else {
            params.turnSecondsRemaining
        }

        // Limited Activations cap (max 2 activations per round)
        val cap = strategy.maxActivationsPerRound
        if (cap != null && params.boosterActivationsThisTurn >= cap) {
            return TimingAdvice(
                shortChip = "Booster: Batas $cap/ronde",
                detail = "Limited Activations — batas $cap aktivasi booster pada ronde ini sudah tercapai."
            )
        }

        // Hard 0-second lockout check (Match Rumble, Cosmic Rush, Mutation Lab Rumble)
        if (strategy.hardZeroSecondLockout && params.isBoosterReady && timeLeft != null) {
            if (timeLeft <= 0) {
                return TimingAdvice(
                    shortChip = "Booster: Terkunci (0d)",
                    detail = "Pada 0 detik di ${strategy.officialMode.displayName}, booster tidak dapat diaktifkan."
                )
            }
            if (strategy.isTimerContinuous && timeLeft <= 3 && booster != null) {
                return if (timeLeft < booster.animationLengthSeconds) {
                    TimingAdvice(
                        shortChip = "Booster: Tak cukup waktu (0d)",
                        detail = "Animasi ${booster.shortName} (±${booster.animationLengthSeconds}s) melewati batas keras 0 detik ${strategy.officialMode.displayName}."
                    )
                } else {
                    TimingAdvice(
                        shortChip = "Booster: Aktif SEKARANG!",
                        detail = "Timer ${strategy.officialMode.displayName} mengunci di 0 detik — aktifkan sebelum habis!"
                    )
                }
            }
        }

        // Safety override: LAST! or oxygen critical beats snowball/economy holding
        if (moveZone == MoveZone.LAST && params.isBoosterReady) {
            return TimingAdvice(
                shortChip = "Booster: Pakai sekarang",
                detail = "LAST! — keselamatan langkah terakhir mengalahkan pertimbangan snowball."
            )
        }
        if (params.isOxygenCritical(mode) && params.isBoosterReady) {
            return TimingAdvice(
                shortChip = "Booster: Aktif (jeda O2)",
                detail = "Oksigen kritis — aktivasi booster menjeda konsumsi O2 (tidak selama efek lanjutannya)."
            )
        }

        // Ready booster timing
        if (params.isBoosterReady && booster != null) {
            if (strategy.timerRule == TimerPauseRule.RUNS_DURING_ANIMATION && timeLeft != null && timeLeft <= 7 && booster.animationLengthSeconds >= 2.5f) {
                return TimingAdvice(
                    shortChip = "Booster: Tahan (waktu)",
                    detail = "${booster.shortName} beranimasi ±${booster.animationLengthSeconds}s — timer tidak berhenti di ${strategy.officialMode.displayName}."
                )
            }
            if (topSim != null && (topSim.createdSpecials.isNotEmpty() || topSim.extraMoveCount > 0)) {
                val pattern = booster.activationPatternNote?.let { " ($it)" } ?: ""
                return TimingAdvice(
                    shortChip = "Booster: Sesudah ini",
                    detail = "Manfaatkan setup/extra move #1 dulu sebelum aktifkan ${booster.shortName}$pattern."
                )
            }
            val soloNote = if (!strategy.officialMode.isPvP && booster.soloStatus == VerificationStatus.UNKNOWN) {
                " • efek Solo belum terkonfirmasi (konservatif)"
            } else ""
            val economyNote = if (!params.shieldActive && params.stakesMultiplier >= 3 && booster.tier.isPremiumLegends) {
                " • Stakes x${params.stakesMultiplier} tanpa Shield"
            } else ""
            val readyDetail = buildString {
                append("${booster.shortName}: ")
                append(if (booster.snowballSelfCharge) "berpotensi mengisi ulang bar sendiri" else booster.summaryHint)
                if (params.boosterActivationsThisTurn == 0 && booster.activationPatternNote != null) {
                    append(" • ").append(booster.activationPatternNote)
                }
                append(soloNote)
                append(economyNote)
            }
            return TimingAdvice(shortChip = "Booster: Aktif sekarang", detail = readyDetail)
        }

        // Charging phase: evaluate lower vs upper charge range honesty
        if (topSim != null) {
            val cost = BoosterCatalog.effectiveChargeCost(booster, params)
            val costTag = if (strategy.boosterCostHalf) " (½ Super Sprint)" else if (strategy.boosterCostDelta < 0) " (Boosted)" else ""
            val low = topSim.chargeBlueLower
            val high = topSim.chargeBlueUpper
            if (high >= cost && low < cost) {
                return TimingAdvice(
                    shortChip = "Charge: Rapuh ($low–$high)",
                    detail = "Aktivasi bergantung pada biru dari cascade/ledakan (target $cost$costTag, ESTIMATED).",
                    isFragileChargeEstimate = true
                )
            }
            if (low >= cost) {
                return TimingAdvice(
                    shortChip = "Charge: Robust ($low+)",
                    detail = "Match langsung sudah memenuhi biaya booster ($cost biru$costTag)."
                )
            }
            if (specialCountOnBoard >= 2 && topSim.triggeredSpecials.isEmpty()) {
                return TimingAdvice(
                    shortChip = "Perk: Cek Detonator",
                    detail = "Ada $specialCountOnBoard special di papan; Detonator bisa memicu rantai instan."
                )
            }
            if (topSim.createdSpecials.any { it == SpecialType.LIGHTNING || it == SpecialType.BOMB }) {
                return TimingAdvice(
                    shortChip = "Booster: Tahan",
                    detail = "Ambil special besar dari langkah #1 dulu sebelum mengisi ulang/menekan booster."
                )
            }
        }

        return TimingAdvice(
            shortChip = "Booster: Tahan",
            detail = if (booster != null) {
                val cost = BoosterCatalog.effectiveChargeCost(booster, params)
                "Kumpulkan energi untuk ${booster.shortName} (biaya $cost)."
            } else {
                "Kumpulkan Blue Star untuk mengisi bar booster."
            }
        )
    }
}
````

### `app/src/main/java/com/example/model/BoardModels.kt`

````kotlin
package com.example.model

/**
 * Pure JVM board and tile models for Match Masters Advisor.
 * Zero Android framework imports so engine & vision tests run fast on JVM.
 */
enum class PieceColor(
    val displayName: String,
    val symbol: String,
    val isEnergyColor: Boolean,
    val defaultRainbowScore: Int,
    val normalPreviewArgb: Long,
    val assistPreviewArgb: Long
) {
    RED("Merah", "M", isEnergyColor = true, defaultRainbowScore = 1, normalPreviewArgb = 0xFFE53935, assistPreviewArgb = 0xFFD55E00),
    ORANGE("Oranye", "O", isEnergyColor = false, defaultRainbowScore = 3, normalPreviewArgb = 0xFFFB8C00, assistPreviewArgb = 0xFFE69F00),
    YELLOW("Kuning", "K", isEnergyColor = false, defaultRainbowScore = 5, normalPreviewArgb = 0xFFFDD835, assistPreviewArgb = 0xFFF0E442),
    GREEN("Hijau", "H", isEnergyColor = false, defaultRainbowScore = 2, normalPreviewArgb = 0xFF43A047, assistPreviewArgb = 0xFF009E73),
    BLUE("Biru", "B", isEnergyColor = true, defaultRainbowScore = 1, normalPreviewArgb = 0xFF1E88E5, assistPreviewArgb = 0xFF0072B2),
    PURPLE("Ungu", "U", isEnergyColor = false, defaultRainbowScore = 4, normalPreviewArgb = 0xFF8E24AA, assistPreviewArgb = 0xFFCC79A7),
    WHITE("Putih", "P", isEnergyColor = false, defaultRainbowScore = 1, normalPreviewArgb = 0xFFECEFF1, assistPreviewArgb = 0xFFFFFFFF);

    fun previewArgb(colorBlindAssist: Boolean): Long =
        if (colorBlindAssist) assistPreviewArgb else normalPreviewArgb

    companion object {
        val PALETTE_5 = listOf(RED, YELLOW, GREEN, BLUE, PURPLE)
        val PALETTE_6 = listOf(RED, ORANGE, YELLOW, GREEN, BLUE, PURPLE)
        val PALETTE_7 = listOf(RED, ORANGE, YELLOW, GREEN, BLUE, PURPLE, WHITE)

        fun defaultForSize(size: Int): List<PieceColor> = when (size) {
            5 -> PALETTE_5
            7 -> PALETTE_7
            else -> PALETTE_6
        }
    }
}

enum class SpecialType(val shortCode: String, val displayName: String) {
    ARROW_H("AH", "Arrow ↔"),
    ARROW_V("AV", "Arrow ↕"),
    BOMB("BM", "Bomb"),
    LIGHTNING("LT", "Lightning"),
    CROSSHAIR("CH", "Crosshair"),
    MUSHROOM("MS", "Jamur"),
    CRYSTAL("CR", "Crystal"),
    LEAF("LF", "Leaf"),
    BANDIT("BD", "Bandit"),
    FIREWORK("FW", "Firework"),
    ZAPPER("ZP", "Zapper"),
    HEART("HT", "Heart"),
    SKULL("SK", "Skull"),
    CHEST("CS", "Chest"),
    CANDY("CD", "Candy");

    val isCombinableSpecial: Boolean
        get() = this == ARROW_H || this == ARROW_V || this == BOMB ||
            this == LIGHTNING || this == CROSSHAIR || this == FIREWORK
}

data class BlockerState(
    val frozen: Boolean = false,
    val locked: Boolean = false,
    val covered: Boolean = false,
    val counter: Int? = null
) {
    val isImmovable: Boolean get() = locked || frozen
    val isNone: Boolean get() = !frozen && !locked && !covered && counter == null
}

sealed interface CellContent {
    data class ColorPiece(
        val color: PieceColor,
        val blocker: BlockerState = BlockerState(),
        val confidence: Float = 1f,
        val uncertainKind: Boolean = false
    ) : CellContent

    data class SpecialPiece(
        val type: SpecialType,
        val baseColor: PieceColor? = null,
        val blocker: BlockerState = BlockerState(),
        val confidence: Float = 1f
    ) : CellContent

    data object Empty : CellContent
    data object Unknown : CellContent
}

data class CellCoord(val row: Int, val col: Int) {
    fun label(): String = "R${row + 1}C${col + 1}"
}

data class SwapPair(val a: CellCoord, val b: CellCoord) {
    fun directionLabel(): String = when {
        b.col > a.col -> "${a.label()} → Kanan"
        b.col < a.col -> "${a.label()} → Kiri"
        b.row > a.row -> "${a.label()} → Bawah"
        b.row < a.row -> "${a.label()} → Atas"
        else -> a.label()
    }

    fun canonical(): SwapPair {
        val compare = if (a.row != b.row) a.row - b.row else a.col - b.col
        return if (compare <= 0) this else SwapPair(b, a)
    }

    fun isAdjacent(): Boolean {
        val dr = kotlin.math.abs(a.row - b.row)
        val dc = kotlin.math.abs(a.col - b.col)
        return (dr == 1 && dc == 0) || (dr == 0 && dc == 1)
    }
}

data class BoardState(
    val rows: Int,
    val cols: Int,
    val cells: List<CellContent>,
    val activePalette: List<PieceColor> = PieceColor.PALETTE_6,
    val snapshotId: Long = 0L
) {
    init {
        require(rows > 0 && cols > 0) { "Board dimensions must be positive" }
        require(cells.size == rows * cols) { "Expected ${rows * cols} cells, got ${cells.size}" }
    }

    fun indexOf(row: Int, col: Int): Int = row * cols + col

    fun inBounds(row: Int, col: Int): Boolean = row in 0 until rows && col in 0 until cols

    fun cellAt(row: Int, col: Int): CellContent = cells[indexOf(row, col)]

    fun cellAt(coord: CellCoord): CellContent = cellAt(coord.row, coord.col)

    fun withCell(row: Int, col: Int, content: CellContent): BoardState {
        val mutable = cells.toMutableList()
        mutable[indexOf(row, col)] = content
        return copy(cells = mutable)
    }

    fun swapped(pair: SwapPair): BoardState {
        val mutable = cells.toMutableList()
        val ia = indexOf(pair.a.row, pair.a.col)
        val ib = indexOf(pair.b.row, pair.b.col)
        val tmp = mutable[ia]
        mutable[ia] = mutable[ib]
        mutable[ib] = tmp
        return copy(cells = mutable)
    }

    fun unknownCount(): Int = cells.count { it is CellContent.Unknown || it is CellContent.Empty }

    fun unknownRatio(): Float = unknownCount().toFloat() / (rows * cols).coerceAtLeast(1)

    fun differenceCount(other: BoardState): Int {
        if (rows != other.rows || cols != other.cols) return Int.MAX_VALUE
        var diff = 0
        val n = minOf(cells.size, other.cells.size)
        for (i in 0 until n) {
            if (cells[i] != other.cells[i]) diff++
        }
        return diff
    }

    fun colorOf(coord: CellCoord): PieceColor? = when (val c = cellAt(coord)) {
        is CellContent.ColorPiece -> c.color
        is CellContent.SpecialPiece -> c.baseColor
        else -> null
    }

    fun isMovable(coord: CellCoord): Boolean = when (val c = cellAt(coord)) {
        is CellContent.ColorPiece -> !c.blocker.isImmovable
        is CellContent.SpecialPiece -> !c.blocker.isImmovable
        else -> false
    }

    /**
     * Deterministic FNV-1a 64-bit hash suitable for board stability checks,
     * Zobrist-style simulation caching, and Common Random Numbers (CRN) seeding.
     */
    fun signature(): Long {
        var hash = -0x340d631b7bdddcdbL
        val prime = 0x100000001b3L
        hash = (hash xor rows.toLong()) * prime
        hash = (hash xor cols.toLong()) * prime
        for (p in activePalette) {
            hash = (hash xor (p.ordinal.toLong() + 1L)) * prime
        }
        for (cell in cells) {
            val code = when (cell) {
                is CellContent.ColorPiece -> {
                    val b = cell.blocker
                    100L + cell.color.ordinal * 32L +
                        (if (b.frozen) 1L else 0L) +
                        (if (b.locked) 2L else 0L) +
                        (if (b.covered) 4L else 0L) +
                        ((b.counter ?: -1).toLong() + 1L) * 8L +
                        (if (cell.uncertainKind) 256L else 0L)
                }
                is CellContent.SpecialPiece -> {
                    val b = cell.blocker
                    10_000L + cell.type.ordinal * 256L +
                        ((cell.baseColor?.ordinal ?: -1) + 1) * 16L +
                        (if (b.frozen) 1L else 0L) +
                        (if (b.locked) 2L else 0L) +
                        (if (b.covered) 4L else 0L) +
                        ((b.counter ?: -1).toLong() + 1L) * 8L
                }
                CellContent.Empty -> 1L
                CellContent.Unknown -> 2L
            }
            hash = (hash xor code) * prime
        }
        return hash
    }

    fun toAsciiCompact(): String = buildString {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val tok = when (val cell = cellAt(r, c)) {
                    is CellContent.ColorPiece -> cell.color.symbol
                    is CellContent.SpecialPiece -> cell.type.shortCode
                    CellContent.Empty -> "."
                    CellContent.Unknown -> "?"
                }
                append(tok.padEnd(2))
                if (c < cols - 1) append(' ')
            }
            if (r < rows - 1) append('\n')
        }
    }

    companion object {
        fun unknownBoard(rows: Int = 7, cols: Int = 7, palette: List<PieceColor> = PieceColor.PALETTE_6): BoardState =
            BoardState(rows, cols, List(rows * cols) { CellContent.Unknown }, palette)

        fun fromTokens(rows: Int, cols: Int, tokenGrid: String, palette: List<PieceColor> = PieceColor.PALETTE_6): BoardState {
            val tokens = tokenGrid.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            require(tokens.size == rows * cols) { "Expected ${rows * cols} tokens, got ${tokens.size}" }
            val parsed = tokens.map { raw ->
                val t = raw.uppercase()
                when (t) {
                    "." -> CellContent.Empty
                    "?" -> CellContent.Unknown
                    "R", "M" -> CellContent.ColorPiece(PieceColor.RED)
                    "O" -> CellContent.ColorPiece(PieceColor.ORANGE)
                    "Y", "K" -> CellContent.ColorPiece(PieceColor.YELLOW)
                    "G", "H" -> CellContent.ColorPiece(PieceColor.GREEN)
                    "B" -> CellContent.ColorPiece(PieceColor.BLUE)
                    "P", "U" -> CellContent.ColorPiece(PieceColor.PURPLE)
                    "W" -> CellContent.ColorPiece(PieceColor.WHITE)
                    "AH" -> CellContent.SpecialPiece(SpecialType.ARROW_H)
                    "AV" -> CellContent.SpecialPiece(SpecialType.ARROW_V)
                    "BM" -> CellContent.SpecialPiece(SpecialType.BOMB)
                    "LT" -> CellContent.SpecialPiece(SpecialType.LIGHTNING)
                    "CH" -> CellContent.SpecialPiece(SpecialType.CROSSHAIR)
                    "MS" -> CellContent.SpecialPiece(SpecialType.MUSHROOM)
                    "CR" -> CellContent.SpecialPiece(SpecialType.CRYSTAL)
                    else -> {
                        // Support e.g. "AH:B" or "MS:G"
                        val parts = t.split(":")
                        val sp = SpecialType.entries.firstOrNull { it.shortCode == parts[0] }
                        val col = parts.getOrNull(1)?.let { c ->
                            when (c) {
                                "R", "M" -> PieceColor.RED
                                "O" -> PieceColor.ORANGE
                                "Y", "K" -> PieceColor.YELLOW
                                "G", "H" -> PieceColor.GREEN
                                "B" -> PieceColor.BLUE
                                "P", "U" -> PieceColor.PURPLE
                                "W" -> PieceColor.WHITE
                                else -> null
                            }
                        }
                        if (sp != null) CellContent.SpecialPiece(sp, col) else CellContent.Unknown
                    }
                }
            }
            return BoardState(rows, cols, parsed, palette)
        }
    }
}
````

### `app/src/main/java/com/example/model/BoosterCatalog.kt`

````kotlin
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
            id = "rubber_ducky", name = "Quack Attack (Rubber Ducky)", shortName = "Ducky",
            tier = BoosterTier.BRONZE, chargeCostBlue = 6,
            effectPrimitive = BoosterEffectPrimitive.LINE_SWEEP,
            summaryHint = "Bebek menyusuri baris tengah menghapus jalurnya; biaya 6 biru.",
            animationLengthSeconds = 1.9f
        ),
        BoosterEntry(
            id = "paint_bucket", name = "Color Splash (Paint Bucket)", shortName = "Paint",
            tier = BoosterTier.BRONZE, chargeCostBlue = 7,
            effectPrimitive = BoosterEffectPrimitive.RECOLOR,
            summaryHint = "Mewarnai keping acak menjadi warna acak untuk setup Match 4/5.",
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
            id = "balloon_blast", name = "Balloon Blast", shortName = "Balloon",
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
            id = "vinnie_valentine", name = "Vinnie Valentine", shortName = "Vinnie",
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
            id = "vinnie_valentine_se", name = "Vinnie Valentine SE", shortName = "VinnieSE",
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

    private val byId: Map<String, BoosterEntry> = allBoosters.associateBy { it.id }

    fun findById(id: String?): BoosterEntry? = id?.let { byId[it] }

    fun byTier(tier: BoosterTier): List<BoosterEntry> = allBoosters.filter { it.tier == tier }

    fun effectiveChargeCost(booster: BoosterEntry?, params: EventParameters): Int {
        val base = booster?.chargeCostBlue ?: 7
        val boostedDelta = if (params.hasModifier(ModifierId.BOOSTED)) -1 else 0
        val rampUpDelta = if (params.hasModifier(ModifierId.RAMP_UP)) params.boosterActivationsThisTurn else 0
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
````

### `app/src/main/java/com/example/model/CalibrationStore.kt`

````kotlin
package com.example.model

import android.content.Context
import com.example.engine.RefillDistribution
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import java.io.StringReader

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
    val assistOption: ColorBlindAssistOption = ColorBlindAssistOption.AUTO,
    val boardRows: Int = 7,
    val boardCols: Int = 7,
    val paletteSize: Int = 6,
    val normalPrototypes: Map<PieceColor, HsvColor> = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
    val assistPrototypes: Map<PieceColor, HsvColor> = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
    val refillNormal: RefillDistribution = RefillDistribution(),
    val refillAssist: RefillDistribution = RefillDistribution(),
    val inventory: UserInventoryProfile = UserInventoryProfile(),
    val killSwitch: KillSwitchConfig = KillSwitchConfig(),
    val fairPlayAcknowledged: Boolean = false,
    val onboardingCollapsed: Boolean = false,
    val autoTrackRoiEnabled: Boolean = true,
    val roiProfiles: Map<String, NormalizedRoi> = emptyMap(),
    val lastSetupSnapshot: LastSetupSnapshot? = null
) {
    fun roiForProfile(profileKey: String): NormalizedRoi =
        roiProfiles[profileKey]?.takeIf { it.isValid() }?.clamped() ?: roiPortrait.clamped()

    companion object {
        const val CURRENT_VERSION = 2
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
        append("\"assist\":\"").append(data.assistOption.name).append("\",")
        append("\"rows\":").append(data.boardRows).append(',')
        append("\"cols\":").append(data.boardCols).append(',')
        append("\"paletteSize\":").append(data.paletteSize).append(',')
        append("\"fairPlayAck\":").append(data.fairPlayAcknowledged).append(',')
        append("\"onboardingCollapsed\":").append(data.onboardingCollapsed).append(',')
        append("\"autoTrackRoi\":").append(data.autoTrackRoiEnabled).append(',')
        append("\"roiProfiles\":").append(encodeRoiProfiles(data.roiProfiles)).append(',')
        append("\"normalProto\":").append(encodePrototypes(data.normalPrototypes)).append(',')
        append("\"assistProto\":").append(encodePrototypes(data.assistPrototypes)).append(',')
        append("\"refillNormal\":").append(encodeCounts(data.refillNormal.counts)).append(',')
        append("\"refillAssist\":").append(encodeCounts(data.refillAssist.counts)).append(',')
        append("\"inventory\":").append(encodeInventory(data.inventory)).append(',')
        append("\"killSwitch\":").append(encodeKillSwitch(data.killSwitch)).append(',')
        append("\"lastSetup\":").append(encodeLastSetup(data.lastSetupSnapshot))
        append('}')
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
            append("\"questSub\":").append(setup.soloQuestSubModeId?.let { "\"${escapeJson(it)}\"" } ?: "null")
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

    private fun encodeCounts(map: Map<PieceColor, Int>): String = buildString {
        append('{')
        var first = true
        for ((color, count) in map) {
            if (!first) append(',')
            first = false
            append('"').append(color.name).append("\":").append(count)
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
        append("\"cal\":").append(ks.enableOnlineCalibration).append(',')
        append("\"spec\":").append(ks.enableSpecialDetector)
        append('}')
    }

    private fun escapeJson(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"")

    @Suppress("UNCHECKED_CAST")
    fun decode(json: String): CalibrationSnapshot? = runCatching {
        val parsed = MiniJsonParser(json).parseValue() as? Map<String, Any?> ?: return null
        val roiArr = parsed["roi"] as? List<Any?>
        val roi = if (roiArr != null && roiArr.size == 4) {
            NormalizedRoi(
                (roiArr[0] as Number).toFloat(),
                (roiArr[1] as Number).toFloat(),
                (roiArr[2] as Number).toFloat(),
                (roiArr[3] as Number).toFloat()
            ).clamped()
        } else NormalizedRoi.DEFAULT_PORTRAIT

        val pipArr = parsed["pip"] as? List<Any?>
        val pip = if (pipArr != null && pipArr.size >= 5) {
            NormalizedPipStrip(
                startX = (pipArr[0] as Number).toFloat(),
                startY = (pipArr[1] as Number).toFloat(),
                endX = (pipArr[2] as Number).toFloat(),
                endY = (pipArr[3] as Number).toFloat(),
                totalSlots = (pipArr[4] as Number).toInt(),
                dotRadiusFrac = (pipArr.getOrNull(5) as? Number)?.toFloat() ?: 0.018f
            ).clamped()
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
            KillSwitchConfig(
                enableMonteCarlo = (ksMap["mc"] as? Boolean) ?: true,
                enableBeam2Ply = (ksMap["beam"] as? Boolean) ?: true,
                enableOpponentExpectimax = (ksMap["exp"] as? Boolean) ?: true,
                enableTimingAdvisor = (ksMap["timing"] as? Boolean) ?: true,
                enableOnlineCalibration = (ksMap["cal"] as? Boolean) ?: true,
                enableSpecialDetector = (ksMap["spec"] as? Boolean) ?: true
            )
        } else KillSwitchConfig()

        CalibrationSnapshot(
            version = (parsed["version"] as? Number)?.toInt() ?: 1,
            roiPortrait = roi,
            pipStrip = pip,
            controlXFrac = ((parsed["controlX"] as? Number)?.toFloat() ?: 0.72f).coerceIn(0.02f, 0.90f),
            controlYFrac = ((parsed["controlY"] as? Number)?.toFloat() ?: 0.14f).coerceIn(0.04f, 0.86f),
            assistOption = assistOpt,
            boardRows = ((parsed["rows"] as? Number)?.toInt() ?: 7).coerceIn(5, 9),
            boardCols = ((parsed["cols"] as? Number)?.toInt() ?: 7).coerceIn(5, 9),
            paletteSize = ((parsed["paletteSize"] as? Number)?.toInt() ?: 6).coerceIn(5, 7),
            normalPrototypes = normalProtos,
            assistPrototypes = assistProtos,
            refillNormal = RefillDistribution(decodeCounts(parsed["refillNormal"] as? Map<String, Any?>)),
            refillAssist = RefillDistribution(decodeCounts(parsed["refillAssist"] as? Map<String, Any?>)),
            inventory = inventory,
            killSwitch = killSwitch,
            fairPlayAcknowledged = (parsed["fairPlayAck"] as? Boolean) ?: false,
            onboardingCollapsed = (parsed["onboardingCollapsed"] as? Boolean) ?: false,
            autoTrackRoiEnabled = (parsed["autoTrackRoi"] as? Boolean) ?: true,
            roiProfiles = decodeRoiProfiles(parsed["roiProfiles"] as? Map<String, Any?>),
            lastSetupSnapshot = decodeLastSetup(parsed["lastSetup"] as? Map<String, Any?>)
        )
    }.getOrNull()

    private fun decodeLastSetup(raw: Map<String, Any?>?): LastSetupSnapshot? {
        val modeId = raw?.get("modeId") as? String ?: return null
        val mods = decodeStringSet(raw["modifiers"]).mapNotNull { n ->
            ModifierId.entries.firstOrNull { it.name == n }
        }.toSet()
        val hot = (raw["hotColor"] as? String)?.let { n -> PieceColor.entries.firstOrNull { it.name == n } }
        val energized = decodeStringSet(raw["energized"]).mapNotNull { n ->
            PieceColor.entries.firstOrNull { it.name == n }
        }.toSet()
        val variant = (raw["mutVariant"] as? String)?.let { n ->
            MutationLabVariant.entries.firstOrNull { it.name == n }
        } ?: MutationLabVariant.SOLO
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
            soloQuestSubModeId = raw["questSub"] as? String
        )
    }

    private fun decodeRoiProfiles(raw: Map<String, Any?>?): Map<String, NormalizedRoi> {
        val out = LinkedHashMap<String, NormalizedRoi>()
        raw?.forEach { (k, v) ->
            val arr = v as? List<Any?>
            if (arr != null && arr.size == 4) {
                val r = NormalizedRoi(
                    (arr[0] as Number).toFloat(),
                    (arr[1] as Number).toFloat(),
                    (arr[2] as Number).toFloat(),
                    (arr[3] as Number).toFloat()
                ).clamped()
                if (r.isValid()) out[k] = r
            }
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
                out[color] = HsvColor(
                    (arr[0] as Number).toFloat().coerceIn(0f, 360f),
                    (arr[1] as Number).toFloat().coerceIn(0f, 1f),
                    (arr[2] as Number).toFloat().coerceIn(0f, 1f)
                )
            }
        }
        return out
    }

    private fun decodeCounts(raw: Map<String, Any?>?): Map<PieceColor, Int> {
        val out = mutableMapOf<PieceColor, Int>()
        raw?.forEach { (k, v) ->
            val color = PieceColor.entries.firstOrNull { it.name == k }
            val count = (v as? Number)?.toInt()
            if (color != null && count != null && count >= 0) out[color] = count
        }
        return out
    }

    private fun decodeStringSet(raw: Any?): Set<String> =
        (raw as? List<Any?>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()

    /**
     * Minimal RFC-8259 recursive-descent JSON parser (~90 lines, zero deps).
     */
    private class MiniJsonParser(private val src: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWs()
            if (pos >= src.length) error("Unexpected EOF")
            return when (src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> { pos += 4; true }
                'f' -> { pos += 5; false }
                'n' -> { pos += 4; null }
                else -> parseNumber()
            }
        }

        private fun parseObject(): Map<String, Any?> {
            pos++ // '{'
            val map = LinkedHashMap<String, Any?>()
            skipWs()
            if (pos < src.length && src[pos] == '}') { pos++; return map }
            while (pos < src.length) {
                skipWs()
                val key = parseString()
                skipWs()
                if (src[pos] != ':') error("Expected ':' at $pos")
                pos++
                val value = parseValue()
                map[key] = value
                skipWs()
                if (src[pos] == '}') { pos++; return map }
                if (src[pos] != ',') error("Expected ',' at $pos")
                pos++
            }
            error("Unterminated object")
        }

        private fun parseArray(): List<Any?> {
            pos++ // '['
            val list = ArrayList<Any?>()
            skipWs()
            if (pos < src.length && src[pos] == ']') { pos++; return list }
            while (pos < src.length) {
                list += parseValue()
                skipWs()
                if (src[pos] == ']') { pos++; return list }
                if (src[pos] != ',') error("Expected ',' at $pos")
                pos++
            }
            error("Unterminated array")
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < src.length) {
                val c = src[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\' && pos < src.length) {
                    val esc = src[pos++]
                    when (esc) {
                        '"', '\\', '/' -> sb.append(esc)
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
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
            val token = src.substring(start, pos)
            return if (token.contains('.') || token.contains('e') || token.contains('E')) {
                token.toDouble()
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

    fun load(): CalibrationSnapshot = synchronized(storeLock) {
        val raw = prefs.getString(KEY_SNAPSHOT_JSON, null) ?: return CalibrationSnapshot()
        val decoded = CalibrationJsonCodec.decode(raw) ?: return CalibrationSnapshot()
        return if (decoded.version < CalibrationSnapshot.CURRENT_VERSION) {
            // Migrate v1 -> v2: refresh default colors while preserving Fair-Play ack, inventory,
            // bar position, kill-switch, and valid existing pipStrip / roiProfiles.
            val migrated = decoded.copy(
                version = CalibrationSnapshot.CURRENT_VERSION,
                normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
                pipStrip = decoded.pipStrip?.clamped(),
                roiProfiles = decoded.roiProfiles.filterValues { it.isValid() }
            )
            saveLocked(migrated)
            migrated
        } else {
            decoded
        }
    }

    private fun saveLocked(snapshot: CalibrationSnapshot) {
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
                refillAssist = RefillDistribution()
            )
        } else {
            cur.copy(
                normalPrototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
                refillNormal = RefillDistribution()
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

    fun exportJson(): String = CalibrationJsonCodec.encode(load())

    fun importJson(json: String): CalibrationSnapshot? = synchronized(storeLock) {
        val decoded = CalibrationJsonCodec.decode(json) ?: return null
        saveLocked(decoded)
        decoded
    }

    companion object {
        private val storeLock = Any()
        private const val PREFS_NAME = "match_masters_advisor_cal_v1"
        private const val KEY_SNAPSHOT_JSON = "snapshot_json"
    }
}
````

### `app/src/main/java/com/example/model/GameContext.kt`

````kotlin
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
    BEST_TURN_WINS("Best Turn Wins", "BestTrn", ContextGroup.SPECIAL_FORMAT, true, true, description = "Kejar satu giliran skor ledakan terbesar (oportunistik).");

    companion object {
        fun byGroup(group: ContextGroup): List<GameMode> = entries.filter { it.group == group }
    }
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
    // Popular daily modes treated as rule modifiers
    HOT_COLOR("Hot Color"),
    COLOR_CRUSH("Color Crush"),
    CRAZY_COLUMNS("Crazy Columns"),
    COLUMN_MANIA("Column Mania"),
    ENERGIZED("Energized"),
    COLOR_CLIMB("Color Climb"),
    SCORE_MARKET("Score Market"),
    BOMBS_AWAY("Bombs Away"),
    FUNKY_TILES("Funky Tiles"),
    DUSTVILLE_DUEL("Dustville Duel"),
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

enum class ThermalLevel(
    val label: String,
    val mcRound1Samples: Int,
    val mcRound2Samples: Int,
    val finalists: Int,
    val timeBudgetMs: Long
) {
    NORMAL("Normal", 8, 24, 6, 900L),
    LIGHT("Hangat Ringan", 6, 16, 4, 650L),
    MODERATE("Panas Sedang", 4, 10, 4, 420L),
    SEVERE("Panas Tinggi", 0, 0, 0, 180L)
}

data class KillSwitchConfig(
    val enableMonteCarlo: Boolean = true,
    val enableBeam2Ply: Boolean = true,
    val enableOpponentExpectimax: Boolean = true,
    val enableTimingAdvisor: Boolean = true,
    val enableOnlineCalibration: Boolean = true,
    val enableSpecialDetector: Boolean = true
)

data class HudLocks(
    val movesLocked: Boolean = false,
    val scoreLocked: Boolean = false,
    val targetLocked: Boolean = false,
    val opponentScoreLocked: Boolean = false,
    val hpLocked: Boolean = false,
    val timerLocked: Boolean = false
) {
    val anyLocked: Boolean
        get() = movesLocked || scoreLocked || targetLocked || opponentScoreLocked || hpLocked || timerLocked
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
    val soloQuestSubModeId: String? = null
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
    val selectedPerkIds: Pair<String?, String?>? = null
) {
    fun hasModifier(id: ModifierId): Boolean = id in activeModifiers

    fun isAntiGravity(): Boolean =
        hasModifier(ModifierId.ANTI_GRAVITY) || selectedOfficialModeId == "anti_gravity"

    fun isSquareMatch(): Boolean =
        hasModifier(ModifierId.SQUARE_MATCH) || selectedOfficialModeId == "square_match"

    fun isAnyMove(): Boolean = hasModifier(ModifierId.ANY_MOVE)

    fun isColorCrush(): Boolean =
        hasModifier(ModifierId.COLOR_CRUSH) || selectedOfficialModeId == "color_crush"

    fun isHotColor(): Boolean =
        (hasModifier(ModifierId.HOT_COLOR) || selectedOfficialModeId == "hot_color") && hotColor != null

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
````

### `app/src/main/java/com/example/model/OfficialCatalogs.kt`

````kotlin
package com.example.model

/**
 * Katalog resmi lengkap Candivore (snapshot riset 30 Desember 2026):
 * - 47 Daily Modes (B1–B47), termasuk 10 Studio (200–3.500 trofi)
 * - 8 Solo Events (C1–C8), dengan catatan rebalance Solo hanya pada C1–C6
 * - 2 Format non-Daily/non-Solo (PvP Standar & Match Rumble)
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
````

### `app/src/main/java/com/example/model/PerkCatalog.kt`

````kotlin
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
            effectSummary = "Tambah Bandit penghapus acak (pengganti resmi Checkerboard).",
            activationType = PerkActivationType.INSTANT, unlockTrophies = 16_000,
            status = VerificationStatus.ESTIMATED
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
````

### `app/src/main/java/com/example/ui/BoardPreviewCard.kt`

````kotlin
package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.MoveRecommendation
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.PieceColor
import com.example.vision.ColorProfileKind
import com.example.vision.SampledCellInfo

/**
 * Interactive board snapshot preview showing piece symbols (color-blind-safe),
 * confidence borders, highlighted #1 move cells, and tap-to-correct freeze dialog.
 */
@Composable
fun BoardPreviewCard(
    board: BoardState?,
    details: List<SampledCellInfo>,
    profile: ColorProfileKind,
    bestMove: MoveRecommendation?,
    selectedFreezeCoord: CellCoord?,
    pipCount: Int?,
    pipTotal: Int?,
    onCellTap: (CellCoord) -> Unit,
    onApplyCorrection: (CellCoord, PieceColor) -> Unit,
    onDismissCorrection: () -> Unit,
    onLoadSampleDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAssist = profile == ColorProfileKind.ASSIST

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedFreezeCoord != null) "Snapshot Beku (Koreksi)" else "Pratinjau Papan",
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (isAssist) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = if (isAssist) "Assist Aktif" else "Normal",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAssist) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (pipCount != null && pipTotal != null && pipTotal > 0) {
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Titik:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    for (i in 0 until pipTotal.coerceAtMost(12)) {
                        val active = i < pipCount
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                    }
                    Text(
                        text = "$pipCount/$pipTotal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (board == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Belum ada papan yang dibaca.\nTekan Mulai Overlay lalu buka Match Masters, atau coba contoh papan di bawah.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onLoadSampleDemo,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("empty_load_demo_button")
                    ) {
                        Text(stringResource(R.string.action_load_demo))
                    }
                }
            } else {
                val detailMap = details.associateBy { it.coord }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (r in 0 until board.rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until board.cols) {
                                val coord = CellCoord(r, c)
                                val cell = board.cellAt(coord)
                                val conf = detailMap[coord]?.confidence ?: 1f
                                val isHighlight = bestMove != null && (coord == bestMove.swap.a || coord == bestMove.swap.b)
                                val borderColor = when {
                                    isHighlight -> MaterialTheme.colorScheme.primary
                                    conf < 0.72f -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                                val bgColor = when (cell) {
                                    is CellContent.ColorPiece -> Color(cell.color.previewArgb(isAssist))
                                    is CellContent.SpecialPiece -> Color(cell.baseColor?.previewArgb(isAssist) ?: 0xFF334155)
                                    CellContent.Empty -> Color(0xFF1E293B)
                                    CellContent.Unknown -> Color(0xFF27303F)
                                }
                                val label = when (cell) {
                                    is CellContent.ColorPiece -> cell.color.symbol
                                    is CellContent.SpecialPiece -> cell.type.shortCode
                                    CellContent.Empty -> "·"
                                    CellContent.Unknown -> "?"
                                }
                                val textInk = when (cell) {
                                    is CellContent.ColorPiece -> if (cell.color == PieceColor.YELLOW || cell.color == PieceColor.WHITE) Color(0xFF0E1116) else Color.White
                                    else -> Color.White
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(bgColor)
                                        .border(if (isHighlight) 2.5.dp else 1.dp, borderColor, RoundedCornerShape(7.dp))
                                        .clickable { onCellTap(coord) }
                                        .semantics { contentDescription = "Sel ${coord.label()} $label" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = textInk,
                                        fontSize = if (label.length > 1) 9.sp else 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Bingkai biru: langkah #1 • Oranye: kurang yakin — ketuk sel manapun untuk koreksi warna.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // Freeze-Snapshot cell correction dialog
    if (selectedFreezeCoord != null) {
        AlertDialog(
            onDismissRequest = onDismissCorrection,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text("Koreksi Sel ${selectedFreezeCoord.label()}", style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pilih warna asli di papan (${profile.displayName}):",
                        style = MaterialTheme.typography.bodySmall
                    )
                    val colors = PieceColor.entries
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        colors.take(4).forEach { color ->
                            ColorPickChip(color, isAssist, Modifier.weight(1f)) {
                                onApplyCorrection(selectedFreezeCoord, color)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        colors.drop(4).forEach { color ->
                            ColorPickChip(color, isAssist, Modifier.weight(1f)) {
                                onApplyCorrection(selectedFreezeCoord, color)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = onDismissCorrection,
                    modifier = Modifier.testTag("cancel_cell_correction_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun ColorPickChip(
    color: PieceColor,
    isAssist: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = Color(color.previewArgb(isAssist))
    val ink = if (color == PieceColor.YELLOW || color == PieceColor.WHITE) Color(0xFF0E1116) else Color.White
    Surface(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("correct_color_${color.name.lowercase()}"),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = color.symbol, color = ink, fontWeight = FontWeight.Bold)
        }
    }
}
````

### `app/src/main/java/com/example/ui/GuideSheet.kt`

````kotlin
package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PieceColor
import com.example.vision.NormalizedRoi
import kotlin.math.hypot

/**
 * Interactive 4-page visual guide explaining Permissions, Board/Pip Calibration
 * (with draggable + corner-resizable demo board), In-Game Overlay symbols/controls,
 * Mode/Pair setup, and Quick Troubleshooting.
 */
@Composable
fun GuideSheetContent(
    currentPage: Int,
    overlayGranted: Boolean,
    onSelectPage: (Int) -> Unit,
    onLoadSampleDemo: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenCalibration: () -> Unit,
    onOpenPair: () -> Unit,
    onClose: () -> Unit
) {
    val titles = listOf(
        "1. Izin & Persiapan",
        "2. Kalibrasi Papan & Titik",
        "3. Simbol & Bar Overlay",
        "4. Mode, Pair & Kendala"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Panduan Visual Match Masters Advisor", style = MaterialTheme.typography.headlineSmall)

        // Interactive 4-step page selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            titles.forEachIndexed { idx, _ ->
                val active = currentPage == idx
                Surface(
                    onClick = { onSelectPage(idx) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("guide_tab_${idx + 1}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Hal ${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Text(
            text = titles[currentPage.coerceIn(0, 3)],
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        when (currentPage) {
            0 -> GuidePagePermissions(overlayGranted, onOpenPermissions)
            1 -> GuidePageCalibrationDemo(onLoadSampleDemo, onOpenCalibration)
            2 -> GuidePageOverlayControls()
            else -> GuidePageModePairAndFaq(onOpenPair)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (currentPage > 0) {
                OutlinedButton(
                    onClick = { onSelectPage(currentPage - 1) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("guide_prev_button")
                ) { Text("Sebelumnya") }
            } else {
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Tutup") }
            }

            if (currentPage < 3) {
                Button(
                    onClick = { onSelectPage(currentPage + 1) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("guide_next_button")
                ) { Text("Lanjut") }
            } else {
                Button(
                    onClick = onClose,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("guide_finish_button")
                ) { Text("Siap Pakai") }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun GuidePagePermissions(overlayGranted: Boolean, onOpenPermissions: () -> Unit) {
    GuideCard(
        title = "Apa yang dilakukan aplikasi ini?",
        body = "Aplikasi bekerja seperti catatan taktis baca-saja: hanya membaca tampilan papan di layar Anda untuk menghitung langkah terbaik. Tidak ada sentuhan otomatis, tidak menyentuh memori game, dan tanpa izin INTERNET."
    )
    GuideCard(
        title = "2 Izin yang Dibutuhkan",
        body = "• Tampil di Atas Aplikasi: agar panah langkah #1 dan bar kontrol mungil bisa mengambang di atas game Match Masters.\n• Tangkap Layar (MediaProjection): diminta Android setiap kali Anda menekan Mulai Overlay."
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (overlayGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (overlayGranted) "Izin Overlay sudah aktif ✓" else "Izin Overlay belum aktif",
                style = MaterialTheme.typography.titleSmall,
                color = if (overlayGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            if (!overlayGranted) {
                OutlinedButton(
                    onClick = onOpenPermissions,
                    modifier = Modifier.height(48.dp)
                ) { Text("Aktifkan") }
            }
        }
    }
}

@Composable
private fun GuidePageCalibrationDemo(
    onLoadSampleDemo: () -> Unit,
    onOpenCalibration: () -> Unit
) {
    var demoRoi by remember { mutableStateOf(NormalizedRoi(0.10f, 0.24f, 0.90f, 0.84f)) }

    Text(
        text = "Kotak biru (ROI) harus pas mengelilingi kotak keping 7×7. Lingkaran kuning otomatis mencari titik emas sisa langkah di atas/bawah papan.",
        style = MaterialTheme.typography.bodySmall
    )

    // Interactive simulated Match Masters board diagram
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.1f)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0B0F15))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
    ) {
        val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val cyan = MaterialTheme.colorScheme.primary
        val amber = MaterialTheme.colorScheme.secondary

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(demoRoi) {
                    var dragMode = 0 // 0=move, 1=top-left, 2=bottom-right
                    detectDragGestures(
                        onDragStart = { start ->
                            val tl = Offset(demoRoi.left * boxW, demoRoi.top * boxH)
                            val br = Offset(demoRoi.right * boxW, demoRoi.bottom * boxH)
                            dragMode = when {
                                hypot(start.x - tl.x, start.y - tl.y) <= 44f -> 1
                                hypot(start.x - br.x, start.y - br.y) <= 44f -> 2
                                else -> 0
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val dx = dragAmount.x / boxW
                            val dy = dragAmount.y / boxH
                            demoRoi = when (dragMode) {
                                1 -> demoRoi.copy(
                                    left = (demoRoi.left + dx).coerceIn(0.02f, demoRoi.right - 0.25f),
                                    top = (demoRoi.top + dy).coerceIn(0.14f, demoRoi.bottom - 0.25f)
                                )
                                2 -> demoRoi.copy(
                                    right = (demoRoi.right + dx).coerceIn(demoRoi.left + 0.25f, 0.98f),
                                    bottom = (demoRoi.bottom + dy).coerceIn(demoRoi.top + 0.25f, 0.96f)
                                )
                                else -> demoRoi.shifted(dx, dy)
                            }
                        }
                    )
                }
        ) {
            // Draw simulated gold move pips bar at y = 0.12f
            val pipY = size.height * 0.12f
            for (i in 0 until 7) {
                val px = size.width * (0.23f + i * 0.09f)
                drawCircle(
                    color = if (i < 5) Color(0xFFFBBF24) else Color(0xFF334155),
                    radius = size.minDimension * 0.024f,
                    center = Offset(px, pipY)
                )
                drawCircle(
                    color = amber,
                    radius = size.minDimension * 0.035f,
                    center = Offset(px, pipY),
                    style = Stroke(width = 2.5f)
                )
            }

            // Draw simulated 7x7 tile board at 0.10..0.90 x 0.24..0.84
            val bL = size.width * 0.10f
            val bT = size.height * 0.24f
            val bW = size.width * 0.80f
            val bH = size.height * 0.60f
            val cw = bW / 7f
            val ch = bH / 7f
            val palette = PieceColor.PALETTE_6
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val col = Color(palette[(r * 3 + c * 2) % palette.size].normalPreviewArgb)
                    drawRoundRect(
                        color = col.copy(alpha = 0.78f),
                        topLeft = Offset(bL + c * cw + 3f, bT + r * ch + 3f),
                        size = Size(cw - 6f, ch - 6f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }

            // Draw draggable/resizable ROI frame
            val rL = demoRoi.left * size.width
            val rT = demoRoi.top * size.height
            val rW = demoRoi.width * size.width
            val rH = demoRoi.height * size.height
            drawRect(color = cyan, topLeft = Offset(rL, rT), size = Size(rW, rH), style = Stroke(width = 5f))
            // Corner handles
            drawCircle(color = cyan, radius = 12f, center = Offset(rL, rT))
            drawCircle(color = cyan, radius = 12f, center = Offset(rL + rW, rT + rH))
        }
    }

    Text(
        text = "Latihan: seret bagian tengah kotak biru untuk menggeser, atau tarik titik biru di sudut kiri-atas / kanan-bawah untuk mengubah ukuran.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onLoadSampleDemo,
            modifier = Modifier.weight(1f).height(48.dp).testTag("guide_load_demo_button")
        ) { Text("Muat Contoh Papan") }
        Button(
            onClick = onOpenCalibration,
            modifier = Modifier.weight(1f).height(48.dp)
        ) { Text("Buka Kalibrasi") }
    }
}

@Composable
private fun GuidePageOverlayControls() {
    GuideCard(
        title = "Arti Simbol Panah di Atas Papan",
        body = "• Panah/sorotan cyan: dua sel yang disarankan untuk ditukar; pilihan utama ditandai #1.\n• ◆ ↔ ◆: kedua keping special digabung. Efeknya bisa kuat, tetapi belum tentu selalu pilihan #1—periksa alasan dan konteks mode.\n• 'Terakhir!': sisa langkah kritis; ranking dapat menimbang target dan extra move."
    )
    GuideCard(
        title = "Fungsi Tombol Bar Melayang (Bisa Digeser)",
        body = "• ⋮⋮ : Seret untuk memindahkan bar ke sudut layar yang nyaman.\n• Jeda : Menghentikan analisis sementara tanpa menutup overlay.\n• Intip : Menyembunyikan panah sementara (menyala kuning saat aktif) agar Anda bisa melihat papan asli.\n• Mode : Ganti cepat mode game saat berpindah event.\n• Skor : Buka panel ringkasan #1, koreksi +/- angka langkah/skor, sakelar Garis ROI, dan tombol Deteksi Ulang."
    )
}

@Composable
private fun GuidePageModePairAndFaq(onOpenPair: () -> Unit) {
    GuideCard(
        title = "Mode, Modifier & Saran Pair Booster",
        body = "1. Pilih mode yang sama dengan event di game.\n2. Pilih modifier yang benar-benar aktif, atau tekan Tanpa Modifier.\n3. Pilih satu saran Booster + 2 Perk untuk konteks advisor; pilihan ini tidak mengaktifkannya di game. Gunakan ‘Milikku’ setelah mengatur inventaris.\n\nSaran pair adalah ranking internal, bukan peringkat resmi game. Skor mode dan efek rinci semua booster/perk belum tercakup dalam aturan yang tersedia."
    )
    OutlinedButton(
        onClick = onOpenPair,
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) { Text("Coba Lihat Saran Pair") }

    GuideCard(
        title = "Atasi Kendala Cepat",
        body = "1. Panah belum muncul? Buka tombol Skor di bar melayang lalu nyalakan 'Garis ROI' dan tekan 'Deteksi Ulang' agar kotak biru pas dengan papan.\n2. Angka langkah salah baca? Buka panel Skor → koreksi dengan + / − (otomatis terkunci untuk match tersebut dan terbuka lagi saat match baru).\n3. Layar gelap / terblokir? Fitur normal jika Anda membuka halaman pembayaran atau aplikasi sensitif; tutup layar itu atau gunakan menu Manual."
    )
}

@Composable
private fun GuideCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
````

### `app/src/main/java/com/example/ui/MainScreen.kt`

````kotlin
package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.EvaluationResult
import com.example.engine.MoveRecommendation
import com.example.engine.StrategyProfileResolver
import com.example.model.BoosterCatalog
import com.example.model.GameMode
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.example.model.PermanentMutation
import com.example.model.PieceColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onPickScreenshot: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onMoveToGame: () -> Unit,
    viewModel: SoloAdvisorViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpanded = maxWidth >= 840.dp
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MainHeader(state, overlayGranted, viewModel)
                        OnboardingCard(state, overlayGranted, viewModel, onPickScreenshot)
                        SetupWizardCard(state, viewModel)
                        PrimaryActionSection(state, overlayGranted, onStartOverlay, onStopOverlay, onMoveToGame, onRequestOverlayPermission, viewModel)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PreviewAndHudSection(state, viewModel)
                        RecommendationsSection(state)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MainHeader(state, overlayGranted, viewModel)
                        OnboardingCard(state, overlayGranted, viewModel, onPickScreenshot)
                        SetupWizardCard(state, viewModel)
                        PrimaryActionSection(state, overlayGranted, onStartOverlay, onStopOverlay, onMoveToGame, onRequestOverlayPermission, viewModel)
                        PreviewAndHudSection(state, viewModel)
                        RecommendationsSection(state)
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    // 1x dismissible Fair-Play dialog
    if (state.showFairPlayDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissFairPlayDialog() },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.fair_play_title), style = MaterialTheme.typography.headlineSmall) },
            text = { Text(stringResource(R.string.fair_play_body), style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissFairPlayDialog() },
                    modifier = Modifier.height(48.dp).testTag("fair_play_accept_button")
                ) {
                    Text(stringResource(R.string.action_understand))
                }
            }
        )
    }

    // Bottom sheets
    if (state.activeSheet != ActiveSheet.NONE) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.closeSheet() },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.navigationBarsPadding()
        ) {
            when (state.activeSheet) {
                ActiveSheet.GUIDE -> GuideSheetContent(
                    currentPage = state.guidePage,
                    overlayGranted = overlayGranted,
                    onSelectPage = { viewModel.setGuidePage(it) },
                    onLoadSampleDemo = { viewModel.loadSampleBoardDemo() },
                    onOpenPermissions = { viewModel.openSheet(ActiveSheet.PERMISSIONS) },
                    onOpenCalibration = { viewModel.openSheet(ActiveSheet.CALIBRATION) },
                    onOpenPair = { viewModel.openSheet(ActiveSheet.PAIR) },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.CALIBRATION -> CalibrationSheetContent(
                    state = state,
                    onPickScreenshot = onPickScreenshot,
                    onLoadSampleDemo = { viewModel.loadSampleBoardDemo() },
                    onUpdateRoi = { viewModel.updateRoi(it) },
                    onNudgePip = { dy ->
                        val cur = state.calibration.pipStrip ?: return@CalibrationSheetContent
                        viewModel.updatePipStrip(cur.shifted(0f, dy))
                    },
                    onGridSize = { r, c -> viewModel.updateGridSize(r, c) },
                    onAssistOption = { viewModel.setAssistOption(it) },
                    onToggleShowGridInOverlay = { viewModel.toggleShowCalibrationGridInOverlay() },
                    onToggleAutoTrackRoi = { viewModel.setAutoTrackRoi(it) },
                    onResumeAutoTrackRoi = { viewModel.resumeAutoTrackRoi() },
                    onResetControlPos = { viewModel.resetControlBarPosition() },
                    onExportJson = onExportJson,
                    onImportJson = onImportJson,
                    onResetNormal = { viewModel.resetColorProfile(com.example.vision.ColorProfileKind.NORMAL) },
                    onResetAssist = { viewModel.resetColorProfile(com.example.vision.ColorProfileKind.ASSIST) },
                    onResetRoi = { viewModel.resetRoiAndPip() },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.MANUAL -> ManualBoardPanel(
                    state = state,
                    onPaintCell = { viewModel.paintManualCell(it) },
                    onSelectColor = { viewModel.setManualBrushColor(it) },
                    onSelectSpecial = { viewModel.setManualBrushSpecial(it) },
                    onAdjustMoves = { d ->
                        viewModel.updateParams { p -> p.copy(movesRemaining = ((p.movesRemaining ?: 0) + d).coerceIn(0, 45)) }
                    },
                    onAdjustTarget = { d ->
                        viewModel.updateParams { p -> p.copy(targetScore = ((p.targetScore ?: 600) + d).coerceAtLeast(50)) }
                    },
                    onCompute = { viewModel.evaluateManualBoard() },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.PAIR -> PairSheetContent(
                    state = state,
                    onToggleFilterOwned = { viewModel.setPairFilterOwned(it) },
                    onAdjustTrophies = { d ->
                        viewModel.updateInventory { it.copy(trophyCount = (it.trophyCount + d).coerceIn(0, 100_000)) }
                    },
                    onToggleShield = { enabled ->
                        viewModel.updateInventory { it.copy(shieldActive = enabled) }
                    },
                    onSetStakes = { mult ->
                        viewModel.updateInventory { it.copy(stakesMultiplier = mult) }
                    },
                    onToggleTierOwned = { tier ->
                        val ids = BoosterCatalog.allBoosters.filter { it.tier == tier }.map { it.id }.toSet()
                        viewModel.updateInventory { inv ->
                            val allOwned = ids.all { it in inv.ownedBoosterIds }
                            val next = if (allOwned) inv.ownedBoosterIds - ids else inv.ownedBoosterIds + ids
                            inv.copy(ownedBoosterIds = next)
                        }
                    },
                    onClearLockedBooster = { viewModel.setPairLockedBooster(null) },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.PERMISSIONS -> PermissionsSheetContent(
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    lastError = state.liveState.lastErrorReason,
                    onRequestOverlay = onRequestOverlayPermission,
                    onRequestNotifications = onRequestNotificationPermission,
                    onFallbackManual = { viewModel.openSheet(ActiveSheet.MANUAL) },
                    onFallbackScreenshot = onPickScreenshot,
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.SETTINGS -> SettingsSheetContent(
                    state = state,
                    onToggleKillSwitch = { key ->
                        viewModel.updateKillSwitch { ks ->
                            when (key) {
                                "mc" -> ks.copy(enableMonteCarlo = !ks.enableMonteCarlo)
                                "beam" -> ks.copy(enableBeam2Ply = !ks.enableBeam2Ply)
                                "exp" -> ks.copy(enableOpponentExpectimax = !ks.enableOpponentExpectimax)
                                "timing" -> ks.copy(enableTimingAdvisor = !ks.enableTimingAdvisor)
                                "cal" -> ks.copy(enableOnlineCalibration = !ks.enableOnlineCalibration)
                                "spec" -> ks.copy(enableSpecialDetector = !ks.enableSpecialDetector)
                                else -> ks
                            }
                        }
                    },
                    onResetControlPos = { viewModel.resetControlBarPosition() },
                    onResetAllConfirmed = { viewModel.resetAllCalibration() },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.NONE -> Unit
            }
        }
    }
}

@Composable
private fun MainHeader(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    viewModel: SoloAdvisorViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (state.liveState.isServiceRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Text(
                        text = state.liveState.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.liveState.isServiceRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                val resolvedTitle = remember(state.mode, state.params) {
                    StrategyProfileResolver.resolve(state.mode, state.params).officialMode.displayName
                }
                Text(
                    text = resolvedTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        Row {
            IconButton(
                onClick = { viewModel.openGuide(0) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("header_guide_button")
                    .semantics { contentDescription = "Buka panduan visual" }
            ) {
                Text("?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            Box {
                IconButton(
                    onClick = { viewModel.openSheet(ActiveSheet.PERMISSIONS) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("header_permissions_button")
                        .semantics { contentDescription = "Izin dan risiko fair-play" }
                ) {
                    Text("!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                }
                if (!overlayGranted) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary)
                    )
                }
            }
            IconButton(
                onClick = { viewModel.openSheet(ActiveSheet.SETTINGS) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("header_settings_button")
                    .semantics { contentDescription = "Pengaturan lanjutan" }
            ) {
                Text("⚙", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun OnboardingCard(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    viewModel: SoloAdvisorViewModel,
    onPickScreenshot: () -> Unit
) {
    val allDone = overlayGranted && state.setupWizard.canStartOverlay && state.liveState.isServiceRunning
    val collapsed = state.calibration.onboardingCollapsed || allDone

    Surface(
        onClick = { viewModel.collapseOnboarding() },
        modifier = Modifier.fillMaxWidth().testTag("onboarding_toggle"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (collapsed) "Panduan Cepat (3 langkah)" else "Bingung Mulai? Ikuti 3 Langkah Ini",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = if (collapsed) "Tampil" else "Lipat",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            AnimatedVisibility(visible = !collapsed) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                    text = "${if (overlayGranted) "✓" else "1."} Izinkan tampil di atas aplikasi agar panah terlihat di game.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (overlayGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                    text = "${if (state.setupWizard.canStartOverlay) "✓" else "2."} Cocokkan Mode, pilih Modifier (atau Tanpa Modifier), lalu pilih saran Booster & Perk.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.setupWizard.canStartOverlay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "3. Tekan tombol utama di bawah, setujui tangkapan layar Android, lalu kembali ke game. Advisor tidak menekan apa pun.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.openGuide(0) },
                            modifier = Modifier.weight(1.2f).height(48.dp).testTag("open_visual_guide_button")
                        ) {
                            Text(stringResource(R.string.action_open_guide))
                        }
                        OutlinedButton(
                            onClick = onPickScreenshot,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Uji Foto")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewAndHudSection(
    state: AdvisorUiState,
    viewModel: SoloAdvisorViewModel
) {
    val bestMove = (state.previewEvaluation as? EvaluationResult.Recommendations)?.moves?.firstOrNull()
    val effectiveParams = if (state.liveState.isServiceRunning) state.liveState.effectiveParams else state.params

    BoardPreviewCard(
        board = state.previewBoard,
        details = state.previewDetails,
        profile = state.previewProfile,
        bestMove = bestMove,
        selectedFreezeCoord = state.selectedFreezeCoord,
        pipCount = state.liveState.pipCount,
        pipTotal = state.liveState.pipTotal,
        onCellTap = { viewModel.selectCellToCorrect(it) },
        onApplyCorrection = { coord, color -> viewModel.applyCellCorrection(coord, color) },
        onDismissCorrection = { viewModel.selectCellToCorrect(null) },
        onLoadSampleDemo = { viewModel.loadSampleBoardDemo() }
    )

    // Compact HUD Status Pill + collapsible Booster & Match Context controls
    var contextExpanded by remember { mutableStateOf(false) }
    var boosterMenuExpanded by remember { mutableStateOf(false) }
    val activeBoosterName = remember(effectiveParams.activeBoosterId) {
        BoosterCatalog.findById(effectiveParams.activeBoosterId)?.name ?: "Pilih Booster"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val movesText = "Sisa ${effectiveParams.movesRemaining ?: "-"} langkah (${effectiveParams.movesSource.badge})"
                val scoreText = "Skor ${effectiveParams.currentScore}${effectiveParams.targetScore?.let { "/$it" } ?: ""}"
                Text(
                    "$movesText • $scoreText",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.liveState.hudLocks.anyLocked) {
                        TextButton(
                            onClick = { viewModel.releaseAllManualLocks() },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(stringResource(R.string.action_release_all_locks), color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    TextButton(
                        onClick = { contextExpanded = !contextExpanded },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_match_context")
                    ) {
                        Text(
                            if (contextExpanded) "Tutup ▲" else "Konteks ▼",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            AnimatedVisibility(visible = contextExpanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Booster selector + Ready toggle for TimingAdvisor
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1.4f)) {
                            OutlinedButton(
                                onClick = { boosterMenuExpanded = true },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("active_booster_selector")
                            ) {
                                Text(
                                    activeBoosterName,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                            DropdownMenu(
                                expanded = boosterMenuExpanded,
                                onDismissRequest = { boosterMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Tanpa Booster") },
                                    onClick = {
                                        viewModel.updateParams { p -> p.copy(activeBoosterId = null, isBoosterReady = false) }
                                        boosterMenuExpanded = false
                                    }
                                )
                                BoosterCatalog.allBoosters.forEach { b ->
                                    DropdownMenuItem(
                                        text = { Text("${b.name} (${b.tier.shortLabel})") },
                                        onClick = {
                                            viewModel.updateParams { p -> p.copy(activeBoosterId = b.id) }
                                            boosterMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = {
                                viewModel.updateParams { p -> p.copy(isBoosterReady = !p.isBoosterReady) }
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("toggle_booster_ready"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (effectiveParams.isBoosterReady) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (effectiveParams.isBoosterReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (effectiveParams.isBoosterReady) "Booster Siap ✓" else "Booster Belum",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (effectiveParams.isBoosterReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactStepper(
                            label = "Skor: ${effectiveParams.currentScore}",
                            onMinus = { viewModel.updateParams { p -> p.copy(currentScore = (p.currentScore - 50).coerceAtLeast(0)) } },
                            onPlus = { viewModel.updateParams { p -> p.copy(currentScore = p.currentScore + 50) } },
                            modifier = Modifier.weight(1f)
                        )
                        if (state.mode.isPvP && !state.mode.isHpMode) {
                            CompactStepper(
                                label = "Lawan: ${effectiveParams.opponentScore ?: 0}",
                                onMinus = { viewModel.updateParams { p -> p.copy(opponentScore = ((p.opponentScore ?: 0) - 50).coerceAtLeast(0)) } },
                                onPlus = { viewModel.updateParams { p -> p.copy(opponentScore = (p.opponentScore ?: 0) + 50) } },
                                modifier = Modifier.weight(1f)
                            )
                        } else if (state.mode.hasMoveLimit || state.mode.capsScoreAtCheckpoint) {
                            CompactStepper(
                                label = "Target: ${effectiveParams.targetScore ?: 600}",
                                onMinus = { viewModel.updateParams { p -> p.copy(targetScore = ((p.targetScore ?: 600) - 100).coerceAtLeast(50)) } },
                                onPlus = { viewModel.updateParams { p -> p.copy(targetScore = (p.targetScore ?: 600) + 100) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactStepper(
                            label = "Timer: ${effectiveParams.turnSecondsRemaining ?: 30}d",
                            onMinus = { viewModel.updateParams { p -> p.copy(turnSecondsRemaining = ((p.turnSecondsRemaining ?: 30) - 5).coerceIn(0, 300)) } },
                            onPlus = { viewModel.updateParams { p -> p.copy(turnSecondsRemaining = ((p.turnSecondsRemaining ?: 30) + 5).coerceIn(0, 300)) } },
                            modifier = Modifier.weight(1f)
                        )
                        if (state.mode == GameMode.COSMIC_RUSH) {
                            CompactStepper(
                                label = "O₂: ${effectiveParams.oxygenSeconds ?: 40}d",
                                onMinus = { viewModel.updateParams { p -> p.copy(oxygenSeconds = ((p.oxygenSeconds ?: 40) - 5).coerceIn(0, 120)) } },
                                onPlus = { viewModel.updateParams { p -> p.copy(oxygenSeconds = ((p.oxygenSeconds ?: 40) + 5).coerceIn(0, 120)) } },
                                modifier = Modifier.weight(1f)
                            )
                        } else if (state.mode.isRoundBased) {
                            CompactStepper(
                                label = "Ronde: ${effectiveParams.currentRound}/${effectiveParams.totalRounds}",
                                onMinus = { viewModel.updateParams { p -> p.copy(currentRound = (p.currentRound - 1).coerceIn(1, p.totalRounds)) } },
                                onPlus = { viewModel.updateParams { p -> p.copy(currentRound = (p.currentRound + 1).coerceIn(1, p.totalRounds)) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryActionSection(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onMoveToGame: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    viewModel: SoloAdvisorViewModel
) {
    val running = state.liveState.isServiceRunning
    val wizardReady = state.setupWizard.canStartOverlay

    Button(
        onClick = {
            if (running) {
                onStopOverlay()
            } else if (!overlayGranted) {
                onRequestOverlayPermission()
            } else if (wizardReady) {
                onStartOverlay()
            } else {
                viewModel.promptCompleteWizard()
            }
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (running) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("toggle_overlay_button"),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = when {
                running -> stringResource(R.string.action_stop_overlay)
                !overlayGranted -> "Aktifkan Izin Overlay"
                wizardReady -> stringResource(R.string.action_start_overlay)
                else -> "Lanjutkan Setup: ${state.setupWizard.currentStep.stepNumber}/3"
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }

    AnimatedVisibility(visible = running) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Overlay aktif — buka Match Masters sekarang",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onMoveToGame,
                    modifier = Modifier.height(48.dp).testTag("move_to_game_button")
                ) {
                    Text(stringResource(R.string.action_go_to_game))
                }
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = { viewModel.openSheet(ActiveSheet.CALIBRATION) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("open_calibration_button")
        ) { Text(stringResource(R.string.action_calibrate)) }
        OutlinedButton(
            onClick = { viewModel.openSheet(ActiveSheet.MANUAL) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("open_manual_button")
        ) { Text(stringResource(R.string.action_manual)) }
        OutlinedButton(
            onClick = { viewModel.openSheet(ActiveSheet.PAIR) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("open_pair_button")
        ) { Text(stringResource(R.string.action_pair)) }
    }
}

@Composable
private fun RecommendationsSection(state: AdvisorUiState) {
    var showAll by remember(state.previewEvaluation) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Langkah yang disarankan", style = MaterialTheme.typography.titleMedium)

        when (val eval = state.previewEvaluation) {
            is EvaluationResult.Recommendations -> {
                // Timing advisor strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            eval.timingAdvice.shortChip,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(eval.timingAdvice.detail, style = MaterialTheme.typography.bodySmall)
                        eval.degradedReason?.let { deg ->
                            Text("Catatan: $deg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }

                eval.moves.take(if (showAll) eval.moves.size else 3).forEach { rec ->
                    RecommendationCard(rec)
                }
                if (eval.moves.size > 3) {
                    TextButton(onClick = { showAll = !showAll }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (showAll) "Tampilkan lebih sedikit" else "Lihat ${eval.moves.size - 3} opsi lainnya")
                    }
                }
            }
            is EvaluationResult.OutOfMoves -> StatusNoticeCard(eval.message)
            is EvaluationResult.DeadBoard -> StatusNoticeCard(eval.message)
            is EvaluationResult.InsufficientBoard -> StatusNoticeCard(eval.message)
            null -> StatusNoticeCard(stringResource(R.string.msg_no_recommendations))
        }
    }
}

@Composable
private fun RecommendationCard(rec: MoveRecommendation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            if (rec.rank == 1) 1.5.dp else 1.dp,
            if (rec.rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (rec.rank == 1) "PILIHAN UTAMA • ${rec.swap.directionLabel()}${if (rec.isSpecialCombo) " ◆↔◆" else ""}"
                    else "#${rec.rank} • ${rec.swap.directionLabel()}${if (rec.isSpecialCombo) " ◆↔◆" else ""}",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (rec.rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (rec.badgeTag.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                rec.badgeTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            if (rec.pointsEv != null && rec.pointsP25 != null && rec.pointsP90 != null) {
                Text(
                    text = "Estimasi model: mean %.0f poin • P25 %.0f • P90 %.0f • gelombang sampel rata-rata %.1f".format(
                        rec.pointsEv, rec.pointsP25, rec.pointsP90,
                        rec.chainDepthMean ?: 1.0
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = buildString {
                        append("Monte Carlo · ${rec.mcSampleCount ?: 0} sampel; bukan skor resmi atau jaminan refill.")
                        rec.extraCascadeProbability?.let { frequency ->
                            append(" Chain tambahan teramati pada %.0f%% sampel.".format(frequency * 100.0))
                        }
                        append(" Papan terlihat: ${rec.simulation.guaranteedCascadeWaves} gelombang pasti.")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Poin simulasi: ${rec.simulation.directPoints} • ${rec.simulation.destroyedCount} keping dibersihkan • charge ${rec.chargeRange.first}–${rec.chargeRange.last}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (rec.simulation.cascadeEstimated) {
                    Text(
                        "Gelombang berikutnya bergantung refill acak; belum diketahui pasti.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            Text(
                text = rec.reasons.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (rec.uncertainties.isNotEmpty()) {
                Text(
                    text = rec.uncertainties.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun StatusNoticeCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp)
        )
    }
}
````

### `app/src/main/java/com/example/ui/ManualBoardPanel.kt`

````kotlin
package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.vision.ColorProfileKind

/**
 * Interactive manual board editor rendered in the active Normal / Color Blind Assist palette
 * with distinct letter symbols and special piece brush selectors.
 */
@Composable
fun ManualBoardPanel(
    state: AdvisorUiState,
    onPaintCell: (CellCoord) -> Unit,
    onSelectColor: (PieceColor) -> Unit,
    onSelectSpecial: (SpecialType?) -> Unit,
    onAdjustMoves: (Int) -> Unit,
    onAdjustTarget: (Int) -> Unit,
    onCompute: () -> Unit,
    onClose: () -> Unit
) {
    val isAssist = state.previewProfile == ColorProfileKind.ASSIST
    val board = state.manualBoard

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Editor Papan Manual", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Pilih kuas warna atau special lalu ketuk sel untuk menyusun papan secara akurat.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Color brush row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PieceColor.entries.forEach { color ->
                val selected = state.manualBrushSpecial == null && state.manualBrushColor == color
                val bg = Color(color.previewArgb(isAssist))
                val ink = if (color == PieceColor.YELLOW || color == PieceColor.WHITE) Color(0xFF0E1116) else Color.White
                Surface(
                    onClick = { onSelectColor(color) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("manual_brush_${color.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(color.symbol, color = ink, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Special brush row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val specials = listOf(
                SpecialType.ARROW_H, SpecialType.ARROW_V, SpecialType.BOMB,
                SpecialType.LIGHTNING, SpecialType.CROSSHAIR, SpecialType.MUSHROOM
            )
            specials.forEach { sp ->
                val selected = state.manualBrushSpecial == sp
                Surface(
                    onClick = { onSelectSpecial(if (selected) null else sp) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("manual_special_${sp.shortCode.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${sp.shortCode} ${sp.displayName}",
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // Editable grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (r in 0 until board.rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (c in 0 until board.cols) {
                        val coord = CellCoord(r, c)
                        val cell = board.cellAt(coord)
                        val bg = when (cell) {
                            is CellContent.ColorPiece -> Color(cell.color.previewArgb(isAssist))
                            is CellContent.SpecialPiece -> Color(cell.baseColor?.previewArgb(isAssist) ?: 0xFF334155)
                            else -> Color(0xFF1E293B)
                        }
                        val label = when (cell) {
                            is CellContent.ColorPiece -> cell.color.symbol
                            is CellContent.SpecialPiece -> cell.type.shortCode
                            else -> "?"
                        }
                        val ink = when (cell) {
                            is CellContent.ColorPiece -> if (cell.color == PieceColor.YELLOW || cell.color == PieceColor.WHITE) Color(0xFF0E1116) else Color.White
                            else -> Color.White
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(7.dp))
                                .background(bg)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(7.dp))
                                .clickable { onPaintCell(coord) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = ink, fontSize = if (label.length > 1) 9.sp else 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Moves & Target adjusters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompactStepper(
                label = "Langkah: ${state.params.movesRemaining ?: 0}",
                onMinus = { onAdjustMoves(-1) },
                onPlus = { onAdjustMoves(1) },
                modifier = Modifier.weight(1f)
            )
            CompactStepper(
                label = "Target: ${state.params.targetScore ?: 0}",
                onMinus = { onAdjustTarget(-50) },
                onPlus = { onAdjustTarget(50) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("manual_close_button")
            ) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(
                onClick = onCompute,
                modifier = Modifier
                    .weight(1.6f)
                    .height(48.dp)
                    .testTag("manual_compute_button")
            ) {
                Text(stringResource(R.string.action_compute_top5))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun CompactStepper(
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onMinus,
                modifier = Modifier.minimumInteractiveComponentSize().height(48.dp),
                color = Color.Transparent
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    Text("−", style = MaterialTheme.typography.titleMedium)
                }
            }
            Text(label, style = MaterialTheme.typography.labelSmall)
            Surface(
                onClick = onPlus,
                modifier = Modifier.minimumInteractiveComponentSize().height(48.dp),
                color = Color.Transparent
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    Text("+", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
````

### `app/src/main/java/com/example/ui/SetupWizardCard.kt`

````kotlin
package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.PairRecommendation
import com.example.engine.StrategyProfileResolver
import com.example.model.ContextualInputKind
import com.example.model.ModeCategoryTab
import com.example.model.ModifierId
import com.example.model.MutationLabVariant
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModeEntry
import com.example.model.OfficialModifierCatalog
import com.example.model.PermanentMutation
import com.example.model.PieceColor

/**
 * Mandatory 3-step pre-match setup wizard:
 * 1) Mode (47 Daily incl. 10 Studio, 8 Solo, PvP Standar, Match Rumble)
 * 2) Modifier (confirm Tanpa Modifier or up to 3 of 31 official modifiers + contextual inputs)
 * 3) Booster & 2 Perk (pick 1 from Top 3 distinct-booster recommendations)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupWizardCard(
    state: AdvisorUiState,
    viewModel: SoloAdvisorViewModel
) {
    val wizard = state.setupWizard
    val selectedEntry = remember(wizard.selectedOfficialModeId, state.mode) {
        OfficialModeCatalog.findById(wizard.selectedOfficialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(state.mode)
    }
    val strategy = remember(state.mode, state.params, selectedEntry) {
        StrategyProfileResolver.resolve(state.mode, state.params, selectedEntry)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("setup_wizard_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (wizard.canStartOverlay) 1.5.dp else 1.dp,
            color = if (wizard.canStartOverlay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row + preset quick-load
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (wizard.canStartOverlay) "Setup Advisor Siap ✓" else "Siapkan Advisor · 3 langkah",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (wizard.canStartOverlay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = strategy.strategySummaryTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.calibration.lastSetupSnapshot != null && !wizard.canStartOverlay) {
                    TextButton(
                        onClick = { viewModel.applyLastSetupSnapshot() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wizard_apply_last_setup")
                    ) {
                        Text("Pakai Terakhir", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (wizard.canStartOverlay) {
                    TextButton(
                        onClick = { viewModel.toggleWizardExpanded() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wizard_edit_setup_button")
                    ) {
                        Text(
                            if (wizard.isWizardCollapsed) "Ubah Setup" else "Ringkas ▲",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Collapsed confirmed readiness summary
            if (wizard.canStartOverlay && wizard.isWizardCollapsed) {
                ConfirmedSummaryBanner(state = state, selectedEntry = selectedEntry, strategy = strategy, wizard = wizard, viewModel = viewModel)
                return@Column
            }

            // 3-step stepper pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SetupStep.entries.forEach { step ->
                    val active = wizard.currentStep == step
                    val done = when (step) {
                        SetupStep.MODE -> wizard.modeConfirmed
                        SetupStep.MODIFIER -> wizard.modifierConfirmed
                        SetupStep.PAIR -> wizard.pairConfirmed
                    }
                    Surface(
                        onClick = { viewModel.jumpToWizardStep(step) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("wizard_step_${step.stepNumber}"),
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            active -> MaterialTheme.colorScheme.primary
                            done -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                active -> MaterialTheme.colorScheme.primary
                                done -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.outline
                            }
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = if (done && !active) "${step.label} ✓" else step.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    active -> MaterialTheme.colorScheme.onPrimary
                                    done -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Active step body
            when (wizard.currentStep) {
                SetupStep.MODE -> WizardStepModeContent(
                    state = state,
                    selectedEntry = selectedEntry,
                    viewModel = viewModel
                )
                SetupStep.MODIFIER -> WizardStepModifierContent(
                    state = state,
                    selectedEntry = selectedEntry,
                    viewModel = viewModel
                )
                SetupStep.PAIR -> WizardStepPairContent(
                    state = state,
                    selectedEntry = selectedEntry,
                    strategySummary = strategy.strategySummaryTag,
                    viewModel = viewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfirmedSummaryBanner(
    state: AdvisorUiState,
    selectedEntry: OfficialModeEntry,
    strategy: com.example.engine.StrategyProfile,
    wizard: SetupWizardState,
    viewModel: SoloAdvisorViewModel
) {
    val pair = wizard.selectedPair
    val modNames = if (strategy.effectiveModifiers.isEmpty()) {
        "Tanpa Modifier"
    } else {
        strategy.effectiveModifiers.joinToString(", ") { mod ->
            OfficialModifierCatalog.findById(mod)?.displayName ?: mod.displayName
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Mode: ${strategy.officialMode.displayName} (${selectedEntry.code})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Modifier: $modNames",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (pair != null) {
                Text(
                    text = "Paket: ${pair.booster.name} + ${pair.perk1.name} & ${pair.perk2.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                strategy.honestyBadges.take(4).forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.jumpToWizardStep(SetupStep.MODE) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Ganti Mode", style = MaterialTheme.typography.labelSmall) }
                OutlinedButton(
                    onClick = { viewModel.jumpToWizardStep(SetupStep.MODIFIER) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Ubah Mod", style = MaterialTheme.typography.labelSmall) }
                OutlinedButton(
                    onClick = { viewModel.jumpToWizardStep(SetupStep.PAIR) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Ganti Pair", style = MaterialTheme.typography.labelSmall) }
            }
        }
    }
}

@Composable
private fun WizardStepModeContent(
    state: AdvisorUiState,
    selectedEntry: OfficialModeEntry,
    viewModel: SoloAdvisorViewModel
) {
    val wizard = state.setupWizard
    val filteredModes = remember(wizard.selectedTab, wizard.modeSearchQuery) {
        OfficialModeCatalog.filterForTab(wizard.selectedTab, wizard.modeSearchQuery)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Pilih mode yang sama dengan event di game. Jika ragu, mulai dari PvP Standard; Anda bisa mengubahnya kapan saja.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = wizard.modeSearchQuery,
            onValueChange = { viewModel.setModeSearchQuery(it) },
            placeholder = { Text("Cari 47 Daily, 8 Solo, 10 Studio, Rumble...") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wizard_mode_search")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ModeCategoryTab.entries.forEach { tab ->
                val active = wizard.selectedTab == tab && wizard.modeSearchQuery.isBlank()
                Surface(
                    onClick = {
                        viewModel.setModeSearchQuery("")
                        viewModel.selectWizardTab(tab)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("wizard_tab_${tab.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = tab.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Bounded scrollable catalog list (safe inside parent verticalScroll)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 280.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (filteredModes.isEmpty()) {
                Text(
                    text = "Mode tidak ditemukan untuk \"${wizard.modeSearchQuery}\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                filteredModes.forEach { entry ->
                    val isSelected = entry.id == selectedEntry.id
                    Surface(
                        onClick = { viewModel.selectOfficialMode(entry.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("wizard_mode_${entry.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${entry.code} • ${entry.displayName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${entry.unlockBadge} • ${entry.verificationStatus.badgeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = entry.shortRuleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Strategi: ${entry.strategyTag}${if (entry.hasSoloRebalanceNotice) " • Solo rebalance" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Special detail notices / sub-selectors for selected mode
        selectedEntry.antiConfusionNote?.let { note ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
        selectedEntry.unverifiedNote?.let { unv ->
            Text(
                text = "Catatan Verifikasi: $unv",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        // Mutation Lab 4-variant selector
        if (selectedEntry.id == "mutation_lab_solo" || selectedEntry.id == "mutation_lab_daily") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MutationLabVariant.entries.forEach { variant ->
                    val active = state.params.mutationLabVariant == variant
                    Surface(
                        onClick = { viewModel.setMutationLabVariant(variant) },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_mutation_variant_${variant.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = variant.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Solo Quest active sub-mode selector
        if (selectedEntry.id == "solo_quest") {
            val questSubs = listOf(
                "cosmic_rush" to "Cosmic Rush",
                "perfect_heist" to "Perfect Heist",
                "score_rally" to "Score Rally",
                "speed_solo" to "Speed Solo",
                "mutation_lab_solo" to "Mutation Lab"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                questSubs.forEach { (id, label) ->
                    val active = state.params.soloQuestSubModeId == id
                    Surface(
                        onClick = { viewModel.setSoloQuestSubMode(if (active) null else id) },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_solo_quest_$id"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.confirmModeStep() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("wizard_confirm_mode_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Konfirmasi Mode (${selectedEntry.displayName}) → Langkah 2")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardStepModifierContent(
    state: AdvisorUiState,
    selectedEntry: OfficialModeEntry,
    viewModel: SoloAdvisorViewModel
) {
    val activeExtraCount = state.params.activeModifiers.count {
        it != selectedEntry.overlappingModifierId && OfficialModifierCatalog.findById(it) != null
    }
    var showMutations by remember { mutableStateOf(state.params.activeMutations.isNotEmpty()) }

        val requiredContext = remember(selectedEntry, state.params.activeModifiers) {
            buildSet {
                addAll(selectedEntry.contextualInputs)
                state.params.activeModifiers.forEach { id ->
                    OfficialModifierCatalog.findById(id)?.let { addAll(it.contextualInputs) }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Pilih hanya modifier yang aktif di pertandingan. Jika tidak memakai modifier, tekan Tanpa Modifier.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pilih hingga 3 Modifier ($activeExtraCount/3 aktif)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedButton(
                onClick = { viewModel.confirmNoModifiers() },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("wizard_confirm_no_modifier_button")
            ) {
                Text("Tanpa Modifier", style = MaterialTheme.typography.labelSmall)
            }
        }

        selectedEntry.overlappingModifierId?.let { overlap ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Aktif otomatis dari Mode ${selectedEntry.displayName}: ${overlap.displayName} (tidak memakai kuota 3 slot)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        // Scrollable 31 official modifiers list
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp)
                .verticalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OfficialModifierCatalog.allModifiers.forEach { mod ->
                val isOverlapping = mod.id == selectedEntry.overlappingModifierId
                val active = isOverlapping || mod.id in state.params.activeModifiers
                Surface(
                    onClick = { viewModel.toggleWizardModifier(mod.id) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("wizard_mod_${mod.id.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isOverlapping -> MaterialTheme.colorScheme.secondaryContainer
                        active -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.background
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isOverlapping -> MaterialTheme.colorScheme.secondary
                            active -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${mod.code} ${mod.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Dynamic contextual inputs matching chosen Mode / Modifiers
        if (ContextualInputKind.HOT_COLOR in requiredContext) {
            ColorChoiceStrip(
                title = "Pilih Warna Hot Color:",
                selectedColors = state.params.hotColor?.let { setOf(it) } ?: emptySet(),
                onToggle = { color ->
                    viewModel.updateParams { p -> p.copy(hotColor = if (p.hotColor == color) null else color) }
                },
                testTagPrefix = "wizard_hot"
            )
        }
        if (ContextualInputKind.ENERGIZED_COLORS in requiredContext) {
            ColorChoiceStrip(
                title = "Pilih hingga 2 Warna Energized (${state.params.energizedColors.size}/2):",
                selectedColors = state.params.energizedColors,
                onToggle = { color ->
                    viewModel.updateParams { p ->
                        val next = if (color in p.energizedColors) {
                            p.energizedColors - color
                        } else if (p.energizedColors.size < 2) {
                            p.energizedColors + color
                        } else {
                            p.energizedColors.drop(1).toSet() + color
                        }
                        p.copy(energizedColors = next)
                    }
                },
                testTagPrefix = "wizard_energized"
            )
        }
        if (ContextualInputKind.EXTRA_MOVES_X in requiredContext) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Ambang Extra Moves (X):", style = MaterialTheme.typography.labelSmall)
                listOf(3, 4, 5, 6).forEach { x ->
                    val active = state.params.extraMoveMinMatch == x
                    Surface(
                        onClick = { viewModel.updateParams { it.copy(extraMoveMinMatch = x) } },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_extra_x_$x"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text("Match $x+", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        if (ContextualInputKind.TARGET_COLUMN in requiredContext) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Kolom Aktif:", style = MaterialTheme.typography.labelSmall)
                (0..6).forEach { col ->
                    val active = state.params.activeTargetColumn == col
                    Surface(
                        onClick = {
                            viewModel.updateParams {
                                it.copy(activeTargetColumn = if (it.activeTargetColumn == col) null else col)
                            }
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_col_$col"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text("K${col + 1}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Permanent Mutations expandable sub-row (always accessible for Mutation Lab / board buffs)
        TextButton(
            onClick = { showMutations = !showMutations },
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Text(
                text = if (showMutations) "Sembunyikan Mutasi Permanen ▲" else "Mutasi Permanen (${state.params.activeMutations.size}) ▼",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        AnimatedVisibility(visible = showMutations) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PermanentMutation.entries.forEach { mut ->
                    val active = mut in state.params.activeMutations
                    Surface(
                        onClick = { viewModel.toggleMutation(mut) },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_perm_${mut.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Text(mut.shortTag, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.confirmModifierStep() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("wizard_confirm_modifier_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Lihat Top 3 Saran Booster & Perk →")
        }
    }
}

@Composable
private fun ColorChoiceStrip(
    title: String,
    selectedColors: Set<PieceColor>,
    onToggle: (PieceColor) -> Unit,
    testTagPrefix: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        PieceColor.PALETTE_6.forEach { color ->
            val selected = color in selectedColors
            Surface(
                onClick = { onToggle(color) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("${testTagPrefix}_${color.name.lowercase()}"),
                shape = RoundedCornerShape(10.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = color.symbol,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardStepPairContent(
    state: AdvisorUiState,
    selectedEntry: OfficialModeEntry,
    strategySummary: String,
    viewModel: SoloAdvisorViewModel
) {
    val top3 = state.pairResults.take(3)
    val selectedPair = state.setupWizard.selectedPair

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Pilih satu paket untuk memberi konteks pada saran langkah. Ini tidak mengaktifkan booster atau perk di game. ‘Milikku’ membatasi saran ke inventaris yang Anda isi.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pilih 1 dari Top 3 untuk ${selectedEntry.displayName}",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "Strategi otomatis: $strategySummary",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    onClick = { viewModel.setPairFilterOwned(false) },
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_pair_ideal"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (!state.pairFilterOwned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Ideal",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!state.pairFilterOwned) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = { viewModel.setPairFilterOwned(true) },
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_pair_owned"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.pairFilterOwned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Milikku",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.pairFilterOwned) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        val shieldText = if (state.calibration.inventory.shieldActive) "Shield Aktif" else "Tanpa Shield"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$shieldText • Stakes ${state.calibration.inventory.stakesMultiplier}×",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            TextButton(
                onClick = { viewModel.openSheet(ActiveSheet.PAIR) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Atur Inventaris ›", style = MaterialTheme.typography.labelSmall)
            }
        }

        top3.forEachIndexed { idx, rec ->
            WizardPairOptionCard(
                rank = idx + 1,
                rec = rec,
                effectiveCost = com.example.model.BoosterCatalog.effectiveChargeCost(rec.booster, state.params),
                isSelected = selectedPair?.booster?.id == rec.booster.id &&
                    selectedPair.perk1.id == rec.perk1.id &&
                    selectedPair.perk2.id == rec.perk2.id,
                onSelect = { viewModel.selectWizardPair(rec) }
            )
        }
    }
}

@Composable
private fun WizardPairOptionCard(
    rank: Int,
    rec: PairRecommendation,
    effectiveCost: Int,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("wizard_pair_card_$rank"),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            if (isSelected || rank == 1) 1.5.dp else 1.dp,
            when {
                isSelected -> MaterialTheme.colorScheme.primary
                rank == 1 -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.outline
            }
        )
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#$rank ${rec.booster.name} (${rec.booster.tier.shortLabel})",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$effectiveCost energi • ${rec.booster.animationLengthSeconds}d",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = "2 Perk: ${rec.perk1.name} + ${rec.perk2.name}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = rec.reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            rec.targetHint?.let { target ->
                Text(
                    text = "Target: $target",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            rec.economyWarning?.let { warn ->
                Text(
                    text = warn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kepercayaan: ${rec.confidenceLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = if (isSelected) "Dipilih ✓" else "Pilih Paket #$rank",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
````

### `app/src/main/java/com/example/ui/Sheets.kt`

````kotlin
package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BoosterCatalog
import com.example.model.BoosterTier
import com.example.model.ColorBlindAssistOption
import com.example.model.PerkCatalog
import com.example.vision.ColorProfileKind
import com.example.vision.NormalizedRoi

import kotlin.math.hypot

@Composable
fun CalibrationSheetContent(
    state: AdvisorUiState,
    onPickScreenshot: () -> Unit,
    onLoadSampleDemo: () -> Unit,
    onUpdateRoi: (NormalizedRoi) -> Unit,
    onNudgePip: (Float) -> Unit,
    onGridSize: (Int, Int) -> Unit,
    onAssistOption: (ColorBlindAssistOption) -> Unit,
    onToggleShowGridInOverlay: () -> Unit,
    onToggleAutoTrackRoi: (Boolean) -> Unit,
    onResumeAutoTrackRoi: () -> Unit,
    onResetControlPos: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onResetNormal: () -> Unit,
    onResetAssist: () -> Unit,
    onResetRoi: () -> Unit,
    onClose: () -> Unit
) {
    val roi = state.calibration.roiPortrait
    val pip = state.calibration.pipStrip

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Kalibrasi & Uji Screenshot", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Gunakan Photo Picker (tanpa izin penyimpanan) untuk menguji deteksi papan, menggeser ROI, dan memverifikasi profil warna.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Live ROI Auto-Tracking Diagnostics Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val track = state.liveState
                val confText = if (track.roiConfidence > 0) " • Keyakinan ${track.roiConfidence}%" else ""
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pelacakan ROI: ${track.roiTrackingStatus.label}$confText",
                        style = MaterialTheme.typography.labelLarge,
                        color = when (track.roiTrackingStatus) {
                            com.example.vision.RoiTrackingStatus.LOCKED -> MaterialTheme.colorScheme.primary
                            com.example.vision.RoiTrackingStatus.MANUAL -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.secondary
                        }
                    )
                    Text(
                        text = "${state.calibration.boardRows}×${state.calibration.boardCols}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = track.roiReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pelacakan Otomatis Berkelanjutan", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Otomatis mengikuti papan saat berpindah arena atau ukuran layar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.calibration.autoTrackRoiEnabled,
                        onCheckedChange = onToggleAutoTrackRoi,
                        modifier = Modifier.testTag("toggle_auto_track_roi")
                    )
                }
                if (!state.calibration.autoTrackRoiEnabled || track.roiTrackingStatus == com.example.vision.RoiTrackingStatus.MANUAL) {
                    OutlinedButton(
                        onClick = onResumeAutoTrackRoi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("resume_auto_track_roi_button")
                    ) {
                        Text("Reset ke Otomatis & Pindai Ulang")
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPickScreenshot,
                modifier = Modifier
                    .weight(1.3f)
                    .height(48.dp)
                    .testTag("pick_screenshot_button")
            ) {
                Text(stringResource(R.string.action_test_screenshot))
            }
            OutlinedButton(
                onClick = onLoadSampleDemo,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("cal_load_demo_button")
            ) {
                Text("Contoh Papan")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Tampilkan Garis ROI di Overlay", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Menampilkan kotak biru & titik langkah langsung di atas game.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = state.showCalibrationGridInOverlay,
                onCheckedChange = { onToggleShowGridInOverlay() },
                modifier = Modifier.testTag("toggle_roi_grid_overlay")
            )
        }

        state.testScreenshotStatus?.let { msg ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Visual ROI drag + corner resize box directly on the picked screenshot
        val bmp: Bitmap? = state.testScreenshotBitmap
        if (bmp != null) {
            Text(
                text = "Seret tengah kotak biru untuk geser, atau tarik sudut kiri-atas / kanan-bawah untuk mengubah ukuran:",
                style = MaterialTheme.typography.bodySmall
            )
            val aspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1)).coerceAtLeast(0.25f)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                val imageBitmap = remember(bmp) { bmp.asImageBitmap() }

                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Screenshot uji kalibrasi",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                val cyan = MaterialTheme.colorScheme.primary
                val amber = MaterialTheme.colorScheme.secondary
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(roi) {
                            var dragMode = 0 // 0=shift, 1=top-left resize, 2=bottom-right resize
                            detectDragGestures(
                                onDragStart = { start ->
                                    val tl = Offset(roi.left * boxW, roi.top * boxH)
                                    val br = Offset(roi.right * boxW, roi.bottom * boxH)
                                    dragMode = when {
                                        hypot(start.x - tl.x, start.y - tl.y) <= 52f -> 1
                                        hypot(start.x - br.x, start.y - br.y) <= 52f -> 2
                                        else -> 0
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val dx = dragAmount.x / boxW
                                    val dy = dragAmount.y / boxH
                                    val updated = when (dragMode) {
                                        1 -> roi.copy(
                                            left = (roi.left + dx).coerceIn(0f, roi.right - 0.18f),
                                            top = (roi.top + dy).coerceIn(0.05f, roi.bottom - 0.18f)
                                        )
                                        2 -> roi.copy(
                                            right = (roi.right + dx).coerceIn(roi.left + 0.18f, 1f),
                                            bottom = (roi.bottom + dy).coerceIn(roi.top + 0.18f, 1f)
                                        )
                                        else -> roi.shifted(dx, dy)
                                    }
                                    onUpdateRoi(updated)
                                }
                            )
                        }
                ) {
                    val l = roi.left * size.width
                    val t = roi.top * size.height
                    val w = roi.width * size.width
                    val h = roi.height * size.height
                    drawRect(
                        color = cyan,
                        topLeft = Offset(l, t),
                        size = Size(w, h),
                        style = Stroke(width = 4f)
                    )
                    // Corner resize handles
                    drawCircle(color = cyan, radius = 14f, center = Offset(l, t))
                    drawCircle(color = cyan, radius = 14f, center = Offset(l + w, t + h))
                    // Draw subtle internal grid
                    val cw = w / state.calibration.boardCols.coerceAtLeast(1)
                    val ch = h / state.calibration.boardRows.coerceAtLeast(1)
                    for (i in 1 until state.calibration.boardCols) {
                        drawLine(cyan.copy(alpha = 0.55f), Offset(l + i * cw, t), Offset(l + i * cw, t + h), 2f)
                    }
                    for (j in 1 until state.calibration.boardRows) {
                        drawLine(cyan.copy(alpha = 0.55f), Offset(l, t + j * ch), Offset(l + w, t + j * ch), 2f)
                    }
                    // Draw pip dots if located
                    pip?.let { strip ->
                        val rPx = (strip.dotRadiusFrac * size.width).coerceIn(6f, 18f)
                        for (i in 0 until strip.totalSlots) {
                            val (fx, fy) = strip.dotCenter(i)
                            drawCircle(
                                color = amber,
                                radius = rPx,
                                center = Offset(fx * size.width, fy * size.height),
                                style = Stroke(width = 3f)
                            )
                        }
                    }
                }
            }
        }

        // Fine ROI size & pip strip controls
        Text("Ukuran ROI & Grid", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(6, 7, 8).forEach { sz ->
                val selected = state.calibration.boardRows == sz && state.calibration.boardCols == sz
                Surface(
                    onClick = { onGridSize(sz, sz) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("grid_size_${sz}x$sz"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "${sz}×$sz",
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onUpdateRoi(NormalizedRoi(roi.left + 0.015f, roi.top + 0.01f, roi.right - 0.015f, roi.bottom - 0.01f)) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Perkecil ROI") }
            OutlinedButton(
                onClick = { onUpdateRoi(NormalizedRoi(roi.left - 0.015f, roi.top - 0.01f, roi.right + 0.015f, roi.bottom + 0.01f)) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Perbesar ROI") }
        }
        if (pip != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onNudgePip(-0.01f) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Titik ↑") }
                OutlinedButton(
                    onClick = { onNudgePip(0.01f) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Titik ↓") }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Color Blind Assist selector
        Text("Profil Color Blind Assist", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColorBlindAssistOption.entries.forEach { opt ->
                val selected = state.calibration.assistOption == opt
                Surface(
                    onClick = { onAssistOption(opt) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("assist_${opt.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            opt.label,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // SAF JSON Backup / Restore
        Text("Cadangan Kalibrasi (SAF JSON)", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onExportJson,
                modifier = Modifier.weight(1f).height(48.dp).testTag("export_json_button")
            ) { Text(stringResource(R.string.action_export_backup)) }
            OutlinedButton(
                onClick = onImportJson,
                modifier = Modifier.weight(1f).height(48.dp).testTag("import_json_button")
            ) { Text(stringResource(R.string.action_import_backup)) }
        }

        // Partial Resets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(onClick = onResetControlPos, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Reset Bar Melayang")
            }
            TextButton(onClick = onResetNormal, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Reset Normal")
            }
            TextButton(onClick = onResetAssist, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Reset Assist")
            }
            TextButton(onClick = onResetRoi, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Reset ROI/Titik")
            }
        }

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("calibration_close_button")
        ) { Text("Selesai") }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun PairSheetContent(
    state: AdvisorUiState,
    onToggleFilterOwned: (Boolean) -> Unit,
    onAdjustTrophies: (Int) -> Unit,
    onToggleShield: (Boolean) -> Unit,
    onSetStakes: (Int) -> Unit,
    onToggleTierOwned: (BoosterTier) -> Unit,
    onClearLockedBooster: () -> Unit,
    onClose: () -> Unit
) {
    val inv = state.calibration.inventory
    val unlockedPerkCount = PerkCatalog.unlockedAt(inv.trophyCount).size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Rekomendasi Booster & 2 Perk", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Mode aktif: ${state.mode.displayName} • Evaluasi 40 booster × 91 pasang perk (${unlockedPerkCount}/14 perk terbuka di ${inv.trophyCount} trofi).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Ideal vs Filter milikku
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(false to "Ideal (Semua)", true to "Filter Milikku").forEach { (filter, label) ->
                val selected = state.pairFilterOwned == filter
                Surface(
                    onClick = { onToggleFilterOwned(filter) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("pair_filter_${if (filter) "owned" else "ideal"}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Trophy + Shield + Stakes
        CompactStepper(
            label = "Trofi: ${inv.trophyCount}",
            onMinus = { onAdjustTrophies(-1500) },
            onPlus = { onAdjustTrophies(1500) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Shield aktif (lindungi Legendary/SE)", style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = inv.shieldActive,
                onCheckedChange = onToggleShield,
                modifier = Modifier.testTag("pair_shield_switch")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Stakes:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf(1, 2, 3, 4, 5).forEach { mult ->
                val selected = inv.stakesMultiplier == mult
                Surface(
                    onClick = { onSetStakes(mult) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("stakes_x$mult"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "x$mult",
                            color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Quick booster tier ownership toggles
        Text("Tier Booster Dimiliki (ketuk cepat)", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BoosterTier.entries.forEach { tier ->
                val tierIds = BoosterCatalog.allBoosters.filter { it.tier == tier }.map { it.id }
                val allOwned = tierIds.isNotEmpty() && tierIds.all { it in inv.ownedBoosterIds }
                Surface(
                    onClick = { onToggleTierOwned(tier) },
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("own_tier_${tier.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (allOwned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text(
                            tier.shortLabel,
                            color = if (allOwned) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        if (state.pairLockedBoosterId != null) {
            TextButton(onClick = onClearLockedBooster) { Text("Lepas kunci booster") }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Top 3 diverse results
        if (state.pairResults.isEmpty()) {
            Text(
                text = "Tidak ada kombinasi yang cocok dengan filter inventaris saat ini. Coba mode Ideal (Semua).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        } else {
            state.pairResults.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(
                        1.dp,
                        if (item.rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "#${item.rank} ${item.booster.name} (${item.booster.tier.shortLabel})",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (item.rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.isIdealUnowned) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            "Belum dimiliki",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "Skor %.0f".format(item.score),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        Text(
                            "Perk: ${item.perk1.name} + ${item.perk2.name} • Charge ${item.booster.chargeCostBlue} biru",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(item.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        item.targetHint?.let { hint ->
                            Text("Target: $hint", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("Keyakinan: ${item.confidenceLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        item.economyWarning?.let { warn ->
                            Text(warn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pair_close_button")
        ) { Text("Tutup") }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun PermissionsSheetContent(
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    lastError: String?,
    onRequestOverlay: () -> Unit,
    onRequestNotifications: () -> Unit,
    onFallbackManual: () -> Unit,
    onFallbackScreenshot: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Izin & Risiko Fair-Play", style = MaterialTheme.typography.headlineSmall)

        PermissionRow(
            title = "Tampil di Atas Aplikasi",
            granted = overlayGranted,
            buttonLabel = "Buka Pengaturan",
            testTag = "perm_overlay_button",
            onAction = onRequestOverlay
        )
        PermissionRow(
            title = "Notifikasi Layanan",
            granted = notificationsGranted,
            buttonLabel = "Izinkan",
            testTag = "perm_notif_button",
            onAction = onRequestNotifications
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = stringResource(R.string.fair_play_body),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }

        lastError?.let { err ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
            ) {
                Text(
                    text = "Log kendala terakhir: $err",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Atasi Kendala Cepat", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(
                    "• Panah belum muncul: buka Skor di bar melayang → nyalakan Garis ROI & tekan Deteksi Ulang.\n• Langkah kurang tepat: gunakan +/− di panel Skor untuk kunci manual sementara.\n• Layar gelap/terblokir: hindari layar pembayaran, atau pakai mode Manual / Uji Foto.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onFallbackManual, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Mode Manual")
            }
            OutlinedButton(onClick = onFallbackScreenshot, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Uji Foto")
            }
        }

        Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Tutup")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    buttonLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (granted) "Aktif" else "Belum aktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                )
            }
            if (!granted) {
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier.height(48.dp).testTag(testTag)
                ) { Text(buttonLabel) }
            }
        }
    }
}

@Composable
fun SettingsSheetContent(
    state: AdvisorUiState,
    onToggleKillSwitch: (String) -> Unit,
    onResetControlPos: () -> Unit,
    onResetAllConfirmed: () -> Unit,
    onClose: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    val ks = state.calibration.killSwitch

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Pengaturan Lanjutan", style = MaterialTheme.typography.headlineSmall)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = "Status termal: ${state.liveState.thermalLevel.label} • Budget MC: ${state.liveState.thermalLevel.timeBudgetMs} ms",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(10.dp)
            )
        }

        KillSwitchRow("Monte Carlo CRN (refill acak)", ks.enableMonteCarlo) { onToggleKillSwitch("mc") }
        KillSwitchRow("Beam 2-Ply (setup langkah berikut)", ks.enableBeam2Ply) { onToggleKillSwitch("beam") }
        KillSwitchRow("Expectimax PvP (waspada balasan)", ks.enableOpponentExpectimax) { onToggleKillSwitch("exp") }
        KillSwitchRow("Saran Waktu (TimingAdvisor)", ks.enableTimingAdvisor) { onToggleKillSwitch("timing") }
        KillSwitchRow("Kalibrasi Warna Otomatis", ks.enableOnlineCalibration) { onToggleKillSwitch("cal") }
        KillSwitchRow("Detektor Keping Special", ks.enableSpecialDetector) { onToggleKillSwitch("spec") }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        OutlinedButton(
            onClick = onResetControlPos,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_control_pos_button")
        ) {
            Text(stringResource(R.string.action_reset_control_pos))
        }

        OutlinedButton(
            onClick = { showResetConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_all_request_button")
        ) {
            Text(stringResource(R.string.action_reset_confirm))
        }

        Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Tutup")
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Reset Semua Kalibrasi?") },
            text = {
                Text(
                    "Semua posisi ROI, titik langkah, profil warna Normal/Assist, distribusi refill, dan inventaris akan dikembalikan ke bawaan.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetAllConfirmed()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.testTag("reset_all_confirm_button")
                ) { Text("Ya, Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
private fun KillSwitchRow(title: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
````

### `app/src/main/java/com/example/ui/SoloAdvisorViewModel.kt`

````kotlin
package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.engine.EvaluationResult
import com.example.engine.MoveRecommendation
import com.example.engine.PairRecommendation
import com.example.engine.PairRecommender
import com.example.engine.RecommendationEngineV2
import com.example.engine.StrategyProfileResolver
import com.example.model.BoardState
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.ColorBlindAssistOption
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.LastSetupSnapshot
import com.example.model.ModeCategoryTab
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.MutationLabVariant
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModifierCatalog
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.UserInventoryProfile
import com.example.vision.AutoBoardCalibrator
import com.example.vision.BoardSampler
import com.example.vision.ColorProfileKind
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import com.example.vision.PipReader
import com.example.vision.SampledCellInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ActiveSheet {
    NONE,
    GUIDE,
    CALIBRATION,
    MANUAL,
    PAIR,
    PERMISSIONS,
    SETTINGS
}

enum class SetupStep(val stepNumber: Int, val label: String) {
    MODE(1, "1. Mode"),
    MODIFIER(2, "2. Modifier"),
    PAIR(3, "3. Booster & Perk")
}

data class SetupWizardState(
    val currentStep: SetupStep = SetupStep.MODE,
    val selectedTab: ModeCategoryTab = ModeCategoryTab.DAILY,
    val modeSearchQuery: String = "",
    val selectedOfficialModeId: String = "pvp_standard",
    val modeConfirmed: Boolean = false,
    val modifierConfirmed: Boolean = false,
    val selectedPair: PairRecommendation? = null,
    val pairConfirmed: Boolean = false,
    val isWizardCollapsed: Boolean = false
) {
    val canStartOverlay: Boolean
        get() = modeConfirmed && modifierConfirmed && pairConfirmed && selectedPair != null
}

data class AdvisorUiState(
    val mode: GameMode = GameMode.PVP_STANDARD,
    val params: EventParameters = EventParameters(selectedOfficialModeId = "pvp_standard"),
    val setupWizard: SetupWizardState = SetupWizardState(),
    val calibration: CalibrationSnapshot = CalibrationSnapshot(),
    val liveState: LiveCaptureState = LiveCaptureState(),
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val guidePage: Int = 0,
    val modifierDrawerExpanded: Boolean = false,
    val showCalibrationGridInOverlay: Boolean = false,
    val showFairPlayDialog: Boolean = true,
    val toastMessage: String? = null,
    // Screenshot / freeze-snapshot preview state
    val previewBoard: BoardState? = null,
    val previewDetails: List<SampledCellInfo> = emptyList(),
    val previewProfile: ColorProfileKind = ColorProfileKind.NORMAL,
    val previewEvaluation: EvaluationResult? = null,
    val selectedFreezeCoord: CellCoord? = null,
    val testScreenshotBitmap: Bitmap? = null,
    val testScreenshotStatus: String? = null,
    // Manual board editor state
    val manualBoard: BoardState = defaultStarterManualBoard(),
    val manualBrushColor: PieceColor = PieceColor.BLUE,
    val manualBrushSpecial: SpecialType? = null,
    // PairRecommender state
    val pairFilterOwned: Boolean = false,
    val pairLockedBoosterId: String? = null,
    val pairResults: List<PairRecommendation> = emptyList()
)

private fun defaultStarterManualBoard(): BoardState = BoardState.fromTokens(
    rows = 7,
    cols = 7,
    tokenGrid = """
        R B G Y P O R
        G Y R B O P G
        B G B O Y R B
        O P Y G B O Y
        Y O R P G Y O
        P R O B R G P
        B Y G R O B R
    """.trimIndent(),
    palette = PieceColor.PALETTE_6
)

class SoloAdvisorViewModel(application: Application) : AndroidViewModel(application) {

    private val store = CalibrationStore(application)
    private val onlineCalibrator = OnlineCalibrator()

    private val _uiState = MutableStateFlow(AdvisorUiState())
    val uiState: StateFlow<AdvisorUiState> = _uiState.asStateFlow()

    private var evalJob: Job? = null
    private var wasServiceRunning = false

    init {
        val snap = store.load()
        onlineCalibrator.loadFrom(snap.normalPrototypes, snap.assistPrototypes)
        val savedSetup = snap.lastSetupSnapshot
        val initialEntry = savedSetup?.officialModeId?.let { OfficialModeCatalog.findById(it) }
            ?: OfficialModeCatalog.findById("pvp_standard")
            ?: OfficialModeCatalog.allModes.first()
        val initialTab = when {
            initialEntry.isSoloEvent -> ModeCategoryTab.SOLO
            initialEntry.isStudio -> ModeCategoryTab.STUDIO
            initialEntry.isSpecialFormat -> ModeCategoryTab.SPECIAL_FORMAT
            else -> ModeCategoryTab.DAILY
        }
        val savedPerks = if (savedSetup?.perk1Id != null || savedSetup?.perk2Id != null) {
            savedSetup.perk1Id to savedSetup.perk2Id
        } else null
        val initialParams = EventParameters(
            selectedOfficialModeId = initialEntry.id,
            mutationLabVariant = savedSetup?.mutationLabVariant ?: MutationLabVariant.SOLO,
            soloQuestSubModeId = savedSetup?.soloQuestSubModeId,
            activeModifiers = savedSetup?.modifiers ?: emptySet(),
            hotColor = savedSetup?.hotColor,
            energizedColors = savedSetup?.energizedColors ?: emptySet(),
            extraMoveMinMatch = savedSetup?.extraMoveMinMatch ?: 4,
            activeBoosterId = savedSetup?.boosterId,
            selectedPerkIds = savedPerks,
            shieldActive = snap.inventory.shieldActive,
            stakesMultiplier = snap.inventory.stakesMultiplier
        )
        val initStrategy = StrategyProfileResolver.resolve(initialEntry.baseEngineMode, initialParams, initialEntry)
        val initialPairs = PairRecommender.recommend(
            mode = initialEntry.baseEngineMode,
            params = initialParams,
            inventory = snap.inventory,
            filterByInventory = snap.inventory.isConfigured,
            officialMode = initialEntry,
            maxResults = 3
        )
        _uiState.update {
            it.copy(
                mode = initialEntry.baseEngineMode,
                params = initialParams,
                setupWizard = SetupWizardState(
                    currentStep = SetupStep.MODE,
                    selectedTab = initialTab,
                    selectedOfficialModeId = initialEntry.id
                ),
                calibration = snap.copy(paletteSize = initStrategy.paletteSize),
                showFairPlayDialog = !snap.fairPlayAcknowledged,
                pairFilterOwned = snap.inventory.isConfigured,
                pairResults = initialPairs
            )
        }
        syncConfigToBus(initialEntry.baseEngineMode, initialParams, snap.copy(paletteSize = initStrategy.paletteSize))

        viewModelScope.launch {
            LiveCaptureSessionBus.state.collect { live ->
                val justStopped = wasServiceRunning && !live.isServiceRunning
                wasServiceRunning = live.isServiceRunning
                _uiState.update { cur ->
                    val shouldUpdatePreview = live.lastCapturedBoard != null && cur.selectedFreezeCoord == null
                    val nextParams = if (live.isServiceRunning) live.effectiveParams else cur.params
                    val nextWizard = if (justStopped) {
                        cur.setupWizard.copy(
                            currentStep = SetupStep.MODE,
                            modeConfirmed = false,
                            modifierConfirmed = false,
                            selectedPair = null,
                            pairConfirmed = false,
                            isWizardCollapsed = false
                        )
                    } else {
                        cur.setupWizard
                    }
                    cur.copy(
                        liveState = live,
                        params = nextParams,
                        setupWizard = nextWizard,
                        previewBoard = if (shouldUpdatePreview) live.lastCapturedBoard else cur.previewBoard,
                        previewDetails = if (shouldUpdatePreview && live.lastAnalysisDetails.isNotEmpty()) live.lastAnalysisDetails else cur.previewDetails,
                        previewProfile = if (shouldUpdatePreview) live.activeProfile else cur.previewProfile,
                        previewEvaluation = if (shouldUpdatePreview && live.lastEvaluation != null) live.lastEvaluation else cur.previewEvaluation
                    )
                }
            }
        }
        viewModelScope.launch {
            LiveCaptureSessionBus.config.collect { cfg ->
                _uiState.update { cur ->
                    if (!cur.liveState.isServiceRunning) return@update cur
                    val nextCal = cur.calibration.copy(
                        roiPortrait = cfg.roi,
                        pipStrip = cfg.pipStrip,
                        boardRows = cfg.rows,
                        boardCols = cfg.cols,
                        autoTrackRoiEnabled = cfg.autoTrackRoiEnabled
                    )
                    cur.copy(mode = cfg.mode, calibration = nextCal)
                }
            }
        }
    }

    private fun syncConfigToBus(mode: GameMode, params: EventParameters, snap: CalibrationSnapshot) {
        val strategy = StrategyProfileResolver.resolve(mode, params)
        LiveCaptureSessionBus.updateConfig {
            it.copy(
                mode = mode,
                params = params,
                rows = snap.boardRows,
                cols = snap.boardCols,
                paletteSize = strategy.paletteSize,
                roi = snap.roiPortrait,
                pipStrip = snap.pipStrip,
                assistOption = snap.assistOption,
                killSwitch = snap.killSwitch,
                autoTrackRoiEnabled = snap.autoTrackRoiEnabled
            )
        }
    }

    fun openSheet(sheet: ActiveSheet) {
        if (sheet == ActiveSheet.PAIR) refreshPairRecommendations()
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun openGuide(page: Int = 0) {
        _uiState.update { it.copy(activeSheet = ActiveSheet.GUIDE, guidePage = page.coerceIn(0, 3)) }
    }

    fun setGuidePage(page: Int) {
        _uiState.update { it.copy(guidePage = page.coerceIn(0, 3)) }
    }

    fun toggleModifierDrawer() {
        _uiState.update { it.copy(modifierDrawerExpanded = !it.modifierDrawerExpanded) }
    }

    fun toggleShowCalibrationGridInOverlay() {
        val next = !_uiState.value.showCalibrationGridInOverlay
        LiveCaptureSessionBus.setShowCalibrationOverlay(next)
        _uiState.update { it.copy(showCalibrationGridInOverlay = next) }
    }

    fun resetControlBarPosition() {
        val next = store.update { it.copy(controlXFrac = 0.72f, controlYFrac = 0.14f) }
        LiveCaptureSessionBus.resetControlPosition()
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Posisi bar kontrol melayang dikembalikan ke kanan atas."
            )
        }
    }

    fun loadSampleBoardDemo() {
        val demoBoard = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B G Y P O R
                G Y B O P G B
                B G B AH:B BM:R O Y
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent(),
            palette = PieceColor.PALETTE_6
        )
        val demoParams = _uiState.value.params.copy(
            movesRemaining = 5,
            movesSource = MoveSource.SETUP,
            currentScore = 240,
            targetScore = 600
        )
        _uiState.update {
            it.copy(
                params = demoParams,
                previewBoard = demoBoard,
                previewDetails = emptyList(),
                selectedFreezeCoord = null,
                activeSheet = ActiveSheet.NONE,
                toastMessage = "Contoh papan 7×7 dimuat. Ketuk sel untuk koreksi atau baca Top 5 di bawah."
            )
        }
        syncConfigToBus(_uiState.value.mode, demoParams, _uiState.value.calibration)
        evaluateBoardAsync(demoBoard)
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun dismissFairPlayDialog() {
        val next = store.update { it.copy(fairPlayAcknowledged = true) }
        _uiState.update { it.copy(calibration = next, showFairPlayDialog = false) }
    }

    fun collapseOnboarding() {
        val next = store.update { it.copy(onboardingCollapsed = !it.onboardingCollapsed) }
        _uiState.update { it.copy(calibration = next) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // ─── Mandatory 3-Step Pre-Match Wizard Actions ───
    fun selectWizardTab(tab: ModeCategoryTab) {
        _uiState.update { it.copy(setupWizard = it.setupWizard.copy(selectedTab = tab)) }
    }

    fun setModeSearchQuery(query: String) {
        _uiState.update { it.copy(setupWizard = it.setupWizard.copy(modeSearchQuery = query)) }
    }

    fun selectOfficialMode(modeId: String) {
        val entry = OfficialModeCatalog.findById(modeId) ?: return
        val cur = _uiState.value
        val cleanedMods = entry.overlappingModifierId?.let { cur.params.activeModifiers - it }
            ?: cur.params.activeModifiers
        val baseMode = entry.baseEngineMode
        val defaultRounds = when {
            ModifierId.FIVE_ROUNDS in cleanedMods -> 5
            ModifierId.FOUR_ROUNDS in cleanedMods -> 4
            ModifierId.SPRINT in cleanedMods || ModifierId.TRICKY_TRIPLES in cleanedMods -> 3
            ModifierId.SUPER_SPRINT in cleanedMods || ModifierId.TRIPLE_SPRINT in cleanedMods -> 2
            entry.id == "win_by_rounds" || entry.id == "rounds_multiplier" -> 4
            else -> cur.params.totalRounds
        }
        val prelimParams = cur.params.copy(
            selectedOfficialModeId = entry.id,
            activeModifiers = cleanedMods,
            oxygenSeconds = if (baseMode == GameMode.COSMIC_RUSH || cur.params.soloQuestSubModeId == "cosmic_rush") cur.params.oxygenSeconds ?: 40 else null,
            playerHp = if (entry.isHpMode || ModifierId.KNOCKOUT in cleanedMods) cur.params.playerHp ?: 250 else null,
            opponentHp = if (entry.isHpMode || ModifierId.KNOCKOUT in cleanedMods) cur.params.opponentHp ?: 250 else null,
            totalRounds = defaultRounds,
            currentRound = cur.params.currentRound.coerceIn(1, defaultRounds)
        )
        val strategy = StrategyProfileResolver.resolve(baseMode, prelimParams, entry)
        val nextSnap = store.update { it.copy(paletteSize = strategy.paletteSize) }
        val nextWizard = cur.setupWizard.copy(
            selectedOfficialModeId = entry.id,
            modeConfirmed = false,
            modifierConfirmed = false,
            selectedPair = null,
            pairConfirmed = false,
            isWizardCollapsed = false
        )
        _uiState.update {
            it.copy(
                mode = baseMode,
                params = prelimParams,
                setupWizard = nextWizard,
                calibration = nextSnap
            )
        }
        syncConfigToBus(baseMode, prelimParams, nextSnap)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun setMutationLabVariant(variant: MutationLabVariant) {
        val cur = _uiState.value
        val nextParams = cur.params.copy(mutationLabVariant = variant)
        _uiState.update {
            it.copy(
                params = nextParams,
                setupWizard = it.setupWizard.copy(
                    modifierConfirmed = false,
                    selectedPair = null,
                    pairConfirmed = false
                )
            )
        }
        syncConfigToBus(cur.mode, nextParams, cur.calibration)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun setSoloQuestSubMode(subModeId: String?) {
        val cur = _uiState.value
        val nextParams = cur.params.copy(
            soloQuestSubModeId = subModeId,
            oxygenSeconds = if (subModeId == "cosmic_rush") cur.params.oxygenSeconds ?: 40 else null
        )
        _uiState.update {
            it.copy(
                params = nextParams,
                setupWizard = it.setupWizard.copy(
                    modifierConfirmed = false,
                    selectedPair = null,
                    pairConfirmed = false
                )
            )
        }
        syncConfigToBus(cur.mode, nextParams, cur.calibration)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun confirmModeStep() {
        val cur = _uiState.value
        _uiState.update {
            it.copy(
                setupWizard = it.setupWizard.copy(
                    modeConfirmed = true,
                    currentStep = SetupStep.MODIFIER,
                    isWizardCollapsed = false
                )
            )
        }
        syncConfigToBus(cur.mode, cur.params, cur.calibration)
        refreshPairRecommendations()
    }

    fun toggleWizardModifier(mod: ModifierId) {
        val cur = _uiState.value
        val entry = OfficialModeCatalog.findById(cur.setupWizard.selectedOfficialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(cur.mode)
        if (mod == entry.overlappingModifierId) {
            _uiState.update {
                it.copy(toastMessage = "${mod.displayName} sudah aktif otomatis oleh Mode ${entry.displayName}.")
            }
            return
        }
        val nextMods = OfficialModifierCatalog.applyModifierToggle(
            current = cur.params.activeModifiers,
            toggled = mod,
            overlappingModeModifier = entry.overlappingModifierId
        )
        if (nextMods == cur.params.activeModifiers && mod !in cur.params.activeModifiers) {
            _uiState.update {
                it.copy(toastMessage = "Maksimal 3 modifier tambahan aktif sekaligus.")
            }
            return
        }
        applyModifiersAndInvalidate(cur, nextMods, entry)
    }

    fun confirmNoModifiers() {
        val cur = _uiState.value
        val entry = OfficialModeCatalog.findById(cur.setupWizard.selectedOfficialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(cur.mode)
        val nextParams = cur.params.copy(
            activeModifiers = emptySet(),
            playerHp = if (entry.isHpMode) cur.params.playerHp ?: 250 else null,
            opponentHp = if (entry.isHpMode) cur.params.opponentHp ?: 250 else null
        )
        val strategy = StrategyProfileResolver.resolve(cur.mode, nextParams, entry)
        val nextSnap = store.update { it.copy(paletteSize = strategy.paletteSize) }
        _uiState.update {
            it.copy(
                params = nextParams,
                calibration = nextSnap,
                setupWizard = it.setupWizard.copy(
                    modeConfirmed = true,
                    modifierConfirmed = true,
                    currentStep = SetupStep.PAIR,
                    selectedPair = null,
                    pairConfirmed = false,
                    isWizardCollapsed = false
                )
            )
        }
        syncConfigToBus(cur.mode, nextParams, nextSnap)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun confirmModifierStep() {
        val cur = _uiState.value
        _uiState.update {
            it.copy(
                setupWizard = it.setupWizard.copy(
                    modeConfirmed = true,
                    modifierConfirmed = true,
                    currentStep = SetupStep.PAIR,
                    selectedPair = null,
                    pairConfirmed = false,
                    isWizardCollapsed = false
                )
            )
        }
        syncConfigToBus(cur.mode, cur.params, cur.calibration)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun selectWizardPair(pair: PairRecommendation) {
        val cur = _uiState.value
        val nextParams = cur.params.copy(
            activeBoosterId = pair.booster.id,
            selectedPerkIds = pair.perk1.id to pair.perk2.id
        )
        val savedSnapshot = LastSetupSnapshot(
            officialModeId = cur.setupWizard.selectedOfficialModeId,
            modifiers = nextParams.activeModifiers,
            boosterId = pair.booster.id,
            perk1Id = pair.perk1.id,
            perk2Id = pair.perk2.id,
            hotColor = nextParams.hotColor,
            energizedColors = nextParams.energizedColors,
            extraMoveMinMatch = nextParams.extraMoveMinMatch,
            mutationLabVariant = nextParams.mutationLabVariant,
            soloQuestSubModeId = nextParams.soloQuestSubModeId
        )
        val nextSnap = store.update { it.copy(lastSetupSnapshot = savedSnapshot) }
        _uiState.update {
            it.copy(
                params = nextParams,
                calibration = nextSnap,
                setupWizard = it.setupWizard.copy(
                    modeConfirmed = true,
                    modifierConfirmed = true,
                    selectedPair = pair,
                    pairConfirmed = true,
                    isWizardCollapsed = true
                ),
                toastMessage = "Setup dikonfirmasi (${pair.booster.name}). Tombol Mulai Overlay aktif."
            )
        }
        syncConfigToBus(cur.mode, nextParams, nextSnap)
        LiveCaptureSessionBus.lockWizardBaseline(cur.mode, nextParams)
        reEvaluateCurrentPreview()
    }

    fun applyLastSetupSnapshot() {
        val cur = _uiState.value
        val saved = cur.calibration.lastSetupSnapshot ?: return
        val entry = OfficialModeCatalog.findById(saved.officialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(cur.mode)
        val tab = when {
            entry.isSoloEvent -> ModeCategoryTab.SOLO
            entry.isStudio -> ModeCategoryTab.STUDIO
            entry.isSpecialFormat -> ModeCategoryTab.SPECIAL_FORMAT
            else -> ModeCategoryTab.DAILY
        }
        val cleanedMods = entry.overlappingModifierId?.let { saved.modifiers - it } ?: saved.modifiers
        val savedPerks = if (saved.perk1Id != null || saved.perk2Id != null) {
            saved.perk1Id to saved.perk2Id
        } else null
        val nextParams = cur.params.copy(
            selectedOfficialModeId = entry.id,
            mutationLabVariant = saved.mutationLabVariant,
            soloQuestSubModeId = saved.soloQuestSubModeId,
            activeModifiers = cleanedMods,
            hotColor = saved.hotColor,
            energizedColors = saved.energizedColors,
            extraMoveMinMatch = saved.extraMoveMinMatch,
            activeBoosterId = saved.boosterId,
            selectedPerkIds = savedPerks,
            oxygenSeconds = if (entry.baseEngineMode == GameMode.COSMIC_RUSH || saved.soloQuestSubModeId == "cosmic_rush") cur.params.oxygenSeconds ?: 40 else null,
            playerHp = if (entry.isHpMode || ModifierId.KNOCKOUT in cleanedMods) cur.params.playerHp ?: 250 else null,
            opponentHp = if (entry.isHpMode || ModifierId.KNOCKOUT in cleanedMods) cur.params.opponentHp ?: 250 else null
        )
        val strategy = StrategyProfileResolver.resolve(entry.baseEngineMode, nextParams, entry)
        val nextSnap = store.update { it.copy(paletteSize = strategy.paletteSize) }
        _uiState.update {
            it.copy(
                mode = entry.baseEngineMode,
                params = nextParams,
                calibration = nextSnap,
                setupWizard = SetupWizardState(
                    currentStep = SetupStep.MODE,
                    selectedTab = tab,
                    selectedOfficialModeId = entry.id,
                    modeConfirmed = false,
                    modifierConfirmed = false,
                    selectedPair = null,
                    pairConfirmed = false,
                    isWizardCollapsed = false
                ),
                toastMessage = "Setup terakhir dimuat (${entry.displayName}). Konfirmasi langkah 1–3."
            )
        }
        syncConfigToBus(entry.baseEngineMode, nextParams, nextSnap)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun jumpToWizardStep(step: SetupStep) {
        val cur = _uiState.value
        val wiz = cur.setupWizard
        val allowed = when (step) {
            SetupStep.MODE -> true
            SetupStep.MODIFIER -> wiz.modeConfirmed
            SetupStep.PAIR -> wiz.modeConfirmed && wiz.modifierConfirmed
        }
        if (!allowed) {
            _uiState.update {
                it.copy(toastMessage = "Konfirmasi langkah sebelumnya terlebih dahulu.")
            }
            return
        }
        if (step == SetupStep.PAIR) refreshPairRecommendations()
        _uiState.update {
            it.copy(
                setupWizard = wiz.copy(
                    currentStep = step,
                    isWizardCollapsed = false
                )
            )
        }
    }

    fun toggleWizardExpanded() {
        _uiState.update {
            it.copy(setupWizard = it.setupWizard.copy(isWizardCollapsed = !it.setupWizard.isWizardCollapsed))
        }
    }

    fun promptCompleteWizard() {
        val wiz = _uiState.value.setupWizard
        val targetStep = when {
            !wiz.modeConfirmed -> SetupStep.MODE
            !wiz.modifierConfirmed -> SetupStep.MODIFIER
            else -> SetupStep.PAIR
        }
        _uiState.update {
            it.copy(
                setupWizard = wiz.copy(
                    currentStep = targetStep,
                    isWizardCollapsed = false
                ),
                toastMessage = "Lengkapi Wizard Langkah ${targetStep.stepNumber} (${targetStep.label}) sebelum Mulai Overlay."
            )
        }
    }

    private fun applyModifiersAndInvalidate(
        cur: AdvisorUiState,
        nextMods: Set<ModifierId>,
        entry: com.example.model.OfficialModeEntry
    ) {
        val nextRounds = when {
            ModifierId.FIVE_ROUNDS in nextMods -> 5
            ModifierId.FOUR_ROUNDS in nextMods -> 4
            ModifierId.SPRINT in nextMods || ModifierId.TRICKY_TRIPLES in nextMods -> 3
            ModifierId.SUPER_SPRINT in nextMods || ModifierId.TRIPLE_SPRINT in nextMods -> 2
            else -> cur.params.totalRounds
        }
        val prelim = cur.params.copy(
            activeModifiers = nextMods,
            totalRounds = nextRounds,
            currentRound = cur.params.currentRound.coerceIn(1, nextRounds)
        )
        val strategy = StrategyProfileResolver.resolve(cur.mode, prelim, entry)
        val nextParams = prelim.copy(
            playerHp = if (strategy.isHpMode) prelim.playerHp ?: 250 else null,
            opponentHp = if (strategy.isHpMode) prelim.opponentHp ?: 250 else null
        )
        val nextSnap = store.update { it.copy(paletteSize = strategy.paletteSize) }
        _uiState.update {
            it.copy(
                params = nextParams,
                calibration = nextSnap,
                setupWizard = it.setupWizard.copy(
                    modifierConfirmed = false,
                    selectedPair = null,
                    pairConfirmed = false
                )
            )
        }
        syncConfigToBus(cur.mode, nextParams, nextSnap)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun selectMode(mode: GameMode) {
        selectOfficialMode(OfficialModeCatalog.defaultEntryFor(mode).id)
    }

    fun toggleModifier(mod: ModifierId) {
        toggleWizardModifier(mod)
    }

    fun toggleMutation(mutation: PermanentMutation) {
        val cur = _uiState.value
        val nextSet = if (mutation in cur.params.activeMutations) {
            cur.params.activeMutations - mutation
        } else {
            cur.params.activeMutations + mutation
        }
        val nextParams = cur.params.copy(activeMutations = nextSet)
        _uiState.update {
            it.copy(
                params = nextParams,
                setupWizard = it.setupWizard.copy(selectedPair = null, pairConfirmed = false)
            )
        }
        syncConfigToBus(cur.mode, nextParams, cur.calibration)
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun updateParams(transform: (EventParameters) -> EventParameters) {
        val cur = _uiState.value
        val nextParams = transform(cur.params)
        val strategy = StrategyProfileResolver.resolve(cur.mode, nextParams)
        val physicalChanged = nextParams.physicalModifierHash() != cur.params.physicalModifierHash()
        _uiState.update {
            it.copy(
                params = nextParams,
                setupWizard = if (physicalChanged) {
                    it.setupWizard.copy(selectedPair = null, pairConfirmed = false)
                } else {
                    it.setupWizard
                }
            )
        }
        syncConfigToBus(cur.mode, nextParams, cur.calibration.copy(paletteSize = strategy.paletteSize))
        refreshPairRecommendations()
        reEvaluateCurrentPreview()
    }

    fun setAssistOption(option: ColorBlindAssistOption) {
        val next = store.update { it.copy(assistOption = option) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
    }

    fun updateKillSwitch(transform: (KillSwitchConfig) -> KillSwitchConfig) {
        val next = store.update { it.copy(killSwitch = transform(it.killSwitch)) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        reEvaluateCurrentPreview()
    }

    fun updateRoi(roi: NormalizedRoi) {
        val clamped = roi.clamped()
        val next = store.update { it.copy(roiPortrait = clamped, autoTrackRoiEnabled = false) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        LiveCaptureSessionBus.updateState {
            it.copy(
                roi = clamped,
                roiTrackingStatus = com.example.vision.RoiTrackingStatus.MANUAL,
                roiReason = "Digeser manual (otomatis dijeda)"
            )
        }
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
    }

    fun setAutoTrackRoi(enabled: Boolean) {
        val next = store.update { it.copy(autoTrackRoiEnabled = enabled) }
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = if (enabled) "Pelacakan ROI otomatis diaktifkan" else "Pelacakan ROI otomatis dijeda (Manual)"
            )
        }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        LiveCaptureSessionBus.setAutoTrackRoi(enabled)
    }

    fun resumeAutoTrackRoi() {
        val next = store.update { it.copy(autoTrackRoiEnabled = true) }
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Reset ke pelacakan ROI otomatis — memindai ulang papan..."
            )
        }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        LiveCaptureSessionBus.requestRecalibrate()
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = true) }
    }

    fun updatePipStrip(strip: NormalizedPipStrip?) {
        val clamped = strip?.clamped()
        val next = store.update { it.copy(pipStrip = clamped) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
    }

    fun updateGridSize(rows: Int, cols: Int) {
        val r = rows.coerceIn(6, 9)
        val c = cols.coerceIn(6, 9)
        val next = store.update { it.copy(boardRows = r, boardCols = c) }
        _uiState.update { it.copy(calibration = next) }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        _uiState.value.testScreenshotBitmap?.let { runAnalysisOnBitmap(it, autoLocate = false) }
    }

    // ─── Photo Picker Screenshot Test Pipeline (no storage permission) ───
    fun loadTestScreenshot(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(testScreenshotStatus = "Memuat screenshot...") }
            val decoded = withContext(Dispatchers.IO) { decodeScaledBitmap(uri, maxWidth = 900) }
            if (decoded == null) {
                _uiState.update {
                    it.copy(
                        testScreenshotStatus = "Gagal membuka gambar",
                        toastMessage = "Gambar tidak dapat dibaca"
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(testScreenshotBitmap = decoded, selectedFreezeCoord = null) }
            runAnalysisOnBitmap(decoded, autoLocate = true)
        }
    }

    private fun decodeScaledBitmap(uri: Uri, maxWidth: Int): Bitmap? = runCatching {
        val resolver = getApplication<Application>().contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
        var sample = 1
        while (boundsOpts.outWidth / sample > maxWidth) sample *= 2
        val loadOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, loadOpts) }
    }.onFailure {
        Log.e(TAG, "Gagal decode screenshot URI", it)
    }.getOrNull()

    fun runAnalysisOnBitmap(bitmap: Bitmap, autoLocate: Boolean) {
        evalJob?.cancel()
        evalJob = viewModelScope.launch(Dispatchers.Default) {
            val cur = _uiState.value
            val w = bitmap.width
            val h = bitmap.height
            val pixels = IntArray(w * h)
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

            val strategy = StrategyProfileResolver.resolve(cur.mode, cur.params)
            val palette = PieceColor.defaultForSize(strategy.paletteSize)
            var roi = cur.calibration.roiPortrait
            var rows = cur.calibration.boardRows
            var cols = cur.calibration.boardCols
            var statusNote: String

            if (autoLocate) {
                val cal = AutoBoardCalibrator.calibrate(pixels, w, h, allowGridEstimation = true, activePalette = palette)
                if (cal.found && cal.roi != null) {
                    roi = cal.roi
                    rows = cal.estimatedRows
                    cols = cal.estimatedCols
                    statusNote = "${cal.reason} • Keyakinan ${cal.confidence}%"
                } else {
                    statusNote = "${cal.reason} (pakai ROI saat ini)"
                }
            } else {
                statusNote = "Dianalisis dengan ROI manual (${rows}×${cols})"
            }

            var strip = if (strategy.hasMoveLimit) cur.calibration.pipStrip else null
            if (autoLocate && strategy.hasMoveLimit && strip == null) {
                strip = PipReader.autoLocateStrip(pixels, w, h, roi)
            }
            val pipReading = if (strategy.hasMoveLimit) {
                strip?.let { PipReader.readStrip(pixels, w, h, it) }
            } else null

            val analysis = BoardSampler.analyzeGrid(
                argbPixels = pixels,
                imageWidth = w,
                imageHeight = h,
                roi = roi,
                rows = rows,
                cols = cols,
                activePalette = palette,
                normalPrototypes = onlineCalibrator.normalPrototypes(),
                assistPrototypes = onlineCalibrator.assistPrototypes(),
                assistOption = cur.calibration.assistOption,
                currentProfile = cur.previewProfile,
                enableSpecialDetector = cur.calibration.killSwitch.enableSpecialDetector,
                detectMushrooms = strategy.mushroomsEnabled
            )

            val nextParams = if (strategy.hasMoveLimit && pipReading != null && pipReading.confidence >= 0.65f) {
                cur.params.copy(movesRemaining = pipReading.filledCount, movesSource = MoveSource.PIPS)
            } else {
                cur.params
            }

            val refillDist = if (analysis.detectedProfile == ColorProfileKind.ASSIST) {
                cur.calibration.refillAssist
            } else {
                cur.calibration.refillNormal
            }
            val eval = RecommendationEngineV2.evaluate(
                board = analysis.board,
                mode = cur.mode,
                params = nextParams,
                killSwitch = cur.calibration.killSwitch,
                thermalLevel = cur.liveState.thermalLevel,
                refillDistribution = refillDist
            )

            val updatedCal = if (autoLocate) {
                store.update {
                    it.copy(
                        roiPortrait = roi,
                        pipStrip = if (strategy.hasMoveLimit) strip else it.pipStrip,
                        boardRows = rows,
                        boardCols = cols
                    )
                }.also { syncConfigToBus(cur.mode, nextParams, it) }
            } else {
                cur.calibration
            }

            val pipInfo = pipReading?.let { " • Titik ${it.filledCount}/${it.totalSlots}" } ?: ""
            _uiState.update {
                it.copy(
                    calibration = updatedCal,
                    params = nextParams,
                    previewBoard = analysis.board,
                    previewDetails = analysis.cellDetails,
                    previewProfile = analysis.detectedProfile,
                    previewEvaluation = eval,
                    testScreenshotStatus = "$statusNote$pipInfo • Profil: ${analysis.detectedProfile.displayName}"
                )
            }
        }
    }

    // ─── Freeze-Snapshot Cell Correction ───
    fun selectCellToCorrect(coord: CellCoord?) {
        _uiState.update { it.copy(selectedFreezeCoord = coord) }
    }

    fun applyCellCorrection(coord: CellCoord, correctedColor: PieceColor) {
        val cur = _uiState.value
        val board = cur.previewBoard ?: return
        val detail = cur.previewDetails.firstOrNull { it.coord == coord }
        val updatedBoard = board.withCell(coord.row, coord.col, CellContent.ColorPiece(correctedColor, confidence = 1f))

        var updatedCal = cur.calibration
        if (detail != null) {
            onlineCalibrator.learnFromUserCorrection(cur.previewProfile, correctedColor, detail.sampledHsv)
            updatedCal = store.update {
                it.copy(
                    normalPrototypes = onlineCalibrator.normalPrototypes(),
                    assistPrototypes = onlineCalibrator.assistPrototypes()
                )
            }
            LiveCaptureSessionBus.notifyCalibrationChanged()
        }

        _uiState.update {
            it.copy(
                calibration = updatedCal,
                previewBoard = updatedBoard,
                selectedFreezeCoord = null,
                toastMessage = "Sel ${coord.label()} dikoreksi ke ${correctedColor.displayName} & dilatih"
            )
        }
        evaluateBoardAsync(updatedBoard)
    }

    // ─── Manual Board Editor ───
    fun setManualBrushColor(color: PieceColor) {
        _uiState.update { it.copy(manualBrushColor = color, manualBrushSpecial = null) }
    }

    fun setManualBrushSpecial(special: SpecialType?) {
        _uiState.update { it.copy(manualBrushSpecial = special) }
    }

    fun paintManualCell(coord: CellCoord) {
        val cur = _uiState.value
        val content = cur.manualBrushSpecial?.let {
            CellContent.SpecialPiece(it, cur.manualBrushColor)
        } ?: CellContent.ColorPiece(cur.manualBrushColor)
        val nextBoard = cur.manualBoard.withCell(coord.row, coord.col, content)
        _uiState.update { it.copy(manualBoard = nextBoard) }
    }

    fun evaluateManualBoard() {
        val board = _uiState.value.manualBoard
        _uiState.update {
            it.copy(
                previewBoard = board,
                previewDetails = emptyList(),
                selectedFreezeCoord = null,
                activeSheet = ActiveSheet.NONE
            )
        }
        evaluateBoardAsync(board)
    }

    private fun reEvaluateCurrentPreview() {
        val board = _uiState.value.previewBoard ?: return
        evaluateBoardAsync(board)
    }

    private fun evaluateBoardAsync(board: BoardState) {
        evalJob?.cancel()
        evalJob = viewModelScope.launch(Dispatchers.Default) {
            val cur = _uiState.value
            val refillDist = if (cur.previewProfile == ColorProfileKind.ASSIST) {
                cur.calibration.refillAssist
            } else {
                cur.calibration.refillNormal
            }
            val eval = RecommendationEngineV2.evaluate(
                board = board,
                mode = cur.mode,
                params = cur.params,
                killSwitch = cur.calibration.killSwitch,
                thermalLevel = cur.liveState.thermalLevel,
                refillDistribution = refillDist
            )
            _uiState.update { it.copy(previewEvaluation = eval) }
        }
    }

    // ─── PairRecommender & Inventory ───
    fun updateInventory(transform: (UserInventoryProfile) -> UserInventoryProfile) {
        val next = store.update { cur ->
            cur.copy(inventory = transform(cur.inventory).copy(isConfigured = true))
        }
        val nextParams = _uiState.value.params.copy(
            shieldActive = next.inventory.shieldActive,
            stakesMultiplier = next.inventory.stakesMultiplier
        )
        _uiState.update { it.copy(calibration = next, params = nextParams) }
        refreshPairRecommendations()
    }

    fun setPairFilterOwned(filterOwned: Boolean) {
        _uiState.update { it.copy(pairFilterOwned = filterOwned) }
        refreshPairRecommendations()
    }

    fun setPairLockedBooster(boosterId: String?) {
        _uiState.update { it.copy(pairLockedBoosterId = boosterId) }
        refreshPairRecommendations()
    }

    fun refreshPairRecommendations() {
        val cur = _uiState.value
        val official = OfficialModeCatalog.findById(cur.setupWizard.selectedOfficialModeId)
        val results = PairRecommender.recommend(
            mode = cur.mode,
            params = cur.params,
            inventory = cur.calibration.inventory,
            filterByInventory = cur.pairFilterOwned,
            lockedBoosterId = cur.pairLockedBoosterId,
            maxResults = 3,
            officialMode = official
        )
        _uiState.update { it.copy(pairResults = results) }
    }

    // ─── Partial & Full Reset + SAF JSON Export/Import ───
    fun resetColorProfile(profile: ColorProfileKind) {
        onlineCalibrator.resetProfile(profile)
        val next = store.resetProfile(profile)
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Profil warna ${profile.displayName} direset"
            )
        }
        RecommendationEngineV2.clearCache()
        LiveCaptureSessionBus.notifyCalibrationChanged()
    }

    fun resetRoiAndPip() {
        val next = store.resetRoiAndPip()
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "ROI & titik langkah direset"
            )
        }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
    }

    fun resetAllCalibration() {
        onlineCalibrator.resetAll()
        val next = store.resetAll()
        RecommendationEngineV2.clearCache()
        _uiState.update {
            it.copy(
                calibration = next,
                toastMessage = "Semua kalibrasi dikembalikan ke bawaan"
            )
        }
        syncConfigToBus(_uiState.value.mode, _uiState.value.params, next)
        LiveCaptureSessionBus.notifyCalibrationChanged()
    }

    fun exportCalibrationToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = runCatching {
                val json = store.exportJson()
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("Output stream null")
            }.isSuccess
            _uiState.update {
                it.copy(
                    toastMessage = if (ok) "Cadangan kalibrasi JSON berhasil diekspor." else "Gagal mengekspor cadangan JSON."
                )
            }
        }
    }

    fun importCalibrationFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val imported = runCatching {
                val json = getApplication<Application>().contentResolver.openInputStream(uri)?.use { ins ->
                    ins.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Input stream null")
                store.importJson(json)
            }.getOrNull()
            if (imported != null) {
                onlineCalibrator.loadFrom(imported.normalPrototypes, imported.assistPrototypes)
                RecommendationEngineV2.clearCache()
                syncConfigToBus(_uiState.value.mode, _uiState.value.params, imported)
                LiveCaptureSessionBus.notifyCalibrationChanged()
                _uiState.update {
                    it.copy(
                        calibration = imported,
                        toastMessage = "Cadangan kalibrasi JSON berhasil dipulihkan."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(toastMessage = "File JSON tidak valid atau gagal dibaca.")
                }
            }
        }
    }

    fun releaseAllManualLocks() {
        LiveCaptureSessionBus.releaseAllLocks()
        _uiState.update { it.copy(toastMessage = "Semua kunci manual dilepas") }
    }

    override fun onCleared() {
        super.onCleared()
        evalJob?.cancel()
    }

    companion object {
        private const val TAG = "SoloAdvisorViewModel"
    }
}
````

### `app/src/main/java/com/example/ui/theme/Color.kt`

````kotlin
package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Tactical high-contrast dark palette (zero red/green status semantics).
 */
val ObsidianBg = Color(0xFF0E1116)
val TacticalSurface = Color(0xFF171C24)
val TacticalElevated = Color(0xFF212834)
val TacticalBorder = Color(0xFF2E3746)

val ElectricCyan = Color(0xFF38BDF8)
val ElectricCyanDark = Color(0xFF0284C7)
val WarmAmber = Color(0xFFFBBF24)
val VividOrange = Color(0xFFFB923C)
val ChalkWhite = Color(0xFFF1F5F9)
val MutedSlate = Color(0xFF94A3B8)
val DarkInk = Color(0xFF0E1116)
````

### `app/src/main/java/com/example/ui/theme/Theme.kt`

````kotlin
package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TacticalDarkScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DarkInk,
    primaryContainer = ElectricCyanDark,
    onPrimaryContainer = ChalkWhite,
    secondary = WarmAmber,
    onSecondary = DarkInk,
    secondaryContainer = TacticalElevated,
    onSecondaryContainer = WarmAmber,
    tertiary = VividOrange,
    onTertiary = DarkInk,
    background = ObsidianBg,
    onBackground = ChalkWhite,
    surface = TacticalSurface,
    onSurface = ChalkWhite,
    surfaceVariant = TacticalElevated,
    onSurfaceVariant = MutedSlate,
    outline = TacticalBorder,
    outlineVariant = TacticalBorder,
    error = VividOrange,
    onError = DarkInk
)

private val AdvisorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun MatchMastersAdvisorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TacticalDarkScheme,
        typography = AdvisorTypography,
        shapes = AdvisorShapes,
        content = content
    )
}
````

### `app/src/main/java/com/example/ui/theme/Type.kt`

````kotlin
package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Bold),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Medium)
)

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold)
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

val AdvisorTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = ChalkWhite
    ),
    headlineSmall = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = ChalkWhite
    ),
    titleMedium = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = ChalkWhite
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ChalkWhite
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ChalkWhite
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = MutedSlate
    ),
    labelLarge = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ChalkWhite
    ),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = ChalkWhite
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = MutedSlate
    )
)
````

### `app/src/main/java/com/example/vision/AutoBoardCalibrator.kt`

````kotlin
package com.example.vision

import com.example.model.PieceColor
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Automatic Match Masters board ROI and grid calibrator.
 *
 * Strategy 1 (Primary — High Precision): Periodic Dark-Gap Lattice Detector.
 * Match Masters boards have a razor-sharp square lattice of dark cell borders
 * separated by a uniform pitch P (e.g. ~176px on 1268x2756). Detecting this exact
 * periodic dark-line comb locks precisely onto the outer 6x6..9x9 tile boundaries,
 * completely ignoring vivid purple HUD banners ("Time Left") above and the
 * "Score legend" + perk buttons below.
 *
 * Strategy 2 (Fallback): Multi-factor tile-density band detector with 2D 3x3
 * sub-block occupancy check and snap-to-grid edge refinement.
 */
data class CalibrationResult(
    val found: Boolean,
    val roi: NormalizedRoi?,
    val estimatedRows: Int = 7,
    val estimatedCols: Int = 7,
    val confidence: Int = 0,
    val reason: String
)

object AutoBoardCalibrator {

    private data class Span(val start: Int, val end: Int) {
        val length: Int get() = (end - start).coerceAtLeast(0)
    }

    private data class ScoredCandidate(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val score: Float,
        val estRows: Int,
        val estCols: Int,
        val rejectReason: String?
    )

    private data class DarkLine(val pos: Int, val start: Int, val end: Int, val width: Int, val depth: Float)

    fun calibrate(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        allowGridEstimation: Boolean = true,
        activePalette: List<PieceColor> = PieceColor.PALETTE_6,
        excludeTopFrac: Float = 0.08f,
        excludeRect: NormalizedRoi? = null
    ): CalibrationResult {
        if (imageWidth < 120 || imageHeight < 120 || argbPixels.size < imageWidth * imageHeight) {
            return CalibrationResult(false, null, confidence = 0, reason = "Resolusi gambar terlalu kecil")
        }

        val mask = excludeRect?.takeIf { it.isValid() }?.let { r ->
            val ml = (r.left * imageWidth).toInt().coerceIn(0, imageWidth - 1)
            val mt = (r.top * imageHeight).toInt().coerceIn(0, imageHeight - 1)
            val mr = (r.right * imageWidth).toInt().coerceIn(ml, imageWidth)
            val mb = (r.bottom * imageHeight).toInt().coerceIn(mt, imageHeight)
            intArrayOf(ml, mt, mr, mb)
        }

        // Strategy 1: Exact Periodic Dark-Gap Lattice Detector (matches real Match Masters boards ±2px)
        val latticeResult = detectPeriodicLattice(
            argbPixels = argbPixels,
            w = imageWidth,
            h = imageHeight,
            excludeTopFrac = excludeTopFrac,
            mask = mask
        )
        if (latticeResult != null) {
            return latticeResult
        }

        // Strategy 2: Fallback multi-factor tile-density detector (for borderless/bright arenas)
        return detectByDensityFallback(
            argbPixels = argbPixels,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            allowGridEstimation = allowGridEstimation,
            excludeTopFrac = excludeTopFrac,
            mask = mask
        )
    }

    /**
     * Detects the exact N×M (6..9) Match Masters board using horizontal & vertical dark
     * cell-border periodicity.
     * Note: real tiles have a dark double-bezel pair at each internal boundary (e.g. +152px, +176px).
     * Merging nearby dark valleys (within 32% of expected pitch) yields crisp single grid boundaries!
     */
    private fun detectPeriodicLattice(
        argbPixels: IntArray,
        w: Int,
        h: Int,
        excludeTopFrac: Float,
        mask: IntArray?
    ): CalibrationResult? {
        val safeTopFrac = if (excludeTopFrac.isFinite()) excludeTopFrac.coerceIn(0.03f, 0.25f) else 0.08f
        val yStart = (h * safeTopFrac).toInt().coerceIn(1, h - 2)
        val yEnd = (h * 0.985f).toInt().coerceIn(yStart + 10, h - 1)
        val minDim = minOf(w, h)
        val xScanL = (w * 0.015f).toInt().coerceIn(0, w - 2)
        val xScanR = (w * 0.985f).toInt().coerceIn(xScanL + 10, w - 1)
        val xStep = maxOf(2, (xScanR - xScanL) / 96)

        fun isMasked(x: Int, y: Int): Boolean =
            mask != null && x >= mask[0] && x <= mask[2] && y >= mask[1] && y <= mask[3]

        // 1. Compute horizontal average HSV Value (brightness) profile across board-width span
        val rowV = FloatArray(h) { 1f }
        for (y in yStart until yEnd) {
            val rowOff = y * w
            var vSum = 0f
            var cnt = 0
            for (x in xScanL until xScanR step xStep) {
                if (isMasked(x, y)) continue
                val px = argbPixels[rowOff + x]
                val mx = maxOf((px shr 16) and 0xFF, maxOf((px shr 8) and 0xFF, px and 0xFF))
                vSum += mx / 255f
                cnt++
            }
            if (cnt > 0) rowV[y] = vSum / cnt
        }

        // Adaptive dark-valley threshold resilient to bright/themed arenas and dimmed screens
        val hThresh = adaptiveValleyThreshold(rowV, yStart, yEnd, fallback = 0.30f)
        val hValleysRaw = findDarkValleys(rowV, yStart, yEnd, thresh = hThresh, minWidth = 1)
        if (hValleysRaw.size < 5) return null

        // Merge double-border dark lines (like Match Masters twin cell bevels) within minMergePx
        val mergeDistY = maxOf(6, (minDim * 0.042f).toInt())
        val hLines = mergeNearbyLines(hValleysRaw, mergeDistY)
        if (hLines.size < 6) return null

        // 2. Search for the strongest uniformly-spaced horizontal line chain (N = 6..9 rows => N+1 borders)
        var bestLattice: CalibrationResult? = null
        var bestTotalScore = 0f

        for (i in 0 until hLines.size - 3) {
            for (j in (i + 1) until minOf(hLines.size, i + 4)) {
                val pitch = (hLines[j].pos - hLines[i].pos).toFloat()
                // A cell pitch in portrait/landscape fits 6..9 columns across ~minDim
                if (pitch < minDim * 0.075f || pitch > minDim * 0.22f) continue

                val chainY = mutableListOf(hLines[i], hLines[j])
                var lastY = hLines[j].pos
                for (k in (j + 1) until hLines.size) {
                    val gap = hLines[k].pos - lastY
                    if (abs(gap - pitch) <= pitch * 0.16f) {
                        chainY += hLines[k]
                        lastY = hLines[k].pos
                    } else if (gap > pitch * 1.18f) {
                        break
                    }
                }
                val rows = chainY.size - 1
                if (rows !in 6..9) continue

                val bTop = if (chainY.first().width > pitch * 0.25f) {
                    minOf(chainY.first().end, (chainY.first().pos + pitch * 0.35f).roundToInt())
                } else chainY.first().pos
                val bBot = if (chainY.last().width > pitch * 0.25f) {
                    maxOf(chainY.last().start, (chainY.last().pos - pitch * 0.35f).roundToInt())
                } else chainY.last().pos
                val boardH = (bBot - bTop).toFloat()
                if (boardH < minDim * 0.55f || boardH > h * 0.90f) continue

                // 3. Measure vertical brightness profile STRICTLY inside [bTop, bBot] (ignores ALL HUD above & below!)
                val colV = FloatArray(w) { 1f }
                val yStep = maxOf(2, (bBot - bTop) / 80)
                val maxYSamples = maxOf(1, (bBot - bTop + yStep - 1) / yStep)
                val minValidYSamples = maxOf(4, maxYSamples / 3)
                for (x in 0 until w) {
                    var vSum = 0f
                    var cnt = 0
                    for (y in bTop until bBot step yStep) {
                        if (isMasked(x, y)) continue
                        val px = argbPixels[y * w + x]
                        val mx = maxOf((px shr 16) and 0xFF, maxOf((px shr 8) and 0xFF, px and 0xFF))
                        vSum += mx / 255f
                        cnt++
                    }
                    if (cnt >= minValidYSamples) colV[x] = vSum / cnt
                }

                val vThresh = adaptiveValleyThreshold(colV, 0, w, fallback = 0.30f)
                val vValleysRaw = findDarkValleys(colV, 0, w, thresh = vThresh, minWidth = 1)
                val mergeDistX = maxOf(6, (pitch * 0.34f).toInt())
                // Also expose inner edge positions of wide outer margins as virtual border candidates
                val vLinesRaw = mergeNearbyLines(vValleysRaw, mergeDistX).toMutableList()
                val firstWide = vLinesRaw.firstOrNull()
                if (firstWide != null && firstWide.start <= 4 && firstWide.end < w * 0.25f) {
                    vLinesRaw[0] = firstWide.copy(pos = firstWide.end)
                }
                val lastWide = vLinesRaw.lastOrNull()
                if (lastWide != null && lastWide.end >= w - 4 && lastWide.start > w * 0.75f) {
                    vLinesRaw[vLinesRaw.lastIndex] = lastWide.copy(pos = lastWide.start)
                }
                if (vLinesRaw.size < 6) continue

                // Find best uniformly-spaced vertical border chain matching ~pitch and preferring square cells
                val bestXChain = findBestXChain(vLinesRaw, pitch, minDim, w, targetRows = rows) ?: continue
                val cols = bestXChain.size - 1
                val bLeft = bestXChain.first().pos
                val bRight = bestXChain.last().pos
                val boardW = (bRight - bLeft).toFloat()
                val aspect = boardW / boardH.coerceAtLeast(1f)
                if (aspect < 0.74f || aspect > 1.32f) continue
                val cellAspect = (boardW / cols) / (boardH / rows).coerceAtLeast(1f)
                if (cellAspect < 0.78f || cellAspect > 1.25f) continue

                // Validate internal color diversity + 2D occupancy inside [bLeft..bRight, bTop..bBot]
                val scored = scoreCandidate(
                    argbPixels = argbPixels,
                    imageWidth = w,
                    imageHeight = h,
                    left = bLeft,
                    top = bTop,
                    right = bRight,
                    bottom = bBot,
                    allowGridEstimation = false,
                    mask = mask
                )
                if (scored.rejectReason != null || scored.score < 0.38f) continue

                // Periodicity regularity bonus for both axes + coverage so a sub-grid never beats the full lattice
                val yReg = computeLineRegularity(chainY, pitch)
                val xReg = computeLineRegularity(bestXChain, boardW / cols)
                val aspectBonus = (1f - abs(cellAspect - 1f) / 0.20f).coerceIn(0f, 1f)
                val spanCoverage = ((boardW / minDim).coerceIn(0f, 1f) + (boardH / minDim).coerceIn(0f, 1f)) * 0.5f
                val countBonus = when {
                    rows == cols && rows == 7 -> 1.0f
                    rows == cols -> 0.88f + (rows / 9f) * 0.10f
                    else -> 0.72f
                }
                val totalScore = (
                    (yReg + xReg) * 0.18f +
                        scored.score * 0.28f +
                        aspectBonus * 0.10f +
                        spanCoverage * 0.16f +
                        countBonus * 0.10f
                    ).coerceIn(0f, 0.99f)

                if (totalScore > bestTotalScore) {
                    bestTotalScore = totalScore
                    val roi = NormalizedRoi(
                        left = bLeft.toFloat() / w,
                        top = bTop.toFloat() / h,
                        right = bRight.toFloat() / w,
                        bottom = bBot.toFloat() / h
                    ).clamped()
                    val conf = (totalScore * 100f).roundToInt().coerceIn(60, 99)
                    bestLattice = CalibrationResult(
                        found = true,
                        roi = roi,
                        estimatedRows = rows,
                        estimatedCols = cols,
                        confidence = conf,
                        reason = "Papan terdeteksi (${rows}×${cols})"
                    )
                }
            }
        }

        return bestLattice
    }

    private fun adaptiveValleyThreshold(profile: FloatArray, from: Int, to: Int, fallback: Float): Float {
        val safeFrom = from.coerceIn(0, profile.size)
        val safeTo = to.coerceIn(safeFrom, profile.size)
        if (safeTo - safeFrom < 12) return fallback
        val sample = ArrayList<Float>((safeTo - safeFrom) / 2 + 1)
        val step = maxOf(1, (safeTo - safeFrom) / 120)
        for (i in safeFrom until safeTo step step) {
            val v = profile[i]
            if (v.isFinite()) sample += v
        }
        if (sample.size < 8) return fallback
        sample.sort()
        val median = sample[sample.size / 2]
        // Match Masters dark twin-borders sit near ~45-60% of median board brightness
        return (median * 0.58f).coerceIn(0.20f, 0.48f)
    }

    private fun findBestXChain(
        vLines: List<DarkLine>,
        targetPitch: Float,
        minDim: Int,
        w: Int,
        targetRows: Int
    ): List<DarkLine>? {
        var best: List<DarkLine>? = null
        var bestScore = -1f
        for (i in 0 until vLines.size - 3) {
            for (j in (i + 1) until minOf(vLines.size, i + 4)) {
                val p = (vLines[j].pos - vLines[i].pos).toFloat()
                if (abs(p - targetPitch) > targetPitch * 0.18f) continue
                val chain = mutableListOf(vLines[i], vLines[j])
                var lastX = vLines[j].pos
                for (k in (j + 1) until vLines.size) {
                    val gap = vLines[k].pos - lastX
                    if (abs(gap - p) <= p * 0.16f) {
                        chain += vLines[k]
                        lastX = vLines[k].pos
                    } else if (gap > p * 1.18f) {
                        break
                    }
                }
                val cols = chain.size - 1
                if (cols !in 6..9) continue
                val span = (chain.last().pos - chain.first().pos).toFloat()
                if (span < minDim * 0.55f || span > w * 0.99f) continue
                val meanPitch = span / cols
                val reg = computeLineRegularity(chain, meanPitch)
                val cx = (chain.first().pos + chain.last().pos) * 0.5f / w.coerceAtLeast(1)
                val center = (1f - abs(cx - 0.5f) / 0.35f).coerceIn(0.4f, 1f)
                val squareBonus = if (cols == targetRows) 0.18f else if (abs(cols - targetRows) == 1) 0.04f else 0f
                val sc = reg * 0.46f + (cols / 9f) * 0.22f + center * 0.14f + squareBonus
                if (sc > bestScore) {
                    bestScore = sc
                    best = chain
                }
            }
        }
        return best
    }

    private fun findDarkValleys(profile: FloatArray, from: Int, to: Int, thresh: Float, minWidth: Int): List<DarkLine> {
        val out = ArrayList<DarkLine>()
        var inV = false
        var s = 0
        var minV = 1f
        var minFirst = 0
        var minLast = 0
        val safeFrom = from.coerceIn(0, profile.size)
        val safeTo = to.coerceIn(safeFrom, profile.size)
        for (i in safeFrom until safeTo) {
            val v = profile[i]
            if (v.isFinite() && v <= thresh) {
                if (!inV) {
                    inV = true
                    s = i
                    minV = v
                    minFirst = i
                    minLast = i
                } else if (v < minV - 1e-4f) {
                    minV = v
                    minFirst = i
                    minLast = i
                } else if (abs(v - minV) <= 1e-4f) {
                    minLast = i
                }
            } else if (inV) {
                val width = i - s
                if (width >= minWidth) {
                    val centerPos = (minFirst + minLast) / 2
                    out += DarkLine(pos = centerPos, start = s, end = i, width = width, depth = (thresh - minV).coerceAtLeast(0f))
                }
                inV = false
            }
        }
        if (inV) {
            val width = safeTo - s
            if (width >= minWidth) {
                val centerPos = (minFirst + minLast) / 2
                out += DarkLine(pos = centerPos, start = s, end = safeTo, width = width, depth = (thresh - minV).coerceAtLeast(0f))
            }
        }
        return out
    }

    /**
     * Merges twin dark border lines belonging to the same cell gap (average position weighted by depth).
     */
    private fun mergeNearbyLines(lines: List<DarkLine>, maxDistPx: Int): List<DarkLine> {
        if (lines.isEmpty()) return emptyList()
        val out = ArrayList<DarkLine>()
        var group = mutableListOf(lines[0])
        for (i in 1 until lines.size) {
            val cur = lines[i]
            if (cur.pos - group.last().pos <= maxDistPx) {
                group += cur
            } else {
                out += mergeGroup(group)
                group = mutableListOf(cur)
            }
        }
        out += mergeGroup(group)
        return out
    }

    private fun mergeGroup(group: List<DarkLine>): DarkLine {
        if (group.size == 1) return group[0]
        var wPos = 0f
        var wSum = 0f
        var maxDepth = 0f
        for (g in group) {
            val wt = g.depth + 0.05f
            wPos += g.pos * wt
            wSum += wt
            if (g.depth > maxDepth) maxDepth = g.depth
        }
        return DarkLine(
            pos = (wPos / wSum.coerceAtLeast(0.01f)).roundToInt(),
            start = group.first().start,
            end = group.last().end,
            width = group.last().end - group.first().start,
            depth = maxDepth
        )
    }

    private fun computeLineRegularity(lines: List<DarkLine>, expectedPitch: Float): Float {
        if (lines.size < 3 || expectedPitch <= 1f) return 0.5f
        var errSum = 0f
        for (i in 1 until lines.size) {
            val d = (lines[i].pos - lines[i - 1].pos).toFloat()
            errSum += abs(d - expectedPitch) / expectedPitch
        }
        val meanErr = errSum / (lines.size - 1)
        return (1f - meanErr * 2.4f).coerceIn(0f, 1f)
    }

    private fun detectByDensityFallback(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        allowGridEstimation: Boolean,
        excludeTopFrac: Float,
        mask: IntArray?
    ): CalibrationResult {
        val minDim = minOf(imageWidth, imageHeight)
        val safeTopFrac = if (excludeTopFrac.isFinite()) excludeTopFrac.coerceIn(0.03f, 0.25f) else 0.08f
        val startY = (imageHeight * safeTopFrac).toInt().coerceIn(1, imageHeight - 2)
        val endY = (imageHeight * 0.96f).toInt().coerceIn(startY + 1, imageHeight - 1)
        val step = maxOf(2, minDim / 150)

        fun isMasked(x: Int, y: Int): Boolean =
            mask != null && x >= mask[0] && x <= mask[2] && y >= mask[1] && y <= mask[3]

        val rowScores = FloatArray(imageHeight)
        val rowHasData = BooleanArray(imageHeight)
        var globalLumaSum = 0f
        var globalSampleCount = 0

        for (y in startY until endY step step) {
            val rowOff = y * imageWidth
            var tileCount = 0
            var sampleCount = 0
            var prevLuma = -1f
            for (x in step until (imageWidth - step) step step) {
                if (isMasked(x, y)) {
                    prevLuma = -1f
                    continue
                }
                val px = argbPixels[rowOff + x]
                val luma = pixelLuma(px)
                val edge = if (prevLuma >= 0f) abs(luma - prevLuma) else 0f
                prevLuma = luma
                globalLumaSum += luma
                globalSampleCount++
                sampleCount++
                if (isTileLikePixel(px, edge)) tileCount++
            }
            if (sampleCount > 0) {
                rowScores[y] = tileCount.toFloat() / sampleCount
                rowHasData[y] = true
            }
        }

        val avgGlobalLuma = if (globalSampleCount > 0) globalLumaSum / globalSampleCount else 0f
        if (avgGlobalLuma < 0.04f) {
            return CalibrationResult(false, null, confidence = 0, reason = "Layar gelap / kosong")
        }

        var lastVal = 0f
        for (y in startY until endY) {
            if (rowHasData[y]) lastVal = rowScores[y] else rowScores[y] = lastVal
        }

        val maxGapRows = maxOf(step * 4, (minDim * 0.048f).toInt())
        val minBandHeight = (minDim * 0.36f).toInt()
        val bands = findContiguousSpans(rowScores, startY, endY, 0.23f, maxGapRows, minBandHeight)
        if (bands.isEmpty()) {
            return CalibrationResult(false, null, confidence = 0, reason = "Menunggu papan terbuka")
        }

        var bestCandidate: ScoredCandidate? = null
        var lastRejectReason = "Area papan belum sesuai"
        for (band in bands.sortedByDescending { it.length }.take(4)) {
            val colScores = FloatArray(imageWidth)
            val colHasData = BooleanArray(imageWidth)
            val bandStepY = maxOf(step, band.length / 64)
            for (x in step until (imageWidth - step) step step) {
                var tileCount = 0
                var sampleCount = 0
                var prevLuma = -1f
                for (y in band.start until band.end step bandStepY) {
                    if (isMasked(x, y)) {
                        prevLuma = -1f
                        continue
                    }
                    val px = argbPixels[y * imageWidth + x]
                    val luma = pixelLuma(px)
                    val edge = if (prevLuma >= 0f) abs(luma - prevLuma) else 0f
                    prevLuma = luma
                    sampleCount++
                    if (isTileLikePixel(px, edge)) tileCount++
                }
                if (sampleCount > 0) {
                    colScores[x] = tileCount.toFloat() / sampleCount
                    colHasData[x] = true
                }
            }
            var lastColVal = 0f
            for (x in 0 until imageWidth) {
                if (colHasData[x]) lastColVal = colScores[x] else colScores[x] = lastColVal
            }

            val maxGapCols = maxOf(step * 4, (minDim * 0.048f).toInt())
            val minSpanWidth = (minDim * 0.36f).toInt()
            val colThreshold = maxOf(0.22f, (colScores.maxOrNull() ?: 0f) * 0.32f)
            val hSpans = findContiguousSpans(colScores, 0, imageWidth, colThreshold, maxGapCols, minSpanWidth)

            for (hSpan in hSpans.sortedByDescending { it.length }.take(3)) {
                val refined = refineEdgesSnapToGrid(argbPixels, imageWidth, imageHeight, hSpan.start, band.start, hSpan.end, band.end, mask)
                val scored = scoreCandidate(argbPixels, imageWidth, imageHeight, refined[0], refined[1], refined[2], refined[3], allowGridEstimation, mask)
                if (scored.rejectReason != null) lastRejectReason = scored.rejectReason
                if (bestCandidate == null || scored.score > bestCandidate.score) bestCandidate = scored
            }
        }

        val winner = bestCandidate
        if (winner == null || winner.score < 0.48f || winner.rejectReason != null) {
            return CalibrationResult(false, null, confidence = ((winner?.score ?: 0f) * 100f).roundToInt().coerceIn(0, 99), reason = winner?.rejectReason ?: lastRejectReason)
        }

        return CalibrationResult(
            found = true,
            roi = NormalizedRoi(
                left = winner.left.toFloat() / imageWidth,
                top = winner.top.toFloat() / imageHeight,
                right = winner.right.toFloat() / imageWidth,
                bottom = winner.bottom.toFloat() / imageHeight
            ).clamped(),
            estimatedRows = winner.estRows,
            estimatedCols = winner.estCols,
            confidence = (winner.score * 100f).roundToInt().coerceIn(50, 99),
            reason = "Papan terdeteksi (${winner.estRows}×${winner.estCols})"
        )
    }

    private fun isTileLikePixel(argb: Int, neighborEdge: Float): Boolean {
        val hsv = HsvClassifier.rgbToHsv(argb)
        if (hsv.s > 0.30f && hsv.v > 0.28f) return true
        if (hsv.s > 0.20f && hsv.v > 0.42f && neighborEdge > 0.08f) return true
        if (hsv.v > 0.78f && hsv.s < 0.20f && neighborEdge > 0.14f) return true
        return false
    }

    private fun pixelLuma(argb: Int): Float {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return (r * 0.299f + g * 0.587f + b * 0.114f) / 255f
    }

    private fun findContiguousSpans(
        values: FloatArray,
        from: Int,
        to: Int,
        threshold: Float,
        maxGap: Int,
        minLength: Int
    ): List<Span> {
        val out = ArrayList<Span>()
        val safeFrom = from.coerceIn(0, values.size)
        val safeTo = to.coerceIn(safeFrom, values.size)
        var start = -1
        var lastActive = -1
        for (i in safeFrom until safeTo) {
            val active = values[i].isFinite() && values[i] >= threshold
            if (active) {
                if (start == -1) start = i
                lastActive = i
            } else if (start != -1 && (i - lastActive) > maxGap) {
                if (lastActive - start >= minLength) out += Span(start, lastActive)
                start = -1
                lastActive = -1
            }
        }
        if (start != -1 && lastActive - start >= minLength) out += Span(start, lastActive)
        return out
    }

    private fun refineEdgesSnapToGrid(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        rawLeft: Int,
        rawTop: Int,
        rawRight: Int,
        rawBottom: Int,
        mask: IntArray?
    ): IntArray {
        val l0 = rawLeft.coerceIn(0, imageWidth - 2)
        val t0 = rawTop.coerceIn(0, imageHeight - 2)
        val r0 = rawRight.coerceIn(l0 + 1, imageWidth - 1)
        val b0 = rawBottom.coerceIn(t0 + 1, imageHeight - 1)
        val w = r0 - l0
        val h = b0 - t0
        if (w < 40 || h < 40) return intArrayOf(l0, t0, r0, b0)

        fun masked(x: Int, y: Int): Boolean =
            mask != null && x >= mask[0] && x <= mask[2] && y >= mask[1] && y <= mask[3]

        val trimX = (w * 0.06f).toInt().coerceAtLeast(2)
        val trimY = (h * 0.06f).toInt().coerceAtLeast(2)
        val stepX = maxOf(2, w / 28)
        val stepY = maxOf(2, h / 28)

        fun colTileDensity(x: Int): Float {
            var tile = 0; var total = 0
            for (y in t0 until b0 step stepY) {
                if (masked(x, y)) continue
                total++
                if (isTileLikePixel(argbPixels[y * imageWidth + x], 0.12f)) tile++
            }
            return if (total > 0) tile.toFloat() / total else 0.5f
        }

        fun rowTileDensity(y: Int): Float {
            var tile = 0; var total = 0
            val off = y * imageWidth
            for (x in l0 until r0 step stepX) {
                if (masked(x, y)) continue
                total++
                if (isTileLikePixel(argbPixels[off + x], 0.12f)) tile++
            }
            return if (total > 0) tile.toFloat() / total else 0.5f
        }

        var l = l0
        while (l < l0 + trimX && colTileDensity(l) < 0.24f) l++
        var r = r0
        while (r > r0 - trimX && colTileDensity(r) < 0.24f) r--
        var t = t0
        while (t < t0 + trimY && rowTileDensity(t) < 0.24f) t++
        var b = b0
        while (b > b0 - trimY && rowTileDensity(b) < 0.24f) b--

        return if (r - l < w * 0.7f || b - t < h * 0.7f) intArrayOf(l0, t0, r0, b0) else intArrayOf(l, t, r, b)
    }

    private fun scoreCandidate(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        allowGridEstimation: Boolean,
        mask: IntArray?
    ): ScoredCandidate {
        val w = (right - left).toFloat()
        val h = (bottom - top).toFloat()
        val minDim = minOf(imageWidth, imageHeight).toFloat()
        if (w < minDim * 0.36f || h < minDim * 0.36f) {
            return ScoredCandidate(left, top, right, bottom, 0f, 7, 7, "Area papan terlalu kecil")
        }

        val aspect = w / h.coerceAtLeast(1f)
        if (aspect < 0.68f || aspect > 1.42f) {
            return ScoredCandidate(left, top, right, bottom, 0.1f, 7, 7, "Rasio bukan persegi (kemungkinan banner/lobi)")
        }

        fun masked(x: Int, y: Int): Boolean =
            mask != null && x >= mask[0] && x <= mask[2] && y >= mask[1] && y <= mask[3]

        val subTileCount = IntArray(9)
        val subTotalCount = IntArray(9)
        val hueBins = IntArray(12)
        var vividTotal = 0
        var whiteEdgeTotal = 0
        var totalSamples = 0
        val sx = maxOf(2, (right - left) / 36)
        val sy = maxOf(2, (bottom - top) / 36)

        for (y in top until bottom step sy) {
            val rowOff = y * imageWidth
            val br = (((y - top) * 3) / (bottom - top).coerceAtLeast(1)).coerceIn(0, 2)
            var prevLuma = -1f
            for (x in left until right step sx) {
                if (masked(x, y)) {
                    prevLuma = -1f
                    continue
                }
                val px = argbPixels[rowOff + x]
                val luma = pixelLuma(px)
                val edge = if (prevLuma >= 0f) abs(luma - prevLuma) else 0f
                prevLuma = luma
                val bc = (((x - left) * 3) / (right - left).coerceAtLeast(1)).coerceIn(0, 2)
                val bIdx = br * 3 + bc
                subTotalCount[bIdx]++
                totalSamples++
                val hsv = HsvClassifier.rgbToHsv(px)
                if (hsv.s > 0.30f && hsv.v > 0.28f) {
                    subTileCount[bIdx]++
                    vividTotal++
                    hueBins[(hsv.h / 30f).toInt().coerceIn(0, 11)]++
                } else if (hsv.v > 0.78f && hsv.s < 0.20f && edge > 0.14f) {
                    subTileCount[bIdx]++
                    whiteEdgeTotal++
                }
            }
        }

        if (totalSamples < 16) return ScoredCandidate(left, top, right, bottom, 0f, 7, 7, "Sampel area papan kurang")

        val distinctHues = hueBins.count { it >= maxOf(3, vividTotal / 36) }
        if (distinctHues < 3) {
            return ScoredCandidate(left, top, right, bottom, 0.15f, 7, 7, "Warna belum cukup beragam (masih di lobi)")
        }

        var filledBlocks = 0
        var measurableBlocks = 0
        for (i in 0 until 9) {
            if (subTotalCount[i] >= 3) {
                measurableBlocks++
                if (subTileCount[i].toFloat() / subTotalCount[i] >= 0.20f) filledBlocks++
            }
        }
        val occupancyRatio = if (measurableBlocks > 0) filledBlocks.toFloat() / measurableBlocks else 0f
        if (occupancyRatio < 0.72f) {
            return ScoredCandidate(left, top, right, bottom, 0.22f, 7, 7, "Pola kisi 2D belum penuh (dialog/banner)")
        }

        val aspectScore = (1f - abs(aspect - 1f) / 0.42f).coerceIn(0f, 1f)
        val cx = (left + right) * 0.5f / imageWidth.coerceAtLeast(1)
        val centerScore = (1f - abs(cx - 0.5f) / 0.40f).coerceIn(0.35f, 1f)
        val areaFrac = (w * h) / (imageWidth.toFloat() * imageHeight.toFloat()).coerceAtLeast(1f)
        val sizeScore = ((areaFrac - 0.14f) / 0.40f).coerceIn(0.25f, 1f)
        val densityScore = ((vividTotal + whiteEdgeTotal).toFloat() / totalSamples / 0.65f).coerceIn(0f, 1f)
        val hueScore = (distinctHues / 6f).coerceIn(0.3f, 1f)

        val (estCols, colRegScore) = if (allowGridEstimation) {
            estimateGridLines(argbPixels, imageWidth, left, right, top, bottom, horizontal = true)
        } else 7 to 0.65f
        val (estRows, rowRegScore) = if (allowGridEstimation) {
            estimateGridLines(argbPixels, imageWidth, left, right, top, bottom, horizontal = false)
        } else 7 to 0.65f
        val gridScore = (colRegScore + rowRegScore) * 0.5f

        val finalScore = (
            aspectScore * 0.24f +
                occupancyRatio * 0.20f +
                densityScore * 0.18f +
                hueScore * 0.14f +
                gridScore * 0.12f +
                centerScore * 0.06f +
                sizeScore * 0.06f
            ).coerceIn(0f, 1f)

        return ScoredCandidate(left, top, right, bottom, finalScore, estRows, estCols, null)
    }

    private fun estimateGridLines(
        argbPixels: IntArray,
        imageWidth: Int,
        left: Int,
        right: Int,
        top: Int,
        bottom: Int,
        horizontal: Boolean
    ): Pair<Int, Float> {
        val span = if (horizontal) right - left else bottom - top
        val crossStart = if (horizontal) top else left
        val crossEnd = if (horizontal) bottom else right
        if (span < 70 || crossEnd <= crossStart) return 7 to 0.45f

        val profile = FloatArray(span)
        val crossStep = maxOf(2, (crossEnd - crossStart) / 24)
        for (i in 0 until span) {
            var lumaSum = 0f; var cnt = 0
            for (c in crossStart until crossEnd step crossStep) {
                val x = if (horizontal) left + i else c
                val y = if (horizontal) c else top + i
                lumaSum += pixelLuma(argbPixels[y * imageWidth + x])
                cnt++
            }
            profile[i] = if (cnt > 0) lumaSum / cnt else 1f
        }

        val avg = profile.average().toFloat()
        if (!avg.isFinite() || avg <= 0.01f) return 7 to 0.4f

        val rawValleys = findDarkValleys(profile, span / 14, span - span / 14, avg * 0.72f, 1)
        val merged = mergeNearbyLines(rawValleys, maxOf(4, span / 18))
        val cells = merged.size + 1
        if (cells !in 6..9) return 7 to 0.42f
        return cells to computeLineRegularity(merged, span.toFloat() / cells)
    }

    fun isRoughlyConsistent(a: NormalizedRoi, b: NormalizedRoi, tol: Float = 0.045f): Boolean =
        abs(a.left - b.left) <= tol &&
            abs(a.top - b.top) <= tol &&
            abs(a.right - b.right) <= tol &&
            abs(a.bottom - b.bottom) <= tol
}
````

### `app/src/main/java/com/example/vision/BoardSampler.kt`

````kotlin
package com.example.vision

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.ColorBlindAssistOption
import com.example.model.PieceColor
import kotlin.math.hypot

/**
 * Normalized board Region Of Interest (0f..1f).
 */
data class NormalizedRoi(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = if (right.isFinite() && left.isFinite()) (right - left).coerceAtLeast(0.05f) else 0.5f
    val height: Float get() = if (bottom.isFinite() && top.isFinite()) (bottom - top).coerceAtLeast(0.05f) else 0.5f
    val centerX: Float get() = (left + right) * 0.5f
    val centerY: Float get() = (top + bottom) * 0.5f

    fun isValid(): Boolean =
        left.isFinite() && top.isFinite() && right.isFinite() && bottom.isFinite() &&
            left in 0f..1f && top in 0f..1f && right in 0f..1f && bottom in 0f..1f &&
            (right - left) >= 0.10f && (bottom - top) >= 0.10f

    fun clamped(): NormalizedRoi {
        val sl = if (left.isFinite()) left else DEFAULT_PORTRAIT.left
        val st = if (top.isFinite()) top else DEFAULT_PORTRAIT.top
        val sr = if (right.isFinite()) right else DEFAULT_PORTRAIT.right
        val sb = if (bottom.isFinite()) bottom else DEFAULT_PORTRAIT.bottom
        val minL = minOf(sl, sr)
        val maxR = maxOf(sl, sr)
        val minT = minOf(st, sb)
        val maxB = maxOf(st, sb)
        val l = minL.coerceIn(0f, 0.85f)
        val t = minT.coerceIn(0f, 0.85f)
        val r = maxR.coerceIn(l + 0.15f, 1f)
        val b = maxB.coerceIn(t + 0.15f, 1f)
        return NormalizedRoi(l, t, r, b)
    }

    fun shifted(dx: Float, dy: Float): NormalizedRoi {
        val safe = clamped()
        val sdx = if (dx.isFinite()) dx else 0f
        val sdy = if (dy.isFinite()) dy else 0f
        val w = safe.width.coerceAtMost(1f)
        val h = safe.height.coerceAtMost(1f)
        val nl = (safe.left + sdx).coerceIn(0f, (1f - w).coerceAtLeast(0f))
        val nt = (safe.top + sdy).coerceIn(0f, (1f - h).coerceAtLeast(0f))
        return NormalizedRoi(nl, nt, nl + w, nt + h).clamped()
    }

    fun maxEdgeDelta(other: NormalizedRoi): Float = maxOf(
        kotlin.math.abs(left - other.left),
        kotlin.math.abs(top - other.top),
        kotlin.math.abs(right - other.right),
        kotlin.math.abs(bottom - other.bottom)
    )

    fun lerpTo(target: NormalizedRoi, alpha: Float): NormalizedRoi {
        val a = alpha.coerceIn(0f, 1f)
        return NormalizedRoi(
            left = left + (target.left - left) * a,
            top = top + (target.top - top) * a,
            right = right + (target.right - right) * a,
            bottom = bottom + (target.bottom - bottom) * a
        ).clamped()
    }

    companion object {
        val DEFAULT_PORTRAIT = NormalizedRoi(0.04f, 0.25f, 0.96f, 0.77f)
    }
}

data class SampledCellInfo(
    val coord: CellCoord,
    val content: CellContent,
    val confidence: Float,
    val sampledHsv: HsvColor,
    val secondMargin: Float = 0f
)

data class BoardAnalysisResult(
    val board: BoardState,
    val cellDetails: List<SampledCellInfo>,
    val detectedProfile: ColorProfileKind,
    val profileMargin: Float
)

object BoardSampler {

    fun analyzeGrid(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        roi: NormalizedRoi,
        rows: Int,
        cols: Int,
        activePalette: List<PieceColor>,
        normalPrototypes: Map<PieceColor, HsvColor>,
        assistPrototypes: Map<PieceColor, HsvColor>,
        assistOption: ColorBlindAssistOption,
        currentProfile: ColorProfileKind,
        confidenceThreshold: Float = 0.65f,
        enableSpecialDetector: Boolean = true,
        detectMushrooms: Boolean = false
    ): BoardAnalysisResult {
        val roiL = (roi.left * imageWidth).toInt().coerceIn(0, imageWidth - 1)
        val roiT = (roi.top * imageHeight).toInt().coerceIn(0, imageHeight - 1)
        val roiR = (roi.right * imageWidth).toInt().coerceIn(roiL + 1, imageWidth)
        val roiB = (roi.bottom * imageHeight).toInt().coerceIn(roiT + 1, imageHeight)

        val cellW = (roiR - roiL).toFloat() / cols
        val cellH = (roiB - roiT).toFloat() / rows

        // 1. Sample outer ring (radius 0.45..0.82) + center patch fallback per cell
        val ringHsvList = ArrayList<HsvColor>(rows * cols)
        val patchHsvList = ArrayList<HsvColor>(rows * cols)
        val borderLumaSamples = ArrayList<Float>()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cLeft = (roiL + c * cellW).toInt()
                val cTop = (roiT + r * cellH).toInt()
                val cw = cellW.toInt().coerceAtLeast(4)
                val ch = cellH.toInt().coerceAtLeast(4)
                val cx = cLeft + cw / 2f
                val cy = cTop + ch / 2f
                val half = minOf(cw, ch) * 0.5f

                val ringPx = ArrayList<Int>(48)
                val patchPx = ArrayList<Int>(24)
                val step = maxOf(1, minOf(cw, ch) / 10)
                for (y in cTop until minOf(imageHeight, cTop + ch) step step) {
                    val rowOff = y * imageWidth
                    for (x in cLeft until minOf(imageWidth, cLeft + cw) step step) {
                        val px = argbPixels[rowOff + x]
                        val distNorm = hypot(x - cx, y - cy) / half.coerceAtLeast(1f)
                        if (distNorm in 0.45f..0.82f) {
                            ringPx += px
                        } else if (distNorm < 0.32f) {
                            patchPx += px
                        }
                        if (distNorm > 0.85f && borderLumaSamples.size < 120) {
                            borderLumaSamples += HsvClassifier.rgbToHsv(px).v
                        }
                    }
                }
                ringHsvList += HsvClassifier.medianHsv(ringPx)
                patchHsvList += HsvClassifier.medianHsv(patchPx)
            }
        }

        // Gentle brightness compensation for dimmed displays / dark skins
        val brightnessScale = if (borderLumaSamples.isNotEmpty()) {
            val avgV = borderLumaSamples.average().toFloat()
            if (avgV in 0.08f..0.28f) 1.08f else 1.0f
        } else 1.0f

        val (profile, profileMargin) = HsvClassifier.chooseProfileForSamples(
            samples = ringHsvList,
            activePalette = activePalette,
            normalPrototypes = normalPrototypes,
            assistPrototypes = assistPrototypes,
            userOption = assistOption,
            currentProfile = currentProfile
        )
        val protos = if (profile == ColorProfileKind.ASSIST) assistPrototypes else normalPrototypes

        val cells = ArrayList<CellContent>(rows * cols)
        val details = ArrayList<SampledCellInfo>(rows * cols)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val idx = r * cols + c
                val ring = HsvClassifier.classify(ringHsvList[idx], activePalette, protos, confidenceThreshold, brightnessScale)
                val patch = HsvClassifier.classify(patchHsvList[idx], activePalette, protos, confidenceThreshold, brightnessScale)

                val agreedColor: PieceColor?
                val finalConf: Float
                val finalMargin: Float
                when {
                    ring.color != null && patch.color == ring.color -> {
                        agreedColor = ring.color
                        finalConf = maxOf(ring.confidence, patch.confidence)
                        finalMargin = maxOf(ring.secondMargin, patch.secondMargin)
                    }
                    ring.color != null && patch.color == null -> {
                        // Inner ring avoids Color-Blind symbols / icons over center
                        agreedColor = ring.color
                        finalConf = ring.confidence
                        finalMargin = ring.secondMargin
                    }
                    ring.color == null && patch.color != null && patch.confidence >= confidenceThreshold + 0.05f -> {
                        agreedColor = patch.color
                        finalConf = patch.confidence * 0.92f
                        finalMargin = patch.secondMargin
                    }
                    ring.color != null && patch.color != null && ring.color != patch.color -> {
                        // In Color-Blind Assist or with center icons, outer ring is the true piece body
                        val ringConfidence = ring.confidence * 0.92f
                        agreedColor = if (ringConfidence >= (confidenceThreshold - 0.08f)) ring.color else null
                        finalConf = ringConfidence
                        finalMargin = ring.secondMargin
                    }
                    else -> {
                        agreedColor = null
                        finalConf = maxOf(ring.confidence, patch.confidence)
                        finalMargin = 0f
                    }
                }

                val cLeft = (roiL + c * cellW).toInt()
                val cTop = (roiT + r * cellH).toInt()
                val cw = cellW.toInt().coerceAtLeast(4)
                val ch = cellH.toInt().coerceAtLeast(4)

                // Run SpecialDetector even when agreedColor is null so dark/neutral specials (Bomb, Lightning, Crystal, Mushroom) are detected
                val special = if (enableSpecialDetector) {
                    SpecialDetector.detect(
                        argbPixels = argbPixels,
                        imageWidth = imageWidth,
                        imageHeight = imageHeight,
                        left = cLeft,
                        top = cTop,
                        cellW = cw,
                        cellH = ch,
                        baseColor = agreedColor,
                        detectMushrooms = detectMushrooms
                    )
                } else {
                    SpecialDetection(null, 0f)
                }

                val content = when {
                    special.type != null && special.confidence >= 0.72f -> {
                        CellContent.SpecialPiece(special.type, agreedColor, confidence = special.confidence)
                    }
                    agreedColor != null -> {
                        CellContent.ColorPiece(agreedColor, confidence = finalConf)
                    }
                    else -> CellContent.Unknown
                }

                cells += content
                details += SampledCellInfo(
                    coord = CellCoord(r, c),
                    content = content,
                    confidence = finalConf,
                    sampledHsv = ringHsvList[idx],
                    secondMargin = finalMargin
                )
            }
        }

        val board = BoardState(rows, cols, cells, activePalette)
        return BoardAnalysisResult(
            board = board,
            cellDetails = details,
            detectedProfile = profile,
            profileMargin = profileMargin
        )
    }
}
````

### `app/src/main/java/com/example/vision/HsvClassifier.kt`

````kotlin
package com.example.vision

import com.example.model.ColorBlindAssistOption
import com.example.model.PieceColor
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin RGB->HSV classifier supporting dual profiles (Normal vs Color Blind Assist),
 * weighted circular HSV distance (handling saturated colors by hue and WHITE by low S / high V),
 * lightweight frame white-balance offset, and whole-board margin hysteresis.
 */
data class HsvColor(val h: Float, val s: Float, val v: Float)

data class ColorClassification(
    val color: PieceColor?,
    val confidence: Float,
    val secondMargin: Float,
    val hsv: HsvColor
)

enum class ColorProfileKind(val displayName: String) {
    NORMAL("Normal"),
    ASSIST("Color Blind Assist")
}

object HsvClassifier {

    // Calibrated against real Match Masters 1268x2756 board tiles (dark crimson red, bright lime green, violet purple)
    val DEFAULT_NORMAL_PROTOTYPES: Map<PieceColor, HsvColor> = mapOf(
        PieceColor.RED to HsvColor(355f, 0.82f, 0.62f),
        PieceColor.ORANGE to HsvColor(25f, 0.84f, 0.84f),
        PieceColor.YELLOW to HsvColor(56f, 0.70f, 0.98f),
        PieceColor.GREEN to HsvColor(103f, 0.86f, 0.85f),
        PieceColor.BLUE to HsvColor(199f, 0.79f, 0.96f),
        PieceColor.PURPLE to HsvColor(273f, 0.74f, 0.86f),
        PieceColor.WHITE to HsvColor(200f, 0.08f, 0.92f)
    )

    // Okabe-Ito-inspired higher-contrast shifted defaults; refined online per device (Riset G.6)
    val DEFAULT_ASSIST_PROTOTYPES: Map<PieceColor, HsvColor> = mapOf(
        PieceColor.RED to HsvColor(18f, 0.92f, 0.84f),
        PieceColor.ORANGE to HsvColor(38f, 0.94f, 0.90f),
        PieceColor.YELLOW to HsvColor(56f, 0.75f, 0.95f),
        PieceColor.GREEN to HsvColor(162f, 0.88f, 0.65f),
        PieceColor.BLUE to HsvColor(202f, 0.92f, 0.72f),
        PieceColor.PURPLE to HsvColor(324f, 0.45f, 0.80f),
        PieceColor.WHITE to HsvColor(210f, 0.05f, 0.97f)
    )

    fun rgbToHsv(argb: Int): HsvColor {
        val r = ((argb shr 16) and 0xFF) / 255f
        val g = ((argb shr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        val h = when {
            delta < 1e-4f -> 0f
            maxC == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
            maxC == g -> 60f * ((b - r) / delta + 2f)
            else -> 60f * ((r - g) / delta + 4f)
        }
        val s = if (maxC < 1e-4f) 0f else delta / maxC
        return HsvColor(h, s, maxC)
    }

    fun circularHueDist(h1: Float, h2: Float): Float {
        val diff = abs(h1 - h2) % 360f
        return if (diff > 180f) 360f - diff else diff
    }

    fun classify(
        hsv: HsvColor,
        activePalette: List<PieceColor>,
        prototypes: Map<PieceColor, HsvColor>,
        confidenceThreshold: Float = 0.72f,
        brightnessScale: Float = 1f
    ): ColorClassification {
        val adjustedV = (hsv.v * brightnessScale).coerceIn(0f, 1f)
        val norm = HsvColor(hsv.h, hsv.s, adjustedV)

        // Reject very dark empty frames / shadows
        if (norm.v < 0.20f) {
            return ColorClassification(null, 0f, 0f, norm)
        }

        val scored = activePalette.map { color ->
            val proto = prototypes[color] ?: DEFAULT_NORMAL_PROTOTYPES.getValue(color)
            val dist = weightedDistance(norm, color, proto)
            color to dist
        }.sortedBy { it.second }

        val best = scored.firstOrNull() ?: return ColorClassification(null, 0f, 0f, norm)
        val second = scored.getOrNull(1)?.second ?: 1f

        val rawConfidence = (1f - best.second).coerceIn(0f, 1f)
        val margin = (second - best.second).coerceIn(0f, 1f)
        val blendedConf = (rawConfidence * 0.78f + (margin * 3.0f).coerceIn(0f, 1f) * 0.22f).coerceIn(0f, 1f)

        // Tiered threshold: if top candidate has a clear margin from 2nd best, allow lower threshold down to 0.58f
        val effectiveThreshold = if (margin >= 0.16f) (confidenceThreshold - 0.12f).coerceAtLeast(0.56f) else confidenceThreshold

        return if (blendedConf >= effectiveThreshold) {
            ColorClassification(best.first, blendedConf, margin, norm)
        } else {
            ColorClassification(null, blendedConf, margin, norm)
        }
    }

    private fun weightedDistance(sample: HsvColor, color: PieceColor, proto: HsvColor): Float {
        return if (color == PieceColor.WHITE) {
            // WHITE is defined by low saturation & high value rather than hue
            val sDiff = abs(sample.s - proto.s)
            val vDiff = abs(sample.v - proto.v)
            (sDiff * 1.45f + vDiff * 0.90f).coerceIn(0f, 1.5f)
        } else {
            // Reject neutral grays/whites from matching vivid chromatic pieces;
            // keep value weight gentle so darker crimson red & shaded cells classify reliably
            val hDiff = circularHueDist(sample.h, proto.h) / 180f
            val sDiff = abs(sample.s - proto.s)
            val vDiff = abs(sample.v - proto.v)
            val neutralPenalty = if (sample.s < 0.16f) 0.55f else 0f
            (hDiff * 2.00f + sDiff * 0.40f + vDiff * 0.10f + neutralPenalty).coerceIn(0f, 1.5f)
        }
    }

    /**
     * Whole-board assignment margin comparing Normal vs Assist prototypes.
     * Callers apply 2-frame hysteresis before flipping profile mid-match.
     */
    fun chooseProfileForSamples(
        samples: List<HsvColor>,
        activePalette: List<PieceColor>,
        normalPrototypes: Map<PieceColor, HsvColor>,
        assistPrototypes: Map<PieceColor, HsvColor>,
        userOption: ColorBlindAssistOption,
        currentProfile: ColorProfileKind
    ): Pair<ColorProfileKind, Float> {
        when (userOption) {
            ColorBlindAssistOption.ON -> return ColorProfileKind.ASSIST to 1f
            ColorBlindAssistOption.OFF -> return ColorProfileKind.NORMAL to 1f
            ColorBlindAssistOption.AUTO -> Unit
        }
        if (samples.size < 20) return currentProfile to 0f
        val normalScore = samples.map { classify(it, activePalette, normalPrototypes, 0f).confidence }.average().toFloat()
        val assistScore = samples.map { classify(it, activePalette, assistPrototypes, 0f).confidence }.average().toFloat()
        val diff = assistScore - normalScore
        val chosen = when {
            diff > 0.085f -> ColorProfileKind.ASSIST
            diff < -0.085f -> ColorProfileKind.NORMAL
            else -> currentProfile
        }
        return chosen to abs(diff)
    }

    /**
     * Shadow- & highlight-resistant median HSV (uses circular vector median for Hue
     * after trimming very dark border pixels and neutral white specular glints).
     */
    fun medianHsv(pixels: List<Int>): HsvColor {
        if (pixels.isEmpty()) return HsvColor(0f, 0f, 0f)
        val filtered = ArrayList<HsvColor>(pixels.size)
        for (px in pixels) {
            val h = rgbToHsv(px)
            if (h.v < 0.20f) continue // skip dark cell frames/shadows
            filtered += h
        }
        val pool = if (filtered.size >= 4) {
            val vividOnly = filtered.filter { it.s >= 0.24f && it.v >= 0.26f }
            // If we have at least 3 vivid chromatic pixels, use them to bypass white/gray Color-Blind symbols
            if (vividOnly.size >= 3 && vividOnly.size * 4 >= filtered.size) vividOnly else filtered
        } else if (filtered.isNotEmpty()) {
            filtered
        } else {
            return averageHsv(pixels)
        }

        val sortedS = pool.map { it.s }.sorted()
        val sortedV = pool.map { it.v }.sorted()
        val medS = sortedS[sortedS.size / 2]
        val medV = sortedV[sortedV.size / 2]

        // Circular hue median: choose sample with smallest total circular distance to others
        var sinSum = 0.0
        var cosSum = 0.0
        for (c in pool) {
            val rad = Math.toRadians(c.h.toDouble())
            sinSum += kotlin.math.sin(rad)
            cosSum += kotlin.math.cos(rad)
        }
        val roughH = ((Math.toDegrees(kotlin.math.atan2(sinSum, cosSum)).toFloat()) + 360f) % 360f
        val relAngles = pool.map { c ->
            var d = c.h - roughH
            while (d > 180f) d -= 360f
            while (d < -180f) d += 360f
            d
        }.sorted()
        val medH = (roughH + relAngles[relAngles.size / 2] + 360f) % 360f
        return HsvColor(medH, medS, medV)
    }

    fun averageHsv(pixels: List<Int>): HsvColor {
        if (pixels.isEmpty()) return HsvColor(0f, 0f, 0f)
        var sinSum = 0.0
        var cosSum = 0.0
        var sSum = 0.0
        var vSum = 0.0
        var count = 0
        for (px in pixels) {
            val h = rgbToHsv(px)
            if (h.v < 0.18f) continue // skip dark cell frames
            val rad = Math.toRadians(h.h.toDouble())
            sinSum += kotlin.math.sin(rad)
            cosSum += kotlin.math.cos(rad)
            sSum += h.s
            vSum += h.v
            count++
        }
        if (count == 0) return HsvColor(0f, 0f, 0f)
        val avgH = ((Math.toDegrees(kotlin.math.atan2(sinSum / count, cosSum / count)).toFloat()) + 360f) % 360f
        return HsvColor(avgH, (sSum / count).toFloat(), (vSum / count).toFloat())
    }
}
````

### `app/src/main/java/com/example/vision/HudOcrParser.kt`

````kotlin
package com.example.vision

import com.example.model.HudLocks
import com.example.model.MoveSource

/**
 * Pure Kotlin multi-locale HUD OCR parser (supports "1.250", "1,250", "450/1200",
 * timer "0:42", opponent score, HP, rounds, and fallback move counts) plus
 * a 2-of-3 frame anti-flicker smoother honoring manual [HudLocks].
 */
data class HudSnapshot(
    val currentScore: Int? = null,
    val targetScore: Int? = null,
    val movesRemaining: Int? = null,
    val movesSource: MoveSource = MoveSource.OCR,
    val timerSeconds: Int? = null,
    val opponentScore: Int? = null,
    val playerHp: Int? = null,
    val opponentHp: Int? = null,
    val currentRound: Int? = null,
    val totalRounds: Int? = null,
    val rawTextPreview: String = ""
) {
    fun isEmpty(): Boolean =
        currentScore == null && targetScore == null && movesRemaining == null &&
            timerSeconds == null && opponentScore == null && playerHp == null &&
            currentRound == null
}

object HudOcrParser {

    private val scoreTargetRegex = Regex("""([0-9Oo|]{1,3}(?:[.,][0-9Oo|]{3})*|[0-9Oo|]{1,7})\s*/\s*([0-9Oo|]{1,3}(?:[.,][0-9Oo|]{3})*|[0-9Oo|]{1,7})""")
    private val timerRegex = Regex("""\b(\d{1,2})\s*:\s*([0-5]\d)\b""")
    private val timeLeftRegex = Regex("""(?i)\b(?:time\s*left|waktu\s*sisa|sisa\s*waktu)\s*[:\-]?\s*(\d{1,3})\b""")
    private val roundRegex = Regex("""(?i)\b(?:round|ronde|rd)\s*(\d{1,2})\s*(?:/|of|dari)\s*(\d{1,2})\b""")
    private val movesLabelRegex = Regex("""(?i)\b(?:moves?|langkah|sisa)\s*[:\-]?\s*(\d{1,2})\b|\b(\d{1,2})\s*(?:moves?|langkah|left)\b""")
    private val hpLabelRegex = Regex("""(?i)\bhp\s*[:\-]?\s*(\d{1,4})\b""")
    private val standaloneNumberRegex = Regex("""\b\d{1,3}(?:[.,]\d{3})+\b|\b\d{1,6}\b""")
    private val pvpNoiseRegex = Regex(
        """(?i)\b(?:top\s*\d+|rank\s*#?\d+|\d+\s*wins?|lv\.?\s*\d+|level\s*\d+|x\s*\d+)\b|\b\d+\s*=\s*[a-z]+\b|\b\d{1,2}\s*:\s*[0-5]\d\b"""
    )

    fun parse(rawText: String, isPvP: Boolean = false, isHpMode: Boolean = false): HudSnapshot {
        if (rawText.isBlank()) return HudSnapshot()
        val flatText = rawText.replace('\n', ' ').trim()

        var score: Int? = null
        var target: Int? = null
        var timerSec: Int? = null
        var opponentScore: Int? = null
        var playerHp: Int? = null
        var opponentHp: Int? = null
        var curRound: Int? = null
        var totRounds: Int? = null
        var moves: Int? = null

        // 1. Round "Round 2/5" (extract & strip so it never leaks into scoreTargetRegex)
        var workingText = flatText
        roundRegex.find(workingText)?.let { m ->
            curRound = m.groupValues[1].toIntOrNull()
            totRounds = m.groupValues[2].toIntOrNull()
            workingText = workingText.replace(roundRegex, " ")
        }

        // 2. Timer "0:42" OR Match Masters "Time Left: 102"
        var textWithoutTimer = workingText
        timerRegex.find(workingText)?.let { m ->
            val mins = m.groupValues[1].toIntOrNull() ?: 0
            val secs = m.groupValues[2].toIntOrNull() ?: 0
            val total = mins * 60 + secs
            if (total in 0..600) {
                timerSec = total
                textWithoutTimer = textWithoutTimer.replace(timerRegex, " ")
            }
        }
        timeLeftRegex.find(textWithoutTimer)?.let { m ->
            val secs = m.groupValues[1].toIntOrNull()
            if (secs != null && secs in 0..600) {
                timerSec = secs
                textWithoutTimer = textWithoutTimer.replace(timeLeftRegex, " ")
            }
        }

        // 3. Fraction "450/1200" or HP "180/300" — strictly ignore booster charge bars like "0/7", "3/7", "7/7"
        val fractionMatches = scoreTargetRegex.findAll(textWithoutTimer).toList()
        if (fractionMatches.isNotEmpty()) {
            val validScoreFractions = mutableListOf<Pair<Int, Int>>()
            for (fm in fractionMatches) {
                val a = parseLocaleInt(fm.groupValues[1]) ?: continue
                val b = parseLocaleInt(fm.groupValues[2]) ?: continue
                if (isHpMode && b in 25..1500 && a in 0..b) {
                    validScoreFractions += a to b
                } else if (!isHpMode && b >= 25 && b >= a && b <= 5_000_000) {
                    // Any denominator <= 24 (e.g., /7, /8, /10) is a booster charge bar, NOT a score target
                    validScoreFractions += a to b
                }
            }
            if (isHpMode && validScoreFractions.isNotEmpty()) {
                playerHp = validScoreFractions[0].first
                if (validScoreFractions.size >= 2) {
                    opponentHp = validScoreFractions[1].first
                }
            } else if (!isHpMode && validScoreFractions.isNotEmpty()) {
                score = validScoreFractions[0].first
                target = validScoreFractions[0].second
            }
            // Remove all fractions (including booster charge bars x/7) before standalone number fallback
            textWithoutTimer = textWithoutTimer.replace(scoreTargetRegex, " ")
        }

        // 4. Labeled moves fallback (uses textWithoutTimer so "Time Left: 102" never leaks into moves)
        movesLabelRegex.find(textWithoutTimer)?.let { m ->
            val cand = (m.groupValues[1].ifEmpty { m.groupValues[2] }).toIntOrNull()
            if (cand != null && cand in 0..45) {
                moves = cand
                textWithoutTimer = textWithoutTimer.replace(movesLabelRegex, " ")
            }
        }

        // 5. Explicit HP tags if not matched as fraction
        if (isHpMode && playerHp == null) {
            val hps = hpLabelRegex.findAll(textWithoutTimer).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()
            if (hps.isNotEmpty()) playerHp = hps[0]
            if (hps.size >= 2) opponentHp = hps[1]
        }

        // 6. Clean noise (rank, legend, wins, levels, multipliers) before standalone fallback
        val cleanForScores = textWithoutTimer
            .replace(pvpNoiseRegex, " ")
            .replace(hpLabelRegex, " ")

        if (score == null && isPvP) {
            // Prefer plausible scores (>= 10 or standalone 0 only when clearly matched); reject tiny legend digits 1..9
            val rawNums = standaloneNumberRegex.findAll(cleanForScores)
                .mapNotNull { parseLocaleInt(it.value) }
                .filter { it in 0..2_000_000 && it != timerSec && it != moves }
                .toList()
            val largeNums = rawNums.filter { it >= 10 || it == 0 }
            val chosen = if (largeNums.size >= 2) largeNums else rawNums.filter { it >= 10 }
            if (chosen.isNotEmpty()) score = chosen[0]
            if (chosen.size >= 2) opponentScore = chosen[1]
        } else if (score == null) {
            val largest = standaloneNumberRegex.findAll(cleanForScores)
                .mapNotNull { parseLocaleInt(it.value) }
                .filter { it in 10..2_000_000 && it != timerSec && it != moves }
                .maxOrNull()
            if (largest != null) score = largest
        }

        return HudSnapshot(
            currentScore = score,
            targetScore = target,
            movesRemaining = moves,
            movesSource = if (moves != null) MoveSource.OCR else MoveSource.SETUP,
            timerSeconds = timerSec,
            opponentScore = opponentScore,
            playerHp = playerHp,
            opponentHp = opponentHp,
            currentRound = curRound,
            totalRounds = totRounds,
            rawTextPreview = rawText.take(120)
        )
    }

    /**
     * Parses localized integer tokens such as "1.250", "1,250", "12,345", or "450".
     * Applies OCR digit lookalike fixes strictly inside numeric tokens.
     */
    fun parseLocaleInt(token: String): Int? {
        val cleaned = token.trim()
            .replace(" ", "")
            .replace('O', '0')
            .replace('o', '0')
            .replace('|', '1')
        if (cleaned.isEmpty()) return null
        val digitsOnly = when {
            cleaned.contains('.') && cleaned.contains(',') -> cleaned.replace(".", "").replace(",", "")
            Regex("""^\d{1,3}(\.\d{3})+$""").matches(cleaned) -> cleaned.replace(".", "")
            Regex("""^\d{1,3}(,\d{3})+$""").matches(cleaned) -> cleaned.replace(",", "")
            else -> cleaned.filter { it.isDigit() }
        }
        return digitsOnly.toIntOrNull()
    }
}

/**
 * 2-of-3 window majority smoother preventing OCR flicker while never overwriting
 * fields manually locked by the user.
 */
class HudOcrSmoother {
    private val scoreHistory = ArrayDeque<Int>()
    private val targetHistory = ArrayDeque<Int>()
    private val movesHistory = ArrayDeque<Int>()
    private val timerHistory = ArrayDeque<Int>()
    private val opponentScoreHistory = ArrayDeque<Int>()
    private val playerHpHistory = ArrayDeque<Int>()
    private val opponentHpHistory = ArrayDeque<Int>()
    private val roundHistory = ArrayDeque<Int>()

    private fun pushAndSmooth(queue: ArrayDeque<Int>, next: Int?, maxJumpRatio: Double? = null): Int? {
        if (next == null) return majorityOf(queue)
        val prev = majorityOf(queue) ?: queue.lastOrNull()
        if (prev != null && maxJumpRatio != null && prev > 20) {
            val ratio = kotlin.math.abs(next - prev).toDouble() / prev.toDouble()
            if (ratio > maxJumpRatio) {
                // Only accept extreme jump once repeated at least twice
                val prevLast = queue.lastOrNull()
                queue.addLast(next)
                if (queue.size > 3) queue.removeFirst()
                return if (prevLast == next) next else prev
            }
        }
        queue.addLast(next)
        if (queue.size > 3) queue.removeFirst()
        return majorityOf(queue)
    }

    private fun majorityOf(queue: ArrayDeque<Int>): Int? {
        if (queue.isEmpty()) return null
        val counts = queue.groupingBy { it }.eachCount()
        val best = counts.maxByOrNull { it.value } ?: return null
        return if (best.value >= 2) best.key else null
    }

    fun smooth(raw: HudSnapshot, locks: HudLocks, pipsActive: Boolean): HudSnapshot {
        val smoothedScore = if (!locks.scoreLocked) pushAndSmooth(scoreHistory, raw.currentScore, maxJumpRatio = 3.0) else null
        val smoothedTarget = if (!locks.targetLocked) pushAndSmooth(targetHistory, raw.targetScore, maxJumpRatio = 2.0) else null
        // PipReader takes strict priority over OCR moves whenever pips are active
        val smoothedMoves = if (!locks.movesLocked && !pipsActive) pushAndSmooth(movesHistory, raw.movesRemaining) else null
        val smoothedTimer = if (!locks.timerLocked) raw.timerSeconds ?: majorityOf(timerHistory) else null
        if (!locks.timerLocked && raw.timerSeconds != null) {
            timerHistory.addLast(raw.timerSeconds)
            if (timerHistory.size > 3) timerHistory.removeFirst()
        }
        val smoothedOppScore = if (!locks.opponentScoreLocked) pushAndSmooth(opponentScoreHistory, raw.opponentScore, maxJumpRatio = 3.0) else null
        val smoothedPlayerHp = if (!locks.hpLocked) pushAndSmooth(playerHpHistory, raw.playerHp) else null
        val smoothedOppHp = if (!locks.hpLocked) pushAndSmooth(opponentHpHistory, raw.opponentHp) else null
        val smoothedRound = pushAndSmooth(roundHistory, raw.currentRound)

        return HudSnapshot(
            currentScore = smoothedScore,
            targetScore = smoothedTarget,
            movesRemaining = smoothedMoves,
            movesSource = if (smoothedMoves != null) MoveSource.OCR else MoveSource.SETUP,
            timerSeconds = smoothedTimer,
            opponentScore = smoothedOppScore,
            playerHp = smoothedPlayerHp,
            opponentHp = smoothedOppHp,
            currentRound = smoothedRound,
            totalRounds = raw.totalRounds,
            rawTextPreview = raw.rawTextPreview
        )
    }

    fun reset() {
        scoreHistory.clear()
        targetHistory.clear()
        movesHistory.clear()
        timerHistory.clear()
        opponentScoreHistory.clear()
        playerHpHistory.clear()
        opponentHpHistory.clear()
        roundHistory.clear()
    }
}
````

### `app/src/main/java/com/example/vision/HudOcrReader.kt`

````kotlin
package com.example.vision

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Bundled offline ML Kit Latin text recognizer reading strictly the HUD bands
 * above/below the board ROI so board letters or decorations never pollute OCR.
 */
class HudOcrReader : AutoCloseable {

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun readHud(
        fullFrame: Bitmap,
        roi: NormalizedRoi,
        isPvP: Boolean,
        isHpMode: Boolean
    ): HudSnapshot {
        val statusBarSkip = (fullFrame.height * 0.045f).toInt().coerceIn(0, fullFrame.height / 6)
        val topEnd = ((roi.top - 0.01f) * fullFrame.height).toInt().coerceIn(statusBarSkip, fullFrame.height)
        val topHeight = (topEnd - statusBarSkip).coerceAtLeast(0)
        val bottomStart = ((roi.bottom + 0.01f) * fullFrame.height).toInt().coerceIn(0, fullFrame.height)
        val bottomHeight = (fullFrame.height - bottomStart).coerceAtLeast(0)

        val textParts = mutableListOf<String>()

        if (topHeight >= 32) {
            val topCrop = Bitmap.createBitmap(fullFrame, 0, statusBarSkip, fullFrame.width, topHeight)
            try {
                val txt = recognizeBitmap(topCrop)
                if (txt.isNotBlank()) textParts += txt
            } finally {
                if (topCrop !== fullFrame) topCrop.recycle()
            }
        }

        // Only scan bottom band for Solo modes where score/target/moves may sit below board;
        // PvP bottom bands contain booster/perk bars and score legends that pollute score numbers.
        if (!isPvP && bottomHeight >= 32) {
            val bottomCrop = Bitmap.createBitmap(fullFrame, 0, bottomStart, fullFrame.width, bottomHeight)
            try {
                val txt = recognizeBitmap(bottomCrop)
                if (txt.isNotBlank()) textParts += txt
            } finally {
                if (bottomCrop !== fullFrame) bottomCrop.recycle()
            }
        }

        val combined = textParts.joinToString("\n")
        return HudOcrParser.parse(combined, isPvP = isPvP, isHpMode = isHpMode)
    }

    private suspend fun recognizeBitmap(bitmap: Bitmap): String =
        suspendCancellableCoroutine { cont ->
            try {
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                recognizer.process(inputImage)
                    .addOnSuccessListener { result ->
                        if (cont.isActive) cont.resume(result.text ?: "")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "ML Kit OCR gagal: ${e.message}")
                        if (cont.isActive) cont.resume("")
                    }
            } catch (e: Exception) {
                Log.w(TAG, "ML Kit OCR exception: ${e.message}")
                if (cont.isActive) cont.resume("")
            }
        }

    override fun close() {
        try {
            recognizer.close()
        } catch (e: Exception) {
            Log.w(TAG, "Gagal menutup OCR recognizer: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "HudOcrReader"
    }
}
````

### `app/src/main/java/com/example/vision/OnlineCalibrator.kt`

````kotlin
package com.example.vision

import com.example.model.PieceColor
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Online drift-capped moving-average HSV prototype learner.
 * Maintains completely isolated maps for [ColorProfileKind.NORMAL] and [ColorProfileKind.ASSIST]
 * so switching Color Blind Assist never pollutes the other profile.
 */
class OnlineCalibrator(
    initialNormal: Map<PieceColor, HsvColor> = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
    initialAssist: Map<PieceColor, HsvColor> = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
) {
    private val normalMap = initialNormal.toMutableMap()
    private val assistMap = initialAssist.toMutableMap()

    fun prototypesFor(profile: ColorProfileKind): Map<PieceColor, HsvColor> =
        if (profile == ColorProfileKind.ASSIST) assistMap.toMap() else normalMap.toMap()

    fun normalPrototypes(): Map<PieceColor, HsvColor> = normalMap.toMap()

    fun assistPrototypes(): Map<PieceColor, HsvColor> = assistMap.toMap()

    /**
     * Gentle online update from high-confidence live board observations (margin + confidence gated).
     */
    fun observeHighConfidence(
        profile: ColorProfileKind,
        color: PieceColor,
        sample: HsvColor,
        confidence: Float,
        margin: Float
    ): Boolean {
        if (confidence < 0.93f || margin < 0.12f) return false
        return applyDriftCappedUpdate(profile, color, sample, alpha = 0.04f, maxHueDriftDeg = 14f)
    }

    /**
     * Stronger supervised update triggered when a user taps a frozen cell and picks its true color.
     */
    fun learnFromUserCorrection(
        profile: ColorProfileKind,
        color: PieceColor,
        sample: HsvColor
    ): Boolean {
        return applyDriftCappedUpdate(profile, color, sample, alpha = 0.35f, maxHueDriftDeg = 32f)
    }

    private fun applyDriftCappedUpdate(
        profile: ColorProfileKind,
        color: PieceColor,
        sample: HsvColor,
        alpha: Float,
        maxHueDriftDeg: Float
    ): Boolean {
        if (sample.v < 0.22f) return false
        val targetMap = if (profile == ColorProfileKind.ASSIST) assistMap else normalMap
        val anchorMap = if (profile == ColorProfileKind.ASSIST) {
            HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
        } else {
            HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        }
        val current = targetMap[color] ?: anchorMap.getValue(color)
        val anchor = anchorMap.getValue(color)

        val blendedH = blendHueCircular(current.h, sample.h, alpha)
        val clampedH = if (color == PieceColor.WHITE) {
            blendedH
        } else {
            clampHueAroundAnchor(blendedH, anchor.h, maxHueDriftDeg)
        }

        val blendedS = (current.s * (1f - alpha) + sample.s * alpha)
            .coerceIn((anchor.s - 0.22f).coerceAtLeast(0.0f), (anchor.s + 0.22f).coerceAtMost(1.0f))
        val blendedV = (current.v * (1f - alpha) + sample.v * alpha)
            .coerceIn((anchor.v - 0.22f).coerceAtLeast(0.25f), (anchor.v + 0.22f).coerceAtMost(1.0f))

        // Prevent chromatic prototypes from colliding with another color's anchor
        if (color != PieceColor.WHITE) {
            val tooCloseToOther = anchorMap.any { (otherColor, otherProto) ->
                otherColor != color && otherColor != PieceColor.WHITE &&
                    HsvClassifier.circularHueDist(clampedH, otherProto.h) < 12f
            }
            if (tooCloseToOther) return false
        }

        targetMap[color] = HsvColor(clampedH, blendedS, blendedV)
        return true
    }

    fun resetProfile(profile: ColorProfileKind) {
        if (profile == ColorProfileKind.ASSIST) {
            assistMap.clear()
            assistMap.putAll(HsvClassifier.DEFAULT_ASSIST_PROTOTYPES)
        } else {
            normalMap.clear()
            normalMap.putAll(HsvClassifier.DEFAULT_NORMAL_PROTOTYPES)
        }
    }

    fun resetAll() {
        resetProfile(ColorProfileKind.NORMAL)
        resetProfile(ColorProfileKind.ASSIST)
    }

    fun loadFrom(normal: Map<PieceColor, HsvColor>?, assist: Map<PieceColor, HsvColor>?) {
        if (!normal.isNullOrEmpty()) {
            normalMap.clear()
            normalMap.putAll(HsvClassifier.DEFAULT_NORMAL_PROTOTYPES)
            normalMap.putAll(normal)
        }
        if (!assist.isNullOrEmpty()) {
            assistMap.clear()
            assistMap.putAll(HsvClassifier.DEFAULT_ASSIST_PROTOTYPES)
            assistMap.putAll(assist)
        }
    }

    private fun blendHueCircular(h1: Float, h2: Float, alpha: Float): Float {
        val r1 = Math.toRadians(h1.toDouble())
        val r2 = Math.toRadians(h2.toDouble())
        val x = cos(r1) * (1.0 - alpha) + cos(r2) * alpha
        val y = sin(r1) * (1.0 - alpha) + sin(r2) * alpha
        return ((Math.toDegrees(atan2(y, x)).toFloat()) + 360f) % 360f
    }

    private fun clampHueAroundAnchor(candidateH: Float, anchorH: Float, maxDrift: Float): Float {
        val rawDiff = ((candidateH - anchorH + 540f) % 360f) - 180f
        if (abs(rawDiff) <= maxDrift) return candidateH
        val clamped = anchorH + rawDiff.coerceIn(-maxDrift, maxDrift)
        return (clamped + 360f) % 360f
    }
}
````

### `app/src/main/java/com/example/vision/PipReader.kt`

````kotlin
package com.example.vision

import com.example.model.MoveSource
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin pitch-consistency move-pip strip locator and reader.
 * Detects rows of uniform circular move pips (gold/amber ring or bright blue hue 180..215°)
 * rejecting isolated round icons (coins, avatars, booster badges).
 */
data class NormalizedPipStrip(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val totalSlots: Int,
    val dotRadiusFrac: Float = 0.018f
) {
    fun clamped(): NormalizedPipStrip = copy(
        startX = startX.coerceIn(0.02f, 0.90f),
        endX = endX.coerceIn((startX + 0.08f).coerceAtMost(0.98f), 0.98f),
        startY = startY.coerceIn(0.02f, 0.96f),
        endY = endY.coerceIn(0.02f, 0.96f),
        totalSlots = totalSlots.coerceIn(3, 15),
        dotRadiusFrac = dotRadiusFrac.coerceIn(0.008f, 0.045f)
    )

    fun dotCenter(index: Int): Pair<Float, Float> {
        val t = if (totalSlots <= 1) 0.5f else index.toFloat() / (totalSlots - 1)
        val x = startX + (endX - startX) * t
        val y = startY + (endY - startY) * t
        return x to y
    }

    fun shifted(dx: Float, dy: Float): NormalizedPipStrip = copy(
        startX = (startX + dx).coerceIn(0.02f, 0.90f),
        endX = (endX + dx).coerceIn(0.10f, 0.98f),
        startY = (startY + dy).coerceIn(0.02f, 0.96f),
        endY = (endY + dy).coerceIn(0.02f, 0.96f)
    )
}

data class PipReading(
    val filledCount: Int,
    val totalSlots: Int,
    val confidence: Float,
    val slotFilled: List<Boolean>
)

data class PipStabilityResult(
    val acceptedCount: Int?,
    val acceptedTotal: Int?,
    val source: MoveSource,
    val upwardResetDetected: Boolean,
    val stabilized: Boolean
)

object PipReader {

    private data class CandidateDot(val x: Int, val y: Int, val radius: Float, val isBright: Boolean)

    /**
     * Automatically locates a horizontal pip strip outside the main board ROI
     * (scans top band above ROI and bottom band below ROI).
     */
    fun autoLocateStrip(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        roi: NormalizedRoi
    ): NormalizedPipStrip? {
        if (imageWidth < 60 || imageHeight < 80) return null

        val topBandEnd = ((roi.top - 0.01f) * imageHeight).toInt().coerceIn(0, imageHeight - 1)
        val topBandStart = ((roi.top - 0.24f) * imageHeight).toInt().coerceIn((imageHeight * 0.03f).toInt(), topBandEnd)

        // Priority 1: Scan strictly the Match Masters HUD strip just above the board ROI (where cyan/gold move pips live, right above Time Left)
        val candidatesNearTop = if (topBandEnd - topBandStart > imageHeight * 0.04f) {
            findBrightDotsInBand(argbPixels, imageWidth, imageHeight, topBandStart, topBandEnd)
        } else emptyList()
        val bestNearTop = selectPitchConsistentChain(candidatesNearTop, imageWidth, imageHeight, preferBottomY = true)

        val chosen = if (bestNearTop != null) {
            bestNearTop
        } else {
            // Fallback: scan full top band above ROI (for modes where move pips sit higher up)
            val candidatesTop = if (topBandEnd > imageHeight * 0.06f) {
                findBrightDotsInBand(argbPixels, imageWidth, imageHeight, (imageHeight * 0.03f).toInt(), topBandEnd)
            } else emptyList()
            selectPitchConsistentChain(candidatesTop, imageWidth, imageHeight, preferBottomY = true)
        } ?: return null

        val sorted = chosen.sortedBy { it.x }
        if (sorted.none { it.isBright }) return null
        val first = sorted.first()
        val last = sorted.last()
        val avgY = sorted.map { it.y }.average().toFloat()
        val avgRadius = sorted.map { it.radius }.average().toFloat()
        return NormalizedPipStrip(
            startX = (first.x.toFloat() / imageWidth).coerceIn(0.02f, 0.90f),
            startY = (avgY / imageHeight).coerceIn(0.02f, 0.96f),
            endX = (last.x.toFloat() / imageWidth).coerceIn(0.10f, 0.98f),
            endY = (avgY / imageHeight).coerceIn(0.02f, 0.96f),
            totalSlots = sorted.size.coerceIn(4, 15),
            dotRadiusFrac = (avgRadius / imageWidth).coerceIn(0.012f, 0.036f)
        ).clamped()
    }

    /**
     * Reads each slot along a known [NormalizedPipStrip] checking gold/amber or bright blue
     * active fill versus dimmed/neutral empty socket.
     */
    fun readStrip(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        strip: NormalizedPipStrip
    ): PipReading {
        val radiusPx = (strip.dotRadiusFrac * imageWidth * 0.72f).toInt().coerceIn(2, 22)
        val slotFilled = ArrayList<Boolean>(strip.totalSlots)
        val slotScores = ArrayList<Float>(strip.totalSlots)

        for (i in 0 until strip.totalSlots) {
            val (fx, fy) = strip.dotCenter(i)
            val cx = (fx * imageWidth).toInt().coerceIn(0, imageWidth - 1)
            val cy = (fy * imageHeight).toInt().coerceIn(0, imageHeight - 1)

            var activeSamples = 0
            var totalSamples = 0
            for (dy in -radiusPx..radiusPx step max(1, radiusPx / 3)) {
                val y = cy + dy
                if (y !in 0 until imageHeight) continue
                val rowOff = y * imageWidth
                for (dx in -radiusPx..radiusPx step max(1, radiusPx / 3)) {
                    val x = cx + dx
                    if (x !in 0 until imageWidth) continue
                    if (hypot(dx.toFloat(), dy.toFloat()) > radiusPx) continue
                    val hsv = HsvClassifier.rgbToHsv(argbPixels[rowOff + x])
                    if (isActivePipPixel(hsv)) activeSamples++
                    totalSamples++
                }
            }
            val ratio = if (totalSamples > 0) activeSamples.toFloat() / totalSamples else 0f
            val filled = ratio >= 0.34f
            slotFilled += filled
            // Margin from decision boundary expresses confidence
            slotScores += abs(ratio - 0.34f).coerceAtMost(0.4f) / 0.4f
        }

        val filledCount = slotFilled.count { it }
        val avgConf = if (slotScores.isNotEmpty()) {
            (0.55f + 0.45f * slotScores.average().toFloat()).coerceIn(0f, 1f)
        } else 0f

        return PipReading(
            filledCount = filledCount,
            totalSlots = strip.totalSlots,
            confidence = avgConf,
            slotFilled = slotFilled
        )
    }

    private fun isActivePipPixel(hsv: HsvColor): Boolean {
        // Active pips: bright gold/amber, cyan-blue, pink/magenta (opponent/PvP), green, or bright white core glow
        val isGold = hsv.h in 26f..64f && hsv.s >= 0.42f && hsv.v >= 0.62f
        val isBrightBlue = hsv.h in 180f..218f && hsv.s >= 0.45f && hsv.v >= 0.62f
        val isBrightGreen = hsv.h in 95f..150f && hsv.s >= 0.48f && hsv.v >= 0.68f
        val isBrightPink = hsv.h in 300f..352f && hsv.s >= 0.42f && hsv.v >= 0.60f
        val isBrightWhite = hsv.s <= 0.22f && hsv.v >= 0.88f
        return isGold || isBrightBlue || isBrightGreen || isBrightPink || isBrightWhite
    }

    private fun findBrightDotsInBand(
        argbPixels: IntArray,
        w: Int,
        h: Int,
        yStart: Int,
        yEnd: Int
    ): List<CandidateDot> {
        val stepX = max(2, w / 140)
        val stepY = max(2, h / 260)
        val visited = HashSet<Long>()
        val dots = mutableListOf<CandidateDot>()

        for (y in yStart until yEnd step stepY) {
            val rowOff = y * w
            for (x in (w * 0.05f).toInt() until (w * 0.95f).toInt() step stepX) {
                val key = (y.toLong() shl 20) or x.toLong()
                if (key in visited) continue
                val hsv = HsvClassifier.rgbToHsv(argbPixels[rowOff + x])
                if (!isCandidateSocketPixel(hsv)) continue

                // Simple bounding cluster flood on grid step
                val queue = ArrayDeque<Pair<Int, Int>>()
                queue.add(x to y)
                visited.add(key)
                var minX = x; var maxX = x; var minY = y; var maxY = y
                var sumX = 0L; var sumY = 0L; var count = 0; var brightCount = 0

                while (queue.isNotEmpty() && count < 120) {
                    val (cx, cy) = queue.removeFirst()
                    sumX += cx; sumY += cy; count++
                    val chsv = HsvClassifier.rgbToHsv(argbPixels[cy * w + cx])
                    if (isActivePipPixel(chsv)) brightCount++
                    minX = min(minX, cx); maxX = max(maxX, cx)
                    minY = min(minY, cy); maxY = max(maxY, cy)

                    for ((dx, dy) in listOf(stepX to 0, -stepX to 0, 0 to stepY, 0 to -stepY)) {
                        val nx = cx + dx
                        val ny = cy + dy
                        if (nx !in 0 until w || ny !in yStart until yEnd) continue
                        val nk = (ny.toLong() shl 20) or nx.toLong()
                        if (nk in visited) continue
                        val nhsv = HsvClassifier.rgbToHsv(argbPixels[ny * w + nx])
                        if (isCandidateSocketPixel(nhsv)) {
                            visited.add(nk)
                            queue.add(nx to ny)
                        }
                    }
                }

                val bw = maxX - minX + stepX
                val bh = maxY - minY + stepY
                val maxDim = max(bw, bh).toFloat()
                val minDim = min(bw, bh).toFloat().coerceAtLeast(1f)
                val aspect = maxDim / minDim
                val maxAllowed = w * 0.085f
                val minAllowed = w * 0.015f

                // Accept compact circular/oval sockets only
                if (count >= 2 && aspect <= 1.75f && maxDim in minAllowed..maxAllowed) {
                    dots += CandidateDot(
                        x = (sumX / count).toInt(),
                        y = (sumY / count).toInt(),
                        radius = maxDim * 0.5f,
                        isBright = brightCount > 0
                    )
                }
            }
        }
        return dots
    }

    private fun isCandidateSocketPixel(hsv: HsvColor): Boolean {
        if (isActivePipPixel(hsv)) return true
        // Empty dimmed socket inside golden/metallic rim
        return hsv.h in 25f..60f && hsv.s in 0.20f..0.60f && hsv.v in 0.25f..0.62f
    }

    private fun selectPitchConsistentChain(
        candidates: List<CandidateDot>,
        imageWidth: Int,
        imageHeight: Int,
        preferBottomY: Boolean = false
    ): List<CandidateDot>? {
        if (candidates.size < 4) return null
        val yTol = (imageHeight * 0.018f).coerceAtLeast(6f)
        val sortedByY = candidates.sortedBy { it.y }

        var bestChain: List<CandidateDot>? = null
        val usedRows = mutableListOf<List<CandidateDot>>()

        // Group into horizontal bands within Δy tolerance
        for (dot in sortedByY) {
            val idx = usedRows.indexOfFirst { row -> abs(row.first().y - dot.y) <= yTol }
            if (idx >= 0) {
                usedRows[idx] = usedRows[idx] + dot
            } else {
                usedRows += listOf(dot)
            }
        }

        for (row in usedRows) {
            if (row.size < 4) continue
            val sortedX = row.sortedBy { it.x }
            // Deduplicate overlapping clusters
            val dedup = mutableListOf<CandidateDot>()
            for (d in sortedX) {
                val prev = dedup.lastOrNull()
                if (prev == null || d.x - prev.x > imageWidth * 0.025f) {
                    dedup += d
                } else if (d.isBright && !prev.isBright) {
                    dedup[dedup.lastIndex] = d
                }
            }
            if (dedup.size < 4) continue

            // Search for longest contiguous subsequence with uniform pitch (±12%)
            for (i in 0 until dedup.size - 1) {
                val pitch = (dedup[i + 1].x - dedup[i].x).toFloat()
                if (pitch < imageWidth * 0.035f || pitch > imageWidth * 0.16f) continue
                val chain = mutableListOf(dedup[i], dedup[i + 1])
                var lastX = dedup[i + 1].x
                for (k in i + 2 until dedup.size) {
                    val gap = dedup[k].x - lastX
                    if (abs(gap - pitch) <= pitch * 0.14f) {
                        chain += dedup[k]
                        lastX = dedup[k].x
                    } else if (gap > pitch * 1.15f) {
                        break
                    }
                }
                if (chain.size >= 4) {
                    val curBest = bestChain
                    val chainY = chain.map { it.y }.average()
                    val bestY = curBest?.map { it.y }?.average() ?: -1.0
                    val better = when {
                        curBest == null -> true
                        chain.size > curBest.size -> true
                        preferBottomY && chain.size == curBest.size && chainY > bestY + imageHeight * 0.025 -> true
                        else -> false
                    }
                    if (better) bestChain = chain
                }
            }
        }

        return bestChain
    }
}

/**
 * 2-frame anti-flicker stability tracker for move pip readings.
 * Immediately allows valid upward resets (extra move, Score Rally checkpoint refill, Mutation Lab +3).
 */
class PipStabilityTracker {
    private var pendingCount: Int? = null
    private var pendingTotal: Int? = null
    private var pendingStreak: Int = 0
    private var lastAcceptedCount: Int? = null
    private var lastAcceptedTotal: Int? = null

    fun reset() {
        pendingCount = null
        pendingTotal = null
        pendingStreak = 0
        lastAcceptedCount = null
        lastAcceptedTotal = null
    }

    fun observe(reading: PipReading, manualLocked: Boolean): PipStabilityResult {
        if (manualLocked) {
            return PipStabilityResult(
                acceptedCount = lastAcceptedCount,
                acceptedTotal = lastAcceptedTotal,
                source = MoveSource.MANUAL,
                upwardResetDetected = false,
                stabilized = false
            )
        }
        if (reading.confidence < 0.62f) {
            pendingCount = null
            pendingTotal = null
            pendingStreak = 0
            return PipStabilityResult(
                acceptedCount = lastAcceptedCount,
                acceptedTotal = lastAcceptedTotal,
                source = MoveSource.PIPS,
                upwardResetDetected = false,
                stabilized = false
            )
        }

        if (pendingCount == reading.filledCount && pendingTotal == reading.totalSlots) {
            pendingStreak++
        } else {
            pendingCount = reading.filledCount
            pendingTotal = reading.totalSlots
            pendingStreak = 1
        }

        if (pendingStreak >= 2) {
            val prev = lastAcceptedCount
            val upwardReset = prev != null && reading.filledCount > prev
            lastAcceptedCount = reading.filledCount
            lastAcceptedTotal = reading.totalSlots
            return PipStabilityResult(
                acceptedCount = reading.filledCount,
                acceptedTotal = reading.totalSlots,
                source = MoveSource.PIPS,
                upwardResetDetected = upwardReset,
                stabilized = true
            )
        }

        return PipStabilityResult(
            acceptedCount = lastAcceptedCount,
            acceptedTotal = lastAcceptedTotal,
            source = MoveSource.PIPS,
            upwardResetDetected = false,
            stabilized = false
        )
    }
}
````

### `app/src/main/java/com/example/vision/RoiTracker.kt`

````kotlin
package com.example.vision

/**
 * High-level status of automatic Match Masters board ROI tracking.
 */
enum class RoiTrackingStatus(val label: String) {
    SEARCHING("Mencari papan"),
    TRACKING("Menyesuaikan"),
    LOCKED("Terkunci"),
    HOLDING("Menahan posisi"),
    MANUAL("Manual")
}

data class RoiTrackingDecision(
    val status: RoiTrackingStatus,
    val roi: NormalizedRoi,
    val rows: Int,
    val cols: Int,
    val confidence: Int,
    val reason: String,
    val roiShiftedSignificantly: Boolean,
    val shouldClearRecommendations: Boolean,
    val shouldPersist: Boolean
)

/**
 * Multi-frame temporal ROI tracker with:
 * - 2-frame confirmation before locking or accepting large jumps.
 * - EMA smoothing for gentle board drift without jitter.
 * - Anti-ping-pong hysteresis & cooldown against competing candidates.
 * - Short animation/popup HOLD tolerance before returning to SEARCHING and clearing stale arrows.
 * - Throttled persistence signal (only when LOCKED and meaningfully moved).
 */
class RoiTracker(
    initialRoi: NormalizedRoi = NormalizedRoi.DEFAULT_PORTRAIT,
    initialRows: Int = 7,
    initialCols: Int = 7
) {
    private var committedRoi: NormalizedRoi = initialRoi.clamped()
    private var lastPersistedRoi: NormalizedRoi = initialRoi.clamped()
    private var committedRows: Int = initialRows.coerceIn(5, 9)
    private var committedCols: Int = initialCols.coerceIn(5, 9)
    private var status: RoiTrackingStatus = RoiTrackingStatus.SEARCHING
    private var lastConfidence: Int = 0
    private var pendingRoi: NormalizedRoi? = null
    private var pendingRows: Int = 7
    private var pendingCols: Int = 7
    private var pendingConfidence: Int = 0
    private var pendingStreak: Int = 0
    private var missStreak: Int = 0
    private var lastLargeJumpTimeMs: Long = 0L
    private var lastPersistTimeMs: Long = 0L

    fun syncManualRoi(roi: NormalizedRoi, rows: Int = committedRows, cols: Int = committedCols) {
        committedRoi = roi.clamped()
        lastPersistedRoi = committedRoi
        committedRows = rows.coerceIn(5, 9)
        committedCols = cols.coerceIn(5, 9)
        pendingRoi = null
        pendingStreak = 0
        missStreak = 0
        status = RoiTrackingStatus.MANUAL
    }

    fun resumeAuto(currentRoi: NormalizedRoi = committedRoi) {
        committedRoi = currentRoi.clamped()
        pendingRoi = null
        pendingStreak = 0
        missStreak = 0
        status = RoiTrackingStatus.SEARCHING
    }

    fun reset(initialRoi: NormalizedRoi = committedRoi) {
        committedRoi = initialRoi.clamped()
        pendingRoi = null
        pendingStreak = 0
        missStreak = 0
        lastConfidence = 0
        lastLargeJumpTimeMs = 0L
        status = RoiTrackingStatus.SEARCHING
    }

    fun observe(
        result: CalibrationResult,
        autoEnabled: Boolean,
        nowMs: Long
    ): RoiTrackingDecision {
        if (!autoEnabled) {
            status = RoiTrackingStatus.MANUAL
            return RoiTrackingDecision(
                status = RoiTrackingStatus.MANUAL,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = if (result.found) result.confidence else lastConfidence,
                reason = "Pelacakan otomatis dijeda (Manual)",
                roiShiftedSignificantly = false,
                shouldClearRecommendations = false,
                shouldPersist = false
            )
        }

        val candidateRoi = result.roi?.takeIf { it.isValid() }?.clamped()
        if (!result.found || candidateRoi == null) {
            pendingRoi = null
            pendingStreak = 0
            missStreak++

            return if (status == RoiTrackingStatus.LOCKED || status == RoiTrackingStatus.HOLDING || status == RoiTrackingStatus.TRACKING) {
                if (missStreak <= 3) {
                    status = RoiTrackingStatus.HOLDING
                    RoiTrackingDecision(
                        status = status,
                        roi = committedRoi,
                        rows = committedRows,
                        cols = committedCols,
                        confidence = lastConfidence,
                        reason = "Tertutup sementara — menahan posisi",
                        roiShiftedSignificantly = false,
                        shouldClearRecommendations = false,
                        shouldPersist = false
                    )
                } else {
                    status = RoiTrackingStatus.SEARCHING
                    lastConfidence = 0
                    RoiTrackingDecision(
                        status = status,
                        roi = committedRoi,
                        rows = committedRows,
                        cols = committedCols,
                        confidence = 0,
                        reason = result.reason,
                        roiShiftedSignificantly = false,
                        shouldClearRecommendations = true,
                        shouldPersist = false
                    )
                }
            } else {
                status = RoiTrackingStatus.SEARCHING
                lastConfidence = result.confidence.coerceIn(0, 49)
                RoiTrackingDecision(
                    status = status,
                    roi = committedRoi,
                    rows = committedRows,
                    cols = committedCols,
                    confidence = lastConfidence,
                    reason = result.reason,
                    roiShiftedSignificantly = false,
                    shouldClearRecommendations = true,
                    shouldPersist = false
                )
            }
        }

        // Valid candidate found
        missStreak = 0
        val delta = candidateRoi.maxEdgeDelta(committedRoi)
        val prevCommitted = committedRoi

        // Case 1: Already locked and virtually identical -> absorb micro-jitter
        if (status == RoiTrackingStatus.LOCKED && delta <= 0.012f) {
            lastConfidence = maxOf(result.confidence, (lastConfidence * 0.7f + result.confidence * 0.3f).toInt())
            pendingRoi = null
            pendingStreak = 0
            return RoiTrackingDecision(
                status = RoiTrackingStatus.LOCKED,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = lastConfidence,
                reason = "Papan terkunci (${committedRows}×${committedCols})",
                roiShiftedSignificantly = false,
                shouldClearRecommendations = false,
                shouldPersist = false
            )
        }

        // Case 2: Already locked with small drift -> smooth EMA adjustment
        if ((status == RoiTrackingStatus.LOCKED || status == RoiTrackingStatus.HOLDING) && delta <= 0.055f) {
            committedRoi = committedRoi.lerpTo(candidateRoi, 0.42f)
            committedRows = result.estimatedRows.coerceIn(5, 9)
            committedCols = result.estimatedCols.coerceIn(5, 9)
            lastConfidence = result.confidence
            status = RoiTrackingStatus.LOCKED
            pendingRoi = null
            pendingStreak = 0
            val shifted = committedRoi.maxEdgeDelta(prevCommitted) > 0.030f
            val shouldPersist = shouldPersistNow(committedRoi, nowMs)
            return RoiTrackingDecision(
                status = status,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = lastConfidence,
                reason = "Papan terkunci (${committedRows}×${committedCols})",
                roiShiftedSignificantly = shifted,
                shouldClearRecommendations = false,
                shouldPersist = shouldPersist
            )
        }

        // Case 3: Initial lock OR large jump -> require 2 consistent frames + anti-ping-pong cooldown
        val inCooldown = status == RoiTrackingStatus.LOCKED && (nowMs - lastLargeJumpTimeMs) < 900L
        val scoreAdvantageOk = status != RoiTrackingStatus.LOCKED ||
            result.confidence >= (lastConfidence - 8) ||
            !inCooldown

        if (!scoreAdvantageOk) {
            return RoiTrackingDecision(
                status = RoiTrackingStatus.LOCKED,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = lastConfidence,
                reason = "Papan terkunci (${committedRows}×${committedCols})",
                roiShiftedSignificantly = false,
                shouldClearRecommendations = false,
                shouldPersist = false
            )
        }

        val prevPending = pendingRoi
        if (prevPending != null && AutoBoardCalibrator.isRoughlyConsistent(prevPending, candidateRoi, tol = 0.045f)) {
            pendingStreak++
            pendingRoi = prevPending.lerpTo(candidateRoi, 0.55f)
            pendingRows = result.estimatedRows.coerceIn(5, 9)
            pendingCols = result.estimatedCols.coerceIn(5, 9)
            pendingConfidence = maxOf(pendingConfidence, result.confidence)
        } else {
            pendingRoi = candidateRoi
            pendingRows = result.estimatedRows.coerceIn(5, 9)
            pendingCols = result.estimatedCols.coerceIn(5, 9)
            pendingConfidence = result.confidence
            pendingStreak = 1
        }

        val neededStreak = if (inCooldown) 3 else 2
        return if (pendingStreak >= neededStreak) {
            val target = pendingRoi ?: candidateRoi
            val shifted = target.maxEdgeDelta(prevCommitted) > 0.030f
            committedRoi = target.clamped()
            committedRows = pendingRows
            committedCols = pendingCols
            lastConfidence = pendingConfidence
            lastLargeJumpTimeMs = nowMs
            pendingRoi = null
            pendingStreak = 0
            status = RoiTrackingStatus.LOCKED
            val shouldPersist = shouldPersistNow(committedRoi, nowMs)
            RoiTrackingDecision(
                status = RoiTrackingStatus.LOCKED,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = lastConfidence,
                reason = "Papan terkunci (${committedRows}×${committedCols})",
                roiShiftedSignificantly = shifted,
                shouldClearRecommendations = false,
                shouldPersist = shouldPersist
            )
        } else {
            status = RoiTrackingStatus.TRACKING
            RoiTrackingDecision(
                status = RoiTrackingStatus.TRACKING,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = result.confidence,
                reason = "Menyesuaikan posisi papan...",
                roiShiftedSignificantly = false,
                shouldClearRecommendations = false,
                shouldPersist = false
            )
        }
    }

    private fun shouldPersistNow(candidate: NormalizedRoi, nowMs: Long): Boolean {
        val movedEnough = candidate.maxEdgeDelta(lastPersistedRoi) > 0.015f
        val cooldownDone = lastPersistTimeMs == 0L || (nowMs - lastPersistTimeMs) >= 3_000L
        return if (movedEnough && cooldownDone) {
            lastPersistedRoi = candidate
            lastPersistTimeMs = nowMs
            true
        } else {
            false
        }
    }
}
````

### `app/src/main/java/com/example/vision/SpecialDetector.kt`

````kotlin
package com.example.vision

import com.example.model.PieceColor
import com.example.model.SpecialType
import kotlin.math.abs

/**
 * Lightweight crop heuristics detecting major Match Masters special pieces
 * (Arrow H/V, Bomb, Lightning, Crosshair, Mushroom). Uncertain crops fall back
 * safely to null (base color + uncertainKind flag) rather than guessing.
 */
data class SpecialDetection(
    val type: SpecialType?,
    val confidence: Float
)

object SpecialDetector {

    fun detect(
        argbPixels: IntArray,
        imageWidth: Int,
        imageHeight: Int,
        left: Int,
        top: Int,
        cellW: Int,
        cellH: Int,
        baseColor: PieceColor?,
        detectMushrooms: Boolean
    ): SpecialDetection {
        if (cellW < 14 || cellH < 14) return SpecialDetection(null, 0f)
        val cx = left + cellW / 2
        val cy = top + cellH / 2
        val halfW = cellW / 2
        val halfH = cellH / 2

        var brightCore = 0
        var darkRing = 0
        var hWhiteCount = 0
        var vWhiteCount = 0
        var crystalCount = 0
        var topCapColored = 0
        var bottomStemPale = 0
        var totalCap = 0
        var totalStem = 0
        var totalCore = 0
        var totalRing = 0
        var totalAxisH = 0
        var totalAxisV = 0

        for (y in top until (top + cellH).coerceAtMost(imageHeight)) {
            if (y < 0) continue
            val dy = (y - cy).toFloat() / halfH.coerceAtLeast(1)
            val rowOff = y * imageWidth
            for (x in left until (left + cellW).coerceAtMost(imageWidth)) {
                if (x < 0) continue
                val dx = (x - cx).toFloat() / halfW.coerceAtLeast(1)
                val hsv = HsvClassifier.rgbToHsv(argbPixels[rowOff + x])

                val rSq = dx * dx + dy * dy
                if (rSq < 0.16f) {
                    totalCore++
                    if (hsv.v > 0.88f && hsv.s < 0.30f) brightCore++
                    if (hsv.v > 0.78f && hsv.s in 0.25f..0.75f && (hsv.h in 175f..215f || hsv.h in 295f..335f)) {
                        crystalCount++
                    }
                } else if (rSq in 0.42f..0.72f) {
                    totalRing++
                    if (hsv.v < 0.30f) darkRing++
                }
                if (abs(dy) < 0.16f && abs(dx) in 0.28f..0.80f) {
                    totalAxisH++
                    if (hsv.v > 0.90f && hsv.s < 0.22f) hWhiteCount++
                }
                if (abs(dx) < 0.16f && abs(dy) in 0.28f..0.80f) {
                    totalAxisV++
                    if (hsv.v > 0.90f && hsv.s < 0.22f) vWhiteCount++
                }
                if (detectMushrooms) {
                    if (dy in -0.58f..-0.05f && abs(dx) < 0.55f) {
                        totalCap++
                        if (hsv.s > 0.45f && hsv.v > 0.45f) topCapColored++
                    }
                    if (dy in 0.08f..0.58f && abs(dx) < 0.28f) {
                        totalStem++
                        if (hsv.s < 0.32f && hsv.v > 0.62f) bottomStemPale++
                    }
                }
            }
        }

        val coreBrightRatio = brightCore.toFloat() / totalCore.coerceAtLeast(1)
        val ringDarkRatio = darkRing.toFloat() / totalRing.coerceAtLeast(1)
        val hArrowRatio = hWhiteCount.toFloat() / totalAxisH.coerceAtLeast(1)
        val vArrowRatio = vWhiteCount.toFloat() / totalAxisV.coerceAtLeast(1)
        val crystalRatio = crystalCount.toFloat() / totalCore.coerceAtLeast(1)
        val capRatio = topCapColored.toFloat() / totalCap.coerceAtLeast(1)
        val stemRatio = bottomStemPale.toFloat() / totalStem.coerceAtLeast(1)

        return when {
            detectMushrooms && totalCap >= 12 && totalStem >= 6 && capRatio >= 0.38f && stemRatio >= 0.32f && baseColor != PieceColor.WHITE -> {
                SpecialDetection(SpecialType.MUSHROOM, 0.78f)
            }
            // Bomb signature: dark casing around bright specular core
            ringDarkRatio > 0.52f && coreBrightRatio > 0.38f -> {
                SpecialDetection(SpecialType.BOMB, 0.80f)
            }
            // Crosshair signature: bright lines spanning both axes inside a darker rim
            ringDarkRatio > 0.36f && hArrowRatio > 0.45f && vArrowRatio > 0.45f -> {
                SpecialDetection(SpecialType.CROSSHAIR, 0.75f)
            }
            // Lightning signature: intense bright core spanning both axes
            coreBrightRatio > 0.74f && hArrowRatio > 0.40f && vArrowRatio > 0.40f -> {
                SpecialDetection(SpecialType.LIGHTNING, 0.76f)
            }
            // Crystal signature (neutral/colorless core with cyan/magenta crystal gleam)
            baseColor == null && crystalRatio > 0.60f && ringDarkRatio > 0.25f -> {
                SpecialDetection(SpecialType.CRYSTAL, 0.74f)
            }
            // Directional arrows: crisp bright white bar along one dominant axis only
            baseColor != PieceColor.WHITE && hArrowRatio > 0.58f && vArrowRatio < 0.20f -> {
                SpecialDetection(SpecialType.ARROW_H, 0.75f)
            }
            baseColor != PieceColor.WHITE && vArrowRatio > 0.58f && hArrowRatio < 0.20f -> {
                SpecialDetection(SpecialType.ARROW_V, 0.75f)
            }
            else -> SpecialDetection(null, 0f)
        }
    }
}
````

### `app/src/main/res/drawable/ic_launcher_background.xml`

````xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#101519" />
</shape>
````

### `app/src/main/res/drawable/ic_launcher_foreground.xml`

````xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:width="66dp"
        android:height="66dp"
        android:drawable="@drawable/solo_advisor_icon_1798542246559"
        android:gravity="center" />
</layer-list>
````

### `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`

````xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
````

### `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`

````xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
````

### `app/src/main/res/values/colors.xml`

````xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="obsidian_bg">#0E1116</color>
    <color name="surface_base">#171C24</color>
    <color name="surface_elevated">#212834</color>
    <color name="accent_cyan">#38BDF8</color>
    <color name="accent_amber">#FBBF24</color>
    <color name="accent_orange">#FB923C</color>
    <color name="text_primary">#F1F5F9</color>
    <color name="text_muted">#94A3B8</color>
</resources>
````

### `app/src/main/res/values/strings.xml`

````xml
<resources>
    <string name="app_name">Match Masters Advisor</string>
    <string name="app_tagline">Pendamping baca-saja untuk Solo, PvP Harian, dan Format Khusus</string>
    <string name="cd_app_logo">Ikon Match Masters Advisor</string>
    <string name="cd_permissions_icon">Izin dan risiko fair-play</string>
    <string name="cd_settings_icon">Pengaturan lanjutan</string>
    <string name="cd_close_sheet">Tutup panel</string>
    <string name="cd_board_preview">Pratinjau papan terakhir</string>
    <string name="cd_toggle_lock">Kunci nilai manual</string>
    <string name="cd_increment_value">Tambah nilai</string>
    <string name="cd_decrement_value">Kurangi nilai</string>
    <string name="cd_peek_overlay">Sembunyikan sementara penanda overlay</string>
    <string name="cd_drag_control">Geser posisi kontrol overlay</string>
    <string name="cd_pick_screenshot">Uji screenshot dari galeri</string>

    <string name="action_start_overlay">Mulai Overlay</string>
    <string name="action_start_overlay_locked">Mulai Overlay (Terkunci)</string>
    <string name="wizard_locked_banner">Lengkapi Wizard (%1$s) sebelum Mulai Overlay</string>
    <string name="action_complete_wizard">Lengkapi</string>
    <string name="action_stop_overlay">Hentikan Overlay</string>
    <string name="action_calibrate">Kalibrasi</string>
    <string name="action_manual">Papan Manual</string>
    <string name="action_pair">Inventaris</string>
    <string name="action_test_screenshot">Uji Screenshot</string>
    <string name="action_export_backup">Ekspor JSON</string>
    <string name="action_import_backup">Impor JSON</string>
    <string name="action_release_all_locks">Lepas Semua Kunci</string>
    <string name="action_apply_and_learn">Terapkan &amp; Latih</string>
    <string name="action_cancel">Batal</string>
    <string name="action_understand">Saya Mengerti</string>
    <string name="action_compute_top5">Hitung Top 5</string>
    <string name="action_reset_confirm">Reset Kalibrasi</string>

    <string name="fair_play_title">Pemberitahuan Fair-Play</string>
    <string name="fair_play_body">Match Masters Advisor hanya membaca layar (MediaProjection &amp; Photo Picker). Tidak ada auto-tap, tidak ada pembacaan memori game, tidak ada AccessibilityService, dan tidak ada izin INTERNET. Kebijakan Candivore melarang perangkat lunak pihak ketiga yang memanipulasi gameplay; penggunaan tetap menjadi keputusan Anda, terutama pada mode PvP.</string>
    <string name="status_waiting_board">Menunggu papan terbuka…</string>
    <string name="status_waiting_turn">Menunggu giliran pemain…</string>
    <string name="status_game_over">0 langkah — Game Over</string>
    <string name="status_dead_board">Papan buntu — gabung special atau pakai Shuffle</string>
    <string name="status_flag_secure">Tangkapan gelap/diblokir (FLAG_SECURE). Gunakan Manual atau Uji Screenshot.</string>
    <string name="msg_no_recommendations">Belum ada rekomendasi. Mulai Overlay, uji 1 screenshot, atau buka panel Manual.</string>
    <string name="msg_pair_ideal_default">Inventaris belum diatur — menampilkan pasangan ideal terbaik.</string>
    <string name="msg_backup_exported">Cadangan kalibrasi JSON berhasil diekspor.</string>
    <string name="msg_backup_imported">Cadangan kalibrasi JSON berhasil dipulihkan.</string>
    <string name="msg_backup_failed">Gagal memproses file cadangan JSON.</string>
    <string name="msg_reset_done">Kalibrasi berhasil direset ke nilai bawaan.</string>
    <string name="notification_channel_name">Tangkapan Layar Aktif</string>
    <string name="notification_title">Match Masters Advisor aktif</string>
    <string name="notification_text">Membaca papan secara lokal (baca-saja).</string>
    <string name="btn_stop_overlay">Stop</string>
    <string name="action_open_guide">Panduan Visual</string>
    <string name="action_load_demo">Muat Contoh Papan</string>
    <string name="action_go_to_game">Ke Game</string>
    <string name="action_reset_control_pos">Reset Posisi Bar Melayang</string>
    <string name="msg_demo_loaded">Contoh papan 7×7 dimuat. Ketuk sel manapun untuk latihan koreksi.</string>
    <string name="msg_control_pos_reset">Posisi bar kontrol melayang dikembalikan ke kanan atas.</string>
</resources>
````

### `app/src/main/res/values/themes.xml`

````xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.MyApplication" parent="android:Theme.Material.NoActionBar">
        <item name="android:windowBackground">#0E1116</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
    </style>
</resources>
````

### `app/src/main/res/xml/backup_rules.xml`

````xml
<?xml version="1.0" encoding="utf-8"?><!--
   Sample backup rules file; uncomment and customize as necessary.
   See https://developer.android.com/guide/topics/data/autobackup
   for details.
   Note: This file is ignored for devices older than API 31
   See https://developer.android.com/about/versions/12/backup-restore
-->
<full-backup-content>
    <!--
   <include domain="sharedpref" path="."/>
   <exclude domain="sharedpref" path="device.xml"/>
-->
</full-backup-content>
````

### `app/src/main/res/xml/data_extraction_rules.xml`

````xml
<?xml version="1.0" encoding="utf-8"?><!--
   Sample data extraction rules file; uncomment and customize as necessary.
   See https://developer.android.com/about/versions/12/backup-restore#xml-changes
   for details.
-->
<data-extraction-rules>
    <cloud-backup>
        <!-- TODO: Use <include> and <exclude> to control what is backed up.
        <include .../>
        <exclude .../>
        -->
    </cloud-backup>
    <!--
    <device-transfer>
        <include .../>
        <exclude .../>
    </device-transfer>
    -->
</data-extraction-rules>
````

### `app/src/test/java/com/example/AutoBoardTrackingTest.kt`

````kotlin
package com.example

import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.vision.AutoBoardCalibrator
import com.example.vision.CalibrationResult
import com.example.vision.NormalizedRoi
import com.example.vision.RoiTracker
import com.example.vision.RoiTrackingStatus
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoBoardTrackingTest {

    private val tileColors = intArrayOf(
        0xFFE53935.toInt(), // Red
        0xFF1E88E5.toInt(), // Blue
        0xFF43A047.toInt(), // Green
        0xFFFDD835.toInt(), // Yellow
        0xFF8E24AA.toInt(), // Purple
        0xFFFB8C00.toInt()  // Orange
    )

    private fun paintBoard(
        pixels: IntArray,
        w: Int,
        h: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        rows: Int = 7,
        cols: Int = 7,
        gapPx: Int = 3,
        palette: IntArray = tileColors
    ) {
        val cw = (right - left).toFloat() / cols
        val ch = (bottom - top).toFloat() / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val color = palette[(r * 3 + c * 2) % palette.size]
                val x0 = (left + c * cw).toInt() + gapPx
                val y0 = (top + r * ch).toInt() + gapPx
                val x1 = (left + (c + 1) * cw).toInt() - gapPx
                val y1 = (top + (r + 1) * ch).toInt() - gapPx
                for (y in y0.coerceAtLeast(0) until y1.coerceAtMost(h)) {
                    val off = y * w
                    for (x in x0.coerceAtLeast(0) until x1.coerceAtMost(w)) {
                        pixels[off + x] = color
                    }
                }
            }
        }
    }

    private fun fillRect(pixels: IntArray, w: Int, h: Int, l: Int, t: Int, r: Int, b: Int, color: Int) {
        for (y in t.coerceAtLeast(0) until b.coerceAtMost(h)) {
            val off = y * w
            for (x in l.coerceAtLeast(0) until r.coerceAtMost(w)) {
                pixels[off + x] = color
            }
        }
    }

    @Test
    fun detectsBoardAccuratelyDespiteBrightHudAndAvatars() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF1A2230.toInt() }

        // Noisy vivid HUD avatars/banners at top and bottom boosters outside board
        fillRect(pixels, w, h, 8, 28, 90, 96, 0xFFFF2266.toInt())
        fillRect(pixels, w, h, 260, 28, 352, 96, 0xFF22DDFF.toInt())
        fillRect(pixels, w, h, 18, 665, 115, 735, 0xFFFFCC00.toInt())
        fillRect(pixels, w, h, 240, 665, 345, 735, 0xFF44FF55.toInt())

        // Actual centered 7x7 Match Masters board
        val bl = 24
        val bt = 200
        val br = 336
        val bb = 512
        paintBoard(pixels, w, h, bl, bt, br, bb, rows = 7, cols = 7, gapPx = 3)

        val res = AutoBoardCalibrator.calibrate(pixels, w, h, allowGridEstimation = true)
        assertTrue("Expected board to be found: ${res.reason}", res.found)
        val roi = res.roi
        assertNotNull(roi)
        assertTrue("Confidence should be solid: ${res.confidence}", res.confidence >= 55)
        assertTrue("left off: ${roi!!.left}", abs(roi.left - bl.toFloat() / w) < 0.06f)
        assertTrue("right off: ${roi.right}", abs(roi.right - br.toFloat() / w) < 0.06f)
        assertTrue("top off: ${roi.top}", abs(roi.top - bt.toFloat() / h) < 0.06f)
        assertTrue("bottom off: ${roi.bottom}", abs(roi.bottom - bb.toFloat() / h) < 0.06f)
    }

    @Test
    fun rejectsHorizontalRainbowBanner() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF141821.toInt() }
        // Wide thin rainbow banner (aspect ~4.5:1)
        for (i in 0 until 6) {
            fillRect(pixels, w, h, 10 + i * 56, 260, 64 + i * 56, 336, tileColors[i])
        }
        val res = AutoBoardCalibrator.calibrate(pixels, w, h)
        assertFalse("Banner should be rejected", res.found)
    }

    @Test
    fun detectsDarkThemedBoardWithWhiteEdgeTiles() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF0E121B.toInt() }
        val themedPalette = intArrayOf(
            0xFF396B99.toInt(),
            0xFF2F8A6E.toInt(),
            0xFF8C3B5E.toInt(),
            0xFF9C7B32.toInt(),
            0xFF5D4696.toInt(),
            0xFFEBEFF5.toInt() // White tile
        )
        paintBoard(pixels, w, h, 28, 220, 332, 524, rows = 7, cols = 7, gapPx = 3, palette = themedPalette)
        val res = AutoBoardCalibrator.calibrate(pixels, w, h)
        assertTrue("Themed dark board should still be detected: ${res.reason}", res.found)
    }

    @Test
    fun ignoresSelfOcclusionMaskOverCorner() {
        val w = 360
        val h = 760
        val pixels = IntArray(w * h) { 0xFF181E2A.toInt() }
        paintBoard(pixels, w, h, 24, 210, 336, 522, rows = 7, cols = 7, gapPx = 3)
        // Bright floating overlay bar overlapping top-right of screen/board edge
        fillRect(pixels, w, h, 220, 175, 355, 238, 0xFFFBBF24.toInt())
        val mask = NormalizedRoi(220f / w, 175f / h, 355f / w, 238f / h)
        val res = AutoBoardCalibrator.calibrate(pixels, w, h, excludeRect = mask)
        assertTrue("Board should be found despite masked overlay bar: ${res.reason}", res.found)
        assertTrue("top should stay near board top: ${res.roi!!.top}", abs(res.roi.top - 210f / h) < 0.07f)
    }

    @Test
    fun trackerFollowsBoardShiftAndHoldsDuringBriefPopupThenClearsInLobby() {
        val tracker = RoiTracker(NormalizedRoi(0.05f, 0.15f, 0.95f, 0.55f))
        val boardA = CalibrationResult(true, NormalizedRoi(0.06f, 0.25f, 0.94f, 0.65f), 7, 7, 88, "ok")
        val boardB = CalibrationResult(true, NormalizedRoi(0.06f, 0.42f, 0.94f, 0.82f), 7, 7, 90, "ok")
        val miss = CalibrationResult(false, null, confidence = 0, reason = "Menunggu papan")

        // Initial lock takes 2 frames
        val d1 = tracker.observe(boardA, autoEnabled = true, nowMs = 1_000L)
        assertEquals(RoiTrackingStatus.TRACKING, d1.status)
        val d2 = tracker.observe(boardA, autoEnabled = true, nowMs = 1_400L)
        assertEquals(RoiTrackingStatus.LOCKED, d2.status)
        assertTrue("Initial large shift should trigger reset signal", d2.roiShiftedSignificantly)
        assertTrue("Initial lock should persist", d2.shouldPersist)

        // Board shifts 17% down -> confirmed in 2 frames
        val s1 = tracker.observe(boardB, autoEnabled = true, nowMs = 3_000L)
        assertEquals(RoiTrackingStatus.TRACKING, s1.status)
        val s2 = tracker.observe(boardB, autoEnabled = true, nowMs = 3_400L)
        assertEquals(RoiTrackingStatus.LOCKED, s2.status)
        assertTrue("Shifted ROI should follow boardB", abs(s2.roi.top - 0.42f) < 0.03f)
        assertTrue(s2.roiShiftedSignificantly)

        // Brief popup misses (1..3) -> HOLDING, arrows not cleared yet
        val h1 = tracker.observe(miss, autoEnabled = true, nowMs = 4_000L)
        assertEquals(RoiTrackingStatus.HOLDING, h1.status)
        assertFalse(h1.shouldClearRecommendations)
        tracker.observe(miss, autoEnabled = true, nowMs = 4_400L)
        tracker.observe(miss, autoEnabled = true, nowMs = 4_800L)

        // 4th consecutive miss -> SEARCHING and stale arrows cleared
        val lost = tracker.observe(miss, autoEnabled = true, nowMs = 5_200L)
        assertEquals(RoiTrackingStatus.SEARCHING, lost.status)
        assertTrue(lost.shouldClearRecommendations)
    }

    @Test
    fun trackerAntiPingPongResistsLowerScoreCompetingCandidateDuringCooldown() {
        val tracker = RoiTracker()
        val main = CalibrationResult(true, NormalizedRoi(0.06f, 0.25f, 0.94f, 0.65f), 7, 7, 92, "ok")
        val decoy = CalibrationResult(true, NormalizedRoi(0.10f, 0.40f, 0.90f, 0.80f), 7, 7, 65, "decoy")

        tracker.observe(main, autoEnabled = true, nowMs = 1_000L)
        val locked = tracker.observe(main, autoEnabled = true, nowMs = 1_400L)
        assertEquals(RoiTrackingStatus.LOCKED, locked.status)

        // Lower-score decoy during 900ms cooldown must NOT steal lock
        val resisted = tracker.observe(decoy, autoEnabled = true, nowMs = 1_800L)
        assertEquals(RoiTrackingStatus.LOCKED, resisted.status)
        assertTrue(abs(resisted.roi.top - 0.25f) < 0.02f)
    }

    @Test
    fun extremeAndNanInputsDoNotCrash() {
        val empty = AutoBoardCalibrator.calibrate(IntArray(0), 0, 0)
        assertFalse(empty.found)

        val black = AutoBoardCalibrator.calibrate(IntArray(200 * 300) { 0xFF000000.toInt() }, 200, 300)
        assertFalse(black.found)

        val badRoi = NormalizedRoi(Float.NaN, 0.9f, Float.POSITIVE_INFINITY, 0.1f).clamped()
        assertTrue(badRoi.isValid())
        assertTrue(badRoi.left < badRoi.right)
        assertTrue(badRoi.top < badRoi.bottom)
    }

    @Test
    fun calibrationCodecRoundTripsAutoTrackAndResolutionProfiles() {
        val key = CalibrationSnapshot.resolutionKey(1080, 2400)
        val orig = CalibrationSnapshot(
            autoTrackRoiEnabled = false,
            roiProfiles = mapOf(
                key to NormalizedRoi(0.05f, 0.23f, 0.95f, 0.74f),
                "landscape_2400x1080" to NormalizedRoi(0.28f, 0.12f, 0.72f, 0.88f)
            )
        )
        val encoded = CalibrationJsonCodec.encode(orig)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertFalse(decoded!!.autoTrackRoiEnabled)
        assertEquals(2, decoded.roiProfiles.size)
        assertEquals(0.23f, decoded.roiForProfile(key).top, 0.001f)
    }

    @Test
    fun hudOcrParserReadsTimeLeftWithoutLeakingIntoMoves() {
        val parsed = com.example.vision.HudOcrParser.parse("0   0   Time Left: 102", isPvP = true)
        assertEquals(102, parsed.timerSeconds)
        assertEquals(null, parsed.movesRemaining)
    }

    @Test
    fun realMatchMastersScreenshotDetectsExactLatticePipsAndColors() {
        val candidates = listOf(
            java.io.File("../public/assets/aistudio/Screenshot_2026-12-30-16-04-56-611_com.funtomic.matchmasters_07f95c7d.jpg"),
            java.io.File("public/assets/aistudio/Screenshot_2026-12-30-16-04-56-611_com.funtomic.matchmasters_07f95c7d.jpg")
        )
        val file = candidates.firstOrNull { it.exists() } ?: return
        val img = javax.imageio.ImageIO.read(file)
        val w = img.width
        val h = img.height
        val pixels = IntArray(w * h)
        img.getRGB(0, 0, w, h, pixels, 0, w)

        val cal = AutoBoardCalibrator.calibrate(pixels, w, h, allowGridEstimation = true)
        println("REAL SCREENSHOT CAL: found=${cal.found} roi=${cal.roi} grid=${cal.estimatedRows}x${cal.estimatedCols} conf=${cal.confidence} reason=${cal.reason}")
        assertTrue("Real screenshot board must be found: ${cal.reason}", cal.found)
        val roi = cal.roi!!
        assertEquals(7, cal.estimatedRows)
        assertEquals(7, cal.estimatedCols)
        assertTrue("left off: ${roi.left}", abs(roi.left - 0.022f) < 0.02f)
        assertTrue("right off: ${roi.right}", abs(roi.right - 0.976f) < 0.02f)
        assertTrue("top off: ${roi.top}", abs(roi.top - 0.494f) < 0.02f)
        assertTrue("bottom off: ${roi.bottom}", abs(roi.bottom - 0.932f) < 0.02f)

        val pipStrip = com.example.vision.PipReader.autoLocateStrip(pixels, w, h, roi)
        println("REAL SCREENSHOT PIP STRIP: $pipStrip")
        assertNotNull("Cyan move pip strip must be located above Time Left", pipStrip)
        val pipRead = com.example.vision.PipReader.readStrip(pixels, w, h, pipStrip!!)
        println("REAL SCREENSHOT PIP READ: filled=${pipRead.filledCount}/${pipRead.totalSlots} conf=${pipRead.confidence}")
        assertEquals(6, pipRead.totalSlots)
        assertEquals(6, pipRead.filledCount)

        val analysis = com.example.vision.BoardSampler.analyzeGrid(
            argbPixels = pixels,
            imageWidth = w,
            imageHeight = h,
            roi = roi,
            rows = 7,
            cols = 7,
            activePalette = com.example.model.PieceColor.PALETTE_6,
            normalPrototypes = com.example.vision.HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            assistPrototypes = com.example.vision.HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
            assistOption = com.example.model.ColorBlindAssistOption.OFF,
            currentProfile = com.example.vision.ColorProfileKind.NORMAL,
            enableSpecialDetector = false
        )
        val unknowns = analysis.board.cells.count { it is com.example.model.CellContent.Unknown }
        println("REAL SCREENSHOT BOARD unknowns=$unknowns/49")
        for (r in 0 until 7) {
            val rowStr = (0 until 7).joinToString(" ") { c ->
                when (val cell = analysis.board.cellAt(r, c)) {
                    is com.example.model.CellContent.ColorPiece -> cell.color.symbol
                    else -> "?"
                }
            }
            println("ROW $r: $rowStr")
        }
        assertTrue("At least 47/49 tiles should be classified accurately, unknowns=$unknowns", unknowns <= 2)
    }
}
````

### `app/src/test/java/com/example/CatalogAndPairRecommenderTest.kt`

````kotlin
package com.example

import com.example.engine.PairRecommender
import com.example.model.BoosterCatalog
import com.example.model.BoosterTier
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.PerkCatalog
import com.example.model.UserInventoryProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogAndPairRecommenderTest {

    @Test
    fun boosterCatalogHasExactly40BoostersWithValidTierCounts() {
        val all = BoosterCatalog.allBoosters
        assertEquals(40, all.size)
        assertEquals(40, all.map { it.id }.toSet().size)
        assertEquals(3, all.count { it.tier == BoosterTier.BRONZE })
        assertEquals(3, all.count { it.tier == BoosterTier.SILVER })
        assertEquals(6, all.count { it.tier == BoosterTier.GOLD })
        assertEquals(4, all.count { it.tier == BoosterTier.DIAMOND_T1 })
        assertEquals(5, all.count { it.tier == BoosterTier.DIAMOND_T2 })
        assertEquals(5, all.count { it.tier == BoosterTier.DIAMOND_T3 })
        assertEquals(6, all.count { it.tier == BoosterTier.LEGENDARY })
        assertEquals(8, all.count { it.tier == BoosterTier.SE })
        assertTrue(all.all { it.chargeCostBlue == 6 || it.chargeCostBlue == 7 })
    }

    @Test
    fun perkCatalogHas14UniquePerksIncludingMiniBandit() {
        val all = PerkCatalog.allPerks
        assertEquals(14, all.size)
        assertEquals(14, all.map { it.id }.toSet().size)
        assertNotNull(all.firstOrNull { it.id == "mini_bandit" })
        assertFalse(all.any { it.id == "checkerboard" })
    }

    @Test
    fun pairRecommenderTop3EnforcesDistinctBoosters() {
        val results = PairRecommender.recommend(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(),
            inventory = UserInventoryProfile(isConfigured = false, trophyCount = 30_000),
            filterByInventory = false,
            maxResults = 3
        )
        assertEquals(3, results.size)
        assertEquals(3, results.map { it.booster.id }.toSet().size)
    }

    @Test
    fun economyWarningAppearsWithoutShieldOnHighStakes() {
        val results = PairRecommender.recommend(
            mode = GameMode.GOLD_RUSH,
            params = EventParameters(stakesMultiplier = 4, shieldActive = false),
            inventory = UserInventoryProfile(
                isConfigured = false,
                trophyCount = 30_000,
                shieldActive = false,
                stakesMultiplier = 4
            ),
            filterByInventory = false,
            maxResults = 3
        )
        val hasPremium = results.any { it.booster.tier.isPremiumLegends }
        if (hasPremium) {
            assertTrue(results.first { it.booster.tier.isPremiumLegends }.economyWarning != null)
        }
    }

    @Test
    fun trophyGatingRestrictsPerksWhenFilteredByInventory() {
        val inv = UserInventoryProfile(
            isConfigured = true,
            trophyCount = 500,
            ownedBoosterIds = BoosterCatalog.allBoosters.filter { it.tier == BoosterTier.BRONZE }.map { it.id }.toSet()
        )
        val results = PairRecommender.recommend(
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(activeModifiers = setOf(ModifierId.ENERGIZED)),
            inventory = inv,
            filterByInventory = true,
            maxResults = 3
        )
        assertTrue(results.isNotEmpty())
        val unlocked = PerkCatalog.unlockedAt(500)
        assertTrue(results.all { it.perk1.id in unlocked && it.perk2.id in unlocked })
    }
}
````

### `app/src/test/java/com/example/EngineV2Test.kt`

````kotlin
package com.example

import com.example.engine.EvaluationResult
import com.example.engine.MonteCarloRefill
import com.example.engine.RecommendationEngineV2
import com.example.engine.RefillDistribution
import com.example.model.BoardState
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineV2Test {

    @Test
    fun zeroMovesReturnsOutOfMovesInsteadOfFakeSwap() {
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                B B O B
                R G Y P
                O R G Y
                P O R G
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(movesRemaining = 0)
        )
        assertTrue(res is EvaluationResult.OutOfMoves)
    }

    @Test
    fun deadBoardReturnsDeadBoardWithoutFakeSwap() {
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                R G Y P
                O B R G
                Y P O B
                R G Y P
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(movesRemaining = 5)
        )
        assertTrue(res is EvaluationResult.DeadBoard)
    }

    @Test
    fun anyMoveAllowsNonMatchingSwapOnDeadBoard() {
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                R G Y P
                O B R G
                Y P O B
                R G Y P
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(activeModifiers = setOf(ModifierId.ANY_MOVE)),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false)
        )
        assertTrue(res is EvaluationResult.Recommendations)
        val recs = (res as EvaluationResult.Recommendations).moves
        assertTrue(recs.isNotEmpty())
        assertEquals("Any Move", recs.first().badgeTag)
    }

    @Test
    fun lastMovePrefersExtraMoveOverOrdinaryMatch3() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y R P O
                R G Y R Y
                P O R G P
                R R G R O
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(movesRemaining = 1, targetScore = 999),
            killSwitch = KillSwitchConfig(enableMonteCarlo = false)
        )
        assertTrue(res is EvaluationResult.Recommendations)
        val best = (res as EvaluationResult.Recommendations).moves.first()
        assertEquals(0, best.netMoveCost)
        assertTrue(best.badgeTag.contains("LAST!"))
    }

    @Test
    fun cacheHitReScoresContextChangesQuickly() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y R P O
                R G Y R Y
                P O R G P
                O Y G P R
            """.trimIndent()
        )
        val first = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(movesRemaining = 6, currentScore = 0),
            thermalLevel = ThermalLevel.MODERATE
        )
        val second = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = EventParameters(movesRemaining = 1, currentScore = 500, targetScore = 550),
            thermalLevel = ThermalLevel.MODERATE
        )
        assertTrue(first is EvaluationResult.Recommendations)
        assertTrue(second is EvaluationResult.Recommendations)
        assertTrue((second as EvaluationResult.Recommendations).usedCache)
    }

    @Test
    fun uncertainBoardEvidenceIsFlaggedAndConfidenceChangesMissCache() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y R P O
                R G Y R Y
                P O R G P
                O Y G P R
            """.trimIndent()
        )
        val uncertainBoard = board.copy(cells = board.cells.map { cell ->
            when (cell) {
                is com.example.model.CellContent.ColorPiece -> cell.copy(confidence = 0.70f)
                is com.example.model.CellContent.SpecialPiece -> cell.copy(confidence = 0.70f)
                else -> cell
            }
        })
        val params = EventParameters(movesRemaining = 6)
        val noMc = KillSwitchConfig(enableMonteCarlo = false)

        val certain = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.PERFECT_HEIST,
            params = params,
            killSwitch = noMc
        ) as EvaluationResult.Recommendations
        val uncertain = RecommendationEngineV2.evaluate(
            board = uncertainBoard,
            mode = GameMode.PERFECT_HEIST,
            params = params,
            killSwitch = noMc
        ) as EvaluationResult.Recommendations

        assertFalse(certain.usedCache)
        assertFalse("A confidence change must not reuse cached base candidates", uncertain.usedCache)
        assertTrue(uncertain.moves.isNotEmpty())
        assertTrue(uncertain.moves.all { it.uncertainInputCells > 0 })
        assertTrue(uncertain.moves.all { move ->
            move.uncertainties.any { it.contains("Pembacaan sel kurang yakin") }
        })
    }

    @Test
    fun crnMonteCarloIsStrictlyDeterministic() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y R P O
                R G Y R Y
                P O R G P
                O Y G P R
            """.trimIndent()
        )
        val pair = SwapPair(CellCoord(0, 2), CellCoord(1, 2))
        val dist = RefillDistribution(mapOf(PieceColor.BLUE to 20, PieceColor.RED to 15))
        val m1 = MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_STANDARD, EventParameters(),
            sampleCount = 12, refillDistribution = dist, enableBeam2Ply = false, enableExpectimaxPvP = true
        )
        val m2 = MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_STANDARD, EventParameters(),
            sampleCount = 12, refillDistribution = dist, enableBeam2Ply = false, enableExpectimaxPvP = true
        )
        assertEquals(m1.pointsMean, m2.pointsMean, 1e-6)
        assertEquals(m1.pointsP90, m2.pointsP90, 1e-6)
        assertEquals(m1.opponentExpectimaxPenalty, m2.opponentExpectimaxPenalty, 1e-6)
        assertEquals(m1.extraCascadeProbability, m2.extraCascadeProbability, 1e-6)
        assertTrue(m1.extraCascadeProbability in 0.0..1.0)
    }

    @Test
    fun expiredMonteCarloDeadlineDoesNotReportUnfinishedSamples() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B O B B
                G Y R P O
                R G Y R Y
                P O R G P
                O Y G P R
            """.trimIndent()
        )
        val metrics = MonteCarloRefill.evaluateCandidate(
            board = board,
            boardSignature = board.signature(),
            pair = com.example.model.SwapPair(CellCoord(0, 2), CellCoord(1, 2)),
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            sampleCount = 20,
            refillDistribution = RefillDistribution(),
            enableBeam2Ply = true,
            enableExpectimaxPvP = true,
            deadlineNanos = System.nanoTime() - 1
        )

        assertEquals(0, metrics.sampleCount)
        assertEquals(0.0, metrics.pointsMean, 1e-6)
    }

    @Test
    fun dirichletSmoothingNeverProducesZeroWeight() {
        val dist = RefillDistribution(mapOf(PieceColor.RED to 50))
        val weights = dist.weightsFor(PieceColor.PALETTE_6)
        assertTrue(weights.values.all { it > 0.0 })
        assertTrue(weights.getValue(PieceColor.RED) > weights.getValue(PieceColor.BLUE))
    }
}
````

### `app/src/test/java/com/example/MatchAndCascadeTest.kt`

````kotlin
package com.example

import com.example.engine.CascadeSimulator
import com.example.engine.MatchDetector
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchAndCascadeTest {

    @Test
    fun detectsFiveInARowAsLightningAtMovedCell() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                B B B B B
                R G Y P O
                O R G Y P
                P O R G Y
                Y P O R G
            """.trimIndent()
        )
        val preferred = setOf(CellCoord(0, 2))
        val groups = MatchDetector.detect(board, squareMatchEnabled = false, preferredSpawnCells = preferred)
        assertEquals(1, groups.size)
        val g = groups.first()
        assertEquals(SpecialType.LIGHTNING, g.spawnSpecial)
        assertEquals(CellCoord(0, 2), g.spawnCoord)
        assertTrue(g.grantsExtraMove)
    }

    @Test
    fun detectsTShapeAsBombWithoutDoubleCounting() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R R R G Y
                O R P O G
                Y R O G P
                G P Y O R
                O Y G R P
            """.trimIndent()
        )
        val groups = MatchDetector.detect(board)
        assertEquals(1, groups.size)
        val g = groups.first()
        assertEquals(SpecialType.BOMB, g.spawnSpecial)
        assertEquals(5, g.cells.size)
    }

    @Test
    fun detectsSquareMatchAsCrosshairWhenModifierActive() {
        val board = BoardState.fromTokens(
            rows = 4,
            cols = 4,
            tokenGrid = """
                G G R Y
                G G O P
                R O P G
                Y P G R
            """.trimIndent()
        )
        val off = MatchDetector.detect(board, squareMatchEnabled = false)
        assertTrue(off.isEmpty())
        val on = MatchDetector.detect(board, squareMatchEnabled = true)
        assertEquals(1, on.size)
        assertEquals(SpecialType.CROSSHAIR, on.first().spawnSpecial)
    }

    @Test
    fun bfsChainPropagationHandlesAdjacentSpecialsWithoutLooping() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G Y P O
                O AH AV G R
                Y P O R G
                G O R Y P
                P Y G O R
            """.trimIndent()
        )
        val sim = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(1, 1), CellCoord(1, 2)),
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            maxCascadeDepth = 2,
            refillRng = null
        )
        assertTrue(sim.isSpecialComboSwap)
        assertTrue(sim.destroyedCount >= 8)
        assertTrue(sim.triggeredSpecials.isNotEmpty())
    }

    @Test
    fun repeatedRefillCascadeIsCappedAtEightEvenWhenCallerRequestsMore() {
        val board = BoardState.fromTokens(
            rows = 3,
            cols = 3,
            tokenGrid = """
                R G Y
                G Y R
                R R G
            """.trimIndent()
        )
        val sameBoardSeedProvider: (Int, Int, Int, List<PieceColor>, Map<PieceColor, Double>?) -> PieceColor =
            { _, _, _, _, _ -> PieceColor.RED }
        val sim = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(1, 2), CellCoord(2, 2)),
            mode = GameMode.PVP_STANDARD,
            params = EventParameters(),
            maxCascadeDepth = 100,
            crnRefillProvider = sameBoardSeedProvider
        )

        assertEquals(8, sim.cascadeWaves)
        assertEquals(0, sim.guaranteedCascadeWaves)
        assertEquals(8, CascadeSimulator.MAX_CASCADE_DEPTH)
    }

    @Test
    fun historicalDepthsAndEightWaveEngineCompareOnSameBoardAndRefillSeed() {
        val board = BoardState.fromTokens(
            rows = 3,
            cols = 3,
            tokenGrid = """
                R G Y
                G Y R
                R R G
            """.trimIndent()
        )
        val pair = SwapPair(CellCoord(1, 2), CellCoord(2, 2))
        val sameCrnRefill: (Int, Int, Int, List<PieceColor>, Map<PieceColor, Double>?) -> PieceColor =
            { _, _, _, _, _ -> PieceColor.RED }
        val oldEngine = CascadeSimulator.simulateSwap(
            board, pair, GameMode.PVP_STANDARD, EventParameters(), maxCascadeDepth = 2,
            crnRefillProvider = sameCrnRefill
        )
        val newEngine = CascadeSimulator.simulateSwap(
            board, pair, GameMode.PVP_STANDARD, EventParameters(), maxCascadeDepth = 8,
            crnRefillProvider = sameCrnRefill
        )
        assertEquals(2, oldEngine.cascadeWaves)
        assertEquals(8, newEngine.cascadeWaves)

        val oldMc = com.example.engine.MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_STANDARD, EventParameters(),
            sampleCount = 8, refillDistribution = com.example.engine.RefillDistribution(),
            enableBeam2Ply = false, enableExpectimaxPvP = false, maxCascadeDepth = 4
        )
        val newMc = com.example.engine.MonteCarloRefill.evaluateCandidate(
            board, board.signature(), pair, GameMode.PVP_STANDARD, EventParameters(),
            sampleCount = 8, refillDistribution = com.example.engine.RefillDistribution(),
            enableBeam2Ply = false, enableExpectimaxPvP = false, maxCascadeDepth = 8
        )
        assertEquals(8, oldMc.sampleCount)
        assertEquals(8, newMc.sampleCount)
        assertTrue(oldMc.chainDepthP90 <= 4.0)
        assertTrue(newMc.chainDepthP90 <= 8.0)

        val report = File("build/reports/engine-comparison.txt")
        report.parentFile?.mkdirs()
        report.writeText(
            "boardSignature=${board.signature()}\n" +
                "refillSeed=constant RED for deterministic path; CRN seed derived from boardSignature + sampleIndex for MC\n" +
                "deterministic waves: historical-depth-2=${oldEngine.cascadeWaves}, eight-wave=${newEngine.cascadeWaves}\n" +
                "MC depth 4: samples=${oldMc.sampleCount}, meanPoints=${oldMc.pointsMean}, meanWaves=${oldMc.chainDepthMean}, p90Waves=${oldMc.chainDepthP90}, extraCascadeRate=${oldMc.extraCascadeProbability}\n" +
                "MC depth 8: samples=${newMc.sampleCount}, meanPoints=${newMc.pointsMean}, meanWaves=${newMc.chainDepthMean}, p90Waves=${newMc.chainDepthP90}, extraCascadeRate=${newMc.extraCascadeProbability}\n"
        )
    }

    @Test
    fun antiGravityAndScoreRallyCapWorkProperly() {
        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G Y P O
                O R G Y P
                P O R G Y
                Y P O R G
                B B O B Y
            """.trimIndent()
        )
        val swap = SwapPair(CellCoord(4, 2), CellCoord(4, 3))
        val params = EventParameters(
            currentScore = 98,
            targetScore = 100,
            checkpoints = listOf(100),
            activeModifiers = setOf(ModifierId.ANTI_GRAVITY)
        )
        val sim = CascadeSimulator.simulateSwap(
            board = board,
            pair = swap,
            mode = GameMode.SCORE_RALLY,
            params = params,
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(sim.directPoints >= 3)
        assertEquals(1, sim.guaranteedCascadeWaves)
        assertTrue(sim.cappedCheckpointPoints <= 2)
        // Refill at bottom row on anti-gravity should leave Unknown at bottom
        assertTrue(sim.finalBoard.cellAt(4, 0) is CellContent.Unknown || sim.finalBoard.cellAt(4, 1) is CellContent.Unknown)
    }
}
````

### `app/src/test/java/com/example/OfficialCatalogWizardAndStrategyTest.kt`

````kotlin
package com.example

import com.example.capture.LiveCaptureSessionBus
import com.example.engine.CascadeSimulator
import com.example.engine.MatchDetector
import com.example.engine.ModifierRegistry
import com.example.engine.PairRecommender
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvisor
import com.example.model.BoardState
import com.example.model.BoosterCatalog
import com.example.model.CalibrationSnapshot
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.LastSetupSnapshot
import com.example.model.ModifierId
import com.example.model.MoveZone
import com.example.model.MutationLabVariant
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModifierCatalog
import com.example.model.PieceColor
import com.example.model.RiskProfile
import com.example.model.SwapPair
import com.example.model.UserInventoryProfile
import com.example.ui.SetupStep
import com.example.ui.SetupWizardState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfficialCatalogWizardAndStrategyTest {

    @Test
    fun officialCatalogMatchesExactCandivoreCounts() {
        val modes = OfficialModeCatalog.allModes
        val daily = modes.filter { it.isDailyMode }
        val solo = modes.filter { it.isSoloEvent }
        val studio = modes.filter { it.isStudio }
        val mods = OfficialModifierCatalog.allModifiers

        assertEquals(47, daily.size)
        assertEquals(8, solo.size)
        assertEquals(10, studio.size)
        assertEquals(31, mods.size)
        assertEquals(9, mods.count { it.overlappingDailyModeId != null })
        assertTrue(modes.any { it.id == "pvp_standard" && !it.isDailyMode && !it.isSoloEvent })
        assertTrue(modes.any { it.id == "match_rumble" && !it.isDailyMode && !it.isSoloEvent })

        val modIds = mods.map { it.id }.toSet()
        assertFalse(ModifierId.HOT_COLOR in modIds)
        assertFalse(ModifierId.ENERGIZED in modIds)
        assertFalse(ModifierId.COLOR_CRUSH in modIds)
        assertFalse(ModifierId.CRAZY_COLUMNS in modIds)

        val rebalancedCodes = solo.filter { it.hasSoloRebalanceNotice }.map { it.code }.toSet()
        assertEquals(setOf("C1", "C2", "C3", "C4", "C5", "C6"), rebalancedCodes)
    }

    @Test
    fun modifierToggleEnforcesMaxThreeAndConflictAutoSwaps() {
        val s1 = OfficialModifierCatalog.applyModifierToggle(
            current = setOf(ModifierId.FIVE_COLORS, ModifierId.BOOSTED),
            toggled = ModifierId.SEVEN_COLORS,
            overlappingModeModifier = null
        )
        assertEquals(setOf(ModifierId.BOOSTED, ModifierId.SEVEN_COLORS), s1)

        val s2 = OfficialModifierCatalog.applyModifierToggle(
            current = setOf(ModifierId.RED_ALERT),
            toggled = ModifierId.SHARED_ENERGY,
            overlappingModeModifier = null
        )
        assertEquals(setOf(ModifierId.SHARED_ENERGY), s2)

        val s3 = OfficialModifierCatalog.applyModifierToggle(
            current = setOf(ModifierId.FOUR_ROUNDS),
            toggled = ModifierId.SUPER_SPRINT,
            overlappingModeModifier = null
        )
        assertEquals(setOf(ModifierId.SUPER_SPRINT), s3)

        val three = setOf(ModifierId.ANY_MOVE, ModifierId.BOOSTED, ModifierId.GIMME_GREENS)
        val attemptFourth = OfficialModifierCatalog.applyModifierToggle(
            current = three,
            toggled = ModifierId.RAINBOW,
            overlappingModeModifier = null
        )
        assertEquals(three, attemptFourth)

        val withOverlap = OfficialModifierCatalog.applyModifierToggle(
            current = setOf(ModifierId.FIVE_COLORS, ModifierId.ANY_MOVE, ModifierId.BOOSTED),
            toggled = ModifierId.GIMME_GREENS,
            overlappingModeModifier = ModifierId.FIVE_COLORS
        )
        assertTrue(ModifierId.GIMME_GREENS in withOverlap)
    }

    @Test
    fun strategyProfileResolverTranslatesSpecialModePhysics() {
        val showdown = StrategyProfileResolver.resolve(
            GameMode.SHOWDOWN,
            EventParameters(selectedOfficialModeId = "showdown")
        )
        assertTrue(showdown.isIndependentBoard)
        assertFalse(showdown.useOpponentExpectimax)

        val bestTurn = StrategyProfileResolver.resolve(
            GameMode.BEST_TURN_WINS,
            EventParameters(selectedOfficialModeId = "best_turn_wins")
        )
        assertEquals(RiskProfile.OPPORTUNISTIC, bestTurn.defaultRiskProfile)

        val plunderPvp = StrategyProfileResolver.resolve(
            GameMode.PVP_DAILY,
            EventParameters(selectedOfficialModeId = "plunder_pirates")
        )
        assertEquals(5, plunderPvp.blunderOrChestChargeValue)

        val mutationRumble = StrategyProfileResolver.resolve(
            GameMode.MUTATION_LAB,
            EventParameters(
                selectedOfficialModeId = "mutation_lab_daily",
                mutationLabVariant = MutationLabVariant.RUMBLE
            )
        )
        assertTrue(mutationRumble.isTimerContinuous)
        assertTrue(mutationRumble.hardZeroSecondLockout)

        val rumble = StrategyProfileResolver.resolve(
            GameMode.MATCH_RUMBLE,
            EventParameters(selectedOfficialModeId = "match_rumble")
        )
        assertTrue(rumble.hardZeroSecondLockout)
        assertTrue(rumble.isTimerContinuous)
    }

    @Test
    fun arcadeManClearsRowAndSpecialORamaCreatesSpecialOnMatch() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R G B Y P O R
                G R G Y O P G
                B Y R G P Y B
                O B O P R G Y
                Y P G B O R P
                P O Y R G B O
                G B P O Y G R
            """.trimIndent()
        )
        val arcadeBoard = board
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.RED))
        val swap = SwapPair(CellCoord(1, 2), CellCoord(0, 2))

        val arcadeSim = CascadeSimulator.simulateSwap(
            board = arcadeBoard,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "arcade_man"),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue((0 until 7).all { c -> CellCoord(0, c) in arcadeSim.clearedCoords })

        val specialSim = CascadeSimulator.simulateSwap(
            board = arcadeBoard,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(
                selectedOfficialModeId = "pvp_daily_standard",
                activeModifiers = setOf(ModifierId.SPECIAL_O_RAMA)
            ),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(specialSim.createdSpecials.isNotEmpty())
    }

    @Test
    fun floorIsLavaExplodesSecondHitAndExtraMovesHonorsCustomX() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B B G Y P O
                G Y R O P B G
                B O G Y B R P
                P R Y B O G Y
                Y G P R B O R
                O P R G Y B P
                R Y G B P O B
            """.trimIndent()
        )
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.RED))
            .withCell(1, 1, CellContent.ColorPiece(PieceColor.RED))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(0, 3, CellContent.ColorPiece(PieceColor.RED))
        val swap = SwapPair(CellCoord(1, 1), CellCoord(0, 1))

        val lavaSim = CascadeSimulator.simulateSwap(
            board = board,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(
                selectedOfficialModeId = "the_floor_is_lava",
                floorIsLavaHits = mapOf(2 to 1)
            ),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(2 in lavaSim.lavaTriggeredCols)
        assertTrue(lavaSim.destroyedCount >= 7)

        val extra5 = CascadeSimulator.simulateSwap(
            board = board,
            pair = swap,
            mode = GameMode.PVP_DAILY,
            params = EventParameters(
                selectedOfficialModeId = "extra_moves",
                extraMoveMinMatch = 5
            ),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertEquals(0, extra5.extraMoveCount)
    }

    @Test
    fun merge2DetectsSize2PairOnlyWhenTouchingSwappedCells() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R G B Y P O R
                G Y R B O P G
                B Y G O P R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent()
        )
        val swap = SwapPair(CellCoord(0, 0), CellCoord(1, 0))
        val swapped = board.swapped(swap)
        val groups = MatchDetector.detect(
            board = swapped,
            preferredSpawnCells = setOf(swap.a, swap.b),
            merge2Enabled = true
        )
        val matched = groups.flatMap { it.cells }.toSet()
        assertTrue(CellCoord(0, 0) in matched && CellCoord(0, 1) in matched)
        assertTrue(groups.any { it.grantsExtraMove })

        val noTouch = MatchDetector.detect(
            board = swapped,
            preferredSpawnCells = setOf(CellCoord(6, 6)),
            merge2Enabled = true
        )
        val noTouchCells = noTouch.flatMap { it.cells }.toSet()
        assertFalse(CellCoord(0, 0) in noTouchCells && CellCoord(0, 1) in noTouchCells)
    }

    @Test
    fun colorCrushClearsNonEnergyAndPreservesBlue() {
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                B R G Y P O R
                R B B Y O P G
                G Y R G P Y B
                O B O P R G Y
                Y P G B O R P
                P O Y R G B O
                G B P O Y G R
            """.trimIndent()
        )
        val setup = board
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(1, 2, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.RED))
            .withCell(4, 4, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(6, 6, CellContent.ColorPiece(PieceColor.GREEN))
        val sim = CascadeSimulator.simulateSwap(
            board = setup,
            pair = SwapPair(CellCoord(1, 2), CellCoord(0, 2)),
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "color_crush"),
            maxCascadeDepth = 1,
            refillRng = null
        )
        assertTrue(sim.destroyedCount > 3)
        assertTrue(CellCoord(6, 6) in sim.clearedCoords)
        assertFalse(CellCoord(4, 4) in sim.clearedCoords)
    }

    @Test
    fun timingAdvisorAndBoosterCostFollowSuperSprintAndLimitedActivations() {
        val booster = BoosterCatalog.findById("firecracker")!!
        val normalCost = BoosterCatalog.effectiveChargeCost(booster, EventParameters())
        val superSprintCost = BoosterCatalog.effectiveChargeCost(
            booster,
            EventParameters(activeModifiers = setOf(ModifierId.SUPER_SPRINT))
        )
        assertEquals(6, normalCost)
        assertEquals(3, superSprintCost)

        val sim = CascadeSimulator.simulateSwap(
            board = BoardState.fromTokens(
                7, 7,
                """
                    R B G Y P O R
                    G R G O P B G
                    B Y B P R Y B
                    O B O Y G G Y
                    Y P G B O R P
                    P O Y R G B O
                    G B P O Y G R
                """.trimIndent()
            ).withCell(0, 2, CellContent.ColorPiece(PieceColor.RED)),
            pair = SwapPair(CellCoord(1, 1), CellCoord(0, 1)),
            mode = GameMode.PVP_DAILY,
            params = EventParameters(),
            maxCascadeDepth = 1,
            refillRng = null
        )

        val lockedByLimit = TimingAdvisor.advise(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(
                activeBoosterId = "mini_cleaver",
                isBoosterReady = true,
                boosterActivationsThisTurn = 2,
                activeModifiers = setOf(ModifierId.LIMITED_ACTIVATIONS)
            ),
            topSim = sim,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL
        )
        assertTrue(lockedByLimit.shortChip.contains("2/ronde"))

        val lockedAtZeroRumble = TimingAdvisor.advise(
            mode = GameMode.MATCH_RUMBLE,
            params = EventParameters(
                selectedOfficialModeId = "match_rumble",
                activeBoosterId = "mini_cleaver",
                isBoosterReady = true,
                turnSecondsRemaining = 0
            ),
            topSim = sim,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL
        )
        assertTrue(lockedAtZeroRumble.shortChip.contains("0d"))
    }

    @Test
    fun modifierRegistryDifferentiatesVerticalRushAndMatchAndHatch() {
        val dummyBoard = BoardState.fromTokens(
            7, 7,
            """
                R B G Y P O R
                G R G O P B G
                B Y B P R Y B
                O B O Y G G Y
                Y P G B O R P
                P O Y R G B O
                G B P O Y G R
            """.trimIndent()
        )
        val verticalBoard = dummyBoard
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(1, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 1, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.GREEN))
        val verticalSim = CascadeSimulator.simulateSwap(
            verticalBoard,
            SwapPair(CellCoord(2, 1), CellCoord(2, 0)),
            GameMode.PVP_DAILY,
            EventParameters(selectedOfficialModeId = "vertical_rush"),
            maxCascadeDepth = 1,
            refillRng = null
        )

        val vRes = ModifierRegistry.evaluateAdjustments(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "vertical_rush"),
            sim = verticalSim
        )
        assertTrue(vRes.utilityDelta > 0.0)

        val mhSim = verticalSim.copy(extraMoveCount = 1)
        val mhRes = ModifierRegistry.evaluateAdjustments(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "match_and_hatch"),
            sim = mhSim
        )
        assertTrue(mhRes.utilityDelta > 0.0)
    }

    @Test
    fun pairRecommenderAdaptsTop3PerOfficialModeAndWizardGateRequiresAllThreeSteps() {
        val inv = UserInventoryProfile(isConfigured = false, trophyCount = 30_000)
        val matchHatchPairs = PairRecommender.recommend(
            mode = GameMode.PVP_DAILY,
            params = EventParameters(selectedOfficialModeId = "match_and_hatch"),
            inventory = inv,
            filterByInventory = false,
            officialMode = OfficialModeCatalog.findById("match_and_hatch"),
            maxResults = 3
        )
        assertEquals(3, matchHatchPairs.size)
        assertEquals(3, matchHatchPairs.map { it.booster.id }.toSet().size)

        val step0 = SetupWizardState()
        assertFalse(step0.canStartOverlay)
        val step1Done = step0.copy(modeConfirmed = true, currentStep = SetupStep.MODIFIER)
        assertFalse(step1Done.canStartOverlay)
        val step2Done = step1Done.copy(modifierConfirmed = true, currentStep = SetupStep.PAIR)
        assertFalse(step2Done.canStartOverlay)
        val step3Done = step2Done.copy(selectedPair = matchHatchPairs.first(), pairConfirmed = true)
        assertTrue(step3Done.canStartOverlay)

        val snap = CalibrationSnapshot(
            lastSetupSnapshot = LastSetupSnapshot(
                officialModeId = "vertical_rush",
                modifiers = setOf(ModifierId.BOOSTED, ModifierId.FIVE_COLORS),
                boosterId = matchHatchPairs.first().booster.id,
                perk1Id = matchHatchPairs.first().perk1.id,
                perk2Id = matchHatchPairs.first().perk2.id
            )
        )
        assertNotNull(snap.lastSetupSnapshot)
        assertNull(OfficialModeCatalog.findById("non_existent_mode"))

        val baseParams = EventParameters(selectedOfficialModeId = "vertical_rush")
        LiveCaptureSessionBus.updateConfig {
            it.copy(mode = GameMode.PVP_DAILY, params = baseParams)
        }
        LiveCaptureSessionBus.lockWizardBaseline(GameMode.PVP_DAILY, baseParams)
        assertFalse(LiveCaptureSessionBus.state.value.setupChangedInOverlay)
        LiveCaptureSessionBus.toggleModifier(ModifierId.BOOSTED)
        assertTrue(LiveCaptureSessionBus.state.value.setupChangedInOverlay)
    }
}
````

### `app/src/test/java/com/example/VisionAndHudTest.kt`

````kotlin
package com.example

import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.ColorBlindAssistOption
import com.example.model.HudLocks
import com.example.model.PieceColor
import com.example.model.UserInventoryProfile
import com.example.vision.ColorProfileKind
import com.example.vision.HsvClassifier
import com.example.vision.HsvColor
import com.example.vision.HudOcrParser
import com.example.vision.HudOcrSmoother
import com.example.vision.NormalizedPipStrip
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import com.example.vision.PipReader
import com.example.vision.PipReading
import com.example.vision.PipStabilityTracker
import com.example.capture.BoardStabilityTracker
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.isCaptureEvaluationCurrent
import com.example.model.BoardState
import com.example.model.CellContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisionAndHudTest {

    @Test
    fun staleOrStoppedCaptureEvaluationIsRejected() {
        val signature = 472901L
        assertTrue(isCaptureEvaluationCurrent(signature, signature, serviceRunning = true, stopHandled = false))
        assertTrue(!isCaptureEvaluationCurrent(signature, signature + 1, serviceRunning = true, stopHandled = false))
        assertTrue(!isCaptureEvaluationCurrent(signature, null, serviceRunning = true, stopHandled = false))
        assertTrue(!isCaptureEvaluationCurrent(signature, signature, serviceRunning = false, stopHandled = false))
        assertTrue(!isCaptureEvaluationCurrent(signature, signature, serviceRunning = true, stopHandled = true))
    }

    @Test
    fun hsvClassifierHandlesDualProfilesAndWhite() {
        val normalRed = HsvClassifier.classify(
            hsv = HsvColor(5f, 0.80f, 0.88f),
            activePalette = PieceColor.PALETTE_7,
            prototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        )
        assertEquals(PieceColor.RED, normalRed.color)

        val whitePiece = HsvClassifier.classify(
            hsv = HsvColor(120f, 0.06f, 0.94f),
            activePalette = PieceColor.PALETTE_7,
            prototypes = HsvClassifier.DEFAULT_NORMAL_PROTOTYPES
        )
        assertEquals(PieceColor.WHITE, whitePiece.color)

        val assistGreen = HsvClassifier.classify(
            hsv = HsvColor(162f, 0.86f, 0.66f),
            activePalette = PieceColor.PALETTE_6,
            prototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
        )
        assertEquals(PieceColor.GREEN, assistGreen.color)
    }

    @Test
    fun onlineCalibratorCapsDriftAndIsolatesProfiles() {
        val cal = OnlineCalibrator()
        val beforeAssist = cal.assistPrototypes().getValue(PieceColor.RED)
        // Attempt extreme blue hue drift on RED
        cal.learnFromUserCorrection(ColorProfileKind.NORMAL, PieceColor.RED, HsvColor(210f, 0.9f, 0.9f))
        val afterNormal = cal.normalPrototypes().getValue(PieceColor.RED)
        val afterAssist = cal.assistPrototypes().getValue(PieceColor.RED)

        // Assist profile untouched
        assertEquals(beforeAssist.h, afterAssist.h, 1e-4f)
        // Normal RED stays within drift cap from default anchor
        assertTrue(HsvClassifier.circularHueDist(afterNormal.h, HsvClassifier.DEFAULT_NORMAL_PROTOTYPES.getValue(PieceColor.RED).h) <= 32.1f)
    }

    @Test
    fun pipStabilityTrackerHandlesAntiFlickerAndUpwardReset() {
        val tracker = PipStabilityTracker()
        val r7 = PipReading(filledCount = 7, totalSlots = 8, confidence = 0.9f, slotFilled = List(8) { it < 7 })
        val first = tracker.observe(r7, manualLocked = false)
        assertNull(first.acceptedCount)
        val second = tracker.observe(r7, manualLocked = false)
        assertEquals(7, second.acceptedCount)

        // Upward reset (+3 Mutation Lab or Score Rally refill) accepted after 2 stable frames
        val r8 = PipReading(filledCount = 8, totalSlots = 8, confidence = 0.9f, slotFilled = List(8) { true })
        tracker.observe(r8, manualLocked = false)
        val resetResult = tracker.observe(r8, manualLocked = false)
        assertEquals(8, resetResult.acceptedCount)
        assertTrue(resetResult.upwardResetDetected)

        // Manual lock blocks overwrite
        val r2 = PipReading(filledCount = 2, totalSlots = 8, confidence = 0.95f, slotFilled = List(8) { it < 2 })
        tracker.observe(r2, manualLocked = true)
        val locked = tracker.observe(r2, manualLocked = true)
        assertEquals(8, locked.acceptedCount)
    }

    @Test
    fun pipReaderReadsSynthesizedGoldStrip() {
        val w = 200
        val h = 100
        val pixels = IntArray(w * h) { 0xFF101018.toInt() }
        val strip = NormalizedPipStrip(0.15f, 0.50f, 0.85f, 0.50f, totalSlots = 5, dotRadiusFrac = 0.03f)
        // Paint first 3 dots bright gold (#FFD000), leave last 2 dark
        for (i in 0 until 3) {
            val (fx, fy) = strip.dotCenter(i)
            val cx = (fx * w).toInt()
            val cy = (fy * h).toInt()
            for (dy in -6..6) {
                for (dx in -6..6) {
                    val x = (cx + dx).coerceIn(0, w - 1)
                    val y = (cy + dy).coerceIn(0, h - 1)
                    pixels[y * w + x] = 0xFFFFD000.toInt()
                }
            }
        }
        val reading = PipReader.readStrip(pixels, w, h, strip)
        assertEquals(3, reading.filledCount)
        assertEquals(5, reading.totalSlots)
    }

    @Test
    fun hudOcrParserSupportsMultiLocaleAndLocks() {
        val parsed = HudOcrParser.parse("1.250/2.000  0:42  Round 2/5  4 moves left")
        assertEquals(1250, parsed.currentScore)
        assertEquals(2000, parsed.targetScore)
        assertEquals(42, parsed.timerSeconds)
        assertEquals(2, parsed.currentRound)
        assertEquals(5, parsed.totalRounds)
        assertEquals(4, parsed.movesRemaining)

        val smoother = HudOcrSmoother()
        smoother.smooth(parsed, HudLocks(scoreLocked = true), pipsActive = true)
        val smoothed = smoother.smooth(parsed, HudLocks(scoreLocked = true), pipsActive = true)
        assertNull(smoothed.currentScore) // locked
        assertNull(smoothed.movesRemaining) // pips take priority
        assertEquals(2000, smoothed.targetScore)
    }

    @Test
    fun calibrationJsonCodecRoundTripsCleanly() {
        val orig = CalibrationSnapshot(
            roiPortrait = NormalizedRoi(0.05f, 0.24f, 0.95f, 0.78f),
            pipStrip = NormalizedPipStrip(0.12f, 0.18f, 0.88f, 0.18f, 8, 0.02f),
            assistOption = ColorBlindAssistOption.ON,
            inventory = UserInventoryProfile(
                isConfigured = true,
                trophyCount = 12_500,
                ownedBoosterIds = setOf("rocket", "ufo"),
                shieldActive = true,
                stakesMultiplier = 3
            ),
            fairPlayAcknowledged = true
        )
        val encoded = CalibrationJsonCodec.encode(orig)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(ColorBlindAssistOption.ON, decoded!!.assistOption)
        assertEquals(12_500, decoded.inventory.trophyCount)
        assertTrue(decoded.inventory.shieldActive)
        assertEquals(3, decoded.inventory.stakesMultiplier)
        assertEquals(8, decoded.pipStrip?.totalSlots)
        assertTrue(decoded.fairPlayAcknowledged)
    }

    @Test
    fun colorBlindAssistWithSymbolStillRecognizesBaseColor() {
        // Red piece: 0xFFDC2626 (Vivid Red). White symbol: 0xFFFFFFFF (Pure White)
        // A cell with 8 red pixels and 4 white symbol pixels
        val redPx = 0xFFDC2626.toInt()
        val whitePx = 0xFFFFFFFF.toInt()
        val mixedPixels = listOf(redPx, redPx, redPx, redPx, redPx, redPx, redPx, redPx, whitePx, whitePx, whitePx, whitePx)
        val med = HsvClassifier.medianHsv(mixedPixels)
        val res = HsvClassifier.classify(
            hsv = med,
            activePalette = PieceColor.PALETTE_6,
            prototypes = HsvClassifier.DEFAULT_ASSIST_PROTOTYPES
        )
        assertEquals(PieceColor.RED, res.color)
        assertTrue("Confidence must be solid for color-blind piece", res.confidence >= 0.58f)
    }

    @Test
    fun boardStabilityTrackerShimmerTolerant() {
        val tracker = BoardStabilityTracker()
        val baseCells = List(49) { CellContent.ColorPiece(PieceColor.BLUE) }
        val board1 = BoardState(7, 7, baseCells)

        // Frame 1
        val d1 = tracker.observeFrame(board1, isVeryDarkFrame = false, detectedProfile = ColorProfileKind.NORMAL, profileMargin = 0f)
        org.junit.Assert.assertFalse("1st frame not yet stable", d1.isStable)

        // Frame 2 has 2 cells slightly changed due to animation/shimmer
        val modCells = baseCells.toMutableList()
        modCells[0] = CellContent.ColorPiece(PieceColor.RED)
        modCells[1] = CellContent.ColorPiece(PieceColor.YELLOW)
        val board2 = BoardState(7, 7, modCells)

        val d2 = tracker.observeFrame(board2, isVeryDarkFrame = false, detectedProfile = ColorProfileKind.NORMAL, profileMargin = 0f)
        assertTrue("Board with 2 shimmered cells must still be accepted as stable", d2.isStable)
    }

    @Test
    fun instantScanTriggersImmediateRecalc() {
        val triggerBefore = LiveCaptureSessionBus.state.value.forceRecalcTrigger
        LiveCaptureSessionBus.forceInstantScan()
        val triggerAfter = LiveCaptureSessionBus.state.value.forceRecalcTrigger
        assertTrue("Instant scan must update forceRecalcTrigger", triggerAfter > triggerBefore)
    }
}
````

### `app/src/test/resources/robolectric.properties`

````properties
# Robolectric 4.16.1 supports up to API 36; pin default SDK until Robolectric supports API 37.
sdk=36
````

### `build.gradle.kts`

````kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
}

tasks.register("exportApkZipToXplore") {
  dependsOn(":app:assembleDebug")
  val xploreDir = layout.projectDirectory.dir("xplore").asFile
  val apkFile = layout.projectDirectory.file("app/build/outputs/apk/debug/app-debug.apk").asFile
  doLast {
    xploreDir.mkdirs()
    xploreDir.listFiles()?.filter { it.extension.equals("zip", ignoreCase = true) }?.forEach { it.delete() }
    apkFile.copyTo(java.io.File(xploreDir, "match_masters_advisor.zip"), overwrite = true)
  }
}
````

### `engine-comparison.txt`

````text
boardSignature=-3564970374743809808
refillSeed=constant RED for deterministic path; CRN seed derived from boardSignature + sampleIndex for MC
deterministic waves: historical-depth-2=2, eight-wave=8
MC depth 4: samples=8, meanPoints=3.0, meanWaves=1.0, p90Waves=1.0, extraCascadeRate=0.0
MC depth 8: samples=8, meanPoints=3.0, meanWaves=1.0, p90Waves=1.0, extraCascadeRate=0.0
````

### `gradle/libs.versions.toml`

````toml
[versions]
agp = "9.1.1"
coreKtx = "1.18.0"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycleRuntimeKtx = "2.8.7"
lifecycleViewmodelCompose = "2.8.7"
lifecycleRuntimeCompose = "2.8.7"
activityCompose = "1.10.1"
kotlin = "2.4.21"
composeBom = "2026.06.01"
googleDevtoolsKsp = "2.3.14"
navigationCompose = "2.8.9"
roomRuntime = "2.7.0"
roomKtx = "2.7.0"
roomCompiler = "2.7.0"
kotlinxCoroutinesTest = "1.10.2"
core = "1.6.1"
runner = "1.6.2"
coilCompose = "2.7.0"
retrofit = "2.12.0"
converterMoshi = "2.12.0"
kotlinxCoroutinesAndroid = "1.10.2"
kotlinxCoroutinesCore = "1.10.2"
accompanistPermissions = "0.37.3"
playServicesLocation = "21.3.0"
cameraCamera2 = "1.5.0"
cameraLifecycle = "1.5.0"
cameraView = "1.5.0"
cameraCore = "1.5.0"
loggingInterceptor = "4.10.0"
okhttp = "4.10.0"
moshiKotlin = "1.15.2"
moshiKotlinCodegen = "1.15.2"
datastorePreferences = "1.1.7"
robolectric = "4.16.1"
firebaseBom = "35.1.0"
credentials = "1.5.0"
googleid = "1.1.1"
mlkitTextRecognition = "16.0.1"


[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeCompose" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "roomRuntime" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "roomKtx" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "roomCompiler" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutinesTest" }
androidx-core = { group = "androidx.test", name = "core", version.ref = "core" }
androidx-runner = { group = "androidx.test", name = "runner", version.ref = "runner" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coilCompose" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
converter-moshi = { group = "com.squareup.retrofit2", name = "converter-moshi", version.ref = "converterMoshi" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "kotlinxCoroutinesAndroid" }
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "kotlinxCoroutinesCore" }
accompanist-permissions = { group = "com.google.accompanist", name = "accompanist-permissions", version.ref = "accompanistPermissions" }
play-services-location = { group = "com.google.android.gms", name = "play-services-location", version.ref = "playServicesLocation" }
androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "cameraCamera2" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "cameraLifecycle" }
androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "cameraView" }
androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "cameraCore" }
logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "loggingInterceptor" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
moshi-kotlin = { group = "com.squareup.moshi", name = "moshi-kotlin", version.ref = "moshiKotlin" }
moshi-kotlin-codegen = { group = "com.squareup.moshi", name = "moshi-kotlin-codegen", version.ref = "moshiKotlinCodegen" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastorePreferences" }
robolectric = { group = "org.robolectric", name = "robolectric", version.ref = "robolectric" }
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-ai = { group = "com.google.firebase", name = "firebase-ai" }
firebase-appcheck-recaptcha = { group = "com.google.firebase", name = "firebase-appcheck-recaptcha" }
firebase-appcheck-debug = { group = "com.google.firebase", name = "firebase-appcheck-debug" }
firebase-firestore = { group = "com.google.firebase", name = "firebase-firestore" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
androidx-credentials = { group = "androidx.credentials", name = "credentials", version.ref = "credentials" }
androidx-credentials-play-services = { group = "androidx.credentials", name = "credentials-play-services-auth", version.ref = "credentials" }
googleid = { group = "com.google.android.libraries.identity.googleid", name = "googleid", version.ref = "googleid" }
mlkit-text-recognition = { group = "com.google.mlkit", name = "text-recognition", version.ref = "mlkitTextRecognition" }


[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
google-devtools-ksp = { id = "com.google.devtools.ksp", version.ref = "googleDevtoolsKsp" }
````

### `gradle/wrapper/gradle-wrapper.properties`

````properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3.1-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
````

### `gradle.properties`

````properties
# Project-wide Gradle settings.
# IDE (e.g. Android Studio) users:
# Gradle settings configured through the IDE *will override*
# any settings specified in this file.
# For more details on how to configure your build environment visit
# http://www.gradle.org/docs/current/userguide/build_environment.html
# Specifies the JVM arguments used for the daemon process.
# The setting is particularly useful for tweaking memory settings.
org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
# When configured, Gradle will run in incubating parallel mode.
# This option should only be used with decoupled projects. For more details, visit
# https://developer.android.com/r/tools/gradle-multi-project-decoupled-projects
org.gradle.parallel=true
# Kotlin code style for this project: "official" or "obsolete":
kotlin.code.style=official
# Enables namespacing of each library's R class so that its R class includes only the
# resources declared in the library itself and none from the library's dependencies,
# thereby reducing the size of the R class for that library
android.nonTransitiveRClass=true
org.gradle.caching=true
org.gradle.configuration-cache=true
# Set the maximum number of workers to 4 to avoid overloading the machine.
org.gradle.workers.max=4
# Set the Kotlin compiler execution strategy to in-process to avoid "Could not
# connect to Kotlin compile daemon" error.
kotlin.compiler.execution.strategy=in-process
````

### `gradlew`

````shell
#!/bin/sh

#
# Copyright © 2015 the original authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# SPDX-License-Identifier: Apache-2.0
#

##############################################################################
#
#   Gradle start up script for POSIX generated by Gradle.
#
#   Important for running:
#
#   (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is
#       noncompliant, but you have some other compliant shell such as ksh or
#       bash, then to run this script, type that shell name before the whole
#       command line, like:
#
#           ksh Gradle
#
#       Busybox and similar reduced shells will NOT work, because this script
#       requires all of these POSIX shell features:
#         * functions;
#         * expansions «$var», «${var}», «${var:-default}», «${var+SET}»,
#           «${var#prefix}», «${var%suffix}», and «$( cmd )»;
#         * compound commands having a testable exit status, especially «case»;
#         * various built-in commands including «command», «set», and «ulimit».
#
#   Important for patching:
#
#   (2) This script targets any POSIX shell, so it avoids extensions provided
#       by Bash, Ksh, etc; in particular arrays are avoided.
#
#       The "traditional" practice of packing multiple parameters into a
#       space-separated string is a well documented source of bugs and security
#       problems, so this is (mostly) avoided, by progressively accumulating
#       options in "$@", and eventually passing that to Java.
#
#       Where the inherited environment variables (DEFAULT_JVM_OPTS, JAVA_OPTS,
#       and GRADLE_OPTS) rely on word-splitting, this is performed explicitly;
#       see the in-line comments for details.
#
#       There are tweaks for specific operating systems such as AIX, CygWin,
#       Darwin, MinGW, and NonStop.
#
#   (3) This script is generated from the Groovy template
#       https://github.com/gradle/gradle/blob/HEAD/platforms/jvm/plugins-application/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt
#       within the Gradle project.
#
#       You can find Gradle at https://github.com/gradle/gradle/.
#
##############################################################################

# Attempt to set APP_HOME

# Resolve links: $0 may be a link
app_path=$0

# Need this for daisy-chained symlinks.
while
    APP_HOME=${app_path%"${app_path##*/}"}  # leaves a trailing /; empty if no leading path
    [ -h "$app_path" ]
do
    ls=$( ls -ld "$app_path" )
    link=${ls#*' -> '}
    case $link in             #(
      /*)   app_path=$link ;; #(
      *)    app_path=$APP_HOME$link ;;
    esac
done

# This is normally unused
# shellcheck disable=SC2034
APP_BASE_NAME=${0##*/}
# Discard cd standard output in case $CDPATH is set (https://github.com/gradle/gradle/issues/25036)
APP_HOME=$( cd -P "${APP_HOME:-./}" > /dev/null && printf '%s\n' "$PWD" ) || exit

# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD=maximum

warn () {
    echo "$*"
} >&2

die () {
    echo
    echo "$*"
    echo
    exit 1
} >&2

# OS specific support (must be 'true' or 'false').
cygwin=false
msys=false
darwin=false
nonstop=false
case "$( uname )" in                #(
  CYGWIN* )         cygwin=true  ;; #(
  Darwin* )         darwin=true  ;; #(
  MSYS* | MINGW* )  msys=true    ;; #(
  NONSTOP* )        nonstop=true ;;
esac



# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD=$JAVA_HOME/jre/sh/java
    else
        JAVACMD=$JAVA_HOME/bin/java
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else
    JAVACMD=java
    if ! command -v java >/dev/null 2>&1
    then
        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
fi

# Increase the maximum file descriptors if we can.
if ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then
    case $MAX_FD in #(
      max*)
        # In POSIX sh, ulimit -H is undefined. That's why the result is checked to see if it worked.
        # shellcheck disable=SC2039,SC3045
        MAX_FD=$( ulimit -H -n ) ||
            warn "Could not query maximum file descriptor limit"
    esac
    case $MAX_FD in  #(
      '' | soft) :;; #(
      *)
        # In POSIX sh, ulimit -n is undefined. That's why the result is checked to see if it worked.
        # shellcheck disable=SC2039,SC3045
        ulimit -n "$MAX_FD" ||
            warn "Could not set maximum file descriptor limit to $MAX_FD"
    esac
fi

# Collect all arguments for the java command, stacking in reverse order:
#   * args from the command line
#   * the main class name
#   * -classpath
#   * -D...appname settings
#   * --module-path (only if needed)
#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and GRADLE_OPTS environment variables.

# For Cygwin or MSYS, switch paths to Windows format before running java
if "$cygwin" || "$msys" ; then
    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )

    JAVACMD=$( cygpath --unix "$JAVACMD" )

    # Now convert the arguments - kludge to limit ourselves to /bin/sh
    for arg do
        if
            case $arg in                                #(
              -*)   false ;;                            # don't mess with options #(
              /?*)  t=${arg#/} t=/${t%%/*}              # looks like a POSIX filepath
                    [ -e "$t" ] ;;                      #(
              *)    false ;;
            esac
        then
            arg=$( cygpath --path --ignore --mixed "$arg" )
        fi
        # Roll the args list around exactly as many times as the number of
        # args, so each arg winds up back in the position where it started, but
        # possibly modified.
        #
        # NB: a `for` loop captures its iteration list before it begins, so
        # changing the positional parameters here affects neither the number of
        # iterations, nor the values presented in `arg`.
        shift                   # remove old arg
        set -- "$@" "$arg"      # push replacement arg
    done
fi


# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Collect all arguments for the java command:
#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and optsEnvironmentVar are not allowed to contain shell fragments,
#     and any embedded shellness will be escaped.
#   * For example: A user cannot expect ${Hostname} to be expanded, as it is an environment variable and will be
#     treated as '${Hostname}' itself on the command line.

set -- \
        "-Dorg.gradle.appname=$APP_BASE_NAME" \
        -jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
        "$@"

# Stop when "xargs" is not available.
if ! command -v xargs >/dev/null 2>&1
then
    die "xargs is not available"
fi

# Use "xargs" to parse quoted args.
#
# With -n1 it outputs one arg per line, with the quotes and backslashes removed.
#
# In Bash we could simply go:
#
#   readarray ARGS < <( xargs -n1 <<<"$var" ) &&
#   set -- "${ARGS[@]}" "$@"
#
# but POSIX shell has neither arrays nor command substitution, so instead we
# post-process each arg (as a line of input to sed) to backslash-escape any
# character that might be a shell metacharacter, then use eval to reverse
# that process (while maintaining the separation between arguments), and wrap
# the whole thing up as a single "set" statement.
#
# This will of course break if any of these variables contains a newline or
# an unmatched quote.
#

eval "set -- $(
        printf '%s\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |
        xargs -n1 |
        sed ' s~[^-[:alnum:]+,./:=@_]~\\&~g; ' |
        tr '\n' ' '
    )" '"$@"'

exec "$JAVACMD" "$@"
````

### `metadata.json`

````json
{
  "name": "Match Masters Advisor",
  "description": "Pendamping visual offline baca-saja untuk seluruh mode Match Masters (Solo, PvP Harian, Format Khusus) dengan pembaca titik sisa langkah (PipReader), mesin sadar-chain CRN/Expectimax berbatas waktu, Color Blind Assist, dan PairRecommender.",
  "requestFramePermissions": []
}
````

### `settings.gradle.kts`

````kotlin
pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "Solo Advisor (Uji)"

include(":app")
````

### File biner — hanya inventaris (isi tidak disertakan)

| File | Ukuran (byte) |
|---|---:|
| `app/src/main/res/drawable/solo_advisor_icon_1798542246559.jpg` | 313098 |
| `app/src/main/res/font/ibm_plex_sans.ttf` | 56724 |
| `app/src/main/res/font/jetbrains_mono.ttf` | 57404 |
| `app/src/main/res/font/plus_jakarta_sans.ttf` | 29468 |
| `app/src/main/res/font/space_grotesk.ttf` | 31964 |
| `app/src/main/res/mipmap-hdpi/ic_launcher.png` | 11331 |
| `app/src/main/res/mipmap-hdpi/ic_launcher_round.png` | 11704 |
| `app/src/main/res/mipmap-mdpi/ic_launcher.png` | 9314 |
| `app/src/main/res/mipmap-mdpi/ic_launcher_round.png` | 9574 |
| `app/src/main/res/mipmap-xhdpi/ic_launcher.png` | 13734 |
| `app/src/main/res/mipmap-xhdpi/ic_launcher_round.png` | 14217 |
| `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` | 20422 |
| `app/src/main/res/mipmap-xxhdpi/ic_launcher_round.png` | 20833 |
| `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` | 30472 |
| `app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png` | 29955 |
| `debug.keystore` | 2650 |
| `gradle/wrapper/gradle-wrapper.jar` | 46175 |

Jumlah file biner yang hanya diinventaris: 17 (4 ttf + 10 png + 1 jpg + 1 jar + 1 keystore). Jumlah file teks di lampiran: 71 (termasuk `gradlew`). 88 file = 71 teks + 17 biner.

## 12. Verifikasi akhir


Dilakukan oleh perakit dokumen ini terhadap zip sumber dan folder ekstrak, **sebelum** penyerahan (angka baris/ukuran MD final dilaporkan pada jawaban penyerahan perakit karena nilai itu baru tetap setelah seluruh dokumen ditulis):

- SHA-256 zip dihitung ulang dari file sumber: `d30f3bce12091bc7a1f9ca2a149b35d5465bac1899e65da12762ab5f56430668` (cocok dengan §1).
- Daftar entri `unzip -l` (122 entri: 88 file + 34 direktori) dibandingkan dengan heading lampiran §11: setiap file teks (71 file) memiliki tepat satu heading ``### `<path>` ``; file biner (17) tidak memiliki heading isi, hanya baris inventaris. Total lampiran + biner = 88 file, sama dengan jumlah file di zip.
- Setiap file teks berhasil dibaca UTF-8 secara ketat; tidak ada file tak terbaca/encoding aneh. Tidak ada `.env`; tidak ada secret sungguhan — satu-satunya password literal adalah default debug `android` (§3).
- Pemeriksaan kondisi §10 diverifikasi dengan `test -e`/`find` pada folder ekstrak (gradlew.bat tidak ada, .git tidak ada, tidak ada dir build).
- Hitungan tes 51 metode @Test di §8 berasal dari grep `@Test` per file test (6 file unit) dan cocok dengan klaim STATUS.md (yang dilabeli "menurut dokumen").
