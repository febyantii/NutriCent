package com.nutricent.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.nutricent.app.R

private object TypographyConfig {
    const val DEFAULT_SCALE = 1.0f
    const val DEFAULT_LETTER_SPACING = 0.0
}

val NutriCentFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Normal),
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Medium),
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.SemiBold),
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Bold),
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.ExtraBold)
)

private fun style(
    weight: FontWeight,
    size: Int,
    line: Int,
    spacing: Double = TypographyConfig.DEFAULT_LETTER_SPACING
) = TextStyle(
    fontFamily = NutriCentFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp
)

val NutriCentTypography = Typography(
    displaySmall = style(FontWeight.ExtraBold, 34, 42, -0.5),

    headlineLarge = style(FontWeight.ExtraBold, 30, 38, -0.3),
    headlineMedium = style(FontWeight.Bold, 24, 32, -0.2),
    headlineSmall = style(FontWeight.Bold, 21, 28),

    titleLarge = style(FontWeight.Bold, 19, 26),
    titleMedium = style(FontWeight.SemiBold, 17, 24, 0.1),
    titleSmall = style(FontWeight.SemiBold, 15, 22, 0.1),

    bodyLarge = style(FontWeight.Normal, 16, 24, 0.2),
    bodyMedium = style(FontWeight.Normal, 15, 22, 0.2),
    bodySmall = style(FontWeight.Normal, 13, 19, 0.25),

    labelLarge = style(FontWeight.SemiBold, 15, 20, 0.1),
    labelMedium = style(FontWeight.Medium, 13, 18, 0.3),
    labelSmall = style(FontWeight.Medium, 12, 16, 0.35)
)

private fun TextUnit.scaleBy(multiplier: Float): TextUnit {
    return if (this == TextUnit.Unspecified) {
        TextUnit.Unspecified
    } else {
        this * multiplier
    }
}

private fun TextStyle.scaleTypography(multiplier: Float): TextStyle {
    return copy(
        fontSize = fontSize.scaleBy(multiplier),
        lineHeight = lineHeight.scaleBy(multiplier)
    )
}

fun Typography.scaled(
    multiplier: Float = TypographyConfig.DEFAULT_SCALE
): Typography {
    if (multiplier == TypographyConfig.DEFAULT_SCALE) return this
    return copy(
        displayLarge = displayLarge.scaleTypography(multiplier),
        displayMedium = displayMedium.scaleTypography(multiplier),
        displaySmall = displaySmall.scaleTypography(multiplier),
        headlineLarge = headlineLarge.scaleTypography(multiplier),
        headlineMedium = headlineMedium.scaleTypography(multiplier),
        headlineSmall = headlineSmall.scaleTypography(multiplier),
        titleLarge = titleLarge.scaleTypography(multiplier),
        titleMedium = titleMedium.scaleTypography(multiplier),
        titleSmall = titleSmall.scaleTypography(multiplier),
        bodyLarge = bodyLarge.scaleTypography(multiplier),
        bodyMedium = bodyMedium.scaleTypography(multiplier),
        bodySmall = bodySmall.scaleTypography(multiplier),
        labelLarge = labelLarge.scaleTypography(multiplier),
        labelMedium = labelMedium.scaleTypography(multiplier),
        labelSmall = labelSmall.scaleTypography(multiplier)
    )
}