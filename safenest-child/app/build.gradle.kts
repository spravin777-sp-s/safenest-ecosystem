import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.android)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.ksp)
  alias(libs.plugins.hilt)
  alias(libs.plugins.google.services)
  alias(libs.plugins.firebase.crashlytics)
  alias(libs.plugins.kotlin.serialization)
  id("kotlin-parcelize")
}

android {
    namespace = "com.safenest.child"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.safenest.child"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val localProperties = Properties()
        val localPropertiesFile = rootProject.file("local.properties")
        if (localPropertiesFile.exists()) {
            localPropertiesFile.inputStream().use { localProperties.load(it) }
        }

        val cloudName = (project.findProperty("CLOUDINARY_CLOUD_NAME") as? String)
            ?: localProperties.getProperty("CLOUDINARY_CLOUD_NAME") ?: ""
        val apiKey = (project.findProperty("CLOUDINARY_API_KEY") as? String)
            ?: localProperties.getProperty("CLOUDINARY_API_KEY") ?: ""
        val apiSecret = (project.findProperty("CLOUDINARY_API_SECRET") as? String)
            ?: localProperties.getProperty("CLOUDINARY_API_SECRET") ?: ""
        val fcmServerKey = (project.findProperty("FCM_SERVER_KEY") as? String)
            ?: localProperties.getProperty("FCM_SERVER_KEY") ?: ""
        val geminiApiKey = (project.findProperty("GEMINI_API_KEY") as? String)
            ?: localProperties.getProperty("GEMINI_API_KEY") ?: ""

        val supabaseUrl = (project.findProperty("SUPABASE_URL") as? String)
            ?: localProperties.getProperty("SUPABASE_URL") ?: "https://aqwpueqonazrpvplmaoe.supabase.co"
        val supabaseAnonKey = (project.findProperty("SUPABASE_ANON_KEY") as? String)
            ?: localProperties.getProperty("SUPABASE_ANON_KEY") ?: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFxd3B1ZXFvbmF6cnB2cGxtYW9lIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMwODU2NzksImV4cCI6MjA5ODY2MTY3OX0.6i2jKyhsofRi8KNiUWkL9hxzVbwkgXJKMd1vy9wwQb4"

        buildConfigField("String", "FCM_SERVER_KEY", "\"$fcmServerKey\"")
        buildConfigField("String", "CLOUDINARY_CLOUD_NAME", "\"$cloudName\"")
        buildConfigField("String", "CLOUDINARY_API_KEY", "\"$apiKey\"")
        buildConfigField("String", "CLOUDINARY_API_SECRET", "\"$apiSecret\"")
        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"$supabaseAnonKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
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



    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.compose.material.icons)
    implementation(libs.haze)
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    debugImplementation(libs.compose.ui.tooling)

    implementation("com.cloudinary:cloudinary-android:2.3.1")

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.database)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)

    implementation("com.google.android.gms:play-services-location:21.1.0")

    implementation(libs.coroutines.android)
    implementation(libs.coroutines.play.services)

    implementation(libs.workmanager)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    implementation(libs.datastore.preferences)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")
    implementation("androidx.camera:camera-core:1.3.1")

    implementation("androidx.lifecycle:lifecycle-service:2.7.0")
    implementation("androidx.lifecycle:lifecycle-process:2.7.0")
    
    implementation("com.google.ai.client.generativeai:generativeai:0.6.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    implementation("io.github.jan-tennert.supabase:postgrest-kt:2.4.3")
    implementation("io.github.jan-tennert.supabase:gotrue-kt:2.4.3")
    implementation("io.github.jan-tennert.supabase:functions-kt:2.4.3")
    implementation("io.github.jan-tennert.supabase:realtime-kt:2.4.3")
    implementation("io.github.jan-tennert.supabase:storage-kt:2.4.3")
    implementation("io.ktor:ktor-client-okhttp:2.3.11")
    implementation("io.livekit:livekit-android:2.5.0")
}


