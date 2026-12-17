package com.escodro.designsystem.kuvio.components.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCardItem
import com.escodro.designsystem.kuvio.components.card.model.KuvioTaskCategory
import com.escodro.designsystem.kuvio.components.checkbox.KuvioCheckbox
import com.escodro.designsystem.kuvio.components.chip.KuvioChip
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.icons.Repeat
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import com.escodro.resources.Res
import com.escodro.resources.tracker_name_no_category
import org.jetbrains.compose.resources.stringResource

private val CardDefaultBorderWidth = 1.dp
private val CardSelectedBorderWidth = 2.dp
private val CardStartPadding = 4.dp
private val CardEndPadding = 16.dp
private val CardTopPadding = 4.dp
private val CardOpenBottomPadding = 16.dp
private val CardCompletedBottomPadding = 4.dp
private val ContentOpenTopPadding = 12.dp
private val ContentVerticalSpacing = 4.dp
private val HeaderSpacing = 8.dp
private val MetadataTopPadding = 4.dp
private val MetadataSpacing = 8.dp
private val RepeatSpacing = 4.dp
private val RepeatIconSize = 14.dp
private const val CompletedCardAlpha = 0.65f
private const val LightCategoryChipAlpha = 0.12f
private const val DarkCategoryChipAlpha = 0.18f

@Suppress("LongParameterList")
@Composable
fun KuvioTaskCard(
    item: KuvioTaskCardItem,
    onClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    showCategoryBadge: Boolean = true,
) {
    val cardBorderColor = if (isSelected) KuvioTheme.colors.accent else KuvioTheme.colors.outline
    val cardBorderWidth = if (isSelected) CardSelectedBorderWidth else CardDefaultBorderWidth
    val bottomPadding = if (item.isCompleted) CardCompletedBottomPadding else CardOpenBottomPadding

    KuvioCard(
        border = BorderStroke(width = cardBorderWidth, color = cardBorderColor),
        onClick = onClick,
        modifier = modifier.then(
            if (item.isCompleted) Modifier.alpha(CompletedCardAlpha) else Modifier,
        ),
    ) {
        Row(
            verticalAlignment = if (item.isCompleted) Alignment.CenterVertically else Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = CardStartPadding,
                    end = CardEndPadding,
                    top = CardTopPadding,
                    bottom = bottomPadding,
                ),
        ) {
            KuvioCheckbox(
                checked = item.isCompleted,
                onCheckedChange = onCheckedChange,
                color = item.category?.color ?: KuvioColors.Category.NoCategory,
                isDashed = item.category == null,
            )
            TaskContentColumn(
                item = item,
                showCategoryBadge = showCategoryBadge,
            )
        }
    }
}

@Composable
private fun RowScope.TaskContentColumn(
    item: KuvioTaskCardItem,
    showCategoryBadge: Boolean,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(ContentVerticalSpacing),
        modifier = Modifier
            .weight(1f)
            .padding(top = if (item.isCompleted) 0.dp else ContentOpenTopPadding),
    ) {
        TaskHeaderRow(item = item)
        if (!item.isCompleted) {
            item.description?.let { text ->
                Text(
                    text = text,
                    color = KuvioTheme.colors.inkSecondary,
                    style = KuvioTheme.typography.label,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (showCategoryBadge || item.repeatLabel != null) {
                TaskMetadataRow(
                    category = item.category,
                    repeatLabel = item.repeatLabel,
                    showCategoryBadge = showCategoryBadge,
                )
            }
        }
    }
}

@Composable
private fun TaskHeaderRow(item: KuvioTaskCardItem) {
    val titleColor = if (item.isCompleted) {
        KuvioTheme.colors.inkSecondary
    } else {
        KuvioTheme.colors.inkPrimary
    }
    val titleDecoration = if (item.isCompleted) TextDecoration.LineThrough else null
    val dueLabel = item.dueLabel.takeUnless { item.isCompleted }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HeaderSpacing),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = item.title,
            color = titleColor,
            style = KuvioTheme.typography.cardTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textDecoration = titleDecoration,
            modifier = Modifier.weight(1f),
        )
        if (dueLabel != null) {
            TaskDueChip(dueLabel = dueLabel, isUrgent = item.isUrgent)
        }
    }
}

@Composable
private fun TaskDueChip(
    dueLabel: String,
    isUrgent: Boolean,
) {
    val colors = KuvioTheme.colors
    KuvioChip(
        text = dueLabel,
        containerColor = if (isUrgent) colors.urgentBackground else colors.chip,
        contentColor = if (isUrgent) colors.urgent else colors.inkSecondary,
    )
}

@Composable
private fun TaskMetadataRow(
    category: KuvioTaskCategory?,
    repeatLabel: String?,
    showCategoryBadge: Boolean,
) {
    val colors = KuvioTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MetadataSpacing),
        modifier = Modifier.padding(top = MetadataTopPadding),
    ) {
        if (showCategoryBadge) {
            val categoryAlpha = if (colors.isDark) {
                DarkCategoryChipAlpha
            } else {
                LightCategoryChipAlpha
            }
            val categoryName = category?.name
                ?: stringResource(Res.string.tracker_name_no_category)
            val categoryColor = category?.color ?: KuvioColors.Category.NoCategory
            val chipContainerColor = if (category == null) {
                colors.chip
            } else {
                categoryColor.copy(alpha = categoryAlpha)
            }
            val chipContentColor = when {
                category == null -> colors.inkSecondary
                colors.isDark -> colors.inkPrimary
                else -> categoryColor
            }
            KuvioChip(
                text = categoryName,
                containerColor = chipContainerColor,
                contentColor = chipContentColor,
                dotColor = categoryColor,
            )
        }
        repeatLabel?.let { label ->
            TaskRepeatLabel(label = label)
        }
    }
}

@Composable
private fun TaskRepeatLabel(label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RepeatSpacing),
    ) {
        Icon(
            imageVector = KuvioIcons.Repeat,
            contentDescription = null,
            tint = KuvioTheme.colors.inkTertiary,
            modifier = Modifier.size(RepeatIconSize),
        )
        Text(
            text = label,
            color = KuvioTheme.colors.inkTertiary,
            style = KuvioTheme.typography.label,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewLightDark
@Composable
private fun KuvioTaskCardPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                KuvioTaskCard(
                    item = PreviewUrgentTask,
                    onClick = {},
                    onCheckedChange = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                KuvioTaskCard(
                    item = PreviewDatelessTask,
                    onClick = {},
                    onCheckedChange = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                KuvioTaskCard(
                    item = PreviewSelectedTask,
                    onClick = {},
                    onCheckedChange = {},
                    isSelected = true,
                    showCategoryBadge = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                KuvioTaskCard(
                    item = PreviewCompletedTask,
                    onClick = {},
                    onCheckedChange = {},
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private val PreviewUrgentTask = KuvioTaskCardItem(
    title = "Finalize Kuvio design tokens",
    description = "Urgent due pill + Weekly repeat",
    isCompleted = false,
    dueLabel = "14:00",
    isUrgent = true,
    repeatLabel = "Weekly",
    category = KuvioTaskCategory(name = "Work", color = KuvioColors.Category.Blue),
)

private val PreviewDatelessTask = KuvioTaskCardItem(
    title = "Compare mechanical keyboard switches",
    description = "Dateless + No Category",
    isCompleted = false,
    isUrgent = false,
)

private val PreviewSelectedTask = KuvioTaskCardItem(
    title = "Pick up oat milk & espresso beans",
    description = "Selected state (2-pane inspector)",
    isCompleted = false,
    dueLabel = "18:30",
    isUrgent = false,
    category = KuvioTaskCategory(name = "Groceries", color = KuvioColors.Category.Green),
)

private val PreviewCompletedTask = KuvioTaskCardItem(
    title = "Completed task state",
    isCompleted = true,
    isUrgent = false,
    category = KuvioTaskCategory(name = "Personal", color = KuvioColors.Category.Teal),
)
