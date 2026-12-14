package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val ArrowForwardIcon: ImageVector by lazy {
    kuvioIcon(name = "ArrowForward", autoMirror = true) {
        kuvioPath {
            moveTo(x = 5f, y = 12f)
            horizontalLineTo(x = 19f)
            moveTo(x = 13f, y = 6f)
            lineTo(x = 19f, y = 12f)
            lineTo(x = 13f, y = 18f)
        }
    }
}

val KuvioIcons.ArrowForward: ImageVector
    get() = ArrowForwardIcon

@PreviewLightDark
@Composable
private fun ArrowForwardIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.ArrowForward)
}
