package com.escodro.designsystem.kuvio.components.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Home
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.resources.Res
import com.escodro.resources.home_title_tasks
import org.jetbrains.compose.resources.stringResource

private val NavSidebarIconSize = 20.dp
private val NavSidebarContentSpacing = 12.dp

@Composable
internal fun <T> KuvioNavSidebarItem(
    item: KuvioNavigationItem<T>,
    isSelected: Boolean,
    onItemSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentSpacing: Dp = NavSidebarContentSpacing,
) {
    val colors = KuvioTheme.colors
    val itemColor = if (isSelected) colors.accent else colors.inkSecondary

    Row(
        horizontalArrangement = Arrangement.spacedBy(
            space = contentSpacing,
            alignment = Alignment.Start,
        ),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.selectable(
            role = Role.Tab,
            selected = isSelected,
            interactionSource = null,
            indication = null,
            onClick = { onItemSelect(item.key) },
        ).padding(horizontal = 12.dp),
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = itemColor,
            modifier = Modifier.size(NavSidebarIconSize),
        )
        Text(
            text = stringResource(item.title),
            color = itemColor,
            style = KuvioTheme.typography.buttonText,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewLightDark
@Composable
private fun KuvioNavSidebarItemPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                KuvioNavSidebarItem(
                    item = KuvioNavigationItem(
                        key = "home",
                        title = Res.string.home_title_tasks,
                        icon = KuvioIcons.Home,
                    ),
                    isSelected = true,
                    onItemSelect = {},
                )

                KuvioNavSidebarItem(
                    item = KuvioNavigationItem(
                        key = "home",
                        title = Res.string.home_title_tasks,
                        icon = KuvioIcons.Home,
                    ),
                    isSelected = false,
                    onItemSelect = {},
                )
            }
        }
    }
}
