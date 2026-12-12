package io.github.juanemmanuel2220star.relojmesa.reloj

import kotlin.math.roundToInt

/**
 * El estado de la batería, listo para mostrar.
 * - porcentaje: de 0 a 100.
 * - conectado: el cable está conectado (cargando o ya llena). Sirve para saber
 *   que el cable sí hace contacto, que en un reloj de mesa es lo que importa.
 */
data class EstadoBateria(val porcentaje: Int, val conectado: Boolean)

/**
 * Convierte los números que manda Android en un EstadoBateria.
 *
 * Android da el nivel como "nivel de escala" (por ejemplo 85 de 100; en algunos
 * teléfonos la escala no es 100). Si algún dato no llegó (-1), regresa null.
 * `enchufe` es 0 si no está conectado; otro número indica el tipo (USB, cargador, inalámbrico).
 */
fun estadoBateria(nivel: Int, escala: Int, enchufe: Int): EstadoBateria? {
    if (nivel < 0 || escala <= 0) return null
    val porcentaje = (nivel * 100f / escala).roundToInt().coerceIn(0, 100)
    return EstadoBateria(porcentaje, conectado = enchufe != 0)
}

/**
 * "85 %": con espacio antes del signo, como se escribe en español.
 *   es un espacio que no se parte: el "%" nunca queda solo en otro renglón.
 */
fun textoBateria(estado: EstadoBateria): String = "${estado.porcentaje} %"
