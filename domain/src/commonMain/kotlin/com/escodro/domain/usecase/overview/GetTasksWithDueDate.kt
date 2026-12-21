package com.escodro.domain.usecase.overview

import com.escodro.domain.model.TaskWithCategory
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

/**
 * Use case to load uncompleted tasks that have a due date within the given duration.
 */
interface GetTasksWithDueDate {

    /**
     * Gets uncompleted tasks due up to [duration] days from today, including overdue tasks.
     *
     * @param duration the maximum number of days ahead from today to include
     *
     * @return the flow of matching tasks sorted by due date ascending
     */
    operator fun invoke(duration: Duration): Flow<List<TaskWithCategory>>
}
