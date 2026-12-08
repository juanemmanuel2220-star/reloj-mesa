package io.github.juanemmanuel2220star.relojmesa.reloj

import kotlin.random.Random

/*
 * Protección contra quemado de la pantalla AMOLED.
 *
 * Si los mismos píxeles muestran lo mismo durante meses, se desgastan más que los demás
 * y queda una "sombra" fija. Para repartir el desgaste, cada minuto movemos todo el reloj
 * un poquito. Kotlin puro (nada de Android): se prueba en la fase 10.
 */

/** Lo más lejos que puede ir el reloj desde el centro, en dp (en X y en Y). */
const val DESPLAZAMIENTO_MAX_DP = 8f

/** El paso más grande en un minuto, en dp. Pasos chicos = movimiento suave, sin saltos. */
const val PASO_MAX_DP = 3f

/** Cuánto está movido el reloj desde su lugar normal, en dp. */
data class Desplazamiento(val x: Float, val y: Float)

val SIN_DESPLAZAMIENTO = Desplazamiento(0f, 0f)

/**
 * Recorrido aleatorio: la nueva posición es la anterior más un paso al azar
 * entre −3 y +3 dp, recortada para no salir de ±8 dp.
 *
 * `aleatorio` se recibe como parámetro (en vez de usar uno global) para que las
 * pruebas puedan usar una semilla fija y obtener siempre los mismos números.
 */
fun siguienteDesplazamiento(actual: Desplazamiento, aleatorio: Random): Desplazamiento {
    // Función dentro de función: solo existe aquí adentro.
    fun mover(valor: Float): Float {
        val paso = aleatorio.nextFloat() * 2 * PASO_MAX_DP - PASO_MAX_DP   // de −3 a +3
        // coerceIn: recorta al rango, como un clamp(valor, min, max) en C.
        return (valor + paso).coerceIn(-DESPLAZAMIENTO_MAX_DP, DESPLAZAMIENTO_MAX_DP)
    }
    return Desplazamiento(mover(actual.x), mover(actual.y))
}
