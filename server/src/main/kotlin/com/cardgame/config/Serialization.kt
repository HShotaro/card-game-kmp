package com.cardgame.config

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json

/** サーバー専用の JSON 設定。REST API のシリアライズに使用する。 */
private val ServerJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

/** ContentNegotiation プラグインを設定する。 */
fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(ServerJson)
    }
}
