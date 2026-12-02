/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 * All rights reserved.
 */
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "io.github.officialmelock.lumanest"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.officialmelock.allinonebaby"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Hard-baked immutable Official Melock brand & copyright metadata
        buildConfigField("String", "BRAND_OWNER", "\"Official Melock\"")
        buildConfigField("String", "COPYRIGHT_TEXT", "\"\u00A9 Official Melock\"")
        buildConfigField("String", "GITHUB_URL", "\"https://officialmelock.github.io/\"")
        buildConfigField("String", "KOFI_URL", "\"https://ko-fi.com/officialmelock\"")
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("github") {
            dimension = "distribution"
            buildConfigField("Boolean", "ENABLE_EXTERNAL_DONATIONS", "true")
        }
        create("play") {
            dimension = "distribution"
            buildConfigField("Boolean", "ENABLE_EXTERNAL_DONATIONS", "false")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    androidResources {
        noCompress += listOf("m4a", "mp3", "ogg")
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.exifinterface)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Automatically mirror freshly built APK into the project root for quick phone transfer
tasks.matching { it.name == "assembleGithubDebug" || it.name == "assembleDebug" }.configureEach {
    doLast {
        val src = layout.buildDirectory.file("outputs/apk/github/debug/app-github-debug.apk").get().asFile
        if (src.exists()) {
            src.copyTo(rootProject.file("AllinOneBaby.apk"), overwrite = true)
            println("Copied ready-to-install APK -> ${rootProject.file("AllinOneBaby.apk").absolutePath}")
        }
    }
}

tasks.matching { it.name == "assembleGithubRelease" || it.name == "assembleRelease" }.configureEach {
    doLast {
        val src = layout.buildDirectory.file("outputs/apk/github/release/app-github-release.apk").get().asFile
        if (src.exists()) {
            src.copyTo(rootProject.file("AllinOneBaby-release.apk"), overwrite = true)
            println("Copied release APK -> ${rootProject.file("AllinOneBaby-release.apk").absolutePath}")
        }
    }
}
