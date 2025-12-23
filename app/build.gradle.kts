plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.askanswermlkit"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.askanswermlkit"
        minSdk = 24
        targetSdk = 34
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
    buildFeatures {
        viewBinding= true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }


}

dependencies {
    // Using stable, compatible versions
    implementation ("androidx.core:core-ktx:1.10.1")
    implementation ("androidx.appcompat:appcompat:1.6.1")
    implementation ("com.google.android.material:material:1.9.0")
    implementation ("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation ("androidx.recyclerview:recyclerview:1.3.0")

    // ... other dependencies

    // ML Kit Smart Reply - Latest stable version
    implementation ("com.google.mlkit:smart-reply:17.0.3")

    // Google Play Services (required for ML Kit)
    implementation ("com.google.android.gms:play-services-base:18.2.0")

    // If you need other ML Kit features later:
    // implementation "com.google.mlkit:face-detection:16.1.5"
    // implementation "com.google.mlkit:barcode-scanning:17.2.0"
    // implementation "com.google.mlkit:image-labeling:17.0.7"
}