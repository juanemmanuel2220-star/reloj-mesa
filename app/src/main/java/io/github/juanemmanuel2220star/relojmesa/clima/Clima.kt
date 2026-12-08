package io.github.juanemmanuel2220star.relojmesa.clima

import kotlin.math.roundToInt

/** El último dato del clima que se obtuvo de Open-Meteo. */
data class Clima(
    val temperatura: Double,   // °C
    val codigo: Int,           // código WMO
    val esDeDia: Boolean,
    val obtenidoMs: Long,      // cuándo se descargó (milisegundos desde 1970)
)

/** El clima ya listo para mostrar en pantalla. */
data class InfoClima(
    val temperatura: String,   // "14°" o "--°"
    val descripcion: String,   // "Despejado" o ""
    val icono: TipoIcono?,     // null = sin ícono (no hay datos)
)

/** Lo que se muestra cuando todavía no hay ningún dato guardado (sin internet desde el inicio). */
val SIN_CLIMA = InfoClima(temperatura = "--°", descripcion = "", icono = null)

/**
 * Convierte el dato guardado en texto para la pantalla.
 * `clima?.let { ... } ?: SIN_CLIMA`: si clima no es nulo, ejecuta el bloque con él;
 * si es nulo, usa SIN_CLIMA.
 */
fun infoClima(clima: Clima?): InfoClima = clima?.let {
    InfoClima(
        // roundToInt redondea: 13.6 → 14. (-0.4 → 0, así no sale "-0°").
        temperatura = "${it.temperatura.roundToInt()}°",
        descripcion = descripcionClima(it.codigo),
        icono = iconoClima(it.codigo, it.esDeDia),
    )
} ?: SIN_CLIMA
