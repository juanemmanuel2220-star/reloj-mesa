package io.github.juanemmanuel2220star.relojmesa.ajustes

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * El archivo donde DataStore guarda los ajustes (dentro de la carpeta privada de la app).
 *
 * `by preferencesDataStore(...)` garantiza que haya UN solo DataStore para ese archivo
 * en toda la app. Si hubiera dos escribiendo el mismo archivo, se corromperían.
 * `Context.almacenAjustes` es una "extensión": le agrega una propiedad a Context
 * sin modificar esa clase (en C sería una función que recibe el Context como parámetro).
 */
private val Context.almacenAjustes: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

/**
 * Lee y guarda los ajustes con DataStore (Preferences).
 *
 * DataStore guarda pares clave → valor (como un diccionario) en un archivo.
 * Lee y escribe en segundo plano, así que nunca congela la pantalla.
 */
class RepositorioAjustes(private val context: Context) {

    // Las claves: el "nombre" de cada dato en el archivo, con su tipo.
    // `object` = un objeto único (como variables globales agrupadas en un struct estático).
    private object Claves {
        val COLOR = stringPreferencesKey("color")
        val ESTILO = stringPreferencesKey("estilo")
        val TONO_TARJETAS = stringPreferencesKey("tono_tarjetas")
        val ORIENTACION = stringPreferencesKey("orientacion")
        val FORMATO_24H = booleanPreferencesKey("formato_24h")
        val NOCHE_INICIO = intPreferencesKey("noche_inicio_min")
        val NOCHE_FIN = intPreferencesKey("noche_fin_min")
        val BRILLO_NOCHE = floatPreferencesKey("brillo_noche")
        val MODO_NOCHE_AUTO = booleanPreferencesKey("modo_noche_auto")
        val ROTACION_MIN = intPreferencesKey("rotacion_min")
    }

    /**
     * Los ajustes actuales, como un FLUJO (Flow): un valor que va cambiando con el tiempo.
     * Cada vez que se guarda algo, el flujo entrega los ajustes nuevos y la pantalla
     * se actualiza sola. Si un dato no está guardado todavía, se usa el valor por defecto.
     */
    val ajustes: Flow<Ajustes> = context.almacenAjustes.data
        .catch { error ->
            // Si el archivo no se puede leer, seguimos con los valores por defecto
            // en vez de cerrar la app. Otros errores sí se dejan pasar.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { p ->
            val defecto = Ajustes()
            Ajustes(
                colorId = p[Claves.COLOR] ?: defecto.colorId,
                estilo = enumPorNombre(p[Claves.ESTILO], defecto.estilo),
                tonoTarjetas = enumPorNombre(p[Claves.TONO_TARJETAS], defecto.tonoTarjetas),
                orientacion = enumPorNombre(p[Claves.ORIENTACION], defecto.orientacion),
                formato24h = p[Claves.FORMATO_24H] ?: defecto.formato24h,
                nocheInicioMin = p[Claves.NOCHE_INICIO] ?: defecto.nocheInicioMin,
                nocheFinMin = p[Claves.NOCHE_FIN] ?: defecto.nocheFinMin,
                brilloNoche = p[Claves.BRILLO_NOCHE] ?: defecto.brilloNoche,
                modoNocheAuto = p[Claves.MODO_NOCHE_AUTO] ?: defecto.modoNocheAuto,
                rotacionMin = p[Claves.ROTACION_MIN] ?: defecto.rotacionMin,
            )
        }

    /**
     * Guarda todos los ajustes de una vez.
     * `suspend` = esta función puede "esperar" (aquí, a que se escriba el archivo)
     * sin bloquear la app; solo se puede llamar desde una corrutina.
     */
    suspend fun guardar(a: Ajustes) {
        context.almacenAjustes.edit { p ->
            p[Claves.COLOR] = a.colorId
            p[Claves.ESTILO] = a.estilo.name   // los enum se guardan por su nombre: "MINIMALISTA"
            p[Claves.TONO_TARJETAS] = a.tonoTarjetas.name
            p[Claves.ORIENTACION] = a.orientacion.name
            p[Claves.FORMATO_24H] = a.formato24h
            p[Claves.NOCHE_INICIO] = a.nocheInicioMin
            p[Claves.NOCHE_FIN] = a.nocheFinMin
            p[Claves.BRILLO_NOCHE] = a.brilloNoche
            p[Claves.MODO_NOCHE_AUTO] = a.modoNocheAuto
            p[Claves.ROTACION_MIN] = a.rotacionMin
        }
    }
}

/**
 * Convierte un texto guardado ("TARJETAS") en su opción del enum.
 * Si no coincide con ninguna (dato viejo o dañado), usa el valor por defecto.
 *
 * `inline` + `reified T` permite usar el TIPO T dentro de la función
 * (aquí, para pedir la lista de opciones de ese enum: enumValues<T>()).
 */
private inline fun <reified T : Enum<T>> enumPorNombre(guardado: String?, defecto: T): T =
    enumValues<T>().firstOrNull { it.name == guardado } ?: defecto
