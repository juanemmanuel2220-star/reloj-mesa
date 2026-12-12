# Reloj de mesa

Reloj de mesa para Android, hecho para darle una segunda vida a un **Samsung Galaxy S7 Edge** (Android 8).
Pantalla completa, cuatro estilos, el clima de tu ciudad y un modo noche en rojo tenue.
Gratis, sin anuncios y de código abierto.

**[English version](README.en.md)**

<p align="center">
  <img src="docs/capturas/portada.png" alt="Los cuatro estilos: Minimalista, Siete segmentos, Tarjetas y Modo noche" width="100%">
</p>

## Funciones

- **Cuatro estilos** que se cambian deslizando a los lados:
  - **Minimalista:** números delgados que ruedan al cambiar.
  - **Siete segmentos:** como un reloj de LED, con resplandor y dos puntos que parpadean.
  - **Tarjetas:** tarjetas que se voltean, en tono oscuro o blanco.
  - **Modo noche:** rojo tenue para no deslumbrar en la oscuridad.
- **10 colores** para el reloj.
- **Clima actual** de [Open-Meteo](https://open-meteo.com/), actualizado cada 30 minutos. Sin internet muestra el último dato guardado.
- **Batería del teléfono:** pila con el porcentaje y un rayo cuando está conectado, para saber que el cable hace contacto. Se puede ocultar.
- **Ciudad automática** con el permiso de ubicación aproximada (wifi o red celular, sin GPS). Si prefieres no darlo, la **buscas por nombre** en los ajustes. A Open-Meteo solo se le envía la posición redondeada a 1 km.
- **Horario nocturno:** baja el brillo (de 5 % a 50 %) y, si quieres, cambia solo al modo noche.
- **Cambio automático de estilo** cada 1 a 120 minutos.
- **Orientación** automática o fija en vertical u horizontal.
- **Protección contra quemado** de la pantalla AMOLED: todo el reloj se mueve hasta ±8 dp cada minuto.
- **Siempre encendida** y visible sobre la pantalla de bloqueo.
- **Protector de pantalla** de Android: elígela en *Ajustes → Pantalla → Protector de pantalla* y el reloj aparece solo mientras el teléfono se carga, sin abrir la app. Es lo más parecido al *Always On Display* que permite Android a una app: el modo de pantalla casi apagada solo lo controla el sistema.
- **Ajustes** con una pulsación larga en cualquier parte.

## Descargar

Descarga el APK de la **[última versión](https://github.com/juanemmanuel2220-star/reloj-mesa/releases/latest)** e instálalo en un teléfono con Android 8.0 o más nuevo.
Android te pedirá permiso para instalar apps de fuentes desconocidas.

Para comprobar que el APK es original, su certificado de firma debe tener esta huella SHA-256:

```
69:95:34:07:C6:E3:E0:76:36:26:DD:3B:16:15:A0:A4:86:4F:F1:DF:8F:91:B0:06:3E:A5:1E:57:59:21:0A:B3
```

## Capturas

| Minimalista | Siete segmentos | Tarjetas | Modo noche |
|:---:|:---:|:---:|:---:|
| <img src="docs/capturas/minimalista.png" width="200"> | <img src="docs/capturas/segmentos.png" width="200"> | <img src="docs/capturas/tarjetas.png" width="200"> | <img src="docs/capturas/noche.png" width="200"> |

| En horizontal | Ajustes |
|:---:|:---:|
| <img src="docs/capturas/horizontal.png" width="420"> | <img src="docs/capturas/ajustes.png" width="200"> |

## Cómo está hecha

| | |
|---|---|
| Lenguaje | Kotlin 2.5 |
| Interfaz | Jetpack Compose (BOM 2026.12.00), sin Material: la hoja y los controles están hechos a mano |
| Ajustes | DataStore Preferences 1.3.0 |
| Clima | `HttpURLConnection` + `org.json`, que vienen en Android: sin bibliotecas de red |
| Ubicación | `LocationManager` y `Geocoder` de Android: sin Google Play Services |
| Compilación | Android Gradle Plugin 9.5.3, Gradle 9.9.3, JDK 17 |
| Android | minSdk 26 (Android 8.0), targetSdk 37 |

```
app/src/main/java/.../relojmesa/
├── MainActivity.kt        ventana: pantalla completa, siempre encendida, brillo, orientación
├── AppReloj.kt            une todo: ajustes, hora, clima, horario nocturno
├── PantallaReloj.kt       páginas de estilos, escala y protección contra quemado
├── reloj/                 hora que avanza cada segundo, formatos, horario nocturno, rotación
├── estilos/               los cuatro estilos y la tabla de siete segmentos
├── clima/                 descarga, caché y códigos del clima, íconos dibujados a mano
├── ajustes/               qué se guarda, cómo se guarda y la hoja de ajustes
└── ui/                    fuentes, escala, paleta y animaciones compartidas
```

Algunas decisiones:

- **La hora avanza sincronizada con cada segundo.** Cada vuelta calcula cuánto falta para el siguiente segundo, en lugar de esperar 1000 ms fijos. Así no se atrasa, y si cambian la hora o la zona horaria se corrige sola.
- **Diseño a escala.** Cada estilo se diseña en un marco de 540×960 (vertical) o 960×540 (horizontal) y se escala a la pantalla sin deformarse. En pantallas con otra proporción (teléfonos más alargados, tablets, plegables) el diseño completo se centra y lo que sobra queda como margen negro; tampoco queda nada debajo de la cámara perforada. Además ignora el tamaño de letra del sistema, para que los números siempre quepan.
- **Hecha para Android 8.** El desenfoque no existe en esa versión, así que el resplandor de los segmentos se imita con capas semitransparentes.
- **Cada dígito de siete segmentos se guarda como imagen** (`CompositingStrategy.Offscreen`). El parpadeo y el movimiento contra quemado no tienen que volver a pintar el resplandor.
- **La lógica no depende de Android.** La tabla de segmentos, los códigos del clima, los formatos, el horario nocturno, el recorrido contra quemado y la rotación de estilos son funciones de Kotlin puro, probadas con pruebas unitarias.

## Rendimiento

Medido en el Galaxy S7 Edge con la versión release:

- **Memoria estable** durante una hora: entre 112 y 123 MB, sin crecer.
- **Procesador:** alrededor del 7 % de un núcleo, menos del 1 % del total.
- **Siete segmentos:** guardar cada dígito como imagen bajó el tiempo de dibujo de 15.8 ms a 6.8 ms por cuadro.
- **APK release:** 1.3 MB.

## Compilar e instalar

Necesitas el JDK 17 y el Android SDK con la plataforma 37.2.

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`./gradlew assembleRelease` genera la versión optimizada con R8. Para instalarla tienes que firmarla con tu propia llave.

## Pruebas

```bash
./gradlew testDebugUnitTest
```

Son 35 pruebas que corren en la computadora, sin teléfono:
- la tabla de siete segmentos;
- los códigos del clima y el redondeo de la temperatura;
- los formatos de hora (24 h y 12 h) y de fecha en español de México;
- el horario nocturno que cruza la medianoche;
- que el movimiento contra quemado nunca pase de ±8 dp;
- el cambio automático de estilo;
- la batería: el porcentaje con escalas distintas de 100 y el cable conectado;
- la ubicación: el redondeo a 1 km, las coordenadas con punto aunque el teléfono use coma decimal, y que no se muestre el clima de otra ciudad.

## Créditos y licencias

- **Código:** licencia [MIT](LICENSE) © 2026 Emmanuel Luna.
- **Datos del clima:** [Open-Meteo.com](https://open-meteo.com/), con licencia [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). La app muestra la temperatura redondeada y la descripción traducida al español.
- **Búsqueda de ciudades:** [Open-Meteo.com](https://open-meteo.com/), con datos de [GeoNames](https://www.geonames.org/) ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)).
- **Fuentes:**
  - [Outfit](https://github.com/Outfitio/Outfit-Fonts) y [Oswald](https://github.com/googlefonts/OswaldFont), recortadas a los grosores que se usan;
  - [Share Tech Mono](https://fonts.google.com/specimen/Share+Tech+Mono), sin cambios.

  Las tres tienen licencia [SIL OFL 1.1](https://openfontlicense.org/); los textos están en [`licencias/fuentes`](licencias/fuentes).
- **Kotlin, Jetpack Compose y AndroidX:** licencia [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).
