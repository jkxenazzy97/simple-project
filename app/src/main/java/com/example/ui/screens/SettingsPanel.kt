package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bridge.GameDataVersion
import com.example.bridge.SessionMode
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.lerp
import com.example.ui.components.CreatorSocialLinks
import com.example.ui.components.CreatorSocialSection
import com.example.ui.components.IosActivitySpinner
import com.example.ui.components.PixelSpectrumBars
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.BackgroundPresetId
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.GlassColorSwatches
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import com.example.ui.theme.TrainerPalette
import com.example.ui.theme.TrainerPalettes
import com.example.ui.theme.TrainerThemeId
import com.example.ui.theme.TrainerWallpaperPreset
import com.example.ui.theme.UiDesignStyle
import kotlin.math.PI

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsPanel(
    state: SimpleUiState,
    strings: LocalizedStrings,
    viewModel: SimpleViewModel,
    onPickBackgroundPhoto: () -> Unit,
    onPickTrainerWallpaper: () -> Unit = {},
    isTrainer: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    val useId = state.language == AppLanguage.ID

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Global UI Design System Switcher: iOS 27 Liquid Glass vs Google Pixel Pure Android (Material You)
        item {
            SettingsCard("Gaya Sistem Antarmuka (iOS / Android)") {
                Text(
                    text = "Ubah seluruh bentuk panel, toggle, slider, navigasi, header Trainer, dan layar loading GTA V secara menyeluruh.",
                    fontSize = 11.sp,
                    color = palette.textMuted,
                    lineHeight = 15.5.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DesignStylePreviewCard(
                        style = UiDesignStyle.IOS_GLASS,
                        selected = state.uiDesignStyle == UiDesignStyle.IOS_GLASS,
                        onClick = { viewModel.setUiDesignStyle(UiDesignStyle.IOS_GLASS) },
                        modifier = Modifier.weight(1f)
                    )
                    DesignStylePreviewCard(
                        style = UiDesignStyle.PIXEL_ANDROID,
                        selected = state.uiDesignStyle == UiDesignStyle.PIXEL_ANDROID,
                        onClick = { viewModel.setUiDesignStyle(UiDesignStyle.PIXEL_ANDROID) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Session Mode & Game Version selector
        item {
            SettingsCard("Mode Sesi & Versi Data") {
                Text("Mode (Online memicu guard -3|SP-only)", fontSize = 11.sp, color = palette.textMuted)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SessionMode.entries.forEach { mode ->
                        PillOption(
                            label = if (useId) mode.labelId else mode.labelEn,
                            selected = state.sessionMode == mode,
                            dangerTint = mode == SessionMode.ONLINE,
                            onClick = { viewModel.setSessionMode(mode) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Versi Data Game (1.61.1 / 1.73.0)", fontSize = 11.sp, color = palette.textMuted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(GameDataVersion.V1_61_1, GameDataVersion.V1_73_0).forEach { ver ->
                        PillOption(
                            label = "${ver.label} (${ver.engineLib})",
                            selected = state.gameVersion == ver,
                            onClick = { viewModel.setGameVersion(ver) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Trainer SIMP Aktif", fontSize = 12.5.sp, color = palette.textPrimary)
                    LiquidGlassToggle(checked = state.trainerEnabled, onCheckedChange = { viewModel.setTrainerEnabled(it) })
                }
            }
        }

        // Launcher Wallpaper (ONLY in Launcher Settings)
        if (!isTrainer) {
            item {
                SettingsCard("Wallpaper Launcher") {
                    Text(
                        text = "Atur latar belakang layar utama Launcher (8 preset atmosfer atau foto galeri tanpa izin penyimpanan).",
                        fontSize = 11.sp,
                        color = palette.textMuted,
                        lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BackgroundPresetId.entries.forEach { preset ->
                            PillOption(
                                label = if (useId) preset.labelId else preset.labelEn,
                                selected = state.customBackground == null && state.backgroundPreset == preset,
                                onClick = { viewModel.setBackgroundPreset(preset) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPickBackgroundPhoto,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("pick_bg_photo_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Foto Launcher", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (state.customBackground != null) {
                            OutlinedButton(
                                onClick = { viewModel.clearCustomBackground() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.9.dp, palette.danger.copy(alpha = 0.6f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = palette.danger, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hapus", color = palette.danger, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Trainer Window Size, Position & Wallpaper (ONLY in Trainer Settings)
        if (isTrainer) {
            item {
                SettingsCard("Ukuran & Posisi Trainer") {
                    Text(
                        text = "Atur lebar & tinggi panel, atau tarik sudut kanan bawah jendela trainer. UI otomatis menyesuaikan ukuran.",
                        fontSize = 11.sp,
                        color = palette.textMuted,
                        lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    LabeledSlider("Lebar Panel", state.trainerWidthPercent.toFloat(), 48f..98f, "%.0f%%", state.trainerWidthPercent.toFloat()) {
                        viewModel.setTrainerWidthPercent(it.toInt())
                    }
                    LabeledSlider("Tinggi Panel", state.trainerHeightPercent.toFloat(), 56f..98f, "%.0f%%", state.trainerHeightPercent.toFloat()) {
                        viewModel.setTrainerHeightPercent(it.toInt())
                    }
                    LabeledSlider("Skala UI", state.uiScale, 0.86f..1.08f, "%.2fx", state.uiScale) {
                        viewModel.setUiScale(it)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Posisi Panel (Landscape)", fontSize = 11.sp, color = palette.textMuted)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Tengah", "Kiri", "Kanan").forEachIndexed { idx, lbl ->
                            val active = state.menuPosition == idx
                            Surface(
                                onClick = { viewModel.setMenuPosition(idx) },
                                color = if (active) palette.accent.copy(alpha = 0.24f) else palette.glassBase.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    0.85.dp,
                                    if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.26f)
                                ),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = lbl,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (active) palette.textPrimary else palette.textMuted,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.resetTrainerSize() },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.85.dp, palette.glassBorderTop.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Reset Ukuran Panel", fontSize = 11.sp, color = palette.textPrimary)
                    }
                }
            }

            item {
                SettingsCard("Wallpaper & Transparansi Trainer (SIMP)") {
                    Text(
                        text = "Khusus overlay SIMP TRAINER. Atur transparansi jendela hingga tembus pandang (4%–95%) atau pilih wallpaper trainer sendiri.",
                        fontSize = 11.sp,
                        color = palette.textMuted,
                        lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    LabeledSlider(
                        label = "Transparansi Trainer",
                        value = state.trainerOpacity,
                        range = 0.04f..0.95f,
                        format = "%.0f%%",
                        displayValue = state.trainerOpacity * 100f
                    ) {
                        viewModel.setTrainerOpacity(it)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PillOption(
                            label = "Mode Transparan (12%)",
                            selected = state.trainerOpacity <= 0.16f && state.trainerWallpaperPreset == TrainerWallpaperPreset.TRANSPARENT && state.customTrainerWallpaper == null,
                            onClick = {
                                viewModel.setTrainerWallpaperPreset(TrainerWallpaperPreset.TRANSPARENT)
                                viewModel.setTrainerOpacity(0.12f)
                            }
                        )
                        TrainerWallpaperPreset.entries.forEach { preset ->
                            PillOption(
                                label = if (useId) preset.labelId else preset.labelEn,
                                selected = state.customTrainerWallpaper == null && state.trainerWallpaperPreset == preset,
                                onClick = { viewModel.setTrainerWallpaperPreset(preset) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPickTrainerWallpaper,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("pick_trainer_wp_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Foto Trainer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (state.customTrainerWallpaper != null) {
                            OutlinedButton(
                                onClick = { viewModel.clearTrainerWallpaper() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.9.dp, palette.danger.copy(alpha = 0.6f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = palette.danger, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hapus", color = palette.danger, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Surface Style Controls with LIVE Interactive Preview
        item {
            SettingsCard(
                when {
                    glass.isPixel && isTrainer -> "Tampilan Material You (SIMP)"
                    glass.isPixel -> "Tampilan Material You (Launcher)"
                    isTrainer -> "iOS 27 Liquid Glass (SIMP)"
                    else -> "iOS 27 Liquid Glass (Launcher)"
                }
            ) {
                LiquidGlassLivePreview(
                    palette = palette,
                    glassEnabled = state.glassEnabled,
                    opacity = if (isTrainer) state.trainerOpacity else state.glassOpacity,
                    blurDp = if (isTrainer) state.trainerBlur else state.backgroundBlur,
                    specular = state.specularIntensity
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (glass.isPixel) "Efek Permukaan Tonal (Material You)" else "Efek Liquid Glass (Frost & Specular)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = when {
                                glass.isPixel && state.glassEnabled -> "Lapisan tonal adaptif & elevasi lembut aktif"
                                glass.isPixel -> "Mode solid kontras tinggi (ringan)"
                                state.glassEnabled -> "Kaca tembus pandang, blur & pantulan aktif"
                                else -> "Mode fallback solid ringan (tanpa blur)"
                            },
                            fontSize = 10.5.sp,
                            color = palette.textMuted
                        )
                    }
                    LiquidGlassToggle(
                        checked = state.glassEnabled,
                        onCheckedChange = { viewModel.setGlassEnabled(it) },
                        testTag = "settings_glass_enabled_toggle"
                    )
                }

                Spacer(Modifier.height(8.dp))
                if (!isTrainer) {
                    LabeledSlider(
                        if (glass.isPixel) "Kepekatan Permukaan Launcher" else "Transparansi Kaca Launcher",
                        state.glassOpacity,
                        0.06f..0.95f,
                        "%.0f%%",
                        state.glassOpacity * 100f
                    ) {
                        viewModel.setGlassOpacity(it)
                    }
                    LabeledSlider(
                        if (glass.isPixel) "Kelembutan Latar Launcher (API 31+)" else "Blur Latar Launcher (API 31+)",
                        state.backgroundBlur,
                        0f..34f,
                        "%.0f dp",
                        state.backgroundBlur
                    ) {
                        viewModel.setBackgroundBlur(it)
                    }
                } else {
                    LabeledSlider(
                        if (glass.isPixel) "Kelembutan Wallpaper Trainer" else "Blur Frost Wallpaper Trainer",
                        state.trainerBlur,
                        0f..34f,
                        "%.0f dp",
                        state.trainerBlur
                    ) {
                        viewModel.setTrainerBlur(it)
                    }
                }
                LabeledSlider(
                    if (glass.isPixel) "Intensitas Elevasi & Tepi" else "Kilau Specular Rim",
                    state.specularIntensity,
                    0.15f..1.0f,
                    "%.0f%%",
                    state.specularIntensity * 100f
                ) {
                    viewModel.setSpecularIntensity(it)
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Getaran Haptic", fontSize = 12.5.sp, color = palette.textPrimary)
                    LiquidGlassToggle(checked = state.hapticsEnabled, onCheckedChange = { viewModel.setHaptics(it) })
                }
                if (glass.opacity != (if (isTrainer) state.trainerOpacity else state.glassOpacity)) {
                    // noop semantic binding check
                }
            }
        }

        // Visual Curated Theme Gallery (20 Distinct Themes incl. Google Pixel Palettes)
        item {
            SettingsCard("Tema Warna (${TrainerThemeId.entries.size} Pilihan)") {
                Text(
                    text = "Tersedia tema Liquid Glass maupun palet resmi Google Pixel (Bay, Hazel, Rose, Porcelain) — cocok di kedua mode.",
                    fontSize = 11.sp,
                    color = palette.textMuted,
                    lineHeight = 15.5.sp
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrainerThemeId.entries.forEach { tid ->
                        ThemePreviewCard(
                            themeId = tid,
                            paletteOption = TrainerPalettes.byId(tid),
                            active = state.themeId == tid,
                            onClick = { viewModel.setTheme(tid) }
                        )
                    }
                }
            }
        }

        // Custom Toggle Color & UI Accent Color
        item {
            SettingsCard("Warna Toggle & Aksen") {
                var previewToggle by remember { mutableStateOf(true) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Warna Toggle Aktif (Pratinjau)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    LiquidGlassToggle(checked = previewToggle, onCheckedChange = { previewToggle = it })
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassColorSwatches.toggleColors.forEach { sw ->
                        val active = state.toggleColorId == sw.id
                        Surface(
                            onClick = { viewModel.setToggleColor(sw.id) },
                            color = if (active) Color(sw.hex).copy(alpha = 0.24f) else palette.glassBase.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(if (active) 1.4.dp else 0.8.dp, if (active) Color(sw.hex) else palette.glassBorderTop.copy(alpha = 0.28f)),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_color_${sw.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(sw.hex))
                                        .border(1.dp, palette.glassHighlight.copy(alpha = 0.7f), CircleShape)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(sw.label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Warna Aksen Tombol & Tab", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.titleSection)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillOption("Ikuti Tema", state.customAccentId == null) { viewModel.setCustomAccent(null) }
                    GlassColorSwatches.accentColors.forEach { sw ->
                        val active = state.customAccentId == sw.id
                        Surface(
                            onClick = { viewModel.setCustomAccent(sw.id) },
                            color = if (active) Color(sw.hex).copy(alpha = 0.24f) else palette.glassBase.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(if (active) 1.4.dp else 0.8.dp, if (active) Color(sw.hex) else palette.glassBorderTop.copy(alpha = 0.28f)),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("accent_color_${sw.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(sw.hex))
                                        .border(1.dp, palette.glassHighlight.copy(alpha = 0.7f), CircleShape)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(sw.label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Warna Font Judul & Subjudul", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.titleSection)
                Spacer(Modifier.height(6.dp))
                LiquidGlassPanel(
                    shape = RoundedCornerShape(14.dp),
                    containerColor = palette.glassRail,
                    opacityScale = 0.72f,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("Judul Utama (Simple / SIMP)", fontFamily = DisplaySans, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay)
                        Text("SUB-JUDUL SEKSI & KATEGORI", fontFamily = TelemetryMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.titleSection, letterSpacing = 0.8.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Item Utama", fontSize = 11.sp, color = palette.textPrimary)
                            Text("•", fontSize = 11.sp, color = palette.textMuted)
                            Text("Catatan / Deskripsi", fontSize = 11.sp, color = palette.textMuted)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillOption("Ikuti Tema", state.customTitleColorId == null) { viewModel.setCustomTitleColor(null) }
                    GlassColorSwatches.titleFontColors.forEach { sw ->
                        val active = state.customTitleColorId == sw.id
                        Surface(
                            onClick = { viewModel.setCustomTitleColor(sw.id) },
                            color = if (active) Color(sw.hex).copy(alpha = 0.24f) else palette.glassBase.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(if (active) 1.4.dp else 0.8.dp, if (active) Color(sw.hex) else palette.glassBorderTop.copy(alpha = 0.28f)),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("title_color_${sw.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(sw.hex))
                                        .border(1.dp, palette.glassHighlight.copy(alpha = 0.7f), CircleShape)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(sw.label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
                            }
                        }
                    }
                }
            }
        }

        // 6 Languages
        item {
            SettingsCard("Bahasa (6 Bahasa)") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        PillOption(
                            label = lang.nativeName,
                            selected = state.language == lang,
                            onClick = { viewModel.setLanguage(lang) }
                        )
                    }
                }
            }
        }

        // Gamepad Config (TX 104 / 105)
        item {
            SettingsCard("Gamepad (TX 104 / 105)") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SportsEsports, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Aktifkan Gamepad", fontSize = 12.5.sp, color = palette.textPrimary)
                    }
                    LiquidGlassToggle(
                        checked = state.gamepadConfig.enabled,
                        onCheckedChange = { en -> viewModel.updateGamepadConfig { it.copy(enabled = en) } }
                    )
                }
                Text("Combo buka: ${state.gamepadConfig.openCombo}", fontFamily = TelemetryMono, fontSize = 11.sp, color = palette.textSecondary)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.gamepadConfig.triggerSlots.forEach { slot ->
                        Surface(
                            color = palette.glassBase.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.75.dp, palette.glassBorderTop.copy(alpha = 0.28f))
                        ) {
                            Text(slot, fontSize = 10.5.sp, color = palette.textSecondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    }
                }
            }
        }

        // About & Creator Socials ONLY in Launcher Settings
        if (!isTrainer) {
            item {
                SettingsCard("Tentang Simple Project") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Simple Project — SIMP TRAINER",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "Powered by Draccotech",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.titleSection
                            )
                        }
                        Surface(
                            color = palette.glassBase.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.75.dp, palette.glassBorderTop.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "v${CreatorSocialLinks.APP_VERSION}",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Launcher GTA V & overlay SIMP TRAINER v${CreatorSocialLinks.TRAINER_VERSION} dengan dual gaya antarmuka (iOS 27 Liquid Glass & Google Pixel Material You) plus layar loading adaptif. Siap dihubungkan ke launcher asli melalui antarmuka GameBridge (saat ini menggunakan MockGameBridge lokal).",
                        fontSize = 11.sp,
                        color = palette.textMuted,
                        lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.8.dp)
                            .background(palette.glassBorderBottom.copy(alpha = 0.45f))
                    )
                    Spacer(Modifier.height(10.dp))
                    CreatorSocialSection(
                        compact = true,
                        onMessage = { msg -> viewModel.showToast(msg, isError = true) }
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.reopenOnboarding() },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.9.dp, palette.accent.copy(alpha = 0.6f)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Izin Overlay", color = palette.accent, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetAppPreferences() },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.9.dp, palette.danger.copy(alpha = 0.6f)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.RestartAlt, null, tint = palette.danger, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.reset, color = palette.danger, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "SIMP v${CreatorSocialLinks.TRAINER_VERSION}  •  Powered by Draccotech",
                    fontFamily = TelemetryMono,
                    fontSize = 10.sp,
                    color = palette.titleSection,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassLivePreview(
    palette: TrainerPalette,
    glassEnabled: Boolean,
    opacity: Float,
    blurDp: Float,
    specular: Float
) {
    val previewBlur = if (glassEnabled) (blurDp * 0.45f).coerceIn(0f, 15f) else 0f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(palette.bannerTintStart, palette.accent.copy(alpha = 0.35f), palette.bannerTintEnd)
                )
            )
            .border(0.8.dp, palette.glassBorderBottom.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
    ) {
        // Refraction orbs behind glass preview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .then(if (previewBlur > 0.4f) Modifier.blur(previewBlur.dp) else Modifier)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(palette.accent.copy(alpha = 0.72f)))
            Box(Modifier.size(52.dp).clip(CircleShape).background(palette.accentSecondary.copy(alpha = 0.65f)))
            Box(Modifier.size(38.dp).clip(CircleShape).background(palette.warning.copy(alpha = 0.55f)))
        }

        // Foreground live glass capsule preview using the real LiquidGlassPanel
        LiquidGlassPanel(
            shape = RoundedCornerShape(14.dp),
            containerColor = palette.glassElevated,
            opacityScale = 1.0f,
            highlighted = true,
            elevation = 6.dp,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                    val isPixel = LocalGlassConfig.current.isPixel
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isPixel -> "PRATINJAU MATERIAL YOU"
                                glassEnabled -> "PRATINJAU KACA LIVE"
                                else -> "PRATINJAU SOLID (NO BLUR)"
                            },
                            fontFamily = TelemetryMono,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent
                        )
                        Text(
                            text = "Opasitas ${(opacity * 100).toInt()}% • Blur ${blurDp.toInt()}dp • Rim ${(specular * 100).toInt()}%",
                            fontFamily = TelemetryMono,
                            fontSize = 10.sp,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(if (isPixel) CircleShape else RoundedCornerShape(10.dp))
                            .background(palette.accent)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isPixel) "Pixel M3" else "iOS 27",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.onAccent
                        )
                    }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    themeId: TrainerThemeId,
    paletteOption: TrainerPalette,
    active: Boolean,
    onClick: () -> Unit
) {
    val activeUiPalette = LocalTrainerPalette.current
    val isPixel = LocalGlassConfig.current.isPixel
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(if (isPixel) 22.dp else 16.dp),
        border = BorderStroke(
            width = if (active) 2.dp else 0.9.dp,
            color = if (active) paletteOption.accent else activeUiPalette.glassBorderTop.copy(alpha = 0.28f)
        ),
        modifier = Modifier
            .width(150.dp)
            .minimumInteractiveComponentSize()
            .testTag("theme_${themeId.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isPixel) {
                        Brush.verticalGradient(listOf(paletteOption.glassBase, paletteOption.glassRail))
                    } else {
                        Brush.linearGradient(
                            listOf(paletteOption.bannerTintStart, paletteOption.bannerTintEnd)
                        )
                    }
                )
                .padding(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(if (isPixel) CircleShape else RoundedCornerShape(9.dp))
                        .background(
                            if (isPixel) lerp(paletteOption.glassElevated, paletteOption.accent, 0.14f)
                            else paletteOption.glassElevated.copy(alpha = 0.86f)
                        )
                        .border(
                            width = if (isPixel) 0.dp else 0.8.dp,
                            color = if (isPixel) Color.Transparent else paletteOption.glassBorderTop.copy(alpha = 0.72f),
                            shape = if (isPixel) CircleShape else RoundedCornerShape(9.dp)
                        )
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(paletteOption.accent)
                            )
                            Box(
                                Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(paletteOption.accentSecondary)
                            )
                        }
                        if (active) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Aktif",
                                tint = paletteOption.accent,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = if (themeId.tag == "Pixel") "Pixel" else if (themeId.isDark) "Gelap" else "Terang",
                                fontFamily = TelemetryMono,
                                fontSize = 8.sp,
                                color = paletteOption.textMuted
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = themeId.displayName,
                        fontFamily = DisplaySans,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        color = paletteOption.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DesignStylePreviewCard(
    style: UiDesignStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val isPixelOption = style == UiDesignStyle.PIXEL_ANDROID
    val transition = rememberInfiniteTransition(label = "styleCardWave")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "styleWavePhase"
    )
    Surface(
        onClick = onClick,
        color = when {
            selected && isPixelOption -> lerp(palette.glassBase, palette.accent, 0.22f)
            selected -> palette.accent.copy(alpha = 0.18f)
            else -> palette.glassBase.copy(alpha = 0.56f)
        },
        shape = RoundedCornerShape(if (isPixelOption) 26.dp else 18.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 0.9.dp,
            color = if (selected) palette.accent else palette.textMuted.copy(alpha = 0.26f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("design_style_${style.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Live miniature preview of the platform's loader & switch personality
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(if (isPixelOption) RoundedCornerShape(18.dp) else RoundedCornerShape(12.dp))
                    .background(
                        if (isPixelOption) palette.glassRail
                        else palette.glassElevated.copy(alpha = 0.72f)
                    )
                    .border(
                        width = 0.7.dp,
                        color = if (isPixelOption) Color.Transparent else palette.glassBorderTop.copy(alpha = 0.42f),
                        shape = if (isPixelOption) RoundedCornerShape(18.dp) else RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (isPixelOption) {
                        PixelSpectrumBars(
                            phase = wavePhase,
                            colors = listOf(palette.accent, palette.accentSecondary, palette.success, palette.warning, palette.accent),
                            modifier = Modifier.width(62.dp).height(18.dp)
                        )
                        // Mini M3 checkmark switch
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(20.dp)
                                .clip(CircleShape)
                                .background(palette.accent),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Check, null, tint = palette.accent, modifier = Modifier.size(10.dp))
                            }
                        }
                    } else {
                        IosActivitySpinner(
                            color = palette.titleDisplay,
                            size = 20.dp
                        )
                        // Mini iOS oval switch
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(18.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF30D158)),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 1.5.dp)
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = style.displayName,
                    fontFamily = DisplaySans,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleDisplay,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (selected) {
                    Icon(Icons.Rounded.Check, "Aktif", tint = palette.accent, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = style.subtitle,
                fontSize = 9.5.sp,
                color = palette.textMuted,
                maxLines = 2,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    val palette = LocalTrainerPalette.current
    val isPixel = LocalGlassConfig.current.isPixel
    LiquidGlassPanel(
        shape = RoundedCornerShape(if (isPixel) 26.dp else 22.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.84f,
        elevation = if (isPixel) 2.dp else 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(
                text = title.uppercase(),
                fontFamily = TelemetryMono,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleSection,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun PillOption(
    label: String,
    selected: Boolean,
    dangerTint: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val isPixel = LocalGlassConfig.current.isPixel
    val activeColor = if (dangerTint) palette.danger else palette.accent
    Surface(
        onClick = onClick,
        color = when {
            isPixel && selected -> activeColor
            selected -> activeColor.copy(alpha = 0.25f)
            else -> palette.glassBase.copy(alpha = if (isPixel) 0.72f else 0.48f)
        },
        shape = if (isPixel) CircleShape else RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 0.9.dp,
            color = if (selected) activeColor else if (isPixel) palette.textMuted.copy(alpha = 0.22f) else palette.glassBorderTop.copy(alpha = 0.28f)
        ),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            text = label,
            fontFamily = DisplaySans,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (isPixel && selected) palette.onAccent else if (selected) palette.textPrimary else palette.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: String,
    displayValue: Float,
    onChange: (Float) -> Unit
) {
    val palette = LocalTrainerPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, color = palette.textPrimary)
            Text(format.format(displayValue), fontFamily = TelemetryMono, fontSize = 11.5.sp, color = palette.accent, fontWeight = FontWeight.Bold)
        }
        LiquidGlassSlider(value = value, onValueChange = onChange, valueRange = range)
    }
}
