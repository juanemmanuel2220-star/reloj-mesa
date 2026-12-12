package io.github.juanemmanuel2220star.relojmesa.estilos

import io.github.juanemmanuel2220star.relojmesa.reloj.EstadoBateria
import io.github.juanemmanuel2220star.relojmesa.ui.IndicadorBateria
import androidx.compose.ui.text.style.TextOverflow
import io.github.juanemmanuel2220star.relojmesa.clima.FechaYClima
import io.github.juanemmanuel2220star.relojmesa.clima.InfoClima
import io.github.juanemmanuel2220star.relojmesa.clima.SIN_CLIMA
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import io.github.juanemmanuel2220star.relojmesa.reloj.fechaLarga
import io.github.juanemmanuel2220star.relojmesa.reloj.textoHoras
import io.github.juanemmanuel2220star.relojmesa.reloj.textoMinutos
import io.github.juanemmanuel2220star.relojmesa.reloj.textoSegundos
import io.github.juanemmanuel2220star.relojmesa.ui.Escala
import io.github.juanemmanuel2220star.relojmesa.ui.NumeroRodillo
import io.github.juanemmanuel2220star.relojmesa.ui.Outfit
import java.time.LocalDateTime

private val GrisCiudad = Color(0xFF8A8A8A)
private val GrisInfo = Color(0xFF9A9A9A)

/**
 * Estilo 1: Minimalista.
 *
 * Todas las medidas están en "unidades del diseño" (marco de 540 de ancho en vertical
 * o 960 en horizontal) y `escala` las convierte a medidas reales.
 */
@Composable
fun EstiloMinimalista(
    hora: LocalDateTime,
    horizontal: Boolean,
    escala: Escala,
    colorReloj: Color,
    formato24h: Boolean,
    ciudad: String = "",
    clima: InfoClima = SIN_CLIMA,
    bateria: EstadoBateria? = null,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Arriba: nombre de la ciudad, con las letras separadas.
        // Arriba: la ciudad y, debajo, la batería.
        val estiloArriba = TextStyle(
            fontFamily = Outfit,
            fontWeight = FontWeight.Normal,
            fontSize = escala.sp(16),
            letterSpacing = 0.35.em,   // em = proporción del tamaño de letra
            color = GrisCiudad,
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = escala.dp(if (horizontal) 36 else 90), start = escala.dp(40), end = escala.dp(40)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(escala.dp(12)),
        ) {
            BasicText(
                text = ciudad,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,   // un nombre muy largo termina en "…"
                style = estiloArriba,
            )
            // `?.let`: solo si hay batería (null = el usuario la ocultó o Android no la dio).
            bateria?.let {
                IndicadorBateria(it, estiloArriba.copy(letterSpacing = 0.05.em), escala.dp(14), escala.dp(8))
            }
        }

        // Centro: la hora. if/else en Kotlin también puede elegir qué dibujar.
        if (horizontal) {
            HoraHorizontal(hora, formato24h, escala, colorReloj, Modifier.align(Alignment.Center))
        } else {
            HoraVertical(hora, formato24h, escala, colorReloj, Modifier.align(Alignment.Center))
        }

        // Abajo: fecha y clima (en vertical, en dos líneas; en horizontal, en una).
        val estiloInfo = TextStyle(
            fontFamily = Outfit,
            fontWeight = FontWeight.Light,
            fontSize = escala.sp(26),
            color = GrisInfo,
            textAlign = TextAlign.Center,
        )
        FechaYClima(
            fecha = fechaLarga(hora.toLocalDate()),
            clima = clima,
            enUnaLinea = horizontal,
            separador = "   |   ",
            estilo = estiloInfo,
            tamanoIcono = escala.dp(28),
            espacio = escala.dp(8),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = escala.dp(if (horizontal) 40 else 90)),
        )
    }
}

/**
 * Estilo de los números grandes.
 * tnum: pide a Outfit dígitos de ancho fijo, para que "11" y "48" midan lo mismo
 * y la hora no se mueva de lado al cambiar.
 */
private fun estiloNumeros(escala: Escala, tamano: Int, color: Color) = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.ExtraLight,
    fontSize = escala.sp(tamano),
    fontFeatureSettings = "tnum",
    color = color,
)

/**
 * "Interlineado 0.9": cada fila de números mide 0.9 × el tamaño de letra.
 *
 * La fuente Outfit, de por sí, ocupa 1.26 × su tamaño (incluye espacio para letras
 * con "colita" como la g o la p). Los dígitos no lo necesitan, así que fijamos
 * nosotros la altura de la fila y el texto se centra dentro.
 * (Probamos con `lineHeight` de TextStyle, pero en tu teléfono no tuvo efecto.)
 */
// `Modifier.altoFila`: función de extensión, como manda la convención de Compose para modificadores.
private fun Modifier.altoFila(escala: Escala, tamano: Int) = this.height(escala.dp(tamano * 0.9f))

/** Vertical: "22" arriba, "40" abajo y los segundos "· 17 ·" debajo. */
@Composable
private fun HoraVertical(hora: LocalDateTime, formato24h: Boolean, escala: Escala, color: Color, modifier: Modifier) {
    val numeros = estiloNumeros(escala, tamano = 300, color = color)
    val fila = Modifier.altoFila(escala, tamano = 300)
    // Column = pone a sus hijos uno debajo del otro.
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        NumeroRodillo(texto = textoHoras(hora, formato24h), estilo = numeros, modifier = fila)
        NumeroRodillo(texto = textoMinutos(hora), estilo = numeros, modifier = fila)
        BasicText(
            text = "·  ${textoSegundos(hora)}  ·",
            modifier = Modifier.padding(top = escala.dp(12)),
            style = TextStyle(
                fontFamily = Outfit,
                fontWeight = FontWeight.Light,
                fontSize = escala.sp(40),
                fontFeatureSettings = "tnum",
                color = color,
            ),
        )
    }
}

/** Horizontal: "22:40" en una línea, con los segundos pequeños a la derecha. */
@Composable
private fun HoraHorizontal(hora: LocalDateTime, formato24h: Boolean, escala: Escala, color: Color, modifier: Modifier) {
    val numeros = estiloNumeros(escala, tamano = 240, color = color)
    val fila = Modifier.altoFila(escala, tamano = 240)
    // Row = pone a sus hijos uno al lado del otro.
    // Horas, dos puntos y minutos van en filas de la misma altura, alineadas arriba.
    // Los segundos se alinean por la LÍNEA BASE (la línea sobre la que "se apoyan"
    // las letras) de los dos puntos, para quedar al ras de la parte baja de los números.
    Row(
        modifier = modifier.padding(bottom = escala.dp(40)),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.Center,
    ) {
        NumeroRodillo(texto = textoHoras(hora, formato24h), estilo = numeros, modifier = fila)
        BasicText(
            text = ":",
            style = numeros,
            modifier = fila.wrapContentHeight(unbounded = true).alignByBaseline(),
        )
        NumeroRodillo(texto = textoMinutos(hora), estilo = numeros, modifier = fila)
        Spacer(modifier = Modifier.width(escala.dp(18)))
        BasicText(
            text = textoSegundos(hora),
            modifier = Modifier.alignByBaseline(),
            style = TextStyle(
                fontFamily = Outfit,
                fontWeight = FontWeight.Light,
                fontSize = escala.sp(40),
                fontFeatureSettings = "tnum",
                color = color,
            ),
        )
    }
}
