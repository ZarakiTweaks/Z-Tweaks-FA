package com.flagship.animations.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.flagship.animations.debloater.BackupRecord
import com.flagship.animations.debloater.DebloatActionResult
import com.flagship.animations.debloater.DebloatAppItem
import com.flagship.animations.debloater.DebloatFilter
import com.flagship.animations.debloater.DebloatSafety
import com.flagship.animations.debloater.DebloaterManager
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.CyanAccent
import com.flagship.animations.ui.theme.EmeraldOk
import com.flagship.animations.ui.theme.RoseError
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DebloaterScreen(
    connected: Boolean,
    shellExecutor: (String) -> Pair<Boolean, String>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Apps, 1 = Backups
    var isLoading by remember { mutableStateOf(true) }
    var isWorking by remember { mutableStateOf(false) }
    var apps by remember { mutableStateOf<List<DebloatAppItem>>(emptyList()) }
    var backups by remember { mutableStateOf<List<BackupRecord>>(emptyList()) }
    var selectedPkgs by remember { mutableStateOf<Set<String>>(emptySet()) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(DebloatFilter.ALL) }
    var showConfirmRemove by remember { mutableStateOf(false) }
    var lastResults by remember { mutableStateOf<List<DebloatActionResult>>(emptyList()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    suspend fun reloadAll(preselectPreset: Boolean) {
        isLoading = true
        val loadedApps = DebloaterManager.loadInstalledApps(context)
        val loadedBackups = DebloaterManager.listBackups(context)
        apps = loadedApps
        backups = loadedBackups
        if (preselectPreset) {
            selectedPkgs = loadedApps
                .filter { it.safety == DebloatSafety.RECOMMENDED && it.removable }
                .map { it.packageName }
                .toSet()
        }
        isLoading = false
    }

    LaunchedEffect(Unit) {
        reloadAll(preselectPreset = true)
    }

    val filteredApps = remember(apps, query, filter, selectedPkgs) {
        val q = query.trim().lowercase()
        apps.filter { app ->
            val matchesQuery = q.isEmpty() ||
                app.label.lowercase().contains(q) ||
                app.packageName.lowercase().contains(q)
            val matchesFilter = when (filter) {
                DebloatFilter.ALL -> true
                DebloatFilter.RECOMMENDED -> app.safety == DebloatSafety.RECOMMENDED
                DebloatFilter.USER -> !app.isSystemApp
                DebloatFilter.SYSTEM -> app.isSystemApp
                DebloatFilter.SELECTED -> app.packageName in selectedPkgs
                DebloatFilter.PROTECTED -> app.safety == DebloatSafety.PROTECTED
            }
            matchesQuery && matchesFilter
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Header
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
                    Text("Custom App Debloater", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${selectedPkgs.size} selected • ${backups.size} backups",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { scope.launch { reloadAll(preselectPreset = false) } },
                enabled = !isWorking
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reload apps")
            }
        }

        // Sub-tabs: Debloat Apps / Backup & Restore
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Apps (${apps.size})") },
                icon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Backups (${backups.size})") },
                icon = { Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        statusMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (activeTab == 0) {
            // Search box
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search app name or package...") },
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

            // Filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DebloatFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) }
                    )
                }
            }

            // Selection action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { selectedPkgs = emptySet() },
                    enabled = selectedPkgs.isNotEmpty() && !isWorking
                ) {
                    Text("Clear (${selectedPkgs.size})")
                }
                Button(
                    onClick = { showConfirmRemove = true },
                    enabled = connected && selectedPkgs.isNotEmpty() && !isWorking,
                    colors = ButtonDefaults.buttonColors(containerColor = RoseError, contentColor = Color.White)
                ) {
                    Text(if (isWorking) "Working..." else "Backup & Remove")
                }
            }

            if (!connected) {
                Text(
                    "Connect Root, Shizuku, or Wireless Debugging to remove or restore packages.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberWarn
                )
            }

            // App list (scrollable LazyColumn showing all matching apps)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 540.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val checked = app.packageName in selectedPkgs
                    val badgeColor = when (app.safety) {
                        DebloatSafety.RECOMMENDED -> EmeraldOk
                        DebloatSafety.OPTIONAL -> CyanAccent
                        DebloatSafety.CAUTION -> AmberWarn
                        DebloatSafety.PROTECTED -> RoseError
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (checked) 1.5.dp else 1.dp,
                                color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(enabled = app.removable && !isWorking) {
                                selectedPkgs = if (checked) selectedPkgs - app.packageName else selectedPkgs + app.packageName
                            }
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
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(badgeColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = badgeColor, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = app.safety.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.reason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Checkbox(
                                checked = checked,
                                enabled = app.removable && !isWorking,
                                onCheckedChange = { isOn ->
                                    selectedPkgs = if (isOn) selectedPkgs + app.packageName else selectedPkgs - app.packageName
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Backup & Restore Tab
            if (backups.isNotEmpty()) {
                Button(
                    onClick = {
                        scope.launch {
                            isWorking = true
                            val outcomes = backups.map { DebloaterManager.restoreBackup(it, shellExecutor) }
                            val ok = outcomes.count { it.success }
                            statusMessage = "Batch restore complete: $ok/${outcomes.size} restored."
                            lastResults = outcomes
                            isWorking = false
                            reloadAll(preselectPreset = false)
                        }
                    },
                    enabled = connected && !isWorking,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Restore All Backups (${backups.size})")
                }
            }

            if (backups.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No APK backups yet. Backups are created automatically and verified before removing any app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                backups.forEach { rec ->
                    val sizeMb = rec.totalBytes / (1024f * 1024f)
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
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.appLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    rec.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "v${rec.versionName} • ${"%.1f".format(sizeMb)} MB • ${rec.splitCount} splits • ${fmt.format(Date(rec.timestampMs))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (rec.readableVerified) EmeraldOk else RoseError
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        isWorking = true
                                        val res = DebloaterManager.restoreBackup(rec, shellExecutor)
                                        statusMessage = "${res.packageName}: ${res.message}"
                                        lastResults = listOf(res)
                                        isWorking = false
                                    }
                                },
                                enabled = connected && !isWorking && rec.readableVerified
                            ) {
                                Text("Restore")
                            }
                        }
                    }
                }
            }
        }

        if (lastResults.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Recent Results", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    lastResults.take(8).forEach { r ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (r.success) Icons.Default.CheckCircle else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (r.success) EmeraldOk else RoseError,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${r.packageName}: ${r.message}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConfirmRemove) {
        val toRemove = apps.filter { it.packageName in selectedPkgs && it.removable }
        AlertDialog(
            onDismissRequest = { showConfirmRemove = false },
            title = { Text("Backup & Remove ${toRemove.size} Apps?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Each eligible app's base APK and accessible split APKs will be backed up and verified before removal. Removal is skipped automatically if backup fails.\n\nNote: Private app data cannot be preserved by APK backups.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RoseError, contentColor = Color.White),
                    onClick = {
                        showConfirmRemove = false
                        scope.launch {
                            isWorking = true
                            val res = DebloaterManager.removeApps(context, toRemove, shellExecutor, requireBackup = true)
                            val ok = res.count { it.success }
                            statusMessage = "Removed $ok/${res.size} apps (verified APK backups created)."
                            lastResults = res
                            selectedPkgs = emptySet()
                            isWorking = false
                            reloadAll(preselectPreset = false)
                        }
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmRemove = false }) { Text("Cancel") }
            }
        )
    }
}
