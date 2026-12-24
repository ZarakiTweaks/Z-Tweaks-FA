package com.flagship.animations.engine

import android.content.Context
import android.util.Base64
import android.util.Xml
import com.flagship.animations.adb.AdbClientManager
import com.flagship.animations.adb.ShellResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.FileOutputStream
import java.io.StringReader

data class AssetStatus(
    val apkPresent: Boolean,
    val apkIsPlaceholder: Boolean,
    val tpShPresent: Boolean,
    val tpStartShPresent: Boolean
)

data class DeviceSecurityInfo(
    val model: String,
    val rawVersion: String,
    val majorVersion: Int?,
    val androidVersion: String,
    val securityPatch: String,
    val patchRestricted: Boolean
)

enum class TpPipelineStep(val index: Int, val label: String) {
    PUSH_TP_SH(0, "Push tp.sh"),
    PUSH_TP_START_SH(1, "Push tp-start.sh"),
    PUSH_APK(2, "Push APK"),
    INSTALL_APK(3, "Install Package"),
    LAUNCH_DAEMON(4, "Launch Background Service")
}

enum class StepState {
    IDLE,
    RUNNING,
    DONE,
    FAILED
}

class TransitionPlayerSetup(private val context: Context) {

    private val adb = AdbClientManager.getInstance(context)
    private val backupPrefs = context.getSharedPreferences("stock_settings_backup", Context.MODE_PRIVATE)

    companion object {
        const val ASSET_DIR = "transition_player"
        const val FILE_APK = "TransitionPlayer.apk"
        const val FILE_TP_SH = "tp.sh"
        const val FILE_TP_START_SH = "tp-start.sh"
        const val TP_PACKAGE_NAME = "top.canyie.transitionplayer"

        const val REMOTE_DIR = "/data/local/tmp"
        const val REMOTE_APK = "$REMOTE_DIR/$FILE_APK"
        const val REMOTE_TP_SH = "$REMOTE_DIR/$FILE_TP_SH"
        const val REMOTE_TP_START_SH = "$REMOTE_DIR/$FILE_TP_START_SH"

        private const val PLACEHOLDER_MARKER = "PLACEHOLDER_REPLACE_WITH_REAL_TRANSITION_PLAYER_APK"

        /**
         * Parse ro.build.version.security_patch (e.g. '2026-06-01' or '2026-06-05').
         * Returns true if patch date >= June 1, 2026 (matches main.py).
         */
        fun isSecurityPatchJune2026OrNewer(patchStr: String): Boolean {
            if (patchStr.isBlank()) return false
            val m = Regex("""(\d{4})[-/.](\d{1,2})(?:[-/.](\d{1,2}))?""").find(patchStr.trim())
                ?: return false
            val year = m.groupValues[1].toIntOrNull() ?: return false
            val month = m.groupValues[2].toIntOrNull() ?: return false
            val day = m.groupValues[3].toIntOrNull() ?: 1
            if (year > 2026) return true
            if (year < 2026) return false
            if (month > 6) return true
            if (month < 6) return false
            return day >= 1
        }
    }

    fun inspectBundledAssets(): AssetStatus {
        val assetList = runCatching { context.assets.list(ASSET_DIR)?.toSet() ?: emptySet() }
            .getOrDefault(emptySet())

        val apkExists = FILE_APK in assetList
        val isPlaceholder = if (apkExists) {
            runCatching {
                context.assets.open("$ASSET_DIR/$FILE_APK").bufferedReader().use { reader ->
                    val head = CharArray(PLACEHOLDER_MARKER.length)
                    val count = reader.read(head)
                    count > 0 && String(head, 0, count).startsWith(PLACEHOLDER_MARKER)
                }
            }.getOrDefault(false)
        } else {
            false
        }

        return AssetStatus(
            apkPresent = apkExists,
            apkIsPlaceholder = isPlaceholder,
            tpShPresent = FILE_TP_SH in assetList,
            tpStartShPresent = FILE_TP_START_SH in assetList
        )
    }

    suspend fun detectOxygenOsInfo(): DeviceSecurityInfo {
        suspend fun prop(name: String): String =
            adb.execShell("getprop $name").output.trim()

        val model = prop("ro.product.marketname").ifBlank {
            prop("ro.vendor.oplus.market.name").ifBlank {
                prop("ro.product.model").ifBlank { "Unknown Device" }
            }
        }
        val oplusRom = prop("ro.build.version.oplusrom")
        val romVer = prop("ro.rom.version")
        val displayId = prop("ro.build.display.id")
        val androidVer = prop("ro.build.version.release")
        val securityPatch = prop("ro.build.version.security_patch").ifBlank {
            prop("ro.vendor.build.security_patch")
        }

        val rawVersion = oplusRom.ifBlank { romVer.ifBlank { displayId.ifBlank { "Unknown" } } }
        val majorMatch = Regex("""(\d+)(?:\.\d+)+""").find(rawVersion)
        val majorVersion = majorMatch?.groupValues?.get(1)?.toIntOrNull()
        val restricted = isSecurityPatchJune2026OrNewer(securityPatch)

        return DeviceSecurityInfo(
            model = model,
            rawVersion = rawVersion,
            majorVersion = majorVersion,
            androidVersion = androidVer,
            securityPatch = securityPatch,
            patchRestricted = restricted
        )
    }

    suspend fun isTpInstalled(): Boolean {
        val out = adb.execShell("pm path $TP_PACKAGE_NAME").output.trim()
        return out.startsWith("package:")
    }

    suspend fun isTpActive(): Boolean {
        val status = adb.execShell("sh $REMOTE_TP_SH status").output.trim()
        return status.contains("ok: active", ignoreCase = true)
    }

    /**
     * Full 3-file TransitionPlayer setup pipeline (1-to-1 with Z-Tweaks main.py):
     * 1. Push tp.sh to /data/local/tmp/
     * 2. Push tp-start.sh to /data/local/tmp/ & chmod 755
     * 3. Push TransitionPlayer.apk to /data/local/tmp/
     * 4. Install TransitionPlayer.apk (handling UPDATE_INCOMPATIBLE)
     * 5. Stop prior session, launch tp-start.sh, trigger launcher activation,
     *    set persist.sys.oplus.anim_level=1, restart Launcher/SystemUI, enable Material UI blur & stroke.
     */
    private suspend fun execBounded(command: String, timeoutMs: Long = 15_000L): ShellResult =
        withTimeoutOrNull(timeoutMs) { adb.execShell(command) }
            ?: ShellResult(-2, "Command timed out after ${timeoutMs}ms: $command")

    private suspend fun pushApkSafely(localApk: File, onLog: (String) -> Unit): Boolean {
        val expectedSize = localApk.length()
        val pushRes = withTimeoutOrNull(20_000L) {
            adb.pushFile(localApk, REMOTE_APK, posixMode = 33188)
        }
        if (pushRes?.isSuccess == true && verifyRemoteSize(expectedSize)) {
            onLog("[OK] TransitionPlayer.apk staged ($expectedSize bytes).")
            return true
        }

        // Chunked Base64 fallback (<= 1,536 bytes per chunk, no per-chunk UI log spam)
        onLog("Staging TransitionPlayer.apk via chunked Base64 (${expectedSize / 1024} KB)...")
        execBounded("rm -f $REMOTE_APK $REMOTE_APK.b64", 5_000L)
        val b64 = Base64.encodeToString(localApk.readBytes(), Base64.NO_WRAP)
        val chunkSize = 1536
        var offset = 0
        while (offset < b64.length) {
            val end = minOf(offset + chunkSize, b64.length)
            val chunk = b64.substring(offset, end)
            val res = execBounded("printf '%s' '$chunk' >> $REMOTE_APK.b64", 8_000L)
            if (!res.isSuccess) {
                onLog("[FAIL] Chunk write failed at offset $offset: ${res.output}")
                execBounded("rm -f $REMOTE_APK.b64", 5_000L)
                return false
            }
            offset = end
        }
        val decodeRes = execBounded(
            "base64 -d $REMOTE_APK.b64 > $REMOTE_APK && rm -f $REMOTE_APK.b64 && chmod 644 $REMOTE_APK",
            10_000L
        )
        if (!decodeRes.isSuccess || !verifyRemoteSize(expectedSize)) {
            onLog("[FAIL] Staged APK size verification failed.")
            return false
        }
        onLog("[OK] TransitionPlayer.apk staged & verified ($expectedSize bytes).")
        return true
    }

    private suspend fun verifyRemoteSize(expectedSize: Long): Boolean {
        val out = execBounded(
            "stat -c%s $REMOTE_APK 2>/dev/null || wc -c < $REMOTE_APK",
            5_000L
        ).output.trim()
        return out.toLongOrNull() == expectedSize
    }

    private suspend fun verifyDaemonPid(): String {
        val pgrep = execBounded("pgrep -f top.canyie.transitionplayer", 5_000L).output.trim()
        if (pgrep.isNotBlank()) return pgrep.lines().first().trim()
        val ps = execBounded("ps -A | grep app_process | grep -v grep", 5_000L).output.trim()
        return ps.lines().firstOrNull()?.trim().orEmpty()
    }

    suspend fun installAndStart(
        onLog: (String) -> Unit,
        onStepUpdate: (TpPipelineStep, StepState) -> Unit = { _, _ -> }
    ): Boolean = withContext(Dispatchers.IO) {
        if (!adb.ensureConnected()) {
            onLog("[ERROR] Connect Wireless Debugging, Shizuku, or USB Debugging first.")
            return@withContext false
        }

        val status = inspectBundledAssets()
        if (!status.apkPresent || !status.tpShPresent || !status.tpStartShPresent) {
            onLog("[ERROR] Missing one or more setup files in assets/$ASSET_DIR/")
            return@withContext false
        }

        val info = detectOxygenOsInfo()
        onLog("Detected: ${info.model} | OS: ${info.rawVersion} | Android ${info.androidVersion} | Patch: ${info.securityPatch.ifBlank { "Unknown" }}")
        if (info.patchRestricted) {
            onLog("[SECURITY PATCH CHECK] Security patch (${info.securityPatch}) is June 2026 or newer.")
            onLog("[RESTRICTED] Transition Player setup, APK install, and tp.sh/tp-start.sh push are blocked.")
            return@withContext false
        }

        val stageDir = File(context.cacheDir, "tp_stage").apply { mkdirs() }
        val localApk = extractAsset("$ASSET_DIR/$FILE_APK", File(stageDir, FILE_APK))
        val localTpSh = extractNormalizedScript("$ASSET_DIR/$FILE_TP_SH", File(stageDir, FILE_TP_SH))
        val localTpStartSh = extractNormalizedScript("$ASSET_DIR/$FILE_TP_START_SH", File(stageDir, FILE_TP_START_SH))

        // Step 1: Push tp.sh
        onStepUpdate(TpPipelineStep.PUSH_TP_SH, StepState.RUNNING)
        onLog("Staging transition scripts...")
        val pushTp = withTimeoutOrNull(10_000L) { adb.pushFile(localTpSh, REMOTE_TP_SH, posixMode = 33261) }
        if (pushTp == null || !pushTp.isSuccess) {
            onStepUpdate(TpPipelineStep.PUSH_TP_SH, StepState.FAILED)
            onLog("[FAIL] ${pushTp?.output ?: "Timed out pushing tp.sh"}")
            return@withContext false
        }
        onStepUpdate(TpPipelineStep.PUSH_TP_SH, StepState.DONE)
        onLog("[OK] ${pushTp.output}")

        // Step 2: Push tp-start.sh
        onStepUpdate(TpPipelineStep.PUSH_TP_START_SH, StepState.RUNNING)
        val pushStart = withTimeoutOrNull(10_000L) { adb.pushFile(localTpStartSh, REMOTE_TP_START_SH, posixMode = 33261) }
        if (pushStart == null || !pushStart.isSuccess) {
            onStepUpdate(TpPipelineStep.PUSH_TP_START_SH, StepState.FAILED)
            onLog("[FAIL] ${pushStart?.output ?: "Timed out pushing tp-start.sh"}")
            return@withContext false
        }
        execBounded("sed -i 's/\\r$//' $REMOTE_TP_SH $REMOTE_TP_START_SH && chmod 755 $REMOTE_TP_SH $REMOTE_TP_START_SH", 8_000L)
        onStepUpdate(TpPipelineStep.PUSH_TP_START_SH, StepState.DONE)
        onLog("[OK] ${pushStart.output}")

        // Step 3: Push & verify TransitionPlayer.apk
        if (status.apkIsPlaceholder) {
            onStepUpdate(TpPipelineStep.PUSH_APK, StepState.FAILED)
            onLog("[WARN] $FILE_APK is a placeholder. Replace with real APK.")
            return@withContext false
        }
        onStepUpdate(TpPipelineStep.PUSH_APK, StepState.RUNNING)
        onLog("Deploying TransitionPlayer.apk (${localApk.length() / 1024} KB)...")
        if (!pushApkSafely(localApk, onLog)) {
            onStepUpdate(TpPipelineStep.PUSH_APK, StepState.FAILED)
            return@withContext false
        }
        onStepUpdate(TpPipelineStep.PUSH_APK, StepState.DONE)

        // Step 4: Install TransitionPlayer.apk (handling signature mismatch like main.py)
        onStepUpdate(TpPipelineStep.INSTALL_APK, StepState.RUNNING)
        onLog("Installing TransitionPlayer.apk...")
        var installRes = execBounded("pm install -r -g $REMOTE_APK", 25_000L)
        if ((!installRes.isSuccess || !installRes.output.contains("Success", ignoreCase = true)) &&
            (installRes.output.contains("INSTALL_FAILED_UPDATE_INCOMPATIBLE", ignoreCase = true) || isTpInstalled())
        ) {
            onLog("Updating Transition Player signature — uninstalling previous build first...")
            execBounded("pm uninstall $TP_PACKAGE_NAME", 15_000L)
            installRes = execBounded("pm install -g $REMOTE_APK", 25_000L)
        }
        if (!isTpInstalled()) {
            onStepUpdate(TpPipelineStep.INSTALL_APK, StepState.FAILED)
            onLog("[FAIL] Failed to install $TP_PACKAGE_NAME: ${installRes.output}")
            return@withContext false
        }
        onStepUpdate(TpPipelineStep.INSTALL_APK, StepState.DONE)
        onLog("[OK] TransitionPlayer ($TP_PACKAGE_NAME) installed.")

        // Step 5: Stop prior session, launch detached tp-start.sh, verify TP_STARTED + PID, trigger launcher handle
        onStepUpdate(TpPipelineStep.LAUNCH_DAEMON, StepState.RUNNING)
        val initStatus = execBounded("sh $REMOTE_TP_SH status", 8_000L).output.trim()
        if (initStatus.contains("ok:", ignoreCase = true) ||
            initStatus.contains("inactive:", ignoreCase = true) ||
            initStatus.contains("no handle", ignoreCase = true)
        ) {
            onLog("Stopping existing server session before clean start...")
            execBounded("sh $REMOTE_TP_SH exit", 8_000L)
            delay(400)
        }

        onLog("Launching detached TransitionPlayer daemon...")
        val runRes = execBounded("sh $REMOTE_TP_START_SH", 10_000L)
        if (!runRes.isSuccess || !runRes.output.contains("TP_STARTED")) {
            onStepUpdate(TpPipelineStep.LAUNCH_DAEMON, StepState.FAILED)
            onLog("[FAIL] tp-start.sh did not return TP_STARTED: ${runRes.output}")
            return@withContext false
        }
        delay(600)
        val pidInfo = verifyDaemonPid()
        if (pidInfo.isBlank()) {
            onStepUpdate(TpPipelineStep.LAUNCH_DAEMON, StepState.FAILED)
            onLog("[FAIL] TransitionPlayer daemon process not found after launch.")
            return@withContext false
        }
        onLog("[OK] TransitionPlayer daemon running ($pidInfo)")

        var tpActive = triggerLauncherActivation(onLog)
        if (!tpActive) {
            onLog("[ACTION NEEDED] Tap ANY app icon on your home screen (waiting 12s)...")
            for (i in 1..6) {
                delay(2000)
                if (isTpActive()) {
                    tpActive = true
                    break
                }
            }
        }

        if (!tpActive) {
            onStepUpdate(TpPipelineStep.LAUNCH_DAEMON, StepState.FAILED)
            onLog("[FAIL] TransitionPlayer server did not become active. Ensure screen is unlocked.")
            return@withContext false
        }

        // Snapshot & set persist.sys.oplus.anim_level = 1
        val prevAnim = execBounded("""sh $REMOTE_TP_SH exec "getprop persist.sys.oplus.anim_level"""", 8_000L).output.trim()
        if (!backupPrefs.contains("prop:persist.sys.oplus.anim_level")) {
            backupPrefs.edit().putString("prop:persist.sys.oplus.anim_level", prevAnim).apply()
        }
        execBounded("""sh $REMOTE_TP_SH exec "setprop persist.sys.oplus.anim_level 1"""", 8_000L)
        val verifiedAnim = execBounded("getprop persist.sys.oplus.anim_level", 5_000L).output.trim()
        onLog("Verified persist.sys.oplus.anim_level = $verifiedAnim")

        // Restart Launcher & SystemUI (without pkill -f)
        onLog("Restarting Launcher & SystemUI...")
        execBounded("am force-stop com.android.launcher", 8_000L)
        execBounded("am crash com.android.systemui", 8_000L)
        delay(1800)

        // Enable Material UI blur & stroke (with backup)
        backupAndPutSystem("system_material_blur_enable", "1", onLog)
        backupAndPutSystem("system_material_stroke_enable", "1", onLog)

        onStepUpdate(TpPipelineStep.LAUNCH_DAEMON, StepState.DONE)
        onLog("[SUCCESS] TransitionPlayer active ($pidInfo) & Material UI enabled.")
        true
    }

    private suspend fun backupAndPutSystem(key: String, value: String, onLog: (String) -> Unit) {
        val backupKey = "system:$key"
        if (!backupPrefs.contains(backupKey)) {
            val cur = adb.execShell("settings get system $key")
            if (cur.isSuccess) {
                backupPrefs.edit().putString(backupKey, cur.output.trim()).apply()
            }
        }
        adb.execShell("settings put system $key $value")
        onLog("[OK] settings put system $key $value")
    }

    private suspend fun triggerLauncherActivation(onLog: (String) -> Unit): Boolean {
        // Avoid `uiautomator dump` on ColorOS/OxygenOS 15+, which stalls the UI hierarchy
        // and causes multi-second launcher/SystemUI freezes.
        execBounded("input keyevent KEYCODE_WAKEUP", 5_000L)
        delay(250)

        // 1. Redirect to Home screen
        onLog("[Auto-Launch] Returning to Home screen...")
        execBounded("input keyevent KEYCODE_HOME", 5_000L)
        delay(600)

        // 2. Open OPlus Games / Games app
        onLog("[Auto-Launch] Launching OPlus Games...")
        val gamesLaunchRes = execBounded(
            "cmd package resolve-activity --brief com.oplus.games 2>/dev/null || cmd package resolve-activity --brief com.coloros.games 2>/dev/null",
            5_000L
        ).output.trim()

        val gamesComponent = gamesLaunchRes.lines().lastOrNull { it.contains("/") }?.trim()
        if (!gamesComponent.isNullOrBlank()) {
            execBounded("am start -n $gamesComponent", 8_000L)
        } else {
            // Fallbacks: intent by package, monkey launcher trigger, or direct action
            execBounded("monkey -p com.oplus.games -c android.intent.category.LAUNCHER 1 2>/dev/null || monkey -p com.coloros.games -c android.intent.category.LAUNCHER 1 2>/dev/null || am start -a android.intent.action.MAIN -c android.intent.category.APP_GAMES 2>/dev/null", 8_000L)
        }
        delay(1200)

        // 3. Return to Z-Tweaks app to complete launch reading
        val myPkg = context.packageName
        onLog("[Auto-Launch] Re-opening $myPkg to complete launch transition capture...")
        val myLaunchIntent = context.packageManager.getLaunchIntentForPackage(myPkg)
        val myComponent = myLaunchIntent?.component?.flattenToString()
        if (!myComponent.isNullOrBlank()) {
            execBounded("am start -n $myComponent", 8_000L)
        } else {
            execBounded("monkey -p $myPkg -c android.intent.category.LAUNCHER 1", 8_000L)
        }
        delay(1000)

        val statusOut = execBounded("sh $REMOTE_TP_SH status", 8_000L).output.trim()
        onLog("Server status: $statusOut")
        return statusOut.contains("ok: active", ignoreCase = true)
    }

    private suspend fun findLauncherIconCenter(): Triple<Int, Int, String>? {
        val xmlOut = adb.execShell(
            "uiautomator dump /data/local/tmp/tp_ui.xml >/dev/null && cat /data/local/tmp/tp_ui.xml"
        ).output
        adb.execShell("rm -f /data/local/tmp/tp_ui.xml")
        val xmlStart = xmlOut.indexOf("<hierarchy")
        if (xmlStart < 0) return null

        val sizeOut = adb.execShell("wm size").output
        val sizeMatch = Regex("""(\d+)x(\d+)""").find(sizeOut)
        val screenW = sizeMatch?.groupValues?.get(1)?.toIntOrNull() ?: 1080
        val screenH = sizeMatch?.groupValues?.get(2)?.toIntOrNull() ?: 2400

        val candidates = mutableListOf<Triple<Int, Int, String>>()
        val boundsRegex = Regex("""\[(\d+),(\d+)]\[(\d+),(\d+)]""")
        runCatching {
            val parser = Xml.newPullParser()
            parser.setInput(StringReader(xmlOut.substring(xmlStart)))
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "node") {
                    val pkg = parser.getAttributeValue(null, "package") ?: ""
                    val clickable = parser.getAttributeValue(null, "clickable") == "true"
                    val text = parser.getAttributeValue(null, "text").orEmpty().ifBlank {
                        parser.getAttributeValue(null, "content-desc").orEmpty()
                    }.trim()
                    val bounds = parser.getAttributeValue(null, "bounds") ?: ""
                    val cls = parser.getAttributeValue(null, "class") ?: ""
                    val labelLow = text.lowercase()

                    if (pkg.lowercase().contains("launcher") &&
                        clickable &&
                        text.isNotEmpty() &&
                        !labelLow.startsWith("folder") &&
                        !labelLow.contains("widget") &&
                        !labelLow.contains("search") &&
                        !labelLow.startsWith("page ") &&
                        cls != "android.widget.EditText"
                    ) {
                        boundsRegex.find(bounds)?.let { m ->
                            val (x1, y1, x2, y2) = m.destructured.let {
                                listOf(
                                    it.component1().toInt(),
                                    it.component2().toInt(),
                                    it.component3().toInt(),
                                    it.component4().toInt()
                                )
                            }
                            val w = x2 - x1
                            val h = y2 - y1
                            val cx = (x1 + x2) / 2
                            val cy = (y1 + y2) / 2
                            if (w in 60..(screenW * 0.45).toInt() &&
                                h in 60..(screenH * 0.25).toInt() &&
                                cy in (screenH * 0.15).toInt()..(screenH * 0.90).toInt()
                            ) {
                                candidates.add(Triple(cx, cy, text))
                            }
                        }
                    }
                }
                event = parser.next()
            }
        }
        if (candidates.isEmpty()) return null
        val preferred = listOf("settings", "calculator", "clock", "files", "gallery", "photos", "notes")
        return candidates.firstOrNull { (_, _, label) ->
            preferred.any { p -> label.lowercase().contains(p) }
        } ?: candidates.first()
    }

    suspend fun restartScriptOnly(onLog: (String) -> Unit): Boolean = withContext(Dispatchers.IO) {
        if (!adb.ensureConnected()) {
            onLog("[ERROR] ADB not connected.")
            return@withContext false
        }
        onLog("Re-running $REMOTE_TP_START_SH ...")
        val res = execBounded("chmod 755 $REMOTE_TP_SH $REMOTE_TP_START_SH && sh $REMOTE_TP_START_SH", 10_000L)
        if (!res.isSuccess || !res.output.contains("TP_STARTED")) {
            onLog("[FAIL] ${res.output}")
            return@withContext false
        }
        delay(500)
        val pidInfo = verifyDaemonPid()
        onLog(if (pidInfo.isNotBlank()) "[OK] TransitionPlayer active ($pidInfo)" else "[WARN] TP_STARTED returned, tap an app icon to activate.")
        true
    }

    suspend fun stopAndClean(onLog: (String) -> Unit) = withContext(Dispatchers.IO) {
        if (!adb.ensureConnected()) {
            onLog("[ERROR] ADB not connected.")
            return@withContext
        }
        onLog("Stopping TransitionPlayer scripts and cleaning /data/local/tmp ...")
        execBounded("sh $REMOTE_TP_SH exit; pkill -f 'top.canyie.transitionplayer.Main server'; rm -f $REMOTE_APK $REMOTE_TP_SH $REMOTE_TP_START_SH $REMOTE_DIR/tp-server.log $REMOTE_DIR/tp.log", 10_000L)
        val uninstall = execBounded("pm uninstall $TP_PACKAGE_NAME; pm uninstall com.oplus.transitionplayer", 15_000L)
        onLog("[OK] Cleanup completed. ${uninstall.output}")
    }

    private fun extractAsset(assetPath: String, outFile: File): File {
        context.assets.open(assetPath).use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        return outFile
    }

    private fun extractNormalizedScript(assetPath: String, outFile: File): File {
        val text = context.assets.open(assetPath).bufferedReader().use { it.readText() }
            .replace("\r\n", "\n")
        outFile.writeText(text, Charsets.UTF_8)
        return outFile
    }
}
