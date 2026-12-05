package com.escodro.designsystem.components.topbar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.graphics.vector.ImageVector

enum class IconType(
    val imageVector: ImageVector,
    val contentDescription: String?,
) {
    Back(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back"),
    Close(imageVector = Icons.Rounded.Close, contentDescription = "Close"),
}
