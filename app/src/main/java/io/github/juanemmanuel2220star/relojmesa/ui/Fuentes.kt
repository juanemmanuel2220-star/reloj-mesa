package io.github.juanemmanuel2220star.relojmesa.ui

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.github.juanemmanuel2220star.relojmesa.R

// Una FontFamily agrupa los archivos de una misma fuente por peso.
// Cuando un texto pide FontWeight.Light, Compose elige outfit_light.ttf, etc.
// R.font.xxx es el "número" que Android le asigna a cada archivo de res/font
// (algo así como un #define generado automáticamente).

/** Outfit: la fuente principal (pesos 200, 300 y 400). */
val Outfit = FontFamily(
    Font(R.font.outfit_extralight, FontWeight.ExtraLight), // 200
    Font(R.font.outfit_light, FontWeight.Light),           // 300
    Font(R.font.outfit_regular, FontWeight.Normal),        // 400
)

/** Share Tech Mono: letras de ancho fijo, para el estilo de siete segmentos. */
val ShareTechMono = FontFamily(Font(R.font.share_tech_mono))

/** Oswald 600: números altos y gruesos, para las tarjetas que voltean. */
val Oswald = FontFamily(Font(R.font.oswald_semibold, FontWeight.SemiBold))
