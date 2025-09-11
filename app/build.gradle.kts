plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt")
    id("dagger.hilt.android.plugin")
}

android {
    namespace = "com.ideatech.ecoscan"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ideatech.ecoscan"
        minSdk = 24
        targetSdk = 36
        versionCode = 9
        versionName = "1.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Configuración de compatibilidad de dispositivos
        vectorDrawables.useSupportLibrary = true
        multiDexEnabled = true
        
        // Configuración para Google Play Console
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        }
        
        // Configuración de compatibilidad de pantalla
        // resConfigs("es", "en") // Idiomas soportados - deprecated
        
        // Configuración de densidad
        // resConfigs("ldpi", "mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi") // deprecated
    }

    signingConfigs {
        create("release") {
            storeFile = file("../ecoscan-release-key.keystore")
            storePassword = "ecoscan123"
            keyAlias = "ecoscan-key-alias"
            keyPassword = "ecoscan123"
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
            signingConfig = signingConfigs.getByName("release")
            
            // Configuración para Google Play Console
            isDebuggable = false
            isJniDebuggable = false
            // isRenderscriptDebuggable = false // deprecated
            isPseudoLocalesEnabled = false
            // isZipAlignEnabled = true // deprecated
        }
    }
    
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    
    // Configuración para mejor detección de compatibilidad
    packagingOptions {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    
    // Configuración de splits para optimizar compatibilidad (solo para APK)
    // splits {
    //     abi {
    //         isEnable = true
    //         reset()
    //         include("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
    //         isUniversalApk = true
    //     }
    //     // density {
    //     //     isEnable = true
    //     //     reset()
    //     //     include("ldpi", "mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
    //     // } // deprecated
    // }
    
    // Configuración para Google Play Console
    bundle {
        language {
            enableSplit = true
        }
        // density {
        //     enableSplit = true
        // } // deprecated
        abi {
            enableSplit = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    
    // Retrofit for API calls
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.compose.material:material-icons-extended:1.6.8")
    // Coil for image loading
    implementation("io.coil-kt:coil-compose:2.6.0")
    
    // Hilt for dependency injection
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-compiler:2.48")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
    
    // MultiDex para compatibilidad
    implementation("androidx.multidex:multidex:2.0.1")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}