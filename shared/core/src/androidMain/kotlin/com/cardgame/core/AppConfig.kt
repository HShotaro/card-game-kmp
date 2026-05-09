package com.cardgame.core

/**
 * Android 実装。
 * エミュレーターから Mac ホストへは `10.0.2.2` でアクセスする。
 * 実機の場合は環境変数 `ANDROID_BASE_URL` で上書き可能。
 */
actual object AppConfig {
    actual val baseUrl: String = BuildKonfig.ANDROID_BASE_URL
    actual val wsUrl: String = BuildKonfig.ANDROID_WS_URL
}
