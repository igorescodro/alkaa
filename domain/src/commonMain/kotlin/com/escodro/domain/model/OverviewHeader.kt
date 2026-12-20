package com.escodro.domain.model

import kotlinx.datetime.LocalDate

/**
 * Data class representing the overview header information.
 *
 * @property date the current date
 * @property greetingPeriod the greeting period to display a proper time-based message
 * @property dueTodayCount number of tasks that are due today and not yet completed
 * @property doneTodayCount number of tasks that were completed today
 */
data class OverviewHeader(
    val date: LocalDate,
    val greetingPeriod: GreetingPeriod,
    val dueTodayCount: Int,
    val doneTodayCount: Int,
)
