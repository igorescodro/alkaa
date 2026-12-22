package com.escodro.overview.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.escodro.coroutines.AppCoroutineScope
import com.escodro.domain.model.GreetingPeriod
import com.escodro.domain.usecase.overview.GetOverviewCategorySection
import com.escodro.domain.usecase.overview.GetOverviewHeader
import com.escodro.domain.usecase.overview.GetTasksWithDueDate
import com.escodro.domain.usecase.task.UpdateTaskStatus
import com.escodro.overview.mapper.OverviewMapper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

internal class OverviewViewModel(
    getOverviewHeader: GetOverviewHeader,
    getOverviewCategorySection: GetOverviewCategorySection,
    getTasksWithDueDate: GetTasksWithDueDate,
    private val updateTaskStatusUseCase: UpdateTaskStatus,
    private val applicationScope: AppCoroutineScope,
    mapper: OverviewMapper,
) : ViewModel() {

    private var cachedGreeting: Pair<GreetingPeriod, StringResource>? = null

    val state: StateFlow<OverviewViewState> =
        combine(
            getOverviewHeader(),
            getOverviewCategorySection(),
            getTasksWithDueDate(duration = MAX_DAYS),
        ) { header, categories, tasks ->
            if (categories.isEmpty() && tasks.isEmpty()) {
                OverviewViewState.Empty
            } else {
                val greeting = cachedGreeting
                    ?.takeIf { cached -> cached.first == header.greetingPeriod }
                    ?.second
                val data = mapper.toOverviewData(
                    header = header,
                    categories = categories,
                    tasks = tasks,
                    greeting = greeting,
                )
                cachedGreeting = header.greetingPeriod to data.header.greeting
                OverviewViewState.Loaded(data)
            }
        }
            .catch { error -> emit(OverviewViewState.Error(cause = error)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = OverviewViewState.Loading,
            )

    fun updateTaskStatus(taskId: Long) = applicationScope.launch {
        updateTaskStatusUseCase(taskId)
    }

    private companion object {

        private const val STOP_TIMEOUT_MILLIS: Long = 5_000L

        private val MAX_DAYS: Duration = 7.days
    }
}
