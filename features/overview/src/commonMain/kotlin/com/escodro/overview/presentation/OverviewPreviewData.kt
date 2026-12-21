package com.escodro.overview.presentation

import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCategory
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.resources.Res
import com.escodro.resources.overview_categories_more
import com.escodro.resources.overview_category_due_today
import com.escodro.resources.overview_greeting_welcome_back
import com.escodro.resources.overview_header_subtitle
import kotlinx.collections.immutable.persistentListOf

internal val OverviewPreviewData = OverviewData(
    header = OverviewData.Header(
        date = "Mon, Dec 21",
        greeting = Res.string.overview_greeting_welcome_back,
        subtitle = OverviewData.TextResource(
            res = Res.string.overview_header_subtitle,
            args = persistentListOf(3, 2),
        ),
    ),
    categories = OverviewData.CategorySection(
        highlighted = persistentListOf(
            OverviewData.Category(
                id = 1L,
                name = "Work",
                color = KuvioColors.Category.Blue,
                taskCount = 5,
                subtitle = OverviewData.TextResource(
                    res = Res.string.overview_category_due_today,
                    args = persistentListOf(2),
                ),
            ),
            OverviewData.Category(
                id = 2L,
                name = "Personal",
                color = KuvioColors.Category.Purple,
                taskCount = 3,
                subtitle = OverviewData.TextResource(
                    res = Res.string.overview_category_due_today,
                    args = persistentListOf(1),
                ),
            ),
            OverviewData.Category(
                id = 3L,
                name = "Shopping",
                color = KuvioColors.Category.Green,
                taskCount = 2,
                subtitle = null,
            ),
            OverviewData.Category(
                id = null,
                name = null,
                color = KuvioColors.Category.NoCategory,
                taskCount = 2,
                subtitle = OverviewData.TextResource(
                    res = Res.string.overview_category_due_today,
                    args = persistentListOf(1),
                ),
            ),
        ),
        remainingColors = persistentListOf(
            KuvioColors.Category.Orange,
            KuvioColors.Category.Teal,
        ),
        moreText = OverviewData.TextResource(
            res = Res.string.overview_categories_more,
            args = persistentListOf(2),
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
