package com.escodro.domain.usecase.fake

import com.escodro.domain.model.Category
import com.escodro.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class CategoryRepositoryFake : CategoryRepository {

    private val categoryMapFlow = MutableStateFlow<Map<Long, Category>>(emptyMap())

    override suspend fun insertCategory(category: Category) {
        categoryMapFlow.update { categoryMap ->
            val id = if (category.id == 0L && categoryMap.isEmpty()) {
                1
            } else if (category.id == 0L) {
                categoryMap.entries
                    .maxByOrNull { it.key }
                    ?.run { key.plus(1) }
                    ?: 1
            } else {
                category.id
            }

            categoryMap + (id to category)
        }
    }

    override suspend fun updateCategory(category: Category) {
        categoryMapFlow.update { it + (category.id to category) }
    }

    override suspend fun deleteCategory(category: Category) {
        categoryMapFlow.update { it - category.id }
    }

    override suspend fun cleanTable() {
        categoryMapFlow.value = emptyMap()
    }

    override fun findAllCategories(): Flow<List<Category>> =
        categoryMapFlow.map { it.values.toList() }

    override suspend fun findCategoryById(categoryId: Long): Category? =
        categoryMapFlow.value[categoryId]
}
