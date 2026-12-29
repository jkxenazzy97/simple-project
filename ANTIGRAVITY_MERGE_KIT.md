# ANTIGRAVITY MERGE KIT — Simple Project → Launcher GTA V Asli

> **File ini dibuat khusus untuk diserahkan ke Antigravity (di HP/PC) bersama ZIP `Simple Project` dan source code launcher GTA V aslimu.**  
> Semua path, nama class, resource, dependency, dan hook sudah diverifikasi langsung dari project ini.

---

## 1. Prompt Siap Tempel untuk Antigravity

Salin teks di bawah ini ke Antigravity setelah kedua folder (**ZIP Simple Project** dan **project launcher asli**) siap dibaca:

```text
Tolong kawinkan UI dan fitur dari project "Simple Project" ke project launcher GTA V asli saya.
Baca dulu file ANTIGRAVITY_MERGE_KIT.md, INTEGRATION_GUIDE.md, dan AI_MODIFICATION_GUIDE.md di root Simple Project.

Aturan wajib saat menggabungkan:
1. Jangan menghapus atau merusak file native (.so di jniLibs/), proses :game, GTAVNativeActivity*, IGameSession/Binder/JNI, signingConfigs, dan engine update.rpf otomatis bawaan launcher asli.
2. Copy seluruh UI Compose, data, bridge/GameBridge.kt, font (inter.ttf, jetbrains_mono.ttf, plus_jakarta_sans.ttf), dan drawable dari Simple Project ke project launcher asli (sesuaikan package jika diperlukan, pertahankan semua fitur).
3. Buat class adapter RealLauncherGameBridge yang mengimplementasikan com.example.bridge.GameBridge lalu teruskan perintah ke Binder/JNI launcher asli (pertahankan guard SP-only ONLINE = "-3|Disabled in Online session (SP-only)").
4. Pasang adapter tersebut di Application.onCreate() lewat:
   - SimpleViewModel.bridgeProvider = { RealLauncherGameBridge(this) }
   - SimpleViewModel.onRealLaunchRequested = { mode, version, trainerEnabled -> ... }
5. Pertahankan seluruh sistem desain dual gaya (iOS 27 Liquid Glass & Google Pixel Material You), 20 tema warna, warna font judul kustom, LaunchLoadingOverlay (spinner iOS & spektrum Pixel), SIMP TRAINER, NFSgauge, NOS, Drift/Handling, ENB, dan KNVJ Mod Tahap 1–6.
6. Pastikan orientasi tetap sensorLandscape, update.rpf tetap pakai engine bawaan launcher asli, lalu periksa & perbaiki import/Gradle sampai project gabungan berhasil build tanpa error.
```

---

## 2. File yang HARUS Ada dari Launcher Asli (Checklist Bahan)

Ambil dan pastikan file-file ini ada di project launcher aslimu sebelum merge:

### Wajib
- [ ] `AndroidManifest.xml` (daftar Activity, `process=":game"`, permission overlay/storage, service).
- [ ] Class `Application` & `LauncherActivity` asli (tempat tombol Play menyusun CLI args, set `GTAV_GAME_DIR` / `GTAV_USER_DIR`, dan start Activity game).
- [ ] Detektor versi game (`GameVersionDetector` atau logic penentu `1.61.1` vs `1.73.0`).
- [ ] Interface & implementasi Binder/JNI (`IGameSession`, `IGamepadCallback`, `D4ExtBridge`, `NativeBridge`, file `.aidl`, atau wrapper Java/Kotlin perintah `TX`).
- [ ] `OverlayService` (service untuk floating overlay di atas layar game).
- [ ] File Gradle launcher asli (`build.gradle` / `build.gradle.kts` root & `app`, `settings.gradle`, `gradle/libs.versions.toml` bila ada).

### Penting (Tetap Disimpan Utuh di Launcher Asli)
- [ ] Folder `jniLibs/` berisi file native (`libgt61.so`, `libgtav.so`, `libd4trainer*.so`, `libd4bodyguard*.so`, `libd4ext.so`).
- [ ] Engine pembaruan **`update.rpf` otomatis** bawaan launcher asli (jangan diganti dengan alur manual KNVJ).
- [ ] Helper Save Manager / CLI / grafis / kontrol sentuh bawaan launcher asli (opsional untuk di-hook ke tab UI yang sesuai).

---

## 3. Daftar File Lengkap yang Dicopy dari `Simple Project` ZIP

### A. Kode Kotlin (`app/src/main/java/com/example/`)
Copy seluruh folder berikut (kecuali `MockGameBridge.kt` boleh ikut disimpan untuk mode preview/fallback):

- **`MainActivity.kt`** (root Compose host, `LiquidGlassConfig`, `LaunchLoadingOverlay`, overlay `SIMP TRAINER`, Photo Picker Wallpaper Launcher & Trainer).
- **`bridge/`**
  - `GameBridge.kt` *(WAJIB — kontrak interface)*
  - `AndroidGameBridge.kt` *(stub dokumentasi kode TX & versi)*
  - `MockGameBridge.kt` *(opsional — fallback preview bila bridge belum terpasang)*
- **`data/`**
  - `AuxiliaryData.kt`, `DriftConfig.kt`, `EnbCatalog.kt`, `MenuCatalog.kt`, `NfsGaugeConfig.kt`, `NosConfig.kt`, `SimplePrefs.kt`, `TrainerLocale.kt`
  - `knvj/`: `KnvjBackupStore.kt`, `KnvjCarInstaller.kt`, `KnvjContentEngine.kt`, `KnvjExtraEngine.kt`, `KnvjMaintenanceEngine.kt`, `KnvjStorage.kt`
- **`ui/theme/`**
  - `Color.kt` (`UiDesignStyle`, 20 tema termasuk `PIXEL_BAY`, `PIXEL_HAZEL`, `PIXEL_BERRY`, `PIXEL_PORCELAIN`)
  - `Theme.kt` (`LiquidGlassConfig` dengan `designStyle` & `isPixel`)
  - `Type.kt` (`DisplaySans`, `TelemetryMono`)
  - `LiquidGlass.kt` (`LiquidBackgroundCanvas`, `LiquidGlassPanel`, `LiquidGlassTile`, `LiquidGlassToggle`, `LiquidGlassSlider`, `LiquidGlassDialog`)
- **`ui/state/`**
  - `SimpleViewModel.kt` *(memuat `bridgeProvider` & `onRealLaunchRequested`)*
  - `KnvjState.kt`
- **`ui/components/`**
  - `CreatorSocials.kt`, `DriftHandlingView.kt`, `LaunchLoadingOverlay.kt`, `MenuItemRow.kt`, `NosHud.kt`, `OnboardingOverlay.kt`, `SpeedometerHud.kt`, `TelemetryCapsule.kt`, `TrainerWindow.kt`
- **`ui/screens/`**
  - `EnbPanel.kt`, `GameAndModsSheet.kt`, `LauncherAndSavesSheet.kt`, `LauncherPages.kt`, `LauncherShell.kt`, `SettingsPanel.kt`
  - `knvj/`: `KnvjStageOneViews.kt` s.d. `KnvjStageSixViews.kt`

### B. Resource (`app/src/main/res/`)
- **Font (`res/font/`):**
  - `inter.ttf`
  - `jetbrains_mono.ttf`
  - `plus_jakarta_sans.ttf`
- **Drawable (`res/drawable/`):**
  - `ic_launcher_background.xml`, `ic_launcher_foreground.xml`
  - `ic_n2o_icon.png`, `ic_simple_project_icon.png`
  - `ic_social_instagram.xml`, `ic_social_sociabuzz.xml`, `ic_social_tiktok.xml`, `ic_social_whatsapp.xml`
  - `img_simp_glass_banner.jpg`, `img_simple_mod_bay_1798499870374.jpg`
- **Values (`res/values/`):**
  - Gabungkan isi `strings.xml` (`app_name`, `brand_trainer`, `brand_version`, `online_guard_msg`), `colors.xml`, dan `themes.xml`.
- **Mipmap & XML:**
  - `mipmap-*` (ikon aplikasi Simple Project) dan `xml/` bila belum ada di launcher asli.

---

## 4. Dependency & Konfigurasi Gradle yang Dibutuhkan UI Ini

Referensi versi dari `gradle/libs.versions.toml` di project ini (selaraskan dengan versi yang kompatibel di launcher asli bila memakai Kotlin/AGP berbeda):

- **Jetpack Compose BOM**: `2026.06.01`
  - `androidx.compose.ui`
  - `androidx.compose.ui.graphics`
  - `androidx.compose.ui.tooling.preview`
  - `androidx.compose.material3`
  - `androidx.compose.material:material-icons-core`
  - `androidx.compose.material:material-icons-extended`
- **Activity & Lifecycle**:
  - `androidx.activity:activity-compose:1.10.1`
  - `androidx.lifecycle:lifecycle-runtime-ktx:2.8.7`
  - `androidx.lifecycle:lifecycle-runtime-compose:2.8.7`
  - `androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7`
- **Core & Coroutines**:
  - `androidx.core:core-ktx:1.18.0`
  - `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2`
  - `org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2`
- **Image Loading (dipakai opsional UI)**:
  - `io.coil-kt:coil-compose:2.7.0`
- **SDK & Java**:
  - `minSdk = 24` (blur backdrop `RenderEffect` otomatis aktif di API 31+, fallback ringan di API 24–30)
  - `sourceCompatibility` / `targetCompatibility` = `JavaVersion.VERSION_11`
  - `buildFeatures { compose = true }`

> **Catatan:** Project ini **tidak** mewajibkan Firebase/Room/Retrofit untuk UI Launcher & SIMP Trainer. Jangan menambahkan dependency cloud yang tidak dipakai ke APK launcher asli.

---

## 5. Template Adapter Siap Pakai (Tinggal Isi Pemanggilan Native Asli)

```kotlin
package com.example.bridge

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class RealLauncherGameBridge(
    private val context: Context
    // TODO: inject/bind instance IGameSession / Binder / JNI launcher asli di sini
) : GameBridge {

    override suspend fun getStatus(): BridgeStatus {
        // TODO: baca status koneksi, mode (TX 2 / TX 3), dan versi game dari launcher asli
        return BridgeStatus(
            connected = false,
            mode = SessionMode.STORY,
            gameVersion = GameDataVersion.V1_61_1,
            isMock = false
        )
    }

    override suspend fun exec(command: String, args: Map<String, Any?>): CommandResult {
        val status = getStatus()
        // WAJIB PERTAHANKAN: Blokir trainer saat sesi Online
        if (status.mode == SessionMode.ONLINE) {
            return CommandResult.onlineBlocked()
        }

        // TODO: teruskan `command` + `args` ke TX 5 / TX 102 (D4ExtBridge / libd4trainer* / libd4bodyguard*)
        val rawReply = "0|OK" // ganti dengan balasan nyata dari native/binder
        val parts = rawReply.split("|", limit = 2)
        val code = parts.getOrNull(0)?.toIntOrNull() ?: -1
        val msg = parts.getOrNull(1) ?: rawReply
        return CommandResult(ok = code == 0, code = code, message = msg, raw = rawReply)
    }

    override suspend fun setMenuState(open: Boolean) {
        // TODO: TX 106 (TX_SET_MENU_STATE)
    }

    override suspend fun setAspect(ratio: Float) {
        // TODO: TX 103 (TX_SET_ASPECT)
    }

    override suspend fun setTouch(stateLabel: String) {
        // TODO: TX 101 (TX_SET_TOUCH)
    }

    override suspend fun setGamepadConfig(config: String) {
        // TODO: TX 105 (TX_SET_GAMEPAD_CONFIG)
    }

    override fun onGamepadEvent(): Flow<String> {
        // TODO: TX 104 (com.d4trainer.IGamepadCallback, event 1)
        return emptyFlow()
    }
}
```

### Pemasangan di `Application.onCreate()` Launcher Asli

```kotlin
import android.app.Application
import com.example.bridge.RealLauncherGameBridge
import com.example.ui.state.SimpleViewModel

class MyLauncherApp : Application() {
    override fun onCreate() {
        super.onCreate()

        SimpleViewModel.bridgeProvider = {
            RealLauncherGameBridge(applicationContext)
        }

        SimpleViewModel.onRealLaunchRequested = { mode, version, trainerEnabled ->
            // TODO: panggil fungsi launch GTA V asli (set CLI, GTAV_GAME_DIR, GTAV_USER_DIR,
            // lalu startActivity ke version.activityClass)
            // Kembalikan true jika ditangani launcher asli.
            false
        }
    }
}
```

---

## 6. Mapping Versi & Transaksi Binder (Referensi Cepat)

| Versi | Code | Activity Target | Engine Lib | Trainer Lib | Bodyguard Lib |
| --- | --- | --- | --- | --- | --- |
| `1.61.1` | `1` | `com.d4trainer.plus.GTAVNativeActivity161` | `libgt61.so` | `libd4trainer161.so` | `libd4bodyguard161.so` |
| `1.73.0` | `2` | `com.thegwchr.fuzzy.GTAVNativeActivity` | `libgtav.so` | `libd4trainer.so` | `libd4bodyguard.so` |

- `TX 2` : Cek status Online (`1`/`0`)
- `TX 3` : Ambil mode launch string
- `TX 4` : Status NativeBridge
- `TX 5` : Routing command (`pl_bg_*` → `libd4bodyguard*`, `ext_*` → `libd4ext`, lainnya → `libd4trainer*`)
- `TX 6` / `TX 7` : Monitor RAM
- `TX 101` : `setTouch`
- `TX 102` : `exec` sinkron (`D4ExtBridge.execBinderCommand`)
- `TX 103` : `setAspect`
- `TX 104` : Callback gamepad (`IGamepadCallback`, event 1)
- `TX 105` : `setGamepadConfig`
- `TX 106` : `setMenuState`

---

## 7. Checklist Akhir Setelah Merge di Antigravity / Android Studio

- [ ] Build debug APK berhasil tanpa unresolved import atau konflik versi Compose/Kotlin.
- [ ] `AndroidManifest.xml` mempertahankan `android:screenOrientation="sensorLandscape"`, `process=":game"`, dan permission asli launcher.
- [ ] `update.rpf` tetap berjalan otomatis via engine bawaan launcher asli.
- [ ] Tombol `PLAY / LAUNCH` menampilkan loading screen adaptif (spinner **iOS 27** atau spektrum **Google Pixel**) lalu memicu `onRealLaunchRequested`.
- [ ] Pergantian gaya **iOS 27 ↔ Pixel M3**, 20 tema, warna font judul, opacity/blur Launcher & Trainer tetap berfungsi penuh.
- [ ] Guard `SessionMode.ONLINE` tetap mengembalikan `"-3|Disabled in Online session (SP-only)"`.
- [ ] Dites di HP Android asli bersama data GTA V.
