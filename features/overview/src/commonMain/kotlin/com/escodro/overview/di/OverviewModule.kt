package com.escodro.overview.di

import com.escodro.overview.mapper.OverviewMapper
import com.escodro.overview.presentation.OverviewViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Provides the overview feature dependencies.
 */
val overviewModule = module {
    viewModelOf(::OverviewViewModel)
    factoryOf(::OverviewMapper)

    includes(platformOverviewModule)
}

/**
 * Provides the platform-specific overview dependencies.
 */
expect val platformOverviewModule: Module
