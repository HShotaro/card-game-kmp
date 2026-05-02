package com.cardgame

import io.ktor.server.application.*
import io.ktor.server.netty.*

/** Ktor アプリケーションのエントリーポイント。 */
fun main(args: Array<String>) = EngineMain.main(args)

/**
 * Ktor アプリケーションモジュール。
 * 各プラグインとルートをここで登録する。
 *
 * 設定の詳細は [docs/server/architecture.md] を参照。
 */
fun Application.module() {
    // TODO: Phase 3 で各プラグイン・ルートを設定
    // configureKoin()
    // configureSecurity()
    // configureSerialization()
    // configureCors()
    // configureWebSockets()
    // configureStatusPages()
    // configureRouting()
}
