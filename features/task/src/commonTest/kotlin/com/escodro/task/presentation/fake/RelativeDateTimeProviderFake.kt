package com.escodro.task.presentation.fake

import com.escodro.task.provider.RelativeDateTimeProvider
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

internal class RelativeDateTimeProviderFake : RelativeDateTimeProvider {
    override fun toRelativeDateTimeString(instant: Instant): String =
        instant.toLocalDateTime(TimeZone.UTC).let { "${it.hour}:${it.minute}" }
}
