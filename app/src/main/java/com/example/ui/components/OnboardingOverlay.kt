package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizedStrings
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono

@Composable
fun OnboardingOverlay(
    strings: LocalizedStrings,
    initialOverlay: Boolean,
    initialNotif: Boolean,
    onComplete: (overlayGranted: Boolean, notifGranted: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    var overlayGranted by remember { mutableStateOf(initialOverlay) }
    var notifGranted by remember { mutableStateOf(initialNotif) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassPanel(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(32.dp),
            alphaOverride = 0.86f,
            highlighted = true
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "SIMP TRAINER — Simple Project",
                            fontFamily = TelemetryMono,
                            fontSize = 10.5.sp,
                            color = palette.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.onboardingTitle,
                            fontFamily = DisplaySans,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }

                Text(
                    text = strings.onboardingSubtitle,
                    fontFamily = DisplaySans,
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                    lineHeight = 19.sp
                )

                PermissionToggleCard(
                    icon = Icons.Rounded.Layers,
                    title = strings.enableOverlay,
                    subtitle = "SYSTEM_ALERT_WINDOW • menampilkan menu mengambang",
                    checked = overlayGranted,
                    onCheckedChange = { overlayGranted = it }
                )

                PermissionToggleCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = strings.enableNotifications,
                    subtitle = "POST_NOTIFICATIONS • notifikasi layanan foreground",
                    checked = notifGranted,
                    onCheckedChange = { notifGranted = it }
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onComplete(false, false) },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(strings.skipBtn, color = palette.textSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onComplete(overlayGranted, notifGranted) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("onboarding_continue_button")
                    ) {
                        Text(strings.continueBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(20.dp),
        containerColor = palette.glassElevated,
        alphaOverride = 0.65f,
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = palette.textPrimary)
                Text(subtitle, fontSize = 10.5.sp, color = palette.textMuted)
            }
            LiquidGlassToggle(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
