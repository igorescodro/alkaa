package com.escodro.designsystem.kuvio.components.button

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Check
import com.escodro.designsystem.kuvio.icons.ChevronLeft
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.modifier.kuvioChromeSurface
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val PillMinSize = 36.dp
private val PillStartWithIconPadding = 12.dp
private val PillHorizontalPadding = 16.dp
private val PillVerticalPadding = 8.dp
private val PillContentSpacing = 4.dp
private val PillIconSize = 16.dp
private const val DisabledAlpha = 0.5f

@Suppress("LongParameterList")
@Composable
fun KuvioPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    startIcon: ImageVector? = null,
    contentColor: Color = KuvioTheme.colors.onSurface,
    enabled: Boolean = true,
) {
    val colors = KuvioTheme.colors
    val startPadding = if (startIcon != null) PillStartWithIconPadding else PillHorizontalPadding

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = PillMinSize, minHeight = PillMinSize)
            .alpha(if (enabled) 1f else DisabledAlpha)
            .kuvioChromeSurface(
                isDark = colors.isDark,
                shape = CircleShape,
            )
            .clickable(role = Role.Button, enabled = enabled, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(
                start = startPadding,
                end = PillHorizontalPadding,
                top = PillVerticalPadding,
                bottom = PillVerticalPadding,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                space = PillContentSpacing,
                alignment = Alignment.CenterHorizontally,
            ),
        ) {
            startIcon?.let { icon ->
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(PillIconSize),
                )
            }
            Text(
                text = text,
                style = KuvioTheme.typography.titleSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioPillButtonPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                KuvioPillButton(
                    text = "Home",
                    startIcon = KuvioIcons.ChevronLeft,
                    onClick = {},
                )
                KuvioPillButton(
                    text = "Edit",
                    onClick = {},
                )
                KuvioPillButton(
                    text = "Mark done",
                    startIcon = KuvioIcons.Check,
                    contentColor = KuvioTheme.colors.primary,
                    onClick = {},
                )
            }
        }
    }
}
