package com.escodro.designsystem.kuvio.components.surface

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
sealed interface KuvioCanvasStyle {

    data object Plain : KuvioCanvasStyle

    data object Ambient : KuvioCanvasStyle

    data class Tinted(
        val tint: Color,
        val intensity: TintIntensity = TintIntensity.Strong,
    ) : KuvioCanvasStyle

    enum class TintIntensity {
        Strong,
        Subtle,
        ;

        internal fun alpha(isDarkTheme: Boolean): Float = when (this) {
            Strong -> if (isDarkTheme) 0.25f else 0.19f
            Subtle -> if (isDarkTheme) 0.22f else 0.16f
        }
    }
}
