package com.escodro.domain.usecase.tracker.implementation

import com.escodro.domain.model.TaskWithCategory
import com.escodro.domain.repository.TaskWithCategoryRepository
import com.escodro.domain.usecase.tracker.LoadCompletedTasksByPeriod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

/**
 * Use case to get completed tasks in Tracker format for the last month from the database.
 */
internal class LoadCompletedTasksByPeriodImpl(
    private val repository: TaskWithCategoryRepository,
    private val clock: Clock,
) : LoadCompletedTasksByPeriod {

    /**
     * Gets completed tasks in Tracker format for the last month.
     */
    override operator fun invoke(): Flow<List<TaskWithCategory>> =
        repository
            .findAllTasksWithCategory()
            .map { list ->
                list
                    .filter { item -> item.task.isCompleted }
                    .filter(::filterByLastMonth)
            }

    private fun filterByLastMonth(task: TaskWithCategory): Boolean {
        val lastMonth = clock.now().minus(LAST_30_DAYS.days)
        val taskDate = task.task.completedDate ?: return false
        return taskDate > lastMonth
    }

    companion object {
        private const val LAST_30_DAYS = 30
    }
}
