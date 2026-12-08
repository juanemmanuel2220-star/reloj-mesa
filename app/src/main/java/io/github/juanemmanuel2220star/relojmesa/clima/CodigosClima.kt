package io.github.juanemmanuel2220star.relojmesa.clima

/*
 * Códigos del clima de la Organización Meteorológica Mundial (WMO), que usa Open-Meteo.
 * Kotlin "puro" (nada de Android): se prueba con pruebas unitarias en la fase 10.
 */

/** Descripción en español de un código WMO. Si el código es desconocido, regresa "". */
fun descripcionClima(codigo: Int): String = when (codigo) {
    0 -> "Despejado"
    1 -> "Mayormente despejado"
    2 -> "Parcialmente nublado"
    3 -> "Nublado"
    45, 48 -> "Niebla"                 // varias opciones separadas por comas, como varios `case` en C
    51, 53, 55 -> "Llovizna"
    56, 57 -> "Llovizna helada"
    61, 63, 65 -> "Lluvia"
    66, 67 -> "Lluvia helada"
    71, 73, 75 -> "Nieve"
    77 -> "Nieve granulada"
    80, 81, 82 -> "Chubascos"
    85, 86 -> "Chubascos de nieve"
    95 -> "Tormenta"
    96, 99 -> "Tormenta con granizo"
    else -> ""
}

/** Qué ícono dibujar. */
enum class TipoIcono { SOL, LUNA, NUBE }

/**
 * Ícono para un código y la hora del día:
 * cielo despejado o casi (0 y 1) → sol de día o luna de noche; todo lo demás → nube.
 */
fun iconoClima(codigo: Int, esDeDia: Boolean): TipoIcono = when (codigo) {
    0, 1 -> if (esDeDia) TipoIcono.SOL else TipoIcono.LUNA
    else -> TipoIcono.NUBE
}
