package com.nutricent.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.nutricent.app.R

private object TypographyConfig {
    const val DEFAULT_SCALE = 1.0f
    const val DEFAULT_LETTER_SPACING = 0.0
}

/*
 * Plus Jakarta Sans yang dipakai NutriCent adalah VARIABLE FONT.
 * Karena itu setiap weight perlu diberi nilai axis 'wght' secara eksplisit.
 * Kalau tidak, semua deklarasi bisa terlihat seperti Regular sehingga
 * judul, subjudul, dan isi tampak sama-sama tipis.
 */
@OptIn(ExperimentalTextApi::class)
val NutriCentFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.ExtraLight,
        variationSettings = FontVariation.Settings(FontVariation.weight(200))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    )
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

/*
 * Hierarki tipografi:
 * - Headline: tegas untuk judul halaman dan section utama.
 * - Title: semi-bold untuk nama makanan, kartu, dan subjudul.
 * - Body: regular agar paragraf tetap nyaman dibaca.
 * - Label: medium/semi-bold untuk tombol, chip, dan metadata.
 */
val NutriCentTypography = Typography(
    displayLarge = style(FontWeight.ExtraBold, 40, 48, -0.8),
    displayMedium = style(FontWeight.ExtraBold, 36, 44, -0.6),
    displaySmall = style(FontWeight.ExtraBold, 32, 40, -0.5),

    headlineLarge = style(FontWeight.Bold, 28, 36, -0.4),
    headlineMedium = style(FontWeight.Bold, 24, 32, -0.2),
    headlineSmall = style(FontWeight.SemiBold, 21, 28, -0.1),

    titleLarge = style(FontWeight.Bold, 19, 26),
    titleMedium = style(FontWeight.SemiBold, 16, 24, 0.05),
    titleSmall = style(FontWeight.SemiBold, 14, 20, 0.1),

    bodyLarge = style(FontWeight.Normal, 16, 25, 0.1),
    bodyMedium = style(FontWeight.Normal, 14, 22, 0.15),
    bodySmall = style(FontWeight.Normal, 12, 18, 0.2),

    labelLarge = style(FontWeight.SemiBold, 14, 20, 0.05),
    labelMedium = style(FontWeight.Medium, 12, 18, 0.2),
    labelSmall = style(FontWeight.Medium, 11, 16, 0.25)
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
