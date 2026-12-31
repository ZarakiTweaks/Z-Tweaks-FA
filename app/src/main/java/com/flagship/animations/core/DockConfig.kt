package com.flagship.animations.core

import android.content.Context

/**
 * Shared appearance configuration for both the live App Dock Customization preview
 * and the actual [com.flagship.animations.ui.components.LiquidFloatingDock].
 */
data class DockConfig(
    val blurRadiusDp: Float = 22f,
    val transparency: Float = 0.58f,       // 0f = opaque, 0.95f = highly transparent
    val edgeGlowEnabled: Boolean = true,
    val edgeGlowIntensity: Float = 0.45f,
    val edgeGlowWidthDp: Float = 1.5f,
    val edgeGlowColorArgb: Long? = null,   // null = theme accent
    val cornerRadiusDp: Float = 32f,
    val borderOpacity: Float = 0.36f,
    val borderThicknessDp: Float = 1f,
    val autoThemeColor: Boolean = true,
    val customBgColorArgb: Long? = null
) {
    fun sanitized(): DockConfig = copy(
        blurRadiusDp = blurRadiusDp.takeIf { it.isFinite() }?.coerceIn(0f, 40f) ?: 22f,
        transparency = transparency.takeIf { it.isFinite() }?.coerceIn(0f, 0.95f) ?: 0.58f,
        edgeGlowIntensity = edgeGlowIntensity.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.45f,
        edgeGlowWidthDp = edgeGlowWidthDp.takeIf { it.isFinite() }?.coerceIn(0.5f, 6f) ?: 1.5f,
        cornerRadiusDp = cornerRadiusDp.takeIf { it.isFinite() }?.coerceIn(12f, 36f) ?: 32f,
        borderOpacity = borderOpacity.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.36f,
        borderThicknessDp = borderThicknessDp.takeIf { it.isFinite() }?.coerceIn(0f, 3f) ?: 1f
    )

    companion object {
        private const val PREFS_NAME = "ztweaks_dock_prefs"

        fun load(context: Context): DockConfig {
            val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return DockConfig(
                blurRadiusDp = p.getFloat("blurRadiusDp", 22f),
                transparency = p.getFloat("transparency", 0.58f),
                edgeGlowEnabled = p.getBoolean("edgeGlowEnabled", true),
                edgeGlowIntensity = p.getFloat("edgeGlowIntensity", 0.45f),
                edgeGlowWidthDp = p.getFloat("edgeGlowWidthDp", 1.5f),
                edgeGlowColorArgb = if (p.contains("edgeGlowColorArgb")) p.getLong("edgeGlowColorArgb", 0L) else null,
                cornerRadiusDp = p.getFloat("cornerRadiusDp", 32f),
                borderOpacity = p.getFloat("borderOpacity", 0.36f),
                borderThicknessDp = p.getFloat("borderThicknessDp", 1f),
                autoThemeColor = p.getBoolean("autoThemeColor", true),
                customBgColorArgb = if (p.contains("customBgColorArgb")) p.getLong("customBgColorArgb", 0L) else null
            ).sanitized()
        }

        fun save(context: Context, config: DockConfig) {
            val s = config.sanitized()
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().apply {
                putFloat("blurRadiusDp", s.blurRadiusDp)
                putFloat("transparency", s.transparency)
                putBoolean("edgeGlowEnabled", s.edgeGlowEnabled)
                putFloat("edgeGlowIntensity", s.edgeGlowIntensity)
                putFloat("edgeGlowWidthDp", s.edgeGlowWidthDp)
                if (s.edgeGlowColorArgb != null) putLong("edgeGlowColorArgb", s.edgeGlowColorArgb) else remove("edgeGlowColorArgb")
                putFloat("cornerRadiusDp", s.cornerRadiusDp)
                putFloat("borderOpacity", s.borderOpacity)
                putFloat("borderThicknessDp", s.borderThicknessDp)
                putBoolean("autoThemeColor", s.autoThemeColor)
                if (s.customBgColorArgb != null) putLong("customBgColorArgb", s.customBgColorArgb) else remove("customBgColorArgb")
                apply()
            }
        }
    }
}
