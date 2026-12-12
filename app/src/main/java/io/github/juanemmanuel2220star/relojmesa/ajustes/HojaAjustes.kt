package io.github.juanemmanuel2220star.relojmesa.ajustes

import io.github.juanemmanuel2220star.relojmesa.reloj.ROTACION_MAX_MIN
import io.github.juanemmanuel2220star.relojmesa.BuildConfig
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.juanemmanuel2220star.relojmesa.clima.Lugar
import io.github.juanemmanuel2220star.relojmesa.clima.textoLugar
import io.github.juanemmanuel2220star.relojmesa.reloj.dosCifras
import io.github.juanemmanuel2220star.relojmesa.reloj.textoHoras
import io.github.juanemmanuel2220star.relojmesa.reloj.textoMinutos
import io.github.juanemmanuel2220star.relojmesa.ui.Outfit
import io.github.juanemmanuel2220star.relojmesa.ui.PALETA
import io.github.juanemmanuel2220star.relojmesa.ui.colorPorId
import java.time.LocalDateTime

/** Quién hizo la app (aparece en "Acerca de"). */
private const val AUTOR = "Emmanuel Luna"

/** Paso de los botones − / + del horario nocturno: media hora. */
private const val PASO_HORARIO_MIN = 30

/** Lo que la hoja necesita saber de la ubicación automática. */
data class EstadoUbicacion(val lugarAuto: Lugar?, val tienePermiso: Boolean)

/** Opciones de brillo nocturno (fracción del brillo máximo). */
private val OPCIONES_BRILLO = listOf(0.05f, 0.1f, 0.2f, 0.3f, 0.5f)

/**
 * La hoja de ajustes: sube desde abajo sobre un fondo oscurecido.
 *
 * Esta función no guarda nada por sí misma: recibe los ajustes actuales y, cuando
 * el usuario toca algo, llama a `onCambio` con una COPIA modificada. Quien la usa
 * (AppReloj) se encarga de guardarla. Así hay un solo lugar donde viven los ajustes.
 */
@Composable
fun HojaAjustes(
    visible: Boolean,
    ajustes: Ajustes,
    hora: LocalDateTime,
    estilosDisponibles: List<EstiloReloj>,
    ubicacion: EstadoUbicacion,
    onPermitirUbicacion: () -> Unit,
    onBuscarCiudad: suspend (String) -> List<Lugar>?,
    onCambio: (Ajustes) -> Unit,
    onCerrar: () -> Unit,
) {
    // El botón "atrás" del teléfono cierra la hoja (en vez de salir de la app).
    BackHandler(enabled = visible, onBack = onCerrar)

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo oscurecido: aparece con un fundido; tocarlo cierra la hoja.
        AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .pointerInput(Unit) { detectTapGestures { onCerrar() } },
            )
        }

        // La hoja: entra desde abajo (desplazada toda su altura) y sale hacia abajo.
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { alto -> alto },
            exit = slideOutVertically { alto -> alto },
        ) {
            ContenidoHoja(ajustes, hora, estilosDisponibles, ubicacion, onPermitirUbicacion, onBuscarCiudad, onCambio)
        }
    }
}

@Composable
private fun ContenidoHoja(
    ajustes: Ajustes,
    hora: LocalDateTime,
    estilosDisponibles: List<EstiloReloj>,
    ubicacion: EstadoUbicacion,
    onPermitirUbicacion: () -> Unit,
    onBuscarCiudad: suspend (String) -> List<Lugar>?,
    onCambio: (Ajustes) -> Unit,
) {
    val acento = colorPorId(ajustes.colorId).color

    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)          // en horizontal no ocupa todo el ancho
            .fillMaxWidth()
            .fillMaxHeight(0.88f)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(FondoHoja)
            // "Traga" los toques en zonas vacías de la hoja para que no la cierren.
            .pointerInput(Unit) { detectTapGestures { } }
            // imePadding: con el teclado abierto, deja libre su altura abajo; así el campo
            // de la ciudad queda a la vista (la hoja se desplaza sola hasta él).
            .imePadding()
            .verticalScroll(rememberScrollState())   // se puede desplazar si no cabe
            .padding(horizontal = 22.dp, vertical = 12.dp),
    ) {
        // Rayita de arriba: indica que es una hoja.
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 36.dp, height = 4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF3A3A3A)),
        )

        // Vista previa de la hora con el color y el formato elegidos.
        BasicText(
            text = "${textoHoras(hora, ajustes.formato24h)}:${textoMinutos(hora)}",
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 14.dp),
            style = TextStyle(
                fontFamily = Outfit,
                fontWeight = FontWeight.ExtraLight,
                fontSize = 64.sp,
                fontFeatureSettings = "tnum",
                color = acento,
            ),
        )

        // ---- Color ----
        TituloSeccion("Color")
        // chunked(5) parte la lista de 10 colores en filas de 5.
        PALETA.chunked(5).forEach { fila ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                fila.forEach { c ->
                    // weight(1f): cada color recibe 1/5 del ancho, aunque la pantalla sea angosta
                    // o la letra del sistema sea grande; así ninguno se sale por la derecha.
                    CirculoColor(
                        nombre = c.nombre,
                        color = c.color,
                        seleccionado = c.id == ajustes.colorId,
                        onClick = { onCambio(ajustes.copy(colorId = c.id)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // ---- Estilo ----
        TituloSeccion("Estilo")
        FilaPastillas {
            // `entries` = todas las opciones del enum, en orden.
            EstiloReloj.entries.forEach { e ->
                Pastilla(
                    texto = e.nombre,
                    seleccionada = e == ajustes.estilo,
                    acento = acento,
                    habilitada = e in estilosDisponibles,
                    onClick = { onCambio(ajustes.copy(estilo = e)) },
                )
            }
        }
        Nota("También puedes cambiar de estilo deslizando el reloj a los lados.")
        if (estilosDisponibles.size < EstiloReloj.entries.size) {
            Nota("Los estilos apagados llegan en las próximas fases.")
        }

        // ---- Cambio automático de estilo ----
        TituloSeccion("Cambio automático de estilo")
        FilaPasos(
            texto = "Cada",
            valor = if (ajustes.rotacionMin == 0) "Apagado" else "${ajustes.rotacionMin} min",
            // coerceIn: no bajar de 0 (apagado) ni pasar de 120 minutos.
            onMenos = { onCambio(ajustes.copy(rotacionMin = (ajustes.rotacionMin - 1).coerceIn(0, ROTACION_MAX_MIN))) },
            onMas = { onCambio(ajustes.copy(rotacionMin = (ajustes.rotacionMin + 1).coerceIn(0, ROTACION_MAX_MIN))) },
        )
        Nota("Pasa por Minimalista, Siete segmentos y Tarjetas en las horas redondas (con 10 min: a las 10:00, 10:10, 10:20…). Se pausa durante el modo noche automático.")

        // ---- Tono de las tarjetas ----
        TituloSeccion("Tono de las tarjetas")
        FilaPastillas {
            TonoTarjetas.entries.forEach { t ->
                Pastilla(t.nombre, t == ajustes.tonoTarjetas, acento) {
                    onCambio(ajustes.copy(tonoTarjetas = t))
                }
            }
        }
        Nota("Se usa en el estilo Tarjetas.")

        // ---- Orientación ----
        TituloSeccion("Orientación")
        FilaPastillas {
            Orientacion.entries.forEach { o ->
                Pastilla(o.nombre, o == ajustes.orientacion, acento) {
                    onCambio(ajustes.copy(orientacion = o))
                }
            }
        }
        Nota("Automática gira con el teléfono aunque tengas el giro bloqueado. Vertical y Horizontal se quedan fijas.")

        // ---- Formato de hora ----
        TituloSeccion("Formato de hora")
        FilaPastillas {
            Pastilla("24 h", ajustes.formato24h, acento) { onCambio(ajustes.copy(formato24h = true)) }
            Pastilla("12 h", !ajustes.formato24h, acento) { onCambio(ajustes.copy(formato24h = false)) }
        }

        // ---- Batería ----
        TituloSeccion("Batería")
        FilaInterruptor(
            texto = "Mostrar la batería",
            activo = ajustes.mostrarBateria,
            acento = acento,
            onCambio = { activo -> onCambio(ajustes.copy(mostrarBateria = activo)) },
        )
        Nota("Arriba del reloj, con un rayo cuando el teléfono está conectado al cargador.")

        // ---- Ubicación del clima ----
        TituloSeccion("Ubicación del clima")
        FilaInterruptor(
            texto = "Automática",
            activo = ajustes.ubicacionAuto,
            acento = acento,
            onCambio = { activo -> onCambio(ajustes.copy(ubicacionAuto = activo)) },
        )
        if (ajustes.ubicacionAuto) {
            val lugar = ubicacion.lugarAuto
            when {
                !ubicacion.tienePermiso -> {
                    Spacer(modifier = Modifier.height(10.dp))
                    FilaPastillas { Pastilla("Permitir ubicación", false, acento, onClick = onPermitirUbicacion) }
                    Nota("Sin permiso no se puede saber en qué ciudad estás. También puedes apagar «Automática» y buscar tu ciudad.")
                }
                lugar == null -> Nota("Buscando tu ubicación… Necesita la ubicación del teléfono encendida y wifi o datos.")
                else -> Nota("Ahora: ${textoLugar(lugar)}. Se revisa al abrir la app y cada 3 horas, con la red (sin GPS).")
            }
        } else {
            BuscadorCiudad(
                elegido = ajustes.lugarManual,
                acento = acento,
                onBuscar = onBuscarCiudad,
                onElegir = { lugar -> onCambio(ajustes.copy(lugarManual = lugar)) },
            )
        }
        Nota("Para el clima solo se envía a Open-Meteo la posición aproximada, redondeada a 1 km.")

        // ---- Horario nocturno ----
        TituloSeccion("Horario nocturno")
        FilaPasos(
            texto = "Empieza",
            valor = textoMinutosDelDia(ajustes.nocheInicioMin),
            onMenos = { onCambio(ajustes.copy(nocheInicioMin = moverHorario(ajustes.nocheInicioMin, -PASO_HORARIO_MIN))) },
            onMas = { onCambio(ajustes.copy(nocheInicioMin = moverHorario(ajustes.nocheInicioMin, PASO_HORARIO_MIN))) },
        )
        FilaPasos(
            texto = "Termina",
            valor = textoMinutosDelDia(ajustes.nocheFinMin),
            onMenos = { onCambio(ajustes.copy(nocheFinMin = moverHorario(ajustes.nocheFinMin, -PASO_HORARIO_MIN))) },
            onMas = { onCambio(ajustes.copy(nocheFinMin = moverHorario(ajustes.nocheFinMin, PASO_HORARIO_MIN))) },
        )

        // ---- Brillo nocturno ----
        TituloSeccion("Brillo nocturno")
        FilaPastillas {
            OPCIONES_BRILLO.forEach { b ->
                Pastilla("${(b * 100).toInt()} %", b == ajustes.brilloNoche, acento) {
                    onCambio(ajustes.copy(brilloNoche = b))
                }
            }
        }

        // ---- Modo noche automático ----
        Spacer(modifier = Modifier.height(18.dp))
        FilaInterruptor(
            texto = "Modo noche automático",
            activo = ajustes.modoNocheAuto,
            acento = acento,
            onCambio = { activo -> onCambio(ajustes.copy(modoNocheAuto = activo)) },
        )
        Nota("En el horario nocturno la pantalla baja al brillo elegido y, si activas esto, cambia sola al modo noche.")

        // ---- Acerca de ----
        // BuildConfig la genera Gradle al compilar: VERSION_NAME sale de build.gradle.kts.
        TituloSeccion("Acerca de")
        Nota("Reloj de mesa ${BuildConfig.VERSION_NAME} · gratis, sin anuncios y de código abierto.")
        Nota("Hecho por $AUTOR.")
        // Lo que piden las licencias: crédito con enlace a la fuente y a la licencia,
        // y avisar si los datos se cambiaron (CC BY 4.0).
        NotaConEnlaces(
            "Datos del clima: " to null,
            "Open-Meteo.com" to "https://open-meteo.com/",
            ", con licencia " to null,
            "CC BY 4.0" to "https://creativecommons.org/licenses/by/4.0/",
            ". La temperatura se muestra redondeada y la descripción, traducida al español." to null,
        )
        NotaConEnlaces(
            "Búsqueda de ciudades: Open-Meteo.com, con datos de " to null,
            "GeoNames" to "https://www.geonames.org/",
            " (CC BY 4.0)." to null,
        )
        NotaConEnlaces(
            "Fuentes: Outfit, Oswald y Share Tech Mono, con licencia " to null,
            "SIL OFL 1.1" to "https://openfontlicense.org/",
            "." to null,
        )
        NotaConEnlaces(
            "Hecha con Kotlin, Jetpack Compose y AndroidX, con licencia " to null,
            "Apache 2.0" to "https://www.apache.org/licenses/LICENSE-2.0",
            "." to null,
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}

/** Fila de pastillas que salta a la siguiente línea si no caben. */
@Composable
private fun FilaPastillas(contenido: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        contenido()
    }
}

/** 1320 → "22:00". */
private fun textoMinutosDelDia(minutos: Int): String = "${dosCifras(minutos / 60)}:${dosCifras(minutos % 60)}"

/**
 * Suma o resta minutos dando la vuelta al día: 23:30 + 30 min = 00:00.
 * `mod` (a diferencia de % en C) siempre da un resultado positivo: (-30).mod(1440) = 1410.
 */
private fun moverHorario(minutos: Int, cambio: Int): Int = (minutos + cambio).mod(24 * 60)
