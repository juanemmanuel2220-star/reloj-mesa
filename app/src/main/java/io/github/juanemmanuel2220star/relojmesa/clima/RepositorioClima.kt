package io.github.juanemmanuel2220star.relojmesa.clima

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

/** Cada cuánto se actualiza el clima. */
const val INTERVALO_CLIMA_MS = 30 * 60 * 1000L

/** Si falla (sin internet), cada cuánto se vuelve a intentar. */
const val REINTENTO_CLIMA_MS = 5 * 60 * 1000L

private const val ETIQUETA_LOG = "RelojClima"

/** Archivo propio para el clima (separado de los ajustes). */
private val Context.almacenClima: DataStore<Preferences> by preferencesDataStore(name = "clima")

/**
 * Descarga el clima de Open-Meteo y guarda el último dato.
 * Si no hay internet, la app sigue mostrando el último dato guardado.
 */
class RepositorioClima(private val context: Context) {

    private object Claves {
        val TEMPERATURA = doublePreferencesKey("temperatura")
        val CODIGO = intPreferencesKey("codigo")
        val ES_DE_DIA = booleanPreferencesKey("es_de_dia")
        val OBTENIDO_MS = longPreferencesKey("obtenido_ms")
        val LATITUD = doublePreferencesKey("latitud")      // de qué lugar es el dato
        val LONGITUD = doublePreferencesKey("longitud")
    }

    /** El último clima guardado (null si nunca se ha descargado). */
    val clima: Flow<Clima?> = context.almacenClima.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { p ->
            val temperatura = p[Claves.TEMPERATURA] ?: return@map null   // nada guardado aún
            Clima(
                temperatura = temperatura,
                codigo = p[Claves.CODIGO] ?: 0,
                esDeDia = p[Claves.ES_DE_DIA] ?: true,
                obtenidoMs = p[Claves.OBTENIDO_MS] ?: 0L,
                latitud = p[Claves.LATITUD],
                longitud = p[Claves.LONGITUD],
            )
        }

    /**
     * Cuándo se descargó el último dato DE ESTE LUGAR (0 si nunca, o si el guardado es de otro).
     * `first()` toma el valor actual del flujo. `takeIf { }` da null si la condición no se cumple.
     */
    suspend fun ultimaDescargaMs(latitud: Double, longitud: Double): Long =
        clima.first()?.takeIf { it.esDe(latitud, longitud) }?.obtenidoMs ?: 0L

    /**
     * Descarga el clima y lo guarda. Regresa true si funcionó.
     * Cualquier error (sin internet, servidor caído, respuesta rara) se anota en el
     * registro y regresa false: la app nunca se cierra por culpa del clima.
     */
    suspend fun actualizar(latitud: Double, longitud: Double): Boolean = try {
        val lat = redondearCoordenada(latitud)
        val lon = redondearCoordenada(longitud)
        // copy(): el clima leído, pero anotando de qué lugar es.
        val nuevo = leerRespuesta(descargarTexto(urlClima(lat, lon))).copy(latitud = lat, longitud = lon)
        context.almacenClima.edit { p ->
            p[Claves.TEMPERATURA] = nuevo.temperatura
            p[Claves.CODIGO] = nuevo.codigo
            p[Claves.ES_DE_DIA] = nuevo.esDeDia
            p[Claves.OBTENIDO_MS] = nuevo.obtenidoMs
            p[Claves.LATITUD] = lat
            p[Claves.LONGITUD] = lon
        }
        Log.i(ETIQUETA_LOG, "Clima actualizado: $nuevo")
        true
    } catch (e: Exception) {
        Log.w(ETIQUETA_LOG, "No se pudo actualizar el clima: $e")
        false
    }
}

/**
 * Lee el JSON de Open-Meteo. Solo nos interesa el objeto "current":
 *   {"current": {"temperature_2m": 13.6, "weather_code": 0, "is_day": 0, ...}, ...}
 * JSONObject viene incluido en Android: no hace falta ninguna biblioteca.
 */
private fun leerRespuesta(texto: String): Clima {
    val actual = JSONObject(texto).getJSONObject("current")
    return Clima(
        temperatura = actual.getDouble("temperature_2m"),
        codigo = actual.getInt("weather_code"),
        esDeDia = actual.getInt("is_day") == 1,
        obtenidoMs = System.currentTimeMillis(),
    )
}
