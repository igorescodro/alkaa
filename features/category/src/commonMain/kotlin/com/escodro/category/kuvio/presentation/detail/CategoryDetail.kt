package com.escodro.category.kuvio.presentation.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.escodro.designsystem.annotation.PreviewExpandedLightDark
import com.escodro.designsystem.annotation.PreviewMediumLightDark
import com.escodro.designsystem.extensions.plus
import com.escodro.designsystem.kuvio.components.button.KuvioPillButton
import com.escodro.designsystem.kuvio.components.card.KuvioCategoryHeroCard
import com.escodro.designsystem.kuvio.components.card.KuvioGroupedTasks
import com.escodro.designsystem.kuvio.components.surface.KuvioScaffold
import com.escodro.designsystem.kuvio.components.topbar.KuvioTopBar
import com.escodro.designsystem.kuvio.layout.KuvioWindowSize
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.navigationapi.destination.CategoryDestination
import com.escodro.navigationapi.extension.getKuvioWindowSize
import com.escodro.resources.Res
import com.escodro.resources.asString
import com.escodro.resources.overview_tasks_completed
import com.escodro.resources.overview_tasks_next_days
import com.escodro.resources.overview_tasks_no_date
import com.escodro.resources.overview_tasks_overdue
import com.escodro.resources.overview_tasks_today
import com.escodro.resources.overview_tasks_tomorrow
import com.escodro.resources.tracker_name_no_category
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Alkaa Category Detail Section.
 */
@Suppress("LongParameterList")
@Composable
@NonRestartableComposable
fun CategoryDetailSection(
    categoryId: Long?,
    source: CategoryDestination.CategoryDetail.Source,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onTaskClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    CategoryDetailLoader(
        categoryId = categoryId,
        source = source,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
        onTaskClick = onTaskClick,
        modifier = modifier,
    )
}

@Suppress("LongParameterList")
@Composable
@NonRestartableComposable
private fun CategoryDetailLoader(
    categoryId: Long?,
    source: CategoryDestination.CategoryDetail.Source,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onTaskClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoryDetailViewModel = koinViewModel(),
) {
    SideEffect {
        viewModel.setCategory(categoryId = categoryId, source = source)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    val windowSize = currentWindowAdaptiveInfoV2().windowSizeClass.getKuvioWindowSize()

    CategoryDetailScaffold(
        state = state,
        windowSize = windowSize,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
        onTaskClick = onTaskClick,
        onTaskCheckedChange = viewModel::updateTaskStatus,
        modifier = modifier,
    )
}

@Suppress("LongParameterList")
@Composable
private fun CategoryDetailScaffold(
    state: CategoryDetailViewState,
    windowSize: KuvioWindowSize,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onTaskClick: (Long) -> Unit,
    onTaskCheckedChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    KuvioScaffold(modifier = modifier) { paddingValues ->
        AnimatedContent(
            targetState = state,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { target -> target::class },
            label = "category_detail_state",
        ) { targetState ->
            when (targetState) {
                CategoryDetailViewState.Loading -> {
                    // TODO implement
                }

                is CategoryDetailViewState.Error -> {
                    // TODO implement
                }

                is CategoryDetailViewState.Loaded -> {
                    CategoryDetailLoadedContent(
                        data = targetState.data,
                        windowSize = windowSize,
                        onBackClick = onBackClick,
                        onEditClick = onEditClick,
                        onTaskClick = onTaskClick,
                        onTaskCheckedChange = onTaskCheckedChange,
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
private fun CategoryDetailLoadedContent(
    data: CategoryDetailData,
    windowSize: KuvioWindowSize,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onTaskClick: (Long) -> Unit,
    onTaskCheckedChange: (Long) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            KuvioTopBar(
                navigationLabel = stringResource(data.toolbar.navigationText),
                onNavigationClick = onBackClick,
                trailingContent = {
                    KuvioPillButton(
                        text = stringResource(data.toolbar.ctaText),
                        onClick = onEditClick,
                    )
                },
            )
        }
        item {
            with(data.header) {
                KuvioCategoryHeroCard(
                    title = title ?: stringResource(Res.string.tracker_name_no_category),
                    subtitle = subtitle?.asString(),
                    color = color,
                    icon = icon,
                    progress = progress,
                )
            }
        }

        groupedTaskList(
            data = data,
            windowSize = windowSize,
            onTaskClick = onTaskClick,
            onTaskCheckedChange = onTaskCheckedChange,
        )
    }
}

private fun LazyListScope.groupedTaskList(
    data: CategoryDetailData,
    windowSize: KuvioWindowSize,
    onTaskClick: (Long) -> Unit,
    onTaskCheckedChange: (Long) -> Unit,
) {
    with(data.tasks) {
        if (areAllTaskGroupsEmpty) {
            // TODO render an empty section
        }

        val sections = listOf(
            Res.string.overview_tasks_overdue to overdue,
            Res.string.overview_tasks_today to today,
            Res.string.overview_tasks_tomorrow to tomorrow,
            Res.string.overview_tasks_next_days to upcoming,
            Res.string.overview_tasks_no_date to noDate,
            Res.string.overview_tasks_completed to completed,
        )
        sections.forEach { (title, items) ->
            if (items.isNotEmpty()) {
                item {
                    KuvioGroupedTasks(
                        title = stringResource(title),
                        items = items,
                        windowSize = windowSize,
                        card = { item -> item.card },
                        onItemClick = { item -> onTaskClick(item.id) },
                        onItemCheckedChange = { item -> onTaskCheckedChange(item.id) },
                        showCategoryBadge = false,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryDetailCompactPreview() {
    CategoryDetailPreviewContent(windowSize = KuvioWindowSize.Compact)
}

@PreviewMediumLightDark
@Composable
private fun CategoryDetailMediumPreview() {
    CategoryDetailPreviewContent(windowSize = KuvioWindowSize.Medium)
}

@PreviewExpandedLightDark
@Composable
private fun CategoryDetailExpandedPreview() {
    CategoryDetailPreviewContent(windowSize = KuvioWindowSize.Expanded)
}

@Composable
private fun CategoryDetailPreviewContent(windowSize: KuvioWindowSize) {
    KuvioThemePreview {
        CategoryDetailScaffold(
            state = CategoryDetailViewState.Loaded(data = CategoryDetailPreviewData),
            windowSize = windowSize,
            onBackClick = {},
            onEditClick = {},
            onTaskClick = {},
            onTaskCheckedChange = {},
        )
    }
}
