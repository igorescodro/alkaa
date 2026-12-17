package com.escodro.designsystem.kuvio.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val DashedBorderDashLength = 6.dp
private val DashedBorderGapLength = 4.dp

fun Modifier.dashedBorder(
    color: Color,
    cornerRadius: Dp,
    strokeWidth: Dp,
    dashLength: Dp = DashedBorderDashLength,
    gapLength: Dp = DashedBorderGapLength,
): Modifier = drawWithCache {
    val strokePx = strokeWidth.toPx()
    val halfStroke = strokePx / 2f
    val insetRadius = (cornerRadius.toPx() - halfStroke).coerceAtLeast(minimumValue = 0f)
    val stroke = Stroke(
        width = strokePx,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(
                dashLength.toPx(),
                gapLength.toPx(),
            ),
        ),
    )
    onDrawWithContent {
        drawContent()
        drawRoundRect(
            color = color,
            topLeft = Offset(x = halfStroke, y = halfStroke),
            size = Size(width = size.width - strokePx, height = size.height - strokePx),
            cornerRadius = CornerRadius(x = insetRadius, y = insetRadius),
            style = stroke,
        )
    }
}
