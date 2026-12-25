package com.flagship.animations.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.flagship.animations.BuildConfig
import com.flagship.animations.R
import com.flagship.animations.adb.ConnectionMode
import com.flagship.animations.engine.DeviceSecurityInfo
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.CyanAccent
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.RoseError
import com.flagship.animations.ui.theme.VioletGlow
import com.flagship.animations.ui.theme.VioletPrimary

@Composable
fun MorphingTopBar(
    connectionMode: ConnectionMode,
    onDisconnect: () -> Unit,
    onOpenTerminal: () -> Unit,
    onStatusPillClick: () -> Unit
) {
    val transition = updateTransition(targetState = connectionMode, label = "conn_mode")
    val pillColor by transition.animateColor(
        transitionSpec = { spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow) },
        label = "pill_color"
    ) { mode ->
        when (mode) {
            ConnectionMode.NONE -> Color(0xFF232638)
            ConnectionMode.WIRELESS -> Color(0xFF14352B)
            ConnectionMode.USB_OTG -> Color(0xFF152C3D)
            ConnectionMode.TCP_LOCAL -> Color(0xFF2A1E47)
            ConnectionMode.SHIZUKU -> Color(0xFF1A2A4A)
            ConnectionMode.ROOT -> Color(0xFF10382B)
        }
    }
    val dotColor by transition.animateColor(
        transitionSpec = { spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow) },
        label = "dot_color"
    ) { mode ->
        when (mode) {
            ConnectionMode.NONE -> AmberWarn
            ConnectionMode.WIRELESS -> EmeraldOk
            ConnectionMode.USB_OTG -> CyanAccent
            ConnectionMode.TCP_LOCAL -> VioletGlow
            ConnectionMode.SHIZUKU -> Color(0xFF60A5FA)
            ConnectionMode.ROOT -> EmeraldOk
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.app_logo_mark),
                contentDescription = "Z-Tweaks FA Logo",
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Z-Tweaks FA",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "v${BuildConfig.VERSION_NAME} • Flagship Tweaks",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onOpenTerminal,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = "ADB Console",
                    tint = CyanAccent,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Morphing mDNS Radar / Connected Status Pill
            Row(
                modifier = Modifier
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .clip(RoundedCornerShape(50))
                    .background(pillColor)
                    .border(1.dp, dotColor.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .clickable { onStatusPillClick() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (connectionMode == ConnectionMode.NONE) {
                    MdnsRadarPulse(color = dotColor)
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when (connectionMode) {
                        ConnectionMode.NONE -> "mDNS"
                        ConnectionMode.WIRELESS -> "Wireless"
                        ConnectionMode.USB_OTG -> "USB OTG"
                        ConnectionMode.TCP_LOCAL -> "TCP 5555"
                        ConnectionMode.SHIZUKU -> "Shizuku"
                        ConnectionMode.ROOT -> "Root"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = dotColor
                )
                if (connectionMode != ConnectionMode.NONE) {
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onDisconnect,
                        modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Disconnect",
                            tint = dotColor,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MdnsRadarPulse(color: Color) {
    val infinite = rememberInfiniteTransition(label = "mdns_radar")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_radius"
    )
    Canvas(modifier = Modifier.size(16.dp)) {
        val maxR = size.minDimension / 2f
        drawCircle(
            color = color.copy(alpha = (1f - pulse) * 0.7f),
            radius = maxR * pulse,
            style = Stroke(width = 2f)
        )
        drawCircle(
            color = color,
            radius = 3.5f
        )
    }
}

@Composable
fun AdbConnectionCard(
    connectionMode: ConnectionMode,
    isBusy: Boolean,
    pairPort: String,
    connectPort: String,
    pairingCode: String,
    deviceInfo: DeviceSecurityInfo?,
    onPairPortChange: (String) -> Unit,
    onConnectPortChange: (String) -> Unit,
    onPairingCodeChange: (String) -> Unit,
    onOpenDevOptions: () -> Unit,
    onPairViaNotification: () -> Unit,
    onPairAndConnect: () -> Unit,
    onAutoConnect: () -> Unit,
    onConnectUsbOrTcp: () -> Unit,
    onRefreshDevice: () -> Unit
) {
    val connected = connectionMode != ConnectionMode.NONE
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .animateContentSize(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Wifi, contentDescription = null, tint = VioletPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Wireless & USB Standalone ADB",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (connected) {
                    IconButton(onClick = onRefreshDevice, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh device info", tint = VioletGlow)
                    }
                }
            }

            // Detected Device & Security Patch Strip (from main.py)
            AnimatedVisibility(visible = deviceInfo != null) {
                deviceInfo?.let { info ->
                    val patchColor = if (info.patchRestricted) RoseError else EmeraldOk
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${info.model} • ${info.rawVersion} (Android ${info.androidVersion})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (info.patchRestricted) {
                                "Security Patch: ${info.securityPatch} (June 2026+ — Transition Player Restricted)"
                            } else {
                                "Security Patch: ${info.securityPatch.ifBlank { "Unknown" }} (Compatible)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = patchColor
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenDevOptions,
                    modifier = Modifier.weight(1f),
                    enabled = !isBusy
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Dev Options", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onConnectUsbOrTcp,
                    modifier = Modifier.weight(1f),
                    enabled = !isBusy
                ) {
                    Icon(Icons.Default.Usb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("USB / TCP 5555", maxLines = 1)
                }
            }

            if (!connected) {
                Button(
                    onClick = onPairViaNotification,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isBusy
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pair via Notification Panel")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pairPort,
                        onValueChange = onPairPortChange,
                        label = { Text("Pair Port") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pairingCode,
                        onValueChange = onPairingCodeChange,
                        label = { Text("6-Digit Code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPairAndConnect,
                        modifier = Modifier.weight(1f),
                        enabled = !isBusy
                    ) {
                        Text("Pair & Connect")
                    }
                    FilledTonalButton(
                        onClick = onAutoConnect,
                        modifier = Modifier.weight(1f),
                        enabled = !isBusy
                    ) {
                        Text("Auto-Connect")
                    }
                }

                OutlinedTextField(
                    value = connectPort,
                    onValueChange = onConnectPortChange,
                    label = { Text("Manual Connect Port (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
