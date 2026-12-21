package com.escodro.overview.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCategory
import com.escodro.designsystem.kuvio.components.surface.KuvioScaffold
import com.escodro.designsystem.kuvio.components.topbar.KuvioScreenHeader
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.resources.Res
import com.escodro.resources.overview_greeting_welcome_back
import com.escodro.resources.overview_header_subtitle
import kotlinx.collections.immutable.persistentListOf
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

    OverviewScaffold(
        state = state,
        modifier = modifier,
    )
}

@Composable
private fun OverviewScaffold(
    state: OverviewViewState,
    modifier: Modifier = Modifier,
) {
    KuvioScaffold(modifier = modifier) { paddingValues ->
        when (state) {
            OverviewViewState.Empty -> {
                // TODO implement
            }

            is OverviewViewState.Error -> {
                // TODO implement
            }

            is OverviewViewState.Loaded -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(paddingValues).padding(all = 16.dp),
                ) {
                    with(state.data.header) {
                        KuvioScreenHeader(
                            title = stringResource(greeting),
                            eyebrow = date,
                            subtitle = stringResource(
                                subtitle.res,
                                subtitle.args[0],
                                subtitle.args[1],
                            ),
                            trailingContent = { },
                        )
                    }
                }
            }

            OverviewViewState.Loading -> {
                TODO()
            }
        }
    }
}

@Suppress("LongMethod")
@PreviewLightDark
@Composable
private fun OverviewPreview() {
    val previewData = OverviewData(
        header = OverviewData.Header(
            date = "Mon, Dec 21",
            greeting = Res.string.overview_greeting_welcome_back,
            subtitle = OverviewData.TextResource(
                res = Res.string.overview_header_subtitle,
                args = persistentListOf(3, 2),
            ),
        ),
        categories = persistentListOf(
            OverviewData.Category(
                id = 1L,
                name = "Work",
                color = KuvioColors.Category.Blue,
                taskCount = 5,
                dueTodayCount = 2,
            ),
            OverviewData.Category(
                id = 2L,
                name = "Personal",
                color = KuvioColors.Category.Purple,
                taskCount = 3,
                dueTodayCount = 1,
            ),
            OverviewData.Category(
                id = 3L,
                name = "Shopping",
                color = KuvioColors.Category.Green,
                taskCount = 2,
                dueTodayCount = 0,
            ),
            OverviewData.Category(
                id = null,
                name = null,
                color = null,
                taskCount = 2,
                dueTodayCount = 1,
            ),
            OverviewData.Category(
                id = 4L,
                name = "Health",
                color = KuvioColors.Category.Orange,
                taskCount = 1,
                dueTodayCount = 0,
            ),
        ),
        tasks = OverviewData.GroupedTasks(
            overdue = persistentListOf(
                OverviewData.TaskItem(
                    id = 1L,
                    card = KuvioTaskCardItem(
                        title = "Submit quarterly report",
                        isCompleted = false,
                        dueLabel = "09:00",
                        isUrgent = true,
                        category = KuvioTaskCategory(
                            name = "Work",
                            color = KuvioColors.Category.Blue,
                        ),
                    ),
                ),
            ),
            today = persistentListOf(
                OverviewData.TaskItem(
                    id = 2L,
                    card = KuvioTaskCardItem(
                        title = "Review design system tokens",
                        description = "Check dark mode contrast across cards",
                        isCompleted = false,
                        dueLabel = "14:30",
                        isUrgent = false,
                        category = KuvioTaskCategory(
                            name = "Work",
                            color = KuvioColors.Category.Blue,
                        ),
                    ),
                ),
                OverviewData.TaskItem(
                    id = 3L,
                    card = KuvioTaskCardItem(
                        title = "Call dentist",
                        isCompleted = false,
                        dueLabel = "17:00",
                        isUrgent = false,
                        category = null,
                    ),
                ),
            ),
            tomorrow = persistentListOf(
                OverviewData.TaskItem(
                    id = 4L,
                    card = KuvioTaskCardItem(
                        title = "Buy groceries",
                        isCompleted = false,
                        dueLabel = "18:00",
                        isUrgent = false,
                        repeatLabel = "Weekly",
                        category = KuvioTaskCategory(
                            name = "Shopping",
                            color = KuvioColors.Category.Green,
                        ),
                    ),
                ),
            ),
            upcoming = persistentListOf(
                OverviewData.TaskItem(
                    id = 5L,
                    card = KuvioTaskCardItem(
                        title = "Plan weekend trip",
                        isCompleted = false,
                        dueLabel = "10:00",
                        isUrgent = false,
                        category = KuvioTaskCategory(
                            name = "Personal",
                            color = KuvioColors.Category.Purple,
                        ),
                    ),
                ),
            ),
        ),
    )

    KuvioThemePreview {
        OverviewScaffold(
            state = OverviewViewState.Loaded(data = previewData),
        )
    }
}
