package io.github.juanemmanuel2220star.relojmesa.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import io.github.juanemmanuel2220star.relojmesa.reloj.EstadoBateria
import io.github.juanemmanuel2220star.relojmesa.reloj.estadoBateria
import io.github.juanemmanuel2220star.relojmesa.reloj.textoBateria

/**
 * El estado de la batería, como un estado de Compose que se actualiza solo.
 *
 * Android manda el aviso ACTION_BATTERY_CHANGED cada vez que cambia la batería.
 * Un BroadcastReceiver es la función que lo recibe: en C sería un callback que
 * registras y el sistema llama con los datos nuevos. No necesita ningún permiso.
 *
 * DisposableEffect: registra el receptor al aparecer en pantalla y lo quita
 * (onDispose) al desaparecer, como un malloc() con su free() garantizado.
 */
@Composable
fun rememberEstadoBateria(): State<EstadoBateria?> {
    val contexto = LocalContext.current
    val estado = remember { mutableStateOf<EstadoBateria?>(null) }
    DisposableEffect(contexto) {
        val receptor = object : BroadcastReceiver() {
            override fun onReceive(c: Context, aviso: Intent) {
                // Si el valor es igual al anterior, Compose no redibuja nada.
                estado.value = leerAviso(aviso)
            }
        }
        // Es un aviso "pegajoso" (sticky): registerReceiver regresa al instante el último,
        // así el porcentaje aparece desde el primer cuadro, sin esperar un cambio.
        // Solo escucha un aviso del sistema, por eso no hace falta la bandera
        // RECEIVER_EXPORTED / NOT_EXPORTED que Android 14 exige para los demás.
        contexto.registerReceiver(receptor, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?.let { estado.value = leerAviso(it) }
        onDispose { contexto.unregisterReceiver(receptor) }
    }
    return estado
}

private fun leerAviso(aviso: Intent): EstadoBateria? = estadoBateria(
    nivel = aviso.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
    escala = aviso.getIntExtra(BatteryManager.EXTRA_SCALE, -1),
    enchufe = aviso.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0),
)

/**
 * El indicador: un rayo (si está conectado), una pila que se llena según la carga
 * y el porcentaje. Todo en el color del texto (`estilo.color`).
 * `alto` = la altura de la pila; el rayo y el texto se acomodan a ella.
 */
@Composable
fun IndicadorBateria(
    bateria: EstadoBateria,
    estilo: TextStyle,
    alto: Dp,
    espacio: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(espacio),
    ) {
        if (bateria.conectado) Rayo(estilo.color, alto)
        Pila(bateria.porcentaje, estilo.color, alto)
        BasicText(textoBateria(bateria), style = estilo)
    }
}

/** Una pila acostada: contorno redondeado, "botón" a la derecha y relleno proporcional. */
@Composable
private fun Pila(porcentaje: Int, color: Color, alto: Dp) {
    Canvas(modifier = Modifier.size(width = alto * 2.1f, height = alto)) {
        val h = size.height
        val trazo = h * 0.12f                 // grosor del contorno
        val boton = h * 0.16f                 // ancho del botón de la derecha
        val cuerpo = Size(size.width - boton - trazo / 2, h - trazo)
        val esquina = CornerRadius(h * 0.22f)
        // Contorno. El trazo se dibuja centrado en la orilla: se mueve medio trazo adentro.
        drawRoundRect(color, topLeft = Offset(trazo / 2, trazo / 2), size = cuerpo,
            cornerRadius = esquina, style = Stroke(width = trazo))
        // Botón (el polo positivo).
        drawRoundRect(color, topLeft = Offset(size.width - boton, h * 0.32f),
            size = Size(boton, h * 0.36f), cornerRadius = CornerRadius(boton / 2))
        // Relleno: deja un hueco igual al trazo entre el contorno y la carga.
        val hueco = trazo * 2
        val anchoUtil = cuerpo.width - hueco * 2 + trazo
        val ancho = anchoUtil * porcentaje / 100f
        if (ancho > 0f) {
            drawRoundRect(color, topLeft = Offset(hueco, hueco),
                size = Size(ancho, h - hueco * 2), cornerRadius = CornerRadius(h * 0.08f))
        }
    }
}

/** Un rayo: indica que el cable está conectado. */
@Composable
private fun Rayo(color: Color, alto: Dp) {
    Canvas(modifier = Modifier.size(width = alto * 0.7f, height = alto * 1.15f)) {
        val w = size.width
        val h = size.height
        // Un polígono de 6 puntos, como dibujarías con moveTo/lineTo en cualquier API de C.
        val rayo = Path().apply {
            moveTo(w * 0.62f, 0f)
            lineTo(w * 0.05f, h * 0.58f)
            lineTo(w * 0.45f, h * 0.58f)
            lineTo(w * 0.35f, h)
            lineTo(w * 0.95f, h * 0.40f)
            lineTo(w * 0.55f, h * 0.40f)
            close()
        }
        drawPath(rayo, color)
    }
}
