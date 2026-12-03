package com.escodro.alkaa

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.escodro.alarm.notification.IosNotificationCenter
import com.escodro.alarm.notification.NotificationActionDelegate
import com.escodro.alarm.notification.NotificationScheduler
import com.escodro.alkaa.fake.CoroutinesDebouncerFake
import com.escodro.alkaa.fake.DateTimeProviderFake
import com.escodro.alkaa.fake.IosNotificationCenterFake
import com.escodro.alkaa.fake.OpenAlarmSchedulerFake
import com.escodro.alkaa.test.afterTest
import com.escodro.alkaa.test.platformModule
import com.escodro.alkaa.test.uiTest
import com.escodro.coroutines.CoroutineDebouncer
import com.escodro.domain.provider.DateTimeProvider
import com.escodro.domain.usecase.alarm.UpdateAlarm
import com.escodro.local.Task
import com.escodro.local.dao.TaskDao
import com.escodro.resources.Res
import com.escodro.resources.notification_action_completed
import com.escodro.shared.di.appModules
import com.escodro.task.presentation.detail.alarm.interactor.OpenAlarmScheduler
import com.escodro.task.presentation.list.CheckboxNameKey
import com.escodro.test.AlkaaTest
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import org.koin.core.context.startKoin
import org.koin.test.KoinTest
import org.koin.test.inject
import org.koin.test.mock.declare
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNNotificationAction
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.ExperimentalTime
import com.escodro.domain.model.Task as DomainTask

@OptIn(ExperimentalTestApi::class, ExperimentalTime::class)
internal class IosNotificationFlowTest : AlkaaTest(), KoinTest {

    private val taskDao: TaskDao by inject()

    private val updateAlarm: UpdateAlarm by inject()

    private val notificationActionDelegate: NotificationActionDelegate by inject()

    private val notificationScheduler: NotificationScheduler by inject()

    private val notificationCenterFake = IosNotificationCenterFake()

    private val dateTimeProvider = DateTimeProviderFake()

    @BeforeTest
    fun setup() {
        notificationCenterFake.clear()
        startKoin { modules(platformModule + appModules) }
        declare<IosNotificationCenter> { notificationCenterFake }
        declare<OpenAlarmScheduler> { OpenAlarmSchedulerFake() }
        declare<CoroutineDebouncer> { CoroutinesDebouncerFake() }
        declare<DateTimeProvider> { dateTimeProvider }

        runTest {
            taskDao.cleanTable()
        }
    }

    @AfterTest
    fun tearDown() {
        notificationCenterFake.clear()
        afterTest()
    }

    @Test
    fun scheduler_registers_done_notification_category() = uiTest {
        // Trigger lazy Koin resolution of the real IosNotificationScheduler
        assertNotNull(notificationScheduler)

        val expectedDoneTitle = getString(Res.string.notification_action_completed)
        val category = notificationCenterFake.registeredCategories.single()

        assertEquals(expected = CATEGORY_IDENTIFIER_TASK, actual = category.identifier)
        val action = category.actions.single() as UNNotificationAction
        assertEquals(expected = ACTION_IDENTIFIER_DONE, actual = action.identifier)
        assertEquals(expected = expectedDoneTitle, actual = action.title)
    }

    @Test
    fun set_alarm_from_task_detail_schedules_un_notification_request() = uiTest {
        val taskName = "Schedule on iOS"
        addAndOpenTask(taskName)

        onNodeWithText("No alarm").performClick()
        onNodeWithText("Next").performClick()
        onNodeWithText("Confirm").performClick()

        waitUntil(timeoutMillis = 5_000L) { notificationCenterFake.pendingRequests.size == 1 }

        val task = taskDao.findAllTasksWithDueDate().single()
        val request = notificationCenterFake.pendingRequests[task.task_id.toString()]
        assertNotNull(request)

        assertEquals(expected = task.task_id.toString(), actual = request.identifier)
        assertEquals(expected = taskName, actual = request.content.body)
        assertEquals(expected = CATEGORY_IDENTIFIER_TASK, actual = request.content.categoryIdentifier)
        assertEquals(expected = task.task_id, actual = request.content.userInfo[USER_INFO_TASK_ID])

        val trigger = assertIs<UNCalendarNotificationTrigger>(request.trigger)
        assertFalse(trigger.repeats)

        val dueDate = assertNotNull(task.task_due_date)
        val components = trigger.dateComponents
        assertEquals(expected = dueDate.year.toLong(), actual = components.year)
        assertEquals(expected = dueDate.month.number.toLong(), actual = components.month)
        assertEquals(expected = dueDate.day.toLong(), actual = components.day)
        assertEquals(expected = dueDate.hour.toLong(), actual = components.hour)
        assertEquals(expected = dueDate.minute.toLong(), actual = components.minute)
    }

    @Test
    fun set_alarm_from_add_task_bottom_sheet_schedules_un_notification_request() = uiTest {
        val taskName = "Bottom sheet iOS alarm"
        onNodeWithContentDescription("Add task").performClick()
        waitUntilExactlyOneExists(hasSetTextAction())
        onNode(hasSetTextAction()).performTextInput(taskName)

        onNodeWithText("No alarm").performClick()
        onNodeWithText("Next").performClick()
        onNodeWithText("Confirm").performClick()
        onNodeWithText("Add").performClick()

        waitUntil(timeoutMillis = 5_000L) { notificationCenterFake.pendingRequests.size == 1 }

        val request = notificationCenterFake.pendingRequests.values.single()
        assertEquals(expected = taskName, actual = request.content.body)
        assertEquals(expected = CATEGORY_IDENTIFIER_TASK, actual = request.content.categoryIdentifier)
    }

    @Test
    fun edit_task_title_with_alarm_updates_pending_notification_request() = uiTest {
        val taskId = 501L
        val originalTitle = "Old iOS title"
        val updatedTitle = "Updated iOS title"
        insertTaskWithAlarm(id = taskId, title = originalTitle, dueDate = futureLocalDateTime(hours = 2))

        waitUntilAtLeastOneExists(hasText(originalTitle))
        onNodeWithText(text = originalTitle, useUnmergedTree = true).performClick()
        waitUntilAtLeastOneExists(hasText(originalTitle))

        onAllNodes(hasSetTextAction())[0].performTextReplacement(updatedTitle)

        waitUntil(timeoutMillis = 5_000L) {
            notificationCenterFake.pendingRequests[taskId.toString()]?.content?.body == updatedTitle
        }

        val updatedRequest = notificationCenterFake.pendingRequests[taskId.toString()]
        assertNotNull(updatedRequest)
        assertEquals(expected = updatedTitle, actual = updatedRequest.content.body)
    }

    @Test
    fun remove_alarm_cancels_pending_notification_request() = uiTest {
        val taskId = 502L
        val taskName = "Cancel iOS alarm"
        insertTaskWithAlarm(id = taskId, title = taskName, dueDate = futureLocalDateTime(hours = 2))
        assertEquals(expected = 1, actual = notificationCenterFake.pendingRequests.size)

        waitUntilAtLeastOneExists(hasText(taskName))
        onNodeWithText(text = taskName, useUnmergedTree = true).performClick()
        waitUntilAtLeastOneExists(hasText(taskName))

        onNodeWithContentDescription("Remove alarm").performClick()

        waitUntil(timeoutMillis = 5_000L) { notificationCenterFake.pendingRequests.isEmpty() }

        assertTrue(notificationCenterFake.pendingRequests.isEmpty())
        assertTrue(taskId.toString() in notificationCenterFake.removedPendingIdentifiers)
    }

    @Test
    fun complete_task_from_list_cancels_pending_and_dismisses_delivered_notification() = uiTest {
        val taskId = 503L
        val taskName = "Complete iOS task from list"
        insertTaskWithAlarm(id = taskId, title = taskName, dueDate = futureLocalDateTime(hours = 2))

        waitUntilAtLeastOneExists(hasText(taskName))
        onNode(SemanticsMatcher.expectValue(CheckboxNameKey, taskName)).performClick()

        waitUntilDoesNotExist(hasText(taskName))
        waitUntil(timeoutMillis = 5_000L) {
            notificationCenterFake.pendingRequests.isEmpty() &&
                taskId.toString() in notificationCenterFake.removedDeliveredIdentifiers
        }

        assertTrue(taskId.toString() in notificationCenterFake.removedPendingIdentifiers)
        assertTrue(taskId.toString() in notificationCenterFake.removedDeliveredIdentifiers)
    }

    @Test
    fun complete_task_via_notification_action_delegate_updates_db_ui_and_invokes_completion() =
        uiTest {
            val taskId = 504L
            val taskName = "Complete via iOS action"
            insertTaskWithAlarm(
                id = taskId,
                title = taskName,
                dueDate = futureLocalDateTime(hours = 2),
            )

            waitUntilAtLeastOneExists(hasText(taskName))

            var completionInvoked = false
            notificationActionDelegate.handleNotificationAction(
                actionIdentifier = ACTION_IDENTIFIER_DONE,
                taskId = taskId,
                onCompletion = { completionInvoked = true },
            )

            waitUntil(timeoutMillis = 5_000L) { completionInvoked }
            waitUntilDoesNotExist(hasText(taskName))

            val updatedTask = taskDao.getTaskById(taskId)
            assertNotNull(updatedTask)
            assertTrue(updatedTask.task_is_completed)
            assertTrue(notificationCenterFake.pendingRequests.isEmpty())
            assertTrue(taskId.toString() in notificationCenterFake.removedDeliveredIdentifiers)
        }

    @Test
    fun unsupported_notification_action_does_not_complete_task() = uiTest {
        val taskId = 505L
        val taskName = "Keep uncompleted on unknown action"
        insertTaskWithAlarm(id = taskId, title = taskName, dueDate = futureLocalDateTime(hours = 2))

        waitUntilAtLeastOneExists(hasText(taskName))

        var completionInvoked = false
        notificationActionDelegate.handleNotificationAction(
            actionIdentifier = "unsupported_action",
            taskId = taskId,
            onCompletion = { completionInvoked = true },
        )

        assertFalse(completionInvoked)
        val task = taskDao.getTaskById(taskId)
        assertNotNull(task)
        assertFalse(task.task_is_completed)
    }

    private suspend fun insertTaskWithAlarm(
        id: Long,
        title: String,
        dueDate: LocalDateTime,
    ): Task {
        val task = Task(
            task_id = id,
            task_is_completed = false,
            task_title = title,
            task_description = null,
            task_category_id = null,
            task_due_date = dueDate,
            task_creation_date = null,
            task_completed_date = null,
            task_is_repeating = false,
            task_alarm_interval = null,
        )
        taskDao.insertTask(task)
        updateAlarm(
            DomainTask(
                id = id,
                title = title,
                dueDate = dueDate,
            ),
        )
        return task
    }

    private fun futureLocalDateTime(hours: Int): LocalDateTime =
        dateTimeProvider.getCurrentInstant()
            .plus(hours.hours)
            .toLocalDateTime(TimeZone.currentSystemDefault())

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

        private const val CATEGORY_IDENTIFIER_TASK = "task_actions"

        private const val ACTION_IDENTIFIER_DONE = "done_action"

        private const val USER_INFO_TASK_ID = "task_id"
    }
}
