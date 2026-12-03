package dev.oscarsoria.ensayo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.oscarsoria.ensayo.R

val Outfit = FontFamily(
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold)
)

// Partimos de los tamaños de Material y solo cambiamos la fuente de los títulos
private val base = Typography()

val Typography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold),
    displayMedium = base.displayMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold),
    displaySmall = base.displaySmall.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold),
    headlineLarge = base.headlineLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.copy(
        fontFamily = Outfit,
        fontWeight = FontWeight.SemiBold
    ),
    headlineSmall = base.headlineSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
    titleSmall = base.titleSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
    labelLarge = base.labelLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium)
)
