package com.escodro.task.presentation.fake

import kotlin.time.Clock
import kotlin.time.Instant

internal class ClockFake(
    var instant: Instant = Instant.parse("2025-01-15T10:00:00Z"),
) : Clock {
    override fun now(): Instant = instant
}
