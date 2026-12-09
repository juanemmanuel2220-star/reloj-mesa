// app/build.gradle.kts: cómo se construye la app.
// Es como un Makefile: dice qué compilar, para qué versiones de Android y con qué bibliotecas.

import java.util.Properties

// Firma de la versión release. La llave y su contraseña viven FUERA del repositorio,
// en ~/.config/reloj-mesa/, y nunca se suben a GitHub. Si ese archivo no existe
// (por ejemplo, alguien que clona el proyecto), la versión release sale sin firmar.
val archivoFirma = File(System.getProperty("user.home"), ".config/reloj-mesa/firma.properties")
val firma = Properties().apply {
    if (archivoFirma.exists()) archivoFirma.inputStream().use { load(it) }
}

plugins {
    id("com.android.application")            // esto es una app (no una biblioteca)
    id("org.jetbrains.kotlin.plugin.compose") // activa el compilador de Compose
}

android {
    // Paquete del código Kotlin (y nombre interno de los recursos, R).
    namespace = "io.github.juanemmanuel2220star.relojmesa"

    // Compilamos contra Android 37.2 (el más nuevo estable). Compose 1.13 pide 37.1 o más.
    // Esto NO cambia en qué teléfonos funciona la app: eso lo decide minSdk.
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        // Identificador único de la app en el teléfono.
        applicationId = "io.github.juanemmanuel2220star.relojmesa"
        minSdk = 26        // Android 8.0: lo mínimo, el de tu S7 Edge
        targetSdk = 37     // la versión para la que la probamos y optimizamos
        versionCode = 10   // número interno; sube con cada versión publicada
        versionName = "1.0.0"
    }

    signingConfigs {
        if (archivoFirma.exists()) {
            create("release") {
                storeFile = file(firma.getProperty("storeFile"))
                storePassword = firma.getProperty("storePassword")
                keyAlias = firma.getProperty("keyAlias")
                keyPassword = firma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // La versión para publicar. R8 optimiza y encoge el código: quita lo que no se usa
        // y simplifica el resto. Con Compose, la diferencia de fluidez frente a debug es grande.
        release {
            isMinifyEnabled = true      // R8: optimizar y quitar código sin usar
            isShrinkResources = true    // quitar recursos sin usar (solo funciona con R8)
            if (archivoFirma.exists()) signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        // Versión del lenguaje Java/Kotlin bytecode que se genera.
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true     // usamos Jetpack Compose para la interfaz
        buildConfig = true // genera la clase BuildConfig (con VERSION_NAME para "Acerca de")
    }
}

dependencies {
    // BOM ("lista de materiales"): fija versiones de Compose que funcionan juntas,
    // así las bibliotecas de Compose de abajo no llevan número de versión.
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))

    // Permite que una Activity muestre Compose (setContent { ... }).
    implementation("androidx.activity:activity-compose:1.13.0")

    // Bloques básicos de Compose: Box, Text, Modifier.background, etc.
    implementation("androidx.compose.foundation:foundation")

    // Animaciones (AnimatedContent, tween...). Ya venía dentro de foundation;
    // la declaramos porque la usamos directamente.
    implementation("androidx.compose.animation:animation")

    // DataStore (Preferences): guarda los ajustes en un archivo, sin congelar la pantalla.
    implementation("androidx.datastore:datastore-preferences:1.3.0")

    // Pruebas unitarias: corren en la computadora (sin teléfono) con ./gradlew test.
    // testImplementation = solo para las pruebas; NO entra en la app.
    testImplementation("junit:junit:4.13.2")
}
