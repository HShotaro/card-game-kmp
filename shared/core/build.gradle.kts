plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.buildkonfig)
}

kotlin {
    androidTarget()
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    jvm()
    js { browser() }

    // JS / iOS / JVM 共有: localhost をデフォルト URL とする
    val nonAndroidMain by sourceSets.creating {
        dependsOn(sourceSets.commonMain.get())
    }
    sourceSets.iosMain.get().dependsOn(nonAndroidMain)
    sourceSets.jvmMain.get().dependsOn(nonAndroidMain)
    sourceSets.jsMain.get().dependsOn(nonAndroidMain)

    sourceSets {
        commonMain.dependencies {
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.no.arg)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

buildkonfig {
    packageName = "com.cardgame.core"
    defaultConfigs {
        buildConfigField(
            com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING,
            "BASE_URL",
            System.getenv("BASE_URL") ?: "http://localhost:8080"
        )
        buildConfigField(
            com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING,
            "WS_URL",
            System.getenv("WS_URL") ?: "ws://localhost:8080"
        )
        // Android エミュレーター用（10.0.2.2 = ホスト Mac）
        buildConfigField(
            com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING,
            "ANDROID_BASE_URL",
            System.getenv("ANDROID_BASE_URL") ?: "http://10.0.2.2:8080"
        )
        buildConfigField(
            com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING,
            "ANDROID_WS_URL",
            System.getenv("ANDROID_WS_URL") ?: "ws://10.0.2.2:8080"
        )
    }
}

android {
    namespace = "com.cardgame.core"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig { minSdk = libs.versions.android.minSdk.get().toInt() }
}
