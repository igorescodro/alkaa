package com.escodro.task.presentation.fake

import com.escodro.domain.provider.DateTimeProvider
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
internal class DateTimeProviderFake(
    var instant: Instant = Instant.parse("2025-01-15T10:00:00Z"),
) : DateTimeProvider {

    override fun getCurrentInstant(): Instant = instant

    override fun getCurrentLocalDateTime(): LocalDateTime =
        instant.toLocalDateTime(TimeZone.currentSystemDefault())
}
