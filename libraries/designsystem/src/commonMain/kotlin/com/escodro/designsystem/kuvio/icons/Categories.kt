package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val CategoriesIcon: ImageVector by lazy {
    kuvioIcon(name = "Categories") {
        kuvioPath {
            roundedSquare(x = 3f, y = 3f, size = 7.5f, radius = 2f)
            roundedSquare(x = 13.5f, y = 3f, size = 7.5f, radius = 2f)
            roundedSquare(x = 3f, y = 13.5f, size = 7.5f, radius = 2f)
            roundedSquare(x = 13.5f, y = 13.5f, size = 7.5f, radius = 2f)
        }
    }
}

val KuvioIcons.Categories: ImageVector
    get() = CategoriesIcon

private fun PathBuilder.roundedSquare(
    x: Float,
    y: Float,
    size: Float,
    radius: Float,
) {
    moveTo(x = x + radius, y = y)
    horizontalLineTo(x = x + size - radius)
    arcToRelative(
        a = radius,
        b = radius,
        theta = 0f,
        isMoreThanHalf = false,
        isPositiveArc = true,
        dx1 = radius,
        dy1 = radius,
    )
    verticalLineTo(y = y + size - radius)
    arcToRelative(
        a = radius,
        b = radius,
        theta = 0f,
        isMoreThanHalf = false,
        isPositiveArc = true,
        dx1 = -radius,
        dy1 = radius,
    )
    horizontalLineTo(x = x + radius)
    arcToRelative(
        a = radius,
        b = radius,
        theta = 0f,
        isMoreThanHalf = false,
        isPositiveArc = true,
        dx1 = -radius,
        dy1 = -radius,
    )
    verticalLineTo(y = y + radius)
    arcToRelative(
        a = radius,
        b = radius,
        theta = 0f,
        isMoreThanHalf = false,
        isPositiveArc = true,
        dx1 = radius,
        dy1 = -radius,
    )
    close()
}

@PreviewLightDark
@Composable
private fun CategoriesIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.Categories)
}
