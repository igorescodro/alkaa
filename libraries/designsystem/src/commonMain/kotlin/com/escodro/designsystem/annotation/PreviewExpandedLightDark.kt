package com.escodro.designsystem.annotation

import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview

@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(
    name = "Expanded Light",
    widthDp = 1160,
    heightDp = 760,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_NO or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Preview(
    name = "Expanded Dark",
    widthDp = 1160,
    heightDp = 760,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
annotation class PreviewExpandedLightDark
