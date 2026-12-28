package com.example.data

import android.view.KeyEvent

/**
 * Verified GTA V / ScriptHookVDotNet INPUT_SCRIPT_* control IDs for gamepad NOS trigger.
 * Matches RealisticNitro.ini:
 *   PadNitroKey=ScriptPadRight (235)
 *   SecondPadNitroKey=ScriptRDown (223)
 * Single-button mode: set padKey1 == padKey2.
 */
enum class NosGamepadButton(
    val scriptName: String,
    val controlId: Int,
    val label: String,
    val keyCode: Int
) {
    DPAD_RIGHT("ScriptPadRight", 235, "D-Pad →", KeyEvent.KEYCODE_DPAD_RIGHT),
    DPAD_LEFT("ScriptPadLeft", 234, "D-Pad ←", KeyEvent.KEYCODE_DPAD_LEFT),
    DPAD_UP("ScriptPadUp", 232, "D-Pad ↑", KeyEvent.KEYCODE_DPAD_UP),
    DPAD_DOWN("ScriptPadDown", 233, "D-Pad ↓", KeyEvent.KEYCODE_DPAD_DOWN),
    A("ScriptRDown", 223, "A / ×", KeyEvent.KEYCODE_BUTTON_A),
    B("ScriptRRight", 225, "B / ○", KeyEvent.KEYCODE_BUTTON_B),
    X("ScriptRLeft", 224, "X / □", KeyEvent.KEYCODE_BUTTON_X),
    Y("ScriptRUp", 222, "Y / △", KeyEvent.KEYCODE_BUTTON_Y),
    LB("ScriptLB", 226, "LB / L1", KeyEvent.KEYCODE_BUTTON_L1),
    RB("ScriptRB", 227, "RB / R1", KeyEvent.KEYCODE_BUTTON_R1),
    LS("ScriptLS", 230, "L3 / LS", KeyEvent.KEYCODE_BUTTON_THUMBL),
    RS("ScriptRS", 231, "R3 / RS", KeyEvent.KEYCODE_BUTTON_THUMBR);

    companion object {
        fun fromControlId(id: Int, fallback: NosGamepadButton): NosGamepadButton =
            entries.firstOrNull { it.controlId == id } ?: fallback

        fun fromAndroidKeyCode(keyCode: Int): NosGamepadButton? =
            entries.firstOrNull { it.keyCode == keyCode }
    }
}

data class NosConfig(
    val enabled: Boolean = false,           // Default OFF (sesuai spesifikasi)
    val tankLevel: Float = 1.0f,            // 0.0..1.0
    val tankSize: Int = 1,                  // 1..10 (pembagi laju 0.015 tiap 40ms)
    val boostForcePercent: Int = 100,       // 50..250% (100% -> EngineMultiplier 5.0f)
    val engineMultiplier: Float = 5.0f,     // SET_VEHICLE_ENGINE_TORQUE_MULTIPLIER
    val autoRecharge: Boolean = true,
    val screenEffect: Boolean = true,       // RaceTurbo
    val exhaustEffect: Boolean = true,      // core / veh_backfire pada exhaust..exhaust_7
    val engineDamage: Boolean = false,      // Kurangi engine health saat boost jika upgrade rendah
    val isBoosting: Boolean = false,
    val isCooldown: Boolean = false,
    val cooldownRemainingMs: Int = 0,
    // Gamepad trigger (RealisticNitro IsControlPressed(2, key1) && IsControlPressed(2, key2))
    val gamepadEnabled: Boolean = true,
    val padKey1: NosGamepadButton = NosGamepadButton.DPAD_RIGHT, // 235
    val padKey2: NosGamepadButton = NosGamepadButton.A,          // 223
    val gamepadHeldNow: Boolean = false,
    // Penempatan bebas (struktur sama dengan Speedometer NFSgauge)
    val posX: Float = 0.72f,
    val posY: Float = 0.84f,
    val lockPosition: Boolean = false,
    val scalePercent: Int = 100,            // 55..145%
    val transparencyPercent: Int = 92       // 25..100%
) {
    val effectiveTorqueMultiplier: Float
        get() = engineMultiplier * (boostForcePercent / 100f)

    val isSingleButtonPad: Boolean
        get() = padKey1 == padKey2

    val gamepadComboLabel: String
        get() = if (isSingleButtonPad) padKey1.label else "${padKey1.label} + ${padKey2.label}"

    val nativeControlCheck: String
        get() = if (isSingleButtonPad) {
            "IsControlPressed(2, ${padKey1.controlId})"
        } else {
            "IsControlPressed(2, ${padKey1.controlId}) && (2, ${padKey2.controlId})"
        }

    companion object {
        const val TICK_MS = 40L
        const val VARIATION_STEP = 0.015f
        const val COOLDOWN_MS = 2000
        const val NATIVE_TORQUE_HASH = "0xB59E4BD37AE292DB"
        const val NATIVE_BOOST_ACTIVE_HASH = "0x4A04DE7CAB2739A1"
        const val SCREEN_EFFECT_NAME = "RaceTurbo"
        const val PARTICLE_ASSET = "core"
        const val PARTICLE_NAME = "veh_backfire"
        val EXHAUST_BONES = listOf(
            "exhaust", "exhaust_2", "exhaust_3", "exhaust_4",
            "exhaust_5", "exhaust_6", "exhaust_7"
        )
    }
}
