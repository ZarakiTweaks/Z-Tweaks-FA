package com.flagship.animations.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.flagship.animations.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flagship.animations.BuildConfig
import com.flagship.animations.adb.ConnectionMode
import com.flagship.animations.engine.DeviceSecurityInfo
import com.flagship.animations.ui.TweaksState
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.CyanAccent
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.RoseError
import java.util.Locale

data class DeviceTelemetry(
    val storageUsedGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val storageFreeGb: Float = 0f,
    val ramFreeGb: Float = 0f,
    val ramTotalGb: Float = 0f,
    val temperatureC: Float = 0f
) {
    val storageFraction: Float
        get() = if (storageTotalGb > 0f) (storageUsedGb / storageTotalGb).coerceIn(0f, 1f) else 0f
    val ramFreeFraction: Float
        get() = if (ramTotalGb > 0f) (ramFreeGb / ramTotalGb).coerceIn(0f, 1f) else 0f

    companion object {
        fun read(context: Context): DeviceTelemetry {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes.toDouble()
            val availBytes = stat.availableBytes.toDouble()
            val usedBytes = (totalBytes - availBytes).coerceAtLeast(0.0)
            val gb = 1_000_000_000.0

            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am.getMemoryInfo(memInfo)
            val gib = 1024.0 * 1024.0 * 1024.0

            val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
            val tempC = tempTenths / 10f

            return DeviceTelemetry(
                storageUsedGb = (usedBytes / gb).toFloat(),
                storageTotalGb = (totalBytes / gb).toFloat(),
                storageFreeGb = (availBytes / gb).toFloat(),
                ramFreeGb = (memInfo.availMem / gib).toFloat(),
                ramTotalGb = (memInfo.totalMem / gib).toFloat(),
                temperatureC = tempC
            )
        }
    }
}

@Composable
fun HomeTabContent(
    telemetry: DeviceTelemetry,
    tweaks: TweaksState,
    injectedTweakCount: Int,
    connectionMode: ConnectionMode,
    deviceInfo: DeviceSecurityInfo?,
    onRefreshTelemetry: () -> Unit,
    onOpenOtherStorage: () -> Unit,
    onRestartSystemUi: () -> Unit = {},
    onRebootDevice: () -> Unit = {}
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val isConnected = connectionMode != ConnectionMode.NONE
    var showRestartSystemUiDialog by remember { mutableStateOf(false) }
    var showRebootDeviceDialog by remember { mutableStateOf(false) }

    val activeUiTweaksCount = listOf(
        tweaks.aodEnabled,
        tweaks.glassBlurEnabled,
        tweaks.liveBlurEnabled,
        tweaks.contourGlowEnabled,
        tweaks.liveAlertBlurEnabled,
        tweaks.animLevel == "1",
        tweaks.assistantScreenType.isNotBlank() && tweaks.assistantScreenType != "-1"
    ).count { it }
    val totalTweaksApplied = injectedTweakCount + activeUiTweaksCount

    val deviceModel = deviceInfo?.model?.takeIf { it.isNotBlank() } ?: "${Build.MANUFACTURER} ${Build.MODEL}"
    val osLabel = deviceInfo?.rawVersion?.takeIf { it.isNotBlank() } ?: "Android ${Build.VERSION.RELEASE}"

    val backendBadgeText = when (connectionMode) {
        ConnectionMode.ROOT -> "Superuser (uid=0)"
        ConnectionMode.SHIZUKU -> "Shizuku Bridge"
        ConnectionMode.WIRELESS -> "Wireless ADB"
        ConnectionMode.USB_OTG -> "USB OTG"
        ConnectionMode.TCP_LOCAL -> "TCP 5555"
        ConnectionMode.NONE -> "Standby"
    }

    // Hero Device Overview Card (Solid elevated OLED tonal surface)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DEVICE OVERVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(primary.copy(alpha = 0.18f))
                        .border(1.dp, primary.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = backendBadgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = deviceModel,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$osLabel • API ${Build.VERSION.SDK_INT} • Z-Tweaks FA v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // Row 1: Storage Used + RAM Free Space
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TelemetryProgressCard(
            modifier = Modifier.weight(1f).clickable(onClickLabel = "Open Other Storage", onClick = onOpenOtherStorage),
            title = "Storage Used",
            icon = Icons.Default.Storage,
            accent = primary,
            valueText = String.format(Locale.US, "%.0f", telemetry.storageUsedGb),
            unitText = String.format(Locale.US, "/ %.0f GB", telemetry.storageTotalGb),
            progress = telemetry.storageFraction,
            subtitle = String.format(Locale.US, "%.0f%% used • %.0f GB free", telemetry.storageFraction * 100f, telemetry.storageFreeGb)
        )

        TelemetryProgressCard(
            modifier = Modifier.weight(1f),
            title = "RAM Free",
            icon = Icons.Default.Memory,
            accent = secondary,
            valueText = String.format(Locale.US, "%.1f", telemetry.ramFreeGb),
            unitText = String.format(Locale.US, "/ %.1f GB", telemetry.ramTotalGb),
            progress = telemetry.ramFreeFraction,
            subtitle = String.format(Locale.US, "%.0f%% available", telemetry.ramFreeFraction * 100f)
        )
    }

    // Row 2: Tweaks Applied + Device Temperature
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val tempColor = when {
            telemetry.temperatureC >= 43f -> RoseError
            telemetry.temperatureC >= 38f -> AmberWarn
            else -> EmeraldOk
        }
        val tempBadge = when {
            telemetry.temperatureC >= 43f -> "Hot • Throttling Risk"
            telemetry.temperatureC >= 38f -> "Warm"
            else -> "Cool • Optimal"
        }

        // Tweaks Applied Card
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tweaks Applied",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = null,
                        tint = EmeraldOk,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$totalTweaksApplied",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "active",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
                Text(
                    text = "$injectedTweakCount presets • $activeUiTweaksCount UI mods",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldOk
                )
            }
        }

        // Device Temperature Card
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Device Temp",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Default.Thermostat,
                        contentDescription = null,
                        tint = tempColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = String.format(Locale.US, "%.1f°C", telemetry.temperatureC),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(tempColor.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tempBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = tempColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    // Live Telemetry Refresh Card (Redesigned)
    val telemetryScope = rememberCoroutineScope()
    val refreshRotation = remember { Animatable(0f) }
    var isRefreshingTelemetry by remember { mutableStateOf(false) }
    var telemetryFeedback by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isRefreshingTelemetry) primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(enabled = !isRefreshingTelemetry) {
                isRefreshingTelemetry = true
                telemetryFeedback = "Refreshing sensors..."
                telemetryScope.launch {
                    val result = runCatching { onRefreshTelemetry() }
                    refreshRotation.animateTo(
                        targetValue = refreshRotation.value + 360f,
                        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
                    )
                    telemetryFeedback = if (result.isSuccess) {
                        "Updated • Storage, RAM & thermals synced"
                    } else {
                        "Refresh failed • Tap to retry"
                    }
                    isRefreshingTelemetry = false
                    delay(2200L)
                    if (!isRefreshingTelemetry) telemetryFeedback = null
                }
            }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isRefreshingTelemetry) primary else EmeraldOk)
                    )
                    Text(
                        text = "Live System Telemetry",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = telemetryFeedback ?: "Tap to refresh storage, free RAM & thermal sensors",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        telemetryFeedback?.startsWith("Refresh failed") == true -> RoseError
                        isRefreshingTelemetry -> primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(primary.copy(alpha = if (isRefreshingTelemetry) 0.24f else 0.14f))
                    .border(
                        width = 1.dp,
                        color = primary.copy(alpha = if (isRefreshingTelemetry) 0.50f else 0.28f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Telemetry",
                    tint = primary,
                    modifier = Modifier
                        .size(19.dp)
                        .graphicsLayer { rotationZ = refreshRotation.value }
                )
            }
        }
    }

    // Device Controls: Restart System UI & Reboot Device (Equal Width & Height)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HomeDeviceControlCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            title = "Restart System UI",
            subtitle = if (isConnected) "Reload interface" else "Connect first",
            iconRes = R.drawable.ic_ctrl_systemui,
            accent = Color(0xFFA855F7),
            enabled = isConnected,
            onClick = { showRestartSystemUiDialog = true }
        )
        HomeDeviceControlCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            title = "Reboot Device",
            subtitle = if (isConnected) "Full restart" else "Connect first",
            iconRes = R.drawable.ic_ctrl_reboot,
            accent = RoseError,
            enabled = isConnected,
            onClick = { showRebootDeviceDialog = true }
        )
    }

    if (showRestartSystemUiDialog) {
        AlertDialog(
            onDismissRequest = { showRestartSystemUiDialog = false },
            title = { Text("Restart System UI?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "This will reload the status bar, quick settings, and navigation chrome without rebooting your device.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestartSystemUiDialog = false
                        onRestartSystemUi()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7))
                ) {
                    Text("Restart")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartSystemUiDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRebootDeviceDialog) {
        AlertDialog(
            onDismissRequest = { showRebootDeviceDialog = false },
            title = { Text("Reboot Device?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "This will perform a full system reboot of your device. Save any unsaved work first.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRebootDeviceDialog = false
                        onRebootDevice()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseError)
                ) {
                    Text("Reboot")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRebootDeviceDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun HomeDeviceControlCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    iconRes: Int,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (enabled) accent.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (enabled) 0.18f else 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 12.5.sp,
                    lineHeight = 15.sp,
                    letterSpacing = (-0.2).sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TelemetryProgressCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    accent: Color,
    valueText: String,
    unitText: String,
    progress: Float,
    subtitle: String
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 280f),
        label = "telemetry_progress"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = unitText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent)
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
