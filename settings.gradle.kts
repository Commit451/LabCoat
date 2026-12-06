pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
        // Preserve access to the project's existing legacy dependencies.
        maven(url = "https://jcenter.bintray.com")
        maven(url = "https://maven.fabric.io/public")
    }
}

rootProject.name = "LabCoat"
include(":app", ":firebaseshim")
