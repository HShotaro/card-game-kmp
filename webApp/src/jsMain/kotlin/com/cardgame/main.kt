package com.cardgame

import com.cardgame.di.webModules
import org.koin.core.context.startKoin

/**
 * Web (Kotlin/JS) のエントリポイント。
 * Koin を初期化し、[App] に制御を委譲する。
 */
fun main() {
    startKoin {
        modules(webModules)
    }
    App().start()
}
