package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bridge.SessionMode
import com.example.ui.theme.LiquidGlassCapsule
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono

/**
 * Floating iOS 27 Liquid Glass monitor capsule (OFF by default — enabled via Trainer > HUD & Monitor).
 * Displays customizable segments: Real-time Clock (play-time reminder), FPS, Device Temp (°C), and RAM.
 */
@Composable
fun TelemetryCapsule(
    clock: String,
    fps: Int,
    ramMb: Float,
    tempC: Float,
    showClock: Boolean = true,
    showFps: Boolean = true,
    showTemp: Boolean = true,
    showRam: Boolean = false,
    sessionMode: SessionMode,
    trainerEnabled: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val dotColor = when {
        !trainerEnabled -> palette.textMuted
        sessionMode == SessionMode.ONLINE -> palette.danger
        sessionMode == SessionMode.SANDBOX -> palette.warning
        else -> palette.success
    }
    val tempColor = when {
        tempC >= 45f -> palette.danger
        tempC >= 40f -> palette.warning
        else -> palette.textPrimary
    }

    val segments = buildList {
        if (showClock) add(clock to palette.textPrimary)
        if (showFps) add((if (fps >= 0) "$fps FPS" else "— FPS") to palette.textPrimary)
        if (showTemp) add((if (tempC > 0f) "${"%.1f".format(tempC)}°C" else "--°C") to tempColor)
        if (showRam) add((if (ramMb >= 0f) "${"%.0f".format(ramMb)} MB" else "— MB") to palette.textSecondary)
    }.ifEmpty { listOf(clock to palette.textPrimary) }

    LiquidGlassCapsule(
        modifier = modifier
            .testTag("telemetry_capsule")
            .clickable(onClick = onTap),
        alphaOverride = 0.42f
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(9.dp))
            segments.forEachIndexed { index, (label, color) ->
                if (index > 0) {
                    Text(
                        text = "  •  ",
                        fontFamily = TelemetryMono,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.35f)
                    )
                }
                Text(
                    text = label,
                    fontFamily = TelemetryMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = color,
                    letterSpacing = 0.3.sp
                )
            }
        }
    }
}

