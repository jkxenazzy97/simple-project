# 02 — Arsitektur & Cara Kerja

## 1. Gambaran besar — tiga proses Android

```
┌──────────────────────────────────────────────────────────────────────┐
│ PROSES UTAMA  (com.d4trainer.gtav)                                   │
│  LauncherActivity  ← UI "Horizon" (HorizonHome / HorizonSettings)    │
│  D4TBootstrap       ← dialog izin overlay, start/stop overlay        │
│  UpdateActivity / DownloadService / InstallResult ← update APK       │
│  GameVersionDetector (deteksi 1.61.1 / 1.73.0)                       │
└───────────────┬──────────────────────────────────────────────────────┘
                │  startActivity(Intent → GTAVNativeActivity / 161)
                ▼
┌──────────────────────────────────────────────────────────────────────┐
│ PROSES :game                                                         │
│  GTAVNativeActivity (NativeActivity, lib gtav / gt61)                 │
│   ├─ pre-super.onCreate: setenv, load engine, load libd4ext           │
│   │    + hook mods/redirect + early boot hook + nativeInit            │
│   ├─ super.onCreate → engine game (ANativeActivity_onCreate)          │
│   └─ post-super: TouchOverlay, CustomRatio, GameWindow,              │
│      HorizonSettings.startGraphics, D4Plugins.start, crash relay     │
│  Native: libd4ext.so · libd4trainer(161).so · libd4bodyguard(161).so │
│          libgtav/gt61.so · libfzvulkan.so · libd4pedabi.so           │
│  Java registry menu: e.i + c.v + D4TMenuRegistrar + HorizonMenu      │
└───────────────▲──────────────────────────────────────────────────────┘
                │  Binder: com.d4trainer.IGameSession
                │  TX 101..106 (touch, exec, aspect, gamepad, menu state)
                ▼
┌──────────────────────────────────────────────────────────────────────┐
│ PROSES :trainer  (TrainerOverlayService — FGS specialUse)            │
│  WindowManager overlay (menu, HUD, touch, nitro/speedo, gamepad)     │
│  Sesi UI: TrainerHybridMenuView, HorizonMenu, TrainerTheme, dll      │
│  ThemeTransferActivity · EnbDocuments · HorizonPhoto                 │
└──────────────────────────────────────────────────────────────────────┘
```

Bukti proses: atribut `android:process` di `AndroidManifest.xml` untuk
`GTAVNativeActivity`, `GTAVNativeActivity161` (`:game`), dan
`TrainerOverlayService`, `EnbDocuments`, `HorizonPhoto`,
`ThemeTransferActivity` (`:trainer`). `LauncherActivity`, `UpdateActivity`,
`InstallResult`, `DownloadService` berada di proses utama.

## 2. Pembagian peran

### 2.1 Proses utama — Launcher & pengaturan

- `com.thegwchr.fuzzy.LauncherActivity` (4.421 baris) — Activity `MAIN`/
  `LAUNCHER`; membangun UI "Horizon" (`HorizonHome.install`, `HorizonHome.social`,
  `HorizonSettings.mount`), memilih folder game, preset grafis, resolusi,
  FPS target, driver Vulkan, mode Story/Sandbox, Save Manager, Trainer toggle,
  Benchmark, bahasa, dan tombol Play/Exit.
- `com.d4trainer.core.D4TBootstrap` — `onLauncherCreate` mendaftarkan lifecycle
  callback; `onLauncherResume` meminta izin `POST_NOTIFICATIONS`, menghentikan
  overlay saat kembali ke launcher, dan menampilkan dialog "D4 TRAINER —
  Enable Floating Overlay" bila izin `SYSTEM_ALERT_WINDOW` belum ada.
- `com.d4trainer.plus.GameVersionDetector` — mendeteksi versi data GTA V
  (1.61.1 vs 1.73.0), menulis `d4t_data_version.state`, menyediakan nama
  library engine/trainer/bodyguard.
- `UpdateActivity`, `DownloadService` (FGS `dataSync`), receiver
  `InstallResult`, `ReleaseCheck`, `AppUpdate`, `Origins` — update aplikasi
  via `release.json`.

### 2.2 Proses `:game` — engine + hook trainer

- `GTAVNativeActivity` extends `android.app.NativeActivity`. Manifest
  memasang `android.app.lib_name="gtav"` untuk `GTAVNativeActivity` dan
  `"gt61"` untuk `GTAVNativeActivity161`.
- `GTAVNativeActivity161` di v3.1 **hanya** `extends GTAVNativeActivity` (tidak
  menambah kode); perbedaan engine murni dari `lib_name` manifest.
- Aktivitas ini memuat engine GTA (`libgtav.so`/`libgt61.so`), `libd4ext.so`
  (infrastruktur hook), trainer native (`libd4trainer*.so`), bodyguard
  (`libd4bodyguard*.so`), serta `libd4pedabi.so` bila plugin kind 3 aktif.
- Registry menu Java di sisi `:game`/`+trainer`:
  `e.i` (model menu), `c.v` (implementasi menu `d.l` + `TrainerOverlayService`
  refs), `D4TMenuRegistrar.registerAll()` (registrasi item + aksi), `D4TLocale`
  (i18n), `MenuExtender` (43 item ekstra: landmark, PvP? dll).

### 2.3 Proses `:trainer` — overlay

- `TrainerOverlayService` (FGS tipe `specialUse`, notifikasi channel
  `d4t_overlay_channel`, id `54384`) menampilkan menu & HUD lewat
  `WindowManager` (`TYPE_APPLICATION_OVERLAY`, flag `264`, format `-3`).
- Service menerima session dari `:game` lewat aksi
  `com.d4trainer.action.REGISTER_GAME_SESSION` (extra binder
  `d4t_game_binder`, `d4t_launch_online`, `d4t_launch_mode`), serta aksi
  `GAME_SESSION_ENDED`, `GAME_RESUMED`, `STOP_OVERLAY`.
- `TrainerOverlayService` dibuat/dihentikan oleh `D4ServiceHelper` dan
  `D4TBootstrap`; `GameSessionBridge` melakukan bind & kirim binder sesi.

### 2.4 Paket Java penting (100 kelas `com.d4trainer.*`)

| Paket | File | Peran |
|---|---:|---|
| `com.d4trainer.core` | 1 | `D4TBootstrap` — hook lifecycle launcher |
| `com.d4trainer.adapter` | 2 | `GameSessionBridge` (binder sesi game↔overlay), `NativeBridge` (JNI `libd4trainer*`) |
| `com.d4trainer.overlay` | 2 | `TrainerOverlayService`, `ThemeTransferActivity` |
| `com.d4trainer.plus` | 76 | Inti trainer: menu (`D4TMenuRegistrar`, `HorizonMenu`, `TrainerHybridMenuView`), lokal (`D4TLocale`, `TrainerLanguages`, `Spanish`), bridge (`D4ExtBridge`, `D4ExtClient`), versi (`GameVersionDetector`), grafis (`HorizonSettings`, `CustomGraphicsHelper`, `GraphicsProfiles`), HUD (`NitroSpeedoHud`, `TouchControlHud`, `TouchAtlas`), katalog (`PedCatalog`, `WeaponCatalog`, `StudioCatalog`), panel add-on (`CarAddOnPanel`, `WeaponAddOnPanel`, `AnimAddOnPanel`, `PedModScanner`), save (`HorizonSaves`, `SaveFiles`, `SaveImport`), `GamepadManager`, `GamepadOverlayFrame`, `MissionPad`, dsb. |
| `com.d4trainer.bodyguard` | 11 | `BodyguardManager`, `BodyguardCatalog`, `BodyguardPanel`, `BodyguardNativeBridge` (JNI `libd4bodyguard*`), profil & config regu |
| `com.d4trainer.perf` | 3 | `PerfRuntime` (cache perf, binder cache, fingerprint), `PerfHudController`, `PerfCarSpawnerHelper` |
| `com.d4trainer.spawner` | 3 | `AddOnCarPanel`, `AddOnCarAction`, `VehicleCatalog` |
| `com.d4trainer.ext` | 1 | `MenuExtender` — 43 item tambahan (landmark, dll) |
| `com.d4trainer.gtav` | 1 | `R` (resource IDs) |

### 2.5 Paket `com.thegwchr.fuzzy` (94 kelas)

Basis APK GTA V Android (port "fuzzy"): `LauncherActivity`,
`GTAVNativeActivity`, `D4Plugins`, `CustomRatio`, `GameFolders`,
`SandboxModeManager`, `SaveManager`, `Mods*` (RPF/7z/RAR/OIV),
`DepotDownloader`, `ReleaseCheck`, `AppUpdate`, `GwscClient`, `SocialWatcher`,
`TouchOverlay`, `TouchGyro`, `Achievements`, `BenchmarkResults`,
`HorizonDlc/HorizonMods/HorizonRadio`, `DownloadService`, dll.

Kelas ter-obfuscate `a`–`g` (63 file) adalah helper UI/komponen hasil
proguard/R8 (mis. `c.v` = menu controller di overlay, `e.i` = model menu,
`e.l` = submenu, `a.i` = builder item menu).

## 3. Komunikasi `:trainer` ↔ `:game` (Binder)

Interface: `com.d4trainer.IGameSession` (konstanta di `D4ExtBridge`).
`GameSessionBridge` menerbitkan binder `:game` (binder lokal `h`) ke
`TrainerOverlayService`; overlay memanggil transaksi:

| Kode | Konstanta di `D4ExtBridge` | Fungsi |
|---:|---|---|
| 101 | `TX_SET_TOUCH` | Kirim state input sentuh / overlay sentuh |
| 102 | `TX_EXEC_SYNC` | Eksekusi perintah `ext_*` (sync/async) |
| 103 | `TX_SET_ASPECT` | Set rasio aspek kustom |
| 104 | `TX_REGISTER_GAMEPAD_CB` | Daftarkan callback gamepad (`com.d4trainer.IGamepadCallback`, event 1) |
| 105 | `TX_SET_GAMEPAD_CONFIG` | Kirim konfigurasi gamepad |
| 106 | `TX_SET_MENU_STATE` | Kabari status menu ke proses game (mis. pause/fokus) |

Callback gamepad: interface `com.d4trainer.IGamepadCallback`, transaksi
`GP_CB_TX_EVENT = 1` (`D4ExtBridge.onNativeGamepadEvent`).

`D4ExtBridge.execBinderCommand(...)` / `D4ExtClient.exec(...)` membaca balasan
string; jika sesi online aktif, balasan paksa:
`"-3|Disabled in Online session (SP-only)"`.

Siklus hidup:

1. `GameSessionBridge.onGameCreate()` — saat `GTAVNativeActivity.onCreate`
   (sebelum `super`); mengklasifikasi mode launch (`args`, `gwscLaunchToken`)
   → `f158a` (online/mode), memuat `NativeBridge.a()` (lib trainer) lalu
   `NativeBridge.g(onlineBlocked)` dan `BodyguardNativeBridge.setOnlineBlocked`.
2. `GameSessionBridge.onGameNativeReady()` — setelah `super.onCreate`
   (engine siap); menjalankan thread `D4T-NativeInit` (`a.f`) yang memanggil
   `D4ExtBridge.initAllWithRetry(...)`, lalu mengirim binder sesi ke service
   `:trainer`.
3. `onGameResume()` — re-bind + update status `onlineBlocked`.
4. `onGameDestroy()` — `NativeBridge.h()` (shutdown), `BodyguardNativeBridge.shutdown()`,
   unbind service, kirim aksi `GAME_SESSION_ENDED`.
5. `D4ServiceHelper` punya mekanisme auto-recovery bind ulang
   (`RECONNECT_DELAYS_MS = {1000, 2500, 5000, 10000}`) bila service putus.

## 4. Dua jalur eksekusi trainer

| Jalur | Lokasi | Library | Contoh |
|---|---|---|---|
| Jalur menu/aksi (`ext_*`) | `:trainer` UI → binder 102 → `:game` `D4ExtBridge` → JNI `nativeExecute` | `libd4ext.so` | `ext_veh_spawn_hash`, `ext_lsc_*`, `ext_enb_*`, `ext_spooner_*` |
| Jalur trainer native (`NativeBridge`) | `:game` Java → JNI langsung | `libd4trainer(161).so` | `NativeBridge.nativeExecCommand`, `nativeInit`, `nativeResetAll`, `nativeSetOnlineBlocked`, `nativeShutdown` |
| Jalur bodyguard | `:game` Java → JNI | `libd4bodyguard(161).so` | `BodyguardNativeBridge.nativeInit/ExecCommand/SetOnlineBlocked/Shutdown` |
| Jalur grafis | `:game` `HorizonSettings.startGraphics` → `nativeGraphics(long mask)` | `libd4ext.so` | post-processing/HDR/Vulkan di engine |
| Jalur plugin | `:game` `D4Plugins.start` → `attach` / `state` | `libd4ext.so` (+ `libd4pedabi.so`) | 5 plugin SHV |

String perintah `ext_*` (244) dan ekspor JNI lengkap ada di
`05_KATALOG_PERINTAH_NATIVE.md` dan lampiran.

## 5. Hook mods / OpenIV & redirect file

`D4ExtBridge.installEarlyOpenIVModsHook(Context, gameDir)` (dipanggil sebelum
`super.onCreate`):

1. `GameVersionDetector` menentukan versi → `engineLibName` (`gt61` untuk
   1.61.1, `gtav` untuk 1.73.0).
2. `OpenIVModSync.prepareForGameLaunch` — memeriksa penanda
   `openiv.disabled` (internal & external files), memulihkan meta
   `.d4_openiv_*.meta`, menyinkronkan `ModsToggleManager`, menyiapkan daftar
   folder `mods` (`<game>/mods`, `.../game/mods`, external files `mods`, dll).
3. `System.loadLibrary(engineLibName)` — memuat `libgt61.so`/`libgtav.so`.
4. `ensureLoaded()` — `System.loadLibrary("d4ext")` (`libd4ext.so`).
5. `nativeSetModPoolTier(...)` → memilih tier pool mod.
6. `nativeInstallEarlyBootHooks(...)` → early boot hooks di engine.
7. `GamePressure.start(...)` → thread manajemen tekanan memori game.
8. `nativeInstallModsRedirect(gameDir, modsDirs, filesDir, extDir)` →
   GOT/vtable hook `fopen`/`open`/`dlopen` agar engine membaca `mods` dari
   folder mods (OpenIV-style).
9. `nativeInit()` / `nativeExecute` sesuai konteks; `sTrainerReady` diset
   setelah `NativeBridge` inisialisasi berhasil.

Bukti string di `libd4ext.so`/log: tag `OpenIV-Mods`, file log `mods.log`
(maks 64 KB, di-reset tiap launch), penanda `openiv.disabled`.

## 6. Folder data & penanda file

| Lokasi / file | Fungsi |
|---|---|
| `context.getExternalFilesDir("game")` | Folder game default (`GameFolders.game`) |
| `context.getExternalFilesDir("userdata")` | Folder user default (`GameFolders.user`) |
| pref `game-location` → `path` | Folder game kustom (dipilih lewat `GameFolders.use`) |
| `<gameDir>` (dari `GTAV_GAME_DIR`) | Root data game / RPF / dlcpacks |
| `<userDir>` (dari `GTAV_USER_DIR`) | `commandline.txt`, save, cache; bisa diarahkan ke `sandbox_userdata` |
| `<userDir>/commandline.txt` | Argumen CLI grafis/resolusi/FPS yang digabung dengan setting launcher |
| `filesDir/d4t_trainer_enabled.txt` (pref `d4t_trainer_enabled`) | Toggle trainer ON/OFF dari launcher. OFF → `initAllWithRetry` memanggil `initNonTrainerGameHelpersOnly` (tanpa `libd4trainer`, `libd4bodyguard`, overlay) |
| `filesDir/d4t_data_version.state` | Cache versi data game hasil deteksi (`v4_script_veto`) |
| `filesDir/d4t_ver_override.txt` | Override manual versi (`1.61.1`/`161` atau `1.73.0`/`173`) |
| `filesDir/d4t_lang.txt` (pref `d4t_language`) | Bahasa trainer (`en`, `id`, `es`, `pt`, `zh`, `vi`) |
| `filesDir/d4t_mod_pool_limit.txt` (pref `modPoolLimit`) | Tier pool mod |
| `filesDir/openiv.disabled` / external `openiv.disabled` | Menonaktifkan redirect OpenIV/mods |
| `filesDir/mods.log`, `externalFilesDir/mods.log` | Log hook OpenIV (maks 64 KB) |
| `filesDir`/plugin root | Plugin SHV terpasang (nama file `<sha256>.so`, sampai 16) |
| `sandbox_userdata` | Userdata khusus mode Sandbox |

`GameSessionBridge` juga memakai pref/perf cache `d4t_perf_cache` dan
beberapa key fingerprint (`fp_match_v3`, `fp_meta_v3`, `fp_summary_v2`) untuk
optimasi.

## 7. Deteksi versi data game (`GameVersionDetector`)

- Konstanta: `VERSION_1_61_1 = 1`, `VERSION_1_73_0 = 2`,
  `VERSION_UNKNOWN = 0`; mask `VER_MASK_161=1`, `VER_MASK_173=2`,
  `VER_MASK_BOTH=3`.
- Sinyal: jumlah entry RPF7 pada `update.rpf`/`update2.rpf` (ambang
  `1506`/`1145`), probe nama DLC (`mp2023_01`, `mp2023_02`, `mp2024_01`,
  `mp2024_02`, `mp2025_01`, `mp2025_02`, `mpsum2`, `patchday27ng`,
  `mpsecurity`), serta file teks `version.txt`/`build.txt`/`version.ini`
  (kata kunci `1.73`, `3889`, `3717`, `3504`, `3407` → 1.73.0; `1.61`,
  `2699` → 1.61.1).
- Override manual: file `d4t_ver_override.txt` atau pref
  `gameDataVersion` (`parseManualOverride`).
- Label UI: `App v3.1 • Data: 1.61.1`, `App v3.1 • Data: 1.73.0`,
  `App v3.1 • Data: Safe 1.61.1`; header `3.1 • 1.61.1` dst.

## 8. Mode Sandbox (bawaan port)

`SandboxModeManager` (di `com.thegwchr.fuzzy`) menyediakan mode "Sandbox
100%": template save `assets/sandbox_save/SGTA50000` diekstrak ke
`sandbox_template`/`sandbox_userdata`; ada aksi reset ke save 100% tanpa
menyentuh save Story. Launcher menampilkan tab `sandbox/` dan dialog
konfirmasi.
