package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val BookmarkIcon: ImageVector by lazy {
    kuvioIcon(name = "Bookmark") {
        kuvioPath {
            moveTo(x = 6f, y = 21f)
            verticalLineTo(y = 5f)
            arcToRelative(
                a = 2f,
                b = 2f,
                theta = 0f,
                isMoreThanHalf = false,
                isPositiveArc = true,
                dx1 = 2f,
                dy1 = -2f,
            )
            horizontalLineTo(x = 16f)
            arcToRelative(
                a = 2f,
                b = 2f,
                theta = 0f,
                isMoreThanHalf = false,
                isPositiveArc = true,
                dx1 = 2f,
                dy1 = 2f,
            )
            verticalLineTo(y = 21f)
            lineTo(x = 12f, y = 16.5f)
            lineTo(x = 6f, y = 21f)
            close()
        }
    }
}

val KuvioIcons.Bookmark: ImageVector
    get() = BookmarkIcon

@PreviewLightDark
@Composable
private fun BookmarkIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.Bookmark)
}
