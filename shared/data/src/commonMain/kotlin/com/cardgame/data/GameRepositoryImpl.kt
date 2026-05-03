package com.cardgame.data

import com.cardgame.domain.poker.ClientGameRepository
import com.cardgame.domain.poker.GameState
import com.cardgame.domain.poker.WsClientMessage
import com.cardgame.domain.poker.WsServerMessage
import com.cardgame.network.GameApiClient
import com.cardgame.network.WsClient
import kotlinx.coroutines.flow.Flow

/**
 * [ClientGameRepository] の実装。
 * REST 操作は [GameApiClient]、WebSocket 操作は [WsClient] に委譲する。
 *
 * @param wsClient WebSocket 接続を管理するクライアント
 * @param apiClient ゲーム REST API クライアント
 */
class GameRepositoryImpl(
    private val wsClient: WsClient,
    private val apiClient: GameApiClient,
) : ClientGameRepository {

    /**
     * REST `GET /rooms/{roomId}/game/state` でゲーム状態を取得する。
     *
     * @param roomId 対象ルームの識別子
     * @param token 認証用 JWT トークン
     * @return 現在の [GameState]、取得失敗時は `null`
     */
    override suspend fun getGameState(roomId: String, token: String): GameState? =
        apiClient.getGameState(roomId, token)

    /**
     * WebSocket に接続し、サーバーからのメッセージを Flow として返す。
     *
     * @param roomId 対象ルームの識別子
     * @param token 認証用 JWT トークン
     * @return [WsServerMessage] の Cold Flow
     */
    override fun observeGame(roomId: String, token: String): Flow<WsServerMessage> =
        wsClient.connect(roomId, token)

    /**
     * WebSocket 経由でメッセージを送信する。
     *
     * @param roomId 対象ルームの識別子
     * @param msg 送信する [WsClientMessage]
     */
    override suspend fun sendMessage(roomId: String, msg: WsClientMessage) =
        wsClient.send(roomId, msg)

    /**
     * WebSocket 接続を正常終了させる。
     *
     * @param roomId 切断対象のルーム識別子
     */
    override suspend fun disconnect(roomId: String) =
        wsClient.disconnect(roomId)
}
