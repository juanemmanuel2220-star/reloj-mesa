package io.github.juanemmanuel2220star.relojmesa.reloj

import java.time.LocalTime

/**
 * ¿La hora cae dentro del horario nocturno?
 *
 * El horario se da en minutos desde la medianoche (22:00 = 1320, 07:00 = 420).
 * El inicio cuenta como noche y el fin ya no (de 22:00 a 06:59 en el ejemplo).
 *
 * Dos casos:
 *  - Horario que NO cruza la medianoche (ej. 13:00 a 15:00): es noche si
 *    inicio ≤ ahora < fin.
 *  - Horario que SÍ cruza la medianoche (ej. 22:00 a 07:00): es noche si
 *    ahora ≥ 22:00 (antes de medianoche) O ahora < 07:00 (después de medianoche).
 * Si inicio y fin son iguales, el horario está vacío: nunca es noche.
 *
 * Función pura (solo cuentas): se probará con pruebas unitarias en la fase 10.
 */
fun esHorarioNocturno(hora: LocalTime, inicioMin: Int, finMin: Int): Boolean {
    val ahora = hora.hour * 60 + hora.minute
    return when {
        inicioMin == finMin -> false
        inicioMin < finMin -> ahora in inicioMin until finMin   // `until` excluye el final
        else -> ahora >= inicioMin || ahora < finMin
    }
}
