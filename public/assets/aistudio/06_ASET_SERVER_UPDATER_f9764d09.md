# 06 — Aset, Server, Updater, Plugin SHV, Mode Sandbox

## 1. Aset APK (`assets/`)

| Path | Isi | Diperiksa oleh |
|---|---|---|
| `achievements/` (155 file, 501 KB) | `achievements.json` + gambar `ACHxx.jpg` / `_gray.jpg` | `Achievements`, `AchievementsPage`, `SocialWatcher` |
| `horizon/` (205 file, 6,0 MB) | `art_*.png`, `car_*`, `class_*`, folder `stt/` | UI launcher/menu "Horizon" (`HorizonHome`, `HorizonMenu`, `D4Plugins` untuk aset plugin `horizon/stt/<id>`) |
| `hud/` (2 file, 244 KB) | `chalet.otf`, `font.bin` | font/ikon HUD |
| `launcher/` (13 file, 3,3 MB) | background/cover; varian `online/` dan `sandbox/` | `LauncherActivity`, `SandboxModeManager` |
| `touch/` (84 file, 42 MB) | ikon kontrol + `atlas.bin` | `TouchAtlas`, `TouchOverlay`, `HorizonSettings.startTouch` |
| `ui/` (4 file, 3,5 MB) | `select_choose*.wav`, `snd0_bgm.mp3` | `UiSounds`, `LauncherMusic` |
| `sandbox_save/SGTA50000` (568 KB) | save template 100% | `SandboxModeManager` |
| `pipeline-seed.list` (2.080.524 byte) | biner; 16 byte pertama `47 56 50 4c 00 03 00 00 95 0a 00 00 74 e0 69 54` → ASCII `GVPL` + `\0\x03\0\0…` | string `pipeline-seed.list` ada di `libgtav.so`/`libgt61.so` (log `[app] pipeline cache: %s`); dipakai engine sebagai seed cache pipeline shader |
| `origins.conf` (854 byte) | 4 URL `release.json` HTTPS | `Origins.candidates` |
| `preload-url` (45 byte) | `https://gw-download.dodster.lol/release.json` | `Origins.candidates` (kandidat + fallback) |
| `gwsc.properties` (156 byte) | `SERVER_NAME=Gooneral Wheelchair Social Club`, `SERVER_HOST=roscaelifer.thevakhovske.eu.org`, `WEB_URL=https://roscaelifer.thevakhovske.eu.org/`, `SELF_SIGNED_CERT=1` | `GwscClient` |
| `build-stamp` (11 byte) | `1797820442` = 2026-12-21 09:34:02 WIB | `AppUpdate.buildStamp` |

Rincian per file: `LAMPIRAN_inventaris_aset.txt`.

## 2. Sistem origin & update (`Origins`, `ReleaseCheck`, `UpdateActivity`)

### 2.1 `origins.conf` (isi persis)

```text
# Release origins for the game app and the preload APK: one release index URL per line.
# Packaged as assets/origins.conf (scripts/android-linux.sh, scripts/package-preload.sh).
#
# The app tries every origin at once when it checks or downloads: an origin must serve a
# schema 1 release.json, then the first megabyte of its largest game file is timed, and the
# fastest wins (held for ten minutes). An origin's files are fetched from its own host, so
# each line needs a complete copy of the release next to its index.
#
# The APK's preload-url is always a candidate too, and the fallback if nothing answers.
#
# https only. '#' starts a comment.

https://larpconnect.thevakhovske.eu.org/release.json
https://gw-download.dodster.lol/release.json
https://ru-delivery.thevakhovske.eu.org/release.json
https://de-fr-download.thevakhovske.eu.org/release.json
```

Aturan `Origins`:

- Hanya URL `https://` yang diterima; `#` memulai komentar.
- Kandidat = semua baris `origins.conf` + baris pertama `preload-url`.
- Saat cek/unduh: semua origin dicoba bersamaan; origin harus menyajikan
  `release.json` dengan `schema == 1`; lalu 2 MB pertama (`SAMPLE_BYTES =
  2097152`, `SAMPLE_MS = 4000`) dari file game terbesar diukur kecepatannya;
  yang tercepat dipilih dan dipegang 10 menit (`KEEP_MS = 600000`).
- File dari origin diambil dari host origin itu sendiri (`new URL(indexUrl, file.url)`).
- Timeout koneksi/baca 6.000 ms (`TIMEOUT_MS = 6000`), redirect HTTPS tidak
  diikuti (`setInstanceFollowRedirects(false)`), batas index 2 MB.

### 2.2 Skema `release.json` (schema 1)

Field yang dibaca kode:

| Field | Tipe | Dipakai oleh |
|---|---|---|
| `schema` | int, wajib `1` | `Origins`, `ReleaseCheck`, `DepotState`, `UpdateActivity` |
| `gameApp` | string URL release APK game | `ReleaseCheck` (`strTrim.equals(apk.url)`), `UpdateActivity` |
| `apk` | objek `{url, versionCode, build, sha256?}` | `AppUpdate.isNewer`: `versionCode` lebih besar, atau sama & `build` > `build-stamp`; `UpdateActivity.downloadGameApp` memverifikasi sha256 & ukuran |
| `files[]` | array `{path, bytes, sha256, url}` | `DepotState.validate`, `DepotDownloader`, `GameImport` |

Aturan validasi (`DepotState.validate`): `schema == 1`, `path` dikenal, `bytes
>= 0`, `sha256` cocok regex `[0-9a-f]{64}`. Index di-cache di
`depot-index.json` (batas 2 MB).

### 2.3 Alur update aplikasi

1. `ReleaseCheck.check(context)` → online? ambil `release.json` dari
   `Origins.indexUrl` + `?check=<timestamp>`. Kode hasil: `0` NONE, `1` APP,
   `2` FILES.
2. `UpdateActivity` menampilkan tombol unduh; `downloadDepot` mengunduh
   `files[]` via `DepotDownloader` (chunked `.fuzzy-part` / `.fuzzy-chunks`,
   verifikasi SHA-256 per file, `verified.known(...)`), lalu
   `GameImport.fromZip` / `fromFolder`.
3. Bila `apk` lebih baru (`AppUpdate.isNewer`) → `downloadGameApp(gameApp,
   fuzzy-update.apk)` + verifikasi SHA-256/ukuran → `UpdatePackage.install`
   (PackageInstaller session + `PendingIntent` ke receiver `InstallResult`)
   dengan cek `versionCode` APK.
4. `DownloadService` (proses utama, FGS `dataSync`) menampilkan notifikasi
   progres unduhan; `WAKE_LOCK` + WiFi lock.
5. Pengecualian: bila package berakhiran `.bank`, update APK dilewati.

## 3. GWSC — Gooneral Wheelchair Social Club

`assets/gwsc.properties`:

```properties
SERVER_NAME=Gooneral Wheelchair Social Club
SERVER_HOST=roscaelifer.thevakhovske.eu.org
WEB_URL=https://roscaelifer.thevakhovske.eu.org/
SELF_SIGNED_CERT=1
```

- `GwscClient` memanggil endpoint `https://<SERVER_HOST>/gwsc/api<path>`
  dengan metode HTTP, header `Authorization: Bearer <token>` (token dari
  SharedPreferences launcher), body JSON opsional.
- Bila `selfSigned == true`, `GwscClient.trustAnything(HttpsURLConnection)`
  memasang `SSLSocketFactory` yang menerima semua sertifikat dan
  `HostnameVerifier` yang selalu `true`.
- Login/akun terkait launcher (`gwscLaunchToken`, `gwscLaunchEmail` diteruskan
  ke `:game` lewat env `GTAV_LAUNCH_TOKEN` / `GTAV_LAUNCH_EMAIL`).
- Tautan publik di source: `https://t.me/d4projectv`,
  `https://t.me/thegooneralwheelchair`, `https://boosty.to/holoiso`,
  `https://www.facebook.com/share/1DBERxoZa3/`; placeholder
  `https://horizon.invalid/`.

## 4. Plugin SHV ARM64 (`D4Plugins`)

`com.thegwchr.fuzzy.D4Plugins` (sekitar 1.000+ baris):

| Aturan | Nilai |
|---|---|
| Penanda | `ABI = "D4 SHV v1 · ARM64"`, `TAG = "D4SHV-ARM64-V1\n"` |
| Ukuran `.so` maksimum | 8 MiB (`MAX = 8388608`) |
| ZIP maksimum | 16 MiB (`ZIP exceeds 16 MiB`) |
| Ekspansi ZIP maksimum | 32 MiB (`Expanded plugins exceed 32 MiB`) |
| Jumlah entri ZIP maksimum | 64 |
| Ukuran entri | min 1 KiB, maks 8 MiB |
| Path asing ditolak | `armeabi`, `armeabi-v7a`, `x86`, `x86_64`, `mips`, `mips64`, `riscv64`, `__MACOSX` |
| Format | ELF64 ARM64 (cek `e_machine = AArch64`, byte 16–20) |
| Penyimpanan | `<sha256>.so` (nama = hash 64 hex), `entry()` memvalidasi nama `[0-9a-f]{64}` |
| Batas terpasang | 16 plugin (`16 plugins max`) |
| Batas aktif | 4 plugin (`4 active plugins max`) |
| Pemilih file | `PICK = 27977` (SAF document picker) |
| Native | `libd4ext` `attach(String path, int kind, String extra)` & `state(int)` |

Lima plugin yang dikenal (`TITLES` + SHA-256 `STT`):

| # | File | SHA-256 | Keterangan |
|---:|---|---|---|
| 1 | `mapreveal_shv.so` | `6cdf82d295caf91c031ed58d992dad295ec4a3bf4a159ecbe7042bc515cd82db` | kind 1 |
| 2 | `DynamicTrafficColors.so` | `7023e694bb48637f8e665c0d82b5a65fe8060565059fda545e613699b9f36503` | kind 2 |
| 3 | `KillCamera.so` | `0ea747677bbc6512e1d4a33e5043b2316c9a16199a7487b022c95341a612537d` | kind 3 — memuat `libd4pedabi.so` |
| 4 | `GameplayFixesV.so` | `13e521cbb2c859ede441335b798e32fe2f149c761faead7458144e46ccd60857` | kind 4 |
| 5 | `Tetikciler.so` | `ed552538118501710301b30b256baff1252094807a73a09bffd72f899da535ba` | kind 5 — punya `Tetikciler.ini` (pengaturan, nilai 1–4, `en_cok_ara` maks 75) |

Detail lain:

- `kind(String)` memetakan nama/hash ke jenis plugin; `TITLES` dipakai untuk
  label. Plugin yang tidak dikenal SHA-256-nya ditolak dengan pesan
  `Select a compatible plugin ZIP package.` / `Select an Android ARM64 .so file.`
- `start(Activity)` dijalankan sekali (`static boolean started`, thread
  `"D4Plugins"`), dipanggil dari `GTAVNativeActivity` setelah native siap.
- Aset pendukung plugin bisa diambil dari `assets/horizon/stt/<id>`.
- `libd4ext.so` menyediakan simbol `plugin_init`, `plugin_tick`,
  `plugin_status` serta string `libd4pedabi.so`.

## 5. Mode Sandbox (`SandboxModeManager`)

| Konstanta | Nilai |
|---|---|
| Extra Intent | `d4tSandboxMode` (`EXTRA_SANDBOX_MODE`) |
| Mode | `MODE_ONLINE = 0`, `MODE_STORY = 1`, `MODE_SANDBOX = 2` |
| Pref mode launcher | `launcher_mode` |
| Folder userdata sandbox | `sandbox_userdata` |
| Template aset | `sandbox_save` (berisi `SGTA50000`) |
| Folder template eksternal | `sandbox_template` |
| Subtitle | `Grand Theft Auto V • Sandbox 100%` |
| Tombol reset | `Reset Sandbox` — `Reset Sandbox save back to the original 100% template. Does not affect Story saves.` |

Cara kerja:

- Saat inisialisasi (`ensureInitializedAsync`, thread `d4t-sandbox-init`),
  template `assets/sandbox_save/*` disalin atomik (`.sandbox.tmp`) ke
  `getExternalFilesDir("sandbox_template")`; save sandbox disalin ke
  `sandbox_userdata`.
- `resolveUserDirForGame(context, intent)` memilih `sandbox_userdata` untuk
  mode Sandbox atau `userdata` untuk Story → diteruskan ke env
  `GTAV_USER_DIR` sehingga save Story dan Sandbox terpisah.
- Reset (`d4t-sandbox-reset`) menyalin ulang template ke sandbox; tidak
  menyentuh save Story; validasi save memakai header minimal 264 byte
  (`MIN_SAVE_HEADER_BYTES`) dan `isValidGta5SaveHeaderBytes`.
- Konfigurasi non-save dengan aman disalin bila belum ada
  (`copyNonSaveConfigsIfMissing`); deteksi mode Online lewat penanda argumen
  (`hasOnlineArgMarker`) dan env `GTAV_EXTRA_ARGS`.
- Launcher menampilkan tab `sandbox/` dan aset `launcher/sandbox/`.

## 6. Import data game lokal & depot

- `LocalGameData`, `GameImport.fromZip` / `GameImport.fromFolder` memvalidasi
  file depot terhadap `files[]` (`path`, `bytes`, `sha256`) sebelum menyalin ke
  folder game — memungkinkan impor data game dari arsip/folder lokal.
- `DepotState.ready(context)` mengecek `depot-index.json` + keberadaan file
  terverifikasi (`verified.known`).
- `DepotDownloader` mengunduh per chunk dengan file sementara
  `<nama>.<sha256>.fuzzy-part` / `.fuzzy-chunks`, lalu verifikasi SHA-256.

## 7. Catatan keamanan terkait server/updater

- Semua origin memakai HTTPS, tetapi `gwsc.properties` mengaktifkan
  `SELF_SIGNED_CERT=1` dan `GwscClient.trustAnything` menerima sertifikat apa
  pun (rentan MITM untuk trafik GWSC). Lihat `08_KEAMANAN_RISIKO.md`.
- Host `*.thevakhovske.eu.org` dan `gw-download.dodster.lol` adalah pihak
  ketiga di luar `d4trainer`; APK tidak membawa public key pinning untuk
  `release.json`/APK update (hanya HTTPS default).
- `UpdatePackage` tetap memakai PackageInstaller Android dan pengecekan
  `versionCode`, bukan install silent.
