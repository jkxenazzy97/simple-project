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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Swappable background layer (kept neutral by default while the user decides on final artwork).
 * Supports both neutral preset atmospheres and a custom photo selected via Photo Picker.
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
            // Gentle scrim for crisp contrast on any user photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (palette.isDark) {
                                listOf(Color(0x55060810), Color(0x70070912), Color(0x8804050B))
                            } else {
                                listOf(Color(0x45EEF3FA), Color(0x55E2EAF6), Color(0x65DAE5F4))
                            }
                        )
                    )
            )
        } else {
            val (c0, c1, orbA, orbB, orbC) = when (preset) {
                BackgroundPresetId.HOLD_NEUTRAL -> BackgroundStops(
                    baseTop = if (palette.isDark) Color(0xFF07080A) else Color(0xFFF0F2F5),
                    baseBottom = if (palette.isDark) Color(0xFF101217) else Color(0xFFE3E7ED),
                    orbA = if (palette.isDark) Color(0xFFD1D5DB).copy(alpha = 0.14f) else Color(0xFFFFFFFF).copy(alpha = 0.65f),
                    orbB = if (palette.isDark) Color(0xFF9CA3AF).copy(alpha = 0.10f) else Color(0xFFD6DCE6).copy(alpha = 0.50f),
                    orbC = if (palette.isDark) Color(0xFF4B5563).copy(alpha = 0.12f) else Color(0xFFCBD5E1).copy(alpha = 0.38f)
                )
                BackgroundPresetId.OBSIDIAN_MESH -> BackgroundStops(
                    baseTop = Color(0xFF040508),
                    baseBottom = Color(0xFF0C0F16),
                    orbA = Color(0xFF475569).copy(alpha = 0.28f),
                    orbB = Color(0xFF1E293B).copy(alpha = 0.40f),
                    orbC = Color(0xFFCBD5E1).copy(alpha = 0.12f)
                )
                BackgroundPresetId.COSMIC_PLUM -> BackgroundStops(
                    baseTop = Color(0xFF0B0716),
                    baseBottom = Color(0xFF16102A),
                    orbA = Color(0xFFBF5AF2).copy(alpha = 0.26f),
                    orbB = Color(0xFF0A84FF).copy(alpha = 0.20f),
                    orbC = Color(0xFF5E5CE6).copy(alpha = 0.20f)
                )
                BackgroundPresetId.ABYSSAL_CYAN -> BackgroundStops(
                    baseTop = Color(0xFF040914),
                    baseBottom = Color(0xFF0A162B),
                    orbA = Color(0xFF0A84FF).copy(alpha = 0.28f),
                    orbB = Color(0xFF5AC8FA).copy(alpha = 0.18f),
                    orbC = Color(0xFF5E5CE6).copy(alpha = 0.20f)
                )
                BackgroundPresetId.STUDIO_SLATE -> BackgroundStops(
                    baseTop = Color(0xFF10131A),
                    baseBottom = Color(0xFF1B202C),
                    orbA = Color(0xFFE2E8F0).copy(alpha = 0.18f),
                    orbB = Color(0xFF60A5FA).copy(alpha = 0.16f),
                    orbC = Color(0xFF94A3B8).copy(alpha = 0.14f)
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(colors = listOf(c0, c1)))
                    .then(
                        if (effectiveBlur > 0.5f) Modifier.blur((effectiveBlur * 0.6f).dp) else Modifier
                    )
            ) {
                // Soft ambient refraction spheres that make Liquid Glass visibly bend light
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

private data class BackgroundStops(
    val baseTop: Color,
    val baseBottom: Color,
    val orbA: Color,
    val orbB: Color,
    val orbC: Color
)

/**
 * Heavy iOS 27 Liquid Glass surface container:
 * frosted translucent base + diagonal optical sheen + crisp specular rim highlight.
 */
@Composable
fun LiquidGlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(30.dp),
    containerColor: Color? = null,
    alphaOverride: Float? = null,
    elevation: Dp = 18.dp,
    borderWidth: Dp = 1.dp,
    highlighted: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    val baseColor = containerColor ?: palette.glassBase
    val glassOn = glass.glassEnabled
    val fillAlpha = if (glassOn) {
        (alphaOverride ?: glass.opacity).coerceIn(0.28f, 0.96f)
    } else {
        (alphaOverride ?: glass.opacity).coerceAtLeast(0.90f).coerceAtMost(0.98f)
    }
    val specular = if (glassOn) glass.specularIntensity.coerceIn(0.2f, 1.0f) else 0.38f

    val topGlow = palette.glassHighlight.copy(
        alpha = (if (palette.isDark) 0.22f else 0.72f) * specular * (if (highlighted) 1.35f else 1f)
    )
    val midSheen = baseColor.copy(alpha = fillAlpha)
    val bottomTint = baseColor.copy(alpha = (fillAlpha + 0.08f).coerceAtMost(0.98f))

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            if (highlighted) Color.White.copy(alpha = 0.72f * specular)
            else palette.glassBorderTop.copy(alpha = (if (palette.isDark) 0.56f else 0.88f) * specular),
            palette.glassHighlight.copy(alpha = 0.16f * specular),
            if (highlighted) palette.accent.copy(alpha = 0.48f * specular)
            else palette.glassBorderBottom.copy(alpha = 0.40f * specular)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (glassOn) elevation else elevation * 0.35f,
                shape = shape,
                ambientColor = if (highlighted) palette.accent.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.42f),
                spotColor = if (highlighted) palette.accent.copy(alpha = 0.26f) else Color.Black.copy(alpha = 0.52f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to midSheen,
                        0.55f to baseColor.copy(alpha = (fillAlpha * (if (glassOn) 0.92f else 1f)).coerceIn(0.05f, 0.98f)),
                        1f to bottomTint
                    )
                )
            )
            .drawWithContent {
                drawContent()
                if (glassOn) {
                    // Upper curved optical specular reflection
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(topGlow.copy(alpha = topGlow.alpha * 0.55f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.32f
                        )
                    )
                    // Diagonal caustic liquid refraction glint
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                palette.glassHighlight.copy(alpha = (if (palette.isDark) 0.055f else 0.18f) * specular),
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

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 520f),
        label = "tileScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> palette.accent.copy(alpha = if (palette.isDark) 0.28f else 0.22f)
            containerColor != null -> containerColor
            else -> palette.glassElevated.copy(alpha = (glass.opacity * 0.82f).coerceIn(0.32f, 0.9f))
        },
        label = "tileBg"
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            if (selected) palette.accent.copy(alpha = 0.9f)
            else palette.glassHighlight.copy(alpha = (if (palette.isDark) 0.34f else 0.82f) * glass.specularIntensity),
            palette.glassHighlight.copy(alpha = 0.08f),
            if (selected) palette.accentSecondary.copy(alpha = 0.65f)
            else palette.glassBorderBottom.copy(alpha = 0.4f)
        )
    )

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .clip(shape)
            .background(bgColor)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.glassHighlight.copy(alpha = if (palette.isDark) 0.13f else 0.50f),
                        Color.Transparent,
                        Color.Black.copy(alpha = if (palette.isDark) 0.14f else 0.03f)
                    )
                )
            )
            .border(
                width = if (selected) 1.3.dp else 0.9.dp,
                brush = rimBrush,
                shape = shape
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
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassPanel(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        alphaOverride = alphaOverride,
        elevation = 14.dp,
        borderWidth = 1.dp,
        highlighted = highlighted,
        content = content
    )
}

/**
 * Glossy iOS 27 Liquid Glass toggle switch.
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
                    else Color.White.copy(alpha = if (enabled) 0.16f else 0.08f)
                )
                .border(
                    width = 0.85.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (checked) 0.55f else 0.30f),
                            Color.White.copy(alpha = 0.08f)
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
 * Styled Liquid Glass slider matching iOS 27 controls.
 */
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
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = palette.accent,
            inactiveTrackColor = palette.glassHighlight.copy(alpha = if (palette.isDark) 0.16f else 0.28f),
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
        // Subtle left-to-right obsidian frost scrim for crisp white Apple-style text legibility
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
        // Top specular liquid glass reflection lip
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

        // Brand title on left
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

        // Top-right glass minimize & close orbs (48.dp touch target maintained!)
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
