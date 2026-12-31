package com.flagship.animations.debloater

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.flagship.animations.adb.AdbClientManager
import com.flagship.animations.core.NativeCore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Custom App Debloater backend with APK + split APK backup, metadata verification,
 * conservative safety classification (via Rust [NativeCore]), and individual/batch restore.
 *
 * Uses authorized Root / Shizuku / Wireless ADB shell execution only.
 */
object DebloaterManager {

    private const val BACKUP_DIR_NAME = "debloat_backups"
    private const val METADATA_FILE = "metadata.json"
    private const val REMOVED_RECORDS_FILE = "removed_records.json"

    private fun removedRecordsFile(context: Context): File = File(backupRoot(context), REMOVED_RECORDS_FILE)

    private fun recordRemovedApp(context: Context, record: BackupRecord) {
        val file = removedRecordsFile(context)
        val arr = if (file.exists()) {
            runCatching { org.json.JSONArray(file.readText()) }.getOrDefault(org.json.JSONArray())
        } else {
            org.json.JSONArray()
        }
        val filtered = org.json.JSONArray()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            if (obj.optString("packageName") != record.packageName) filtered.put(obj)
        }
        filtered.put(JSONObject().apply {
            put("packageName", record.packageName)
            put("appLabel", record.appLabel)
            put("versionName", record.versionName)
            put("versionCode", record.versionCode)
            put("timestampMs", System.currentTimeMillis())
            put("totalBytes", record.totalBytes)
            put("splitCount", record.splitCount)
            put("backupDirPath", record.backupDirPath)
        })
        runCatching { file.writeText(filtered.toString(2)) }
    }

    fun removeRestoredRecord(context: Context, packageName: String) {
        val file = removedRecordsFile(context)
        if (!file.exists()) return
        runCatching {
            val arr = org.json.JSONArray(file.readText())
            val filtered = org.json.JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                if (obj.optString("packageName") != packageName) filtered.put(obj)
            }
            file.writeText(filtered.toString(2))
        }
    }

    fun backupRoot(context: Context): File {
        val ext = context.getExternalFilesDir(BACKUP_DIR_NAME)
        val dir = ext ?: File(context.filesDir, BACKUP_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** Loads the existing preset package names from `assets/presets/debloated_apps_list.txt`. */
    fun loadExistingPresetPackages(context: Context): Set<String> {
        val out = linkedSetOf<String>()
        runCatching {
            context.assets.open("presets/debloated_apps_list.txt").bufferedReader().useLines { lines ->
                lines.forEach { raw ->
                    val line = raw.trim()
                    if (line.startsWith("#") || line.isEmpty()) return@forEach
                    val pkg = when {
                        line.startsWith("disable:") -> line.removePrefix("disable:").trim()
                        line.startsWith("uninstall:") -> line.removePrefix("uninstall:").trim()
                        else -> line
                    }
                    if (pkg.isNotEmpty()) out.add(pkg)
                }
            }
        }
        return out
    }

    suspend fun loadInstalledApps(context: Context): List<DebloatAppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val presetSet = loadExistingPresetPackages(context)
        val packages = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(0)
            }
        }.getOrDefault(emptyList())

        packages.mapNotNull { info ->
            val appInfo = info.applicationInfo ?: return@mapNotNull null
            val pkg = info.packageName
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val classification = NativeCore.classifyPackage(pkg, isSystem, pkg in presetSet)
            val label = runCatching { appInfo.loadLabel(pm).toString() }.getOrDefault(pkg)
            val icon = runCatching { appInfo.loadIcon(pm) }.getOrNull()
            val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()
            val splits = appInfo.splitSourceDirs?.toList().orEmpty()

            DebloatAppItem(
                packageName = pkg,
                label = label,
                versionName = info.versionName ?: "—",
                versionCode = vCode,
                isSystemApp = isSystem,
                safety = DebloatSafety.parse(classification.safety),
                removable = classification.removable,
                reason = classification.reason,
                baseApkPath = appInfo.sourceDir.orEmpty(),
                splitApkPaths = splits,
                icon = icon
            )
        }.sortedWith(
            compareBy<DebloatAppItem>(
                { it.safety != DebloatSafety.RECOMMENDED },
                { it.safety == DebloatSafety.PROTECTED },
                { it.label.lowercase() }
            )
        )
    }

    /** Creates and verifies a readable APK backup (including split APKs) before removal. */
    suspend fun createBackup(context: Context, app: DebloatAppItem): Result<BackupRecord> = withContext(Dispatchers.IO) {
        runCatching {
            val baseFile = File(app.baseApkPath)
            require(app.baseApkPath.isNotBlank() && baseFile.exists() && baseFile.canRead()) {
                "Base APK is missing or unreadable for ${app.packageName}"
            }
            val appDir = File(backupRoot(context), "${app.packageName}_${app.versionCode}")
            if (appDir.exists()) appDir.deleteRecursively()
            check(appDir.mkdirs()) { "Unable to create backup directory" }

            var totalBytes = 0L
            val baseDest = File(appDir, "base.apk")
            copyFile(baseFile, baseDest)
            totalBytes += baseDest.length()

            var splitCopied = 0
            app.splitApkPaths.forEachIndexed { idx, path ->
                val sf = File(path)
                if (sf.exists() && sf.canRead()) {
                    val dest = File(appDir, "split_${idx}_${sf.name}")
                    copyFile(sf, dest)
                    if (dest.exists() && dest.length() > 0L) {
                        totalBytes += dest.length()
                        splitCopied++
                    }
                }
            }

            val readable = baseDest.exists() && baseDest.canRead() && baseDest.length() > 0L
            val now = System.currentTimeMillis()
            val metaJson = NativeCore.buildBackupMetadataJson(
                packageName = app.packageName,
                versionName = app.versionName,
                versionCode = app.versionCode,
                timestampMs = now,
                totalBytes = totalBytes,
                splitCount = splitCopied,
                readableVerified = readable
            )
            // Store label alongside metadata for display in Backup & Restore screen
            val enriched = JSONObject(metaJson).apply {
                put("appLabel", app.label)
            }.toString(2)
            File(appDir, METADATA_FILE).writeText(enriched)

            check(NativeCore.canRemoveAfterBackup(appDir.exists(), readable, totalBytes)) {
                "Backup readability verification failed for ${app.packageName}"
            }

            BackupRecord(
                packageName = app.packageName,
                appLabel = app.label,
                versionName = app.versionName,
                versionCode = app.versionCode,
                timestampMs = now,
                totalBytes = totalBytes,
                splitCount = splitCopied,
                readableVerified = readable,
                backupDirPath = appDir.absolutePath,
                metadataJson = enriched
            )
        }
    }

    suspend fun removeApps(
        context: Context,
        apps: List<DebloatAppItem>,
        shell: (String) -> Pair<Boolean, String>,
        requireBackup: Boolean = true
    ): List<DebloatActionResult> = withContext(Dispatchers.IO) {
        val results = mutableListOf<DebloatActionResult>()
        for (app in apps) {
            if (!app.removable || NativeCore.isProtected(app.packageName)) {
                results += DebloatActionResult(
                    packageName = app.packageName,
                    success = false,
                    backupCreated = false,
                    message = "Blocked: protected system component."
                )
                continue
            }

            var backedUp = false
            var savedRecord: BackupRecord? = null
            if (requireBackup) {
                val backup = createBackup(context, app)
                if (backup.isFailure) {
                    results += DebloatActionResult(
                        packageName = app.packageName,
                        success = false,
                        backupCreated = false,
                        message = "Skipped (backup failed): ${backup.exceptionOrNull()?.message}"
                    )
                    continue
                }
                backedUp = true
                savedRecord = backup.getOrNull()
            }

            val (ok, output) = shell("pm uninstall --user 0 ${app.packageName}")
            val success = ok && !output.contains("Failure", ignoreCase = true)
            if (success && savedRecord != null) {
                recordRemovedApp(context, savedRecord)
            }
            results += DebloatActionResult(
                packageName = app.packageName,
                success = success,
                backupCreated = backedUp,
                message = if (success) {
                    if (backedUp) "Removed with verified APK backup." else "Removed (backup skipped)."
                } else {
                    output.trim().ifBlank { "Uninstall rejected by Android." }
                }
            )
        }
        results
    }

    suspend fun listBackups(context: Context): List<BackupRecord> = withContext(Dispatchers.IO) {
        val root = backupRoot(context)
        val dirs = root.listFiles { f -> f.isDirectory } ?: return@withContext emptyList()
        dirs.mapNotNull { dir ->
            val metaFile = File(dir, METADATA_FILE)
            if (!metaFile.exists()) return@mapNotNull null
            runCatching {
                val json = JSONObject(metaFile.readText())
                val baseApk = File(dir, "base.apk")
                val verified = baseApk.exists() && baseApk.canRead() && baseApk.length() > 0L
                BackupRecord(
                    packageName = json.getString("packageName"),
                    appLabel = json.optString("appLabel", json.getString("packageName")),
                    versionName = json.optString("versionName", "—"),
                    versionCode = json.optLong("versionCode", 0L),
                    timestampMs = json.optLong("timestampMs", dir.lastModified()),
                    totalBytes = json.optLong("totalBytes", baseApk.length()),
                    splitCount = json.optInt("splitCount", 0),
                    readableVerified = verified,
                    backupDirPath = dir.absolutePath,
                    metadataJson = metaFile.readText()
                )
            }.getOrNull()
        }.sortedByDescending { it.timestampMs }
    }

    suspend fun restoreBackup(
        record: BackupRecord,
        shell: (String) -> Pair<Boolean, String>
    ): DebloatActionResult = withContext(Dispatchers.IO) {
        // First try fast restore for system apps removed with --user 0
        val (existingOk, existingOut) = shell("cmd package install-existing ${record.packageName}")
        if (existingOk && !existingOut.contains("not found", ignoreCase = true) && !existingOut.contains("Failure", ignoreCase = true)) {
            return@withContext DebloatActionResult(
                packageName = record.packageName,
                success = true,
                backupCreated = true,
                message = "Restored via install-existing."
            )
        }

        // Fallback: install from backed-up APK(s)
        val dir = File(record.backupDirPath)
        val apks = dir.listFiles { f -> f.extension.equals("apk", ignoreCase = true) }?.sortedBy { it.name }.orEmpty()
        if (apks.isEmpty()) {
            return@withContext DebloatActionResult(
                packageName = record.packageName,
                success = false,
                backupCreated = false,
                message = "Backup APK files missing."
            )
        }

        val quoted = apks.joinToString(" ") { "'${it.absolutePath}'" }
        val cmd = if (apks.size == 1) {
            "pm install -r -d $quoted"
        } else {
            val totalSize = apks.sumOf { it.length() }
            val sessionCmd = "SID=\$(pm install-create -r -d -S $totalSize | sed -n 's/.*\\[\\([0-9]*\\)\\].*/\\1/p'); " +
                apks.mapIndexed { i, f -> "pm install-write -S ${f.length()} \$SID $i '${f.absolutePath}'" }.joinToString("; ") +
                "; pm install-commit \$SID"
            sessionCmd
        }
        val (ok, out) = shell(cmd)
        val success = ok && out.contains("Success", ignoreCase = true)
        DebloatActionResult(
            packageName = record.packageName,
            success = success,
            backupCreated = true,
            message = if (success) "Restored from APK backup." else out.trim().ifBlank { "Restore failed." }
        )
    }

    private fun copyFile(src: File, dst: File) {
        FileInputStream(src).use { input ->
            FileOutputStream(dst).use { output ->
                input.copyTo(output, bufferSize = 64 * 1024)
            }
        }
    }
}
