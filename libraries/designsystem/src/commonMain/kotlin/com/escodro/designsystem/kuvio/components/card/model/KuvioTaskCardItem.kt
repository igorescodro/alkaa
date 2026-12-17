package com.escodro.designsystem.kuvio.components.card.model

import androidx.compose.runtime.Immutable

@Immutable
data class KuvioTaskCardItem(
    val title: String,
    val description: String? = null,
    val isCompleted: Boolean,
    val dueLabel: String? = null,
    val isUrgent: Boolean,
    val repeatLabel: String? = null,
    val category: KuvioTaskCategory? = null,
)
