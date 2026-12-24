package com.flagship.animations.adb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class RootStatus(
    val suAvailable: Boolean = false,
    val isGranted: Boolean = false,
    val suPath: String = "Not found",
    val uid: String = "",
    val seLinux: String = "Unknown",
    val managerHint: String = "None"
)

object RootBridge {

    private val commonSuPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/debug_ramdisk/su",
        "/su/bin/su",
        "/data/adb/ksu/bin/su",
        "/data/adb/ap/bin/su"
    )

    fun findSuBinary(): String? {
        commonSuPaths.firstOrNull { File(it).exists() }?.let { return it }
        return runCatching {
            val proc = ProcessBuilder("which", "su").redirectErrorStream(true).start()
            val out = proc.inputStream.bufferedReader().readText().trim()
            proc.waitFor()
            out.lines().firstOrNull { it.startsWith("/") }?.trim()
        }.getOrNull()
    }

    suspend fun inspectRootStatus(): RootStatus = withContext(Dispatchers.IO) {
        val detectedPath = findSuBinary()
        val idResult = execShell("id")
        val isGranted = idResult.isSuccess && idResult.output.contains("uid=0")
        val finalPath = detectedPath ?: if (isGranted) "su (PATH)" else "Not found"
        val suAvailable = detectedPath != null || isGranted

        val seLinux = if (isGranted) {
            execShell("getenforce").output.trim().ifBlank { "Unknown" }
        } else {
            runCatching {
                val proc = ProcessBuilder("getenforce").redirectErrorStream(true).start()
                val out = proc.inputStream.bufferedReader().readText().trim()
                proc.waitFor()
                out.ifBlank { "Unknown" }
            }.getOrDefault("Unknown")
        }

        val managerHint = when {
            !suAvailable -> "None"
            isGranted -> {
                val checkMgr = execShell(
                    "if [ -d /data/adb/ksu ] || command -v ksud >/dev/null 2>&1; then echo KernelSU; " +
                        "elif [ -d /data/adb/ap ]; then echo APatch; " +
                        "elif command -v magisk >/dev/null 2>&1 || [ -d /data/adb/magisk ]; then echo Magisk; " +
                        "else echo Superuser; fi"
                ).output.trim()
                checkMgr.ifBlank { "Superuser" }
            }
            detectedPath?.contains("ksu") == true -> "KernelSU"
            detectedPath?.contains("ap") == true -> "APatch"
            else -> "Root Binary Detected"
        }

        RootStatus(
            suAvailable = suAvailable,
            isGranted = isGranted,
            suPath = finalPath,
            uid = if (isGranted) "0 (root)" else idResult.output.ifBlank { "Not granted" },
            seLinux = seLinux,
            managerHint = managerHint
        )
    }

    fun isRootGranted(): Boolean {
        return runCatching {
            val proc = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
            val out = proc.inputStream.bufferedReader().readText()
            val code = proc.waitFor()
            code == 0 && out.contains("uid=0")
        }.getOrDefault(false)
    }

    suspend fun execShell(command: String): ShellResult = withContext(Dispatchers.IO) {
        try {
            val process = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
            val exitCode = process.waitFor()
            ShellResult(exitCode, output)
        } catch (e: Exception) {
            ShellResult(-1, "Root shell error: ${e.message}")
        }
    }

    suspend fun execShellStreaming(
        command: String,
        onLine: (String) -> Unit
    ): ShellResult = withContext(Dispatchers.IO) {
        try {
            val process = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()
            val collected = StringBuilder()
            process.inputStream.bufferedReader().use { reader ->
                while (true) {
                    val line = reader.readLine() ?: break
                    collected.appendLine(line)
                    if (line.isNotBlank()) onLine(line)
                }
            }
            val exitCode = process.waitFor()
            ShellResult(exitCode, collected.toString().trim())
        } catch (e: Exception) {
            ShellResult(-1, "Root stream error: ${e.message}")
        }
    }

    suspend fun pushFile(
        localFile: File,
        remotePath: String,
        posixMode: Int = 33261
    ): ShellResult = withContext(Dispatchers.IO) {
        if (!localFile.exists()) {
            return@withContext ShellResult(-1, "Local file missing: ${localFile.name}")
        }
        val permOctal = Integer.toOctalString(posixMode and 0x1FF).padStart(3, '0')
        val src = localFile.absolutePath.replace("'", "'\\''")
        val dst = remotePath.replace("'", "'\\''")
        val cmd = "cp '$src' '$dst' && chmod $permOctal '$dst'"
        val res = execShell(cmd)
        if (res.isSuccess) {
            ShellResult(0, "Root pushed ${localFile.name} -> $remotePath")
        } else {
            res
        }
    }
}
