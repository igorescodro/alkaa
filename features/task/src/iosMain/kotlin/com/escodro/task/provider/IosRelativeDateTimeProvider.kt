package com.escodro.task.provider

import kotlinx.datetime.toNSDate
import platform.Foundation.NSDate
import platform.Foundation.NSRelativeDateTimeFormatter
import platform.Foundation.now
import kotlin.time.Instant

internal class IosRelativeDateTimeProvider : RelativeDateTimeProvider {

    override fun toRelativeDateTimeString(instant: Instant): String {
        val dateFormatter = NSRelativeDateTimeFormatter()
        val nsDate = instant.toNSDate()
        return dateFormatter.localizedStringForDate(date = nsDate, relativeToDate = NSDate.now)
    }
}
