package com.escodro.designsystem.kuvio.modifier

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.theme.KuvioColors

private val ChromeLightTop = Color(0xFFEFF3FA)
private val ChromeLightBottom = Color(0xFFE7EDF8)
private val ChromeDarkTop = Color(0xFF262D3F)
private val ChromeDarkBottom = Color(0xFF1B202E)
private val LensLightTop = Color(0xFFFFFFFF)
private val LensLightBottom = Color(0xFFE6F0FD)
private val LensDarkTop = Color(0xFF474E5E)
private val LensDarkBottom = Color(0xFF323846)

internal fun Modifier.kuvioChromeSurface(
    isDark: Boolean,
    shape: Shape,
): Modifier = this
    .shadow(elevation = 16.dp, shape = shape)
    .clip(shape = shape)
    .background(chromeSurfaceBrush(isDark = isDark))
    .border(width = 1.dp, brush = chromeBorderBrush(isDark = isDark), shape = shape)

internal fun Modifier.kuvioLensSurface(
    isDark: Boolean,
    accentColor: Color,
    shape: Shape,
): Modifier = this
    .shadow(
        elevation = if (isDark) 6.dp else 4.dp,
        shape = shape,
        ambientColor = if (isDark) Color.Black else accentColor,
        spotColor = if (isDark) Color.Black else accentColor,
    )
    .clip(shape = shape)
    .background(lensSurfaceBrush(isDark = isDark))
    .border(
        width = 1.dp,
        brush = lensBorderBrush(isDark = isDark, accentColor = accentColor),
        shape = shape,
    )

internal fun Modifier.kuvioAccentSurface(
    colors: KuvioColors,
    shape: Shape,
    enabled: Boolean = true,
): Modifier = this
    .alpha(if (enabled) 1f else 0.5f)
    .kuvioDropShadow(
        shape = shape,
        color = colors.primaryGradientEnd,
        enabled = enabled,
    )
    .clip(shape = shape)
    .background(
        Brush.verticalGradient(
            colors = listOf(colors.primaryGradientStart, colors.primaryGradientEnd),
        ),
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.50f),
                Color.Transparent,
            ),
        ),
        shape = shape,
    )

private fun chromeSurfaceBrush(isDark: Boolean): Brush = if (isDark) {
    Brush.verticalGradient(colors = listOf(ChromeDarkTop, ChromeDarkBottom))
} else {
    Brush.verticalGradient(colors = listOf(ChromeLightTop, ChromeLightBottom))
}

private fun chromeBorderBrush(isDark: Boolean): Brush = if (isDark) {
    Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.08f),
        ),
    )
} else {
    Brush.verticalGradient(
        colors = listOf(
            Color.White,
            Color.White.copy(alpha = 0.65f),
        ),
    )
}

private fun lensSurfaceBrush(isDark: Boolean): Brush = if (isDark) {
    Brush.verticalGradient(colors = listOf(LensDarkTop, LensDarkBottom))
} else {
    Brush.verticalGradient(colors = listOf(LensLightTop, LensLightBottom))
}

private fun lensBorderBrush(
    isDark: Boolean,
    accentColor: Color,
): Brush = if (isDark) {
    Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.28f),
            Color.Transparent,
        ),
    )
} else {
    Brush.verticalGradient(
        colors = listOf(
            LensLightTop,
            accentColor.copy(alpha = 0.14f),
        ),
    )
}
