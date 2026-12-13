package com.escodro.designsystem.annotation

import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview

@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(
    name = "Medium Light",
    widthDp = 800,
    heightDp = 600,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_NO or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Preview(
    name = "Medium Dark",
    widthDp = 800,
    heightDp = 600,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
annotation class PreviewMediumLightDark
