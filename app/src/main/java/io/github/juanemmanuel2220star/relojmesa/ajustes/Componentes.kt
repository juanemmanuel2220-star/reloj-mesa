package io.github.juanemmanuel2220star.relojmesa.ajustes

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import io.github.juanemmanuel2220star.relojmesa.ui.Outfit

// Colores de la hoja de ajustes.
val FondoHoja = Color(0xFF121212)
private val FondoControl = Color(0xFF1E1E1E)
private val BordeControl = Color(0xFF2E2E2E)
private val TextoClaro = Color(0xFFE6E6E6)
private val TextoTenue = Color(0xFF8A8A8A)

val estiloTitulo = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Normal, fontSize = 13.sp,
    letterSpacing = 1.5.sp, color = TextoTenue)
val estiloTexto = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Normal, fontSize = 15.sp,
    color = TextoClaro)
private val estiloNota = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Light, fontSize = 12.sp,
    color = Color(0xFF6A6A6A))

/** Título de una sección, en mayúsculas pequeñas: "COLOR", "ESTILO"... */
@Composable
fun TituloSeccion(texto: String) {
    BasicText(
        text = texto.uppercase(),
        style = estiloTitulo,
        modifier = Modifier.padding(top = 22.dp, bottom = 10.dp),
    )
}

/** Nota pequeña y gris, por ejemplo "Se activa en la fase 6". */
@Composable
fun Nota(texto: String) {
    BasicText(text = texto, style = estiloNota, modifier = Modifier.padding(top = 6.dp))
}

/**
 * Nota con partes que son enlaces. Cada parte es un par (texto, dirección):
 * si la dirección es null es texto normal; si no, un enlace subrayado que abre el navegador.
 *
 *   NotaConEnlaces("Datos: " to null, "Open-Meteo.com" to "https://open-meteo.com/")
 *
 * `a to b` crea un par (Pair) con a y b, como un struct de dos campos en C.
 * `vararg`: acepta cualquier cantidad de argumentos, como printf(...) en C.
 */
@Composable
fun NotaConEnlaces(vararg partes: Pair<String, String?>) {
    // buildAnnotatedString arma un texto con "marcas": aquí, qué pedazos son enlaces.
    val texto = buildAnnotatedString {
        for ((parte, url) in partes) {   // desarma cada par en sus dos valores
            if (url == null) {
                append(parte)
            } else {
                // LinkAnnotation.Url: al tocarlo, Compose abre la dirección en el navegador.
                withLink(LinkAnnotation.Url(url, TextLinkStyles(style = estiloEnlace))) { append(parte) }
            }
        }
    }
    BasicText(text = texto, style = estiloNota, modifier = Modifier.padding(top = 6.dp))
}

/** Enlaces: subrayados y un poco más claros que la nota. */
private val estiloEnlace = SpanStyle(color = Color(0xFFCFCFCF), textDecoration = TextDecoration.Underline)

/**
 * Botón en forma de pastilla, para elegir una opción entre varias.
 *
 * `onClick: () -> Unit` es un parámetro que es una FUNCIÓN: "algo que no recibe nada
 * y no devuelve nada" (como un puntero a función void f(void) en C).
 * Quien usa la pastilla decide qué pasa al tocarla.
 */
@Composable
fun Pastilla(
    texto: String,
    seleccionada: Boolean,
    acento: Color,
    habilitada: Boolean = true,
    onClick: () -> Unit,
) {
    val forma = RoundedCornerShape(50)   // 50 % = extremos totalmente redondos
    BasicText(
        text = texto,
        style = estiloTexto.copy(color = if (seleccionada) acento else TextoClaro, fontSize = 14.sp),
        modifier = Modifier
            .alpha(if (habilitada) 1f else 0.35f)          // apagada si aún no existe
            .clip(forma)
            .background(if (seleccionada) acento.copy(alpha = 0.16f) else FondoControl)
            .border(1.dp, if (seleccionada) acento else BordeControl, forma)
            .clickable(enabled = habilitada, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

/**
 * Interruptor de encendido/apagado. La bolita se desliza con una animación corta.
 * `onCambio: (Boolean) -> Unit` = una función que recibe el valor nuevo.
 */
@Composable
fun Interruptor(activo: Boolean, acento: Color, onCambio: (Boolean) -> Unit) {
    // animateDpAsState: cuando cambia el destino (0 o 20 dp), anima el valor poco a poco.
    val desplazamiento by animateDpAsState(if (activo) 20.dp else 0.dp, label = "interruptor")
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 24.dp)
            .clip(CircleShape)
            .background(if (activo) acento else Color(0xFF3A3A3A))
            .clickable { onCambio(!activo) }
            .padding(2.dp),
    ) {
        Box(
            modifier = Modifier
                // offset con lambda: el valor animado se lee al acomodar, no al componer,
                // así cada cuadro de la animación no recompone el interruptor.
                .offset { IntOffset(desplazamiento.roundToPx(), 0) }
                .size(20.dp)
                .clip(CircleShape)
                // Encendido: bolita oscura (se ve bien sobre cualquier color, incluso el blanco).
                .background(if (activo) FondoHoja else Color.White),
        )
    }
}

/** Una fila con texto a la izquierda y un interruptor a la derecha. */
@Composable
fun FilaInterruptor(texto: String, activo: Boolean, acento: Color, onCambio: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(text = texto, style = estiloTexto, modifier = Modifier.weight(1f))
        Interruptor(activo, acento, onCambio)
    }
}

/** Botón redondo pequeño con un signo, para los botones − y +. */
@Composable
private fun BotonRedondo(signo: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(FondoControl)
            .border(1.dp, BordeControl, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text = signo, style = estiloTexto.copy(fontSize = 18.sp))
    }
}

/** Fila con un texto, un valor y botones − / + para cambiarlo. Ej.: "Empieza   22:00   − +". */
@Composable
fun FilaPasos(texto: String, valor: String, onMenos: () -> Unit, onMas: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(text = texto, style = estiloTexto, modifier = Modifier.weight(1f))
        BotonRedondo("−", onMenos)
        // widthIn(min): al menos 64 dp, pero crece si el usuario usa letra grande en Android.
        // softWrap = false: "22:00" nunca se parte en dos renglones.
        BasicText(
            text = valor,
            style = estiloTexto.copy(fontFeatureSettings = "tnum", textAlign = TextAlign.Center),
            softWrap = false,
            modifier = Modifier.widthIn(min = 64.dp).padding(horizontal = 8.dp),
        )
        BotonRedondo("+", onMas)
    }
}

/**
 * Un círculo de color de la paleta, con su nombre debajo.
 * El seleccionado lleva un anillo blanco alrededor.
 */
@Composable
fun CirculoColor(
    nombre: String,
    color: Color,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = modifier.clickable(onClick = onClick).padding(4.dp),
    ) {
        // Caja exterior: el anillo (solo si está seleccionado). Dentro, el círculo de color.
        // Mide 51 dp, o menos si la columna es más angosta (pantallas chicas):
        // widthIn(max) pone el tope y aspectRatio(1f) la hace cuadrada (alto = ancho).
        Box(
            modifier = Modifier
                .widthIn(max = 51.dp)
                .aspectRatio(1f)
                .border(2.dp, if (seleccionado) Color.White else Color.Transparent, CircleShape)
                .padding(4.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.size(4.dp))
        // Un solo renglón. Si con la letra grande del sistema el nombre no cabe,
        // autoSize baja el tamaño (hasta 7 sp) en lugar de partir la palabra.
        BasicText(
            text = nombre,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 11.sp, stepSize = 0.5.sp),
            style = estiloTexto.copy(
                fontSize = 11.sp,
                color = if (seleccionado) TextoClaro else TextoTenue,
            ),
        )
    }
}

/**
 * Campo de texto de un renglón, con forma de pastilla, para escribir (por ejemplo, una ciudad).
 * El texto vive en `estado` (TextFieldState): el campo lo modifica directamente, como
 * un búfer de C que se le pasa por puntero, y quien lo creó lo lee con estado.text.
 * `pista` es el texto gris que se ve mientras está vacío.
 * La tecla "buscar" del teclado llama a `onAceptar`.
 */
@Composable
fun CampoTexto(
    estado: TextFieldState,
    pista: String,
    onAceptar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val forma = RoundedCornerShape(50)
    val estilo = estiloTexto.copy(fontSize = 14.sp)
    BasicTextField(
        state = estado,
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = estilo,
        cursorBrush = SolidColor(TextoClaro),
        // Mayúscula al inicio de cada palabra ("San Luis") y una lupa en el teclado.
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Search,
        ),
        onKeyboardAction = { onAceptar() },
        modifier = modifier,
        // decorator: lo que rodea al texto (fondo, borde, pista). `campo()` dibuja el texto.
        decorator = { campo ->
            Box(
                modifier = Modifier
                    .clip(forma)
                    .background(FondoControl)
                    .border(1.dp, BordeControl, forma)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
                if (estado.text.isEmpty()) BasicText(pista, style = estilo.copy(color = TextoTenue))
                campo()
            }
        },
    )
}

/** Una opción de una lista: nombre arriba y detalle gris abajo. Se resalta si está elegida. */
@Composable
fun FilaOpcion(titulo: String, detalle: String, elegida: Boolean, acento: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (elegida) acento.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        BasicText(titulo, style = estiloTexto.copy(fontSize = 14.sp, color = if (elegida) acento else TextoClaro))
        if (detalle.isNotEmpty()) {
            BasicText(detalle, style = estiloTexto.copy(fontSize = 12.sp, color = TextoTenue))
        }
    }
}
