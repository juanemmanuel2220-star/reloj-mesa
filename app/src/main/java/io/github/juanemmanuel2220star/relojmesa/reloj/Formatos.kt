package io.github.juanemmanuel2220star.relojmesa.reloj

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Español de México: nombres de días y meses en español. */
val ES_MX: Locale = Locale.forLanguageTag("es-MX")

/** Número con dos cifras: 7 → "07". */
fun dosCifras(n: Int): String = n.toString().padStart(2, '0')

/**
 * La hora como texto.
 * - 24 h: siempre dos cifras: 22:40 → "22", 07:05 → "07".
 * - 12 h: de 1 a 12, sin cero delante: 22:40 → "10", 00:15 → "12", 07:05 → "7".
 *   La cuenta (h + 11) % 12 + 1 convierte 0→12, 13→1, 22→10 sin usar un if.
 */
fun textoHoras(hora: LocalDateTime, formato24h: Boolean = true): String =
    if (formato24h) dosCifras(hora.hour) else ((hora.hour + 11) % 12 + 1).toString()

/** "40" para las 22:40. */
fun textoMinutos(hora: LocalDateTime): String = dosCifras(hora.minute)

/** "17" para las 22:40:17. */
fun textoSegundos(hora: LocalDateTime): String = dosCifras(hora.second)

// Patrón de fecha: EEEE = día completo, d = día del mes, MMMM = mes completo.
// Lo que va entre comillas simples ('de') se escribe tal cual.
private val FORMATO_FECHA_LARGA = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", ES_MX)

/** "Domingo, 6 de diciembre". Java lo da en minúscula; ponemos mayúscula a la primera letra. */
fun fechaLarga(fecha: LocalDate): String =
    FORMATO_FECHA_LARGA.format(fecha).replaceFirstChar { it.titlecase(ES_MX) }
