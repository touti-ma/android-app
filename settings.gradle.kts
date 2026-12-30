pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        maven { url = uri(providers.gradleProperty("mavenCentralMirrorUrl").get()) }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven { url = uri(providers.gradleProperty("mavenCentralMirrorUrl").get()) }
        mavenCentral()
    }
}

rootProject.name = "Touti"
include(":androidApp")
include(":shared")
 