package com.escodro.designsystem.kuvio.components.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.button.KuvioFab
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Categories
import com.escodro.designsystem.kuvio.icons.Home
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.icons.Search
import com.escodro.designsystem.kuvio.icons.Settings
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val RailWidth = 88.dp
private val RailInnerPadding = 8.dp
private val RailItemHeight = 60.dp
private val RailItemSpacing = 6.dp
private val RailItemStep = RailItemHeight + RailItemSpacing
private val RailOuterShape = RoundedCornerShape(32.dp)
private val RailLensShape = RoundedCornerShape(24.dp)

@Composable
fun <T> KuvioNavRail(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemSelect: (T) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxHeight(),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        KuvioNavRailCapsule(
            navItems = navItems,
            navSelectedKey = navSelectedKey,
            onNavItemSelect = onNavItemSelect,
        )
        KuvioFab(
            onClick = onAddClick,
            contentDescription = stringResource(Res.string.task_cd_add_task),
        )
    }
}

@Composable
private fun <T> KuvioNavRailCapsule(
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

    Box(
        modifier = Modifier
            .width(RailWidth)
            .kuvioChromeSurface(isDark = colors.isDark, shape = RailOuterShape)
            .padding(RailInnerPadding),
    ) {
        if (navItems.isNotEmpty() && selectedIndex >= 0) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(x = 0, y = (RailItemStep.toPx() * lensIndex.value).roundToInt())
                    }
                    .fillMaxWidth()
                    .height(RailItemHeight)
                    .kuvioLensSurface(
                        isDark = colors.isDark,
                        accentColor = colors.accent,
                        shape = RailLensShape,
                    ),
            )
        }
        KuvioNavRailItemsColumn(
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
private fun <T> KuvioNavRailItemsColumn(
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    activeIndex: Int,
    lensIndex: Animatable<Float, AnimationVector1D>,
    onDragStateChange: (Boolean) -> Unit,
    onSelectItem: (KuvioNavigationItem<T>) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val stepPx = with(LocalDensity.current) { RailItemStep.toPx() }
    val currentItems by rememberUpdatedState(navItems)
    val currentOnDragStateChange by rememberUpdatedState(onDragStateChange)
    val currentOnSelectItem by rememberUpdatedState(onSelectItem)

    Column(
        verticalArrangement = Arrangement.spacedBy(RailItemSpacing),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(navItems.size, stepPx) {
                if (currentItems.size > 1 && stepPx > 0f) {
                    detectRailLensDrag(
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
            KuvioNavRailItem(
                item = item,
                onItemSelect = { onSelectItem(item) },
                isSelected = index == activeIndex,
            )
        }
    }
}

@Suppress("LongParameterList")
private suspend fun PointerInputScope.detectRailLensDrag(
    itemCount: Int,
    stepPx: Float,
    lensIndex: Animatable<Float, AnimationVector1D>,
    scope: CoroutineScope,
    haptic: HapticFeedback,
    onDragStateChange: (Boolean) -> Unit,
    onSelectIndex: (Int) -> Unit,
) {
    val maxIndex = (itemCount - 1).toFloat()
    var dragIndex = lensIndex.value
    var lastHoveredIndex = dragIndex.roundToInt()

    detectVerticalDragGestures(
        onDragStart = {
            onDragStateChange(true)
            dragIndex = lensIndex.value
            lastHoveredIndex = dragIndex.roundToInt()
        },
        onDragEnd = {
            onDragStateChange(false)
            val clampedIndex = dragIndex.roundToInt().coerceIn(
                minimumValue = 0,
                maximumValue = itemCount - 1,
            )
            onSelectIndex(clampedIndex)
        },
        onDragCancel = { onDragStateChange(false) },
        onVerticalDrag = { change, dragAmount ->
            change.consume()
            dragIndex = (dragIndex + dragAmount / stepPx)
                .coerceIn(minimumValue = 0f, maximumValue = maxIndex)
            val target = dragIndex
            scope.launch { lensIndex.snapTo(target) }
            val hoveredIndex = dragIndex.roundToInt()
            if (hoveredIndex != lastHoveredIndex) {
                lastHoveredIndex = hoveredIndex
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
        },
    )
}

@Composable
private fun <T> KuvioNavRailItem(
    item: KuvioNavigationItem<T>,
    onItemSelect: (T) -> Unit,
    isSelected: Boolean,
) {
    val colors = KuvioTheme.colors
    val itemColor = if (isSelected) colors.accent else colors.inkSecondary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxWidth()
            .height(RailItemHeight)
            .selectable(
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
private fun KuvioNavRailPreview() {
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

            KuvioNavRail(
                navItems = items,
                navSelectedKey = currentItem,
                onNavItemSelect = { item -> currentItem = item },
                onAddClick = {},
                modifier = Modifier
                    .height(720.dp)
                    .padding(20.dp),
            )
        }
    }
}
