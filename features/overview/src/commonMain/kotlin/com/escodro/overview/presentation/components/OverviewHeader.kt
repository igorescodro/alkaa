package com.escodro.overview.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.escodro.designsystem.kuvio.components.topbar.KuvioScreenHeader
import com.escodro.overview.extension.asString
import com.escodro.overview.presentation.OverviewData
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OverviewHeader(
    header: OverviewData.Header,
    modifier: Modifier = Modifier,
) {
    KuvioScreenHeader(
        title = stringResource(header.greeting),
        eyebrow = header.date,
        subtitle = header.subtitle.asString(),
        modifier = modifier,
    )
}
