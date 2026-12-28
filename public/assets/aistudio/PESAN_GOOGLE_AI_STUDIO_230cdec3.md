# PESAN UNTUK GOOGLE AI STUDIO — Pembuatan Aplikasi + UI D4 TRAINER 3.1

> **Cara pakai:** salin seluruh isi dokumen ini (mulai dari bagian
> "PROMPT" di bawah) ke Google AI Studio, lalu lampirkan seluruh file audit
> di folder `/storage/emulated/0/D4TRAINER_3.1_AUDIT/` (daftar file ada di
> bagian 10). Semua fakta di prompt ini berasal dari audit APK D4 Trainer 3.1
> (`com.d4trainer.gtav`), bukan karangan.

---

# PROMPT

## 1. Peran & tujuan

Kamu adalah **senior front-end/product engineer + UI/UX designer**. Tugasmu:
membangun **aplikasi UI lengkap untuk D4 TRAINER 3.1** — control surface
(front-end) yang memvisualkan seluruh fitur trainer dan launcher berdasarkan
hasil audit APK di folder ini.

UI ini **bukan engine game dan tidak menulis kode native cheat**. UI adalah
lapisan kontrol yang memanggil **GameBridge** (abstraksi perintah). Sediakan:

1. **MockGameBridge** — mode demo/preview tanpa perangkat, dengan state dan
   respons realistis sehingga semua layar dan tombol bisa dicoba.
2. **Adapter GameBridge nyata** — antarmuka + stub terdokumentasi yang nanti
   bisa disambungkan ke binder/JNI aplikasi Android (pemetaan transaksi
   sudah tersedia di audit). Jangan mengklaim adapter ini sudah terhubung.

Keluaran yang diminta: **satu aplikasi web SPA** (disarankan React + Vite +
TypeScript + Tailwind/CSS variables; atau single-file HTML/CSS/JS jika lebih
sederhana) yang **bisa dijalankan langsung**, responsif, dan punya kualitas
UI premium.

## 2. Konteks aplikasi nyata (fakta audit, wajib dipatuhi)

### 2.1 Identitas

| Item | Nilai |
|---|---|
| Package | `com.d4trainer.gtav` |
| Label | `Grand Theft Auto V` (nama trainer di UI: **D4 TRAINER**) |
| Version | `3.1` (versionCode `42`) |
| minSdk / targetSdk | 30 / 36 |
| ABI | `arm64-v8a` (13 `.so`) |
| Root/Shizuku | **tidak diperlukan** |

### 2.2 Tiga proses Android

| Proses | Peran |
|---|---|
| utama (`com.d4trainer.gtav`) | Launcher/UI "Horizon": pilih folder game, preset grafis, resolusi, FPS target, driver Vulkan, mode Story/Sandbox, Save Manager, toggle Trainer, Benchmark, bahasa, tombol Play/Exit; update aplikasi |
| `:game` | `GTAVNativeActivity` (`NativeActivity`, `libgtav.so`) / `GTAVNativeActivity161` (`libgt61.so`) — engine GTA V + hook trainer |
| `:trainer` | `TrainerOverlayService` — Foreground Service overlay (`SYSTEM_ALERT_WINDOW`), menu mengambang |

Pemetaan versi data game (jangan tertukar):

- **1.73.0 (kode 2)** → `GTAVNativeActivity` → `libgtav.so` →
  `libd4trainer.so` / `libd4bodyguard.so`
- **1.61.1 (kode 1)** → `GTAVNativeActivity161` → `libgt61.so` →
  `libd4trainer161.so` / `libd4bodyguard161.so`

### 2.3 Komunikasi `:trainer` ↔ `:game` (Binder `com.d4trainer.IGameSession`)

| Kode | Konstanta | Fungsi |
|---:|---|---|
| 101 | `TX_SET_TOUCH` | Kirim state input sentuh |
| 102 | `TX_EXEC_SYNC` | Eksekusi perintah `ext_*` (sync/async) |
| 103 | `TX_SET_ASPECT` | Set rasio aspek kustom |
| 104 | `TX_REGISTER_GAMEPAD_CB` | Daftarkan callback gamepad (`com.d4trainer.IGamepadCallback`, event 1) |
| 105 | `TX_SET_GAMEPAD_CONFIG` | Kirim konfigurasi gamepad |
| 106 | `TX_SET_MENU_STATE` | Kabari status menu ke proses game |

**Guard online (wajib dihormati UI):** saat sesi online aktif, eksekusi
perintah ditolak dengan balasan persis:

```
-3|Disabled in Online session (SP-only)
```

Format balasan perintah adalah string `kode|pesan`. Hanya contoh `-3|...`
di atas yang terverifikasi di kode; untuk kode lain gunakan penanganan
generik dan tandai belum terverifikasi.

### 2.4 Mesin perintah native

- `libd4ext.so`: 17 export JNI + **244 string perintah `ext_*`**
  (daftar lengkap di `LAMPIRAN_ext_commands.txt`; katalog di
  `05_KATALOG_PERINTAH_NATIVE.md`). Kategori: pemain, kendaraan, LSC/tuning,
  senjata, dunia, cuaca, waktu, teleport, Spooner, ENB, wardrobe, garage,
  scene, IPL, freecam/noclip, dll.
- `libd4trainer*.so`: 8 export JNI; `libd4bodyguard*.so`: 4 export JNI.
- **Jangan mengarang perintah `ext_*` baru.** Untuk data mock, pakai key menu
  dan perintah yang ada di file audit.
- **Key item ≠ perintah native.** Banyak key item menu berprefiks `ext_*`
  (mis. `ext_pl_armor`, `ext_tp_up50`, `ext_spn_delall`) tetapi perintah
  native yang dipanggil bisa berbeda: `ext_pl_armor` → `ext_pl_full_armor`,
  `ext_tp_up50` → `ext_tp_up:50`, `ext_tp_gnd` → `ext_tp_ground`,
  `ext_tp_wphere` → `ext_tp_wp_here`, `ext_spn_delall` →
  `ext_spooner_delete_all`, `ext_pl_regen_t` → `ext_pl_fast_regen:`. Di data
  mock, simpan keduanya (`key` dan `command`).

### 2.5 Model data menu (dari `e.d` / `e.b` dan builder `a.i.*`)

Setiap item menu memiliki field:

| Field | Arti |
|---|---|
| `key` | ID unik item (mis. `pl_god`, `main_vehicle`, `ext_enb_brightness`) |
| `parent` | ID menu induk (mis. `main`, `player_ops`, `enb_ops`) |
| `label` | Judul tampilan (Inggris asli; bisa diterjemahkan) |
| `target` | Untuk submenu: ID submenu tujuan; untuk item aksi: perintah/sasaran |
| `class` | `CLASS_A` (lokal/UI), `CLASS_B` (native SP), `CLASS_C` (online, dinonaktifkan), `CLASS_D` (policy) |
| `path` | Breadcrumb asli, mis. `Main > Player Options > Invincibility` |
| `description` | Penjelasan singkat |
| `keywords` | Kata kunci pencarian, mis. `god mode invincible immortal` |
| `type` | Kode tipe item (lihat tabel bawah) |
| `value` | Nilai aktif: boolean (toggle), number (slider), string (select/input/color), atau state aksi |
| `min`, `max`, `step`, `decimals`, `default` | Batas slider |
| `options` | Daftar opsi untuk select |
| `disabled` / `reason` | Alasan nonaktif |

**Kode tipe item (`e.b.f228d`, terverifikasi):**

| Kode | Tipe | Contoh nyata |
|---:|---|---|
| 1 | Submenu link | `main_vehicle` → `vehicle_ops` |
| 2 | Toggle | `pl_god` — Invincibility |
| 3 | Action | `pl_replenish` — Replenish Player |
| 4 | Slider | `pl_wanted` — Wanted Level (0–5, step 1, default 0) |
| 5 | Select / Option | `pl_forcefield` — Off / Push Out / Destroy |
| 7 | Text input | `pl_model_input` — Input Model |
| 8 | Color picker | item warna menu |
| 9 | Action dengan konfirmasi | `veh_delete` — Delete Vehicle (konfirmasi: `Confirm deleting the current vehicle?`) |
| 10 | Info / About row | baris `About D4 TRAINER` |
| 11 | Section header | header pemisah, tidak bisa diklik |

Pesan default yang muncul di model (pakai sebagai `reason`/konfirmasi):

- Kelas B: `Requires arm64 native bridge verified on offline Story mode`
- Kelas C: `Unavailable by policy (single-player offline only)`
- Konfirmasi default: `Are you sure you want to proceed?`

Contoh item nyata untuk data mock:

```json
[
  { "key": "main_player", "parent": "main", "label": "Player Options", "target": "player_ops", "class": "CLASS_B", "type": 1, "path": "Main > Player Options", "description": "Health, invincibility, wanted level, movement, wardrobe, models & animations.", "keywords": "self player god mode health wanted" },
  { "key": "pl_god", "parent": "player_ops", "label": "Invincibility", "target": "pl_god", "class": "CLASS_B", "type": 2, "value": false, "path": "Main > Player Options > Invincibility", "description": "Prevents all health damage and death (God Mode).", "keywords": "god mode invincible immortal" },
  { "key": "pl_wanted", "parent": "player_ops", "label": "Wanted Level", "target": "pl_wanted", "class": "CLASS_B", "type": 4, "value": 0, "min": 0, "max": 5, "step": 1, "decimals": 0, "default": 0, "path": "Main > Player Options > Wanted Level", "description": "Set active police wanted star level (0-5).", "keywords": "wanted stars police cops" },
  { "key": "pl_forcefield", "parent": "player_ops", "label": "Forcefield", "target": "pl_forcefield", "class": "CLASS_B", "type": 5, "value": 0, "options": ["Off", "Push Out", "Destroy"], "path": "Main > Player Options > Forcefield", "description": "Pushes or destroys nearby entities around the player.", "keywords": "forcefield push repel" },
  { "key": "pl_replenish", "parent": "player_ops", "label": "Replenish Player", "target": "pl_replenish", "class": "CLASS_B", "type": 3, "path": "Main > Player Options > Replenish Player", "description": "Restore health, armour, stamina and clean ped decals.", "keywords": "heal health armour full" },
  { "key": "pl_model_input", "parent": "player_model", "label": "Input Model", "target": "pl_model_input", "class": "CLASS_B", "type": 7, "path": "Main > Player Options > Model Changer > Input Model", "description": "Enter ped model name (e.g. player_zero, a_c_chop).", "keywords": "model hash input" },
  { "key": "main_players", "parent": "main", "label": "Players", "target": "players", "class": "CLASS_C", "type": 1, "disabled": true, "reason": "Unavailable by policy (single-player offline only)", "path": "Main > Players", "description": "Multiplayer session player list (disabled: single-player offline only).", "keywords": "online multiplayer players" }
]
```

### 2.6 Struktur menu root `D4 TRAINER` (urut nyata)

Urutan array `reorderSubmenu("main", …)`:

1. `main_player` — Player Options
2. `main_vehicle` — Vehicle Options
3. `main_teleport` — Teleport Options
4. `main_weapon` — Weapon Options
5. `main_weather` — Weather Options
6. `main_time` — Time Options
7. `main_spooner` — Object Spooner
8. `main_misc` — Misc Options
9. `ext_main_world` — World Options
10. `ext_main_enb` — ENB / Advanced Visuals
11. `main_settings` — Settings
12. Exit Game (`AppExitManager.TRAINER_EXIT_ITEM_ID`)
13. `main_players` — **Players** (tidak ada di array reorder → tampil paling
    akhir; dinonaktifkan, mode single-player offline)

Submenu `player_ops` (contoh): Model Changer, Wardrobe, Animations, Bodyguard,
Speech Player, Particle FX, Damage Proofs, Replenish Player, Skip Mission,
Invincibility, Invisibility, No Ragdoll, Seatbelt, Unlimited Special Ability,
Auto-Clean, Super Run, Super Jump, Walk underwater, Forcefield, Ignored By
Everyone, Wanted Level, Freeze Wanted Level, Never Wanted, dll.

Submenu `vehicle_ops`: Vehicle Spawner, D4 Customs, Nitrous, Vehicle Weapons,
Vehicle Multipliers, Speedometers, Multi-Platform Neons, PV Options, Auto
Drive, Slam It, Opacity (Local), Vehicle Doors, dll.

Submenu `teleport_ops`: Forward, Waypoint, Mission Objective, Up 50 m, Ground,
Waypoint Here, Landmarks & Interiors, Safehouses, Shops & Custom Garages,
Landmarks Sky & Underwater, IPL / Interior Teleports, Saved Positions, Custom
Coordinates.

Submenu `weapon_ops`: Select Weapon, My Add-On Weapons, Give All Weapons, Give
Max Ammo, Infinite Parachutes, Infinite Ammo In Clip, Infinite Reserve Ammo,
Explosive Melee, Explosive Ammo, Flaming Bullets, Weapon Damage, One-Hit Kill,
Bullet Time, Rapid Fire, Triggerbot, Auto-kill enemies, Teleport Gun, Entity
Removal Gun, Gravity Gun, Forge Gun, Magnet Gun, Force Gun, Kaboom Gun, Bullet
Swap, Vehicle Shooter, Ped Shooter, FX Gun, Revival Gun, Soul Switch, Invisible
Weapons.

`weather_ops`: Reset Weather, Weather Type (ExtraSunny, Clear, Clouds, Smog,
Foggy, Overcast, Rain, Thunder, Clearing, Snow, Blizzard, Xmas, Halloween),
Snow On Terrain, Wind Speed (0–12), Ocean Wave Strength (0–10), Rain Puddles
Multiplier (0–5), Gravity Level (Normal/Low/Lower (Moon)/Zero), cloud, snow.

`time_ops`: Clock (System Time), Pause, Sync System, Hour, Minute, Time Scale,
Sunrise / Noon / Sunset / Night, Filter timecycle.

`misc_ops`: Top-down camera, Blackout Mode, Restricted Area, No Peds, No
Traffic, Clear Area, Mobile Radio, Radio Skip, HUD Options, Hide RADAR, Hide
HUD, Big Map, Camera Mode, Cinematic Mode, Stop Shake, Cutscene Player, Fake
Wanted, Reset All, FreeCam.

`world_ops` (`ext_world_*` 14): bounce_vehs, clear_area, emp, explode_vehs,
fireworks, fireworks_burst, freeze_peds, jump_around, kill_enemies,
meteor_strike, meteors, ped_density, riot, veh_density; plus `ext_ipl_load`.

`spooner_ops`: Touch/Select entity, Spawn object, database, Selected Entity
Properties, Manage Saved Files, Spooner Settings, preset objek (ramp, tube,
container, barrel, UFO, safe, tree, ped SWAT/alien/Chop), Delete All.

**Detail lengkap seluruh kategori ada di `04_FITUR_TRAINER.md` dan
`LAMPIRAN_ext_commands.txt`.**

### 2.7 ENB / Advanced Visuals (`enb_ops`)

Panel ENB nyata punya **75 slider**, 14 toggle + 1 `addEnbToggle`, 5 option,
7 action (termasuk import/export/reset/save preset), dan 10 section header.
Kelompokkan slider di UI menjadi:

- **Main:** Enable ENB, Active Preset, ENB Quality (Performance/Balanced/
  Quality/Ultra), Before/After Preview, Effect Strength (`mix`), Split Preview
  (`split`).
- **Color Grading:** Brightness, Exposure, Gamma, Contrast, Saturation,
  Vibrance, Temperature, Tint, White Point, Black Point.
- **RGB:** Red/Green/Blue Gain, Red/Green/Blue Offset, Red/Green/Blue Gamma.
- **Tone Mapping:** Tone Operator, Tone Strength, Toe Strength, Shoulder
  Strength, Highlight Compression, Shadow Lift.
- **Bloom & Glare:** Bloom (toggle), Bloom Quality, Bloom Threshold, Bloom
  Intensity, Bloom Radius, Bloom Softness, Sun Glare, God Rays, God Rays
  Length, Corona Brightness.
- **Vignette & Lens:** Vignette (toggle), Vignette Amount/Radius/Smoothness,
  Chromatic Aberration (toggle + amount), Lens Dirt (toggle + intensity),
  Lens Distortion.
- **DOF & Motion Blur:** DOF (toggle), DOF Quality, Focus Band Center/Width,
  DOF Blur Amount/Radius, Lower Blur, Upper Blur, Bokeh Strength, Motion Blur
  Amount, Horizontal Streak, Zoom Streak, Radial Blur.
- **Film / Stylize:** Monochrome, Sepia, Letterbox, Edge Smoothing.
- **Detail:** Sharpen (toggle), Sharpen Amount/Radius, Clarity, Local
  Contrast, Detail Amount, Deband Strength.
- **Grain & Dither:** Film Grain (toggle), Film Grain Amount/Size/Response,
  Dithering (toggle + amount).

Sediakan: preset selector, tombol **Before/After** (bypass), **Import /
Export preset** (JSON), **Reset**; nilai slider tampil numerik; perubahan
dikirim ke `GameBridge.exec("ext_enb_...")` (mock: simpan state + toast).

### 2.8 Fitur pendukung lain

- **Bodyguard** (`player_ops` → `player_bodyguard`, `BodyguardPanel`): ACTIVE
  SQUAD, SPAWN QUANTITY, PED MODEL (GLOBAL) / CUSTOM MODEL NAME OR HASH,
  tombol Follow/Hold Pos, Attack Target, Cease Fire, Heal All, Revive Dead,
  Rearm All, TP To Me, Dismiss All, Reset Global Settings.
- **Plugin SHV ARM64** (`com.thegwchr.fuzzy.D4Plugins`): impor `.so`/ZIP lewat
  dialog file; validasi ELF64 ARM64 + SHA-256; batas **ZIP 16 MiB**, ekspansi
  **32 MiB**, **64 entri**, `.so` **8 MiB**; maks **16 plugin terpasang** dan
  **4 aktif**. 5 plugin dikenal (tampilkan daftar ini + status; jangan
  sertakan file `.so`-nya):

  | Plugin | SHA-256 (untuk simulasi validasi mock) |
  |---|---|
  | `mapreveal_shv.so` | `6cdf82d295caf91c031ed58d992dad295ec4a3bf4a159ecbe7042bc515cd82db` |
  | `DynamicTrafficColors.so` | `7023e694bb48637f8e665c0d82b5a65fe8060565059fda545e613699b9f36503` |
  | `KillCamera.so` | `0ea747677bbc6512e1d4a33e5043b2316c9a16199a7487b022c95341a612537d` |
  | `GameplayFixesV.so` | `13e521cbb2c859ede441335b798e32fe2f149c761faead7458144e46ccd60857` |
  | `Tetikciler.so` | `ed552538118501710301b30b256baff1252094807a73a09bffd72f899da535ba` |
- **Mode Sandbox**: `MODE_ONLINE=0`, `MODE_STORY=1`, `MODE_SANDBOX=2`; folder
  `sandbox_userdata` terpisah dari save Story; tombol **Reset Sandbox**
  (konfirmasi; teks asli: `Reset Sandbox save back to the original 100%
  template. Does not affect Story saves.`).
- **Save Manager** dan **Import data game lokal** (validasi `path`, `bytes`,
  `sha256`).
- **Update aplikasi**: `release.json` schema 1 (`schema`, `gameApp`,
  `apk{url,versionCode,build}`, `files[]{path,bytes,sha256,url}`);
  4 origin HTTPS + preload URL dibaca dari konfigurasi (jangan hardcode
  sebagai satu-satunya sumber; taruh di file konfigurasi contoh yang bisa
  diedit).
- **Perf HUD**: FPS/RAM overlay; **Touch Control HUD**; **Gamepad** config
  (`TX_SET_GAMEPAD_CONFIG`, callback `IGamepadCallback`).
- **Toggle Trainer** (`d4t_trainer_enabled.txt`): saat OFF, trainer native
  dan overlay dilewati.

### 2.9 Tema & bahasa (wajib)

**8 tema** (`TrainerDesignTokens`): Midnight Cyan, Obsidian, Arctic, Emerald,
Violet Pulse, Monochrome, Dark, Light.

**6 bahasa** (`D4TLocale`): `en` English, `id` Bahasa Indonesia, `es`
Español, `pt` Português (Brasil), `zh` 简体中文, `vi` Tiếng Việt.

Semua teks UI chrome wajib bisa berganti bahasa (minimal `en` dan `id` penuh;
`es/pt/zh/vi` boleh bertahap tapi pilihannya harus berfungsi). Nama item menu
memakai label asli dan boleh diterjemahkan bila tersedia.

### 2.10 Onboarding, izin, & katalog data

- **Onboarding izin:** aplikasi nyata meminta izin `SYSTEM_ALERT_WINDOW`
  (overlay) dengan dialog `D4 TRAINER — Enable Floating Overlay` dan
  `POST_NOTIFICATIONS` saat launcher resume. Buat langkah onboarding yang
  menjelaskan dua izin ini dengan bahasa awam + status izin (mock: toggle
  simulasi izin), serta state "izin belum ada → trainer nonaktif".
- **Katalog data nyata (pakai sebagai data contoh):**
  - `PedCatalog` — 13 kategori: Story Protagonists, GTA Online /
    Multiplayer, Animals, Police, Emergency & Military, Story & Mission
    Characters, Gangs & Cartels, Heist Crew, Special & Unique, Cutscene
    Characters, Ambient Males, Ambient Females, Scenario & Worker Males,
    Scenario & Worker Females.
  - `WeaponCatalog` — 10 kategori: Melee Weapons, Handguns, Submachine Guns,
    Shotguns, Assault Rifles, Light Machine Guns, Sniper Rifles, Heavy
    Weapons, Throwables, Miscellaneous.
  - Panel add-on: `AddOnCarPanel`, `WeaponAddOnPanel`, `AnimAddOnPanel`,
    `PedModScanner` (scan `dlc.rpf`), `VehicleCatalog`, `StudioCatalog`
    (`D4 Garage`, `D4 Customs`, `D4 Horizon`).
  - `MenuExtender` — 43 item tambahan (antara lain 18 landmark teleport).

## 3. Layar & komponen yang harus dibangun

### A. Shell aplikasi
- Navigasi utama: **Home**, **Game Settings**, **Trainer Overlay**,
  **Plugins**, **Saves & Sandbox**, **Updates**, **Settings**.
- **Onboarding izin** (tampil saat pertama / saat izin belum aktif): jelaskan
  izin overlay (`SYSTEM_ALERT_WINDOW`) dan notifikasi (`POST_NOTIFICATIONS`)
  dalam bahasa awam, dengan tombol "Aktifkan" (mock) dan "Lewati".
- Indikator status global: mode (`Story` / `Sandbox` / `Online`), versi data
  game terdeteksi (`1.73.0` / `1.61.1`), status bridge
  (`Disconnected` / `Connecting` / `Connected`), status Trainer ON/OFF.
- Saat mode **Online** aktif: tampilkan banner jelas bahwa trainer SP-only
  dan semua eksekusi akan ditolak dengan
  `-3|Disabled in Online session (SP-only)`; UI harus benar-benar menampilkan
  balasan itu saat item diklik (di mode mock) dan tidak boleh pura-pura sukses.

### B. Home / Launcher (gaya "Horizon")
- Kartu mode: **Story Mode** dan **Sandbox 100%** (pilih salah satu).
- Toggle **Trainer ON/OFF**.
- Info versi data game + activity/lib yang akan dipakai sesuai versi.
- Tombol **PLAY / LAUNCH** (mock: jalankan simulasi status peluncuran
  bertahap — menyiapkan argumen → memuat hook → engine siap → overlay siap;
  tampilkan log langkah nyata dari `03_ALUR_LAUNCH.md`).
- Tombol **Exit**.
- Ringkasan profil grafis aktif (preset, resolusi, FPS target, V-Sync,
  driver Vulkan).
- **Benchmark** (tombol Run Benchmark + tampilan hasil terakhir; mock) dan
  **Save Manager** (daftar save Story/Sandbox; mock).

### C. Game Settings
Form yang memetakan ke argumen CLI nyata:
`-androidQuality`, `-androidGfx`, `-globalLOD`, `-textureQuality`, `-width`,
`-height`, `-androidNoVSync`, `-androidFpsTarget`, `-androidNoAffinity`,
`commandline.txt` (textarea argumen tambahan). Tampilkan **preview string
argumen final** yang akan dikirim ke game. Validasi angka & rentang; state
error jelas.

### D. Trainer Overlay (inti aplikasi)
- Panggung preview game 16:9 (tanpa aset GTA V — pakai latar netral/gradasi
  abstrak) dengan overlay menu mengambang di atasnya.
- Menu **data-driven** dari struktur `MenuItem[]` (root `main` + submenu).
  Render berdasarkan `type` 1–11; jangan hardcode markup per item.
- Navigasi: buka submenu, tombol Back, **breadcrumb**, **pencarian**
  (cocokkan `label`, `description`, `keywords`, `key`), filter "hanya yang
  aktif/tersedia" opsional.
- Badge kelas A/B/C/D dengan tooltip alasan. Item nonaktif tidak bisa
  dieksekusi dan menampilkan `reason`.
- Umpan balik: toast/history perintah (`key`, `command`, `reply`, waktu),
  loading state saat menunggu balasan, konfirmasi untuk type 9 dan aksi
  berbahaya (`Exit`, `Reset`).
- Kontrol sesuai tipe: toggle switch, slider (nilai + min/max + step), select,
  text input, color picker (dengan preview), tombol aksi, info row, section
  header.
- Panel samping (collapsible) untuk detail item terpilih: path, class,
  deskripsi, keywords, perintah yang dikirim, status terakhir.
- Ganti ukuran menu / skala UI / opacity / posisi (kiri–kanan, atas–bawah)
  agar sesuai fitur Settings nyata.

### E. ENB / Advanced Visuals
Panel khusus (bisa dibuka dari dalam Trainer Overlay atau tab sendiri)
berisi seluruh kelompok slider/toggle/option ENB di bagian 2.7, preset,
Before/After, Import/Export JSON, Reset.

### F. Plugins (SHV)
Daftar 5 plugin dikenal + status (belum terpasang / terpasang / aktif),
perhitungan kuota 16/4, simulasi impor ZIP dengan validasi batas ukuran/format
(mock: file dummy), pesan error jelas.

### G. Saves & Sandbox
Pilihan mode Story/Sandbox, tombol Reset Sandbox dengan konfirmasi, daftar
save contoh (mock), indikasi folder `sandbox_userdata` vs `userdata`.

### H. Updates
Tampilkan `release.json` contoh (schema 1) yang bisa diedit, tombol "Check
Update" (mock), perbandingan versionCode, daftar `files[]` dengan status
verifikasi SHA-256 (mock).

### I. Settings
- Pemilih **8 tema** (live).
- Pemilih **6 bahasa** (live).
- **Menu Colours**, **Background Opacity**, **UI Scale**, **Menu Width &
  Length**, **Button Appearance**, **Menu Position**, **Toggle Appearance**,
  **Navigation & Layout**, **Haptics** (toggle).
- **Theme Import / Export** (JSON).
- **Gamepad**: enable, open combo, trigger slots 1–8, block, stick, analog,
  guide.
- **About D4 TRAINER** (info versi aplikasi 3.1, audit, batasan).

## 4. Arsitektur teknis yang diminta

1. Pisahkan jelas:
   - `bridge/types.ts` (interface & tipe),
   - `bridge/MockGameBridge.ts` (state in-memory + simulasi delay + guard
     online),
   - `bridge/AndroidGameBridge.ts` (stub + komentar pemetaan TX 101–106 &
     JNI; tidak boleh mengklaim aktif),
   - `data/menu.ts`, `data/enb.ts`, `data/plugins.ts`, dst.
2. `MenuItem` minimal mengikuti field di bagian 2.5.
3. `GameBridge` minimal:

```ts
export type SessionMode = "online" | "story" | "sandbox";

export interface CommandResult {
  ok: boolean;
  code: number;      // contoh: -3 untuk guard online
  message: string;   // contoh: "Disabled in Online session (SP-only)"
  raw: string;       // mis. "-3|Disabled in Online session (SP-only)"
}

export interface GameBridge {
  getStatus(): Promise<{ connected: boolean; mode: SessionMode; gameVersion: "1.61.1" | "1.73.0" | "unknown" }>;
  exec(command: string, args?: Record<string, unknown>): Promise<CommandResult>;
  setMenuState(open: boolean): Promise<void>;       // TX 106
  setAspect(ratio: number): Promise<void>;          // TX 103
  setTouch(state: unknown): Promise<void>;          // TX 101
  setGamepadConfig(config: unknown): Promise<void>; // TX 105
  onGamepadEvent(cb: (event: unknown) => void): () => void; // TX 104, event 1
}
```

4. State aplikasi (store/context): tema, bahasa, mode sesi, trainerEnabled,
   menu tree + nilai item, riwayat perintah, status bridge.
5. **Persist tema/bahasa/pengaturan** di `localStorage`; sediakan tombol reset.
6. Jangan menambah backend/network sungguhan; semua mock lokal. Tidak ada
   telemetri.

## 5. Arah desain UI/UX

- **Gaya:** dark glass premium, modern, tegas, tidak generik; aksen terkendali
  (tidak semua elemen glowing). Arah brand: **ungu / midnight purple** sebagai
  aksen utama prototipe (tema `Violet Pulse`), namun 8 tema bawaan tetap
  tersedia dan default kode asli (`Midnight Cyan`) juga tersedia.
- **Keterbacaan:** kontras teks memadai, hierarki tipografi jelas, spacing
  konsisten, sudut & bayangan halus, animasi singkat (150–250 ms).
- **Tidak ada tombol mati:** setiap tombol/menu punya aksi nyata di mock atau
  menampilkan alasan nonaktif yang jelas.
- **State lengkap:** loading, sukses, error, kosong, disabled, konfirmasi.
- **Responsif:** launcher portrait-friendly; overlay nyaman di landscape
  (mis. 16:9, 20:9, tablet). Aman dari notch/safe-area.
- **Aksesibilitas:** navigasi keyboard, fokus terlihat, aria-label, ukuran
  target sentuh ≥ 40 px, dukungan reduced-motion.
- **Tanpa aset berhak cipta:** jangan memakai logo, karakter, kendaraan,
  peta, atau aset GTA V / Rockstar. Gunakan ikon vektor generik buatan sendiri
  atau library open-source.

## 6. Batasan & larangan

1. **Jangan** menulis atau menyarankan kode native cheat, hook, memory patch,
   atau bypass anti-cheat; UI hanya memanggil `GameBridge`.
2. **Jangan** mengklaim kompatibilitas universal atau fitur sudah terhubung ke
   game tanpa pengujian nyata.
3. **Jangan** memasukkan aset GTA V, file `.so`, APK, atau data game ke dalam
   proyek UI.
4. **Jangan** hardcode server/URL produksi, token, email, atau secret. Contoh
   konfigurasi harus berupa placeholder yang jelas.
5. **Jangan** mengaktifkan fitur online/multiplayer; guard SP-only wajib
   bekerja di UI dan mock.
6. **Jangan** mengganti nama brand "D4 TRAINER"; jangan mengarang fitur atau
   perintah `ext_*` di luar audit.
7. **Tanpa root/Shizuku** dan tanpa dependensi native.
8. **Jangan** menampilkan data pribadi pengguna.

## 7. Definisi selesai (acceptance criteria)

- [ ] Aplikasi berjalan tanpa error (dev server / file HTML langsung).
- [ ] Semua 7 area layar (Home, Game Settings, Trainer Overlay, Plugins,
      Saves & Sandbox, Updates, Settings) ada dan berfungsi.
- [ ] Onboarding izin overlay & notifikasi tampil dan bisa diselesaikan
      (mock), termasuk state izin belum ada.
- [ ] Menu trainer dirender dari data untuk seluruh tipe item 1–11; navigasi
      submenu, breadcrumb, pencarian, dan detail item bekerja.
- [ ] Mode Online menampilkan dan mengembalikan
      `-3|Disabled in Online session (SP-only)` untuk setiap eksekusi.
- [ ] Item `main_players` tampil paling akhir di root dan nonaktif dengan
      alasan mode SP-only.
- [ ] ENB panel memuat seluruh kelompok slider/toggle/option di bagian 2.7,
      preset, Before/After, import/export JSON, reset.
- [ ] 8 tema dan 6 bahasa dapat diganti live; pilihan tersimpan.
- [ ] MockGameBridge dan stub AndroidGameBridge terpisah; tidak ada klaim
      koneksi nyata.
- [ ] Semua tombol memiliki aksi atau alasan nonaktif; tidak ada tombol mati.
- [ ] Layout responsif (min. lebar 360 px sampai desktop, plus mode landscape
      overlay) dan aksesibel.
- [ ] README proyek berisi cara menjalankan, peta file, dan daftar batasan.

## 8. Format jawaban yang diharapkan

1. Ringkasan keputusan arsitektur & struktur file yang dibuat.
2. Seluruh kode file proyek (siap jalan) atau file yang bisa diunduh.
3. Cara menjalankan dan mengetes.
4. Checklist acceptance criteria dengan status jujur (apa yang sudah/belum).
5. Hal yang belum terverifikasi / butuh data tambahan.

## 9. Sumber data di folder audit (lampirkan semuanya)

Prioritas baca:

1. `README.md` — ringkasan eksekutif & indeks.
2. `04_FITUR_TRAINER.md` — katalog fitur & struktur menu (paling penting).
3. `05_KATALOG_PERINTAH_NATIVE.md` — JNI, binder, 244 perintah `ext_*`.
4. `02_ARSITEKTUR.md` — tiga proses, binder, folder data, Sandbox.
5. `03_ALUR_LAUNCH.md` — urutan peluncuran & argumen CLI nyata.
6. `06_ASET_SERVER_UPDATER.md` — plugin SHV, Sandbox, update/origin.
7. `08_KEAMANAN_RISIKO.md` — izin, risiko, guard SP-only.
8. `01_IDENTITAS_APK.md` — metadata, manifest, permission, komponen.
9. `07_PERBANDINGAN_2.6_VS_3.1.md` — konteks versi (pembanding).
10. Lampiran: `LAMPIRAN_AndroidManifest.xml`, `LAMPIRAN_ext_commands.txt`,
    `LAMPIRAN_JNI_exports.txt`, `LAMPIRAN_inventaris_aset.txt`,
    `LAMPIRAN_daftar_kelas_java.txt`.

## 10. Catatan jujur tentang batasan data

- Audit bersifat statis (dekompilasi APK, `strings`, `readelf`); **tidak ada
  pengujian runtime di perangkat**.
- Isi algoritma di dalam `.so` tidak direkonstruksi; hanya export, string,
  dan pemanggilan dari Java.
- Sebagian nama class/field ter-obfuscate (`a`–`g`, `c/v`, `e/i`, dll.).
- Label/terjemahan lengkap 6 bahasa ada di APK; prompt ini hanya memuat
  daftar kode bahasanya.
- Jika ada detail yang tidak ada di file audit, **jangan mengarang** — tandai
  sebagai asumsi atau minta konfirmasi.

---

# AKHIR PROMPT
