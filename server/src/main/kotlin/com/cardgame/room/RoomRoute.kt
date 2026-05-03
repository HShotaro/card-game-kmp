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
 * ルーム管理ルートを登録する。全エンドポイントは JWT 認証必須。
 * - `GET  /rooms`           — ルーム一覧取得
 * - `POST /rooms`           — ルーム作成
 * - `DELETE /rooms/{id}`    — ルーム削除（NORMAL: 作成者のみ / ADMIN: 全ルーム）
 * - `POST /rooms/{id}/join` — ルーム参加
 */
fun Route.roomRoutes(service: RoomService) {

    authenticate("auth-jwt") {

        /** GET /rooms — ルーム一覧取得。 */
        get("/rooms") {
            call.respond(service.getRooms())
        }

        /** POST /rooms — ルーム作成。 */
        post("/rooms") {
            val principal = call.principal<JWTPrincipal>()!!
            val userId    = principal.subject!!
            val username  = principal.payload.getClaim("username").asString()
            val req       = call.receive<CreateRoomRequest>()
            call.respond(HttpStatusCode.Created, service.createRoom(req.name, userId, username))
        }

        /** DELETE /rooms/{id} — ルーム削除。ADMIN は全ルーム、NORMAL は作成者のみ削除可能。 */
        delete("/rooms/{id}") {
            val principal = call.principal<JWTPrincipal>()!!
            val userId    = principal.subject!!
            val role      = principal.payload.getClaim("role").asString() ?: "NORMAL"
            val id        = call.parameters["id"]!!
            service.deleteRoom(id, userId, isAdmin = role == "ADMIN")
            call.respond(HttpStatusCode.NoContent)
        }

        /** POST /rooms/{id}/join — ルーム参加。 */
        post("/rooms/{id}/join") {
            val userId = call.principal<JWTPrincipal>()!!.subject!!
            val roomId = call.parameters["id"]!!
            service.joinRoom(roomId, userId)
            call.respond(HttpStatusCode.Created)
        }
    }
}
