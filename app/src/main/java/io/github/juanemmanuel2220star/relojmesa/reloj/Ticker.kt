package io.github.juanemmanuel2220star.relojmesa.reloj

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import java.time.LocalDateTime
import kotlinx.coroutines.delay

/**
 * Cuántos milisegundos faltan para que empiece el siguiente segundo.
 *
 * Ejemplo: si son las 22:40:17.250, faltan 750 ms para las 22:40:18.000.
 * Es una función "pura" (solo hace cuentas, no lee el reloj), así que es fácil
 * de probar con pruebas unitarias en la fase 10.
 */
fun msHastaSiguienteSegundo(ahoraMs: Long): Long = 1000 - (ahoraMs % 1000)

/**
 * El "ticker": la hora actual, que se actualiza justo al empezar cada segundo.
 *
 * Por qué no basta con esperar 1000 ms en un ciclo: cada vuelta tarda un poco más
 * (dibujar, el sistema ocupado...) y el error se va sumando; tras un rato el reloj
 * cambiaría de segundo a destiempo. Aquí, en cada vuelta volvemos a LEER el reloj
 * del sistema y esperamos solo lo que falta para el siguiente segundo exacto.
 * Así el error nunca se acumula.
 *
 * Como cada vuelta lee la hora de nuevo, si cambias la hora o la zona horaria
 * del teléfono, el reloj se corrige solo en menos de un segundo.
 * (LocalDateTime.now() usa la zona horaria actual del teléfono.)
 *
 * No hace falta un ticker aparte para los minutos: el minuto cambia justo
 * cuando un segundo pasa de :59 a :00, y este ticker ya cae en ese instante.
 */
@Composable
fun rememberHoraActual(): State<LocalDateTime> =
    // produceState crea un valor que Compose "observa" y lanza una CORRUTINA
    // (el bloque entre llaves) que lo va cambiando. Cada vez que cambia `value`,
    // Compose vuelve a dibujar lo que lo usa.
    produceState(initialValue = LocalDateTime.now()) {
        while (true) {
            value = LocalDateTime.now()
            // delay() pausa ESTA corrutina sin bloquear la app (no es un sleep()).
            delay(msHastaSiguienteSegundo(System.currentTimeMillis()))
        }
    }

/**
 * Parpadeo a 1 Hz para los dos puntos: `true` los primeros 500 ms de cada segundo
 * y `false` los otros 500 ms. El cambio es brusco (sin fundido), como un display real.
 *
 * Se sincroniza igual que el ticker: lee el reloj del sistema en cada vuelta y espera
 * hasta la siguiente media marca exacta (.000 o .500). Así los puntos se encienden
 * justo cuando cambia el segundo.
 */
@Composable
fun rememberParpadeo(): State<Boolean> =
    produceState(initialValue = true) {
        while (true) {
            val ahora = System.currentTimeMillis()
            value = ahora % 1000 < 500
            delay(500 - ahora % 500)
        }
    }
