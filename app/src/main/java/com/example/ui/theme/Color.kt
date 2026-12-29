package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class UiDesignStyle(
    val displayName: String,
    val badge: String,
    val subtitle: String
) {
    IOS_GLASS("iOS 27 Glass", "iOS", "Kaca cair, blur & spinner putar"),
    PIXEL_ANDROID("Pixel Android", "Pixel M3", "Material You, tonal & spektrum")
}

enum class TrainerThemeId(
    val displayName: String,
    val isDark: Boolean,
    val tag: String
) {
    IOS_GLASS("iOS 27 Glass", true, "Titanium"),
    OBSIDIAN("Obsidian Cyan", true, "Onyx"),
    ARCTIC("Arctic Ice", true, "Glacial"),
    MONOCHROME("Carbon Matte", true, "Stealth"),
    VIOLET_PULSE("Cosmic Violet", true, "Orchid"),
    DARK("Midnight Indigo", true, "Cobalt"),
    EMERALD("Emerald GT", true, "Track"),
    CRIMSON_GT("Crimson Track", true, "Scarlet"),
    SOLAR_AMBER("Solar Sunset", true, "McLaren"),
    CYBER_MAGENTA("Cyber Neon", true, "Synth"),
    DEEP_OCEAN("Deep Abyss", true, "Aqua"),
    CHAMPAGNE_GOLD("Champagne Gold", true, "Luxury"),
    SAKURA_DUSK("Sakura Dusk", true, "Blossom"),
    PIXEL_BAY("Pixel Bay", true, "Pixel"),
    PIXEL_HAZEL("Pixel Hazel", true, "Pixel"),
    PIXEL_BERRY("Pixel Rose", true, "Pixel"),
    LIGHT("Daylight Ice", false, "Light"),
    PURE_PEARL("Warm Pearl", false, "Light"),
    MINT_FROST("Mint Glacier", false, "Light"),
    PIXEL_PORCELAIN("Pixel Porcelain", false, "Pixel")
}

enum class BackgroundPresetId(val labelId: String, val labelEn: String) {
    HOLD_NEUTRAL("Tahan (Netral)", "Hold (Neutral)"),
    OBSIDIAN_MESH("Obsidian Halus", "Soft Obsidian"),
    COSMIC_PLUM("Plum Malam", "Night Plum"),
    ABYSSAL_CYAN("Sapphire Dalam", "Deep Sapphire"),
    STUDIO_SLATE("Slate Studio", "Studio Slate"),
    AURORA_TEAL("Aurora Borealis", "Aurora Borealis"),
    SUNSET_HORIZON("Senja Emas", "Golden Sunset"),
    NEON_DUSK("Cyber Dusk", "Cyber Dusk")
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
        SwatchOption("cyan", "Cyan", 0xFF38BDF8, 0xFF06202D),
        SwatchOption("teal", "Teal", 0xFF2DD4BF, 0xFF052420),
        SwatchOption("indigo", "Indigo", 0xFF6366F1, 0xFFFFFFFF),
        SwatchOption("violet", "Violet", 0xFFBF5AF2, 0xFFFFFFFF),
        SwatchOption("sakura", "Sakura", 0xFFFF6B9E, 0xFF2A0716),
        SwatchOption("coral", "Crimson", 0xFFFF453A, 0xFFFFFFFF),
        SwatchOption("amber", "Amber", 0xFFFF9F0A, 0xFF1E1302),
        SwatchOption("gold", "Gold", 0xFFFBBF24, 0xFF241902),
        SwatchOption("mint", "Ice", 0xFF64D2FF, 0xFF061B29)
    )

    val accentColors = listOf(
        SwatchOption("titanium", "Titanium", 0xFFF2F4F7, 0xFF0E1015),
        SwatchOption("graphite", "Graphite", 0xFFAEAEB2, 0xFF0D0E12),
        SwatchOption("ios_blue", "Blue", 0xFF0A84FF, 0xFFFFFFFF),
        SwatchOption("cyan", "Cyan", 0xFF38BDF8, 0xFF06202D),
        SwatchOption("teal", "Teal", 0xFF2DD4BF, 0xFF052420),
        SwatchOption("indigo", "Indigo", 0xFF6366F1, 0xFFFFFFFF),
        SwatchOption("violet", "Violet", 0xFFBF5AF2, 0xFFFFFFFF),
        SwatchOption("sakura", "Sakura", 0xFFFF6B9E, 0xFF2A0716),
        SwatchOption("coral", "Crimson", 0xFFFF453A, 0xFFFFFFFF),
        SwatchOption("amber", "Amber", 0xFFFF9F0A, 0xFF1E1302),
        SwatchOption("gold", "Gold", 0xFFFBBF24, 0xFF241902),
        SwatchOption("ios_green", "Green", 0xFF30D158, 0xFF06210E)
    )

    val titleFontColors = listOf(
        SwatchOption("ice_white", "Putih Kristal", 0xFFF8FAFC, 0xFF0F172A),
        SwatchOption("sky_cyan", "Sky Cyan", 0xFF38BDF8, 0xFF06202D),
        SwatchOption("ios_blue", "Azure", 0xFF60A5FA, 0xFF071B33),
        SwatchOption("royal_blue", "Royal Blue", 0xFF2563EB, 0xFFFFFFFF),
        SwatchOption("mint_emerald", "Emerald", 0xFF34D399, 0xFF042216),
        SwatchOption("electric_violet", "Violet", 0xFFC084FC, 0xFF1D0A33),
        SwatchOption("sakura_pink", "Sakura", 0xFFF472B6, 0xFF2A0716),
        SwatchOption("sunset_amber", "Amber", 0xFFFBBF24, 0xFF241902),
        SwatchOption("champagne", "Champagne", 0xFFFDE68A, 0xFF241902),
        SwatchOption("crimson_rose", "Crimson", 0xFFFB7185, 0xFF2B0711),
        SwatchOption("deep_indigo", "Deep Indigo", 0xFF4338CA, 0xFFFFFFFF),
        SwatchOption("slate_ink", "Slate Gelap", 0xFF0F172A, 0xFFFFFFFF)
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
    val titleDisplay: Color,
    val titleSection: Color,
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
    val IosGlass = TrainerPalette(
        id = TrainerThemeId.IOS_GLASS,
        isDark = true,
        accent = Color(0xFFF2F4F7),
        accentSecondary = Color(0xFF93C5FD),
        onAccent = Color(0xFF0D0F14),
        glassBase = Color(0xFF14161B),
        glassElevated = Color(0xFF20232B),
        glassRail = Color(0xFF0D0E13),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0xB8FFFFFF),
        glassBorderBottom = Color(0x2EFFFFFF),
        titleDisplay = Color(0xFFFFFFFF),
        titleSection = Color(0xFF93C5FD),
        textPrimary = Color(0xFFF1F4F9),
        textSecondary = Color(0xFFC8CDD6),
        textMuted = Color(0xFF8B919E),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF2B3140),
        bannerTintEnd = Color(0xFF101218)
    )

    val Obsidian = TrainerPalette(
        id = TrainerThemeId.OBSIDIAN,
        isDark = true,
        accent = Color(0xFF38BDF8),          // Electric Ice Cyan
        accentSecondary = Color(0xFF818CF8), // Indigo glow
        onAccent = Color(0xFF041926),
        glassBase = Color(0xFF0B0D12),
        glassElevated = Color(0xFF131720),
        glassRail = Color(0xFF07080B),
        glassHighlight = Color(0xFFE0F2FE),
        glassBorderTop = Color(0x9938BDF8),
        glassBorderBottom = Color(0x3338BDF8),
        titleDisplay = Color(0xFF7DD3FC),
        titleSection = Color(0xFFA5B4FC),
        textPrimary = Color(0xFFF1F5F9),
        textSecondary = Color(0xFFCBD5E1),
        textMuted = Color(0xFF7C8B9E),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF0E2235),
        bannerTintEnd = Color(0xFF07090E)
    )

    val Arctic = TrainerPalette(
        id = TrainerThemeId.ARCTIC,
        isDark = true,
        accent = Color(0xFF5AC8FA),
        accentSecondary = Color(0xFFA5F3FC),
        onAccent = Color(0xFF051C2C),
        glassBase = Color(0xFF0D1829),
        glassElevated = Color(0xFF172942),
        glassRail = Color(0xFF09111E),
        glassHighlight = Color(0xFFF0F9FF),
        glassBorderTop = Color(0xA6BAE6FD),
        glassBorderBottom = Color(0x365AC8FA),
        titleDisplay = Color(0xFFBAE6FD),
        titleSection = Color(0xFF67E8F9),
        textPrimary = Color(0xFFF0F9FF),
        textSecondary = Color(0xFFBAE6FD),
        textMuted = Color(0xFF7DA4CA),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF1B3B5E),
        bannerTintEnd = Color(0xFF0B1626)
    )

    val Monochrome = TrainerPalette(
        id = TrainerThemeId.MONOCHROME,
        isDark = true,
        accent = Color(0xFFFFFFFF),
        accentSecondary = Color(0xFF9CA3AF),
        onAccent = Color(0xFF111113),
        glassBase = Color(0xFF161618),
        glassElevated = Color(0xFF252529),
        glassRail = Color(0xFF0D0D0F),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0x88FFFFFF),
        glassBorderBottom = Color(0x28FFFFFF),
        titleDisplay = Color(0xFFFFFFFF),
        titleSection = Color(0xFFCBD5E1),
        textPrimary = Color(0xFFE4E4E7),
        textSecondary = Color(0xFFC4C4CC),
        textMuted = Color(0xFF94949D),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF35353B),
        bannerTintEnd = Color(0xFF121215)
    )

    val VioletPulse = TrainerPalette(
        id = TrainerThemeId.VIOLET_PULSE,
        isDark = true,
        accent = Color(0xFFC084FC),
        accentSecondary = Color(0xFFF472B6),
        onAccent = Color(0xFF1D0A33),
        glassBase = Color(0xFF191229),
        glassElevated = Color(0xFF271C3E),
        glassRail = Color(0xFF110C1C),
        glassHighlight = Color(0xFFFDF4FF),
        glassBorderTop = Color(0x96E9D5FF),
        glassBorderBottom = Color(0x36C084FC),
        titleDisplay = Color(0xFFE9D5FF),
        titleSection = Color(0xFFF9A8D4),
        textPrimary = Color(0xFFF8F5FF),
        textSecondary = Color(0xFFD8C9F2),
        textMuted = Color(0xFF9B8BBF),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF3B2261),
        bannerTintEnd = Color(0xFF150E24)
    )

    val Dark = TrainerPalette(
        id = TrainerThemeId.DARK,
        isDark = true,
        accent = Color(0xFF7C7AFF),          // Vibrant Royal Indigo
        accentSecondary = Color(0xFF3B82F6), // Cobalt Blue
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFF111324),
        glassElevated = Color(0xFF1C2038),
        glassRail = Color(0xFF0A0C18),
        glassHighlight = Color(0xFFEEF2FF),
        glassBorderTop = Color(0x8CA5B4FC),
        glassBorderBottom = Color(0x337C7AFF),
        titleDisplay = Color(0xFFA5B4FC),
        titleSection = Color(0xFF60A5FA),
        textPrimary = Color(0xFFF2F4FF),
        textSecondary = Color(0xFFC7D0F0),
        textMuted = Color(0xFF818BB5),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF252A54),
        bannerTintEnd = Color(0xFF0C0E1E)
    )

    val Emerald = TrainerPalette(
        id = TrainerThemeId.EMERALD,
        isDark = true,
        accent = Color(0xFF34D399),
        accentSecondary = Color(0xFF6EE7B7),
        onAccent = Color(0xFF042216),
        glassBase = Color(0xFF0B1A13),
        glassElevated = Color(0xFF142B20),
        glassRail = Color(0xFF07120D),
        glassHighlight = Color(0xFFECFDF5),
        glassBorderTop = Color(0x90A7F3D0),
        glassBorderBottom = Color(0x3334D399),
        titleDisplay = Color(0xFF6EE7B7),
        titleSection = Color(0xFF5EEAD4),
        textPrimary = Color(0xFFECFDF5),
        textSecondary = Color(0xFFA7F3D0),
        textMuted = Color(0xFF6CA88B),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF143D2B),
        bannerTintEnd = Color(0xFF08140E)
    )

    val CrimsonGt = TrainerPalette(
        id = TrainerThemeId.CRIMSON_GT,
        isDark = true,
        accent = Color(0xFFFF4D4F),
        accentSecondary = Color(0xFFFF9F0A),
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFF1A0E11),
        glassElevated = Color(0xFF2A161B),
        glassRail = Color(0xFF12090B),
        glassHighlight = Color(0xFFFFF1F2),
        glassBorderTop = Color(0x8CFDA4AF),
        glassBorderBottom = Color(0x36FF4D4F),
        titleDisplay = Color(0xFFFDA4AF),
        titleSection = Color(0xFFFDBA74),
        textPrimary = Color(0xFFFFF5F5),
        textSecondary = Color(0xFFFECDD3),
        textMuted = Color(0xFFB57E86),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF47151D),
        bannerTintEnd = Color(0xFF16090C)
    )

    val SolarAmber = TrainerPalette(
        id = TrainerThemeId.SOLAR_AMBER,
        isDark = true,
        accent = Color(0xFFFF9F0A),
        accentSecondary = Color(0xFFFF6961),
        onAccent = Color(0xFF241302),
        glassBase = Color(0xFF1B130B),
        glassElevated = Color(0xFF2B1E12),
        glassRail = Color(0xFF120C06),
        glassHighlight = Color(0xFFFFFBEB),
        glassBorderTop = Color(0x8CFDE68A),
        glassBorderBottom = Color(0x36FF9F0A),
        titleDisplay = Color(0xFFFDE68A),
        titleSection = Color(0xFFFCA5A5),
        textPrimary = Color(0xFFFFFBF2),
        textSecondary = Color(0xFFFDE68A),
        textMuted = Color(0xFFB89668),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFFB340),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF4A2C0F),
        bannerTintEnd = Color(0xFF180E07)
    )

    val CyberMagenta = TrainerPalette(
        id = TrainerThemeId.CYBER_MAGENTA,
        isDark = true,
        accent = Color(0xFFFF377F),
        accentSecondary = Color(0xFF00E5FF),
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFF170B1E),
        glassElevated = Color(0xFF251230),
        glassRail = Color(0xFF0E0614),
        glassHighlight = Color(0xFFFDF2F8),
        glassBorderTop = Color(0x90F9A8D4),
        glassBorderBottom = Color(0x3800E5FF),
        titleDisplay = Color(0xFFFF80B5),
        titleSection = Color(0xFF67E8F9),
        textPrimary = Color(0xFFFDF2F8),
        textSecondary = Color(0xFFFBCFE8),
        textMuted = Color(0xFFAD7BA8),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF2DD4BF),
        bannerTintStart = Color(0xFF45144D),
        bannerTintEnd = Color(0xFF0E132B)
    )

    val DeepOcean = TrainerPalette(
        id = TrainerThemeId.DEEP_OCEAN,
        isDark = true,
        accent = Color(0xFF2DD4BF),
        accentSecondary = Color(0xFF38BDF8),
        onAccent = Color(0xFF04211E),
        glassBase = Color(0xFF08161B),
        glassElevated = Color(0xFF10252E),
        glassRail = Color(0xFF050E12),
        glassHighlight = Color(0xFFCCFBF1),
        glassBorderTop = Color(0x9099F6E4),
        glassBorderBottom = Color(0x342DD4BF),
        titleDisplay = Color(0xFF5EEAD4),
        titleSection = Color(0xFF7DD3FC),
        textPrimary = Color(0xFFF0FDFA),
        textSecondary = Color(0xFF99F6E4),
        textMuted = Color(0xFF5F9EA0),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF34D399),
        bannerTintStart = Color(0xFF0F3947),
        bannerTintEnd = Color(0xFF061318)
    )

    val ChampagneGold = TrainerPalette(
        id = TrainerThemeId.CHAMPAGNE_GOLD,
        isDark = true,
        accent = Color(0xFFFBBF24),
        accentSecondary = Color(0xFFFDE68A),
        onAccent = Color(0xFF211602),
        glassBase = Color(0xFF17140E),
        glassElevated = Color(0xFF252017),
        glassRail = Color(0xFF100E09),
        glassHighlight = Color(0xFFFFFBEB),
        glassBorderTop = Color(0x94FDE68A),
        glassBorderBottom = Color(0x34FBBF24),
        titleDisplay = Color(0xFFFDE68A),
        titleSection = Color(0xFFFCD34D),
        textPrimary = Color(0xFFFFFDF7),
        textSecondary = Color(0xFFEDE0C8),
        textMuted = Color(0xFFA8997B),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF30D158),
        bannerTintStart = Color(0xFF3D3118),
        bannerTintEnd = Color(0xFF141009)
    )

    val SakuraDusk = TrainerPalette(
        id = TrainerThemeId.SAKURA_DUSK,
        isDark = true,
        accent = Color(0xFFFF6B9E),
        accentSecondary = Color(0xFFC084FC),
        onAccent = Color(0xFF290715),
        glassBase = Color(0xFF1D111B),
        glassElevated = Color(0xFF2D1B2A),
        glassRail = Color(0xFF140B12),
        glassHighlight = Color(0xFFFFF1F6),
        glassBorderTop = Color(0x90FBCFE8),
        glassBorderBottom = Color(0x34FF6B9E),
        titleDisplay = Color(0xFFF9A8D4),
        titleSection = Color(0xFFD8B4FE),
        textPrimary = Color(0xFFFFF5F9),
        textSecondary = Color(0xFFFBCFE8),
        textMuted = Color(0xFFB386A3),
        danger = Color(0xFFFF453A),
        warning = Color(0xFFFF9F0A),
        success = Color(0xFF34D399),
        bannerTintStart = Color(0xFF47203B),
        bannerTintEnd = Color(0xFF160D17)
    )

    val Light = TrainerPalette(
        id = TrainerThemeId.LIGHT,
        isDark = false,
        accent = Color(0xFF007AFF),
        accentSecondary = Color(0xFF5856D6),
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFFF2F5FB),
        glassElevated = Color(0xFFFFFFFF),
        glassRail = Color(0xFFE4EAF5),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0xF0FFFFFF),
        glassBorderBottom = Color(0x32007AFF),
        titleDisplay = Color(0xFF1D4ED8),
        titleSection = Color(0xFF6D28D9),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF334155),
        textMuted = Color(0xFF64748B),
        danger = Color(0xFFDC2626),
        warning = Color(0xFFD97706),
        success = Color(0xFF16A34A),
        bannerTintStart = Color(0xFFDBEAFE),
        bannerTintEnd = Color(0xFFC7D2FE)
    )

    val PurePearl = TrainerPalette(
        id = TrainerThemeId.PURE_PEARL,
        isDark = false,
        accent = Color(0xFFE11D48),          // Warm Rose Coral
        accentSecondary = Color(0xFFD97706), // Honey Amber
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFFFAF6F1),
        glassElevated = Color(0xFFFFFDFB),
        glassRail = Color(0xFFF1E9DF),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0xF0FFFFFF),
        glassBorderBottom = Color(0x2EE11D48),
        titleDisplay = Color(0xFFBE123C),
        titleSection = Color(0xFFB45309),
        textPrimary = Color(0xFF1C1917),
        textSecondary = Color(0xFF44403C),
        textMuted = Color(0xFF78716C),
        danger = Color(0xFFDC2626),
        warning = Color(0xFFD97706),
        success = Color(0xFF16A34A),
        bannerTintStart = Color(0xFFFDE8E8),
        bannerTintEnd = Color(0xFFFEEBC8)
    )

    val MintFrost = TrainerPalette(
        id = TrainerThemeId.MINT_FROST,
        isDark = false,
        accent = Color(0xFF059669),          // Emerald Teal
        accentSecondary = Color(0xFF0284C7), // Glacier Blue
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFFEEF7F4),
        glassElevated = Color(0xFFF9FEFC),
        glassRail = Color(0xFFDDEEE8),
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0xF0FFFFFF),
        glassBorderBottom = Color(0x30059669),
        titleDisplay = Color(0xFF047857),
        titleSection = Color(0xFF0369A1),
        textPrimary = Color(0xFF06281E),
        textSecondary = Color(0xFF1E463A),
        textMuted = Color(0xFF4D776A),
        danger = Color(0xFFDC2626),
        warning = Color(0xFFD97706),
        success = Color(0xFF059669),
        bannerTintStart = Color(0xFFD1FAE5),
        bannerTintEnd = Color(0xFFBAE6FD)
    )

    val PixelBay = TrainerPalette(
        id = TrainerThemeId.PIXEL_BAY,
        isDark = true,
        accent = Color(0xFFA8C7FA),          // Google Pixel Bay Blue (Primary 80)
        accentSecondary = Color(0xFF7FCFFF), // Sky Tertiary
        onAccent = Color(0xFF062E6F),
        glassBase = Color(0xFF1A1F28),       // Surface Container
        glassElevated = Color(0xFF252C38),   // Surface Container High
        glassRail = Color(0xFF11141B),       // Surface
        glassHighlight = Color(0xFFD3E3FD),
        glassBorderTop = Color(0x558E918F),
        glassBorderBottom = Color(0x30444746),
        titleDisplay = Color(0xFFD3E3FD),
        titleSection = Color(0xFFA8C7FA),
        textPrimary = Color(0xFFE3E8F0),
        textSecondary = Color(0xFFC4CAD4),
        textMuted = Color(0xFF8E95A2),
        danger = Color(0xFFF2B8B5),
        warning = Color(0xFFFFCA7A),
        success = Color(0xFF88D9A8),
        bannerTintStart = Color(0xFF1F304D),
        bannerTintEnd = Color(0xFF11141B)
    )

    val PixelHazel = TrainerPalette(
        id = TrainerThemeId.PIXEL_HAZEL,
        isDark = true,
        accent = Color(0xFFB3D1B0),          // Pixel Hazel Sage (Primary 80)
        accentSecondary = Color(0xFFD4C690), // Warm Sand Tertiary
        onAccent = Color(0xFF1E371F),
        glassBase = Color(0xFF1C201C),
        glassElevated = Color(0xFF272D26),
        glassRail = Color(0xFF121512),
        glassHighlight = Color(0xFFD7E8D4),
        glassBorderTop = Color(0x5590968F),
        glassBorderBottom = Color(0x30434942),
        titleDisplay = Color(0xFFD7E8D4),
        titleSection = Color(0xFFD4C690),
        textPrimary = Color(0xFFE5EAE4),
        textSecondary = Color(0xFFC4CBC2),
        textMuted = Color(0xFF8C948A),
        danger = Color(0xFFF2B8B5),
        warning = Color(0xFFE6C886),
        success = Color(0xFF9DD6A7),
        bannerTintStart = Color(0xFF273425),
        bannerTintEnd = Color(0xFF121512)
    )

    val PixelBerry = TrainerPalette(
        id = TrainerThemeId.PIXEL_BERRY,
        isDark = true,
        accent = Color(0xFFFFB2C8),          // Pixel Rose Quartz
        accentSecondary = Color(0xFFD0BCFF), // Material Lavender
        onAccent = Color(0xFF4F1329),
        glassBase = Color(0xFF201A1D),
        glassElevated = Color(0xFF2E252A),
        glassRail = Color(0xFF161114),
        glassHighlight = Color(0xFFFFD8E4),
        glassBorderTop = Color(0x55988E92),
        glassBorderBottom = Color(0x304B4246),
        titleDisplay = Color(0xFFFFD8E4),
        titleSection = Color(0xFFD0BCFF),
        textPrimary = Color(0xFFEDE2E6),
        textSecondary = Color(0xFFD2C3C9),
        textMuted = Color(0xFF9D8E95),
        danger = Color(0xFFF2B8B5),
        warning = Color(0xFFFFC994),
        success = Color(0xFF9CD9B4),
        bannerTintStart = Color(0xFF3E222E),
        bannerTintEnd = Color(0xFF161114)
    )

    val PixelPorcelain = TrainerPalette(
        id = TrainerThemeId.PIXEL_PORCELAIN,
        isDark = false,
        accent = Color(0xFF0B57D0),          // Google Material You Blue 40
        accentSecondary = Color(0xFF5A5B7E), // Muted Indigo Secondary
        onAccent = Color(0xFFFFFFFF),
        glassBase = Color(0xFFF7F4EE),       // Warm Porcelain Container
        glassElevated = Color(0xFFFFFFFF),   // Clean Surface Container Lowest
        glassRail = Color(0xFFEDE8DF),       // Surface Container High
        glassHighlight = Color(0xFFFFFFFF),
        glassBorderTop = Color(0x55C4C1BA),
        glassBorderBottom = Color(0x35747775),
        titleDisplay = Color(0xFF0842A0),
        titleSection = Color(0xFF4C4D72),
        textPrimary = Color(0xFF1F1F1F),
        textSecondary = Color(0xFF444746),
        textMuted = Color(0xFF747775),
        danger = Color(0xFFB3261E),
        warning = Color(0xFFB06000),
        success = Color(0xFF146C2E),
        bannerTintStart = Color(0xFFE8E2D7),
        bannerTintEnd = Color(0xFFDCE4F2)
    )

    fun byId(id: TrainerThemeId): TrainerPalette = when (id) {
        TrainerThemeId.IOS_GLASS -> IosGlass
        TrainerThemeId.OBSIDIAN -> Obsidian
        TrainerThemeId.ARCTIC -> Arctic
        TrainerThemeId.MONOCHROME -> Monochrome
        TrainerThemeId.VIOLET_PULSE -> VioletPulse
        TrainerThemeId.DARK -> Dark
        TrainerThemeId.EMERALD -> Emerald
        TrainerThemeId.CRIMSON_GT -> CrimsonGt
        TrainerThemeId.SOLAR_AMBER -> SolarAmber
        TrainerThemeId.CYBER_MAGENTA -> CyberMagenta
        TrainerThemeId.DEEP_OCEAN -> DeepOcean
        TrainerThemeId.CHAMPAGNE_GOLD -> ChampagneGold
        TrainerThemeId.SAKURA_DUSK -> SakuraDusk
        TrainerThemeId.PIXEL_BAY -> PixelBay
        TrainerThemeId.PIXEL_HAZEL -> PixelHazel
        TrainerThemeId.PIXEL_BERRY -> PixelBerry
        TrainerThemeId.LIGHT -> Light
        TrainerThemeId.PURE_PEARL -> PurePearl
        TrainerThemeId.MINT_FROST -> MintFrost
        TrainerThemeId.PIXEL_PORCELAIN -> PixelPorcelain
    }
}
