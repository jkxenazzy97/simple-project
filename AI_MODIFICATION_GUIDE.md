# Simple Project — Panduan Modifikasi (Untuk AI & Developer)

> **Catatan untuk AI Agent (OpenAI, Antigravity, Gemini, Claude, dsb.) maupun Developer:**  
> File ini adalah instruksi resmi project **Simple Project v1.0** dengan **SIMP TRAINER v1.0**.  
> **Baca seluruh file ini sebelum mengubah kode apa pun.**

---

## 1. Identitas & Aturan Utama Project

- **Nama Aplikasi (Launcher):** `Simple Project`
- **Nama Trainer Overlay:** `SIMP` / `SIMP TRAINER`
- **Versi Saat Ini:** `1.0` (`versionCode = 1`, `versionName = "1.0"`)
- **Orientasi Layar:** **Landscape** (`sensorLandscape` di `AndroidManifest.xml`). Jangan ubah menjadi portrait.
- **Bahasa Desain:** **Pure iOS 27 Liquid Glass** — kaca gelap netral obsidian/graphite, rim spekular putih tipis, sudut membulat lembut, font **Inter** (`res/font/inter.ttf`).
  - Hindari warna hijau/teal norak atau gradasi biru mencolok pada launcher.
  - Jangan gunakan banner strip ala aplikasi referensi lama di dalam trainer (gunakan `IosGlassTrainerHeader`).
- **Arsitektur Game Bridge:** Saat ini memakai `MockGameBridge` (tanpa `.so`, tanpa hook native, tanpa aset berhak cipta). `AndroidGameBridge` disiapkan sebagai stub untuk integrasi lanjutan.

### Pembuat & Tautan Resmi (Jangan Dihapus/Diubah Tanpa Izin)
- **Instagram:** https://www.instagram.com/hoffencaffein?knvt=MXRuZnl4MHllbGg4Yg==
- **TikTok:** https://www.tiktok.com/@draccotech?_r=1&_t=ZS-9CbG1FUtQ5E
- **Saluran WhatsApp (Tutorial GTA V, Mod, Mod Pack, Trainer):** https://whatsapp.com/channel/0029VbDb0SYAe5Vm8V03mj2L
- **Donasi (SociaBuzz):** https://sociabuzz.com/draccotech

---

## 2. ATURAN EMAS (STRICT NON-DESTRUCTIVE RULE)

Saat pengguna meminta **penambahan fitur baru** atau **perbaikan spesifik**:

1. **FOKUS 100% HANYA PADA FITUR YANG DIMINTA.**
2. **JANGAN mengganggu, menghapus, merombak ulang, atau me-refactor bagian lain yang sudah berjalan.**
3. **JANGAN mengubah tema global, warna, font, navigasi, tautan sosial media pembuat, atau orientasi landscape** kecuali pengguna secara eksplisit memintanya.
4. Gunakan **edit bedah (surgical edits)** — ubah baris/fungsi yang memang perlu saja.
5. Selalu pastikan seluruh panel & rail pada layar **landscape pendek (~360–420dp)** menggunakan `verticalScroll(rememberScrollState())` atau `LazyColumn` agar elemen bawah tidak terpotong.
6. Pertahankan touch target minimal `48.dp` untuk kontrol interaktif dan `testTag` untuk tombol utama.

---

## 3. Peta Struktur Kode

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Entry point, Photo Picker Launcher & Trainer, stage switcher
├── bridge/
│   ├── GameBridge.kt                # Interface komunikasi ke game/engine
│   ├── MockGameBridge.kt            # Implementasi simulasi lokal (SP-only guard, state)
│   └── AndroidGameBridge.kt         # Stub dokumentasi untuk Binder / JNI real
├── data/
│   ├── MenuCatalog.kt               # Daftar menu & perintah trainer SIMP
│   ├── AuxiliaryData.kt             # Data plugin SHV, preset grafis, sample release.json
│   ├── SimplePrefs.kt               # Penyimpanan preferensi (tema, wallpaper, warna toggle, dll.)
│   └── TrainerLocale.kt             # Lokalisasi bahasa (ID / EN / dll.)
├── ui/
│   ├── theme/
│   │   ├── Color.kt                 # Palet warna, preset wallpaper trainer, swatch toggle & aksen
│   │   ├── Theme.kt                 # SimpleTheme, LiquidGlassConfig (termasuk toggleActiveColor)
│   │   ├── Type.kt                  # Font Inter (DisplaySans) & TelemetryMono
│   │   └── LiquidGlass.kt           # Komponen kaca inti: LiquidGlassPanel, Toggle, Slider, Backdrop
│   ├── state/
│   │   └── SimpleViewModel.kt       # StateFlow utama (SimpleUiState) & aksi UI/launcher/trainer
│   ├── components/
│   │   ├── TrainerWindow.kt         # Jendela floating SIMP TRAINER + IosGlassTrainerHeader + HudMonitorView
│   │   ├── MenuItemRow.kt           # Baris menu seragam iOS 27 (tanpa badge huruf A/B/C/P)
│   │   ├── TelemetryCapsule.kt      # Monitor HUD mengambang (Jam Real-Time, FPS, Suhu HP °C, RAM)
│   │   ├── SpeedometerHud.kt        # Modul speedometer terpisah (mudah diganti desain kustom)
│   │   ├── CreatorSocials.kt        # Tautan sosial media pembuat + ikon brand selaras
│   │   └── OnboardingOverlay.kt     # Overlay izin overlay (simulasi)
│   └── screens/
│       ├── LauncherShell.kt         # Kerangka utama launcher landscape + hero card + PLAY/LAUNCH
│       ├── LauncherPages.kt         # Tab Save Manager, Mods Manager, dan Launcher Settings (termasuk Tentang)
│       ├── SettingsPanel.kt         # Panel Pengaturan (dipakai di Launcher & Trainer)
│       └── LauncherAndSavesSheet.kt # Sheet cepat launcher & save manager
app/src/main/res/
├── drawable/
│   ├── ic_simple_project_icon.png   # Ikon aplikasi Simple Project kustom (liquid glass)
│   ├── ic_social_instagram.xml      # Ikon vektor asli Instagram
│   ├── ic_social_whatsapp.xml       # Ikon vektor asli WhatsApp
│   ├── ic_social_tiktok.xml         # Ikon vektor asli TikTok
│   ├── ic_social_sociabuzz.xml      # Ikon vektor SociaBuzz
│   ├── img_simp_car_hero.jpg        # Artwork mobil studio untuk hero banner
│   └── img_simp_glass_banner.jpg    # Artwork kaca abstrak untuk wallpaper trainer preset
├── font/inter.ttf                   # Font Google Inter lokal
└── values/strings.xml               # app_name, brand_trainer, brand_version (VERSI 1.0)
```

---

## 4. Cara Memodifikasi UI dengan Benar

- **Warna & Aksen:** Ubah atau tambahkan swatch di `ui/theme/Color.kt` (`GlassColorSwatches.toggleColors`, `accentColors`, atau `TrainerPalettes`). Hindari hardcode warna hijau/biru mencolok langsung di composable.
- **Permukaan Kaca & Transparan Pure:** Selalu bungkus kartu/panel baru memakai `LiquidGlassPanel(...)`, tombol saklar memakai `LiquidGlassToggle(...)` (proporsi seragam `46×27dp`), dan slider memakai `LiquidGlassSlider(...)` dari `ui/theme/LiquidGlass.kt`. Mode `TrainerWallpaperPreset.TRANSPARENT` + slider opasitas sampai `8%` memberi efek kaca bening penuh.
- **Header & Baris Trainer:** Jangan menambahkan kembali kotak huruf monogram `S` di header maupun badge huruf (`A/B/C/P`) di depan judul baris menu.
- **Tipografi:** Gunakan `DisplaySans` (`Inter`) untuk judul/teks UI dan `TelemetryMono` untuk badge versi/angka/label teknis.
- **Wallpaper Terpisah:** Launcher dan Trainer memiliki state wallpaper berbeda (`customWallpaper` vs `customTrainerWallpaper` dan preset masing-masing). Jangan menyatukan keduanya kembali.
- **Ikon Sosial Media:** Gunakan drawable resmi yang sudah ada di `res/drawable/ic_social_*.xml` lewat `CreatorSocials.kt`. Semua wadah ikon harus tetap berukuran dan beradius seragam (iOS 27 squircle).

---

## 5. Cara Menambahkan Fitur Baru Tanpa Merusak Fitur Lama

### A. Mengubah Desain Speedometer (NFSgauge) / HUD Monitor
- **Default OFF:** Monitor bar (`showTelemetry`) dan Speedometer (`showSpeedometer`) **wajib nonaktif secara default** dan hanya diaktifkan pengguna lewat menu **Trainer › HUD & Monitor** (`hud_ops`).
- **Pure NFSgauge Tanpa Bingkai iOS:** `ui/components/SpeedometerHud.kt` merender 4 skin asli **NFSgauge v2.63.2** (`HP2`, `NFS 2015`, `Modern`, `Custom yahiba`) secara transparan murni tanpa kartu/glass iOS di belakangnya.
- **Pemuatan File PNG Asli:** `data/NfsGaugeConfig.kt` (`NfsGaugeAssetLoader`) memuat file `NFSgauge_rc1.png`–`rc20.png` dari `<externalFilesDir>/NFSgauge/` dan `custom_*.png` dari `<externalFilesDir>/NFSgauge/custom_NFSgauge/` (tanpa izin penyimpanan luas). Bila file belum disalin, otomatis memakai Canvas bawaan yang setia dengan sprite sheet `daftar_gambar.png`.
- **Suhu HP:** `SimpleViewModel.readBatteryTemperatureC()` membaca suhu baterai perangkat asli melalui `Intent.ACTION_BATTERY_CHANGED` (`BatteryManager.EXTRA_TEMPERATURE / 10f`) tanpa izin tambahan.

### B. Menambah Item / Submenu Baru di `SIMP TRAINER`
1. Tambahkan definisi menu/toggle/aksi di `data/MenuCatalog.kt`.
2. Jika butuh perilaku baru saat dijalankan, tambahkan handler di `bridge/MockGameBridge.kt` (dan jaga guard SP-only untuk mode Online).
3. Jika butuh state baru, tambahkan properti bertipe jelas dengan nilai default di `SimpleUiState` (`ui/state/SimpleViewModel.kt`) agar kode lama tidak perlu diubah.
4. Simpan preferensi persisten di `data/SimplePrefs.kt` hanya jika memang diperlukan.

### C. Menambah Bagian Baru di `Mods Manager` atau `Launcher`
1. Tambahkan enum entry pada `ModsSection` atau `LauncherTab` di `ui/state/SimpleViewModel.kt`.
2. Tambahkan cabang `when` baru di `ui/screens/LauncherPages.kt` menggunakan `LiquidGlassPanel` dan `verticalScroll(rememberScrollState())`.
3. Jangan mengubah logika cabang lain yang sudah ada.

### D. Menambah Link Sosial / Info Pembuat
1. Ubah **hanya** daftar di `CreatorSocialLinks` (`ui/components/CreatorSocials.kt`) karena komponen ini dipakai bersama oleh halaman **Tentang** di Launcher maupun **Tentang Simple Project** di Trainer.

---

## 6. Checklist Sebelum Selesai

- [ ] Versi `Simple Project` dan `SIMP TRAINER` tetap sinkron (`1.0` kecuali diminta naik versi).
- [ ] Orientasi tetap `sensorLandscape`.
- [ ] Tidak ada bagian UI bawah yang terpotong pada layar landscape kecil.
- [ ] Tidak ada fitur lama atau tautan pembuat yang hilang/rusak.
- [ ] Build Android (`./gradlew assembleDebug` / `compile_applet`) berhasil tanpa error.
- [ ] Jangan memodifikasi `signingConfigs`, `namespace = "com.example"`, atau `debug.keystore`.
