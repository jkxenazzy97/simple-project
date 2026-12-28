package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.example.bridge.GameDataVersion
import com.example.bridge.SessionMode
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import com.example.ui.components.CreatorSocialLinks
import com.example.ui.components.CreatorSocialSection
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.BackgroundPresetId
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.GlassColorSwatches
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import com.example.ui.theme.TrainerPalettes
import com.example.ui.theme.TrainerThemeId
import com.example.ui.theme.TrainerWallpaperPreset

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
    val useId = state.language == AppLanguage.ID

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Session Mode & Game Version selector (quick test for SP-only online guard!)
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
                        text = "Atur latar belakang layar utama Launcher (preset netral atau foto galeri tanpa izin penyimpanan).",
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
                            modifier = Modifier.testTag("pick_bg_photo_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Foto Launcher", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (state.customBackground != null) {
                            OutlinedButton(
                                onClick = { viewModel.clearCustomBackground() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.9.dp, palette.danger.copy(alpha = 0.6f))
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
                            Surface(
                                onClick = { viewModel.setMenuPosition(idx) },
                                color = if (state.menuPosition == idx) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    0.75.dp,
                                    if (state.menuPosition == idx) Color.White.copy(alpha = 0.58f) else Color.White.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = lbl,
                                    fontSize = 11.sp,
                                    fontWeight = if (state.menuPosition == idx) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (state.menuPosition == idx) palette.textPrimary else palette.textMuted,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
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
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reset Ukuran Panel", fontSize = 11.sp, color = palette.textPrimary)
                    }
                }
            }

            item {
                SettingsCard("Wallpaper Trainer (SIMP)") {
                    Text(
                        text = "Pilih Transparan Pure, preset kaca, atau foto galeri khusus untuk jendela trainer.",
                        fontSize = 11.sp,
                        color = palette.textMuted,
                        lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            modifier = Modifier.testTag("pick_trainer_wp_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Foto Trainer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (state.customTrainerWallpaper != null) {
                            OutlinedButton(
                                onClick = { viewModel.clearTrainerWallpaper() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.9.dp, palette.danger.copy(alpha = 0.6f))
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

        // Custom Toggle Color & UI Accent Color
        item {
            SettingsCard("Warna Toggle & Aksen") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Warna Toggle Aktif", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    LiquidGlassToggle(checked = true, onCheckedChange = {})
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassColorSwatches.toggleColors.forEach { sw ->
                        val active = state.toggleColorId == sw.id
                        Surface(
                            onClick = { viewModel.setToggleColor(sw.id) },
                            color = if (active) Color(sw.hex).copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.52f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(if (active) 1.4.dp else 0.8.dp, if (active) Color(sw.hex) else palette.glassBorderTop.copy(alpha = 0.22f)),
                            modifier = Modifier.testTag("toggle_color_${sw.id}")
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
                                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(sw.label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Warna Aksen Tombol & Tab", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillOption("Ikuti Tema", state.customAccentId == null) { viewModel.setCustomAccent(null) }
                    GlassColorSwatches.accentColors.forEach { sw ->
                        val active = state.customAccentId == sw.id
                        Surface(
                            onClick = { viewModel.setCustomAccent(sw.id) },
                            color = if (active) Color(sw.hex).copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.52f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(if (active) 1.4.dp else 0.8.dp, if (active) Color(sw.hex) else palette.glassBorderTop.copy(alpha = 0.22f)),
                            modifier = Modifier.testTag("accent_color_${sw.id}")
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
                                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(sw.label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
                            }
                        }
                    }
                }
            }
        }

        // iOS 27 Liquid Glass Controls (ONLY in Trainer Settings)
        if (isTrainer) {
            item {
                SettingsCard("iOS 27 Liquid Glass") {
                    LabeledSlider("Opasitas Kaca (8% = Transparan)", state.glassOpacity, 0.08f..0.95f, "%.0f%%", state.glassOpacity * 100f) {
                        viewModel.setGlassOpacity(it)
                    }
                    LabeledSlider("Blur Latar (API 31+)", state.backgroundBlur, 0f..34f, "%.0f dp", state.backgroundBlur) {
                        viewModel.setBackgroundBlur(it)
                    }
                    LabeledSlider("Kilau Specular Rim", state.specularIntensity, 0.2f..1.0f, "%.0f%%", state.specularIntensity * 100f) {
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
                }
            }
        }

        // 8 Themes
        item {
            SettingsCard("Tema (8 Pilihan)") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrainerThemeId.entries.forEach { tid ->
                        val p = TrainerPalettes.byId(tid)
                        val active = state.themeId == tid
                        Surface(
                            onClick = { viewModel.setTheme(tid) },
                            color = if (active) p.accent.copy(alpha = 0.25f) else palette.glassBase.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (active) 1.4.dp else 0.8.dp, if (active) p.accent else palette.glassBorderTop.copy(alpha = 0.25f)),
                            modifier = Modifier.testTag("theme_${tid.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(p.accent)
                                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(tid.displayName, fontSize = 11.5.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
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
                            color = palette.glassBase.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.7.dp, palette.glassBorderTop.copy(alpha = 0.2f))
                        ) {
                            Text(slot, fontSize = 10.5.sp, color = palette.textSecondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    }
                }
            }
        }

        // About & Creator Socials ONLY in Launcher Settings (Trainer gets a minimal caption)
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
                                fontSize = 13.sp,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Powered by Draccotech",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }
                        Surface(
                            color = palette.glassBase.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "v${CreatorSocialLinks.APP_VERSION}",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Launcher GTA V & overlay SIMP TRAINER v${CreatorSocialLinks.TRAINER_VERSION} bergaya iOS 27 Liquid Glass. Memakai MockGameBridge lokal tanpa hook native, file .so, atau aset berhak cipta.",
                        fontSize = 11.sp,
                        color = palette.textMuted,
                        lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.8.dp)
                            .background(Color.White.copy(alpha = 0.14f))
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
                            border = BorderStroke(0.9.dp, palette.accent.copy(alpha = 0.6f))
                        ) {
                            Text("Izin Overlay", color = palette.accent, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetAppPreferences() },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.9.dp, palette.danger.copy(alpha = 0.6f))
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
                    color = palette.textMuted,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.glassElevated,
        alphaOverride = 0.60f,
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(
                text = title.uppercase(),
                fontFamily = TelemetryMono,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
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
    val activeColor = if (dangerTint) palette.danger else palette.accent
    Surface(
        onClick = onClick,
        color = if (selected) activeColor.copy(alpha = 0.25f) else palette.glassBase.copy(alpha = 0.52f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.9.dp, if (selected) activeColor else palette.glassBorderTop.copy(alpha = 0.22f))
    ) {
        Text(
            text = label,
            fontFamily = DisplaySans,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) palette.textPrimary else palette.textSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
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
