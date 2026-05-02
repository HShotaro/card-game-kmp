package com.cardgame.network

import com.cardgame.core.AppConfig
import com.cardgame.domain.auth.AuthException
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

@Serializable
private data class LoginRequest(val username: String, val password: String)

@Serializable
private data class LoginResponse(val token: String)

@Serializable
private data class RegisterRequest(val username: String, val password: String)

@Serializable
private data class RegisterResponse(val id: String, val username: String, val token: String)

/**
 * 認証 REST API のクライアント。
 *
 * @param httpClient ContentNegotiation がインストールされた [HttpClient]
 */
class AuthApiClient(private val httpClient: HttpClient) {

    /**
     * POST /auth/login でログインし JWT トークンを返す。
     *
     * @param username ユーザー名
     * @param password パスワード
     * @return JWT トークン文字列
     * @throws AuthException 認証失敗（401）またはその他エラーの場合
     */
    suspend fun login(username: String, password: String): String {
        val response: HttpResponse = httpClient.post("${AppConfig.baseUrl}/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(username, password))
        }
        return when (response.status) {
            HttpStatusCode.OK -> response.body<LoginResponse>().token
            HttpStatusCode.Unauthorized -> throw AuthException("認証に失敗しました")
            else -> throw AuthException("ログインに失敗しました（${response.status.value}）")
        }
    }

    /**
     * POST /auth/register で新規登録し JWT トークンを返す。
     *
     * @param username ユーザー名（1〜20文字）
     * @param password パスワード（6文字以上）
     * @return JWT トークン文字列
     * @throws AuthException username 重複（409）・バリデーション違反（400）の場合
     */
    suspend fun register(username: String, password: String): String {
        val response: HttpResponse = httpClient.post("${AppConfig.baseUrl}/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(RegisterRequest(username, password))
        }
        return when (response.status) {
            HttpStatusCode.Created -> response.body<RegisterResponse>().token
            HttpStatusCode.Conflict -> throw AuthException("このユーザー名はすでに使われています")
            HttpStatusCode.BadRequest -> throw AuthException("入力値を確認してください")
            else -> throw AuthException("登録に失敗しました（${response.status.value}）")
        }
    }
}
