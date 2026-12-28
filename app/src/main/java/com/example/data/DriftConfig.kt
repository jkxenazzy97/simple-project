package com.example.data

import android.view.KeyEvent
import kotlin.math.abs

enum class HandlingMode(val id: String, val label: String, val subtitle: String) {
    OFF("off", "OFF", "Handling asli kendaraan"),
    DRIFT("drift", "Drift", "Slide & sudut kemudi lebar"),
    WHEELIE("wheelie", "Wheelie", "Angkat roda depan & torsi"),
    OFFROAD_4X4("4x4", "4x4", "Suspensi tinggi & massa berat");

    companion object {
        fun fromId(id: String): HandlingMode = entries.firstOrNull { it.id == id } ?: OFF
    }
}

enum class DriftHotkey(val label: String, val keyCode: Int) {
    F1("F1", KeyEvent.KEYCODE_F1),
    F2("F2", KeyEvent.KEYCODE_F2),
    F3("F3", KeyEvent.KEYCODE_F3),
    F4("F4", KeyEvent.KEYCODE_F4),
    F5("F5", KeyEvent.KEYCODE_F5),
    F6("F6", KeyEvent.KEYCODE_F6),
    F7("F7", KeyEvent.KEYCODE_F7),
    F8("F8", KeyEvent.KEYCODE_F8),
    F9("F9", KeyEvent.KEYCODE_F9),
    F10("F10", KeyEvent.KEYCODE_F10),
    F11("F11", KeyEvent.KEYCODE_F11),
    F12("F12", KeyEvent.KEYCODE_F12);

    companion object {
        fun fromLabel(label: String): DriftHotkey = entries.firstOrNull { it.label == label } ?: F5
        fun fromKeyCode(code: Int): DriftHotkey? = entries.firstOrNull { it.keyCode == code }
    }
}

data class DriftSliders(
    val tractionCurveLateral: Float = 5f, // 0..20 (default 5)
    val driveBias: Float = 0f,            // 0..10 (RWD..AWD..FWD, default 0)
    val maxSteerAngle: Float = 60f,       // 40..90 deg (default 60)
    val suspensionRaise: Float = 7f,      // 0..20 (default 7)
    val handbrakeForce: Float = 10f,      // 0..20 (default 10)
    val suspensionForce: Float = 10f      // 0..20 (default 10)
)

data class WheelieSliders(
    val wheelieForce: Float = 18f,        // 0..18 (default 18)
    val accelerationForce: Float = 5f,    // 0..10 (default 5)
    val brakeForce: Float = 10f,          // 0..20 (default 10)
    val suspensionRaise: Float = 20f,     // 0..20 (default 20)
    val suspensionForce: Float = 14f      // 0..20 (default 14)
)

data class FourByFourSliders(
    val brakeForce: Float = 10f,          // 0..20 (default 10)
    val driveBias: Float = 5f,            // 0..10 (default 5)
    val suspensionRaise: Float = 18f,     // 0..20 (default 18)
    val suspensionForce: Float = 7f,      // 0..20 (default 7)
    val mass: Float = 900f                // 100..1000 (default 900)
)

data class DriftConfig(
    val mode: HandlingMode = HandlingMode.OFF,
    val lastActiveMode: HandlingMode = HandlingMode.DRIFT,
    val hotkey: DriftHotkey = DriftHotkey.F5,
    val reduceDamage: Boolean = false,
    val drift: DriftSliders = DriftSliders(),
    val wheelie: WheelieSliders = WheelieSliders(),
    val fourByFour: FourByFourSliders = FourByFourSliders(),
    val activeVehicleModel: String = "ELEGY",
    val backupModels: Set<String> = emptySet(),
    val appliedFieldCount: Int = 0
) {
    /**
     * Exact CHandlingData field map computed from the formulas in DRIFT_untuk_AI_Studio.md.
     * Note: Offsets documented as reference from GTA5 Dr!ft 3.9; applied safely through
     * trainer handling API (SET_VEHICLE_HANDLING_FLOAT / CHandlingData) in Story Mode only.
     */
    fun computeHandlingFields(): LinkedHashMap<String, Float> {
        val dmg = if (reduceDamage) 0.0f else 1.0f
        return when (mode) {
            HandlingMode.OFF -> linkedMapOf()
            HandlingMode.DRIFT -> linkedMapOf(
                "fMass" to 2000.0f,
                "fInitialDragCoeff" to 0.00062f,
                "fPercentSubmerged" to 85.0f,
                "vecCentreOfMassOffset.x" to 0.0f,
                "vecCentreOfMassOffset.y" to 0.0f,
                "vecCentreOfMassOffset.z" to 0.0f,
                "vecInertiaMultiplier.x" to 1.2f,
                "vecInertiaMultiplier.y" to 1.2f,
                "vecInertiaMultiplier.z" to 1.6f,
                "fDriveBiasFront" to (drift.driveBias / 2.0f),
                "fDriveBiasRear" to ((10.0f - drift.driveBias) / 2.0f),
                "fInitialDriveForce" to 5.43f,
                "fDriveInertia" to 1.3f,
                "fClutchChangeRateScaleUpShift" to 1.6f,
                "fClutchChangeRateScaleDownShift" to 1.6f,
                "fBrakeForce" to 1.5f,
                "fBrakeBiasFront" to 0.55f,
                "fHandBrakeForce" to (drift.handbrakeForce / 10.0f),
                "fSteeringLock" to (drift.maxSteerAngle / 57.2958f),
                "fTractionCurveMax" to 0.9f,
                "fTractionCurveMin" to (1.0f + drift.tractionCurveLateral / 20.0f),
                "fTractionCurveLateral" to 2.79f,
                "fTractionLossMult" to 1.0f,
                "fLowSpeedTractionLossMult" to 1.0f,
                "fCamberStiffnesss" to 0.0f,
                "fTractionSpringDeltaMax" to 0.15f,
                "fSuspensionForce" to (drift.suspensionForce / 4.0f),
                "fSuspensionCompDamp" to 0.18f,
                "fSuspensionReboundDamp" to 0.28f,
                "fSuspensionUpperLimit" to 0.1f,
                "fSuspensionLowerLimit" to -0.16f,
                "fSuspensionRaise" to ((drift.suspensionRaise - 10.0f) / 200.0f),
                "fSuspensionBiasFront" to 1.0f,
                "fAntiRollBarForce" to 0.5f,
                "fAntiRollBarBiasFront" to 0.94f,
                "fRollCentreHeightFront" to 0.2f,
                "fRollCentreHeightRear" to 0.25f,
                "fCollisionDamageMult" to dmg,
                "fDeformationDamageMult" to dmg,
                "fWeaponDamageMult" to 1.0f,
                "fEngineDamageMult" to 1.5f,
                "fPetrolTankVolume" to 65.0f
            )
            HandlingMode.WHEELIE -> linkedMapOf(
                "fMass" to 1000.0f,
                "fInitialDragCoeff" to 0.0008f,
                "fPercentSubmerged" to 85.0f,
                "vecCentreOfMassOffset.x" to 0.0f,
                "vecCentreOfMassOffset.y" to 0.05f,
                "vecCentreOfMassOffset.z" to 0.0f,
                "vecInertiaMultiplier.x" to 1.0f,
                "vecInertiaMultiplier.y" to 1.6f,
                "vecInertiaMultiplier.z" to 1.8f,
                "fDriveBiasFront" to 0.0f,
                "fDriveBiasRear" to wheelie.accelerationForce,
                "fInitialDriveForce" to 5.45f,
                "fDriveInertia" to 5.0f,
                "fClutchChangeRateScaleUpShift" to 0.9f,
                "fClutchChangeRateScaleDownShift" to 1.9f,
                "fBrakeForce" to (wheelie.brakeForce / 25.0f),
                "fBrakeBiasFront" to 0.65f,
                "fHandBrakeForce" to 0.8f,
                "fSteeringLock" to 0.69813f,
                "fTractionCurveMax" to 2.05f,
                "fTractionCurveMin" to 1.85f,
                "fTractionCurveLateral" to 42.5f,
                "fTractionLossMult" to 0.9f,
                "fLowSpeedTractionLossMult" to 1.0f,
                "fCamberStiffnesss" to 0.0f,
                "fTractionSpringDeltaMax" to 0.13f,
                "fSuspensionForce" to (wheelie.suspensionForce / 4.0f),
                "fSuspensionCompDamp" to 0.06f,
                "fSuspensionReboundDamp" to 0.1f,
                "fSuspensionUpperLimit" to 0.13f,
                "fSuspensionLowerLimit" to -0.1f,
                "fSuspensionRaise" to ((wheelie.suspensionRaise - 10.0f) / 200.0f),
                "fSuspensionBiasFront" to ((20.0f - wheelie.wheelieForce) / 20.0f),
                "fAntiRollBarForce" to 0.009f,
                "fAntiRollBarBiasFront" to 1.0f,
                "fRollCentreHeightFront" to 0.65f,
                "fRollCentreHeightRear" to 0.003f,
                "fCollisionDamageMult" to dmg,
                "fDeformationDamageMult" to dmg,
                "fWeaponDamageMult" to 1.0f,
                "fEngineDamageMult" to 1.5f,
                "fPetrolTankVolume" to 65.0f
            )
            HandlingMode.OFFROAD_4X4 -> linkedMapOf(
                "fMass" to fourByFour.mass,
                "fDriveBiasFront" to (fourByFour.driveBias / 5.0f),
                "fDriveBiasRear" to ((10.0f - fourByFour.driveBias) / 5.0f),
                "fBrakeForce" to (fourByFour.brakeForce / 25.0f),
                "fSuspensionForce" to (fourByFour.suspensionForce / 4.0f),
                "fSuspensionUpperLimit" to 0.3f,
                "fSuspensionLowerLimit" to -0.3f,
                "fSuspensionRaise" to ((fourByFour.suspensionRaise - 10.0f) / 80.0f),
                "fSuspensionBiasFront" to 0.9f,
                "fCollisionDamageMult" to dmg,
                "fDeformationDamageMult" to dmg
            )
        }
    }

    /** Short key summary for the Trainer live preview card. */
    fun previewPairs(): List<Pair<String, String>> {
        val m = computeHandlingFields()
        if (m.isEmpty()) return emptyList()
        val keys = when (mode) {
            HandlingMode.DRIFT -> listOf(
                "fTractionCurveMin", "fDriveBiasFront", "fDriveBiasRear",
                "fSteeringLock", "fHandBrakeForce", "fSuspensionForce",
                "fSuspensionRaise", "fCollisionDamageMult"
            )
            HandlingMode.WHEELIE -> listOf(
                "fSuspensionBiasFront", "fDriveBiasRear", "fBrakeForce",
                "fSuspensionRaise", "fSuspensionForce", "fCollisionDamageMult"
            )
            HandlingMode.OFFROAD_4X4 -> listOf(
                "fMass", "fDriveBiasFront", "fDriveBiasRear",
                "fBrakeForce", "fSuspensionRaise", "fSuspensionForce",
                "fCollisionDamageMult"
            )
            HandlingMode.OFF -> emptyList()
        }
        return keys.mapNotNull { k ->
            val v = m[k] ?: return@mapNotNull null
            val formatted = when {
                k == "fMass" -> "%.0f".format(v)
                abs(v) < 0.01f && v != 0f -> "%.4f".format(v)
                else -> "%.3f".format(v)
            }
            k to formatted
        }
    }
}

/**
 * Per-model original handling backup store.
 * Guarantees backups are never overwritten by modified Drift/Wheelie/4x4 values.
 */
object HandlingBackupStore {
    private val originalByModel = mutableMapOf<String, Map<String, Float>>()

    private fun stockTemplateFor(model: String): Map<String, Float> {
        val upper = model.uppercase()
        return linkedMapOf(
            "fMass" to if (upper.contains("SAND")) 2600f else 1350f,
            "fInitialDragCoeff" to 0.00095f,
            "fPercentSubmerged" to 85.0f,
            "vecCentreOfMassOffset.x" to 0.0f,
            "vecCentreOfMassOffset.y" to 0.0f,
            "vecCentreOfMassOffset.z" to -0.05f,
            "vecInertiaMultiplier.x" to 1.0f,
            "vecInertiaMultiplier.y" to 1.0f,
            "vecInertiaMultiplier.z" to 1.0f,
            "fDriveBiasFront" to 0.0f,
            "fDriveBiasRear" to 1.0f,
            "fInitialDriveForce" to 0.34f,
            "fDriveInertia" to 1.0f,
            "fClutchChangeRateScaleUpShift" to 2.2f,
            "fClutchChangeRateScaleDownShift" to 2.2f,
            "fBrakeForce" to 0.9f,
            "fBrakeBiasFront" to 0.55f,
            "fHandBrakeForce" to 0.6f,
            "fSteeringLock" to 0.61087f,
            "fTractionCurveMax" to 2.45f,
            "fTractionCurveMin" to 2.15f,
            "fTractionCurveLateral" to 22.5f,
            "fTractionLossMult" to 1.0f,
            "fLowSpeedTractionLossMult" to 1.0f,
            "fCamberStiffnesss" to 0.0f,
            "fTractionSpringDeltaMax" to 0.15f,
            "fSuspensionForce" to 2.4f,
            "fSuspensionCompDamp" to 1.3f,
            "fSuspensionReboundDamp" to 2.0f,
            "fSuspensionUpperLimit" to 0.10f,
            "fSuspensionLowerLimit" to -0.10f,
            "fSuspensionRaise" to 0.0f,
            "fSuspensionBiasFront" to 0.5f,
            "fAntiRollBarForce" to 0.8f,
            "fAntiRollBarBiasFront" to 0.5f,
            "fRollCentreHeightFront" to 0.3f,
            "fRollCentreHeightRear" to 0.3f,
            "fCollisionDamageMult" to 1.0f,
            "fDeformationDamageMult" to 1.0f,
            "fWeaponDamageMult" to 1.0f,
            "fEngineDamageMult" to 1.5f,
            "fPetrolTankVolume" to 65.0f
        )
    }

    /** Captures original stock values ONCE per model — never overwrites an existing backup. */
    fun ensureBackup(model: String): Map<String, Float> {
        val key = model.uppercase()
        return originalByModel.getOrPut(key) { stockTemplateFor(key) }
    }

    fun restore(model: String): Map<String, Float>? {
        return originalByModel[model.uppercase()]
    }

    fun backedUpModels(): Set<String> = originalByModel.keys.toSet()

    fun clearAll() {
        originalByModel.clear()
    }
}
