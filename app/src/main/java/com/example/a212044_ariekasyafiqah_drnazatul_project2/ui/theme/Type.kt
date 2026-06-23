package com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.R

val NunitoFamily = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold)
)

val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Bold),
    displayMedium = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Bold),
    displaySmall = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Bold),
    headlineLarge = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Normal),
    labelSmall = TextStyle(fontFamily = NunitoFamily, fontWeight = FontWeight.Normal),
)