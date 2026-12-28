# Lanjutan: ubah Mod Manager dari MOCK menjadi fungsi nyata (launcher)

Acuan: MODMANAGER_untuk_AI_Studio.md. Kondisi project sekarang:
- `SimpleViewModel` memakai `MockGameBridge`; `AndroidGameBridgeStub` belum berfungsi.
- `ModsManagerTab` (LauncherPages.kt): impor mod, radio, suara mesin, cek konflik, riwayat hanya toast/teks tetap.
- `simulateInstallPlugin` hanya mengubah status di memori.
- AndroidManifest belum meminta izin akses penyimpanan.

## Tugas tahap 1 (hanya ini dulu)
1. Buat tabel perbandingan KNVJ vs launcher (Biarkan/Update/Tambah).
2. Izin penyimpanan + pemilih file asli (SAF) untuk tombol "Impor mod".
3. Salin paket ke folder staging aplikasi, baca daftar isi ZIP, tolak path traversal.
4. Tampilkan nama, ukuran, SHA-256, dan isi paket; simpan riwayat permanen.
5. Belum menulis apa pun ke file game.

## Aturan
- Jangan ubah UI iOS 27 Liquid Glass dan fitur lain.
- Tidak boleh ada pesan sukses palsu; yang masih simulasi diberi label "belum tersedia".
- Kirim kode lengkap dan pastikan lolos build.
