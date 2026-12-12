package io.github.juanemmanuel2220star.relojmesa.clima

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Hace una petición HTTPS y regresa el texto de la respuesta.
 * La usan el clima y el buscador de ciudades.
 *
 * withContext(Dispatchers.IO): corre este bloque en un hilo para operaciones lentas
 * (red, archivos). Android prohíbe usar la red en el hilo principal, porque
 * congelaría la pantalla mientras espera.
 */
suspend fun descargarTexto(direccion: String): String = withContext(Dispatchers.IO) {
    val conexion = URL(direccion).openConnection() as HttpURLConnection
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
