package com.escodro.task.presentation.factory

import com.escodro.domain.model.Task
import kotlin.time.Instant

internal object TaskFactory {

    fun createTask(
        id: Long,
        dueDate: Instant?,
    ): Task = Task(id = id, title = "Task Title", dueDate = dueDate)
}
