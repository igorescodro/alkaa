package com.escodro.overview.mapper

import androidx.compose.ui.graphics.Color
import com.escodro.designsystem.extensions.toArgbColor
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCategory
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.domain.model.Category
import com.escodro.domain.model.GreetingPeriod
import com.escodro.domain.model.OverviewCategory
import com.escodro.domain.model.OverviewHeader
import com.escodro.domain.model.TaskWithCategory
import com.escodro.overview.presentation.OverviewData
import com.escodro.overview.provider.OverviewDateProvider
import com.escodro.resources.Res
import com.escodro.resources.overview_categories_more
import com.escodro.resources.overview_category_due_today
import com.escodro.resources.overview_greeting_afternoon_good
import com.escodro.resources.overview_greeting_afternoon_halfway
import com.escodro.resources.overview_greeting_afternoon_momentum
import com.escodro.resources.overview_greeting_afternoon_steady
import com.escodro.resources.overview_greeting_evening_calm
import com.escodro.resources.overview_greeting_evening_good
import com.escodro.resources.overview_greeting_evening_winding
import com.escodro.resources.overview_greeting_evening_wrapping
import com.escodro.resources.overview_greeting_get_things_done
import com.escodro.resources.overview_greeting_morning_focus
import com.escodro.resources.overview_greeting_morning_fresh
import com.escodro.resources.overview_greeting_morning_good
import com.escodro.resources.overview_greeting_morning_rise
import com.escodro.resources.overview_greeting_one_task
import com.escodro.resources.overview_greeting_ready
import com.escodro.resources.overview_greeting_welcome_back
import com.escodro.resources.overview_greeting_whats_ahead
import com.escodro.resources.overview_header_subtitle
import com.escodro.resources.overview_header_subtitle_empty
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock

private const val TimePaddingLength = 2
private const val TimePaddingChar = '0'
private const val MaxHighlightedCategories = 4

private val CommonGreetings = listOf(
    Res.string.overview_greeting_welcome_back,
    Res.string.overview_greeting_get_things_done,
    Res.string.overview_greeting_one_task,
    Res.string.overview_greeting_ready,
    Res.string.overview_greeting_whats_ahead,
)

private val MorningGreetings = listOf(
    Res.string.overview_greeting_morning_good,
    Res.string.overview_greeting_morning_rise,
    Res.string.overview_greeting_morning_fresh,
    Res.string.overview_greeting_morning_focus,
)

private val AfternoonGreetings = listOf(
    Res.string.overview_greeting_afternoon_good,
    Res.string.overview_greeting_afternoon_momentum,
    Res.string.overview_greeting_afternoon_halfway,
    Res.string.overview_greeting_afternoon_steady,
)

private val EveningGreetings = listOf(
    Res.string.overview_greeting_evening_good,
    Res.string.overview_greeting_evening_winding,
    Res.string.overview_greeting_evening_wrapping,
    Res.string.overview_greeting_evening_calm,
)

/**
 * Maps Overview models between Domain and Presentation.
 */
internal class OverviewMapper(
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
    private val dateProvider: OverviewDateProvider,
) {

    /**
     * Maps the domain overview components into a single [OverviewData] instance.
     *
     * @param header domain header model
     * @param categories domain category summary list
     * @param tasks domain tasks with category within the overview window
     * @param greeting optional pre-selected greeting string resource; picks randomly when `null`
     *
     * @return the converted [OverviewData]
     */
    fun toOverviewData(
        header: OverviewHeader,
        categories: List<OverviewCategory>,
        tasks: List<TaskWithCategory>,
        greeting: StringResource? = null,
    ): OverviewData = OverviewData(
        header = toHeader(header = header, greeting = greeting),
        categories = toCategorySection(categories),
        tasks = toGroupedTasks(tasks),
    )

    /**
     * Maps [OverviewHeader] to [OverviewData.Header].
     *
     * @param header domain header model
     * @param greeting optional pre-selected greeting string resource; picks randomly when `null`
     *
     * @return the converted [OverviewData.Header]
     */
    fun toHeader(
        header: OverviewHeader,
        greeting: StringResource? = null,
    ): OverviewData.Header =
        OverviewData.Header(
            date = dateProvider.formatHeaderDate(header.date),
            greeting = greeting ?: pickGreeting(header.greetingPeriod),
            subtitle = toHeaderSubtitle(
                dueTodayCount = header.dueTodayCount,
                doneTodayCount = header.doneTodayCount,
            ),
        )

    private fun toHeaderSubtitle(
        dueTodayCount: Int,
        doneTodayCount: Int,
    ): OverviewData.TextResource =
        if (dueTodayCount == 0 && doneTodayCount == 0) {
            OverviewData.TextResource(res = Res.string.overview_header_subtitle_empty)
        } else {
            OverviewData.TextResource(
                res = Res.string.overview_header_subtitle,
                args = persistentListOf(dueTodayCount, doneTodayCount),
            )
        }

    /**
     * Maps a list of [OverviewCategory] into [OverviewData.CategorySection], keeping at most 4
     * highlighted cards (with uncategorized placed last) and summarizing overflow categories.
     *
     * @param categories domain category summary list
     *
     * @return the converted [OverviewData.CategorySection]
     */
    fun toCategorySection(categories: List<OverviewCategory>): OverviewData.CategorySection {
        val (regular, uncategorized) = categories.partition { category -> category.id != null }
        val noCategory = uncategorized.firstOrNull()
        val regularLimit = if (noCategory != null) {
            MaxHighlightedCategories - 1
        } else {
            MaxHighlightedCategories
        }

        val highlighted = (regular.take(regularLimit) + listOfNotNull(noCategory))
            .map { category -> category.toOverviewCategory() }
            .toImmutableList()
        val remaining = regular.drop(regularLimit)
        val remainingColors = remaining
            .map { category -> category.resolveColor() }
            .toImmutableList()
        val moreText = remaining.size
            .takeIf { count -> count > 0 }
            ?.let { count ->
                OverviewData.TextResource(
                    res = Res.string.overview_categories_more,
                    args = persistentListOf(count),
                )
            }

        return OverviewData.CategorySection(
            highlighted = highlighted,
            remainingColors = remainingColors,
            moreText = moreText,
        )
    }

    private fun OverviewCategory.toOverviewCategory(): OverviewData.Category =
        OverviewData.Category(
            id = id,
            name = name,
            color = resolveColor(),
            taskCount = taskCount,
            subtitle = dueTodayCount
                .takeIf { count -> count > 0 }
                ?.let { count ->
                    OverviewData.TextResource(
                        res = Res.string.overview_category_due_today,
                        args = persistentListOf(count),
                    )
                },
        )

    private fun OverviewCategory.resolveColor(): Color =
        color?.let { hex -> Color(hex.toArgbColor()) } ?: KuvioColors.Category.NoCategory

    /**
     * Maps and groups [TaskWithCategory] items by timeframe relative to the current local date.
     *
     * @param tasks domain tasks with category
     *
     * @return the converted [OverviewData.GroupedTasks]
     */
    fun toGroupedTasks(tasks: List<TaskWithCategory>): OverviewData.GroupedTasks {
        val timeZone = timeZoneContext.currentTimeZone()
        val today = clock.now().toLocalDateTime(timeZone).date
        val tomorrow = today + DatePeriod(days = 1)

        val overdue = mutableListOf<OverviewData.TaskItem>()
        val todayTasks = mutableListOf<OverviewData.TaskItem>()
        val tomorrowTasks = mutableListOf<OverviewData.TaskItem>()
        val upcoming = mutableListOf<OverviewData.TaskItem>()

        for (item in tasks) {
            val dueDateTime = item.task.dueDate?.toLocalDateTime(timeZone) ?: continue
            val taskItem = toTaskItem(
                taskWithCategory = item,
                dueDateTime = dueDateTime,
                isUrgent = dueDateTime.date < today,
            )
            when {
                dueDateTime.date < today -> overdue.add(taskItem)
                dueDateTime.date == today -> todayTasks.add(taskItem)
                dueDateTime.date == tomorrow -> tomorrowTasks.add(taskItem)
                else -> upcoming.add(taskItem)
            }
        }

        return OverviewData.GroupedTasks(
            overdue = overdue.toImmutableList(),
            today = todayTasks.toImmutableList(),
            tomorrow = tomorrowTasks.toImmutableList(),
            upcoming = upcoming.toImmutableList(),
        )
    }

    private fun toTaskItem(
        taskWithCategory: TaskWithCategory,
        dueDateTime: LocalDateTime,
        isUrgent: Boolean,
    ): OverviewData.TaskItem = OverviewData.TaskItem(
        id = taskWithCategory.task.id,
        card = KuvioTaskCardItem(
            title = taskWithCategory.task.title,
            description = taskWithCategory.task.description,
            isCompleted = taskWithCategory.task.isCompleted,
            dueLabel = formatTime(dueDateTime),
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

    private fun pickGreeting(period: GreetingPeriod): StringResource {
        val periodGreetings = when (period) {
            GreetingPeriod.Morning -> MorningGreetings
            GreetingPeriod.Afternoon -> AfternoonGreetings
            GreetingPeriod.Evening -> EveningGreetings
        }
        return (CommonGreetings + periodGreetings).random()
    }
}
