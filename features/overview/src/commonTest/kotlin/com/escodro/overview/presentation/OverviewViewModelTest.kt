package com.escodro.overview.presentation

import com.escodro.coroutines.AppCoroutineScope
import com.escodro.domain.model.Category
import com.escodro.domain.model.GreetingPeriod
import com.escodro.domain.model.OverviewCategory
import com.escodro.domain.model.OverviewHeader
import com.escodro.domain.model.Task
import com.escodro.domain.model.TaskWithCategory
import com.escodro.overview.fake.ClockFake
import com.escodro.overview.fake.GetOverviewCategorySectionFake
import com.escodro.overview.fake.GetOverviewHeaderFake
import com.escodro.overview.fake.GetTasksWithDueDateFake
import com.escodro.overview.fake.OverviewDateProviderFake
import com.escodro.overview.fake.TimeZoneContextFake
import com.escodro.overview.fake.UpdateTaskStatusFake
import com.escodro.overview.mapper.OverviewMapper
import com.escodro.test.rule.CoroutinesTestDispatcher
import com.escodro.test.rule.CoroutinesTestDispatcherImpl
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

internal class OverviewViewModelTest :
    CoroutinesTestDispatcher by CoroutinesTestDispatcherImpl() {

    private val getOverviewHeader = GetOverviewHeaderFake()

    private val getOverviewCategorySection = GetOverviewCategorySectionFake()

    private val getTasksWithDueDate = GetTasksWithDueDateFake()

    private val updateTaskStatus = UpdateTaskStatusFake()

    private val mapper = OverviewMapper(
        clock = ClockFake(),
        timeZoneContext = TimeZoneContextFake(),
        dateProvider = OverviewDateProviderFake(),
    )

    @BeforeTest
    fun setup() {
        getOverviewHeader.clean()
        getOverviewCategorySection.clean()
        getTasksWithDueDate.clean()
        updateTaskStatus.clean()
    }

    @Test
    fun `check if initial state is loading`() {
        assertEquals(expected = OverviewViewState.Loading, actual = getViewModel().state.value)
    }

    @Test
    fun `check if loaded state is emitted when categories and tasks exist`() = runTest {
        // Given overview categories and upcoming tasks
        val category = Category(id = 1L, name = "Work", color = "#FF0000")
        getOverviewHeader.setHeader(
            OverviewHeader(
                date = LocalDate(year = 2025, month = 1, day = 15),
                greetingPeriod = GreetingPeriod.Morning,
                dueTodayCount = 1,
                doneTodayCount = 0,
            ),
        )
        getOverviewCategorySection.setCategories(
            listOf(
                OverviewCategory(
                    id = 1L,
                    name = "Work",
                    color = "#FF0000",
                    taskCount = 1,
                    dueTodayCount = 1,
                ),
            ),
        )
        getTasksWithDueDate.setTasks(
            listOf(
                TaskWithCategory(
                    task = Task(
                        id = 10L,
                        title = "Review PR",
                        dueDate = Instant.parse("2025-01-15T14:00:00Z"),
                    ),
                    category = category,
                ),
            ),
        )

        // When the overview state is collected
        val state = getViewModel().state.first { current -> current !is OverviewViewState.Loading }

        // Then loaded state is returned with the 7-day window requested
        assertTrue(state is OverviewViewState.Loaded)
        assertEquals(expected = 7.days, actual = getTasksWithDueDate.lastDuration)
        assertEquals(expected = 1, actual = state.data.categories.highlighted.size)
        assertEquals(expected = 1, actual = state.data.tasks.today.size)
    }

    @Test
    fun `check if loaded state is emitted when only categories exist`() = runTest {
        // Given categories with no upcoming tasks
        getOverviewCategorySection.setCategories(
            listOf(
                OverviewCategory(
                    id = 1L,
                    name = "Work",
                    color = "#FF0000",
                    taskCount = 0,
                    dueTodayCount = 0,
                ),
            ),
        )

        // When the overview state is collected
        val state = getViewModel().state.first { current -> current !is OverviewViewState.Loading }

        // Then loaded state is returned with empty task groups
        assertTrue(state is OverviewViewState.Loaded)
        assertTrue(state.data.tasks.areAllTaskGroupsEmpty)
    }

    @Test
    fun `check if loaded state is emitted when only tasks exist`() = runTest {
        // Given upcoming tasks and no category summaries
        getTasksWithDueDate.setTasks(
            listOf(
                TaskWithCategory(
                    task = Task(
                        id = 10L,
                        title = "Review PR",
                        dueDate = Instant.parse("2025-01-15T14:00:00Z"),
                    ),
                    category = null,
                ),
            ),
        )

        // When the overview state is collected
        val state = getViewModel().state.first { current -> current !is OverviewViewState.Loading }

        // Then loaded state is returned
        assertTrue(state is OverviewViewState.Loaded)
        assertEquals(expected = 1, actual = state.data.tasks.today.size)
    }

    @Test
    fun `check if empty state is emitted when categories and tasks are empty`() = runTest {
        // Given empty categories and empty tasks, when overview is collected
        val state = getViewModel().state.first { current -> current !is OverviewViewState.Loading }

        // Then empty state is returned
        assertTrue(state is OverviewViewState.Empty)
    }

    @Test
    fun `check if error state is emitted when upstream throws an error`() = runTest {
        // Given an error from an upstream use case
        getTasksWithDueDate.isErrorThrown = true

        // When overview is collected
        val state = getViewModel().state.first { current -> current !is OverviewViewState.Loading }

        // Then error state is returned
        assertTrue(state is OverviewViewState.Error)
    }

    @Test
    fun `check if greeting remains stable across updates in the same period`() = runTest {
        // Given initial loaded tasks in the morning period
        val task = TaskWithCategory(
            task = Task(
                id = 10L,
                title = "Initial task",
                dueDate = Instant.parse("2025-01-15T14:00:00Z"),
            ),
            category = null,
        )
        getTasksWithDueDate.setTasks(listOf(task))

        val states = mutableListOf<OverviewViewState>()
        val job = backgroundScope.launch(testDispatcher()) {
            getViewModel().state
                .filterNot { current -> current is OverviewViewState.Loading }
                .take(2)
                .toList(states)
        }

        // When tasks update while the greeting period stays Morning
        getTasksWithDueDate.setTasks(
            listOf(
                task,
                TaskWithCategory(
                    task = Task(
                        id = 11L,
                        title = "Follow-up task",
                        dueDate = Instant.parse("2025-01-16T14:00:00Z"),
                    ),
                    category = null,
                ),
            ),
        )
        job.join()

        // Then the greeting does not re-roll between emissions
        assertEquals(expected = 2, actual = states.size)
        val first = states[0] as OverviewViewState.Loaded
        val second = states[1] as OverviewViewState.Loaded
        assertEquals(expected = first.data.header.greeting, actual = second.data.header.greeting)
    }

    @Test
    fun `check if task status is updated`() {
        // Given a task id
        val taskId = 42L

        // When updateTaskStatus is called
        getViewModel().updateTaskStatus(taskId)

        // Then the task status use case is invoked for that id
        assertTrue(updateTaskStatus.isTaskUpdated(taskId))
    }

    private fun getViewModel(): OverviewViewModel =
        OverviewViewModel(
            getOverviewHeader = getOverviewHeader,
            getOverviewCategorySection = getOverviewCategorySection,
            getTasksWithDueDate = getTasksWithDueDate,
            updateTaskStatusUseCase = updateTaskStatus,
            applicationScope = AppCoroutineScope(context = testDispatcher()),
            mapper = mapper,
        )
}
