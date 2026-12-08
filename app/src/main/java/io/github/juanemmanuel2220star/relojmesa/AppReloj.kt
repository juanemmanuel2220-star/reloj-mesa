package io.github.juanemmanuel2220star.relojmesa

import io.github.juanemmanuel2220star.relojmesa.reloj.siguienteEstilo
import io.github.juanemmanuel2220star.relojmesa.reloj.tocaCambiarEstilo
import android.view.WindowManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.juanemmanuel2220star.relojmesa.ajustes.Ajustes
import io.github.juanemmanuel2220star.relojmesa.ajustes.HojaAjustes
import io.github.juanemmanuel2220star.relojmesa.ajustes.Orientacion
import io.github.juanemmanuel2220star.relojmesa.ajustes.RepositorioAjustes
import io.github.juanemmanuel2220star.relojmesa.clima.Clima
import io.github.juanemmanuel2220star.relojmesa.clima.INTERVALO_CLIMA_MS
import io.github.juanemmanuel2220star.relojmesa.clima.REINTENTO_CLIMA_MS
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioClima
import io.github.juanemmanuel2220star.relojmesa.clima.infoClima
import io.github.juanemmanuel2220star.relojmesa.reloj.esHorarioNocturno
import io.github.juanemmanuel2220star.relojmesa.reloj.rememberHoraActual
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * La app completa: el reloj, la hoja de ajustes encima y el guardado de ajustes.
 *
 * El flujo de datos va en un solo sentido:
 *   DataStore → ajustes → pantalla  →  (el usuario toca algo)  →  guardar en DataStore → ...
 * La pantalla nunca cambia los ajustes "a mano": los guarda, y el nuevo valor
 * regresa solo desde DataStore. Así siempre se ve lo que está guardado.
 */
@Composable
fun AppReloj(
    repositorio: RepositorioAjustes,
    repositorioClima: RepositorioClima,
    onBrillo: (Float) -> Unit,
    onOrientacion: (Orientacion) -> Unit,
) {
    // collectAsState convierte el flujo de DataStore en un estado que Compose observa.
    // Empieza en null mientras se lee el archivo (unos milisegundos).
    val ajustesGuardados: Ajustes? by repositorio.ajustes.collectAsState(initial = null)

    val hora by rememberHoraActual()

    // El último clima guardado. Se muestra aunque no haya internet; null si nunca se descargó.
    val climaGuardado: Clima? by repositorioClima.clima.collectAsState(initial = null)

    // Actualizar el clima cada 30 minutos mientras la app esté abierta.
    // LaunchedEffect(Unit): se lanza una sola vez y vive mientras viva la pantalla.
    LaunchedEffect(Unit) {
        while (true) {
            // ¿Cuánto falta para que el dato guardado cumpla 30 minutos?
            // Si la app se acaba de abrir con un dato reciente, no se descarga de nuevo.
            val espera = repositorioClima.ultimaDescargaMs() + INTERVALO_CLIMA_MS - System.currentTimeMillis()
            if (espera > 0) delay(espera)
            val funciono = repositorioClima.actualizar()
            // Sin internet: reintentar en 5 minutos (en vez de esperar 30).
            if (!funciono) delay(REINTENTO_CLIMA_MS)
        }
    }

    // ¿Está abierta la hoja? rememberSaveable lo recuerda aunque gires el teléfono
    // (al girar, Android vuelve a crear la pantalla desde cero).
    var hojaAbierta by rememberSaveable { mutableStateOf(false) }

    // Un "ámbito" para lanzar corrutinas desde la interfaz: aquí, para guardar.
    // Si la pantalla se destruye, las corrutinas pendientes se cancelan solas.
    val ambito = rememberCoroutineScope()

    // Mientras no se hayan leído los ajustes, no dibujamos nada (la ventana ya es negra).
    // `?: return` = "si es nulo, sal de la función aquí".
    val ajustes = ajustesGuardados ?: return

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

    // Orientación: se aplica al abrir y cada vez que cambia el ajuste.
    LaunchedEffect(ajustes.orientacion) { onOrientacion(ajustes.orientacion) }

    Box(modifier = Modifier.fillMaxSize()) {
        PantallaReloj(
            hora = hora,
            ajustes = ajustes,
            onPulsacionLarga = { hojaAbierta = true },
            onCambioEstilo = { estilo ->
                // Solo guardamos si de verdad cambió (al abrir, el pager avisa la página inicial).
                if (estilo != ajustes.estilo) {
                    ambito.launch { repositorio.guardar(ajustes.copy(estilo = estilo)) }
                }
            },
            forzarModoNoche = forzarModoNoche,
            clima = infoClima(climaGuardado),
        )
        HojaAjustes(
            visible = hojaAbierta,
            ajustes = ajustes,
            hora = hora,
            estilosDisponibles = ESTILOS_DISPONIBLES,
            onCambio = { nuevos -> ambito.launch { repositorio.guardar(nuevos) } },
            onCerrar = { hojaAbierta = false },
        )
    }
}
