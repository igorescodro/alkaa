package com.escodro.task.extension

import java.text.DateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.time.Instant

/**
 * Formats the [Instant] to a user-friendly string.
 */
actual fun Instant.format(): String {
    val dateFormat = DateFormat.getDateTimeInstance(
        DateFormat.LONG,
        DateFormat.SHORT,
        Locale.getDefault(),
    )
    val calendar = Calendar.getInstance().apply {
        timeInMillis = toEpochMilliseconds()
    }
    return dateFormat.format(calendar.time)
}
