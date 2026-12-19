package com.escodro.local.converter

import app.cash.sqldelight.ColumnAdapter
import com.escodro.local.model.AlarmInterval
import kotlin.time.Instant

/**
 * Converts between [Instant] and [Long] to be stored in the database.
 */
val dateTimeAdapter = object : ColumnAdapter<Instant, Long> {
    override fun decode(databaseValue: Long): Instant =
        Instant.fromEpochMilliseconds(databaseValue)

    override fun encode(value: Instant): Long =
        value.toEpochMilliseconds()
}

/**
 * Converts between [AlarmInterval] and [Long] to be stored in the database.
 */
@Suppress("UnsafeCallOnNullableType")
val alarmIntervalAdapter = object : ColumnAdapter<AlarmInterval, Long> {
    override fun decode(databaseValue: Long): AlarmInterval =
        AlarmInterval.entries.find { it.id == databaseValue.toInt() }!!

    override fun encode(value: AlarmInterval): Long =
        value.id.toLong()
}
