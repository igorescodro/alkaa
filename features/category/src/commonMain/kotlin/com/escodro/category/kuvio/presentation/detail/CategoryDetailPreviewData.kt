package com.escodro.category.kuvio.presentation.detail

import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCategory
import com.escodro.designsystem.kuvio.icons.Bookmark
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.resources.Res
import com.escodro.resources.TextResource
import com.escodro.resources.category_detail_edit
import com.escodro.resources.category_detail_subtitle
import com.escodro.resources.home_title
import kotlinx.collections.immutable.persistentListOf

private val PreviewCategory = KuvioTaskCategory(
    name = "Personal",
    color = KuvioColors.Category.Purple,
)

internal val CategoryDetailPreviewData = CategoryDetailData(
    toolbar = CategoryDetailData.Toolbar(
        navigationText = Res.string.home_title,
        ctaText = Res.string.category_detail_edit,
    ),
    header = CategoryDetailData.Header(
        title = "Personal",
        subtitle = TextResource(
            res = Res.string.category_detail_subtitle,
            args = persistentListOf(2, 4, 67),
        ),
        color = KuvioColors.Category.Purple,
        icon = KuvioIcons.Bookmark,
        progress = 0.67f,
    ),
    tasks = CategoryDetailData.GroupedTasks(
        overdue = persistentListOf(
            CategoryDetailData.TaskItem(
                id = 1L,
                card = KuvioTaskCardItem(
                    title = "Renew gym membership",
                    description = "Before end of month",
                    isCompleted = false,
                    dueLabel = "Yesterday",
                    isUrgent = true,
                    category = PreviewCategory,
                ),
            ),
        ),
        today = persistentListOf(
            CategoryDetailData.TaskItem(
                id = 2L,
                card = KuvioTaskCardItem(
                    title = "Book dentist appointment",
                    description = "Afternoon slot preferred",
                    isCompleted = false,
                    dueLabel = "14:00",
                    isUrgent = true,
                    category = PreviewCategory,
                ),
            ),
        ),
        tomorrow = persistentListOf(
            CategoryDetailData.TaskItem(
                id = 3L,
                card = KuvioTaskCardItem(
                    title = "Water plants",
                    isCompleted = false,
                    isUrgent = false,
                    repeatLabel = "Weekly",
                    category = PreviewCategory,
                ),
            ),
        ),
        upcoming = persistentListOf(
            CategoryDetailData.TaskItem(
                id = 4L,
                card = KuvioTaskCardItem(
                    title = "Schedule annual checkup",
                    isCompleted = false,
                    dueLabel = "Next week",
                    isUrgent = false,
                    category = PreviewCategory,
                ),
            ),
        ),
        noDate = persistentListOf(
            CategoryDetailData.TaskItem(
                id = 5L,
                card = KuvioTaskCardItem(
                    title = "Organize closet",
                    isCompleted = false,
                    isUrgent = false,
                    category = PreviewCategory,
                ),
            ),
        ),
        completed = persistentListOf(
            CategoryDetailData.TaskItem(
                id = 6L,
                card = KuvioTaskCardItem(
                    title = "Buy running shoes",
                    isCompleted = true,
                    isUrgent = false,
                    category = PreviewCategory,
                ),
            ),
        ),
    ),
)
