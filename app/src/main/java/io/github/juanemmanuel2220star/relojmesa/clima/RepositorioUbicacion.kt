package io.github.juanemmanuel2220star.relojmesa.clima

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

/** El permiso que pedimos: ubicación APROXIMADA (wifi y red celular, sin GPS). */
const val PERMISO_UBICACION = Manifest.permission.ACCESS_COARSE_LOCATION

/** Cada cuánto se revisa la ubicación automática. Un reloj de mesa casi nunca se mueve. */
const val INTERVALO_UBICACION_MS = 3 * 60 * 60 * 1000L

/** Al abrir la app se revisa de nuevo si la última vez fue hace más de esto. */
const val UBICACION_AL_ABRIR_MS = 15 * 60 * 1000L

/** Si no se pudo saber la ubicación (sin red), cada cuánto se reintenta. */
const val REINTENTO_UBICACION_MS = 10 * 60 * 1000L

/** Una posición de hace menos de esto se usa tal cual, sin pedir una nueva. */
private const val POSICION_RECIENTE_MS = 30 * 60 * 1000L

/** Lo más que se espera una posición nueva. */
private const val ESPERA_POSICION_MS = 30_000L

private const val ETIQUETA_LOG = "RelojUbicacion"

/** Archivo propio para la ubicación detectada. */
private val Context.almacenUbicacion: DataStore<Preferences> by preferencesDataStore(name = "ubicacion")

/**
 * La ubicación automática y el buscador de ciudades.
 *
 * - detectar(): pregunta a Android dónde está el teléfono, le pone nombre y lo guarda.
 * - buscar(): busca ciudades por nombre en Open-Meteo (para elegirla a mano).
 */
class RepositorioUbicacion(private val context: Context) {

    private object Claves {
        val NOMBRE = stringPreferencesKey("nombre")
        val DETALLE = stringPreferencesKey("detalle")
        val LATITUD = doublePreferencesKey("latitud")
        val LONGITUD = doublePreferencesKey("longitud")
        val DETECTADO_MS = longPreferencesKey("detectado_ms")
        val PERMISO_PREGUNTADO = booleanPreferencesKey("permiso_preguntado")
    }

    private val datos: Flow<Preferences> = context.almacenUbicacion.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }

    /** El último lugar detectado (null si nunca se ha detectado). */
    val lugarAuto: Flow<Lugar?> = datos.map { p ->
        val lat = p[Claves.LATITUD] ?: return@map null
        val lon = p[Claves.LONGITUD] ?: return@map null
        Lugar(p[Claves.NOMBRE] ?: "", lat, lon, p[Claves.DETALLE] ?: "")
    }

    /** Cuándo se detectó por última vez (0 si nunca). */
    suspend fun ultimaDeteccionMs(): Long = datos.first()[Claves.DETECTADO_MS] ?: 0L

    /** ¿Ya le preguntamos al usuario por el permiso? Solo se pregunta solo una vez. */
    suspend fun permisoPreguntado(): Boolean = datos.first()[Claves.PERMISO_PREGUNTADO] ?: false

    suspend fun marcarPermisoPreguntado() {
        context.almacenUbicacion.edit { it[Claves.PERMISO_PREGUNTADO] = true }
    }

    /** ¿El usuario ya dio permiso? Se puede quitar en cualquier momento desde Android. */
    fun tienePermiso(): Boolean =
        context.checkSelfPermission(PERMISO_UBICACION) == PackageManager.PERMISSION_GRANTED

    /**
     * Averigua dónde está el teléfono y lo guarda. Regresa true si funcionó.
     * Como el clima, nunca cierra la app: cualquier error se anota y regresa false.
     */
    suspend fun detectar(): Boolean = try {
        if (!tienePermiso()) throw SecurityException("sin permiso de ubicación")
        val posicion = posicionActual() ?: throw IOException("Android no dio ninguna posición")
        val lat = redondearCoordenada(posicion.latitude)
        val lon = redondearCoordenada(posicion.longitude)

        // El nombre. Si Android no lo sabe ahora (sin internet), conservamos el anterior
        // cuando seguimos en el mismo lugar; si nos movimos, queda vacío.
        val anterior = lugarAuto.first()
        val (nombre, detalle) = nombreDelLugar(posicion.latitude, posicion.longitude)
            ?: if (anterior != null && mismoLugar(anterior.latitud, anterior.longitud, lat, lon)) {
                anterior.nombre to anterior.detalle
            } else {
                "" to ""
            }

        context.almacenUbicacion.edit { p ->
            p[Claves.NOMBRE] = nombre
            p[Claves.DETALLE] = detalle
            p[Claves.LATITUD] = lat
            p[Claves.LONGITUD] = lon
            p[Claves.DETECTADO_MS] = System.currentTimeMillis()
        }
        Log.i(ETIQUETA_LOG, "Ubicación detectada: $nombre ($lat, $lon)")
        true
    } catch (e: Exception) {
        Log.w(ETIQUETA_LOG, "No se pudo detectar la ubicación: $e")
        false
    }

    /**
     * Busca ciudades por nombre. Regresa la lista (vacía si no encontró nada)
     * o null si no se pudo buscar (sin internet, por ejemplo).
     */
    suspend fun buscar(texto: String): List<Lugar>? = try {
        leerBusqueda(descargarTexto(urlBusqueda(texto)))
    } catch (e: Exception) {
        Log.w(ETIQUETA_LOG, "No se pudo buscar la ciudad: $e")
        null
    }

    /**
     * La posición del teléfono:
     * 1. Si Android ya tiene una reciente (de hace menos de 30 min), se usa esa.
     * 2. Si no, se le pide una nueva a la red (wifi o antenas), esperando hasta 30 s.
     * 3. Si no llega, se usa la última que haya, aunque sea vieja.
     *
     * @SuppressLint("MissingPermission"): Android exige revisar el permiso antes de
     * usar LocationManager. Ya lo revisamos en detectar(); esto calla el aviso.
     */
    @SuppressLint("MissingPermission")
    private suspend fun posicionActual(): Location? {
        val gestor = context.getSystemService(LocationManager::class.java) ?: return null

        // La más reciente de todos los proveedores que podemos usar.
        // runCatching: si un proveedor da error (por ejemplo, GPS sin permiso fino), se salta.
        val ultima = gestor.getProviders(true)
            .mapNotNull { runCatching { gestor.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
        if (ultima != null && System.currentTimeMillis() - ultima.time < POSICION_RECIENTE_MS) return ultima

        // La ubicación del teléfono está apagada: no hay a quién preguntarle.
        if (!gestor.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) return ultima

        // withTimeoutOrNull: si en 30 s no llega nada, da null (en vez de esperar para siempre).
        val nueva = withTimeoutOrNull(ESPERA_POSICION_MS) {
            // suspendCancellableCoroutine convierte un "callback" (estilo C: me avisas
            // cuando tengas el dato) en una función que simplemente espera el resultado.
            suspendCancellableCoroutine<Location> { continuacion ->
                // En Android 8 (tu S7) hay que escribir las CUATRO funciones del oyente.
                // En Android 11+ tres de ellas ya traen versión por defecto, pero en 8 no:
                // si faltaran, la app se cerraría con AbstractMethodError al llamarlas.
                val oyente = object : LocationListener {
                    override fun onLocationChanged(posicion: Location) {
                        gestor.removeUpdates(this)   // solo queríamos una
                        if (continuacion.isActive) continuacion.resume(posicion)
                    }
                    @Deprecated("Solo existe en versiones viejas de Android")
                    override fun onStatusChanged(proveedor: String?, estado: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(proveedor: String) {}
                    override fun onProviderDisabled(proveedor: String) {}
                }
                gestor.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, oyente, Looper.getMainLooper())
                // Si se cancela la espera (tiempo agotado o se cerró la app), dejamos de escuchar.
                continuacion.invokeOnCancellation { gestor.removeUpdates(oyente) }
            }
        }
        return nueva ?: ultima
    }

    /**
     * El nombre de la ciudad en esas coordenadas, con el servicio de nombres del propio
     * teléfono (Geocoder). Regresa (nombre, detalle), o null si no se pudo.
     */
    private suspend fun nombreDelLugar(lat: Double, lon: Double): Pair<String, String>? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null
            try {
                // getFromLocation sin callback es "obsoleta" desde Android 13, pero es la
                // única que existe en Android 8. Bloquea el hilo, por eso va en Dispatchers.IO.
                @Suppress("DEPRECATION")
                val dir = Geocoder(context, Locale.forLanguageTag("es"))
                    .getFromLocation(lat, lon, 1)?.firstOrNull() ?: return@withContext null
                elegirNombre(dir.locality, dir.subAdminArea, dir.adminArea) to
                    detalleLugar(dir.adminArea, dir.countryName)
            } catch (e: IOException) {
                null   // sin internet o el servicio no respondió
            }
        }
}

/**
 * Lee la respuesta del buscador de Open-Meteo:
 *   {"results": [{"name": "Madrid", "latitude": 40.41, "longitude": -3.70,
 *                 "admin1": "Comunidad de Madrid", "country": "España"}, ...]}
 * Si no encontró nada, no viene "results": optJSONArray da null y regresamos una lista vacía.
 */
private fun leerBusqueda(texto: String): List<Lugar> {
    val lista = JSONObject(texto).optJSONArray("results") ?: return emptyList()
    // (0 until n) = los números de 0 a n-1, como for (i = 0; i < n; i++) en C.
    return (0 until lista.length()).map { i ->
        val r = lista.getJSONObject(i)
        Lugar(
            nombre = r.getString("name"),
            latitud = r.getDouble("latitude"),
            longitud = r.getDouble("longitude"),
            detalle = detalleLugar(r.optString("admin1"), r.optString("country")),
        )
    }
}
