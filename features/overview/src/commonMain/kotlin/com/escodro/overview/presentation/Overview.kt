package com.escodro.overview.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.escodro.designsystem.kuvio.components.surface.KuvioScaffold
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

/**
 * Alkaa Overview Section.
 */
@Composable
@NonRestartableComposable
fun OverviewSection(
    modifier: Modifier = Modifier,
) {
    OverviewLoader(modifier = modifier)
}

@Composable
@NonRestartableComposable
private fun OverviewLoader(
    modifier: Modifier = Modifier,
) {
    OverviewScaffold(modifier = modifier)
}

@Composable
private fun OverviewScaffold(
    modifier: Modifier = Modifier,
) {
    KuvioScaffold(modifier = modifier) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        )
    }
}

@PreviewLightDark
@Composable
private fun OverviewPreview() {
    KuvioThemePreview {
        OverviewScaffold()
    }
}
