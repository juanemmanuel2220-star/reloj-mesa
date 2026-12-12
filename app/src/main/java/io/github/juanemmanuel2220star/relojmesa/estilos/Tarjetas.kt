package io.github.juanemmanuel2220star.relojmesa.estilos

import io.github.juanemmanuel2220star.relojmesa.reloj.EstadoBateria
import io.github.juanemmanuel2220star.relojmesa.ui.IndicadorBateria
import androidx.compose.ui.text.style.TextOverflow
import io.github.juanemmanuel2220star.relojmesa.clima.FechaYClima
import io.github.juanemmanuel2220star.relojmesa.clima.InfoClima
import io.github.juanemmanuel2220star.relojmesa.clima.SIN_CLIMA
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import io.github.juanemmanuel2220star.relojmesa.ajustes.TonoTarjetas
import io.github.juanemmanuel2220star.relojmesa.reloj.fechaLarga
import io.github.juanemmanuel2220star.relojmesa.reloj.textoHoras
import io.github.juanemmanuel2220star.relojmesa.reloj.textoMinutos
import io.github.juanemmanuel2220star.relojmesa.ui.Escala
import io.github.juanemmanuel2220star.relojmesa.ui.Oswald
import io.github.juanemmanuel2220star.relojmesa.ui.Outfit
import java.time.LocalDateTime
import kotlin.math.abs

/** Duración de cada mitad del volteo (la de arriba cae, luego la de abajo baja). */
private const val DURACION_MITAD_MS = 300

/**
 * Los dígitos de Oswald quedan un poco más abajo del centro de su caja de texto
 * (la caja deja espacio para acentos arriba y "colitas" abajo). Medido con fontTools:
 * hay que subir el texto 0.049 × el tamaño de letra para que quede centrado.
 */
private const val AJUSTE_CENTRO_OSWALD = 0.049f

/** Colores de una tarjeta. */
private data class ColoresTarjeta(val tarjeta: Color, val numero: Color)

private fun coloresTarjeta(tono: TonoTarjetas, colorReloj: Color) = when (tono) {
    // En oscuro, el número usa el color de la paleta.
    TonoTarjetas.OSCURO -> ColoresTarjeta(tarjeta = Color(0xFF1A1A1A), numero = colorReloj)
    TonoTarjetas.BLANCO -> ColoresTarjeta(tarjeta = Color(0xFFEDEDED), numero = Color(0xFF111111))
}

/** Medidas de una tarjeta, ya convertidas a dp/sp. */
private class MedidasTarjeta(
    val ancho: Dp,
    val alto: Dp,
    val radio: Dp,
    val tamanoLetra: TextUnit,
    val subirTexto: Dp,
    val grosorLinea: Dp,
    val radioMuesca: Dp,
)

/**
 * Estilo 3: Tarjetas que voltean (flip clock).
 * Vertical: horas arriba y minutos abajo. Horizontal: lado a lado.
 */
@Composable
fun EstiloTarjetas(
    hora: LocalDateTime,
    horizontal: Boolean,
    escala: Escala,
    colorReloj: Color,
    tono: TonoTarjetas,
    formato24h: Boolean,
    ciudad: String = "",
    clima: InfoClima = SIN_CLIMA,
    bateria: EstadoBateria? = null,
) {
    val colores = coloresTarjeta(tono, colorReloj)
    val tamano = if (horizontal) 250 else 260
    val medidas = MedidasTarjeta(
        ancho = escala.dp(if (horizontal) 360 else 400),
        alto = escala.dp(if (horizontal) 340 else 320),
        radio = escala.dp(28),
        tamanoLetra = escala.sp(tamano),
        subirTexto = escala.dp(tamano * AJUSTE_CENTRO_OSWALD),
        grosorLinea = escala.dp(3),
        radioMuesca = escala.dp(7),
    )
    val horas = textoHoras(hora, formato24h)
    val minutos = textoMinutos(hora)

    Box(modifier = Modifier.fillMaxSize()) {
        // Arriba: la ciudad, igual que en el Minimalista.
        // Arriba: la ciudad y, debajo, la batería.
        val estiloArriba = TextStyle(
            fontFamily = Outfit,
            fontWeight = FontWeight.Normal,
            fontSize = escala.sp(16),
            letterSpacing = 0.35.em,   // em = proporción del tamaño de letra
            color = Color(0xFF8A8A8A),
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = escala.dp(if (horizontal) 36 else 64), start = escala.dp(40), end = escala.dp(40)),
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

        // Centro: las dos tarjetas.
        if (horizontal) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(escala.dp(24)),
            ) {
                TarjetaVolteo(horas, colores, medidas)
                TarjetaVolteo(minutos, colores, medidas)
            }
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(escala.dp(20)),
            ) {
                TarjetaVolteo(horas, colores, medidas)
                TarjetaVolteo(minutos, colores, medidas)
            }
        }

        // Abajo: fecha y clima (en vertical, en dos líneas: en una no cabe).
        FechaYClima(
            fecha = fechaLarga(hora.toLocalDate()),
            clima = clima,
            enUnaLinea = horizontal,
            separador = "  ·  ",
            tamanoIcono = escala.dp(28),
            espacio = escala.dp(8),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = escala.dp(if (horizontal) 40 else 64)),
            estilo = TextStyle(
                fontFamily = Outfit,
                fontWeight = FontWeight.Light,
                fontSize = escala.sp(26),
                color = Color(0xFF9A9A9A),
                textAlign = TextAlign.Center,
            ),
        )
    }
}

/**
 * Una tarjeta que voltea al cambiar su número.
 *
 * Se arma con CUATRO capas, dos por cada mitad:
 *
 *   mitad de arriba:  [fija: número NUEVO]   debajo de   [aleta: número VIEJO, cae 0° → −90°]
 *   mitad de abajo:   [fija: número VIEJO]   debajo de   [aleta: número NUEVO, baja 90° → 0°]
 *
 * En reposo, `anterior` y `actual` son el mismo número, así que todas las capas
 * coinciden y no se nota que son cuatro. Cuando llega un número nuevo:
 *  1. Cambia `actual`: la mitad fija de arriba ya tiene el nuevo, pero la tapa la aleta vieja.
 *  2. La aleta de arriba cae (300 ms, acelerando): se descubre la mitad de arriba nueva.
 *  3. La aleta de abajo baja desde 90° (300 ms, frenando) y tapa la mitad de abajo vieja.
 *  4. Se iguala `anterior` con `actual` y las aletas vuelven a su lugar (ya no se nota).
 */
@Composable
private fun TarjetaVolteo(texto: String, colores: ColoresTarjeta, m: MedidasTarjeta) {
    // `var x by remember { mutableStateOf(...) }`: una variable que Compose recuerda
    // entre redibujos, y que al cambiar vuelve a dibujar lo que la usa.
    var actual by remember { mutableStateOf(texto) }
    var anterior by remember { mutableStateOf(texto) }

    // Animatable: un número que podemos animar paso a paso desde una corrutina.
    // Son los ángulos de las dos aletas (en grados).
    val giroArriba = remember { Animatable(0f) }    // 0 = en su lugar; −90 = caída (de canto)
    val giroAbajo = remember { Animatable(90f) }    // 90 = levantada (de canto); 0 = en su lugar

    // Cada vez que cambia `texto`, se lanza esta corrutina con la secuencia del volteo.
    LaunchedEffect(texto) {
        if (texto == actual) return@LaunchedEffect   // nada que voltear
        // Si una animación anterior quedó a medias, la terminamos de golpe.
        anterior = actual
        giroArriba.snapTo(0f)
        giroAbajo.snapTo(90f)

        actual = texto
        // FastOutLinearIn = ease-in (empieza lento, termina rápido): como algo que cae.
        giroArriba.animateTo(-90f, tween(DURACION_MITAD_MS, easing = FastOutLinearInEasing))
        // LinearOutSlowIn = ease-out (empieza rápido, termina suave): como algo que se asienta.
        giroAbajo.animateTo(0f, tween(DURACION_MITAD_MS, easing = LinearOutSlowInEasing))

        // Reposo: todas las capas con el mismo número.
        anterior = actual
        giroArriba.snapTo(0f)
        giroAbajo.snapTo(90f)
    }

    // distancia de la "cámara": cuanto mayor, menos exagerada la perspectiva 3D.
    val camara = 14f

    Box(modifier = Modifier.size(m.ancho, m.alto)) {
        Column {
            // ---- Mitad de arriba ----
            Box(modifier = Modifier.size(m.ancho, m.alto / 2)) {
                Mitad(actual, arriba = true, colores, m)                // fija: número nuevo
                Mitad(
                    anterior, arriba = true, colores, m,                // aleta: número viejo
                    modifier = Modifier.graphicsLayer {
                        rotationX = giroArriba.value
                        // El eje de giro es el borde de ABAJO de esta mitad (0.5 = centro en x, 1 = abajo).
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        cameraDistance = camara * density
                    }.sombra(abs(giroArriba.value) / 90f),
                )
            }
            // ---- Mitad de abajo ----
            Box(modifier = Modifier.size(m.ancho, m.alto / 2)) {
                Mitad(anterior, arriba = false, colores, m)             // fija: número viejo
                Mitad(
                    actual, arriba = false, colores, m,                 // aleta: número nuevo
                    modifier = Modifier.graphicsLayer {
                        rotationX = giroAbajo.value
                        // El eje de giro es el borde de ARRIBA de esta mitad.
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        cameraDistance = camara * density
                    }.sombra(abs(giroAbajo.value) / 90f),
                )
            }
        }
        // La línea negra que cruza la tarjeta y las dos muescas de los costados.
        LineaCentral(m)
    }
}

/**
 * Media tarjeta: dibuja la tarjeta COMPLETA (fondo redondeado + número) pero solo
 * deja ver la mitad de arriba o la de abajo, recortando lo demás.
 */
@Composable
private fun Mitad(
    texto: String,
    arriba: Boolean,
    colores: ColoresTarjeta,
    m: MedidasTarjeta,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(m.ancho, m.alto / 2).clipToBounds()) {
        Box(
            modifier = Modifier
                // La tarjeta entera mide el doble que esta caja; la pegamos arriba o abajo
                // para que se vea la mitad que toca.
                .wrapContentHeight(if (arriba) Alignment.Top else Alignment.Bottom, unbounded = true)
                .requiredHeight(m.alto)
                .fillMaxWidth()
                .clip(RoundedCornerShape(m.radio))
                .background(colores.tarjeta),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = texto,
                modifier = Modifier
                    .wrapContentHeight(unbounded = true)
                    .offset(y = -m.subirTexto),
                style = TextStyle(
                    fontFamily = Oswald,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = m.tamanoLetra,
                    color = colores.numero,
                ),
            )
        }
    }
}

/**
 * Oscurece una aleta según su inclinación (0 = derecha, 1 = de canto), para que
 * el giro se vea más real: una superficie inclinada recibe menos luz.
 */
private fun Modifier.sombra(inclinacion: Float): Modifier = drawWithContent {
    drawContent()
    if (inclinacion > 0f) drawRect(Color.Black.copy(alpha = 0.45f * inclinacion))
}

/** Línea negra horizontal de 3 de alto, con una muesca redonda en cada costado. */
@Composable
private fun LineaCentral(m: MedidasTarjeta) {
    Canvas(modifier = Modifier.size(m.ancho, m.alto)) {
        val centroY = size.height / 2
        val grosor = m.grosorLinea.toPx()
        drawRect(
            color = Color.Black,
            topLeft = Offset(0f, centroY - grosor / 2),
            size = androidx.compose.ui.geometry.Size(size.width, grosor),
        )
        // Las muescas: círculos negros centrados en los bordes (se ve solo medio círculo).
        val r = m.radioMuesca.toPx()
        drawCircle(Color.Black, radius = r, center = Offset(0f, centroY))
        drawCircle(Color.Black, radius = r, center = Offset(size.width, centroY))
    }
}
