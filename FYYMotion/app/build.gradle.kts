plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.fyymotion.mobile"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.fyymotion.mobile"
        // Android 7 (Nougat) ke atas sesuai permintaan, mencakup Android 10+ dan BlueStacks.
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        // Minify/R8 dimatikan agar tidak ada crash karena shrinking.
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

// Tanpa AndroidX: aplikasi memakai API framework Android saja.
dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.0.20")
}
