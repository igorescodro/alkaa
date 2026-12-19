package com.escodro.domain.usecase.alarm

import com.escodro.domain.model.Task
import com.escodro.domain.usecase.fake.AlarmInteractorFake
import com.escodro.domain.usecase.fake.ClockFake
import com.escodro.domain.usecase.fake.NotificationInteractorFake
import com.escodro.domain.usecase.fake.TaskRepositoryFake
import com.escodro.domain.usecase.task.implementation.LoadTaskImpl
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.minutes

internal class SnoozeAlarmTest {

    private val taskRepository = TaskRepositoryFake()

    private val loadTask = LoadTaskImpl(taskRepository = taskRepository)

    private val clock = ClockFake()

    private val notificationInteractor = NotificationInteractorFake()

    private val alarmInteractor = AlarmInteractorFake()

    private val snoozeAlarmUseCase = SnoozeAlarm(
        loadTask = loadTask,
        clock = clock,
        notificationInteractor = notificationInteractor,
        alarmInteractor = alarmInteractor,
    )

    private val baseTask = Task(id = 2345L, title = "it's time")

    @BeforeTest
    fun setup() = runTest {
        alarmInteractor.clear()
        notificationInteractor.clear()
        taskRepository.insertTask(baseTask)
    }

    @Test
    fun test_if_task_is_snoozed() = runTest {
        val snoozeTime = 15

        snoozeAlarmUseCase(baseTask.id, snoozeTime)

        val result = alarmInteractor.getAlarmTime(baseTask.id)
        val assert = clock.now().plus(snoozeTime.minutes).toEpochMilliseconds()
        assertEquals(expected = assert, actual = result)
    }

    @Test
    fun test_if_error_is_shown_when_snoozing_with_negative_number() = runTest {
        assertFailsWith<IllegalArgumentException> {
            snoozeAlarmUseCase(baseTask.id, -15)
        }
    }

    @Test
    fun test_if_notification_is_dismissed() = runTest {
        notificationInteractor.show(baseTask)

        snoozeAlarmUseCase(baseTask.id, 15)

        notificationInteractor.isNotificationShown(baseTask.id)
    }
}
