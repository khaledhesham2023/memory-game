package com.khaledamin.memorygame.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.khaledamin.memorygame.R

// Set of Material typography styles to start with

private val Fredoka = FontFamily(Font(R.font.fredoka))
private val Base = Typography()
private fun TextStyle.fredoka() = copy(fontFamily = Fredoka)

val Typography = Typography(
    displayLarge = Base.displayLarge.fredoka(),
    displayMedium = Base.displayMedium.fredoka(),
    displaySmall = Base.displaySmall.fredoka(),
    headlineLarge = Base.headlineLarge.fredoka(),
    headlineMedium = Base.headlineMedium.fredoka(),
    headlineSmall = Base.headlineSmall.fredoka(),
    titleLarge = Base.titleLarge.fredoka(),
    titleMedium = Base.titleMedium.fredoka(),
    titleSmall = Base.titleSmall.fredoka(),
    bodyLarge = Base.bodyLarge.fredoka(),
    bodyMedium = Base.bodyMedium.fredoka(),
    bodySmall = Base.bodySmall.fredoka(),
    labelLarge = Base.labelLarge.fredoka(),
    labelMedium = Base.labelMedium.fredoka(),
    labelSmall = Base.labelSmall.fredoka()
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)