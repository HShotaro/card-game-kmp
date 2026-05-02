package com.cardgame.game

import com.cardgame.domain.poker.WsServerMessage
import io.ktor.websocket.*
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet

/**
 * WebSocket セッションを roomId ごとに管理し、メッセージをブロードキャストするクラス。
 * スレッドセーフな [ConcurrentHashMap] と [CopyOnWriteArraySet] を使用する。
 */
class WsSessionManager {

    private val sessions = ConcurrentHashMap<String, MutableSet<DefaultWebSocketSession>>()

    /**
     * セッションをルームに追加する。
     *
     * @param roomId 対象ルームの識別子
     * @param session 追加する WebSocket セッション
     */
    suspend fun add(roomId: String, session: DefaultWebSocketSession) {
        sessions.getOrPut(roomId) { CopyOnWriteArraySet() }.add(session)
    }

    /**
     * 指定ルームの全接続クライアントにメッセージをブロードキャストする。
     * 送信に失敗したセッションは自動的に除外する。
     *
     * @param roomId 対象ルームの識別子
     * @param message 送信する [WsServerMessage]
     */
    suspend fun broadcast(roomId: String, message: WsServerMessage) {
        val json = Json.encodeToString(WsServerMessage.serializer(), message)
        sessions[roomId]?.forEach { session ->
            runCatching { session.send(Frame.Text(json)) }
        }
    }

    /**
     * 指定クライアントにのみメッセージを送信する（エラー通知など）。
     *
     * @param session 送信先セッション
     * @param message 送信する [WsServerMessage]
     */
    suspend fun sendTo(session: DefaultWebSocketSession, message: WsServerMessage) {
        val json = Json.encodeToString(WsServerMessage.serializer(), message)
        runCatching { session.send(Frame.Text(json)) }
    }

    /**
     * セッションをルームから削除する。
     *
     * @param roomId 対象ルームの識別子
     * @param session 削除する WebSocket セッション
     */
    fun remove(roomId: String, session: DefaultWebSocketSession) {
        sessions[roomId]?.remove(session)
    }
}
