package io.github.juanemmanuel2220star.relojmesa

import android.service.dreams.DreamService
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import io.github.juanemmanuel2220star.relojmesa.ajustes.RepositorioAjustes
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioClima
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioUbicacion
import io.github.juanemmanuel2220star.relojmesa.reloj.rememberHoraActual

/**
 * El reloj como PROTECTOR DE PANTALLA de Android (en inglés, "screen saver" o "Daydream").
 *
 * Si lo eliges en Ajustes de Android → Pantalla → Protector de pantalla, el teléfono
 * muestra el reloj solo, cuando se está cargando y la pantalla se iba a apagar.
 * Funciona en cualquier Android (desde la 4.2), no solo en el S7.
 *
 * Una app normal NO puede ser el "Always On Display" del fabricante: ese modo vive dentro
 * del sistema y usa un modo de bajo consumo de la pantalla que solo el sistema controla.
 * El protector de pantalla es lo más parecido que Android nos permite.
 *
 * Un DreamService es un "servicio" (no una Activity), así que no trae de fábrica dos cosas
 * que Compose necesita: un ciclo de vida (LifecycleOwner) y un lugar donde guardar
 * estado (SavedStateRegistryOwner). Esta clase las implementa ella misma.
 * En C sería como llenar a mano una struct de punteros a función que otra biblioteca espera.
 */
class ProtectorPantalla : DreamService(), LifecycleOwner, SavedStateRegistryOwner {

    // El ciclo de vida: CREATED → STARTED → RESUMED ... → DESTROYED. Lo avanzamos a mano.
    private val registroCiclo = LifecycleRegistry(this)
    private val controladorEstado = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = registroCiclo
    override val savedStateRegistry: SavedStateRegistry get() = controladorEstado.savedStateRegistry

    private val repositorio by lazy { RepositorioAjustes(applicationContext) }
    private val repositorioClima by lazy { RepositorioClima(applicationContext) }
    private val repositorioUbicacion by lazy { RepositorioUbicacion(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        controladorEstado.performRestore(null)   // no hay estado anterior que recuperar
        registroCiclo.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    // Se llama cuando la ventana del protector ya existe: aquí se arma lo que se ve.
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false   // tocar la pantalla cierra el protector (como cualquier otro)
        isFullscreen = true     // sin barra de estado ni de navegación
        isScreenBright = true   // no lo atenúa el sistema; el brillo nocturno lo pone el reloj

        // Compose busca el ciclo de vida subiendo por las vistas; lo colgamos de la raíz.
        window.decorView.setViewTreeLifecycleOwner(this)
        window.decorView.setViewTreeSavedStateRegistryOwner(this)

        setContentView(ComposeView(this).apply {
            setContent {
                val ajustes by repositorio.ajustes.collectAsState(initial = null)
                val hora by rememberHoraActual()
                // Aquí no hay ventana para pedir el permiso de ubicación:
                // se usa si ya lo diste en la app; si no, la ciudad elegida a mano.
                val ajustesLeidos = ajustes ?: return@setContent
                RelojEnVivo(
                    hora = hora,
                    ajustes = ajustesLeidos,
                    repositorio = repositorio,
                    repositorioClima = repositorioClima,
                    repositorioUbicacion = repositorioUbicacion,
                    tienePermiso = repositorioUbicacion.tienePermiso(),
                    onBrillo = ::aplicarBrillo,
                    onPulsacionLarga = {},   // no interactivo: el primer toque ya lo cierra
                )
            }
        })
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        registroCiclo.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onDreamingStopped() {
        registroCiclo.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        super.onDreamingStopped()
    }

    override fun onDestroy() {
        // DESTROYED cancela las corrutinas del reloj (clima, ubicación) y quita el aviso de batería.
        registroCiclo.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    /** El mismo brillo nocturno que la app: solo en la ventana del protector. */
    private fun aplicarBrillo(valor: Float) {
        val parametros = window.attributes
        if (parametros.screenBrightness != valor) {
            parametros.screenBrightness = valor
            window.attributes = parametros
        }
    }
}
