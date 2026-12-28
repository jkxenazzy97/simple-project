# 05 — Katalog Native, JNI, Binder & Perintah `ext_*`

Semua data di bawah berasal dari `readelf -Ws` / `readelf -d` / `strings` pada
13 `.so` di `~/work/d4/smali/lib/arm64-v8a/` dan pemetaan method `native` di
source Java hasil jadx. Daftar mesin lengkap: `LAMPIRAN_JNI_exports.txt`
dan `LAMPIRAN_ext_commands.txt`.

## 1. Ekspor JNI per library

| Library | Jumlah JNI | Java pemanggil (`System.loadLibrary`) | Catatan |
|---|---:|---|---|
| `libd4ext.so` | 17 | `D4ExtBridge` (14), `HorizonSettings` (1), `D4Plugins` (2) | juga mengekspor `JNI_OnLoad`; inti hook & perintah `ext_*` |
| `libd4trainer.so` | 8 | `NativeBridge` (versi data 1.73.0) | trainer native utama |
| `libd4trainer161.so` | 8 | `NativeBridge` (versi data 1.61.1) | pasangan untuk engine `gt61` |
| `libd4bodyguard.so` | 4 | `BodyguardNativeBridge` (1.73.0) | bodyguard native |
| `libd4bodyguard161.so` | 4 | `BodyguardNativeBridge` (1.61.1) | bodyguard native |
| `libgtav.so` | 18 + `ANativeActivity_onCreate` | engine (activity `GTAVNativeActivity`) | data 1.73.0 |
| `libgt61.so` | 18 + `ANativeActivity_onCreate` | engine (activity `GTAVNativeActivity161`) | data 1.61.1 |
| `libd4pedabi.so` | 0 | `D4Plugins` (plugin kind 3) | `DT_NEEDED` kosong |
| `libfzvulkan.so` | 0 | tidak dipanggil Java langsung | `DT_NEEDED` oleh `libgtav.so` & `libgt61.so` |
| `libhook_impl.so` | 0 | tidak dipanggil `System.loadLibrary` dari Java | dipakai driver Vulkan AdrenoTools (`DT_NEEDED` oleh `libmain_hook`/`libfile_redirect_hook`/`libgsl_alloc_hook`) |
| `libmain_hook.so` | 0 | tidak dipanggil dari Java | idem |
| `libfile_redirect_hook.so` | 0 | tidak dipanggil dari Java | idem |
| `libgsl_alloc_hook.so` | 0 | tidak dipanggil dari Java | idem |

### 1.1 `libd4ext.so` — 17 export

- `Java_com_d4trainer_plus_D4ExtBridge_*` (14):
  `nativeExecute`, `nativeInit`, `nativeInstallEarlyBootHooks`,
  `nativeInstallModsRedirect`, `nativeIsReady`, `nativeOnTrimMemory`,
  `nativePurgeIdleHeap`, `nativeSetAspectRatio`, `nativeSetGamepadConfig`,
  `nativeSetMenuState`, `nativeSetModPoolTier`, `nativeSetTouchInput`,
  `nativeSetTouchOffset`, `nativeSetTouchViewport`.
- `Java_com_d4trainer_plus_HorizonSettings_nativeGraphics` (1).
- `Java_com_thegwchr_fuzzy_D4Plugins_attach`, `..._state` (2).
- Export tambahan: `JNI_OnLoad`.

### 1.2 `libd4trainer.so` / `libd4trainer161.so` — 8 export

`Java_com_d4trainer_adapter_NativeBridge_*`: `nativeExecCommand`,
`nativeGetStatusCode`, `nativeGetStatusText`, `nativeGetTickCount`,
`nativeInit`, `nativeResetAll`, `nativeSetOnlineBlocked`, `nativeShutdown`.

### 1.3 `libd4bodyguard.so` / `libd4bodyguard161.so` — 4 export

`Java_com_d4trainer_bodyguard_BodyguardNativeBridge_*`: `nativeExecCommand`,
`nativeInit`, `nativeSetOnlineBlocked`, `nativeShutdown`.

### 1.4 `libgtav.so` / `libgt61.so` — 18 export + `ANativeActivity_onCreate`

`Java_com_thegwchr_fuzzy_GTAVNativeActivity_*`: `nativeBackKey`,
`nativeBatteryStats`, `nativeCrashRelay`, `nativeInOnlineSession`,
`nativeInviteGamer`, `nativeJoinGamer`, `nativeOverlayClosed`,
`nativeSetDisplayRefreshRate`, `nativeSetRefreshRates`,
`nativeSetTextInputVisible`, `nativeSubmitTextInputResult`,
`nativeTouchDrawList`, `nativeTouchEditor`, `nativeTouchGlyph`,
`nativeTouchGyro`, `nativeTouchHint`, `nativeTouchPreview`,
`nativeWantsPointerCapture`.

`DT_NEEDED` `libgtav.so`/`libgt61.so`: `libandroid.so`, `liblog.so`,
`libaaudio.so`, `libfzvulkan.so`, `libdl.so`, `libm.so`, `libc.so`.

## 2. Transaksi Binder `com.d4trainer.IGameSession` (`a.h.onTransact`)

| Kode | Arah | Data | Aksi di `:game` |
|---:|---|---|---|
| 2 | trainer → game | — | cek status online (`GameSessionBridge.c()`); bila online → `NativeBridge.g(true)` + `BodyguardNativeBridge.setOnlineBlocked(true)`; balas int 1/0 |
| 3 | trainer → game | — | balas string mode launch (`f158a.f5b`) |
| 4 | trainer → game | — | balas status NativeBridge: int kode (`NativeBridge.c`), long tick (`NativeBridge.e`), string teks (`NativeBridge.d`) |
| 5 | trainer → game | command, int, int, float, string, int | eksekusi perintah; balas string |
| 6 | trainer → game | — | balas long tick + int notice RAM monitor |
| 7 | trainer → game | — | `PerfRuntime.notifyRamMonitor()` |
| 101 | trainer → game | (`TX_SET_TOUCH`) | state input sentuh |
| 102 | trainer → game | (`TX_EXEC_SYNC`) | eksekusi `ext_*` lewat `D4ExtBridge.execBinderCommand` (`D4ExtClient.exec/execAsync`) |
| 103 | trainer → game | (`TX_SET_ASPECT`) | rasio aspek kustom |
| 104 | trainer → game | (`TX_REGISTER_GAMEPAD_CB`) | daftar callback `com.d4trainer.IGamepadCallback` |
| 105 | trainer → game | (`TX_SET_GAMEPAD_CONFIG`) | konfigurasi gamepad |
| 106 | trainer → game | (`TX_SET_MENU_STATE`) | status menu aktif/nonaktif |

Rute kode 5 (`a.h`):

1. Bila sesi online → balas `"-3|Disabled in Online session (SP-only)"`.
2. Bila `command` cocok intersepsi (`misc_topdown`, `veh_spawn_input`,
   `veh_pv_*`) → ditangani lokal/diteruskan sesuai kasus.
3. Prefiks `pl_bg_*` → `BodyguardNativeBridge.execCommand` (`libd4bodyguard*`).
4. Prefiks `ext_*` → `D4ExtBridge.execBinderCommand` (`libd4ext`).
5. Lainnya → `NativeBridge.b(...)` (`libd4trainer*`).

Callback gamepad: `com.d4trainer.IGamepadCallback` transaksi
`GP_CB_TX_EVENT = 1` → `D4ExtBridge.onNativeGamepadEvent(int, int)`.

## 3. Perintah `ext_*` — 244 string di `libd4ext.so`

Daftar persis: `LAMPIRAN_ext_commands.txt`. Pengelompokan per prefiks:

| Grup | Jumlah | Cakupan |
|---|---:|---|
| `ext_veh_*` | 49 | spawn hash/pending/valid, clone, pintu/kaca/roof/extra/engine, fly, jump, water, mass, tow, cruise, slidy, nitro_boost, inf_rocket, siren, alarm, indicators, interior_light, rainbow_neon, strength/grip/torque/power, tyre, fuel/petrol proxy (`ext_veh_*`) |
| `ext_pl_*` | 22 | burn, fast_regen, forcefield, freeze, wanted/freeze_wanted/never_wanted, full_armor, give_chute, ignore_ped/ignored, no_headshot, proof, ptfx_loop/once, scenario, scuba, speech, superman, tiny, underwater, wetness |
| `ext_lsc_*` | 21 | paint pri/sec/custom_rgb/pearl/finish, neon, wheel type/color, plate style/text, xenon, window tint, dirt, tyre smoke, livery cycle, mod cycle, max upgrade, headlights, bulletproof, toggle |
| `ext_weap_*` | 19 | attachments, autokill_enemies, bullet_swap, force/forge/fx/gravity/kaboom/magnet/revival gun, inf_ammo, invis, one_hit_kill, ped_shooter, remove_all, soul_switch, tint, triggerbot, veh_shooter |
| `ext_spooner_*` (+`ext_spn_*`) | 18 | alpha, attach, bring, cam, clone, collision, delete, delete_all, drop, freeze, gravity, invinc, invis, mode, select_aim, spawn, submode, tp_to, settings, touch, sel, db, preset ramp/tube/container/barrel/UFO/safe/tree/ped |
| `ext_enb_*` | 17 | enabled, preset, bypass, quality, weather, stage, bloom(+quality), dof(+quality), chromatic, dithering, grain, lens_dirt, scanlines, sharpen, tone, vignette, param |
| `ext_world_*` | 14 | bounce_vehs, clear_area, emp, explode_vehs, fireworks(+burst), freeze_peds, jump_around, kill_enemies, meteor_strike, meteors, ped_density, riot, veh_density |
| `ext_misc_*` | 13 | bigmap, cam_mode, cinematic, fake_wanted, hide_hud, hide_radar, mobile_radio, play_cutscene, radio_skip, reset_all, restricted, stop_cutscene, stop_shake |
| `ext_wardrobe_*` | 13 | comp, prop, set_comp(_tex), set_prop(_tex), clear_props, default, random, load, info, snapshot |
| `ext_player_*` | 8 | add_cash, ghost_rider, mood, ragdoll, set_model, suicide, super_swim, walk |
| `ext_tp_*` | 8 | forward, get_pos, ground, objective, up, waypoint, wp_here, xyz |
| `ext_time_*` | 6 | pause, scale, set, set_hour, set_min, sync_sys |
| `ext_pv_*` | 5 | bring, remember, set_dir, tp_to (+`ext_pv_`) |
| `ext_garage_*` | 4 | read, spawn, status (+`ext_garage_`) |
| `ext_anim_*` | 3 | filter_dicts, play, stop |
| `ext_scene_*` | 3 | capture, load, state |
| `ext_wp_*` | 3 | give, rapidfire, stock |
| `ext_freecam*` | 2 | `ext_freecam`, `ext_freecam_tp` |
| `ext_vision_*` | 2 | night, thermal |
| Lain-lain (1 tiap) | 14 | `ext_cloud_hat`, `ext_hud_sync`, `ext_ipl_load`, `ext_low_mem`, `ext_noclip`, `ext_noragdoll_sync`, `ext_ped_clean`, `ext_safe_`, `ext_seatbelt_sync`, `ext_sp_persist_sync`, `ext_spn_settings`, `ext_timecycle`, `ext_wpn_tp_gun`, `ext_wth_snow` |
| **Total** | **244** | |

String perintah ini dibaca `strings -n 3 libd4ext.so | grep -E '^ext_[a-z0-9_]+$'`.
Selain itu `libd4ext.so` memuat string log/hook penting (bukti kerja):

- `OpenIV mods redirector active (vtable=%d/5 got=%d/8 files=%zu dirs=%zu x64dlc=%d) gameDir=%s mods0=%s`
- `[D4Ext-OpenIV] REDIRECT: %s -> %s`, `OpenIV mods disabled via openiv.disabled`,
  `OpenIV SKIPPED invalid mod RPF`, `%s/mods.log`, `%s/openiv.disabled`
- `[D4Ext-Vk11] Vulkan compat & swapchain hooks armed (%d/8 slots, base=0x%lx)`
- `D4Graphics engine=%s weather=%u regions=%u samples=%u fields=%x modifiers=%u blur=%u roads=%u readback=%u/%u`
- `Installed thread-safe audRadioAudioEntity::PreUpdateService skip hook`
- `NitroLightHook skipped`, `NitroPtfxHook skipped`

## 4. `libd4trainer.so` — string perintah/toast

`strings` pada `libd4trainer.so` (juga `libd4trainer161.so`) memperlihatkan
format pesan status, misalnya:

- `%s ON` / `%s OFF`, `Blocked in Online session`
- `Auto-Clean ON/OFF`, `Auto-Repair ON/OFF`, `Auto-Flip ON/OFF`,
  `Bullet Time ON/OFF`, `Burn Mode ON/OFF`, `Child Locks ON/OFF`,
  `Collision ON/OFF`, `Cruise Control ON/OFF`, `Drive On Water ON/OFF`,
  `Entity Removal Gun ON/OFF`, `Explosive Ammo ON/OFF`, `Explosive Melee ON/OFF`,
  `Flaming Bullets ON/OFF`, `Glue To Ground ON/OFF`, `Hydraulics ON/OFF`,
  `Ignored By Everyone ON/OFF`, `Increased Mass ON/OFF`,
  `Infinite Ammo In Clip ON/OFF`, `Infinite Native Boost ON/OFF`,
  `Infinite Parachutes ON/OFF`, `Invincibility ON/OFF`, `Forcefield Off`,
  `FreeCam (No-Clip) ON/OFF`, `FreeCam ON/OFF`
- `Granted all single-player weapons`, `Enter a vehicle first`,
  `Enter a vehicle model name (e.g. adder, hydra)`,
  `Invalid vehicle model name`, `Blackout Mode ON/OFF`,
  `Decreased Ped Population ON`, `Decreased Vehicle Population ON`,
  `Clock sync OFF`, `%s/spooner_placements.json`

Artinya status toggle & validasi sebagian besar dijalankan di native, bukan
hanya di UI.

## 5. `libd4bodyguard*.so` — string & format balasan

- Balasan status: `-3|Disabled in Online session (SP-only)`,
  `-1|Bodyguard native engine not initialized`,
  `-4|Unsupported bodyguard command: %s`,
  `-4|Invalid ped model name or hash`, `0|%d,%d,%d,%d,%d,%d,%s|%s`.
- Log/aksi: `Bodyguard native engine v3 initialized (base=0x%lx, chained=%p, orig=%p)`,
  `Bodyguard native engine v3 shut down cleanly`, `Attacking aimed target (%d)`,
  `Cease fire (%d standing down)`, `Dismissed bodyguard #%d`,
  `Dismissed %d bodyguard(s)`, `Engaging nearby threats (%d)`,
  `Follow mode (%d active)`, `Config applied live`, `Bodyguard not alive`,
  `CREATE_PED failed (entity pool full?)`, `%s #%d`, `%s%d:%d:%s:%s:%s:%d:%d:%d:%X:%s`.
- Tag log: `D4T-Bodyguard`, `D4T_BODYGUARD`.

## 6. Plugin SHV — permukaan native

`D4Plugins` memanggil `attach(String path, int kind, String extra)` dan
`state(int)` pada `libd4ext.so`. `libd4ext.so` juga memuat string
`plugin_init`, `plugin_tick`, `plugin_status`, `libd4pedabi.so`, serta
`NitroLightHook`/`veh_xs_vehicle_mods` (lihat `06_ASET_SERVER_UPDATER.md`).

## 7. Catatan keamanan native

- Hook OpenIV memakai GOT/vtable hook (`vtable=%d/5 got=%d/8`) dan log
  `GOT Hooking complete: 8 functions hooked in libgtav.so` (dari audit v2.6;
  log yang sama masih ada di kode 3.1 lewat string `OpenIV mods redirector active`).
- Library hook Vulkan (`libhook_impl.so`, `libmain_hook.so`,
  `libfile_redirect_hook.so`, `libgsl_alloc_hook.so`) tidak dipanggil langsung
  oleh Java; kandidat kuat driver Vulkan AdrenoTools (folder `drivers`,
  `meta.json`, `VulkanDrivers.java`).
- `libd4ext.so` mengekspor `JNI_OnLoad` dan mengait hook thread engine; ini
  bagian yang tidak bisa diverifikasi penuh lewat analisis statis.
