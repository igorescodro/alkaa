package com.escodro.overview.presentation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource

/**
 * UI representation of the Overview screen data.
 *
 * @property header header summary information
 * @property categories category section summary with highlighted cards and overflow info
 * @property tasks upcoming and overdue tasks grouped by timeframe
 */
@Immutable
internal data class OverviewData(
    val header: Header,
    val categories: CategorySection,
    val tasks: GroupedTasks,
) {

    /**
     * UI representation of the overview header.
     *
     * @property date formatted current local date
     * @property greeting randomized greeting string resource for the time of day
     * @property subtitle localized resource and arguments for the header summary
     */
    @Immutable
    internal data class Header(
        val date: String,
        val greeting: StringResource,
        val subtitle: TextResource,
    )

    /**
     * String resource paired with format arguments for presentation rendering.
     *
     * @property res compose string resource
     * @property args positional format arguments
     */
    @Immutable
    internal data class TextResource(
        val res: StringResource,
        val args: ImmutableList<Any> = persistentListOf(),
    )

    /**
     * UI representation of the overview category section.
     *
     * @property highlighted up to 4 featured category cards (with uncategorized last if present)
     * @property remainingColors colors of the overflow categories for the summary banner
     * @property moreText overflow count text resource (e.g. "+2 more"), or `null` when all fit
     */
    @Immutable
    internal data class CategorySection(
        val highlighted: ImmutableList<Category>,
        val remainingColors: ImmutableList<Color>,
        val moreText: TextResource?,
    )

    /**
     * UI representation of an overview category card.
     *
     * @property id category id, or `null` for uncategorized tasks
     * @property name category name, or `null` for uncategorized tasks
     * @property color resolved category color
     * @property taskCount number of uncompleted tasks in this category
     * @property subtitle localized due-today summary, or `null` when none are due today
     */
    @Immutable
    internal data class Category(
        val id: Long?,
        val name: String?,
        val color: Color,
        val taskCount: Int,
        val subtitle: TextResource?,
    )

    /**
     * UI representation of tasks grouped by due timeframe.
     *
     * @property overdue tasks due before today
     * @property today tasks due today
     * @property tomorrow tasks due tomorrow
     * @property upcoming tasks due after tomorrow within the loaded window
     */
    @Immutable
    internal data class GroupedTasks(
        val overdue: ImmutableList<TaskItem>,
        val today: ImmutableList<TaskItem>,
        val tomorrow: ImmutableList<TaskItem>,
        val upcoming: ImmutableList<TaskItem>,
    ) {
        val areAllTaskGroupsEmpty: Boolean =
            overdue.isEmpty() && today.isEmpty() && tomorrow.isEmpty() && upcoming.isEmpty()
    }

    /**
     * Wrapper associating a task ID with its [KuvioTaskCardItem].
     *
     * @property id unique task identifier
     * @property card UI card model for the task
     */
    @Immutable
    internal data class TaskItem(
        val id: Long,
        val card: KuvioTaskCardItem,
    )
}
