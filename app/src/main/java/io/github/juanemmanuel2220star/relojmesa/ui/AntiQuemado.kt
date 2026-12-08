package io.github.juanemmanuel2220star.relojmesa.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import io.github.juanemmanuel2220star.relojmesa.reloj.SIN_DESPLAZAMIENTO
import io.github.juanemmanuel2220star.relojmesa.reloj.siguienteDesplazamiento
import kotlin.random.Random

/** Cuánto tarda en deslizarse a la nueva posición. Lento a propósito: no se nota. */
private const val DURACION_DESLIZAMIENTO_MS = 3000

/**
 * Modificador que mueve el contenido un poco cada vez que cambia `minuto`.
 *
 * `Modifier.algo()` con `fun Modifier.algo()` es una "función de extensión":
 * le agrega una función nueva a un tipo que no es nuestro, sin modificarlo.
 * En C sería una función normal que recibe el modificador como primer argumento.
 */
@Composable
fun Modifier.antiQuemado(minuto: Int): Modifier {
    var objetivo by remember { mutableStateOf(SIN_DESPLAZAMIENTO) }

    // Cada minuto nuevo, un paso más del recorrido aleatorio.
    LaunchedEffect(minuto) {
        objetivo = siguienteDesplazamiento(objetivo, Random.Default)
    }

    // La posición dibujada persigue al objetivo en 3 s, con arranque y frenado suaves.
    val x = animateFloatAsState(objetivo.x, tween(DURACION_DESLIZAMIENTO_MS, easing = FastOutSlowInEasing), label = "x")
    val y = animateFloatAsState(objetivo.y, tween(DURACION_DESLIZAMIENTO_MS, easing = FastOutSlowInEasing), label = "y")

    // graphicsLayer solo MUEVE la imagen ya dibujada: no vuelve a calcular el reloj.
    // Los valores se leen DENTRO de la lambda, así cada cuadro de la animación
    // solo redibuja (barato) y no recompone toda la pantalla.
    return this.graphicsLayer {
        translationX = x.value.dp.toPx()
        translationY = y.value.dp.toPx()
    }
}
