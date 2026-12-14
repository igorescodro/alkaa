package com.escodro.designsystem.kuvio.components.topbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.components.surface.KuvioCanvasSurface
import com.escodro.designsystem.kuvio.icons.Home
import com.escodro.designsystem.kuvio.icons.KuvioIcons
import com.escodro.designsystem.kuvio.theme.KuvioTheme
import com.escodro.designsystem.kuvio.theme.KuvioThemePreview

private val HeaderContentSpacing = 12.dp
private val HeaderTextSpacing = 2.dp

@Composable
fun KuvioScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(HeaderContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(HeaderTextSpacing),
        ) {
            eyebrow?.let { text ->
                Text(
                    text = text,
                    style = KuvioTheme.typography.eyebrow,
                    color = KuvioTheme.colors.inkTertiary,
                )
            }
            Text(
                text = title,
                style = KuvioTheme.typography.screenTitle,
                color = KuvioTheme.colors.inkPrimary,
            )
            subtitle?.let { text ->
                Text(
                    text = text,
                    style = KuvioTheme.typography.label,
                    color = KuvioTheme.colors.inkSecondary,
                    fontWeight = FontWeight.Normal,
                )
            }
        }
        trailingContent?.let { content ->
            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioScreenHeaderPreview() {
    KuvioThemePreview {
        KuvioCanvasSurface {
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                KuvioScreenHeader(
                    title = "Welcome back",
                    eyebrow = "THU, DEC 10",
                    subtitle = "4 open · 2 due today",
                    trailingContent = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(KuvioTheme.colors.accentBackground),
                        ) {
                            Icon(
                                imageVector = KuvioIcons.Home,
                                contentDescription = null,
                                tint = KuvioTheme.colors.accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                )
                KuvioScreenHeader(
                    title = "Work",
                    eyebrow = "CATEGORIES",
                    subtitle = "2 due today",
                )
                KuvioScreenHeader(
                    title = "Settings",
                )
            }
        }
    }
}
