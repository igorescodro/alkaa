package com.escodro.designsystem.kuvio.components.surface

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.modifier.kuvioCanvas
import com.escodro.designsystem.theme.AlkaaThemePreview

@Composable
fun KuvioCanvasSurface(
    modifier: Modifier = Modifier,
    style: KuvioCanvasStyle = KuvioCanvasStyle.Ambient,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier.kuvioCanvas(
                style = style,
                isDarkTheme = isDarkTheme,
            ),
            content = content,
        )
    }
}

@PreviewLightDark
@Composable
private fun KuvioSurfacePlainPreview() {
    AlkaaThemePreview(isDarkTheme = isSystemInDarkTheme()) {
        KuvioCanvasSurface(
            modifier = Modifier.size(width = 400.dp, height = 800.dp),
            style = KuvioCanvasStyle.Plain,
        ) {
            Text(text = "Plain")
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioSurfaceAmbientPreview() {
    AlkaaThemePreview(isDarkTheme = isSystemInDarkTheme()) {
        KuvioCanvasSurface(
            modifier = Modifier.size(width = 400.dp, height = 800.dp),
            style = KuvioCanvasStyle.Ambient,
        ) {
            Text(text = "Ambient")
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioSurfaceTintedPreview() {
    AlkaaThemePreview(isDarkTheme = isSystemInDarkTheme()) {
        KuvioCanvasSurface(
            modifier = Modifier.size(width = 400.dp, height = 800.dp),
            style = KuvioCanvasStyle.Tinted(tint = Color(0xFF7E57C2)),
        ) {
            Text(text = "Tinted")
        }
    }
}
