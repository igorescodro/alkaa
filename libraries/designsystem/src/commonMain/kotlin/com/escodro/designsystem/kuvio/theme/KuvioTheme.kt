package com.escodro.designsystem.kuvio.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalKuvioColors = staticCompositionLocalOf { KuvioLightColors }

private val LocalKuvioTypography = staticCompositionLocalOf<KuvioTypography> {
    error("KuvioTypography not provided. Wrap your UI in KuvioTheme.")
}

object KuvioTheme {

    val colors: KuvioColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKuvioColors.current

    val typography: KuvioTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalKuvioTypography.current
}

@Composable
fun KuvioTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (isDarkTheme) KuvioDarkColors else KuvioLightColors
    val typography = kuvioTypography()
    val materialColorScheme = remember(colors) { colors.toMaterialColorScheme() }
    val materialTypography = remember(typography) { typography.toMaterialTypography() }

    CompositionLocalProvider(
        LocalKuvioColors provides colors,
        LocalKuvioTypography provides typography,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = materialTypography,
            content = content,
        )
    }
}

@Composable
fun KuvioThemePreview(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    KuvioTheme(
        isDarkTheme = isDarkTheme,
        content = content,
    )
}
