package com.cardgame.core

/**
 * アプリケーション設定の公開アクセサ。
 * [BuildKonfig] の `internal` 制約を回避し、他モジュールから参照できるようにする。
 */
object AppConfig {
    /** REST API のベース URL（例: `http://localhost:8080`） */
    val baseUrl: String get() = BuildKonfig.BASE_URL

    /** WebSocket のベース URL（例: `ws://localhost:8080`） */
    val wsUrl: String get() = BuildKonfig.WS_URL
}
