package com.cgso.balaycadiznoneventsscheduler.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

fun scaledTypography(uiScale: UiScale = UiScale.SMALL): Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = uiScale.sp(28f),
        lineHeight = uiScale.sp(34f),
        letterSpacing = uiScale.sp(-0.3f)
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = uiScale.sp(25f),
        lineHeight = uiScale.sp(31f),
        letterSpacing = uiScale.sp(-0.25f)
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = uiScale.sp(22f),
        lineHeight = uiScale.sp(28f),
        letterSpacing = uiScale.sp(-0.2f)
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = uiScale.sp(19f),
        lineHeight = uiScale.sp(25f),
        letterSpacing = uiScale.sp(-0.1f)
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = uiScale.sp(15f),
        lineHeight = uiScale.sp(21f),
        letterSpacing = uiScale.sp(0f)
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = uiScale.sp(13f),
        lineHeight = uiScale.sp(18f),
        letterSpacing = uiScale.sp(0.1f)
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = uiScale.sp(15f),
        lineHeight = uiScale.sp(22f),
        letterSpacing = uiScale.sp(0.1f)
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = uiScale.sp(14f),
        lineHeight = uiScale.sp(20f),
        letterSpacing = uiScale.sp(0.1f)
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = uiScale.sp(12f),
        lineHeight = uiScale.sp(17f),
        letterSpacing = uiScale.sp(0.2f)
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = uiScale.sp(13f),
        lineHeight = uiScale.sp(18f),
        letterSpacing = uiScale.sp(0.1f)
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = uiScale.sp(11f),
        lineHeight = uiScale.sp(15f),
        letterSpacing = uiScale.sp(0.3f)
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = uiScale.sp(10f),
        lineHeight = uiScale.sp(14f),
        letterSpacing = uiScale.sp(0.4f)
    )
)

val Typography = scaledTypography(UiScale.SMALL)
