package com.klaudjoshkurta.qlabs.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.qlabs.core.designsystem.R

/** Flared sans for titles and menu items. Ships in one weight. */
val HeadlineFontFamily = FontFamily(Font(R.font.arya_regular, FontWeight.Normal))

/** Squared sans for everything else. */
val InterfaceFontFamily = FontFamily(
    Font(R.font.rajdhani_medium, FontWeight.Medium),
    Font(R.font.rajdhani_semibold, FontWeight.SemiBold)
)

private fun headline(size: Int, line: Int) = TextStyle(
    fontFamily = HeadlineFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = line.sp
)

private fun ui(size: Int, line: Int, weight: FontWeight = FontWeight.Medium, tracking: Float = 0f) = TextStyle(
    fontFamily = InterfaceFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp
)

val FieldTypography = Typography(
    displayLarge = ui(64, 68),
    displayMedium = ui(52, 56),
    displaySmall = ui(40, 44),
    headlineLarge = headline(34, 40),
    headlineMedium = headline(28, 34),
    headlineSmall = headline(24, 30),
    titleLarge = headline(22, 28),
    titleMedium = ui(19, 24, FontWeight.SemiBold),
    titleSmall = ui(17, 22, FontWeight.SemiBold),
    bodyLarge = ui(19, 27),
    bodyMedium = ui(17, 23),
    bodySmall = ui(15, 20),
    labelLarge = ui(17, 22, FontWeight.SemiBold, 0.5f),
    labelMedium = ui(14, 18, FontWeight.SemiBold, 1.2f),
    labelSmall = ui(12, 16, FontWeight.SemiBold, 1.6f)
)
