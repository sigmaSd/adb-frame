plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.sigmasd.adbframe"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.sigmasd.adbframe"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release { isMinifyEnabled = true }
    }
}
