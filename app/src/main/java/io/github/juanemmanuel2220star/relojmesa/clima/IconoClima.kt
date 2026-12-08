package io.github.juanemmanuel2220star.relojmesa.clima

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ícono de línea sencillo (solo contorno), dibujado en un Canvas de 24×24 unidades.
 * Hechos a mano para no agregar una biblioteca de íconos.
 */
@Composable
fun IconoClima(tipo: TipoIcono, color: Color, tamano: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(tamano)) {
        val u = size.minDimension / 24f              // píxeles por unidad
        val trazo = Stroke(width = 1.6f * u, cap = StrokeCap.Round)
        when (tipo) {
            TipoIcono.SOL -> {
                // Círculo al centro y 8 rayos alrededor.
                drawCircle(color, radius = 4.5f * u, center = center, style = trazo)
                for (i in 0 until 8) {
                    val angulo = Math.toRadians(i * 45.0)
                    val dx = cos(angulo).toFloat()
                    val dy = sin(angulo).toFloat()
                    drawLine(
                        color,
                        start = Offset(center.x + dx * 8f * u, center.y + dy * 8f * u),
                        end = Offset(center.x + dx * 10.5f * u, center.y + dy * 10.5f * u),
                        strokeWidth = trazo.width,
                        cap = StrokeCap.Round,
                    )
                }
            }
            TipoIcono.LUNA -> {
                // Luna creciente: un círculo MENOS otro círculo corrido (resta de figuras).
                val luna = Path().apply {
                    op(
                        circulo(12f * u, 12f * u, 8.5f * u),
                        circulo(16.5f * u, 8.5f * u, 7.5f * u),
                        PathOperation.Difference,
                    )
                }
                drawPath(luna, color, style = trazo)
            }
            TipoIcono.NUBE -> {
                // Nube: tres círculos y un rectángulo UNIDOS en una sola figura.
                var nube = circulo(8f * u, 14f * u, 4.5f * u)
                for (pieza in listOf(
                    circulo(13f * u, 10.5f * u, 5.5f * u),
                    circulo(17.5f * u, 14.5f * u, 4f * u),
                    Path().apply { addRect(Rect(8f * u, 14.5f * u, 17.5f * u, 18.5f * u)) },
                )) {
                    nube = Path().apply { op(nube, pieza, PathOperation.Union) }
                }
                drawPath(nube, color, style = trazo)
            }
        }
    }
}

/** Un círculo como figura (Path), para poder sumarlo o restarlo con otras. */
private fun circulo(cx: Float, cy: Float, r: Float) = Path().apply {
    addOval(Rect(center = Offset(cx, cy), radius = r))
}

/**
 * Ícono + "14° Despejado" en una fila. Si no hay datos, solo "--°".
 * Lo usan el Minimalista, las Tarjetas y el Modo noche.
 */
@Composable
fun TextoClima(clima: InfoClima, estilo: TextStyle, tamanoIcono: Dp, espacio: Dp) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(espacio),
    ) {
        // `?.let`: solo dibuja el ícono si hay uno.
        clima.icono?.let { IconoClima(it, estilo.color, tamanoIcono) }
        val texto = if (clima.descripcion.isEmpty()) clima.temperatura
        else "${clima.temperatura} ${clima.descripcion}"
        BasicText(text = texto, style = estilo)
        // Crédito de Open-Meteo junto a sus datos (lo pide su licencia CC BY 4.0).
        // Solo si hay datos: con "--°" no se muestra nada de ellos.
        if (clima.icono != null) {
            BasicText(text = "· $CREDITO_CLIMA", style = estiloCredito(estilo))
        }
    }
}

/** Nombre del proveedor del clima, para el crédito junto a los datos. */
const val CREDITO_CLIMA = "Open-Meteo"

/** El crédito va más chico y más tenue que el texto del clima, para no distraer. */
fun estiloCredito(estilo: TextStyle): TextStyle = estilo.copy(
    fontSize = estilo.fontSize * 0.7f,
    color = estilo.color.copy(alpha = 0.55f),
)

/**
 * Bloque de abajo de los estilos: la fecha y el clima.
 * - En una línea: "Lunes, 7 de diciembre   |   ☾ 14° Despejado"
 * - En dos líneas: la fecha arriba y el clima debajo.
 */
@Composable
fun FechaYClima(
    fecha: String,
    clima: InfoClima,
    enUnaLinea: Boolean,
    separador: String,
    estilo: TextStyle,
    tamanoIcono: Dp,
    espacio: Dp,
    modifier: Modifier = Modifier,
) {
    if (enUnaLinea) {
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            BasicText(text = fecha + separador, style = estilo)
            TextoClima(clima, estilo, tamanoIcono, espacio)
        }
    } else {
        Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            BasicText(text = fecha, style = estilo)
            TextoClima(clima, estilo, tamanoIcono, espacio)
        }
    }
}
