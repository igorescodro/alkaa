package com.escodro.domain.usecase.overview.implementation

import com.escodro.domain.model.GreetingPeriod
import com.escodro.domain.model.OverviewHeader
import com.escodro.domain.model.TaskWithCategory
import com.escodro.domain.repository.TaskWithCategoryRepository
import com.escodro.domain.usecase.overview.GetOverviewHeader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

internal class GetOverviewHeaderImpl(
    private val taskWithCategoryRepository: TaskWithCategoryRepository,
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
) : GetOverviewHeader {

    override fun invoke(): Flow<OverviewHeader> =
        taskWithCategoryRepository
            .findAllTasksWithCategory()
            .map { tasks ->
                val now = getCurrentLocalDateTime()
                val dueTodayCount = tasks.filterDueTodayTasks(now = now)
                val doneTodayCount = tasks.filterCompletedTodayTasks(now = now)

                OverviewHeader(
                    date = now.date,
                    greetingPeriod = getGreetingPeriod(localTime = now.time),
                    dueTodayCount = dueTodayCount,
                    doneTodayCount = doneTodayCount,
                )
            }

    private fun List<TaskWithCategory>.filterDueTodayTasks(
        now: LocalDateTime,
    ): Int =
        count { (task, _) ->
            task.dueDate.isToday(
                currentDate = now.date,
                timeZone = timeZoneContext.currentTimeZone(),
            ) && !task.isCompleted
        }

    private fun List<TaskWithCategory>.filterCompletedTodayTasks(
        now: LocalDateTime,
    ): Int =
        count { (task, _) ->
            task.completedDate.isToday(
                currentDate = now.date,
                timeZone = timeZoneContext.currentTimeZone(),
            ) && task.isCompleted
        }

    private fun Instant?.isToday(
        currentDate: LocalDate,
        timeZone: TimeZone,
    ): Boolean =
        this?.run { toLocalDateTime(timeZone).date } == currentDate

    private fun getCurrentLocalDateTime(): LocalDateTime {
        val timeZone = timeZoneContext.currentTimeZone()
        return clock.now().toLocalDateTime(timeZone)
    }

    private fun getGreetingPeriod(
        localTime: LocalTime,
    ): GreetingPeriod =
        when (localTime.hour) {
            in 5..<12 -> {
                GreetingPeriod.Morning
            }

            in 12..<17 -> {
                GreetingPeriod.Afternoon
            }

            else -> {
                GreetingPeriod.Evening
            }
        }
}
