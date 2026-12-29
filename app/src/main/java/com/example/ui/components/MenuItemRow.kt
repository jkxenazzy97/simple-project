package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bridge.MenuItem
import com.example.bridge.MenuItemType
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassDialog
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono

/**
 * Pure iOS 27 Liquid Glass menu row:
 * - No cluttered letter badges (A/B/C/P) before titles
 * - Uniform height, spacing, and sleek 46x27dp LiquidGlassToggle across all rows
 * - Tap disabled rows (or long/info in inspector) to see technical command details
 */
@Composable
fun MenuItemRow(
    item: MenuItem,
    useIndonesian: Boolean,
    isFavorite: Boolean,
    toggleValue: Boolean,
    sliderValue: Float,
    selectIndex: Int,
    textValue: String,
    colorValue: Long?,
    onOpenSubmenu: (String) -> Unit,
    onExecute: (MenuItem, Any?) -> Unit,
    onRequestConfirm: (MenuItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onInspect: (MenuItem) -> Unit,
    onPickColor: (MenuItem, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    val title = if (useIndonesian) item.labelId else item.label

    if (item.type == MenuItemType.SECTION_HEADER) {
        Text(
            text = title.uppercase(),
            fontFamily = TelemetryMono,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = palette.titleSection,
            letterSpacing = 1.0.sp,
            modifier = modifier.padding(top = 10.dp, bottom = 2.dp, start = 6.dp)
        )
        return
    }

    LiquidGlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (item.disabled) 0.50f else 1f)
            .testTag("menu_item_${item.key}")
            .clickable(
                enabled = item.type == MenuItemType.SUBMENU ||
                    item.type == MenuItemType.ACTION ||
                    item.type == MenuItemType.CONFIRM_ACTION ||
                    item.disabled
            ) {
                if (item.disabled) {
                    onInspect(item)
                } else {
                    when (item.type) {
                        MenuItemType.SUBMENU -> onOpenSubmenu(item.target)
                        MenuItemType.ACTION -> onExecute(item, null)
                        MenuItemType.CONFIRM_ACTION -> onRequestConfirm(item)
                        else -> Unit
                    }
                }
            },
        shape = RoundedCornerShape(16.dp),
        containerColor = palette.glassElevated,
        alphaOverride = (glass.opacity * 0.65f).coerceIn(0.03f, 0.58f),
        elevation = 0.dp,
        borderWidth = 0.75.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(start = 14.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (item.disabled) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = "Disabled",
                        tint = palette.danger,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = DisplaySans,
                        fontSize = 13.5.sp,
                        fontWeight = if (item.type == MenuItemType.SUBMENU) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (item.type == MenuItemType.SUBMENU) palette.titleDisplay else palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.disabled && item.reason != null) {
                        Text(
                            text = item.reason,
                            fontFamily = DisplaySans,
                            fontSize = 10.5.sp,
                            color = palette.danger,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (item.description.isNotBlank()) {
                        Text(
                            text = item.description,
                            fontFamily = DisplaySans,
                            fontSize = 10.5.sp,
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Subtle favorite toggle (uniform 48dp touch target, calm visual weight)
                if (item.type != MenuItemType.INFO && !item.disabled) {
                    IconButton(
                        onClick = { onToggleFavorite(item.key) },
                        modifier = Modifier.testTag("fav_${item.key}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) palette.warning else palette.textMuted.copy(alpha = 0.55f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Right control slot — uniform alignment across every row type
                when (item.type) {
                    MenuItemType.SUBMENU -> {
                        Box(
                            modifier = Modifier
                                .size(width = 34.dp, height = 34.dp)
                                .padding(end = 6.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open",
                                tint = palette.titleSection.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    MenuItemType.TOGGLE -> {
                        LiquidGlassToggle(
                            checked = toggleValue,
                            onCheckedChange = { onExecute(item, it) },
                            enabled = !item.disabled,
                            testTag = "toggle_${item.key}"
                        )
                    }
                    MenuItemType.ACTION -> {
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(palette.accent.copy(alpha = 0.14f))
                                .border(0.75.dp, palette.accent.copy(alpha = 0.38f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Run",
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    MenuItemType.CONFIRM_ACTION -> {
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(palette.danger.copy(alpha = 0.18f))
                                .border(0.75.dp, palette.danger.copy(alpha = 0.48f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = "Confirm",
                                tint = palette.danger,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    else -> Unit
                }
            }

            // Expanded interactive controls for Slider / Select / Text / Color
            if (!item.disabled) {
                when (item.type) {
                    MenuItemType.SLIDER -> {
                        val formatStr = if (item.decimals == 0) "%.0f" else "%.${item.decimals}f"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp, end = 10.dp)
                        ) {
                            LiquidGlassSlider(
                                value = sliderValue.coerceIn(item.min, item.max),
                                onValueChange = { onExecute(item, it) },
                                valueRange = item.min..item.max,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = formatStr.format(sliderValue),
                                fontFamily = TelemetryMono,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }

                    MenuItemType.SELECT -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, end = 8.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item.options.take(4).forEachIndexed { idx, opt ->
                                val active = idx == selectIndex
                                Surface(
                                    onClick = { onExecute(item, idx) },
                                    color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.48f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = opt,
                                        fontFamily = DisplaySans,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) palette.textPrimary else palette.textSecondary,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    MenuItemType.TEXT_INPUT -> {
                        var draft by remember(textValue) { mutableStateOf(textValue) }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, end = 8.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { draft = it },
                                singleLine = true,
                                placeholder = { Text(item.description, fontSize = 11.sp, maxLines = 1) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = palette.accent,
                                    unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.32f),
                                    focusedTextColor = palette.textPrimary,
                                    unfocusedTextColor = palette.textPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onExecute(item, draft) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = palette.onAccent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Set", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }

                    MenuItemType.COLOR_PICKER -> {
                        val swatches = listOf(0xFFF2F4F7, 0xFF0A84FF, 0xFF30D158, 0xFFBF5AF2, 0xFFFF9F0A, 0xFFFF453A)
                        val activeColor = colorValue ?: swatches.first()
                        Row(
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            swatches.forEach { hex ->
                                val selected = hex == activeColor
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (selected) 2.dp else 0.8.dp,
                                            color = if (selected) palette.textPrimary else palette.glassBorderBottom.copy(alpha = 0.45f),
                                            shape = CircleShape
                                        )
                                        .clickable { onPickColor(item, hex) }
                                )
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }
    }
}

@Composable
fun ItemInspectorDialog(
    item: MenuItem,
    onDismiss: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = item.labelId,
                fontFamily = DisplaySans,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = palette.titleDisplay
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailLine("Path", item.path)
                DetailLine("Key", item.key)
                DetailLine("Command", item.command ?: "— (submenu/UI)")
                DetailLine("Class", "${item.itemClass.name} — ${item.itemClass.defaultReason}")
                DetailLine("Type", "Code ${item.type}")
                if (item.keywords.isNotBlank()) DetailLine("Keywords", item.keywords)
                if (item.disabled && item.reason != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.reason,
                        color = palette.danger,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = palette.accent, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun DetailLine(label: String, value: String) {
    val palette = LocalTrainerPalette.current
    Column {
        Text(label.uppercase(), fontFamily = TelemetryMono, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
        Text(value, fontFamily = DisplaySans, fontSize = 12.sp, color = palette.textPrimary)
    }
}
