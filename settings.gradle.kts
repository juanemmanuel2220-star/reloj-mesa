// settings.gradle.kts: lo primero que lee Gradle.
// Dice de dónde bajar plugins y bibliotecas, y qué módulos tiene el proyecto.

pluginManagement {
    // De dónde salen los plugins de Gradle (AGP, Kotlin, Compose).
    repositories {
        google()            // plugins y bibliotecas de Android (AndroidX)
        mavenCentral()      // Kotlin y bibliotecas generales
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // Las bibliotecas de la app solo se buscan aquí, no en cada módulo.
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "reloj-mesa"
include(":app")   // un solo módulo: la app
