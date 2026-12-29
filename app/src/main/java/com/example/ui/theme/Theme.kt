package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class LiquidGlassConfig(
    val opacity: Float = 0.60f,
    val blurRadiusDp: Float = 22f,
    val specularIntensity: Float = 0.96f,
    val uiScale: Float = 1.0f,
    val buttonStyle: Int = 0, // 0 = Pill Glass, 1 = Outlined, 2 = Filled
    val hapticsEnabled: Boolean = true,
    val showTelemetry: Boolean = true,
    val toggleActiveColor: Color = Color(0xFF30D158),
    val glassEnabled: Boolean = true,
    val designStyle: UiDesignStyle = UiDesignStyle.IOS_GLASS
) {
    val isPixel: Boolean get() = designStyle == UiDesignStyle.PIXEL_ANDROID
}

val LocalTrainerPalette = staticCompositionLocalOf { TrainerPalettes.IosGlass }
val LocalGlassConfig = staticCompositionLocalOf { LiquidGlassConfig() }

@Composable
fun SimpleTheme(
    palette: TrainerPalette = TrainerPalettes.IosGlass,
    glassConfig: LiquidGlassConfig = LiquidGlassConfig(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accentSecondary,
            background = palette.glassRail,
            surface = palette.glassBase,
            surfaceVariant = palette.glassElevated,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            error = palette.danger,
            outline = palette.glassBorderBottom
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accentSecondary,
            background = palette.glassRail,
            surface = palette.glassBase,
            surfaceVariant = palette.glassElevated,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            error = palette.danger,
            outline = palette.glassBorderBottom
        )
    }

    CompositionLocalProvider(
        LocalTrainerPalette provides palette,
        LocalGlassConfig provides glassConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SimpleTypography,
            content = content
        )
    }
}
