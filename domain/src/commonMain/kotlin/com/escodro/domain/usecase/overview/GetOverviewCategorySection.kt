package com.escodro.domain.usecase.overview

import com.escodro.domain.model.OverviewCategory
import kotlinx.coroutines.flow.Flow

/**
 * Use case to load the ordered category summaries for the overview screen.
 */
interface GetOverviewCategorySection {

    /**
     * Gets all categories ordered by open task count descending, with uncategorized tasks placed
     * last when present.
     *
     * @return a [Flow] emitting the list of [OverviewCategory]
     */
    operator fun invoke(): Flow<List<OverviewCategory>>
}
