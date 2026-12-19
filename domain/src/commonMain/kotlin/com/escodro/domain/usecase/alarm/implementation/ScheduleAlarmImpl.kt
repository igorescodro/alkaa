package com.escodro.domain.usecase.alarm.implementation

import com.escodro.domain.interactor.AlarmInteractor
import com.escodro.domain.repository.TaskRepository
import com.escodro.domain.usecase.alarm.ScheduleAlarm
import kotlin.time.Instant

internal class ScheduleAlarmImpl(
    private val taskRepository: TaskRepository,
    private val alarmInteractor: AlarmInteractor,
) : ScheduleAlarm {

    /**
     * Schedules a new alarm.
     *
     * @param taskId the alarm id
     * @param instant the time to the alarm be scheduled
     */
    override suspend operator fun invoke(taskId: Long, instant: Instant) {
        val task = taskRepository.findTaskById(taskId) ?: return
        val updatedTask = task.copy(dueDate = instant)
        taskRepository.updateTask(updatedTask)

        alarmInteractor.schedule(task, instant.toEpochMilliseconds())
    }
}
