// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Locks the versions of the build plugins, the only dependencies of the root project
buildscript { configurations.classpath { resolutionStrategy.activateDependencyLocking() } }

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.kotlinCompose) apply false
    alias(libs.plugins.ktfmt) apply false
    alias(libs.plugins.gms) apply false
}

dependencyLocking { lockAllConfigurations() }
