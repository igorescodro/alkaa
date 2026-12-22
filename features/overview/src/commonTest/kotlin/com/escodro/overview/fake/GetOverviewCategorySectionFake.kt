package com.escodro.overview.fake

import com.escodro.domain.model.OverviewCategory
import com.escodro.domain.usecase.overview.GetOverviewCategorySection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

internal class GetOverviewCategorySectionFake : GetOverviewCategorySection {

    private val state = MutableStateFlow<List<OverviewCategory>>(emptyList())

    var isErrorThrown: Boolean = false

    fun setCategories(categories: List<OverviewCategory>) {
        state.value = categories
    }

    fun clean() {
        state.value = emptyList()
        isErrorThrown = false
    }

    @Suppress("TooGenericExceptionThrown")
    override fun invoke(): Flow<List<OverviewCategory>> = flow {
        if (isErrorThrown) {
            throw Exception()
        } else {
            emitAll(state)
        }
    }
}
