package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val SearchIcon: ImageVector by lazy {
    kuvioIcon(name = "Search") {
        kuvioPath {
            moveTo(x = 18f, y = 11f)
            arcToRelative(
                a = 7f,
                b = 7f,
                theta = 0f,
                isMoreThanHalf = true,
                isPositiveArc = true,
                dx1 = -14f,
                dy1 = 0f,
            )
            arcToRelative(
                a = 7f,
                b = 7f,
                theta = 0f,
                isMoreThanHalf = true,
                isPositiveArc = true,
                dx1 = 14f,
                dy1 = 0f,
            )
            close()
        }
        kuvioPath {
            moveTo(x = 20f, y = 20f)
            lineToRelative(dx = -3.6f, dy = -3.6f)
        }
    }
}

val KuvioIcons.Search: ImageVector
    get() = SearchIcon

@PreviewLightDark
@Composable
private fun SearchIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.Search)
}
