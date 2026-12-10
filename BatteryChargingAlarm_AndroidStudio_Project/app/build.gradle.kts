plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.haris.batteryalarm"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.haris.batteryalarm"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
