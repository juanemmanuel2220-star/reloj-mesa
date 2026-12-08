package io.github.juanemmanuel2220star.relojmesa.estilos

/*
 * Un dígito de siete segmentos se nombra así (dibujo en un dígito de 140×280):
 *
 *        aaaa
 *       f    b
 *       f    b
 *        gggg
 *       e    c
 *       e    c
 *        dddd
 *
 * Este archivo es Kotlin "puro": no usa nada de Android ni de Compose.
 * Así se puede probar con pruebas unitarias normales (fase 10).
 */

/** Los siete segmentos en orden. La posición en esta lista es su índice (a = 0 ... g = 6). */
const val SEGMENTOS = "abcdefg"

/**
 * Rectángulo de un segmento, en unidades del dígito de 140×280.
 * (x, y) es la esquina superior izquierda; ancho y alto, su tamaño.
 */
data class RectSegmento(val x: Float, val y: Float, val ancho: Float, val alto: Float)

/** Geometría de cada segmento (grosor 20). Mismo orden que SEGMENTOS: a, b, c, d, e, f, g. */
val GEOMETRIA: List<RectSegmento> = listOf(
    RectSegmento(20f, 0f, 100f, 20f),    // a: arriba
    RectSegmento(120f, 20f, 20f, 110f),  // b: arriba a la derecha
    RectSegmento(120f, 150f, 20f, 110f), // c: abajo a la derecha
    RectSegmento(20f, 260f, 100f, 20f),  // d: abajo
    RectSegmento(0f, 150f, 20f, 110f),   // e: abajo a la izquierda
    RectSegmento(0f, 20f, 20f, 110f),    // f: arriba a la izquierda
    RectSegmento(20f, 130f, 100f, 20f),  // g: en medio
)

const val ANCHO_DIGITO = 140f
const val ALTO_DIGITO = 280f
const val RADIO_ESQUINA = 10f

/**
 * Qué segmentos se encienden para cada carácter.
 * Un espacio ' ' apaga todos (se usa para el "7" de las 7:05 en formato de 12 h,
 * que en un display real se ve como " 7").
 * `mapOf('0' to "abcdef", ...)` crea un diccionario: clave → valor.
 */
val TABLA_DIGITOS: Map<Char, String> = mapOf(
    '0' to "abcdef",
    '1' to "bc",
    '2' to "abged",
    '3' to "abgcd",
    '4' to "fgbc",
    '5' to "afgcd",
    '6' to "afgedc",
    '7' to "abc",
    '8' to "abcdefg",
    '9' to "abcdfg",
    ' ' to "",
)

/**
 * Para un carácter, una lista de 7 verdadero/falso: ¿está encendido a, b, c...?
 * Ejemplo: '1' → [false, true, true, false, false, false, false].
 * Un carácter desconocido se muestra apagado.
 */
fun segmentosEncendidos(c: Char): List<Boolean> {
    val letras = TABLA_DIGITOS[c] ?: ""
    return SEGMENTOS.map { segmento -> segmento in letras }
}
