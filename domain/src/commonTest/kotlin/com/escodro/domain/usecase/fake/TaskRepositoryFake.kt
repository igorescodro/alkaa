package com.escodro.domain.usecase.fake

import com.escodro.domain.model.Task
import com.escodro.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class TaskRepositoryFake : TaskRepository {

    private val taskMapFlow = MutableStateFlow<Map<Long, Task>>(emptyMap())

    val tasksFlow: Flow<List<Task>> = taskMapFlow.map { it.values.toList() }

    override suspend fun insertTask(task: Task): Long {
        var insertedId = 0L
        taskMapFlow.update { taskMap ->
            val id = if (task.id == 0L) {
                taskMap.entries
                    .maxByOrNull { it.key }
                    ?.run { key.plus(1) }
                    ?: 1
            } else {
                task.id
            }
            insertedId = id
            taskMap + (id to task)
        }
        return insertedId
    }

    override suspend fun updateTask(task: Task) {
        taskMapFlow.update { it + (task.id to task) }
    }

    override suspend fun deleteTask(task: Task) {
        taskMapFlow.update { it - task.id }
    }

    override suspend fun cleanTable() {
        taskMapFlow.value = emptyMap()
    }

    override suspend fun findAllTasksWithDueDate(): List<Task> =
        taskMapFlow.value.filter { entry -> entry.value.dueDate != null }.values.toMutableList()

    override suspend fun findTaskById(taskId: Long): Task? =
        taskMapFlow.value[taskId]

    fun findAllTasks(): List<Task> =
        taskMapFlow.value.values.toList()
}
