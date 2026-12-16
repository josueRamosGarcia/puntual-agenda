package com.puntual.agenda.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun style(size: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * 1.35).sp,
)

// Tipografía grande: ningún texto baja de 18 sp y los títulos parten de 24 sp.
val PuntualTypography = Typography(
    displayLarge = style(48),
    displayMedium = style(40),
    displaySmall = style(34, FontWeight.Bold),
    headlineLarge = style(32, FontWeight.Bold),
    headlineMedium = style(28, FontWeight.Bold),
    headlineSmall = style(26, FontWeight.SemiBold),
    titleLarge = style(24, FontWeight.SemiBold),
    titleMedium = style(24, FontWeight.SemiBold),
    titleSmall = style(24, FontWeight.Medium),
    bodyLarge = style(20),
    bodyMedium = style(18),
    bodySmall = style(18),
    labelLarge = style(20, FontWeight.Medium),
    labelMedium = style(18, FontWeight.Medium),
    labelSmall = style(18, FontWeight.Medium),
)
