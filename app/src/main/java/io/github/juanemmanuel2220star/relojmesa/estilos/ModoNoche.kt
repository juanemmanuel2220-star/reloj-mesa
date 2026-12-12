package io.github.juanemmanuel2220star.relojmesa.estilos

import io.github.juanemmanuel2220star.relojmesa.reloj.EstadoBateria
import io.github.juanemmanuel2220star.relojmesa.ui.IndicadorBateria
import io.github.juanemmanuel2220star.relojmesa.clima.FechaYClima
import io.github.juanemmanuel2220star.relojmesa.clima.InfoClima
import io.github.juanemmanuel2220star.relojmesa.clima.SIN_CLIMA
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em
import io.github.juanemmanuel2220star.relojmesa.reloj.fechaLarga
import io.github.juanemmanuel2220star.relojmesa.reloj.textoHoras
import io.github.juanemmanuel2220star.relojmesa.reloj.textoMinutos
import io.github.juanemmanuel2220star.relojmesa.ui.Escala
import io.github.juanemmanuel2220star.relojmesa.ui.NumeroFundido
import io.github.juanemmanuel2220star.relojmesa.ui.Outfit
import java.time.LocalDateTime

// Siempre rojo tenue, sin importar la paleta: la luz roja deslumbra menos de noche.
private val RojoNumeros = Color(0xFFB33A3A)
private val RojoTextos = Color(0xFFC85050)

/**
 * Estilo 4: Modo noche. Como el Minimalista, pero en rojo tenue y con un fundido
 * lento al cambiar los números. No usa el color de la paleta.
 */
@Composable
fun EstiloModoNoche(
    hora: LocalDateTime,
    horizontal: Boolean,
    escala: Escala,
    formato24h: Boolean,
    clima: InfoClima = SIN_CLIMA,
    bateria: EstadoBateria? = null,
) {
    val tamano = if (horizontal) 250 else 280
    val numeros = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Light,
        fontSize = escala.sp(tamano),
        fontFeatureSettings = "tnum",
        color = RojoNumeros,
    )
    // Filas de 0.9 × el tamaño de letra, igual que en el Minimalista.
    val fila = Modifier.height(escala.dp(tamano * 0.9f))
    val horas = textoHoras(hora, formato24h)
    val minutos = textoMinutos(hora)

    Box(modifier = Modifier.fillMaxSize()) {
        // Arriba: luna + "MODO NOCHE" y, debajo, la batería (en el mismo rojo tenue).
        val estiloArriba = TextStyle(
            fontFamily = Outfit,
            fontWeight = FontWeight.Normal,
            fontSize = escala.sp(16),
            letterSpacing = 0.35.em,
            color = RojoTextos,
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = escala.dp(if (horizontal) 36 else 90)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(escala.dp(12)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(escala.dp(12)),
            ) {
                Luna(tamano = escala.dp(20), color = RojoTextos)
                BasicText(text = "MODO NOCHE", style = estiloArriba)
            }
            bateria?.let {
                IndicadorBateria(it, estiloArriba.copy(letterSpacing = 0.05.em), escala.dp(14), escala.dp(8))
            }
        }

        // Centro: la hora.
        if (horizontal) {
            Row(modifier = Modifier.align(Alignment.Center).padding(bottom = escala.dp(30))) {
                NumeroFundido(horas, numeros, fila)
                BasicText(":", style = numeros, modifier = fila.wrapContentHeight(unbounded = true))
                NumeroFundido(minutos, numeros, fila)
            }
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                NumeroFundido(horas, numeros, fila)
                NumeroFundido(minutos, numeros, fila)
            }
        }

        // Abajo: fecha y clima.
        FechaYClima(
            fecha = fechaLarga(hora.toLocalDate()),
            clima = clima,
            enUnaLinea = horizontal,
            separador = "   |   ",
            tamanoIcono = escala.dp(28),
            espacio = escala.dp(8),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = escala.dp(if (horizontal) 40 else 90)),
            estilo = TextStyle(
                fontFamily = Outfit,
                fontWeight = FontWeight.Light,
                fontSize = escala.sp(26),
                color = RojoTextos,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

/**
 * Ícono de luna creciente, de línea sencilla.
 * Truco: se pinta un círculo de color y encima otro círculo NEGRO un poco corrido
 * hacia la derecha y arriba. Como el fondo es negro, lo que queda visible es la luna.
 */
@Composable
private fun Luna(tamano: Dp, color: Color) {
    Canvas(modifier = Modifier.size(tamano)) {
        val r = size.minDimension / 2
        drawCircle(color = color, radius = r, center = center)
        drawCircle(
            color = Color.Black,
            radius = r * 0.82f,
            center = Offset(center.x + r * 0.45f, center.y - r * 0.3f),
        )
    }
}
