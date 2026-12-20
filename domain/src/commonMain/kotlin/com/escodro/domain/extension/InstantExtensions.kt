package com.escodro.domain.extension

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

internal fun Instant?.isToday(
    currentDate: LocalDate,
    timeZone: TimeZone,
): Boolean =
    this?.run { toLocalDateTime(timeZone).date } == currentDate
