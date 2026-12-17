package com.escodro.designsystem.kuvio.components.button

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Add
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.modifier.kuvioAccentSurface
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val ButtonMinSize = 48.dp
private val ButtonHorizontalPadding = 16.dp
private val ButtonVerticalPadding = 12.dp
private val ButtonContentSpacing = 8.dp
private val ButtonIconSize = 18.dp
private val ButtonShape = RoundedCornerShape(16.dp)

@Composable
fun KuvioButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    startIcon: ImageVector? = null,
) {
    val colors = KuvioTheme.colors

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = ButtonMinSize, minHeight = ButtonMinSize)
            .kuvioAccentSurface(
                colors = colors,
                shape = ButtonShape,
                enabled = enabled,
            )
            .clickable(role = Role.Button, enabled = enabled, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = ButtonHorizontalPadding,
                vertical = ButtonVerticalPadding,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                space = ButtonContentSpacing,
                alignment = Alignment.CenterHorizontally,
            ),
        ) {
            startIcon?.let { icon ->
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(ButtonIconSize),
                )
            }
            Text(
                text = text,
                style = KuvioTheme.typography.titleMedium,
                color = colors.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioButtonPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                KuvioButton(
                    text = "Add Task",
                    onClick = {},
                    startIcon = KuvioIcons.Add,
                    modifier = Modifier.width(160.dp),
                )
                KuvioButton(
                    text = "Save",
                    onClick = {},
                    modifier = Modifier.width(160.dp),
                )
                KuvioButton(
                    text = "Disabled",
                    onClick = {},
                    startIcon = KuvioIcons.Add,
                    enabled = false,
                    modifier = Modifier.width(160.dp),
                )
            }
        }
    }
}
