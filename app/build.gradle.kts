plugins {
    id("com.android.application")
}

android {
    namespace = "com.yun.xi"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.yun.xi"
        minSdk = 26
        targetSdk = 34
        versionCode = 100
        versionName = "1.00"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
