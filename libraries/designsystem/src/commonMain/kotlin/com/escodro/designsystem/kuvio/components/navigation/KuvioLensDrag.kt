package com.escodro.designsystem.kuvio.components.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal val KuvioLensSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioLowBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

@Suppress("LongParameterList")
internal suspend fun PointerInputScope.detectKuvioLensDrag(
    orientation: Orientation,
    itemCount: Int,
    stepPx: Float,
    lensIndex: Animatable<Float, AnimationVector1D>,
    scope: CoroutineScope,
    haptic: HapticFeedback,
    onDragStateChange: (Boolean) -> Unit,
    onSelectIndex: (Int) -> Unit,
    isRtl: Boolean = false,
) {
    val maxIndex = (itemCount - 1).toFloat()
    val direction = if (orientation == Orientation.Horizontal && isRtl) -1f else 1f
    var dragIndex = lensIndex.value
    var lastHoveredIndex = dragIndex.roundToInt()

    val onStart: () -> Unit = {
        onDragStateChange(true)
        dragIndex = lensIndex.value
        lastHoveredIndex = dragIndex.roundToInt()
    }
    val onEnd: () -> Unit = {
        onDragStateChange(false)
        val clampedIndex = dragIndex.roundToInt().coerceIn(
            minimumValue = 0,
            maximumValue = itemCount - 1,
        )
        onSelectIndex(clampedIndex)
    }
    val onCancel: () -> Unit = { onDragStateChange(false) }
    val onDrag: (PointerInputChange, Float) -> Unit = { change, dragAmount ->
        change.consume()
        dragIndex = (dragIndex + dragAmount * direction / stepPx)
            .coerceIn(minimumValue = 0f, maximumValue = maxIndex)
        val target = dragIndex
        scope.launch { lensIndex.snapTo(target) }
        val hoveredIndex = dragIndex.roundToInt()
        if (hoveredIndex != lastHoveredIndex) {
            lastHoveredIndex = hoveredIndex
            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
    }

    when (orientation) {
        Orientation.Horizontal -> detectHorizontalDragGestures(
            onDragStart = { onStart() },
            onDragEnd = onEnd,
            onDragCancel = onCancel,
            onHorizontalDrag = onDrag,
        )

        Orientation.Vertical -> detectVerticalDragGestures(
            onDragStart = { onStart() },
            onDragEnd = onEnd,
            onDragCancel = onCancel,
            onVerticalDrag = onDrag,
        )
    }
}
