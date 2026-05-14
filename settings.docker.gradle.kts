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
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

include(":server")
include(":shared:domain")

// :shared:domain を include すると Gradle が :shared を親プロジェクトとして自動生成し、
// shared/build.gradle.kts を読み込む。そのファイルは :shared:network / :shared:data 等を
// 参照しているため、それらを除外した Docker ビルドではコンパイルエラーになる。
// Docker ビルドでは :shared の umbrella モジュールは不要なため、空のビルドファイルに差し替える。
project(":shared").buildFileName = "build.docker.gradle.kts"
