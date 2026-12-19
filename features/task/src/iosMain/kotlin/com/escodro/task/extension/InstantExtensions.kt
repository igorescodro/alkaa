package com.escodro.task.extension

import kotlinx.datetime.toNSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterLongStyle
import platform.Foundation.NSDateFormatterShortStyle
import kotlin.time.Instant

actual fun Instant.format(): String {
    val dateFormatter = NSDateFormatter()
    dateFormatter.dateStyle = NSDateFormatterLongStyle
    dateFormatter.timeStyle = NSDateFormatterShortStyle
    val nsDate = toNSDate()
    return dateFormatter.stringFromDate(nsDate)
}
