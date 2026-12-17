package com.escodro.designsystem.kuvio.components.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.annotation.PreviewExpandedLightDark
import com.escodro.designsystem.annotation.PreviewMediumLightDark
import com.escodro.designsystem.kuvio.components.surface.BottomScrollScrim
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasStyle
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
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

private val BottomBarClearance = 96.dp
private val NavigationOuterPadding = 16.dp

@Suppress("LongParameterList")
@Composable
fun <T> KuvioNavigationScaffold(
    layout: KuvioNavigationLayout,
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemSelect: (T) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KuvioCanvasStyle = KuvioCanvasStyle.Ambient,
    showNavigation: Boolean = true,
    sidebarHeader: (@Composable () -> Unit)? = null,
    sidebarFooter: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    KuvioCanvasSurface(
        modifier = modifier.fillMaxSize(),
        style = style,
    ) {
        val activeSideLayout = rememberActiveSideLayout(layout = layout)
        val navBarBottom =
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val isBottomBarVisible = showNavigation && !layout.isSideNavigation

        val animatedBottomPadding by animateDpAsState(
            targetValue = if (isBottomBarVisible) {
                navBarBottom + BottomBarClearance
            } else {
                navBarBottom
            },
            label = "nav_bottom_padding",
        )

        Row(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = showNavigation && layout.isSideNavigation,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally(),
            ) {
                SidebarLayout(
                    activeSideLayout = activeSideLayout,
                    navItems = navItems,
                    navSelectedKey = navSelectedKey,
                    onNavItemSelect = onNavItemSelect,
                    onAddClick = onAddClick,
                    sidebarHeader = sidebarHeader,
                    sidebarFooter = sidebarFooter,
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                content(PaddingValues(bottom = animatedBottomPadding))

                BottomBar(
                    visible = isBottomBarVisible,
                    navItems = navItems,
                    navSelectedKey = navSelectedKey,
                    onNavItemSelect = onNavItemSelect,
                    onAddClick = onAddClick,
                )
            }
        }
    }
}

@Composable
private fun rememberActiveSideLayout(layout: KuvioNavigationLayout): KuvioNavigationLayout {
    var lastSideLayout by remember {
        mutableStateOf(
            if (layout.isSideNavigation) layout else KuvioNavigationLayout.Rail,
        )
    }
    SideEffect {
        if (layout.isSideNavigation) lastSideLayout = layout
    }
    return if (layout.isSideNavigation) layout else lastSideLayout
}

@Suppress("LongParameterList")
@Composable
private fun <T> SidebarLayout(
    activeSideLayout: KuvioNavigationLayout,
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemSelect: (T) -> Unit,
    onAddClick: () -> Unit,
    sidebarHeader: @Composable (() -> Unit)?,
    sidebarFooter: @Composable (() -> Unit)?,
) {
    AnimatedContent(
        targetState = activeSideLayout,
        transitionSpec = {
            fadeIn() togetherWith fadeOut() using SizeTransform(clip = false)
        },
        label = "nav_side_layout",
    ) { state ->
        if (state == KuvioNavigationLayout.Rail) {
            KuvioNavRail(
                navItems = navItems,
                navSelectedKey = navSelectedKey,
                onNavItemSelect = onNavItemSelect,
                onAddClick = onAddClick,
                modifier = Modifier.sideNavigationInsets(),
            )
        } else {
            KuvioNavSidebar(
                navItems = navItems,
                navSelectedKey = navSelectedKey,
                onNavItemSelect = onNavItemSelect,
                onAddClick = onAddClick,
                header = sidebarHeader,
                footer = sidebarFooter,
                modifier = Modifier.sideNavigationInsets(),
            )
        }
    }
}

@Composable
private fun <T> BoxScope.BottomBar(
    visible: Boolean,
    navItems: ImmutableList<KuvioNavigationItem<T>>,
    navSelectedKey: T,
    onNavItemSelect: (T) -> Unit,
    onAddClick: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
        modifier = Modifier.align(Alignment.BottomCenter),
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            BottomScrollScrim()
            KuvioBottomNavBar(
                navItems = navItems,
                navSelectedKey = navSelectedKey,
                onNavItemSelect = onNavItemSelect,
                onAddClick = onAddClick,
                modifier = Modifier.navigationBarsPadding()
                    .padding(all = NavigationOuterPadding),
            )
        }
    }
}

private fun Modifier.sideNavigationInsets(): Modifier = this
    .statusBarsPadding()
    .navigationBarsPadding()
    .padding(
        start = NavigationOuterPadding,
        top = NavigationOuterPadding,
        bottom = NavigationOuterPadding,
    )

@PreviewLightDark
@Composable
private fun KuvioNavScaffoldBarPreview() {
    NavScaffoldPreviewContent(
        layout = KuvioNavigationLayout.BottomBar,
        items = PreviewNavItems.filterNot { it.key == "categories" }.toImmutableList(),
    )
}

@PreviewMediumLightDark
@Composable
private fun KuvioNavScaffoldRailPreview() {
    NavScaffoldPreviewContent(
        layout = KuvioNavigationLayout.Rail,
        items = PreviewNavItems,
    )
}

@PreviewExpandedLightDark
@Composable
private fun KuvioNavScaffoldSidebarPreview() {
    NavScaffoldPreviewContent(
        layout = KuvioNavigationLayout.Sidebar,
        items = PreviewNavItems,
        sidebarHeader = {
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
        sidebarFooter = {
            Text(
                text = "v3.0",
                style = KuvioTheme.typography.labelSmall,
                color = KuvioTheme.colors.onSurfaceMuted,
            )
        },
    )
}

@Suppress("ComposableNestingDepth")
@Composable
private fun NavScaffoldPreviewContent(
    layout: KuvioNavigationLayout,
    items: ImmutableList<KuvioNavigationItem<String>>,
    sidebarHeader: (@Composable () -> Unit)? = null,
    sidebarFooter: (@Composable () -> Unit)? = null,
) {
    KuvioThemePreview {
        var currentItem by remember { mutableStateOf(items[0].key) }

        KuvioNavigationScaffold(
            layout = layout,
            navItems = items,
            navSelectedKey = currentItem,
            onNavItemSelect = { item -> currentItem = item },
            onAddClick = {},
            sidebarHeader = sidebarHeader,
            sidebarFooter = sidebarFooter,
            modifier = Modifier.fillMaxSize(),
        ) { paddingValues ->
            LazyColumn(
                contentPadding = paddingValues,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
            ) {
                items(count = 14) { index ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            Text(text = "Task item ${index + 1}")
                        }
                    }
                }
            }
        }
    }
}

private val PreviewNavItems = persistentListOf(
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
