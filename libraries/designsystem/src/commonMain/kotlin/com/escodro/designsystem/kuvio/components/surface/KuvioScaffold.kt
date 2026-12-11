package com.escodro.designsystem.kuvio.components.surface

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.escodro.designsystem.kuvio.modifier.KuvioCanvasDark
import com.escodro.designsystem.kuvio.modifier.KuvioCanvasLight
import com.escodro.designsystem.theme.AlkaaThemePreview

private val BottomScrimHeight = 112.dp

@Suppress("LongParameterList")
@Composable
fun KuvioScaffold(
    modifier: Modifier = Modifier,
    canvasStyle: KuvioCanvasStyle = KuvioCanvasStyle.Ambient,
    showBottomScrim: Boolean = false,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable (PaddingValues) -> Unit,
) {
    KuvioCanvasSurface(
        modifier = modifier,
        style = canvasStyle,
        isDarkTheme = isDarkTheme,
        contentColor = contentColor,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = Color.Transparent,
            contentColor = contentColor,
            contentWindowInsets = contentWindowInsets,
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize()) {
                content(paddingValues)
                if (showBottomScrim) {
                    BottomScrollScrim(
                        baseColor = if (isDarkTheme) KuvioCanvasDark else KuvioCanvasLight,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomScrollScrim(
    baseColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(BottomScrimHeight)
            .drawWithCache {
                val scrimBrush = Brush.verticalGradient(
                    0.0f to baseColor.copy(alpha = 0f),
                    0.45f to baseColor.copy(alpha = 0.58f),
                    1.0f to baseColor.copy(alpha = 0.94f),
                )
                onDrawBehind {
                    drawRect(brush = scrimBrush)
                }
            },
    )
}

@PreviewLightDark
@Composable
@Suppress("ComposableNestingDepth")
private fun KuvioScaffoldAmbientPreview() {
    AlkaaThemePreview(isDarkTheme = isSystemInDarkTheme()) {
        KuvioScaffold(
            modifier = Modifier.size(width = 400.dp, height = 800.dp),
            canvasStyle = KuvioCanvasStyle.Ambient,
            showBottomScrim = true,
            floatingActionButton = {
                FloatingActionButton(onClick = {}) {
                    Text(text = "+")
                }
            },
        ) { paddingValues ->
            LazyColumn(
                contentPadding = paddingValues,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
            ) {
                items(count = 14) { index ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            Text(text = "Task item ${index + 1}")
                        }
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun KuvioScaffoldTintedPreview() {
    AlkaaThemePreview(isDarkTheme = isSystemInDarkTheme()) {
        KuvioScaffold(
            modifier = Modifier.size(width = 400.dp, height = 800.dp),
            canvasStyle = KuvioCanvasStyle.Tinted(tint = Color(0xFF7E57C2)),
            showBottomScrim = true,
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp),
            ) {
                Text(text = "Category screen")
            }
        }
    }
}
