# Fitur NOS (N2O) untuk Trainer GTA V (single player)

Tambahkan NOS ke trainer yang sudah ada. Jangan ubah fitur lain. Pakai bahasa/framework project ini.
Referensi perilaku: mod "Realistic Nitro" (.NET / ScriptHookVDotNet). Tulis kode sendiri.

## Menu trainer
- `NOS: ON/OFF` (default OFF)
- Opsi: kekuatan boost, ukuran tangki, isi ulang otomatis, efek layar, efek knalpot, kerusakan mesin ON/OFF

## HUD
- Tampilkan `n2o_icon.png` di dekat speedometer hanya saat NOS ON dan pemain di kendaraan.
- Di bawah/samping ikon ada bar isi tangki.
- Redup = siap, terang/biru menyala = sedang dipakai, merah = kosong/cooldown.
- Ikon hanya indikator. ON/OFF tetap lewat menu trainer.

## Cara pakai di game
1. Buka trainer, set `NOS: ON`.
2. Naik kendaraan.
3. **Tahan Shift** sambil ngegas. Lepas untuk berhenti.

## Logika
- Aktif jika: NOS ON, tombol ditahan, pemain duduk di kendaraan, tangki > 0, tidak cooldown.
- Tangki 0.0 - 1.0. Tiap 40 ms: dipakai berkurang 0.015; tidak dipakai bertambah 0.015 (dibagi ukuran tangki, default 1).
- Habis: cooldown 2000 ms.
- Tenaga: `SET_VEHICLE_ENGINE_TORQUE_MULTIPLIER` (0xB59E4BD37AE292DB), nilai 5.0, dipanggil tiap frame selama boost.
- Efek boost bawaan game: `SET_VEHICLE_BOOST_ACTIVE` (0x4A04DE7CAB2739A1).
- Efek layar: screen effect `RaceTurbo`; hentikan saat boost selesai.
- Api knalpot: particle asset `core`, efek `veh_backfire`, pada bone `exhaust`, `exhaust_2` s/d `exhaust_7`.
- Opsional: kalau upgrade mesin kendaraan rendah, engine health berkurang sedikit selama boost.
- Matikan semua efek saat tombol dilepas, keluar kendaraan, atau NOS OFF.

## Cek
Pastikan nama/hash native benar untuk versi ScriptHook yang dipakai, dan tidak bentrok dengan tombol trainer lain.

---
## Lampiran 1: RealisticNitro.ini (pengaturan mod asli)
```ini
[SETTINGS]
;Default state of the script. If it's not enabled by default, you have to enable it, pressing Shift +N at any time while in-game.
EnabledByDefault=true

;Enable to add a screen effect.
NitroScreenEffect=true

;Enable to add a sound while using the nitro.
NitroSound=true

;If you enable this, the nitro bar will recharge automatically, without the player needing to do tricks to obtain nitro.
AutoRecharge=true

;While disabled, the nitro won't work on planes or boats.
AllowBoatsAndPlanes=true

;Here you can finetune how much power is added to the engine.
EngineMultiplier=5

;If you think the nitro bar is too low, raise this value. If you think its too high, lower it. Anything over 1 will move it out of sight.
NitroBarPos=0.95

[MULTIPLIERS]
;Defines how quickly your nitro bar fills up.
NitroGainMultiplier=1.0

;Defines how quickly your nitro bar goes down when in use. Use 0 for infinite nitro!
NitroWasteMultiplier=1.0

[KEYS]
NitroKey=ShiftKey
;Available keys:
;https://msdn.microsoft.com/en-us/library/system.windows.forms.keys%28v=vs.110%29.aspx

;Experimental Gamepad support, you can use a two key combo to use the Nitro. If you want to use only one key, fill the two settings with the same key.
PadNitroKey=ScriptPadRight
SecondPadNitroKey=ScriptRDown
;Key reference:
;https://github.com/crosire/scripthookvdotnet/blob/157ac57f9530a1cf55afa61d81a066849b52f8ba/source/scripting/Controls.hpp#L243
;(use the name before the =, not the number after it)
;ScriptRUp = Y, ScriptRDown = A, ScriptRLeft = X, ScriptRRight = B.
;Remember that pressing INTRO ingame reloads this configuration, so feel free to play with the key config while playing. No need of restarting the game.
```

## Lampiran 2: isi DLL (bongkaran IL yang diringkas, hanya referensi)
Bukan source code. Angka hash native ditulis dalam desimal signed 64-bit.
```text
## RealisticNitro..ctor
newobj ..ctor; ldstr 'exhaust'; callvirt .Add; ldstr 'exhaust_2'; callvirt .Add; ldstr 'exhaust_3'; callvirt .Add; ldstr 'exhaust_4'; callvirt .Add; ldstr 'exhaust_5'; callvirt .Add; ldstr 'exhaust_6'; callvirt .Add; ldstr 'exhaust_7'; callvirt .Add; stfld Exhausts; ldc.i4.s 16; stfld NitroKey; ldc.i4 236; stfld PadNitroKey; ldc.i4 236; stfld SecondPadNitroKey; ldc.i4 200; ldc.i4.s 85; ldc.i4 255; ldc.i4.0 ; call Color.FromArgb; stfld BoostUp; ldc.i4 200; ldc.i4 255; ldc.i4.0 ; ldc.i4.0 ; call Color.FromArgb; stfld BoostDown; ldc.i4 200; ldc.i4.0 ; ldc.i4.s 21; ldc.i4 255; call Color.FromArgb; stfld Boost; ldc.i4.1 ; stfld NitroSystemEnabled; ldc.i4.1 ; stfld AutoRecharge; ldc.i4.1 ; stfld OnlyLandVehicles; ldc.r4 1.0; stfld NitroUpMultiplier; ldc.r4 5.0; stfld NitroDownMuliplier; ldc.r4 1.0; stfld MaxNitro; ldc.i4.s 100; stfld NitroBarWide; ldc.r4 500.0; stfld NitroBarYPos; ldc.r4 10.0; stfld EngineMultiplier; ldc.i4.1 ; stfld EmptyNitroCooldown; ldc.i4.1 ; stfld TankSize; ldc.i4.s 100; stfld BoostForce; ldc.r4 0.014999999664723873; stfld Variation; call Game.get_GameTime; stfld NitroWasteRefTime; call Game.get_GameTime; stfld NitroFillRefTime; call Script..ctor; newobj EventHandler..ctor; call Script.add_Tick; newobj KeyEventHandler..ctor; call Script.add_KeyDown; newobj KeyEventHandler..ctor; call Script.add_KeyUp; call LoadSettings; ldfld MaxNitro; stfld NitroScore; ldfld MaxNitro; ldc.i4.s 100; mul ; stfld NitroBarWide; 
## RealisticNitro.LoadSettings
ldstr 'scripts\\RealisticNitro.ini'; call ScriptSettings.Load; ldstr 'SETTINGS'; ldstr 'EnabledByDefault'; ldc.i4.1 ; callvirt ; stfld NitroSystemEnabled; ldstr 'SETTINGS'; ldstr 'NitroSound'; ldc.i4.0 ; callvirt ; stfld NitroSound; ldstr 'SETTINGS'; ldstr 'NitroScreenEffect'; ldc.i4.1 ; callvirt ; stfld NitroScreenEffect; ldstr 'SETTINGS'; ldstr 'AutoRecharge'; ldc.i4.0 ; callvirt ; stfld AutoRecharge; ldstr 'SETTINGS'; ldstr 'AllowBoatsAndPlanes'; ldc.i4.1 ; callvirt ; ldc.i4.0 ; stfld OnlyLandVehicles; ldstr 'MULTIPLIERS'; ldstr 'NitroGainMultiplier'; ldc.r4 1.0; callvirt ; stfld NitroUpMultiplier; ldstr 'MULTIPLIERS'; ldstr 'NitroWasteMultiplier'; ldc.r4 1.0; callvirt ; stfld NitroDownMuliplier; ldstr 'SETTINGS'; ldstr 'NitroBarPos'; ldc.r4 0.949999988079071; callvirt ; stfld NitroBarYPos; ldstr 'SETTINGS'; ldstr 'EngineMultiplier'; ldc.r4 5.0; callvirt ; stfld EngineMultiplier; ldstr 'KEYS'; ldstr 'PadNitroKey'; ldc.i4 223; callvirt ; stfld PadNitroKey; ldstr 'KEYS'; ldstr 'SecondPadNitroKey'; ldc.i4 235; callvirt ; stfld SecondPadNitroKey; ldstr 'KEYS'; ldstr 'NitroKey'; ldc.i4.s 16; callvirt ; stfld NitroKey; 
## RealisticNitro.CanWeUse
call Entity.op_Inequality; brfalse.s 1365; callvirt Entity.Exists; ldc.i4.0 ; 
## RealisticNitro.OnTick
ldc.i4.0 ; stfld CurrentlyNitroing; ldfld NitroSystemEnabled; brfalse 1855; ldfld NitroScore; call Game.get_Player; callvirt Player.get_Character; callvirt Ped.get_CurrentVehicle; call CanWeUse; brfalse 1855; ldfld OnlyLandVehicles; brfalse.s 1459; call IsBoat; brtrue.s 1459; call IsPlane; brfalse.s 1470; ldfld OnlyLandVehicles; brtrue 1855; call HandleNitroing; ldfld NitroFillRefTime; call Game.get_GameTime; bge.s 1509; call Game.get_GameTime; ldc.i4.s 40; add ; stfld NitroFillRefTime; call HandleNitroScore; ldfld Boost; ldfld NitroScore; ble.un.s 1532; ldfld BoostUp; ldfld NitroScore; bge.un.s 1548; ldfld BoostDown; ldc.i8 389028657215641183; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldstr 'ikt_speedo_nos'; call InputArgument.op_Implicit; call ; brtrue 1855; ldc.i8 4206795403398567152; ldc.i4.8 ; ldc.i4.0 ; ldc.r4 0.5; call InputArgument.op_Implicit; ldc.i4.1 ; ldfld NitroBarYPos; call InputArgument.op_Implicit; ldc.i4.2 ; ldfld MaxNitro; ldc.r4 0.5009999871253967; mul ; call InputArgument.op_Implicit; ldc.i4.3 ; ldc.r4 0.012000000104308128; call InputArgument.op_Implicit; ldc.i4.4 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.5 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.6 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.7 ; ldc.i4 200; call InputArgument.op_Implicit; call Function.Call; ldc.i8 4206795403398567152; ldc.i4.8 ; ldc.i4.0 ; ldc.r4 0.5; call InputArgument.op_Implicit; ldc.i4.1 ; ldfld NitroBarYPos; call InputArgument.op_Implicit; ldc.i4.2 ; ldfld NitroScore; ldc.r4 0.5; mul ; call InputArgument.op_Implicit; ldc.i4.3 ; ldc.r4 0.009999999776482582; call InputArgument.op_Implicit; ldc.i4.4 ; call Color.get_R; call InputArgument.op_Implicit; ldc.i4.5 ; call Color.get_G; call InputArgument.op_Implicit; ldc.i4.6 ; call Color.get_B; call InputArgument.op_Implicit; ldc.i4.7 ; call Color.get_A; call InputArgument.op_Implicit; call Function.Call; 
## RealisticNitro.DisplayHelpTextThisFrame
ldc.i8 -8860350453193909743; ldc.i4.1 ; ldc.i4.0 ; ldstr 'STRING'; call InputArgument.op_Implicit; call Function.Call; ldc.i8 7789129354908300458; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; call Function.Call; ldc.i8 2562546386151446694; ldc.i4.4 ; ldc.i4.0 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.3 ; ldc.i4.m1 ; call InputArgument.op_Implicit; call Function.Call; 
## RealisticNitro.HandleNitroing
call Game.get_Player; callvirt Player.get_Character; call GetLastVehicle; call CanWeUse; brfalse 3851; ldfld DisplayInfo; brfalse 2169; ldc.i4.s 9; ldc.i4.0 ; ldstr 'Tank capacity: ~b~'; ldc.i4.1 ; ldfld TankSize; ldc.i4.2 ; ldstr 'L~w~~n~Boost: ~b~'; ldc.i4.3 ; ldfld BoostForce; ldc.i4.4 ; ldstr '%~w~~n~E. Damage/Tick: ~o~'; ldc.i4.5 ; ldfld Damage; ldc.i4.6 ; ldstr '~w~~n~Remaining: ~b~'; ldc.i4.7 ; ldfld NitroScore; ldc.r4 100.0; mul ; call Math.Round; call Double.ToString; ldc.i4.8 ; ldstr '%'; call String.Concat; call DisplayHelpTextThisFrame; ldc.r4 0.0; stfld Damage; ldstr 'nitro info'; call WasCheatStringJustEntered; brfalse.s 2207; ldfld DisplayInfo; ldc.i4.0 ; stfld DisplayInfo; ldstr 'nitro boost'; call WasCheatStringJustEntered; brfalse.s 2249; ldstr '~b~[Realistic Nitro]~w~~n~Enter the boost force (%)'; call UI.Notify; ldc.i4.s 90; call Game.GetUserInput; ldflda BoostForce; call Int32.TryParse; ldstr 'nitro tank'; call WasCheatStringJustEntered; brfalse.s 2358; ldstr '~b~[Realistic Nitro]~w~~n~Enter the tank size (1-1000)'; call UI.Notify; ldc.i4.s 90; call Game.GetUserInput; ldflda TankSize; call Int32.TryParse; ldc.i4.4 ; ldc.i4.0 ; callvirt Vehicle.get_FriendlyName; ldc.i4.1 ; ldstr "'s tank size is now "; ldc.i4.2 ; ldfld TankSize; ldc.i4.3 ; ldstr ' Litters.'; call String.Concat; call UI.Notify; ldc.r4 0.0; stfld NitroScore; ldstr 'nitro fill'; call WasCheatStringJustEntered; brfalse 2548; ldc.i4.s 25; ldfld TankSize; mul ; call Game.get_Player; callvirt Player.get_Money; brfalse.s 2408; call Game.get_Player; callvirt Player.get_Money; ble.s 2521; call Game.get_Player; callvirt Player.get_Money; sub ; callvirt Player.set_Money; ldfld MaxNitro; stfld NitroScore; ldc.i4.7 ; ldc.i4.0 ; ldstr '~b~Nitro tank ('; ldc.i4.1 ; ldfld TankSize; ldc.i4.2 ; ldstr 'L) for '; ldc.i4.3 ; callvirt Vehicle.get_FriendlyName; ldc.i4.4 ; ldstr ' refilled for ~g~$'; ldc.i4.5 ; ldc.i4.6 ; ldstr '~w~.'; call String.Concat; call UI.Notify; br.s 2548; ldstr "You don't have ~g~$"; ldstr '~w~ to refill your nitro tank.'; call String.Concat; call UI.Notify; ldfld NitroKey; call Game.IsKeyPressed; brtrue.s 2623; ldc.i8 -6525200845567248616; ldc.i4.1 ; ldc.i4.0 ; ldc.i4.2 ; call InputArgument.op_Implicit; call ; brtrue.s 2620; ldc.i4.2 ; ldfld PadNitroKey; call Game.IsControlPressed; brfalse.s 2620; ldc.i4.2 ; ldfld SecondPadNitroKey; call Game.IsControlPressed; br.s 2624; ldc.i4.0 ; br.s 2624; ldc.i4.1 ; ldfld EmptyNitroCooldown; brfalse.s 2653; call Game.get_GameTime; ldfld EmptyNitroCooldownRef; ble.s 2653; ldc.i4.0 ; stfld EmptyNitroCooldown; ldfld EmptyNitroCooldown; brtrue 3851; call Game.get_Player; callvirt Player.get_Character; callvirt Ped.IsSittingInVehicle; brfalse 3851; ldfld NitroScore; ldc.r4 0.0; ble.un 3851; brfalse 3711; ldfld NitroWasteRefTime; call Game.get_GameTime; bge.s 2781; ldfld NitroScore; ldfld Variation; ldfld NitroDownMuliplier; mul ; ldfld TankSize; div ; ldfld BoostForce; mul ; ldc.r4 100.0; div ; sub ; stfld NitroScore; call Game.get_GameTime; ldc.i4.s 40; add ; stfld NitroWasteRefTime; ldc.i4.1 ; stfld CurrentlyNitroing; ldfld NitroScore; ldc.r4 0.0; bgt.un.s 2836; ldc.i4.1 ; stfld EmptyNitroCooldown; call Game.get_GameTime; ldc.i4 2000; add ; stfld EmptyNitroCooldownRef; ldc.r4 0.0; stfld NitroScore; ldfld NitroScore; ldc.r4 0.0; ble.un 3199; ldfld EmptyNitroCooldown; brtrue 3199; ldfld NitroSound; brfalse.s 2916; ldc.i8 5333632485742295457; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.1 ; call InputArgument.op_Implicit; call Function.Call; ldc.i4.1 ; stfld SoundPlaying; ldfld NitroScreenEffect; brfalse.s 2975; ldc.i8 2451857716230485796; ldc.i4.3 ; ldc.i4.0 ; ldstr 'RaceTurbo'; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; call Function.Call; ldc.i8 -5359763134852459813; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldfld EngineMultiplier; ldfld BoostForce; mul ; ldc.r4 100.0; div ; call InputArgument.op_Implicit; call Function.Call; ldc.i4.s 11; callvirt Vehicle.GetMod; ldc.i4.1 ; bge 3199; ldc.r4 0.10000000149011612; ldfld BoostForce; mul ; ldc.r4 100.0; div ; ldc.r4 0.10000000149011612; stfld Damage; ldfld Damage; beq.s 3167; ble.un.s 3109; ldc.r4 0.0; stfld Damage; ldc.i4.1 ; br.s 3162; ble.un.s 3135; ldfld Damage; add ; stfld Damage; bge.un.s 3156; ldfld Damage; sub ; stfld Damage; ldc.i4.1 ; add ; ldc.i4.2 ; blt.s 3114; ldfld Damage; ldc.r4 0.0; ble.un.s 3199; callvirt Vehicle.get_EngineHealth; ldfld Damage; sub ; callvirt Vehicle.set_EngineHealth; ldc.i8 -8718333986571631532; ldc.i4.1 ; ldc.i4.0 ; ldstr 'core'; call InputArgument.op_Implicit; call ; brfalse 3678; ldc.i8 -3144143070260239874; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; call ; ldfld Exhausts; callvirt .GetEnumerator; br 3650; call .get_Current; callvirt Entity.HasBone; brfalse 3650; ldc.r4 0.5; ldfld BoostForce; mul ; ldc.r4 100.0; div ; ldc.r4 2.0; ble.un.s 3345; ldc.r4 2.0; ldc.r8 0.3; bge.un.s 3366; ldc.r4 0.30000001192092896; callvirt Entity.GetBoneCoord; ldc.i8 2482816124249826099; ldc.i4.4 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldfld Vector3.X; call InputArgument.op_Implicit; ldc.i4.2 ; ldfld Vector3.Y; call InputArgument.op_Implicit; ldc.i4.3 ; ldfld Vector3.Z; call InputArgument.op_Implicit; call ; ldc.i8 7798175403732277905; ldc.i4.1 ; ldc.i4.0 ; ldstr 'core'; call InputArgument.op_Implicit; call Function.Call; ldc.i8 960291159887317458; ldc.i4.s 12; ldc.i4.0 ; ldstr 'veh_backfire'; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; ldc.i4.2 ; ldfld Vector3.X; call InputArgument.op_Implicit; ldc.i4.3 ; ldfld Vector3.Y; call InputArgument.op_Implicit; ldc.i4.4 ; ldfld Vector3.Z; call InputArgument.op_Implicit; ldc.i4.5 ; ldc.r4 0.0; call InputArgument.op_Implicit; ldc.i4.6 ; call InputArgument.op_Implicit; ldc.i4.7 ; ldc.r4 0.0; call InputArgument.op_Implicit; ldc.i4.8 ; call InputArgument.op_Implicit; ldc.i4.s 9; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.s 10; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.s 11; ldc.i4.0 ; call InputArgument.op_Implicit; call ; call .MoveNext; brtrue 3286; callvirt IDisposable.Dispose; ldc.i8 -5184338789570016586; ldc.i4.1 ; ldc.i4.0 ; ldstr 'scr_carsteal4'; call InputArgument.op_Implicit; call Function.Call; brtrue.s 3722; ldfld SoundPlaying; brtrue.s 3730; ldfld EmptyNitroCooldown; brfalse.s 3851; ldc.i8 5333632485742295457; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; call Function.Call; ldc.i8 5333632485742295457; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.1 ; call InputArgument.op_Implicit; call Function.Call; ldc.i8 5333632485742295457; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; call Function.Call; ldc.i4.0 ; stfld SoundPlaying; 
## RealisticNitro.HandleNitroScore
call Game.get_Player; callvirt Player.get_Character; call GetLastVehicle; call CanWeUse; brfalse 4509; ldstr 'ikt_speedo_nos'; ldc.i4.3 ; call IsDecorRegistered; brfalse.s 4030; ldc.i8 389028657215641183; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldstr 'ikt_speedo_nos'; call InputArgument.op_Implicit; call ; brtrue.s 4030; ldc.i8 928773269352455696; ldc.i4.3 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldstr 'ikt_speedo_nos'; call InputArgument.op_Implicit; ldc.i4.2 ; ldc.i4.1 ; call InputArgument.op_Implicit; call Function.Call; ldstr 'ikt_speedo_nos_level'; ldc.i4.1 ; call IsDecorRegistered; brfalse.s 4128; ldstr 'ikt_speedo_nos'; ldc.i4.3 ; call IsDecorRegistered; brfalse.s 4128; ldstr 'ikt_speedo_nos'; call DecorExistsOn; brfalse.s 4128; ldc.i8 2385414517758572090; ldc.i4.3 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldstr 'ikt_speedo_nos_level'; call InputArgument.op_Implicit; ldc.i4.2 ; ldfld NitroScore; call InputArgument.op_Implicit; call Function.Call; ldfld AutoRecharge; brfalse.s 4192; ldfld CurrentlyNitroing; brtrue.s 4192; ldfld NitroScore; ldfld MaxNitro; bge.un.s 4192; ldfld NitroScore; ldfld Variation; ldfld NitroUpMultiplier; mul ; ldfld TankSize; div ; add ; stfld NitroScore; callvirt Vehicle.get_IsStopped; brtrue 4509; callvirt Entity.get_IsInAir; brfalse.s 4235; callvirt Entity.get_Velocity; call Vector3.Length; ldc.r4 10.0; bgt 4509; ldc.i8 1322919935073282825; ldc.i4.4 ; ldc.i4.0 ; callvirt Entity.get_Position; ldfld Vector3.X; call InputArgument.op_Implicit; ldc.i4.1 ; callvirt Entity.get_Position; ldfld Vector3.Y; call InputArgument.op_Implicit; ldc.i4.2 ; callvirt Entity.get_Position; ldfld Vector3.Z; call InputArgument.op_Implicit; ldc.i4.3 ; call InputArgument.op_Implicit; call ; brfalse.s 4396; ldc.i8 -2627470921521327742; ldc.i4.0 ; call ; ldc.i4.1 ; bge.s 4396; ldc.i8 -7310063430528173299; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.1 ; call InputArgument.op_Implicit; call ; ldfld Vector3.Y; ldc.r4 20.0; bgt.s 4509; callvirt Vehicle.get_IsOnAllWheels; brfalse.s 4509; ldc.i8 -7310063430528173299; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.1 ; call InputArgument.op_Implicit; call ; ldfld Vector3.X; call Math.Abs; ldc.r4 8.0; ble.un.s 4509; ldc.i8 -7310063430528173299; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.1 ; call InputArgument.op_Implicit; call ; ldfld Vector3.Y; ldc.r4 4.0; ldfld NitroScore; ldfld MaxNitro; ble.un.s 4535; ldfld MaxNitro; stfld NitroScore; 
## RealisticNitro.IsPlane
ldc.i8 -6875718224626081570; ldc.i4.1 ; ldc.i4.0 ; callvirt Entity.get_Model; call InputArgument.op_Implicit; call ; 
## RealisticNitro.IsBoat
ldc.i8 5019570168338364899; ldc.i4.1 ; ldc.i4.0 ; callvirt Entity.get_Model; call InputArgument.op_Implicit; call ; 
## RealisticNitro.WasCheatStringJustEntered
ldc.i8 6160435850588389544; ldc.i4.1 ; ldc.i4.0 ; call Game.GenerateHash; call InputArgument.op_Implicit; call ; 
## RealisticNitro.IsSuperCar
ldc.i8 2973386714919209570; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; call ; ldc.i4.6 ; beq.s 4696; ldc.i4.7 ; beq.s 4698; br.s 4700; ldc.i4.1 ; ldc.i4.1 ; ldc.i4.0 ; 
## RealisticNitro.OnKeyDown

## RealisticNitro.OnKeyUp
callvirt KeyEventArgs.get_KeyCode; ldc.i4.s 13; bne.un.s 4752; ldc.i4.s 16; call Game.IsKeyPressed; brfalse.s 4752; call LoadSettings; ldstr '~y~Realistic Nitro~w~ settings reloaded.'; call UI.Notify; callvirt KeyEventArgs.get_KeyCode; ldc.i4.s 16; bne.un.s 4771; ldc.i4.s 78; call Game.IsKeyPressed; brtrue.s 4790; callvirt KeyEventArgs.get_KeyCode; ldc.i4.s 78; bne.un.s 4836; ldc.i4.s 16; call Game.IsKeyPressed; brfalse.s 4836; ldfld NitroSystemEnabled; ldc.i4.0 ; stfld NitroSystemEnabled; ldfld NitroSystemEnabled; brfalse.s 4825; ldstr 'Realistic Nitro ~g~enabled'; call UI.Notify; ldstr 'Realistic Nitro ~r~disabled'; call UI.Notify; 
## RealisticNitro.GetBoneIndex
ldc.i8 -328455959687549766; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call ; 
## RealisticNitro.GetBoneCoords
ldc.i8 4947482061849130808; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call ; 
## RealisticNitro.GetLastVehicle
ldc.i8 -7309040237570013421; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.1 ; call InputArgument.op_Implicit; call ; call Entity.op_Inequality; brfalse.s 5028; ldc.i8 -7309040237570013421; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.1 ; call InputArgument.op_Implicit; call ; callvirt Entity.get_IsAlive; ldc.i8 -7309040237570013421; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; call ; call Entity.op_Inequality; brfalse.s 5122; ldc.i8 -7309040237570013421; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; ldc.i4.0 ; call InputArgument.op_Implicit; call ; callvirt Entity.get_IsAlive; 
## RealisticNitro.RegisterDecorator
call UnlockDecorator; ldc.i4.s 10; call Script.Wait; ldc.i8 5698454273970863048; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call ; brtrue.s 5227; ldc.i8 -6928498636286065714; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call Function.Call; ldc.i4.s 10; call Script.Wait; call LockDecotator; 
## RealisticNitro.DecorExistsOn
call CanWeUse; brtrue.s 5253; ldc.i4.0 ; ldc.i8 389028657215641183; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call ; 
## RealisticNitro.IsDecorRegistered
ldc.i8 5698454273970863048; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call ; 
## RealisticNitro.GetDecorFloat
call CanWeUse; brfalse.s 5363; call DecorExistsOn; brtrue.s 5369; ldc.r4 -1.0; ldc.i8 7288129253306036035; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call ; 
## RealisticNitro.GetDecorInt
call CanWeUse; brfalse.s 5428; call DecorExistsOn; brtrue.s 5430; ldc.i4.m1 ; ldc.i8 -6886964137647574376; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call ; 
## RealisticNitro.GetDecorBool
call CanWeUse; brfalse.s 5489; call DecorExistsOn; brtrue.s 5491; ldc.i4.0 ; ldc.i8 -2680091382375057957; ldc.i4.2 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; call ; 
## RealisticNitro.SetDecorBool
call CanWeUse; brtrue.s 5541; ldc.i8 7718763143089052529; ldc.i4.3 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; ldc.i4.2 ; call InputArgument.op_Implicit; call Function.Call; 
## RealisticNitro.SetDecorInt
call CanWeUse; brtrue.s 5600; ldc.i8 928773269352455696; ldc.i4.3 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; ldc.i4.2 ; call InputArgument.op_Implicit; call Function.Call; 
## RealisticNitro.SetDecorFloat
call CanWeUse; brtrue.s 5659; ldc.i8 2385414517758572090; ldc.i4.3 ; ldc.i4.0 ; call InputArgument.op_Implicit; ldc.i4.1 ; call InputArgument.op_Implicit; ldc.i4.2 ; call InputArgument.op_Implicit; call Function.Call; 
## RealisticNitro.FindPattern
call Process.GetCurrentProcess; callvirt Process.get_MainModule; callvirt ProcessModule.get_BaseAddress; call IntPtr.ToInt64; callvirt ProcessModule.get_ModuleMemorySize; add ; br.s 5827; ldc.i4.0 ; br.s 5812; callvirt String.get_Chars; ldc.i4.s 63; beq.s 5791; add ; callvirt String.get_Chars; bne.un.s 5822; ldc.i4.1 ; add ; callvirt String.get_Length; bne.un.s 5806; ldc.i4.1 ; add ; callvirt String.get_Length; blt.s 5763; ldc.i4.1 ; add ; blt.un.s 5758; ldc.i4.0 ; 
## RealisticNitro.UnlockDecorator
ldstr '@SH\x83ì \x80=\x00\x00\x00\x00\x00\x8bÚu)'; ldstr 'xxxxxxxx????xxxxx'; call FindPattern; call IntPtr.op_Explicit; call IntPtr.op_Inequality; brfalse.s 5917; ldc.i4.8 ; call IntPtr.op_Addition; call IntPtr.op_Explicit; call IntPtr.op_Addition; ldc.i4.s 13; call IntPtr.op_Addition; call IntPtr.op_Explicit; ldc.i4.0 ; 
## RealisticNitro.LockDecotator
ldstr '@SH\x83ì \x80=\x00\x00\x00\x00\x00\x8bÚu)'; ldstr 'xxxxxxxx????xxxxx'; call FindPattern; call IntPtr.op_Explicit; call IntPtr.op_Inequality; brfalse.s 6001; ldc.i4.8 ; call IntPtr.op_Addition; call IntPtr.op_Explicit; call IntPtr.op_Addition; ldc.i4.s 13; call IntPtr.op_Addition; call IntPtr.op_Explicit; ldc.i4.1 ; 

```
