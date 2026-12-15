plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "uz.hamyon.demo"
    compileSdk = 35
    defaultConfig {
        applicationId = "uz.hamyon.demo"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
dependencies {
    implementation("androidx.biometric:biometric:1.1.0")
}
