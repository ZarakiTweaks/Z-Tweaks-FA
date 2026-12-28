package com.flagship.animations.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
    onApplyShelfMode: (String) -> Unit,
    onOpenLiveAlerts: () -> Unit = {},
    onOpenSubPage: (TweaksSubPage) -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 0. Live Alerts Entry Card
        StackedAnimatedOption(index = 0) {
            LiveAlertsEntryCard(
                tweaks = tweaks,
                onClick = onOpenLiveAlerts
            )
        }

        // 1. Always-On Display (AOD) Entry Card
        StackedAnimatedOption(index = 1) {
            val aodStatus = if (tweaks.aodEnabled) {
                if (tweaks.aodFullScreen) "Enabled • Full screen" else "Enabled • Partial"
            } else {
                "Disabled"
            }
            TweakOptionEntryCard(
                title = "Always-On Display (AOD)",
                subtitle = "Master switch, full-screen & panoramic options.",
                statusText = aodStatus,
                statusActive = tweaks.aodEnabled,
                leading = { TweakOptionIconBadge(icon = Icons.Default.Brightness2, accent = CyanAccent) },
                onClick = { onOpenSubPage(TweaksSubPage.AOD) }
            )
        }

        // 2. Animations Entry Card
        StackedAnimatedOption(index = 2) {
            val animLabel = when (tweaks.animLevel) {
                "1" -> "Level 1 · Flagship"
                "2" -> "Level 2 · Midrange"
                "3" -> "Level 3 · Low end"
                "" -> "Unset / Stock"
                else -> "Level ${tweaks.animLevel}"
            }
            TweakOptionEntryCard(
                title = "Animations",
                subtitle = "Adjust system animation tier & blur physics.",
                statusText = animLabel,
                statusActive = tweaks.animLevel == "1",
                leading = { TweakOptionIconBadge(icon = Icons.Default.Animation, accent = VioletPrimary) },
                onClick = { onOpenSubPage(TweaksSubPage.ANIMATIONS) }
            )
        }

        // 3. Blurs & SystemUI Effects Entry Card
        StackedAnimatedOption(index = 3) {
            val enabledBlurs = listOf(
                tweaks.glassBlurEnabled,
                tweaks.liveBlurEnabled,
                tweaks.contourGlowEnabled,
                tweaks.liveAlertBlurEnabled
            ).count { it }
            val blurStatus = if (tweaks.pendingSystemUiRestart) {
                "$enabledBlurs/4 active • Restart SystemUI"
            } else {
                "$enabledBlurs/4 effects active"
            }
            TweakOptionEntryCard(
                title = "Blurs & SystemUI Effects",
                subtitle = "Glass blur, live blur, contour glow & restart.",
                statusText = blurStatus,
                statusActive = enabledBlurs > 0,
                leading = { TweakOptionIconBadge(icon = Icons.Default.BlurOn, accent = EmeraldOk) },
                onClick = { onOpenSubPage(TweaksSubPage.BLURS) }
            )
        }

        // 4. Shelf (-1 Screen) Entry Card
        StackedAnimatedOption(index = 4) {
            val effectiveShelf = tweaks.assistantScreenType.ifBlank { "2" }
            val shelfLabel = when (effectiveShelf) {
                "1" -> "Selected: OnePlus Shelf"
                "0" -> "Selected: Off (Disabled)"
                "2" -> "Selected: Google Discover"
                else -> "Selected: Google Discover"
            }
            TweakOptionEntryCard(
                title = "Shelf",
                subtitle = "Switch between Shelf, Discover, or Off.",
                statusText = shelfLabel,
                statusActive = effectiveShelf == "1",
                leading = { ShelfLogo() },
                onClick = { onOpenSubPage(TweaksSubPage.SHELF) }
            )
        }
    }
}

/** Folder-inspired Shelf mark based on the supplied reference image. */
@Composable
fun ShelfLogo(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .size(36.dp)
            .semantics { contentDescription = "Shelf" }
    ) {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF2867D8), Color(0xFF4930A5), Color(0xFF32165F)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        // Rear folder tabs create the layered-paper silhouette.
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF8C78E8), Color(0xFF6550C5))),
            topLeft = Offset(w * 0.34f, h * 0.25f),
            size = Size(w * 0.40f, h * 0.29f),
            cornerRadius = CornerRadius(unit * 0.075f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFB49AF4), Color(0xFF8970DB))),
            topLeft = Offset(w * 0.27f, h * 0.35f),
            size = Size(w * 0.49f, h * 0.34f),
            cornerRadius = CornerRadius(unit * 0.085f)
        )
        // Front panel uses a soft pink-violet gradient like the reference.
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF0B6F3), Color(0xFFD982E8)),
                start = Offset(w * 0.22f, h * 0.50f),
                end = Offset(w * 0.82f, h * 0.91f)
            ),
            topLeft = Offset(w * 0.18f, h * 0.47f),
            size = Size(w * 0.64f, h * 0.40f),
            cornerRadius = CornerRadius(unit * 0.09f)
        )
    }
}

@Composable
private fun TweaksSectionCard(
    title: String,
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    trailing: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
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
                    if (leading != null) {
                        leading()
                    } else {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(iconTint.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                        }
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
