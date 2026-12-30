package com.khaledamin.memorygame.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.khaledamin.memorygame.R

@OptIn(ExperimentalTextApi::class)
val NunitoButtonFamily = FontFamily(
    Font(
        resId = R.font.nunito,
        weight = FontWeight.ExtraBold,
        style = FontStyle.Italic,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800)
        )
    )
)

@OptIn(ExperimentalTextApi::class)
val GameDisplayFont = FontFamily(
    Font(
        resId = R.font.nunito,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(900)
        )
    )
)