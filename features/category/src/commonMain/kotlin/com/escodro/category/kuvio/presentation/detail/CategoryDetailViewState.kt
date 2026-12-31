package com.escodro.category.kuvio.presentation.detail

internal sealed interface CategoryDetailViewState {

    data object Loading : CategoryDetailViewState

    data class Error(val cause: Throwable) : CategoryDetailViewState

    data class Loaded(val data: CategoryDetailData) : CategoryDetailViewState
}
