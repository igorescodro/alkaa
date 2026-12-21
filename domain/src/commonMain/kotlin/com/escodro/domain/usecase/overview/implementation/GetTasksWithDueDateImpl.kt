package com.escodro.domain.usecase.overview.implementation

import com.escodro.domain.model.TaskWithCategory
import com.escodro.domain.repository.TaskWithCategoryRepository
import com.escodro.domain.usecase.overview.GetTasksWithDueDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration

internal class GetTasksWithDueDateImpl(
    private val taskWithCategoryRepository: TaskWithCategoryRepository,
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
) : GetTasksWithDueDate {

    override operator fun invoke(duration: Duration): Flow<List<TaskWithCategory>> =
        taskWithCategoryRepository.findAllTasksWithCategory()
            .map { tasks ->
                val timeZone = timeZoneContext.currentTimeZone()
                val now = clock.now().toLocalDateTime(timeZone).date
                val deadline = getDueDateDeadline(now, duration)

                tasks
                    .asSequence()
                    .filter { item ->
                        val dueDate = item.task.dueDate?.run { toLocalDateTime(timeZone).date }
                        !item.task.isCompleted &&
                            dueDate != null &&
                            dueDate <= deadline
                    }
                    .sortedBy { item -> item.task.dueDate }
                    .toList()
            }

    private fun getDueDateDeadline(
        now: LocalDate,
        duration: Duration,
    ): LocalDate = now + DatePeriod(days = duration.inWholeDays.toInt())
}
