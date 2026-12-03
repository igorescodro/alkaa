package com.escodro.alkaa

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.test.core.app.ApplicationProvider
import com.escodro.alkaa.fake.CoroutinesDebouncerFake
import com.escodro.alkaa.fake.DateTimeProviderFake
import com.escodro.alkaa.fake.OpenAlarmSchedulerFake
import com.escodro.alkaa.test.afterTest
import com.escodro.alkaa.test.platformModule
import com.escodro.alkaa.test.uiTest
import com.escodro.coroutines.CoroutineDebouncer
import com.escodro.domain.provider.DateTimeProvider
import com.escodro.domain.usecase.alarm.UpdateAlarm
import com.escodro.local.Task
import com.escodro.local.dao.TaskDao
import com.escodro.local.model.AlarmInterval
import com.escodro.navigationapi.destination.Destination
import com.escodro.resources.Res
import com.escodro.resources.content_app_name
import com.escodro.resources.notification_action_completed
import com.escodro.resources.notification_action_snooze
import com.escodro.shared.di.appModules
import com.escodro.task.presentation.detail.alarm.interactor.OpenAlarmScheduler
import com.escodro.task.presentation.list.CheckboxNameKey
import com.escodro.test.AlkaaTest
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import org.koin.core.context.startKoin
import org.koin.test.KoinTest
import org.koin.test.inject
import org.koin.test.mock.declare
import org.robolectric.Shadows
import org.robolectric.shadows.ShadowAlarmManager
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowNotificationManager
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime
import com.escodro.domain.model.AlarmInterval as DomainAlarmInterval
import com.escodro.domain.model.Task as DomainTask

@OptIn(ExperimentalTestApi::class, ExperimentalTime::class)
internal class AndroidNotificationFlowTest : AlkaaTest(), KoinTest {

    private val taskDao: TaskDao by inject()

    private val updateAlarm: UpdateAlarm by inject()

    private val dateTimeProvider = DateTimeProviderFake()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private val notificationManager: NotificationManager
        get() = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private val shadowAlarmManager: ShadowAlarmManager
        get() = Shadows.shadowOf(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)

    private val shadowNotificationManager: ShadowNotificationManager
        get() = Shadows.shadowOf(notificationManager)

    @BeforeTest
    fun setup() {
        startKoin { modules(platformModule + appModules) }
        declare<OpenAlarmScheduler> { OpenAlarmSchedulerFake() }
        declare<CoroutineDebouncer> { CoroutinesDebouncerFake() }
        declare<DateTimeProvider> { dateTimeProvider }

        shadowNotificationManager.setNotificationsEnabled(true)

        runTest {
            taskDao.cleanTable()
        }
    }

    @AfterTest
    fun tearDown() {
        notificationManager.cancelAll()
        afterTest()
    }

    @Test
    fun set_alarm_from_task_detail_schedules_exact_alarm_in_alarm_manager() = uiTest {
        val taskName = "Schedule via UI"
        addAndOpenTask(taskName)

        onNodeWithText("No alarm").performClick()
        onNodeWithText("Next").performClick()
        onNodeWithText("Confirm").performClick()

        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        val scheduledAlarm = shadowAlarmManager.scheduledAlarms.single()
        val savedIntent = scheduledAlarm.savedIntent()

        assertEquals(expected = AlarmManager.RTC_WAKEUP, actual = scheduledAlarm.getType())
        assertEquals(expected = ALARM_ACTION, actual = savedIntent.action)
        assertTrue(
            scheduledAlarm.getTriggerAtMs() >
                dateTimeProvider.getCurrentInstant().toEpochMilliseconds(),
        )
    }

    @Test
    fun remove_alarm_from_task_detail_cancels_alarm_in_alarm_manager() = uiTest {
        val taskName = "Remove alarm via UI"
        addAndOpenTask(taskName)

        onNodeWithText("No alarm").performClick()
        onNodeWithText("Next").performClick()
        onNodeWithText("Confirm").performClick()
        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        onNodeWithContentDescription("Remove alarm").performClick()
        waitUntilCondition { shadowAlarmManager.scheduledAlarms.isEmpty() }

        assertTrue(shadowAlarmManager.scheduledAlarms.isEmpty())
    }

    @Test
    fun past_alarm_is_not_scheduled_in_alarm_manager() = uiTest {
        val pastTime = dateTimeProvider.getCurrentInstant()
            .minus(1.hours)
            .toLocalDateTime(TimeZone.currentSystemDefault())
        insertTaskWithAlarm(id = 101L, title = "Past task", dueDate = pastTime)

        ShadowLooper.idleMainLooper()

        assertTrue(shadowAlarmManager.scheduledAlarms.isEmpty())
    }

    @Test
    fun trigger_non_repeating_alarm_posts_notification_with_snooze_and_done_actions() = uiTest {
        val taskId = 201L
        val taskName = "Buy coffee beans"
        val dueDate = futureLocalDateTime(hours = 2)
        insertTaskWithAlarm(id = taskId, title = taskName, dueDate = dueDate)

        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        triggerScheduledAlarm(taskId)
        waitUntilCondition { shadowNotificationManager.getNotification(taskId.toInt()) != null }

        val notification = shadowNotificationManager.getNotification(taskId.toInt())
        assertNotNull(notification)

        val expectedTitle = getString(Res.string.content_app_name)
        val expectedSnooze = getString(Res.string.notification_action_snooze)
        val expectedDone = getString(Res.string.notification_action_completed)

        assertEquals(
            expected = expectedTitle,
            actual = notification.extras.getString(Notification.EXTRA_TITLE),
        )
        assertEquals(
            expected = taskName,
            actual = notification.extras.getString(Notification.EXTRA_TEXT),
        )
        assertEquals(expected = CHANNEL_ID, actual = notification.channelId)

        val contentIntent = Shadows.shadowOf(notification.contentIntent).savedIntent
        assertEquals(expected = "${Destination.URI}/task/$taskId", actual = contentIntent.dataString)

        assertEquals(expected = 2, actual = notification.actions.size)
        assertEquals(expected = expectedSnooze, actual = notification.actions[0].title)
        assertEquals(expected = expectedDone, actual = notification.actions[1].title)

        val channels = shadowNotificationManager.notificationChannels
            .filterIsInstance<NotificationChannel>()
        assertTrue(channels.any { it.id == CHANNEL_ID })
    }

    @Test
    fun trigger_repeating_alarm_posts_snooze_only_notification_and_schedules_next_alarm() = uiTest {
        val taskId = 202L
        val taskName = "Daily standup"
        val dueDate = futureLocalDateTime(hours = 1)
        insertTaskWithAlarm(
            id = taskId,
            title = taskName,
            dueDate = dueDate,
            alarmInterval = AlarmInterval.DAILY,
        )

        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        triggerScheduledAlarm(taskId)
        waitUntilCondition { shadowNotificationManager.getNotification(taskId.toInt()) != null }

        val notification = shadowNotificationManager.getNotification(taskId.toInt())
        assertNotNull(notification)

        val expectedSnooze = getString(Res.string.notification_action_snooze)
        assertEquals(expected = 1, actual = notification.actions.size)
        assertEquals(expected = expectedSnooze, actual = notification.actions.single().title)

        val expectedNextTrigger = dueDate
            .toInstant(TimeZone.currentSystemDefault())
            .plus(1.days)
            .toEpochMilliseconds()

        waitUntilCondition {
            shadowAlarmManager.scheduledAlarms.any { it.getTriggerAtMs() == expectedNextTrigger }
        }
        val nextAlarm = shadowAlarmManager.scheduledAlarms.single {
            it.savedIntent().getLongExtra(EXTRA_TASK, -1L) == taskId
        }
        assertEquals(expected = expectedNextTrigger, actual = nextAlarm.getTriggerAtMs())
    }

    @Test
    fun complete_task_via_notification_done_action_updates_db_ui_and_dismisses() = uiTest {
        val taskId = 203L
        val taskName = "Complete from notification"
        insertTaskWithAlarm(id = taskId, title = taskName, dueDate = futureLocalDateTime(hours = 2))

        waitUntilAtLeastOneExists(hasText(taskName))
        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        triggerScheduledAlarm(taskId)
        waitUntilCondition { shadowNotificationManager.getNotification(taskId.toInt()) != null }

        val notification = shadowNotificationManager.getNotification(taskId.toInt())
        val doneIntent = Shadows.shadowOf(notification.actions[1].actionIntent).savedIntent
        context.sendBroadcast(doneIntent)
        ShadowLooper.idleMainLooper()

        waitUntilDoesNotExist(hasText(taskName))
        waitUntilCondition { shadowNotificationManager.getNotification(taskId.toInt()) == null }

        val updatedTask = taskDao.getTaskById(taskId)
        assertNotNull(updatedTask)
        assertTrue(updatedTask.task_is_completed)
    }

    @Test
    fun snooze_task_via_notification_dismisses_and_reschedules_for_15_minutes() = uiTest {
        val taskId = 204L
        val taskName = "Snooze me"
        insertTaskWithAlarm(id = taskId, title = taskName, dueDate = futureLocalDateTime(hours = 2))

        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        triggerScheduledAlarm(taskId)
        waitUntilCondition { shadowNotificationManager.getNotification(taskId.toInt()) != null }

        val notification = shadowNotificationManager.getNotification(taskId.toInt())
        val snoozeIntent = Shadows.shadowOf(notification.actions[0].actionIntent).savedIntent
        context.sendBroadcast(snoozeIntent)
        ShadowLooper.idleMainLooper()

        val expectedSnoozeTime = dateTimeProvider.getCurrentInstant()
            .plus(15.minutes)
            .toEpochMilliseconds()

        waitUntilCondition {
            shadowNotificationManager.getNotification(taskId.toInt()) == null &&
                shadowAlarmManager.scheduledAlarms.any { it.getTriggerAtMs() == expectedSnoozeTime }
        }

        val snoozedAlarm = shadowAlarmManager.scheduledAlarms.single {
            it.savedIntent().getLongExtra(EXTRA_TASK, -1L) == taskId
        }
        assertEquals(expected = expectedSnoozeTime, actual = snoozedAlarm.getTriggerAtMs())
    }

    @Test
    fun already_completed_task_does_not_show_notification_when_alarm_triggers() = uiTest {
        val taskId = 205L
        val taskName = "Already finished"
        val task = insertTaskWithAlarm(
            id = taskId,
            title = taskName,
            dueDate = futureLocalDateTime(hours = 2),
        )
        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        taskDao.updateTask(task.copy(task_is_completed = true))

        triggerScheduledAlarm(taskId)
        ShadowLooper.idleMainLooper()

        assertNull(shadowNotificationManager.getNotification(taskId.toInt()))
        assertTrue(shadowNotificationManager.allNotifications.isEmpty())
    }

    @Test
    fun disabled_os_notifications_do_not_post_notification() = uiTest {
        val taskId = 206L
        val taskName = "Muted notification"
        shadowNotificationManager.setNotificationsEnabled(false)
        insertTaskWithAlarm(id = taskId, title = taskName, dueDate = futureLocalDateTime(hours = 2))

        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        triggerScheduledAlarm(taskId)
        ShadowLooper.idleMainLooper()

        assertTrue(shadowNotificationManager.allNotifications.isEmpty())
    }

    @Test
    fun multiple_concurrent_notifications_preserve_distinct_action_pending_intents() = uiTest {
        val firstTaskId = 301L
        val secondTaskId = 302L
        insertTaskWithAlarm(
            id = firstTaskId,
            title = "First concurrent task",
            dueDate = futureLocalDateTime(hours = 1),
        )
        insertTaskWithAlarm(
            id = secondTaskId,
            title = "Second concurrent task",
            dueDate = futureLocalDateTime(hours = 2),
        )
        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 2 }

        triggerScheduledAlarm(firstTaskId)
        triggerScheduledAlarm(secondTaskId)
        waitUntilCondition {
            shadowNotificationManager.getNotification(firstTaskId.toInt()) != null &&
                shadowNotificationManager.getNotification(secondTaskId.toInt()) != null
        }

        val firstNotification = shadowNotificationManager.getNotification(firstTaskId.toInt())
        val secondNotification = shadowNotificationManager.getNotification(secondTaskId.toInt())

        val firstDoneIntent = Shadows.shadowOf(firstNotification.actions[1].actionIntent).savedIntent
        val secondDoneIntent = Shadows.shadowOf(secondNotification.actions[1].actionIntent).savedIntent
        val firstSnoozeIntent = Shadows.shadowOf(firstNotification.actions[0].actionIntent).savedIntent
        val secondSnoozeIntent = Shadows.shadowOf(secondNotification.actions[0].actionIntent).savedIntent

        assertEquals(
            expected = firstTaskId,
            actual = firstDoneIntent.getLongExtra(EXTRA_TASK, -1L),
        )
        assertEquals(
            expected = secondTaskId,
            actual = secondDoneIntent.getLongExtra(EXTRA_TASK, -1L),
        )
        assertEquals(
            expected = firstTaskId,
            actual = firstSnoozeIntent.getLongExtra(EXTRA_TASK, -1L),
        )
        assertEquals(
            expected = secondTaskId,
            actual = secondSnoozeIntent.getLongExtra(EXTRA_TASK, -1L),
        )

        // Completing the first task via its Done action must complete only the first task
        context.sendBroadcast(firstDoneIntent)
        ShadowLooper.idleMainLooper()
        waitUntilCondition { shadowNotificationManager.getNotification(firstTaskId.toInt()) == null }

        assertEquals(expected = true, actual = taskDao.getTaskById(firstTaskId)?.task_is_completed)
        assertEquals(expected = false, actual = taskDao.getTaskById(secondTaskId)?.task_is_completed)
        assertNotNull(shadowNotificationManager.getNotification(secondTaskId.toInt()))
    }

    @Test
    fun complete_task_from_list_cancels_alarm_and_dismisses_active_notification() = uiTest {
        val taskId = 207L
        val taskName = "Complete from list"
        insertTaskWithAlarm(id = taskId, title = taskName, dueDate = futureLocalDateTime(hours = 2))

        waitUntilAtLeastOneExists(hasText(taskName))
        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 1 }

        triggerScheduledAlarm(taskId)
        waitUntilCondition { shadowNotificationManager.getNotification(taskId.toInt()) != null }

        onNode(SemanticsMatcher.expectValue(CheckboxNameKey, taskName)).performClick()

        waitUntilDoesNotExist(hasText(taskName))
        waitUntilCondition {
            shadowAlarmManager.scheduledAlarms.isEmpty() &&
                shadowNotificationManager.getNotification(taskId.toInt()) == null
        }
    }

    @Test
    fun boot_completed_and_exact_alarm_permission_broadcasts_reschedule_eligible_alarms() = uiTest {
        val futureDate = futureLocalDateTime(hours = 3)
        val pastDate = dateTimeProvider.getCurrentInstant()
            .minus(2.hours)
            .toLocalDateTime(TimeZone.currentSystemDefault())

        val futureTask = createTask(id = 401L, title = "Future task", dueDate = futureDate)
        val missedRepeatingTask = createTask(
            id = 402L,
            title = "Missed repeating",
            dueDate = pastDate,
            alarmInterval = AlarmInterval.DAILY,
        )
        val pastTask = createTask(id = 403L, title = "Past one-shot", dueDate = pastDate)
        val completedFutureTask = createTask(
            id = 404L,
            title = "Completed future",
            dueDate = futureDate,
            isCompleted = true,
        )

        listOf(futureTask, missedRepeatingTask, pastTask, completedFutureTask).forEach {
            taskDao.insertTask(it)
        }
        assertTrue(shadowAlarmManager.scheduledAlarms.isEmpty())

        context.sendBroadcast(Intent(Intent.ACTION_BOOT_COMPLETED))
        ShadowLooper.idleMainLooper()

        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 2 }

        val scheduledIds = shadowAlarmManager.scheduledAlarms.map {
            it.savedIntent().getLongExtra(EXTRA_TASK, -1L)
        }.toSet()
        assertEquals(expected = setOf(401L, 402L), actual = scheduledIds)

        // Reset scheduled alarms and verify exact alarm permission state change broadcast too
        shadowAlarmManager.scheduledAlarms.clear()
        context.sendBroadcast(Intent(AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED))
        ShadowLooper.idleMainLooper()

        waitUntilCondition { shadowAlarmManager.scheduledAlarms.size == 2 }
        val rescheduledIds = shadowAlarmManager.scheduledAlarms.map {
            it.savedIntent().getLongExtra(EXTRA_TASK, -1L)
        }.toSet()
        assertEquals(expected = setOf(401L, 402L), actual = rescheduledIds)
    }

    private suspend fun insertTaskWithAlarm(
        id: Long,
        title: String,
        dueDate: LocalDateTime,
        alarmInterval: AlarmInterval? = null,
    ): Task {
        val task = createTask(
            id = id,
            title = title,
            dueDate = dueDate,
            alarmInterval = alarmInterval,
        )
        taskDao.insertTask(task)
        updateAlarm(
            DomainTask(
                id = id,
                title = title,
                dueDate = dueDate,
                isRepeating = alarmInterval != null,
                alarmInterval = alarmInterval?.let { DomainAlarmInterval.valueOf(it.name) },
            ),
        )
        return task
    }

    private fun createTask(
        id: Long,
        title: String,
        dueDate: LocalDateTime?,
        isCompleted: Boolean = false,
        alarmInterval: AlarmInterval? = null,
    ): Task = Task(
        task_id = id,
        task_is_completed = isCompleted,
        task_title = title,
        task_description = null,
        task_category_id = null,
        task_due_date = dueDate,
        task_creation_date = null,
        task_completed_date = null,
        task_is_repeating = alarmInterval != null,
        task_alarm_interval = alarmInterval,
    )

    private fun futureLocalDateTime(hours: Int): LocalDateTime =
        dateTimeProvider.getCurrentInstant()
            .plus(hours.hours)
            .toLocalDateTime(TimeZone.currentSystemDefault())

    private fun triggerScheduledAlarm(taskId: Long) {
        val alarm = shadowAlarmManager.scheduledAlarms.first {
            it.savedIntent().getLongExtra(EXTRA_TASK, -1L) == taskId
        }
        context.sendBroadcast(alarm.savedIntent())
        ShadowLooper.idleMainLooper()
    }

    @Suppress("DEPRECATION")
    private fun ShadowAlarmManager.ScheduledAlarm.savedIntent(): Intent =
        Shadows.shadowOf(operation).savedIntent

    private fun ComposeUiTest.waitUntilCondition(
        timeoutMillis: Long = 5_000L,
        condition: () -> Boolean,
    ) {
        waitUntil(timeoutMillis = timeoutMillis) {
            ShadowLooper.idleMainLooper()
            condition()
        }
    }

    private fun ComposeUiTest.addAndOpenTask(taskName: String) {
        onNodeWithContentDescription("Add task").performClick()
        waitUntilExactlyOneExists(hasSetTextAction())
        onNode(hasSetTextAction()).performTextInput(taskName)
        onNodeWithText("Add").performClick()
        waitUntilExactlyOneExists(hasText(taskName))
        onNodeWithText(text = taskName, useUnmergedTree = true).performClick()
        waitUntilAtLeastOneExists(hasText(taskName))
    }

    companion object {

        private const val ALARM_ACTION = "com.escodro.alkaa.SET_ALARM"

        private const val EXTRA_TASK = "extra_task"

        private const val CHANNEL_ID = "task_notification_channel"
    }
}
