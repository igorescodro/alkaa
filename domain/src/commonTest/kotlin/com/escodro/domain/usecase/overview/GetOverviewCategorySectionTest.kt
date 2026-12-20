package com.escodro.domain.usecase.overview

import com.escodro.domain.model.Category
import com.escodro.domain.model.OverviewCategory
import com.escodro.domain.model.Task
import com.escodro.domain.usecase.fake.CategoryRepositoryFake
import com.escodro.domain.usecase.fake.ClockFake
import com.escodro.domain.usecase.fake.TaskRepositoryFake
import com.escodro.domain.usecase.fake.TaskWithCategoryRepositoryFake
import com.escodro.domain.usecase.fake.TimeZoneContextFake
import com.escodro.domain.usecase.overview.implementation.GetOverviewCategorySectionImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class GetOverviewCategorySectionTest {

    private val taskRepository = TaskRepositoryFake()

    private val categoryRepository = CategoryRepositoryFake()

    private val clock = ClockFake()

    private val timeZoneContext = TimeZoneContextFake()

    private val taskWithCategoryRepository =
        TaskWithCategoryRepositoryFake(taskRepository, categoryRepository)

    private val getOverviewCategorySection = GetOverviewCategorySectionImpl(
        taskWithCategoryRepository = taskWithCategoryRepository,
        categoryRepository = categoryRepository,
        clock = clock,
        timeZoneContext = timeZoneContext,
    )

    @BeforeTest
    fun setup() = runTest {
        taskRepository.cleanTable()
        categoryRepository.cleanTable()
        timeZoneContext.timeZone = TimeZone.UTC
    }

    @Test
    fun test_if_empty_repository_returns_empty_list() = runTest {
        val result = getOverviewCategorySection().first()

        assertEquals(expected = emptyList(), actual = result)
    }

    @Test
    fun test_if_category_with_open_tasks_is_returned() = runTest {
        val category = Category(id = 1, name = "Work", color = "#42A5F5")
        categoryRepository.insertCategory(category)
        taskRepository.insertTask(Task(id = 1, title = "Task 1", categoryId = category.id))
        taskRepository.insertTask(Task(id = 2, title = "Task 2", categoryId = category.id))

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf(
                OverviewCategory(
                    id = 1,
                    name = "Work",
                    color = "#42A5F5",
                    taskCount = 2,
                    dueTodayCount = 0,
                ),
            ),
            actual = result,
        )
    }

    @Test
    fun test_if_categories_are_ordered_by_most_tasks_first() = runTest {
        val personal = Category(id = 1, name = "Personal", color = "#7E57C2")
        val work = Category(id = 2, name = "Work", color = "#42A5F5")
        listOf(personal, work).forEach { categoryRepository.insertCategory(it) }

        taskRepository.insertTask(Task(id = 1, title = "Personal 1", categoryId = personal.id))
        taskRepository.insertTask(Task(id = 2, title = "Work 1", categoryId = work.id))
        taskRepository.insertTask(Task(id = 3, title = "Work 2", categoryId = work.id))
        taskRepository.insertTask(Task(id = 4, title = "Work 3", categoryId = work.id))

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf("Work", "Personal"),
            actual = result.map { it.name },
        )
    }

    @Test
    fun test_if_completed_tasks_are_excluded_from_category_counts() = runTest {
        val work = Category(id = 1, name = "Work", color = "#42A5F5")
        categoryRepository.insertCategory(work)

        taskRepository.insertTask(
            Task(id = 1, title = "Open today", categoryId = work.id, dueDate = clock.now()),
        )
        taskRepository.insertTask(
            Task(id = 2, title = "Open anytime", categoryId = work.id),
        )
        taskRepository.insertTask(
            Task(
                id = 3,
                title = "Done today",
                categoryId = work.id,
                dueDate = clock.now(),
                isCompleted = true,
            ),
        )
        taskRepository.insertTask(
            Task(id = 4, title = "Done other", categoryId = work.id, isCompleted = true),
        )

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf(
                OverviewCategory(
                    id = 1,
                    name = "Work",
                    color = "#42A5F5",
                    taskCount = 2,
                    dueTodayCount = 1,
                ),
            ),
            actual = result,
        )
    }

    @Test
    fun test_if_all_categories_are_returned_ordered_by_most_tasks() = runTest {
        val categoriesWithCounts = listOf(
            Category(id = 1, name = "Work", color = "#42A5F5") to 5,
            Category(id = 2, name = "Personal", color = "#7E57C2") to 4,
            Category(id = 3, name = "Groceries", color = "#9CCC65") to 3,
            Category(id = 4, name = "Health", color = "#EC407A") to 2,
            Category(id = 5, name = "Finance", color = "#26A69A") to 1,
        )
        var taskId = 1L
        categoriesWithCounts.forEach { (category, count) ->
            categoryRepository.insertCategory(category)
            repeat(count) {
                taskRepository.insertTask(
                    Task(
                        id = taskId++,
                        title = "${category.name} $taskId",
                        categoryId = category.id,
                    ),
                )
            }
        }

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf("Work", "Personal", "Groceries", "Health", "Finance"),
            actual = result.map { it.name },
        )
    }

    @Test
    fun test_if_no_category_is_placed_last_regardless_of_task_count() = runTest {
        val work = Category(id = 1, name = "Work", color = "#42A5F5")
        val personal = Category(id = 2, name = "Personal", color = "#7E57C2")
        listOf(work, personal).forEach { categoryRepository.insertCategory(it) }

        var taskId = 1L
        repeat(3) {
            taskRepository.insertTask(
                Task(id = taskId++, title = "Work $taskId", categoryId = work.id),
            )
        }
        taskRepository.insertTask(
            Task(id = taskId++, title = "Personal 1", categoryId = personal.id),
        )
        repeat(6) {
            taskRepository.insertTask(
                Task(id = taskId++, title = "Uncategorized $taskId"),
            )
        }

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf("Work", "Personal", null),
            actual = result.map { it.name },
        )
    }

    @Test
    fun test_if_categories_without_tasks_are_also_returned() = runTest {
        val work = Category(id = 1, name = "Work", color = "#42A5F5")
        val groceries = Category(id = 2, name = "Groceries", color = "#9CCC65")
        listOf(work, groceries).forEach { categoryRepository.insertCategory(it) }
        taskRepository.insertTask(Task(id = 1, title = "Work 1", categoryId = work.id))
        taskRepository.insertTask(Task(id = 2, title = "Work 2", categoryId = work.id))

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf(
                OverviewCategory(
                    id = 1,
                    name = "Work",
                    color = "#42A5F5",
                    taskCount = 2,
                    dueTodayCount = 0,
                ),
                OverviewCategory(
                    id = 2,
                    name = "Groceries",
                    color = "#9CCC65",
                    taskCount = 0,
                    dueTodayCount = 0,
                ),
            ),
            actual = result,
        )
    }

    @Test
    fun test_if_completed_uncategorized_tasks_do_not_show_no_category() = runTest {
        val work = Category(id = 1, name = "Work", color = "#42A5F5")
        categoryRepository.insertCategory(work)
        taskRepository.insertTask(Task(id = 1, title = "Open work", categoryId = work.id))
        taskRepository.insertTask(Task(id = 2, title = "Done uncategorized", isCompleted = true))

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf("Work"),
            actual = result.map { it.name },
        )
    }

    @Test
    fun test_if_ordering_ignores_completed_tasks() = runTest {
        val personal = Category(id = 1, name = "Personal", color = "#7E57C2")
        val work = Category(id = 2, name = "Work", color = "#42A5F5")
        listOf(personal, work).forEach { categoryRepository.insertCategory(it) }

        var taskId = 1L
        taskRepository.insertTask(
            Task(id = taskId++, title = "Personal open", categoryId = personal.id),
        )
        repeat(5) {
            taskRepository.insertTask(
                Task(
                    id = taskId++,
                    title = "Personal done $taskId",
                    categoryId = personal.id,
                    isCompleted = true,
                ),
            )
        }
        repeat(2) {
            taskRepository.insertTask(
                Task(id = taskId++, title = "Work open $taskId", categoryId = work.id),
            )
        }

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf("Work", "Personal"),
            actual = result.map { it.name },
        )
    }

    @Test
    fun test_if_due_today_count_respects_timezone_and_excludes_other_days() = runTest {
        timeZoneContext.timeZone = TimeZone.of("UTC-03:00")
        clock.instant = Instant.parse("2027-01-02T01:00:00Z")

        val work = Category(id = 1, name = "Work", color = "#42A5F5")
        categoryRepository.insertCategory(work)
        taskRepository.insertTask(
            Task(
                id = 1,
                title = "Local today",
                categoryId = work.id,
                dueDate = Instant.parse("2027-01-01T12:00:00Z"),
            ),
        )
        taskRepository.insertTask(
            Task(
                id = 2,
                title = "Local tomorrow",
                categoryId = work.id,
                dueDate = Instant.parse("2027-01-02T04:00:00Z"),
            ),
        )
        taskRepository.insertTask(
            Task(
                id = 3,
                title = "Local yesterday",
                categoryId = work.id,
                dueDate = Instant.parse("2027-01-01T01:00:00Z"),
            ),
        )

        val result = getOverviewCategorySection().first()

        assertEquals(
            expected = listOf(
                OverviewCategory(
                    id = 1,
                    name = "Work",
                    color = "#42A5F5",
                    taskCount = 3,
                    dueTodayCount = 1,
                ),
            ),
            actual = result,
        )
    }
}
