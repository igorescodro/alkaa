package com.escodro.domain.model

/**
 * Data class representing a category summary for the overview section.
 *
 * @property id category id, or `null` for uncategorized tasks
 * @property name category name, or `null` for uncategorized tasks
 * @property color category hex color, or `null` for uncategorized tasks
 * @property taskCount number of uncompleted tasks in this category
 * @property dueTodayCount number of uncompleted tasks due today in this category
 */
data class OverviewCategory(
    val id: Long?,
    val name: String?,
    val color: String?,
    val taskCount: Int,
    val dueTodayCount: Int,
)
