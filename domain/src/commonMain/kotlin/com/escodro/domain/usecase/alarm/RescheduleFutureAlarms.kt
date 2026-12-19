package com.escodro.domain.usecase.alarm

import com.escodro.domain.interactor.AlarmInteractor
import com.escodro.domain.model.Task
import com.escodro.domain.repository.TaskRepository
import mu.KotlinLogging
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Use case to reschedule tasks scheduled in the future or missing repeating.
 */
class RescheduleFutureAlarms(
    private val taskRepository: TaskRepository,
    private val alarmInteractor: AlarmInteractor,
    private val clock: Clock,
    private val scheduleNextAlarm: ScheduleNextAlarm,
) {

    private val logger = KotlinLogging.logger {}

    /**
     * Reschedule scheduled and misses repeating tasks.
     */
    suspend operator fun invoke() {
        val uncompletedAlarms = taskRepository.findAllTasksWithDueDate().filterNot { it.isCompleted }
        val futureAlarms = uncompletedAlarms.filter { isInFuture(it.dueDate) }
        val missedRepeating = uncompletedAlarms.filter { isMissedRepeating(it) }

        futureAlarms.forEach { rescheduleFutureTask(it) }
        missedRepeating.forEach { rescheduleRepeatingTask(it) }
    }

    private fun isInFuture(dueDate: Instant?): Boolean {
        val currentTime = clock.now()
        val givenTime = dueDate ?: return false
        return givenTime > currentTime
    }

    private fun isMissedRepeating(task: Task): Boolean {
        val currentTime = clock.now()
        val givenTime = task.dueDate ?: return false
        return task.isRepeating && currentTime > givenTime
    }

    private fun rescheduleFutureTask(task: Task) {
        val futureTime = task.dueDate?.toEpochMilliseconds() ?: return
        alarmInteractor.schedule(task, futureTime)
        logger.debug { "Task '${task.title} rescheduled to '${task.dueDate}" }
    }

    @Suppress("NullableToStringCall")
    private suspend fun rescheduleRepeatingTask(task: Task) {
        scheduleNextAlarm(task)
        logger.debug { "Repeating task '${task.title} rescheduled to '${task.dueDate}" }
    }
}
