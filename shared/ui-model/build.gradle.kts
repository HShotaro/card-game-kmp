plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
}

kotlin {
    androidTarget()
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    jvm()
    js { browser() }

    // Android・iOS・JVM 共有（Compose viewModel {} が使える環境）
    val nonJsMain by sourceSets.creating {
        dependsOn(sourceSets.commonMain.get())
    }
    sourceSets.androidMain.get().dependsOn(nonJsMain)
    sourceSets.iosMain.get().dependsOn(nonJsMain)
    sourceSets.jvmMain.get().dependsOn(nonJsMain)

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.domain)
            implementation(projects.shared.data)
            implementation(projects.shared.network)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.koin.core)
        }
        getByName("nonJsMain").dependencies {
            // Android・iOS・JVM: viewModel {} DSL を提供
            implementation(libs.koin.compose.viewmodel)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.koin.test)
        }
    }
}

android {
    namespace = "com.cardgame.uimodel"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig { minSdk = libs.versions.android.minSdk.get().toInt() }
}
