plugins {
  alias(libs.plugins.android.application)
}

// Configuration-cache-safe auto-incrementing build versioning.
// In GitHub Actions, APP_VERSION_CODE and APP_VERSION_NAME are set from github.run_number.
val appVersionCode =
  providers.environmentVariable("APP_VERSION_CODE").orNull?.toIntOrNull()?.takeIf { it > 0 }
    ?: providers.gradleProperty("versionCode").orNull?.toIntOrNull()?.takeIf { it > 0 }
    ?: 1
val appVersionName =
  providers.environmentVariable("APP_VERSION_NAME").orNull?.takeIf { it.isNotBlank() }
    ?: providers.gradleProperty("versionName").orNull?.takeIf { it.isNotBlank() }
    ?: "v$appVersionCode"

android {
  namespace = "com.example"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.aistudio.baseapp.ktxvmq"
    minSdk = 24
    targetSdk = 37
    versionCode = appVersionCode
    versionName = appVersionName
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }

  buildFeatures {
    buildConfig = true
  }

  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

dependencies {
  // Zero runtime dependencies: pure native Android SDK + Kotlin stdlib only.
  // No Jetpack, no Compose, no AndroidX.
  testImplementation(libs.junit)
}
