import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.io.File

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.hilt.android)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

val releaseKeystorePath = providers.environmentVariable("KEYSTORE_PATH").orNull?.trim().orEmpty()
val releaseKeystorePassword = providers.environmentVariable("KEYSTORE_PASSWORD").orNull.orEmpty()
val releaseKeyAlias = providers.environmentVariable("KEY_ALIAS").orNull?.trim().orEmpty()
val releaseKeyPassword = providers.environmentVariable("KEY_PASSWORD").orNull.orEmpty()

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "dev.sagor.noor"
    minSdk = 24
    targetSdk = 36
    versionCode = 2
    versionName = "1.0.1"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify debugConfig. Release signing reads CI environment variables so
  // debug/local builds work without release credentials, while release builds validate them.
  signingConfigs {
    create("release") {
      if (releaseKeystorePath.isNotEmpty()) {
        storeFile = file(releaseKeystorePath)
        storeType = "PKCS12"
      }
      if (releaseKeystorePassword.isNotEmpty()) {
        storePassword = releaseKeystorePassword
      }
      if (releaseKeyAlias.isNotEmpty()) {
        keyAlias = releaseKeyAlias
      }
      if (releaseKeyPassword.isNotEmpty()) {
        keyPassword = releaseKeyPassword
      }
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
      isMinifyEnabled = true
      isShrinkResources = true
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
    isCoreLibraryDesugaringEnabled = false
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      all {
        it.systemProperty(
          "robolectric.dependency.repo.url",
          "https://maven-central.storage-download.googleapis.com/maven2",
        )
        it.systemProperty("robolectric.dependency.repo.id", "gcs-central")
      }
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

class ValidateReleaseSigningAction(
  private val keystorePath: String,
  private val keystorePassword: String,
  private val keyAlias: String,
  private val keyPassword: String,
) : Action<Task> {
  override fun execute(task: Task) {
    val missing = buildList {
      if (keystorePath.isEmpty()) add("KEYSTORE_PATH")
      if (keystorePassword.isEmpty()) add("KEYSTORE_PASSWORD")
      if (keyAlias.isEmpty()) add("KEY_ALIAS")
      if (keyPassword.isEmpty()) add("KEY_PASSWORD")
    }
    if (missing.isNotEmpty()) {
      throw GradleException(
        "Missing required release signing environment variables: ${missing.joinToString(", ")}. " +
          "Set KEYSTORE_PATH, KEYSTORE_PASSWORD, KEY_ALIAS, and KEY_PASSWORD before building a release."
      )
    }
    val keystoreFile = File(keystorePath)
    if (!keystoreFile.isFile || keystoreFile.length() == 0L) {
      throw GradleException(
        "Release keystore file not found or empty at KEYSTORE_PATH=$keystorePath"
      )
    }
  }
}

val validateReleaseAction = ValidateReleaseSigningAction(
  keystorePath = releaseKeystorePath,
  keystorePassword = releaseKeystorePassword,
  keyAlias = releaseKeyAlias,
  keyPassword = releaseKeyPassword,
)

val releaseTasksToValidate = setOf(
  "validateSigningRelease",
  "packageRelease",
  "signReleaseBundle",
  "bundleRelease",
  "assembleRelease",
)

tasks.matching { it.name in releaseTasksToValidate }.configureEach {
  doFirst(validateReleaseAction)
}

ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.hilt.android)
  implementation(libs.androidx.hilt.navigation.compose)
  implementation(libs.androidx.hilt.work)
  implementation(libs.androidx.work.runtime.ktx)
  implementation(libs.androidx.glance.appwidget)
  implementation(libs.androidx.glance.material3)
  implementation(libs.androidx.media3.exoplayer)
  implementation(libs.androidx.media3.session)
  implementation(libs.androidx.media3.common)
  implementation(libs.adhan.java)
  implementation(libs.androidx.profileinstaller)
  implementation(libs.kotlinx.serialization.json)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.okhttp)
  implementation(libs.play.services.location)

  // Unused template dependencies commented out to keep APK compact
  // implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  // implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.retrofit)

  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  // androidTestImplementation(platform(libs.androidx.compose.bom))
  // androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  // androidTestImplementation(libs.androidx.espresso.core)
  // androidTestImplementation(libs.androidx.junit)
  // androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)

  ksp(libs.androidx.room.compiler)
  ksp(libs.hilt.compiler)
  ksp(libs.androidx.hilt.compiler)
}
