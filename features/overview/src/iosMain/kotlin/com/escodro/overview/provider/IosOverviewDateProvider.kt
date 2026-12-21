package com.escodro.overview.provider

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter

private const val HeaderDateTemplate = "EEEMMMd"

internal class IosOverviewDateProvider : OverviewDateProvider {

    override fun formatHeaderDate(date: LocalDate): String {
        val components = NSDateComponents().apply {
            year = date.year.toLong()
            month = date.month.number.toLong()
            day = date.day.toLong()
        }
        val nsDate = NSCalendar.currentCalendar.dateFromComponents(components)
            ?: return date.toString()
        val formatter = NSDateFormatter().apply {
            setLocalizedDateFormatFromTemplate(HeaderDateTemplate)
        }
        return formatter.stringFromDate(nsDate)
    }
}
