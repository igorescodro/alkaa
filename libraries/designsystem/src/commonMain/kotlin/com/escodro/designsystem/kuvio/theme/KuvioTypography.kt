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
    val displayHero: TextStyle,
    val screenTitle: TextStyle,
    val metricLarge: TextStyle,
    val sectionTitle: TextStyle,
    val sheetTitle: TextStyle,
    val cardTitle: TextStyle,
    val body: TextStyle,
    val groupHeader: TextStyle,
    val buttonText: TextStyle,
    val label: TextStyle,
    val eyebrow: TextStyle,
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
            displayHero = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 36.sp,
                letterSpacing = (-1.02).sp,
            ),
            screenTitle = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.73).sp,
            ),
            metricLarge = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.44).sp,
                fontFeatureSettings = "tnum",
            ),
            sectionTitle = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.4).sp,
            ),
            sheetTitle = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.24).sp,
            ),
            cardTitle = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.15).sp,
            ),
            body = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
            ),
            groupHeader = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                letterSpacing = (-0.14).sp,
            ),
            buttonText = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.1).sp,
            ),
            label = TextStyle(
                fontFamily = uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.sp,
                fontFeatureSettings = "tnum",
            ),
            eyebrow = TextStyle(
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
    displayLarge = displayHero,
    displayMedium = displayHero,
    displaySmall = screenTitle,
    headlineLarge = screenTitle,
    headlineMedium = sectionTitle,
    headlineSmall = sectionTitle,
    titleLarge = sectionTitle,
    titleMedium = sheetTitle,
    titleSmall = cardTitle,
    bodyLarge = body,
    bodyMedium = body,
    bodySmall = label.copy(fontWeight = FontWeight.Normal),
    labelLarge = buttonText,
    labelMedium = label,
    labelSmall = eyebrow,
)
