package com.escodro.designsystem.kuvio.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.escodro.resources.Inter_Bold
import com.escodro.resources.Inter_Medium
import com.escodro.resources.Inter_Regular
import com.escodro.resources.Inter_SemiBold
import com.escodro.resources.PlusJakartaSans_Bold
import com.escodro.resources.PlusJakartaSans_SemiBold
import com.escodro.resources.Res
import org.jetbrains.compose.resources.Font

@Immutable
@Suppress("LongParameterList")
data class KuvioTypography(
    val displayLarge: TextStyle,
    val headlineLarge: TextStyle,
    val headlineMedium: TextStyle,
    val headlineSmall: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle,
    val overline: TextStyle,
)

@Composable
private fun plusJakartaSansFamily(): FontFamily = FontFamily(
    Font(resource = Res.font.PlusJakartaSans_SemiBold, weight = FontWeight.SemiBold),
    Font(resource = Res.font.PlusJakartaSans_Bold, weight = FontWeight.Bold),
)

@Composable
private fun interFamily(): FontFamily = FontFamily(
    Font(resource = Res.font.Inter_Regular, weight = FontWeight.Normal),
    Font(resource = Res.font.Inter_Medium, weight = FontWeight.Medium),
    Font(resource = Res.font.Inter_SemiBold, weight = FontWeight.SemiBold),
    Font(resource = Res.font.Inter_Bold, weight = FontWeight.Bold),
)

@Suppress("LongMethod")
@Composable
fun kuvioTypography(): KuvioTypography {
    val displayFont = plusJakartaSansFamily()
    val uiFont = interFamily()
    return remember(key1 = displayFont, key2 = uiFont) {
        KuvioTypography(
            displayLarge = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 36.sp,
                letterSpacing = (-1.02).sp,
            ),
            headlineLarge = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.73).sp,
            ),
            headlineMedium = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.44).sp,
                fontFeatureSettings = "tnum",
            ),
            headlineSmall = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.4).sp,
            ),
            titleLarge = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.24).sp,
            ),
            titleMedium = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.14).sp,
            ),
            titleSmall = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = (-0.13).sp,
            ),
            bodyMedium = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
            ),
            bodySmall = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.sp,
            ),
            labelLarge = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.14).sp,
            ),
            labelMedium = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.sp,
                fontFeatureSettings = "tnum",
            ),
            labelSmall = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.sp,
                fontFeatureSettings = "tnum",
            ),
            overline = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.72.sp,
            ),
        )
    }
}

internal fun KuvioTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = displayLarge,
    displayMedium = displayLarge,
    displaySmall = headlineLarge,
    headlineLarge = headlineLarge,
    headlineMedium = headlineMedium,
    headlineSmall = headlineSmall,
    titleLarge = titleLarge,
    titleMedium = titleMedium,
    titleSmall = titleSmall,
    bodyLarge = bodyMedium,
    bodyMedium = bodyMedium,
    bodySmall = bodySmall,
    labelLarge = labelLarge,
    labelMedium = labelMedium,
    labelSmall = labelSmall,
)
