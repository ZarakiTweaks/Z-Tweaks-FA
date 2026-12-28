package com.flagship.animations.engine

import android.content.Context
import android.os.Build
import com.flagship.animations.adb.AdbClientManager
import com.flagship.animations.adb.ShellResult
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class TweakOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val commandCount: Int,
    val presetAssetName: String? = null,
    val settings: List<Triple<String, String, String>> = emptyList(),
    val extraCommands: List<String> = emptyList(),
    val isToggleable: Boolean = true,
    val requiresQualcomm: Boolean = false
)

data class ChipsetInfo(
    val isQualcomm: Boolean,
    val label: String
)

class OptimizationEngine(private val context: Context) {

    private val adb = AdbClientManager.getInstance(context)
    private val backupPrefs = context.getSharedPreferences("stock_settings_backup", Context.MODE_PRIVATE)
    private val profileBackupPrefs = context.getSharedPreferences("ztweaks_profile_backups", Context.MODE_PRIVATE)
    private val keyOwnerPrefs = context.getSharedPreferences("ztweaks_key_owners", Context.MODE_PRIVATE)
    private val debloaterBackupPrefs = context.getSharedPreferences("ztweaks_debloater_backup", Context.MODE_PRIVATE)

    val availableTweaks = listOf(
        TweakOption(
            id = "preset_balanced",
            title = "Optimal Tweak",
            subtitle = "Balanced.sh • 1,496 commands",
            description = "Full scheduler, kernel, thermal, SQLite WAL, audio & network optimization preset.",
            commandCount = 1496,
            presetAssetName = "Balanced.sh",
            isToggleable = true
        ),
        TweakOption(
            id = "preset_qualcomm",
            title = "Processor Optimizer",
            subtitle = "Qualcom_only.sh • 11 commands",
            description = "Snapdragon MDP composition, hardware composer idle tuning & SSR restart level tweaks.",
            commandCount = 11,
            presetAssetName = "Qualcom_only.sh",
            isToggleable = true,
            requiresQualcomm = true
        ),
        TweakOption(
            id = "preset_lite_ps",
            title = "Battery",
            subtitle = "Lite_ps.sh • 85 commands",
            description = "Background app freezer, ADPF power efficiency & partial HWUI rendering optimizations.",
            commandCount = 85,
            presetAssetName = "Lite_ps.sh",
            isToggleable = true
        ),
        TweakOption(
            id = "preset_vulkan",
            title = "Graphics",
            subtitle = "Vulkan.sh • 13 commands",
            description = "Enables skiavkthreaded HWUI & RenderEngine Vulkan backend for smoother 120Hz frame pacing.",
            commandCount = 13,
            presetAssetName = "Vulkan.sh",
            isToggleable = true
        ),
        TweakOption(
            id = "compile_all_apps",
            title = "Compile All System & User Apps",
            subtitle = "Compile.sh • ART + bg-dexopt",
            description = "Runs pm compile -a -f -m <mode> and pm bg-dexopt-job to reduce shader & JIT stutter.",
            commandCount = 2,
            isToggleable = false
        ),
        TweakOption(
            id = "preset_debloater",
            title = "Debloater",
            subtitle = "72 preinstalled packages (5 disable, 67 uninstall)",
            description = "Disable unnecessary preinstalled applications.",
            commandCount = 72,
            presetAssetName = "Debloater.sh",
            isToggleable = true
        )
    )

    companion object {
        private const val MISSING_SENTINEL = "__ZTWEAKS_MISSING__"

        // Safety blocklist: never disable or uninstall these critical Android/Oplus packages
        private val PROTECTED_PACKAGES = setOf(
            "android",
            "com.android.systemui",
            "com.android.settings",
            "com.android.phone",
            "com.android.server.telecom",
            "com.android.providers.settings",
            "com.android.providers.telephony",
            "com.android.providers.contacts",
            "com.android.providers.media",
            "com.android.launcher",
            "com.android.launcher3",
            "com.oplus.launcher",
            "com.google.android.gms",
            "com.google.android.gsf",
            "com.android.vending",
            "com.android.packageinstaller",
            "com.google.android.packageinstaller"
        )

        private val QUALCOMM_TOKENS = listOf(
            "qualcomm", "qti", "snapdragon", "qcom",
            "lahaina", "taro", "kalama", "pineapple", "cliffs", "sun", "crow",
            "kona", "lito", "bengal", "atoll", "sm", "sdm", "msm", "apq", "holi", "blair", "khaje", "ravelin", "parrot"
        )

        fun detectLocalChipset(): ChipsetInfo {
            val parts = listOfNotNull(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MANUFACTURER else null,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else null,
                Build.HARDWARE,
                Build.BOARD
            ).filter { it.isNotBlank() && !it.equals("unknown", ignoreCase = true) }

            val combined = parts.joinToString(" ").lowercase()
            val isQcom = matchesQualcomm(combined)
            val label = parts.distinct().joinToString(" · ").ifBlank { "Unknown SoC" }
            return ChipsetInfo(isQualcomm = isQcom, label = label)
        }

        private fun matchesQualcomm(raw: String): Boolean {
            val low = raw.lowercase()
            if (listOf("qualcomm", "qti", "snapdragon", "qcom").any { it in low }) return true
            if (listOf("mediatek", "mt6", "mt8", "dimensity", "helio", "exynos", "tensor", "kirin", "unisoc", "spreadtrum").any { it in low }) {
                return false
            }
            val tokens = low.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
            return tokens.any { tok ->
                tok in setOf("lahaina", "taro", "kalama", "pineapple", "cliffs", "kona", "lito", "bengal", "atoll", "holi", "blair", "khaje", "ravelin", "parrot", "crow") ||
                    tok.startsWith("sm") && tok.length >= 4 && tok[2].isDigit() ||
                    tok.startsWith("sdm") && tok.length >= 5 && tok[3].isDigit() ||
                    tok.startsWith("msm") && tok.length >= 5 && tok[3].isDigit() ||
                    tok.startsWith("apq") && tok.length >= 5 && tok[3].isDigit()
            }
        }
    }

    suspend fun detectChipsetWithShell(): ChipsetInfo {
        if (!adb.checkConnected()) return detectLocalChipset()
        val res = adb.execShell(
            "echo \"$(getprop ro.soc.manufacturer)|$(getprop ro.soc.model)|$(getprop ro.hardware)|$(getprop ro.board.platform)|$(getprop ro.product.board)\""
        )
        if (!res.isSuccess || res.output.isBlank()) return detectLocalChipset()

        val rawParts = res.output.trim().split('|')
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals("unknown", ignoreCase = true) }
        val combined = rawParts.joinToString(" ")
        val isQcom = matchesQualcomm(combined) || detectLocalChipset().isQualcomm
        val label = rawParts.distinct().joinToString(" · ").ifBlank { detectLocalChipset().label }
        return ChipsetInfo(isQualcomm = isQcom, label = label)
    }

    fun getDebloaterBackupSummary(): String {
        val raw = debloaterBackupPrefs.getString("last_result_summary", "") ?: ""
        return raw
    }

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

    suspend fun compileAllSystemApps(
        mode: String,
        onProgress: (String) -> Unit = {},
        onLog: (String) -> Unit
    ): Boolean {
        if (!adb.checkConnected()) {
            onLog("[ERROR] Not connected. Connect via Root, Shizuku, or ADB first.")
            return false
        }
        val safeMode = when (mode) {
            "everything", "speed-profile", "speed" -> mode
            else -> "everything"
        }
        onLog("> pm compile -a -f -m $safeMode")
        onProgress("Running pm compile -a -f -m $safeMode...")
        var pkgCount = 0
        val compileRes = adb.execShellStreaming("pm compile -a -f -m $safeMode 2>&1") { line ->
            pkgCount++
            if (pkgCount <= 10 || pkgCount % 8 == 0 || line.contains("Failure", ignoreCase = true) || line.contains("Error", ignoreCase = true)) {
                onLog("  [$pkgCount] $line")
                onProgress("Compiling ($pkgCount lines): ${line.take(48)}")
            }
        }
        onLog("Package compilation finished ($pkgCount lines, exit ${compileRes.exitCode}).")

        onLog("> pm bg-dexopt-job")
        onProgress("Running pm bg-dexopt-job...")
        val dexRes = adb.execShellStreaming("pm bg-dexopt-job 2>&1") { line ->
            onLog("  $line")
        }
        val ok = compileRes.isSuccess && dexRes.isSuccess
        onLog(
            if (ok) "[OK] All system & user apps compiled and optimized ($safeMode)."
            else "[WARN] Compilation finished (compile exit=${compileRes.exitCode}, dexopt exit=${dexRes.exitCode})."
        )
        return ok
    }

    suspend fun restartSystemUi(onLog: (String) -> Unit): Boolean {
        if (!adb.checkConnected()) {
            onLog("[ERROR] Not connected. Connect via Root, Shizuku, or ADB first.")
            return false
        }
        onLog("> am crash com.android.systemui")
        val res = adb.execShell("am crash com.android.systemui")
        if (res.isSuccess) {
            onLog("[OK] System UI restart triggered.")
            return true
        }
        val fallback = adb.execShell("pkill -f com.android.systemui")
        onLog(if (fallback.isSuccess) "[OK] System UI restarted." else "[ERROR] Failed to restart System UI: ${res.output}")
        return fallback.isSuccess
    }

    suspend fun rebootDevice(onLog: (String) -> Unit): Boolean {
        if (!adb.checkConnected()) {
            onLog("[ERROR] Not connected. Connect via Root, Shizuku, or ADB first.")
            return false
        }
        onLog("> reboot")
        val res = adb.execShell("reboot")
        if (!res.isSuccess) {
            onLog("[ERROR] Reboot failed: ${res.output}")
        }
        return res.isSuccess
    }

    suspend fun applyTweak(
        tweak: TweakOption,
        compileMode: String = "everything",
        tpActive: Boolean = false,
        activeProfileIds: Set<String> = emptySet(),
        onProgress: (String) -> Unit = {},
        onLog: (String) -> Unit
    ): Boolean {
        if (!adb.checkConnected()) {
            onLog("[ERROR] Not connected. Connect via Root, Shizuku, or ADB first.")
            return false
        }

        if (tweak.requiresQualcomm) {
            val soc = detectChipsetWithShell()
            if (!soc.isQualcomm) {
                onLog("[BLOCKED] Processor Optimizer requires a Qualcomm chipset (detected: ${soc.label}).")
                return false
            }
        }

        if (tweak.id == "compile_all_apps") {
            return compileAllSystemApps(compileMode, onProgress, onLog)
        }

        if (tweak.id == "preset_debloater") {
            return applyDebloaterPreset(onLog)
        }

        if (tweak.presetAssetName != null) {
            return applyPresetScript(tweak.id, tweak.title, tweak.presetAssetName, tpActive, activeProfileIds, onLog)
        }

        return false
    }

    suspend fun disableProfile(
        tweak: TweakOption,
        activeProfileIds: Set<String>,
        onLog: (String) -> Unit
    ): Boolean {
        if (!adb.checkConnected()) {
            onLog("[ERROR] Not connected. Connect via Root, Shizuku, or ADB first.")
            return false
        }

        if (tweak.id == "preset_debloater") {
            return restoreDebloaterPreset(onLog)
        }

        val rawBackup = profileBackupPrefs.getString(tweak.id, null)
        if (rawBackup.isNullOrBlank()) {
            onLog("[INFO] No saved backup found for ${tweak.title}. Marking OFF without altering unrelated settings.")
            removeProfileOwnership(tweak.id)
            return true
        }

        val backupJson = runCatching { JSONObject(rawBackup) }.getOrNull()
        if (backupJson == null) {
            onLog("[ERROR] Corrupted backup data for ${tweak.title}.")
            return false
        }

        val otherActive = activeProfileIds - tweak.id
        val restoreLines = StringBuilder()
        var restoredCount = 0
        var preservedSharedCount = 0

        val keysIter = backupJson.keys()
        while (keysIter.hasNext()) {
            val compoundKey = keysIter.next()
            val owners = getKeyOwners(compoundKey)
            val stillOwnedByOther = owners.any { it in otherActive }
            if (stillOwnedByOther) {
                preservedSharedCount++
                continue
            }
            val orig = backupJson.optString(compoundKey, MISSING_SENTINEL)
            when {
                compoundKey.startsWith("prop:") -> {
                    val prop = compoundKey.removePrefix("prop:")
                    if (orig == MISSING_SENTINEL || orig.isEmpty()) {
                        // Reset / clear property that did not originally exist
                        restoreLines.append("setprop ").append(prop).append(" ''\n")
                    } else {
                        restoreLines.append("setprop ").append(prop).append(" ").append(shellSingleQuote(orig)).append("\n")
                    }
                    restoredCount++
                }
                compoundKey.startsWith("settings:") -> {
                    val parts = compoundKey.split(":", limit = 3)
                    if (parts.size == 3) {
                        val ns = parts[1]
                        val key = parts[2]
                        if (orig == MISSING_SENTINEL || orig == "null") {
                            restoreLines.append("settings delete ").append(ns).append(" ").append(key).append("\n")
                        } else {
                            restoreLines.append("settings put ").append(ns).append(" ").append(key).append(" ").append(shellSingleQuote(orig)).append("\n")
                        }
                        restoredCount++
                    }
                }
            }
        }

        if (restoreLines.isNotEmpty()) {
            val ok = runBatchShellScript("restore_${tweak.id}.sh", restoreLines.toString())
            if (!ok) {
                onLog("[ERROR] Failed to execute restore script for ${tweak.title}.")
                return false
            }
        }

        removeProfileOwnership(tweak.id)
        profileBackupPrefs.edit().remove(tweak.id).apply()
        onLog("[OK] ${tweak.title} disabled: restored $restoredCount keys" + if (preservedSharedCount > 0) " ($preservedSharedCount shared keys kept for active profiles)." else ".")
        return true
    }

    private suspend fun runBatchShellScript(filename: String, body: String): Boolean {
        val stageDir = File(context.cacheDir, "zt_presets").apply { mkdirs() }
        val localFile = File(stageDir, filename).apply {
            writeText("#!/system/bin/sh\n$body", Charsets.UTF_8)
        }
        adb.execShell("mkdir -p /data/local/tmp/zt_presets")
        val remotePath = "/data/local/tmp/zt_presets/$filename"
        val pushRes = adb.pushFile(localFile, remotePath, posixMode = 33261)
        if (!pushRes.isSuccess) return false
        val execRes = adb.execShell("chmod +x $remotePath && sh $remotePath >/dev/null 2>&1; code=\$?; rm -rf /data/local/tmp/zt_presets; exit \$code")
        return execRes.isSuccess
    }

    private fun shellSingleQuote(value: String): String =
        "'" + value.replace("'", "'\\''") + "'"

    private fun getKeyOwners(compoundKey: String): MutableSet<String> {
        val raw = keyOwnerPrefs.getString(compoundKey, null) ?: return mutableSetOf()
        return raw.split(',').filter { it.isNotBlank() }.toMutableSet()
    }

    private fun recordProfileOwnership(profileId: String, keys: Collection<String>) {
        val editor = keyOwnerPrefs.edit()
        for (key in keys) {
            val owners = getKeyOwners(key)
            owners.add(profileId)
            editor.putString(key, owners.joinToString(","))
        }
        editor.apply()
    }

    private fun removeProfileOwnership(profileId: String) {
        val editor = keyOwnerPrefs.edit()
        for ((key, value) in keyOwnerPrefs.all) {
            val owners = value?.toString()?.split(',')?.filter { it.isNotBlank() && it != profileId }.orEmpty()
            if (owners.isEmpty()) {
                editor.remove(key)
            } else {
                editor.putString(key, owners.joinToString(","))
            }
        }
        editor.apply()
    }

    private fun extractManagedKeys(cmdLines: List<String>): Pair<List<Pair<String, String>>, List<String>> {
        val settingsKeys = linkedSetOf<Pair<String, String>>()
        val propKeys = linkedSetOf<String>()
        for (line in cmdLines) {
            val tokens = line.split(Regex("\\s+"))
            when {
                tokens.size >= 5 && tokens[0] == "settings" && tokens[1] == "put" -> {
                    val ns = tokens[2]
                    if (ns in setOf("global", "system", "secure")) {
                        settingsKeys.add(ns to tokens[3])
                    }
                }
                tokens.size >= 3 && tokens[0] == "setprop" -> {
                    propKeys.add(tokens[1])
                }
            }
        }
        return settingsKeys.toList() to propKeys.toList()
    }

    private fun getProfileAssetForId(profileId: String): String? =
        availableTweaks.firstOrNull { it.id == profileId }?.presetAssetName

    /**
     * Checks whether enabling [tweak] conflicts with any currently active profile.
     * Returns a list of active profile titles that share keys with [tweak].
     */
    fun findConflictingActiveProfiles(tweak: TweakOption, activeProfileIds: Set<String>): List<String> {
        val asset = tweak.presetAssetName ?: return emptyList()
        if (tweak.id == "preset_debloater") return emptyList()
        val raw = runCatching {
            context.assets.open("presets/$asset").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyList()
        val cmdLines = raw.replace("\r\n", "\n").lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
        val (sKeys, pKeys) = extractManagedKeys(cmdLines)
        val newCompoundKeys = buildSet {
            sKeys.forEach { (ns, k) -> add("settings:$ns:$k") }
            pKeys.forEach { p -> add("prop:$p") }
        }
        val conflicts = mutableSetOf<String>()
        for (otherId in activeProfileIds) {
            if (otherId == tweak.id || otherId == "preset_debloater" || otherId == "compile_all_apps") continue
            val otherAsset = getProfileAssetForId(otherId) ?: continue
            val otherRaw = runCatching {
                context.assets.open("presets/$otherAsset").bufferedReader().use { it.readText() }
            }.getOrNull() ?: continue
            val otherCmds = otherRaw.replace("\r\n", "\n").lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
            val (osKeys, opKeys) = extractManagedKeys(otherCmds)
            val hasOverlap = osKeys.any { (ns, k) -> "settings:$ns:$k" in newCompoundKeys } ||
                opKeys.any { p -> "prop:$p" in newCompoundKeys }
            if (hasOverlap) {
                availableTweaks.firstOrNull { it.id == otherId }?.title?.let { conflicts.add(it) }
            }
        }
        return conflicts.toList()
    }

    private suspend fun applyPresetScript(
        profileId: String,
        label: String,
        presetFilename: String,
        tpActive: Boolean,
        activeProfileIds: Set<String>,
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

        val (settingsKeys, propKeys) = extractManagedKeys(cmdLines)
        val compoundKeys = buildList {
            settingsKeys.forEach { (ns, k) -> add("settings:$ns:$k") }
            propKeys.forEach { p -> add("prop:$p") }
        }

        // Snapshot original values before writing (only once if not already backed up)
        if (!profileBackupPrefs.contains(profileId)) {
            val snapshotOk = snapshotProfileBackup(profileId, settingsKeys, propKeys, onLog)
            if (!snapshotOk) {
                onLog("[ERROR] Could not snapshot original settings for $label. Aborting safely.")
                return false
            }
        }

        onLog("--- Applying $label (${cmdLines.size} commands) ---")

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
        adb.execShell("rm -rf /data/local/tmp/zt_presets")

        if (!execRes.isSuccess) {
            onLog("[ERROR] $label failed (exit ${execRes.exitCode}). Rolling back partial changes...")
            disableProfile(
                tweak = availableTweaks.first { it.id == profileId },
                activeProfileIds = activeProfileIds,
                onLog = onLog
            )
            return false
        }

        recordProfileOwnership(profileId, compoundKeys)
        onLog("[OK] $label: Executed ${cmdLines.size} commands successfully.")
        return true
    }

    private suspend fun snapshotProfileBackup(
        profileId: String,
        settingsKeys: List<Pair<String, String>>,
        propKeys: List<String>,
        onLog: (String) -> Unit
    ): Boolean {
        if (settingsKeys.isEmpty() && propKeys.isEmpty()) return true
        val dump = adb.execShell(
            "settings list global; echo '===SYS==='; settings list system; echo '===SEC==='; settings list secure; echo '===PROP==='; getprop"
        )
        if (!dump.isSuccess) return false

        val sections = dump.output.split("===SYS===", "===SEC===", "===PROP===")
        val globalMap = parseSettingsMap(sections.getOrNull(0).orEmpty())
        val systemMap = parseSettingsMap(sections.getOrNull(1).orEmpty())
        val secureMap = parseSettingsMap(sections.getOrNull(2).orEmpty())
        val propMap = parsePropMap(sections.getOrNull(3).orEmpty())

        val json = JSONObject()
        val legacyEditor = backupPrefs.edit()
        for ((ns, key) in settingsKeys) {
            val map = when (ns) {
                "global" -> globalMap
                "system" -> systemMap
                "secure" -> secureMap
                else -> emptyMap()
            }
            val exists = map.containsKey(key)
            val value = if (exists) map[key].orEmpty() else MISSING_SENTINEL
            json.put("settings:$ns:$key", value)
            if (!backupPrefs.contains("$ns:$key")) {
                legacyEditor.putString("$ns:$key", if (exists) value else "null")
            }
        }
        for (prop in propKeys) {
            val exists = propMap.containsKey(prop)
            val value = if (exists) propMap[prop].orEmpty() else MISSING_SENTINEL
            json.put("prop:$prop", value)
            if (!backupPrefs.contains("prop:$prop")) {
                legacyEditor.putString("prop:$prop", if (exists) value else "")
            }
        }
        legacyEditor.apply()
        profileBackupPrefs.edit().putString(profileId, json.toString()).apply()
        onLog("  Backed up ${settingsKeys.size} settings & ${propKeys.size} props (with existence flags).")
        return true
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

        // Snapshot exact original package states before modifying anything
        val enabledSet = adb.execShell("pm list packages -e --user 0").output.lineSequence()
            .map { it.removePrefix("package:").trim() }.filter { it.isNotEmpty() }.toSet()
        val disabledSet = adb.execShell("pm list packages -d --user 0").output.lineSequence()
            .map { it.removePrefix("package:").trim() }.filter { it.isNotEmpty() }.toSet()
        val allUser0Set = adb.execShell("pm list packages --user 0").output.lineSequence()
            .map { it.removePrefix("package:").trim() }.filter { it.isNotEmpty() }.toSet()

        val stateBackup = JSONArray()
        var okCount = 0
        var skipCount = 0
        var failCount = 0

        onLog("--- Applying Debloater (${cmdLines.size} packages) ---")
        for ((idx, cmd) in cmdLines.withIndex()) {
            val isDisable = cmd.startsWith("pm disable-user --user 0 ")
            val isUninstall = cmd.startsWith("pm uninstall --user 0 ")
            val pkg = when {
                isDisable -> cmd.removePrefix("pm disable-user --user 0 ").trim()
                isUninstall -> cmd.removePrefix("pm uninstall --user 0 ").trim()
                else -> continue
            }

            if (pkg.isEmpty() || pkg in PROTECTED_PACKAGES) {
                skipCount++
                continue
            }

            val origState = when {
                pkg in enabledSet -> "ENABLED"
                pkg in disabledSet -> "DISABLED"
                pkg in allUser0Set -> "DISABLED"
                else -> "ABSENT"
            }

            val entry = JSONObject().apply {
                put("pkg", pkg)
                put("action", if (isDisable) "DISABLE" else "UNINSTALL")
                put("orig", origState)
            }
            stateBackup.put(entry)

            if (origState == "ABSENT") {
                skipCount++
                continue
            }

            val res = adb.execShell("$cmd 2>&1")
            val out = res.output.trim()
            val ok = out.contains("Success", ignoreCase = true) ||
                out.contains("new state: disabled-user", ignoreCase = true)
            if (ok) {
                okCount++
                onLog("  [OK ${idx + 1}/${cmdLines.size}] $pkg")
            } else {
                failCount++
                onLog("  [FAIL ${idx + 1}/${cmdLines.size}] $pkg -> ${out.ifBlank { "no output" }}")
            }
        }

        debloaterBackupPrefs.edit()
            .putString("package_states", stateBackup.toString())
            .putString("last_result_summary", "$okCount applied · $skipCount skipped · $failCount failed")
            .apply()

        onLog("[DONE] Debloater: $okCount applied, $skipCount skipped, $failCount failed.")
        return okCount > 0 || (failCount == 0 && skipCount == cmdLines.size)
    }

    private suspend fun restoreDebloaterPreset(onLog: (String) -> Unit): Boolean {
        val savedJson = debloaterBackupPrefs.getString("package_states", null)
        val entries = mutableListOf<Triple<String, String, String>>()
        if (!savedJson.isNullOrBlank()) {
            val arr = runCatching { JSONArray(savedJson) }.getOrNull()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val pkg = obj.optString("pkg")
                    val action = obj.optString("action")
                    val orig = obj.optString("orig")
                    if (pkg.isNotBlank()) entries.add(Triple(pkg, action, orig))
                }
            }
        }

        if (entries.isEmpty()) {
            onLog("[INFO] No saved Debloater backup found; falling back to script list safely.")
            val rawScript = runCatching {
                context.assets.open("presets/Debloater.sh").bufferedReader().use { it.readText() }
            }.getOrNull() ?: return false
            rawScript.replace("\r\n", "\n").lines().map { it.trim() }.forEach { line ->
                when {
                    line.startsWith("pm disable-user --user 0 ") -> {
                        entries.add(Triple(line.removePrefix("pm disable-user --user 0 ").trim(), "DISABLE", "ENABLED"))
                    }
                    line.startsWith("pm uninstall --user 0 ") -> {
                        entries.add(Triple(line.removePrefix("pm uninstall --user 0 ").trim(), "UNINSTALL", "ENABLED"))
                    }
                }
            }
        }

        onLog("--- Restoring Debloated Packages (${entries.size} checked) ---")
        var restoredCount = 0
        var preservedCount = 0
        var failCount = 0

        for ((pkg, action, origState) in entries) {
            // Preserve packages that were originally absent or already disabled
            if (origState != "ENABLED") {
                preservedCount++
                continue
            }
            val cmd = if (action == "DISABLE") {
                "pm enable --user 0 $pkg"
            } else {
                "cmd package install-existing --user 0 $pkg"
            }
            val res = adb.execShell("$cmd 2>&1")
            val out = res.output.trim()
            val ok = out.contains("new state: enabled", ignoreCase = true) ||
                out.contains("installed for user", ignoreCase = true) ||
                out.contains("Success", ignoreCase = true)
            if (ok) {
                if (action == "UNINSTALL") {
                    adb.execShell("pm enable --user 0 $pkg >/dev/null 2>&1")
                }
                restoredCount++
                onLog("  [RESTORED] $pkg")
            } else {
                failCount++
                onLog("  [FAIL] $pkg -> ${out.ifBlank { "no output" }}")
            }
        }

        debloaterBackupPrefs.edit()
            .remove("package_states")
            .putString("last_result_summary", "Restored $restoredCount · preserved $preservedCount · $failCount failed")
            .apply()

        onLog("[DONE] Debloater restore: $restoredCount restored, $preservedCount preserved, $failCount failed.")
        return failCount == 0 || restoredCount > 0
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
            onLog("[ERROR] Not connected.")
            return
        }
        val entries = backupPrefs.all
        if (entries.isEmpty()) {
            onLog("[INFO] No backed-up settings found.")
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
                    batchCmds.append("setprop ").append(propName).append(" ").append(shellSingleQuote(orig)).append("\n")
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
                batchCmds.append("settings put ").append(ns).append(" ").append(key).append(" ").append(shellSingleQuote(orig)).append("\n")
            }
            count++
        }
        if (batchCmds.isNotEmpty()) {
            runBatchShellScript("restore_stock.sh", batchCmds.toString())
        }
        backupPrefs.edit().clear().apply()
        profileBackupPrefs.edit().clear().apply()
        keyOwnerPrefs.edit().clear().apply()
        onLog("[DONE] Restored $count stock settings & properties.")
    }
}
