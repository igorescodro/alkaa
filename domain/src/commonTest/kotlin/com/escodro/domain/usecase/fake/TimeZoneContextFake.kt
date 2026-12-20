package com.escodro.domain.usecase.fake

import kotlinx.datetime.ExperimentalForInheritanceTimeZoneApi
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TimeZoneDatabase

@OptIn(ExperimentalForInheritanceTimeZoneApi::class)
internal class TimeZoneContextFake(
    var timeZone: TimeZone = TimeZone.UTC,
) : TimeZoneContext,
    TimeZoneDatabase by TimeZoneContext.System {

    override fun currentTimeZone(): TimeZone =
        timeZone

    override fun currentTimeZoneId(): String =
        timeZone.id
}
