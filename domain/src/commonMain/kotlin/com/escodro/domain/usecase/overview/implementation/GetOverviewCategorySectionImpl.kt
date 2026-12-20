package com.escodro.domain.usecase.overview.implementation

import com.escodro.domain.extension.isToday
import com.escodro.domain.model.Category
import com.escodro.domain.model.OverviewCategory
import com.escodro.domain.model.TaskWithCategory
import com.escodro.domain.repository.CategoryRepository
import com.escodro.domain.repository.TaskWithCategoryRepository
import com.escodro.domain.usecase.overview.GetOverviewCategorySection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

internal class GetOverviewCategorySectionImpl(
    private val taskWithCategoryRepository: TaskWithCategoryRepository,
    private val categoryRepository: CategoryRepository,
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
) : GetOverviewCategorySection {

    override fun invoke(): Flow<List<OverviewCategory>> =
        taskWithCategoryRepository.findAllTasksWithCategory()
            .combine(categoryRepository.findAllCategories()) { tasks, categories ->
                orderCategories(tasks = tasks, categories = categories)
            }

    private fun orderCategories(
        tasks: List<TaskWithCategory>,
        categories: List<Category>,
    ): List<OverviewCategory> {
        val timeZone = timeZoneContext.currentTimeZone()
        val currentDate = clock.now().toLocalDateTime(timeZone).date

        val tasksByCategory = tasks.groupBy { it.category?.id }
        val noCategory = tasksByCategory[null]?.let { uncategorizedTasks ->
            (null to uncategorizedTasks)
                .buildOverviewCategory(
                    currentDate = currentDate,
                    timeZone = timeZone,
                )
                .takeIf { category -> category.taskCount > 0 }
        }

        return categories
            .asSequence()
            .map { category ->
                (category to tasksByCategory[category.id].orEmpty()).buildOverviewCategory(
                    currentDate = currentDate,
                    timeZone = timeZone,
                )
            }
            .sortedByDescending { category -> category.taskCount }
            .toList() + listOfNotNull(noCategory)
    }

    private fun Pair<Category?, List<TaskWithCategory>>.buildOverviewCategory(
        currentDate: LocalDate,
        timeZone: TimeZone,
    ): OverviewCategory =
        OverviewCategory(
            id = first?.id,
            name = first?.name,
            color = first?.color,
            taskCount = second.count { item -> !item.task.isCompleted },
            dueTodayCount = second.count { item ->
                item.task.dueDate.isToday(
                    currentDate = currentDate,
                    timeZone = timeZone,
                ) && !item.task.isCompleted
            },
        )
}
