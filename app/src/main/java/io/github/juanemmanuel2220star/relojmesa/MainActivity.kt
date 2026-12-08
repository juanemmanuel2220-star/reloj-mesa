package io.github.juanemmanuel2220star.relojmesa

import android.graphics.Color as ColorAndroid
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * La única pantalla de la app.
 *
 * Una Activity es "una ventana" de Android. El sistema la crea y llama a sus
 * funciones en ciertos momentos (al abrirse, al recibir el foco, etc.).
 * Nosotros heredamos de ComponentActivity y sobrescribimos (override) las que nos interesan.
 */
class MainActivity : ComponentActivity() {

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
            PantallaInicial()
        }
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

    /** Modo inmersivo: esconde la barra de estado (arriba) y la de navegación (abajo). */
    private fun ocultarBarrasDelSistema() {
        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.hide(WindowInsetsCompat.Type.systemBars())
        // Si deslizas desde un borde, las barras aparecen un momento y se vuelven a esconder.
        controlador.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

/**
 * Lo que se ve en la fase 1: fondo negro y un texto pequeño para comprobar que funciona.
 *
 * @Composable marca una función que DESCRIBE la interfaz. No devuelve nada:
 * al ejecutarse, "emite" elementos en pantalla. Compose la vuelve a llamar sola
 * cuando cambian los datos que usa (eso lo veremos con el reloj).
 */
@Composable
fun PantallaInicial() {
    // Box = una caja que apila a sus hijos. Aquí ocupa toda la pantalla y es negra.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,   // centra lo que tiene dentro
    ) {
        BasicText(
            text = "Reloj de mesa · fase 1",
            style = TextStyle(color = Color(0xFF8A8A8A), fontSize = 16.sp),
        )
    }
}
