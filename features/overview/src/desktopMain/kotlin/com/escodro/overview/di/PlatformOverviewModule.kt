package com.escodro.overview.di

import com.escodro.overview.provider.DesktopOverviewDateProvider
import com.escodro.overview.provider.OverviewDateProvider
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformOverviewModule = module {
    factoryOf(::DesktopOverviewDateProvider) bind OverviewDateProvider::class
}
