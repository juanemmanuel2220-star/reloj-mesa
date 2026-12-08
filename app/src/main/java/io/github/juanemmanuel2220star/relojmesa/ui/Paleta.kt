package io.github.juanemmanuel2220star.relojmesa.ui

import androidx.compose.ui.graphics.Color

/**
 * Un color de la paleta.
 *
 * `data class` = una clase solo para guardar datos (como un struct de C).
 * Kotlin le agrega solo: comparar con ==, copiar con .copy() e imprimirla bonito.
 *
 * - id: nombre interno que se guarda en los ajustes. No cambia aunque cambie el orden.
 * - nombre: lo que ve el usuario.
 */
data class ColorPaleta(val id: String, val nombre: String, val color: Color)

/** Los diez colores del reloj (se usan en todos los estilos menos el modo noche). */
val PALETA: List<ColorPaleta> = listOf(
    ColorPaleta("blanco", "Blanco", Color(0xFFF4F4F4)),
    ColorPaleta("ambar", "Ámbar", Color(0xFFFFB547)),
    ColorPaleta("naranja", "Naranja", Color(0xFFFF8A3D)),
    ColorPaleta("rojo", "Rojo", Color(0xFFFF5A5A)),
    ColorPaleta("rosa", "Rosa", Color(0xFFFF7EB6)),
    ColorPaleta("morado", "Morado", Color(0xFFB48CFF)),
    ColorPaleta("azul", "Azul", Color(0xFF4DA3FF)),
    ColorPaleta("cian", "Cian", Color(0xFF3FD9E0)),
    ColorPaleta("verde", "Verde", Color(0xFF5EE6A8)),
    ColorPaleta("lima", "Lima", Color(0xFFC6F25E)),
)

/** El color por defecto: ámbar. */
const val COLOR_POR_DEFECTO = "ambar"

/**
 * Busca un color por su id. Si no existe (por ejemplo, un ajuste viejo o dañado),
 * regresa el ámbar en vez de fallar.
 * `?:` (el "operador Elvis") significa: "si lo de la izquierda es nulo, usa lo de la derecha".
 */
fun colorPorId(id: String): ColorPaleta =
    PALETA.firstOrNull { it.id == id } ?: PALETA.first { it.id == COLOR_POR_DEFECTO }
