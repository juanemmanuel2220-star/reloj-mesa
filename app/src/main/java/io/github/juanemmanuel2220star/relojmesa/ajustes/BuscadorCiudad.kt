package io.github.juanemmanuel2220star.relojmesa.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import io.github.juanemmanuel2220star.relojmesa.clima.Lugar
import io.github.juanemmanuel2220star.relojmesa.clima.mismoLugar
import io.github.juanemmanuel2220star.relojmesa.clima.textoBuscable
import io.github.juanemmanuel2220star.relojmesa.clima.textoLugar
import kotlinx.coroutines.launch

/**
 * Buscador de ciudades: escribes un nombre, tocas "Buscar" y eliges de la lista.
 *
 * `onBuscar` es una función `suspend` (puede tardar: va a internet). Regresa la lista
 * de lugares (vacía si no encontró nada) o null si no se pudo buscar.
 */
@Composable
fun BuscadorCiudad(
    elegido: Lugar?,
    acento: Color,
    onBuscar: suspend (String) -> List<Lugar>?,
    onElegir: (Lugar) -> Unit,
) {
    // Estado que solo le importa al buscador (no se guarda en los ajustes).
    // rememberTextFieldState: el texto del campo; se conserva aunque gires el teléfono.
    val campo = rememberTextFieldState()
    val texto = campo.text.toString()
    var resultados by remember { mutableStateOf<List<Lugar>>(emptyList()) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var buscando by remember { mutableStateOf(false) }
    val ambito = rememberCoroutineScope()
    val teclado = LocalSoftwareKeyboardController.current

    // Una función dentro de otra: en C no se puede, en Kotlin sí. Usa las variables de arriba.
    fun buscar() {
        if (!textoBuscable(texto) || buscando) return
        teclado?.hide()
        buscando = true
        mensaje = null
        val buscado = texto.trim()
        ambito.launch {
            val encontrados = onBuscar(buscado)
            buscando = false
            resultados = encontrados ?: emptyList()
            mensaje = when {
                encontrados == null -> "No se pudo buscar. Revisa tu conexión a internet."
                encontrados.isEmpty() -> "No se encontró «$buscado». Prueba con otro nombre."
                else -> null
            }
        }
    }

    Nota(if (elegido != null) "Ciudad elegida: ${textoLugar(elegido)}." else "Todavía no eliges una ciudad.")

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CampoTexto(
            estado = campo,
            pista = "Nombre de la ciudad",
            onAceptar = ::buscar,          // :: = referencia a la función (puntero a función)
            modifier = Modifier.weight(1f),
        )
        Pastilla(
            texto = if (buscando) "Buscando…" else "Buscar",
            seleccionada = false,
            acento = acento,
            habilitada = textoBuscable(texto) && !buscando,
            onClick = ::buscar,
        )
    }

    if (resultados.isNotEmpty()) {
        Column(modifier = Modifier.padding(top = 6.dp)) {
            resultados.forEach { lugar ->
                FilaOpcion(
                    titulo = lugar.nombre,
                    detalle = lugar.detalle,
                    elegida = elegido != null && elegido.nombre == lugar.nombre &&
                        mismoLugar(elegido.latitud, elegido.longitud, lugar.latitud, lugar.longitud),
                    acento = acento,
                    onClick = {
                        onElegir(lugar)
                        resultados = emptyList()   // ya eligió: se cierra la lista
                        campo.clearText()
                    },
                )
            }
        }
    }
    mensaje?.let { Nota(it) }

    // Lo que pide Open-Meteo para su buscador: dar crédito a GeoNames (licencia CC BY 4.0).
    NotaConEnlaces(
        "Búsqueda de ciudades: " to null,
        "Open-Meteo.com" to "https://open-meteo.com/",
        ", con datos de " to null,
        "GeoNames" to "https://www.geonames.org/",
        " (" to null,
        "CC BY 4.0" to "https://creativecommons.org/licenses/by/4.0/",
        ")." to null,
    )
}
