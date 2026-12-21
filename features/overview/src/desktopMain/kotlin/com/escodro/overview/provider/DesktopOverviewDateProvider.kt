package com.escodro.overview.provider

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.LocalDate as JavaLocalDate

private const val HeaderDatePattern = "EEE, MMM d"

internal class DesktopOverviewDateProvider : OverviewDateProvider {

    override fun formatHeaderDate(date: LocalDate): String {
        val javaDate = JavaLocalDate.of(date.year, date.month.number, date.day)
        return DateTimeFormatter.ofPattern(HeaderDatePattern, Locale.getDefault()).format(javaDate)
    }
}
