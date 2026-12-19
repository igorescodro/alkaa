package com.escodro.domain.usecase.alarm

import com.escodro.domain.interactor.AlarmInteractor
import com.escodro.domain.model.AlarmInterval
import com.escodro.domain.model.AlarmInterval.DAILY
import com.escodro.domain.model.AlarmInterval.HOURLY
import com.escodro.domain.model.AlarmInterval.MONTHLY
import com.escodro.domain.model.AlarmInterval.WEEKLY
import com.escodro.domain.model.AlarmInterval.YEARLY
import com.escodro.domain.model.Task
import com.escodro.domain.repository.TaskRepository
import kotlinx.datetime.DateTimePeriod
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.plus
import mu.KotlinLogging
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Schedules the next alarm entry or the missing ones in a repeating alarm.
 */
class ScheduleNextAlarm(
    private val taskRepository: TaskRepository,
    private val alarmInteractor: AlarmInteractor,
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
) {

    private val logger = KotlinLogging.logger {}

    /**
     * Schedules the next alarm.
     *
     * @param task task to be rescheduled
     */
    suspend operator fun invoke(task: Task) {
        require(task.isRepeating) { "Task is not repeating" }
        var taskTime = requireNotNull(task.dueDate) { "Task has no due date" }
        val alarmInterval = requireNotNull(task.alarmInterval) { "Task has no alarm interval" }

        val currentTime = clock.now()
        do {
            taskTime = updatedAlarmTime(taskTime, alarmInterval)
        } while (currentTime > taskTime)

        val updatedTask = task.copy(dueDate = taskTime)

        taskRepository.updateTask(updatedTask)
        alarmInteractor.schedule(updatedTask, taskTime.toEpochMilliseconds())
        logger.debug { "ScheduleNextAlarm = Task = '${task.title}' at $taskTime " }
    }

    private fun updatedAlarmTime(instant: Instant, alarmInterval: AlarmInterval): Instant {
        val timeZone = timeZoneContext.currentTimeZone()
        val period = when (alarmInterval) {
            HOURLY -> DateTimePeriod(hours = 1)
            DAILY -> DateTimePeriod(days = 1)
            WEEKLY -> DateTimePeriod(days = 7)
            MONTHLY -> DateTimePeriod(months = 1)
            YEARLY -> DateTimePeriod(years = 1)
        }
        return instant.plus(period, timeZone)
    }
}
