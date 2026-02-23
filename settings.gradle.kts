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

@file:Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://maven.pkg.github.com/mrkivan/android-compose-ui-lib")
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: (extra["gpr.user"] as String?) ?: ""
                password = System.getenv("GITHUB_TOKEN") ?: (extra["gpr.key"] as String?) ?: ""
            }
        }
    }
}

rootProject.name = "VoxReview"

include(":app")
include(":voxreview-sdk")
include(":voxreview-ui")