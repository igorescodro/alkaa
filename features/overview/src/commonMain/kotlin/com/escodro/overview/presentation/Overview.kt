package com.escodro.overview.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.escodro.designsystem.annotation.PreviewExpandedLightDark
import com.escodro.designsystem.annotation.PreviewMediumLightDark
import com.escodro.designsystem.kuvio.components.card.KuvioAllCategoriesCard
import com.escodro.designsystem.kuvio.components.surface.KuvioScaffold
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.navigationapi.extension.isSinglePane
import com.escodro.overview.extension.asString
import com.escodro.overview.extension.plus
import com.escodro.overview.presentation.components.OverviewCategoryGrid
import com.escodro.overview.presentation.components.OverviewHeader
import com.escodro.resources.Res
import com.escodro.resources.overview_categories_all_cta
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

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
private fun OverviewLoader(
    modifier: Modifier = Modifier,
    viewModel: OverviewViewModel = koinViewModel(),
) {
    val state by viewModel.loadOverview()
        .collectAsStateWithLifecycle(initialValue = OverviewViewState.Loading)

    val isSinglePane = currentWindowAdaptiveInfoV2().windowSizeClass.isSinglePane()

    OverviewScaffold(
        state = state,
        isSinglePane = isSinglePane,
        modifier = modifier,
    )
}

@Composable
private fun OverviewScaffold(
    state: OverviewViewState,
    isSinglePane: Boolean,
    modifier: Modifier = Modifier,
) {
    KuvioScaffold(
        showBottomScrim = true,
        modifier = modifier,
    ) { paddingValues ->
        when (state) {
            OverviewViewState.Empty -> {
                // TODO implement
            }

            is OverviewViewState.Error -> {
                // TODO implement
            }

            is OverviewViewState.Loaded -> {
                OverviewLoadedContent(
                    data = state.data,
                    isSinglePane = isSinglePane,
                    contentPadding = paddingValues + 16.dp,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            OverviewViewState.Loading -> {
                TODO()
            }
        }
    }
}

@Composable
private fun OverviewLoadedContent(
    data: OverviewData,
    isSinglePane: Boolean,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OverviewHeader(header = data.header)
        }
        item {
            OverviewCategoryGrid(
                categories = data.categories.highlighted,
                isSinglePane = isSinglePane,
                onCategoryClick = {},
            )
        }
        data.categories.moreText?.let { text ->
            item {
                KuvioAllCategoriesCard(
                    categoryColors = data.categories.remainingColors,
                    supportText = text.asString(),
                    ctaText = stringResource(Res.string.overview_categories_all_cta),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun OverviewCompactPreview() {
    OverviewPreviewContent(isSinglePane = true)
}

@PreviewMediumLightDark
@Composable
private fun OverviewMediumPreview() {
    OverviewPreviewContent(isSinglePane = false)
}

@PreviewExpandedLightDark
@Composable
private fun OverviewExpandedPreview() {
    OverviewPreviewContent(isSinglePane = false)
}

@Composable
private fun OverviewPreviewContent(isSinglePane: Boolean) {
    KuvioThemePreview {
        OverviewScaffold(
            state = OverviewViewState.Loaded(data = OverviewPreviewData),
            isSinglePane = isSinglePane,
        )
    }
}
