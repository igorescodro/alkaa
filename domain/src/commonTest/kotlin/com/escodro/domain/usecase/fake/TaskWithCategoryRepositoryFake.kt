package com.escodro.domain.usecase.fake

import com.escodro.domain.model.TaskWithCategory
import com.escodro.domain.repository.TaskWithCategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class TaskWithCategoryRepositoryFake(
    private val taskRepository: TaskRepositoryFake,
    private val categoryRepository: CategoryRepositoryFake,
) : TaskWithCategoryRepository {

    override fun findAllTasksWithCategory(): Flow<List<TaskWithCategory>> =
        combine(
            taskRepository.tasksFlow,
            categoryRepository.findAllCategories(),
        ) { tasks, categories ->
            val categoriesById = categories.associateBy { it.id }
            tasks.map { task ->
                TaskWithCategory(
                    task = task,
                    category = task.categoryId?.let(categoriesById::get),
                )
            }
        }

    override fun findAllTasksWithCategoryId(categoryId: Long): Flow<List<TaskWithCategory>> =
        findAllTasksWithCategory()
            .map { tasks -> tasks.filter { it.category?.id == categoryId } }
            .distinctUntilChanged()

    override fun findAllTasksWithoutCategory(): Flow<List<TaskWithCategory>> =
        findAllTasksWithCategory()
            .map { tasks -> tasks.filter { it.task.categoryId == null } }
            .distinctUntilChanged()
}
