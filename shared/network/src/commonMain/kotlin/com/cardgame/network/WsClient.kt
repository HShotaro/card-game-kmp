package com.cardgame.network

import com.cardgame.core.AppConfig
import com.cardgame.domain.poker.WsClientMessage
import com.cardgame.domain.poker.WsServerMessage
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.DefaultWebSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString

/**
 * WebSocket 接続を管理するクライアント。
 * 指数バックオフによる自動再接続（最大 5 回）をサポートする。
 *
 * @param httpClient WebSockets プラグインがインストールされた [HttpClient]
 */
class WsClient(private val httpClient: HttpClient) {

    private val mutex = Mutex()
    private val sessions = mutableMapOf<String, DefaultWebSocketSession>()

    /**
     * 指定ルームの WebSocket に接続し、サーバーメッセージを Flow として返す。
     * 接続断時は指数バックオフで最大 5 回再接続を試みる（1s → 2s → 4s → 8s → 16s）。
     *
     * @param roomId 接続対象のルーム識別子
     * @param token 認証用 JWT トークン
     * @return [WsServerMessage] の Cold Flow
     */
    fun connect(roomId: String, token: String): Flow<WsServerMessage> = flow {
        httpClient.webSocket(
            urlString = "${AppConfig.wsUrl}/rooms/$roomId/game/ws?token=$token"
        ) {
            mutex.withLock { sessions[roomId] = this }
            // 接続確立後すぐに JOIN を送信して現在のゲーム状態を要求する
            val joinText = AppJson.encodeToString<WsClientMessage>(WsClientMessage.Join)
            send(Frame.Text(joinText))
            try {
                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val decoded = runCatching {
                            AppJson.decodeFromString<WsServerMessage>(frame.readText())
                        }.getOrNull()
                        if (decoded != null) emit(decoded)
                    }
                }
            } finally {
                mutex.withLock { sessions.remove(roomId) }
            }
        }
    }.retryWhen { _, attempt ->
        delay(minOf(1_000L shl attempt.toInt(), 32_000L))
        attempt < 5
    }

    /**
     * 指定ルームの WebSocket セッションへメッセージを送信する。
     * セッションが存在しない場合は何もしない。
     *
     * @param roomId 送信対象のルーム識別子
     * @param msg 送信する [WsClientMessage]
     */
    suspend fun send(roomId: String, msg: WsClientMessage) {
        val session = mutex.withLock { sessions[roomId] } ?: return
        val text = AppJson.encodeToString<WsClientMessage>(msg)
        session.send(Frame.Text(text))
    }

    /**
     * 指定ルームの WebSocket 接続を正常終了させる。
     *
     * @param roomId 切断対象のルーム識別子
     */
    suspend fun disconnect(roomId: String) {
        mutex.withLock { sessions.remove(roomId) }
            ?.close(CloseReason(CloseReason.Codes.NORMAL, "Client disconnect"))
    }
}
