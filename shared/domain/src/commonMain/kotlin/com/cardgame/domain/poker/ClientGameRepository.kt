package com.cardgame.domain.poker

import kotlinx.coroutines.flow.Flow

/**
 * クライアント向けゲームデータアクセスを抽象化するインターフェース。
 * REST / WebSocket 操作のみを公開する。
 * `shared:data` モジュールの [com.cardgame.data.GameRepositoryImpl] が実装する。
 */
interface ClientGameRepository {

    /**
     * REST `GET /rooms/{roomId}/game/state` でゲーム状態を取得する。
     *
     * @param roomId 対象ルームの識別子
     * @param token 認証用 JWT トークン
     * @return 現在の [GameState]、取得失敗時は `null`
     */
    suspend fun getGameState(roomId: String, token: String): GameState?

    /**
     * WebSocket に接続し、サーバーからのメッセージを Flow として受信する。
     * 接続断時は自動再接続する。
     *
     * @param roomId 対象ルームの識別子
     * @param token 認証用 JWT トークン
     * @return [WsServerMessage] の Cold Flow
     */
    fun observeGame(roomId: String, token: String): Flow<WsServerMessage>

    /**
     * 接続中の WebSocket セッションへメッセージを送信する。
     *
     * @param roomId 対象ルームの識別子
     * @param msg 送信する [WsClientMessage]
     */
    suspend fun sendMessage(roomId: String, msg: WsClientMessage)

    /**
     * WebSocket 接続を正常終了させる。
     *
     * @param roomId 切断対象のルーム識別子
     */
    suspend fun disconnect(roomId: String)
}
