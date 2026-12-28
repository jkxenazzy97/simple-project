# Permohonan: Update Mod Manager Launcher berdasarkan KNVJ Mod Installer V4.0

## Tujuan
Tingkatkan Mod Manager di project launcher simple saya agar punya fitur KNVJ Mod Installer. Fitur launcher lain jangan diubah.

## Penting: ini untuk LAUNCHER, bukan trainer
Semua perubahan hanya di bagian Mod Manager pada launcher. Jangan sentuh trainer.

## Aturan gabung
- Fitur sudah ada dan berjalan baik: **biarkan**.
- Fitur sudah ada tapi kalah lengkap atau bermasalah: **update** memakai acuan KNVJ, tanpa membuat menu ganda.
- Fitur belum ada: **tambahkan**.
- Fitur launcher yang tidak ada di KNVJ: **jangan dihapus**.
- Sesuaikan dengan struktur, bahasa, dan penyimpanan data launcher; jangan tempel mentah. Data mod dan pengaturan lama tetap terbaca.

## Kerjakan bertahap
1. Baca seluruh Mod Manager launcher. SEBELUM menulis kode, buat tabel perbandingan: fitur KNVJ | kondisi di launcher | Biarkan/Update/Tambah | file yang diubah. Periksa semua action di tabel tahap di bawah, lalu tunggu persetujuan saya.
2. Kerjakan per tahap. Proyek ini besar, jadi satu tahap per balasan, dan tiap tahap harus lolos build tanpa error.
3. Kirim kode LENGKAP untuk file yang diubah. Dilarang "...", TODO, fungsi kosong, atau sukses palsu/simulasi.
4. Akhiri tiap tahap dengan checklist: selesai, belum, cara tes, dan bukti fitur lama masih jalan.

## UI: iOS 27 Full Liquid Glass (wajib dipertahankan)
- Pakai komponen, warna, font, dan navigasi launcher yang sudah ada. Jangan ganti tema, jangan salin tampilan WebView KNVJ.
- Semua layar, kartu, tombol, dialog, bottom sheet, progress, dan notifikasi baru juga Liquid Glass: transparan, blur latar, pantulan tepi halus, sudut membulat, animasi pegas.
- Teks tetap terbaca (kontras cukup), mode terang/gelap ikut launcher.
- Sediakan fallback untuk HP yang tidak kuat blur.

## Arsitektur acuan (KNVJ)
- Android (package `com.aistudio.knvjmod.xkqmrp`), UI WebView `assets/index.html`.
- `knvj-handlers.js` memanggil `AndroidBridge.exec(action, json)`; native mengembalikan `{ok, code, message, data, progress}`.
- Jembatan lain: `pickFile`, `requestAppStoragePermission`, `getAppStorageState`, `vibrate`, `openLink`.
- Target: GTA V Android `com.thegwchr.fuzzy`, baseline 1.6.1.

## Tahap dan action native
| Tahap | Fitur | Action |
|---|---|---|
| 1. Dasar | Izin penyimpanan, pilih sumber, staging, target update.rpf | request_storage, storage_status, stage_source, rpf_target |
| 2. Keamanan | Backup, restore, verifikasi | load_backup_list, restore_backup, verify_integrity |
| 3. Kendaraan | Cek target, pasang add-on/replace, scan, hapus | check_car_target, install_car, scan_car_catalog, scan_vehicles, delete_mod |
| 4. Perawatan | Status DLC, bersihkan dlclist, cek konflik, crash | check_dlc_status, cleanup_dlclist, health_scan, check_crash_triggers, analyze_crash_log |
| 5. Konten | Livery, suara mesin, radio | install_livery, check_sound_mapping, install_dlc_sound, apply_radio |
| 6. Lanjutan | Handling, turbo, YFT, preview 3D, grafis/extra, trainer | apply_handling, scan_turbo, turbo_status, install_turbo_kit, check_yft, convert_yft, inspect_vehicle, vehicle_preview, set_extra_option, apply_extra, restore_extra, sync_trainer_spawn |
| 7. Pengaturan | Bahasa ID/EN, efek kaca | set_language, set_glass_enabled |

## Alur pasang mod
Pilih paket (ZIP/7Z/OIV/RPF atau folder berisi dlc.rpf) -> validasi URI -> staging -> analisis isi dan rencana pasang -> tampilkan ke user -> backup -> tulis -> daftarkan `dlcpacks:/nama/` di dlclist.xml -> verifikasi -> catat riwayat. Gagal di langkah mana pun: rollback.

Lokasi yang dipakai: `mods/update/update.rpf`, `mods/update/android/dlcpacks` (varian `update/...` bila layout game begitu). Deteksi layout, jangan diasumsikan.

## Aturan keamanan
- Backup wajib sebelum replace; simpan SHA-256 sebelum dan sesudah.
- Folder `Archives` dan `obb/` dilindungi.
- Hapus dan restore perlu konfirmasi.
- Cegah path traversal saat ekstrak arsip.
- Game tidak dijalankan otomatis.

## Selesai jika
Semua baris tabel perbandingan sudah beres, fitur lama tetap jalan, UI tetap Liquid Glass, dan pasang, hapus, dan restore satu mod kendaraan berhasil di HP asli, dan game tetap bisa dibuka sesudahnya.

## Lampiran
`knvj-handlers.js` = kontrak UI. Bagian `runSimulatedTask` hanya pratinjau, jangan ditiru sebagai hasil nyata. Jika butuh engine RPF/installer native, minta source KNVJ ke saya; jangan menebak.
