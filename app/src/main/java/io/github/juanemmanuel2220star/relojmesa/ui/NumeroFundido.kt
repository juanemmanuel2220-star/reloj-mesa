package io.github.juanemmanuel2220star.relojmesa.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle

/** Duración del fundido del modo noche. */
private const val DURACION_FUNDIDO_MS = 1200

/**
 * Un número que, al cambiar, hace un fundido suave: el viejo se desvanece
 * mientras el nuevo aparece en el mismo lugar (1.2 s).
 *
 * Solo usa opacidad: Modifier.blur no funciona en Android 8.
 * Crossfade es como AnimatedContent, pero ya trae el fundido listo.
 * Igual que NumeroRodillo, acepta un `Modifier.height(...)` para fijar la fila.
 */
@Composable
fun NumeroFundido(texto: String, estilo: TextStyle, modifier: Modifier = Modifier) {
    Crossfade(
        targetState = texto,
        modifier = modifier,
        animationSpec = tween(DURACION_FUNDIDO_MS),
        label = "fundido",
    ) { valor ->
        BasicText(
            text = valor,
            style = estilo,
            modifier = Modifier.wrapContentHeight(unbounded = true),
        )
    }
}
