package com.escodro.navigationapi.extension

import androidx.window.core.layout.WindowSizeClass
import com.escodro.designsystem.kuvio.layout.KuvioWindowSize

/**
 * Check if the [WindowSizeClass] has a compact width, meaning that the layout should be displayed
 * in a single pane.
 *
 * @return true if the [WindowSizeClass] is single pane, false otherwise.
 */
fun WindowSizeClass.isSinglePane(): Boolean =
    !isWidthAtLeastBreakpoint(widthDpBreakpoint = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

/**
 * Maps the [WindowSizeClass] to a [KuvioWindowSize] based on the screen width.
 *
 * @return the corresponding [KuvioWindowSize].
 */
fun WindowSizeClass.getKuvioWindowSize(): KuvioWindowSize = when {
    isWidthAtLeastBreakpoint(widthDpBreakpoint = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> {
        KuvioWindowSize.Expanded
    }

    isWidthAtLeastBreakpoint(widthDpBreakpoint = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> {
        KuvioWindowSize.Medium
    }

    else -> {
        KuvioWindowSize.Compact
    }
}
