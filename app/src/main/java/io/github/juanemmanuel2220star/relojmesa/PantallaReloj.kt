package io.github.juanemmanuel2220star.relojmesa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import io.github.juanemmanuel2220star.relojmesa.estilos.EstiloMinimalista
import io.github.juanemmanuel2220star.relojmesa.reloj.rememberHoraActual
import io.github.juanemmanuel2220star.relojmesa.ui.Escala
import kotlin.math.min

/** Color del reloj mientras no hay ajustes (llegan en la fase 3): ámbar. */
private val ColorRelojPorDefecto = Color(0xFFFFB547)

/**
 * La pantalla principal: mide la pantalla, decide si está vertical u horizontal,
 * calcula la escala y dibuja el estilo.
 */
@Composable
fun PantallaReloj() {
    // `by` = "delegado": `hora` se lee como un valor normal, pero por dentro lee el
    // State del ticker. Cada segundo, al cambiar, Compose redibuja lo que usa `hora`.
    val hora by rememberHoraActual()

    // BoxWithConstraints es una Box que además nos dice cuánto espacio tiene
    // (maxWidth, maxHeight). Con eso sabemos la orientación y la escala.
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        val horizontal = maxWidth > maxHeight

        // Tamaño del marco de diseño según la orientación.
        val anchoDiseno = if (horizontal) 960f else 540f
        val altoDiseno = if (horizontal) 540f else 960f

        // Cuántos dp vale una unidad del diseño. Usamos el menor de los dos factores
        // para que todo quepa aunque la pantalla no sea exactamente 16:9.
        val dpPorUnidad = min(maxWidth.value / anchoDiseno, maxHeight.value / altoDiseno)
        val escala = Escala(dpPorUnidad, LocalDensity.current)

        EstiloMinimalista(
            hora = hora,
            horizontal = horizontal,
            escala = escala,
            colorReloj = ColorRelojPorDefecto,
        )
    }
}
