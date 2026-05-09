package com.cardgame.core

/**
 * アプリケーション設定の公開アクセサ。
 * プラットフォームごとに `actual` で接続先 URL を切り替える。
 * - Android エミュレーター: `10.0.2.2`（ホスト Mac へのループバック）
 * - Web / iOS / JVM: `localhost`（BuildKonfig の値）
 */
expect object AppConfig {
    /** REST API のベース URL */
    val baseUrl: String

    /** WebSocket のベース URL */
    val wsUrl: String
}
