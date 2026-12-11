package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val HomeIcon: ImageVector by lazy {
    kuvioIcon(name = "Home") {
        kuvioPath {
            moveTo(x = 3f, y = 10.5f)
            lineTo(x = 12f, y = 3f)
            lineTo(x = 21f, y = 10.5f)
        }
        kuvioPath {
            moveTo(x = 5f, y = 9.5f)
            verticalLineTo(y = 20f)
            arcToRelative(
                a = 1f,
                b = 1f,
                theta = 0f,
                isMoreThanHalf = false,
                isPositiveArc = false,
                dx1 = 1f,
                dy1 = 1f,
            )
            horizontalLineToRelative(dx = 4f)
            verticalLineToRelative(dy = -6f)
            horizontalLineToRelative(dx = 4f)
            verticalLineToRelative(dy = 6f)
            horizontalLineToRelative(dx = 4f)
            arcToRelative(
                a = 1f,
                b = 1f,
                theta = 0f,
                isMoreThanHalf = false,
                isPositiveArc = false,
                dx1 = 1f,
                dy1 = -1f,
            )
            verticalLineTo(y = 9.5f)
        }
    }
}

val KuvioIcons.Home: ImageVector
    get() = HomeIcon

@PreviewLightDark
@Composable
private fun HomeIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.Home)
}
