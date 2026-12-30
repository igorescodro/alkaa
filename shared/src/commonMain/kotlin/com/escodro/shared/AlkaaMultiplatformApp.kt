package com.escodro.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.escodro.appstate.AlkaaAppState
import com.escodro.appstate.rememberAlkaaAppState
import com.escodro.designsystem.featuregate.KuvioFeatureGate
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.theme.AlkaaTheme
import com.escodro.home.kuvio.presentation.HomeScreenV2
import com.escodro.home.presentation.Home
import com.escodro.navigationapi.destination.HomeDestination
import com.escodro.shared.model.AppThemeOptions
import org.koin.compose.koinInject

@Composable
fun AlkaaMultiplatformApp(
    modifier: Modifier = Modifier,
    appState: AlkaaAppState = rememberAlkaaAppState(
        startDestination = if (KuvioFeatureGate.IS_ENABLED) {
            HomeDestination.Overview
        } else {
            HomeDestination.TaskList
        },
    ),
) {
    if (KuvioFeatureGate.IS_ENABLED) {
        KuvioTheme(isDarkTheme = rememberIsDarkTheme()) {
            HomeScreenV2(
                appState = appState,
                modifier = modifier,
            )
        }
    } else {
        AlkaaTheme(isDarkTheme = rememberIsDarkTheme()) {
            Home(
                appState = appState,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun rememberIsDarkTheme(viewModel: AppViewModel = koinInject()): Boolean {
    val isSystemDarkTheme = isSystemInDarkTheme()

    val theme by remember(viewModel) {
        viewModel.loadCurrentTheme()
    }.collectAsState(initial = AppThemeOptions.SYSTEM)

    val isDarkTheme = when (theme) {
        AppThemeOptions.LIGHT -> false
        AppThemeOptions.DARK -> true
        AppThemeOptions.SYSTEM -> isSystemDarkTheme
    }
    return isDarkTheme
}
