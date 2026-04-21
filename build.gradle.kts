plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.safaricom.mxl.sdk"
    compileSdk = 36

    defaultConfig {
        minSdk = 24

        buildConfigField("String", "SDK_VERSION", "\"1.0.0\"")
        
        // Read BASE_URL from gradle.properties
        val MXL_BASE_URL: String by project
        buildConfigField("String", "BASE_URL", MXL_BASE_URL)

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.bundles.lifecycle)
    implementation(libs.bundles.room)
    ksp(libs.room.compiler)
    implementation(libs.bundles.retrofit)
    implementation(libs.bundles.okhttp)
    implementation(libs.bundles.coroutines)
    implementation(libs.gson)
    implementation(libs.bundles.otel)
    implementation(libs.firebase.messaging.ktx)
    api(libs.androidx.startup)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.arch.core.testing)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
