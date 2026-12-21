package com.escodro.domain.usecase.overview

import com.escodro.domain.model.Task
import com.escodro.domain.usecase.fake.CategoryRepositoryFake
import com.escodro.domain.usecase.fake.ClockFake
import com.escodro.domain.usecase.fake.TaskRepositoryFake
import com.escodro.domain.usecase.fake.TaskWithCategoryRepositoryFake
import com.escodro.domain.usecase.fake.TimeZoneContextFake
import com.escodro.domain.usecase.overview.implementation.GetTasksWithDueDateImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

internal class GetTasksWithDueDateTest {

    private val taskRepository = TaskRepositoryFake()

    private val categoryRepository = CategoryRepositoryFake()

    private val taskWithCategoryRepository =
        TaskWithCategoryRepositoryFake(taskRepository, categoryRepository)

    private val clock = ClockFake()

    private val timeZoneContext = TimeZoneContextFake()

    private val getTasksWithDueDate = GetTasksWithDueDateImpl(
        taskWithCategoryRepository = taskWithCategoryRepository,
        clock = clock,
        timeZoneContext = timeZoneContext,
    )

    @BeforeTest
    fun setup() {
        clock.instant = Instant.parse("2026-06-15T10:00:00Z")
        timeZoneContext.timeZone = TimeZone.UTC
    }

    @AfterTest
    fun tearDown() = runTest {
        taskRepository.cleanTable()
        categoryRepository.cleanTable()
    }

    @Test
    fun test_if_uncompleted_tasks_with_due_date_within_duration_are_returned() = runTest {
        val task = Task(
            id = 1,
            title = "Task due soon",
            dueDate = Instant.parse("2026-06-17T14:00:00Z"),
        )
        taskRepository.insertTask(task)

        val result = getTasksWithDueDate(duration = 7.days).first()

        assertEquals(expected = listOf(task), actual = result.map { item -> item.task })
    }

    @Test
    fun test_if_completed_tasks_are_excluded() = runTest {
        val uncompletedTask = Task(
            id = 1,
            title = "Open task",
            dueDate = Instant.parse("2026-06-17T14:00:00Z"),
            isCompleted = false,
        )
        val completedTask = Task(
            id = 2,
            title = "Completed task",
            dueDate = Instant.parse("2026-06-17T14:00:00Z"),
            isCompleted = true,
        )
        taskRepository.insertTask(uncompletedTask)
        taskRepository.insertTask(completedTask)

        val result = getTasksWithDueDate(duration = 7.days).first()

        assertEquals(expected = listOf(uncompletedTask), actual = result.map { item -> item.task })
    }

    @Test
    fun test_if_tasks_without_due_date_are_excluded() = runTest {
        val taskWithDueDate = Task(
            id = 1,
            title = "Dated task",
            dueDate = Instant.parse("2026-06-17T14:00:00Z"),
        )
        val taskWithoutDueDate = Task(
            id = 2,
            title = "Undated task",
            dueDate = null,
        )
        taskRepository.insertTask(taskWithDueDate)
        taskRepository.insertTask(taskWithoutDueDate)

        val result = getTasksWithDueDate(duration = 7.days).first()

        assertEquals(expected = listOf(taskWithDueDate), actual = result.map { item -> item.task })
    }

    @Test
    fun test_if_tasks_due_beyond_duration_are_excluded() = runTest {
        val taskWithinDuration = Task(
            id = 1,
            title = "Within duration",
            dueDate = Instant.parse("2026-06-22T10:00:00Z"),
        )
        val taskBeyondDuration = Task(
            id = 2,
            title = "Beyond duration",
            dueDate = Instant.parse("2026-06-23T10:00:00Z"),
        )
        taskRepository.insertTask(taskWithinDuration)
        taskRepository.insertTask(taskBeyondDuration)

        val result = getTasksWithDueDate(duration = 7.days).first()

        assertEquals(
            expected = listOf(taskWithinDuration),
            actual = result.map { item -> item.task },
        )
    }

    @Test
    fun test_if_due_date_cutoff_ignores_time_of_day() = runTest {
        val taskAtEndOfLastDay = Task(
            id = 1,
            title = "End of last day",
            dueDate = Instant.parse("2026-06-22T23:59:59Z"),
        )
        val taskAtStartOfNextDay = Task(
            id = 2,
            title = "Start of next day",
            dueDate = Instant.parse("2026-06-23T00:00:00Z"),
        )
        taskRepository.insertTask(taskAtEndOfLastDay)
        taskRepository.insertTask(taskAtStartOfNextDay)

        val result = getTasksWithDueDate(duration = 7.days).first()

        assertEquals(
            expected = listOf(taskAtEndOfLastDay),
            actual = result.map { item -> item.task },
        )
    }

    @Test
    fun test_if_due_date_cutoff_uses_local_time_zone() = runTest {
        clock.instant = Instant.parse("2026-06-15T02:00:00Z") // 2026-06-14 23:00 in UTC-3
        timeZoneContext.timeZone = TimeZone.of("America/Sao_Paulo")
        val taskWithinLocalCutoff = Task(
            id = 1,
            title = "Still local June 21",
            dueDate = Instant.parse("2026-06-22T02:30:00Z"), // 2026-06-21 23:30 in UTC-3
        )
        val taskBeyondLocalCutoff = Task(
            id = 2,
            title = "Already local June 22",
            dueDate = Instant.parse("2026-06-22T03:30:00Z"), // 2026-06-22 00:30 in UTC-3
        )
        taskRepository.insertTask(taskWithinLocalCutoff)
        taskRepository.insertTask(taskBeyondLocalCutoff)

        val result = getTasksWithDueDate(duration = 7.days).first()

        assertEquals(
            expected = listOf(taskWithinLocalCutoff),
            actual = result.map { item -> item.task },
        )
    }

    @Test
    fun test_if_overdue_tasks_are_included() = runTest {
        val overdueTask = Task(
            id = 1,
            title = "Overdue task",
            dueDate = Instant.parse("2026-06-10T10:00:00Z"),
        )
        val todayTask = Task(
            id = 2,
            title = "Today task",
            dueDate = Instant.parse("2026-06-15T10:00:00Z"),
        )
        taskRepository.insertTask(overdueTask)
        taskRepository.insertTask(todayTask)

        val result = getTasksWithDueDate(duration = 7.days).first()

        assertEquals(
            expected = listOf(overdueTask, todayTask),
            actual = result.map { item -> item.task },
        )
    }

    @Test
    fun test_if_tasks_are_sorted_by_due_date_ascending() = runTest {
        val laterTask = Task(
            id = 1,
            title = "Later task",
            dueDate = Instant.parse("2026-06-18T12:00:00Z"),
        )
        val overdueTask = Task(
            id = 2,
            title = "Overdue task",
            dueDate = Instant.parse("2026-06-14T09:00:00Z"),
        )
        val todayEveningTask = Task(
            id = 3,
            title = "Today evening task",
            dueDate = Instant.parse("2026-06-15T18:00:00Z"),
        )
        val todayMorningTask = Task(
            id = 4,
            title = "Today morning task",
            dueDate = Instant.parse("2026-06-15T08:00:00Z"),
        )
        listOf(laterTask, overdueTask, todayEveningTask, todayMorningTask).forEach { task ->
            taskRepository.insertTask(task)
        }

        val result = getTasksWithDueDate(duration = 7.days).first()

        assertEquals(
            expected = listOf(overdueTask, todayMorningTask, todayEveningTask, laterTask),
            actual = result.map { item -> item.task },
        )
    }

    @Test
    fun test_if_duration_adds_calendar_days_across_dst_transition() = runTest {
        clock.instant = Instant.parse("2026-03-08T04:30:00Z") // 2026-03-07 23:30 in EST
        timeZoneContext.timeZone = TimeZone.of("America/New_York")
        val taskWithinOneDay = Task(
            id = 1,
            title = "Due on March 8",
            dueDate = Instant.parse("2026-03-08T16:00:00Z"), // 2026-03-08 12:00 in EDT
        )
        val taskTwoDaysAhead = Task(
            id = 2,
            title = "Due on March 9",
            dueDate = Instant.parse("2026-03-09T12:00:00Z"), // 2026-03-09 08:00 in EDT
        )
        taskRepository.insertTask(taskWithinOneDay)
        taskRepository.insertTask(taskTwoDaysAhead)

        val result = getTasksWithDueDate(duration = 1.days).first()

        assertEquals(
            expected = listOf(taskWithinOneDay),
            actual = result.map { item -> item.task },
        )
    }
}
