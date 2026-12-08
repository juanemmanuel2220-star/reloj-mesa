// build.gradle.kts (raíz): solo fija las VERSIONES de los plugins.
// "apply false" = "conócelo, pero no lo uses aquí"; se usan en app/build.gradle.kts.

plugins {
    // Android Gradle Plugin: sabe convertir el código en un .apk.
    // Desde AGP 9 ya trae Kotlin integrado (no hace falta el plugin kotlin-android).
    id("com.android.application") version "9.5.3" apply false

    // Compilador de Compose. Su versión es la de Kotlin: al declararla 2.5.0,
    // Gradle usa Kotlin 2.5.0 para todo el proyecto.
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
