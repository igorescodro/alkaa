package com.escodro.designsystem.kuvio.components.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.button.KuvioFab
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Home
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.icons.Search
import com.escodro.designsystem.kuvio.icons.Settings
import com.escodro.designsystem.kuvio.modifier.kuvioChromeSurface
import com.escodro.designsystem.kuvio.modifier.kuvioLensSurface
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

private val NavBarHeight = 64.dp
private val NavBarFabSpacing = 16.dp
private val NavPillInnerPadding = 4.dp
private val NavPillShape = CircleShape

@Composable
fun <T> KuvioBottomNavBar(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemSelect: (T) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(NavBarHeight),
    ) {
        KuvioNavPill(
            navItems = navItems,
            navSelectedKey = navSelectedKey,
            onNavItemSelect = onNavItemSelect,
        )
        Spacer(modifier = Modifier.width(NavBarFabSpacing))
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
    onNavItemSelect: (T) -> Unit,
) {
    val isDark = KuvioTheme.colors.isDark
    val selectedIndex = navItems.indexOfFirst { it.key == navSelectedKey }
    val lensIndex = remember { Animatable(selectedIndex.coerceAtLeast(0).toFloat()) }
    var isDragging by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndex, isDragging) {
        if (!isDragging && selectedIndex >= 0) {
            lensIndex.animateTo(
                targetValue = selectedIndex.toFloat(),
                animationSpec = KuvioLensSpring,
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxHeight()
            .weight(1f)
            .kuvioChromeSurface(isDark = isDark, shape = NavPillShape)
            .padding(NavPillInnerPadding),
    ) {
        val itemWidth = if (navItems.isNotEmpty()) maxWidth / navItems.size else 0.dp
        val activeIndex = if (isDragging) lensIndex.value.roundToInt() else selectedIndex

        if (navItems.isNotEmpty() && selectedIndex >= 0) {
            NavSelectionLens(
                width = itemWidth,
                offsetX = { (itemWidth.toPx() * lensIndex.value).roundToInt() },
            )
        }
        KuvioNavItemsRow(
            navItems = navItems,
            activeIndex = activeIndex,
            itemWidth = itemWidth,
            lensIndex = lensIndex,
            onDragStateChange = { dragging -> isDragging = dragging },
            onSelectItem = { item ->
                if (item.key != navSelectedKey) {
                    onNavItemSelect(item.key)
                }
            },
        )
    }
}

@Suppress("LongParameterList")
@Composable
private fun <T> KuvioNavItemsRow(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    activeIndex: Int,
    itemWidth: Dp,
    lensIndex: Animatable<Float, AnimationVector1D>,
    onDragStateChange: (Boolean) -> Unit,
    onSelectItem: (KuvioNavigationItem<T>) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val itemWidthPx = with(LocalDensity.current) { itemWidth.toPx() }
    val currentItems by rememberUpdatedState(navItems)
    val currentOnDragStateChange by rememberUpdatedState(onDragStateChange)
    val currentOnSelectItem by rememberUpdatedState(onSelectItem)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(navItems.size, itemWidthPx, isRtl) {
                if (currentItems.size > 1 && itemWidthPx > 0f) {
                    detectKuvioLensDrag(
                        orientation = Orientation.Horizontal,
                        itemCount = currentItems.size,
                        stepPx = itemWidthPx,
                        lensIndex = lensIndex,
                        scope = scope,
                        haptic = haptic,
                        onDragStateChange = { dragging -> currentOnDragStateChange(dragging) },
                        onSelectIndex = { index ->
                            val target = currentItems.getOrNull(index)
                            if (target != null) currentOnSelectItem(target)
                        },
                        isRtl = isRtl,
                    )
                }
            }
            .selectableGroup(),
    ) {
        navItems.forEachIndexed { index, item ->
            KuvioNavTabItem(
                item = item,
                isSelected = index == activeIndex,
                onItemSelect = { onSelectItem(item) },
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f),
            )
        }
    }
}

@Composable
private fun NavSelectionLens(
    width: Dp,
    offsetX: Density.() -> Int,
) {
    val colors = KuvioTheme.colors
    Box(
        modifier = Modifier
            .offset { IntOffset(x = offsetX(), y = 0) }
            .width(width)
            .fillMaxHeight()
            .kuvioLensSurface(
                isDark = colors.isDark,
                accentColor = colors.primary,
                shape = NavPillShape,
            ),
    )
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
                onNavItemSelect = { item -> currentItem = item },
                onAddClick = {},
                modifier = Modifier.padding(24.dp),
            )
        }
    }
}
