# 03 — Alur Peluncuran (Launcher → Engine → Overlay)

Urutan di bawah mengikuti kode yang benar-benar ada di APK v3.1.
Referensi file memakai nama class hasil jadx di `~/work/d4/src/sources/`
(nomor baris dapat bergeser mengikuti hasil decompile).

## Ringkas

```
LauncherActivity (UI Horizon)
  ├─ settingsArgs() + commandline.txt          → argumen grafis/resolusi/FPS
  ├─ GameVersionDetector.buildGameLaunchIntent()→ deteksi 1.61.1 / 1.73.0
  └─ startActivity(GTAVNativeActivity161 | GTAVNativeActivity)  → proses :game

GTAVNativeActivity.onCreate()  [SEBELUM super.onCreate]
  ├─ GameVersionDetector.initForGameProcess()   → tetapkan versi dari Activity
  ├─ GameSessionBridge.onGameCreate()           → klasifikasi online/SP, load libd4trainer*
  ├─ setenv GTAV_EXTRA_ARGS / LAUNCH_TOKEN / LAUNCH_EMAIL / VULKAN_DRIVER
  ├─ setenv GTAV_GAME_DIR / GTAV_USER_DIR
  ├─ HorizonSettings.syncDisplayDof()
  ├─ D4ExtBridge.installEarlyOpenIVModsHook()
  │    ├─ deteksi versi → engineLibName (gt61 / gtav)
  │    ├─ OpenIVModSync.prepareForGameLaunch()
  │    ├─ System.loadLibrary(engineLibName)     → libgt61.so / libgtav.so
  │    ├─ ensureLoaded() → System.loadLibrary("d4ext")
  │    ├─ GamePressure.start(); nativeSetModPoolTier(); nativeInstallEarlyBootHooks()
  │    └─ nativeInstallModsRedirect(gameDir, modsDirs, filesDir, extDir)
  ├─ setenv GTAV_DATA_VERSION
  ├─ configureHdrWindow()                       → env HDR
  ├─ CustomRatio.prepareBeforeNativeCreate()
  ├─ publishDisplaySize(); TouchAtlas.mount()
  └─ super.onCreate(bundle) ────────────────► NativeActivity memuat lib_name
                                               & ANativeActivity_onCreate (engine mulai)

GTAVNativeActivity.onCreate()  [SETELAH super.onCreate]
  ├─ TouchOverlay
  ├─ CustomRatio.installAfterNativeCreate()
  ├─ GameWindow.attach()
  ├─ GameSessionBridge.onGameNativeReady()
  │    ├─ thread "D4T-NativeInit" → D4ExtBridge.initAllWithRetry()
  │    │      ├─ NativeBridge (libd4trainer) init 40 percobaan
  │    │      ├─ BodyguardNativeBridge init
  │    │      └─ initSafe() → nativeInit() (libd4ext) + flush flag tersinkron
  │    └─ binder sesi dikirim ke TrainerOverlayService (:trainer)
  ├─ HorizonSettings.startGraphics()
  ├─ D4Plugins.start()
  ├─ startCrashRelay()
  └─ layar, orientasi, input, social watcher, dsb.

TrainerOverlayService (:trainer)  ◄── binder ──►  :game
  menu overlay tampil; setiap aksi → TX 102/5 → D4ExtBridge → nativeExecute/ext_*
```

## 1. Launcher — menyiapkan argumen & memilih Activity

File: `com/thegwchr/fuzzy/LauncherActivity.java` (4.421 baris).

1. **UI & mode.** `LauncherActivity` mengimplementasikan `HorizonHome.Host`;
   `HorizonHome.install(...)`, `HorizonHome.social(...)`,
   `HorizonSettings.mount(...)` membangun tampilan utama (Story Mode /
   Sandbox, preset grafis, pilihan folder game, Save Manager, Trainer toggle,
   dll).
2. **Argumen grafis/resolusi/FPS.** `settingsArgs(String)` (sekitar baris
   3159–3195) menyusun string argumen:
   - `-androidQuality=...`, `-androidGfx=...` (preset `GraphicsPreset`,
     termasuk `LOWEST_GFX_ARG` untuk preset `lowest`), `-globalLOD=...`,
     `-textureQuality=...`;
   - `-width=...`, `-height=...` dari resolusi yang dipilih
     (`resolveLaunchResolution()`);
   - `-androidNoVSync` bila V-Sync off;
   - `-androidFpsTarget=...`;
   - `-androidNoAffinity`;
   - argumen tambahan hasil gabungan `commandline.txt` di folder user
     (`CustomGraphicsHelper.combineUserCommandLine`), path file:
     `new File(userDir, "commandline.txt")` (sekitar baris 3950).
3. **Pemilihan Activity berdasarkan versi data.** Di
   `GameVersionDetector.buildGameLaunchIntent(context)`:

   ```java
   int v = detectAndPersist(context, resolveGameDir(context), true);
   Intent i = new Intent(context, v == 2 ? GTAVNativeActivity.class
                                         : GTAVNativeActivity161.class);
   i.putExtra("d4t_data_ver", v);
   ```

   Artinya:
   - versi **1.73.0 (kode 2)** → `com.thegwchr.fuzzy.GTAVNativeActivity`
     → `lib_name="gtav"` → `libgtav.so`;
   - versi **1.61.1 (kode 1)** (atau belum terdeteksi) →
     `com.d4trainer.plus.GTAVNativeActivity161`
     → `lib_name="gt61"` → `libgt61.so`.

   Pemanggilan `buildGameLaunchIntent` ada di sekitar baris 3941 dan 4255
   `LauncherActivity.java`; `startActivity` di sekitar baris 3943 dan 4318.
4. **Extra Intent:** `args` (string argumen CLI), `vulkanDriver` (nama
   environment driver Vulkan dari `VulkanDrivers.environment(...)`),
   `gwscLaunchToken`/`gwscLaunchEmail` (bila login Social Club/GWSC),
   `d4tSandboxMode` (mode Sandbox), `d4t_data_ver`.
5. **`D4TBootstrap`:** `onLauncherCreate()` dipanggil di `onCreate`
   launcher (sekitar baris 3935) dan `onLauncherResume()` di `onResume`
   (sekitar baris 4023). Saat resume, bila izin overlay belum ada,
   `D4TBootstrap` memunculkan dialog "D4 TRAINER — Enable Floating Overlay";
   bila trainer dimatikan lewat toggle (`d4t_trainer_enabled.txt`), service
   `:trainer` dihentikan dan trainer dilewati.

## 2. `GTAVNativeActivity.onCreate` — sebelum `super.onCreate`

File: `com/thegwchr/fuzzy/GTAVNativeActivity.java` (bagian `onCreate` sekitar
baris 1045–1090).

1. **`GameVersionDetector.initForGameProcess(this, null)`**
   - `i = activity instanceof GTAVNativeActivity161 ? 1 : 2` → versi
     ditetapkan dari jenis Activity: `1` = 1.61.1, `2` = 1.73.0.
   - menulis state file `d4t_data_version.state` (`v4_script_veto`) dan log
     `engine=`, `trainer=`, `bg=`.
2. **`GameSessionBridge.onGameCreate(this)`**
   - mendaftarkan lifecycle callback;
   - mengklasifikasi mode launch dari extra `args`/`gwscLaunchToken`
     (`i.m(...)` → `GameSessionBridge.f158a`: online?, mode);
   - `D4ServiceHelper.rememberGameContext(...)`;
   - bila trainer ON: `NativeBridge.a()` memuat
     `libd4trainer(161).so` (`System.loadLibrary(getTrainerLibName())`),
     lalu `NativeBridge.g(online)` dan
     `BodyguardNativeBridge.setOnlineBlocked(online)`;
   - bila izin overlay ada → `GameSessionBridge.b(context)` bind & kirim
     intent `REGISTER_GAME_SESSION` ke `TrainerOverlayService` (binder awal).
3. **Environment variable (`setenv`):**
   - `GTAV_EXTRA_ARGS` ← extra `args`;
   - `GTAV_LAUNCH_TOKEN`, `GTAV_LAUNCH_EMAIL` ← extra `gwscLaunchToken` /
     `gwscLaunchEmail` (lalu extra dihapus dari Intent); default `"off"`;
   - `GTAV_VULKAN_DRIVER` ← extra `vulkanDriver` (default `"off"`);
   - `GTAV_GAME_DIR` ← `GameFolders.game(this).getAbsolutePath()`;
   - `GTAV_USER_DIR` ← `SandboxModeManager.resolveUserDirForGame(this, intent)`
     (Story: `userdata`, Sandbox: `sandbox_userdata`);
   - `HorizonSettings.syncDisplayDof(this, userDir)`.
4. **`D4ExtBridge.installEarlyOpenIVModsHook(this, gameDir)`** — lihat
   rincian di bawah.
5. **`setenv("GTAV_DATA_VERSION", ...)`** ← `GameVersionDetector.getEnvVersionString`
   (`"1.61.1"` atau `"1.73.0"`).
6. **`configureHdrWindow()`** — menyetel env HDR (`GTAV_DISPLAY_HDR_*`,
   `GTAV_DISPLAY_WIDTH/HEIGHT/DPI`).
7. **`CustomRatio.prepareBeforeNativeCreate(this)`** — hitung rasio aspek
   kustom sebelum engine membuat surface; berlaku juga rasio tersimpan via
   `applySavedAspectRatio`.
8. **`publishDisplaySize()`**, **`TouchAtlas.mount(this)`** — info ukuran
   layar dan atlas kontrol sentuh.
9. **`super.onCreate(bundle)`** → `android.app.NativeActivity` memuat library
   dari `meta-data android.app.lib_name` (`gtav`/`gt61`) dan memanggil
   `ANativeActivity_onCreate` → **engine game mulai berjalan**.

### 2.1 Detail `installEarlyOpenIVModsHook`

Urutan aktual (disederhanakan dari `D4ExtBridge.java` sekitar baris 679–800):

1. Hitung `engineLibName` = `getEngineLibName(context)`.
2. `filesDir`, `externalFilesDir`.
3. `OpenIVModSync.prepareForGameLaunch(context, gameDir)` → `zPrepareForGameLaunch`
   (true bila `openiv.disabled` ada: engine & `d4ext` tetap dimuat, tapi
   redirect mods dilewati).
4. Bila tidak disabled: `OpenIVModSync.collectActiveModsDirs(context, gameDir)`
   (kandidat `<gameDir>/mods`, `.../game/mods`, `externalFilesDir/mods`, dll.);
   bila kosong → `addAppGameModsFallback`; `ModMethods.addRoots(...)`.
5. `System.loadLibrary(engineLibName)`.
6. `ensureLoaded()` → `System.loadLibrary("d4ext")`.
7. `GamePressure.start(context, engineLibName, allocationTier, hasMods)`.
8. `nativeSetModPoolTier(allocationTier, isHeavy)`.
9. `nativeInstallEarlyBootHooks()` (log: `Early boot pool guard installed=...`).
10. Bila disabled → log & return.
11. `PedDlcSupport.repairLegacyAutogenPedPacks(...)` (perbaikan metadata ped
    add-on legacy).
12. Bila ada mods / DLC: `nativeInstallModsRedirect(gameDir, modsDirs, filesDir, extDir)`
    → pasang hook redirect `fopen`/`open`/`dlopen` (GOT/vtable) agar engine
    membaca folder `mods`. Return `true` bila sukses.

Catatan: `nativeInit()` **tidak** dipanggil di sini; ia dipanggil belakangan
di `initAllWithRetry` → `initSafe` → `nativeInit` (lihat 3.2).

## 3. `GTAVNativeActivity.onCreate` — setelah `super.onCreate`

1. `TouchOverlay` — kontrol sentuh overlay (Activity view sendiri).
2. `CustomRatio.installAfterNativeCreate(this)` — terapkan rasio setelah
   Surface ada.
3. `GameWindow.attach(this)` — helper window.
4. **`GameSessionBridge.onGameNativeReady(this)`**:
   - `f159b = true`;
   - thread daemon `D4T-NativeInit` menjalankan
     `D4ExtBridge.initAllWithRetry(sourceDir, filesDir, onlineBlocked)`:
     - bila trainer OFF → `initNonTrainerGameHelpersOnly` (hanya `d4ext`
       untuk rasio/low-memory; tanpa `libd4trainer`/bodyguard);
     - bila trainer ON: hingga **40 percobaan** (jeda 350 ms lalu 700 ms):
       `NativeBridge` init (`nativeInit` di `libd4trainer*`), cek
       `NativeBridge.c()`; `BodyguardNativeBridge.initSafe()`; lalu
       `initSafe()` → `nativeInit()` di `libd4ext`, `sReady=true`, dan
       `flushPendingSyncedFlags()`.
   - setelah itu bila overlay diizinkan → `GameSessionBridge.b(context)`
     (kirim binder sesi ke `:trainer`).
5. **`HorizonSettings.startGraphics(this)`** → `nativeGraphics(jGraphicsMask)`
   di `libd4ext` (setelan grafis/post-processing HDR/ENB).
6. **`D4Plugins.start(this)`** — bila mods aktif dan didukung: memuat plugin
   SHV ARM64 dari folder plugin (lihat `06_ASET_SERVER_UPDATER.md`).
7. **`startCrashRelay()`** — native crash relay (`nativeCrashRelay`).
8. Set orientasi (`setRequestedOrientation(6)`), flag window, mode input,
   `TouchGyro`, `SocialToasts`, `SocialWatcher.start()`, refresh rate tinggi,
   display listener, dsb.
9. `instance = this; running = true; statusLogs = ...`.

## 4. Overlay `:trainer` aktif & menjalankan perintah

1. `TrainerOverlayService` menerima intent `REGISTER_GAME_SESSION` berisi
   binder `d4t_game_binder` (instance `a.h` di `:game`) + info mode/online.
2. Service memulai foreground (`startForeground`, channel
   `d4t_overlay_channel`, id 54384) dan menambahkan view overlay ke
   `WindowManager` (`TYPE_APPLICATION_OVERLAY`, flag `264`, format `-3`).
3. Saat pengguna memilih item menu, `D4ExtClient.exec(...)` /
   `execAsync(...)` mengirim transaksi binder ke `:game`:
   - `D4ExtBridge.handleExtraTransact` (kode 101–106) → khusus 102
     `TX_EXEC_SYNC` → `execBinderCommand(str, ...)` → `nativeExecute` di
     `libd4ext`;
   - selain itu kode 5 → `a.h.onTransact` → rute berdasarkan prefiks:
     `pl_bg_*` → `BodyguardNativeBridge.execCommand` (libd4bodyguard),
     `ext_*` → `D4ExtBridge.execBinderCommand` (libd4ext),
     lainnya → `NativeBridge.b(...)` (libd4trainer) dengan intersepsi
     khusus (`misc_topdown`, `veh_spawn_input`, `veh_pv_*`).
4. Guard online: sebelum mengeksekusi, `GameSessionBridge.c()` diperiksa
   (flaga online dari argumen launch + `GTAVNativeActivity.d4tIsOnlineSession()`
   ke native). Jika online → balasan
   `"-3|Disabled in Online session (SP-only)"`; `nativeSetOnlineBlocked(true)`
   juga dikirim.
5. Callback gamepad: `com.d4trainer.IGamepadCallback` transaksi 1 →
   `D4ExtBridge.onNativeGamepadEvent(int, int)`.
6. Saat game keluar: `GameSessionBridge.onGameDestroy` → shutdown
   `NativeBridge.h()` + `BodyguardNativeBridge.shutdown()`, unbind service,
   service menerima `GAME_SESSION_ENDED`.

## 5. Binder `a.h.onTransact` — peta kode transaksi

| Kode | Isi | Balasan |
|---:|---|---|
| 2 | Cek status online | `int` 1/0 |
| 3 | Ambil mode launch (`f158a.f5b`) | string |
| 4 | Status NativeBridge | `int` kode, `long` tick, `string` teks (`NativeBridge.c/e/d`) |
| 5 | Eksekusi perintah `command` + args + float + string + int | string balasan |
| 6 | Tick count + nilai `a()` | `long`, `int` (RAM monitor notice) |
| 7 | `PerfRuntime.notifyRamMonitor()` | tanpa balasan |
| 101–106 | `D4ExtBridge.handleExtraTransact` (touch, exec, aspect, gamepad, menu state) | sesuai kode |

Ringkasan perilaku rute kode 5:

- online → `-3|Disabled in Online session (SP-only)`;
- `command == null` → intersepsi (`interceptNativeBridgeCommand`) lalu fallback
  `NativeBridge`;
- `pl_bg_*` → bodyguard native;
- `ext_*` → `D4ExtBridge.execBinderCommand` (`libd4ext`);
- selain itu → intersepsi lokal lalu `NativeBridge.b(...)`.

## 6. Toggle trainer & guard izin

- File `d4t_trainer_enabled.txt` (atau pref `d4t_trainer_enabled`, default
  `true`) dibaca `D4ServiceHelper.isTrainerEnabled/FromDir`.
- Jika OFF:
  - `:game` tidak memuat `libd4trainer`/`libd4bodyguard`, tidak menampilkan
    overlay, tetapi `libd4ext` tetap bisa dimuat untuk helper grafis/rasio.
- Jika izin `SYSTEM_ALERT_WINDOW` belum diberikan: overlay `:trainer` tidak
  dijalankan (`GameSessionBridge`: skips + log).
- `POST_NOTIFICATIONS` diminta saat launcher resume (API 33+) sebelum FGS
  berjalan.
