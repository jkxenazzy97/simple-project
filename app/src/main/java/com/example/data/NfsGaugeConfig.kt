package com.example.data

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * Mirrors NFSgauge.ini v2.63.2 settings verbatim so users can configure all
 * 4 skins (NFS: Hot Pursuit 2, NFS: 2015, Modern, Custom yahiba), units, scale,
 * transparency, night lights, shift indicators, blinkers, and vehicle filters.
 */
enum class NfsSkinId(val id: Int, val label: String) {
    HP2(1, "NFS: Hot Pursuit 2"),
    NFS2015(2, "NFS: 2015"),
    MODERN(3, "Modern"),
    CUSTOM(4, "Custom (yahiba)");

    companion object {
        fun fromId(id: Int): NfsSkinId = entries.firstOrNull { it.id == id } ?: HP2
    }
}

enum class NfsSpeedUnit(val id: Int, val label: String, val multiplierFromKmh: Float) {
    MPH(0, "MPH", 0.621371f),
    KMH(1, "KM/H", 1.0f),
    MS(2, "M/S", 0.277778f);

    companion object {
        fun fromId(id: Int): NfsSpeedUnit = entries.firstOrNull { it.id == id } ?: KMH
    }
}

enum class NfsBlinkerState {
    OFF, LEFT, RIGHT, HAZARD
}

data class NfsGaugeConfig(
    val skinId: NfsSkinId = NfsSkinId.HP2,
    val speedUnit: NfsSpeedUnit = NfsSpeedUnit.KMH,
    val scalePercent: Int = 100,          // maps NFSgauge.ini scale=1000.0 (50..150%)
    val transparencyPercent: Int = 85,    // maps NFSgauge.ini transparency_percent (20..100%)
    val posX: Float = 0.86f,              // normalized horizontal position (0f..1f)
    val posY: Float = 0.82f,              // normalized vertical position (0f..1f)
    val lockPosition: Boolean = false,    // lock dragging while driving
    val nightLight: Boolean = false,      // maps enable_night_light
    val enableMaxRedSpeed: Boolean = true,
    val enableCustomBg: Boolean = false,
    val shiftIndicators: Boolean = true,
    val shiftAssist: Boolean = false,
    val blinkersEnabled: Boolean = false,
    val hideOutsideVehicle: Boolean = true,
    val inVehicle: Boolean = true,        // mock state: toggled via Test Drive or HUD menu
    val demoDriveActive: Boolean = false, // animated RPM/gear/speed preview
    val blinkerState: NfsBlinkerState = NfsBlinkerState.OFF,
    val engineHealth: Float = 1.0f,       // 0.0f..1.0f -> 5 steps (rc3..rc7 / custom_health_0..4)
    val speedKmh: Float = 0f,
    val rpm: Float = 0.8f,                // 0.0f..10.0f (x1000 RPM)
    val gear: String = "P",               // P / R / N / 1..6
    val shiftUpActive: Boolean = false,
    val shiftDownActive: Boolean = false,
    val isTopSpeed: Boolean = false,
    val customAssetCount: Int = 0
)

/**
 * Loads user-copied transparent PNG assets from app-external folder:
 *   <externalFilesDir>/NFSgauge/NFSgauge_rc1.png ... NFSgauge_rc20.png
 *   <externalFilesDir>/NFSgauge/custom_NFSgauge/custom_*.png
 * Zero broad storage permissions required (uses app-specific external files dir).
 */
data class NfsGaugeAssets(
    val baseDirPath: String,
    val bitmaps: Map<String, ImageBitmap> = emptyMap()
) {
    operator fun get(name: String): ImageBitmap? = bitmaps[name]
    val hasAnyCustomPng: Boolean get() = bitmaps.isNotEmpty()
}

object NfsGaugeAssetLoader {
    private val coreNames = listOf(
        "NFSgauge_rc1.png", "NFSgauge_rc2.png", "NFSgauge_rc3.png", "NFSgauge_rc4.png",
        "NFSgauge_rc5.png", "NFSgauge_rc6.png", "NFSgauge_rc7.png", "NFSgauge_rc8.png",
        "NFSgauge_rc9.png", "NFSgauge_rc10.png", "NFSgauge_rc11.png", "NFSgauge_rc12.png",
        "NFSgauge_rc13.png", "NFSgauge_rc14.png", "NFSgauge_rc15.png", "NFSgauge_rc16.png",
        "NFSgauge_rc17.png", "NFSgauge_rc18.png", "NFSgauge_rc19.png", "NFSgauge_rc20.png"
    )
    private val customNames = listOf(
        "custom_background.png", "custom_background_night.png",
        "custom_health_0.png", "custom_health_1.png", "custom_health_2.png",
        "custom_health_3.png", "custom_health_4.png",
        "custom_needle.png", "custom_skeleton.png"
    )

    fun folderFor(context: Context): File {
        val root = context.getExternalFilesDir(null) ?: context.filesDir
        return File(root, "NFSgauge").apply {
            if (!exists()) mkdirs()
            val custom = File(this, "custom_NFSgauge")
            if (!custom.exists()) custom.mkdirs()
        }
    }

    fun load(context: Context): NfsGaugeAssets {
        val dir = folderFor(context)
        val customDir = File(dir, "custom_NFSgauge")
        val loaded = mutableMapOf<String, ImageBitmap>()

        coreNames.forEach { fileName ->
            val f = File(dir, fileName)
            if (f.exists() && f.isFile) {
                runCatching {
                    BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap()
                }.getOrNull()?.let { loaded[fileName] = it }
            }
        }
        customNames.forEach { fileName ->
            val f = File(customDir, fileName).takeIf { it.exists() && it.isFile }
                ?: File(dir, fileName).takeIf { it.exists() && it.isFile }
            if (f != null) {
                runCatching {
                    BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap()
                }.getOrNull()?.let { loaded[fileName] = it }
            }
        }
        return NfsGaugeAssets(baseDirPath = dir.absolutePath, bitmaps = loaded)
    }

    fun healthStep(health: Float): Int = when {
        health <= 0.05f -> 0
        health <= 0.25f -> 1
        health <= 0.50f -> 2
        health <= 0.75f -> 3
        else -> 4
    }
}
