package com.escodro.designsystem.kuvio.components.topbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.button.KuvioPillButton
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Check
import com.escodro.designsystem.kuvio.icons.ChevronLeft
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val TopBarContentSpacing = 12.dp

@Composable
fun KuvioTopBar(
    navigationLabel: String,
    onNavigationClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TopBarContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            KuvioPillButton(
                text = navigationLabel,
                startIcon = KuvioIcons.ChevronLeft,
                onClick = onNavigationClick,
            )
        }
        trailingContent?.let { content ->
            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioTopBarPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                KuvioTopBar(
                    navigationLabel = "Home",
                    onNavigationClick = {},
                    trailingContent = {
                        KuvioPillButton(
                            text = "Edit",
                            onClick = {},
                        )
                    },
                )
                KuvioTopBar(
                    navigationLabel = "Personal",
                    onNavigationClick = {},
                    trailingContent = {
                        KuvioPillButton(
                            text = "Mark done",
                            startIcon = KuvioIcons.Check,
                            contentColor = KuvioTheme.colors.primary,
                            onClick = {},
                        )
                    },
                )
                KuvioTopBar(
                    navigationLabel = "Categories",
                    onNavigationClick = {},
                )
            }
        }
    }
}
