# 08 — Keamanan, Privasi & Risiko

Dokumen ini merangkum izin sensitif, permukaan jaringan, mekanisme hook, dan
risiko yang terlihat dari kode/manifest/strings APK v3.1. Sifatnya teknis,
bukan nasihat hukum.

## 1. Ringkasan cepat

| Area | Temuan | Tingkat risiko |
|---|---|---|
| Distribusi & IP | APK mem-bundle ulang engine GTA V (`libgtav.so` 53 MB, `libgt61.so` 53 MB, dex game `com.thegwchr.fuzzy`) di bawah label `Grand Theft Auto V` dan package `com.d4trainer.gtav`, dengan signature `D4T` | Tinggi (hukum/distribusi) |
| Storage | `MANAGE_EXTERNAL_STORAGE` — akses penuh penyimpanan bersama | Tinggi |
| Overlay | `SYSTEM_ALERT_WINDOW` — menggambar di atas aplikasi lain | Sedang–Tinggi |
| Install APK | `REQUEST_INSTALL_PACKAGES` + `UpdateActivity`/`UpdatePackage` + receiver `InstallResult` | Sedang |
| Foreground service | `FOREGROUND_SERVICE_SPECIAL_USE` (overlay) + `FOREGROUND_SERVICE_DATA_SYNC` (unduhan) | Sedang |
| TLS GWSC | `SELF_SIGNED_CERT=1` + `GwscClient.trustAnything` menerima sertifikat/hostname apa pun | Tinggi |
| Update | `origins.conf` 4 host pihak ketiga; HTTPS tanpa pinning; verifikasi SHA-256 file & `versionCode`/`build` | Sedang |
| Plugin | Memuat `.so` ARM64 (whitelist 5 SHA-256) ke proses game | Sedang–Tinggi |
| Native hook | GOT/vtable hook `fopen`/`open`/`dlopen`, Vulkan hook, early boot hook, `ext_*` 244 perintah | Sedang–Tinggi |
| Guard online | SP-only guard di Java/native; tidak menjamin keamanan akun online | Sedang |
| Data pribadi | Token GWSC disimpan di SharedPreferences; email/token diteruskan ke proses game via env | Sedang |

## 2. Izin Android & dampak

Diambil dari `LAMPIRAN_AndroidManifest.xml` (11 permission):

| Permission | Alasan fungsional | Risiko / catatan |
|---|---|---|
| `MANAGE_EXTERNAL_STORAGE` | Folder game kustom, save, mods, `sandbox_template`, log `mods.log` di `/storage/emulated/0/...` | Aplikasi bisa membaca/menulis hampir semua file pengguna. Tidak ada scoped storage. Diberikan lewat halaman pengaturan khusus (`ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`) |
| `SYSTEM_ALERT_WINDOW` | Overlay menu/HUD/touch (`WindowManager`, `TYPE_APPLICATION_OVERLAY`) | Overlay bisa menutupi UI aplikasi lain (potensi tapjacking); harus diizinkan manual oleh pengguna |
| `REQUEST_INSTALL_PACKAGES` | Update APK via `PackageInstaller` (`UpdatePackage.install`, `InstallResult`) | Instalasi tetap butuh konfirmasi pengguna; tetapi update datang dari host pihak ketiga |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | `TrainerOverlayService` (`subtype="Floating D4 TRAINER overlay for single-player offline Story mode"`) | FGS tipe khusus; distribusi lewat Play Store akan ditinjau ketat |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_DATA_SYNC` | `DownloadService` | Unduhan file game/update |
| `POST_NOTIFICATIONS` | Notifikasi FGS (diminta di `D4TBootstrap.onLauncherResume`) | Wajib API 33+ |
| `WAKE_LOCK` | Menjaga layar/CPU saat game/unduhan | Baterai |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Update, GWSC, release check | Lihat §3 |
| `VIBRATE` | Haptics gamepad/UI | Rendah |

`debuggable=false`, `allowBackup=false`, `extractNativeLibs=false`; hanya
`LauncherActivity` yang `exported=true` (sisanya `false`).

## 3. Jaringan & server pihak ketiga

Host yang tertanam di aset:

- `https://larpconnect.thevakhovske.eu.org/release.json`
- `https://gw-download.dodster.lol/release.json` (`preload-url`, fallback)
- `https://ru-delivery.thevakhovske.eu.org/release.json`
- `https://de-fr-download.thevakhovske.eu.org/release.json`
- `roscaelifer.thevakhovske.eu.org` (GWSC API `https://<host>/gwsc/api...`)
- Tautan publik: `t.me/d4projectv`, `t.me/thegooneralwheelchair`,
  `boosty.to/holoiso`, `facebook.com/share/1DBERxoZa3/`

Temuan:

1. **Update index tidak di-pin.** `Origins`/`ReleaseCheck` hanya mensyaratkan
   HTTPS dan `schema == 1`; tidak ada public-key pinning atau signature pada
   `release.json`. Mitigasi: file diverifikasi SHA-256 dan APK harus signed
   dengan kunci yang sama agar bisa menimpa paket terpasang (`versionCode` /
   `build-stamp` dibandingkan di `AppUpdate.isNewer`). Host tetap bisa
   membatasi/mengarahkan unduhan.
2. **GWSC menerima sertifikat apa pun.** `gwsc.properties` menyetel
   `SELF_SIGNED_CERT=1`; `GwscClient.trustAnything` menginstal
   `SSLSocketFactory` yang mempercayai semua sertifikat dan `HostnameVerifier`
   yang selalu `true`. Artinya trafik GWSC (termasuk header
   `Authorization: Bearer <token>`) rentan disadap/diubah oleh pihak di jalur
   jaringan (Wi-Fi publik, MITM).
3. **Token disimpan di SharedPreferences launcher** (`token`) tanpa enkripsi
   khusus terlihat di kode (`fromLauncherPrefs` → `setToken`), lalu
   `gwscLaunchToken`/`gwscLaunchEmail` diteruskan ke proses `:game` lewat env
   `GTAV_LAUNCH_TOKEN` / `GTAV_LAUNCH_EMAIL`.
4. **Tidak ditemukan SDK iklan/analytics pihak ketiga** di daftar kelas (hanya
   kode sendiri + Android framework + `org.json`). Aktivitas jaringan berasal
   dari kode internal (`Origins`, `GwscClient`, `DepotDownloader`,
   `SocialWatcher`).

## 4. Overlay, aksesibilitas & isolasi proses

- `TrainerOverlayService` berjalan di proses terpisah `:trainer` dan memakai
  `WindowManager` dengan tipe `TYPE_APPLICATION_OVERLAY` (2038), flag `264`,
  format `-3`; menerima binder dari `:game` lewat `REGISTER_GAME_SESSION`.
- Semua aksi berjalan lewat binder `com.d4trainer.IGameSession`; validasi
  online ada di `a.h` dan `D4ExtBridge`, tetapi proses overlay dan game berada
  di UID yang sama sehingga batas keamanan utama adalah kode aplikasi itu
  sendiri, bukan sandbox Android antar-UID.
- `GameSessionBridge.onGameCreate` mewajibkan `SYSTEM_ALERT_WINDOW`; bila
  tidak ada, overlay dilewati (`:game overlay skipped`). Tidak ada eskalasi
  otomatis; pengguna memberi izin manual.

## 5. Native hook & mod

- Sebelum `super.onCreate`, `GTAVNativeActivity` memuat `libgt61.so`/`libgtav.so`
  + `libd4ext.so` lalu memanggil `nativeInstallEarlyBootHooks` dan
  `nativeInstallModsRedirect`. String `libd4ext.so` menunjukkan hook
  GOT/vtable (`fopen`, `open`, `dlopen`) dan log
  `[D4Ext-OpenIV] REDIRECT: %s -> %s`; ada juga hook Vulkan
  (`vkCreateGraphicsPipelines`, swapchain, `Vk11`), hook
  `audRadioAudioEntity::PreUpdateService`, dan Nitro light/Ptfx hook.
- Hook redirect membaca folder `mods/` pengguna. Log native menyebut
  penolakan file mod korup/terpotong (`OpenIV SKIPPED invalid/truncated mod
  RPF`), batas `mods.log` 64 KB, dan `openiv.disabled` sebagai kill-switch.
  Walau ada validasi, mod RPF tetap input tidak tepercaya yang diproses di
  proses game.
- `libd4trainer*.so` mengeksekusi perintah global (wanted, teleport, weapon,
  dll) dalam memori game; tidak ada batas privilege tambahan.

## 6. Plugin SHV (`D4Plugins`)

- Hanya menerima ZIP berisi `.so` ELF64 ARM64; SHA-256 tiap file dihitung dan
  nama file disimpan sebagai `<sha256>.so`. Lima plugin dikenal dengan
  SHA-256 hardcoded (`STT`): `mapreveal_shv.so`, `DynamicTrafficColors.so`,
  `KillCamera.so`, `GameplayFixesV.so`, `Tetikciler.so`. Plugin di luar
  daftar/tipe ditolak (`Select a compatible plugin ZIP package.`).
- Batas ukuran cukup ketat (ZIP 16 MiB, ekspansi 32 MiB, 64 entri, `.so`
  8 MiB, 16 terpasang, 4 aktif) untuk mengurangi risiko zip-bomb/memory abuse.
- Tetap merupakan pemuatan kode native (`dlopen`) ke dalam proses `:game`
  melalui `libd4ext.attach`; hanya plugin ber-hash yang dikenal yang bisa
  dimuat, sehingga risiko bergantung pada integritas 5 biner tersebut dan
  aset `horizon/stt/`.

## 7. Guard online "SP-only"

- Balasan standar `-3|Disabled in Online session (SP-only)` muncul di
  `D4ExtBridge`, `a.h`, dan string native `libd4trainer`/`libd4bodyguard`
  (`Blocked in Online session` / `Disabled in Online session`).
- Sumber status online: argumen launch (`GameSessionBridge`), penanda di
  `GTAV_EXTRA_ARGS`/`SandboxModeManager.hasOnlineArgMarker`, dan
  `nativeInOnlineSession()` di engine.
- Ini adalah kontrol aplikasi (best-effort), bukan jaminan bahwa sesi online
  GTA V aman dari deteksi/ban. Pemakaian trainer di mode online berisiko
  melanggar ToS game.

## 8. Privasi & penyimpanan

- Lokasi data: `Android/data/com.d4trainer.gtav/files` (external files),
  `game/`, `userdata/`, `sandbox_userdata/`, `sandbox_template/`, plugin
  `<sha256>.so`, `mods.log`, `d4t_trainer_enabled.txt`,
  `d4t_data_version.state`, `d4t_ver_override.txt`, `d4t_lang.txt`,
  `d4t_mod_pool_limit.txt`, `spooner_placements.json`.
- Folder game kustom disimpan di SharedPreferences `game-location`.
- `SaveImport` / `GameImport` / `SandboxModeManager` menyalin file save dan
  file game; operasi reset sandbox dibatasi ke `sandbox_userdata` dan tidak
  menyentuh save Story (klaim kode + validasi header 264 byte).
- Tidak ada indikasi koleksi kontak/lokasi/mikrofon/kamera di manifest.

## 9. Risiko lain yang perlu diketahui pengguna

1. **APK hasil repack**: berisi engine game dan aset Rockstar/Take-Two;
   mendistribusikan ulang APK ini berisiko hukum. Untuk penggunaan pribadi
   pun, ini bukan rilis resmi penerbit.
2. **Signature kustom `META-INF/D4T.*`**: update resmi dari pihak lain tidak
   akan bisa menimpa; update hanya dari host di `origins.conf` yang memiliki
   kunci tanda tangan yang sama.
3. **Crash**: masing-masing `libgtav.so`/`libgt61.so` ±53 MB, `minSdk 30`,
   target 36; `isGame=true` dan tidak ada `debuggable`. `CrashLogStorage` /
   `nativeCrashRelay` mengumpulkan log crash di perangkat — periksa isi
   sebelum membagikannya.
4. **Kebijakan Play Store**: FGS `specialUse` untuk overlay, `MANAGE_EXTERNAL_STORAGE`,
   dan `REQUEST_INSTALL_PACKAGES` hampir pasti tidak lolos kebijakan Play untuk
   distribusi umum; APK ini ditujukan untuk sideload.
5. **Fitur "Players"** di menu tampil tetapi dinonaktifkan untuk mode offline
   SP-only; jangan menganggapnya fitur multiplayer yang didukung.

## 10. Rekomendasi mitigasi (jika memakai/menguji)

- Jalankan di perangkat uji/akun sekunder tanpa data pribadi; beri
  `MANAGE_EXTERNAL_STORAGE` hanya bila benar-benar perlu dan batasi folder
  game di lokasi terpisah.
- Jangan masuk akun GWSC/Google/email utama di perangkat yang sama dengan
  aplikasi ini; anggap token GWSC dapat terekspos.
- Verifikasi SHA-256 APK sebelum memasang
  (`39b5ae82252bb33f92c1cf13dae3ddcefa60f447cfb13e5a8a96f9a20d604d4b`).
- Blokir/kurangi pemakaian saat terhubung ke jaringan tidak tepercaya bila
  login GWSC aktif.
- Jangan pakai di sesi GTA Online.
- Hapus izin `MANAGE_EXTERNAL_STORAGE` dan `SYSTEM_ALERT_WINDOW` setelah
  selesai menguji, atau cabut aksesnya lewat pengaturan Android.
