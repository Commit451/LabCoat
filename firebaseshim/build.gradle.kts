plugins {
    alias(libs.plugins.androidLibrary)
}

android {
    namespace = "com.commit451.firebaseshim"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    api(libs.kotlinStdlib)
    api(libs.timber)
    compileOnly(libs.crashlytics)
}
