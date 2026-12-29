package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R

/**
 * Swappable background layer supporting both neutral/curated preset atmospheres and custom photos.
 */
@Composable
fun LiquidBackgroundCanvas(
    preset: BackgroundPresetId,
    customBackground: ImageBitmap?,
    backgroundBlurDp: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    val effectiveBlur = if (glass.glassEnabled) backgroundBlurDp else 0f
    Box(modifier = modifier.fillMaxSize()) {
        if (customBackground != null) {
            Image(
                bitmap = customBackground,
                contentDescription = "Custom background",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (effectiveBlur > 0.5f) Modifier.blur(effectiveBlur.dp) else Modifier
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (palette.isDark) {
                                listOf(Color(0x50060810), Color(0x6B070912), Color(0x8204050B))
                            } else {
                                listOf(Color(0x45EEF3FA), Color(0x55E2EAF6), Color(0x65DAE5F4))
                            }
                        )
                    )
            )
        } else {
            val (c0, c1, orbA, orbB, orbC) = when (preset) {
                BackgroundPresetId.HOLD_NEUTRAL -> BackgroundStops(
                    baseTop = palette.bannerTintEnd,
                    baseBottom = palette.glassRail,
                    orbA = palette.accent.copy(alpha = if (palette.isDark) 0.16f else 0.24f),
                    orbB = palette.accentSecondary.copy(alpha = if (palette.isDark) 0.12f else 0.20f),
                    orbC = palette.bannerTintStart.copy(alpha = if (palette.isDark) 0.28f else 0.45f)
                )
                BackgroundPresetId.OBSIDIAN_MESH -> BackgroundStops(
                    baseTop = Color(0xFF04060A),
                    baseBottom = Color(0xFF0D111A),
                    orbA = Color(0xFF38BDF8).copy(alpha = 0.20f),
                    orbB = Color(0xFF1E293B).copy(alpha = 0.42f),
                    orbC = Color(0xFFCBD5E1).copy(alpha = 0.14f)
                )
                BackgroundPresetId.COSMIC_PLUM -> BackgroundStops(
                    baseTop = Color(0xFF0B0716),
                    baseBottom = Color(0xFF16102A),
                    orbA = Color(0xFFBF5AF2).copy(alpha = 0.28f),
                    orbB = Color(0xFF0A84FF).copy(alpha = 0.22f),
                    orbC = Color(0xFF5E5CE6).copy(alpha = 0.22f)
                )
                BackgroundPresetId.ABYSSAL_CYAN -> BackgroundStops(
                    baseTop = Color(0xFF040914),
                    baseBottom = Color(0xFF0A162B),
                    orbA = Color(0xFF0A84FF).copy(alpha = 0.28f),
                    orbB = Color(0xFF5AC8FA).copy(alpha = 0.22f),
                    orbC = Color(0xFF5E5CE6).copy(alpha = 0.22f)
                )
                BackgroundPresetId.STUDIO_SLATE -> BackgroundStops(
                    baseTop = Color(0xFF10131A),
                    baseBottom = Color(0xFF1B202C),
                    orbA = Color(0xFFE2E8F0).copy(alpha = 0.18f),
                    orbB = Color(0xFF60A5FA).copy(alpha = 0.18f),
                    orbC = Color(0xFF94A3B8).copy(alpha = 0.15f)
                )
                BackgroundPresetId.AURORA_TEAL -> BackgroundStops(
                    baseTop = Color(0xFF041418),
                    baseBottom = Color(0xFF0B2229),
                    orbA = Color(0xFF2DD4BF).copy(alpha = 0.30f),
                    orbB = Color(0xFF34D399).copy(alpha = 0.20f),
                    orbC = Color(0xFF38BDF8).copy(alpha = 0.22f)
                )
                BackgroundPresetId.SUNSET_HORIZON -> BackgroundStops(
                    baseTop = Color(0xFF1B0E0A),
                    baseBottom = Color(0xFF29141C),
                    orbA = Color(0xFFFF9F0A).copy(alpha = 0.28f),
                    orbB = Color(0xFFFF4D6D).copy(alpha = 0.22f),
                    orbC = Color(0xFFFBBF24).copy(alpha = 0.16f)
                )
                BackgroundPresetId.NEON_DUSK -> BackgroundStops(
                    baseTop = Color(0xFF14071B),
                    baseBottom = Color(0xFF091428),
                    orbA = Color(0xFFFF377F).copy(alpha = 0.28f),
                    orbB = Color(0xFF00E5FF).copy(alpha = 0.22f),
                    orbC = Color(0xFF8B5CF6).copy(alpha = 0.22f)
                )
            }

            if (glass.isPixel) {
                // Google Pixel Material You expressive tonal wallpaper backdrop
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    lerp(c0, palette.glassRail, 0.35f),
                                    lerp(c1, palette.accent, if (palette.isDark) 0.08f else 0.12f)
                                )
                            )
                        )
                ) {
                    val m = size.minDimension
                    // Expressive Pixel organic pill & arc blocks
                    drawRoundRect(
                        color = orbA.copy(alpha = if (palette.isDark) 0.18f else 0.28f),
                        topLeft = Offset(size.width * 0.62f, -m * 0.14f),
                        size = Size(m * 0.78f, m * 0.78f),
                        cornerRadius = CornerRadius(m * 0.39f, m * 0.39f)
                    )
                    drawCircle(
                        color = orbB.copy(alpha = if (palette.isDark) 0.16f else 0.24f),
                        radius = m * 0.42f,
                        center = Offset(size.width * 0.08f, size.height * 0.88f)
                    )
                    drawCircle(
                        color = palette.accent.copy(alpha = if (palette.isDark) 0.08f else 0.11f),
                        radius = m * 0.56f,
                        center = Offset(size.width * 0.86f, size.height * 0.78f),
                        style = Stroke(width = m * 0.045f)
                    )
                    // Subtle Pixel tonal dot matrix accent
                    val dotColor = palette.textMuted.copy(alpha = if (palette.isDark) 0.08f else 0.10f)
                    val step = (m * 0.068f).coerceAtLeast(18f)
                    var y = step * 0.8f
                    while (y < size.height) {
                        var x = step * 0.8f
                        while (x < size.width) {
                            drawCircle(color = dotColor, radius = 1.6f, center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(colors = listOf(c0, c1)))
                        .then(
                            if (effectiveBlur > 0.5f) Modifier.blur((effectiveBlur * 0.6f).dp) else Modifier
                        )
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orbA, Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.22f),
                            radius = size.minDimension * 0.72f
                        ),
                        radius = size.minDimension * 0.72f,
                        center = Offset(size.width * 0.18f, size.height * 0.22f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orbB, Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.28f),
                            radius = size.minDimension * 0.65f
                        ),
                        radius = size.minDimension * 0.65f,
                        center = Offset(size.width * 0.86f, size.height * 0.28f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orbC, Color.Transparent),
                            center = Offset(size.width * 0.58f, size.height * 0.86f),
                            radius = size.minDimension * 0.78f
                        ),
                        radius = size.minDimension * 0.78f,
                        center = Offset(size.width * 0.58f, size.height * 0.86f)
                    )
                }
            }
        }
    }
}

private data class BackgroundStops(
    val baseTop: Color,
    val baseBottom: Color,
    val orbA: Color,
    val orbB: Color,
    val orbC: Color
)

/**
 * Heavy iOS 27 Liquid Glass surface container:
 * - Responds accurately to user opacity (glass.opacity * opacityScale), blur/frost haze,
 *   specular rim shine, and glassEnabled fallback toggle.
 */
@Composable
fun LiquidGlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(30.dp),
    containerColor: Color? = null,
    alphaOverride: Float? = null,
    opacityScale: Float = 1.0f,
    elevation: Dp = 18.dp,
    borderWidth: Dp = 1.dp,
    highlighted: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    val baseColor = containerColor ?: palette.glassBase

    if (glass.isPixel) {
        // Pure Google Pixel Material You / M3 Expressive tonal surface (zero specular glass glint)
        val rawAlpha = alphaOverride ?: (glass.opacity * opacityScale)
        val tonalColor = lerp(
            start = baseColor,
            stop = palette.accent,
            fraction = if (highlighted) 0.10f else if (palette.isDark) 0.045f else 0.035f
        )
        val pixelAlpha = if (alphaOverride != null) {
            alphaOverride.coerceIn(0.04f, 1.0f)
        } else {
            (0.90f + (rawAlpha - 0.5f) * 0.20f).coerceIn(0.76f, 0.99f)
        }
        val outlineColor = if (highlighted) {
            palette.accent.copy(alpha = 0.72f)
        } else {
            palette.textMuted.copy(alpha = if (palette.isDark) 0.22f else 0.16f)
        }

        Box(
            modifier = modifier
                .shadow(
                    elevation = if (pixelAlpha > 0.3f) (elevation * 0.35f).coerceAtMost(6.dp) else 0.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.30f else 0.10f),
                    spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.30f else 0.10f)
                )
                .clip(shape)
                .background(tonalColor.copy(alpha = pixelAlpha))
                .border(
                    width = if (highlighted) 1.5.dp else 0.85.dp,
                    color = outlineColor,
                    shape = shape
                ),
            content = content
        )
        return
    }

    val glassOn = glass.glassEnabled
    val rawAlpha = alphaOverride ?: (glass.opacity * opacityScale)
    val fillAlpha = if (glassOn) {
        rawAlpha.coerceIn(0.03f, 0.96f)
    } else {
        (0.84f + rawAlpha * 0.14f).coerceIn(0.84f, 0.98f)
    }
    val specular = if (glassOn) glass.specularIntensity.coerceIn(0.15f, 1.0f) else 0.28f
    val frostRatio = if (glassOn) (glass.blurRadiusDp / 34f).coerceIn(0f, 1f) else 0f

    val topGlow = palette.glassHighlight.copy(
        alpha = (if (palette.isDark) 0.26f else 0.76f) * specular * (if (highlighted) 1.35f else 1f)
    )
    val midSheen = baseColor.copy(alpha = fillAlpha)
    val midStopAlpha = (fillAlpha * (if (glassOn) 0.91f else 1f)).coerceIn(0.03f, 0.98f)
    val bottomTint = baseColor.copy(
        alpha = if (glassOn) (fillAlpha * 1.08f).coerceIn(0.03f, 0.96f) else (fillAlpha + 0.06f).coerceAtMost(0.98f)
    )
    val frostTintAlpha = if (glassOn) {
        (if (palette.isDark) 0.02f + frostRatio * 0.10f else 0.08f + frostRatio * 0.22f)
    } else 0f

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            if (highlighted) palette.glassHighlight.copy(alpha = 0.85f * specular)
            else palette.glassBorderTop.copy(alpha = (if (palette.isDark) 0.62f else 0.90f) * specular),
            palette.glassHighlight.copy(alpha = (0.20f + 0.12f * specular) * specular),
            if (highlighted) palette.accent.copy(alpha = 0.56f * specular)
            else palette.glassBorderBottom.copy(alpha = (0.48f * specular).coerceAtLeast(0.16f))
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (glassOn && fillAlpha > 0.16f) elevation else (elevation * 0.20f),
                shape = shape,
                ambientColor = if (highlighted) palette.accent.copy(alpha = 0.22f) else Color.Black.copy(alpha = if (palette.isDark) 0.42f else 0.16f),
                spotColor = if (highlighted) palette.accent.copy(alpha = 0.26f) else Color.Black.copy(alpha = if (palette.isDark) 0.52f else 0.20f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to midSheen,
                        0.55f to baseColor.copy(alpha = midStopAlpha),
                        1f to bottomTint
                    )
                )
            )
            .drawWithContent {
                drawContent()
                if (glassOn) {
                    // Internal frost haze driven directly by blurRadiusDp
                    if (frostTintAlpha > 0.005f) {
                        drawRect(color = palette.glassHighlight.copy(alpha = frostTintAlpha))
                    }
                    // Upper curved optical specular reflection
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(topGlow.copy(alpha = topGlow.alpha * 0.58f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.34f
                        )
                    )
                    // Diagonal caustic liquid refraction glint
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                palette.glassHighlight.copy(alpha = (if (palette.isDark) 0.09f else 0.24f) * specular),
                                Color.Transparent
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width * 0.85f, size.height * 0.55f)
                        )
                    )
                }
            }
            .border(width = borderWidth, brush = rimBrush, shape = shape),
        content = content
    )
}

/**
 * Interactive tactile Liquid Glass tile with spring bounce compression.
 */
@Composable
fun LiquidGlassTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    selected: Boolean = false,
    enabled: Boolean = true,
    containerColor: Color? = null,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val isPixel = glass.isPixel
    val glassOn = glass.glassEnabled && !isPixel
    val specular = if (glassOn) glass.specularIntensity.coerceIn(0.2f, 1.0f) else 0.30f

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 520f),
        label = "tileScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isPixel && selected -> lerp(palette.glassElevated, palette.accent, 0.28f)
            isPixel && containerColor != null -> containerColor
            isPixel -> lerp(palette.glassElevated, palette.accent, if (palette.isDark) 0.04f else 0.03f)
            selected -> palette.accent.copy(alpha = if (palette.isDark) 0.28f else 0.22f)
            containerColor != null -> containerColor
            glassOn -> palette.glassElevated.copy(alpha = (glass.opacity * 0.82f).coerceIn(0.05f, 0.92f))
            else -> palette.glassElevated.copy(alpha = 0.94f)
        },
        label = "tileBg"
    )
    val rimBrush = if (isPixel) {
        val c = if (selected) palette.accent.copy(alpha = 0.85f)
        else palette.textMuted.copy(alpha = if (palette.isDark) 0.20f else 0.14f)
        Brush.linearGradient(colors = listOf(c, c))
    } else {
        Brush.linearGradient(
            colors = listOf(
                if (selected) palette.accent.copy(alpha = 0.92f)
                else palette.glassHighlight.copy(alpha = (if (palette.isDark) 0.42f else 0.88f) * specular),
                palette.glassHighlight.copy(alpha = 0.12f * specular),
                if (selected) palette.accentSecondary.copy(alpha = 0.68f)
                else palette.glassBorderBottom.copy(alpha = 0.45f)
            )
        )
    }
    val effectiveShape = if (isPixel && shape == RoundedCornerShape(22.dp)) RoundedCornerShape(24.dp) else shape

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .clip(effectiveShape)
            .background(bgColor)
            .then(
                if (glassOn) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.glassHighlight.copy(alpha = (if (palette.isDark) 0.16f else 0.55f) * specular),
                                Color.Transparent,
                                Color.Black.copy(alpha = if (palette.isDark) 0.14f else 0.04f)
                            )
                        )
                    )
                } else Modifier
            )
            .border(
                width = if (selected) (if (isPixel) 1.5.dp else 1.3.dp) else (if (isPixel) 0.75.dp else 0.9.dp),
                brush = rimBrush,
                shape = effectiveShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = palette.accent),
                enabled = enabled
            ) {
                if (glass.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Glossy iOS 27 Liquid Glass pill capsule (telemetry bar, quick actions, segmented pills).
 */
@Composable
fun LiquidGlassCapsule(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    alphaOverride: Float? = null,
    opacityScale: Float = 1.0f,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassPanel(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        alphaOverride = alphaOverride,
        opacityScale = opacityScale,
        elevation = 14.dp,
        borderWidth = 1.dp,
        highlighted = highlighted,
        content = content
    )
}

/**
 * Glossy iOS 27 Liquid Glass toggle switch (high contrast on both Dark & Light glass themes).
 */
@Composable
fun LiquidGlassToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    val haptics = LocalHapticFeedback.current
    if (glass.isPixel) {
        // Authentic Material 3 Expressive Google Pixel Switch (52x32, outlined off, morphing thumb + icons)
        val activeFill = glass.toggleActiveColor
        val trackBg by animateColorAsState(
            targetValue = if (checked) activeFill else palette.glassRail,
            animationSpec = spring(stiffness = 480f),
            label = "m3TrackBg"
        )
        val trackBorder by animateColorAsState(
            targetValue = if (checked) Color.Transparent else palette.textMuted.copy(alpha = 0.72f),
            animationSpec = spring(stiffness = 480f),
            label = "m3TrackBorder"
        )
        val thumbSize by animateDpAsState(
            targetValue = if (checked) 24.dp else 16.dp,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
            label = "m3ThumbSize"
        )
        val thumbX by animateDpAsState(
            targetValue = if (checked) 24.dp else 8.dp,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 500f),
            label = "m3ThumbX"
        )
        val thumbColor by animateColorAsState(
            targetValue = if (checked) Color.White else palette.textMuted,
            animationSpec = spring(stiffness = 480f),
            label = "m3ThumbColor"
        )

        Box(
            modifier = modifier
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .minimumInteractiveComponentSize()
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (glass.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onCheckedChange(!checked)
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(trackBg.copy(alpha = if (enabled) 1f else 0.38f))
                    .then(
                        if (!checked) Modifier.border(2.dp, trackBorder, RoundedCornerShape(50))
                        else Modifier
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbX)
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(thumbColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (checked) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = activeFill,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
        return
    }

    val trackColor by animateColorAsState(
        targetValue = if (checked) glass.toggleActiveColor else palette.glassElevated.copy(alpha = 0.72f),
        animationSpec = spring(stiffness = 480f),
        label = "toggleTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "toggleThumb"
    )
    val offTrackColor = if (palette.isDark) {
        Color.White.copy(alpha = if (enabled) 0.18f else 0.08f)
    } else {
        Color.Black.copy(alpha = if (enabled) 0.16f else 0.07f)
    }
    val borderTop = if (palette.isDark) {
        Color.White.copy(alpha = if (checked) 0.58f else 0.32f)
    } else {
        if (checked) palette.glassHighlight.copy(alpha = 0.75f) else Color.Black.copy(alpha = 0.20f)
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (glass.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(27.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (checked) trackColor.copy(alpha = if (enabled) 0.95f else 0.35f)
                    else offTrackColor
                )
                .border(
                    width = 0.85.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            borderTop,
                            palette.glassBorderBottom.copy(alpha = 0.25f)
                        )
                    ),
                    shape = RoundedCornerShape(50)
                )
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset, y = 2.dp)
                    .size(23.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White, Color(0xFFECEFF4))
                        )
                    )
                    .border(0.6.dp, Color.White.copy(alpha = 0.95f), CircleShape)
            )
        }
    }
}

/**
 * Styled slider adapting between sleek iOS 27 track/thumb and Material 3 Expressive Pixel thick bar + vertical pill handle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    if (glass.isPixel) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            onValueChangeFinished = onValueChangeFinished,
            modifier = modifier,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.textMuted.copy(alpha = if (palette.isDark) 0.28f else 0.22f)
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(26.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.accent)
                )
            },
            track = { sliderState ->
                val rangeSpan = (sliderState.valueRange.endInclusive - sliderState.valueRange.start).coerceAtLeast(0.0001f)
                val fraction = ((sliderState.value - sliderState.valueRange.start) / rangeSpan).coerceIn(0f, 1f)
                val activeColor = palette.accent
                val inactiveColor = palette.textMuted.copy(alpha = if (palette.isDark) 0.26f else 0.20f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                ) {
                    val trackH = 10.dp.toPx()
                    val cy = size.height / 2f
                    val gap = 6.dp.toPx()
                    val thumbX = fraction * size.width
                    // Active thick rounded bar
                    val activeEnd = (thumbX - gap).coerceAtLeast(0f)
                    if (activeEnd > 2f) {
                        drawRoundRect(
                            color = activeColor,
                            topLeft = Offset(0f, cy - trackH / 2f),
                            size = Size(activeEnd, trackH),
                            cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
                        )
                    }
                    // Inactive thick rounded bar
                    val inactiveStart = (thumbX + gap).coerceAtMost(size.width)
                    if (size.width - inactiveStart > 2f) {
                        drawRoundRect(
                            color = inactiveColor,
                            topLeft = Offset(inactiveStart, cy - trackH / 2f),
                            size = Size(size.width - inactiveStart, trackH),
                            cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
                        )
                        // M3 Expressive stop indicator dot at right end
                        drawCircle(
                            color = activeColor.copy(alpha = 0.72f),
                            radius = 2.2.dp.toPx(),
                            center = Offset(size.width - trackH / 2f, cy)
                        )
                    }
                }
            }
        )
        return
    }
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = if (palette.isDark) Color.White else palette.accent,
            activeTrackColor = palette.accent,
            inactiveTrackColor = if (palette.isDark) {
                palette.glassHighlight.copy(alpha = 0.18f)
            } else {
                palette.textMuted.copy(alpha = 0.24f)
            },
            activeTickColor = palette.onAccent.copy(alpha = 0.5f),
            inactiveTickColor = palette.textMuted.copy(alpha = 0.4f)
        )
    )
}

/**
 * Original iOS 27 Liquid Glass hero banner for SIMP TRAINER using pre-bundled optical glass artwork.
 */
@Composable
fun HeroCoastalBanner(
    versionLabel: String,
    badgeText: String,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_simp_glass_banner)
    } else {
        null
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(98.dp)
            .clip(RoundedCornerShape(topEnd = 28.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.08f))
                ),
                shape = RoundedCornerShape(topEnd = 28.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
            )
    ) {
        AsyncImage(
            model = R.drawable.img_simp_glass_banner,
            contentDescription = "SIMP TRAINER Liquid Glass banner",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xD90A0D14),
                            Color(0x990D121D),
                            Color(0x280D121D)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.20f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp, end = 96.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "SIMP",
                    fontFamily = DisplaySans,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 27.sp,
                    color = Color.White,
                    letterSpacing = (-0.8).sp
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "TRAINER",
                    fontFamily = DisplaySans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFFD5DCE8),
                    letterSpacing = 1.8.sp
                )
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = versionLabel,
                    fontFamily = TelemetryMono,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp,
                    color = Color(0xFFB5C0D4),
                    letterSpacing = 0.8.sp
                )
                if (badgeText.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = Color(0x40FFFFFF),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = badgeText,
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onMinimize,
                modifier = Modifier.testTag("trainer_minimize_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0x52121622))
                        .border(0.9.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Minimize",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("trainer_close_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0x5C121622))
                        .border(0.9.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

/**
 * Unified iOS 27 Liquid Glass Dialog replacing flat Material AlertDialogs across Launcher & Trainer.
 */
@Composable
fun LiquidGlassDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable RowScope.() -> Unit)? = null
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassPanel(
            shape = RoundedCornerShape(if (glass.isPixel) 28.dp else 26.dp),
            containerColor = palette.glassElevated,
            opacityScale = 1.0f,
            alphaOverride = if (glass.isPixel) 0.98f else 0.92f,
            elevation = if (glass.isPixel) 8.dp else 22.dp,
            borderWidth = 1.dp,
            modifier = modifier
                .padding(horizontal = 20.dp)
                .widthIn(min = 280.dp, max = 460.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (icon != null) {
                        icon()
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        title()
                    }
                }
                text()
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                        Spacer(Modifier.width(8.dp))
                    }
                    confirmButton()
                }
            }
        }
    }
}
