package com.escodro.task.provider

import kotlin.time.Instant

/**
 * Provides the relative date time string using the platform implementation.
 */
internal interface RelativeDateTimeProvider {

    /**
     * Converts the [instant] to a relative date time string.
     *
     * @param instant the date time to be converted
     *
     * @return the relative date time string
     */
    fun toRelativeDateTimeString(instant: Instant): String
}
