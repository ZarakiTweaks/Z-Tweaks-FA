package com.flagship.animations.debloater

import android.graphics.drawable.Drawable

enum class DebloatSafety {
    RECOMMENDED,
    OPTIONAL,
    CAUTION,
    PROTECTED;

    companion object {
        fun parse(raw: String): DebloatSafety = when (raw.uppercase()) {
            "RECOMMENDED" -> RECOMMENDED
            "OPTIONAL" -> OPTIONAL
            "PROTECTED" -> PROTECTED
            else -> CAUTION
        }
    }
}

enum class DebloatFilter(val label: String) {
    ALL("All"),
    RECOMMENDED("Recommended"),
    USER("User"),
    SYSTEM("System"),
    SELECTED("Selected"),
    PROTECTED("Protected")
}

data class DebloatAppItem(
    val packageName: String,
    val label: String,
    val versionName: String,
    val versionCode: Long,
    val isSystemApp: Boolean,
    val safety: DebloatSafety,
    val removable: Boolean,
    val reason: String,
    val baseApkPath: String,
    val splitApkPaths: List<String>,
    val icon: Drawable? = null
)

data class BackupRecord(
    val packageName: String,
    val appLabel: String,
    val versionName: String,
    val versionCode: Long,
    val timestampMs: Long,
    val totalBytes: Long,
    val splitCount: Int,
    val readableVerified: Boolean,
    val backupDirPath: String,
    val metadataJson: String
)

data class DebloatActionResult(
    val packageName: String,
    val success: Boolean,
    val backupCreated: Boolean,
    val message: String
)
