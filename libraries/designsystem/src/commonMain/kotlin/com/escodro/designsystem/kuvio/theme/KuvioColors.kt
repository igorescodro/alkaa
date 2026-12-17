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
    val background: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceVariant: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val onSurfaceMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val primaryGradientStart: Color,
    val primaryGradientEnd: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val neutral: Color,
    val outline: Color,
    val outlineVariant: Color,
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
    background = Color(0xFFF3F5FA),
    surface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF8FAFF),
    surfaceVariant = Color(0xFFEBEEF6),
    onSurface = Color(0xFF111827),
    onSurfaceVariant = Color(0xFF5A6478),
    onSurfaceMuted = Color(0xFF8490A4),
    primary = Color(0xFF005FB1),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3EFFB),
    primaryGradientStart = Color(0xFF2986E0),
    primaryGradientEnd = Color(0xFF005FB1),
    tertiary = Color(0xFF167E73),
    tertiaryContainer = Color(0xFFE8F8F5),
    error = Color(0xFFC62828),
    errorContainer = Color(0xFFFDECEC),
    neutral = Color(0xFF64748B),
    outline = Color(0xFF0F172A).copy(alpha = 0.065f),
    outlineVariant = Color(0xFF0F172A).copy(alpha = 0.08f),
)

val KuvioDarkColors = KuvioColors(
    isDark = true,
    background = Color(0xFF0B0E14),
    surface = Color(0xFF181D29),
    surfaceContainer = Color(0xFF1F2534),
    surfaceVariant = Color(0xFF222838),
    onSurface = Color(0xFFF4F7FC),
    onSurfaceVariant = Color(0xFF98A3B8),
    onSurfaceMuted = Color(0xFF6E7A91),
    primary = Color(0xFF74B5FF),
    onPrimary = Color(0xFF0B0E14),
    primaryContainer = Color(0xFF192C44),
    primaryGradientStart = Color(0xFF74B5FF),
    primaryGradientEnd = Color(0xFF2D80E0),
    tertiary = Color(0xFF5ED4C8),
    tertiaryContainer = Color(0xFF122428),
    error = Color(0xFFFF8A80),
    errorContainer = Color(0xFF3A1E24),
    neutral = Color(0xFF94A3B8),
    outline = Color(0xFFFFFFFF).copy(alpha = 0.075f),
    outlineVariant = Color(0xFFFFFFFF).copy(alpha = 0.065f),
)

internal fun KuvioColors.toMaterialColorScheme(): ColorScheme =
    if (isDark) toDarkColorScheme() else toLightColorScheme()

private fun KuvioColors.toLightColorScheme(): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = primary,
    secondary = onSurfaceVariant,
    onSecondary = surface,
    secondaryContainer = surfaceVariant,
    onSecondaryContainer = onSurface,
    tertiary = tertiary,
    onTertiary = surface,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = tertiary,
    error = error,
    onError = onPrimary,
    errorContainer = errorContainer,
    onErrorContainer = error,
    background = background,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    surfaceContainerLowest = background,
    surfaceContainerLow = surface,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceVariant,
    surfaceContainerHighest = surfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    inverseSurface = onSurface,
    inverseOnSurface = background,
)

private fun KuvioColors.toDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = primary,
    secondary = onSurfaceVariant,
    onSecondary = surface,
    secondaryContainer = surfaceVariant,
    onSecondaryContainer = onSurface,
    tertiary = tertiary,
    onTertiary = surface,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = tertiary,
    error = error,
    onError = onPrimary,
    errorContainer = errorContainer,
    onErrorContainer = error,
    background = background,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    surfaceContainerLowest = background,
    surfaceContainerLow = surface,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceVariant,
    surfaceContainerHighest = surfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    inverseSurface = onSurface,
    inverseOnSurface = background,
)
