package com.escodro.designsystem.kuvio.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

private val DefaultShadowRadius = 16.dp
private val DefaultShadowOffset = DpOffset(x = 0.dp, y = 8.dp)
private const val DefaultShadowAlpha = 0.4f

@Suppress("LongParameterList")
internal fun Modifier.kuvioDropShadow(
    shape: Shape,
    color: Color,
    enabled: Boolean = true,
    radius: Dp = DefaultShadowRadius,
    offset: DpOffset = DefaultShadowOffset,
    alpha: Float = DefaultShadowAlpha,
): Modifier = if (enabled) {
    dropShadow(
        shape = shape,
        shadow = Shadow(
            radius = radius,
            spread = 0.dp,
            offset = offset,
            color = color,
            alpha = alpha,
        ),
    )
} else {
    this
}
