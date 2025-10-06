plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.pro.quicknote1"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.pro.quicknote1"
        minSdk = 24
        targetSdk = 36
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        viewBinding = true
        dataBinding = true
    }
}

dependencies {
    implementation(libs.material)
    implementation(libs.core.v1131)
    implementation(libs.appcompat.v170)
    implementation(libs.constraintlayout)
    implementation(libs.recyclerview.v132)


// Lifecycle (non-KTX)
    implementation(libs.lifecycle.viewmodel.v286)
    implementation(libs.lifecycle.livedata.v286)


// Room (annotationProcessor for Java)
    implementation(libs.room.runtime.v261)
    annotationProcessor(libs.room.compiler.v261)


// Glide for images
    implementation(libs.glide.v4160)
    annotationProcessor(libs.compiler.v4160)


// If you enabled desugaring above, also add:
// coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // Core Android UI
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.recyclerview)

    // Lifecycle
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)

    // Room (Java)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // Glide
    implementation(libs.glide)
    annotationProcessor(libs.compiler)

    // Desugaring (java.time)
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // Test
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}