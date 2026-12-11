package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val AddIcon: ImageVector by lazy {
    kuvioIcon(name = "Add") {
        kuvioPath(strokeWidth = 2.4f) {
            moveTo(x = 12f, y = 5f)
            verticalLineToRelative(dy = 14f)
            moveTo(x = 5f, y = 12f)
            horizontalLineToRelative(dx = 14f)
        }
    }
}

val KuvioIcons.Add: ImageVector
    get() = AddIcon

@PreviewLightDark
@Composable
private fun AddIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.Add)
}
