package com.escodro.domain.usecase.overview

import com.escodro.domain.model.GreetingPeriod
import com.escodro.domain.model.Task
import com.escodro.domain.usecase.fake.CategoryRepositoryFake
import com.escodro.domain.usecase.fake.ClockFake
import com.escodro.domain.usecase.fake.TaskRepositoryFake
import com.escodro.domain.usecase.fake.TaskWithCategoryRepositoryFake
import com.escodro.domain.usecase.fake.TimeZoneContextFake
import com.escodro.domain.usecase.overview.implementation.GetOverviewHeaderImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

internal class GetOverviewHeaderTest {

    private val taskRepository = TaskRepositoryFake()

    private val categoryRepository = CategoryRepositoryFake()

    private val taskWithCategoryRepository =
        TaskWithCategoryRepositoryFake(taskRepository, categoryRepository)

    private val clock = ClockFake()

    private val timeZoneContext = TimeZoneContextFake()

    private val getOverviewHeader = GetOverviewHeaderImpl(
        taskWithCategoryRepository = taskWithCategoryRepository,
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
    fun test_if_current_local_date_is_returned() = runTest {
        val localDate = clock.now().toLocalDateTime(timeZoneContext.currentTimeZone())

        val overviewHeader = getOverviewHeader().first()

        assertEquals(expected = localDate.date, actual = overviewHeader.date)
    }

    @Test
    fun test_if_only_tasks_due_today_are_counted() = runTest {
        val task1 = Task(title = "Bem me quer 1", dueDate = clock.now())
        val task2 = Task(title = "Mal me quer 2", dueDate = clock.now() - 1.days)
        val task3 = Task(title = "Bem me quer 3", dueDate = clock.now())
        val task4 = Task(title = "Mal me quer 4", dueDate = clock.now())
        val taskList = listOf(task1, task2, task3, task4)
        taskList.forEach { task -> taskRepository.insertTask(task) }

        val overviewHeader = getOverviewHeader().first()

        assertEquals(expected = 3, actual = overviewHeader.dueTodayCount)
    }

    @Test
    fun test_if_completed_tasks_due_today_are_not_counted() = runTest {
        val openDueToday = Task(title = "Bem me quer 1", dueDate = clock.now(), isCompleted = false)
        val completedDueToday = Task(
            title = "Mal me quer 2",
            dueDate = clock.now(),
            isCompleted = true,
        )
        val taskList = listOf(openDueToday, completedDueToday)
        taskList.forEach { task -> taskRepository.insertTask(task) }

        val overviewHeader = getOverviewHeader().first()

        assertEquals(expected = 1, actual = overviewHeader.dueTodayCount)
    }

    @Test
    fun test_if_only_tasks_completed_today_are_counted() = runTest {
        val task1 = Task(
            title = "Bem me quer 1",
            dueDate = clock.now() - 3.days,
            completedDate = clock.now(),
            isCompleted = true,
        )
        val task2 =
            Task(
                title = "Mal me quer 2",
                dueDate = clock.now() + 4.days,
                completedDate = clock.now() - 1.days,
                isCompleted = true,
            )
        val task3 = Task(
            title = "Bem me quer 3",
            dueDate = clock.now(),
            completedDate = clock.now() + 1.days,
            isCompleted = true,
        )
        val task4 = Task(title = "Mal me quer 4", dueDate = clock.now(), isCompleted = false)
        val taskList = listOf(task1, task2, task3, task4)
        taskList.forEach { task -> taskRepository.insertTask(task) }

        val overviewHeader = getOverviewHeader().first()

        assertEquals(expected = 1, actual = overviewHeader.doneTodayCount)
    }

    @Test
    fun test_if_morning_greeting_is_returned_between_5am_and_12pm() = runTest {
        clock.instant = Instant.parse("2027-01-01T05:00:00Z")
        var overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Morning, actual = overviewHeader.greetingPeriod)

        clock.instant = Instant.parse("2027-01-01T09:00:00Z")
        overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Morning, actual = overviewHeader.greetingPeriod)

        clock.instant = Instant.parse("2027-01-01T11:59:59Z")
        overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Morning, actual = overviewHeader.greetingPeriod)
    }

    @Test
    fun test_if_afternoon_greeting_is_returned_between_12pm_and_5pm() = runTest {
        clock.instant = Instant.parse("2027-01-01T12:00:00Z")
        var overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Afternoon, actual = overviewHeader.greetingPeriod)

        clock.instant = Instant.parse("2027-01-01T14:30:00Z")
        overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Afternoon, actual = overviewHeader.greetingPeriod)

        clock.instant = Instant.parse("2027-01-01T16:59:59Z")
        overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Afternoon, actual = overviewHeader.greetingPeriod)
    }

    @Test
    fun test_if_evening_greeting_covers_night_and_early_morning() = runTest {
        clock.instant = Instant.parse("2027-01-01T17:00:00Z")
        var overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Evening, actual = overviewHeader.greetingPeriod)

        clock.instant = Instant.parse("2027-01-01T23:59:59Z")
        overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Evening, actual = overviewHeader.greetingPeriod)

        clock.instant = Instant.parse("2027-01-01T00:00:00Z")
        overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Evening, actual = overviewHeader.greetingPeriod)

        clock.instant = Instant.parse("2027-01-01T04:59:59Z")
        overviewHeader = getOverviewHeader().first()
        assertEquals(expected = GreetingPeriod.Evening, actual = overviewHeader.greetingPeriod)
    }

    @Test
    fun test_if_empty_repository_returns_zero_counts() = runTest {
        val overviewHeader = getOverviewHeader().first()

        assertEquals(expected = 0, actual = overviewHeader.dueTodayCount)
        assertEquals(expected = 0, actual = overviewHeader.doneTodayCount)
    }

    @Test
    fun test_if_dateless_and_reopened_tasks_are_handled() = runTest {
        val openDatelessTask = Task(title = "Dateless open", dueDate = null, isCompleted = false)
        val doneDatelessTask = Task(
            title = "Dateless done today",
            dueDate = null,
            completedDate = clock.now(),
            isCompleted = true,
        )
        val staleCompletedDateTask = Task(
            title = "Reopened task",
            dueDate = null,
            completedDate = clock.now(),
            isCompleted = false,
        )
        listOf(openDatelessTask, doneDatelessTask, staleCompletedDateTask)
            .forEach { task -> taskRepository.insertTask(task) }

        val overviewHeader = getOverviewHeader().first()

        assertEquals(expected = 0, actual = overviewHeader.dueTodayCount)
        assertEquals(expected = 1, actual = overviewHeader.doneTodayCount)
    }

    @Test
    fun test_if_header_respects_timezone_across_midnight() = runTest {
        timeZoneContext.timeZone = TimeZone.of("UTC-03:00")
        clock.instant = Instant.parse("2027-01-02T01:00:00Z")
        val taskDueLocalToday = Task(
            title = "Late evening task",
            dueDate = Instant.parse("2027-01-01T12:00:00Z"),
        )
        val taskDoneUtcTomorrow = Task(
            title = "Completed early UTC tomorrow",
            completedDate = Instant.parse("2027-01-02T02:30:00Z"),
            isCompleted = true,
        )
        listOf(taskDueLocalToday, taskDoneUtcTomorrow)
            .forEach { task -> taskRepository.insertTask(task) }

        val overviewHeader = getOverviewHeader().first()

        assertEquals(
            expected = LocalDate(year = 2027, month = 1, day = 1),
            actual = overviewHeader.date,
        )
        assertEquals(expected = GreetingPeriod.Evening, actual = overviewHeader.greetingPeriod)
        assertEquals(expected = 1, actual = overviewHeader.dueTodayCount)
        assertEquals(expected = 1, actual = overviewHeader.doneTodayCount)
    }
}
