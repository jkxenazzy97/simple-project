# Panduan Integrasi ke Launcher Asli (Final Build)

Dokumen ini merangkum titik sambung bersih agar project **Simple Project** (Launcher UI + **SIMP TRAINER** + **KNVJ Mod Tahap 1–6** + **ENB** + dual gaya **iOS 27 Liquid Glass** & **Google Pixel Material You**) bisa langsung dikawinkan dengan launcher GTA V asli tanpa membongkar kode UI.

> **Mau langsung lempar ke Antigravity?** Buka **`ANTIGRAVITY_MERGE_KIT.md`** — di sana sudah ada prompt siap tempel, checklist bahan dari launcher asli, daftar lengkap file/resource/dependency yang harus dicopy, serta template adapter `RealLauncherGameBridge`.

## 1. Titik Sambung Utama (`GameBridge` & Peluncuran Game)

Semua perintah dari UI Trainer menuju game melewati antarmuka `com.example.bridge.GameBridge`.
Saat ini secara default aplikasi memakai `MockGameBridge` (aman untuk preview UI).

Untuk menyambungkan ke launcher asli (`com.d4trainer.IGameSession` / JNI / Binder), daftarkan provider **sebelum** `MainActivity` dibuat (misalnya di `Application.onCreate()`):

```kotlin
import com.example.ui.state.SimpleViewModel

SimpleViewModel.bridgeProvider = {
    MyRealAndroidGameBridge(context) // implementasi com.example.bridge.GameBridge
}

SimpleViewModel.onRealLaunchRequested = { mode, version, trainerEnabled ->
    // Launch Intent ke GTAVNativeActivity161 / GTAVNativeActivity di sini
    // Return true jika peluncuran sudah ditangani launcher asli
    launchRealGameActivity(mode, version, trainerEnabled)
    true
}
```

Referensi kontrak Binder & mapping TX sudah didokumentasikan di:
- `app/src/main/java/com/example/bridge/GameBridge.kt`
- `app/src/main/java/com/example/bridge/AndroidGameBridge.kt`

## 2. Daftar Transaksi & Mapping Versi Data Game

| Versi | Code | Activity Target | Engine Lib | Trainer Lib | Bodyguard Lib |
| --- | --- | --- | --- | --- | --- |
| `1.61.1` | `1` | `com.d4trainer.plus.GTAVNativeActivity161` | `libgt61.so` | `libd4trainer161.so` | `libd4bodyguard161.so` |
| `1.73.0` | `2` | `com.thegwchr.fuzzy.GTAVNativeActivity` | `libgtav.so` | `libd4trainer.so` | `libd4bodyguard.so` |

**Guard Online (Wajib Dipertahankan):**
- Bila `SessionMode.ONLINE`, `GameBridge.exec(...)` harus mengembalikan `CommandResult.onlineBlocked()` (`"-3|Disabled in Online session (SP-only)"`).

## 3. Struktur Paket Utama

- `com.example.MainActivity` — Host Compose root, theme provider (`LiquidGlassConfig`), overlay **SIMP TRAINER**, dan `LaunchLoadingOverlay`.
- `com.example.ui.state.SimpleViewModel` — State global tunggal (`SimpleUiState`), preferensi, sesi, peluncuran, bridge command log, ENB, Save Manager, dan KNVJ Mod.
- `com.example.data.SimplePrefs` — Penyimpanan lokal SharedPreferences (termasuk `ui_design_style`, tema 20 preset, warna judul kustom, opacity/blur Launcher & Trainer secara terpisah).
- `com.example.ui.theme.Color.kt` — `UiDesignStyle` (`IOS_GLASS` / `PIXEL_ANDROID`) dan 20 palet warna termasuk 4 tema resmi Google Pixel (`PIXEL_BAY`, `PIXEL_HAZEL`, `PIXEL_BERRY`, `PIXEL_PORCELAIN`).
- `com.example.ui.theme.LiquidGlass.kt` — Komponen adaptif (`LiquidBackgroundCanvas`, `LiquidGlassPanel`, `LiquidGlassTile`, `LiquidGlassToggle`, `LiquidGlassSlider`, `LiquidGlassDialog`) yang otomatis berubah struktur antara iOS 27 Glass dan Material 3 Expressive Pixel.
- `com.example.ui.components.LaunchLoadingOverlay.kt` — Layar loading dual gaya: spinner 12-bilah klasik untuk iOS & spektrum equalizer + lencana bergerigi + progress bar bergelombang untuk Google Pixel.
- `com.example.ui.components.TrainerWindow.kt` — Jendela overlay mengambang **SIMP TRAINER** dengan header khusus iOS 27 / Pixel Android serta tombol ganti gaya 1-ketuk.
- `com.example.ui.screens.knvj.*` — Modul KNVJ Mod lengkap Tahap 1–6 (staging, validasi SHA-256, backup, radio/livery, perawatan, riwayat, setelan).

## 4. Checklist Sebelum Merge ke Project Launcher Asli

1. Ganti `MockGameBridge` lewat `SimpleViewModel.bridgeProvider` (tidak perlu menghapus `MockGameBridge.kt` jika masih ingin mode UI preview).
2. Sambungkan `SimpleViewModel.onRealLaunchRequested` ke mekanisme launch `GTAVNativeActivity*` bawaan launcher asli.
3. Pertahankan pembaruan `update.rpf` lewat engine bawaan launcher asli (KNVJ hanya menangani modul modifikasi/staging terpisah).
4. Jika memasang overlay trainer langsung di dalam proses/service game asli (`OverlayService`), pasang composable `TrainerWindow` di dalam `LiquidGlassTheme` + `CompositionLocalProvider(LocalGlassConfig provides ...)` agar semua 20 tema, warna font judul, dan gaya iOS/Pixel tetap identik.
