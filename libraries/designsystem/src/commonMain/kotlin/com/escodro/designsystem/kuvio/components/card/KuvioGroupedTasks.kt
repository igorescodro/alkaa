package com.escodro.designsystem.kuvio.components.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.annotation.PreviewMediumLightDark
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCategory
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.layout.KuvioWindowSize
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

private val TitleSpacing = 8.dp
private val CardSpacing = 12.dp
private const val CompactColumns = 1
private const val MediumColumns = 2

@Suppress("LongParameterList")
@Composable
fun <T> KuvioGroupedTasks(
    title: String,
    items: ImmutableList<T>,
    windowSize: KuvioWindowSize,
    card: (T) -> KuvioTaskCardItem,
    onItemClick: (T) -> Unit,
    onItemCheckedChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    showCategoryBadge: Boolean = true,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(TitleSpacing),
        modifier = modifier,
    ) {
        Text(
            text = title,
            style = KuvioTheme.typography.labelLarge,
            color = KuvioTheme.colors.onSurface,
        )

        val columns = if (windowSize.isMedium) MediumColumns else CompactColumns

        FlowRow(
            maxItemsInEachRow = columns,
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(CardSpacing),
            horizontalArrangement = Arrangement.spacedBy(CardSpacing),
        ) {
            items.forEach { item ->
                KuvioTaskCard(
                    item = card(item),
                    onClick = { onItemClick(item) },
                    onCheckedChange = { onItemCheckedChange(item) },
                    isSelected = false,
                    showCategoryBadge = showCategoryBadge,
                    modifier = Modifier.weight(1f),
                )
            }
            val remainder = items.size % columns
            if (remainder != 0) {
                repeat(times = columns - remainder) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun GroupedTasksCompactPreview() {
    GroupedTasksPreviewContent(windowSize = KuvioWindowSize.Compact)
}

@PreviewMediumLightDark
@Composable
private fun GroupedTasksMediumPreview() {
    GroupedTasksPreviewContent(windowSize = KuvioWindowSize.Medium)
}

@Composable
private fun GroupedTasksPreviewContent(windowSize: KuvioWindowSize) {
    val work = KuvioTaskCategory(name = "Work", color = KuvioColors.Category.Blue)
    val personal = KuvioTaskCategory(name = "Personal", color = KuvioColors.Category.Purple)
    val previewItems = persistentListOf(
        KuvioTaskCardItem(
            title = "Finalize design tokens",
            description = "Review spacing and typography scale",
            isCompleted = false,
            dueLabel = "14:00",
            isUrgent = true,
            category = work,
        ),
        KuvioTaskCardItem(
            title = "Book dentist appointment",
            isCompleted = false,
            dueLabel = "17:00",
            isUrgent = false,
            category = personal,
        ),
        KuvioTaskCardItem(
            title = "Water plants",
            isCompleted = false,
            isUrgent = false,
            repeatLabel = "Weekly",
            category = personal,
        ),
    )

    KuvioThemePreview {
        KuvioCanvasSurface {
            KuvioGroupedTasks(
                title = "Today",
                items = previewItems,
                windowSize = windowSize,
                card = { item -> item },
                onItemClick = {},
                onItemCheckedChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            )
        }
    }
}
