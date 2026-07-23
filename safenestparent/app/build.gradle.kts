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
  namespace = "com.safenest.parent"
  compileSdk = 34
  defaultConfig {
    applicationId = "com.safenest.parent"
    minSdk = 26
    targetSdk = 34
    versionCode = 1
    versionName = "1.0.0"
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    vectorDrawables { useSupportLibrary = true }
    val localProperties = Properties()
    val file = rootProject.file("local.properties")
    if (file.exists()) {
      file.inputStream().use { localProperties.load(it) }
    }
    val fcmServerKey = (project.findProperty("FCM_SERVER_KEY") as? String)
      ?: localProperties.getProperty("FCM_SERVER_KEY")
      ?: ""
    buildConfigField("String", "FCM_SERVER_KEY", "\"$fcmServerKey\"")
  }
  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
    debug {
      isDebuggable = true
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  kotlinOptions { jvmTarget = "17" }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
  implementation(libs.haze)
  testImplementation("junit:junit:4.13.2")
  implementation(libs.androidx.core.ktx)
  implementation(libs.lifecycle.runtime.ktx)
  implementation(libs.lifecycle.viewmodel.compose)
  implementation(libs.activity.compose)
  implementation(platform(libs.compose.bom))
  implementation(libs.compose.ui)
  implementation(libs.compose.ui.graphics)
  implementation(libs.compose.ui.tooling.preview)
  implementation(libs.compose.material3)
  implementation(libs.compose.material.icons)
  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  implementation(libs.hilt.navigation.compose)
  implementation(libs.hilt.work)
  ksp(libs.hilt.work.compiler)
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.auth)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.database)
  implementation(libs.firebase.storage)
  implementation(libs.firebase.messaging)
  implementation(libs.firebase.crashlytics)
  implementation(libs.firebase.analytics)
  implementation(libs.coroutines.android)
  implementation(libs.coroutines.play.services)
  implementation(libs.room.runtime)
  implementation(libs.room.ktx)
  ksp(libs.room.compiler)
  implementation(libs.datastore.preferences)
  implementation(libs.workmanager)
  implementation(libs.navigation.compose)
  implementation(libs.coil.compose)
  implementation(libs.osmdroid)
  implementation(libs.mpChart)
  implementation(libs.exoplayer)
  implementation(libs.exoplayer.ui)
  implementation(libs.okhttp)
  implementation(libs.gson)
  implementation(libs.biometric)
  implementation(libs.accompanist.permissions)
  debugImplementation(libs.compose.ui.tooling)
  debugImplementation(libs.compose.ui.tooling.preview)
  
  // LiveKit
  implementation("io.livekit:livekit-android:2.5.0")
  
  // Supabase
  implementation("io.github.jan-tennert.supabase:postgrest-kt:2.4.3")
  implementation("io.github.jan-tennert.supabase:gotrue-kt:2.4.3")
  implementation("io.github.jan-tennert.supabase:functions-kt:2.4.3")
  implementation("io.github.jan-tennert.supabase:realtime-kt:2.4.3")
  implementation("io.ktor:ktor-client-okhttp:2.3.11")

  // Security
  implementation("androidx.biometric:biometric:1.2.0-alpha05")
  implementation("androidx.security:security-crypto:1.1.0-alpha06")

  // Networking
  implementation("com.squareup.okhttp3:okhttp:4.12.0")
  implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

  // Firebase
  implementation(platform("com.google.firebase:firebase-bom:33.1.0"))
  implementation("com.google.firebase:firebase-auth-ktx")
  implementation("com.google.firebase:firebase-firestore-ktx")
  implementation("com.google.firebase:firebase-functions-ktx")

  // WorkManager
  implementation("androidx.work:work-runtime-ktx:2.9.0")
  
  // Scheduled Monitoring additions
  implementation("androidx.camera:camera-core:1.3.3")
  implementation("androidx.camera:camera-camera2:1.3.3")
  implementation("androidx.camera:camera-lifecycle:1.3.3")
  implementation("androidx.camera:camera-video:1.3.3")
  implementation("androidx.camera:camera-view:1.3.3")
  implementation("com.google.firebase:firebase-storage-ktx")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
  implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
  implementation("androidx.navigation:navigation-ui-ktx:2.7.7")
  implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
  
  // Paging
  implementation("androidx.paging:paging-runtime-ktx:3.2.1")
  implementation("androidx.paging:paging-compose:3.2.1")
}
