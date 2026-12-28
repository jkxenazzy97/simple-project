package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class TrainerThemeId(val displayName: String, val isDark: Boolean) {
    IOS_GLASS("iOS 27 Glass", true),
    OBSIDIAN("Obsidian", true),
    ARCTIC("Arctic Blue", true),
    MONOCHROME("Titanium", true),
    VIOLET_PULSE("Violet", true),
    DARK("Midnight", true),
    EMERALD("Emerald", true),
    LIGHT("Light Glass", false)
}

enum class BackgroundPresetId(val labelId: String, val labelEn: String) {
    HOLD_NEUTRAL("Tahan (Netral)", "Hold (Neutral)"),
    OBSIDIAN_MESH("Obsidian Halus", "Soft Obsidian"),
    COSMIC_PLUM("Plum Malam", "Night Plum"),
    ABYSSAL_CYAN("Sapphire Dalam", "Deep Sapphire"),
    STUDIO_SLATE("Slate Studio", "Studio Slate")
}

enum class TrainerWallpaperPreset(val labelId: String, val labelEn: String) {
    TRANSPARENT("Transparan Pure", "Pure Transparent"),
    GLASS_NEUTRAL("Kaca Netral", "Neutral Glass"),
    SMOKED_DARK("Gelap Smoked", "Smoked Dark"),
    SILVER_MIST("Kabut Perak", "Silver Mist"),
    CRYSTAL_ART("Karya Kristal", "Crystal Art")
}

data class SwatchOption(val id: String, val label: String, val hex: Long, val onHex: Long)

object GlassColorSwatches {
    val toggleColors = listOf(
        SwatchOption("ios_green", "iOS Green", 0xFF30D158, 0xFF06210E),
        SwatchOption("silver", "Silver", 0xFFE5E7EB, 0xFF111318),
        SwatchOption("ios_blue", "Blue", 0xFF0A84FF, 0xFFFFFFFF),
        SwatchOption("indigo", "Indigo", 0xFF5E5CE6, 0xFFFFFFFF),
        SwatchOption("violet", "Violet", 0xFFBF5AF2, 0xFFFFFFFF),
        SwatchOption("coral", "Coral", 0xFFFF453A, 0xFFFFFFFF),
        SwatchOption("amber", "Amber", 0xFFFF9F0A, 0xFF1E1302),
        SwatchOption("mint", "Ice", 0xFF64D2FF, 0xFF061B29)
    )

    val accentColors = listOf(
        SwatchOption("titanium", "Titanium", 0xFFF2F4F7, 0xFF0E1015),
        SwatchOption("graphite", "Graphite", 0xFFAEAEB2, 0xFF0D0E12),
        SwatchOption("ios_blue", "Blue", 0xFF0A84FF, 0xFFFFFFFF),
        SwatchOption("indigo", "Indigo", 0xFF5E5CE6, 0xFFFFFFFF),
        SwatchOption("violet", "Violet", 0xFFBF5AF2, 0xFFFFFFFF),
        SwatchOption("coral", "Coral", 0xFFFF453A, 0xFFFFFFFF),
        SwatchOption("amber", "Amber", 0xFFFF9F0A, 0xFF1E1302),
        SwatchOption("ios_green", "Green", 0xFF30D158, 0xFF06210E)
    )
}

data class TrainerPalette(
    val id: TrainerThemeId,
    val isDark: Boolean,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val glassBase: Color,
    val glassElevated: Color,
    val glassRail: Color,
    val glassHighlight: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val danger: Color,
    val warning: Color,
    val success: Color,
    val bannerTintStart: Color,
    val bannerTintEnd: Color
)

object TrainerPalettes {
    // Pure neutral Apple iOS 27 Liquid Glass — smoked obsidian + crystal silver, zero loud blue gradient
    val IosGlass = TrainerPalette(
        id = TrainerThemeId.IOS_GLASS,
        isDark = true,
        accent = Color(0xFFF2F4F7),          // Pure Titanium / Liquid Silver
        accentSecondary = Color(0xFFC7CBD4), // Soft Pearl Gray
        onAccent = Color(0xFF0D0F14),
        glassBase = Color(0xFF141519),       // Pure neutral smoked glass
        glassElevated = Color(0xFF1F2127),   // Frosted graphite card
        glassRail = Color(0xFF0D0E12),       // Deep neutral sidebar
        glassHighlight = Color(0xFFFFFFFF),  // Crisp white liquid refraction
        glassBorderTop = Color(0xB3FFFFFF),  // Pure specular white top lip
        glassBorderBottom = Color(0x28FFFFFF),
        textPrimary = Color(0xFFF7F8FA),
        textSecondary = Color(0xFFC4C8D0),
        textMuted = Color(0xFF838894),
        danger = Color(0xFFFF453A),          // iOS System Red
        warning = Color(0xFFFF9F0A),         // iOS System Orange
        success = Color(0xFF30D158),         // iOS System Green (semantic only)
        bannerTintStart = Color(0xFF1C1E24),
        bannerTintEnd = Color(0xFF0C0D11)
    )

    val VioletPulse = TrainerPalette(
        id = TrainerThemeId.VIOLET_PULSE,
        isDark = true,
        accent = Color(0xFFBF5AF2),          // iOS System Purple
        accentSecondary = Color(0xFF64D2FF),
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFF1A1626),
        glassElevated = Color(0xFF262038),
        glassRail = Color(0xFF120F1B),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0x88FFFFFF),
        glassBorderBottom = Color(0x28BF5AF2),
        textPrimary = Color(0xFFF6F4FF),
        textSecondary = Color(0xFFC9C1DF),
        textMuted = Color(0xFF8C84A8),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF2E2346),
        bannerTintEnd = Color(0xFF13111E)
    )

    val Obsidian = TrainerPalette(
        id = TrainerThemeId.OBSIDIAN,
        isDark = true,
        accent = Color(0xFFE5E7EB),          // Pure Liquid Silver
        accentSecondary = Color(0xFF94A3B8),
        onAccent = Color(0xFF0F172A),
        glassBase = Color(0xFF111216),
        glassElevated = Color(0xFF1C1E24),
        glassRail = Color(0xFF0A0B0E),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0x85FFFFFF),
        glassBorderBottom = Color(0x2694A3B8),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFCBD5E1),
        textMuted = Color(0xFF7E8B9B),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF272B33),
        bannerTintEnd = Color(0xFF0E1014)
    )

    val Arctic = TrainerPalette(
        id = TrainerThemeId.ARCTIC,
        isDark = true,
        accent = Color(0xFF5AC8FA),          // iOS System Cyan-Blue
        accentSecondary = Color(0xFF5E5CE6), // iOS System Indigo
        onAccent = Color(0xFF071A2B),
        glassBase = Color(0xFF0F1624),
        glassElevated = Color(0xFF182438),
        glassRail = Color(0xFF0A0F1A),
        glassHighlight = Color(0xFFF0F9FF),
        glassBorderTop = Color(0x90E0F2FE),
        glassBorderBottom = Color(0x305AC8FA),
        textPrimary = Color(0xFFF0F9FF),
        textSecondary = Color(0xFFBAE6FD),
        textMuted = Color(0xFF6F94B8),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF1A2B45),
        bannerTintEnd = Color(0xFF0B1220)
    )

    val Emerald = TrainerPalette(
        id = TrainerThemeId.EMERALD,
        isDark = true,
        accent = Color(0xFF30D158),
        accentSecondary = Color(0xFF64D2FF),
        onAccent = Color(0xFF06210E),
        glassBase = Color(0xFF0F1A14),
        glassElevated = Color(0xFF182B20),
        glassRail = Color(0xFF0A120D),
        glassHighlight = Color(0xFFECFFF2),
        glassBorderTop = Color(0x80D1FAE5),
        glassBorderBottom = Color(0x2E30D158),
        textPrimary = Color(0xFFECFDF5),
        textSecondary = Color(0xFFA7F3D0),
        textMuted = Color(0xFF6CA889),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF183024),
        bannerTintEnd = Color(0xFF0B1510)
    )

    val Monochrome = TrainerPalette(
        id = TrainerThemeId.MONOCHROME,
        isDark = true,
        accent = Color(0xFFF5F5F7),
        accentSecondary = Color(0xFFA1A1AA),
        onAccent = Color(0xFF18181B),
        glassBase = Color(0xFF161618),
        glassElevated = Color(0xFF242427),
        glassRail = Color(0xFF0E0E10),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0x78FFFFFF),
        glassBorderBottom = Color(0x22FFFFFF),
        textPrimary = Color(0xFFFAFAFA),
        textSecondary = Color(0xFFD4D4D8),
        textMuted = Color(0xFF8E8E96),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF2C2C30),
        bannerTintEnd = Color(0xFF111114)
    )

    val Dark = TrainerPalette(
        id = TrainerThemeId.DARK,
        isDark = true,
        accent = Color(0xFF5E5CE6),          // iOS System Indigo
        accentSecondary = Color(0xFF0A84FF),
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFF14151F),
        glassElevated = Color(0xFF1F2130),
        glassRail = Color(0xFF0D0E16),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0x7AFFFFFF),
        glassBorderBottom = Color(0x265E5CE6),
        textPrimary = Color(0xFFF2F4F8),
        textSecondary = Color(0xFFC5CBE0),
        textMuted = Color(0xFF7D859F),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF202236),
        bannerTintEnd = Color(0xFF0D0F18)
    )

    val Light = TrainerPalette(
        id = TrainerThemeId.LIGHT,
        isDark = false,
        accent = Color(0xFF007AFF),          // iOS Light System Blue
        accentSecondary = Color(0xFF5856D6), // iOS Light Indigo
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFFF2F4F8),
        glassElevated = Color(0xFFFFFFFF),
        glassRail = Color(0xFFE6EAF2),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0xE0FFFFFF),
        glassBorderBottom = Color(0x28007AFF),
        textPrimary = Color(0xFF111827),
        textSecondary = Color(0xFF374151),
        textMuted = Color(0xFF6B7280),
        danger = Color(0xFFFF3B30),
        warning = Color(0xFFFF9500),
        success = Color(0xFF34C759),
        bannerTintStart = Color(0xFFE0E7FF),
        bannerTintEnd = Color(0xFFC7D2FE)
    )

    fun byId(id: TrainerThemeId): TrainerPalette = when (id) {
        TrainerThemeId.IOS_GLASS -> IosGlass
        TrainerThemeId.VIOLET_PULSE -> VioletPulse
        TrainerThemeId.OBSIDIAN -> Obsidian
        TrainerThemeId.ARCTIC -> Arctic
        TrainerThemeId.EMERALD -> Emerald
        TrainerThemeId.MONOCHROME -> Monochrome
        TrainerThemeId.DARK -> Dark
        TrainerThemeId.LIGHT -> Light
    }
}
