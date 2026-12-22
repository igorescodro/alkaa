package com.escodro.overview.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.card.KuvioCategoryCard
import com.escodro.designsystem.kuvio.icons.Bookmark
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.layout.KuvioWindowSize
import com.escodro.overview.extension.asString
import com.escodro.overview.presentation.OverviewData
import com.escodro.resources.Res
import com.escodro.resources.tracker_name_no_category
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OverviewCategoryGrid(
    categories: ImmutableList<OverviewData.Category>,
    windowSize: KuvioWindowSize,
    onCategoryClick: (Long?) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        maxItemsInEachRow = if (windowSize.isCompact) 2 else 4,
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        categories.forEach { item ->
            KuvioCategoryCard(
                title = item.name ?: stringResource(Res.string.tracker_name_no_category),
                subtitle = item.subtitle?.asString(),
                color = item.color,
                icon = KuvioIcons.Bookmark,
                count = item.taskCount,
                modifier = Modifier.weight(1f),
                isDashed = item.id == null,
                onClick = { onCategoryClick(item.id) },
            )
        }
    }
}
