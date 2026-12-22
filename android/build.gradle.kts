plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.cs2mobile.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cs2mobile.android"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "0.3.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(project(":core"))

    // LibGDX core - direct Android dependency
    implementation("com.badlogicgames.gdx:gdx:1.13.1")

    // Android backend
    implementation("com.badlogicgames.gdx:gdx-backend-android:1.13.1")

    // Native libraries
    runtimeOnly("com.badlogicgames.gdx:gdx-platform:1.13.1:natives-arm64-v8a")
    runtimeOnly("com.badlogicgames.gdx:gdx-platform:1.13.1:natives-armeabi-v7a")
}
