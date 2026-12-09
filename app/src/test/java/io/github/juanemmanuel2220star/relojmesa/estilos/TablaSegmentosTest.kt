package io.github.juanemmanuel2220star.relojmesa.estilos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la tabla de siete segmentos.
 *
 * Cada función con @Test es una prueba. assertEquals(esperado, real) falla si son distintos,
 * como un assert() de C, pero sin detener las demás pruebas: al final se reportan todas.
 */
class TablaSegmentosTest {

    /** Convierte la lista de 7 booleanos en las letras encendidas: "abcdefg" → "bc" para el 1. */
    private fun letras(c: Char): String =
        SEGMENTOS.filterIndexed { i, _ -> segmentosEncendidos(c)[i] }

    @Test
    fun cadaDigitoEnciendeSusSegmentos() {
        // Los segmentos de cada dígito, como en cualquier reloj de siete segmentos:
        //    aaa
        //   f   b
        //    ggg
        //   e   c
        //    ddd
        val esperado = mapOf(
            '0' to "abcdef", '1' to "bc", '2' to "abdeg", '3' to "abcdg", '4' to "bcfg",
            '5' to "acdfg", '6' to "acdefg", '7' to "abc", '8' to "abcdefg", '9' to "abcdfg",
        )
        for ((digito, segmentos) in esperado) {
            assertEquals("dígito $digito", segmentos, letras(digito))
        }
    }

    @Test
    fun siempreSonSieteSegmentos() {
        for (c in "0123456789 x") assertEquals(7, segmentosEncendidos(c).size)
    }

    @Test
    fun espacioYCaracteresDesconocidosQuedanApagados() {
        assertEquals("", letras(' '))   // en 12 h, " 7": el primer dígito va apagado
        assertEquals("", letras('x'))
    }

    @Test
    fun laGeometriaCabeEnElDigito() {
        assertEquals(7, GEOMETRIA.size)
        for (r in GEOMETRIA) {
            assertTrue(r.x >= 0 && r.x + r.ancho <= ANCHO_DIGITO)
            assertTrue(r.y >= 0 && r.y + r.alto <= ALTO_DIGITO)
        }
    }
}
