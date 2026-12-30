package com.escodro.designsystem.kuvio.components.card

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Bookmark
import com.escodro.designsystem.kuvio.icons.Categories
import com.escodro.designsystem.kuvio.icons.Home
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val CardShape = RoundedCornerShape(24.dp)
private val CardPadding = 16.dp
private val CardContentSpacing = 12.dp
private val HeaderSpacing = 16.dp
private val InfoSpacing = 6.dp
private val IconContainerSize = 48.dp
private val IconContainerShape = RoundedCornerShape(12.dp)
private val IconSize = 24.dp
private val ProgressHeight = 6.dp
private const val DarkIconBackgroundAlpha = 0.20f
private const val LightIconBackgroundAlpha = 0.25f
private val InitialProgressDelay = 600.milliseconds

@Suppress("LongParameterList")
@Composable
fun KuvioCategoryHeroCard(
    title: String,
    color: Color,
    icon: ImageVector,
    progress: Float,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    var updatedProgress by remember { mutableFloatStateOf(0f) }
    var isFirstExecution by remember { mutableStateOf(true) }

    LaunchedEffect(progress) {
        if (isFirstExecution) {
            delay(InitialProgressDelay)
            isFirstExecution = false
        }
        updatedProgress = progress.coerceIn(0f..1f)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = updatedProgress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "category_progress",
    )

    KuvioCard(
        shape = CardShape,
        modifier = modifier,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(CardContentSpacing),
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.padding(CardPadding),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HeaderSpacing),
            ) {
                CategoryIcon(
                    color = color,
                    icon = icon,
                )
                CategoryInfo(
                    title = title,
                    subtitle = subtitle,
                )
            }
            LinearProgressIndicator(
                color = color,
                progress = { animatedProgress },
                trackColor = KuvioTheme.colors.outlineVariant,
                gapSize = 0.dp,
                drawStopIndicator = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ProgressHeight),
            )
        }
    }
}

@Composable
private fun CategoryInfo(title: String, subtitle: String?) {
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(InfoSpacing),
    ) {
        Text(
            text = title,
            style = KuvioTheme.typography.headlineSmall,
            color = KuvioTheme.colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        subtitle?.let { text ->
            Text(
                text = text,
                style = KuvioTheme.typography.bodySmall,
                color = KuvioTheme.colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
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

@PreviewLightDark
@Composable
private fun KuvioCategoryHeroCardPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                KuvioCategoryHeroCard(
                    title = "Personal",
                    subtitle = "2 open · 3 completed (60%)",
                    color = KuvioColors.Category.Purple,
                    icon = KuvioIcons.Bookmark,
                    progress = 0.6f,
                    modifier = Modifier.fillMaxWidth(),
                )
                KuvioCategoryHeroCard(
                    title = "Work",
                    subtitle = "0 open · 4 completed (100%)",
                    color = KuvioColors.Category.Blue,
                    icon = KuvioIcons.Categories,
                    progress = 1f,
                    modifier = Modifier.fillMaxWidth(),
                )
                KuvioCategoryHeroCard(
                    title = "Side Projects",
                    subtitle = null,
                    color = KuvioColors.Category.Orange,
                    icon = KuvioIcons.Home,
                    progress = 0f,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
