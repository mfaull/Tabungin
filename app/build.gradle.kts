plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt") // Plugin wajib untuk Room Database
}

android {
    namespace = "com.example.tabungin"
    compileSdk = 36 // Menggunakan SDK stabil (Android 14) agar tidak error preview

    defaultConfig {
        applicationId = "com.example.tabungin"
        minSdk = 24     // Minimal Android 7 (agar bisa jalan di banyak HP)
        targetSdk = 34  // Target Android 14
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    // Mengaktifkan ViewBinding (Penting agar tidak perlu findViewByID)
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // --- SETUP ROOM DATABASE & COROUTINES ---
    val room_version = "2.6.1"

    // Library Room Utama
    implementation("androidx.room:room-runtime:$room_version")
    implementation("androidx.room:room-ktx:$room_version")

    // Compiler Room (Penting agar @Entity dan @Dao terbaca)
    kapt("androidx.room:room-compiler:$room_version")

    // Coroutines (Agar database bisa jalan di background)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
}