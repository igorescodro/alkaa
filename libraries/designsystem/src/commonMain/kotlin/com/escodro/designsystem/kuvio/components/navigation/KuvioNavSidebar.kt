package com.escodro.designsystem.kuvio.components.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.button.KuvioButton
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Add
import com.escodro.designsystem.kuvio.icons.Categories
import com.escodro.designsystem.kuvio.icons.Home
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.icons.Search
import com.escodro.designsystem.kuvio.icons.Settings
import com.escodro.designsystem.kuvio.modifier.kuvioChromeSurface
import com.escodro.designsystem.kuvio.modifier.kuvioLensSurface
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.resources.Res
import com.escodro.resources.home_title_categories
import com.escodro.resources.home_title_search
import com.escodro.resources.home_title_settings
import com.escodro.resources.home_title_tasks
import com.escodro.resources.task_cd_add_task
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val SidebarWidth = 240.dp
private val SidebarInnerPadding = 16.dp
private val SidebarSectionSpacing = 20.dp
private val SidebarItemHeight = 44.dp
private val SidebarItemSpacing = 4.dp
private val SidebarItemStep = SidebarItemHeight + SidebarItemSpacing
private val SidebarFooterTopPadding = 12.dp
private val SidebarOuterShape = RoundedCornerShape(24.dp)
private val SidebarLensShape = RoundedCornerShape(14.dp)

@Suppress("LongParameterList")
@Composable
fun <T> KuvioNavSidebar(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemSelect: (T) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    addButtonText: String = stringResource(Res.string.task_cd_add_task),
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val colors = KuvioTheme.colors

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .width(SidebarWidth)
            .fillMaxHeight()
            .kuvioChromeSurface(isDark = colors.isDark, shape = SidebarOuterShape)
            .padding(SidebarInnerPadding),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(SidebarSectionSpacing),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (header != null) {
                header()
            }
            KuvioButton(
                text = addButtonText,
                onClick = onAddClick,
                startIcon = KuvioIcons.Add,
                modifier = Modifier.fillMaxWidth(),
            )
            KuvioNavSidebarList(
                navItems = navItems,
                navSelectedKey = navSelectedKey,
                onNavItemSelect = onNavItemSelect,
            )
        }
        if (footer != null) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = colors.outlineVariant)
                Box(modifier = Modifier.padding(top = SidebarFooterTopPadding)) {
                    footer()
                }
            }
        }
    }
}

@Composable
private fun <T> KuvioNavSidebarList(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemSelect: (T) -> Unit,
) {
    val colors = KuvioTheme.colors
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

    val activeIndex = if (isDragging) lensIndex.value.roundToInt() else selectedIndex

    Box(modifier = Modifier.fillMaxWidth()) {
        if (navItems.isNotEmpty() && selectedIndex >= 0) {
            Box(
                modifier = Modifier
                    .offset {
                        val y = (SidebarItemStep.toPx() * lensIndex.value).roundToInt()
                        IntOffset(x = 0, y = y)
                    }
                    .fillMaxWidth()
                    .height(SidebarItemHeight)
                    .kuvioLensSurface(
                        isDark = colors.isDark,
                        accentColor = colors.primary,
                        shape = SidebarLensShape,
                    ),
            )
        }
        KuvioNavSidebarItemsColumn(
            navItems = navItems,
            activeIndex = activeIndex,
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

@Composable
private fun <T> KuvioNavSidebarItemsColumn(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    activeIndex: Int,
    lensIndex: Animatable<Float, AnimationVector1D>,
    onDragStateChange: (Boolean) -> Unit,
    onSelectItem: (KuvioNavigationItem<T>) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val stepPx = with(LocalDensity.current) { SidebarItemStep.toPx() }
    val currentItems by rememberUpdatedState(navItems)
    val currentOnDragStateChange by rememberUpdatedState(onDragStateChange)
    val currentOnSelectItem by rememberUpdatedState(onSelectItem)

    Column(
        verticalArrangement = Arrangement.spacedBy(SidebarItemSpacing),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(navItems.size, stepPx) {
                if (currentItems.size > 1 && stepPx > 0f) {
                    detectKuvioLensDrag(
                        orientation = Orientation.Vertical,
                        itemCount = currentItems.size,
                        stepPx = stepPx,
                        lensIndex = lensIndex,
                        scope = scope,
                        haptic = haptic,
                        onDragStateChange = { dragging -> currentOnDragStateChange(dragging) },
                        onSelectIndex = { index ->
                            val target = currentItems.getOrNull(index)
                            if (target != null) currentOnSelectItem(target)
                        },
                    )
                }
            }
            .selectableGroup(),
    ) {
        navItems.forEachIndexed { index, item ->
            KuvioNavSidebarItem(
                item = item,
                isSelected = index == activeIndex,
                onItemSelect = { onSelectItem(item) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SidebarItemHeight),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioNavSidebarPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            val items = persistentListOf(
                KuvioNavigationItem(
                    key = "home",
                    title = Res.string.home_title_tasks,
                    icon = KuvioIcons.Home,
                ),
                KuvioNavigationItem(
                    key = "categories",
                    title = Res.string.home_title_categories,
                    icon = KuvioIcons.Categories,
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

            KuvioNavSidebar(
                navItems = items,
                navSelectedKey = currentItem,
                onNavItemSelect = { item -> currentItem = item },
                onAddClick = {},
                header = {
                    Column {
                        Text(
                            text = "Alkaa",
                            style = KuvioTheme.typography.titleLarge,
                            color = KuvioTheme.colors.onSurface,
                        )
                        Text(
                            text = "Tasks & reminders",
                            style = KuvioTheme.typography.labelSmall,
                            color = KuvioTheme.colors.onSurfaceMuted,
                        )
                    }
                },
                footer = {
                    Text(
                        text = "v3.0",
                        style = KuvioTheme.typography.labelSmall,
                        color = KuvioTheme.colors.onSurfaceMuted,
                    )
                },
                modifier = Modifier
                    .height(720.dp)
                    .padding(20.dp),
            )
        }
    }
}
