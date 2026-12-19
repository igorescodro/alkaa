package com.escodro.domain.usecase.fake

import com.escodro.domain.usecase.alarm.ScheduleAlarm
import kotlin.time.Instant

internal class ScheduleAlarmFake : ScheduleAlarm {

    private val updatedMap = HashMap<Long, Instant>()

    override suspend fun invoke(taskId: Long, instant: Instant) {
        updatedMap[taskId] = instant
    }

    fun isAlarmScheduled(taskId: Long): Boolean =
        updatedMap.containsKey(taskId)

    fun getScheduledAlarm(taskId: Long): Instant? =
        updatedMap[taskId]
}
