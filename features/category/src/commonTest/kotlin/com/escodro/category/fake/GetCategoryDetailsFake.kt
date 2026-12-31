package com.escodro.category.fake

import com.escodro.domain.model.CategoryDetails
import com.escodro.domain.usecase.category.GetCategoryDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class GetCategoryDetailsFake : GetCategoryDetails {

    private val detailsMap = MutableStateFlow<Map<Long?, CategoryDetails?>>(emptyMap())

    var isErrorThrown: Boolean = false

    val requestedCategoryIds: MutableList<Long?> = mutableListOf()

    fun setCategoryDetails(details: CategoryDetails?) {
        val key = details?.category?.id
        detailsMap.update { it + (key to details) }
    }

    fun clean() {
        detailsMap.value = emptyMap()
        isErrorThrown = false
        requestedCategoryIds.clear()
    }

    @Suppress("TooGenericExceptionThrown")
    override fun invoke(categoryId: Long?): Flow<CategoryDetails?> = flow {
        requestedCategoryIds.add(categoryId)
        if (isErrorThrown) {
            throw Exception("Fake category details error")
        } else {
            emitAll(detailsMap.map { it[categoryId] })
        }
    }
}
