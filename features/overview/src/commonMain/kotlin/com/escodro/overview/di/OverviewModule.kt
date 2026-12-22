package com.escodro.overview.di

import com.escodro.navigationapi.provider.NavGraph
import com.escodro.overview.mapper.OverviewMapper
import com.escodro.overview.navigation.OverviewNavGraph
import com.escodro.overview.presentation.OverviewViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Provides the overview feature dependencies.
 */
val overviewModule = module {
    viewModelOf(::OverviewViewModel)
    factoryOf(::OverviewMapper)
    factoryOf(::OverviewNavGraph) bind NavGraph::class

    includes(platformOverviewModule)
}

/**
 * Provides the platform-specific overview dependencies.
 */
expect val platformOverviewModule: Module
