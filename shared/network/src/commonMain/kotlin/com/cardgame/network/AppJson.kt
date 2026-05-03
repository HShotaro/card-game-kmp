package com.cardgame.network

import kotlinx.serialization.json.Json

/**
 * クライアント向けの共通 JSON 設定。
 * WsMessage など sealed class の判別フィールドを `"type"` に固定し、未知キーを無視する。
 */
val AppJson = Json {
    classDiscriminator = "type"
    ignoreUnknownKeys = true
    encodeDefaults = true
    isLenient = true
}
