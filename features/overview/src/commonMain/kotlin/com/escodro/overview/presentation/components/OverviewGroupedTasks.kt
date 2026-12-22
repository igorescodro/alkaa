package com.escodro.overview.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.card.KuvioTaskCard
import com.escodro.designsystem.kuvio.layout.KuvioWindowSize
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.overview.presentation.OverviewData.TaskItem
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Suppress("LongParameterList")
@Composable
internal fun OverviewGroupedTasks(
    tasks: ImmutableList<TaskItem>,
    title: StringResource,
    windowSize: KuvioWindowSize,
    onTaskClick: (Long) -> Unit,
    onTaskCheckedChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        Text(
            text = stringResource(title),
            style = KuvioTheme.typography.labelLarge,
        )

        val columns = if (windowSize.isMedium) 2 else 1

        FlowRow(
            maxItemsInEachRow = columns,
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            tasks.forEach { item ->
                KuvioTaskCard(
                    item = item.card,
                    onClick = { onTaskClick(item.id) },
                    onCheckedChange = { onTaskCheckedChange(item.id) },
                    isSelected = false,
                    showCategoryBadge = true,
                    modifier = Modifier.weight(1f),
                )
            }
            val remainder = tasks.size % columns
            if (remainder != 0) {
                repeat(times = columns - remainder) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
