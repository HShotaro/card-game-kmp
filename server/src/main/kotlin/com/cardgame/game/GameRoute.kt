package com.cardgame.game

import com.cardgame.domain.poker.*
import com.cardgame.room.RoomService
import com.cardgame.util.JwtUtil
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.koin.ktor.ext.inject

/** カウントダウン後のゲーム自動開始に使用する、アプリ全体で共有するコルーチンスコープ。 */
private val gameCountdownScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

/**
 * ゲーム関連の REST エンドポイントと WebSocket ルートを登録する。
 * REST エンドポイントは `Authorization: Bearer <jwt>` が必要。
 *
 * ## GET /rooms/{id}/game/state
 * レスポンス 200: `GameState`（自分の holeCards のみ。FINISHED 時のみ全員公開）
 *
 * ## WS /rooms/{id}/game/ws?token=\<jwt\>
 * クライアント → サーバー: `JOIN` | `ACTION` | `PROPOSE` | `READY` | `PING`
 * サーバー → クライアント: `STATE_UPDATE` | `GAME_END` | `GAME_RESET` | `PROPOSAL` | `COUNTDOWN` | `ERROR` | `PONG`
 *
 * ### ゲーム開始・再戦フロー（WebSocket）
 * 1. 提案者が `PROPOSE(smallBlind, bigBlind)` を送信
 * 2. サーバーが全員へ `PROPOSAL(proposerUserId, sb, bb, readyUserIds=[])` をブロードキャスト
 * 3. 各プレイヤーが `READY` を送信するたびに `PROPOSAL` を再ブロードキャスト
 * 4. 全員が準備完了 → `COUNTDOWN(5)` をブロードキャスト → 5秒後にゲーム自動開始
 *
 * WebSocket エラーコード: `NOT_YOUR_TURN` | `INVALID_ACTION` | `NO_PROPOSAL` | `INSUFFICIENT_PLAYERS`
 */
fun Application.gameRoutes() {
    val service: PokerGameService by inject()
    val sessions: WsSessionManager by inject()
    val roomService: RoomService by inject()
    val proposals: GameProposalManager by inject()

    routing {
        authenticate("auth-jwt") {
            route("/rooms/{id}/game") {
                /** ゲーム状態取得。自分のホールカードのみ含まれる。 */
                get("/state") {
                    val roomId = call.parameters["id"]!!
                    val userId = call.principal<JWTPrincipal>()!!.subject!!
                    call.respond(service.getState(roomId, userId))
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
            runCatching { roomService.syncPlayerCount(roomId, sessions.getConnectionCount(roomId)) }
            runCatching { service.joinGame(roomId, userId) }
                .onSuccess { sessions.sendTo(this, WsServerMessage.StateUpdate(it)) }
            // 接続時にアクティブな提案があれば送信する
            proposals.getProposal(roomId)?.let { p ->
                sessions.sendTo(this, WsServerMessage.Proposal(
                    p.proposerUserId, p.smallBlind, p.bigBlind, p.readyUserIds.toList()
                ))
            }

            try {
                for (frame in incoming) {
                    if (frame !is Frame.Text) continue
                    val msg = runCatching {
                        Json.decodeFromString(WsClientMessage.serializer(), frame.readText())
                    }.getOrElse {
                        sessions.sendTo(this, WsServerMessage.Error("INVALID_MESSAGE", it.message ?: "Parse error"))
                        continue
                    }

                    when (msg) {
                        is WsClientMessage.Join -> {
                            runCatching { service.joinGame(roomId, userId) }
                                .onSuccess { state ->
                                    sessions.broadcastPersonalized(roomId) { uid ->
                                        WsServerMessage.StateUpdate(service.getState(roomId, uid))
                                    }
                                }
                        }

                        is WsClientMessage.Action -> {
                            runCatching { service.performAction(roomId, userId, msg.action) }
                                .onSuccess { state ->
                                    sessions.broadcastPersonalized(roomId) { uid ->
                                        WsServerMessage.StateUpdate(service.getState(roomId, uid))
                                    }
                                    if (state.phase == GamePhase.FINISHED) {
                                        service.getGameResult(roomId)?.let { result ->
                                            sessions.broadcast(roomId, WsServerMessage.GameEnd(result))
                                        }
                                    }
                                }
                                .onFailure { e ->
                                    sessions.sendTo(this, WsServerMessage.Error("INVALID_ACTION", e.message ?: "Error"))
                                }
                        }

                        is WsClientMessage.Propose -> {
                            val connected = sessions.getConnectionCount(roomId)
                            if (connected < 2) {
                                sessions.sendTo(this, WsServerMessage.Error(
                                    "INSUFFICIENT_PLAYERS",
                                    "対戦には2人以上の接続が必要です（現在: ${connected}人）"
                                ))
                            } else {
                                val currentState = runCatching { service.getState(roomId, userId) }.getOrNull()
                                val isRestart = currentState?.phase == GamePhase.FINISHED
                                val proposal = proposals.propose(roomId, userId, msg.smallBlind, msg.bigBlind, isRestart)
                                // 提案者を自動で準備完了にする
                                proposals.markReady(roomId, userId)
                                sessions.broadcast(roomId, WsServerMessage.Proposal(
                                    userId, msg.smallBlind, msg.bigBlind, proposal.readyUserIds.toList()
                                ))
                            }
                        }

                        is WsClientMessage.CancelPropose -> {
                            proposals.clearProposal(roomId)
                            sessions.broadcast(roomId, WsServerMessage.ProposalCancelled)
                        }

                        is WsClientMessage.Ready -> {
                            val proposal = proposals.markReady(roomId, userId)
                            if (proposal == null) {
                                sessions.sendTo(this, WsServerMessage.Error("NO_PROPOSAL", "提案がありません"))
                            } else {
                                val readyList = proposal.readyUserIds.toList()
                                sessions.broadcast(roomId, WsServerMessage.Proposal(
                                    proposal.proposerUserId, proposal.smallBlind, proposal.bigBlind, readyList
                                ))
                                // 全接続プレイヤーが準備完了したらカウントダウン開始
                                val totalConnected = sessions.getConnectionCount(roomId)
                                if (readyList.size >= totalConnected && totalConnected >= 2) {
                                    val sb = proposal.smallBlind
                                    val bb = proposal.bigBlind
                                    val isRestart = proposal.isRestart
                                    proposals.clearProposal(roomId)
                                    sessions.broadcast(roomId, WsServerMessage.Countdown(5))
                                    gameCountdownScope.launch {
                                        delay(5_000L)
                                        runCatching {
                                            if (isRestart) {
                                                sessions.broadcast(roomId, WsServerMessage.GameReset)
                                                service.restart(roomId, sb, bb)
                                            } else {
                                                service.startGame(roomId, sb, bb)
                                            }
                                        }.onSuccess {
                                            sessions.broadcastPersonalized(roomId) { uid ->
                                                WsServerMessage.StateUpdate(service.getState(roomId, uid))
                                            }
                                        }.onFailure { e ->
                                            sessions.broadcast(roomId, WsServerMessage.Error(
                                                "START_FAILED", e.message ?: "ゲーム開始に失敗しました"
                                            ))
                                        }
                                    }
                                }
                            }
                        }

                        is WsClientMessage.Ping -> sessions.sendTo(this, WsServerMessage.Pong)
                    }
                }
            } finally {
                sessions.remove(roomId, userId)
                runCatching { roomService.syncPlayerCount(roomId, sessions.getConnectionCount(roomId)) }
            }
        }
    }
}
