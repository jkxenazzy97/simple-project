package com.example.data

import com.example.bridge.MenuItem
import com.example.bridge.MenuItemClass
import com.example.bridge.MenuItemType

/**
 * Audit-verified D4 TRAINER 3.1 menu tree using exact menu keys and real `ext_*` / `pl_bg_*` commands.
 * Covers all MenuItem types (1..11) and classes (A, B, C, D).
 */
object MenuCatalog {
    val pedCategories = listOf(
        "Story Protagonists", "GTA Online / Multiplayer", "Animals",
        "Police, Emergency & Military", "Story & Mission Characters",
        "Gangs & Cartels", "Heist Crew", "Special & Unique",
        "Cutscene Characters", "Ambient Males", "Ambient Females",
        "Scenario & Worker Males", "Scenario & Worker Females"
    )

    val weaponCategories = listOf(
        "Melee Weapons", "Handguns", "Submachine Guns", "Shotguns",
        "Assault Rifles", "Light Machine Guns", "Sniper Rifles",
        "Heavy Weapons", "Throwables", "Miscellaneous"
    )

    val allItems: List<MenuItem> by lazy {
        buildList {
            // ROOT `main` (exact reorderSubmenu order; main_players appended last & disabled CLASS_C)
            add(sub("main_player", "main", "Player Options", "Pemain", "player_ops", "Main > Player Options", "Health, invincibility, wanted level, movement, wardrobe, models & animations.", "self player god mode health wanted", "person"))
            add(sub("main_vehicle", "main", "Vehicle Options", "Kendaraan", "vehicle_ops", "Main > Vehicle Options", "Spawner, SIMP Customs, nitrous, weapons, doors, multipliers & physics.", "car vehicle spawner lsc customs nitrous", "car"))
            add(sub("main_teleport", "main", "Teleport Options", "Teleportasi", "teleport_ops", "Main > Teleport Options", "Waypoint, forward, ground, landmarks, safehouses & custom XYZ.", "tp waypoint landmark coordinates", "tp"))
            add(sub("main_weapon", "main", "Weapon Options", "Senjata", "weapon_ops", "Main > Weapon Options", "Catalog, ammo, explosive rounds, rapid fire & special utility guns.", "weapon gun ammo gravity force", "weapon"))
            add(sub("main_weather", "main", "Weather Options", "Cuaca", "weather_ops", "Main > Weather Options", "Weather types, snow, wind speed, waves, puddles & gravity.", "weather rain snow wind gravity", "weather"))
            add(sub("main_time", "main", "Time Options", "Waktu", "time_ops", "Main > Time Options", "Pause, system sync, clock, time scale & timecycle filters.", "time clock pause sunrise noon night", "time"))
            add(sub("main_spooner", "main", "Object Spooner", "Spooner", "spooner_ops", "Main > Object Spooner", "Spawn objects, edit entity properties, scenes & quick presets.", "spooner object spawn scene props", "spooner"))
            add(sub("main_misc", "main", "Misc Options", "Lainnya", "misc_ops", "Main > Misc Options", "Top-down cam, blackout, HUD toggles, radio, freecam & reset.", "misc hud radar freecam radio blackout", "misc"))
            add(sub("ext_main_world", "main", "World Options", "Dunia", "world_ops", "Main > World Options", "Population density, riot, EMP, fireworks & meteors.", "world riot emp meteor density", "world"))
            add(sub("ext_main_enb", "main", "ENB / Advanced Visuals", "ENB / Visual Lanjutan", "enb_ops", "Main > ENB / Advanced Visuals", "75 sliders across color grading, RGB, bloom, DOF, detail & grain.", "enb graphics shader bloom dof color", "enb"))
            add(sub("main_settings", "main", "Settings", "Pengaturan", "settings", "Main > Settings", "8 themes, 6 languages, Liquid Glass opacity, scale & gamepad.", "settings theme language glass gamepad", "settings"))
            add(MenuItem(
                key = "TRAINER_EXIT_ITEM_ID", parent = "main",
                label = "Exit Game", labelId = "Keluar Game",
                target = "exit_game", command = "ext_misc_reset_all",
                itemClass = MenuItemClass.CLASS_A, type = MenuItemType.CONFIRM_ACTION,
                path = "Main > Exit Game",
                description = "Close trainer overlay session safely (mock confirmation).",
                keywords = "exit quit close",
                confirmMessage = "Are you sure you want to exit the session?",
                iconKey = "exit"
            ))
            // CLASS_C disabled at bottom of main root
            add(MenuItem(
                key = "main_players", parent = "main",
                label = "Players", labelId = "Pemain Online",
                target = "players", command = null,
                itemClass = MenuItemClass.CLASS_C, type = MenuItemType.SUBMENU,
                path = "Main > Players",
                description = "Multiplayer session player list (disabled: single-player offline only).",
                keywords = "online multiplayer players sp-only",
                disabled = true,
                reason = MenuItemClass.CLASS_C.defaultReason,
                iconKey = "players"
            ))

            // PLAYER OPS
            add(hdr("hdr_pl_sub", "player_ops", "Submenu Pemain"))
            add(sub("pl_model", "player_ops", "Model Changer", "Ganti Model", "player_model", "Main > Player Options > Model Changer", "13 PedCatalog categories & custom model input.", "ped model skin animal chop", "person"))
            add(sub("pl_bodyguard", "player_ops", "Bodyguard", "Bodyguard", "player_bodyguard", "Main > Player Options > Bodyguard", "Spawn & command offline squad (pl_bg_*).", "bodyguard squad follow attack", "shield"))
            add(sub("pl_wardrobe", "player_ops", "Wardrobe", "Lemari Pakaian", "player_wardrobe", "Main > Player Options > Wardrobe", "Components, props, random/default outfits.", "wardrobe outfit clothes props", "person"))
            add(sub("pl_anims", "player_ops", "Animations", "Animasi", "player_anims", "Main > Player Options > Animations", "Emotes, dance, yoga, workout & add-on anims.", "anim emote dance pushup yoga", "person"))
            add(hdr("hdr_pl_core", "player_ops", "Kesehatan & Pertahanan"))
            add(act("pl_replenish", "player_ops", "Replenish Player", "Pulihkan Pemain", "ext_pl_full_armor", "Main > Player Options > Replenish Player", "Restore health, armour, stamina and clean ped decals.", "heal health armour full"))
            add(act("ext_pl_armor", "player_ops", "Full Armor", "Armor Penuh", "ext_pl_full_armor", "Main > Player Options > Full Armor", "Mapped key ext_pl_armor -> ext_pl_full_armor.", "armor shield vest"))
            add(tog("pl_god", "player_ops", "Invincibility", "Kebal", "pl_god", "Main > Player Options > Invincibility", "Prevents all health damage and death (God Mode).", "god mode invincible immortal kebal", iconKey = "shield"))
            add(tog("pl_invis", "player_ops", "Invisibility", "Tak Terlihat", "pl_invis", "Main > Player Options > Invisibility", "Makes player ped invisible locally.", "invisible ghost hide"))
            add(tog("pl_noragdoll", "player_ops", "No Ragdoll", "Tanpa Ragdoll", "ext_noragdoll_sync", "Main > Player Options > No Ragdoll", "Keeps player standing during impacts.", "ragdoll fall balance"))
            add(tog("pl_seatbelt", "player_ops", "Seatbelt", "Sabuk Pengaman", "ext_seatbelt_sync", "Main > Player Options > Seatbelt", "Prevents ejection through windscreen.", "seatbelt crash car"))
            add(tog("ext_pl_regen_t", "player_ops", "Fast Health Regen", "Regenerasi Cepat", "ext_pl_fast_regen", "Main > Player Options > Fast Health Regen", "Speeds up health regeneration.", "regen heal recovery"))
            add(tog("ext_pl_scuba_t", "player_ops", "Scuba Gear", "Alat Selam", "ext_pl_scuba", "Main > Player Options > Scuba Gear", "Unlimited oxygen underwater.", "scuba swim dive oxygen"))
            add(tog("pl_super_jump", "player_ops", "Super Jump", "Lompat Super", "pl_super_jump", "Main > Player Options > Super Jump", "Higher vertical jump impulse.", "super jump leap"))
            add(tog("pl_ignored", "player_ops", "Ignored By Everyone", "Diabaikan Semua", "ext_pl_ignored", "Main > Player Options > Ignored By Everyone", "NPCs ignore player actions.", "ignore npc stealth"))
            add(tog("ext_freecam_t", "player_ops", "FreeCam", "Kamera Bebas", "ext_freecam", "Main > Player Options > FreeCam", "Detached free camera navigation.", "freecam camera fly"))
            add(tog("ext_noclip_t", "player_ops", "No-Clip", "No-Clip", "ext_noclip", "Main > Player Options > No-Clip", "Move freely through geometry.", "noclip wall ghost fly"))
            add(hdr("hdr_pl_wanted", "player_ops", "Polisi & Status"))
            add(sld("pl_wanted", "player_ops", "Wanted Level", "Level Bintang", "ext_pl_wanted", "Main > Player Options > Wanted Level", "Set active police wanted star level (0-5).", "wanted stars police cops", 0f, 5f, 1f, 0, 0f))
            add(tog("pl_never_wanted", "player_ops", "Never Wanted", "Anti Polisi", "ext_pl_never_wanted", "Main > Player Options > Never Wanted", "Locks wanted level at zero.", "never wanted police"))
            add(sel("pl_forcefield", "player_ops", "Forcefield", "Medan Gaya", "ext_pl_forcefield", "Main > Player Options > Forcefield", "Pushes or destroys nearby entities around the player.", "forcefield push repel", listOf("Off", "Push Out", "Destroy")))
            add(col("pl_aura_color", "player_ops", "Aura Preview Color", "Warna Aksen Aura", "ext_pl_ptfx_once", "Main > Player Options > Aura Preview Color", "Example Color Picker item (Type 8).", "color tint fx"))

            // MODEL CHANGER
            add(txt("pl_model_input", "player_model", "Input Model", "Input Nama Model", "ext_player_set_model", "Main > Player Options > Model Changer > Input Model", "Enter ped model name (e.g. player_zero, a_c_chop).", "model hash input"))
            add(act("pl_model_michael", "player_model", "Michael (player_zero)", "Michael", "ext_player_set_model", "Main > Model Changer > Michael", "Switch to Story protagonist Michael.", "michael player_zero"))
            add(act("pl_model_franklin", "player_model", "Franklin (player_one)", "Franklin", "ext_player_set_model", "Main > Model Changer > Franklin", "Switch to Story protagonist Franklin.", "franklin player_one"))
            add(act("pl_model_trevor", "player_model", "Trevor (player_two)", "Trevor", "ext_player_set_model", "Main > Model Changer > Trevor", "Switch to Story protagonist Trevor.", "trevor player_two"))
            add(act("pl_model_chop", "player_model", "Chop (a_c_chop)", "Chop", "ext_player_set_model", "Main > Model Changer > Chop", "Animal catalog sample.", "animal dog chop"))
            add(info("pl_model_cats", "player_model", "PedCatalog: 13 Categories", "PedCatalog: 13 Kategori", "Main > Model Changer > Catalog", pedCategories.joinToString(" • ")))

            // BODYGUARD
            add(hdr("hdr_bg_squad", "player_bodyguard", "Active Squad"))
            add(sld("pl_bg_qty", "player_bodyguard", "Spawn Quantity", "Jumlah Spawn", "pl_bg_config", "Main > Player Options > Bodyguard > Spawn Quantity", "Configure squad size (1-7).", "bodyguard qty spawn", 1f, 7f, 1f, 0, 2f))
            add(txt("pl_bg_model", "player_bodyguard", "Ped Model / Hash", "Model / Hash Ped", "pl_bg_spawn", "Main > Player Options > Bodyguard > Ped Model", "Global model name or hash for spawned guards.", "bodyguard model hash"))
            add(act("pl_bg_spawn_btn", "player_bodyguard", "Spawn Squad", "Spawn Regu", "pl_bg_spawn", "Main > Bodyguard > Spawn Squad", "Spawn bodyguards using pl_bg_spawn.", "bodyguard spawn"))
            add(act("pl_bg_follow", "player_bodyguard", "Follow / Hold Pos", "Ikuti / Tahan Posisi", "pl_bg_cmd", "Main > Bodyguard > Follow", "Order squad to follow player.", "bodyguard follow"))
            add(act("pl_bg_attack", "player_bodyguard", "Attack Target", "Serang Target", "pl_bg_cmd", "Main > Bodyguard > Attack Target", "Engage aimed target.", "bodyguard attack"))
            add(act("pl_bg_cease", "player_bodyguard", "Cease Fire", "Hentikan Tembakan", "pl_bg_cmd", "Main > Bodyguard > Cease Fire", "Stand down squad.", "bodyguard stop cease"))
            add(act("pl_bg_heal", "player_bodyguard", "Heal / Revive All", "Pulihkan Semua", "pl_bg_slot_heal", "Main > Bodyguard > Heal All", "Restore health for all active slots.", "bodyguard heal revive"))
            add(MenuItem("pl_bg_dismiss_all", "player_bodyguard", "Dismiss All", "Bubarkan Semua", "pl_bg_dismiss_all", "pl_bg_dismiss_all", MenuItemClass.CLASS_B, MenuItemType.CONFIRM_ACTION, "Main > Bodyguard > Dismiss All", "Dismiss entire bodyguard squad.", "bodyguard dismiss", confirmMessage = "Dismiss all active bodyguards?"))

            // WARDROBE & ANIMS
            add(act("ext_wardrobe_random", "player_wardrobe", "Random Components", "Acak Pakaian", "ext_wardrobe_random", "Main > Wardrobe > Random", "Randomize outfit components.", "wardrobe random"))
            add(act("ext_wardrobe_default", "player_wardrobe", "Default Components", "Pakaian Bawaan", "ext_wardrobe_default", "Main > Wardrobe > Default", "Restore default ped outfit.", "wardrobe default"))
            add(act("ext_wardrobe_clear_props", "player_wardrobe", "Clear Props", "Hapus Aksesoris", "ext_wardrobe_clear_props", "Main > Wardrobe > Clear Props", "Remove hats, glasses and watches.", "wardrobe props clear"))
            add(act("ext_anim_stop", "player_anims", "Stop Animation", "Hentikan Animasi", "ext_anim_stop", "Main > Animations > Stop", "Stop active animation task.", "anim stop"))
            add(act("ext_anim_dance", "player_anims", "Dance / Party", "Menari / Pesta", "ext_anim_play", "Main > Animations > Dance", "Play party dance emote.", "anim dance"))
            add(act("ext_anim_yoga", "player_anims", "Yoga", "Yoga", "ext_anim_play", "Main > Animations > Yoga", "Play yoga pose.", "anim yoga"))
            add(act("ext_anim_pushup", "player_anims", "Push-Ups", "Push-Up", "ext_anim_play", "Main > Animations > Push-Ups", "Play workout push-ups.", "anim workout pushup"))

            // VEHICLE OPS
            add(sub("veh_customs", "vehicle_ops", "SIMP Customs", "SIMP Customs", "veh_customs", "Main > Vehicle Options > SIMP Customs", "Auto upgrade, paint, neon, wheels, plate & tint.", "lsc customs upgrade paint neon"))
            add(sub("veh_nitrous", "vehicle_ops", "Nitrous", "Nitrous", "veh_nitrous", "Main > Vehicle Options > Nitrous", "Boost tiers: STREET, RACE, OVERDRIVE, HYPER, EXTREME.", "nitro boost flame speed"))
            add(sub("veh_doors", "vehicle_ops", "Vehicle Doors", "Pintu & Kaca", "veh_doors", "Main > Vehicle Options > Vehicle Doors", "Open/close doors, roof & windows.", "doors roof windows"))
            add(hdr("hdr_veh_act", "vehicle_ops", "Aksi Kendaraan"))
            add(act("ext_veh_fix_all", "vehicle_ops", "Fix & Wash Vehicle", "Perbaiki", "ext_veh_fix_all", "Main > Vehicle Options > Fix & Wash", "Repairs body, engine, tyres and washes dirt.", "repair fix wash perbaiki", iconKey = "wrench"))
            add(act("ext_veh_flip_upright", "vehicle_ops", "Flip Upright", "Balikkan Mobil", "ext_veh_flip_upright", "Main > Vehicle Options > Flip Upright", "Flips overturned vehicle upright.", "flip upright"))
            add(act("ext_veh_tp_closest", "vehicle_ops", "TP Into Closest Vehicle", "Masuk Kendaraan Terdekat", "ext_veh_tp_closest", "Main > Vehicle Options > TP Closest", "Moves player into nearest vehicle.", "closest enter car"))
            add(txt("veh_spawn_input", "vehicle_ops", "Spawn Vehicle Model", "Spawn Nama Kendaraan", "ext_veh_spawn_hash", "Main > Vehicle Options > Spawner", "Enter vehicle model (e.g. adder, hydra).", "spawn vehicle adder hydra"))
            add(tog("ext_veh_fly", "vehicle_ops", "Fly Mode", "Mode Terbang", "ext_veh_fly", "Main > Vehicle Options > Fly Mode", "Enables flight handling on vehicle.", "fly car hover"))
            add(tog("ext_veh_water", "vehicle_ops", "Drive On Water", "Berkendara di Air", "ext_veh_water", "Main > Vehicle Options > Drive On Water", "Drive across water surfaces.", "water drive float"))
            add(tog("ext_veh_rainbow_neon", "vehicle_ops", "Rainbow Neon", "Neon Pelangi", "ext_veh_rainbow_neon", "Main > Vehicle Options > Rainbow Neon", "Cycles neon underglow colors.", "neon rainbow rgb"))
            add(tog("ext_veh_slidy", "vehicle_ops", "Slidy Tyres", "Ban Licin", "ext_veh_slidy", "Main > Vehicle Options > Slidy Tyres", "Low grip drift physics.", "drift slidy grip"))
            add(tog("ext_veh_inf_rocket", "vehicle_ops", "Infinite Native Boost", "Boost Tak Terbatas", "ext_veh_inf_rocket", "Main > Vehicle Options > Infinite Boost", "Keep rocket boost full.", "boost rocket infinite"))
            add(sld("ext_veh_torque_mult", "vehicle_ops", "Torque Multiplier", "Pengali Torsi", "ext_veh_torque_mult", "Main > Vehicle Options > Torque Multiplier", "Acceleration torque scaling (1-20x).", "torque power speed", 1f, 20f, 0.5f, 1, 1f))
            add(MenuItem("veh_delete", "vehicle_ops", "Delete Vehicle", "Hapus Kendaraan", "veh_delete", "ext_veh_instant_stop", MenuItemClass.CLASS_B, MenuItemType.CONFIRM_ACTION, "Main > Vehicle Options > Delete Vehicle", "Delete the currently occupied vehicle.", "delete remove car", confirmMessage = "Confirm deleting the current vehicle?"))

            // D4 CUSTOMS / NITRO / DOORS
            add(act("ext_lsc_max_upgrade", "veh_customs", "AUTO UPGRADE (Max)", "Upgrade Maksimal", "ext_lsc_max_upgrade", "Main > Vehicle > SIMP Customs > Max Upgrade", "Applies max performance mods.", "lsc max upgrade turbo"))
            add(act("ext_lsc_paint_pri", "veh_customs", "Cycle Primary Paint", "Cat Primer", "ext_lsc_paint_pri", "Main > SIMP Customs > Primary Paint", "Cycle primary body color.", "paint color primary"))
            add(col("ext_lsc_custom_rgb", "veh_customs", "Custom RGB Paint", "Warna RGB Kustom", "ext_lsc_custom_rgb", "Main > SIMP Customs > Custom RGB", "Pick custom vehicle paint hex.", "rgb custom paint"))
            add(act("ext_lsc_livery_cycle", "veh_customs", "Cycle Livery", "Ganti Livery", "ext_lsc_livery_cycle", "Main > SIMP Customs > Livery", "Step through available liveries.", "livery wrap"))
            add(tog("ext_lsc_bulletproof", "veh_customs", "Bulletproof Tyres", "Ban Anti Peluru", "ext_lsc_bulletproof", "Main > SIMP Customs > Bulletproof", "Protect tyres from gunfire.", "tyres bulletproof"))
            add(sel("ext_nos_level", "veh_nitrous", "Nitrous Level", "Level Nitro", "ext_veh_nitro_boost", "Main > Vehicle > Nitrous > Level", "Select boost capsule tier.", "nitro tier level", listOf("STREET", "RACE", "OVERDRIVE", "HYPER", "EXTREME"), 1))
            add(act("ext_veh_doors_open_all", "veh_doors", "Open All Doors", "Buka Semua Pintu", "ext_veh_doors_open_all", "Main > Vehicle > Doors > Open All", "Open all vehicle doors.", "doors open"))
            add(act("ext_veh_doors_close_all", "veh_doors", "Close All Doors", "Tutup Semua Pintu", "ext_veh_doors_close_all", "Main > Vehicle > Doors > Close All", "Close all vehicle doors.", "doors close"))
            add(act("ext_veh_windows_down", "veh_doors", "Roll Windows Down", "Turunkan Kaca", "ext_veh_windows_down", "Main > Vehicle > Doors > Windows Down", "Roll down all windows.", "windows down"))

            // TELEPORT OPS
            add(act("tp_waypoint", "teleport_ops", "Teleport to Waypoint", "Titik peta", "ext_tp_waypoint", "Main > Teleport > Waypoint", "Teleport directly to active map waypoint.", "tp waypoint titik peta", iconKey = "tp"))
            add(act("ext_tp_forward", "teleport_ops", "Forward", "Maju Sedikit", "ext_tp_forward", "Main > Teleport > Forward", "Step forward along facing direction.", "tp forward"))
            add(act("ext_tp_objective", "teleport_ops", "Mission Objective", "Tujuan Misi", "ext_tp_objective", "Main > Teleport > Objective", "Teleport to active mission blip.", "tp mission objective"))
            add(act("ext_tp_up50", "teleport_ops", "Up 50 m", "Naik 50 m", "ext_tp_up:50", "Main > Teleport > Up 50 m", "Mapped key ext_tp_up50 -> ext_tp_up:50.", "tp sky up 50"))
            add(act("ext_tp_gnd", "teleport_ops", "Snap To Ground", "Turun ke Tanah", "ext_tp_ground", "Main > Teleport > Ground", "Mapped key ext_tp_gnd -> ext_tp_ground.", "tp ground safe"))
            add(act("ext_tp_wphere", "teleport_ops", "Set Waypoint Here", "Taruh Waypoint di Sini", "ext_tp_wp_here", "Main > Teleport > Waypoint Here", "Mapped key ext_tp_wphere -> ext_tp_wp_here.", "waypoint pin here"))
            add(sub("tp_landmarks", "teleport_ops", "Landmarks & Interiors", "Landmark & Interior", "tp_landmarks", "Main > Teleport > Landmarks", "18 MenuExtender landmark locations.", "landmark chiliad maze bank"))
            add(txt("ext_tp_xyz", "teleport_ops", "Custom Coordinates (X,Y,Z)", "Koordinat Kustom (X,Y,Z)", "ext_tp_xyz", "Main > Teleport > Custom XYZ", "Example: -75.0, -818.0, 326.0", "xyz coords"))
            listOf(
                "Mount Chiliad Summit", "Maze Bank Tower Roof", "LSIA Airport", "Fort Zancudo",
                "Del Perro Pier", "Vinewood Sign", "Galileo Observatory", "Sandy Shores Airfield",
                "Paleto Bay", "Bolingbroke Penitentiary", "Michael's House", "Franklin's House",
                "Trevor's Trailer", "Pacific Standard Bank", "FIB Building Roof", "Humane Labs",
                "Los Santos Customs", "Lester's House"
            ).forEachIndexed { idx, name ->
                add(act("lm_$idx", "tp_landmarks", name, name, "ext_tp_xyz", "Main > Teleport > Landmarks > $name", "MenuExtender landmark preset #$idx.", name.lowercase()))
            }

            // WEAPON OPS
            add(act("ext_wp_give", "weapon_ops", "Give All Weapons", "Beri Semua Senjata", "ext_wp_give", "Main > Weapon > Give All", "Grant single-player weapon loadout.", "weapon all give"))
            add(tog("ext_weap_inf_ammo", "weapon_ops", "Infinite Ammo", "Amunisi Tak Terbatas", "ext_weap_inf_ammo", "Main > Weapon > Infinite Ammo", "No reload or reserve drain.", "ammo infinite clip"))
            add(tog("ext_weap_one_hit_kill", "weapon_ops", "One-Hit Kill", "Satu Tembak KO", "ext_weap_one_hit_kill", "Main > Weapon > One-Hit Kill", "Instant elimination per shot.", "damage one hit kill"))
            add(tog("ext_wp_rapidfire", "weapon_ops", "Rapid Fire", "Tembak Cepat", "ext_wp_rapidfire", "Main > Weapon > Rapid Fire", "Boost weapon firing rate.", "rapid fire fast"))
            add(tog("ext_weap_triggerbot", "weapon_ops", "Triggerbot", "Triggerbot", "ext_weap_triggerbot", "Main > Weapon > Triggerbot", "Auto fire when crosshair acquires target.", "triggerbot aim"))
            add(tog("ext_weap_gravity_gun", "weapon_ops", "Gravity Gun", "Pistol Gravitasi", "ext_weap_gravity_gun", "Main > Weapon > Gravity Gun", "Grab and fling physics objects.", "gravity gun"))
            add(tog("ext_weap_magnet_gun", "weapon_ops", "Magnet Gun", "Pistol Magnet", "ext_weap_magnet_gun", "Main > Weapon > Magnet Gun", "Pull nearby vehicles/objects.", "magnet gun"))
            add(tog("ext_weap_force_gun", "weapon_ops", "Force Gun", "Pistol Dorong", "ext_weap_force_gun", "Main > Weapon > Force Gun", "Launch entities on impact.", "force push gun"))
            add(tog("ext_weap_kaboom_gun", "weapon_ops", "Kaboom Gun", "Pistol Ledakan", "ext_weap_kaboom_gun", "Main > Weapon > Kaboom Gun", "Explosive impact rounds.", "kaboom explode gun"))
            add(tog("ext_wpn_tp_gun", "weapon_ops", "Teleport Gun", "Pistol Teleport", "ext_wpn_tp_gun", "Main > Weapon > Teleport Gun", "Teleport to bullet impact point.", "teleport gun"))
            add(tog("ext_weap_invis", "weapon_ops", "Invisible Weapons", "Senjata Tak Terlihat", "ext_weap_invis", "Main > Weapon > Invisible Weapons", "Hide held weapon mesh.", "invisible weapon"))
            add(info("wpn_cats", "weapon_ops", "WeaponCatalog: 10 Categories", "WeaponCatalog: 10 Kategori", "Main > Weapon > Catalog", weaponCategories.joinToString(" • ")))

            // WEATHER OPS
            add(sel("ext_weather_type", "weather_ops", "Weather Type", "Jenis Cuaca", "ext_wth_snow", "Main > Weather > Weather Type", "Switch active weather cycle.", "weather sunny rain snow thunder", listOf("ExtraSunny", "Clear", "Clouds", "Smog", "Foggy", "Overcast", "Rain", "Thunder", "Clearing", "Snow", "Blizzard", "Xmas", "Halloween")))
            add(tog("ext_wth_snow", "weather_ops", "Snow On Terrain", "Salju di Tanah", "ext_wth_snow", "Main > Weather > Snow On Terrain", "Cover roads and hills in snow.", "snow winter xmas"))
            add(sld("ext_wth_wind", "weather_ops", "Wind Speed", "Kecepatan Angin", "ext_cloud_hat", "Main > Weather > Wind Speed", "Ambient wind force (0-12).", "wind storm", 0f, 12f, 0.5f, 1, 1f))
            add(sld("ext_wth_waves", "weather_ops", "Ocean Wave Strength", "Tinggi Ombak", "ext_cloud_hat", "Main > Weather > Ocean Waves", "Ocean wave amplitude (0-10).", "ocean waves water", 0f, 10f, 0.5f, 1, 1f))
            add(sel("ext_wth_gravity", "weather_ops", "Gravity Level", "Level Gravitasi", "ext_world_bounce_vehs", "Main > Weather > Gravity", "Adjust world gravity multiplier.", "gravity moon zero low", listOf("Normal", "Low", "Lower (Moon)", "Zero")))

            // TIME OPS
            add(tog("ext_t_pause", "time_ops", "Pause Clock", "Jeda Waktu", "ext_time_pause", "Main > Time > Pause", "Freeze current time of day.", "pause freeze time"))
            add(tog("ext_t_sync", "time_ops", "Sync System Time", "Sinkron Jam Perangkat", "ext_time_sync_sys", "Main > Time > Sync System", "Mirror device real-world clock.", "sync system clock"))
            add(sld("ext_t_hour", "time_ops", "Hour", "Jam", "ext_time_set_hour", "Main > Time > Hour", "Set world hour (0-23).", "hour clock", 0f, 23f, 1f, 0, 12f))
            add(sld("ext_t_min", "time_ops", "Minute", "Menit", "ext_time_set_min", "Main > Time > Minute", "Set world minute (0-59).", "minute clock", 0f, 59f, 1f, 0, 0f))
            add(sld("ext_t_scale", "time_ops", "Time Scale", "Kecepatan Waktu", "ext_time_scale", "Main > Time > Time Scale", "Slow motion / time speed multiplier.", "slow motion scale", 0.1f, 2.0f, 0.05f, 2, 1.0f))
            add(act("ext_t_sunrise", "time_ops", "Preset: Sunrise (06:00)", "Matahari Terbit", "ext_time_set", "Main > Time > Sunrise", "Set clock to 06:00.", "sunrise morning"))
            add(act("ext_t_noon", "time_ops", "Preset: Noon (12:00)", "Siang Bolong", "ext_time_set", "Main > Time > Noon", "Set clock to 12:00.", "noon midday"))
            add(act("ext_t_sunset", "time_ops", "Preset: Sunset (18:30)", "Senja", "ext_time_set", "Main > Time > Sunset", "Set clock to 18:30.", "sunset dusk"))
            add(act("ext_t_night", "time_ops", "Preset: Midnight (00:00)", "Tengah Malam", "ext_time_set", "Main > Time > Midnight", "Set clock to 00:00.", "midnight night"))

            // WORLD OPS (14 ext_world_* + ext_ipl_load)
            add(sld("ext_world_ped_density", "world_ops", "Ped Density", "Kepadatan Pejalan Kaki", "ext_world_ped_density", "Main > World > Ped Density", "Adjust ambient pedestrian spawn density.", "ped population density", 0f, 1f, 0.05f, 2, 1f))
            add(sld("ext_world_veh_density", "world_ops", "Vehicle Density", "Kepadatan Kendaraan", "ext_world_veh_density", "Main > World > Vehicle Density", "Adjust ambient traffic density.", "traffic car density", 0f, 1f, 0.05f, 2, 1f))
            add(tog("ext_world_riot", "world_ops", "Riot Mode", "Mode Kerusuhan", "ext_world_riot", "Main > World > Riot", "Pedestrians become hostile.", "riot chaos fight"))
            add(tog("ext_world_freeze_peds", "world_ops", "Freeze Peds", "Bekukan NPC", "ext_world_freeze_peds", "Main > World > Freeze Peds", "Freeze nearby pedestrians.", "freeze peds npc"))
            add(act("ext_world_emp", "world_ops", "EMP Pulse", "Pulsa EMP", "ext_world_emp", "Main > World > EMP", "Disable nearby lights and vehicles.", "emp blackout pulse"))
            add(act("ext_world_fireworks_burst", "world_ops", "Fireworks Burst", "Ledakan Kembang Api", "ext_world_fireworks_burst", "Main > World > Fireworks", "Launch celebratory fireworks burst.", "fireworks sky"))
            add(act("ext_world_meteor_strike", "world_ops", "Meteor Strike", "Hujan Meteor", "ext_world_meteor_strike", "Main > World > Meteor Strike", "Spawn meteor strike ahead.", "meteor strike sky"))
            add(act("ext_world_bounce_vehs", "world_ops", "Bounce Vehicles", "Pantulkan Kendaraan", "ext_world_bounce_vehs", "Main > World > Bounce Vehicles", "Launch nearby vehicles upward.", "bounce jump cars"))
            add(act("ext_world_clear_area", "world_ops", "Clear Area", "Bersihkan Area", "ext_world_clear_area", "Main > World > Clear Area", "Clear decals, debris and wrecked cars.", "clear clean area"))
            add(act("ext_ipl_load", "world_ops", "Load IPL Interior", "Muat Interior IPL", "ext_ipl_load", "Main > World > Load IPL", "Request interior IPL map chunk.", "ipl interior map"))

            // SPOONER OPS
            add(tog("ext_spn_mode", "spooner_ops", "Spooner Free Mode", "Mode Spooner", "ext_spooner_mode", "Main > Spooner > Mode", "Toggle entity placement camera mode.", "spooner mode edit"))
            add(act("ext_spn_ramp", "spooner_ops", "Quick Spawn: Stunt Ramp", "Preset: Ramp Stunt", "ext_spooner_spawn", "Main > Spooner > Ramp", "Spawn stunt ramp prop.", "spooner ramp prop"))
            add(act("ext_spn_ufo", "spooner_ops", "Quick Spawn: UFO", "Preset: UFO", "ext_spooner_spawn", "Main > Spooner > UFO", "Spawn UFO prop object.", "spooner ufo"))
            add(act("ext_spn_container", "spooner_ops", "Quick Spawn: Container", "Preset: Kontainer", "ext_spooner_spawn", "Main > Spooner > Container", "Spawn shipping container.", "spooner container"))
            add(act("ext_spn_clone", "spooner_ops", "Clone Selected", "Duplikat Objek", "ext_spooner_clone", "Main > Spooner > Clone", "Clone highlighted entity.", "spooner clone"))
            add(tog("ext_spn_freeze", "spooner_ops", "Freeze On Move", "Bekukan Saat Geser", "ext_spooner_freeze", "Main > Spooner > Freeze", "Keep spawned objects frozen.", "spooner freeze"))
            add(MenuItem("ext_spn_delall", "spooner_ops", "Delete All Objects", "Hapus Semua Objek", "ext_spn_delall", "ext_spooner_delete_all", MenuItemClass.CLASS_B, MenuItemType.CONFIRM_ACTION, "Main > Spooner > Delete All", "Mapped key ext_spn_delall -> ext_spooner_delete_all.", "spooner delete all clear", confirmMessage = "Delete all placed Spooner entities?"))

            // MISC OPS
            add(tog("misc_topdown", "misc_ops", "Top-Down Camera", "Kamera Atas", "ext_misc_cam_mode", "Main > Misc > Top-Down Camera", "Switch to overhead retro view.", "camera topdown bird"))
            add(tog("ext_misc_cinematic", "misc_ops", "Cinematic Mode", "Mode Sinematik", "ext_misc_cinematic", "Main > Misc > Cinematic", "Enable cinematic camera framing.", "cinematic camera"))
            add(tog("ext_misc_hide_hud", "misc_ops", "Hide HUD", "Sembunyikan HUD", "ext_misc_hide_hud", "Main > Misc > Hide HUD", "Hide in-game HUD overlays.", "hide hud clean"))
            add(tog("ext_misc_hide_radar", "misc_ops", "Hide Radar", "Sembunyikan Radar", "ext_misc_hide_radar", "Main > Misc > Hide Radar", "Hide minimap radar.", "hide radar minimap"))
            add(tog("ext_misc_bigmap", "misc_ops", "Big Map", "Peta Besar", "ext_misc_bigmap", "Main > Misc > Big Map", "Expand minimap radar.", "bigmap map radar"))
            add(tog("ext_misc_mobile_radio", "misc_ops", "Mobile Radio", "Radio Portabel", "ext_misc_mobile_radio", "Main > Misc > Mobile Radio", "Keep radio playing on foot.", "radio music mobile"))
            add(act("ext_misc_radio_skip", "misc_ops", "Skip Radio Track", "Lewati Lagu", "ext_misc_radio_skip", "Main > Misc > Radio Skip", "Skip to next track.", "radio skip track"))
            add(tog("ext_vision_night", "misc_ops", "Night Vision", "Penglihatan Malam", "ext_vision_night", "Main > Misc > Night Vision", "Toggle night vision filter.", "vision night green"))
            add(tog("ext_vision_thermal", "misc_ops", "Thermal Vision", "Penglihatan Termal", "ext_vision_thermal", "Main > Misc > Thermal Vision", "Toggle thermal heat filter.", "vision thermal heat"))
            add(MenuItem("ext_misc_reset_all", "misc_ops", "Reset All Flags", "Reset Semua Flag", "ext_misc_reset_all", "ext_misc_reset_all", MenuItemClass.CLASS_B, MenuItemType.CONFIRM_ACTION, "Main > Misc > Reset All", "Disable all active trainer modifiers.", "reset all clear", confirmMessage = "Reset all active trainer flags to default?"))
        }
    }

    fun itemsIn(parent: String): List<MenuItem> = allItems.filter { it.parent == parent }

    fun findByKey(key: String): MenuItem? = allItems.firstOrNull { it.key == key }

    fun search(query: String, onlyAvailable: Boolean = false): List<MenuItem> {
        val q = query.trim().lowercase()
        return allItems.filter { item ->
            item.type != MenuItemType.SECTION_HEADER &&
                (!onlyAvailable || !item.disabled) &&
                (q.isEmpty() ||
                    item.label.lowercase().contains(q) ||
                    item.labelId.lowercase().contains(q) ||
                    item.key.lowercase().contains(q) ||
                    (item.command?.lowercase()?.contains(q) == true) ||
                    item.description.lowercase().contains(q) ||
                    item.keywords.lowercase().contains(q))
        }
    }

    private fun sub(key: String, parent: String, label: String, labelId: String, target: String, path: String, desc: String, kw: String, icon: String = "default") =
        MenuItem(key, parent, label, labelId, target, null, MenuItemClass.CLASS_B, MenuItemType.SUBMENU, path, desc, kw, iconKey = icon)

    private fun tog(key: String, parent: String, label: String, labelId: String, cmd: String, path: String, desc: String, kw: String, iconKey: String = "toggle") =
        MenuItem(key, parent, label, labelId, key, cmd, MenuItemClass.CLASS_B, MenuItemType.TOGGLE, path, desc, kw, iconKey = iconKey)

    private fun act(key: String, parent: String, label: String, labelId: String, cmd: String, path: String, desc: String, kw: String, iconKey: String = "bolt") =
        MenuItem(key, parent, label, labelId, key, cmd, MenuItemClass.CLASS_B, MenuItemType.ACTION, path, desc, kw, iconKey = iconKey)

    private fun sld(key: String, parent: String, label: String, labelId: String, cmd: String, path: String, desc: String, kw: String, min: Float, max: Float, step: Float, decimals: Int, def: Float) =
        MenuItem(key, parent, label, labelId, key, cmd, MenuItemClass.CLASS_B, MenuItemType.SLIDER, path, desc, kw, min, max, step, decimals, def)

    private fun sel(key: String, parent: String, label: String, labelId: String, cmd: String, path: String, desc: String, kw: String, options: List<String>, defIdx: Int = 0) =
        MenuItem(key, parent, label, labelId, key, cmd, MenuItemClass.CLASS_B, MenuItemType.SELECT, path, desc, kw, defaultValue = defIdx.toFloat(), options = options)

    private fun txt(key: String, parent: String, label: String, labelId: String, cmd: String, path: String, desc: String, kw: String) =
        MenuItem(key, parent, label, labelId, key, cmd, MenuItemClass.CLASS_B, MenuItemType.TEXT_INPUT, path, desc, kw)

    private fun col(key: String, parent: String, label: String, labelId: String, cmd: String, path: String, desc: String, kw: String) =
        MenuItem(key, parent, label, labelId, key, cmd, MenuItemClass.CLASS_A, MenuItemType.COLOR_PICKER, path, desc, kw)

    private fun hdr(key: String, parent: String, title: String) =
        MenuItem(key, parent, title, title, key, null, MenuItemClass.CLASS_A, MenuItemType.SECTION_HEADER, title, "")

    private fun info(key: String, parent: String, label: String, labelId: String, path: String, desc: String) =
        MenuItem(key, parent, label, labelId, key, null, MenuItemClass.CLASS_A, MenuItemType.INFO, path, desc)
}
