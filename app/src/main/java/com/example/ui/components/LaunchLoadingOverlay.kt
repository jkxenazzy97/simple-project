package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.state.SimpleUiState
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import com.example.ui.theme.UiDesignStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen adaptive launch overlay displayed while GTA V initializes:
 * - iOS 27 Glass mode: frosted translucent card with classic 12-spoke spinning UIActivityIndicator.
 * - Google Pixel Android mode: Material You expressive rotating scalloped badge, pulsing multi-color
 *   spectrum bars, and wavy M3 Expressive linear progress bar.
 */
@Composable
fun LaunchLoadingOverlay(
    state: SimpleUiState,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = state.launchProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
        label = "launchProgress"
    )

    // Consume background touches while loading
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("launch_loading_overlay"),
        contentAlignment = Alignment.Center
    ) {
        if (state.uiDesignStyle == UiDesignStyle.PIXEL_ANDROID) {
            PixelLaunchLoadingScreen(
                state = state,
                progress = animatedProgress,
                onCancel = onCancel
            )
        } else {
            IosLaunchLoadingScreen(
                state = state,
                progress = animatedProgress,
                onCancel = onCancel
            )
        }
    }
}

@Composable
private fun IosLaunchLoadingScreen(
    state: SimpleUiState,
    progress: Float,
    onCancel: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val pct = (progress * 100f).toInt().coerceIn(0, 100)
    val scrim = if (palette.isDark) Color(0xCC06080E) else Color(0xCCE8EEF8)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        lerp(scrim, palette.accent, 0.08f),
                        scrim
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassPanel(
            shape = RoundedCornerShape(32.dp),
            containerColor = palette.glassElevated,
            alphaOverride = if (palette.isDark) 0.78f else 0.88f,
            elevation = 24.dp,
            highlighted = true,
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(min = 290.dp, max = 420.dp)
                .testTag("ios_launch_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Classic 12-spoke spinning iOS Activity Indicator
                IosActivitySpinner(
                    color = palette.titleDisplay,
                    size = 54.dp
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Memuat GTA V…",
                        fontFamily = DisplaySans,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.titleDisplay,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = "Simple 1.0  •  GTA V ${state.gameVersion.label}  •  ${state.sessionMode.labelId}",
                        fontFamily = TelemetryMono,
                        fontSize = 10.sp,
                        color = palette.titleSection,
                        textAlign = TextAlign.Center
                    )
                }

                // Hairline iOS glass progress bar
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(palette.textMuted.copy(alpha = 0.24f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.accentSecondary, palette.accent)
                                    )
                                )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tahap ${state.launchStepIndex.coerceAtLeast(1)}/${state.launchTotalSteps}",
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            color = palette.textMuted
                        )
                        Text(
                            text = "$pct%",
                            fontFamily = TelemetryMono,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent
                        )
                    }
                }

                Text(
                    text = state.launchCurrentLabel.ifBlank { "Menyiapkan runtime permainan…" },
                    fontFamily = DisplaySans,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                OutlinedButton(
                    onClick = onCancel,
                    shape = CircleShape,
                    border = BorderStroke(0.9.dp, palette.glassBorderTop.copy(alpha = 0.42f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.glassRail.copy(alpha = 0.40f),
                        contentColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("launch_cancel_button")
                ) {
                    Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Batalkan", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Classic iOS UIActivityIndicatorView-style 12-spoke tapered capsule spinner.
 */
@Composable
fun IosActivitySpinner(
    color: Color,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "iosSpinner")
    val stepFloat by transition.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 960, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "iosSpinnerStep"
    )
    val activeStep = stepFloat.toInt() % 12

    Canvas(modifier = modifier.size(size)) {
        val spokeCount = 12
        val radius = this.size.minDimension / 2f
        val spokeLength = radius * 0.40f
        val spokeWidth = (radius * 0.145f).coerceAtLeast(2.2f)
        val innerRadius = radius * 0.50f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        for (i in 0 until spokeCount) {
            val distBehind = (activeStep - i + spokeCount) % spokeCount
            val alpha = (1f - (distBehind / spokeCount.toFloat()) * 0.84f).coerceIn(0.16f, 1f)
            val angleDeg = i * (360f / spokeCount)
            rotate(degrees = angleDeg, pivot = center) {
                drawRoundRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(center.x - spokeWidth / 2f, center.y - innerRadius - spokeLength),
                    size = Size(spokeWidth, spokeLength),
                    cornerRadius = CornerRadius(spokeWidth / 2f, spokeWidth / 2f)
                )
            }
        }
    }
}

@Composable
private fun PixelLaunchLoadingScreen(
    state: SimpleUiState,
    progress: Float,
    onCancel: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val pct = (progress * 100f).toInt().coerceIn(0, 100)
    val transition = rememberInfiniteTransition(label = "pixelLaunch")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pixelWavePhase"
    )
    val rotationDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pixelScallopRotate"
    )

    val bgBase = if (palette.isDark) palette.glassRail else palette.glassBase
    val cardBg = if (palette.isDark) lerp(palette.glassBase, palette.accent, 0.06f) else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBase),
        contentAlignment = Alignment.Center
    ) {
        // Ambient Pixel Material You tonal rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minD = size.minDimension
            val breath = 1f + 0.05f * sin(phase)
            drawCircle(
                color = palette.accent.copy(alpha = if (palette.isDark) 0.11f else 0.16f),
                radius = minD * 0.46f * breath,
                center = Offset(size.width * 0.5f, size.height * 0.5f)
            )
            drawCircle(
                color = palette.accentSecondary.copy(alpha = if (palette.isDark) 0.08f else 0.12f),
                radius = minD * 0.68f,
                center = Offset(size.width * 0.5f, size.height * 0.5f),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Surface(
            color = cardBg,
            shape = RoundedCornerShape(36.dp),
            border = BorderStroke(1.dp, palette.textMuted.copy(alpha = if (palette.isDark) 0.18f else 0.12f)),
            shadowElevation = 6.dp,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(min = 300.dp, max = 460.dp)
                .testTag("pixel_launch_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Rotating scalloped M3 Expressive badge + animated play emblem
                Box(
                    modifier = Modifier.size(84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val baseR = size.minDimension * 0.40f
                        val amp = size.minDimension * 0.055f
                        val lobes = 10
                        val path = Path()
                        val pts = 96
                        for (i in 0..pts) {
                            val theta = (i.toFloat() / pts) * (2f * PI).toFloat()
                            val r = baseR + amp * cos(lobes * theta + phase)
                            val x = cx + r * cos(theta)
                            val y = cy + r * sin(theta)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        path.close()
                        rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
                            drawPath(
                                path = path,
                                color = palette.accent.copy(alpha = if (palette.isDark) 0.24f else 0.18f)
                            )
                            drawPath(
                                path = path,
                                color = palette.accent,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Memuat",
                            tint = palette.onAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                // Multi-color Pixel Spectrum wave equalizer bars
                PixelSpectrumBars(
                    phase = phase,
                    colors = listOf(
                        palette.accent,
                        palette.accentSecondary,
                        palette.success,
                        palette.warning,
                        palette.accent,
                        palette.accentSecondary,
                        palette.accent
                    ),
                    modifier = Modifier
                        .width(156.dp)
                        .height(28.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Menyiapkan GTA V",
                            fontFamily = DisplaySans,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.titleDisplay,
                            letterSpacing = (-0.4).sp
                        )
                        Text(
                            text = "Pixel M3 • GTA V ${state.gameVersion.label} • ${state.sessionMode.labelId}",
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            color = palette.titleSection
                        )
                    }
                    Surface(
                        color = palette.accent,
                        shape = CircleShape
                    ) {
                        Text(
                            text = "$pct%",
                            fontFamily = TelemetryMono,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.onAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Authentic M3 Expressive Wavy Linear Progress Indicator
                PixelWavyLinearProgress(
                    progress = progress,
                    phase = phase,
                    activeColor = palette.accent,
                    inactiveColor = palette.textMuted.copy(alpha = if (palette.isDark) 0.28f else 0.20f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                )

                // Step pills (1..7)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val total = state.launchTotalSteps.coerceAtLeast(1)
                    for (step in 1..total) {
                        val filled = step <= state.launchStepIndex
                        val current = step == state.launchStepIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        current -> palette.accentSecondary
                                        filled -> palette.accent
                                        else -> palette.textMuted.copy(alpha = 0.22f)
                                    }
                                )
                        )
                    }
                }

                Text(
                    text = state.launchCurrentLabel.ifBlank { "Menghubungkan sistem peluncuran…" },
                    fontFamily = DisplaySans,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    onClick = onCancel,
                    shape = CircleShape,
                    color = lerp(cardBg, palette.accent, 0.14f),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("launch_cancel_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Close, null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Batalkan",
                            fontFamily = DisplaySans,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Animated Google Pixel spectrum equalizer bar cluster.
 */
@Composable
fun PixelSpectrumBars(
    phase: Float,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = colors.size.coerceAtLeast(1)
        val gap = 6.dp.toPx()
        val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(4f)
        val maxH = size.height
        val minH = (maxH * 0.24f).coerceAtLeast(6f)
        val cy = size.height / 2f

        for (i in 0 until count) {
            val wave = 0.5f + 0.5f * sin(phase * 2f - i * 0.68f)
            val barH = minH + (maxH - minH) * wave
            val x = i * (barW + gap)
            drawRoundRect(
                color = colors[i],
                topLeft = Offset(x, cy - barH / 2f),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

/**
 * Material 3 Expressive wavy linear progress track with rounded end cap & stop indicator dot.
 */
@Composable
fun PixelWavyLinearProgress(
    progress: Float,
    phase: Float,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cy = size.height / 2f
        val stroke = 4.dp.toPx()
        val gap = 8.dp.toPx()
        val activeEnd = (size.width * progress.coerceIn(0.04f, 1f)).coerceAtMost(size.width)

        // Sinusoidal active wave path
        val path = Path()
        val wavelength = 24.dp.toPx()
        val amplitude = 3.2.dp.toPx()
        var x = stroke / 2f
        val endX = (activeEnd - stroke / 2f).coerceAtLeast(x)
        var first = true
        while (x <= endX) {
            val y = cy + sin((x / wavelength) * (2f * PI).toFloat() - phase * 2f) * amplitude
            if (first) {
                path.moveTo(x, y)
                first = false
            } else {
                path.lineTo(x, y)
            }
            x += 3.5f
        }
        drawPath(
            path = path,
            color = activeColor,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        // Straight inactive tonal bar after small expressive gap
        val inactiveStart = (activeEnd + gap).coerceAtMost(size.width)
        if (size.width - inactiveStart > stroke) {
            drawLine(
                color = inactiveColor,
                start = Offset(inactiveStart, cy),
                end = Offset(size.width - stroke / 2f, cy),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = activeColor.copy(alpha = 0.72f),
                radius = 2.4.dp.toPx(),
                center = Offset(size.width - stroke / 2f, cy)
            )
        }
    }
}
