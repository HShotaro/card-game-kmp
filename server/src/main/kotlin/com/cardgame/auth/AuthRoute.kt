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
 * 認証ルートを登録する。認証不要のエンドポイント。
 * 共通エラーレスポンス形式: `{ "error": "CODE", "message": "説明" }`
 *
 * ## POST /auth/register
 * リクエスト: `{ "username": "alice", "password": "secret" }`
 * レスポンス 201: `{ "id": "uuid", "username": "alice", "token": "jwt" }`
 * - `username`: 1〜20文字、重複不可
 * - `password`: 6文字以上
 * - エラー: 400（バリデーション違反）、409（username 重複）
 *
 * ## POST /auth/login
 * リクエスト: `{ "username": "alice", "password": "secret" }`
 * レスポンス 200: `{ "token": "jwt" }`
 * - エラー: 401（認証失敗）
 */
fun Route.authRoutes(service: AuthService) {

    post("/auth/register") {
        val req    = call.receive<AuthRequest>()
        val result = service.register(req.username, req.password)
        call.respond(HttpStatusCode.Created, RegisterResponse(result.id, result.username, result.token))
    }

    post("/auth/login") {
        val req   = call.receive<AuthRequest>()
        val token = service.login(req.username, req.password)
        call.respond(LoginResponse(token))
    }
}
