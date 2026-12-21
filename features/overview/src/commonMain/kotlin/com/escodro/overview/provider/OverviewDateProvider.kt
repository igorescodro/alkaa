package com.escodro.overview.provider

import kotlinx.datetime.LocalDate

/**
 * Provides localized date formatting for the overview screen using the platform implementation.
 */
internal interface OverviewDateProvider {

    /**
     * Formats [date] into a localized short header date string.
     *
     * @param date the local date to be formatted
     *
     * @return the localized date string
     */
    fun formatHeaderDate(date: LocalDate): String
}
