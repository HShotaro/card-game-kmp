package com.cardgame.domain

import kotlinx.serialization.json.Json

/**
 * アプリ共通の JSON 設定。サーバー・クライアント双方で使用する。
 * sealed class の判別フィールドを `"type"` に固定し、未知キーを無視する。
 */
val AppJson = Json {
    classDiscriminator = "type"
    ignoreUnknownKeys = true
    encodeDefaults = true
    isLenient = true
}
