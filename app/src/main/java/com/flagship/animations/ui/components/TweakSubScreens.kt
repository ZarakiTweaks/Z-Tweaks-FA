package com.flagship.animations.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.flagship.animations.ui.TweaksState
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.CyanAccent
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.VioletGlow
import com.flagship.animations.ui.theme.VioletPrimary

enum class TweaksSubPage {
    MAIN,
    LIVE_ALERTS,
    AOD,
    ANIMATIONS,
    BLURS,
    SHELF
}

@Composable
fun TweakOptionIconBadge(
    icon: ImageVector,
    accent: Color,
    size: Dp = 40.dp,
    active: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "tweak_icon_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tweak_pulse_scale"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.42f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tweak_pulse_alpha"
    )
    val corner = size * 0.30f
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.24f),
                        accent.copy(alpha = 0.12f)
                    )
                )
            )
            .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .size(size * 0.56f)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        alpha = pulseAlpha
                    }
                    .clip(CircleShape)
                    .background(accent)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun TweakOptionEntryCard(
    title: String,
    subtitle: String,
    statusText: String,
    statusActive: Boolean,
    leading: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                leading()
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (statusActive) EmeraldOk else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TweakSubScreenHeader(
    title: String,
    subtitle: String,
    connected: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Tweaks"
                )
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        IconButton(onClick = onRefresh, enabled = connected && !isBusy) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Refresh $title",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TweakHeroCard(
    title: String,
    subtitle: String,
    leading: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading()
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SubScreenSwitchRow(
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
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
fun AodSettingsScreen(
    tweaks: TweaksState,
    connected: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToggleAod: (Boolean) -> Unit,
    onUpdateAodOptions: (fullScreen: Boolean, allDay: Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TweakSubScreenHeader(
            title = "Always-On Display",
            subtitle = "Customize AOD display mode & panoramic support.",
            connected = connected,
            isBusy = isBusy,
            onBack = onBack,
            onRefresh = onRefresh
        )
        TweakHeroCard(
            title = "Always-On Display (AOD)",
            subtitle = "Control master state, full-screen layout, and all-day panoramic mode."
        ) {
            TweakOptionIconBadge(icon = Icons.Default.Brightness2, accent = CyanAccent, size = 54.dp)
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SubScreenSwitchRow(
                    title = "Master AOD",
                    subtitle = if (tweaks.aodEnabled) "Enabled (Setting_AodState=${if (tweaks.aodFullScreen) 2 else 1})" else "Disabled",
                    checked = tweaks.aodEnabled,
                    enabled = connected && !isBusy,
                    onCheckedChange = onToggleAod
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                SubScreenSwitchRow(
                    title = "Full screen AOD",
                    subtitle = "2 = Full screen • 1 = Partial screen",
                    checked = tweaks.aodFullScreen,
                    enabled = connected && !isBusy,
                    onCheckedChange = { onUpdateAodOptions(it, tweaks.aodAllDayPanoramic) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                SubScreenSwitchRow(
                    title = "All-day panoramic",
                    subtitle = "oplus_keyguard_panoramic_aod_all_day_support",
                    checked = tweaks.aodAllDayPanoramic,
                    enabled = connected && !isBusy,
                    onCheckedChange = { onUpdateAodOptions(tweaks.aodFullScreen, it) }
                )
            }
        }
    }
}

@Composable
fun AnimationsSettingsScreen(
    tweaks: TweaksState,
    connected: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onApplyAnimLevel: (String) -> Unit
) {
    val currentLabel = when (tweaks.animLevel) {
        "1" -> "Level 1 · Flagship"
        "2" -> "Level 2 · Midrange"
        "3" -> "Level 3 · Low end"
        "" -> "Unset / Stock"
        else -> "Level ${tweaks.animLevel}"
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TweakSubScreenHeader(
            title = "Animations",
            subtitle = "Adjust system animation tier (anim_level).",
            connected = connected,
            isBusy = isBusy,
            onBack = onBack,
            onRefresh = onRefresh
        )
        TweakHeroCard(
            title = "Animations (anim_level)",
            subtitle = "Current: $currentLabel"
        ) {
            TweakOptionIconBadge(icon = Icons.Default.Animation, accent = VioletPrimary, size = 54.dp)
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "persist.sys.oplus.anim_level",
                    style = MaterialTheme.typography.labelSmall,
                    color = VioletGlow
                )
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
        }
    }
}

@Composable
fun BlursSettingsScreen(
    tweaks: TweaksState,
    connected: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToggleGlassBlur: (Boolean) -> Unit,
    onToggleLiveBlur: (Boolean) -> Unit,
    onToggleContourGlow: (Boolean) -> Unit,
    onToggleLiveAlertBlur: (Boolean) -> Unit,
    onRestartSystemUi: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TweakSubScreenHeader(
            title = "Blurs & SystemUI",
            subtitle = "Fine-tune glass blur, live blur & contour glow.",
            connected = connected,
            isBusy = isBusy,
            onBack = onBack,
            onRefresh = onRefresh
        )
        TweakHeroCard(
            title = "Blurs & SystemUI Effects",
            subtitle = "Restart SystemUI after changing properties to apply effects."
        ) {
            TweakOptionIconBadge(icon = Icons.Default.BlurOn, accent = EmeraldOk, size = 54.dp)
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SubScreenSwitchRow(
                    title = "Control center glass blur",
                    subtitle = "debug.systemui.gaussblur_level (ColorOS 17+)",
                    checked = tweaks.glassBlurEnabled,
                    enabled = connected && !isBusy,
                    onCheckedChange = onToggleGlassBlur
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                SubScreenSwitchRow(
                    title = "Live blur in control center",
                    subtitle = "system_material_blur_enable + animationBlurrySwitch",
                    checked = tweaks.liveBlurEnabled,
                    enabled = connected && !isBusy,
                    onCheckedChange = onToggleLiveBlur
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                SubScreenSwitchRow(
                    title = "Contour glow",
                    subtitle = "system_material_stroke_enable",
                    checked = tweaks.contourGlowEnabled,
                    enabled = connected && !isBusy,
                    onCheckedChange = onToggleContourGlow
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                SubScreenSwitchRow(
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberWarn,
                            contentColor = MaterialTheme.colorScheme.background
                        ),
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
        }
    }
}

@Composable
fun ShelfSettingsScreen(
    tweaks: TweaksState,
    connected: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onApplyShelfMode: (String) -> Unit,
    logo: @Composable () -> Unit
) {
    val effectiveMode = tweaks.assistantScreenType.ifBlank { "2" }
    val shelfLabel = when (effectiveMode) {
        "1" -> "OnePlus Shelf"
        "0" -> "Off (Disabled)"
        "2" -> "Google Discover"
        else -> "Google Discover"
    }
    LaunchedEffect(connected) {
        if (connected) onRefresh()
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TweakSubScreenHeader(
            title = "Shelf",
            subtitle = "Configure the home screen left-swipe (-1) page.",
            connected = connected,
            isBusy = isBusy,
            onBack = onBack,
            onRefresh = onRefresh
        )
        TweakHeroCard(
            title = "Shelf (-1 Screen)",
            subtitle = "Selected: $shelfLabel"
        ) {
            logo()
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Reboot may be required for launcher changes to apply.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(
                    Triple("1", "OnePlus Shelf", "Replaces Google Discover with Shelf (type=1, left_enable=1)."),
                    Triple("0", "Off (Disable Discover)", "Removes left-swipe screen completely (type=0, left_enable=0)."),
                    Triple("2", "Google Discover", "Restores default Google Discover feed (type=2, left_enable=1).")
                ).forEach { (mode, title, desc) ->
                    val selected = effectiveMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) VioletPrimary.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) VioletPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp)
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
                            Spacer(Modifier.width(8.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(EmeraldOk.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOk, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Selected", style = MaterialTheme.typography.labelSmall, color = EmeraldOk, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
