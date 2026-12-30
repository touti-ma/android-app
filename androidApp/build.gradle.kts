import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.androidApplication)
  alias(libs.plugins.kotlinCompose)
  alias(libs.plugins.ktfmt)
  id("jacoco")
  alias(libs.plugins.gms)
}

val ciKeystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
val ciStorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val ciKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
val ciKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")
val ciSigningValues = listOf(ciKeystorePath, ciStorePassword, ciKeyAlias, ciKeyPassword)
val ciSigningConfigured = ciSigningValues.any { !it.isNullOrBlank() }

require(!ciSigningConfigured || ciSigningValues.all { !it.isNullOrBlank() }) {
  "All ANDROID_KEYSTORE_PATH, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, and " +
      "ANDROID_KEY_PASSWORD values must be set to use CI signing."
}

android {
  namespace = "com.android.touti"
  compileSdk = 37

  defaultConfig {
    applicationId = "com.android.touti"
    minSdk = 28
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    vectorDrawables { useSupportLibrary = true }
  }

  signingConfigs {
    if (ciSigningConfigured) {
      create("ci") {
        storeFile = file(requireNotNull(ciKeystorePath))
        storePassword = requireNotNull(ciStorePassword)
        keyAlias = requireNotNull(ciKeyAlias)
        keyPassword = requireNotNull(ciKeyPassword)
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      proguardFiles(
          getDefaultProguardFile("proguard-android-optimize.txt"),
          "proguard-rules.pro",
      )
    }

    debug {
      enableUnitTestCoverage = true
      enableAndroidTestCoverage = true
      if (ciSigningConfigured) {
        signingConfig = signingConfigs.getByName("ci")
      }
      isPseudoLocalesEnabled = true
    }
  }

  testCoverage { jacocoVersion = "0.8.14" }

  buildFeatures {
    compose = true
    buildConfig = true
  } // Enable buildConfig generation for the app module

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  packaging {
    resources {
      excludes +=
          listOf(
              "/META-INF/{AL2.0,LGPL2.1}",
              "/META-INF/LICENSE*",
              "/META-INF/NOTICE*",
          )
    }
  }

  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      isReturnDefaultValues = true
    }
  }

  // Robolectric needs to be run only in debug. But its tests are placed in the shared source set
  // (test)
  // The next lines transfers the src/test/* from shared to the testDebug one
  //
  // This prevent errors from occurring during unit tests
  sourceSets.getByName("testDebug") {
    val test = sourceSets.getByName("test")

    java.directories.clear()
    java.directories.addAll(test.java.directories)
    res.directories.clear()
    res.directories.addAll(test.res.directories)
    resources.directories.clear()
    resources.directories.addAll(test.resources.directories)
  }

  sourceSets.getByName("test") {
    java.directories.clear()
    res.directories.clear()
    resources.directories.clear()
  }
}

// With AGP 9 the JVM target is set outside the android block.
kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

sonar {
  properties {
    // Comma-separated paths to the various directories containing the *.xml JUnit report files.
    // Each path may be absolute or relative to the project base directory.
    property(
        "sonar.junit.reportPaths",
        "${project.layout.buildDirectory.get()}/test-results/testDebugUnitTest/",
    )
    // Paths to xml files with Android Lint issues. If the main flavor is changed, this file
    // will
    // have to be changed too.
    property(
        "sonar.androidLint.reportPaths",
        "${project.layout.buildDirectory.get()}/reports/lint-results-debug.xml",
    )
    // Paths to JaCoCo XML coverage report files.
    property(
        "sonar.coverage.jacoco.xmlReportPaths",
        "${project.layout.buildDirectory.get()}/reports/jacoco/jacocoTestReport/jacocoTestReport.xml",
    )
  }
}

// When a library is used both by robolectric and connected tests, use this function
fun DependencyHandlerScope.globalTestImplementation(dep: Any) {
  androidTestImplementation(dep)
  testImplementation(dep)
}

dependencies {
  // ------------- App ------------------
  implementation(project(":shared"))
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.core.splashscreen)
  implementation(libs.androidx.appcompat)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.preference.ktx)
  implementation(libs.material)
  // Firebase and Google sign-in
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.auth)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.storage)
  implementation(libs.credentials)
  implementation(libs.credentials.play.services.auth)
  implementation(libs.googleid)
  // Jetpack Compose
  implementation(platform(libs.compose.bom))
  implementation(libs.compose.ui)
  implementation(libs.compose.ui.graphics)
  implementation(libs.compose.material.icons.extended)
  implementation(libs.compose.material3)
  implementation(libs.compose.activity)
  implementation(libs.compose.viewmodel)
  implementation(libs.compose.preview)

  // ------------- Debug tools ------------------
  debugImplementation(libs.compose.tooling)
  debugImplementation(libs.compose.test.manifest)

  // ------------- Unit tests ------------------
  testImplementation(libs.junit)
  testImplementation(libs.mockk)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)

  // ------------- Instrumented tests ------------------
  androidTestImplementation(libs.mockk.android)

  // ------------- Unit and instrumented tests ------------------
  globalTestImplementation(platform(libs.compose.bom))
  globalTestImplementation(libs.compose.test.junit)
  globalTestImplementation(libs.androidx.junit)
  globalTestImplementation(libs.androidx.espresso.core)
  globalTestImplementation(libs.kaspresso)
  globalTestImplementation(libs.kaspresso.compose)
}

dependencyLocking { lockAllConfigurations() }

// Exclude protobuf-lite from all configurations to avoid conflicts with protobuf-javalite.
// This is necessary because Firebase Firestore depends on protobuf-lite, while other libraries may
// depend on protobuf-javalite, leading to version conflicts.
configurations.configureEach { exclude(group = "com.google.protobuf", module = "protobuf-lite") }

tasks.withType<Test> {
  // Configure Jacoco for each tests
  configure<JacocoTaskExtension> {
    isIncludeNoLocationClasses = true
    excludes = listOf("jdk.internal.*")
  }
  // Robolectric downloads its Android jars by itself. Maven Central rate-limits the CI, so use
  // Google's mirror of it.
  systemProperty(
      "robolectric.dependency.repo.url",
      "https://maven-central.storage-download.googleapis.com/maven2",
  )
}

tasks.register(name = "jacocoTestReport", type = JacocoReport::class) {
  group = "verification"
  description = "Generates the Jacoco code coverage report for the debug build."
  dependsOn("compileDebugKotlin")
  mustRunAfter("testDebugUnitTest", "connectedDebugAndroidTest", ":shared:testAndroidHostTest")

  reports {
    xml.required = true
    html.required = true
  }

  val fileFilter =
      listOf(
          "**/R.class",
          "**/R$*.class",
          "**/BuildConfig.*",
          "**/Manifest*.*",
          "**/*Test*.*",
          "**/navigation/AppScreens*.class",
          "android/**/*.*",
      )

  val debugTree =
      fileTree(project.layout.buildDirectory) {
        include(
            // AGP 9 compiles Kotlin with its built-in compiler, which writes here
            "intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes/**",
        )
        exclude(fileFilter)
      }

  // Code shared with iOS, exercised by the tests of :androidApp and by its own commonTest
  val shared = rootProject.layout.projectDirectory.dir("shared")
  val sharedTree = fileTree(shared.dir("build/classes/kotlin/android/main")) { exclude(fileFilter) }

  val mainSrc = "${project.layout.projectDirectory}/src/main/java"
  sourceDirectories.setFrom(
      files(mainSrc, shared.dir("src/commonMain/kotlin"), shared.dir("src/androidMain/kotlin"))
  )
  classDirectories.setFrom(files(debugTree, sharedTree))
  executionData.setFrom(
      fileTree(project.layout.buildDirectory.get()) {
        include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
        include("outputs/code_coverage/debugAndroidTest/connected/*/coverage.ec")
      },
      fileTree(shared.dir("build")) {
        include("outputs/unit_test_code_coverage/androidHostTest/testAndroidHostTest.exec")
      },
  )
}
