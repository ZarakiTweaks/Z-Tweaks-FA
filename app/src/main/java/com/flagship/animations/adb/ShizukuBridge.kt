package com.flagship.animations.adb

import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.File
import java.nio.charset.StandardCharsets

object ShizukuBridge {

    const val REQUEST_CODE_SHIZUKU = 1001

    fun isBinderAvailable(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        isBinderAvailable() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun isReady(): Boolean = hasPermission()

    fun requestPermission() {
        runCatching {
            if (isBinderAvailable() && !hasPermission()) {
                Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
            }
        }
    }

    private fun newShizukuProcess(cmd: String): Process {
        val newProcessMethod = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        ).apply { isAccessible = true }

        return newProcessMethod.invoke(
            null,
            arrayOf("sh", "-c", cmd),
            null,
            null
        ) as Process
    }

    suspend fun execShell(command: String): ShellResult = withContext(Dispatchers.IO) {
        if (!isReady()) {
            return@withContext ShellResult(-1, "Shizuku is not running or permission denied")
        }
        try {
            val process = newShizukuProcess(command)
            val stdout = process.inputStream.bufferedReader(StandardCharsets.UTF_8).readText().trim()
            val stderr = process.errorStream.bufferedReader(StandardCharsets.UTF_8).readText().trim()
            val exitCode = process.waitFor()
            val combined = listOf(stdout, stderr).filter { it.isNotEmpty() }.joinToString("\n")
            ShellResult(exitCode, combined)
        } catch (e: Exception) {
            ShellResult(-1, "Shizuku error: ${e.message}")
        }
    }

    suspend fun execShellStreaming(command: String, onLine: (String) -> Unit): ShellResult =
        withContext(Dispatchers.IO) {
            if (!isReady()) {
                return@withContext ShellResult(-1, "Shizuku is not running or permission denied")
            }
            try {
                val process = newShizukuProcess("$command 2>&1")
                val collected = StringBuilder()
                process.inputStream.bufferedReader(StandardCharsets.UTF_8).use { reader ->
                    while (true) {
                        val line = reader.readLine() ?: break
                        collected.appendLine(line)
                        if (line.isNotBlank()) onLine(line)
                    }
                }
                val exitCode = process.waitFor()
                ShellResult(exitCode, collected.toString().trim())
            } catch (e: Exception) {
                ShellResult(-1, "Shizuku error: ${e.message}")
            }
        }

    suspend fun pushFile(localFile: File, remotePath: String, posixMode: Int): ShellResult =
        withContext(Dispatchers.IO) {
            if (!isReady()) {
                return@withContext ShellResult(-1, "Shizuku is not running or permission denied")
            }
            if (!localFile.exists()) {
                return@withContext ShellResult(-1, "Local file missing: ${localFile.name}")
            }
            try {
                val octal = Integer.toOctalString(posixMode and 0xFFF)
                val process = newShizukuProcess("cat > '$remotePath' && chmod $octal '$remotePath'")
                process.outputStream.use { out ->
                    localFile.inputStream().use { input ->
                        input.copyTo(out)
                    }
                    out.flush()
                }
                val stderr = process.errorStream.bufferedReader(StandardCharsets.UTF_8).readText().trim()
                val exitCode = process.waitFor()
                if (exitCode == 0) {
                    ShellResult(0, "Pushed ${localFile.name} -> $remotePath (Shizuku)")
                } else {
                    ShellResult(exitCode, "Shizuku push failed: $stderr")
                }
            } catch (e: Exception) {
                ShellResult(-1, "Shizuku push error: ${e.message}")
            }
        }
}
