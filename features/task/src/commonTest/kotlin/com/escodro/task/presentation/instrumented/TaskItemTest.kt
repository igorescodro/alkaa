package com.escodro.task.presentation.instrumented

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.escodro.designsystem.theme.AlkaaThemePreview
import com.escodro.task.model.Task
import com.escodro.task.model.TaskWithCategory
import com.escodro.task.presentation.fake.RelativeDateTimeProviderFake
import com.escodro.task.presentation.list.TaskItem
import com.escodro.task.provider.RelativeDateTimeProvider
import com.escodro.test.AlkaaTest
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.KoinApplication
import org.koin.core.context.stopKoin
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.time.Instant

internal class TaskItemTest : AlkaaTest() {

    private val testModule = module {
        factory<RelativeDateTimeProvider> { RelativeDateTimeProviderFake() }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun test_basicTaskIsShown() = runComposeUiTest {
        // Given a simple task
        val taskName = "Buy milk"
        val task = Task(title = taskName, dueDate = null)
        val taskWithCategory = TaskWithCategory(task)

        // When the view is loaded
        loadItemView(taskWithCategory) {}

        // Assert that the text is shown
        onNodeWithText(text = taskName, useUnmergedTree = true).assertExists()
    }

    @Test
    fun test_dueDateIsShown() = runComposeUiTest {
        // Given a task with due date to 1993-04-15
        val taskName = "Watch movies"
        val dueDate = Instant.parse("1993-04-15T12:00:00Z")
        val task = Task(title = taskName, dueDate = dueDate)
        val taskWithCategory = TaskWithCategory(task)

        // When the view is loaded
        loadItemView(taskWithCategory) {}

        // Assert that the due date time is shown
        val localDateTime = dueDate.toLocalDateTime(TimeZone.UTC)
        val hour = localDateTime.hour.toString()
        val minute = localDateTime.minute.toString()
        onNodeWithText(text = hour, substring = true, useUnmergedTree = true)
            .assertExists()
        onNodeWithText(text = minute, substring = true, useUnmergedTree = true)
            .assertExists()
    }

    private fun ComposeUiTest.loadItemView(item: TaskWithCategory, onItemClick: (Long) -> Unit) {
        setContent {
            KoinApplication(configuration = koinConfiguration { modules(testModule) }) {
                AlkaaThemePreview {
                    TaskItem(
                        task = item,
                        modifier = Modifier,
                        onItemClick = onItemClick,
                        onCheckedChange = {},
                    )
                }
            }
        }
    }
}
