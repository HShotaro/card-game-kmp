package com.cardgame.core

/**
 * Web / iOS / JVM 実装。
 * BuildKonfig の BASE_URL / WS_URL を使用する（デフォルト: localhost:8080）。
 */
actual object AppConfig {
    actual val baseUrl: String = BuildKonfig.BASE_URL
    actual val wsUrl: String = BuildKonfig.WS_URL
}
