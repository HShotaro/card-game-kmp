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
import kotlin.time.Duration.Companion.seconds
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
    install(WebSockets) {
        // 15秒ごとに ping を送信し、30秒以内に応答がなければ切断と判定する
        // → finally ブロックが呼ばれ playerCount が正確に更新される
        pingPeriod = 15.seconds
        timeout    = 30.seconds
    }
    install(CallLogging)
    configureSerialization()
    configureSecurity()
    configureCors()
    configureStatusPages()

    // Routing
    configureRouting()
}
