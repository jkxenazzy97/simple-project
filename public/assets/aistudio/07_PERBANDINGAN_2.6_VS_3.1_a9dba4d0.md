# 07 — Perbandingan D4 Trainer 2.6 vs 3.1

> **Batasan bukti:** angka dan fakta v2.6 diambil dari dokumen audit lama di
> `/storage/emulated/0/knvj project/` (`AUDIT_D4.md`,
> `references/CARA_KERJA_D4_RUNTIME.md`, `references/KATALOG_MODIFIKASI_D4.md`,
> `references/PEMETAAN_FITUR_D4.md`). APK/folder v2.6 sudah tidak ada di
> `/storage/emulated/0/Download`, dan v2.6 **tidak didekompilasi ulang** untuk
> audit ini. Semua fakta v3.1 berasal dari dekompilasi APK 3.1 di
> `~/work/d4/`.

## 1. Identitas & ukuran

| Item | v2.6 (dari audit lama) | v3.1 (terverifikasi) |
|---|---|---|
| Package | `com.d4trainer.gtav` | `com.d4trainer.gtav` |
| versionName / versionCode | `2.6` / `40` | `3.1` / `42` |
| Ukuran APK | ±124 MB | 130.652.151 byte |
| minSdk / targetSdk | 30 / 36 | 30 / 36 |
| `isGame` | `true` | `true` |
| Jumlah entri folder ekstrak | 302 entri | (tidak dihitung ulang; 13 `.so`, 3 dex, 7 folder aset) |
| Dex | `classes.dex` 541 class, `classes2.dex` 224, `classes3.dex` 206 | `classes.dex` 908.868 B, `classes2.dex` 323.928 B, `classes3.dex` 2.250.832 B |
| File Java (jadx) | 219 file | 257 file (163.418 baris) |
| Class `com.d4trainer.*` + `com.thegwchr.fuzzy.*` | 71 + 85 | 100 + 94 |
| Native `.so` (`arm64-v8a`) | 14 | 13 |

## 2. Manifest & komponen

| Komponen | v2.6 | v3.1 |
|---|---|---|
| `LauncherActivity` | ada (tanpa `launchMode`) | ada (`exported=true`, `sensorLandscape`, `resizeableActivity=false`) |
| `UpdateActivity` | ada | ada |
| `DownloadService` | ada | ada (`foregroundServiceType="dataSync"`) |
| `GTAVNativeActivity` (`:game`, `libgtav`) | ada | ada |
| `GTAVNativeActivity161` (`:game`, `libgt61`) | ada | ada |
| `TrainerOverlayService` (`:trainer`, FGS `specialUse`) | ada | ada (+ properti `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`) |
| `ThemeTransferActivity` | ada | ada |
| `EnbDocuments` | tidak disebut di audit lama | **ada** (`:trainer`, `excludeFromRecents`, translucent) |
| `HorizonPhoto` | tidak disebut di audit lama | **ada** (`:trainer`, `excludeFromRecents`, translucent) |
| `InstallResult` (receiver) | tidak disebut di audit lama | **ada** (hasil PackageInstaller) |
| Permission | 11 (INTERNET, FOREGROUND_SERVICE*, POST_NOTIFICATIONS, REQUEST_INSTALL_PACKAGES, MANAGE_EXTERNAL_STORAGE, VIBRATE, SYSTEM_ALERT_WINDOW, WAKE_LOCK, ACCESS_NETWORK_STATE) | 11 (sama, ditambah `FOREGROUND_SERVICE_SPECIAL_USE` & `FOREGROUND_SERVICE_DATA_SYNC` eksplisit) |

## 3. Native & perintah

| Item | v2.6 | v3.1 |
|---|---|---|
| `libd4ext.so` JNI export | 14 (`Java_com_d4trainer_plus_D4ExtBridge_native*`) | **17** (+ `HorizonSettings_nativeGraphics`, `D4Plugins_attach`, `D4Plugins_state`) |
| `ext_*` di `libd4ext.so` | **217** | **244** (+27) |
| `libd4trainer*` JNI | tidak dirinci di audit lama | 8 (`NativeBridge`: nativeExecCommand, nativeGetStatusCode, nativeGetStatusText, nativeGetTickCount, nativeInit, nativeResetAll, nativeSetOnlineBlocked, nativeShutdown) |
| `libd4bodyguard*` JNI | tidak dirinci | 4 (`BodyguardNativeBridge`: nativeExecCommand, nativeInit, nativeSetOnlineBlocked, nativeShutdown) |
| `libd4pedabi.so` | tidak ada di daftar 14 `.so` | **ada** (25.848 byte, dimuat `D4Plugins` kind 3) |
| `libgtav.so` / `libgt61.so` JNI | ada (engine) | 18 + `ANativeActivity_onCreate` masing-masing |
| Plugin SHV ARM64 (`D4Plugins`) | tidak disebut di audit lama | **ada** — ZIP/`.so` ARM64, 5 plugin dikenal (`mapreveal_shv.so`, `DynamicTrafficColors.so`, `KillCamera.so`, `GameplayFixesV.so`, `Tetikciler.so`), batas 16 terpasang / 4 aktif |

Perbedaan daftar `.so`: v2.6 14 file = `libgtav.so` (53 MB), `libgt61.so`
(53 MB), `libd4ext.so`, `libd4trainer*.so`, `libd4bodyguard*.so`,
`libfzvulkan.so`, + 4 hook (`libmain_hook.so`, `libfile_redirect_hook.so`,
`libgsl_alloc_hook.so`, `libhook_impl.so`). v3.1 13 file = komposisi yang
sama tanpa `libd4pedabi` bila dihitung dari daftar lama, tetapi v3.1 **punya**
`libd4pedabi.so`; kemungkinan hitungan 14 di audit lama termasuk file lain
(tidak bisa diverifikasi ulang).

## 4. Alur launch: perubahan penting

| Aspek | v2.6 (audit lama) | v3.1 (kode terverifikasi) |
|---|---|---|
| `installEarlyOpenIVModsHook` | memuat engine + `d4ext`, pasang `nativeInstallModsRedirect`, lalu **`nativeInit()`** langsung sebelum `super.onCreate` | memuat engine + `d4ext`, `GamePressure.start`, `nativeSetModPoolTier`, **`nativeInstallEarlyBootHooks`**, `nativeInstallModsRedirect`; **`nativeInit()` dipanggil belakangan** lewat `initAllWithRetry` (thread `D4T-NativeInit`) setelah `onGameNativeReady` |
| Retry inisialisasi | tidak dirinci | `initAllWithRetry`: hingga 40 percobaan, `NativeBridge` + `BodyguardNativeBridge` + `initSafe()`; bila trainer OFF → `initNonTrainerGameHelpersOnly` |
| Toggle trainer via file | tidak dirinci | `d4t_trainer_enabled.txt` / pref `d4t_trainer_enabled`; OFF → tanpa `libd4trainer`/`libd4bodyguard`/overlay |
| Binder | `IGameSession` (execBinderCommand) | `a.h` kode 2–7 + 101–106 (`TX_SET_TOUCH`, `TX_EXEC_SYNC`, `TX_SET_ASPECT`, `TX_REGISTER_GAMEPAD_CB`, `TX_SET_GAMEPAD_CONFIG`, `TX_SET_MENU_STATE`) |
| Guard online | disebut ada balasan SP-only | `-3|Disabled in Online session (SP-only)` dipaksa di `a.h` kode 5 dan `D4ExtBridge` |

## 5. Pemetaan versi data → Activity → library (koreksi)

Audit v2.6 menuliskan:

- `GTAVNativeActivity` (`libgtav.so`) = data **1.61.1**
- `GTAVNativeActivity161` (`libgt61.so`) = data **1.73.0**

Kode v3.1 (terverifikasi di `GameVersionDetector`):

```java
// buildGameLaunchIntent
Intent intent = new Intent(context,
    (iDetectAndPersist == 2 ? GTAVNativeActivity.class : GTAVNativeActivity161.class));
// initForGameProcess
int i = activity instanceof GTAVNativeActivity161 ? 1 : 2;
// getTrainerLibName / getBodyguardLibName / getEngineLibName
return sCachedVersion == 2 ? "d4trainer" : "d4trainer161";
```

| Versi data | Kode | Activity | `lib_name` | Engine | Trainer lib | Bodyguard lib |
|---|---:|---|---|---|---|---|
| 1.61.1 | 1 | `com.d4trainer.plus.GTAVNativeActivity161` | `gt61` | `libgt61.so` | `libd4trainer161.so` | `libd4bodyguard161.so` |
| 1.73.0 | 2 | `com.thegwchr.fuzzy.GTAVNativeActivity` | `gtav` | `libgtav.so` | `libd4trainer.so` | `libd4bodyguard.so` |

**Status ketidakpastian:** karena 2.6 tidak didekompilasi ulang, tidak bisa
dipastikan apakah kode 3.1 menukar pemetaan atau dokumen audit 2.6 yang
tertukar. Untuk 3.1 pemetaan di atas **pasti** (dibuktikan dari pemilihan
class Intent, `instanceof GTAVNativeActivity161`, nama library, dan `lib_name`
manifest). Label UI v3.1: `App v3.1 • Data: 1.61.1`,
`App v3.1 • Data: 1.73.0`, `App v3.1 • Data: Safe 1.61.1`.

## 6. Fitur & lokalisasi

| Item | v2.6 (audit lama) | v3.1 |
|---|---|---|
| Pasangan terjemahan `D4TLocale.java` | 2.202 | 2.217 `put` di `D4TLocale.java`; ditambah `Spanish.java` 2.285 `put` dan `TrainerLanguages.java` 7.305 `put` |
| Bahasa | en, id, es, pt, vi, zh (disebut di katalog lama) | 6: English, Bahasa Indonesia, Español, Português (Brasil), 简体中文, Tiếng Việt (`D4TLocale.CODES/NAMES`, `LauncherText`) |
| Kategori menu root | `Main > Exit, Favourites, Misc, Object, Player, Players, Settings, Teleport, Time, Vehicle, Weapon, Weather` | `D4 TRAINER > Players, Player Options, Vehicle Options, Teleport Options, Weapon Options, Weather Options, Time Options, Object Spooner, Misc Options, World Options, ENB / Advanced Visuals, Settings, Exit Game` |
| ENB / Advanced Visuals (`enb_ops`, 17 `ext_enb_*`) | tidak disebut | **ada** (`D4TMenuRegistrar`, `ext_enb_*`, `EnbDocuments`, `HorizonSettings.nativeGraphics`) |
| World Options (`world_ops`, 14 `ext_world_*`) | disebut `ext_world_*` di katalog lama | ada sebagai submenu `main` (`ext_main_world`) |
| Menu item | tidak dihitung | `c/v.java` 123 item + registrar (`D4TMenuRegistrar` 4.280 baris, `HorizonMenu` 6.483 baris, `MenuExtender` 43 item) |
| `D4TMenuRegistrar` / `HorizonMenu` | tidak disebut eksplisit | 4.280 / 6.483 baris |
| Guard online SP-only | ada | `-3|Disabled in Online session (SP-only)`; menu `Players` dinonaktifkan |
| Aset achievements | 77 JSON + 154 JPG | 155 file (`achievements.json` + gambar) — jumlah entri JSON belum dihitung ulang |
| Aset touch | 82 PNG + `atlas.bin` 42 MB | 84 file folder `touch/` (42 MB) |
| Aset `hud`, `ui`, `launcher`, `sandbox_save` | ada | ada (+ varian `launcher/online/`, `launcher/sandbox/`) |
| Aset `env`, `preload-url`, `origins.conf`, `pipeline-seed.list` | ada | ada; `origins.conf` 4 URL (sama-sama 4 mirror), magic `GVPL` |

## 7. Ringkasan perubahan 2.6 → 3.1

Yang **terbukti bertambah/berubah** di 3.1:

1. version 2.6 → 3.1 (code 40 → 42), APK ±124 MB → 130,6 MB.
2. `ext_*` 217 → 244; JNI `libd4ext` 14 → 17 (tambah `nativeGraphics`,
   `D4Plugins.attach/state`).
3. Sistem **plugin SHV ARM64** (`D4Plugins`, `libd4pedabi.so`, 5 plugin
   whitelist, batas 16/4) hadir di 3.1.
4. Komponen baru: `EnbDocuments`, `HorizonPhoto`, `InstallResult`; menu
   **ENB / Advanced Visuals** dan **World Options**; sekitar 10+ item
   `MenuExtender` baru (landmark, personal vehicle, vehicle weapons, animasi,
   model).
5. Inisialisasi native lebih bertahap: `nativeInstallEarlyBootHooks` +
   `GamePressure` sebelum `super.onCreate`, `nativeInit` ditunda ke
   `initAllWithRetry` (40 percobaan) + toggle trainer OFF.
6. Binder diperluas dengan transaksi 101–106 (touch, exec sync, aspect ratio,
   gamepad callback/config, menu state) + kode 2–7.
7. Guard online dipertegas di binder dan native.

Yang **tidak dapat disimpulkan** tanpa dekompilasi ulang 2.6:

- apakah pemetaan versi→Activity di 3.1 ditukar dari 2.6 atau hanya salah
  catat di dokumen lama;
- apakah `nativeInit` di 2.6 benar-benar sebelum `super.onCreate` atau hanya
  ringkasan dokumen;
- jumlah pasti class/asset v2.6 selain yang tercantum di audit lama.
