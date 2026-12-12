package io.github.juanemmanuel2220star.relojmesa.ajustes

import io.github.juanemmanuel2220star.relojmesa.clima.Lugar
import io.github.juanemmanuel2220star.relojmesa.ui.COLOR_POR_DEFECTO

// `enum class` = como un enum de C: una lista cerrada de opciones con nombre.
// La diferencia: en Kotlin cada opción puede llevar datos (aquí, su nombre visible).

/** Los cuatro estilos de reloj. */
enum class EstiloReloj(val nombre: String) {
    MINIMALISTA("Minimalista"),
    SEGMENTOS("Siete segmentos"),
    TARJETAS("Tarjetas"),
    NOCHE("Modo noche"),
}

/** Tono de las tarjetas que voltean (fase 5). */
enum class TonoTarjetas(val nombre: String) {
    OSCURO("Oscuro"),
    BLANCO("Blanco"),
}

/** Orientación de la pantalla (fase 8). */
enum class Orientacion(val nombre: String) {
    AUTOMATICA("Automática"),
    VERTICAL("Vertical"),
    HORIZONTAL("Horizontal"),
}

/**
 * Todos los ajustes de la app, juntos en un solo valor.
 *
 * Cada campo tiene su valor por defecto, así que `Ajustes()` da la configuración inicial.
 * Es INMUTABLE (todo es `val`): para cambiar algo se crea una copia,
 * por ejemplo  ajustes.copy(formato24h = false).
 */
data class Ajustes(
    val colorId: String = COLOR_POR_DEFECTO,
    val estilo: EstiloReloj = EstiloReloj.MINIMALISTA,
    val tonoTarjetas: TonoTarjetas = TonoTarjetas.OSCURO,
    val orientacion: Orientacion = Orientacion.AUTOMATICA,
    val formato24h: Boolean = true,
    /** Inicio del horario nocturno, en minutos desde la medianoche (22:00 = 1320). */
    val nocheInicioMin: Int = 22 * 60,
    /** Fin del horario nocturno, en minutos desde la medianoche (07:00 = 420). */
    val nocheFinMin: Int = 7 * 60,
    /** Brillo de la pantalla en el horario nocturno: de 0.0 (mínimo) a 1.0 (máximo). */
    val brilloNoche: Float = 0.1f,
    /** Cambiar solo al estilo "Modo noche" durante el horario nocturno. */
    val modoNocheAuto: Boolean = false,
    /** Cambiar de estilo automáticamente cada tantos minutos. 0 = apagado. */
    val rotacionMin: Int = 0,
    /** Saber la ciudad con la ubicación del teléfono. Si está apagado, se usa `lugarManual`. */
    val ubicacionAuto: Boolean = true,
    /** La ciudad elegida en el buscador (null = ninguna todavía). */
    val lugarManual: Lugar? = null,
    /** Mostrar el indicador de batería en el reloj. */
    val mostrarBateria: Boolean = true,
)
