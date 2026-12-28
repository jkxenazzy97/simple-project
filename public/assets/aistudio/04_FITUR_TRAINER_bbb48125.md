# 04 — Katalog Fitur Trainer

Menu trainer adalah menu overlay Java yang berjalan di proses `:trainer`
(`TrainerOverlayService`) dan dieksekusi di `:game` lewat binder. Model menu
ada di `e.i` / `e.l` (ter-obfuscate), implementasi tampilan di `c.v` +
`TrainerHybridMenuView` + `HorizonMenu` + `TrainerUiStyle`, registrasi item di
`D4TMenuRegistrar.registerAll()` (4.280 baris) dan `MenuExtender` (43 item
tambahan).

> **Catatan key vs perintah native:** banyak item menu memakai prefiks
> `ext_*` (mis. `ext_pl_armor`, `ext_tp_up50`, `ext_enb_brightness`). Itu
> adalah **key item menu**, belum tentu string perintah native. Yang
> benar-benar perintah native adalah 244 string `ext_*` di `libd4ext.so`
> (`LAMPIRAN_ext_commands.txt`). Pemetaan contoh: key `ext_pl_armor` →
> perintah `ext_pl_full_armor`; `ext_tp_up50` → `ext_tp_up:50`; `ext_tp_gnd`
> → `ext_tp_ground`; `ext_tp_wphere` → `ext_tp_wp_here`; `ext_spn_delall` →
> `ext_spooner_delete_all`; `ext_pl_regen_t` → `ext_pl_fast_regen:`.

## 1. Struktur menu utama (`c/v.java` + `D4TMenuRegistrar`)

Urutan root `main` sesuai array `D4TMenuRegistrar.reorderSubmenu("main", …)` (baris 3779):

1. `main_player` — **Player Options**
2. `main_vehicle` — **Vehicle Options**
3. `main_teleport` — **Teleport Options**
4. `main_weapon` — **Weapon Options**
5. `main_weather` — **Weather Options**
6. `main_time` — **Time Options**
7. `main_spooner` — **Object Spooner**
8. `main_misc` — **Misc Options**
9. `ext_main_world` — **World Options** (ditambahkan `D4TMenuRegistrar`)
10. `ext_main_enb` — **ENB / Advanced Visuals** (ditambahkan `D4TMenuRegistrar`)
11. `main_settings` — **Settings**
12. Exit Game (`AppExitManager.TRAINER_EXIT_ITEM_ID`)

Catatan `main_players` (**Players**): item ini didaftarkan di `c/v.java` baris 162
lewat `a.i.K("main_players", "main", "Players", "players", e.j.f258c, …)`
tanpa `iVar.h(...)`, dan **tidak dimasukkan** ke array `reorderSubmenu("main")`.
Karena `reorderSubmenu` mempertahankan item yang tidak terdaftar di urutan
akhir, `main_players` tampil **paling bawah** (setelah Exit Game) dan
dinonaktifkan (`e.j.f258c` = disabled, single-player offline only).

Deklarasi submenu `e.l` di `c/v.java`: **39 deklarasi** = root `main` + 38
submenu (`players`, `player_ops`, `player_model`, `player_bodyguard`
(`BodyguardPanel.SUBMENU_ID`), `player_wardrobe`, `player_anims`,
`vehicle_ops`, `veh_spawner`, `veh_spawn_settings`, `veh_customs`,
`veh_weapons`, `veh_multipliers`, `veh_speedos`, `veh_neons`, `veh_pv`,
`veh_autodrive`, `veh_slam`, `veh_opacity`, `teleport_ops`, `tp_landmarks`,
`tp_custom`, `weapon_ops`, `weather_ops`, `time_ops`, `time_clock`,
`spooner_ops`, `spooner_settings`, `misc_ops`, `misc_hud`, `settings`,
`settings_themes`, `settings_colours`, `settings_button`, `settings_position`,
`settings_toggle`, `settings_nav`, `settings_io`, `settings_about`).

Submenu tambahan yang dibuat `D4TMenuRegistrar.ensureSubmenu`:

| Submenu | Parent | Isi |
|---|---|---|
| `player_model` → **Mods** (`PedModScanner.SUBMENU_ID`) | Player Options | browse `dlc.rpf` skin/karakter add-on |
| `veh_doors` — Vehicle Doors | Vehicle Options | pintu, hood, trunk, bumper, jendela, atap, parts |
| `veh_nitrous` — Nitrous | Vehicle Options | boost, level, warna api, mode kontrol, HUD nitro |
| `veh_speedos` — Speedometers | Vehicle Options | speedometer |
| `pl_proofs` — Damage Proofs | Player Options | bullet/fire/explosion/drown dll. |
| `pl_speech` — Speech Player | Player Options | memutar voice line protagonis |
| `pl_ptfx` — Particle FX (TriggerFX) | Player Options | efek partikel di pemain |
| `ext_spn_scenes` — Manage Saved Files | Object Spooner | load/simpan scene spooner |
| `spn_props` — Selected Entity Properties | Object Spooner | properti entity terpilih |
| `tp_safehouses` — Safehouses | Teleport Options | safehouse Michael/Franklin/Trevor/Floyd |
| `tp_shops` — Shops & Custom Garages | Teleport Options | LSC, Ammu-Nation, toko baju |
| `tp_extra_lm` — Landmarks, Sky & Underwater | Teleport Options | landmark tambahan |
| `tp_ipls` — IPL / Interior Teleports | Teleport Options | interior/IPL |
| `misc_cutscenes` — Cutscene Player | Misc Options | putar/hentikan cutscene Story |
| `world_ops` — World Options | Main | `ext_world_*` (kepadatan, riot, EMP, meteor, dll.) |
| `enb_ops` — ENB / Advanced Visuals | Main | color grading, optics, film, focus, detail |
| `settings_size`, `settings_gp_triggers`, `settings_gp_guide` | Settings | ukuran menu, trigger slot gamepad 1–8, panduan gamepad |

## 2. Player Options (`player_ops`)

Item utama (dari `c/v.java` + `reorderSubmenu`):

- **Submenu:** Model Changer (`player_model`, termasuk Mods add-on), Wardrobe
  (`player_wardrobe`), Animations (`player_anims`), Bodyguard (link key
  `pl_bodyguard` → submenu `player_bodyguard`), Speech Player, Particle FX,
  Damage Proofs.
- **Kesehatan/pertahanan:** Replenish Player, Refill Health When In Cover,
  Invincibility (`pl_god`), Invisibility, No Ragdoll, Seatbelt, Unlimited
  Special Ability (SP), Auto-Clean, Super Run, Super Jump, Walk underwater,
  Forcefield, Ignored By Everyone, Burn Mode, Collision, Skip Mission
  (`SKIP_MISSION`), armor/regen (`ext_pl_armor`, `ext_pl_regen_t`), Scuba
  (`ext_pl_scuba_t`), dll.
- **Status & kecepatan:** Wanted Level, Freeze Wanted Level, Never Wanted,
  Movement Speed (Alt), Sweat Level, Noise Level; `ext_pl_mood`,
  `ext_pl_walk`, `ext_pl_swim`, `ext_pl_wet`, `ext_pl_ghost_rider`,
  `ext_pl_superman`, `ext_pl_tiny`, `ext_pl_swim`, `ext_pl_fast_regen`.
- **Movement alternatif:** FreeCam (`ext_freecam_t`), Noclip (`ext_noclip_t`).
- **Model Changer:** Michael/Franklin/Trevor, Police Officer, SWAT, Army
  Marine, Chop, Mountain Lion, Chimp, Alien (`MenuExtender`) + 13 kategori
  `PedCatalog` (lihat §9).
- **Animations:** Stop Animation, Push-Ups, Sit-Ups, Yoga, Dance/Party,
  Play Guitar, Smoking, Guard Stand, Binoculars, emote/anim add-on
  (`ext_pl_anim_*`, panel `AnimAddOnPanel`).
- **Wardrobe:** Random Components, Default Components; `ext_wardrobe_*`
  (13 perintah: comp/prop, snapshot, load, set_comp, set_prop, clear_props,
  random, default, info).

## 3. Vehicle Options (`vehicle_ops`)

- **Submenu:** Vehicle Spawner (`veh_spawner` → Spawn Settings), D4 Customs
  (`veh_customs`), Nitrous (`veh_nitrous`), Vehicle Weapons (`veh_weapons`),
  Vehicle Multipliers (`veh_multipliers`), Speedometers, Multi-Platform Neons,
  PV Options (`veh_pv`), Auto Drive (`veh_autodrive`), Slam It (`veh_slam`),
  Opacity (Local), Vehicle Doors (`veh_doors`).
- **Aksi/efek:** Teleport Into Closest Vehicle, Damage & Defense, Invincibility
  (Looped), Invisibility, Fix & Wash, Auto-Repair, Auto-Flip, Keep Engine &
  Lights On, Kill Engine, Rainbow Mode, Slidy Tyres, Cruise Control, Tow Mode
  (ALPHA), Race Boost On Horn, Infinite Native Boost, SuprKar Mode, Fly Mode,
  Glue to Ground, Vehicle Jump, Hydraulics, Drive On Water, Increased Mass,
  Child Locks, Door Locks, No Gravity, Freeze Vehicle, Set on Fire.
- **Spawner:** Random Vehicle; Spawn Settings: Delete Old Vehicle, Auto-Sit In
  Vehicle, Spawn Pre-Upgraded, Spawn Invincible, Spawn Persistent;
  `ext_veh_spawn_hash`, `ext_veh_spawn_pending`, `ext_veh_is_valid`.
- **D4 Customs (`veh_customs`):** AUTO UPGRADE, Armour, Engine; dan
  `ext_lsc_*` (21 perintah) untuk paint primer/sekunder/RGB kustom, pearl,
  finish, livery cycle, mod cycle, neon, plat nomor (style/text), velg
  (type/color), xenon, headlights, window tint, dirt, tyre smoke,
  bulletproof, max upgrade.
- **Vehicle Weapons:** Vehicle Rockets (RPG), Vehicle Minigun, Vehicle
  Fireworks, Vehicle Flares, Vehicle Snowballs, Turn All Off
  (`ext_weap_veh_shooter`, `ext_veh_inf_rocket`).
- **Multipliers:** Acceleration (`ext_veh_torque_mult`, `ext_veh_power_mult`),
  downforce (`veh_slam_val`), alpha level.
- **PV Options:** Remember Vehicle (`veh_pv_remember`), Teleport Into Personal
  Vehicle, Bring Personal Vehicle Here (`ext_pv_*` 5 perintah).
- **Auto Drive:** Go To Waypoint, Cruise Control, Drive Speed, Stop
  (`ext_drive_speed`, `ext_veh_stop`).
- **ext_veh_* (49 perintah):** alarm, bumper_break, childlocks, clone, cruise,
  door_break/close/open/state/toggle, doors_close_all/doors_lock/
  doors_open_all, engine_toggle, extra_toggle, filter_models, fix_all,
  flip_upright, fly, indicators, inf_rocket, instant_stop, interior_light,
  is_valid, jump, make_saveable, mass, nitro_boost, power_mult,
  rainbow_neon, reduce_grip, roof_toggle, siren, slidy, spawn_hash,
  spawn_pending, strong_axles, switch_seat, torque_mult, tow, tp_closest,
  tyre_burst, tyre_fix, water, windows_down/fix/smash/up, windscreen_pop.

## 4. Teleport Options (`teleport_ops`)

- Forward, Waypoint (`tp_waypoint`), Mission Objective, Up 50 m
  (`ext_tp_up50`), Ground (`ext_tp_gnd`), Waypoint Here (`ext_tp_wphere`).
- Landmarks & Interiors (`tp_landmarks`): Mount Chiliad Summit, LSIA, Fort
  Zancudo (`c/v.java`) + 18 landmark `MenuExtender`: Michael's House,
  Franklin's House (Hills/Strawberry), Trevor's Trailer, Maze Bank Tower Roof,
  Del Perro Pier, Vinewood Sign, Galileo Observatory, Sandy Shores Airfield,
  Paleto Bay, Bolingbroke Penitentiary, Altruist Camp, Vanilla Unicorn,
  Pacific Standard Bank, FIB Building Roof, Humane Labs, Los Santos Customs,
  Lester's House.
- Safehouses, Shops & Custom Garages, Landmarks Sky & Underwater, IPL /
  Interior Teleports, Saved Positions (`SavedPositionPanel`,
  `ext_tp_get_pos`), Custom Coordinates (X/Y/Z + Apply Teleport).
- `ext_tp_*` (8 perintah): forward, get_pos, ground, objective, up, waypoint,
  wp_here, xyz.

## 5. Weapon Options (`weapon_ops`)

- **Item:** Select Weapon (selector katalog), My Add-On Weapons
  (`WeaponAddOnPanel`), Give All Weapons, Give Max Ammo, Infinite Parachutes,
  Infinite Ammo In Clip, Infinite Reserve Ammo, Explosive Melee, Explosive
  Ammo, Flaming Bullets, Weapon Damage (0.1–100), One-Hit Kill, Bullet Time,
  Rapid Fire, Triggerbot, Auto-kill enemies, Teleport Gun, Entity Removal Gun,
  Gravity Gun, Forge Gun, Magnet Gun, Force Gun, Kaboom Gun, Bullet Swap,
  Vehicle Shooter, Ped Shooter, FX Gun, Revival Gun, Soul Switch, Invisible
  Weapons (from `reorderSubmenu` + `ext_weap_*` 19 perintah).
- **WeaponCatalog:** 10 kategori bawaan (`CatDef` di `WeaponCatalog.java`) —
  Melee Weapons, Handguns, Submachine Guns, Shotguns, Assault Rifles, Light
  Machine Guns, Sniper Rifles, Heavy Weapons, Throwables, Miscellaneous (kode
  `WEAPON_*`, termasuk varian DLC/add-on dan `GADGET_*`); senjata add-on
  terpisah di `WeaponAddOnPanel`.
- **ext_weap_\* (19):** attachments, autokill_enemies, bullet_swap,
  force_gun, forge_gun, fx_gun, gravity_gun, inf_ammo, invis, kaboom_gun,
  magnet_gun, one_hit_kill, ped_shooter, remove_all, revival_gun,
  soul_switch, tint, triggerbot, veh_shooter.

## 6. Weather Options & Time Options

**Weather (`weather_ops`):**

- Reset Weather, Weather Type (pilihan: ExtraSunny, Clear, Clouds, Smog,
  Foggy, Overcast, Rain, Thunder, Clearing, Snow, Blizzard, Xmas, Halloween),
  Snow On Terrain, Wind Speed (0–12), Ocean Wave Strength (0–10), Rain Puddles
  Multiplier (0–5), Gravity Level (Normal/Low/Lower (Moon)/Zero),
  `ext_wth_cloud` (kontrol awan), `ext_wth_snow`.

**Time (`time_ops`):**

- Clock (System Time) — submenu `time_clock` (overlay jam sistem), Pause
  (`ext_t_pause`), Sync System (`ext_t_sync`), Hour/Minute (`ext_t_hour`,
  `ext_t_min`), Time Scale (`ext_t_scale`), preset Sunrise / Noon / Sunset /
  Night (`ext_t_sunrise`, `ext_t_noon`, `ext_t_sunset`, `ext_t_night`),
  Filter timecycle (`ext_timecycle`), `ext_time_set`.
- `ext_time_*` (6): pause, scale, set, set_hour, set_min, sync_sys.

## 7. Object Spooner (`spooner_ops` / `spooner_settings`)

- Item: Touch/Select entity (`ext_spn_touch`, `ext_spn_sel`), Spawn object
  (`spn_spawn`), database (`spn_db`), Selected Entity Properties
  (`ext_spn_props_link`), Manage Saved Files (`ext_spn_scenes`), Spooner
  Settings (`spooner_settings`), preset objek cepat: ramp, tube, container,
  barrel, UFO, safe, tree, ped SWAT/alien/Chop; Delete All (`ext_spn_delall`).
- `Spooner Settings`: `spooner_still_peds`, `spooner_invincible`,
  `spooner_freeze_on_move`, `spooner_dynamic`, `ext_spn_settings`.
- `ext_spooner_*` (18) + `ext_spn_*`: alpha, attach, bring, cam, clone,
  collision, delete, delete_all, drop, freeze, gravity, invinc, invis, mode,
  select_aim, spawn, submode, tp_to.
- Penyimpanan scene: `%s/spooner_placements.json` (string di
  `libd4trainer.so`).

## 8. Misc Options (`misc_ops`), World Options (`world_ops`), ENB

**Misc (`misc_ops`):** Top-down camera (`misc_topdown`), Blackout Mode,
Restricted Area, No Peds, No Traffic, Clear Area, Mobile Radio, Radio Skip,
HUD Options (`misc_hud`: tombol FPS/RAM overlay `PerfHudController`), Hide
RADAR, Hide HUD, Big Map, Camera Mode, Cinematic Mode, Stop Shake, Cutscene
Player, Fake Wanted, Reset All (`ext_misc_reset_all`), FreeCam
(`misc_freecam`), mouse rectangle.

**ext_misc_\* (13):** bigmap, cam_mode, cinematic, fake_wanted, hide_hud,
hide_radar, mobile_radio, play_cutscene, radio_skip, reset_all, restricted,
stop_cutscene, stop_shake (+ `ext_freecam`, `ext_freecam_tp`, `ext_noclip`,
`ext_vision_night`, `ext_vision_thermal`, `ext_hud_sync`, `ext_low_mem`).

**World (`world_ops`, `ext_world_*` 14):** bounce_vehs, clear_area, emp,
explode_vehs, fireworks, fireworks_burst, freeze_peds, jump_around,
kill_enemies, meteor_strike, meteors, ped_density, riot, veh_density; ditambah
`ext_ipl_load`.

**ENB / Advanced Visuals (`enb_ops`):** submenu `registerEnbMenu` di
`D4TMenuRegistrar` (baris 3427–3755) berisi **75 slider `addEnbSlider`**,
**14 toggle + 1 `addEnbToggle`**, **5 option**, 7 action, dan 10 section
header. Perintah native `ext_enb_*` (17): enabled, preset, bypass, quality,
weather, stage, bloom/bloom_quality, dof/dof_quality, chromatic, dithering,
grain, lens_dirt, scanlines, sharpen, tone, vignette, `ext_enb_param`.
Slider nyata yang terdaftar antara lain: Effect Strength (`mix`), Split
Preview (`split`), Brightness, Exposure, Gamma, Contrast, Saturation, Vibrance,
Temperature, Tint, White Point, Black Point, Red/Green/Blue Gain, Red/Green/Blue
Offset, Red/Green/Blue Gamma, Tone Strength, Toe/Shoulder Strength, Highlight
Compression, Shadow Lift, Bloom Threshold/Intensity/Radius/Softness, Sun Glare,
God Rays (+ Length), Corona, Vignette Amount/Radius/Smoothness, Chromatic
Aberration, Lens Dirt, Lens Distortion, Focus Band Center/Width, DOF Blur
Amount/Radius, Lower/Upper Blur, Bokeh, Motion Blur (+ Horizontal/Zoom/Radial),
Monochrome, Sepia, Letterbox, Edge Smoothing, Sharpen Amount/Radius, Clarity,
Local Contrast, Detail, Deband, Film Grain Amount/Size/Response, Dithering.
Toggle: Bloom, Vignette, Chromatic, Lens Dirt, DOF, Sharpen, Grain, Dithering,
dan lain-lain. Eksekusi grafis lewat `HorizonSettings.nativeGraphics(long)` di
`libd4ext`; preset dapat diimpor/diekspor lewat `EnbDocuments`.

## 9. Katalog model, add-on, dan bodyguard

**PedCatalog — 13 kategori:** Story Protagonists, GTA Online / Multiplayer,
Animals, Police/Emergency/Military, Story & Mission Characters, Gangs &
Cartels, Heist Crew, Special & Unique, Cutscene Characters, Ambient Males,
Ambient Females, Scenario & Worker Males, Scenario & Worker Females (daftar
model `A_*`, `S_*`, `IG_*`, `CS_*`, `U_*`, `MP_*` berbasis CSV + DLC add-on).

**Spawner add-on (`com.d4trainer.spawner`):** `AddOnCarPanel`,
`AddOnCarAction`, `VehicleCatalog`; `CarAddOnPanel/CarAddOnScanner`,
`WeaponAddOnPanel`, `AnimAddOnPanel`, `PedModScanner`; `StudioCatalog` /
`StudioIndex` (`D4 Garage`, `D4 Customs`, `D4 Horizon`).

**Bodyguard (`com.d4trainer.bodyguard`, 11 kelas):** `BodyguardPanel`,
`BodyguardManager`, `BodyguardCatalog`, `BodyguardNativeBridge`,
`BodyguardEntry`; command `pl_bg_cmd`, `pl_bg_config`, `pl_bg_dismiss_all`,
`pl_bg_dismiss_one`, `pl_bg_slot_cfg`, `pl_bg_slot_get`, `pl_bg_slot_heal`,
`pl_bg_slot_revert`, `pl_bg_spawn`, `pl_bg_status`. UI: ACTIVE SQUAD,
SPAWN QUANTITY, PED MODEL (GLOBAL) / CUSTOM MODEL NAME OR HASH, Follow/Hold
Pos, Attack Target, Cease Fire, Heal All, Revive Dead, Rearm All, TP To Me,
Dismiss All, Reset Global Settings; BALANCE/Rearm/Random Wpn/SYNC.

## 10. Settings (`settings`)

Urutan (`reorderSubmenu` baris 3792): Themes (`set_themes`), Menu Colours,
Background Opacity, UI Scale, Set Width & Length (`settings_size`), Button
Appearance, Menu Position, D4T Toggle Appearance, Navigation & Layout, Language
(`ext_set_lang`), Haptics, Theme Import/Export (`settings_io`), Gamepad section
(`ext_set_gp_hdr`: enable, open combo, trigger slots 1–8, block, stick, analog,
guide), Reset Theme, Reset All, About D4 TRAINER.

- 8 tema modern: Midnight Cyan, Obsidian, Arctic, Emerald, Violet Pulse,
  Monochrome, Dark, Light (string di `TrainerLanguages`).
- Tema disimpan/dipindah lewat `ThemeTransferActivity` (`settings_io`).
- `D4TLocale` (6 bahasa: English, Bahasa Indonesia, Español, Português
  (Brasil), 简体中文, Tiếng Việt) — 2.217 `put` di `D4TLocale.java`; tabel
  terjemahan lain `Spanish.java` (2.285 `put`) dan `TrainerLanguages.java`
  (7.305 `put`, mencakup `pt`, `zh`, dll.).

## 11. HUD, kontrol, gamepad, & overlay

- `TrainerOverlayService` (`:trainer`): FGS `specialUse`, channel
  `d4t_overlay_channel`, id `54384`; memegang binder sesi
  `com.d4trainer.IGameSession` dari `:game`, menangani `openMenu`/`closeMenu`,
  tema live, death recipient binder, `PerfHudController`,
  `GamepadManager`, `NitroSpeedoHud`.
- `TrainerHybridMenuView`, `TrainerUiStyle`, `HorizonMenu` (6.483 baris),
  `HorizonHome`/`HorizonDeck`/`HorizonHud`/`HorizonLabels` (gaya "Horizon" di
  launcher & menu), `HorizonControls`/`HorizonSaves`/`HorizonLibrary`.
- `NitroSpeedoHud` — HUD speedometer & kapsul Nitro (level STREET, RACE,
  OVERDRIVE, HYPER, EXTREME; warna api & indikator).
- `TouchControlHud` + `TouchAtlas` + aset `assets/touch/` (84 file, 42 MB):
  tombol kontrol sentuh; atlas di-mount sebelum `super.onCreate` dan
  `HorizonSettings.startTouch`.
- `GamepadManager` + `GamepadOverlayFrame`: event
  native lewat callback `com.d4trainer.IGamepadCallback` (transaksi 1),
  konfigurasi lewat `TX_SET_GAMEPAD_CONFIG`; `MissionPad`, `GamePressure`,
  `FrameHint`, `PerfRuntime` (`PerfHudController` FPS/RAM).

## 12. Hal yang perlu dicatat

- Kategori **Players** (`main_players`) tampil di urutan paling akhir root
  `main` (tidak terdaftar di array `reorderSubmenu("main")`) dan dinonaktifkan
  untuk mode single-player offline; semua eksekusi ditolak saat sesi online
  dengan balasan `-3|Disabled in Online session (SP-only)`.
- `D4TMenuRegistrar` juga memanggil perintah `ext_*` dengan prefiks lain
  (`ext_nos_*`, `ext_t_*`, `ext_spn_*`, `ext_gp_*`, `ext_set_*`, `ext_wpn_*`,
  `ext_m_*`, `ext_pl_*`, `ext_veh_*`, dll.) — total 244 string `ext_*` ada di
  `libd4ext.so` (lihat `05_KATALOG_PERINTAH_NATIVE.md` dan
  `LAMPIRAN_ext_commands.txt`).
- Jumlah item menu dihitung dari pemanggilan builder `a.i.*` di `c/v.java`
  (123 item) dan ditambah item dinamis dari katalog/panel/registrar; angka
  final dapat berbeda mengikuti isi DLC yang terpasang (add-on scanner).
