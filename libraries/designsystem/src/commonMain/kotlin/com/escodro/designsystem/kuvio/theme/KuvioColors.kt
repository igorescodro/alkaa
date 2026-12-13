package com.escodro.designsystem.kuvio.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
@Suppress("LongParameterList")
data class KuvioColors(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val chrome: Color,
    val chromeBorder: Color,
    val input: Color,
    val chip: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentBackground: Color,
    val accentGradientStart: Color,
    val accentGradientEnd: Color,
    val outline: Color,
    val hairline: Color,
    val track: Color,
    val privacyInk: Color,
    val privacyBorder: Color,
    val privacyPill: Color,
    val urgent: Color,
    val urgentBackground: Color,
    val categorySlate: Color,
) {
    object Category {
        val Purple = Color(0xFF7E57C2)
        val Pink = Color(0xFFEC407A)
        val Red = Color(0xFFEF5350)
        val Orange = Color(0xFFFF7043)
        val Yellow = Color(0xFFFFCA28)
        val Green = Color(0xFF9CCC65)
        val Blue = Color(0xFF42A5F5)
        val Teal = Color(0xFF26A69A)
        val NoCategory = Color(0xFF64748B)
    }
}

val KuvioLightColors = KuvioColors(
    isDark = false,
    canvas = Color(0xFFF3F5FA),
    surface = Color(0xFFFFFFFF),
    chrome = Color(0xFFF8FAFF),
    chromeBorder = Color(0xFFFFFFFF).copy(alpha = 0.95f),
    input = Color(0xFFE9EDF5),
    chip = Color(0xFFECEFF6),
    inkPrimary = Color(0xFF111827),
    inkSecondary = Color(0xFF5A6478),
    inkTertiary = Color(0xFF8490A4),
    accent = Color(0xFF005FB1),
    onAccent = Color(0xFFFFFFFF),
    accentBackground = Color(0xFFE3EFFB),
    accentGradientStart = Color(0xFF2986E0),
    accentGradientEnd = Color(0xFF005FB1),
    outline = Color(0xFF0F172A).copy(alpha = 0.065f),
    hairline = Color(0xFF0F172A).copy(alpha = 0.08f),
    track = Color(0xFF0F172A).copy(alpha = 0.08f),
    privacyInk = Color(0xFF167E73),
    privacyBorder = Color(0xFF26A69A).copy(alpha = 0.26f),
    privacyPill = Color(0xFFFFFFFF).copy(alpha = 0.78f),
    urgent = Color(0xFFC62828),
    urgentBackground = Color(0xFFFDECEC),
    categorySlate = Color(0xFF64748B),
)

val KuvioDarkColors = KuvioColors(
    isDark = true,
    canvas = Color(0xFF0B0E14),
    surface = Color(0xFF181D29),
    chrome = Color(0xFF1F2534),
    chromeBorder = Color(0xFFFFFFFF).copy(alpha = 0.16f),
    input = Color(0xFF212736),
    chip = Color(0xFF232A3A),
    inkPrimary = Color(0xFFF4F7FC),
    inkSecondary = Color(0xFF98A3B8),
    inkTertiary = Color(0xFF6E7A91),
    accent = Color(0xFF74B5FF),
    onAccent = Color(0xFF0B0E14),
    accentBackground = Color(0xFF192C44),
    accentGradientStart = Color(0xFF74B5FF),
    accentGradientEnd = Color(0xFF2D80E0),
    outline = Color(0xFFFFFFFF).copy(alpha = 0.075f),
    hairline = Color(0xFFFFFFFF).copy(alpha = 0.065f),
    track = Color(0xFFFFFFFF).copy(alpha = 0.10f),
    privacyInk = Color(0xFF5ED4C8),
    privacyBorder = Color(0xFF5ED4C8).copy(alpha = 0.24f),
    privacyPill = Color(0xFFFFFFFF).copy(alpha = 0.055f),
    urgent = Color(0xFFFF8A80),
    urgentBackground = Color(0xFF3A1E24),
    categorySlate = Color(0xFF94A3B8),
)

internal fun KuvioColors.toMaterialColorScheme(): ColorScheme =
    if (isDark) toDarkColorScheme() else toLightColorScheme()

private fun KuvioColors.toLightColorScheme(): ColorScheme = lightColorScheme(
    primary = accent,
    onPrimary = onAccent,
    primaryContainer = accentBackground,
    onPrimaryContainer = accent,
    secondary = inkSecondary,
    onSecondary = surface,
    secondaryContainer = chip,
    onSecondaryContainer = inkPrimary,
    tertiary = privacyInk,
    onTertiary = surface,
    tertiaryContainer = privacyPill,
    onTertiaryContainer = privacyInk,
    error = urgent,
    onError = onAccent,
    errorContainer = urgentBackground,
    onErrorContainer = urgent,
    background = canvas,
    onBackground = inkPrimary,
    surface = surface,
    onSurface = inkPrimary,
    surfaceVariant = input,
    onSurfaceVariant = inkSecondary,
    surfaceContainerLowest = canvas,
    surfaceContainerLow = surface,
    surfaceContainer = chrome,
    surfaceContainerHigh = input,
    surfaceContainerHighest = chip,
    outline = outline,
    outlineVariant = hairline,
    inverseSurface = inkPrimary,
    inverseOnSurface = canvas,
)

private fun KuvioColors.toDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = accent,
    onPrimary = onAccent,
    primaryContainer = accentBackground,
    onPrimaryContainer = accent,
    secondary = inkSecondary,
    onSecondary = surface,
    secondaryContainer = chip,
    onSecondaryContainer = inkPrimary,
    tertiary = privacyInk,
    onTertiary = surface,
    tertiaryContainer = privacyPill,
    onTertiaryContainer = privacyInk,
    error = urgent,
    onError = onAccent,
    errorContainer = urgentBackground,
    onErrorContainer = urgent,
    background = canvas,
    onBackground = inkPrimary,
    surface = surface,
    onSurface = inkPrimary,
    surfaceVariant = input,
    onSurfaceVariant = inkSecondary,
    surfaceContainerLowest = canvas,
    surfaceContainerLow = surface,
    surfaceContainer = chrome,
    surfaceContainerHigh = input,
    surfaceContainerHighest = chip,
    outline = outline,
    outlineVariant = hairline,
    inverseSurface = inkPrimary,
    inverseOnSurface = canvas,
)
