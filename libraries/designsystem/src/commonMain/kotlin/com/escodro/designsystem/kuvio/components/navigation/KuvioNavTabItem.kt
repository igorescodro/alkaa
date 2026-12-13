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
import com.escodro.designsystem.kuvio.icons.Search
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.resources.Res
import com.escodro.resources.home_title_search
import com.escodro.resources.home_title_tasks
import org.jetbrains.compose.resources.stringResource

private val NavTabIconSize = 20.dp
private val NavTabContentSpacing = 2.dp

@Composable
internal fun <T> KuvioNavTabItem(
    item: KuvioNavigationItem<T>,
    isSelected: Boolean,
    onItemSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentSpacing: Dp = NavTabContentSpacing,
) {
    val colors = KuvioTheme.colors
    val itemColor = if (isSelected) colors.accent else colors.inkSecondary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = contentSpacing,
            alignment = Alignment.CenterVertically,
        ),
        modifier = modifier.selectable(
            role = Role.Tab,
            selected = isSelected,
            interactionSource = null,
            indication = null,
            onClick = { onItemSelect(item.key) },
        ),
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = itemColor,
            modifier = Modifier.size(NavTabIconSize),
        )
        Text(
            text = stringResource(item.title),
            color = itemColor,
            style = KuvioTheme.typography.label,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewLightDark
@Composable
private fun KuvioNavTabItemPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                KuvioNavTabItem(
                    item = KuvioNavigationItem(
                        key = "home",
                        title = Res.string.home_title_tasks,
                        icon = KuvioIcons.Home,
                    ),
                    isSelected = true,
                    onItemSelect = {},
                )
                KuvioNavTabItem(
                    item = KuvioNavigationItem(
                        key = "search",
                        title = Res.string.home_title_search,
                        icon = KuvioIcons.Search,
                    ),
                    isSelected = false,
                    onItemSelect = {},
                )
            }
        }
    }
}
