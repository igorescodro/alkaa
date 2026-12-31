package com.escodro.category.kuvio.mapper

import androidx.compose.ui.graphics.Color
import com.escodro.category.fake.ClockFake
import com.escodro.category.fake.TimeZoneContextFake
import com.escodro.category.kuvio.presentation.detail.CategoryDetailData
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCategory
import com.escodro.designsystem.kuvio.icons.Categories
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.domain.model.Category
import com.escodro.domain.model.CategoryDetails
import com.escodro.domain.model.Task
import com.escodro.domain.model.TaskWithCategory
import com.escodro.navigationapi.destination.CategoryDestination
import com.escodro.resources.Res
import com.escodro.resources.TextResource
import com.escodro.resources.category_detail_edit
import com.escodro.resources.category_detail_subtitle
import com.escodro.resources.home_title
import com.escodro.resources.home_title_categories
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.FixedOffsetTimeZone
import kotlinx.datetime.UtcOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

internal class CategoryDetailMapperTest {

    private val clock = ClockFake(instant = Instant.parse("2025-01-15T10:00:00Z"))

    private val timeZoneContext = TimeZoneContextFake()

    private val mapper = CategoryDetailMapper(
        clock = clock,
        timeZoneContext = timeZoneContext,
    )

    @Test
    fun `check if category header maps title and percentage and color and progress`() {
        val category = Category(id = 1L, name = "Work", color = "#FF0000")
        val details = CategoryDetails(
            category = category,
            openTaskCount = 2,
            completeTaskCount = 4,
            taskList = emptyList(),
        )

        val result = mapper.toCategoryDetailData(
            details = details,
            source = CategoryDestination.CategoryDetail.Source.Overview,
        )

        assertEquals(
            expected = CategoryDetailData.Toolbar(
                navigationText = Res.string.home_title,
                ctaText = Res.string.category_detail_edit,
            ),
            actual = result.toolbar,
        )
        assertEquals(
            expected = CategoryDetailData.Header(
                title = "Work",
                subtitle = TextResource(
                    res = Res.string.category_detail_subtitle,
                    args = persistentListOf(2, 4, 67),
                ),
                color = Color(0xFFFF0000),
                icon = KuvioIcons.Categories,
                progress = 4f / 6f,
            ),
            actual = result.header,
        )
        assertTrue(result.tasks.areAllTaskGroupsEmpty)
    }

    @Test
    fun `check if category source maps categories toolbar navigation text`() {
        val details = CategoryDetails(
            category = Category(id = 1L, name = "Work", color = "#FF0000"),
            openTaskCount = 0,
            completeTaskCount = 0,
            taskList = emptyList(),
        )

        val result = mapper.toCategoryDetailData(
            details = details,
            source = CategoryDestination.CategoryDetail.Source.Category,
        )

        assertEquals(
            expected = CategoryDetailData.Toolbar(
                navigationText = Res.string.home_title_categories,
                ctaText = Res.string.category_detail_edit,
            ),
            actual = result.toolbar,
        )
    }

    @Test
    fun `check if uncategorized empty details map fallback color and zero progress`() {
        val details = CategoryDetails(
            category = null,
            openTaskCount = 0,
            completeTaskCount = 0,
            taskList = emptyList(),
        )

        val result = mapper.toHeader(details)

        assertEquals(
            expected = CategoryDetailData.Header(
                title = null,
                subtitle = TextResource(
                    res = Res.string.category_detail_subtitle,
                    args = persistentListOf(0, 0, 0),
                ),
                color = KuvioColors.Category.NoCategory,
                icon = KuvioIcons.Categories,
                progress = 0f,
            ),
            actual = result,
        )
    }

    @Test
    fun `check if tasks are grouped by due timeframe and completion status`() {
        val category = Category(id = 1L, name = "Personal", color = "#42A5F5")
        val uiCategory = KuvioTaskCategory(name = "Personal", color = Color(0xFF42A5F5))

        val overdueTask = Task(
            id = 1L,
            title = "Overdue",
            description = "Late",
            isCompleted = false,
            categoryId = category.id,
            dueDate = Instant.parse("2025-01-14T08:05:00Z"),
        )
        val todayTask = Task(
            id = 2L,
            title = "Today",
            isCompleted = false,
            categoryId = category.id,
            dueDate = Instant.parse("2025-01-15T14:30:00Z"),
        )
        val tomorrowTask = Task(
            id = 3L,
            title = "Tomorrow",
            isCompleted = false,
            categoryId = category.id,
            dueDate = Instant.parse("2025-01-16T09:00:00Z"),
        )
        val upcomingTask = Task(
            id = 4L,
            title = "Upcoming",
            isCompleted = false,
            categoryId = category.id,
            dueDate = Instant.parse("2025-01-20T18:45:00Z"),
        )
        val noDateTask = Task(
            id = 5L,
            title = "No Date",
            isCompleted = false,
            categoryId = category.id,
            dueDate = null,
        )
        val completedOverdueTask = Task(
            id = 6L,
            title = "Completed",
            isCompleted = true,
            categoryId = category.id,
            dueDate = Instant.parse("2025-01-13T11:00:00Z"),
        )

        val result = mapper.toGroupedTasks(
            listOf(
                overdueTask,
                todayTask,
                tomorrowTask,
                upcomingTask,
                noDateTask,
                completedOverdueTask,
            ).map { task -> TaskWithCategory(task = task, category = category) },
        )

        assertEquals(
            expected = CategoryDetailData.GroupedTasks(
                overdue = persistentListOf(
                    CategoryDetailData.TaskItem(
                        id = 1L,
                        card = KuvioTaskCardItem(
                            title = "Overdue",
                            description = "Late",
                            isCompleted = false,
                            dueLabel = "08:05",
                            isUrgent = true,
                            category = uiCategory,
                        ),
                    ),
                ),
                today = persistentListOf(
                    CategoryDetailData.TaskItem(
                        id = 2L,
                        card = KuvioTaskCardItem(
                            title = "Today",
                            isCompleted = false,
                            dueLabel = "14:30",
                            isUrgent = false,
                            category = uiCategory,
                        ),
                    ),
                ),
                tomorrow = persistentListOf(
                    CategoryDetailData.TaskItem(
                        id = 3L,
                        card = KuvioTaskCardItem(
                            title = "Tomorrow",
                            isCompleted = false,
                            dueLabel = "09:00",
                            isUrgent = false,
                            category = uiCategory,
                        ),
                    ),
                ),
                upcoming = persistentListOf(
                    CategoryDetailData.TaskItem(
                        id = 4L,
                        card = KuvioTaskCardItem(
                            title = "Upcoming",
                            isCompleted = false,
                            dueLabel = "18:45",
                            isUrgent = false,
                            category = uiCategory,
                        ),
                    ),
                ),
                noDate = persistentListOf(
                    CategoryDetailData.TaskItem(
                        id = 5L,
                        card = KuvioTaskCardItem(
                            title = "No Date",
                            isCompleted = false,
                            dueLabel = null,
                            isUrgent = false,
                            category = uiCategory,
                        ),
                    ),
                ),
                completed = persistentListOf(
                    CategoryDetailData.TaskItem(
                        id = 6L,
                        card = KuvioTaskCardItem(
                            title = "Completed",
                            isCompleted = true,
                            dueLabel = "11:00",
                            isUrgent = false,
                            category = uiCategory,
                        ),
                    ),
                ),
            ),
            actual = result,
        )
    }

    @Test
    fun `check if local timezone shifts due date bucket and time label`() {
        timeZoneContext.timeZone = FixedOffsetTimeZone(UtcOffset(hours = -5))
        clock.instant = Instant.parse("2025-01-15T15:00:00Z")
        val task = TaskWithCategory(
            task = Task(
                id = 10L,
                title = "Late night",
                dueDate = Instant.parse("2025-01-16T02:30:00Z"),
            ),
            category = null,
        )

        val result = mapper.toGroupedTasks(listOf(task))

        assertEquals(
            expected = persistentListOf(
                CategoryDetailData.TaskItem(
                    id = 10L,
                    card = KuvioTaskCardItem(
                        title = "Late night",
                        isCompleted = false,
                        dueLabel = "21:30",
                        isUrgent = false,
                        category = null,
                    ),
                ),
            ),
            actual = result.today,
        )
        assertTrue(result.tomorrow.isEmpty())
    }
}
