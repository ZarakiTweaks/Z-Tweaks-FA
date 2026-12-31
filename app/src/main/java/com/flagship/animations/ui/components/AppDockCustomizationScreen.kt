package com.flagship.animations.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flagship.animations.core.DockConfig
import com.flagship.animations.ui.theme.LocalIsDarkTheme
import kotlin.math.roundToInt

/**
 * App Dock Customization screen (inside Themes).
 * Edits a draft copy of [DockConfig] with a live preview; Apply saves it,
 * Cancel discards changes, and Reset restores defaults.
 */
@Composable
fun AppDockCustomizationScreen(
    currentConfig: DockConfig,
    onApply: (DockConfig) -> Unit,
    onBack: () -> Unit
) {
    val isDarkMain = LocalIsDarkTheme.current
    var draft by remember(currentConfig) { mutableStateOf(currentConfig) }
    var previewDark by remember { mutableStateOf(isDarkMain) }

    val glowColorPresets = remember {
        listOf(
            null to "Auto",
            0xFFFFFFFFL to "White",
            0xFF8B5CF6L to "Violet",
            0xFF38BDF8L to "Cyan",
            0xFF34D399L to "Emerald",
            0xFFF43F5EL to "Crimson",
            0xFFFBBF24L to "Amber"
        )
    }

    val previewBlock: @Composable (Modifier) -> Unit = { mod ->
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            modifier = mod
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Live Preview", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = previewDark, onClick = { previewDark = true }, label = { Text("Dark") })
                        FilterChip(selected = !previewDark, onClick = { previewDark = false }, label = { Text("Light") })
                    }
                }

                // Sample backdrop so blur & transparency are obvious
                val bgBrush = if (previewDark) {
                    Brush.linearGradient(listOf(Color(0xFF1F1240), Color(0xFF0E2942), Color(0xFF10241E)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFFDDD6FE), Color(0xFFBAE6FD), Color(0xFFA7F3D0)))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(bgBrush),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val accent = MaterialTheme.colorScheme.primary
                    val glowColor = draft.edgeGlowColorArgb?.let { Color(it) } ?: accent
                    val dockBaseColor = if (draft.autoThemeColor || draft.customBgColorArgb == null) {
                        if (previewDark) Color(0xFF141720) else Color(0xFFF6F7FC)
                    } else {
                        Color(draft.customBgColorArgb!!)
                    }
                    val fillAlpha = (1f - draft.transparency).coerceIn(0.05f, 1f)
                    val shape = RoundedCornerShape(draft.cornerRadiusDp.dp)
                    val iconColor = if (previewDark) Color.White else Color(0xFF181A24)

                    val glowModifier = if (draft.edgeGlowEnabled && draft.edgeGlowIntensity > 0.01f) {
                        Modifier.border(
                            width = draft.edgeGlowWidthDp.dp,
                            color = glowColor.copy(alpha = (draft.edgeGlowIntensity * 0.9f).coerceIn(0f, 1f)),
                            shape = shape
                        )
                    } else {
                        Modifier
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                            .fillMaxWidth()
                            .height(60.dp)
                            .shadow(
                                elevation = if (draft.edgeGlowEnabled) (8 + draft.edgeGlowIntensity * 14).dp else 10.dp,
                                shape = shape,
                                ambientColor = if (draft.edgeGlowEnabled) glowColor.copy(alpha = draft.edgeGlowIntensity * 0.55f) else Color.Black.copy(alpha = 0.35f),
                                spotColor = if (draft.edgeGlowEnabled) glowColor.copy(alpha = draft.edgeGlowIntensity * 0.65f) else Color.Black.copy(alpha = 0.45f)
                            )
                            .clip(shape)
                            .background(dockBaseColor.copy(alpha = fillAlpha))
                            .border(
                                width = draft.borderThicknessDp.dp,
                                color = (if (previewDark) Color.White else Color.Black).copy(alpha = draft.borderOpacity),
                                shape = shape
                            )
                            .then(glowModifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Icons.Default.Home to "Home",
                                Icons.Default.AutoFixHigh to "Tweaks",
                                Icons.Default.Tune to "Optimize",
                                Icons.Default.Settings to "Settings"
                            ).forEachIndexed { idx, (icon, label) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        icon,
                                        contentDescription = label,
                                        tint = if (idx == 0) accent else iconColor.copy(alpha = 0.65f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx == 0) accent else iconColor.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val controlsBlock: @Composable (Modifier) -> Unit = { mod ->
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            modifier = mod
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DockSlider("Blur intensity", if (draft.blurRadiusDp < 0.5f) "Off" else "${draft.blurRadiusDp.roundToInt()} dp", draft.blurRadiusDp, 0f..40f) {
                    draft = draft.copy(blurRadiusDp = it)
                }
                DockSlider("Dock transparency", "${(draft.transparency * 100).roundToInt()}%", draft.transparency, 0f..0.95f) {
                    draft = draft.copy(transparency = it)
                }
                DockSlider("Corner radius", "${draft.cornerRadiusDp.roundToInt()} dp", draft.cornerRadiusDp, 12f..36f) {
                    draft = draft.copy(cornerRadiusDp = it)
                }
                DockSlider("Border opacity", "${(draft.borderOpacity * 100).roundToInt()}%", draft.borderOpacity, 0f..1f) {
                    draft = draft.copy(borderOpacity = it)
                }
                DockSlider("Border thickness", "${"%.1f".format(draft.borderThicknessDp)} dp", draft.borderThicknessDp, 0f..3f) {
                    draft = draft.copy(borderThicknessDp = it)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Edge / Contour Glow", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = draft.edgeGlowEnabled,
                        onCheckedChange = { draft = draft.copy(edgeGlowEnabled = it) }
                    )
                }

                if (draft.edgeGlowEnabled) {
                    DockSlider("Glow intensity", "${(draft.edgeGlowIntensity * 100).roundToInt()}%", draft.edgeGlowIntensity, 0f..1f) {
                        draft = draft.copy(edgeGlowIntensity = it)
                    }
                    DockSlider("Glow width", "${"%.1f".format(draft.edgeGlowWidthDp)} dp", draft.edgeGlowWidthDp, 0.5f..6f) {
                        draft = draft.copy(edgeGlowWidthDp = it)
                    }
                    Text("Glow color", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        glowColorPresets.forEach { (argb, _) ->
                            val selected = draft.edgeGlowColorArgb == argb
                            val swatch = argb?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { draft = draft.copy(edgeGlowColorArgb = argb) }
                            )
                        }
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cancel and go back")
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Text("App Dock Customization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Customize blur, transparency, borders & contour glow",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 600.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    previewBlock(Modifier.weight(1f))
                    controlsBlock(Modifier.weight(1.2f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    previewBlock(Modifier.fillMaxWidth())
                    controlsBlock(Modifier.fillMaxWidth())
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { draft = DockConfig() }, modifier = Modifier.weight(1f)) {
                Text("Reset")
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    onApply(draft.sanitized())
                    onBack()
                },
                modifier = Modifier.weight(1.2f)
            ) {
                Text("Apply")
            }
        }
    }
}

@Composable
private fun DockSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
