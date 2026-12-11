package com.escodro.designsystem.kuvio.components.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.button.KuvioFab
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Home
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.icons.Search
import com.escodro.designsystem.kuvio.icons.Settings
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.resources.Res
import com.escodro.resources.home_title_search
import com.escodro.resources.home_title_settings
import com.escodro.resources.home_title_tasks
import com.escodro.resources.task_cd_add_task
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val ChromeLightTop = Color(0xFFEFF3FA)
private val ChromeLightBottom = Color(0xFFE7EDF8)
private val ChromeDarkTop = Color(0xFF262D3F)
private val ChromeDarkBottom = Color(0xFF1B202E)
private val LensLightTop = Color(0xFFFFFFFF)
private val LensLightBottom = Color(0xFFE6F0FD)
private val LensDarkTop = Color(0xFF474E5E)
private val LensDarkBottom = Color(0xFF323846)

@Composable
fun <T> KuvioBottomNavBar(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemClick: (T) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
    ) {
        KuvioNavPill(
            navItems = navItems,
            navSelectedKey = navSelectedKey,
            onNavItemClick = onNavItemClick,
        )
        Spacer(modifier = Modifier.width(16.dp))
        KuvioFab(
            onClick = onAddClick,
            contentDescription = stringResource(Res.string.task_cd_add_task),
        )
    }
}

@Composable
private fun <T> RowScope.KuvioNavPill(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemClick: (T) -> Unit,
) {
    val isDark = KuvioTheme.colors.isDark
    val selectedIndex = navItems.indexOfFirst { it.key == navSelectedKey }
    val animatedIndex = animateFloatAsState(
        targetValue = selectedIndex.coerceAtLeast(0).toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "nav_lens_offset",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxHeight()
            .weight(1f)
            .shadow(elevation = 16.dp, shape = CircleShape)
            .clip(shape = CircleShape)
            .background(chromePillBackground(isDark = isDark))
            .border(width = 1.dp, brush = chromePillBorder(isDark = isDark), shape = CircleShape)
            .padding(4.dp),
    ) {
        if (navItems.isNotEmpty() && selectedIndex >= 0) {
            val itemWidth = maxWidth / navItems.size
            NavSelectionLens(
                width = itemWidth,
                offsetX = { (itemWidth.toPx() * animatedIndex.value).roundToInt() },
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .selectableGroup(),
        ) {
            navItems.forEach { item ->
                KuvioBottomNavItem(
                    item = item,
                    onItemClick = onNavItemClick,
                    isSelected = item.key == navSelectedKey,
                )
            }
        }
    }
}

private fun chromePillBackground(isDark: Boolean): Brush = if (isDark) {
    Brush.verticalGradient(colors = listOf(ChromeDarkTop, ChromeDarkBottom))
} else {
    Brush.verticalGradient(colors = listOf(ChromeLightTop, ChromeLightBottom))
}

private fun chromePillBorder(isDark: Boolean): Brush = if (isDark) {
    Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.08f),
        ),
    )
} else {
    Brush.verticalGradient(
        colors = listOf(
            Color.White,
            Color.White.copy(alpha = 0.65f),
        ),
    )
}

@Composable
private fun NavSelectionLens(
    width: Dp,
    offsetX: Density.() -> Int,
) {
    val colors = KuvioTheme.colors
    val lensBrush = if (colors.isDark) {
        Brush.verticalGradient(colors = listOf(LensDarkTop, LensDarkBottom))
    } else {
        Brush.verticalGradient(colors = listOf(LensLightTop, LensLightBottom))
    }
    val borderBrush = if (colors.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f),
                Color.Transparent,
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                LensLightTop,
                colors.accent.copy(alpha = 0.14f),
            ),
        )
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(x = offsetX(), y = 0) }
            .width(width)
            .fillMaxHeight()
            .shadow(
                elevation = if (colors.isDark) 6.dp else 4.dp,
                shape = CircleShape,
                ambientColor = if (colors.isDark) Color.Black else colors.accent,
                spotColor = if (colors.isDark) Color.Black else colors.accent,
            )
            .clip(CircleShape)
            .background(lensBrush)
            .border(width = 1.dp, brush = borderBrush, shape = CircleShape),
    )
}

@Composable
private fun <T> RowScope.KuvioBottomNavItem(
    item: KuvioNavigationItem<T>,
    onItemClick: (T) -> Unit,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = KuvioTheme.colors
    val itemColor = if (isSelected) colors.accent else colors.inkSecondary

    Column(
        modifier = modifier
            .fillMaxHeight()
            .weight(1f)
            .selectable(
                role = Role.Tab,
                selected = isSelected,
                interactionSource = null,
                indication = null,
                onClick = { onItemClick(item.key) },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = itemColor,
            modifier = Modifier.size(20.dp),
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
private fun KuvioBottomNavBarPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            val items = persistentListOf(
                KuvioNavigationItem(
                    key = "home",
                    title = Res.string.home_title_tasks,
                    icon = KuvioIcons.Home,
                ),
                KuvioNavigationItem(
                    key = "search",
                    title = Res.string.home_title_search,
                    icon = KuvioIcons.Search,
                ),
                KuvioNavigationItem(
                    key = "settings",
                    title = Res.string.home_title_settings,
                    icon = KuvioIcons.Settings,
                ),
            )

            var currentItem by remember { mutableStateOf(items[0].key) }

            KuvioBottomNavBar(
                navItems = items,
                navSelectedKey = currentItem,
                onNavItemClick = { item -> currentItem = item },
                onAddClick = {},
                modifier = Modifier.padding(24.dp),
            )
        }
    }
}
