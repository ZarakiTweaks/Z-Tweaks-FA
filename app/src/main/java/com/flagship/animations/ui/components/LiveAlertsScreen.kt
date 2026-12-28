package com.flagship.animations.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.flagship.animations.R
import com.flagship.animations.ui.TweaksState
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.RoseError

private sealed class PendingLiveAlertAction {
    data class ToggleMain(val enable: Boolean) : PendingLiveAlertAction()
    data class ToggleAppSupport(val enable: Boolean) : PendingLiveAlertAction()
}

/**
 * Custom animated Live Alerts badge using the native vector drawable `ic_live_alerts`.
 * Adapts automatically to both light and dark MaterialTheme color schemes.
 */
@Composable
fun LiveAlertsIconBadge(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    active: Boolean = true
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val infinite = rememberInfiniteTransition(label = "live_alerts_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val corner = (size * 0.30f)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.24f),
                        secondary.copy(alpha = 0.16f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = primary.copy(alpha = 0.38f),
                shape = RoundedCornerShape(corner)
            ),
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
                    .background(primary)
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_live_alerts),
            contentDescription = "Live Alerts",
            tint = primary,
            modifier = Modifier.size(size * 0.62f)
        )
    }
}

/**
 * Single entry card displayed inside the main Tweaks tab.
 */
@Composable
fun LiveAlertsEntryCard(
    tweaks: TweaksState,
    onClick: () -> Unit
) {
    val activeSummary = when {
        tweaks.liveAlertEnabled && tweaks.liveAlertAppSupportEnabled -> "Active • App support ON"
        tweaks.liveAlertEnabled -> "Active • App support OFF"
        tweaks.liveAlertAppSupportEnabled -> "Disabled • App support ON"
        else -> "Disabled • App support OFF"
    }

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
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                LiveAlertsIconBadge(size = 40.dp, active = tweaks.liveAlertEnabled)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Live Alerts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Control your device's Live Alert behaviour.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = activeSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tweaks.liveAlertEnabled) EmeraldOk else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open Live Alerts",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Dedicated Live Alerts settings screen with two independent switches and confirmation dialogs.
 */
@Composable
fun LiveAlertsScreen(
    tweaks: TweaksState,
    connected: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToggleLiveAlert: (Boolean) -> Unit,
    onToggleLiveAlertAppSupport: (Boolean) -> Unit
) {
    var pendingAction by remember { mutableStateOf<PendingLiveAlertAction?>(null) }

    // Always read actual system values when opening this screen
    LaunchedEffect(connected) {
        if (connected) {
            onRefresh()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Top navigation row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Tweaks"
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Live Alerts",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Control your device's Live Alert behaviour.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onRefresh,
                enabled = connected && !isBusy
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Live Alerts",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Hero icon card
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
                LiveAlertsIconBadge(size = 54.dp, active = tweaks.liveAlertEnabled)
                Spacer(Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Live Alerts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Control your device's Live Alert behaviour.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Independent Switches Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Switch 1: Live Alert
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Live Alert",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Enable or disable the Live Alert system flag.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = tweaks.liveAlertEnabled,
                        enabled = connected && !isBusy,
                        onCheckedChange = { target ->
                            pendingAction = PendingLiveAlertAction.ToggleMain(target)
                        }
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                // Switch 2: Live Alert App Support
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Live Alert App Support",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Manage whether Zomato (com.application.zomato) is excluded from Live Alert support.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = tweaks.liveAlertAppSupportEnabled,
                        enabled = connected && !isBusy,
                        onCheckedChange = { target ->
                            pendingAction = PendingLiveAlertAction.ToggleAppSupport(target)
                        }
                    )
                }
            }
        }

        // Inline success/error feedback
        AnimatedVisibility(
            visible = tweaks.liveAlertStatusMessage.isNotBlank(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val isErr = tweaks.liveAlertIsError
            val tint = if (isErr) RoseError else EmeraldOk
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.12f))
                    .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isErr) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = tweaks.liveAlertStatusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = tint
                )
            }
        }

        Text(
            text = "Availability depends on your device's OxygenOS / Android build. Changes require Root, Shizuku, or ADB access.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }

    // Confirmation dialog before modifying global settings
    pendingAction?.let { action ->
        val (title, message) = when (action) {
            is PendingLiveAlertAction.ToggleMain -> {
                val stateLabel = if (action.enable) "enable" else "disable"
                "Confirm Live Alert change" to "Are you sure you want to $stateLabel the Live Alert system flag?"
            }
            is PendingLiveAlertAction.ToggleAppSupport -> {
                val desc = if (action.enable) {
                    "Remove Zomato (com.application.zomato) from the Live Alert exclusion list while preserving other apps?"
                } else {
                    "Add Zomato (com.application.zomato) to the Live Alert exclusion list while preserving other apps?"
                }
                "Confirm App Support change" to desc
            }
        }

        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = { Text(message, style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                Button(
                    onClick = {
                        pendingAction = null
                        when (action) {
                            is PendingLiveAlertAction.ToggleMain -> onToggleLiveAlert(action.enable)
                            is PendingLiveAlertAction.ToggleAppSupport -> onToggleLiveAlertAppSupport(action.enable)
                        }
                    }
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
