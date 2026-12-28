# 01 — Identitas APK & Struktur Paket

## 1. Metadata aplikasi (`aapt2 dump badging` + manifest)

| Field | Nilai |
|---|---|
| Package | `com.d4trainer.gtav` |
| versionName | `3.1` |
| versionCode | `42` |
| Label aplikasi | `Grand Theft Auto V` |
| minSdkVersion | `30` |
| targetSdkVersion | `36` |
| compileSdkVersion | `36` (`Android 16` / codename `16`) |
| platformBuildVersion | code `36` / name `16` |
| `isGame` | `true` |
| `appCategory` | `game` |
| `debuggable` | `false` |
| `allowBackup` | `false` |
| `extractNativeLibs` | `false` |
| Tema | `@android:style/Theme.Black.NoTitleBar.Fullscreen` |
| Ikon | `@mipmap/ic_launcher`, `@mipmap/ic_launcher_round` |
| ABI yang dibundel | hanya `arm64-v8a` |
| Launchable activity | `com.thegwchr.fuzzy.LauncherActivity` |
| Ukuran APK | 130.652.151 byte |
| SHA-256 APK | `39b5ae82252bb33f92c1cf13dae3ddcefa60f447cfb13e5a8a96f9a20d604d4b` |
| Anggaran file META-INF | `D4T.SF`, `D4T.RSA`, `MANIFEST.MF` (nama signature kustom `D4T`, bukan `CERT` bawaan) |

## 2. Permission & fitur (manifest)

| Permission / feature | Keterangan pemakaian dari kode |
|---|---|
| `INTERNET` | Update/release (`ReleaseCheck`, `AppUpdate`, `GwscClient`), server GWSC |
| `ACCESS_NETWORK_STATE` | Cek koneksi untuk update/download |
| `FOREGROUND_SERVICE` | `TrainerOverlayService`, `DownloadService` |
| `FOREGROUND_SERVICE_DATA_SYNC` | `DownloadService` (tipe `dataSync`) |
| `FOREGROUND_SERVICE_SPECIAL_USE` | `TrainerOverlayService` (tipe `specialUse`) |
| `POST_NOTIFICATIONS` | Notifikasi foreground service (request di `D4TBootstrap.onLauncherResume`) |
| `WAKE_LOCK` | Menjaga layar/perangkat saat game/streaming |
| `REQUEST_INSTALL_PACKAGES` | Install APK update (`UpdateActivity`/`InstallResult`) |
| `MANAGE_EXTERNAL_STORAGE` | Akses penuh storage untuk folder game kustom/save/mods |
| `VIBRATE` | Getaran (touch/gamepad/UI) |
| `SYSTEM_ALERT_WINDOW` | Overlay menu & HUD mengambang dari `:trainer` |
| `uses-feature gamepad` | `required=false` |
| `uses-feature vulkan.level` | `required=false`, `version=1` |

## 3. Komponen manifest (semua)

| Komponen | Tipe | Proses | Exported | Catatan |
|---|---|---|---|---|
| `com.thegwchr.fuzzy.LauncherActivity` | Activity | utama (`com.d4trainer.gtav`) | `true` | `MAIN`/`LAUNCHER`, `sensorLandscape`, `resizeableActivity=false`, `configChanges` lengkap |
| `com.thegwchr.fuzzy.UpdateActivity` | Activity | utama | `false` | Layar update/install APK |
| `com.thegwchr.fuzzy.InstallResult` | Receiver | utama | `false` | Hasil instalasi APK update (`REQUEST_INSTALL_PACKAGES`) |
| `com.thegwchr.fuzzy.DownloadService` | Service | utama (tanpa `process`) | `false` | `foregroundServiceType="dataSync"` |
| `com.thegwchr.fuzzy.GTAVNativeActivity` | Activity | `:game` | `false` | `hardwareAccelerated=false`, `resizeableActivity=false`, `sensorLandscape`, `android.app.lib_name="gtav"` |
| `com.d4trainer.plus.GTAVNativeActivity161` | Activity | `:game` | `false` | Atribut sama, `android.app.lib_name="gt61"`; di source hanya `extends GTAVNativeActivity` tanpa isi |
| `com.d4trainer.overlay.TrainerOverlayService` | Service | `:trainer` | `false` | FGS `specialUse`, properti `android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE="Floating D4 TRAINER overlay for single-player offline Story mode"` |
| `com.d4trainer.plus.EnbDocuments` | Activity | `:trainer` | `false` | `excludeFromRecents`, tema translucent; impor/ekspor preset `.enb` |
| `com.d4trainer.plus.HorizonPhoto` | Activity | `:trainer` | `false` | `excludeFromRecents`, tema translucent; ambil gambar panel |
| `com.d4trainer.overlay.ThemeTransferActivity` | Activity | `:trainer` | `false` | `excludeFromRecents`, tema translucent; transfer tema overlay |

Manifest lengkap ada di `LAMPIRAN_AndroidManifest.xml`.

## 4. DEX & kode Java

| File | Ukuran | Kelas`.java` dgn penanda asal (jadx) |
|---|---|---|
| `classes.dex` | 908.868 byte | 70 |
| `classes2.dex` | 323.928 byte | 85 |
| `classes3.dex` | 2.250.832 byte | 101 |
| **Total** | **3.483.628 byte** | **257 file `.java`** (163.418 baris) |

Pembagian 257 file source hasil jadx:

| Paket | Jumlah | Isi utama |
|---|---|---|
| `com.d4trainer.*` | 100 | Trainer: `plus` 76, `bodyguard` 11, `perf` 3, `spawner` 3, `adapter` 2, `overlay` 2, `core` 1, `ext` 1, `gtav` 1 (`R.java`) |
| `com.thegwchr.fuzzy` | 94 | Basis APK GTA V Android (port "fuzzy"): launcher, NativeActivity, mods, save, update, media, touch |
| Obfuscated `a`–`g` + `android.window` | 63 | `a` 8, `b` 2, `c` 29, `d` 9, `e` 12, `f` 1, `g` 1, `android.window` 1 |

Daftar lengkap kelas: `LAMPIRAN_daftar_kelas_java.txt`.

## 5. Native library (`lib/arm64-v8a/`, 13 file)

| File | Ukuran (byte) | JNI exports | Catatan |
|---|---:|---:|---|
| `libgtav.so` | 53.102.504 | 18 | Engine GTA untuk activity `GTAVNativeActivity` (versi data **1.73.0**); DT_NEEDED `libfzvulkan.so`, `libaaudio.so` |
| `libgt61.so` | 52.976.552 | 18 | Engine GTA untuk activity `GTAVNativeActivity161` (versi data **1.61.1**); DT_NEEDED sama |
| `libd4ext.so` | 1.377.032 | 17 | Bridge utama trainer: hook mods/redirect, `ext_*`, grafis, gamepad, touch, `D4Plugins.attach/state` |
| `libd4trainer.so` | 475.136 | 8 | Native bridge trainer untuk data **1.73.0** (`NativeBridge`) |
| `libd4trainer161.so` | 475.136 | 8 | Native bridge trainer untuk data **1.61.1** |
| `libd4bodyguard.so` | 58.960 | 4 | Native bridge bodyguard untuk data **1.73.0** |
| `libd4bodyguard161.so` | 58.960 | 4 | Native bridge bodyguard untuk data **1.61.1** |
| `libd4pedabi.so` | 25.848 | 0 | Dimuat `D4Plugins` untuk plugin jenis ke-3 (`KillCamera.so`) |
| `libfzvulkan.so` | 339.512 | 0 | Library Vulkan/grafis milik engine (`DT_NEEDED` libgtav/gt61) |
| `libhook_impl.so` | 251.440 | 0 | Library hook (tidak dipanggil `loadLibrary` dari Java) |
| `libmain_hook.so` | 4.400 | 0 | Library hook (tidak dipanggil dari Java) |
| `libfile_redirect_hook.so` | 4.184 | 0 | Library hook redirect file (tidak dipanggil dari Java) |
| `libgsl_alloc_hook.so` | 4.496 | 0 | Library hook alokasi (tidak dipanggil dari Java) |

SHA-256 tiap `.so`, daftar ekspor JNI lengkap, dan `DT_NEEDED` ada di
`LAMPIRAN_JNI_exports.txt`.

Nama library yang dimuat dari Java (`System.loadLibrary`):

| Pemanggil | Library |
|---|---|
| `D4ExtBridge.ensureLoaded()` / `HorizonSettings` / `D4Plugins` | `d4ext` |
| `D4ExtBridge.installEarlyOpenIVModsHook()` | `gtav` atau `gt61` (`GameVersionDetector.getEngineLibName`) |
| `NativeBridge.a()` | `d4trainer` atau `d4trainer161` (`getTrainerLibName`) |
| `BodyguardNativeBridge` | `d4bodyguard` atau `d4bodyguard161` (`getBodyguardLibName`) |
| `D4Plugins.start()` (plugin kind 3) | `d4pedabi` |

## 6. Aset (`assets/`)

| Path | Jumlah file | Ukuran | Isi |
|---|---:|---:|---|
| `assets/achievements/` | 155 | 501 KB | `achievements.json` + gambar `ACHxx.jpg`/`_gray.jpg` |
| `assets/horizon/` | 205 | 6,0 MB | Aset UI "Horizon" (ikon, `art_*.png`, `car_*`, `class_*`, folder `stt`) |
| `assets/hud/` | 2 | 244 KB | `chalet.otf`, `font.bin` (font HUD) |
| `assets/launcher/` | 13 | 3,3 MB | Background/cover launcher; varian `online/` dan `sandbox/` |
| `assets/sandbox_save/` | 1 | 568 KB | `SGTA50000` — template save 100% untuk mode Sandbox |
| `assets/touch/` | 84 | 42 MB | Ikon kontrol sentuh + `atlas.bin` |
| `assets/ui/` | 4 | 3,5 MB | `select_choose.wav`, `select_choose_accept.wav`, `select_choose_back-or-decline.wav`, `snd0_bgm.mp3` |
| `assets/pipeline-seed.list` | 1 | 2.080.524 byte | Data biner pipeline (magic `GVPL`, lihat `06_ASET_SERVER_UPDATER.md`) |
| `assets/origins.conf` | 1 | 854 byte | 4 URL release `https://.../release.json` |
| `assets/preload-url` | 1 | 45 byte | `https://gw-download.dodster.lol/release.json` |
| `assets/gwsc.properties` | 1 | 156 byte | `SERVER_NAME`, `SERVER_HOST`, `WEB_URL`, `SELF_SIGNED_CERT=1` |
| `assets/build-stamp` | 1 | 11 byte | `1797820442` = 2026-12-21 09:34:02 WIB |

Rincian isi aset: `LAMPIRAN_inventaris_aset.txt`.
