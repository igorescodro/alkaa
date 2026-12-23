package com.escodro.overview.fake

import com.escodro.domain.model.TaskWithCategory
import com.escodro.domain.usecase.overview.GetTasksWithDueDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration

internal class GetTasksWithDueDateFake : GetTasksWithDueDate {

    private val state = MutableStateFlow<List<TaskWithCategory>>(emptyList())

    var isErrorThrown: Boolean = false

    var lastDuration: Duration? = null
        private set

    fun setTasks(tasks: List<TaskWithCategory>) {
        state.value = tasks
    }

    fun clean() {
        state.value = emptyList()
        isErrorThrown = false
        lastDuration = null
    }

    @Suppress("TooGenericExceptionThrown")
    override fun invoke(duration: Duration): Flow<List<TaskWithCategory>> = flow {
        lastDuration = duration
        if (isErrorThrown) {
            throw Exception()
        } else {
            emitAll(state)
        }
    }
}
