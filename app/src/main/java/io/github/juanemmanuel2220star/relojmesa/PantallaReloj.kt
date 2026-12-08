package io.github.juanemmanuel2220star.relojmesa

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.juanemmanuel2220star.relojmesa.ajustes.Ajustes
import io.github.juanemmanuel2220star.relojmesa.ajustes.EstiloReloj
import io.github.juanemmanuel2220star.relojmesa.estilos.EstiloMinimalista
import io.github.juanemmanuel2220star.relojmesa.ui.Escala
import io.github.juanemmanuel2220star.relojmesa.ui.colorPorId
import java.time.LocalDateTime
import kotlin.math.min

/** Los estilos que ya existen. Cada fase agrega el suyo. */
val ESTILOS_DISPONIBLES: Set<EstiloReloj> = setOf(EstiloReloj.MINIMALISTA)

/**
 * La pantalla del reloj: mide la pantalla, decide si está vertical u horizontal,
 * calcula la escala y dibuja el estilo elegido.
 *
 * Una pulsación larga en cualquier parte llama a `onPulsacionLarga` (abre los ajustes).
 */
@Composable
fun PantallaReloj(
    hora: LocalDateTime,
    ajustes: Ajustes,
    onPulsacionLarga: () -> Unit,
) {
    // Vibración corta del sistema, para confirmar la pulsación larga (no necesita permisos).
    val vibracion = LocalHapticFeedback.current

    // BoxWithConstraints es una Box que además nos dice cuánto espacio tiene
    // (maxWidth, maxHeight). Con eso sabemos la orientación y la escala.
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            // pointerInput recibe los toques. detectTapGestures distingue un toque
            // corto de uno largo (~0.5 s sin mover el dedo).
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        vibracion.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPulsacionLarga()
                    },
                )
            },
    ) {
        val horizontal = maxWidth > maxHeight

        // Tamaño del marco de diseño según la orientación.
        val anchoDiseno = if (horizontal) 960f else 540f
        val altoDiseno = if (horizontal) 540f else 960f

        // Cuántos dp vale una unidad del diseño. Usamos el menor de los dos factores
        // para que todo quepa aunque la pantalla no sea exactamente 16:9.
        val dpPorUnidad = min(maxWidth.value / anchoDiseno, maxHeight.value / altoDiseno)
        val escala = Escala(dpPorUnidad, LocalDensity.current)
        val colorReloj = colorPorId(ajustes.colorId).color

        // `when` es como un switch de C, pero sin "break" y puede devolver valores.
        // Mientras un estilo no exista, se muestra el Minimalista.
        when (ajustes.estilo) {
            else -> EstiloMinimalista(
                hora = hora,
                horizontal = horizontal,
                escala = escala,
                colorReloj = colorReloj,
                formato24h = ajustes.formato24h,
            )
        }
    }
}
