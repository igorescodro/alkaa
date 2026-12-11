package com.escodro.designsystem.kuvio.modifier

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasStyle
import com.escodro.designsystem.theme.AlkaaThemePreview
import kotlin.math.max

internal val KuvioCanvasLight = Color(0xFFF3F5FA)
internal val KuvioCanvasDark = Color(0xFF0B0E14)
private val OrbBlue = Color(0xFF42A5F5)
private val OrbPurple = Color(0xFF7E57C2)
private val OrbTeal = Color(0xFF26A69A)
private val SpotlightRadius = 224.dp

@Composable
fun Modifier.kuvioCanvas(
    style: KuvioCanvasStyle,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
): Modifier = drawWithCache {
    val baseColor = if (isDarkTheme) KuvioCanvasDark else KuvioCanvasLight

    val ambientBrushes = if (style is KuvioCanvasStyle.Plain) {
        emptyList()
    } else {
        buildAmbientBrushes(isDarkTheme = isDarkTheme)
    }

    val spotlightBrush = if (style is KuvioCanvasStyle.Tinted) {
        val alpha = style.intensity.alpha(isDarkTheme)
        Brush.radialGradient(
            colors = listOf(style.tint.copy(alpha = alpha), Color.Transparent),
            center = Offset(x = size.width * 0.5f, y = 0f),
            radius = SpotlightRadius.toPx().coerceAtLeast(1f),
        )
    } else {
        null
    }

    onDrawBehind {
        drawRect(color = baseColor)
        ambientBrushes.forEach { brush ->
            drawRect(brush = brush)
        }
        if (spotlightBrush != null) {
            drawRect(brush = spotlightBrush)
        }
    }
}

private fun CacheDrawScope.buildAmbientBrushes(isDarkTheme: Boolean): List<Brush> =
    if (isDarkTheme) {
        listOf(
            radialOrbBrush(
                color = OrbBlue,
                centerFraction = Offset(x = 0.14f, y = 0.04f),
                alpha = 0.16f,
                radiusFraction = 0.44f,
            ),
            radialOrbBrush(
                color = OrbPurple,
                centerFraction = Offset(x = 0.86f, y = 0.18f),
                alpha = 0.15f,
                radiusFraction = 0.42f,
            ),
            radialOrbBrush(
                color = OrbTeal,
                centerFraction = Offset(x = 0.50f, y = 0.95f),
                alpha = 0.12f,
                radiusFraction = 0.42f,
            ),
        )
    } else {
        listOf(
            radialOrbBrush(
                color = OrbBlue,
                centerFraction = Offset(x = 0.12f, y = 0.04f),
                alpha = 0.16f,
                radiusFraction = 0.42f,
            ),
            radialOrbBrush(
                color = OrbPurple,
                centerFraction = Offset(x = 0.88f, y = 0.14f),
                alpha = 0.12f,
                radiusFraction = 0.38f,
            ),
            radialOrbBrush(
                color = OrbTeal,
                centerFraction = Offset(x = 0.50f, y = 0.96f),
                alpha = 0.10f,
                radiusFraction = 0.40f,
            ),
        )
    }

private fun CacheDrawScope.radialOrbBrush(
    color: Color,
    centerFraction: Offset,
    alpha: Float,
    radiusFraction: Float,
): Brush {
    val maxDim = max(a = size.width, b = size.height).coerceAtLeast(1f)
    return Brush.radialGradient(
        colors = listOf(color.copy(alpha = alpha), Color.Transparent),
        center = Offset(x = size.width * centerFraction.x, y = size.height * centerFraction.y),
        radius = (maxDim * radiusFraction).coerceAtLeast(1f),
    )
}

@PreviewLightDark
@Composable
private fun KuvioCanvasPlainPreview() {
    AlkaaThemePreview(isDarkTheme = isSystemInDarkTheme()) {
        Surface(
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .size(width = 400.dp, height = 800.dp)
                .kuvioCanvas(style = KuvioCanvasStyle.Plain),
        ) {
            Text("Plain")
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioCanvasAmbientPreview() {
    AlkaaThemePreview(isDarkTheme = isSystemInDarkTheme()) {
        Surface(
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .size(width = 400.dp, height = 800.dp)
                .kuvioCanvas(style = KuvioCanvasStyle.Ambient),
        ) {
            Text("Ambient")
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioCanvasTintedPreview() {
    AlkaaThemePreview(isDarkTheme = isSystemInDarkTheme()) {
        Surface(
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .size(width = 400.dp, height = 800.dp)
                .kuvioCanvas(style = KuvioCanvasStyle.Tinted(tint = OrbPurple)),
        ) {
            Text("Tinted")
        }
    }
}
