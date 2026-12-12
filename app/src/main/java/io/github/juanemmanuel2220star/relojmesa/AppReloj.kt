package io.github.juanemmanuel2220star.relojmesa

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import io.github.juanemmanuel2220star.relojmesa.ajustes.EstadoUbicacion
import io.github.juanemmanuel2220star.relojmesa.clima.Lugar
import io.github.juanemmanuel2220star.relojmesa.clima.PERMISO_UBICACION
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioUbicacion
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
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioClima
import io.github.juanemmanuel2220star.relojmesa.reloj.rememberHoraActual
import kotlinx.coroutines.launch

/**
 * La app completa: el reloj, la hoja de ajustes encima y el guardado de ajustes.
 *
 * El flujo de datos va en un solo sentido:
 *   DataStore → ajustes → pantalla  →  (el usuario toca algo)  →  guardar en DataStore → ...
 * La pantalla nunca cambia los ajustes "a mano": los guarda, y el nuevo valor
 * regresa solo desde DataStore. Así siempre se ve lo que está guardado.
 *
 * El reloj en sí (clima, ubicación, brillo, cambio de estilo) está en RelojEnVivo,
 * que también usa el protector de pantalla. Aquí queda solo lo que necesita una
 * pantalla "de verdad": la ventana del permiso, el teclado, la hoja y la orientación.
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

    // El último lugar detectado con la ubicación del teléfono (null si nunca); lo muestra la hoja.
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

    // La primera vez que se abre la app, se pregunta por el permiso de ubicación (una sola vez).
    LaunchedEffect(ajustes.ubicacionAuto) {
        if (ajustes.ubicacionAuto && !repositorioUbicacion.tienePermiso() &&
            !repositorioUbicacion.permisoPreguntado()
        ) {
            repositorioUbicacion.marcarPermisoPreguntado()
            pedirPermiso.launch(PERMISO_UBICACION)
        }
    }

    // Orientación: se aplica al abrir y cada vez que cambia el ajuste.
    LaunchedEffect(ajustes.orientacion) { onOrientacion(ajustes.orientacion) }

    Box(modifier = Modifier.fillMaxSize()) {
        RelojEnVivo(
            hora = hora,
            ajustes = ajustes,
            repositorio = repositorio,
            repositorioClima = repositorioClima,
            repositorioUbicacion = repositorioUbicacion,
            tienePermiso = tienePermiso,
            onBrillo = onBrillo,
            onPulsacionLarga = { hojaAbierta = true },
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
