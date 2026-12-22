package com.escodro.overview.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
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
import com.escodro.designsystem.kuvio.layout.KuvioWindowSize
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.navigationapi.extension.getKuvioWindowSize
import com.escodro.overview.extension.asString
import com.escodro.overview.extension.plus
import com.escodro.overview.presentation.components.OverviewCategoryGrid
import com.escodro.overview.presentation.components.OverviewGroupedTasks
import com.escodro.overview.presentation.components.OverviewHeader
import com.escodro.resources.Res
import com.escodro.resources.overview_categories_all_cta
import com.escodro.resources.overview_tasks_next_days
import com.escodro.resources.overview_tasks_overdue
import com.escodro.resources.overview_tasks_today
import com.escodro.resources.overview_tasks_tomorrow
import com.escodro.resources.overview_tasks_upcoming
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Alkaa Overview Section.
 */
@Composable
@NonRestartableComposable
fun OverviewSection(
    onTaskClick: (Long) -> Unit,
    onCategoryClick: (Long?) -> Unit,
    onAllCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OverviewLoader(
        onTaskClick = onTaskClick,
        onCategoryClick = onCategoryClick,
        onAllCategoriesClick = onAllCategoriesClick,
        modifier = modifier,
    )
}

@Composable
private fun OverviewLoader(
    onTaskClick: (Long) -> Unit,
    onCategoryClick: (Long?) -> Unit,
    onAllCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OverviewViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val windowSize = currentWindowAdaptiveInfoV2().windowSizeClass.getKuvioWindowSize()

    OverviewScaffold(
        state = state,
        windowSize = windowSize,
        onTaskClick = onTaskClick,
        onTaskCheckedChange = viewModel::updateTaskStatus,
        onCategoryClick = onCategoryClick,
        onAllCategoriesClick = onAllCategoriesClick,
        modifier = modifier,
    )
}

@Suppress("LongParameterList")
@Composable
private fun OverviewScaffold(
    state: OverviewViewState,
    windowSize: KuvioWindowSize,
    onTaskClick: (Long) -> Unit,
    onTaskCheckedChange: (Long) -> Unit,
    onCategoryClick: (Long?) -> Unit,
    onAllCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KuvioScaffold(
        showBottomScrim = true,
        modifier = modifier,
    ) { paddingValues ->
        AnimatedContent(
            targetState = state,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { target -> target::class },
            label = "overview_state",
        ) { targetState ->
            when (targetState) {
                OverviewViewState.Loading -> {
                    // TODO implement
                }

                OverviewViewState.Empty -> {
                    // TODO implement
                }

                is OverviewViewState.Error -> {
                    // TODO implement
                }

                is OverviewViewState.Loaded -> {
                    OverviewLoadedContent(
                        data = targetState.data,
                        windowSize = windowSize,
                        onTaskClick = onTaskClick,
                        onTaskCheckedChange = onTaskCheckedChange,
                        onCategoryClick = onCategoryClick,
                        onAllCategoriesClick = onAllCategoriesClick,
                        contentPadding = paddingValues + 16.dp,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun OverviewLoadedContent(
    data: OverviewData,
    windowSize: KuvioWindowSize,
    onTaskClick: (Long) -> Unit,
    onTaskCheckedChange: (Long) -> Unit,
    onCategoryClick: (Long?) -> Unit,
    onAllCategoriesClick: () -> Unit,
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
                windowSize = windowSize,
                onCategoryClick = onCategoryClick,
            )
        }
        data.categories.moreText?.let { text ->
            item {
                KuvioAllCategoriesCard(
                    categoryColors = data.categories.remainingColors,
                    supportText = text.asString(),
                    ctaText = stringResource(Res.string.overview_categories_all_cta),
                    onClick = onAllCategoriesClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        upcomingTaskList(
            data = data,
            windowSize = windowSize,
            onTaskClick = onTaskClick,
            onTaskCheckedChange = onTaskCheckedChange,
        )
    }
}

private fun LazyListScope.upcomingTaskList(
    data: OverviewData,
    windowSize: KuvioWindowSize,
    onTaskClick: (Long) -> Unit,
    onTaskCheckedChange: (Long) -> Unit,
) {
    with(data.tasks) {
        item {
            if (areAllTaskGroupsEmpty) {
                // TODO render an empty section
            } else {
                Text(
                    text = stringResource(Res.string.overview_tasks_upcoming),
                    style = KuvioTheme.typography.headlineMedium,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
        }

        if (overdue.isNotEmpty()) {
            item {
                OverviewGroupedTasks(
                    tasks = overdue,
                    title = Res.string.overview_tasks_overdue,
                    windowSize = windowSize,
                    onTaskClick = onTaskClick,
                    onTaskCheckedChange = onTaskCheckedChange,
                )
            }
        }

        if (today.isNotEmpty()) {
            item {
                OverviewGroupedTasks(
                    tasks = today,
                    title = Res.string.overview_tasks_today,
                    windowSize = windowSize,
                    onTaskClick = onTaskClick,
                    onTaskCheckedChange = onTaskCheckedChange,
                )
            }
        }

        if (tomorrow.isNotEmpty()) {
            item {
                OverviewGroupedTasks(
                    tasks = tomorrow,
                    title = Res.string.overview_tasks_tomorrow,
                    windowSize = windowSize,
                    onTaskClick = onTaskClick,
                    onTaskCheckedChange = onTaskCheckedChange,
                )
            }
        }

        if (upcoming.isNotEmpty()) {
            item {
                OverviewGroupedTasks(
                    tasks = upcoming,
                    title = Res.string.overview_tasks_next_days,
                    windowSize = windowSize,
                    onTaskClick = onTaskClick,
                    onTaskCheckedChange = onTaskCheckedChange,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun OverviewCompactPreview() {
    OverviewPreviewContent(windowSize = KuvioWindowSize.Compact)
}

@PreviewMediumLightDark
@Composable
private fun OverviewMediumPreview() {
    OverviewPreviewContent(windowSize = KuvioWindowSize.Medium)
}

@PreviewExpandedLightDark
@Composable
private fun OverviewExpandedPreview() {
    OverviewPreviewContent(windowSize = KuvioWindowSize.Expanded)
}

@Composable
private fun OverviewPreviewContent(windowSize: KuvioWindowSize) {
    KuvioThemePreview {
        OverviewScaffold(
            state = OverviewViewState.Loaded(data = OverviewPreviewData),
            windowSize = windowSize,
            onTaskClick = {},
            onTaskCheckedChange = {},
            onCategoryClick = {},
            onAllCategoriesClick = {},
        )
    }
}
