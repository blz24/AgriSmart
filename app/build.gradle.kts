plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinCompose)
    alias(libs.plugins.google.gms.google.services)
}

android {

    namespace = "com.example.agrismart"
    compileSdk = 36

    defaultConfig {

        applicationId = "com.example.agrismart"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "GEMINI_API_KEY",
            "\"AIzaSyA5nIsL1hccKVqyGPICHQrhwMVdKz9jcd8\""
        )
    }

    buildTypes {

        release {

            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_11

        targetCompatibility =
            JavaVersion.VERSION_11
    }

    buildFeatures {

        compose = true
        buildConfig = true
    }

    composeOptions {

        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

kotlin {
    jvmToolchain(11)
}

dependencies {

    // =========================
    // COMPOSE
    // =========================

    implementation(
        platform(libs.androidx.compose.bom)
    )

    implementation(
        libs.androidx.activity.compose
    )

    implementation(
        libs.androidx.compose.material3
    )

    implementation(
        libs.androidx.compose.material.icons.extended
    )

    implementation(
        libs.androidx.compose.ui
    )

    implementation(
        libs.androidx.compose.ui.graphics
    )

    implementation(
        libs.androidx.compose.ui.tooling.preview
    )

    implementation(
        "androidx.compose.animation:animation"
    )

    // =========================
    // CORE
    // =========================

    implementation(
        libs.androidx.core.ktx
    )

    implementation(
        libs.androidx.lifecycle.runtime.ktx
    )

    // =========================
    // NAVIGATION
    // =========================

    implementation(
        libs.androidx.navigation.compose
    )

    implementation(
        libs.androidx.navigation.runtime.ktx
    )

    // =========================
    // COIL
    // =========================

    implementation(
        "io.coil-kt:coil-compose:2.6.0"
    )

    // =========================
    // GEMINI AI
    // =========================

    implementation(
        "com.google.ai.client.generativeai:generativeai:0.9.0"
    )

    // =========================
    // ML KIT
    // =========================

    implementation(
        "com.google.mlkit:image-labeling:17.0.9"
    )

    // =========================
    // CAMERAX
    // =========================

    implementation(
        "androidx.camera:camera-camera2:1.3.4"
    )

    implementation(
        "androidx.camera:camera-lifecycle:1.3.4"
    )

    implementation(
        "androidx.camera:camera-view:1.3.4"
    )

    implementation(
        "androidx.camera:camera-core:1.3.4"
    )

    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // =========================
    // FIREBASE
    // =========================

    implementation(
        platform(
            "com.google.firebase:firebase-bom:33.5.1"
        )
    )

    implementation(
        "com.google.firebase:firebase-auth-ktx"
    )

    implementation(
        "com.google.firebase:firebase-database-ktx"
    )

    implementation(
        "com.google.firebase:firebase-storage-ktx"
    )

    implementation(
        "com.google.firebase:firebase-messaging-ktx"
    )

    implementation(
        "com.google.firebase:firebase-analytics-ktx"
    )

    // =========================
    // COROUTINES
    // =========================

    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3"
    )

    // =========================
    // LOCATION
    // =========================

    implementation(
        "com.google.android.gms:play-services-location:21.0.1"
    )

    // =========================
    // MAPS
    // =========================

    implementation(
        "com.google.android.gms:play-services-maps:19.0.0"
    )

    implementation(
        "com.google.maps.android:maps-compose:2.11.4"
    )

    // =========================
    // CHARTS
    // =========================

    implementation(
        "co.yml:ycharts:2.1.0"
    )

    // =========================
    // TESTING
    // =========================

    testImplementation(
        libs.junit
    )

    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    androidTestImplementation(
        libs.androidx.espresso.core
    )

    androidTestImplementation(
        libs.androidx.junit
    )

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )

    debugImplementation(
        libs.androidx.compose.ui.tooling
    )
}