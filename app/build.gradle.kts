plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
}

val backendBaseUrl = providers
    .gradleProperty("BACKEND_BASE_URL")
    .orElse("https://api.your-domain.com")
    .get()
val backendBaseUrlDev = providers
    .gradleProperty("BACKEND_BASE_URL_DEV")
    .orElse("https://dev-api.your-domain.com")
    .get()
val backendBaseUrlStaging = providers
    .gradleProperty("BACKEND_BASE_URL_STAGING")
    .orElse("https://staging-api.your-domain.com")
    .get()
val backendBaseUrlProd = providers
    .gradleProperty("BACKEND_BASE_URL_PROD")
    .orElse(backendBaseUrl)
    .get()
val firebaseWebClientId = providers
    .gradleProperty("FIREBASE_WEB_CLIENT_ID")
    .orElse("YOUR_WEB_CLIENT_ID.apps.googleusercontent.com")
    .get()

android {
    namespace = "licenta.mihai.aicontractriskanalyser"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    flavorDimensions += "environment"

    defaultConfig {
        applicationId = "licenta.mihai.aicontractriskanalyser"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "BACKEND_BASE_URL", "\"$backendBaseUrl\"")
        buildConfigField("String", "BACKEND_ENV", "\"dev\"")
        buildConfigField("boolean", "BACKEND_HTTP_LOGGING_ENABLED", "true")
        buildConfigField("String", "FIREBASE_WEB_CLIENT_ID", "\"$firebaseWebClientId\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    productFlavors {
        create("dev") {
            dimension = "environment"
            versionNameSuffix = "-dev"
            buildConfigField("String", "BACKEND_BASE_URL", "\"$backendBaseUrlDev\"")
            buildConfigField("String", "BACKEND_ENV", "\"dev\"")
            buildConfigField("boolean", "BACKEND_HTTP_LOGGING_ENABLED", "true")
        }
        create("staging") {
            dimension = "environment"
            versionNameSuffix = "-staging"
            buildConfigField("String", "BACKEND_BASE_URL", "\"$backendBaseUrlStaging\"")
            buildConfigField("String", "BACKEND_ENV", "\"staging\"")
            buildConfigField("boolean", "BACKEND_HTTP_LOGGING_ENABLED", "true")
        }
        create("prod") {
            dimension = "environment"
            buildConfigField("String", "BACKEND_BASE_URL", "\"$backendBaseUrlProd\"")
            buildConfigField("String", "BACKEND_ENV", "\"prod\"")
            buildConfigField("boolean", "BACKEND_HTTP_LOGGING_ENABLED", "false")
        }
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.play.services.auth)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}