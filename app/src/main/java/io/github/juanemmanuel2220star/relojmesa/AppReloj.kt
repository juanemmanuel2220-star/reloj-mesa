package io.github.juanemmanuel2220star.relojmesa

import io.github.juanemmanuel2220star.relojmesa.ui.rememberEstadoBateria
import io.github.juanemmanuel2220star.relojmesa.reloj.siguienteEstilo
import io.github.juanemmanuel2220star.relojmesa.reloj.tocaCambiarEstilo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import io.github.juanemmanuel2220star.relojmesa.ajustes.EstadoUbicacion
import io.github.juanemmanuel2220star.relojmesa.clima.INTERVALO_UBICACION_MS
import io.github.juanemmanuel2220star.relojmesa.clima.Lugar
import io.github.juanemmanuel2220star.relojmesa.clima.PERMISO_UBICACION
import io.github.juanemmanuel2220star.relojmesa.clima.REINTENTO_UBICACION_MS
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioUbicacion
import io.github.juanemmanuel2220star.relojmesa.clima.UBICACION_AL_ABRIR_MS
import io.github.juanemmanuel2220star.relojmesa.clima.esDe
import io.github.juanemmanuel2220star.relojmesa.clima.redondearCoordenada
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
    repositorioUbicacion: RepositorioUbicacion,
    reanudaciones: Int,
    onBrillo: (Float) -> Unit,
    onOrientacion: (Orientacion) -> Unit,
    onOcultarBarras: () -> Unit,
) {
    // collectAsState convierte el flujo de DataStore en un estado que Compose observa.
    // Empieza en null mientras se lee el archivo (unos milisegundos).
    val ajustesGuardados: Ajustes? by repositorio.ajustes.collectAsState(initial = null)

    val hora by rememberHoraActual()

    // La batería del teléfono; se actualiza sola cada vez que Android avisa un cambio.
    val bateria by rememberEstadoBateria()

    // El último clima guardado. Se muestra aunque no haya internet; null si nunca se descargó.
    val climaGuardado: Clima? by repositorioClima.clima.collectAsState(initial = null)

    // El último lugar detectado con la ubicación del teléfono (null si nunca).
    val lugarAuto: Lugar? by repositorioUbicacion.lugarAuto.collectAsState(initial = null)

    // ---- Permiso de ubicación ----
    // Se puede dar o quitar desde Android en cualquier momento, así que se vuelve
    // a revisar cada vez que la app regresa al frente (`reanudaciones` cambia).
    var tienePermiso by remember { mutableStateOf(repositorioUbicacion.tienePermiso()) }
    LaunchedEffect(reanudaciones) { tienePermiso = repositorioUbicacion.tienePermiso() }

    val actividad = LocalActivity.current
    val contexto = LocalContext.current
    var pedidoDesdeBoton by remember { mutableStateOf(false) }
    // rememberLauncherForActivityResult: muestra la ventana de permiso de Android
    // y, cuando el usuario contesta, llama a esta función con la respuesta.
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        tienePermiso = concedido
        // Si el usuario eligió "no volver a preguntar", Android ya no muestra la ventana
        // y contesta "no" al instante. Si lo pidió con el botón, lo llevamos a los
        // permisos de la app en Android, que es el único lugar donde puede activarlo.
        val negadoParaSiempre = !concedido &&
            actividad?.shouldShowRequestPermissionRationale(PERMISO_UBICACION) == false
        if (negadoParaSiempre && pedidoDesdeBoton) abrirPermisosDeLaApp(contexto)
        pedidoDesdeBoton = false
    }

    // Al abrir el teclado (buscador de ciudades), Android muestra la barra de estado.
    // El teclado no le quita el foco a la app, así que onWindowFocusChanged no se entera:
    // cuando el teclado se cierra (su altura vuelve a 0), escondemos las barras otra vez.
    // derivedStateOf: solo avisa cuando cambia el sí/no, no en cada cuadro de la animación.
    val teclado = WindowInsets.ime
    val densidad = LocalDensity.current
    val tecladoAbierto by remember(teclado, densidad) { derivedStateOf { teclado.getBottom(densidad) > 0 } }
    LaunchedEffect(tecladoAbierto) { if (!tecladoAbierto) onOcultarBarras() }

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

    // ---- Ubicación y clima ----
    // La primera vez que se abre la app, se pregunta por el permiso (una sola vez).
    LaunchedEffect(ajustes.ubicacionAuto) {
        if (ajustes.ubicacionAuto && !repositorioUbicacion.tienePermiso() &&
            !repositorioUbicacion.permisoPreguntado()
        ) {
            repositorioUbicacion.marcarPermisoPreguntado()
            pedirPermiso.launch(PERMISO_UBICACION)
        }
    }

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
            clima = infoClima(climaDelLugar),
            ciudad = lugar?.nombre?.uppercase() ?: "",
            bateria = bateria.takeIf { ajustes.mostrarBateria },
        )
        HojaAjustes(
            visible = hojaAbierta,
            ajustes = ajustes,
            hora = hora,
            estilosDisponibles = ESTILOS_DISPONIBLES,
            ubicacion = EstadoUbicacion(lugarAuto, tienePermiso),
            onPermitirUbicacion = {
                pedidoDesdeBoton = true
                pedirPermiso.launch(PERMISO_UBICACION)
            },
            // Referencia a una función `suspend` del repositorio: la hoja la llama al buscar.
            onBuscarCiudad = repositorioUbicacion::buscar,
            onCambio = { nuevos -> ambito.launch { repositorio.guardar(nuevos) } },
            onCerrar = { hojaAbierta = false },
        )
    }
}

/** Abre la pantalla de Android con los permisos de esta app. */
private fun abrirPermisosDeLaApp(contexto: Context) {
    val intento = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", contexto.packageName, null),
    )
    contexto.startActivity(intento)
}
