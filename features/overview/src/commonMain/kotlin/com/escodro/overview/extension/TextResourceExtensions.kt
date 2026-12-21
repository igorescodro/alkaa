package com.escodro.overview.extension

import androidx.compose.runtime.Composable
import com.escodro.overview.presentation.OverviewData
import org.jetbrains.compose.resources.stringResource

@Suppress("SpreadOperator")
@Composable
internal fun OverviewData.TextResource.asString(): String =
    stringResource(res, *args.toTypedArray())
