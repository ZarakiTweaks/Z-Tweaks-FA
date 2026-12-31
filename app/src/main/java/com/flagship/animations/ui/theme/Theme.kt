package com.flagship.animations.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.flagship.animations.core.NativeCore

val VioletPrimary = Color(0xFF8B5CF6)
val VioletDeep = Color(0xFF7C3AED)
val VioletGlow = Color(0xFFC4B5FD)
val CyanAccent = Color(0xFF38BDF8)
val EmeraldOk = Color(0xFF34D399)
val AmberWarn = Color(0xFFFBBF24)
val RoseError = Color(0xFFF43F5E)

val LocalIsDarkTheme = compositionLocalOf { true }

enum class ThemeMode(val displayName: String, val subtitle: String) {
    SYSTEM("System default", "Follow Android appearance automatically"),
    LIGHT("Light", "Clean, high-contrast bright surfaces"),
    DARK("Dark", "Deep OLED-friendly dark surfaces");

    fun resolveDark(systemIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemIsDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        fun parse(raw: String?): ThemeMode = when (NativeCore.validateThemeMode(raw.orEmpty())) {
            "LIGHT" -> LIGHT
            "DARK" -> DARK
            else -> SYSTEM
        }
    }
}

enum class AppThemeId(
    val displayName: String,
    val subtitle: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewBg: Color,
    val previewLightBg: Color
) {
    ZT_VIOLET(
        displayName = "ZT Violet Glass",
        subtitle = "Signature electric violet & cyan",
        previewPrimary = Color(0xFF8B5CF6),
        previewSecondary = Color(0xFF38BDF8),
        previewBg = Color(0xFF0B0C12),
        previewLightBg = Color(0xFFF6F5FC)
    ),
    OXYGEN_CRIMSON(
        displayName = "OxygenOS Crimson",
        subtitle = "Classic OnePlus flagship red",
        previewPrimary = Color(0xFFEB0028),
        previewSecondary = Color(0xFFFF8A80),
        previewBg = Color(0xFF0F0A0C),
        previewLightBg = Color(0xFFFCF5F6)
    ),
    CYBER_CYAN(
        displayName = "Cyber Cyan",
        subtitle = "High-contrast ice cyan & indigo",
        previewPrimary = Color(0xFF06B6D4),
        previewSecondary = Color(0xFF818CF8),
        previewBg = Color(0xFF070E14),
        previewLightBg = Color(0xFFF2F9FC)
    ),
    EMERALD_STEALTH(
        displayName = "Emerald Stealth",
        subtitle = "Tactical mint & slate",
        previewPrimary = Color(0xFF10B981),
        previewSecondary = Color(0xFF38BDF8),
        previewBg = Color(0xFF08110E),
        previewLightBg = Color(0xFFF2FAF6)
    ),
    AMOLED_PURE(
        displayName = "AMOLED Pure Black",
        subtitle = "Zero-backlight true black / crisp white",
        previewPrimary = Color(0xFFA855F7),
        previewSecondary = Color(0xFF38BDF8),
        previewBg = Color(0xFF000000),
        previewLightBg = Color(0xFFFFFFFF)
    )
}

private fun darkSchemeFor(themeId: AppThemeId): ColorScheme = when (themeId) {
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
        background = Color(0xFF000000),
        surface = Color(0xFF111218),
        surfaceVariant = Color(0xFF191B24),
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

private fun lightSchemeFor(themeId: AppThemeId): ColorScheme = when (themeId) {
    AppThemeId.ZT_VIOLET -> lightColorScheme(
        primary = Color(0xFF6D28D9),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF2E1065),
        secondary = Color(0xFF0284C7),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0F2FE),
        onSecondaryContainer = Color(0xFF0C4A6E),
        tertiary = Color(0xFF059669),
        background = Color(0xFFF4F4F9),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFEAEAF3),
        onBackground = Color(0xFF141622),
        onSurface = Color(0xFF141622),
        onSurfaceVariant = Color(0xFF535970),
        outline = Color(0xFFD0D4E4),
        error = Color(0xFFBE123C)
    )
    AppThemeId.OXYGEN_CRIMSON -> lightColorScheme(
        primary = Color(0xFFC80022),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE4E6),
        onPrimaryContainer = Color(0xFF5B0010),
        secondary = Color(0xFF9F1239),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFCE7F3),
        onSecondaryContainer = Color(0xFF4C0519),
        tertiary = Color(0xFF059669),
        background = Color(0xFFF9F4F5),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF1E7E9),
        onBackground = Color(0xFF1D1417),
        onSurface = Color(0xFF1D1417),
        onSurfaceVariant = Color(0xFF634F55),
        outline = Color(0xFFDFCFD3),
        error = Color(0xFFBE123C)
    )
    AppThemeId.CYBER_CYAN -> lightColorScheme(
        primary = Color(0xFF0284C7),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0F2FE),
        onPrimaryContainer = Color(0xFF082F49),
        secondary = Color(0xFF4F46E5),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0E7FF),
        onSecondaryContainer = Color(0xFF1E1B4B),
        tertiary = Color(0xFF059669),
        background = Color(0xFFF1F7FA),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE3EEF4),
        onBackground = Color(0xFF102029),
        onSurface = Color(0xFF102029),
        onSurfaceVariant = Color(0xFF4A6270),
        outline = Color(0xFFC5D8E2),
        error = Color(0xFFBE123C)
    )
    AppThemeId.EMERALD_STEALTH -> lightColorScheme(
        primary = Color(0xFF059669),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD1FAE5),
        onPrimaryContainer = Color(0xFF022C22),
        secondary = Color(0xFF0284C7),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0F2FE),
        onSecondaryContainer = Color(0xFF0C4A6E),
        tertiary = Color(0xFF6D28D9),
        background = Color(0xFFF1F8F5),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE2EFE9),
        onBackground = Color(0xFF11201A),
        onSurface = Color(0xFF11201A),
        onSurfaceVariant = Color(0xFF4B665C),
        outline = Color(0xFFC4DBD1),
        error = Color(0xFFBE123C)
    )
    AppThemeId.AMOLED_PURE -> lightColorScheme(
        primary = Color(0xFF7E22CE),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF3E8FF),
        onPrimaryContainer = Color(0xFF3B0764),
        secondary = Color(0xFF0284C7),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0F2FE),
        onSecondaryContainer = Color(0xFF082F49),
        tertiary = Color(0xFF059669),
        background = Color(0xFFFFFFFF),
        surface = Color(0xFFF7F7FA),
        surfaceVariant = Color(0xFFECECF2),
        onBackground = Color(0xFF111218),
        onSurface = Color(0xFF111218),
        onSurfaceVariant = Color(0xFF52566B),
        outline = Color(0xFFD4D7E2),
        error = Color(0xFFBE123C)
    )
}

@Composable
fun FlagshipAnimationsTheme(
    themeId: AppThemeId = AppThemeId.ZT_VIOLET,
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = themeMode.resolveDark(isSystemInDarkTheme())
    val scheme = if (isDark) darkSchemeFor(themeId) else lightSchemeFor(themeId)
    CompositionLocalProvider(LocalIsDarkTheme provides isDark) {
        MaterialTheme(
            colorScheme = scheme,
            content = content
        )
    }
}
