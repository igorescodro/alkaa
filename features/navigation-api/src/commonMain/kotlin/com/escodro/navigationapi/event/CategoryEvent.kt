package com.escodro.navigationapi.event

import com.escodro.designsystem.featuregate.KuvioFeatureGate
import com.escodro.navigationapi.destination.CategoryDestination
import com.escodro.navigationapi.destination.Destination

object CategoryEvent {

    data object OnNewCategoryClick : Event {
        override fun nextDestination(): Destination =
            CategoryDestination.CategoryBottomSheet(categoryId = null)
    }

    data class OnCategoryClick(
        val source: CategoryDestination.CategoryDetail.Source,
        val categoryId: Long?,
    ) : Event {
        override fun nextDestination(): Destination =
            if (KuvioFeatureGate.IS_ENABLED) {
                CategoryDestination.CategoryDetail(
                    source = source,
                    categoryId = categoryId,
                )
            } else {
                CategoryDestination.CategoryBottomSheet(
                    categoryId = categoryId,
                )
            }
    }
}
