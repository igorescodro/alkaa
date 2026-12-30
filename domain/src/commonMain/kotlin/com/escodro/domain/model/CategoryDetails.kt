package com.escodro.domain.model

data class CategoryDetails(
    val category: Category?,
    val openTaskCount: Int,
    val completeTaskCount: Int,
    val taskList: List<TaskWithCategory>,
)
