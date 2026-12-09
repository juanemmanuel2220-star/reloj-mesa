package io.github.juanemmanuel2220star.relojmesa.clima

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas de los códigos del clima (WMO) y de cómo se muestran. */
class ClimaTest {

    @Test
    fun cadaCodigoTieneSuDescripcion() {
        val tabla = mapOf(
            0 to "Despejado", 1 to "Mayormente despejado", 2 to "Parcialmente nublado", 3 to "Nublado",
            45 to "Niebla", 48 to "Niebla",
            51 to "Llovizna", 53 to "Llovizna", 55 to "Llovizna",
            56 to "Llovizna helada", 57 to "Llovizna helada",
            61 to "Lluvia", 63 to "Lluvia", 65 to "Lluvia",
            66 to "Lluvia helada", 67 to "Lluvia helada",
            71 to "Nieve", 73 to "Nieve", 75 to "Nieve", 77 to "Nieve granulada",
            80 to "Chubascos", 81 to "Chubascos", 82 to "Chubascos",
            85 to "Chubascos de nieve", 86 to "Chubascos de nieve",
            95 to "Tormenta", 96 to "Tormenta con granizo", 99 to "Tormenta con granizo",
        )
        for ((codigo, texto) in tabla) assertEquals("código $codigo", texto, descripcionClima(codigo))
    }

    @Test
    fun codigoDesconocidoNoTieneDescripcion() {
        assertEquals("", descripcionClima(4))
        assertEquals("", descripcionClima(-1))
    }

    @Test
    fun iconoSegunCieloYHora() {
        assertEquals(TipoIcono.SOL, iconoClima(0, esDeDia = true))
        assertEquals(TipoIcono.LUNA, iconoClima(0, esDeDia = false))
        assertEquals(TipoIcono.LUNA, iconoClima(1, esDeDia = false))
        assertEquals(TipoIcono.NUBE, iconoClima(3, esDeDia = true))
        assertEquals(TipoIcono.NUBE, iconoClima(95, esDeDia = false))
    }

    @Test
    fun sinDatosSeMuestranGuiones() {
        assertEquals(SIN_CLIMA, infoClima(null))
        assertEquals("--°", infoClima(null).temperatura)
    }

    @Test
    fun laTemperaturaSeRedondea() {
        fun temp(t: Double) = infoClima(Clima(t, 0, true, 0L)).temperatura
        assertEquals("14°", temp(13.6))
        assertEquals("13°", temp(13.4))
        assertEquals("-12°", temp(-12.4))
        assertEquals("0°", temp(-0.4))   // nunca "-0°"
    }

    @Test
    fun infoCompleta() {
        val info = infoClima(Clima(temperatura = 18.6, codigo = 2, esDeDia = true, obtenidoMs = 0L))
        assertEquals(InfoClima("19°", "Parcialmente nublado", TipoIcono.NUBE), info)
    }
}
