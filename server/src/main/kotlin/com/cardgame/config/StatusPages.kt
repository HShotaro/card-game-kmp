package com.cardgame.config

import com.cardgame.exception.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import kotlinx.serialization.Serializable

@Serializable
private data class ErrorResponse(val error: String, val message: String? = null)

/**
 * カスタム例外を HTTP エラーレスポンスに変換するプラグインを設定する。
 *
 * ## 共通エラーレスポンス形式
 * ```json
 * { "error": "エラーコード", "message": "説明" }
 * ```
 *
 * | コード | HTTP | 例外クラス |
 * |---|---|---|
 * | `BAD_REQUEST` | 400 | [IllegalArgumentException]（Value Object バリデーション違反） |
 * | `UNAUTHORIZED` | 401 | [AuthenticationException] |
 * | `FORBIDDEN` | 403 | [ForbiddenException] |
 * | `NOT_FOUND` | 404 | [NotFoundException] |
 * | `CONFLICT` | 409 | [ConflictException]（username 重複等） |
 */
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<IllegalArgumentException> { call, e ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("BAD_REQUEST", e.message))
        }
        exception<AuthenticationException> { call, e ->
            call.respond(HttpStatusCode.Unauthorized, ErrorResponse("UNAUTHORIZED", e.message))
        }
        exception<ConflictException> { call, e ->
            call.respond(HttpStatusCode.Conflict, ErrorResponse("CONFLICT", e.message))
        }
        exception<NotFoundException> { call, e ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse("NOT_FOUND", e.message))
        }
        exception<ForbiddenException> { call, e ->
            call.respond(HttpStatusCode.Forbidden, ErrorResponse("FORBIDDEN", e.message))
        }
        exception<BadRequestException> { call, e ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("BAD_REQUEST", e.message))
        }
    }
}
