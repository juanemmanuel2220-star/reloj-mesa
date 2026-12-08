package io.github.juanemmanuel2220star.relojmesa.reloj

import io.github.juanemmanuel2220star.relojmesa.ajustes.EstiloReloj

/*
 * Cambio automático de estilo cada cierto tiempo.
 * Kotlin "puro" (nada de pantallas): se prueba con pruebas unitarias en la fase 10.
 */

/** Los estilos que entran en el cambio automático, en este orden. El Modo noche queda fuera. */
val ESTILOS_ROTACION: List<EstiloReloj> = listOf(
    EstiloReloj.MINIMALISTA,
    EstiloReloj.SEGMENTOS,
    EstiloReloj.TARJETAS,
)

/** El intervalo más largo que se puede elegir, en minutos. 0 = apagado. */
const val ROTACION_MAX_MIN = 120

/**
 * ¿Toca cambiar de estilo en este minuto?
 *
 * Cambia en las horas "redondas" del intervalo, contadas desde la medianoche:
 * con 10 min, a las 10:00, 10:10, 10:20... Así es predecible.
 *
 * - `minutoAnterior`: el minuto del día que se revisó la vez pasada (null = es la primera
 *   vez, recién abierta la app). Solo se cambia cuando el minuto AVANZA: abrir la app
 *   justo a las 10:20 no cambia el estilo de inmediato.
 * - `minutoActual`: minutos desde la medianoche (10:20 = 620).
 * - `intervaloMin`: cada cuánto; 0 = apagado.
 * - `pausado`: verdadero durante el modo noche automático.
 */
fun tocaCambiarEstilo(minutoAnterior: Int?, minutoActual: Int, intervaloMin: Int, pausado: Boolean): Boolean =
    intervaloMin > 0 &&
        !pausado &&
        minutoAnterior != null &&
        minutoAnterior != minutoActual &&
        minutoActual % intervaloMin == 0

/**
 * El estilo que sigue en la rotación. Después del último vuelve al primero.
 * Si el actual no está en la lista (por ejemplo, el Modo noche), empieza por el primero.
 */
fun siguienteEstilo(actual: EstiloReloj, lista: List<EstiloReloj> = ESTILOS_ROTACION): EstiloReloj {
    val i = lista.indexOf(actual)          // -1 si no está
    return lista[(i + 1) % lista.size]     // -1 + 1 = 0: el primero
}
