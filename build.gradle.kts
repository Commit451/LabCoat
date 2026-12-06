buildscript {
    // Keep the optional production integration out of credential-free builds.
    if (file("app/google-services.json").isFile) {
        repositories {
            google()
            mavenCentral()
            maven(url = "https://maven.fabric.io/public")
        }
        dependencies {
            classpath(libs.fabricGradle)
            classpath(libs.googleServicesGradle)
        }
    }
}

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    // Select KGP explicitly while Android modules use AGP's built-in Kotlin.
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinParcelize) apply false
    // Retain the Apollo 2 generator/runtime, not its obsolete Android integration.
    alias(libs.plugins.apollo) apply false
    alias(libs.plugins.versions)
}

tasks.register<Delete>("clean") {
    delete(layout.buildDirectory)
}
