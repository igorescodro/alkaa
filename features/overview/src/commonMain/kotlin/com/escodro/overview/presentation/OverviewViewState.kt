package com.escodro.overview.presentation

internal sealed interface OverviewViewState {

    data object Loading : OverviewViewState

    data class Error(val cause: Throwable) : OverviewViewState

    data class Loaded(val data: OverviewData) : OverviewViewState

    data object Empty : OverviewViewState
}
