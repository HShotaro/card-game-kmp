package com.cardgame.network

import io.ktor.client.HttpClient

/**
 * プラットフォーム別エンジンで [HttpClient] を生成する。
 * Android: OkHttp / iOS: Darwin / Web: Js
 * ContentNegotiation（[AppJson]）と WebSockets プラグインをインストール済み。
 */
expect fun createHttpClient(): HttpClient
