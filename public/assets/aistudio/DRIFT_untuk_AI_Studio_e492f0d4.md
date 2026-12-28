# Permohonan Kode LENGKAP: Fitur Drift / Wheelie / 4x4 untuk Trainer GTA V

Tolong tambahkan fitur ini ke trainer saya, **khusus Story Mode (single player)**. Jangan ubah fitur yang sudah ada.

## Aturan output (wajib)
- Berikan kode LENGKAP setiap file yang dibuat atau diubah, dari baris pertama sampai terakhir.
- Dilarang menyingkat dengan "...", "kode lainnya sama", TODO, atau fungsi kosong.
- Kalau terlalu panjang, lanjutkan di pesan berikutnya sampai selesai.
- Sertakan cara build, lokasi file, dan cara tes.

## Menu trainer
- Mode: OFF / Drift / Wheelie / 4x4 (hanya satu aktif). Hotkey ON/OFF bisa dipilih F1-F12 (default F5).
- Semua slider di bawah, Reduce Damage ON/OFF, tombol Reset, simpan dan muat pengaturan.

| Mode | Slider (rentang; default) |
|---|---|
| Drift | Traction Curve Lateral 0-20; 5 · Penggerak RWD-AWD-FWD 0-10; 0 · Max Steer Angle 40-90; 60 · Suspension Raise 0-20; 7 · Handbrake Force 0-20; 10 · Suspension Force 0-20; 10 |
| Wheelie | Wheelie Force 0-18; 18 · Acceleration Force; 5 · Brake Force 0-20; 10 · Suspension Raise 0-20; 20 · Suspension Force 0-20; 14 |
| 4x4 | Brake Force 0-20; 10 · Penggerak 0-10; 5 · Suspension Raise 0-20; 18 · Suspension Force 0-20; 7 · Mass 100-1000; 900 |

## Perilaku
- Sebelum mengubah, simpan semua nilai handling asli per model kendaraan.
- OFF, ganti mode, atau unload trainer: kembalikan nilai asli. Jangan menimpa backup dengan nilai yang sudah dimodifikasi.
- Berlaku saat di dalam kendaraan; keluar masuk mobil tidak merusak nilai asli.
- Nonaktif otomatis di GTA Online.

## Cara implementasi
- Pakai API handling dari library trainer (misal HandlingData di ScriptHookVDotNet, atau SET_VEHICLE_HANDLING_FLOAT / CHandlingData di C++). Jangan menulis memori dari proses luar.
- Offset dan nilai di bawah adalah nilai **internal memori** dari mod lama (GTA5 Dr!ft 3.9). Nama field adalah pemetaan perkiraan; verifikasi dengan struktur CHandlingData versi game saya dan konversikan satuannya sebelum dipakai.
- "rumus stack" ditulis urut: operan dulu, lalu operator. Contoh `10 slider2 − 2.0 ÷` = (10 − slider2) / 2. `1.0 slider1 20.0 ÷ +` = 1 + slider1/20.
- Baris fCollisionDamageMult dan fDeformationDamageMult muncul dua kali per mode: baris pertama (0) untuk Reduce Damage ON, baris kedua (1) untuk OFF.

## Tabel nilai

### Mode Drift
| Offset | Field | Nilai |
|---|---|---|
| 0x0C | fMass | 2000.0 |
| 0x10 | fInitialDragCoeff (internal = meta/10000) | 0.00062 |
| 0x40 | fPercentSubmerged | 85.0 |
| 0x20 | vecCentreOfMassOffset.x | 0.0 |
| 0x24 | vecCentreOfMassOffset.y | 0.0 |
| 0x28 | vecCentreOfMassOffset.z | 0.0 |
| 0x30 | vecInertiaMultiplier.x | 1.2 |
| 0x34 | vecInertiaMultiplier.y | 1.2 |
| 0x38 | vecInertiaMultiplier.z | 1.6 |
| 0x48 | fDriveBiasFront (internal) | rumus stack: slider2 2.0 ÷ |
| 0x4C | fDriveBiasRear (internal) | rumus stack: 10 slider2 − 2.0 ÷ |
| 0x60 | fInitialDriveForce | 5.43 |
| 0x54 | fDriveInertia | 1.3 |
| 0x58 | fClutchChangeRateScaleUpShift | 1.6 |
| 0x5C | fClutchChangeRateScaleDownShift | 1.6 |
| 0x6C | fBrakeForce | 1.5 |
| 0x78 | fBrakeBiasFront (internal) | 0.55 |
| 0x7C | fHandBrakeForce | rumus stack: slider5 10.0 ÷ |
| 0x80 | fSteeringLock (radian) | rumus stack: slider3 57.2958 ÷ |
| 0x88 | fTractionCurveMax | 0.9 |
| 0x90 | fTractionCurveMin | rumus stack: 1.0 slider1 20.0 ÷ + |
| 0x9C | fTractionCurveLateral (internal, bentuk invers) | 2.79 |
| 0xB8 | fTractionLossMult | 1.0 |
| 0xA8 | fLowSpeedTractionLossMult | 1.0 |
| 0xAC | fCamberStiffnesss | 0.0 |
| 0x108 | tidak diketahui | 0.5 |
| 0xA0 | fTractionSpringDeltaMax | 0.15 |
| 0xBC | fSuspensionForce | rumus stack: slider6 4.0 ÷ |
| 0xC0 | fSuspensionCompDamp | 0.18 |
| 0xC4 | fSuspensionReboundDamp | 0.28 |
| 0xC8 | fSuspensionUpperLimit | 0.1 |
| 0xCC | fSuspensionLowerLimit | -0.16 |
| 0xD0 | fSuspensionRaise | rumus stack: slider4 10 − 200.0 ÷ |
| 0xD4 | fSuspensionBiasFront (internal) | 1.0 |
| 0xDC | fAntiRollBarForce | 0.5 |
| 0xE0 | fAntiRollBarBiasFront (internal) | 0.94 |
| 0xE8 | fRollCentreHeightFront | 0.2 |
| 0xEC | fRollCentreHeightRear | 0.25 |
| 0xF0 | fCollisionDamageMult | 0.0 |
| 0xF8 | fDeformationDamageMult | 0.0 |
| 0xF0 | fCollisionDamageMult | 1.0 |
| 0xF8 | fDeformationDamageMult | 1.0 |
| 0xF4 | fWeaponDamageMult | 1.0 |
| 0xFC | fEngineDamageMult | 1.5 |
| 0x100 | fPetrolTankVolume | 65.0 |
| 0x10C | tidak diketahui | 0.0 |
| 0x110 | tidak diketahui | 0.0 |
| 0x114 | tidak diketahui | 0.1 |

### Mode Wheelie
| Offset | Field | Nilai |
|---|---|---|
| 0x0C | fMass | 1000.0 |
| 0x10 | fInitialDragCoeff (internal = meta/10000) | 0.0008 |
| 0x40 | fPercentSubmerged | 85.0 |
| 0x20 | vecCentreOfMassOffset.x | 0.0 |
| 0x24 | vecCentreOfMassOffset.y | 0.05 |
| 0x28 | vecCentreOfMassOffset.z | 0.0 |
| 0x30 | vecInertiaMultiplier.x | 1.0 |
| 0x34 | vecInertiaMultiplier.y | 1.6 |
| 0x38 | vecInertiaMultiplier.z | 1.8 |
| 0x48 | fDriveBiasFront (internal) | 0.0 |
| 0x4C | fDriveBiasRear (internal) | rumus stack: slider2 |
| 0x60 | fInitialDriveForce | 5.45 |
| 0x54 | fDriveInertia | 5.0 |
| 0x58 | fClutchChangeRateScaleUpShift | 0.9 |
| 0x5C | fClutchChangeRateScaleDownShift | 1.9 |
| 0x6C | fBrakeForce | rumus stack: slider3 25.0 ÷ |
| 0x78 | fBrakeBiasFront (internal) | 0.65 |
| 0x7C | fHandBrakeForce | 0.8 |
| 0x80 | fSteeringLock (radian) | 0.69813 |
| 0x88 | fTractionCurveMax | 2.05 |
| 0x90 | fTractionCurveMin | 1.85 |
| 0x9C | fTractionCurveLateral (internal, bentuk invers) | 42.5 |
| 0xB8 | fTractionLossMult | 0.9 |
| 0xA8 | fLowSpeedTractionLossMult | 1.0 |
| 0xAC | fCamberStiffnesss | 0.0 |
| 0x108 | tidak diketahui | 0.5 |
| 0xA0 | fTractionSpringDeltaMax | 0.13 |
| 0xBC | fSuspensionForce | rumus stack: slider5 4.0 ÷ |
| 0xC0 | fSuspensionCompDamp | 0.06 |
| 0xC4 | fSuspensionReboundDamp | 0.1 |
| 0xC8 | fSuspensionUpperLimit | 0.13 |
| 0xCC | fSuspensionLowerLimit | -0.1 |
| 0xD0 | fSuspensionRaise | rumus stack: slider4 10 − 200.0 ÷ |
| 0xD4 | fSuspensionBiasFront (internal) | rumus stack: 20 slider1 − 20.0 ÷ |
| 0xDC | fAntiRollBarForce | 0.009 |
| 0xE0 | fAntiRollBarBiasFront (internal) | 1.0 |
| 0xE8 | fRollCentreHeightFront | 0.65 |
| 0xEC | fRollCentreHeightRear | 0.003 |
| 0xF0 | fCollisionDamageMult | 0.0 |
| 0xF8 | fDeformationDamageMult | 0.0 |
| 0xF0 | fCollisionDamageMult | 1.0 |
| 0xF8 | fDeformationDamageMult | 1.0 |
| 0xF4 | fWeaponDamageMult | 1.0 |
| 0xFC | fEngineDamageMult | 1.5 |
| 0x100 | fPetrolTankVolume | 65.0 |
| 0x10C | tidak diketahui | 0.0 |
| 0x110 | tidak diketahui | 0.0 |
| 0x114 | tidak diketahui | 0.1 |

### Mode 4x4
| Offset | Field | Nilai |
|---|---|---|
| 0x0C | fMass | rumus stack: slider5 |
| 0x48 | fDriveBiasFront (internal) | rumus stack: slider2 5.0 ÷ |
| 0x4C | fDriveBiasRear (internal) | rumus stack: 10 slider2 − 5.0 ÷ |
| 0x6C | fBrakeForce | rumus stack: slider1 25.0 ÷ |
| 0xBC | fSuspensionForce | rumus stack: slider4 4.0 ÷ |
| 0xC8 | fSuspensionUpperLimit | 0.3 |
| 0xCC | fSuspensionLowerLimit | -0.3 |
| 0xD0 | fSuspensionRaise | rumus stack: slider3 10 − 80.0 ÷ |
| 0xD4 | fSuspensionBiasFront (internal) | 0.9 |
| 0xF0 | fCollisionDamageMult | 0.0 |
| 0xF8 | fDeformationDamageMult | 0.0 |
| 0xF0 | fCollisionDamageMult | 1.0 |
| 0xF8 | fDeformationDamageMult | 1.0 |
