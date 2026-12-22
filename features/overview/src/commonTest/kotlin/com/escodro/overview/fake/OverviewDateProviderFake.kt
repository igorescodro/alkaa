package com.escodro.overview.fake

import com.escodro.overview.provider.OverviewDateProvider
import kotlinx.datetime.LocalDate

internal class OverviewDateProviderFake : OverviewDateProvider {

    override fun formatHeaderDate(date: LocalDate): String = date.toString()
}
