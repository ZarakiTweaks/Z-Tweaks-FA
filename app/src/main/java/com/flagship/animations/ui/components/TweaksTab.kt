package com.flagship.animations.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flagship.animations.ui.TweaksState
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.CyanAccent
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.VioletGlow
import com.flagship.animations.ui.theme.VioletPrimary

@Composable
fun TweaksTabContent(
    tweaks: TweaksState,
    connected: Boolean,
    isBusy: Boolean,
    onRefresh: () -> Unit,
    onToggleAod: (Boolean) -> Unit,
    onUpdateAodOptions: (fullScreen: Boolean, allDay: Boolean) -> Unit,
    onApplyAnimLevel: (String) -> Unit,
    onToggleGlassBlur: (Boolean) -> Unit,
    onToggleLiveBlur: (Boolean) -> Unit,
    onToggleContourGlow: (Boolean) -> Unit,
    onToggleLiveAlertBlur: (Boolean) -> Unit,
    onRestartSystemUi: () -> Unit,
    onApplyShelfMode: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Always-On Display (AOD) Section
        TweaksSectionCard(
            title = "Always-On Display (AOD)",
            icon = Icons.Default.Brightness2,
            iconTint = CyanAccent,
            trailing = {
                IconButton(onClick = onRefresh, enabled = connected && !isBusy, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh AOD", tint = VioletGlow)
                }
            }
        ) {
            TweaksSwitchRow(
                title = "Master AOD",
                subtitle = if (tweaks.aodEnabled) "Enabled (Setting_AodState=${if (tweaks.aodFullScreen) 2 else 1})" else "Disabled",
                checked = tweaks.aodEnabled,
                enabled = connected && !isBusy,
                onCheckedChange = onToggleAod
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            TweaksSwitchRow(
                title = "Full screen AOD",
                subtitle = "2 = Full screen • 1 = Partial screen",
                checked = tweaks.aodFullScreen,
                enabled = connected && !isBusy,
                onCheckedChange = { onUpdateAodOptions(it, tweaks.aodAllDayPanoramic) }
            )
            TweaksSwitchRow(
                title = "All-day panoramic",
                subtitle = "oplus_keyguard_panoramic_aod_all_day_support",
                checked = tweaks.aodAllDayPanoramic,
                enabled = connected && !isBusy,
                onCheckedChange = { onUpdateAodOptions(tweaks.aodFullScreen, it) }
            )
        }

        // 2. Animations Section (persist.sys.oplus.anim_level)
        TweaksSectionCard(
            title = "Animations (anim_level)",
            icon = Icons.Default.Animation,
            iconTint = VioletPrimary,
            trailing = {
                IconButton(onClick = onRefresh, enabled = connected && !isBusy, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh anim_level", tint = VioletGlow)
                }
            }
        ) {
            val currentLabel = when (tweaks.animLevel) {
                "1" -> "Level 1 · Flagship"
                "2" -> "Level 2 · Midrange"
                "3" -> "Level 3 · Low end"
                "" -> "Unset / Stock"
                else -> "Level ${tweaks.animLevel}"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(VioletPrimary.copy(alpha = 0.14f))
                    .border(1.dp, VioletPrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Current Animation Level",
                        style = MaterialTheme.typography.labelSmall,
                        color = VioletGlow
                    )
                    Text(
                        text = currentLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "persist.sys.oplus.anim_level",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val levels = listOf(
                Triple("1", "Level 1 · Flagship", "Full real-time Gaussian blur and flagship system animations."),
                Triple("2", "Level 2 · Midrange", "Balanced transitions with lighter blur layers."),
                Triple("3", "Level 3 · Low end", "Minimal animations and opaque surfaces without live blur.")
            )
            levels.forEach { (value, title, summary) ->
                val selected = tweaks.animLevel == value
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) VioletPrimary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) VioletPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = connected && !isBusy) { onApplyAnimLevel(value) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(summary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (selected) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOk, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 3. Blurs & SystemUI Effects Section
        TweaksSectionCard(
            title = "Blurs & SystemUI Effects",
            icon = Icons.Default.BlurOn,
            iconTint = EmeraldOk
        ) {
            TweaksSwitchRow(
                title = "Control center glass blur",
                subtitle = "debug.systemui.gaussblur_level (ColorOS 17+)",
                checked = tweaks.glassBlurEnabled,
                enabled = connected && !isBusy,
                onCheckedChange = onToggleGlassBlur
            )
            TweaksSwitchRow(
                title = "Live blur in control center",
                subtitle = "system_material_blur_enable + animationBlurrySwitch",
                checked = tweaks.liveBlurEnabled,
                enabled = connected && !isBusy,
                onCheckedChange = onToggleLiveBlur
            )
            TweaksSwitchRow(
                title = "Contour glow",
                subtitle = "system_material_stroke_enable",
                checked = tweaks.contourGlowEnabled,
                enabled = connected && !isBusy,
                onCheckedChange = onToggleContourGlow
            )
            TweaksSwitchRow(
                title = "Live alert blur",
                subtitle = "debug.systemui.anim_level",
                checked = tweaks.liveAlertBlurEnabled,
                enabled = connected && !isBusy,
                onCheckedChange = onToggleLiveAlertBlur
            )

            AnimatedVisibility(visible = tweaks.pendingSystemUiRestart) {
                Text(
                    text = "SystemUI restart recommended for blur/prop changes to take effect.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberWarn
                )
            }

            if (tweaks.pendingSystemUiRestart) {
                Button(
                    onClick = onRestartSystemUi,
                    enabled = connected && !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberWarn, contentColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Restart SystemUI (Pending Changes)", fontWeight = FontWeight.Bold)
                }
            } else {
                FilledTonalButton(
                    onClick = onRestartSystemUi,
                    enabled = connected && !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Restart SystemUI")
                }
            }
        }

        // 4. Shelf (-1 Screen) Section
        TweaksSectionCard(
            title = "Shelf (-1 Screen)",
            icon = Icons.Default.Brightness2,
            iconTint = CyanAccent,
            trailing = {
                IconButton(onClick = onRefresh, enabled = connected && !isBusy, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh Shelf", tint = VioletGlow)
                }
            }
        ) {
            val shelfLabel = when (tweaks.assistantScreenType) {
                "1" -> "Shelf (enabled)"
                "0" -> "Disabled (No -1 screen)"
                "2" -> "Google Discover (default)"
                else -> "Unknown / Unset"
            }
            Text(
                text = "Current: $shelfLabel • Reboot may be required for launcher changes to apply.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            listOf(
                Triple("1", "OnePlus Shelf", "Replaces Google Discover with Shelf (type=1, left_enable=1)."),
                Triple("0", "Off (Disable Discover)", "Removes left-swipe screen completely (type=0, left_enable=0)."),
                Triple("2", "Google Discover", "Restores default Google Discover feed (type=2, left_enable=1).")
            ).forEach { (mode, title, desc) ->
                val selected = tweaks.assistantScreenType == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) VioletPrimary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                        .border(
                            1.dp,
                            if (selected) VioletPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = connected && !isBusy) { onApplyShelfMode(mode) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (selected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOk, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TweaksSectionCard(
    title: String,
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(iconTint.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                trailing?.invoke()
            }
            content()
        }
    }
}

@Composable
private fun TweaksSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}
