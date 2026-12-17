package com.escodro.designsystem.kuvio.components.checkbox

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Check
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.modifier.dashedBorder
import com.escodro.designsystem.kuvio.theme.KuvioColors
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val CheckboxVisualSize = 24.dp
private val CheckboxBorderWidth = 2.dp
private val CheckboxDashCornerRadius = 36.dp
private val CheckboxDashLength = 3.dp
private val CheckboxCheckPadding = 4.dp
private const val CheckedBackgroundAlpha = 1f
private const val UncheckedBackgroundAlpha = 0.08f
private const val EnterAnimationDurationMillis = 200
private const val ExitAnimationDurationMillis = 150
private const val CheckInitialScale = 0.6f
private const val CheckboxBouncePeakScale = 1.18f
private const val CheckboxBounceExpandMillis = 90

private val CheckEnterTransition = scaleIn(
    initialScale = CheckInitialScale,
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow,
    ),
) + fadeIn(animationSpec = tween(durationMillis = EnterAnimationDurationMillis))

private val CheckExitTransition = scaleOut(
    targetScale = CheckInitialScale,
    animationSpec = tween(durationMillis = ExitAnimationDurationMillis),
) + fadeOut(animationSpec = tween(durationMillis = ExitAnimationDurationMillis))

@Composable
fun KuvioCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
    isDashed: Boolean = false,
) {
    val backgroundColor by animateColorAsState(
        targetValue = color.copy(
            alpha = if (checked) CheckedBackgroundAlpha else UncheckedBackgroundAlpha,
        ),
        animationSpec = tween(durationMillis = EnterAnimationDurationMillis),
    )
    val borderAlpha by animateFloatAsState(
        targetValue = if (checked) 0f else 1f,
        animationSpec = tween(durationMillis = EnterAnimationDurationMillis),
    )
    val circleScale = rememberCheckboxBounceScale(checked = checked)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            ),
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = circleScale
                    scaleY = circleScale
                }
                .defaultMinSize(minWidth = CheckboxVisualSize, minHeight = CheckboxVisualSize)
                .clip(CircleShape)
                .background(color = backgroundColor)
                .checkboxBorder(color = color, alpha = borderAlpha, isDashed = isDashed),
        ) {
            AnimatedVisibility(
                visible = checked,
                enter = CheckEnterTransition,
                exit = CheckExitTransition,
                modifier = Modifier
                    .matchParentSize()
                    .padding(CheckboxCheckPadding),
            ) {
                Icon(
                    imageVector = KuvioIcons.Check,
                    contentDescription = null,
                    tint = KuvioTheme.colors.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun rememberCheckboxBounceScale(checked: Boolean): Float {
    val scale = remember { Animatable(initialValue = 1f) }
    var isFirstComposition by remember { mutableStateOf(true) }
    LaunchedEffect(checked) {
        if (isFirstComposition) {
            isFirstComposition = false
        } else if (checked) {
            scale.animateTo(
                targetValue = CheckboxBouncePeakScale,
                animationSpec = tween(durationMillis = CheckboxBounceExpandMillis),
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        } else {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = ExitAnimationDurationMillis),
            )
        }
    }
    return scale.value
}

private fun Modifier.checkboxBorder(
    color: Color,
    alpha: Float,
    isDashed: Boolean,
): Modifier = when {
    alpha <= 0f -> this

    isDashed -> dashedBorder(
        color = color.copy(alpha = alpha),
        cornerRadius = CheckboxDashCornerRadius,
        strokeWidth = CheckboxBorderWidth,
        dashLength = CheckboxDashLength,
    )

    else -> border(
        width = CheckboxBorderWidth,
        color = color.copy(alpha = alpha),
        shape = CircleShape,
    )
}

@PreviewLightDark
@Composable
private fun KuvioCheckboxPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(24.dp),
            ) {
                PreviewCheckboxItem(initialChecked = false, color = KuvioColors.Category.Blue)
                PreviewCheckboxItem(initialChecked = true, color = KuvioColors.Category.Blue)
                PreviewCheckboxItem(initialChecked = false, color = KuvioColors.Category.Purple)
                PreviewCheckboxItem(initialChecked = true, color = KuvioColors.Category.Teal)
                PreviewCheckboxItem(
                    initialChecked = false,
                    color = KuvioColors.Category.NoCategory,
                    isDashed = true,
                )
                PreviewCheckboxItem(
                    initialChecked = true,
                    color = KuvioColors.Category.NoCategory,
                    isDashed = true,
                )
            }
        }
    }
}

@Composable
private fun PreviewCheckboxItem(
    initialChecked: Boolean,
    color: Color,
    isDashed: Boolean = false,
) {
    var isChecked by remember { mutableStateOf(initialChecked) }
    KuvioCheckbox(
        checked = isChecked,
        onCheckedChange = { isChecked = it },
        color = color,
        isDashed = isDashed,
    )
}
