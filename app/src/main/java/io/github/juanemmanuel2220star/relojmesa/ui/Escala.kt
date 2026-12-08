package io.github.juanemmanuel2220star.relojmesa.ui

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/**
 * Convierte las medidas del diseño de referencia a medidas reales de la pantalla.
 *
 * Los diseños se hicieron en un marco de 540×960 (vertical) o 960×540 (horizontal).
 * En el S7 Edge la pantalla mide 360×640 dp, así que cada "unidad" del diseño
 * vale 360/540 ≈ 0.667 dp. Un texto de tamaño 300 en el diseño mide 200 dp aquí.
 *
 * Una clase en Kotlin es como un struct de C con funciones adentro.
 * `private val` = un campo de solo lectura que nadie de afuera ve.
 */
class Escala(
    private val dpPorUnidad: Float,
    private val densidad: Density,
) {
    /** Medida del diseño → dp (para tamaños, márgenes, separaciones). */
    fun dp(valor: Number): Dp = (valor.toFloat() * dpPorUnidad).dp

    /**
     * Medida del diseño → tamaño de letra.
     *
     * Pasamos primero a dp y luego a sp con `toSp()`, que descuenta el
     * "tamaño de fuente" de los ajustes del teléfono. Así el reloj mide siempre
     * lo mismo y no se sale de la pantalla si alguien tiene la letra grande.
     */
    fun sp(valor: Number): TextUnit = with(densidad) { dp(valor).toSp() }
}
