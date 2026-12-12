package io.github.juanemmanuel2220star.relojmesa.clima

import java.net.URLEncoder
import java.util.Locale
import kotlin.math.abs

/**
 * Un lugar del mundo: el nombre que se muestra y sus coordenadas.
 * Como un struct de C con cuatro campos.
 *
 * - nombre: "Matehuala" (puede estar vacío si Android no supo el nombre).
 * - detalle: estado y país, para distinguir ciudades con el mismo nombre:
 *   "San Luis Potosí, México" (puede estar vacío).
 */
data class Lugar(
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val detalle: String = "",
)

/** Grados de diferencia para considerar dos posiciones "el mismo lugar": 0.05° ≈ 5 km. */
private const val TOLERANCIA_GRADOS = 0.05

/**
 * Redondea una coordenada a 2 decimales (0.01° ≈ 1 km).
 * Al clima no le hace falta más precisión, y así a Open-Meteo nunca se le envía
 * la posición exacta del teléfono.
 * Math.round(x * 100) / 100.0 es el truco de siempre en C:  round(x * 100) / 100.0
 */
fun redondearCoordenada(valor: Double): Double = Math.round(valor * 100) / 100.0

/**
 * ¿Están dos posiciones a menos de unos 5 km? Así, si el teléfono "se mueve"
 * unos metros por la imprecisión de la red, no se descarga el clima otra vez.
 */
fun mismoLugar(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Boolean =
    abs(lat1 - lat2) <= TOLERANCIA_GRADOS && abs(lon1 - lon2) <= TOLERANCIA_GRADOS

/**
 * Dirección para pedir el clima actual de unas coordenadas.
 *
 * Locale.ROOT: el número se escribe SIEMPRE con punto ("23.65"). Con el idioma del
 * teléfono en español de España, "%.2f" daría "23,65" y Open-Meteo no lo entendería.
 * timezone=auto: Open-Meteo usa la zona horaria del lugar pedido.
 */
fun urlClima(latitud: Double, longitud: Double): String =
    "https://api.open-meteo.com/v1/forecast" +
        "?latitude=${coordenadaTexto(latitud)}&longitude=${coordenadaTexto(longitud)}" +
        "&current=temperature_2m,weather_code,is_day&timezone=auto"

private fun coordenadaTexto(valor: Double): String =
    String.format(Locale.ROOT, "%.2f", redondearCoordenada(valor))

/** Cuántos resultados pedir al buscador de ciudades. */
private const val RESULTADOS_BUSQUEDA = 8

/**
 * Dirección del buscador de ciudades de Open-Meteo.
 * URLEncoder convierte el texto para que viaje en una dirección web:
 * "San Luis Potosí" → "San+Luis+Potos%C3%AD" (espacios y acentos codificados).
 */
fun urlBusqueda(texto: String): String =
    "https://geocoding-api.open-meteo.com/v1/search" +
        "?name=${URLEncoder.encode(texto.trim(), "UTF-8")}" +
        "&count=$RESULTADOS_BUSQUEDA&language=es&format=json"

/**
 * El buscador necesita al menos 2 letras (con 1 no devuelve nada).
 * trim() quita los espacios de los extremos, para que "  a " no cuente como 2.
 */
fun textoBuscable(texto: String): Boolean = texto.trim().length >= 2

/**
 * El primer nombre que no esté vacío: la ciudad; si no hay, el municipio; si no, el estado.
 * Android no siempre sabe la ciudad (en el campo, por ejemplo).
 * `vararg` = cualquier cantidad de argumentos, como printf.
 */
fun elegirNombre(vararg opciones: String?): String =
    opciones.firstOrNull { !it.isNullOrBlank() }?.trim() ?: ""

/** "San Luis Potosí" + "México" → "San Luis Potosí, México". Omite los vacíos y los repetidos. */
fun detalleLugar(vararg partes: String?): String =
    partes.filterNotNull().map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(", ")

/** Texto completo para los ajustes: "Matehuala, San Luis Potosí, México". */
fun textoLugar(lugar: Lugar): String =
    detalleLugar(lugar.nombre.ifBlank { "Tu ubicación" }, lugar.detalle)
