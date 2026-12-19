package com.escodro.domain.usecase.alarm

import kotlin.time.Instant

/**
 * Use case to schedule a new alarm.
 */
internal interface ScheduleAlarm {

    /**
     * Schedules a new alarm.
     *
     * @param taskId the alarm id
     * @param instant the time to the alarm be scheduled
     */
    suspend operator fun invoke(taskId: Long, instant: Instant)
}
