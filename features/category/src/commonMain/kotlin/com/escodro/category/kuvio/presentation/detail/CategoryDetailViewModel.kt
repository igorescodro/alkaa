package com.escodro.category.kuvio.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.escodro.category.kuvio.mapper.CategoryDetailMapper
import com.escodro.coroutines.AppCoroutineScope
import com.escodro.domain.usecase.category.GetCategoryDetails
import com.escodro.domain.usecase.task.UpdateTaskStatus
import com.escodro.navigationapi.destination.CategoryDestination
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

internal class CategoryDetailViewModel(
    private val getCategoryDetails: GetCategoryDetails,
    private val updateTaskStatusUseCase: UpdateTaskStatus,
    private val applicationScope: AppCoroutineScope,
    private val mapper: CategoryDetailMapper,
) : ViewModel() {

    private val categoryIdState: MutableStateFlow<CategoryDetailInput?> =
        MutableStateFlow(value = null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<CategoryDetailViewState> by lazy {
        categoryIdState
            .filterNotNull()
            .flatMapLatest { input ->
                getCategoryDetails(input.categoryId).map { details ->
                    if (details == null) {
                        CategoryDetailViewState.Error(
                            cause = IllegalArgumentException("Category not found"),
                        )
                    } else {
                        CategoryDetailViewState.Loaded(
                            data = mapper.toCategoryDetailData(
                                details = details,
                                source = input.source,
                            ),
                        )
                    }
                }
            }
            .catch { error -> emit(CategoryDetailViewState.Error(cause = error)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CategoryDetailViewState.Loading,
            )
    }

    fun setCategory(
        categoryId: Long?,
        source: CategoryDestination.CategoryDetail.Source,
    ) {
        categoryIdState.update {
            CategoryDetailInput(categoryId = categoryId, source = source)
        }
    }

    fun updateTaskStatus(taskId: Long) = applicationScope.launch {
        updateTaskStatusUseCase(taskId)
    }

    private data class CategoryDetailInput(
        val categoryId: Long?,
        val source: CategoryDestination.CategoryDetail.Source,
    )

    private companion object {

        private const val STOP_TIMEOUT_MILLIS: Long = 5_000L
    }
}
