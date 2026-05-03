package com.cardgame.config

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*

/** CORS プラグインを設定する。 */
fun Application.configureCors() {
    install(CORS) {
        allowHost("localhost:3000")
        allowHost("localhost:8081")
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Patch)
    }
}
