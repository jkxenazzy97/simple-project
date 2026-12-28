package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono

data class CreatorSocialItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val url: String,
    @DrawableRes val iconRes: Int,
    val iconGradient: List<Color>,
    val rimColor: Color
)

object CreatorSocialLinks {
    const val APP_VERSION = "1.0"
    const val TRAINER_VERSION = "1.0"

    const val INSTAGRAM_URL = "https://www.instagram.com/hoffencaffein?knvt=MXRuZnl4MHllbGg4Yg=="
    const val WHATSAPP_CHANNEL_URL = "https://whatsapp.com/channel/0029VbDb0SYAe5Vm8V03mj2L"
    const val TIKTOK_URL = "https://www.tiktok.com/@draccotech?_r=1&_t=ZS-9CbG1FUtQ5E"
    const val SOCIABUZZ_URL = "https://sociabuzz.com/draccotech"

    val items: List<CreatorSocialItem> = listOf(
        CreatorSocialItem(
            id = "instagram",
            title = "Instagram",
            subtitle = "@hoffencaffein",
            badge = "FOLLOW",
            url = INSTAGRAM_URL,
            iconRes = R.drawable.ic_social_instagram,
            iconGradient = listOf(Color(0xCCFD5949), Color(0xCCD6249F), Color(0xCC285AEB)),
            rimColor = Color(0x66FFFFFF)
        ),
        CreatorSocialItem(
            id = "tiktok",
            title = "TikTok",
            subtitle = "@draccotech",
            badge = "FOLLOW",
            url = TIKTOK_URL,
            iconRes = R.drawable.ic_social_tiktok,
            iconGradient = listOf(Color(0xCC1E2028), Color(0xCC12141A)),
            rimColor = Color(0x8869C9D0)
        ),
        CreatorSocialItem(
            id = "whatsapp",
            title = "Saluran WhatsApp",
            subtitle = "Tutorial GTA V, Mod & Trainer",
            badge = "TUTORIAL",
            url = WHATSAPP_CHANNEL_URL,
            iconRes = R.drawable.ic_social_whatsapp,
            iconGradient = listOf(Color(0xCC25D366), Color(0xCC128C7E)),
            rimColor = Color(0x66FFFFFF)
        ),
        CreatorSocialItem(
            id = "sociabuzz",
            title = "SociaBuzz",
            subtitle = "Support & Donasi • draccotech",
            badge = "DONATE",
            url = SOCIABUZZ_URL,
            iconRes = R.drawable.ic_social_sociabuzz,
            iconGradient = listOf(Color(0xCC74C62C), Color(0xCC2EA043)),
            rimColor = Color(0x66FFFFFF)
        )
    )
}

fun openExternalUrl(context: Context, url: String, onError: (String) -> Unit) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        onError("Tidak bisa membuka tautan di perangkat ini")
    }
}

/**
 * Reusable iOS 27 Liquid Glass creator social media & donation grid.
 * Uses uniform optical icon containers and authentic vector brand marks for Instagram,
 * TikTok, WhatsApp Channel, and SociaBuzz.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatorSocialSection(
    compact: Boolean = false,
    onMessage: (String) -> Unit = {}
) {
    val palette = LocalTrainerPalette.current
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
    ) {
        Text(
            text = "SOSIAL MEDIA & DUKUNGAN PEMBUAT",
            fontFamily = TelemetryMono,
            fontSize = if (compact) 9.5.sp else 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textSecondary,
            letterSpacing = 0.8.sp
        )

        Text(
            text = "Hai guys! Jangan lupa follow Instagram & TikTok buat update terbaru, dan dukung project ini lewat donasi di SociaBuzz.",
            fontFamily = DisplaySans,
            fontSize = if (compact) 11.sp else 12.5.sp,
            color = palette.textSecondary,
            lineHeight = if (compact) 16.sp else 18.sp
        )

        // Highlight callout for WhatsApp Channel tutorials
        Surface(
            color = palette.glassElevated.copy(alpha = 0.50f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        openExternalUrl(context, CreatorSocialLinks.WHATSAPP_CHANNEL_URL, onMessage)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("social_whatsapp_callout"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Brush.linearGradient(listOf(Color(0xCC25D366), Color(0xCC128C7E))))
                        .border(0.7.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_social_whatsapp),
                        contentDescription = "Saluran WhatsApp",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Mau tutorial cara pasang file download GTA 5, mod GTA 5, mod pack, trainer, dan lainnya? Cek di Saluran WhatsApp resmi!",
                    fontFamily = DisplaySans,
                    fontSize = if (compact) 10.5.sp else 11.5.sp,
                    color = palette.textPrimary,
                    lineHeight = if (compact) 15.sp else 16.5.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Uniform aligned 2-column grid of brand icon tiles
        if (compact) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CreatorSocialLinks.items.forEach { item ->
                    SocialGlassTile(
                        item = item,
                        compact = true,
                        onClick = { openExternalUrl(context, item.url, onMessage) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            val rows = CreatorSocialLinks.items.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { item ->
                            SocialGlassTile(
                                item = item,
                                compact = false,
                                onClick = { openExternalUrl(context, item.url, onMessage) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialGlassTile(
    item: CreatorSocialItem,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val shape = RoundedCornerShape(16.dp)
    val badgeSize = if (compact) 36.dp else 40.dp
    val iconSize = if (compact) 19.dp else 21.dp

    Surface(
        onClick = onClick,
        color = palette.glassElevated.copy(alpha = 0.56f),
        shape = shape,
        border = BorderStroke(
            width = 0.85.dp,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.10f))
            )
        ),
        modifier = modifier
            .heightIn(min = 56.dp)
            .testTag("social_${item.id}_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Identical iOS 27 Liquid Glass squircle container for every brand icon
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(item.iconGradient))
                    .border(0.85.dp, item.rimColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Subtle top specular sheen for Liquid Glass depth
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.24f), Color.Transparent)
                            )
                        )
                )
                Icon(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.title,
                    tint = Color.White,
                    modifier = Modifier.size(iconSize)
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.title,
                        fontFamily = DisplaySans,
                        fontSize = if (compact) 12.sp else 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.22f))
                    ) {
                        Text(
                            text = item.badge,
                            fontFamily = TelemetryMono,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Spacer(Modifier.height(1.dp))
                Text(
                    text = item.subtitle,
                    fontFamily = DisplaySans,
                    fontSize = if (compact) 10.sp else 11.sp,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(6.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "Buka ${item.title}",
                tint = palette.textSecondary.copy(alpha = 0.85f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
