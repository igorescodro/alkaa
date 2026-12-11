package com.escodro.designsystem.kuvio.components.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Add
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val FabLightStart = Color(0xFF2986E0)
private val FabLightEnd = Color(0xFF005FB1)
private val FabDarkStart = Color(0xFF74B5FF)
private val FabDarkEnd = Color(0xFF2D80E0)

@Composable
fun KuvioFab(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = KuvioIcons.Add,
) {
    val isDark = KuvioTheme.colors.isDark
    val fabBrush = Brush.linearGradient(
        colors = if (isDark) listOf(FabDarkStart, FabDarkEnd) else listOf(FabLightStart, FabLightEnd),
        start = Offset.Zero,
        end = Offset(x = Float.POSITIVE_INFINITY, y = Float.POSITIVE_INFINITY),
    )
    val shadowColor = if (isDark) FabDarkEnd else FabLightEnd
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.50f),
            Color.Transparent,
        ),
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(64.dp)
            .drawWithCache {
                val glowCenter = Offset(x = size.width * 0.5f, y = size.height * 0.58f)
                val glowRadius = (size.width * 0.70f).coerceAtLeast(1f)
                val glowBrush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to shadowColor.copy(alpha = if (isDark) 0.50f else 0.40f),
                        0.6f to shadowColor.copy(alpha = if (isDark) 0.22f else 0.18f),
                        1.0f to Color.Transparent,
                    ),
                    center = glowCenter,
                    radius = glowRadius,
                )
                onDrawBehind {
                    drawCircle(
                        brush = glowBrush,
                        radius = glowRadius,
                        center = glowCenter,
                    )
                }
            }
            .clip(CircleShape)
            .background(fabBrush)
            .border(width = 1.dp, brush = borderBrush, shape = CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(32.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun KuvioFabPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            KuvioFab(
                onClick = {},
                contentDescription = "Add",
                modifier = Modifier.padding(24.dp),
            )
        }
    }
}
