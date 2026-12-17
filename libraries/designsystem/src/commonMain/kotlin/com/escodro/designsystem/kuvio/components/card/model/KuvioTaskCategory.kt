package com.escodro.designsystem.kuvio.components.card.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class KuvioTaskCategory(
    val name: String,
    val color: Color,
)
