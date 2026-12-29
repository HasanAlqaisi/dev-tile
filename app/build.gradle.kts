import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// The release key lives outside the project so it can never be committed.
val signingDir = File(System.getProperty("user.home"), ".android/devtile")
val signingProps = Properties().apply {
    val file = signingDir.resolve("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "io.github.hasanalqaisi.devtile"
    compileSdk = 36
    defaultConfig {
        applicationId = "io.github.hasanalqaisi.devtile"
        minSdk = 29
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
    }
    signingConfigs {
        if (!signingProps.isEmpty) create("release") {
            storeFile = signingDir.resolve(signingProps.getProperty("storeFile"))
            storePassword = signingProps.getProperty("password")
            keyAlias = signingProps.getProperty("keyAlias")
            keyPassword = signingProps.getProperty("password")
        }
    }
    buildTypes {
        release {
            // Without the key, the release build is left unsigned.
            signingConfig = signingConfigs.findByName("release")
            // Shrinking removes the unused parts of the libraries, which keeps the APK small.
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation("androidx.activity:activity-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
}
