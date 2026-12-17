package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val CheckIcon: ImageVector by lazy {
    kuvioIcon(name = "Check") {
        kuvioPath(strokeWidth = 2.4f) {
            moveTo(x = 5f, y = 12.5f)
            lineTo(x = 9.5f, y = 17f)
            lineTo(x = 19f, y = 7.5f)
        }
    }
}

val KuvioIcons.Check: ImageVector
    get() = CheckIcon

@PreviewLightDark
@Composable
private fun CheckIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.Check)
}
