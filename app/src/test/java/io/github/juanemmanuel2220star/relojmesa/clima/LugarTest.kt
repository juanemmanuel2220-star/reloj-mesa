package io.github.juanemmanuel2220star.relojmesa.clima

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de la ubicación: redondeo, direcciones web, nombres y si el clima es del lugar. */
class LugarTest {

    @Test
    fun redondeaADosDecimales() {
        assertEquals(23.65, redondearCoordenada(23.6489), 1e-9)
        assertEquals(-100.64, redondearCoordenada(-100.6431), 1e-9)
        assertEquals(0.0, redondearCoordenada(0.004), 1e-9)
    }

    @Test
    fun laDireccionDelClimaUsaPuntoAunqueElTelefonoUseComa() {
        val antes = Locale.getDefault()
        try {
            // En español de España, String.format("%.2f") escribe "23,65".
            Locale.setDefault(Locale.forLanguageTag("es-ES"))
            val url = urlClima(23.6489, -100.6431)
            assertTrue(url, url.contains("latitude=23.65&longitude=-100.64&"))
            assertTrue(url.endsWith("timezone=auto"))
        } finally {
            Locale.setDefault(antes)   // no afectar a las demás pruebas
        }
    }

    @Test
    fun laBusquedaCodificaEspaciosYAcentos() {
        val url = urlBusqueda("  San Luis Potosí ")
        assertTrue(url, url.contains("name=San+Luis+Potos%C3%AD&"))
        assertTrue(url.contains("language=es"))
    }

    @Test
    fun seNecesitanDosLetrasParaBuscar() {
        assertFalse(textoBuscable(""))
        assertFalse(textoBuscable("  a  "))
        assertTrue(textoBuscable("Ab"))
    }

    @Test
    fun mismoLugarConTolerancia() {
        assertTrue(mismoLugar(23.65, -100.64, 23.66, -100.63))   // ~1 km: el mismo
        assertFalse(mismoLugar(23.65, -100.64, 25.67, -100.31))  // Monterrey: otro
    }

    @Test
    fun elClimaDeOtroLugarNoSirve() {
        val clima = Clima(17.0, 0, true, 0L, latitud = 23.65, longitud = -100.64)
        assertTrue(clima.esDe(23.65, -100.64))
        assertFalse(clima.esDe(40.42, -3.70))   // Madrid
        // Dato guardado por la versión 1.0 (sin lugar): no se sabe de dónde es.
        assertFalse(Clima(17.0, 0, true, 0L).esDe(23.65, -100.64))
    }

    @Test
    fun nombreYDetalle() {
        assertEquals("Matehuala", elegirNombre("Matehuala", "Matehuala", "San Luis Potosí"))
        assertEquals("San Luis Potosí", elegirNombre(null, "  ", "San Luis Potosí"))
        assertEquals("", elegirNombre(null, null))
        assertEquals("San Luis Potosí, México", detalleLugar("San Luis Potosí", null, "", "México"))
        assertEquals("Ciudad de México, México", detalleLugar("Ciudad de México", "México", "México"))
        assertEquals("Tu ubicación, México", textoLugar(Lugar("", 1.0, 2.0, "México")))
    }
}
