package com.flagship.animations.ui.components

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

private data class StorageItem(val uri: Uri, val name: String, val size: Long, val category: String)

private fun category(name: String, size: Long): String = when {
    name.endsWith(".apk", true) -> "Installers"
    name.substringAfterLast('.', "").lowercase() in setOf("zip", "7z", "rar", "tar", "gz") -> "Archives"
    size >= 100L * 1024 * 1024 -> "Large files"
    else -> "Other files"
}

private suspend fun scanTree(
    resolver: ContentResolver, tree: Uri, progress: suspend (Int) -> Unit
): List<StorageItem> = withContext(Dispatchers.IO) {
    val result = mutableListOf<StorageItem>()
    val pending = ArrayDeque<String>()
    val visited = mutableSetOf<String>()
    val seenFiles = mutableSetOf<String>()
    pending.add(DocumentsContract.getTreeDocumentId(tree))
    val columns = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME,
        Document.COLUMN_MIME_TYPE, Document.COLUMN_SIZE)
    while (pending.isNotEmpty()) {
        coroutineContext.ensureActive()
        val id = pending.removeFirst()
        if (!visited.add(id)) continue
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, id)
        val cursor = resolver.query(children, columns, null, null, null)
            ?: error("Folder unavailable")
        cursor.use {
            while (it.moveToNext()) {
                coroutineContext.ensureActive()
                val childId = it.getString(0) ?: continue
                if (it.getString(2) == Document.MIME_TYPE_DIR) {
                    pending.add(childId)
                } else if (seenFiles.add(childId)) {
                    val name = it.getString(1) ?: "Unnamed"
                    val size = if (it.isNull(3)) -1L else it.getLong(3)
                    result.add(StorageItem(DocumentsContract.buildDocumentUriUsingTree(tree, childId),
                        name, size, category(name, size)))
                    if (result.size % 100 == 0) progress(result.size)
                }
            }
        }
    }
    result.sortedByDescending { it.size }
}

@Composable
fun OtherStorageDialog(onDismiss: () -> Unit, onStorageChanged: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var files by remember { mutableStateOf<List<StorageItem>>(emptyList()) }
    var selected by remember { mutableStateOf(setOf<Uri>()) }
    var expanded by remember { mutableStateOf(setOf<String>()) }
    var busy by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Choose a folder to inspect its accessible files.") }
    var confirm by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    fun sizeText(bytes: Long) = if (bytes < 0) "Unknown size" else Formatter.formatFileSize(context, bytes)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        if (tree != null) {
            selected = emptySet()
            expanded = emptySet()
            files = emptyList()
            busy = true
            status = "Scanning..."
            job = scope.launch {
                try {
                    val result = scanTree(context.contentResolver, tree) { count ->
                        withContext(Dispatchers.Main) { status = "Scanning... $count files" }
                    }
                    files = result
                    status = if (result.isEmpty()) "No accessible files found."
                        else "${result.size} files found"
                } catch (e: CancellationException) {
                    status = "Scan cancelled."
                    throw e
                } catch (e: Exception) {
                    status = "Could not scan this folder. Check access and try again."
                } finally {
                    busy = false
                }
            }
        }
    }
    val groups = files.groupBy { it.category }
    val selectedBytes = files.filter { it.uri in selected && it.size >= 0 }.sumOf { it.size }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Other Storage") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                Text(status, style = MaterialTheme.typography.bodyMedium)
                Text("Only the folder you choose is scanned. Results may differ from Android Settings.",
                    style = MaterialTheme.typography.bodySmall)
                if (busy) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (!deleting) TextButton(onClick = { job?.cancel() }) { Text("Cancel scan") }
                } else {
                    TextButton(onClick = { picker.launch(null) }) { Text("Choose folder / scan again") }
                    if (selected.isNotEmpty()) Text("${selected.size} selected · ${sizeText(selectedBytes)} known")
                    LazyColumn(Modifier.weight(1f, fill = false)) {
                        groups.forEach { (name, members) ->
                            item(key = "group:$name") {
                                Row(Modifier.fillMaxWidth().clickable {
                                    expanded = if (name in expanded) expanded - name else expanded + name
                                }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (name in expanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight, null)
                                    Column {
                                        Text(name, style = MaterialTheme.typography.titleSmall)
                                        Text("${members.size} files · ${sizeText(members.filter { it.size >= 0 }.sumOf { it.size })} known",
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            if (name in expanded) items(members, key = { it.uri.toString() }) { file ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = file.uri in selected, onCheckedChange = { checked ->
                                        selected = if (checked) selected + file.uri else selected - file.uri
                                    })
                                    Column(Modifier.weight(1f)) {
                                        Text(file.name, style = MaterialTheme.typography.bodyMedium)
                                        Text(sizeText(file.size), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = selected.isNotEmpty() && !busy, onClick = { confirm = true }) {
                Text("Delete selected")
            }
        },
        dismissButton = { TextButton(enabled = !busy, onClick = onDismiss) { Text("Close") } }
    )
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Delete ${selected.size} files?") },
        text = {
            Column {
                Text("Deletion may be permanent. Review these files before continuing.")
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 240.dp)) {
                    items(files.filter { it.uri in selected }, key = { it.uri.toString() }) { file ->
                        Text(file.name, Modifier.padding(vertical = 4.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } },
        confirmButton = {
            TextButton(onClick = {
                val targets = selected.toList()
                confirm = false
                busy = true
                deleting = true
                status = "Deleting..."
                job = scope.launch {
                    try {
                        val deleted = withContext(Dispatchers.IO) {
                            targets.filter { uri ->
                                coroutineContext.ensureActive()
                                try { DocumentsContract.deleteDocument(context.contentResolver, uri) }
                                catch (e: CancellationException) { throw e }
                                catch (e: Exception) { false }
                            }.toSet()
                        }
                        files = files.filterNot { it.uri in deleted }
                        selected = emptySet()
                        status = "Deleted ${deleted.size}, failed ${targets.size - deleted.size}."
                        if (deleted.isNotEmpty()) onStorageChanged()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        selected = emptySet()
                        status = "Deletion interrupted. Scan again to refresh results."
                    } finally {
                        busy = false
                        deleting = false
                    }
                }
            }) { Text("Delete") }
        }
    )
}
