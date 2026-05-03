package com.cardgame.auth

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
private data class AuthRequest(val username: String, val password: String)

@Serializable
private data class LoginResponse(val token: String)

@Serializable
private data class RegisterResponse(val id: String, val username: String, val token: String)

/**
 * 認証ルートを登録する。
 * - `POST /auth/register` — 新規登録
 * - `POST /auth/login`    — ログイン・JWT 取得
 */
fun Route.authRoutes(service: AuthService) {

    /**
     * POST /auth/register — ユーザー新規登録。
     * Response 201: { id, username, token }
     */
    post("/auth/register") {
        val req   = call.receive<AuthRequest>()
        val result = service.register(req.username, req.password)
        call.respond(HttpStatusCode.Created, RegisterResponse(result.id, result.username, result.token))
    }

    /**
     * POST /auth/login — ログイン・JWT 取得。
     * Response 200: { token }
     */
    post("/auth/login") {
        val req   = call.receive<AuthRequest>()
        val token = service.login(req.username, req.password)
        call.respond(LoginResponse(token))
    }
}
