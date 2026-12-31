package com.escodro.category.kuvio.mapper

import androidx.compose.ui.graphics.Color
import com.escodro.category.kuvio.presentation.detail.CategoryDetailData
import com.escodro.category.kuvio.presentation.detail.CategoryDetailData.Toolbar
import com.escodro.designsystem.extensions.toArgbColor
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCategory
import com.escodro.designsystem.kuvio.icons.Categories
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.domain.model.Category
import com.escodro.domain.model.CategoryDetails
import com.escodro.domain.model.TaskWithCategory
import com.escodro.navigationapi.destination.CategoryDestination
import com.escodro.resources.Res
import com.escodro.resources.TextResource
import com.escodro.resources.category_detail_edit
import com.escodro.resources.category_detail_subtitle
import com.escodro.resources.home_title
import com.escodro.resources.home_title_categories
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt
import kotlin.time.Clock

private const val PercentageMultiplier = 100
private const val TimePaddingLength = 2
private const val TimePaddingChar = '0'

/**
 * Maps Category Detail models between Domain and Presentation.
 */
internal class CategoryDetailMapper(
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
) {

    /**
     * Maps [CategoryDetails] into a [CategoryDetailData] instance.
     *
     * @param details domain category details model
     * @param source navigation source indicating where the screen was opened from
     *
     * @return the converted [CategoryDetailData]
     */
    fun toCategoryDetailData(
        details: CategoryDetails,
        source: CategoryDestination.CategoryDetail.Source,
    ): CategoryDetailData =
        CategoryDetailData(
            toolbar = Toolbar(
                navigationText = getNavigationText(source = source),
                ctaText = Res.string.category_detail_edit,
            ),
            header = toHeader(details),
            tasks = toGroupedTasks(details.taskList),
        )

    /**
     * Maps [CategoryDetails] into [CategoryDetailData.Header].
     *
     * @param details domain category details model
     *
     * @return the converted [CategoryDetailData.Header]
     */
    fun toHeader(details: CategoryDetails): CategoryDetailData.Header {
        val progress = calculateProgress(
            openTaskCount = details.openTaskCount,
            completeTaskCount = details.completeTaskCount,
        )
        val percentage = (progress * PercentageMultiplier).roundToInt()
        val color = details.category?.let { category -> Color(category.color.toArgbColor()) }
            ?: KuvioColors.Category.NoCategory

        return CategoryDetailData.Header(
            title = details.category?.name,
            subtitle = TextResource(
                res = Res.string.category_detail_subtitle,
                args = persistentListOf(
                    details.openTaskCount,
                    details.completeTaskCount,
                    percentage,
                ),
            ),
            color = color,
            icon = KuvioIcons.Categories,
            progress = progress,
        )
    }

    /**
     * Maps and groups [TaskWithCategory] items by completion status and due timeframe.
     *
     * @param tasks domain tasks with category
     *
     * @return the converted [CategoryDetailData.GroupedTasks]
     */
    fun toGroupedTasks(tasks: List<TaskWithCategory>): CategoryDetailData.GroupedTasks {
        val timeZone = timeZoneContext.currentTimeZone()
        val today = clock.now().toLocalDateTime(timeZone).date
        val tomorrow = today + DatePeriod(days = 1)

        val overdue = mutableListOf<CategoryDetailData.TaskItem>()
        val todayTasks = mutableListOf<CategoryDetailData.TaskItem>()
        val tomorrowTasks = mutableListOf<CategoryDetailData.TaskItem>()
        val upcoming = mutableListOf<CategoryDetailData.TaskItem>()
        val noDate = mutableListOf<CategoryDetailData.TaskItem>()
        val completed = mutableListOf<CategoryDetailData.TaskItem>()

        for (item in tasks) {
            val dueDateTime = item.task.dueDate?.toLocalDateTime(timeZone)
            val isCompleted = item.task.isCompleted
            val isUrgent = !isCompleted && dueDateTime != null && dueDateTime.date < today
            val taskItem = toTaskItem(
                taskWithCategory = item,
                dueDateTime = dueDateTime,
                isUrgent = isUrgent,
            )

            val bucket = when {
                isCompleted -> completed
                dueDateTime == null -> noDate
                dueDateTime.date < today -> overdue
                dueDateTime.date == today -> todayTasks
                dueDateTime.date == tomorrow -> tomorrowTasks
                else -> upcoming
            }
            bucket.add(taskItem)
        }

        return CategoryDetailData.GroupedTasks(
            overdue = overdue.toImmutableList(),
            today = todayTasks.toImmutableList(),
            tomorrow = tomorrowTasks.toImmutableList(),
            upcoming = upcoming.toImmutableList(),
            noDate = noDate.toImmutableList(),
            completed = completed.toImmutableList(),
        )
    }

    private fun calculateProgress(
        openTaskCount: Int,
        completeTaskCount: Int,
    ): Float {
        val total = openTaskCount + completeTaskCount
        return if (total == 0) {
            0f
        } else {
            completeTaskCount.toFloat() / total
        }
    }

    private fun toTaskItem(
        taskWithCategory: TaskWithCategory,
        dueDateTime: LocalDateTime?,
        isUrgent: Boolean,
    ): CategoryDetailData.TaskItem = CategoryDetailData.TaskItem(
        id = taskWithCategory.task.id,
        card = KuvioTaskCardItem(
            title = taskWithCategory.task.title,
            description = taskWithCategory.task.description,
            isCompleted = taskWithCategory.task.isCompleted,
            dueLabel = dueDateTime?.let(::formatTime),
            isUrgent = isUrgent,
            category = taskWithCategory.category?.toTaskCategory(),
        ),
    )

    private fun Category.toTaskCategory(): KuvioTaskCategory =
        KuvioTaskCategory(
            name = name,
            color = Color(color.toArgbColor()),
        )

    private fun formatTime(dateTime: LocalDateTime): String {
        val hour = dateTime.hour.toString().padStart(TimePaddingLength, TimePaddingChar)
        val minute = dateTime.minute.toString().padStart(TimePaddingLength, TimePaddingChar)
        return "$hour:$minute"
    }

    private fun getNavigationText(source: CategoryDestination.CategoryDetail.Source) =
        when (source) {
            CategoryDestination.CategoryDetail.Source.Overview -> Res.string.home_title
            CategoryDestination.CategoryDetail.Source.Category -> Res.string.home_title_categories
        }
}
