package com.escodro.designsystem.kuvio.icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

object KuvioIcons

internal fun kuvioIcon(
    name: String,
    autoMirror: Boolean = false,
    block: ImageVector.Builder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = "KuvioIcons.$name",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = autoMirror,
).apply(block).build()

internal fun ImageVector.Builder.kuvioPath(
    strokeWidth: Float = 2f,
    pathBuilder: PathBuilder.() -> Unit,
) {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = strokeWidth,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = pathBuilder,
    )
}

@Composable
internal fun KuvioIconPreview(icon: ImageVector) {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Icon(
                imageVector = icon,
                contentDescription = icon.name,
                tint = KuvioTheme.colors.onSurface,
                modifier = Modifier
                    .padding(16.dp)
                    .size(24.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioIconsPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                listOf(
                    KuvioIcons.Home,
                    KuvioIcons.Categories,
                    KuvioIcons.Bookmark,
                    KuvioIcons.Search,
                    KuvioIcons.Settings,
                    KuvioIcons.Add,
                    KuvioIcons.ArrowForward,
                    KuvioIcons.ChevronLeft,
                    KuvioIcons.Check,
                    KuvioIcons.Repeat,
                ).forEach { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = icon.name,
                        tint = KuvioTheme.colors.onSurface,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
