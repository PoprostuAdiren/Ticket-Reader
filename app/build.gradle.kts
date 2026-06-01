plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // Wtyczka kompilatora Compose dostarczana wraz z Kotlinem 2.x
    // (nie trzeba ustawiać kotlinCompilerExtensionVersion).
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.ticketreader"   // wymagane w AGP 8 (zastępuje package= z manifestu)
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.ticketreader"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            // Dla prostoty: bez minifikacji. APK debug i tak budujemy w CI.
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

    buildFeatures {
        compose = true
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    // BOM porządkuje wersje wszystkich bibliotek Compose.
    implementation(platform("androidx.compose:compose-bom:2026.05.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.15.0")

    // Coil 3 — wczytywanie obrazu z pliku (lokalny plik, bez sieci).
    implementation("io.coil-kt.coil3:coil-compose:3.4.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
