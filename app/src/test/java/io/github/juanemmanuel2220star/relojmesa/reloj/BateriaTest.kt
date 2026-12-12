package io.github.juanemmanuel2220star.relojmesa.reloj

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas del indicador de batería: porcentaje, cable conectado y texto. */
class BateriaTest {

    @Test
    fun porcentajeConEscalaDe100() {
        assertEquals(85, estadoBateria(nivel = 85, escala = 100, enchufe = 0)!!.porcentaje)
    }

    @Test
    fun porcentajeConOtraEscala() {
        // Algunos teléfonos no usan 100: 1 de 3 = 33 %, 2 de 3 = 67 % (redondeado).
        assertEquals(33, estadoBateria(1, 3, 0)!!.porcentaje)
        assertEquals(67, estadoBateria(2, 3, 0)!!.porcentaje)
        assertEquals(100, estadoBateria(255, 255, 0)!!.porcentaje)
    }

    @Test
    fun datosQueNoLlegaron() {
        assertNull(estadoBateria(-1, 100, 0))
        assertNull(estadoBateria(50, 0, 0))
    }

    @Test
    fun cableConectado() {
        assertFalse(estadoBateria(50, 100, enchufe = 0)!!.conectado)
        assertTrue(estadoBateria(50, 100, enchufe = 2)!!.conectado)   // 2 = USB
    }

    @Test
    fun textoConEspacioQueNoSeParte() {
        assertEquals("85 %", textoBateria(EstadoBateria(85, conectado = false)))
    }
}
