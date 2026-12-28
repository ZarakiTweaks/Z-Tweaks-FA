package com.flagship.animations.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flagship.animations.R
import com.flagship.animations.engine.TweakOption
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.CyanAccent
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.RoseError
import com.flagship.animations.ui.theme.VioletPrimary

private data class OptimizeVisualStyle(
    val iconRes: Int,
    val accent: Color
)

private fun styleForTweak(id: String): OptimizeVisualStyle = when (id) {
    "preset_balanced" -> OptimizeVisualStyle(R.drawable.ic_opt_optimal, Color(0xFF22D3EE))     // Cyan
    "preset_qualcomm" -> OptimizeVisualStyle(R.drawable.ic_opt_processor, Color(0xFF8B5CF6))   // Violet
    "preset_lite_ps" -> OptimizeVisualStyle(R.drawable.ic_opt_battery, Color(0xFF34D399))      // Green
    "preset_vulkan" -> OptimizeVisualStyle(R.drawable.ic_opt_graphics, Color(0xFF3B82F6))      // Blue
    "compile_all_apps" -> OptimizeVisualStyle(R.drawable.ic_opt_compile, Color(0xFF6366F1))    // Indigo
    "preset_debloater" -> OptimizeVisualStyle(R.drawable.ic_opt_debloater, Color(0xFFFB923C))  // Orange
    else -> OptimizeVisualStyle(R.drawable.ic_opt_optimal, CyanAccent)
}

@Composable
fun OptimizationSectionHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Tune, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Optimization Profiles",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun TweakFeatureCard(
    tweak: TweakOption,
    isInjected: Boolean,
    connected: Boolean,
    isBusy: Boolean,
    isQualcommDevice: Boolean = true,
    detectedSocLabel: String = "",
    debloaterSummary: String = "",
    compileMode: String,
    compileProgress: String = "",
    onCompileModeChange: (String) -> Unit,
    onToggle: (Boolean) -> Unit,
    onStartCompile: (String) -> Unit
) {
    val style = styleForTweak(tweak.id)
    val unsupportedProcessor = tweak.requiresQualcomm && !isQualcommDevice
    val effectiveEnabled = connected && !isBusy && !unsupportedProcessor

    var showCompileDialog by remember { mutableStateOf(false) }

    val borderColor = when {
        unsupportedProcessor -> RoseError.copy(alpha = 0.25f)
        isInjected -> style.accent.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Multicolour custom vector icon badge
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        style.accent.copy(alpha = 0.22f),
                                        style.accent.copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = style.accent.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = style.iconRes),
                            contentDescription = tweak.title,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tweak.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val badgeText = when {
                                unsupportedProcessor -> "Unsupported SoC"
                                tweak.id == "compile_all_apps" -> "Mode: $compileMode"
                                isInjected -> "Active"
                                else -> "Inactive"
                            }
                            val badgeColor = when {
                                unsupportedProcessor -> RoseError
                                isInjected -> style.accent
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor)
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeColor
                            )
                            Text(
                                text = "• ${tweak.subtitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (tweak.isToggleable) {
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = isInjected && !unsupportedProcessor,
                        enabled = effectiveEnabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = style.accent
                        )
                    )
                }
            }

            Text(
                text = if (unsupportedProcessor) {
                    "Requires a Qualcomm Snapdragon processor. Detected: ${detectedSocLabel.ifBlank { "Non-Qualcomm SoC" }}. Execution is disabled for safety."
                } else {
                    tweak.description
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (unsupportedProcessor) RoseError.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (tweak.id == "preset_debloater" && debloaterSummary.isNotBlank()) {
                Text(
                    text = "Last run: $debloaterSummary",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.accent,
                    fontWeight = FontWeight.Medium
                )
            }

            if (tweak.id == "compile_all_apps") {
                AnimatedVisibility(visible = compileProgress.isNotBlank(), enter = fadeIn(), exit = fadeOut()) {
                    Text(
                        text = compileProgress,
                        style = MaterialTheme.typography.labelSmall,
                        color = style.accent
                    )
                }
                FilledTonalButton(
                    onClick = { showCompileDialog = true },
                    enabled = connected && !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Compile Apps ($compileMode)", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showCompileDialog) {
        CompileProfileSelectionDialog(
            currentMode = compileMode,
            onDismiss = { showCompileDialog = false },
            onStart = { selectedMode ->
                showCompileDialog = false
                onCompileModeChange(selectedMode)
                onStartCompile(selectedMode)
            }
        )
    }
}

private data class CompileModeOption(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun CompileProfileSelectionDialog(
    currentMode: String,
    onDismiss: () -> Unit,
    onStart: (String) -> Unit
) {
    var selected by remember(currentMode) { mutableStateOf(currentMode) }
    val options = remember {
        listOf(
            CompileModeOption(
                id = "everything",
                title = "Everything",
                description = "Compile all supported system and user applications.",
                icon = Icons.Default.Layers,
                accent = Color(0xFF6366F1)
            ),
            CompileModeOption(
                id = "speed-profile",
                title = "Speed Profile",
                description = "Apply the existing speed-oriented compilation mode.",
                icon = Icons.Default.Speed,
                accent = Color(0xFF22D3EE)
            ),
            CompileModeOption(
                id = "speed",
                title = "Speed",
                description = "Apply the existing speed compilation mode.",
                icon = Icons.Default.Bolt,
                accent = Color(0xFF34D399)
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Select Compilation Profile",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { option ->
                    val isSelected = selected == option.id
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.01f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "compile_opt_scale"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) option.accent.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                            .border(
                                width = if (isSelected) 1.25.dp else 1.dp,
                                color = if (isSelected) option.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { selected = option.id }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(option.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = option.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = option.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = { selected = option.id }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStart(selected) }) {
                Text("Start", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
