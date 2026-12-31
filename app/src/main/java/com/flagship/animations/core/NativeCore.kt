package com.flagship.animations.core

import org.json.JSONObject

/**
 * Panic-safe JNI bridge to the Rust `ztweaks_core` shared library (`libztweaks_core.so`).
 * Provides safe Kotlin fallbacks if the native library is unavailable (e.g. JVM unit tests
 * or non-arm64 emulators) so the app never crashes at startup.
 */
object NativeCore {

    val isLoaded: Boolean = try {
        System.loadLibrary("ztweaks_core")
        true
    } catch (_: UnsatisfiedLinkError) {
        false
    }

    val coreVersion: String
        get() = if (isLoaded) runCatching { nativeVersion() }.getOrDefault("4.5.1") else "4.5.1-jvm"

    val loadedAbi: String
        get() = android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"

    private val protectedExactFallback = setOf(
        "android",
        "com.android.systemui",
        "com.android.settings",
        "com.android.phone",
        "com.android.server.telecom",
        "com.android.emergency",
        "com.android.keychain",
        "com.android.shell",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.google.android.gms",
        "com.google.android.gsf",
        "com.google.android.webview",
        "com.android.webview",
        "com.oplus.launcher",
        "com.oppo.launcher",
        "com.oneplus.launcher",
        "com.android.launcher3",
        "com.android.deskclock",
        "com.oneplus.deskclock",
        "com.coloros.alarmclock",
        "com.z.tweaks",
        "com.flagship.animations",
        "moe.shizuku.privileged.api"
    )

    data class PackageClassification(
        val packageName: String,
        val safety: String,
        val removable: Boolean,
        val freezerAllowed: Boolean,
        val reason: String
    )

    fun isProtected(packageName: String): Boolean {
        if (isLoaded) {
            return runCatching { nativeIsProtected(packageName) }.getOrDefault(true)
        }
        val p = packageName.trim()
        val lower = p.lowercase()
        return p.isEmpty() ||
            p in protectedExactFallback ||
            p.startsWith("com.android.providers.") ||
            p.startsWith("com.android.internal.") ||
            lower.contains("biometric") ||
            lower.contains("faceunlock") ||
            lower.contains("fingerprint") ||
            lower.contains("cellbroadcast") ||
            lower.contains("telephony")
    }

    fun classifyPackage(
        packageName: String,
        isSystemApp: Boolean,
        inExistingPreset: Boolean
    ): PackageClassification {
        if (isLoaded) {
            val raw = runCatching {
                nativeClassifyPackage(packageName, isSystemApp, inExistingPreset)
            }.getOrNull()
            if (!raw.isNullOrBlank()) {
                runCatching {
                    val root = JSONObject(raw)
                    if (root.optBoolean("ok", false)) {
                        val d = root.getJSONObject("data")
                        return PackageClassification(
                            packageName = d.optString("packageName", packageName),
                            safety = d.optString("safety", "CAUTION"),
                            removable = d.optBoolean("removable", false),
                            freezerAllowed = d.optBoolean("freezerAllowed", false),
                            reason = d.optString("reason", "")
                        )
                    }
                }
            }
        }
        if (isProtected(packageName)) {
            return PackageClassification(
                packageName = packageName,
                safety = "PROTECTED",
                removable = false,
                freezerAllowed = false,
                reason = "Essential system, security, launcher, alarm, or self-protection component."
            )
        }
        if (inExistingPreset) {
            return PackageClassification(
                packageName = packageName,
                safety = "RECOMMENDED",
                removable = true,
                freezerAllowed = true,
                reason = "Preselected by the Z-Tweaks FA safe debloat preset."
            )
        }
        return if (isSystemApp) {
            PackageClassification(
                packageName = packageName,
                safety = "CAUTION",
                removable = true,
                freezerAllowed = true,
                reason = "System package — verify purpose before removing or freezing."
            )
        } else {
            PackageClassification(
                packageName = packageName,
                safety = "OPTIONAL",
                removable = true,
                freezerAllowed = true,
                reason = "User-installed app — eligible for removal with APK backup or freezing."
            )
        }
    }

    fun buildBackupMetadataJson(
        packageName: String,
        versionName: String,
        versionCode: Long,
        timestampMs: Long,
        totalBytes: Long,
        splitCount: Int,
        readableVerified: Boolean
    ): String {
        if (isLoaded) {
            val raw = runCatching {
                nativeBuildBackupMetadata(
                    packageName,
                    versionName,
                    versionCode,
                    timestampMs,
                    totalBytes,
                    splitCount,
                    readableVerified
                )
            }.getOrNull()
            if (!raw.isNullOrBlank()) {
                runCatching {
                    val root = JSONObject(raw)
                    if (root.optBoolean("ok", false)) {
                        return root.getJSONObject("data").toString()
                    }
                }
            }
        }
        return JSONObject().apply {
            put("packageName", packageName)
            put("versionName", versionName)
            put("versionCode", versionCode)
            put("timestampMs", timestampMs)
            put("totalBytes", totalBytes)
            put("splitCount", splitCount)
            put("readableVerified", readableVerified)
            put("includesPrivateData", false)
            put("scopeNote", "APK package files and split APKs only; private app data cannot be preserved without root full-data backup.")
        }.toString()
    }

    fun canRemoveAfterBackup(backupExists: Boolean, readableVerified: Boolean, totalBytes: Long): Boolean {
        if (isLoaded) {
            return runCatching {
                nativeCanRemoveAfterBackup(backupExists, readableVerified, totalBytes)
            }.getOrDefault(false)
        }
        return backupExists && readableVerified && totalBytes > 0L
    }

    fun computeFreezerStatus(
        packageName: String,
        masterEnabled: Boolean,
        selected: Boolean,
        backendAvailable: Boolean,
        isLocked: Boolean,
        delayElapsed: Boolean,
        commandSucceeded: Boolean,
        wasFrozen: Boolean
    ): String {
        if (isLoaded) {
            return runCatching {
                nativeComputeFreezerStatus(
                    packageName,
                    masterEnabled,
                    selected,
                    backendAvailable,
                    isLocked,
                    delayElapsed,
                    commandSucceeded,
                    wasFrozen
                )
            }.getOrDefault("UNAVAILABLE")
        }
        if (!backendAvailable || isProtected(packageName)) return "UNAVAILABLE"
        if (!masterEnabled || !selected) return if (wasFrozen && commandSucceeded) "RESTORED" else "DISABLED"
        if (!isLocked) return if (wasFrozen) "RESTORED" else "DISABLED"
        if (!delayElapsed) return "WAITING"
        return if (commandSucceeded) "FROZEN" else "UNAVAILABLE"
    }

    fun validateThemeMode(raw: String): String {
        if (isLoaded) {
            return runCatching { nativeValidateThemeMode(raw) }.getOrDefault("SYSTEM")
        }
        return when (raw.trim().uppercase()) {
            "LIGHT" -> "LIGHT"
            "DARK" -> "DARK"
            else -> "SYSTEM"
        }
    }

    fun validateFreezerDelay(seconds: Int): Int {
        if (isLoaded) {
            return runCatching { nativeValidateFreezerDelay(seconds) }.getOrDefault(seconds.coerceIn(10, 600))
        }
        return seconds.coerceIn(10, 600)
    }

    private external fun nativeVersion(): String
    private external fun nativeClassifyPackage(pkg: String, isSystem: Boolean, inPreset: Boolean): String
    private external fun nativeIsProtected(pkg: String): Boolean
    private external fun nativeBuildBackupMetadata(
        pkg: String,
        verName: String,
        verCode: Long,
        timestampMs: Long,
        totalBytes: Long,
        splitCount: Int,
        readableVerified: Boolean
    ): String
    private external fun nativeCanRemoveAfterBackup(
        backupExists: Boolean,
        readableVerified: Boolean,
        totalBytes: Long
    ): Boolean
    private external fun nativeEvaluateRestore(
        pkg: String,
        backupExists: Boolean,
        installedVer: Long,
        backupVer: Long,
        installOk: Boolean
    ): String
    private external fun nativeComputeFreezerStatus(
        pkg: String,
        masterEnabled: Boolean,
        selected: Boolean,
        backendAvailable: Boolean,
        isLocked: Boolean,
        delayElapsed: Boolean,
        commandSucceeded: Boolean,
        wasFrozen: Boolean
    ): String
    private external fun nativeValidateThemeMode(raw: String): String
    private external fun nativeValidateFreezerDelay(seconds: Int): Int
    private external fun nativeSanitizeDockConfig(
        blurRadiusDp: Float,
        transparency: Float,
        edgeGlowEnabled: Boolean,
        edgeGlowIntensity: Float,
        edgeGlowWidthDp: Float,
        cornerRadiusDp: Float,
        borderOpacity: Float,
        borderThicknessDp: Float
    ): String
}
