pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Pangle SDK (com.pangle.global:pag-sdk) is only published here. Apps using
        // :mediation-pangle must add the same repository.
        maven("https://artifact.bytedance.com/repository/pangle") {
            content { includeGroup("com.pangle.global") }
        }
    }
}

rootProject.name = "android-admob"
include(":admob", ":admob-compose", ":mediation-applovin", ":mediation-pangle", ":sample")
