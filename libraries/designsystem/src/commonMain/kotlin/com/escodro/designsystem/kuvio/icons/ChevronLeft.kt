package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val ChevronLeftIcon: ImageVector by lazy {
    kuvioIcon(name = "ChevronLeft", autoMirror = true) {
        kuvioPath {
            moveTo(x = 15f, y = 6f)
            lineTo(x = 9f, y = 12f)
            lineTo(x = 15f, y = 18f)
        }
    }
}

val KuvioIcons.ChevronLeft: ImageVector
    get() = ChevronLeftIcon

@PreviewLightDark
@Composable
private fun ChevronLeftIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.ChevronLeft)
}
