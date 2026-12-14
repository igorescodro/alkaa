package com.escodro.designsystem.kuvio.components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Categories
import com.escodro.designsystem.kuvio.icons.Home
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.icons.Search
import com.escodro.designsystem.kuvio.icons.Settings
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val CardShape = RoundedCornerShape(24.dp)
private val CardHorizontalPadding = 8.dp
private val CardTopPadding = 8.dp
private val CardBottomPadding = 12.dp

private val AccentContainerMinHeight = 86.dp
private val AccentContainerCornerRadius = 16.dp
private val AccentContainerShape = RoundedCornerShape(AccentContainerCornerRadius)
private val AccentContainerPadding = 12.dp
private const val DarkGradientStartAlpha = 0.25f
private const val DarkGradientEndAlpha = 0.10f
private const val LightGradientStartAlpha = 0.22f
private const val LightGradientEndAlpha = 0.08f
private const val DarkDashedBackgroundAlpha = 0.10f
private const val LightDashedBackgroundAlpha = 0.08f
private const val DarkDashedBorderAlpha = 0.32f
private const val LightDashedBorderAlpha = 0.38f
private val DashedBorderWidth = 1.dp
private val DashedBorderDashLength = 6.dp
private val DashedBorderGapLength = 4.dp

private val IconContainerSize = 32.dp
private val IconContainerShape = RoundedCornerShape(10.dp)
private val IconSize = 16.dp
private const val DarkIconBackgroundAlpha = 0.20f
private const val LightIconBackgroundAlpha = 0.25f

private val TitleSpacing = 6.dp
private val TitleTopPadding = 8.dp
private val TitleHorizontalPadding = 4.dp
private val TitleDotSize = 8.dp

@Suppress("LongParameterList")
@Composable
fun KuvioCategoryCard(
    title: String,
    color: Color,
    icon: ImageVector,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isDashed: Boolean = false,
) {
    KuvioCard(
        shape = CardShape,
        modifier = modifier,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.padding(
                start = CardHorizontalPadding,
                top = CardTopPadding,
                end = CardHorizontalPadding,
                bottom = CardBottomPadding,
            ),
        ) {
            CategoryAccentContainer(
                color = color,
                isDashed = isDashed,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CategoryIcon(color = color, icon = icon)
                    Text(
                        text = count.toString(),
                        style = KuvioTheme.typography.metricLarge,
                        color = KuvioTheme.colors.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                subtitle?.let { text ->
                    Text(
                        text = text,
                        style = KuvioTheme.typography.label,
                        color = KuvioTheme.colors.inkSecondary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            CategoryTitle(color = color, title = title)
        }
    }
}

@Composable
private fun CategoryAccentContainer(
    color: Color,
    isDashed: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val isDark = KuvioTheme.colors.isDark
    val containerModifier = if (isDashed) {
        val backgroundAlpha = if (isDark) DarkDashedBackgroundAlpha else LightDashedBackgroundAlpha
        val borderAlpha = if (isDark) DarkDashedBorderAlpha else LightDashedBorderAlpha
        Modifier
            .background(color.copy(alpha = backgroundAlpha))
            .dashedBorder(
                color = color.copy(alpha = borderAlpha),
                cornerRadius = AccentContainerCornerRadius,
                strokeWidth = DashedBorderWidth,
            )
    } else {
        val startAlpha = if (isDark) DarkGradientStartAlpha else LightGradientStartAlpha
        val endAlpha = if (isDark) DarkGradientEndAlpha else LightGradientEndAlpha
        Modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    color.copy(alpha = startAlpha),
                    color.copy(alpha = endAlpha),
                ),
            ),
        )
    }

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .defaultMinSize(minHeight = AccentContainerMinHeight)
            .fillMaxWidth()
            .clip(shape = AccentContainerShape)
            .then(containerModifier)
            .padding(all = AccentContainerPadding),
    ) {
        content()
    }
}

private fun Modifier.dashedBorder(
    color: Color,
    cornerRadius: Dp,
    strokeWidth: Dp,
): Modifier = drawWithCache {
    val strokePx = strokeWidth.toPx()
    val halfStroke = strokePx / 2f
    val insetRadius = (cornerRadius.toPx() - halfStroke).coerceAtLeast(minimumValue = 0f)
    val stroke = Stroke(
        width = strokePx,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(
                DashedBorderDashLength.toPx(),
                DashedBorderGapLength.toPx(),
            ),
        ),
    )
    onDrawWithContent {
        drawContent()
        drawRoundRect(
            color = color,
            topLeft = Offset(x = halfStroke, y = halfStroke),
            size = Size(width = size.width - strokePx, height = size.height - strokePx),
            cornerRadius = CornerRadius(x = insetRadius, y = insetRadius),
            style = stroke,
        )
    }
}

@Composable
private fun CategoryIcon(
    color: Color,
    icon: ImageVector,
) {
    val alpha = if (KuvioTheme.colors.isDark) DarkIconBackgroundAlpha else LightIconBackgroundAlpha
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(IconContainerSize)
            .clip(IconContainerShape)
            .background(color.copy(alpha = alpha)),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(IconSize),
        )
    }
}

@Composable
private fun CategoryTitle(
    color: Color,
    title: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(TitleSpacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = TitleTopPadding,
                start = TitleHorizontalPadding,
                end = TitleHorizontalPadding,
            ),
    ) {
        Box(
            modifier = Modifier
                .size(TitleDotSize)
                .clip(shape = CircleShape)
                .background(color),
        )
        Text(
            text = title,
            style = KuvioTheme.typography.groupHeader,
            color = KuvioTheme.colors.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewLightDark
@Composable
private fun KuvioCategoryCardPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    KuvioCategoryCard(
                        title = "Work",
                        color = KuvioColors.Category.Blue,
                        icon = KuvioIcons.Categories,
                        count = 4,
                        subtitle = "2 due today",
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                    KuvioCategoryCard(
                        title = "Personal",
                        color = KuvioColors.Category.Purple,
                        icon = KuvioIcons.Home,
                        count = 0,
                        subtitle = "All clear",
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    KuvioCategoryCard(
                        title = "Side Projects & Ideas",
                        color = KuvioColors.Category.Orange,
                        icon = KuvioIcons.Search,
                        count = 12,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                    KuvioCategoryCard(
                        title = "No Category",
                        color = KuvioColors.Category.NoCategory,
                        icon = KuvioIcons.Settings,
                        count = 2,
                        subtitle = "2 open",
                        isDashed = true,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
