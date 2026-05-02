package com.cardgame.data

import com.cardgame.domain.auth.AuthRepository
import com.cardgame.domain.auth.TokenStorage
import com.cardgame.domain.poker.GameRepository
import com.cardgame.network.AuthApiClient
import com.cardgame.network.GameApiClient
import com.cardgame.network.WsClient
import org.koin.dsl.module

/**
 * データ層の Koin モジュール。
 * リポジトリ実装をインターフェースにバインドし、TokenStorage を提供する。
 */
val repositoryModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get<AuthApiClient>()) }
    single<GameRepository> { GameRepositoryImpl(get<WsClient>(), get<GameApiClient>()) }
}

/** JWT 永続化ストレージを提供する。 */
val storageModule = module {
    single<TokenStorage> { TokenStorageImpl() }
}
