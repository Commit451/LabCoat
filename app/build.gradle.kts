import com.apollographql.apollo.gradle.internal.ApolloGenerateSourcesTask

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinParcelize)
}

android {
    namespace = "com.commit451.gitlab"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.commit451.gitlab"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        versionCode = BuildHelper.appVersionCode()
        versionName = BuildHelper.appVersionName()
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    signingConfigs {
        create("release") {
            storeFile = BuildHelper.keystoreFile(project)
            storePassword = project.propertyOrEmpty("KEYSTORE_PASSWORD")
            keyAlias = "commit451"
            keyPassword = project.propertyOrEmpty("KEY_PASSWORD")
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles("proguard-rules.pro", getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("release")
        }
        getByName("debug") {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles("proguard-rules.pro", getDefaultProguardFile("proguard-android-optimize.txt"))
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }
}

// Apollo 2's Android plugin uses the removed applicationVariants API. Keep its
// exact generator and defaults, but wire its Java output through AGP's public API.
val generateApolloSources = tasks.register<ApolloGenerateSourcesTask>("generateApolloSources") {
    graphqlFiles.from(fileTree("src/main/graphql") { include("**/*.graphql") })
    schemaFile.set(layout.projectDirectory.file("src/main/graphql/com.commit451.gitlab/schema.json"))
    rootFolders.set(listOf("src/main/graphql"))
    outputDir.set(layout.buildDirectory.dir("generated/source/apollo/main"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.java?.addGeneratedSourceDirectory(generateApolloSources) { it.outputDir }
    }
}

dependencies {
    implementation(libs.kotlinStdlib)

    implementation(libs.coreKtx)

    implementation(libs.appcompat)
    implementation(libs.recyclerview)
    implementation(libs.cardview)
    implementation(libs.palette)
    implementation(libs.browser)

    implementation(libs.material)

    implementation(libs.okio)
    implementation(libs.retrofit)
    implementation(libs.retrofitSimpleXml) {
        exclude(group = "xpp3", module = "xpp3")
        exclude(group = "stax", module = "stax-api")
        exclude(group = "stax", module = "stax")
    }
    implementation(libs.retrofitScalars)
    implementation(libs.retrofitRxJava)
    implementation(libs.retrofitMoshi)
    implementation(libs.okhttp)
    implementation(libs.okhttpLogging)
    implementation(libs.moshi)
    implementation(libs.moshiKotlin)
    implementation(libs.moshiAdapters)

    implementation(libs.apolloRuntime)
    implementation(libs.apolloRx)

    implementation(libs.coil)
    implementation(libs.coilImageGetter)

    implementation(libs.timber)
    implementation(libs.threetenabp)

    implementation(libs.eventbus)

    implementation(libs.rxjava)
    implementation(libs.rxandroid)
    implementation(libs.rxkotlin)

    implementation(libs.autodisposeAndroid)
    implementation(libs.autodisposeLifecycle)

    implementation(libs.elasticDragDismissLayout)
    implementation(libs.adapterLayout)
    implementation(libs.adapterFlowLayout) {
        exclude(group = "com.wefika", module = "flowlayout")
    }
    //https://github.com/blazsolar/FlowLayout/issues/31
    implementation(libs.flowLayout) {
        exclude(group = "com.intellij", module = "annotations")
    }
    implementation(libs.easel)
    implementation(libs.gimbal)
    implementation(libs.teleprinter)
    implementation(libs.jounce)
    implementation(libs.foregroundViews)
    implementation(libs.morphTransitions)
    implementation(libs.alakazam)
    implementation(libs.lift)
    implementation(libs.okyo)
    implementation(libs.aloy)
    implementation(libs.addendum)
    implementation(libs.addendumRecyclerview)
    implementation(libs.addendumDesign)

    implementation(libs.photoView)

    implementation(libs.materialProgressBar)

    implementation(libs.physicsLayout)

    implementation(libs.materialLetterIcon)

    implementation(libs.diffTextView) {
        because("Don't upgrade this. Anything above it is bad. Will cause crashes")
    }

    implementation(libs.materialDateTimePicker)

    implementation(libs.chromeCustomTabs)

    implementation(libs.materialDialogsCore)
    implementation(libs.materialDialogsCommons)

    implementation(libs.circleImageView)

    implementation(libs.emojiJava) {
        exclude(group = "org.json", module = "json")
    }

    implementation(libs.easyImage)

    implementation(libs.commonmark)

    implementation(project(":firebaseshim"))
    if (BuildHelper.firebaseEnabled(project)) {
        implementation(libs.firebaseCore)
        implementation(libs.crashlytics)
    }

    debugImplementation(libs.leakcanary)

    testImplementation(libs.junit)
    testImplementation(libs.threetenbp) {
        exclude(group = "com.jakewharton.threetenabp", module = "threetenabp")
    }
}

if (BuildHelper.firebaseEnabled(project)) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "io.fabric")
}
