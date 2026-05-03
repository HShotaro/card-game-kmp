plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinxSerialization) apply false
    alias(libs.plugins.ktor) apply false
    alias(libs.plugins.dokka)
}

// 全サブプロジェクトに Dokka を適用。
// ルートで ./gradlew dokkaHtmlMultiModule を実行すると全モジュールの HTML ドキュメントを生成する。
subprojects {
    apply(plugin = "org.jetbrains.dokka")
}

// :shared も dokkaHtmlMultiModule タスクを持つため、
// ルートタスクが実行される前に完了するよう明示的に依存を宣言する。
tasks.named("dokkaHtmlMultiModule") {
    dependsOn(":shared:dokkaHtmlMultiModule")
}
