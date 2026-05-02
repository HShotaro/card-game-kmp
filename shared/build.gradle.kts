@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

// :shared は umbrella モジュール。iOS の Shared.xcframework として export される。
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
}

kotlin {
    androidTarget()
    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            // サブモジュールを umbrella でまとめて export
            export(projects.shared.domain)
            export(projects.shared.network)
            export(projects.shared.data)
            export(projects.shared.uiModel)
            export(projects.shared.core)
        }
    }
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            api(projects.shared.domain)
            api(projects.shared.network)
            api(projects.shared.data)
            api(projects.shared.uiModel)
            api(projects.shared.core)
        }
    }
}

android {
    namespace = "com.cardgame.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig { minSdk = libs.versions.android.minSdk.get().toInt() }
}
