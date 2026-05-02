package com.cardgame.network

import com.cardgame.domain.poker.GameState
import com.cardgame.core.AppConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders

/**
 * ゲーム関連 REST API のクライアント。
 *
 * @param httpClient ContentNegotiation がインストールされた [HttpClient]
 */
class GameApiClient(private val httpClient: HttpClient) {

    /**
     * REST `GET /rooms/{roomId}/game/state` でゲーム状態を取得する。
     * 通信失敗時は `null` を返す。
     *
     * @param roomId 対象ルームの識別子
     * @param token 認証用 JWT トークン
     * @return 現在の [GameState]、取得失敗時は `null`
     */
    suspend fun getGameState(roomId: String, token: String): GameState? = runCatching {
        httpClient.get("${AppConfig.baseUrl}/rooms/$roomId/game/state") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body<GameState>()
    }.getOrNull()
}
