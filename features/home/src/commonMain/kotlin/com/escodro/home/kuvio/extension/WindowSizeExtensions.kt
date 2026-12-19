package com.escodro.home.kuvio.extension

import androidx.window.core.layout.WindowSizeClass
import com.escodro.designsystem.kuvio.components.navigation.KuvioNavigationLayout

/**
 * Maps the [WindowSizeClass] to a [KuvioNavigationLayout], based on the screen size.
 */
internal fun WindowSizeClass.getKuvioLayout(): KuvioNavigationLayout = when {
    isWidthAtLeastBreakpoint(widthDpBreakpoint = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> {
        KuvioNavigationLayout.Sidebar
    }

    isWidthAtLeastBreakpoint(widthDpBreakpoint = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> {
        KuvioNavigationLayout.Rail
    }

    else -> {
        KuvioNavigationLayout.BottomBar
    }
}
