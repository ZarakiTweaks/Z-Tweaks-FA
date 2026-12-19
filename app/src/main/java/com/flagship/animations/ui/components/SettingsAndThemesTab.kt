package com.flagship.animations.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flagship.animations.adb.ConnectionMode
import com.flagship.animations.engine.DeviceSecurityInfo
import com.flagship.animations.ui.theme.AppThemeId
import com.flagship.animations.ui.theme.CyanAccent

@Composable
fun SettingsTabContent(
    showThemesSubTab: Boolean,
    onToggleThemesSubTab: (Boolean) -> Unit,
    selectedTheme: AppThemeId,
    onSelectTheme: (AppThemeId) -> Unit,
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
    onConnectShizuku: () -> Unit,
    onRefreshDevice: () -> Unit,
    onOpenTelegramContact: () -> Unit
) {
    AnimatedContent(
        targetState = showThemesSubTab,
        transitionSpec = {
            fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
        },
        label = "settings_themes_transition"
    ) { inThemes ->
        if (inThemes) {
            ThemesSubTab(
                selectedTheme = selectedTheme,
                onSelectTheme = onSelectTheme,
                onBack = { onToggleThemesSubTab(false) }
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Themes Entry Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                        .clickable { onToggleThemesSubTab(true) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Themes",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Active: ${selectedTheme.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Open Themes",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Shizuku Bridge (Separate from Standalone Wireless/USB ADB)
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
                                Icon(Icons.Default.Memory, contentDescription = null, tint = Color(0xFF60A5FA))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Shizuku Bridge",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (connectionMode == ConnectionMode.SHIZUKU) {
                                Text(
                                    text = "CONNECTED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF60A5FA)
                                )
                            }
                        }
                        Text(
                            text = "Use Shizuku instead of Standalone Wireless/USB ADB for shell commands, file pushes, and system tweaks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onConnectShizuku,
                            enabled = !isBusy && connectionMode != ConnectionMode.SHIZUKU,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (connectionMode == ConnectionMode.SHIZUKU) "Shizuku Active" else "Connect via Shizuku")
                        }
                    }
                }

                // ADB & USB Debugging Connection
                AdbConnectionCard(
                    connectionMode = connectionMode,
                    isBusy = isBusy,
                    pairPort = pairPort,
                    connectPort = connectPort,
                    pairingCode = pairingCode,
                    deviceInfo = deviceInfo,
                    onPairPortChange = onPairPortChange,
                    onConnectPortChange = onConnectPortChange,
                    onPairingCodeChange = onPairingCodeChange,
                    onOpenDevOptions = onOpenDevOptions,
                    onPairViaNotification = onPairViaNotification,
                    onPairAndConnect = onPairAndConnect,
                    onAutoConnect = onAutoConnect,
                    onConnectUsbOrTcp = onConnectUsbOrTcp,
                    onRefreshDevice = onRefreshDevice
                )

                // Contact & Community Card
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Forum, contentDescription = null, tint = CyanAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Contact & Community",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Join the Z-Tweaks FA Telegram community for support, updates, and OxygenOS animation discussions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilledTonalButton(
                            onClick = onOpenTelegramContact,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Open Telegram Channel")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemesSubTab(
    selectedTheme: AppThemeId,
    onSelectTheme: (AppThemeId) -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Settings")
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Text(
                    text = "Appearance & Themes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select a theme for Z-Tweaks FA",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AppThemeId.entries.forEach { theme ->
            val isSelected = theme == selectedTheme
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) theme.previewPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectTheme(theme) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(theme.previewBg)
                                .border(2.dp, theme.previewPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(theme.previewSecondary)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = theme.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = theme.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = theme.previewPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
