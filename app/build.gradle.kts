plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.flagship.animations"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.z.tweaks"
        minSdk = 26
        targetSdk = 35
        versionCode = 422
        versionName = "4.2.2"
    }

    // Sign with the ORIGINAL Z-Tweaks key when it is present, so new builds install as
    // normal updates over existing installs. Put the author's keystore (the debug.keystore
    // that signed 3.2.1, SHA-256 95:2E:3D:E2...53:1E:32:67) at signing/ztweaks.keystore.
    // Without it, builds fall back to this machine's own debug key and cannot update 3.2.1.
    val originalKeystore = rootProject.file("signing/ztweaks.keystore")
    signingConfigs {
        if (originalKeystore.exists()) {
            create("original") {
                storeFile = originalKeystore
                storePassword = (project.findProperty("ztweaksStorePassword") as String?) ?: "android"
                keyAlias = (project.findProperty("ztweaksKeyAlias") as String?) ?: "androiddebugkey"
                keyPassword = (project.findProperty("ztweaksKeyPassword") as String?) ?: "android"
            }
        }
    }

    buildTypes {
        if (originalKeystore.exists()) {
            getByName("debug") { signingConfig = signingConfigs.getByName("original") }
        }
        release {
            if (originalKeystore.exists()) signingConfig = signingConfigs.getByName("original")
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

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    val composeBom = platform("androidx.compose:compose-bom:2024.11.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Standalone ADB (Wireless TLS 1.3 + SPAKE2+ & USB OTG)
    implementation("com.github.MuntashirAkon:libadb-android:3.1.1")
    implementation("com.github.MuntashirAkon:sun-security-android:1.1")
    implementation("org.conscrypt:conscrypt-android:2.5.3")

    // Shizuku API support
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
