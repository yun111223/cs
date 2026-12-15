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

dependencies {
    // 把 QQ 互联官方 SDK 的 open_sdk*.jar 放到 app/libs/ 下就会自动参与编译
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
}
