package com.cardgame.config

import com.cardgame.exception.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import kotlinx.serialization.Serializable

@Serializable
private data class ErrorResponse(val error: String, val message: String? = null)

/** カスタム例外を HTTP エラーレスポンスに変換するプラグインを設定する。 */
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
