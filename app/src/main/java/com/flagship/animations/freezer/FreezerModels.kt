package com.flagship.animations.freezer

import android.graphics.drawable.Drawable

enum class FreezerStatus(val label: String) {
    DISABLED("Disabled"),
    WAITING("Waiting"),
    FROZEN("Frozen"),
    RESTORED("Restored"),
    UNAVAILABLE("Unavailable");

    companion object {
        fun parse(raw: String): FreezerStatus = when (raw.uppercase()) {
            "WAITING" -> WAITING
            "FROZEN" -> FROZEN
            "RESTORED" -> RESTORED
            "UNAVAILABLE" -> UNAVAILABLE
            else -> DISABLED
        }
    }
}

enum class FreezerFilter(val label: String) {
    ALL("All"),
    SELECTED("Selected"),
    FROZEN("Frozen"),
    EXCLUDED("Excluded")
}

data class FreezerAppItem(
    val packageName: String,
    val label: String,
    val isSystemApp: Boolean,
    val protected: Boolean,
    val selected: Boolean,
    val status: FreezerStatus,
    val statusReason: String = "",
    val icon: Drawable? = null
)

data class FreezerConfig(
    val masterEnabled: Boolean = false,
    val delaySeconds: Int = 60,
    val selectedPackages: Set<String> = emptySet(),
    val frozenPackages: Set<String> = emptySet(),
    val excludedPackages: Set<String> = emptySet()
)
