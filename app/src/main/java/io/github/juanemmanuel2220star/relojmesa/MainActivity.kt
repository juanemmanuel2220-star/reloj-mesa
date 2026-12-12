package io.github.juanemmanuel2220star.relojmesa

import android.graphics.Color as ColorAndroid
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.juanemmanuel2220star.relojmesa.ajustes.Orientacion
import io.github.juanemmanuel2220star.relojmesa.ajustes.RepositorioAjustes
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioClima
import io.github.juanemmanuel2220star.relojmesa.clima.RepositorioUbicacion

/**
 * La única pantalla de la app.
 *
 * Una Activity es "una ventana" de Android. El sistema la crea y llama a sus
 * funciones en ciertos momentos (al abrirse, al recibir el foco, etc.).
 * Nosotros heredamos de ComponentActivity y sobrescribimos (override) las que nos interesan.
 */
class MainActivity : ComponentActivity() {

    // `by lazy` = se crea la primera vez que se usa, y después se reutiliza el mismo.
    // applicationContext vive mientras viva la app (no solo esta pantalla).
    private val repositorio by lazy { RepositorioAjustes(applicationContext) }
    private val repositorioClima by lazy { RepositorioClima(applicationContext) }
    private val repositorioUbicacion by lazy { RepositorioUbicacion(applicationContext) }

    // Cuántas veces la app ha vuelto al frente. Es un "estado" de Compose: cuando cambia,
    // AppReloj se entera y revisa otra vez el permiso de ubicación (quizá lo diste en Android).
    private var reanudaciones by mutableIntStateOf(0)

    // El sistema llama a onCreate una vez, cuando crea la ventana.
    // Es como el main() de esta pantalla.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)   // primero, lo que hace la clase base

        // Dibujar "de borde a borde": el contenido ocupa también la zona de las barras.
        // Así, cuando las barras aparecen o se esconden, el reloj no salta de lugar.
        // Las barras, si aparecen, son negras.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ColorAndroid.BLACK),
            navigationBarStyle = SystemBarStyle.dark(ColorAndroid.BLACK),
        )

        mantenerPantallaEncendida()
        mostrarSobrePantallaDeBloqueo()

        // A partir de aquí, Compose dibuja la interfaz.
        setContent {
            // `::aplicarBrillo` = una referencia a la función (como un puntero a función en C).
            AppReloj(
                repositorio = repositorio,
                repositorioClima = repositorioClima,
                repositorioUbicacion = repositorioUbicacion,
                reanudaciones = reanudaciones,
                onBrillo = ::aplicarBrillo,
                onOrientacion = ::aplicarOrientacion,
                onOcultarBarras = ::ocultarBarrasDelSistema,
            )
        }
    }

    // Se llama cada vez que la app vuelve al frente (también al abrirla).
    override fun onResume() {
        super.onResume()
        reanudaciones++
    }

    // Se llama cuando la ventana gana o pierde el foco (por ejemplo, al cerrar
    // el panel de notificaciones o al volver de la pantalla de bloqueo).
    // Cada vez que volvemos a tener el foco, escondemos otra vez las barras.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) ocultarBarrasDelSistema()
    }

    /** Evita que la pantalla se apague sola mientras la app está abierta. */
    private fun mantenerPantallaEncendida() {
        // Es una "bandera" (flag) de la ventana: un bit que se prende,
        // igual que en C haces  flags |= KEEP_SCREEN_ON.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    /**
     * Permite ver el reloj sin desbloquear: si apagas la pantalla con el botón
     * y la vuelves a prender, aparece el reloj encima de la pantalla de bloqueo.
     */
    private fun mostrarSobrePantallaDeBloqueo() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            // Android 8.1 (API 27) o más nuevo: la forma moderna.
            setShowWhenLocked(true)
        } else {
            // Android 8.0 (API 26), tu S7 Edge: la forma antigua, con una bandera.
            // Google la marcó como "obsoleta" (deprecated) porque ya existe la de arriba,
            // pero en API 26 es la única que hay. @Suppress calla ese aviso aquí.
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
    }

    /**
     * Brillo de ESTA ventana (no cambia el ajuste de brillo del teléfono).
     * - Un valor de 0.0 a 1.0 fija el brillo mientras la app está al frente.
     * - BRIGHTNESS_OVERRIDE_NONE (-1) devuelve el control al brillo normal del teléfono.
     * No necesita permisos. Al salir de la app, el teléfono vuelve a su brillo de siempre.
     */
    private fun aplicarBrillo(valor: Float) {
        // `attributes` son los parámetros de la ventana. Se copian, se cambian y se vuelven a asignar.
        val parametros = window.attributes
        if (parametros.screenBrightness != valor) {
            parametros.screenBrightness = valor
            window.attributes = parametros
        }
    }

    /**
     * Orientación de la pantalla según el ajuste.
     * - Automática: sigue el sensor en las 4 direcciones, aunque el giro automático
     *   del teléfono esté bloqueado (un reloj de mesa debe girar solo).
     * - Vertical / Horizontal: fija, pero se voltea 180° si pones el teléfono al revés
     *   (útil en un soporte, para elegir de qué lado queda el cable).
     */
    private fun aplicarOrientacion(orientacion: Orientacion) {
        val deseada = when (orientacion) {
            Orientacion.AUTOMATICA -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
            Orientacion.VERTICAL -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            Orientacion.HORIZONTAL -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        // Solo si cambia: pedir la misma orientación otra vez no hace nada útil.
        if (requestedOrientation != deseada) requestedOrientation = deseada
    }

    /** Modo inmersivo: esconde la barra de estado (arriba) y la de navegación (abajo). */
    private fun ocultarBarrasDelSistema() {
        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.hide(WindowInsetsCompat.Type.systemBars())
        // Si deslizas desde un borde, las barras aparecen un momento y se vuelven a esconder.
        controlador.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
