plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.studio.gpcpro"
    compileSdk = 35

    defaultConfig {
        minSdk = 21
        targetSdk = 34
        val appVersionCode = 70301
        val appVersionName = "7.3.1"
        versionCode = appVersionCode
        versionName = appVersionName
        resValue("string", "app_version", "v$appVersionName")
        resValue("string", "app_version_build", "v$appVersionName (Build $appVersionCode)")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "platform"
    productFlavors {
        create("mobile") {
            dimension = "platform"
            applicationId = "com.ricardtech.playmax"
            resValue("string", "app_name", "Play Max")
            buildConfigField("boolean", "IS_TV", "false")
            buildConfigField("String", "APP_LABEL", "\"Play Max\"")
        }
        create("tv") {
            dimension = "platform"
            applicationId = "com.ricardtech.playmaxtv"
            resValue("string", "app_name", "Play Max - SmartTV")
            buildConfigField("boolean", "IS_TV", "true")
            buildConfigField("String", "APP_LABEL", "\"Play Max - SmartTV\"")
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            storeFile = file("${rootProject.projectDir}/keystore/ricardtech_1000anos.keystore")
            storePassword = "ricardtech123"
            keyAlias = "ricardtech"
            keyPassword = "ricardtech123"
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    // AndroidX & UI
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("androidx.media:media:1.7.0")

    // AndroidX Media3 / ExoPlayer Ultra-Leve
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("androidx.media3:media3-datasource-okhttp:1.5.1")

    // Rede & API v2 (OkHttp com DNS Customizado + Retrofit)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.google.code.gson:gson:2.11.0")

    // Carregamento de Imagens Leve
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Testes Unitários (JUnit + MockWebServer)
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("org.json:json:20240303")
}
