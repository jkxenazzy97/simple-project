package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NosConfig

/**
 * Pure N2O (NOS) HUD indicator using the user-provided n2o_icon.png.
 * Indicator only — NO tap toggle here (ON/OFF strictly inside Trainer menu).
 * States per spec:
 *  - Redup (dimmed)        = siap (ready)
 *  - Terang / biru menyala = sedang dipakai (boosting)
 *  - Merah                 = kosong / cooldown (2000 ms)
 */
@Composable
fun NosHud(
    config: NosConfig,
    modifier: Modifier = Modifier
) {
    val scale = (config.scalePercent / 100f).coerceIn(0.55f, 1.45f)
    val baseOpacity = (config.transparencyPercent / 100f).coerceIn(0.25f, 1f)
    val iconSize = (58f * scale).dp
    val barWidth = (64f * scale).dp
    val barHeight = (7f * scale).dp

    val infinite = rememberInfiniteTransition(label = "nosPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val isEmptyOrCooldown = config.isCooldown || config.tankLevel <= 0.001f
    val stateAlpha by animateFloatAsState(
        targetValue = when {
            config.isBoosting -> 1.0f
            isEmptyOrCooldown -> 0.88f
            else -> 0.56f // redup = siap
        },
        animationSpec = tween(140),
        label = "nosStateAlpha"
    )

    val barColor by animateColorAsState(
        targetValue = when {
            isEmptyOrCooldown -> Color(0xFFFF3B30) // merah = kosong / cooldown
            config.isBoosting -> Color(0xFF00D4FF) // biru terang menyala = sedang dipakai
            else -> Color(0xFF4CA8D6)              // biru redup = siap
        },
        animationSpec = tween(140),
        label = "nosBarColor"
    )

    val glowColor = when {
        config.isBoosting -> Color(0xFF00C8FF).copy(alpha = 0.65f * pulse)
        isEmptyOrCooldown -> Color(0xFFFF3B30).copy(alpha = 0.50f * pulse)
        else -> Color.Transparent
    }

    val colorFilter = when {
        isEmptyOrCooldown -> ColorFilter.colorMatrix(
            ColorMatrix().apply {
                setToScale(1.18f, 0.42f, 0.42f, 1f)
            }
        )
        !config.isBoosting -> ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(0.72f) }
        )
        else -> null
    }

    val fillRatio = config.tankLevel.coerceIn(0f, 1f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((5f * scale).dp),
        modifier = modifier
            .alpha(baseOpacity * stateAlpha)
            .testTag("nos_hud_indicator")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(iconSize)
        ) {
            if (glowColor.alpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = (16f * scale).dp,
                            shape = CircleShape,
                            ambientColor = glowColor,
                            spotColor = glowColor
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(glowColor, Color.Transparent)
                            )
                        )
                )
            }
            Image(
                painter = painterResource(id = R.drawable.ic_n2o_icon),
                contentDescription = "N2O Status",
                contentScale = ContentScale.Fit,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        // Tank fill bar directly under N2O icon
        Box(
            modifier = Modifier
                .width(barWidth)
                .height(barHeight)
                .clip(RoundedCornerShape(50))
                .background(Color(0xC8000000))
                .border(
                    width = 0.8.dp,
                    color = when {
                        config.isBoosting -> Color(0xFF7AEBFF)
                        isEmptyOrCooldown -> Color(0xFFFF6961)
                        else -> Color.White.copy(alpha = 0.28f)
                    },
                    shape = RoundedCornerShape(50)
                )
        ) {
            val fillBrush = when {
                config.isBoosting -> Brush.horizontalGradient(
                    listOf(Color(0xFF0096FF), Color(0xFF7DF0FF))
                )
                isEmptyOrCooldown -> Brush.horizontalGradient(
                    listOf(Color(0xFFFF3B30), Color(0xFFFF6961))
                )
                else -> Brush.horizontalGradient(
                    listOf(barColor.copy(alpha = 0.8f), barColor)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = if (config.isCooldown) (1f - config.cooldownRemainingMs / NosConfig.COOLDOWN_MS.toFloat()).coerceIn(0f, 1f) else fillRatio)
                    .background(fillBrush)
            )
        }
    }
}
