package io.github.juanemmanuel2220star.relojmesa.reloj

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Español de México: nombres de días y meses en español. */
val ES_MX: Locale = Locale.forLanguageTag("es-MX")

/** Número con dos cifras: 7 → "07". */
fun dosCifras(n: Int): String = n.toString().padStart(2, '0')

/** "22" para las 22:40. (El formato de 12 h llega en la fase 3.) */
fun textoHoras(hora: LocalDateTime): String = dosCifras(hora.hour)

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
