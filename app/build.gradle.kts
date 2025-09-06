plugins {
    alias(libs.plugins.android.application)
,}

    namespace = "com.example.myapplicationcompras"
    namespace = "com.example.myapplicationcompras"
    compileSdk = 36
    compileSdk = 34
        applicationId = "com.example.myapplicationcompras"
        minSdk = 24
        minSdk = 24
        targetSdk = 36
        targetSdk = 34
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
    compileOptions {

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

}
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.activity:activity:1.8.0")













