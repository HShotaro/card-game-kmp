package com.cardgame.game

import com.cardgame.domain.poker.WsServerMessage
import io.ktor.websocket.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

/**
 * WebSocket セッションを roomId・userId ごとに管理し、メッセージを配信するクラス。
 * 1ユーザーにつき最新のセッションを1つ保持する（再接続時に上書き）。
 */
class WsSessionManager {

    /** roomId -> userId -> session */
    private val sessions = ConcurrentHashMap<String, ConcurrentHashMap<String, DefaultWebSocketSession>>()

    /**
     * セッションをルームに追加する。同一ユーザーの既存セッションは上書きされる。
     *
     * @param roomId 対象ルームの識別子
     * @param userId 接続ユーザーの識別子
     * @param session 追加する WebSocket セッション
     */
    suspend fun add(roomId: String, userId: String, session: DefaultWebSocketSession) {
        sessions.getOrPut(roomId) { ConcurrentHashMap() }[userId] = session
    }

    /**
     * 指定ルームの全接続クライアントに同一メッセージをブロードキャストする。
     *
     * @param roomId 対象ルームの識別子
     * @param message 送信する [WsServerMessage]
     */
    suspend fun broadcast(roomId: String, message: WsServerMessage) {
        val json = Json.encodeToString(message)
        sessions[roomId]?.values?.forEach { session ->
            runCatching { session.send(Frame.Text(json)) }
        }
    }

    /**
     * 指定ルームの各クライアントへ、userId に応じた個別メッセージを送信する。
     * 手札など個人情報を含む STATE_UPDATE の配信に使用する。
     *
     * @param roomId 対象ルームの識別子
     * @param messageProvider userId を受け取り送信メッセージを返す suspend 関数
     */
    suspend fun broadcastPersonalized(
        roomId: String,
        messageProvider: suspend (userId: String) -> WsServerMessage,
    ) {
        sessions[roomId]?.entries?.forEach { (userId, session) ->
            runCatching {
                val msg  = messageProvider(userId)
                val json = Json.encodeToString(msg)
                session.send(Frame.Text(json))
            }
        }
    }

    /**
     * 指定クライアントにのみメッセージを送信する（エラー通知など）。
     *
     * @param session 送信先セッション
     * @param message 送信する [WsServerMessage]
     */
    suspend fun sendTo(session: DefaultWebSocketSession, message: WsServerMessage) {
        val json = Json.encodeToString(message)
        runCatching { session.send(Frame.Text(json)) }
    }

    /**
     * セッションをルームから削除する。
     *
     * @param roomId 対象ルームの識別子
     * @param userId 削除するユーザーの識別子
     */
    /**
     * 指定ルームの現在の WebSocket 接続数を返す。
     * rooms テーブルの playerCount 同期に使用する。
     *
     * @param roomId 対象ルームの識別子
     * @return アクティブな接続数
     */
    fun getConnectionCount(roomId: String): Int = sessions[roomId]?.size ?: 0

    fun remove(roomId: String, userId: String) {
        sessions[roomId]?.remove(userId)
    }
}
