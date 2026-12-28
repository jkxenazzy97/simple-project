# Audit D4 Trainer 3.1 — `com.d4trainer.gtav`

Dokumentasi teknis hasil pembongkaran APK **D4 Trainer 3.1** (label aplikasi
`Grand Theft Auto V`, package `com.d4trainer.gtav`). Semua isi disusun dari
bukti nyata pada APK dan hasil dekompilasinya. Tidak ada file di folder
`/storage/emulated/0/Download/` yang diubah.

## Sumber & metode

| Item | Keterangan |
|---|---|
| APK | `/storage/emulated/0/Download/d4trainer_3.1 (SFILE.MOBI).apk` |
| Ukuran / mtime APK | 130.652.151 byte · 2026-12-25 20:27 WIB |
| SHA-256 APK | `39b5ae82252bb33f92c1cf13dae3ddcefa60f447cfb13e5a8a96f9a20d604d4b` |
| Folder ekstrak (tidak diubah) | `/storage/emulated/0/Download/d4trainer_3.1/` (166 MB) |
| Manifest & resource | `apktool d -f -s` → `~/work/d4/smali/` |
| Source Java | `jadx -d ~/work/d4/src --no-res --show-bad-code` (257 file, 163.418 baris, 8 error non-fatal) |
| Native | `readelf -Ws/-d`, `strings` pada 13 file `.so` arm64-v8a |
| Pembanding | Audit v2.6 di `/storage/emulated/0/knvj project/` (hanya referensi, bukan sumber utama) |

## Ringkasan eksekutif

1. **D4 Trainer 3.1 adalah APK GTA V Android yang di-repack.** Package
   `com.d4trainer.gtav`, label `Grand Theft Auto V`, versi `3.1` (versionCode
   `42`), tanpa root/Shizuku. Trainer disisipkan di dalam APK yang sama,
   bukan APK terpisah.
2. **Tiga proses Android:**
   - proses utama `com.d4trainer.gtav` — launcher/UI, pengaturan grafis, update;
   - proses `:game` — engine game GTA V di-host sendiri (`NativeActivity`
     dengan `libgtav.so` / `libgt61.so`) dan disuntik hook native **sebelum**
     `super.onCreate` / engine mulai;
   - proses `:trainer` — `TrainerOverlayService` (Foreground Service
     `specialUse`) yang menampilkan menu overlay mengambang via
     `SYSTEM_ALERT_WINDOW`.
3. **Alur inti:** Launcher menyusun argumen CLI (`commandline.txt` + flag
   grafis/resolusi/FPS) → deteksi versi data game (1.61.1 atau 1.73.0) →
   `GTAVNativeActivity.onCreate` menyetel env, memuat library engine, lalu
   `D4ExtBridge.installEarlyOpenIVModsHook` memuat `libd4ext.so` dan memasang
   hook mods/redirect + early boot hooks → baru `super.onCreate` memanggil
   engine → setelah itu overlay `:trainer` terhubung lewat binder
   `com.d4trainer.IGameSession`.
4. **Versi data game (koreksi penting dari pembacaan kode 3.1):**
   - **1.61.1 (kode 1)** → activity `GTAVNativeActivity161` → `libgt61.so` →
     trainer `libd4trainer161.so`, bodyguard `libd4bodyguard161.so`;
   - **1.73.0 (kode 2)** → activity `GTAVNativeActivity` → `libgtav.so` →
     trainer `libd4trainer.so`, bodyguard `libd4bodyguard.so`.
   (Kebalikan dari asumsi lama yang menganggap `gtav` = 1.61.1; sumber:
   `GameVersionDetector.getEngineLibName()`, `getTrainerLibName()`,
   `buildGameLaunchIntent()`, `initForGameProcess()`, dan `lib_name` di
   manifest.)
5. **Mesin perintah native:** `libd4ext.so` mengekspor 17 fungsi JNI dan
   berisi **244 string perintah `ext_*`** (kendaraan, LSC/tuning, pemain,
   senjata, dunia, cuaca, waktu, teleport, Spooner, ENB, wardrobe, garage,
   scene, IPL, freecam/noclip, dll). `libd4trainer.so` (8 JNI) dan
   `libd4bodyguard.so` (4 JNI) menangani eksekusi trainer/bodyguard di proses
   `:game`.
6. **Menu & fitur:** menu overlay Java di `:trainer` (model menu `e.i`,
   `D4TMenuRegistrar` 4.280 baris, `HorizonMenu` 6.483 baris) dengan kategori
   utama Player, Vehicle, Teleport, Weapon, Weather, Time, Object Spooner,
   Misc, Settings, plus World Options, ENB / Advanced Visuals, Bodyguard,
   Wardrobe, Spawner add-on, HUD, Gamepad. Enam bahasa: English, Bahasa
   Indonesia, Español, Português (Brasil), 简体中文, Tiếng Việt.
7. **Sistem plugin SHV ARM64 (`D4Plugins`)**: plugin `.so` dipilih dari ZIP,
   diverifikasi SHA-256/ELF64 ARM64, dipasang lewat `libd4ext` (`attach`),
   maksimal 16 plugin terpasang / 4 aktif; 5 plugin dikenal:
   `mapreveal_shv.so`, `DynamicTrafficColors.so`, `KillCamera.so`,
   `GameplayFixesV.so`, `Tetikciler.so`.
8. **Server/updater:** `origins.conf` memuat 4 origin `release.json` HTTPS,
   `preload-url` cadangan `https://gw-download.dodster.lol/release.json`,
   `gwsc.properties` dengan host `roscaelifer.thevakhovske.eu.org` dan
   `SELF_SIGNED_CERT=1`. Launcher punya `UpdateActivity`,
   `DownloadService`, `ReleaseCheck`, `AppUpdate`.
9. **Guard online:** perintah trainer ditolak saat sesi online dengan balasan
   `-3|Disabled in Online session (SP-only)`; menu `Players` dinonaktifkan
   untuk mode single-player offline.

## Isi folder

Folder ini **datar** — seluruh file (dokumen, lampiran, dan pesan Google AI
Studio) berada langsung di root folder, tanpa subfolder.

| File | Isi |
|---|---|
| `README.md` | Dokumen ini — ringkasan eksekutif & indeks |
| `01_IDENTITAS_APK.md` | Metadata, manifest, permission, komponen, daftar `.so`, dex, aset |
| `02_ARSITEKTUR.md` | Tiga proses, pembagian kelas, layer native, binder, folder data, hook mods |
| `03_ALUR_LAUNCH.md` | Urutan peluncuran langkah-demi-langkah beserta nama method |
| `04_FITUR_TRAINER.md` | Katalog fitur per kategori menu + item kunci |
| `05_KATALOG_PERINTAH_NATIVE.md` | JNI export, transaksi binder, 244 perintah `ext_*` |
| `06_ASET_SERVER_UPDATER.md` | Aset, origin/update, plugin SHV, mode sandbox |
| `07_PERBANDINGAN_2.6_VS_3.1.md` | Perbandingan dengan audit v2.6 |
| `08_KEAMANAN_RISIKO.md` | Catatan keamanan, izin sensitif, risiko |
| `LAMPIRAN_AndroidManifest.xml` | Manifest v3.1 terdekode penuh |
| `LAMPIRAN_ext_commands.txt` | Daftar lengkap 244 perintah `ext_*` |
| `LAMPIRAN_JNI_exports.txt` | Daftar `.so`, ukuran, SHA-256, JNI export, DT_NEEDED |
| `LAMPIRAN_inventaris_aset.txt` | Ringkasan isi folder aset |
| `LAMPIRAN_daftar_kelas_java.txt` | Daftar 257 kelas Java hasil dekompilasi |
| `PESAN_GOOGLE_AI_STUDIO.md` | Prompt siap-paste untuk Google AI Studio: membangun aplikasi + UI D4 Trainer 3.1 (data model menu, GameBridge mock, layar, desain, acceptance criteria) |

## Cara reproduksi bukti

```bash
# 1) Manifest + resource + dex mentah + lib
apktool d -f -s -o ~/work/d4/smali "/storage/emulated/0/Download/d4trainer_3.1 (SFILE.MOBI).apk"

# 2) Source Java
jadx -d ~/work/d4/src --no-res --show-bad-code "/storage/emulated/0/Download/d4trainer_3.1 (SFILE.MOBI).apk"

# 3) Daftar perintah native ext_*
strings -n 3 ~/work/d4/smali/lib/arm64-v8a/libd4ext.so \
  | grep -E '^ext_[a-z0-9_]+$' | sort -u

# 4) Ekspor JNI
readelf -Ws ~/work/d4/smali/lib/arm64-v8a/libd4ext.so | grep -oE 'Java_[A-Za-z0-9_]+' | sort -u
```

## Batasan

- Dokumentasi ini hasil analisis statis (dekompilasi + strings + readelf);
  **tidak ada pengujian runtime di perangkat**.
- Source Java berasal dari jadx (`--show-bad-code`), ada 8 error non-fatal dan
  sebagian nama class/variabel ter-obfuscate (`a`–`g`, `c/v`, `e/i`, dst.).
- Isi algoritma internal native (di dalam `.so`) tidak direkonstruksi; hanya
  export, string, dan pemanggilan dari Java.
- Untuk v2.6, pembanding hanya dokumen audit lama, bukan dekompilasi ulang.
