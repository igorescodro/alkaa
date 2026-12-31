package com.escodro.category.kuvio.presentation.detail

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.resources.TextResource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource

/**
 * UI representation of the Category Detail screen data.
 *
 * @property toolbar top navigation and action labels
 * @property header category hero summary information
 * @property tasks category tasks grouped by due timeframe and completion status
 */
@Immutable
internal data class CategoryDetailData(
    val toolbar: Toolbar,
    val header: Header,
    val tasks: GroupedTasks,
) {

    /**
     * UI representation of the category detail top bar.
     *
     * @property navigationText back navigation button label resource
     * @property ctaText trailing action button label resource
     */
    @Immutable
    internal data class Toolbar(
        val navigationText: StringResource,
        val ctaText: StringResource,
    )

    /**
     * UI representation of the category hero header.
     *
     * @property title category name, or `null` for uncategorized tasks
     * @property subtitle localized completion summary, or `null` when unavailable
     * @property color resolved category color
     * @property icon category icon vector
     * @property progress completion progress ratio in `0f..1f`
     */
    @Immutable
    internal data class Header(
        val title: String?,
        val subtitle: TextResource?,
        val color: Color,
        val icon: ImageVector,
        val progress: Float,
    )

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

    /**
     * UI representation of tasks grouped by due timeframe and completion status.
     *
     * @property overdue uncompleted tasks due before today
     * @property today uncompleted tasks due today
     * @property tomorrow uncompleted tasks due tomorrow
     * @property upcoming uncompleted tasks due after tomorrow
     * @property noDate uncompleted tasks without a due date
     * @property completed completed tasks
     */
    @Immutable
    internal data class GroupedTasks(
        val overdue: ImmutableList<TaskItem>,
        val today: ImmutableList<TaskItem>,
        val tomorrow: ImmutableList<TaskItem>,
        val upcoming: ImmutableList<TaskItem>,
        val noDate: ImmutableList<TaskItem> = persistentListOf(),
        val completed: ImmutableList<TaskItem> = persistentListOf(),
    ) {
        val areAllTaskGroupsEmpty: Boolean =
            overdue.isEmpty() &&
                today.isEmpty() &&
                tomorrow.isEmpty() &&
                upcoming.isEmpty() &&
                noDate.isEmpty() &&
                completed.isEmpty()
    }
}
