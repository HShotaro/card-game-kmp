package com.cardgame.game

import com.cardgame.domain.poker.*
import com.cardgame.room.RoomService
import com.cardgame.util.JwtUtil
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.serialization.json.Json
import org.koin.ktor.ext.inject

/**
 * ゲーム関連の REST エンドポイントと WebSocket ルートを登録する。
 * REST エンドポイントは `Authorization: Bearer <jwt>` が必要。
 *
 * ## GET /rooms/{id}/game/state
 * レスポンス 200: `GameState`（自分の holeCards のみ。FINISHED 時のみ全員公開）
 *
 * ## POST /rooms/{id}/game/start
 * リクエスト: `{ "smallBlind": 5, "bigBlind": 10 }`
 * レスポンス 200: `GameState` / WAITING フェーズ時のみ有効
 *
 * ## POST /rooms/{id}/game/restart
 * レスポンス 200 / FINISHED フェーズ時のみ有効。BTN ローテーション・アクション履歴リセット
 *
 * ## WS /rooms/{id}/game/ws?token=\<jwt\>
 * クライアント → サーバー: `JOIN` | `ACTION` | `START` | `RESTART` | `PING`
 * サーバー → クライアント: `STATE_UPDATE` | `GAME_END` | `PLAYER_JOINED` | `PLAYER_LEFT` | `ERROR` | `PONG`
 * WebSocket エラーコード: `NOT_YOUR_TURN` | `INVALID_ACTION` | `GAME_NOT_STARTED` | `GAME_ALREADY_STARTED` | `INSUFFICIENT_CHIPS`
 */
fun Application.gameRoutes() {
    val service: PokerGameService by inject()
    val sessions: WsSessionManager by inject()
    val roomService: RoomService by inject()

    routing {
        authenticate("auth-jwt") {
            route("/rooms/{id}/game") {

                /** ゲーム状態取得。自分のホールカードのみ含まれる。 */
                get("/state") {
                    val roomId = call.parameters["id"]!!
                    val userId = call.principal<JWTPrincipal>()!!.subject!!
                    call.respond(service.getState(roomId, userId))
                }

                /** ゲーム開始（プリフロップ）。WAITING フェーズ時のみ有効。 */
                post("/start") {
                    val roomId  = call.parameters["id"]!!
                    val req     = call.receive<WsClientMessage.Start>()
                    val state   = service.startGame(roomId, req.smallBlind, req.bigBlind)
                    sessions.broadcast(roomId, WsServerMessage.StateUpdate(state))
                    call.respond(state)
                }

                /** 再戦リクエスト（REST）。WebSocket 経由を推奨。 */
                post("/restart") {
                    val roomId = call.parameters["id"]!!
                    val req    = call.receive<WsClientMessage.Start>()
                    val state  = service.restart(roomId, req.smallBlind, req.bigBlind)
                    sessions.broadcastPersonalized(roomId) { uid ->
                        WsServerMessage.StateUpdate(service.getState(roomId, uid))
                    }
                    call.respond(state)
                }
            }
        }

        /**
         * WebSocket エンドポイント。
         * JWT はクエリパラメータで受け取る（WebSocket は Authorization ヘッダー非対応ブラウザ対応）。
         */
        webSocket("/rooms/{id}/game/ws") {
            val roomId = call.parameters["id"] ?: return@webSocket close(
                CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Missing roomId"))
            val token  = call.request.queryParameters["token"] ?: return@webSocket close(
                CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Missing token"))

            val userId = runCatching { JwtUtil.buildVerifier().verify(token).subject }
                .getOrElse { return@webSocket close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Invalid token")) }

            sessions.add(roomId, userId, this)
            // 接続時: 実際の WS 接続数で playerCount を同期する
            runCatching { roomService.syncPlayerCount(roomId, sessions.getConnectionCount(roomId)) }
            // 接続時: ゲームがなければ作成してプレイヤーを追加し、現在の状態を個別送信する
            runCatching { service.joinGame(roomId, userId) }
                .onSuccess { sessions.sendTo(this, WsServerMessage.StateUpdate(it)) }

            try {
                for (frame in incoming) {
                    if (frame !is Frame.Text) continue
                    val msg = runCatching {
                        Json.decodeFromString(WsClientMessage.serializer(), frame.readText())
                    }.getOrElse {
                        sessions.sendTo(this, WsServerMessage.Error("INVALID_MESSAGE", it.message ?: "Parse error"))
                        continue
                    }

                    val result = runCatching {
                        when (msg) {
                            is WsClientMessage.Join    -> service.joinGame(roomId, userId)
                            is WsClientMessage.Action  -> service.performAction(roomId, userId, msg.action)
                            is WsClientMessage.Start   -> {
                                val connected = sessions.getConnectionCount(roomId)
                                require(connected >= 2) { "対戦には2人以上の接続が必要です（現在: ${connected}人）" }
                                service.startGame(roomId, msg.smallBlind, msg.bigBlind)
                            }
                            is WsClientMessage.Restart -> {
                                val connected = sessions.getConnectionCount(roomId)
                                require(connected >= 2) { "対戦には2人以上の接続が必要です（現在: ${connected}人）" }
                                // 新しいゲームを始める直前に全クライアントへ通知する
                                sessions.broadcast(roomId, WsServerMessage.GameReset)
                                service.restart(roomId, msg.smallBlind, msg.bigBlind)
                            }
                            is WsClientMessage.Ping    -> { sessions.sendTo(this, WsServerMessage.Pong); null }
                        }
                    }.getOrElse { e ->
                        sessions.sendTo(this, WsServerMessage.Error("INVALID_ACTION", e.message ?: "Error"))
                        null
                    }

                    // 各プレイヤーに個別の StateUpdate を送信（手札を正しく制御するため）
                    result?.let { state ->
                        sessions.broadcastPersonalized(roomId) { uid ->
                            WsServerMessage.StateUpdate(service.getState(roomId, uid))
                        }
                        // ゲーム終了時は GAME_END も配信する
                        if (state.phase == GamePhase.FINISHED) {
                            service.getGameResult(roomId)?.let { gameResult ->
                                sessions.broadcast(roomId, WsServerMessage.GameEnd(gameResult))
                            }
                        }
                    }
                }
            } finally {
                sessions.remove(roomId, userId)
                // 切断時: 実際の WS 接続数で playerCount を同期する
                runCatching { roomService.syncPlayerCount(roomId, sessions.getConnectionCount(roomId)) }
            }
        }
    }
}
