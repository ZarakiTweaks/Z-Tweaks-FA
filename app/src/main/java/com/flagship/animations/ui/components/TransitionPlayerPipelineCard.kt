package com.flagship.animations.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flagship.animations.engine.AssetStatus
import com.flagship.animations.engine.DeviceSecurityInfo
import com.flagship.animations.engine.StepState
import com.flagship.animations.engine.TpPipelineStep
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.RoseError
import com.flagship.animations.ui.theme.VioletPrimary

@Composable
fun TransitionPlayerPipelineCard(
    connected: Boolean,
    isBusy: Boolean,
    assetStatus: AssetStatus,
    deviceInfo: DeviceSecurityInfo?,
    tpSteps: Map<TpPipelineStep, StepState>,
    onInstallAndStart: () -> Unit,
    onRestartScript: () -> Unit,
    onStopAndClean: () -> Unit
) {
    val patchRestricted = deviceInfo?.patchRestricted == true
    val assetsReady = assetStatus.apkPresent && !assetStatus.apkIsPlaceholder &&
        assetStatus.tpShPresent && assetStatus.tpStartShPresent

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = VioletPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "TransitionPlayer Pipeline",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                AssetBadge(ready = assetsReady)
            }

            // 3-File Asset Verification Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniAssetChip("TransitionPlayer.apk", assetStatus.apkPresent && !assetStatus.apkIsPlaceholder, Modifier.weight(1f))
                MiniAssetChip("tp.sh", assetStatus.tpShPresent, Modifier.weight(0.7f))
                MiniAssetChip("tp-start.sh", assetStatus.tpStartShPresent, Modifier.weight(0.85f))
            }

            if (patchRestricted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoseError.copy(alpha = 0.14f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = RoseError, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "June 2026+ security patch detected. TransitionPlayer is locked; use ADB Optimizer profiles below.",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseError
                    )
                }
            }

            // Animated 5-Step Vertical Stepper
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TpPipelineStep.entries.forEach { step ->
                    val state = tpSteps[step] ?: StepState.IDLE
                    PipelineStepRow(step = step, state = state)
                }
            }

            Button(
                onClick = onInstallAndStart,
                enabled = connected && !isBusy && !patchRestricted && assetsReady,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Run 5-Step TransitionPlayer Setup")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onRestartScript,
                    enabled = connected && !isBusy && !patchRestricted,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Re-run tp-start.sh", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onStopAndClean,
                    enabled = connected && !isBusy,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Stop & Clean", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun AssetBadge(ready: Boolean) {
    val color = if (ready) EmeraldOk else AmberWarn
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = if (ready) "3/3 Assets Ready" else "Check Assets",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
private fun MiniAssetChip(name: String, ok: Boolean, modifier: Modifier = Modifier) {
    val color = if (ok) EmeraldOk else RoseError
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun PipelineStepRow(step: TpPipelineStep, state: StepState) {
    val badgeColor by animateColorAsState(
        targetValue = when (state) {
            StepState.IDLE -> Color(0xFF282C3E)
            StepState.RUNNING -> VioletPrimary
            StepState.DONE -> EmeraldOk
            StepState.FAILED -> RoseError
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "step_color"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (state == StepState.DONE || state == StepState.FAILED) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "check_scale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                StepState.DONE -> Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier
                        .size(14.dp)
                        .graphicsLayer {
                            scaleX = checkScale
                            scaleY = checkScale
                        }
                )
                StepState.FAILED -> Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(14.dp)
                        .graphicsLayer {
                            scaleX = checkScale
                            scaleY = checkScale
                        }
                )
                else -> Text(
                    text = "${step.index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = step.label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (state == StepState.RUNNING) FontWeight.Bold else FontWeight.Medium,
            color = when (state) {
                StepState.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
                StepState.RUNNING -> MaterialTheme.colorScheme.onSurface
                StepState.DONE -> EmeraldOk
                StepState.FAILED -> RoseError
            }
        )
    }
}
