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
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "LoanHub"
include(":app")
include(":core:common")
include(":core:network")
include(":core:designsystem")
include(":domains:applications:api")
include(":domains:applications:impl")
include(":domains:suggestions:api")
include(":core:domain")
include(":domains:suggestions:impl")
include(":core:navigation")
include(":feature:application-form:api")
include(":feature:application-form:impl")
include(":feature:applications-list:api")
include(":feature:applications-list:impl")
include(":feature:application-view:api")
include(":feature:application-view:impl")
include(":core:ui-utils")
include(":domains:exchange:api")
include(":domains:exchange:impl")
include(":domains:identity:api")
include(":domains:identity:impl")
include(":domains:auth:api")
include(":domains:auth:impl")
include(":domains:notifications:api")
include(":domains:notifications:impl")
include(":domains:partners:api")
include(":domains:partners:impl")
include(":feature:home:my-applications:api")
include(":feature:home:my-applications:impl")
include(":feature:home:offers-list:api")
include(":feature:home:offers-list:impl")
include(":feature:home:navigation:api")
include(":feature:home:navigation:impl")
include(":baselineprofile")
