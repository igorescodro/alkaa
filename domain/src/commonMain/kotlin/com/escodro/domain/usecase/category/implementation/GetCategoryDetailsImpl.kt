package com.escodro.domain.usecase.category.implementation

import com.escodro.domain.model.Category
import com.escodro.domain.model.CategoryDetails
import com.escodro.domain.model.TaskWithCategory
import com.escodro.domain.repository.CategoryRepository
import com.escodro.domain.repository.TaskWithCategoryRepository
import com.escodro.domain.usecase.category.GetCategoryDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class GetCategoryDetailsImpl(
    private val categoryRepository: CategoryRepository,
    private val taskWithCategoryRepository: TaskWithCategoryRepository,
) : GetCategoryDetails {

    override operator fun invoke(categoryId: Long?): Flow<CategoryDetails?> =
        if (categoryId != null) {
            combine(
                categoryRepository.findAllCategories(),
                taskWithCategoryRepository.findAllTasksWithCategoryId(categoryId),
            ) { categories, tasks ->
                categories
                    .find { it.id == categoryId }
                    ?.let { category -> buildCategoryDetails(category = category, tasks = tasks) }
            }
                .distinctUntilChanged()
        } else {
            taskWithCategoryRepository.findAllTasksWithoutCategory().map { tasks ->
                buildCategoryDetails(category = null, tasks = tasks)
            }
        }

    private fun buildCategoryDetails(
        category: Category?,
        tasks: List<TaskWithCategory>,
    ): CategoryDetails =
        CategoryDetails(
            category = category,
            openTaskCount = tasks.count { !it.task.isCompleted },
            completeTaskCount = tasks.count { it.task.isCompleted },
            taskList = tasks,
        )
}
