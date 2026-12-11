package com.escodro.designsystem.kuvio.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.tooling.preview.PreviewLightDark

@Suppress("UnnamedParameterUse", "NamedArguments")
private val SettingsIcon: ImageVector by lazy {
    kuvioIcon(name = "Settings") {
        kuvioPath(strokeWidth = 1.9f) {
            moveTo(x = 15f, y = 12f)
            gearArc(r = 3f, dx = -6f, dy = 0f, largeArc = true, sweep = true)
            gearArc(r = 3f, dx = 6f, dy = 0f, largeArc = true, sweep = true)
            close()
        }
        kuvioPath(strokeWidth = 1.9f) {
            moveTo(x = 19.4f, y = 15f)
            gearArc(r = 1.65f, dx = 0.33f, dy = 1.82f)
            lineToRelative(dx = 0.06f, dy = 0.06f)
            gearArc(r = 2f, dx = -2.83f, dy = 2.83f, largeArc = true, sweep = true)
            lineToRelative(dx = -0.06f, dy = -0.06f)
            gearArc(r = 1.65f, dx = -1.82f, dy = -0.33f)
            gearArc(r = 1.65f, dx = -1f, dy = 1.51f)
            verticalLineTo(y = 21f)
            gearArc(r = 2f, dx = -4f, dy = 0f, largeArc = true, sweep = true)
            verticalLineToRelative(dy = -0.09f)
            arcTo(1.65f, 1.65f, 0f, isMoreThanHalf = false, isPositiveArc = false, 9f, 19.4f)
            gearArc(r = 1.65f, dx = -1.82f, dy = 0.33f)
            lineToRelative(dx = -0.06f, dy = 0.06f)
            gearArc(r = 2f, dx = -2.83f, dy = -2.83f, largeArc = true, sweep = true)
            lineToRelative(dx = 0.06f, dy = -0.06f)
            gearArc(r = 1.65f, dx = 0.33f, dy = -1.82f)
            gearArc(r = 1.65f, dx = -1.51f, dy = -1f)
            horizontalLineTo(x = 3f)
            gearArc(r = 2f, dx = 0f, dy = -4f, largeArc = true, sweep = true)
            horizontalLineToRelative(dx = 0.09f)
            arcTo(1.65f, 1.65f, 0f, isMoreThanHalf = false, isPositiveArc = false, 4.6f, 9f)
            gearArc(r = 1.65f, dx = -0.33f, dy = -1.82f)
            lineToRelative(dx = -0.06f, dy = -0.06f)
            gearArc(r = 2f, dx = 2.83f, dy = -2.83f, largeArc = true, sweep = true)
            lineToRelative(dx = 0.06f, dy = 0.06f)
            gearArc(r = 1.65f, dx = 1.82f, dy = 0.33f)
            horizontalLineTo(x = 9f)
            gearArc(r = 1.65f, dx = 1f, dy = -1.51f)
            verticalLineTo(y = 3f)
            gearArc(r = 2f, dx = 4f, dy = 0f, largeArc = true, sweep = true)
            verticalLineToRelative(dy = 0.09f)
            gearArc(r = 1.65f, dx = 1f, dy = 1.51f)
            gearArc(r = 1.65f, dx = 1.82f, dy = -0.33f)
            lineToRelative(dx = 0.06f, dy = -0.06f)
            gearArc(r = 2f, dx = 2.83f, dy = 2.83f, largeArc = true, sweep = true)
            lineToRelative(dx = -0.06f, dy = 0.06f)
            gearArc(r = 1.65f, dx = -0.33f, dy = 1.82f)
            verticalLineTo(y = 9f)
            curveToRelative(dx1 = 0.26f, dy1 = 0.6f, dx2 = 0.85f, dy2 = 1f, dx3 = 1.51f, dy3 = 1f)
            horizontalLineTo(x = 21f)
            gearArc(r = 2f, dx = 0f, dy = 4f, largeArc = true, sweep = true)
            horizontalLineToRelative(dx = -0.09f)
            gearArc(r = 1.65f, dx = -1.51f, dy = 1f)
            close()
        }
    }
}

val KuvioIcons.Settings: ImageVector
    get() = SettingsIcon

private fun PathBuilder.gearArc(
    r: Float,
    dx: Float,
    dy: Float,
    largeArc: Boolean = false,
    sweep: Boolean = false,
) {
    arcToRelative(
        a = r,
        b = r,
        theta = 0f,
        isMoreThanHalf = largeArc,
        isPositiveArc = sweep,
        dx1 = dx,
        dy1 = dy,
    )
}

@PreviewLightDark
@Composable
private fun SettingsIconPreview() {
    KuvioIconPreview(icon = KuvioIcons.Settings)
}
