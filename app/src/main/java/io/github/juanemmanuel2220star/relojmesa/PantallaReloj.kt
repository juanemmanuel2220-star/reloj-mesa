package io.github.juanemmanuel2220star.relojmesa

import io.github.juanemmanuel2220star.relojmesa.reloj.EstadoBateria
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import io.github.juanemmanuel2220star.relojmesa.ajustes.Ajustes
import io.github.juanemmanuel2220star.relojmesa.ajustes.EstiloReloj
import io.github.juanemmanuel2220star.relojmesa.clima.InfoClima
import io.github.juanemmanuel2220star.relojmesa.estilos.EstiloMinimalista
import io.github.juanemmanuel2220star.relojmesa.estilos.EstiloModoNoche
import io.github.juanemmanuel2220star.relojmesa.estilos.EstiloSieteSegmentos
import io.github.juanemmanuel2220star.relojmesa.estilos.EstiloTarjetas
import io.github.juanemmanuel2220star.relojmesa.ui.Escala
import io.github.juanemmanuel2220star.relojmesa.ui.antiQuemado
import io.github.juanemmanuel2220star.relojmesa.ui.colorPorId
import java.time.LocalDateTime
import kotlin.math.min

/** Los estilos, en el orden en que aparecen al deslizar. */
val ESTILOS_DISPONIBLES: List<EstiloReloj> = listOf(
    EstiloReloj.MINIMALISTA,
    EstiloReloj.SEGMENTOS,
    EstiloReloj.TARJETAS,
    EstiloReloj.NOCHE,
)

/**
 * La pantalla del reloj: mide la pantalla, decide si está vertical u horizontal,
 * calcula la escala y muestra los estilos en páginas que se cambian deslizando.
 *
 * - Una pulsación larga en cualquier parte llama a `onPulsacionLarga` (abre los ajustes).
 * - Al terminar de deslizar a otro estilo, llama a `onCambioEstilo` (para guardarlo).
 * - Si `forzarModoNoche` es verdadero (modo noche automático en horario nocturno),
 *   muestra el modo noche en lugar de las páginas.
 */
@Composable
fun PantallaReloj(
    hora: LocalDateTime,
    ajustes: Ajustes,
    onPulsacionLarga: () -> Unit,
    onCambioEstilo: (EstiloReloj) -> Unit,
    forzarModoNoche: Boolean,
    clima: InfoClima,
    ciudad: String,
    bateria: EstadoBateria?,
) {
    val vibracion = LocalHapticFeedback.current

    // Página del estilo guardado (si no está disponible, la primera).
    // coerceAtLeast(0): indexOf da -1 si no lo encuentra; lo convertimos en 0.
    val paginaGuardada = ESTILOS_DISPONIBLES.indexOf(ajustes.estilo).coerceAtLeast(0)

    // Estado del pager: en qué página está y si se está deslizando.
    val estadoPager = rememberPagerState(initialPage = paginaGuardada) { ESTILOS_DISPONIBLES.size }

    // rememberUpdatedState: el efecto de abajo se lanza UNA vez y vive mucho tiempo.
    // Si usara `onCambioEstilo` directamente, se quedaría con la versión de la primera vez
    // (con ajustes viejos adentro). Así siempre llama a la versión más reciente.
    val cambioEstiloActual by rememberUpdatedState(onCambioEstilo)

    // LaunchedEffect lanza una corrutina atada a esta pantalla.
    // snapshotFlow convierte "la página donde se detuvo el pager" en un flujo:
    // cada vez que el usuario termina de deslizar a otra página, llega su número.
    LaunchedEffect(estadoPager) {
        snapshotFlow { estadoPager.settledPage }.collect { pagina ->
            cambioEstiloActual(ESTILOS_DISPONIBLES[pagina])
        }
    }

    // Si el estilo cambia desde la hoja de ajustes, movemos el pager a esa página.
    // El efecto se vuelve a lanzar cada vez que cambia `paginaGuardada`.
    LaunchedEffect(paginaGuardada) {
        if (estadoPager.settledPage != paginaGuardada) {
            estadoPager.animateScrollToPage(paginaGuardada)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        vibracion.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPulsacionLarga()
                    },
                )
            }
            // Nada importante debajo de la cámara perforada o del recorte de la pantalla
            // (en el S7 no hay recorte y esto mide 0).
            .windowInsetsPadding(WindowInsets.displayCutout),
    ) {
        val horizontal = maxWidth > maxHeight
        val anchoDiseno = if (horizontal) 960f else 540f
        val altoDiseno = if (horizontal) 540f else 960f
        val dpPorUnidad = min(maxWidth.value / anchoDiseno, maxHeight.value / altoDiseno)
        val escala = Escala(dpPorUnidad, LocalDensity.current)
        val colorReloj = colorPorId(ajustes.colorId).color
        // El marco del diseño ya escalado. Con la proporción del S7 (16:9) ocupa toda
        // la pantalla; en pantallas más alargadas, más anchas o casi cuadradas, sobra
        // espacio por un lado y el marco se centra (ver MarcoDiseno).
        val anchoMarco = escala.dp(anchoDiseno)
        val altoMarco = escala.dp(altoDiseno)

        // Crossfade: fundido de 1.2 s entre el reloj normal y el modo noche automático.
        // antiQuemado: todo el reloj se mueve hasta ±8 dp, un paso cada minuto.
        Crossfade(
            targetState = forzarModoNoche,
            modifier = Modifier.antiQuemado(hora.minute),
            animationSpec = tween(1200),
            label = "nocheAuto",
        ) { forzar ->
            if (forzar) {
                // Modo noche automático: se muestra el modo noche sin cambiar el estilo guardado.
                // Al terminar el horario nocturno, vuelve solo al estilo que tenías.
                MarcoDiseno(anchoMarco, altoMarco) {
                    EstiloModoNoche(hora, horizontal, escala, ajustes.formato24h, clima, bateria)
                }
            } else {
                // HorizontalPager: páginas una al lado de otra; se cambian deslizando a los lados.
                // La lambda recibe el número de página y dibuja lo que va en ella.
                // El pager ocupa toda la pantalla (se desliza desde cualquier parte);
                // cada página dibuja su estilo dentro del marco centrado.
                HorizontalPager(state = estadoPager, modifier = Modifier.fillMaxSize()) { pagina ->
                    MarcoDiseno(anchoMarco, altoMarco) {
                        // `when` es como un switch de C, pero sin "break" y revisa que cubras todos los casos.
                        when (ESTILOS_DISPONIBLES[pagina]) {
                            EstiloReloj.MINIMALISTA -> EstiloMinimalista(
                                hora = hora,
                                horizontal = horizontal,
                                escala = escala,
                                colorReloj = colorReloj,
                                formato24h = ajustes.formato24h,
                                clima = clima,
                                bateria = bateria,
                                ciudad = ciudad,
                            )
                            EstiloReloj.SEGMENTOS -> EstiloSieteSegmentos(
                                hora = hora,
                                horizontal = horizontal,
                                escala = escala,
                                colorId = ajustes.colorId,
                                formato24h = ajustes.formato24h,
                                clima = clima,
                                bateria = bateria,
                                ciudad = ciudad,
                            )
                            EstiloReloj.TARJETAS -> EstiloTarjetas(
                                hora = hora,
                                horizontal = horizontal,
                                escala = escala,
                                colorReloj = colorReloj,
                                tono = ajustes.tonoTarjetas,
                                formato24h = ajustes.formato24h,
                                clima = clima,
                                bateria = bateria,
                                ciudad = ciudad,
                            )
                            EstiloReloj.NOCHE -> EstiloModoNoche(hora, horizontal, escala, ajustes.formato24h, clima, bateria)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Centra el diseño en la pantalla, con su tamaño de diseño ya escalado.
 *
 * Sin este marco, cada estilo pegaba la ciudad arriba y la fecha abajo contra los
 * bordes REALES de la pantalla: en un teléfono más alargado que el S7 (por ejemplo
 * 20:9) quedaban huecos grandes entre ellas y la hora. Con el marco, el reloj se ve
 * igual en cualquier proporción, y lo que sobra es un margen negro alrededor.
 * Es como dibujar en un lienzo de tamaño fijo y centrarlo en la ventana.
 */
@Composable
private fun MarcoDiseno(ancho: Dp, alto: Dp, contenido: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.size(ancho, alto)) { contenido() }
    }
}
