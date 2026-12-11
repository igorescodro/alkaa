package com.escodro.designsystem.kuvio.components.navigation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.StringResource

@Immutable
data class KuvioNavigationItem<T>(
    val key: T,
    val title: StringResource,
    val icon: ImageVector,
)
