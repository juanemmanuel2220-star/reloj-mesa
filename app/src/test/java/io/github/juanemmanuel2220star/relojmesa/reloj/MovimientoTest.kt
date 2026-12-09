package io.github.juanemmanuel2220star.relojmesa.reloj

import io.github.juanemmanuel2220star.relojmesa.ajustes.EstiloReloj
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

/** Pruebas de la protección contra quemado y del cambio automático de estilo. */
class MovimientoTest {

    @Test
    fun elRecorridoNuncaSaleDeOchoDp() {
        // Random(42): semilla fija, así la prueba da siempre los mismos números.
        val aleatorio = Random(42)
        var d = SIN_DESPLAZAMIENTO
        repeat(10_000) {   // 10 000 minutos ≈ una semana
            val nuevo = siguienteDesplazamiento(d, aleatorio)
            assertTrue(abs(nuevo.x) <= DESPLAZAMIENTO_MAX_DP && abs(nuevo.y) <= DESPLAZAMIENTO_MAX_DP)
            assertTrue(abs(nuevo.x - d.x) <= PASO_MAX_DP && abs(nuevo.y - d.y) <= PASO_MAX_DP)   // sin saltos
            d = nuevo
        }
    }

    @Test
    fun elRecorridoSeMueveYEsRepetibleConLaMismaSemilla() {
        val a = siguienteDesplazamiento(SIN_DESPLAZAMIENTO, Random(7))
        val b = siguienteDesplazamiento(SIN_DESPLAZAMIENTO, Random(7))
        assertEquals(a, b)
        assertNotEquals(SIN_DESPLAZAMIENTO, a)
    }

    @Test
    fun cambiaSoloEnLasHorasRedondas() {
        assertTrue(tocaCambiarEstilo(minutoAnterior = 619, minutoActual = 620, intervaloMin = 10, pausado = false))   // 10:20
        assertFalse(tocaCambiarEstilo(620, 621, 10, false))   // 10:21
        assertTrue(tocaCambiarEstilo(1439, 0, 10, false))     // medianoche
    }

    @Test
    fun noCambiaSiEstaApagadoPausadoORecienAbierta() {
        assertFalse(tocaCambiarEstilo(619, 620, intervaloMin = 0, pausado = false))   // apagado
        assertFalse(tocaCambiarEstilo(619, 620, 10, pausado = true))                  // modo noche automático
        assertFalse(tocaCambiarEstilo(null, 620, 10, false))                          // recién abierta
        assertFalse(tocaCambiarEstilo(620, 620, 10, false))                           // mismo minuto
    }

    @Test
    fun losEstilosRotanEnOrden() {
        assertEquals(EstiloReloj.SEGMENTOS, siguienteEstilo(EstiloReloj.MINIMALISTA))
        assertEquals(EstiloReloj.TARJETAS, siguienteEstilo(EstiloReloj.SEGMENTOS))
        assertEquals(EstiloReloj.MINIMALISTA, siguienteEstilo(EstiloReloj.TARJETAS))   // vuelve al primero
        assertEquals(EstiloReloj.MINIMALISTA, siguienteEstilo(EstiloReloj.NOCHE))      // fuera de la rotación
    }
}
