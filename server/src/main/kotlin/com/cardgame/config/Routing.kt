package com.cardgame.config

import com.cardgame.auth.AuthService
import com.cardgame.auth.authRoutes
import com.cardgame.game.gameRoutes
import com.cardgame.room.RoomService
import com.cardgame.room.roomRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

/** 全ルートを登録する。 */
fun Application.configureRouting() {
    val authService: AuthService by inject()
    val roomService: RoomService by inject()

    routing {
        authRoutes(authService)
        roomRoutes(roomService)
    }

    // gameRoutes は Application 拡張として自前で inject を持つ
    gameRoutes()
}
