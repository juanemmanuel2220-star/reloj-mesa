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
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Matehuala (lat 23.6489, lon −100.6431), zona horaria de la Ciudad de México. */
private const val URL_CLIMA =
    "https://api.open-meteo.com/v1/forecast?latitude=23.6489&longitude=-100.6431" +
        "&current=temperature_2m,weather_code,is_day&timezone=America%2FMexico_City"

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
            )
        }

    /** Cuándo se descargó el último dato (0 si nunca). `first()` toma el valor actual del flujo. */
    suspend fun ultimaDescargaMs(): Long = clima.first()?.obtenidoMs ?: 0L

    /**
     * Descarga el clima y lo guarda. Regresa true si funcionó.
     * Cualquier error (sin internet, servidor caído, respuesta rara) se anota en el
     * registro y regresa false: la app nunca se cierra por culpa del clima.
     */
    suspend fun actualizar(): Boolean = try {
        val nuevo = leerRespuesta(descargar())
        context.almacenClima.edit { p ->
            p[Claves.TEMPERATURA] = nuevo.temperatura
            p[Claves.CODIGO] = nuevo.codigo
            p[Claves.ES_DE_DIA] = nuevo.esDeDia
            p[Claves.OBTENIDO_MS] = nuevo.obtenidoMs
        }
        Log.i(ETIQUETA_LOG, "Clima actualizado: $nuevo")
        true
    } catch (e: Exception) {
        Log.w(ETIQUETA_LOG, "No se pudo actualizar el clima: $e")
        false
    }

    /**
     * Hace la petición HTTPS y regresa el texto de la respuesta.
     *
     * withContext(Dispatchers.IO): corre este bloque en un hilo para operaciones lentas
     * (red, archivos). Android prohíbe usar la red en el hilo principal, porque
     * congelaría la pantalla mientras espera.
     */
    private suspend fun descargar(): String = withContext(Dispatchers.IO) {
        val conexion = URL(URL_CLIMA).openConnection() as HttpURLConnection
        try {
            conexion.connectTimeout = 10_000   // máximo 10 s para conectar
            conexion.readTimeout = 10_000      // y 10 s para recibir
            if (conexion.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Respuesta HTTP ${conexion.responseCode}")
            }
            // use { } cierra el flujo al terminar, aunque haya error (como un fclose() automático).
            conexion.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conexion.disconnect()
        }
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
