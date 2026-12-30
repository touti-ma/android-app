// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Locks the versions of the build plugins, the only dependencies of the root project
buildscript { configurations.classpath { resolutionStrategy.activateDependencyLocking() } }

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidKmpLibrary) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.kotlinCompose) apply false
    alias(libs.plugins.ktfmt) apply false
    alias(libs.plugins.gms) apply false
    alias(libs.plugins.sonar)
}

dependencyLocking { lockAllConfigurations() }

// Applied at the root so that both :androidApp and :shared are analysed
sonar {
    properties {
        property("sonar.projectKey", "touti-ma_android-app")
        property("sonar.organization", "touti-ma")
        property("sonar.projectName", "Touti")
        property("sonar.host.url", "https://sonarcloud.io")
        // iOS code cannot be covered by the Android tests
        property("sonar.coverage.exclusions", "**/iosMain/**")
    }
}
