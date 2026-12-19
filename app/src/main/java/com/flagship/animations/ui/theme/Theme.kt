package com.flagship.animations.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val VioletPrimary = Color(0xFF8B5CF6)
val VioletDeep = Color(0xFF7C3AED)
val VioletGlow = Color(0xFFC4B5FD)
val CyanAccent = Color(0xFF38BDF8)
val EmeraldOk = Color(0xFF34D399)
val AmberWarn = Color(0xFFFBBF24)
val RoseError = Color(0xFFF43F5E)

enum class AppThemeId(
    val displayName: String,
    val subtitle: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewBg: Color
) {
    ZT_VIOLET(
        displayName = "ZT Violet Glass",
        subtitle = "Signature electric violet & cyan",
        previewPrimary = Color(0xFF8B5CF6),
        previewSecondary = Color(0xFF38BDF8),
        previewBg = Color(0xFF0B0C12)
    ),
    OXYGEN_CRIMSON(
        displayName = "OxygenOS Crimson",
        subtitle = "Classic OnePlus flagship red",
        previewPrimary = Color(0xFFEB0028),
        previewSecondary = Color(0xFFFF8A80),
        previewBg = Color(0xFF0F0A0C)
    ),
    CYBER_CYAN(
        displayName = "Cyber Cyan",
        subtitle = "High-contrast ice cyan & indigo",
        previewPrimary = Color(0xFF06B6D4),
        previewSecondary = Color(0xFF818CF8),
        previewBg = Color(0xFF070E14)
    ),
    EMERALD_STEALTH(
        displayName = "Emerald Stealth",
        subtitle = "Tactical mint & slate",
        previewPrimary = Color(0xFF10B981),
        previewSecondary = Color(0xFF38BDF8),
        previewBg = Color(0xFF08110E)
    ),
    AMOLED_PURE(
        displayName = "AMOLED Pure Black",
        subtitle = "Zero-backlight true black",
        previewPrimary = Color(0xFFA855F7),
        previewSecondary = Color(0xFF38BDF8),
        previewBg = Color(0xFF000000)
    )
}

private fun schemeFor(themeId: AppThemeId): ColorScheme = when (themeId) {
    AppThemeId.ZT_VIOLET -> darkColorScheme(
        primary = VioletPrimary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF2B1F4E),
        onPrimaryContainer = VioletGlow,
        secondary = CyanAccent,
        onSecondary = Color(0xFF062030),
        secondaryContainer = Color(0xFF15293D),
        onSecondaryContainer = Color(0xFFBAE6FD),
        tertiary = EmeraldOk,
        background = Color(0xFF0B0C12),
        surface = Color(0xFF141620),
        surfaceVariant = Color(0xFF1D2030),
        onBackground = Color(0xFFEEF0F6),
        onSurface = Color(0xFFEEF0F6),
        onSurfaceVariant = Color(0xFF9CA3B8),
        outline = Color(0xFF2C3147),
        error = RoseError
    )
    AppThemeId.OXYGEN_CRIMSON -> darkColorScheme(
        primary = Color(0xFFEB0028),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4A0D18),
        onPrimaryContainer = Color(0xFFFFDAD9),
        secondary = Color(0xFFFF8A80),
        onSecondary = Color(0xFF3B090C),
        secondaryContainer = Color(0xFF33181D),
        onSecondaryContainer = Color(0xFFFFDAD6),
        tertiary = EmeraldOk,
        background = Color(0xFF0F0A0C),
        surface = Color(0xFF191215),
        surfaceVariant = Color(0xFF261B20),
        onBackground = Color(0xFFF3ECEF),
        onSurface = Color(0xFFF3ECEF),
        onSurfaceVariant = Color(0xFFB8A3AA),
        outline = Color(0xFF3D2830),
        error = RoseError
    )
    AppThemeId.CYBER_CYAN -> darkColorScheme(
        primary = Color(0xFF06B6D4),
        onPrimary = Color(0xFF04222A),
        primaryContainer = Color(0xFF0E3442),
        onPrimaryContainer = Color(0xFFA5F3FC),
        secondary = Color(0xFF818CF8),
        onSecondary = Color(0xFF111438),
        secondaryContainer = Color(0xFF1B2145),
        onSecondaryContainer = Color(0xFFC7D2FE),
        tertiary = EmeraldOk,
        background = Color(0xFF070E14),
        surface = Color(0xFF0F1922),
        surfaceVariant = Color(0xFF182633),
        onBackground = Color(0xFFE8F4F8),
        onSurface = Color(0xFFE8F4F8),
        onSurfaceVariant = Color(0xFF91AAB8),
        outline = Color(0xFF23394A),
        error = RoseError
    )
    AppThemeId.EMERALD_STEALTH -> darkColorScheme(
        primary = Color(0xFF10B981),
        onPrimary = Color(0xFF042419),
        primaryContainer = Color(0xFF0D3829),
        onPrimaryContainer = Color(0xFFA7F3D0),
        secondary = CyanAccent,
        onSecondary = Color(0xFF062030),
        secondaryContainer = Color(0xFF122C38),
        onSecondaryContainer = Color(0xFFBAE6FD),
        tertiary = VioletGlow,
        background = Color(0xFF08110E),
        surface = Color(0xFF101C18),
        surfaceVariant = Color(0xFF182923),
        onBackground = Color(0xFFE9F5F0),
        onSurface = Color(0xFFE9F5F0),
        onSurfaceVariant = Color(0xFF93B0A5),
        outline = Color(0xFF243D34),
        error = RoseError
    )
    AppThemeId.AMOLED_PURE -> darkColorScheme(
        primary = Color(0xFFA855F7),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF2A1442),
        onPrimaryContainer = Color(0xFFE9D5FF),
        secondary = CyanAccent,
        onSecondary = Color(0xFF062030),
        secondaryContainer = Color(0xFF0E2233),
        onSecondaryContainer = Color(0xFFBAE6FD),
        tertiary = EmeraldOk,
        background = Color(0xFF000000),
        surface = Color(0xFF0C0D12),
        surfaceVariant = Color(0xFF161822),
        onBackground = Color(0xFFF5F6FA),
        onSurface = Color(0xFFF5F6FA),
        onSurfaceVariant = Color(0xFF9CA3B8),
        outline = Color(0xFF272A3A),
        error = RoseError
    )
}

@Composable
fun FlagshipAnimationsTheme(
    themeId: AppThemeId = AppThemeId.ZT_VIOLET,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = schemeFor(themeId),
        content = content
    )
}
