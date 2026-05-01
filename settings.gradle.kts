rootProject.name = "CardGameKmp"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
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

include(":server")
include(":composeApp")
include(":shared")
include(":shared:core")
include(":shared:domain")
include(":shared:network")
include(":shared:data")
include(":shared:ui-model")
include(":shared:testing")
