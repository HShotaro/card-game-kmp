package com.cardgame.room

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
private data class CreateRoomRequest(val name: String)

/**
 * ルーム管理ルートを登録する。全エンドポイントは `Authorization: Bearer <jwt>` が必要。
 * 共通エラーレスポンス形式: `{ "error": "CODE", "message": "説明" }`
 *
 * ## GET /rooms
 * レスポンス 200: `[{ "id", "name", "createdBy", "playerCount", "maxPlayers", "status" }]`
 * - `createdBy` はユーザー名（username）
 * - エラー: 401
 *
 * ## POST /rooms
 * リクエスト: `{ "name": "My Room" }`
 * レスポンス 201: `{ "id", "name", "createdBy", "playerCount": 0, "maxPlayers": 10, "status": "WAITING" }`
 * - エラー: 400（name 空白）、401
 *
 * ## DELETE /rooms/{id}
 * レスポンス 204
 * - NORMAL: 自分が作成したルームのみ削除可能
 * - ADMIN: 全ルーム削除可能
 * - エラー: 401、403（権限なし）、404
 *
 * ## POST /rooms/{id}/join
 * レスポンス 201
 * - 最大参加人数: 10名
 * - エラー: 400（満員）、401、404
 */
fun Route.roomRoutes(service: RoomService) {

    authenticate("auth-jwt") {

        get("/rooms") {
            call.respond(service.getRooms())
        }

        post("/rooms") {
            val principal = call.principal<JWTPrincipal>()!!
            val userId    = principal.subject!!
            val username  = principal.payload.getClaim("username").asString()
            val req       = call.receive<CreateRoomRequest>()
            call.respond(HttpStatusCode.Created, service.createRoom(req.name, userId, username))
        }

        delete("/rooms/{id}") {
            val principal = call.principal<JWTPrincipal>()!!
            val userId    = principal.subject!!
            val role      = principal.payload.getClaim("role").asString() ?: "NORMAL"
            val id        = call.parameters["id"]!!
            service.deleteRoom(id, userId, isAdmin = role == "ADMIN")
            call.respond(HttpStatusCode.NoContent)
        }

        post("/rooms/{id}/join") {
            val userId = call.principal<JWTPrincipal>()!!.subject!!
            val roomId = call.parameters["id"]!!
            service.joinRoom(roomId, userId)
            call.respond(HttpStatusCode.Created)
        }
    }
}
