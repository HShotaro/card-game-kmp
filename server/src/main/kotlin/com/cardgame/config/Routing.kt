package com.cardgame.config

import com.cardgame.auth.AuthService
import com.cardgame.auth.authRoutes
import com.cardgame.game.gameRoutes
import com.cardgame.room.RoomService
import com.cardgame.room.roomRoutes
import io.ktor.server.application.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

/**
 * 全ルートを登録する。
 * 環境変数 `ENABLE_SWAGGER=true`（デフォルト: 開発環境は有効）のとき Swagger UI を提供する。
 *
 * ## Swagger UI
 * - `GET /swagger` — Swagger UI（ブラウザで API を試行可能）
 * - `GET /openapi` — OpenAPI 3.0 JSON
 *
 * 本番環境では `ENABLE_SWAGGER=false` を設定して無効化すること。
 */
fun Application.configureRouting() {
    val authService: AuthService by inject()
    val roomService: RoomService by inject()

    routing {
        // Swagger UI（環境変数で有効/無効を制御。未設定時は有効）
        val swaggerEnabled = System.getenv("ENABLE_SWAGGER")?.equals("false", ignoreCase = true) != true
        if (swaggerEnabled) {
            swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")
        }

        authRoutes(authService)
        roomRoutes(roomService)
    }

    // gameRoutes は Application 拡張として自前で inject を持つ
    gameRoutes()
}
