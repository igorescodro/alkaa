package com.escodro.domain.usecase.fake

import kotlin.time.Clock
import kotlin.time.Instant

internal class ClockFake(
    var instant: Instant = Instant.fromEpochMilliseconds(734_892_600_000), // 1993-04-15T16:50:00Z
) : Clock {
    override fun now(): Instant = instant
}
