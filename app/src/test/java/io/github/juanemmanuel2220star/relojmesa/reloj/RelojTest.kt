package io.github.juanemmanuel2220star.relojmesa.reloj

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Pruebas del ticker, los formatos de hora y fecha, y el horario nocturno. */
class RelojTest {

    @Test
    fun esperaHastaElSiguienteSegundo() {
        assertEquals(1000L, msHastaSiguienteSegundo(5_000))   // justo en el segundo: espera uno entero
        assertEquals(500L, msHastaSiguienteSegundo(5_500))
        assertEquals(1L, msHastaSiguienteSegundo(5_999))
    }

    private fun a(h: Int, m: Int) = LocalDateTime.of(2026, 12, 7, h, m)

    @Test
    fun horasEn24h() {
        assertEquals("22", textoHoras(a(22, 40)))
        assertEquals("07", textoHoras(a(7, 5)))
        assertEquals("00", textoHoras(a(0, 15)))
    }

    @Test
    fun horasEn12h() {
        assertEquals("10", textoHoras(a(22, 40), formato24h = false))
        assertEquals("7", textoHoras(a(7, 5), formato24h = false))
        assertEquals("12", textoHoras(a(0, 15), formato24h = false))   // medianoche
        assertEquals("12", textoHoras(a(12, 0), formato24h = false))   // mediodía
        assertEquals("1", textoHoras(a(13, 0), formato24h = false))
    }

    @Test
    fun minutosYSegundosConDosCifras() {
        val hora = LocalDateTime.of(2026, 12, 7, 22, 4, 7)
        assertEquals("04", textoMinutos(hora))
        assertEquals("07", textoSegundos(hora))
    }

    @Test
    fun fechasEnEspanolDeMexico() {
        assertEquals("Lunes, 7 de diciembre", fechaLarga(LocalDate.of(2026, 12, 7)))
        assertEquals("Miércoles, 30 de septiembre", fechaLarga(LocalDate.of(2026, 9, 30)))
        assertEquals("LUN 07 DIC", fechaAbreviada(LocalDate.of(2026, 12, 7)))
        assertEquals("SÁB 01 AGO", fechaAbreviada(LocalDate.of(2026, 8, 1)))
    }

    private fun noche(h: Int, m: Int, inicio: Int = 22 * 60, fin: Int = 7 * 60) =
        esHorarioNocturno(LocalTime.of(h, m), inicio, fin)

    @Test
    fun horarioQueCruzaLaMedianoche() {
        assertTrue(noche(22, 0))     // empieza justo a las 22:00
        assertTrue(noche(23, 30))
        assertTrue(noche(0, 0))
        assertTrue(noche(6, 59))
        assertFalse(noche(7, 0))     // a las 07:00 ya terminó
        assertFalse(noche(12, 0))
        assertFalse(noche(21, 59))
    }

    @Test
    fun horarioDentroDelMismoDia() {
        assertTrue(noche(13, 0, inicio = 13 * 60, fin = 15 * 60))
        assertFalse(noche(15, 0, inicio = 13 * 60, fin = 15 * 60))
        assertFalse(noche(12, 59, inicio = 13 * 60, fin = 15 * 60))
    }

    @Test
    fun inicioIgualAFinNuncaEsNoche() {
        assertFalse(noche(22, 0, inicio = 22 * 60, fin = 22 * 60))
        assertFalse(noche(3, 0, inicio = 22 * 60, fin = 22 * 60))
    }
}
