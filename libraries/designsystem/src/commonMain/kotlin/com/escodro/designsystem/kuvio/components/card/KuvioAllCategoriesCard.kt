package com.escodro.designsystem.kuvio.components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import com.escodro.designsystem.kuvio.icons.ArrowForward
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

private const val MaxVisibleCategoryDots = 3

private val CardShape = RoundedCornerShape(18.dp)
private val CardMinHeight = 48.dp
private val CardHorizontalPadding = 16.dp
private val CardVerticalPadding = 12.dp
private val CardContentSpacing = 12.dp

private val IndicatorSpacing = 8.dp
private val CategoryDotSize = 16.dp
private val CategoryDotOverlap = (-8).dp
private val CategoryDotBorderWidth = 1.dp

private val CtaSpacing = 6.dp
private val CtaIconSize = 16.dp

@Composable
fun KuvioAllCategoriesCard(
    categoryColors: ImmutableList<Color>,
    supportText: String,
    ctaText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorList = categoryColors.take(MaxVisibleCategoryDots).toImmutableList()

    KuvioCard(
        onClick = onClick,
        shape = CardShape,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CardContentSpacing),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = CardMinHeight)
                .padding(horizontal = CardHorizontalPadding, vertical = CardVerticalPadding),
        ) {
            CategoryIndicator(
                colorList = colorList,
                supportText = supportText,
            )
            CallToAction(ctaText = ctaText)
        }
    }
}

@Composable
private fun RowScope.CategoryIndicator(
    colorList: ImmutableList<Color>,
    supportText: String,
) {
    val isListEmpty = colorList.isEmpty()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (!isListEmpty) {
            Arrangement.spacedBy(IndicatorSpacing)
        } else {
            Arrangement.Start
        },
        modifier = Modifier.weight(1f),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(CategoryDotOverlap)) {
            colorList.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(CategoryDotSize)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = CategoryDotBorderWidth,
                            color = KuvioTheme.colors.surface,
                            shape = CircleShape,
                        ),
                )
            }
        }
        Text(
            text = supportText,
            color = KuvioTheme.colors.onSurfaceVariant,
            style = KuvioTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CallToAction(ctaText: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CtaSpacing),
    ) {
        Text(
            text = ctaText,
            color = KuvioTheme.colors.primary,
            style = KuvioTheme.typography.titleMedium,
        )
        Icon(
            imageVector = KuvioIcons.ArrowForward,
            contentDescription = null,
            tint = KuvioTheme.colors.primary,
            modifier = Modifier.size(CtaIconSize),
        )
    }
}

@PreviewLightDark
@Composable
private fun KuvioAllCategoriesCardPreview() {
    val ctaText = "All categories"
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                KuvioAllCategoriesCard(
                    categoryColors = persistentListOf(
                        KuvioColors.Category.Pink,
                        KuvioColors.Category.Teal,
                        KuvioColors.Category.Yellow,
                    ),
                    supportText = "+3 more",
                    ctaText = ctaText,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                KuvioAllCategoriesCard(
                    categoryColors = persistentListOf(
                        KuvioColors.Category.Red,
                    ),
                    supportText = "+1 more",
                    ctaText = ctaText,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                KuvioAllCategoriesCard(
                    categoryColors = persistentListOf(),
                    supportText = "4 total",
                    ctaText = ctaText,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
