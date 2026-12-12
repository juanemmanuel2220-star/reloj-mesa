package io.github.juanemmanuel2220star.relojmesa

import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import io.github.juanemmanuel2220star.relojmesa.ajustes.Ajustes
import io.github.juanemmanuel2220star.relojmesa.ajustes.RepositorioAjustes
import io.github.juanemmanuel2220star.relojmesa.clima.Clima
import io.github.juanemmanuel2220star.relojmesa.clima.INTERVALO_CLIMA_MS
import io.github.juanemmanuel2220star.relojmesa.clima.INTERVALO_UBICACION_MS
import io.github.juanemmanuel2220star.relojmesa.clima.Lugar
import io.github.juanemmanuel2220star.relojmesa.clima.REINTENTO_CLIMA_MS
import io.github.juanemmanuel2220star.relojmesa.clima.REINTENTO_UBICACION_MS
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioClima
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioUbicacion
import io.github.juanemmanuel2220star.relojmesa.clima.UBICACION_AL_ABRIR_MS
import io.github.juanemmanuel2220star.relojmesa.clima.esDe
import io.github.juanemmanuel2220star.relojmesa.clima.infoClima
import io.github.juanemmanuel2220star.relojmesa.clima.redondearCoordenada
import io.github.juanemmanuel2220star.relojmesa.reloj.esHorarioNocturno
import io.github.juanemmanuel2220star.relojmesa.reloj.siguienteEstilo
import io.github.juanemmanuel2220star.relojmesa.reloj.tocaCambiarEstilo
import io.github.juanemmanuel2220star.relojmesa.ui.rememberEstadoBateria
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * El reloj "vivo": la pantalla del reloj más todo lo que corre detrás de ella
 * (batería, ubicación, clima cada 30 min, brillo nocturno y cambio automático de estilo).
 *
 * Lo usan dos lugares:
 *  - AppReloj (la app abierta), que le pone encima la hoja de ajustes.
 *  - ProtectorPantalla (el protector de pantalla mientras carga), que lo muestra solo.
 *
 * En C sería como sacar a una función el código que dos programas repetían.
 */
@Composable
fun RelojEnVivo(
    hora: LocalDateTime,
    ajustes: Ajustes,
    repositorio: RepositorioAjustes,
    repositorioClima: RepositorioClima,
    repositorioUbicacion: RepositorioUbicacion,
    tienePermiso: Boolean,
    onBrillo: (Float) -> Unit,
    onPulsacionLarga: () -> Unit,
) {
    // La batería del teléfono; se actualiza sola cada vez que Android avisa un cambio.
    val bateria by rememberEstadoBateria()

    // El último clima guardado. Se muestra aunque no haya internet; null si nunca se descargó.
    val climaGuardado: Clima? by repositorioClima.clima.collectAsState(initial = null)

    // El último lugar detectado con la ubicación del teléfono (null si nunca).
    val lugarAuto: Lugar? by repositorioUbicacion.lugarAuto.collectAsState(initial = null)

    val ambito = rememberCoroutineScope()

    // ¿Estamos en el horario nocturno? Se recalcula cada segundo, junto con la hora.
    val enNoche = esHorarioNocturno(hora.toLocalTime(), ajustes.nocheInicioMin, ajustes.nocheFinMin)

    // Brillo deseado: el nocturno durante el horario nocturno; si no, el normal del teléfono.
    val brillo = if (enNoche) ajustes.brilloNoche else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    // LaunchedEffect(brillo): se ejecuta al inicio y cada vez que `brillo` cambia
    // (al entrar o salir del horario, o al elegir otro brillo). No cada segundo.
    LaunchedEffect(brillo) { onBrillo(brillo) }

    // Cambio automático de estilo: se revisa una vez por minuto (cuando el minuto cambia).
    val forzarModoNoche = ajustes.modoNocheAuto && enNoche
    val minutoDelDia = hora.hour * 60 + hora.minute
    // El minuto revisado la vez pasada; null recién abierta la app.
    var minutoAnterior by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(minutoDelDia) {
        if (tocaCambiarEstilo(minutoAnterior, minutoDelDia, ajustes.rotacionMin, pausado = forzarModoNoche)) {
            // Guardar el nuevo estilo basta: el pager ya se desliza solo cuando el estilo guardado cambia.
            repositorio.guardar(ajustes.copy(estilo = siguienteEstilo(ajustes.estilo)))
        }
        minutoAnterior = minutoDelDia
    }

    // ---- Ubicación y clima ----
    // Revisar dónde está el teléfono. El efecto se reinicia si cambia el interruptor
    // o el permiso; si alguno está apagado, termina sin hacer nada.
    LaunchedEffect(ajustes.ubicacionAuto, tienePermiso) {
        if (!ajustes.ubicacionAuto || !tienePermiso) return@LaunchedEffect
        var reintento = false
        while (true) {
            // Al abrir: si la última vez fue hace más de 15 min, se revisa ya.
            // Después, cada 3 horas. Tras un fallo, se reintenta (ya esperó 10 min).
            val edad = System.currentTimeMillis() - repositorioUbicacion.ultimaDeteccionMs()
            if (!reintento && edad < UBICACION_AL_ABRIR_MS) delay(INTERVALO_UBICACION_MS - edad)
            val funciono = repositorioUbicacion.detectar()
            reintento = !funciono
            if (!funciono) delay(REINTENTO_UBICACION_MS)
        }
    }

    // El lugar del clima: el detectado o el elegido a mano. null = todavía ninguno.
    // Si quitaste el permiso, tampoco se usa la última ubicación guardada.
    val lugar: Lugar? = if (ajustes.ubicacionAuto) lugarAuto.takeIf { tienePermiso } else ajustes.lugarManual
    val latitud = lugar?.let { redondearCoordenada(it.latitud) }
    val longitud = lugar?.let { redondearCoordenada(it.longitud) }

    // Actualizar el clima cada 30 minutos. Si cambia el lugar, el efecto se reinicia
    // y, como el dato guardado es de otro lugar, descarga el nuevo de inmediato.
    LaunchedEffect(latitud, longitud) {
        if (latitud == null || longitud == null) return@LaunchedEffect
        while (true) {
            // ¿Cuánto falta para que el dato de este lugar cumpla 30 minutos?
            val espera = repositorioClima.ultimaDescargaMs(latitud, longitud) +
                INTERVALO_CLIMA_MS - System.currentTimeMillis()
            if (espera > 0) delay(espera)
            // Sin internet: reintentar en 5 minutos (en vez de esperar 30).
            if (!repositorioClima.actualizar(latitud, longitud)) delay(REINTENTO_CLIMA_MS)
        }
    }

    // Solo se muestra el clima si es del lugar actual (no el de la ciudad anterior).
    val climaDelLugar = climaGuardado?.takeIf {
        latitud != null && longitud != null && it.esDe(latitud, longitud)
    }

    PantallaReloj(
        hora = hora,
        ajustes = ajustes,
        onPulsacionLarga = onPulsacionLarga,
        onCambioEstilo = { estilo ->
            // Solo guardamos si de verdad cambió (al abrir, el pager avisa la página inicial).
            if (estilo != ajustes.estilo) {
                ambito.launch { repositorio.guardar(ajustes.copy(estilo = estilo)) }
            }
        },
        forzarModoNoche = forzarModoNoche,
        clima = infoClima(climaDelLugar),
        ciudad = lugar?.nombre?.uppercase() ?: "",
        bateria = bateria.takeIf { ajustes.mostrarBateria },
    )
}
