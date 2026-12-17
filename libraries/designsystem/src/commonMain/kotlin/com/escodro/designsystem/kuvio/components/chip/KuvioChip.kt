package com.escodro.designsystem.kuvio.components.chip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val ChipMinWidth = 32.dp
private val ChipMinHeight = 24.dp
private val ChipHorizontalPadding = 8.dp
private val ChipVerticalPadding = 2.dp
private val ChipContentSpacing = 4.dp
private val ChipDotSize = 6.dp

@Composable
fun KuvioChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = KuvioTheme.colors.surfaceVariant,
    contentColor: Color = KuvioTheme.colors.onSurfaceVariant,
    dotColor: Color? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            space = ChipContentSpacing,
            alignment = Alignment.CenterHorizontally,
        ),
        modifier = modifier
            .defaultMinSize(minWidth = ChipMinWidth, minHeight = ChipMinHeight)
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = ChipHorizontalPadding, vertical = ChipVerticalPadding),
    ) {
        dotColor?.let { color ->
            Box(
                modifier = Modifier
                    .size(ChipDotSize)
                    .clip(CircleShape)
                    .background(color),
            )
        }
        Text(
            text = text,
            color = contentColor,
            style = KuvioTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Suppress("CognitiveComplexMethod")
@PreviewLightDark
@Composable
private fun KuvioChipPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            val colors = KuvioTheme.colors
            val categoryAlpha = if (colors.isDark) 0.18f else 0.12f
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KuvioChip(text = "18:30")
                    KuvioChip(text = "Tomorrow · 15:00")
                    KuvioChip(text = "5")
                    KuvioChip(
                        text = "14:00",
                        containerColor = colors.errorContainer,
                        contentColor = colors.error,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KuvioChip(
                        text = "Work",
                        containerColor = KuvioColors.Category.Blue.copy(alpha = categoryAlpha),
                        contentColor = if (colors.isDark) {
                            colors.onSurface
                        } else {
                            KuvioColors.Category.Blue
                        },
                        dotColor = KuvioColors.Category.Blue,
                    )
                    KuvioChip(
                        text = "Personal",
                        containerColor = KuvioColors.Category.Purple.copy(alpha = categoryAlpha),
                        contentColor = if (colors.isDark) {
                            colors.onSurface
                        } else {
                            KuvioColors.Category.Purple
                        },
                        dotColor = KuvioColors.Category.Purple,
                    )
                    KuvioChip(
                        text = "Groceries",
                        containerColor = KuvioColors.Category.Green.copy(alpha = categoryAlpha),
                        contentColor = if (colors.isDark) {
                            colors.onSurface
                        } else {
                            KuvioColors.Category.Green
                        },
                        dotColor = KuvioColors.Category.Green,
                    )
                }
            }
        }
    }
}
