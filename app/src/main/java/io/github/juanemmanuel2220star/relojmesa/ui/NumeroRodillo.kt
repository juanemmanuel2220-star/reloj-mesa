package io.github.juanemmanuel2220star.relojmesa.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset

/** Duración del efecto rodillo, en milisegundos. */
private const val DURACION_RODILLO_MS = 550

/**
 * Un número que, al cambiar, hace el "efecto rodillo":
 * el número viejo sube y se desvanece, y el nuevo entra desde abajo.
 *
 * AnimatedContent se encarga de todo: cuando `texto` cambia, dibuja durante
 * 550 ms los dos (el viejo saliendo y el nuevo entrando) y luego solo el nuevo.
 * La primera vez que aparece no hay animación.
 *
 * Para fijar la altura de la fila, pásale un `Modifier.height(...)`: el texto
 * se centra dentro y lo que sobre de la fuente queda recortado (es espacio vacío).
 */
@Composable
fun NumeroRodillo(
    texto: String,
    estilo: TextStyle,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = texto,
        // clipToBounds recorta lo que se sale de la caja, como la ventanita
        // de un contador mecánico: los números "desaparecen" por el borde.
        modifier = modifier.clipToBounds(),
        contentAlignment = Alignment.Center,
        // transitionSpec es una LAMBDA: un bloque de código que AnimatedContent
        // ejecuta cada vez que cambia el texto, para saber cómo animar.
        transitionSpec = {
            // FastOutSlowIn: arranca rápido y frena suave al final.
            val movimiento = tween<IntOffset>(DURACION_RODILLO_MS, easing = FastOutSlowInEasing)
            val opacidad = tween<Float>(DURACION_RODILLO_MS, easing = FastOutSlowInEasing)

            // Entra: desde una altura completa hacia abajo (alto → 0) y aparece.
            val entrada = slideInVertically(movimiento) { alto -> alto } + fadeIn(opacidad)
            // Sale: hacia arriba (0 → -alto) y se desvanece.
            val salida = slideOutVertically(movimiento) { alto -> -alto } + fadeOut(opacidad)

            entrada togetherWith salida   // las dos a la vez
        },
        label = "rodillo",
    ) { valor ->
        // Lo que se dibuja para cada valor (el viejo y el nuevo, durante la animación).
        // wrapContentHeight(unbounded = true): el texto puede medir más que la fila
        // y se queda centrado en ella (en vez de aplastarse o pegarse arriba).
        BasicText(
            text = valor,
            style = estilo,
            modifier = Modifier.wrapContentHeight(unbounded = true),
        )
    }
}
