plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.kirkinx.sentinel"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.kirkinx.sentinel"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0-alpha"
    }

    buildFeatures {
        buildConfig = true
    }

    flavorDimensions += "mode"
    productFlavors {
        create("direct") {
            dimension = "mode"
            applicationIdSuffix = ".direct"
            manifestPlaceholders["appName"] = "Sentinel Killswitch"
            buildConfigField("boolean", "IS_CALCULATOR", "false")
        }
        create("calculator") {
            dimension = "mode"
            applicationIdSuffix = ".calc"
            manifestPlaceholders["appName"] = "Calculadora"
            buildConfigField("boolean", "IS_CALCULATOR", "true")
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

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
}
