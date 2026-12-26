package com.flagship.animations.ui.components

import android.text.format.Formatter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.flagship.animations.adb.AdbClientManager
import com.flagship.animations.ui.theme.AmberWarn
import com.flagship.animations.ui.theme.EmeraldOk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

private data class OtherStorageEntry(
    val path: String,
    val name: String,
    val sizeBytes: Long,
    val category: String,
    val note: String? = null,
    val safeToDelete: Boolean = false
)

private const val CAT_THUMBNAILS = "Gallery Thumbnails"
private const val CAT_APKS = "APK Installers (> 5 MB)"
private const val CAT_LARGE = "Large Files (> 20 MB)"
private const val CAT_ANDROID_DIRS = "Android Data / Media / OBB"

private val GALLERY_CACHE_PATHS = listOf(
    "/storage/emulated/0/Android/data/com.oneplus.gallery/files/blob_cache",
    "/storage/emulated/0/Android/data/com.coloros.gallery3d/files/blob_cache"
)

private fun shellQuote(path: String): String = "'" + path.replace("'", "'\\''") + "'"

private fun parseDuKbLine(line: String): Pair<Long, String>? {
    val trimmed = line.trim()
    if (trimmed.isEmpty()) return null
    val tabIdx = trimmed.indexOfFirst { it == '\t' || it == ' ' }
    if (tabIdx <= 0) return null
    val kb = trimmed.substring(0, tabIdx).trim().toLongOrNull() ?: return null
    val path = trimmed.substring(tabIdx).trim()
    if (!path.startsWith("/")) return null
    return (kb * 1024L) to path
}

private fun parseStatPipeLine(line: String): Pair<Long, String>? {
    val trimmed = line.trim()
    val pipeIdx = trimmed.indexOf('|')
    if (pipeIdx <= 0) return null
    val bytes = trimmed.substring(0, pipeIdx).trim().toLongOrNull() ?: return null
    val path = trimmed.substring(pipeIdx + 1).trim()
    if (!path.startsWith("/")) return null
    return bytes to path
}

private suspend fun scanOtherStorageShell(
    adb: AdbClientManager,
    onProgress: suspend (String) -> Unit
): List<OtherStorageEntry> = withContext(Dispatchers.IO) {
    val results = mutableListOf<OtherStorageEntry>()
    val seenPaths = mutableSetOf<String>()

    // 1. Gallery blob_cache thumbnails (safe to delete)
    onProgress("Scanning Gallery thumbnail caches...")
    for (cachePath in GALLERY_CACHE_PATHS) {
        coroutineContext.ensureActive()
        val res = adb.execShell("du -sk ${shellQuote(cachePath)} 2>/dev/null")
        val parsed = res.output.lineSequence().mapNotNull(::parseDuKbLine).firstOrNull()
        if (parsed != null && parsed.first > 0L && seenPaths.add(parsed.second)) {
            val label = if (parsed.second.contains("oneplus")) "OnePlus Gallery cache" else "ColorOS Gallery cache"
            results.add(
                OtherStorageEntry(
                    path = parsed.second,
                    name = label,
                    sizeBytes = parsed.first,
                    category = CAT_THUMBNAILS,
                    note = "Safe to delete — Gallery rebuilds previews automatically.",
                    safeToDelete = true
                )
            )
        }
    }

    // 2. APK installers (> 5 MB) outside /storage/emulated/0/Android
    onProgress("Scanning APK installers (> 5 MB)...")
    coroutineContext.ensureActive()
    val apkCmd = "find /storage/emulated/0/ -path /storage/emulated/0/Android -prune -o -type f -iname '*.apk' -size +5M -print 2>/dev/null | while IFS= read -r f; do echo \"\$(stat -c %s \"\$f\")|\$f\"; done"
    val apkRes = adb.execShell(apkCmd)
    apkRes.output.lineSequence().mapNotNull(::parseStatPipeLine).forEach { (bytes, path) ->
        if (seenPaths.add(path)) {
            results.add(
                OtherStorageEntry(
                    path = path,
                    name = path.substringAfterLast('/'),
                    sizeBytes = bytes,
                    category = CAT_APKS,
                    note = path
                )
            )
        }
    }

    // 3. Large files (> 20 MB) outside /storage/emulated/0/Android
    onProgress("Scanning large files (> 20 MB)...")
    coroutineContext.ensureActive()
    val largeCmd = "find /storage/emulated/0/ -path /storage/emulated/0/Android -prune -o -type f -size +20M -print 2>/dev/null | while IFS= read -r f; do echo \"\$(stat -c %s \"\$f\")|\$f\"; done"
    val largeRes = adb.execShell(largeCmd)
    largeRes.output.lineSequence().mapNotNull(::parseStatPipeLine).forEach { (bytes, path) ->
        if (seenPaths.add(path)) {
            results.add(
                OtherStorageEntry(
                    path = path,
                    name = path.substringAfterLast('/'),
                    sizeBytes = bytes,
                    category = CAT_LARGE,
                    note = path
                )
            )
        }
    }

    // 4. Android/data, Android/media, Android/obb folders
    onProgress("Scanning Android/data, media & obb folders...")
    coroutineContext.ensureActive()
    val dirsCmd = "for b in data media obb; do for d in /storage/emulated/0/Android/\$b/*; do [ -d \"\$d\" ] && du -sk \"\$d\" 2>/dev/null; done; done"
    val dirsRes = adb.execShell(dirsCmd)
    dirsRes.output.lineSequence().mapNotNull(::parseDuKbLine)
        .filter { (bytes, path) -> bytes >= 1024L * 1024L && path !in seenPaths }
        .sortedByDescending { it.first }
        .forEach { (bytes, path) ->
            seenPaths.add(path)
            val parts = path.split('/')
            val bucket = parts.getOrNull(parts.size - 2) ?: "android"
            val pkg = parts.lastOrNull() ?: path
            results.add(
                OtherStorageEntry(
                    path = path,
                    name = "$bucket/$pkg",
                    sizeBytes = bytes,
                    category = CAT_ANDROID_DIRS,
                    note = "Review carefully — deleting app data may reset that app."
                )
            )
        }

    results.sortedWith(
        compareBy<OtherStorageEntry> {
            when (it.category) {
                CAT_THUMBNAILS -> 0
                CAT_APKS -> 1
                CAT_LARGE -> 2
                else -> 3
            }
        }.thenByDescending { it.sizeBytes }
    )
}

@Composable
fun OtherStorageDialog(onDismiss: () -> Unit, onStorageChanged: () -> Unit = {}) {
    val context = LocalContext.current
    val adb = remember(context) { AdbClientManager.getInstance(context) }
    val scope = rememberCoroutineScope()

    var entries by remember { mutableStateOf<List<OtherStorageEntry>>(emptyList()) }
    var selectedPaths by remember { mutableStateOf(setOf<String>()) }
    var expandedGroups by remember { mutableStateOf(setOf(CAT_THUMBNAILS)) }
    var busy by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Ready to scan Other Storage.") }
    var confirmDelete by remember { mutableStateOf(false) }
    var scanJob by remember { mutableStateOf<Job?>(null) }

    fun formatSize(bytes: Long): String = Formatter.formatFileSize(context, bytes.coerceAtLeast(0L))

    fun startScan() {
        scanJob?.cancel()
        selectedPaths = emptySet()
        entries = emptyList()
        busy = true
        deleting = false
        status = "Checking shell connection..."
        scanJob = scope.launch {
            try {
                if (!adb.ensureConnected()) {
                    status = "Connect via Root, Shizuku, Wireless ADB, or USB in Settings first."
                    return@launch
                }
                val result = scanOtherStorageShell(adb) { msg ->
                    withContext(Dispatchers.Main) { status = msg }
                }
                entries = result
                val totalBytes = result.sumOf { it.sizeBytes }
                status = if (result.isEmpty()) {
                    "No Other Storage items found."
                } else {
                    "${result.size} items found · ${formatSize(totalBytes)} total"
                }
            } catch (e: CancellationException) {
                status = "Scan cancelled."
                throw e
            } catch (e: Exception) {
                status = "Scan failed: ${e.message ?: "unknown error"}"
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) {
        startScan()
    }

    val grouped = entries.groupBy { it.category }
    val selectedBytes = entries.filter { it.path in selectedPaths }.sumOf { it.sizeBytes }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Other Storage", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(status, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Scans Gallery blob_cache, APKs (>5 MB), large files (>20 MB), and Android/data, media & obb via your active Root / Shizuku / ADB shell.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (busy) {
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (!deleting) {
                        TextButton(onClick = { scanJob?.cancel() }) {
                            Text("Cancel scan")
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { startScan() }) {
                            Text("Scan again")
                        }
                        if (selectedPaths.isNotEmpty()) {
                            Text(
                                text = "${selectedPaths.size} selected · ${formatSize(selectedBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    LazyColumn(Modifier.weight(1f, fill = false)) {
                        grouped.forEach { (categoryName, members) ->
                            val isExpanded = categoryName in expandedGroups
                            val groupBytes = members.sumOf { it.sizeBytes }
                            item(key = "group:$categoryName") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedGroups = if (isExpanded) {
                                                expandedGroups - categoryName
                                            } else {
                                                expandedGroups + categoryName
                                            }
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                                        contentDescription = null
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = categoryName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${members.size} items · ${formatSize(groupBytes)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (categoryName == CAT_THUMBNAILS) EmeraldOk else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (isExpanded) {
                                items(members, key = { it.path }) { item ->
                                    val checked = item.path in selectedPaths
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedPaths = if (checked) {
                                                    selectedPaths - item.path
                                                } else {
                                                    selectedPaths + item.path
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { isChecked ->
                                                selectedPaths = if (isChecked) {
                                                    selectedPaths + item.path
                                                } else {
                                                    selectedPaths - item.path
                                                }
                                            }
                                        )
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = buildString {
                                                    append(formatSize(item.sizeBytes))
                                                    if (item.safeToDelete) append(" · Safe to delete")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (item.safeToDelete) EmeraldOk else AmberWarn
                                            )
                                            item.note?.let { note ->
                                                if (!item.safeToDelete) {
                                                    Text(
                                                        text = note,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedPaths.isNotEmpty() && !busy,
                onClick = { confirmDelete = true }
            ) {
                Text("Delete selected")
            }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) {
                Text("Close")
            }
        }
    )

    if (confirmDelete) {
        val chosenItems = entries.filter { it.path in selectedPaths }
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete ${chosenItems.size} item(s)?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "This runs rm -rf on the selected paths and cannot be undone.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 220.dp)) {
                        items(chosenItems, key = { it.path }) { item ->
                            Text(
                                text = "${item.path} (${formatSize(item.sizeBytes)})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val targets = selectedPaths.toList()
                        confirmDelete = false
                        busy = true
                        deleting = true
                        status = "Deleting ${targets.size} item(s)..."
                        scanJob = scope.launch {
                            try {
                                val deletedSet = mutableSetOf<String>()
                                withContext(Dispatchers.IO) {
                                    for (path in targets) {
                                        coroutineContext.ensureActive()
                                        val res = adb.execShell("rm -rf -- ${shellQuote(path)}")
                                        if (res.isSuccess) deletedSet.add(path)
                                    }
                                }
                                entries = entries.filterNot { it.path in deletedSet }
                                selectedPaths = emptySet()
                                val failed = targets.size - deletedSet.size
                                status = "Deleted ${deletedSet.size}, failed $failed."
                                if (deletedSet.isNotEmpty()) onStorageChanged()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                selectedPaths = emptySet()
                                status = "Deletion interrupted: ${e.message ?: "unknown error"}"
                            } finally {
                                busy = false
                                deleting = false
                            }
                        }
                    }
                ) {
                    Text("Delete")
                }
            }
        )
    }
}
