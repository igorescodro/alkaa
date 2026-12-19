package com.escodro.task.provider

import android.content.Context
import android.text.format.DateUtils
import kotlin.time.Instant

internal class AndroidRelativeDateTimeProvider(
    private val context: Context,
) : RelativeDateTimeProvider {

    override fun toRelativeDateTimeString(instant: Instant): String {
        val time = instant.toEpochMilliseconds()
        return DateUtils
            .getRelativeDateTimeString(
                context,
                time,
                DateUtils.MINUTE_IN_MILLIS,
                DateUtils.WEEK_IN_MILLIS,
                0,
            )
            .toString()
    }
}
