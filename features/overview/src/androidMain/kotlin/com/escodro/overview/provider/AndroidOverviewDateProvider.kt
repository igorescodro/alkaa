package com.escodro.overview.provider

import android.text.format.DateFormat
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val HeaderDateSkeleton = "EEEMMMd"

internal class AndroidOverviewDateProvider : OverviewDateProvider {

    override fun formatHeaderDate(date: LocalDate): String {
        val locale = Locale.getDefault()
        val pattern = DateFormat.getBestDateTimePattern(locale, HeaderDateSkeleton)
        val calendar = Calendar.getInstance().apply {
            clear()
            set(date.year, date.month.number - 1, date.day)
        }
        return SimpleDateFormat(pattern, locale).format(calendar.time)
    }
}
