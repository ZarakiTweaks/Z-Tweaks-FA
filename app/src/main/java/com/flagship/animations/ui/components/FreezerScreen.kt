package com.flagship.animations.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.flagship.animations.freezer.FreezerController
import com.flagship.animations.freezer.FreezerFilter
import com.flagship.animations.freezer.FreezerStatus
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.CyanAccent
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.RoseError
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun FreezerScreen(
    controller: FreezerController,
    connected: Boolean,
    onBack: () -> Unit
) {
    val cfg by controller.config.collectAsState()
    val apps by controller.apps.collectAsState()
    val lastMessage by controller.lastMessage.collectAsState()
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(FreezerFilter.ALL) }

    LaunchedEffect(connected) {
        controller.refreshInstalledApps()
    }

    val filtered = remember(apps, query, filter, cfg) {
        val q = query.trim().lowercase()
        apps.filter { app ->
            val matchQ = q.isEmpty() || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q)
            val matchF = when (filter) {
                FreezerFilter.ALL -> true
                FreezerFilter.SELECTED -> app.selected
                FreezerFilter.FROZEN -> app.status == FreezerStatus.FROZEN
                FreezerFilter.EXCLUDED -> app.packageName in cfg.excludedPackages || app.protected
            }
            matchQ && matchF
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Optimize")
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("Background Freezer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${cfg.selectedPackages.size} selected • ${cfg.frozenPackages.size} frozen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = { scope.launch { controller.refreshInstalledApps() } }) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh apps")
            }
        }

        // Master control card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Freeze Selected Apps on Lock", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Waits after screen off, cancels immediately on unlock. Protects alarms, system, auth & accessibility.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = cfg.masterEnabled,
                        onCheckedChange = { controller.setMasterEnabled(it) }
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Delay after lock", style = MaterialTheme.typography.labelMedium)
                        Text("${cfg.delaySeconds}s", style = MaterialTheme.typography.labelMedium, color = CyanAccent, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = cfg.delaySeconds.toFloat(),
                        onValueChange = { controller.setDelaySeconds(it.roundToInt()) },
                        valueRange = 10f..300f
                    )
                }

                if (cfg.frozenPackages.isNotEmpty()) {
                    Button(
                        onClick = { scope.launch { controller.unfreezeAll() } },
                        enabled = connected,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Unfreeze All (${cfg.frozenPackages.size})")
                    }
                }
            }
        }

        if (!connected) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AmberWarn.copy(alpha = 0.14f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Connect Root, Shizuku, or Wireless Debugging to freeze/unfreeze apps. Apps will show Unavailable until a privileged backend is active.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberWarn,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        lastMessage?.let { msg ->
            Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search apps to freeze...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FreezerFilter.entries.forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f.label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp, max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                val statusColor = when (app.status) {
                    FreezerStatus.FROZEN -> CyanAccent
                    FreezerStatus.WAITING -> AmberWarn
                    FreezerStatus.RESTORED -> EmeraldOk
                    FreezerStatus.UNAVAILABLE -> RoseError
                    FreezerStatus.DISABLED -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val bmp = remember(app.packageName) {
                            runCatching { app.icon?.toBitmap(96, 96)?.asImageBitmap() }.getOrNull()
                        }
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(statusColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AcUnit, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${app.status.label} • ${app.packageName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (app.statusReason.isNotBlank()) {
                                Text(
                                    app.statusReason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (app.status == FreezerStatus.FROZEN) {
                            OutlinedButton(onClick = { scope.launch { controller.unfreezeApp(app.packageName) } }) {
                                Text("Unfreeze")
                            }
                        } else {
                            Switch(
                                checked = app.selected,
                                enabled = !app.protected,
                                onCheckedChange = { controller.toggleAppSelected(app.packageName, it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
