package io.github.juanemmanuel2220star.relojmesa.estilos

import io.github.juanemmanuel2220star.relojmesa.reloj.EstadoBateria
import io.github.juanemmanuel2220star.relojmesa.ui.IndicadorBateria
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.fillMaxWidth
import io.github.juanemmanuel2220star.relojmesa.clima.CREDITO_CLIMA
import io.github.juanemmanuel2220star.relojmesa.clima.estiloCredito
import io.github.juanemmanuel2220star.relojmesa.clima.InfoClima
import io.github.juanemmanuel2220star.relojmesa.clima.SIN_CLIMA
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em
import io.github.juanemmanuel2220star.relojmesa.reloj.fechaAbreviada
import io.github.juanemmanuel2220star.relojmesa.reloj.rememberParpadeo
import io.github.juanemmanuel2220star.relojmesa.reloj.textoHoras
import io.github.juanemmanuel2220star.relojmesa.reloj.textoMinutos
import io.github.juanemmanuel2220star.relojmesa.ui.Escala
import io.github.juanemmanuel2220star.relojmesa.ui.ShareTechMono
import io.github.juanemmanuel2220star.relojmesa.ui.colorPorId
import java.time.LocalDateTime

/** Duración de la transición de color de cada segmento al cambiar un número. */
private const val DURACION_SEGMENTO_MS = 400

/** Tamaño de los dígitos respecto a la geometría de 140×280 (en unidades del diseño). */
private const val TAMANO_DIGITO = 1.1f

/** Los cuatro colores del estilo. */
data class ColoresSegmentos(
    val encendido: Color,
    val glow: Color,
    val apagado: Color,
    val etiqueta: Color,
)

/**
 * Colores según el color elegido en la paleta.
 * Ámbar y blanco tienen colores de diseño propios; para los demás:
 * apagado = el color al 10 % sobre negro, glow = el color al 50 % de opacidad.
 * `lerp(a, b, t)` mezcla dos colores: t = 0 da a, t = 1 da b, t = 0.1 da "10 % de b".
 */
fun coloresSegmentos(colorId: String): ColoresSegmentos = when (colorId) {
    "ambar" -> ColoresSegmentos(
        encendido = Color(0xFFFF9A2E),
        glow = Color(255, 140, 30).copy(alpha = 0.55f),
        apagado = Color(0xFF1C1108),
        etiqueta = Color(0xFFD9822A),
    )
    "blanco" -> ColoresSegmentos(
        encendido = Color(0xFFF4F4F4),
        glow = Color.White.copy(alpha = 0.45f),
        apagado = Color(0xFF161616),
        etiqueta = Color(0xFFB8B8B8),
    )
    else -> {
        val c = colorPorId(colorId).color
        ColoresSegmentos(
            encendido = c,
            glow = c.copy(alpha = 0.5f),
            apagado = lerp(Color.Black, c, 0.10f),
            etiqueta = lerp(Color.Black, c, 0.85f),
        )
    }
}

/**
 * Estilo 2: Siete segmentos (despertador / Casio).
 * Vertical: "22" arriba, dos puntos acostados y "40" abajo.
 * Horizontal: "22 : 40" en una fila.
 */
@Composable
fun EstiloSieteSegmentos(
    hora: LocalDateTime,
    horizontal: Boolean,
    escala: Escala,
    colorId: String,
    formato24h: Boolean,
    ciudad: String = "",
    clima: InfoClima = SIN_CLIMA,
    bateria: EstadoBateria? = null,
) {
    // remember(colorId): solo recalcula los colores si cambia el color elegido.
    val colores = remember(colorId) { coloresSegmentos(colorId) }

    // En 12 h, "7" se vuelve " 7": el primer dígito queda con todo apagado.
    val horas = textoHoras(hora, formato24h).padStart(2, ' ')
    val minutos = textoMinutos(hora)

    val altoDigito = escala.dp(ALTO_DIGITO * TAMANO_DIGITO)
    val separacion = escala.dp(36)  // entre los dos dígitos de un número

    Box(modifier = Modifier.fillMaxSize().padding(escala.dp(40))) {
        val estiloEtiqueta = TextStyle(
            fontFamily = ShareTechMono,
            fontSize = escala.sp(24),
            letterSpacing = 0.08.em,
            color = colores.etiqueta,
        )
        // Arriba a la izquierda: la fecha y la batería. En vertical, una debajo de la otra;
        // en horizontal, en el mismo renglón, porque justo abajo ya empiezan los dígitos.
        // Una lambda @Composable es un "pedazo de pantalla" guardado en una variable,
        // para no escribirlo dos veces (como una función local en C).
        val fechaYBateria = @Composable {
            BasicText(fechaAbreviada(hora.toLocalDate()), style = estiloEtiqueta)
            // `if` y no `?.let`: así la lambda no "devuelve" nada (Unit, como void en C).
            if (bateria != null) IndicadorBateria(bateria, estiloEtiqueta, escala.dp(18), escala.dp(8))
        }
        if (horizontal) {
            Row(
                modifier = Modifier.align(Alignment.TopStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(escala.dp(28)),
            ) { fechaYBateria() }
        } else {
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                verticalArrangement = Arrangement.spacedBy(escala.dp(10)),
            ) { fechaYBateria() }
        }
        // La ciudad usa como máximo el 60 % del ancho, para no encimarse con la fecha.
        BasicText(
            text = ciudad,
            modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth(0.6f),
            style = estiloEtiqueta.copy(textAlign = TextAlign.End),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        // Abajo: temperatura a la izquierda, descripción a la derecha y, si hay datos,
        // el crédito de Open-Meteo en su propia línea debajo (lo pide su licencia).
        // En una línea aparte para que no se encime con descripciones largas
        // como "MAYORMENTE DESPEJADO".
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            horizontalAlignment = Alignment.End,
        ) {
            // SpaceBetween: el primero pegado a la izquierda y el último a la derecha.
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BasicText(clima.temperatura, style = estiloEtiqueta)
                BasicText(clima.descripcion.uppercase(), style = estiloEtiqueta)
            }
            if (clima.icono != null) {
                BasicText(CREDITO_CLIMA.uppercase(), style = estiloCredito(estiloEtiqueta))
            }
        }

        if (horizontal) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(escala.dp(24)),
            ) {
                ParDeDigitos(horas, colores, altoDigito, separacion)
                DosPuntos(apilados = true, colores = colores, altoDigito = altoDigito)
                ParDeDigitos(minutos, colores, altoDigito, separacion)
            }
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(escala.dp(18)),
            ) {
                ParDeDigitos(horas, colores, altoDigito, separacion)
                DosPuntos(apilados = false, colores = colores, altoDigito = altoDigito)
                ParDeDigitos(minutos, colores, altoDigito, separacion)
            }
        }
    }
}

/** Dos dígitos lado a lado ("22"). */
@Composable
private fun ParDeDigitos(texto: String, colores: ColoresSegmentos, altoDigito: Dp, separacion: Dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(separacion)) {
        Digito(texto[0], colores, altoDigito)
        Digito(texto[1], colores, altoDigito)
    }
}

/**
 * Un dígito de siete segmentos, dibujado en un Canvas (un lienzo donde pintamos
 * figuras nosotros mismos, como con una biblioteca de gráficos en C).
 */
@Composable
private fun Digito(caracter: Char, colores: ColoresSegmentos, alto: Dp) {
    val encendidos = segmentosEncendidos(caracter)

    // Para cada segmento, un "nivel" de 0 (apagado) a 1 (encendido).
    // animateFloatAsState: cuando el destino cambia (0 ↔ 1), el nivel viaja poco a poco
    // en 400 ms. Así los segmentos que se apagan se desvanecen y los que se prenden
    // se encienden de a poco. Los que no cambian, ni se mueven.
    val niveles = encendidos.map { encendido ->
        animateFloatAsState(
            targetValue = if (encendido) 1f else 0f,
            animationSpec = tween(DURACION_SEGMENTO_MS),
            label = "segmento",
        )
    }

    val ancho = alto * (ANCHO_DIGITO / ALTO_DIGITO)
    // El resplandor más grande sobresale MARGEN_GLOW unidades fuera del dígito.
    val margen = alto * (MARGEN_GLOW / ALTO_DIGITO)

    Canvas(
        modifier = Modifier
            // 1) El lugar que ocupa en el acomodo: el mismo de siempre (el diseño no cambia).
            .size(width = ancho, height = alto)
            // 2) Pero el lienzo mide un margen más por cada lado, centrado:
            //    sobresale de su lugar para que quepa el resplandor.
            .requiredSize(width = ancho + margen * 2, height = alto + margen * 2)
            // 3) Imagen guardada: Compose pinta el dígito UNA vez en una imagen y en cada
            //    cuadro solo la pega. Solo se vuelve a pintar cuando cambia el dígito.
            //    Así el parpadeo de los dos puntos y el movimiento contra quemado ya no
            //    repintan las 35 figuras con resplandor de cada dígito.
            //    (Como en un juego en C con SDL: dibujar el sprite una vez en una textura
            //    y luego solo copiar la textura.)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
    ) {
        // u = cuántos píxeles mide una unidad del dígito de 140×280 (más su margen).
        val u = size.height / (ALTO_DIGITO + MARGEN_GLOW * 2)
        // translate: corre el origen al margen, para dibujar el dígito como siempre.
        translate(left = MARGEN_GLOW * u, top = MARGEN_GLOW * u) {
            // forEachIndexed recorre la lista dándonos el índice i y el elemento r.
            // Leer niveles[i].value AQUÍ (al dibujar) hace que la animación solo vuelva
            // a pintar el lienzo, sin recalcular el resto de la pantalla.
            GEOMETRIA.forEachIndexed { i, r ->
                dibujarSegmento(r.x, r.y, r.ancho, r.alto, RADIO_ESQUINA, niveles[i].value, colores, u)
            }
        }
    }
}

/**
 * Capas del resplandor: (cuántas unidades crece, opacidad relativa).
 * En Android 8 no hay desenfoque para figuras, así que el resplandor se imita
 * dibujando el segmento varias veces, cada vez más grande y más transparente.
 */
private val CAPAS_GLOW = listOf(3f to 0.45f, 7f to 0.25f, 12f to 0.12f, 18f to 0.06f)

/** Lo que más sobresale el resplandor fuera del segmento (la última capa). */
private val MARGEN_GLOW = CAPAS_GLOW.maxOf { it.first }

/**
 * Pinta un segmento (o un punto) con su resplandor.
 * `DrawScope.` delante del nombre = una función de EXTENSIÓN: se usa dentro de un
 * Canvas como si fuera parte de él (tiene acceso a drawRoundRect, size, etc.).
 */
private fun DrawScope.dibujarSegmento(
    x: Float, y: Float, ancho: Float, alto: Float, radio: Float,
    nivel: Float, colores: ColoresSegmentos, u: Float,
) {
    // 1) El resplandor, solo si el segmento está (algo) encendido.
    if (nivel > 0f) {
        for ((crece, opacidad) in CAPAS_GLOW) {
            drawRoundRect(
                color = colores.glow.copy(alpha = colores.glow.alpha * opacidad * nivel),
                topLeft = Offset((x - crece) * u, (y - crece) * u),
                size = Size((ancho + 2 * crece) * u, (alto + 2 * crece) * u),
                cornerRadius = CornerRadius((radio + crece) * u),
            )
        }
    }
    // 2) El segmento: mezcla entre el color apagado y el encendido según el nivel.
    drawRoundRect(
        color = lerp(colores.apagado, colores.encendido, nivel),
        topLeft = Offset(x * u, y * u),
        size = Size(ancho * u, alto * u),
        cornerRadius = CornerRadius(radio * u),
    )
}

/** Lado de cada punto de los dos puntos, en unidades del dígito. */
private const val LADO_PUNTO = 22f

/**
 * Los dos puntos que parpadean a 1 Hz.
 * apilados = true: uno encima del otro (horizontal). false: lado a lado (vertical).
 */
@Composable
private fun DosPuntos(apilados: Boolean, colores: ColoresSegmentos, altoDigito: Dp) {
    val visible by rememberParpadeo()
    val unidad = altoDigito / ALTO_DIGITO   // tamaño de una unidad del dígito, en dp

    // Tamaño del lienzo: 60 × 280 si van apilados, 280 × 60 si van lado a lado.
    val modificador = if (apilados) Modifier.size(unidad * 60f, altoDigito)
    else Modifier.size(altoDigito, unidad * 60f)

    Canvas(modifier = modificador) {
        val u = size.minDimension / 60f
        val nivel = if (visible) 1f else 0f   // cambio brusco: sin animación
        val mitad = LADO_PUNTO / 2
        // Centros de los dos puntos (en unidades): a ±50 del centro del dígito.
        val centros = if (apilados) listOf(30f to 90f, 30f to 190f) else listOf(90f to 30f, 190f to 30f)
        for ((cx, cy) in centros) {
            dibujarSegmento(cx - mitad, cy - mitad, LADO_PUNTO, LADO_PUNTO, mitad, nivel, colores, u)
        }
    }
}
