package com.example.data

import androidx.compose.ui.graphics.Color

data class ShvPluginRecord(
    val fileName: String,
    val title: String,
    val kind: Int,
    val sha256: String,
    val note: String,
    val installed: Boolean = false,
    val active: Boolean = false
)

data class TouchButtonTheme(
    val id: String,
    val label: String,
    val ringColor: Color,
    val fillColor: Color,
    val dashed: Boolean = false
)

data class SaveSlotRecord(
    val id: String,
    val fileName: String,
    val title: String,
    val folder: String, // "userdata" or "sandbox_userdata"
    val progressPct: Int,
    val updatedAt: String,
    val isBackup: Boolean = false
)

data class GameCliSettings(
    val presetName: String = "KUSTOM",
    val graphicsLevel: String = "BAWAAN",
    val textureQuality: String = "BAWAAN SANGAT TINGGI",
    val androidQuality: Int = 2,
    val androidGfx: Int = 3,
    val globalLod: Float = 1.0f,
    val width: Int = 1600,
    val height: Int = 720,
    val fpsTarget: Int = 60,
    val noVsync: Boolean = true,
    val noAffinity: Boolean = true,
    val vulkanDriver: String = "System Default",
    val extraCommandLine: String = "-norestrictions -noprecache"
) {
    fun buildArgsPreview(): String {
        val parts = mutableListOf(
            "-androidQuality=$androidQuality",
            "-androidGfx=$androidGfx",
            "-globalLOD=${"%.1f".format(globalLod)}",
            "-textureQuality=${if (textureQuality.contains("TINGGI")) 2 else 1}",
            "-width=$width",
            "-height=$height",
            "-androidFpsTarget=$fpsTarget"
        )
        if (noVsync) parts.add("-androidNoVSync")
        if (noAffinity) parts.add("-androidNoAffinity")
        if (extraCommandLine.isNotBlank()) parts.add(extraCommandLine.trim())
        return parts.joinToString(" ")
    }
}

data class GamepadConfigState(
    val enabled: Boolean = true,
    val openCombo: String = "LB + RB + DPAD_DOWN",
    val blockInputWhenOpen: Boolean = true,
    val stickSensitivity: Float = 1.0f,
    val analogTriggerMode: Boolean = true,
    val triggerSlots: List<String> = listOf(
        "Slot 1: Kebal",
        "Slot 2: Perbaiki",
        "Slot 3: Titik peta",
        "Slot 4: FreeCam",
        "Slot 5: Nitrous",
        "Slot 6: Slow-Mo",
        "Slot 7: Hapus Polisi",
        "Slot 8: Cuaca Cerah"
    )
)

data class UpdateFileItem(
    val path: String,
    val bytes: Long,
    val sha256Short: String,
    val verified: Boolean
)

object AuxiliaryData {
    // 5 exact whitelisted SHV ARM64 plugins & SHA-256 hashes from D4 Trainer 3.1 audit
    val defaultPlugins = listOf(
        ShvPluginRecord(
            fileName = "mapreveal_shv.so",
            title = "Map Reveal SHV",
            kind = 1,
            sha256 = "6cdf82d295caf91c031ed58d992dad295ec4a3bf4a159ecbe7042bc515cd82db",
            note = "Membuka kabut peta offline secara instan (simulasi).",
            installed = true,
            active = true
        ),
        ShvPluginRecord(
            fileName = "DynamicTrafficColors.so",
            title = "Dynamic Traffic Colors",
            kind = 2,
            sha256 = "7023e694bb48637f8e665c0d82b5a65fe8060565059fda545e613699b9f36503",
            note = "Variasi warna kendaraan lalu lintas lebih hidup.",
            installed = true,
            active = false
        ),
        ShvPluginRecord(
            fileName = "KillCamera.so",
            title = "Kill Camera",
            kind = 3,
            sha256 = "0ea747677bbc6512e1d4a33e5043b2316c9a16199a7487b022c95341a612537d",
            note = "Membutuhkan helper ABI libd4pedabi.so (kind 3).",
            installed = false,
            active = false
        ),
        ShvPluginRecord(
            fileName = "GameplayFixesV.so",
            title = "Gameplay Fixes V",
            kind = 4,
            sha256 = "13e521cbb2c859ede441335b798e32fe2f149c761faead7458144e46ccd60857",
            note = "Perbaikan kualitas hidup single-player Story mode.",
            installed = false,
            active = false
        ),
        ShvPluginRecord(
            fileName = "Tetikciler.so",
            title = "Tetikciler",
            kind = 5,
            sha256 = "ed552538118501710301b30b256baff1252094807a73a09bffd72f899da535ba",
            note = "Menggunakan konfigurasi Tetikciler.ini (nilai 1–4).",
            installed = false,
            active = false
        )
    )

    // Exact 14 touch button themes from Screenshot 4 (Kontrol sentuh)
    val touchThemes = listOf(
        TouchButtonTheme("default", "Default", Color(0xFF334155), Color(0xFF0B0E14)),
        TouchButtonTheme("transparan", "Transparan", Color(0x80FFFFFF), Color.Transparent, dashed = true),
        TouchButtonTheme("kontur", "Kontur", Color(0xFF0A84FF), Color(0xFF0C1524)),
        TouchButtonTheme("horizon", "Horizon", Color(0xFF64D2FF), Color(0xFF0F1B2E)),
        TouchButtonTheme("arc", "Arc", Color(0xFF38BDF8), Color(0xFF0E1D34)),
        TouchButtonTheme("mono", "Mono", Color(0xFFCBD5E1), Color(0xFF18181B)),
        TouchButtonTheme("pulse", "Pulse", Color(0xFFFB7185), Color(0xFF36141A)),
        TouchButtonTheme("bloom", "Bloom", Color(0xFFC084FC), Color(0xFF341F54)),
        TouchButtonTheme("volt", "Volt", Color(0xFFA3E635), Color(0xFF182610)),
        TouchButtonTheme("ink", "Ink", Color(0xFFF5E6C8), Color(0xFFE7D7B9)),
        TouchButtonTheme("ion", "Ion", Color(0xFF60A5FA), Color(0xFF142742)),
        TouchButtonTheme("flare", "Flare", Color(0xFFFB923C), Color(0xFF382012)),
        TouchButtonTheme("vice", "Vice", Color(0xFFF472B6), Color(0xFF2D193D)),
        TouchButtonTheme("reactor", "Reactor", Color(0xFF86EFAC), Color(0xFF11261E))
    )

    // Sample local saves (Story vs Sandbox 100% separation)
    val sampleSaves = listOf(
        SaveSlotRecord("s1", "SGTA50000", "Sandbox 100% Template", "sandbox_userdata", 100, "Bawaan • 568 KB"),
        SaveSlotRecord("s2", "SGTA50001", "Prologue — Ludendorff", "userdata", 12, "Mock Story • 542 KB"),
        SaveSlotRecord("s3", "SGTA50002", "Mid Story — Blitz Play", "userdata", 54, "Mock Story • 578 KB"),
        SaveSlotRecord("b1", "SGTA50000.bak", "Backup Sandbox Awal", "sandbox_userdata", 100, "Cadangan • 568 KB", isBackup = true)
    )

    val graphicsPresets = listOf("KUSTOM", "LOWEST", "PERFORMANCE", "BALANCED", "QUALITY", "ULTRA")
    val vulkanDrivers = listOf("System Default", "Turnip v25 (Mock)", "Qualcomm Adreno (Mock)", "Mesa Zink (Mock)")

    val sampleReleaseJson = """
{
  "schema": 1,
  "gameApp": "https://example.invalid/releases/simple-project.apk",
  "apk": {
    "url": "https://example.invalid/releases/simple-project.apk",
    "versionCode": 1,
    "build": 1797820442
  },
  "files": [
    { "path": "update.rpf", "bytes": 1245184000, "sha256": "placeholder_sha256_verify_01" },
    { "path": "pipeline-seed.list", "bytes": 2080524, "sha256": "placeholder_sha256_verify_02" }
  ]
}
""".trimIndent()

    val sampleUpdateFiles = listOf(
        UpdateFileItem("update.rpf", 1245184000L, "e49b10c…a721", true),
        UpdateFileItem("pipeline-seed.list", 2080524L, "4756504…6954", true),
        UpdateFileItem("sandbox_save/SGTA50000", 576216L, "9c8d04f…331a", true)
    )
}
