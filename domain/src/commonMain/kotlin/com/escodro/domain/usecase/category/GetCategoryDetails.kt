package com.escodro.domain.usecase.category

import com.escodro.domain.model.CategoryDetails
import kotlinx.coroutines.flow.Flow

interface GetCategoryDetails {

    operator fun invoke(categoryId: Long?): Flow<CategoryDetails?>
}
