# Desk Clock

An Android desk clock, built to give a **Samsung Galaxy S7 Edge** (Android 8) a second life.
Full screen, four styles, the weather where you are and a dim red night mode.
Free, ad-free and open source. The app's interface is in Spanish.

**[Versión en español](README.md)**

<p align="center">
  <img src="docs/capturas/portada.png" alt="The four styles: Minimalist, Seven-segment, Flip cards and Night mode" width="100%">
</p>

## Features

- **Four styles**, switched by swiping sideways:
  - **Minimalist:** thin digits that roll when they change.
  - **Seven-segment:** like an LED clock, with a glow and a blinking colon.
  - **Flip cards:** cards that flip over, in a dark or a white tone.
  - **Night mode:** dim red, so it doesn't dazzle you in the dark.
- **10 colors** for the clock.
- **Current weather** from [Open-Meteo](https://open-meteo.com/), refreshed every 30 minutes. Offline, it shows the last saved reading.
- **Phone battery:** a battery icon with the percentage and a bolt while plugged in, so you know the cable is making contact. It can be hidden.
- **Automatic city** with the approximate location permission (Wi-Fi or cell network, no GPS). If you'd rather not grant it, **search for your city by name** in the settings. Open-Meteo only gets the position rounded to 1 km.
- **Night schedule:** lowers the brightness (5 % to 50 %) and can switch to night mode by itself.
- **Automatic style change** every 1 to 120 minutes.
- **Orientation:** automatic, or locked to portrait or landscape.
- **Burn-in protection** for the AMOLED screen: the whole clock shifts up to ±8 dp every minute.
- **Always on**, and shown over the lock screen.
- **Android screen saver:** pick it in *Settings → Display → Screen saver* and the clock shows up by itself while the phone charges, without opening the app. It is the closest an app can get to *Always On Display*: the near-off screen mode is controlled by the system alone.
- **Settings** open with a long press anywhere.

## Download

Download the APK from the **[latest release](https://github.com/juanemmanuel2220-star/reloj-mesa/releases/latest)** and install it on a phone with Android 8.0 or newer.
Android will ask you to allow installing apps from unknown sources.

To check that the APK is genuine, its signing certificate must have this SHA-256 fingerprint:

```
69:95:34:07:C6:E3:E0:76:36:26:DD:3B:16:15:A0:A4:86:4F:F1:DF:8F:91:B0:06:3E:A5:1E:57:59:21:0A:B3
```

## Screenshots

| Minimalist | Seven-segment | Flip cards | Night mode |
|:---:|:---:|:---:|:---:|
| <img src="docs/capturas/minimalista.png" width="200"> | <img src="docs/capturas/segmentos.png" width="200"> | <img src="docs/capturas/tarjetas.png" width="200"> | <img src="docs/capturas/noche.png" width="200"> |

| Landscape | Settings |
|:---:|:---:|
| <img src="docs/capturas/horizontal.png" width="420"> | <img src="docs/capturas/ajustes.png" width="200"> |

## How it's built

| | |
|---|---|
| Language | Kotlin 2.5 |
| UI | Jetpack Compose (BOM 2026.12.00), no Material: the settings sheet and its controls are hand-made |
| Settings | DataStore Preferences 1.3.0 |
| Weather | `HttpURLConnection` + `org.json`, both part of Android: no networking libraries |
| Location | Android's `LocationManager` and `Geocoder`: no Google Play Services |
| Build | Android Gradle Plugin 9.5.3, Gradle 9.9.3, JDK 17 |
| Android | minSdk 26 (Android 8.0), targetSdk 37 |

```
app/src/main/java/.../relojmesa/
├── MainActivity.kt        window: full screen, always on, brightness, orientation
├── AppReloj.kt            ties it all together: settings, time, weather, night schedule
├── PantallaReloj.kt       style pages, scaling and burn-in protection
├── reloj/                 time that ticks every second, formats, night schedule, rotation
├── estilos/               the four styles and the seven-segment table
├── clima/                 weather download, cache and codes, hand-drawn icons
├── ajustes/               what is saved, how it is saved, and the settings sheet
└── ui/                    fonts, scaling, palette and shared animations
```

Some design decisions:

- **The time ticks in step with each second.** Each loop works out how long until the next second, instead of always waiting 1000 ms. The clock never drifts, and it corrects itself if the time or the time zone changes.
- **Scaled layout.** Each style is designed on a 540×960 (portrait) or 960×540 (landscape) frame and scaled to fit the screen without stretching. On screens with other proportions (taller phones, tablets, foldables) the whole design is centered and the extra space becomes a black margin; nothing sits under a punch-hole camera either. It ignores the system font size, so the digits always fit.
- **Made for Android 8.** That version has no blur, so the glow of the segments is faked with semi-transparent layers.
- **Each seven-segment digit is cached as an image** (`CompositingStrategy.Offscreen`). The blinking colon and the burn-in shift don't have to repaint the glow.
- **The logic doesn't depend on Android.** The segment table, the weather codes, the formats, the night schedule, the burn-in walk and the style rotation are plain Kotlin functions, covered by unit tests.

## Performance

Measured on the Galaxy S7 Edge with the release build:

- **Stable memory** over one hour: between 112 and 123 MB, with no growth.
- **CPU:** about 7 % of one core, under 1 % of the total.
- **Seven-segment:** caching each digit as an image cut the draw time per frame from 15.8 ms to 6.8 ms.
- **Release APK:** 1.3 MB.

## Build and install

You need JDK 17 and the Android SDK with platform 37.2.

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`./gradlew assembleRelease` builds the R8-optimized version. To install it, you have to sign it with your own key.

## Tests

```bash
./gradlew testDebugUnitTest
```

There are 35 tests, and they run on the computer, without a phone. They cover:
- the seven-segment table;
- the weather codes and temperature rounding;
- the time formats (24 h and 12 h) and the dates in Mexican Spanish;
- the night schedule across midnight;
- that the burn-in shift never goes past ±8 dp;
- the automatic style change;
- battery: the percentage with scales other than 100, and whether it's plugged in;
- location: rounding to 1 km, coordinates written with a dot even when the phone uses a decimal comma, and never showing another city's weather.

## Credits and licenses

- **Code:** [MIT](LICENSE) license © 2026 Emmanuel Luna.
- **Weather data:** [Open-Meteo.com](https://open-meteo.com/), licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The app rounds the temperature and translates the description into Spanish.
- **City search:** [Open-Meteo.com](https://open-meteo.com/), with data from [GeoNames](https://www.geonames.org/) ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)).
- **Fonts:**
  - [Outfit](https://github.com/Outfitio/Outfit-Fonts) and [Oswald](https://github.com/googlefonts/OswaldFont), trimmed to the weights the app uses;
  - [Share Tech Mono](https://fonts.google.com/specimen/Share+Tech+Mono), unmodified.

  All three are licensed under the [SIL OFL 1.1](https://openfontlicense.org/); the license texts are in [`licencias/fuentes`](licencias/fuentes).
- **Kotlin, Jetpack Compose and AndroidX:** [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) license.
