package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val RepeatIcon: ImageVector by lazy {
    kuvioIcon(name = "Repeat") {
        kuvioPath {
            moveTo(x = 17f, y = 4f)
            lineTo(x = 20f, y = 7f)
            lineTo(x = 17f, y = 10f)
            moveTo(x = 4f, y = 11f)
            verticalLineTo(y = 10f)
            arcToRelative(
                a = 3f,
                b = 3f,
                theta = 0f,
                isMoreThanHalf = false,
                isPositiveArc = true,
                dx1 = 3f,
                dy1 = -3f,
            )
            horizontalLineTo(x = 20f)
            moveTo(x = 7f, y = 20f)
            lineTo(x = 4f, y = 17f)
            lineTo(x = 7f, y = 14f)
            moveTo(x = 20f, y = 13f)
            verticalLineTo(y = 14f)
            arcToRelative(
                a = 3f,
                b = 3f,
                theta = 0f,
                isMoreThanHalf = false,
                isPositiveArc = true,
                dx1 = -3f,
                dy1 = 3f,
            )
            horizontalLineTo(x = 4f)
        }
    }
}

val KuvioIcons.Repeat: ImageVector
    get() = RepeatIcon

@PreviewLightDark
@Composable
private fun RepeatIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.Repeat)
}
