package com.escodro.home.kuvio.presentation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.escodro.appstate.AlkaaAppState
import com.escodro.designsystem.kuvio.components.navigation.KuvioNavigationItem
import com.escodro.designsystem.kuvio.components.navigation.KuvioNavigationScaffold
import com.escodro.designsystem.kuvio.layout.KuvioWindowSize
import com.escodro.home.kuvio.extension.toKuvioNavigationList
import com.escodro.navigation.compose.Navigation
import com.escodro.navigationapi.controller.NavEventController
import com.escodro.navigationapi.destination.TopLevelDestinationsCompact
import com.escodro.navigationapi.destination.TopLevelDestinationsExpanded
import com.escodro.navigationapi.event.HomeEvent
import com.escodro.navigationapi.event.TaskEvent
import com.escodro.navigationapi.extension.getKuvioWindowSize
import com.escodro.navigationapi.marker.TopLevel
import kotlinx.collections.immutable.ImmutableList
import org.koin.compose.koinInject

@Composable
@NonRestartableComposable
fun HomeScreenV2(
    appState: AlkaaAppState,
    modifier: Modifier = Modifier,
) {
    HomeScreenV2Loader(
        appState = appState,
        modifier = modifier,
    )
}

@Composable
private fun HomeScreenV2Loader(
    appState: AlkaaAppState,
    modifier: Modifier = Modifier,
    navEventController: NavEventController = koinInject(),
) {
    val windowSize = currentWindowAdaptiveInfoV2().windowSizeClass.getKuvioWindowSize()
    val isSideNavigation = windowSize.isSideNavigation

    val destinations = if (isSideNavigation) {
        TopLevelDestinationsExpanded
    } else {
        TopLevelDestinationsCompact
    }

    val navItems = remember(isSideNavigation) { destinations.toKuvioNavigationList() }
    val setCurrentDestination = { destination: TopLevel ->
        navEventController.sendEvent(HomeEvent.OnTabClick(destination))
    }

    HomeScreenScaffold(
        appState = appState,
        windowSize = windowSize,
        navItems = navItems,
        onNavItemSelect = setCurrentDestination,
        onAddClick = { navEventController.sendEvent(TaskEvent.OnNewTaskClick) },
        modifier = modifier,
    )
}

@Suppress("LongParameterList")
@Composable
private fun HomeScreenScaffold(
    appState: AlkaaAppState,
    windowSize: KuvioWindowSize,
    navItems: ImmutableList<KuvioNavigationItem<TopLevel>>,
    onNavItemSelect: (TopLevel) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KuvioNavigationScaffold(
        windowSize = windowSize,
        navItems = navItems,
        navSelectedKey = appState.navBackStack.topLevelKey as TopLevel,
        onNavItemSelect = onNavItemSelect,
        onAddClick = onAddClick,
        modifier = modifier,
    ) { paddingValues ->
        Navigation(
            navBackStack = appState.navBackStack,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                ),
        )
    }
}
