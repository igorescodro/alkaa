package com.escodro.navigationapi.destination

import com.escodro.navigationapi.marker.TopAppBarVisible
import kotlinx.serialization.Serializable

object CategoryDestination {

    @Serializable
    data class CategoryBottomSheet(val categoryId: Long?) : Destination, TopAppBarVisible

    @Serializable
    data class CategoryDetail(
        val source: Source,
        val categoryId: Long?,
    ) : Destination {

        enum class Source {
            Overview,
            Category,
        }
    }
}
