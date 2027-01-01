pluginManagement {
    includeBuild("build-logic")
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
    }
}

rootProject.name = "MyApp"
include(":app")
include(":platform-foundation")
include(":platform-core:runtime")
include(":platform-core:routing")
include(":platform-core:navigation")
include(":platform-core:viewport")
include(":platform-core:form")
include(":infrastructure:core")
include(":dev-tools:policy-engine")
include(":dev-tools:quality-gates")
 