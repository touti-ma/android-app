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
      // Same version as the AndroidX lifecycle of :app, otherwise iOS gets two copies
      api(libs.cmp.lifecycle.runtime.compose)
      api(libs.cmp.lifecycle.viewmodel.compose)
    }
    androidMain.dependencies { implementation(libs.androidx.core.ktx) }
  }
}

sonar {
  properties {
    property(
        "sonar.sources",
        listOf("src/commonMain/kotlin", "src/androidMain/kotlin", "src/iosMain/kotlin"),
    )
    // Coverage comes from the tests of :app
    property(
        "sonar.coverage.jacoco.xmlReportPaths",
        "${rootProject.projectDir}/app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml",
    )
  }
}
