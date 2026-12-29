# Simple Project — Panduan Modifikasi (Untuk AI & Developer)

> **Catatan untuk AI Agent (Antigravity, Gemini, Claude, OpenAI, dsb.) maupun Developer:**  
> File ini adalah instruksi resmi **Simple Project v1.0** dengan **SIMP TRAINER v1.0** & **KNVJ Mod Tahap 1–6**.  
> Untuk menggabungkan project ini ke launcher GTA V asli, baca juga **`ANTIGRAVITY_MERGE_KIT.md`** dan **`INTEGRATION_GUIDE.md`**.

---

## 1. Identitas & Aturan Utama Project

- **Nama Aplikasi (Launcher):** `Simple Project` (judul di top bar Launcher: `Simple`)
- **Nama Trainer Overlay:** `SIMP` / `SIMP TRAINER`
- **Versi Saat Ini:** `1.0` (`versionCode = 1`, `versionName = "1.0"`)
- **Orientasi Layar:** **Landscape** (`sensorLandscape` di `AndroidManifest.xml`). Jangan ubah menjadi portrait.
- **Dual Sistem Desain Struktural (`UiDesignStyle`):**
  - **`IOS_GLASS` (`iOS 27 Liquid Glass`)**: kaca tembus pandang, blur, rim spekular, switch oval `46×27dp`, header `IosGlassTrainerHeader`, loading spinner 12-bilah klasik.
  - **`PIXEL_ANDROID` (`Google Pixel Material You`)**: permukaan tonal adaptif, latar organik & dot-matrix, switch M3 Expressive `52×32dp` dengan ikon centang, slider tebal `10dp` dengan thumb vertikal, header `PixelAndroidTrainerHeader`, loading spektrum equalizer + lencana bergerigi + progress bar bergelombang.
  - Tombol ganti gaya 1-ketuk tersedia di header Launcher (`launcher_style_toggle_pill`), header Trainer (`trainer_style_switch_btn`), dan kartu pratinjau animasi di `SettingsPanel`.
- **Total Tema:** **20 tema** (termasuk 4 tema resmi Google Pixel: `PIXEL_BAY`, `PIXEL_HAZEL`, `PIXEL_BERRY`, `PIXEL_PORCELAIN`) + kustom warna font judul (`customTitleColorId`).
- **Tipografi Lokal:** `res/font/inter.ttf`, `res/font/jetbrains_mono.ttf`, `res/font/plus_jakarta_sans.ttf`.
- **Arsitektur Game Bridge:** Default memakai `MockGameBridge` untuk preview UI, dan sudah siap disambungkan ke launcher asli lewat `SimpleViewModel.bridgeProvider` & `SimpleViewModel.onRealLaunchRequested`.
- **Catatan `update.rpf`:** Pembaruan `update.rpf` tetap harus memakai engine otomatis bawaan launcher asli (bukan manual KNVJ).

### Pembuat & Tautan Resmi (Jangan Dihapus/Diubah Tanpa Izin)
- **Instagram:** https://www.instagram.com/hoffencaffein?knvt=MXRuZnl4MHllbGg4Yg==
- **TikTok:** https://www.tiktok.com/@draccotech?_r=1&_t=ZS-9CbG1FUtQ5E
- **Saluran WhatsApp:** https://whatsapp.com/channel/0029VbDb0SYAe5Vm8V03mj2L
- **Donasi (SociaBuzz):** https://sociabuzz.com/draccotech

---

## 2. ATURAN EMAS (STRICT NON-DESTRUCTIVE RULE)

1. Fokus hanya pada fitur atau perbaikan yang diminta.
2. Jangan menghapus, merombak ulang, atau merusak fitur yang sudah stabil.
3. Pertahankan kedua gaya (`IOS_GLASS` & `PIXEL_ANDROID`), orientasi `sensorLandscape`, dan tautan pembuat.
4. Pastikan semua panel pada layar landscape pendek (~360–420dp) mendukung `verticalScroll` atau `LazyColumn`.
5. Pertahankan touch target minimal `48.dp` dan `Modifier.testTag(...)` pada tombol utama.

---

## 3. Peta Struktur Kode Terverifikasi

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Entry point, Photo Picker, LaunchLoadingOverlay, overlay SIMP TRAINER
├── bridge/
│   ├── GameBridge.kt                # Interface komunikasi ke game/engine
│   ├── MockGameBridge.kt            # Simulasi lokal (SP-only guard)
│   └── AndroidGameBridge.kt         # Stub dokumentasi Binder / JNI real
├── data/
│   ├── AuxiliaryData.kt             # Data plugin SHV, preset grafis, tema tombol sentuh
│   ├── DriftConfig.kt               # Konfigurasi Drift / Wheelie / 4x4
│   ├── EnbCatalog.kt                # Katalog parameter ENB
│   ├── MenuCatalog.kt               # Daftar menu & perintah SIMP TRAINER
│   ├── NfsGaugeConfig.kt            # Konfigurasi & loader aset NFSgauge
│   ├── NosConfig.kt                 # Konfigurasi NOS
│   ├── SimplePrefs.kt               # Preferensi lokal (ui_design_style, tema, font judul, opacity/blur)
│   ├── TrainerLocale.kt             # Lokalisasi ID / EN
│   └── knvj/
│       ├── KnvjBackupStore.kt
│       ├── KnvjCarInstaller.kt
│       ├── KnvjContentEngine.kt
│       ├── KnvjExtraEngine.kt
│       ├── KnvjMaintenanceEngine.kt
│       └── KnvjStorage.kt
└── ui/
    ├── theme/
    │   ├── Color.kt                 # UiDesignStyle, 20 tema, preset wallpaper, swatch warna judul/toggle/aksen
    │   ├── Theme.kt                 # SimpleTheme & LiquidGlassConfig (isPixel)
    │   ├── Type.kt                  # DisplaySans & TelemetryMono
    │   └── LiquidGlass.kt           # Komponen adaptif iOS 27 Glass <-> Pixel Material You
    ├── state/
    │   ├── SimpleViewModel.kt       # State global + bridgeProvider + onRealLaunchRequested
    │   └── KnvjState.kt             # State KNVJ Mod Tahap 1–6
    ├── components/
    │   ├── CreatorSocials.kt
    │   ├── DriftHandlingView.kt
    │   ├── LaunchLoadingOverlay.kt  # Spinner iOS 12-bilah & spektrum equalizer Pixel
    │   ├── MenuItemRow.kt
    │   ├── NosHud.kt
    │   ├── OnboardingOverlay.kt
    │   ├── SpeedometerHud.kt
    │   ├── TelemetryCapsule.kt
    │   └── TrainerWindow.kt         # Overlay SIMP TRAINER (IosGlassTrainerHeader & PixelAndroidTrainerHeader)
    └── screens/
        ├── EnbPanel.kt
        ├── GameAndModsSheet.kt
        ├── LauncherAndSavesSheet.kt
        ├── LauncherPages.kt
        ├── LauncherShell.kt
        ├── SettingsPanel.kt         # Shared Launcher & Trainer settings + switcher animasi iOS/Pixel
        └── knvj/
            ├── KnvjStageOneViews.kt
            ├── KnvjStageTwoViews.kt
            ├── KnvjStageThreeViews.kt
            ├── KnvjStageFourViews.kt
            ├── KnvjStageFiveViews.kt
            └── KnvjStageSixViews.kt
```

### Resource Utama (`app/src/main/res/`)
- `drawable/`: `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_n2o_icon.png`, `ic_simple_project_icon.png`, `ic_social_instagram.xml`, `ic_social_sociabuzz.xml`, `ic_social_tiktok.xml`, `ic_social_whatsapp.xml`, `img_simp_glass_banner.jpg`, `img_simple_mod_bay_1798499870374.jpg`
- `font/`: `inter.ttf`, `jetbrains_mono.ttf`, `plus_jakarta_sans.ttf`
- `values/`: `strings.xml`, `colors.xml`, `themes.xml`

---

## 4. Checklist Sebelum Build

- [ ] Versi `Simple Project` dan `SIMP TRAINER` sinkron (`1.0`).
- [ ] Orientasi tetap `sensorLandscape`.
- [ ] Kedua gaya (`IOS_GLASS` & `PIXEL_ANDROID`) dan warna font judul tetap konsisten di Launcher & Trainer.
- [ ] `compile_applet` / `./gradlew assembleDebug` sukses tanpa error.
- [ ] Jangan memodifikasi `signingConfigs`, `namespace`, atau `debug.keystore` di repo ini.
