package com.escodro.designsystem.kuvio.components.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val CardDefaultShape = RoundedCornerShape(20.dp)
private val CardBorderWidth = 1.dp

@Composable
fun KuvioCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaultShape,
    border: BorderStroke = borderStroke(),
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = shape,
        colors = cardColors(),
        border = border,
    ) {
        content()
    }
}

@Composable
fun KuvioCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaultShape,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = shape,
        colors = cardColors(),
        border = borderStroke(),
    ) {
        content()
    }
}

@Composable
private fun cardColors(): CardColors = CardDefaults.cardColors(
    containerColor = KuvioTheme.colors.surface,
    contentColor = KuvioTheme.colors.onSurface,
)

@ReadOnlyComposable
@Composable
private fun borderStroke(): BorderStroke =
    BorderStroke(
        width = CardBorderWidth,
        color = KuvioTheme.colors.outline,
    )

@PreviewLightDark
@Composable
private fun KuvioCardPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                KuvioCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "Static Card",
                            style = KuvioTheme.typography.titleMedium,
                            color = KuvioTheme.colors.onSurface,
                        )
                        Text(
                            text = "Default 20dp surface container over the ambient canvas",
                            style = KuvioTheme.typography.bodyMedium,
                            color = KuvioTheme.colors.onSurfaceVariant,
                        )
                    }
                }
                KuvioCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    onClick = {},
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "Clickable Card",
                            style = KuvioTheme.typography.titleMedium,
                            color = KuvioTheme.colors.onSurface,
                        )
                        Text(
                            text = "Interactive 24dp card with clipped ripple",
                            style = KuvioTheme.typography.bodyMedium,
                            color = KuvioTheme.colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
