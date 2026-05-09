package com.cardgame.network

import org.koin.dsl.module

/**
 * ネットワーク層の Koin モジュール。
 * HTTP クライアント・WebSocket クライアント・API クライアントを提供する。
 */
val networkModule = module {
    single { createHttpClient() }
    single { WsClient(get()) }
    single { AuthApiClient(get()) }
    single { RoomApiClient(get()) }
    single { GameApiClient(get()) }
}
