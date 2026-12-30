import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.androidKmpLibrary)
  alias(libs.plugins.composeMultiplatform)
  alias(libs.plugins.kotlinCompose)
  alias(libs.plugins.ktfmt)
}

kotlin {
  android {
    namespace = "com.android.touti.shared"
    compileSdk = 37
    minSdk = 28
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    // Runs commonTest on the JVM (testAndroidHostTest)
    withHostTest { enableCoverage = true }
  }

  // Framework consumed by the Xcode project in iosApp/
  listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
      baseName = "Shared"
      isStatic = true
    }
  }

  sourceSets {
    commonMain.dependencies {
      api(libs.cmp.runtime)
      api(libs.cmp.foundation)
      api(libs.cmp.material3)
      api(libs.cmp.ui)
      // Keep in step with the AndroidX lifecycle version used by :androidApp
      api(libs.cmp.lifecycle.runtime.compose)
      api(libs.cmp.lifecycle.viewmodel.compose)
    }
    commonTest.dependencies { implementation(libs.kotlin.test) }
    androidMain.dependencies { implementation(libs.androidx.core.ktx) }
  }
}

dependencyLocking { lockAllConfigurations() }

sonar {
  properties {
    property(
        "sonar.sources",
        listOf("src/commonMain/kotlin", "src/androidMain/kotlin", "src/iosMain/kotlin"),
    )
    property("sonar.tests", "src/commonTest/kotlin")
    // The report of :androidApp also covers this module
    property(
        "sonar.coverage.jacoco.xmlReportPaths",
        "${rootProject.projectDir}/androidApp/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml",
    )
  }
}
