package com.escodro.designsystem.kuvio.components.button

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Add
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.modifier.kuvioAccentSurface
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val FabSize = 64.dp
private val FabIconSize = 32.dp

@Composable
fun KuvioFab(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = KuvioIcons.Add,
) {
    val colors = KuvioTheme.colors

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(FabSize)
            .kuvioAccentSurface(
                colors = colors,
                shape = CircleShape,
            )
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.onPrimary,
            modifier = Modifier.size(FabIconSize),
        )
    }
}

@PreviewLightDark
@Composable
private fun KuvioFabPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            KuvioFab(
                onClick = {},
                contentDescription = "Add",
                modifier = Modifier.padding(24.dp),
            )
        }
    }
}
