package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.theme.BackgroundPresetId
import com.example.ui.theme.TrainerThemeId
import com.example.ui.theme.UiDesignStyle

class SimplePrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("simple_d4_prefs", Context.MODE_PRIVATE)

    var themeId: TrainerThemeId
        get() = runCatching {
            TrainerThemeId.valueOf(prefs.getString("theme_id_v2", TrainerThemeId.IOS_GLASS.name)!!)
        }.getOrDefault(TrainerThemeId.IOS_GLASS)
        set(value) = prefs.edit().putString("theme_id_v2", value.name).apply()

    var uiDesignStyle: UiDesignStyle
        get() = runCatching {
            UiDesignStyle.valueOf(prefs.getString("ui_design_style", UiDesignStyle.IOS_GLASS.name)!!)
        }.getOrDefault(UiDesignStyle.IOS_GLASS)
        set(value) = prefs.edit().putString("ui_design_style", value.name).apply()

    var language: AppLanguage
        get() = runCatching {
            AppLanguage.valueOf(prefs.getString("lang_id", AppLanguage.ID.name)!!)
        }.getOrDefault(AppLanguage.ID)
        set(value) = prefs.edit().putString("lang_id", value.name).apply()

    var backgroundPreset: BackgroundPresetId
        get() = runCatching {
            BackgroundPresetId.valueOf(prefs.getString("bg_preset", BackgroundPresetId.HOLD_NEUTRAL.name)!!)
        }.getOrDefault(BackgroundPresetId.HOLD_NEUTRAL)
        set(value) = prefs.edit().putString("bg_preset", value.name).apply()

    var customBgUri: String?
        get() = prefs.getString("custom_bg_uri", null)
        set(value) = prefs.edit().putString("custom_bg_uri", value).apply()

    var trainerWallpaperPreset: com.example.ui.theme.TrainerWallpaperPreset
        get() = runCatching {
            com.example.ui.theme.TrainerWallpaperPreset.valueOf(
                prefs.getString("trainer_wp_preset", com.example.ui.theme.TrainerWallpaperPreset.GLASS_NEUTRAL.name)!!
            )
        }.getOrDefault(com.example.ui.theme.TrainerWallpaperPreset.GLASS_NEUTRAL)
        set(value) = prefs.edit().putString("trainer_wp_preset", value.name).apply()

    var customTrainerWpUri: String?
        get() = prefs.getString("custom_trainer_wp_uri", null)
        set(value) = prefs.edit().putString("custom_trainer_wp_uri", value).apply()

    var toggleColorId: String
        get() = prefs.getString("toggle_color_id", "ios_green") ?: "ios_green"
        set(value) = prefs.edit().putString("toggle_color_id", value).apply()

    var customAccentId: String?
        get() = prefs.getString("custom_accent_id", null)
        set(value) = prefs.edit().putString("custom_accent_id", value).apply()

    var customTitleColorId: String?
        get() = prefs.getString("custom_title_color_id", null)
        set(value) = prefs.edit().putString("custom_title_color_id", value).apply()

    var glassOpacity: Float
        get() = prefs.getFloat("glass_opacity", 0.58f)
        set(value) = prefs.edit().putFloat("glass_opacity", value).apply()

    var trainerOpacity: Float
        get() = prefs.getFloat("trainer_opacity", 0.58f)
        set(value) = prefs.edit().putFloat("trainer_opacity", value).apply()

    var backgroundBlur: Float
        get() = prefs.getFloat("bg_blur", 22f)
        set(value) = prefs.edit().putFloat("bg_blur", value).apply()

    var trainerBlur: Float
        get() = prefs.getFloat("trainer_blur", 16f)
        set(value) = prefs.edit().putFloat("trainer_blur", value).apply()

    var glassEnabled: Boolean
        get() = prefs.getBoolean("glass_enabled", true)
        set(value) = prefs.edit().putBoolean("glass_enabled", value).apply()

    var specularIntensity: Float
        get() = prefs.getFloat("specular", 0.96f)
        set(value) = prefs.edit().putFloat("specular", value).apply()

    var uiScale: Float
        get() = prefs.getFloat("ui_scale", 1.0f)
        set(value) = prefs.edit().putFloat("ui_scale", value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean("haptics", true)
        set(value) = prefs.edit().putBoolean("haptics", value).apply()

    var showTelemetry: Boolean
        get() = prefs.getBoolean("show_telemetry_v2", false)
        set(value) = prefs.edit().putBoolean("show_telemetry_v2", value).apply()

    var showHudClock: Boolean
        get() = prefs.getBoolean("show_hud_clock", true)
        set(value) = prefs.edit().putBoolean("show_hud_clock", value).apply()

    var showHudFps: Boolean
        get() = prefs.getBoolean("show_hud_fps", true)
        set(value) = prefs.edit().putBoolean("show_hud_fps", value).apply()

    var showHudTemp: Boolean
        get() = prefs.getBoolean("show_hud_temp", true)
        set(value) = prefs.edit().putBoolean("show_hud_temp", value).apply()

    var showHudRam: Boolean
        get() = prefs.getBoolean("show_hud_ram", false)
        set(value) = prefs.edit().putBoolean("show_hud_ram", value).apply()

    var showSpeedometer: Boolean
        get() = prefs.getBoolean("show_speedometer", false)
        set(value) = prefs.edit().putBoolean("show_speedometer", value).apply()

    var nfsSkinId: Int
        get() = prefs.getInt("nfs_skin_id", 1)
        set(value) = prefs.edit().putInt("nfs_skin_id", value).apply()

    var nfsSpeedUnitId: Int
        get() = prefs.getInt("nfs_speed_unit", 1)
        set(value) = prefs.edit().putInt("nfs_speed_unit", value).apply()

    var nfsScalePercent: Int
        get() = prefs.getInt("nfs_scale_pct", 100)
        set(value) = prefs.edit().putInt("nfs_scale_pct", value).apply()

    var nfsTransparencyPercent: Int
        get() = prefs.getInt("nfs_alpha_pct", 88)
        set(value) = prefs.edit().putInt("nfs_alpha_pct", value).apply()

    var nfsNightLight: Boolean
        get() = prefs.getBoolean("nfs_night_light", false)
        set(value) = prefs.edit().putBoolean("nfs_night_light", value).apply()

    var nfsShiftIndicators: Boolean
        get() = prefs.getBoolean("nfs_shift_ind", true)
        set(value) = prefs.edit().putBoolean("nfs_shift_ind", value).apply()

    var nfsBlinkersEnabled: Boolean
        get() = prefs.getBoolean("nfs_blinkers", false)
        set(value) = prefs.edit().putBoolean("nfs_blinkers", value).apply()

    var nfsHideOutsideVehicle: Boolean
        get() = prefs.getBoolean("nfs_hide_outside_veh", true)
        set(value) = prefs.edit().putBoolean("nfs_hide_outside_veh", value).apply()

    var nfsCustomBg: Boolean
        get() = prefs.getBoolean("nfs_custom_bg", false)
        set(value) = prefs.edit().putBoolean("nfs_custom_bg", value).apply()

    var nfsPosX: Float
        get() = prefs.getFloat("nfs_pos_x", 0.86f)
        set(value) = prefs.edit().putFloat("nfs_pos_x", value).apply()

    var nfsPosY: Float
        get() = prefs.getFloat("nfs_pos_y", 0.82f)
        set(value) = prefs.edit().putFloat("nfs_pos_y", value).apply()

    var nfsLockPosition: Boolean
        get() = prefs.getBoolean("nfs_lock_pos", false)
        set(value) = prefs.edit().putBoolean("nfs_lock_pos", value).apply()

    var trainerWidthPercent: Int
        get() = prefs.getInt("trainer_width_pct", 76)
        set(value) = prefs.edit().putInt("trainer_width_pct", value).apply()

    var trainerHeightPercent: Int
        get() = prefs.getInt("trainer_height_pct", 88)
        set(value) = prefs.edit().putInt("trainer_height_pct", value).apply()

    // NOS (N2O) HUD & Realistic Nitro settings (default OFF)
    var nosEnabled: Boolean
        get() = prefs.getBoolean("nos_enabled", false)
        set(value) = prefs.edit().putBoolean("nos_enabled", value).apply()

    var nosBoostForcePercent: Int
        get() = prefs.getInt("nos_boost_force_pct", 100)
        set(value) = prefs.edit().putInt("nos_boost_force_pct", value).apply()

    var nosTankSize: Int
        get() = prefs.getInt("nos_tank_size", 1)
        set(value) = prefs.edit().putInt("nos_tank_size", value).apply()

    var nosAutoRecharge: Boolean
        get() = prefs.getBoolean("nos_auto_recharge", true)
        set(value) = prefs.edit().putBoolean("nos_auto_recharge", value).apply()

    var nosScreenEffect: Boolean
        get() = prefs.getBoolean("nos_screen_fx", true)
        set(value) = prefs.edit().putBoolean("nos_screen_fx", value).apply()

    var nosExhaustEffect: Boolean
        get() = prefs.getBoolean("nos_exhaust_fx", true)
        set(value) = prefs.edit().putBoolean("nos_exhaust_fx", value).apply()

    var nosEngineDamage: Boolean
        get() = prefs.getBoolean("nos_engine_dmg", false)
        set(value) = prefs.edit().putBoolean("nos_engine_dmg", value).apply()

    var nosPosX: Float
        get() = prefs.getFloat("nos_pos_x", 0.72f)
        set(value) = prefs.edit().putFloat("nos_pos_x", value).apply()

    var nosPosY: Float
        get() = prefs.getFloat("nos_pos_y", 0.84f)
        set(value) = prefs.edit().putFloat("nos_pos_y", value).apply()

    var nosLockPosition: Boolean
        get() = prefs.getBoolean("nos_lock_pos", false)
        set(value) = prefs.edit().putBoolean("nos_lock_pos", value).apply()

    var nosScalePercent: Int
        get() = prefs.getInt("nos_scale_pct", 100)
        set(value) = prefs.edit().putInt("nos_scale_pct", value).apply()

    var nosTransparencyPercent: Int
        get() = prefs.getInt("nos_alpha_pct", 92)
        set(value) = prefs.edit().putInt("nos_alpha_pct", value).apply()

    var nosGamepadEnabled: Boolean
        get() = prefs.getBoolean("nos_gamepad_enabled", true)
        set(value) = prefs.edit().putBoolean("nos_gamepad_enabled", value).apply()

    var nosPadKey1Id: Int
        get() = prefs.getInt("nos_pad_key1_id", NosGamepadButton.DPAD_RIGHT.controlId)
        set(value) = prefs.edit().putInt("nos_pad_key1_id", value).apply()

    var nosPadKey2Id: Int
        get() = prefs.getInt("nos_pad_key2_id", NosGamepadButton.A.controlId)
        set(value) = prefs.edit().putInt("nos_pad_key2_id", value).apply()

    // Drift / Wheelie / 4x4 Handling settings (Story Mode only)
    var driftModeId: String
        get() = prefs.getString("drift_mode_id", HandlingMode.OFF.id) ?: HandlingMode.OFF.id
        set(value) = prefs.edit().putString("drift_mode_id", value).apply()

    var driftLastActiveModeId: String
        get() = prefs.getString("drift_last_mode_id", HandlingMode.DRIFT.id) ?: HandlingMode.DRIFT.id
        set(value) = prefs.edit().putString("drift_last_mode_id", value).apply()

    var driftHotkey: String
        get() = prefs.getString("drift_hotkey", DriftHotkey.F5.label) ?: DriftHotkey.F5.label
        set(value) = prefs.edit().putString("drift_hotkey", value).apply()

    var driftReduceDamage: Boolean
        get() = prefs.getBoolean("drift_reduce_damage", false)
        set(value) = prefs.edit().putBoolean("drift_reduce_damage", value).apply()

    // Drift sliders
    var driftTractionLateral: Float
        get() = prefs.getFloat("drift_s1_traction", 5f)
        set(value) = prefs.edit().putFloat("drift_s1_traction", value).apply()
    var driftDriveBias: Float
        get() = prefs.getFloat("drift_s2_bias", 0f)
        set(value) = prefs.edit().putFloat("drift_s2_bias", value).apply()
    var driftSteerAngle: Float
        get() = prefs.getFloat("drift_s3_steer", 60f)
        set(value) = prefs.edit().putFloat("drift_s3_steer", value).apply()
    var driftSuspRaise: Float
        get() = prefs.getFloat("drift_s4_raise", 7f)
        set(value) = prefs.edit().putFloat("drift_s4_raise", value).apply()
    var driftHandbrake: Float
        get() = prefs.getFloat("drift_s5_hb", 10f)
        set(value) = prefs.edit().putFloat("drift_s5_hb", value).apply()
    var driftSuspForce: Float
        get() = prefs.getFloat("drift_s6_susp", 10f)
        set(value) = prefs.edit().putFloat("drift_s6_susp", value).apply()

    // Wheelie sliders
    var wheelieForce: Float
        get() = prefs.getFloat("whl_s1_force", 18f)
        set(value) = prefs.edit().putFloat("whl_s1_force", value).apply()
    var wheelieAccel: Float
        get() = prefs.getFloat("whl_s2_accel", 5f)
        set(value) = prefs.edit().putFloat("whl_s2_accel", value).apply()
    var wheelieBrake: Float
        get() = prefs.getFloat("whl_s3_brake", 10f)
        set(value) = prefs.edit().putFloat("whl_s3_brake", value).apply()
    var wheelieSuspRaise: Float
        get() = prefs.getFloat("whl_s4_raise", 20f)
        set(value) = prefs.edit().putFloat("whl_s4_raise", value).apply()
    var wheelieSuspForce: Float
        get() = prefs.getFloat("whl_s5_susp", 14f)
        set(value) = prefs.edit().putFloat("whl_s5_susp", value).apply()

    // 4x4 sliders
    var offroadBrake: Float
        get() = prefs.getFloat("f4_s1_brake", 10f)
        set(value) = prefs.edit().putFloat("f4_s1_brake", value).apply()
    var offroadDriveBias: Float
        get() = prefs.getFloat("f4_s2_bias", 5f)
        set(value) = prefs.edit().putFloat("f4_s2_bias", value).apply()
    var offroadSuspRaise: Float
        get() = prefs.getFloat("f4_s3_raise", 18f)
        set(value) = prefs.edit().putFloat("f4_s3_raise", value).apply()
    var offroadSuspForce: Float
        get() = prefs.getFloat("f4_s4_susp", 7f)
        set(value) = prefs.edit().putFloat("f4_s4_susp", value).apply()
    var offroadMass: Float
        get() = prefs.getFloat("f4_s5_mass", 900f)
        set(value) = prefs.edit().putFloat("f4_s5_mass", value).apply()

    var trainerEnabled: Boolean
        get() = prefs.getBoolean("trainer_enabled", true)
        set(value) = prefs.edit().putBoolean("trainer_enabled", value).apply()

    var onboardingDone: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(value) = prefs.edit().putBoolean("onboarding_done", value).apply()

    var overlayPermGranted: Boolean
        get() = prefs.getBoolean("perm_overlay", true)
        set(value) = prefs.edit().putBoolean("perm_overlay", value).apply()

    var notifPermGranted: Boolean
        get() = prefs.getBoolean("perm_notif", true)
        set(value) = prefs.edit().putBoolean("perm_notif", value).apply()

    var favorites: Set<String>
        get() = prefs.getStringSet("favorites", setOf("pl_god", "ext_veh_fix_all", "tp_waypoint")) ?: emptySet()
        set(value) = prefs.edit().putStringSet("favorites", value).apply()

    var quickActions: List<String>
        get() {
            val raw = prefs.getString("quick_actions", "pl_god,ext_veh_fix_all,tp_waypoint") ?: ""
            return raw.split(",").filter { it.isNotBlank() }.ifEmpty { listOf("pl_god", "ext_veh_fix_all", "tp_waypoint") }
        }
        set(value) = prefs.edit().putString("quick_actions", value.joinToString(",")).apply()

    var touchThemeId: String
        get() = prefs.getString("touch_theme", "kontur") ?: "kontur"
        set(value) = prefs.edit().putString("touch_theme", value).apply()

    var menuPosition: Int // 0 = Center, 1 = Left, 2 = Right
        get() = prefs.getInt("menu_pos", 0)
        set(value) = prefs.edit().putInt("menu_pos", value).apply()

    fun resetAll() {
        prefs.edit().clear().apply()
    }
}
