package com.flagship.animations.engine

import android.content.Context
import com.flagship.animations.adb.AdbClientManager
import com.flagship.animations.adb.ShellResult
import java.io.File

data class TweakOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val commandCount: Int,
    val presetAssetName: String? = null,
    val settings: List<Triple<String, String, String>> = emptyList(),
    val extraCommands: List<String> = emptyList()
)

class OptimizationEngine(private val context: Context) {

    private val adb = AdbClientManager.getInstance(context)
    private val backupPrefs = context.getSharedPreferences("stock_settings_backup", Context.MODE_PRIVATE)

    val availableTweaks = listOf(
        TweakOption(
            id = "preset_balanced",
            title = "Balanced Profile",
            subtitle = "Balanced.sh • 1,496 commands",
            description = "Full scheduler, kernel, thermal, SQLite WAL, audio & network optimization preset from Z-Tweaks.",
            commandCount = 1496,
            presetAssetName = "Balanced.sh"
        ),
        TweakOption(
            id = "preset_qualcomm",
            title = "Qualcomm Only Profile",
            subtitle = "Qualcom_only.sh • 11 commands",
            description = "Snapdragon MDP composition, hardware composer idle tuning & SSR restart level tweaks.",
            commandCount = 11,
            presetAssetName = "Qualcom_only.sh"
        ),
        TweakOption(
            id = "preset_lite_ps",
            title = "Lite Power Saving Profile",
            subtitle = "Lite_ps.sh • 85 commands",
            description = "Background app freezer, ADPF power efficiency & partial HWUI rendering optimizations.",
            commandCount = 85,
            presetAssetName = "Lite_ps.sh"
        ),
        TweakOption(
            id = "preset_vulkan",
            title = "Vulkan Renderer Profile",
            subtitle = "Vulkan.sh • 13 commands",
            description = "Enables skiavkthreaded HWUI & RenderEngine Vulkan backend for smoother 120Hz frame pacing.",
            commandCount = 13,
            presetAssetName = "Vulkan.sh"
        ),
        TweakOption(
            id = "material_ui_effects",
            title = "OxygenOS Material UI Blur & Stroke",
            subtitle = "2 system settings",
            description = "Enables system_material_blur_enable and system_material_stroke_enable + restarts SystemUI.",
            commandCount = 2,
            settings = listOf(
                Triple("system", "system_material_blur_enable", "1"),
                Triple("system", "system_material_stroke_enable", "1")
            ),
            extraCommands = listOf(
                "am force-stop com.android.launcher",
                "am crash com.android.systemui"
            )
        ),
        TweakOption(
            id = "compile_all_apps",
            title = "Compile All System & User Apps",
            subtitle = "Compile.sh • ART + bg-dexopt",
            description = "Runs pm compile -a -f -m <mode> and pm bg-dexopt-job to eliminate shader & JIT stutter.",
            commandCount = 2,
            extraCommands = listOf(
                "pm compile -a -f -m everything",
                "pm bg-dexopt-job"
            )
        ),
        TweakOption(
            id = "preset_debloater",
            title = "Safe Debloater Profile",
            subtitle = "Debloater.sh • 72 packages (5 disable, 67 uninstall)",
            description = "Disables/uninstalls tested bloatware, ad services, telemetry & Lock Screen Magazine for user 0. Keeps Step Counter & core services safe.",
            commandCount = 72,
            presetAssetName = "Debloater.sh"
        ),
        TweakOption(
            id = "preset_debloater_restore",
            title = "Restore Debloated Apps",
            subtitle = "Re-enable 5 & reinstall 67 packages",
            description = "Re-enables disabled apps and restores uninstalled user-0 packages from the Safe Debloater Profile.",
            commandCount = 72,
            presetAssetName = "Debloater.sh"
        )
    )

    suspend fun applySettingWithBackup(namespace: String, key: String, newValue: String): ShellResult {
        val backupKey = "$namespace:$key"
        if (!backupPrefs.contains(backupKey)) {
            val current = adb.execShell("settings get $namespace $key")
            if (current.isSuccess) {
                backupPrefs.edit().putString(backupKey, current.output.trim()).apply()
            }
        }
        return adb.execShell("settings put $namespace $key $newValue")
    }

    suspend fun compileAllSystemApps(mode: String, onLog: (String) -> Unit): Boolean {
        if (!adb.checkConnected()) {
            onLog("[ERROR] ADB not connected.")
            return false
        }
        val safeMode = when (mode) {
            "everything", "speed-profile", "speed" -> mode
            else -> "everything"
        }
        onLog("> pm compile -a -f -m $safeMode")
        onLog("Compiling all apps present in the system (streaming live output)...")
        var pkgCount = 0
        val compileRes = adb.execShellStreaming("pm compile -a -f -m $safeMode 2>&1") { line ->
            pkgCount++
            if (pkgCount <= 15 || pkgCount % 10 == 0 || line.contains("Failure", ignoreCase = true) || line.contains("Error", ignoreCase = true)) {
                onLog("  [$pkgCount] $line")
            }
        }
        onLog("Package compilation finished ($pkgCount lines, exit ${compileRes.exitCode}).")

        onLog("> pm bg-dexopt-job")
        val dexRes = adb.execShellStreaming("pm bg-dexopt-job 2>&1") { line ->
            onLog("  $line")
        }
        onLog("[OK] All system & user apps compiled and optimized (exit ${dexRes.exitCode}).")
        return compileRes.isSuccess
    }

    suspend fun rebootDevice(onLog: (String) -> Unit) {
        if (!adb.checkConnected()) {
            onLog("[ERROR] ADB not connected.")
            return
        }
        onLog("> reboot")
        adb.execShell("reboot")
    }

    suspend fun applyTweak(
        tweak: TweakOption,
        compileMode: String = "everything",
        tpActive: Boolean = false,
        onLog: (String) -> Unit
    ): Boolean {
        if (!adb.checkConnected()) {
            onLog("[ERROR] ADB not connected.")
            return false
        }

        if (tweak.id == "compile_all_apps") {
            return compileAllSystemApps(compileMode, onLog)
        }

        if (tweak.id == "preset_debloater") {
            return applyDebloaterPreset(onLog)
        }

        if (tweak.id == "preset_debloater_restore") {
            return restoreDebloaterPreset(onLog)
        }

        if (tweak.presetAssetName != null) {
            return applyPresetScript(tweak.title, tweak.presetAssetName, tpActive, onLog)
        }

        onLog("Applying: ${tweak.title} ...")
        var allSuccess = true

        for ((ns, key, value) in tweak.settings) {
            val res = applySettingWithBackup(ns, key, value)
            if (res.isSuccess) {
                onLog("  [OK] settings put $ns $key $value")
            } else {
                allSuccess = false
                onLog("  [FAIL] $ns/$key: ${res.output}")
            }
        }

        for (cmd in tweak.extraCommands) {
            val res = adb.execShell(cmd)
            onLog("  [${if (res.isSuccess) "OK" else "INFO"}] $cmd -> ${res.output.ifBlank { "done" }}")
        }
        return allSuccess
    }

    private suspend fun applyDebloaterPreset(onLog: (String) -> Unit): Boolean {
        val rawScript = runCatching {
            context.assets.open("presets/Debloater.sh").bufferedReader().use { it.readText() }
        }.getOrNull()
        if (rawScript == null) {
            onLog("[WARNING] Preset asset presets/Debloater.sh not found.")
            return false
        }
        val cmdLines = rawScript.replace("\r\n", "\n")
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }

        onLog("--- Applying Safe Debloater (${cmdLines.size} packages) ---")
        var okCount = 0
        var skipCount = 0
        for ((idx, cmd) in cmdLines.withIndex()) {
            val res = adb.execShell("$cmd 2>&1")
            val out = res.output.trim()
            val ok = out.contains("Success", ignoreCase = true) ||
                out.contains("new state: disabled-user", ignoreCase = true)
            if (ok) {
                okCount++
                onLog("  [OK ${idx + 1}/${cmdLines.size}] $cmd")
            } else {
                skipCount++
                onLog("  [SKIP ${idx + 1}/${cmdLines.size}] $cmd -> ${out.ifBlank { "no output" }}")
            }
        }
        onLog("[DONE] Debloater finished: $okCount applied, $skipCount skipped/already removed.")
        return okCount > 0 || skipCount == cmdLines.size
    }

    private suspend fun restoreDebloaterPreset(onLog: (String) -> Unit): Boolean {
        val rawScript = runCatching {
            context.assets.open("presets/Debloater.sh").bufferedReader().use { it.readText() }
        }.getOrNull()
        if (rawScript == null) {
            onLog("[WARNING] Preset asset presets/Debloater.sh not found.")
            return false
        }
        val restoreCmds = rawScript.replace("\r\n", "\n")
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .mapNotNull { line ->
                when {
                    line.startsWith("pm disable-user --user 0 ") -> {
                        val pkg = line.removePrefix("pm disable-user --user 0 ").trim()
                        if (pkg.isNotEmpty()) "pm enable --user 0 $pkg" else null
                    }
                    line.startsWith("pm uninstall --user 0 ") -> {
                        val pkg = line.removePrefix("pm uninstall --user 0 ").trim()
                        if (pkg.isNotEmpty()) "cmd package install-existing --user 0 $pkg" else null
                    }
                    else -> null
                }
            }

        onLog("--- Restoring Debloated Apps (${restoreCmds.size} packages) ---")
        var okCount = 0
        var skipCount = 0
        for ((idx, cmd) in restoreCmds.withIndex()) {
            val res = adb.execShell("$cmd 2>&1")
            val out = res.output.trim()
            val ok = out.contains("new state: enabled", ignoreCase = true) ||
                out.contains("installed for user", ignoreCase = true) ||
                out.contains("Success", ignoreCase = true)
            if (ok) {
                okCount++
                onLog("  [OK ${idx + 1}/${restoreCmds.size}] $cmd")
            } else {
                skipCount++
                onLog("  [SKIP ${idx + 1}/${restoreCmds.size}] $cmd -> ${out.ifBlank { "no output" }}")
            }
        }
        onLog("[DONE] Debloater restore finished: $okCount restored, $skipCount skipped/unavailable.")
        return okCount > 0 || skipCount == restoreCmds.size
    }

    private suspend fun applyPresetScript(
        label: String,
        presetFilename: String,
        tpActive: Boolean,
        onLog: (String) -> Unit
    ): Boolean {
        val rawScript = runCatching {
            context.assets.open("presets/$presetFilename").bufferedReader().use { it.readText() }
        }.getOrNull()
        if (rawScript == null) {
            onLog("[WARNING] Preset asset presets/$presetFilename not found.")
            return false
        }

        val unixScript = rawScript.replace("\r\n", "\n")
        val cmdLines = unixScript.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }

        onLog("--- Applying $label (${cmdLines.size} commands) ---")

        // Snapshot original settings & props in one fast batch before writing
        snapshotBeforePreset(cmdLines, onLog)

        val instrumentedScript = buildString {
            append("#!/system/bin/sh\n")
            var applied = 0
            val total = cmdLines.size
            for (cmd in cmdLines) {
                append(cmd).append(" >/dev/null 2>&1\n")
                applied++
                if (applied % 100 == 0 || applied == total) {
                    append("echo \"[PROGRESS] $label: $applied/$total applied\"\n")
                }
            }
        }

        val stageDir = File(context.cacheDir, "zt_presets").apply { mkdirs() }
        val localFile = File(stageDir, presetFilename).apply {
            writeText(instrumentedScript, Charsets.UTF_8)
        }

        adb.execShell("mkdir -p /data/local/tmp/zt_presets")
        val remotePath = "/data/local/tmp/zt_presets/$presetFilename"
        val pushRes = adb.pushFile(localFile, remotePath, posixMode = 33261)
        if (!pushRes.isSuccess) {
            onLog("[FAIL] Could not push $presetFilename: ${pushRes.output}")
            return false
        }

        val execRes = adb.execShellStreaming("chmod +x $remotePath && sh $remotePath") { line ->
            onLog("  $line")
        }
        if (execRes.isSuccess) {
            onLog("[OK] $label: Executed ${cmdLines.size} commands on device.")
        } else {
            onLog("[INFO] $label finished with exit ${execRes.exitCode} (unsupported props skipped safely).")
        }

        if (tpActive) {
            val persistProps = cmdLines
                .filter { it.startsWith("setprop persist.") }
                .map { it.removePrefix("setprop ").trim() }
            if (persistProps.isNotEmpty()) {
                onLog("  Applying ${persistProps.size} persist.* properties via TransitionPlayer (batched)...")
                val tpBatch = buildString {
                    append("#!/system/bin/sh\n")
                    persistProps.forEachIndexed { idx, propKv ->
                        append("sh ").append(TransitionPlayerSetup.REMOTE_TP_SH)
                            .append(" exec \"setprop ").append(propKv).append("\" >/dev/null 2>&1\n")
                        if ((idx + 1) % 10 == 0 || idx + 1 == persistProps.size) {
                            append("echo \"  [TP] ${idx + 1}/${persistProps.size} persist props\"\n")
                        }
                    }
                }
                val tpBatchLocal = File(stageDir, "tp_persist.sh").apply {
                    writeText(tpBatch, Charsets.UTF_8)
                }
                val tpBatchRemote = "/data/local/tmp/zt_presets/tp_persist.sh"
                if (adb.pushFile(tpBatchLocal, tpBatchRemote, posixMode = 33261).isSuccess) {
                    adb.execShellStreaming("chmod +x $tpBatchRemote && sh $tpBatchRemote") { line ->
                        onLog(line)
                    }
                }
            }
        }

        adb.execShell("rm -rf /data/local/tmp/zt_presets")
        return true
    }

    /**
     * Snapshots original values for every `settings put` and `setprop` command in a preset
     * in a single fast ADB shell dump so one-tap stock restore works reliably without 1,500 roundtrips.
     */
    private suspend fun snapshotBeforePreset(cmdLines: List<String>, onLog: (String) -> Unit) {
        val settingsToCheck = mutableSetOf<Pair<String, String>>()
        val propsToCheck = mutableSetOf<String>()

        for (line in cmdLines) {
            val tokens = line.split(Regex("\\s+"))
            when {
                tokens.size >= 5 && tokens[0] == "settings" && tokens[1] == "put" -> {
                    val ns = tokens[2]
                    if (ns in setOf("global", "system", "secure")) {
                        settingsToCheck.add(ns to tokens[3])
                    }
                }
                tokens.size >= 3 && tokens[0] == "setprop" -> {
                    propsToCheck.add(tokens[1])
                }
            }
        }

        val unbackedSettings = settingsToCheck.filter { (ns, key) -> !backupPrefs.contains("$ns:$key") }
        val unbackedProps = propsToCheck.filter { prop -> !backupPrefs.contains("prop:$prop") }
        if (unbackedSettings.isEmpty() && unbackedProps.isEmpty()) return

        val dump = adb.execShell(
            "settings list global; echo '===SYS==='; settings list system; echo '===SEC==='; settings list secure; echo '===PROP==='; getprop"
        )
        if (!dump.isSuccess) return

        val sections = dump.output.split("===SYS===", "===SEC===", "===PROP===")
        val globalMap = parseSettingsMap(sections.getOrNull(0).orEmpty())
        val systemMap = parseSettingsMap(sections.getOrNull(1).orEmpty())
        val secureMap = parseSettingsMap(sections.getOrNull(2).orEmpty())
        val propMap = parsePropMap(sections.getOrNull(3).orEmpty())

        val editor = backupPrefs.edit()
        for ((ns, key) in unbackedSettings) {
            val map = when (ns) {
                "global" -> globalMap
                "system" -> systemMap
                "secure" -> secureMap
                else -> emptyMap()
            }
            editor.putString("$ns:$key", map[key] ?: "null")
        }
        for (prop in unbackedProps) {
            editor.putString("prop:$prop", propMap[prop] ?: "")
        }
        editor.apply()
        onLog("  Snapshotted ${unbackedSettings.size} settings & ${unbackedProps.size} props for stock restore.")
    }

    private fun parseSettingsMap(raw: String): Map<String, String> {
        val map = HashMap<String, String>()
        for (line in raw.lineSequence()) {
            val idx = line.indexOf('=')
            if (idx > 0) {
                map[line.substring(0, idx).trim()] = line.substring(idx + 1)
            }
        }
        return map
    }

    private fun parsePropMap(raw: String): Map<String, String> {
        val map = HashMap<String, String>()
        val regex = Regex("""^\[([^\]]+)]: \[(.*)]$""")
        for (line in raw.lineSequence()) {
            regex.find(line.trim())?.let { m ->
                map[m.groupValues[1]] = m.groupValues[2]
            }
        }
        return map
    }

    suspend fun restoreAllStockSettings(onLog: (String) -> Unit) {
        if (!adb.checkConnected()) {
            onLog("[ERROR] ADB not connected.")
            return
        }
        val entries = backupPrefs.all
        if (entries.isEmpty()) {
            onLog("[INFO] No backed-up settings found; resetting animation scales & Material UI to stock.")
            adb.execShell("settings put global window_animation_scale 1.0")
            adb.execShell("settings put global transition_animation_scale 1.0")
            adb.execShell("settings put global animator_duration_scale 1.0")
            adb.execShell("settings delete system system_material_blur_enable")
            adb.execShell("settings delete system system_material_stroke_enable")
            return
        }

        onLog("Restoring ${entries.size} snapshotted stock settings & properties ...")
        val batchCmds = StringBuilder()
        var count = 0
        for ((compoundKey, rawVal) in entries) {
            val orig = rawVal?.toString()
            if (compoundKey.startsWith("prop:")) {
                val propName = compoundKey.removePrefix("prop:")
                if (!orig.isNullOrBlank()) {
                    batchCmds.append("setprop ").append(propName).append(" \"").append(orig).append("\"\n")
                    count++
                }
                continue
            }
            val parts = compoundKey.split(":", limit = 2)
            if (parts.size != 2) continue
            val (ns, key) = parts
            if (orig == null || orig == "null" || orig.isBlank()) {
                batchCmds.append("settings delete ").append(ns).append(" ").append(key).append("\n")
            } else {
                batchCmds.append("settings put ").append(ns).append(" ").append(key).append(" ").append(orig).append("\n")
            }
            count++
        }

        if (batchCmds.isNotEmpty()) {
            val stageDir = File(context.cacheDir, "zt_presets").apply { mkdirs() }
            val restoreFile = File(stageDir, "restore_stock.sh").apply {
                writeText("#!/system/bin/sh\n$batchCmds", Charsets.UTF_8)
            }
            adb.execShell("mkdir -p /data/local/tmp/zt_presets")
            val remoteRestore = "/data/local/tmp/zt_presets/restore_stock.sh"
            adb.pushFile(restoreFile, remoteRestore, posixMode = 33261)
            adb.execShell("chmod +x $remoteRestore && sh $remoteRestore >/dev/null 2>&1; rm -rf /data/local/tmp/zt_presets")
        }

        backupPrefs.edit().clear().apply()
        onLog("[DONE] Restored $count stock settings & properties.")
    }
}
