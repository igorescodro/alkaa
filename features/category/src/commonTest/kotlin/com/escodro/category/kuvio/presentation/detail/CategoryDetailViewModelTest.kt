package com.escodro.category.kuvio.presentation.detail

import com.escodro.category.fake.ClockFake
import com.escodro.category.fake.GetCategoryDetailsFake
import com.escodro.category.fake.TimeZoneContextFake
import com.escodro.category.fake.UpdateTaskStatusFake
import com.escodro.category.kuvio.mapper.CategoryDetailMapper
import com.escodro.coroutines.AppCoroutineScope
import com.escodro.domain.model.Category
import com.escodro.domain.model.CategoryDetails
import com.escodro.domain.model.Task
import com.escodro.domain.model.TaskWithCategory
import com.escodro.navigationapi.destination.CategoryDestination
import com.escodro.resources.Res
import com.escodro.resources.home_title
import com.escodro.resources.home_title_categories
import com.escodro.test.rule.CoroutinesTestDispatcher
import com.escodro.test.rule.CoroutinesTestDispatcherImpl
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

internal class CategoryDetailViewModelTest :
    CoroutinesTestDispatcher by CoroutinesTestDispatcherImpl() {

    private val getCategoryDetails = GetCategoryDetailsFake()

    private val updateTaskStatus = UpdateTaskStatusFake()

    private val mapper = CategoryDetailMapper(
        clock = ClockFake(instant = Instant.parse("2025-01-15T10:00:00Z")),
        timeZoneContext = TimeZoneContextFake(),
    )

    @BeforeTest
    fun setup() {
        getCategoryDetails.clean()
        updateTaskStatus.clean()
    }

    @Test
    fun `check if initial state is loading without querying use case`() {
        val viewModel = getViewModel()

        assertEquals(expected = CategoryDetailViewState.Loading, actual = viewModel.state.value)
        assertTrue(getCategoryDetails.requestedCategoryIds.isEmpty())
    }

    @Test
    fun `check if loaded state is emitted for given category id`() = runTest {
        val category = Category(id = 1L, name = "Work", color = "#FF0000")
        val task = Task(
            id = 10L,
            title = "Review PR",
            categoryId = category.id,
            dueDate = Instant.parse("2025-01-15T14:00:00Z"),
        )
        getCategoryDetails.setCategoryDetails(
            CategoryDetails(
                category = category,
                openTaskCount = 1,
                completeTaskCount = 0,
                taskList = listOf(TaskWithCategory(task = task, category = category)),
            ),
        )
        val viewModel = getViewModel()

        viewModel.setCategory(
            categoryId = category.id,
            source = CategoryDestination.CategoryDetail.Source.Overview,
        )
        val state = viewModel.state.first { current ->
            current !is CategoryDetailViewState.Loading
        }

        assertTrue(state is CategoryDetailViewState.Loaded)
        assertEquals(expected = listOf<Long?>(1L), actual = getCategoryDetails.requestedCategoryIds)
        assertEquals(expected = Res.string.home_title, actual = state.data.toolbar.navigationText)
        assertEquals(expected = "Work", actual = state.data.header.title)
        assertEquals(expected = 1, actual = state.data.tasks.today.size)
    }

    @Test
    fun `check if loaded state is emitted when category id is null`() = runTest {
        val task = Task(id = 20L, title = "Uncategorized", categoryId = null)
        getCategoryDetails.setCategoryDetails(
            CategoryDetails(
                category = null,
                openTaskCount = 1,
                completeTaskCount = 0,
                taskList = listOf(TaskWithCategory(task = task, category = null)),
            ),
        )
        val viewModel = getViewModel()

        viewModel.setCategory(
            categoryId = null,
            source = CategoryDestination.CategoryDetail.Source.Category,
        )
        val state = viewModel.state.first { current ->
            current !is CategoryDetailViewState.Loading
        }

        assertTrue(state is CategoryDetailViewState.Loaded)
        assertEquals(expected = listOf<Long?>(null), actual = getCategoryDetails.requestedCategoryIds)
        assertEquals(
            expected = Res.string.home_title_categories,
            actual = state.data.toolbar.navigationText,
        )
        assertNull(state.data.header.title)
        assertEquals(expected = 1, actual = state.data.tasks.noDate.size)
    }

    @Test
    fun `check if error state is emitted when category is not found`() = runTest {
        getCategoryDetails.setCategoryDetails(null)
        val viewModel = getViewModel()

        viewModel.setCategory(
            categoryId = 99L,
            source = CategoryDestination.CategoryDetail.Source.Overview,
        )
        val state = viewModel.state.first { current ->
            current !is CategoryDetailViewState.Loading
        }

        assertTrue(state is CategoryDetailViewState.Error)
        assertTrue(state.cause is IllegalArgumentException)
    }

    @Test
    fun `check if error state is emitted when upstream throws an error`() = runTest {
        getCategoryDetails.isErrorThrown = true
        val viewModel = getViewModel()

        viewModel.setCategory(
            categoryId = 1L,
            source = CategoryDestination.CategoryDetail.Source.Overview,
        )
        val state = viewModel.state.first { current ->
            current !is CategoryDetailViewState.Loading
        }

        assertTrue(state is CategoryDetailViewState.Error)
    }

    @Test
    fun `check if updating category id switches to new category details`() = runTest {
        val work = Category(id = 1L, name = "Work", color = "#FF0000")
        val personal = Category(id = 2L, name = "Personal", color = "#42A5F5")
        val viewModel = getViewModel()
        val states = mutableListOf<CategoryDetailViewState>()
        val job = backgroundScope.launch(testDispatcher()) {
            viewModel.state
                .filterNot { current -> current is CategoryDetailViewState.Loading }
                .take(2)
                .toList(states)
        }

        getCategoryDetails.setCategoryDetails(
            CategoryDetails(
                category = work,
                openTaskCount = 0,
                completeTaskCount = 0,
                taskList = emptyList(),
            ),
        )
        getCategoryDetails.setCategoryDetails(
            CategoryDetails(
                category = personal,
                openTaskCount = 0,
                completeTaskCount = 0,
                taskList = emptyList(),
            ),
        )
        viewModel.setCategory(
            categoryId = work.id,
            source = CategoryDestination.CategoryDetail.Source.Overview,
        )
        testScheduler.advanceUntilIdle()

        viewModel.setCategory(
            categoryId = personal.id,
            source = CategoryDestination.CategoryDetail.Source.Category,
        )
        job.join()

        assertEquals(expected = listOf<Long?>(1L, 2L), actual = getCategoryDetails.requestedCategoryIds)
        assertEquals(expected = 2, actual = states.size)
        val first = states[0] as CategoryDetailViewState.Loaded
        val second = states[1] as CategoryDetailViewState.Loaded
        assertEquals(expected = "Work", actual = first.data.header.title)
        assertEquals(expected = Res.string.home_title, actual = first.data.toolbar.navigationText)
        assertEquals(expected = "Personal", actual = second.data.header.title)
        assertEquals(
            expected = Res.string.home_title_categories,
            actual = second.data.toolbar.navigationText,
        )
    }

    @Test
    fun `check if task status is updated`() {
        val taskId = 42L

        getViewModel().updateTaskStatus(taskId)

        assertTrue(updateTaskStatus.isTaskUpdated(taskId))
    }

    private fun getViewModel(): CategoryDetailViewModel =
        CategoryDetailViewModel(
            getCategoryDetails = getCategoryDetails,
            updateTaskStatusUseCase = updateTaskStatus,
            applicationScope = AppCoroutineScope(context = testDispatcher()),
            mapper = mapper,
        )
}
