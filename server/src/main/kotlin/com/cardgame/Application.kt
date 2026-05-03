package com.cardgame

import com.cardgame.auth.authModule
import com.cardgame.config.*
import com.cardgame.database.configureDatabase
import com.cardgame.game.gameModule
import com.cardgame.room.roomModule
import io.ktor.server.application.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.websocket.*
import org.koin.ktor.plugin.Koin

/** Ktor アプリケーションのエントリーポイント。 */
fun main(args: Array<String>) = EngineMain.main(args)

/**
 * Ktor アプリケーションモジュール。
 * DB 接続・Koin DI・全プラグイン・ルートをここで登録する。
 */
fun Application.module() {
    // Database
    configureDatabase()

    // Koin DI
    install(Koin) {
        modules(authModule, roomModule, gameModule)
    }

    // Plugins
    install(WebSockets)
    install(CallLogging)
    configureSerialization()
    configureSecurity()
    configureCors()
    configureStatusPages()

    // Routing
    configureRouting()
}
