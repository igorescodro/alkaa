package com.escodro.domain.usecase.category

import com.escodro.domain.model.Category
import com.escodro.domain.model.CategoryDetails
import com.escodro.domain.model.Task
import com.escodro.domain.model.TaskWithCategory
import com.escodro.domain.usecase.category.implementation.GetCategoryDetailsImpl
import com.escodro.domain.usecase.fake.CategoryRepositoryFake
import com.escodro.domain.usecase.fake.TaskRepositoryFake
import com.escodro.domain.usecase.fake.TaskWithCategoryRepositoryFake
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class GetCategoryDetailsTest {

    private val taskRepository = TaskRepositoryFake()

    private val categoryRepository = CategoryRepositoryFake()

    private val taskWithCategoryRepository =
        TaskWithCategoryRepositoryFake(taskRepository, categoryRepository)

    private val getCategoryDetails = GetCategoryDetailsImpl(
        categoryRepository = categoryRepository,
        taskWithCategoryRepository = taskWithCategoryRepository,
    )

    @BeforeTest
    fun setup() = runTest {
        taskRepository.cleanTable()
        categoryRepository.cleanTable()
    }

    @Test
    fun test_if_non_existent_category_returns_null() = runTest {
        val result = getCategoryDetails(categoryId = 1L).first()

        assertNull(result)
    }

    @Test
    fun test_if_existing_category_without_tasks_returns_empty_details() = runTest {
        val category = Category(id = 1, name = "Work", color = "#42A5F5")
        categoryRepository.insertCategory(category)

        val result = getCategoryDetails(categoryId = category.id).first()

        assertEquals(
            expected = CategoryDetails(
                category = category,
                openTaskCount = 0,
                completeTaskCount = 0,
                taskList = emptyList(),
            ),
            actual = result,
        )
    }

    @Test
    fun test_if_null_category_id_returns_uncategorized_tasks_only() = runTest {
        val work = Category(id = 1, name = "Work", color = "#42A5F5")
        val categorizedTask = Task(id = 1, title = "Categorized", categoryId = work.id)
        val openTask = Task(id = 2, title = "Open", isCompleted = false, categoryId = null)
        val completedTask = Task(id = 3, title = "Done", isCompleted = true, categoryId = null)
        categoryRepository.insertCategory(work)
        taskRepository.insertTask(categorizedTask)
        taskRepository.insertTask(openTask)
        taskRepository.insertTask(completedTask)

        val result = getCategoryDetails(categoryId = null).first()

        assertEquals(
            expected = CategoryDetails(
                category = null,
                openTaskCount = 1,
                completeTaskCount = 1,
                taskList = listOf(
                    TaskWithCategory(task = openTask, category = null),
                    TaskWithCategory(task = completedTask, category = null),
                ),
            ),
            actual = result,
        )
    }

    @Test
    fun test_if_details_update_when_tasks_change() = runTest {
        val category = Category(id = 1, name = "Work", color = "#42A5F5")
        val openTask = Task(id = 1, title = "Task 1", isCompleted = false, categoryId = category.id)
        val completedTask = openTask.copy(isCompleted = true)
        val initialTasks = listOf(TaskWithCategory(task = openTask, category = category))
        val updatedTasks = listOf(TaskWithCategory(task = completedTask, category = category))
        categoryRepository.insertCategory(category)
        taskRepository.insertTask(openTask)
        val emissions = mutableListOf<CategoryDetails?>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            getCategoryDetails(categoryId = category.id).collect { emissions.add(it) }
        }
        testScheduler.advanceUntilIdle()

        taskRepository.updateTask(completedTask)
        testScheduler.advanceUntilIdle()
        job.cancel()

        assertEquals(
            expected = listOf<CategoryDetails?>(
                CategoryDetails(
                    category = category,
                    openTaskCount = 1,
                    completeTaskCount = 0,
                    taskList = initialTasks,
                ),
                CategoryDetails(
                    category = category,
                    openTaskCount = 0,
                    completeTaskCount = 1,
                    taskList = updatedTasks,
                ),
            ),
            actual = emissions,
        )
    }

    @Test
    fun test_if_details_update_when_category_changes() = runTest {
        val initialCategory = Category(id = 1, name = "Work", color = "#42A5F5")
        val updatedCategory = initialCategory.copy(name = "Personal")
        categoryRepository.insertCategory(initialCategory)
        val emissions = mutableListOf<CategoryDetails?>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            getCategoryDetails(categoryId = initialCategory.id).collect { emissions.add(it) }
        }
        testScheduler.advanceUntilIdle()

        categoryRepository.updateCategory(updatedCategory)
        testScheduler.advanceUntilIdle()
        job.cancel()

        assertEquals(
            expected = listOf<CategoryDetails?>(
                CategoryDetails(
                    category = initialCategory,
                    openTaskCount = 0,
                    completeTaskCount = 0,
                    taskList = emptyList(),
                ),
                CategoryDetails(
                    category = updatedCategory,
                    openTaskCount = 0,
                    completeTaskCount = 0,
                    taskList = emptyList(),
                ),
            ),
            actual = emissions,
        )
    }

    @Test
    fun test_if_existing_category_with_tasks_returns_counts_and_matching_tasks() = runTest {
        val work = Category(id = 1, name = "Work", color = "#42A5F5")
        val personal = Category(id = 2, name = "Personal", color = "#7E57C2")
        val workOpen1 = Task(id = 1, title = "Open 1", isCompleted = false, categoryId = work.id)
        val workOpen2 = Task(id = 2, title = "Open 2", isCompleted = false, categoryId = work.id)
        val workDone = Task(id = 3, title = "Done", isCompleted = true, categoryId = work.id)
        val personalTask = Task(id = 4, title = "Other", isCompleted = false, categoryId = personal.id)
        val uncategorizedTask = Task(id = 5, title = "No Cat", isCompleted = false, categoryId = null)
        categoryRepository.insertCategory(work)
        categoryRepository.insertCategory(personal)
        taskRepository.insertTask(workOpen1)
        taskRepository.insertTask(workOpen2)
        taskRepository.insertTask(workDone)
        taskRepository.insertTask(personalTask)
        taskRepository.insertTask(uncategorizedTask)

        val result = getCategoryDetails(categoryId = work.id).first()

        assertEquals(
            expected = CategoryDetails(
                category = work,
                openTaskCount = 2,
                completeTaskCount = 1,
                taskList = listOf(
                    TaskWithCategory(task = workOpen1, category = work),
                    TaskWithCategory(task = workOpen2, category = work),
                    TaskWithCategory(task = workDone, category = work),
                ),
            ),
            actual = result,
        )
    }

    @Test
    fun test_if_deleting_category_emits_null() = runTest {
        val category = Category(id = 1, name = "Work", color = "#42A5F5")
        categoryRepository.insertCategory(category)
        val emissions = mutableListOf<CategoryDetails?>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            getCategoryDetails(categoryId = category.id).collect { emissions.add(it) }
        }
        testScheduler.advanceUntilIdle()

        categoryRepository.deleteCategory(category)
        testScheduler.advanceUntilIdle()
        job.cancel()

        assertEquals(
            expected = listOf(
                CategoryDetails(
                    category = category,
                    openTaskCount = 0,
                    completeTaskCount = 0,
                    taskList = emptyList(),
                ),
                null,
            ),
            actual = emissions,
        )
    }
}
