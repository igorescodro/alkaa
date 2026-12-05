package com.escodro.task.presentation.detail.main

import com.escodro.task.model.Task

internal sealed interface TaskDetailState {

    data object Loading : TaskDetailState

    data object Error : TaskDetailState

    data class Loaded(val task: Task) : TaskDetailState
}
