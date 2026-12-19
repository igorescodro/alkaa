package com.escodro.home.kuvio.extension

import com.escodro.designsystem.kuvio.components.navigation.KuvioNavigationItem
import com.escodro.navigationapi.marker.TopLevel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * Maps from the Navigation [TopLevel] data to the Design System [KuvioNavigationItem].
 */
internal fun Set<TopLevel>.toKuvioNavigationList(): ImmutableList<KuvioNavigationItem<TopLevel>> =
    this.map { destination ->
        KuvioNavigationItem(
            key = destination,
            title = destination.title,
            icon = destination.icon,
        )
    }.toImmutableList()
