@file:Suppress("HardCodedStringLiteral")

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.room)
  alias(libs.plugins.ksp)
  alias(libs.plugins.serialization)
}

android {
  namespace = "com.aamo.cookbook"
  compileSdk {
    version = release(37) { minorApiLevel = 1 }
  }

  defaultConfig {
    applicationId = "com.aamo.cookbook"
    minSdk = 28
    //noinspection OldTargetApi
    targetSdk = 33
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    vectorDrawables {
      useSupportLibrary = true
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      isShrinkResources = false
    }
    debug {
      isDebuggable = true
      isMinifyEnabled = false
      applicationIdSuffix = ".debug"
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  @Suppress("UnstableApiUsage") androidResources {
    generateLocaleConfig = true
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      animationsDisabled = true
    }
  }
}

room3 {
  schemaDirectory("$projectDir/schemas")
}


dependencies {
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.navigation.compose.android)
  implementation(libs.androidx.room3.runtime)
  implementation(libs.coil.compose)
  implementation(libs.androidx.camera.camera2)
  implementation(libs.kotlinx.serialization.json)
  implementation(libs.androidx.exifinterface)
  implementation(libs.androidx.appcompat)
  implementation(libs.androidx.compose.runtime)
  ksp(libs.androidx.room3.compiler)
  implementation(libs.androidx.room3.testing)
  implementation(project(":utilityLibrary"))

  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.ui.test.junit4)
  testImplementation(libs.androidx.room3.testing)
  testImplementation(libs.androidx.core.testing)

  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.ui.test.junit4)
  androidTestImplementation(libs.androidx.navigation.testing)

  debugImplementation(libs.androidx.compose.ui.tooling)
  debugImplementation(libs.androidx.ui.test.manifest)
}