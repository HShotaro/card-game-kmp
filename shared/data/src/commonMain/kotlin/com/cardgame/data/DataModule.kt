package com.cardgame.data

import com.cardgame.domain.auth.ClientAuthRepository
import com.cardgame.domain.auth.TokenStorage
import com.cardgame.domain.poker.ClientGameRepository
import com.cardgame.domain.room.ClientRoomRepository
import com.cardgame.network.AuthApiClient
import com.cardgame.network.GameApiClient
import com.cardgame.network.RoomApiClient
import com.cardgame.network.WsClient
import org.koin.dsl.module

/**
 * データ層の Koin モジュール。
 * リポジトリ実装をインターフェースにバインドし、TokenStorage を提供する。
 */
val repositoryModule = module {
    single<ClientAuthRepository> { AuthRepositoryImpl(get<AuthApiClient>()) }
    single<ClientRoomRepository> { RoomRepositoryImpl(get<RoomApiClient>(), get<TokenStorage>()) }
    single<ClientGameRepository> { GameRepositoryImpl(get<WsClient>(), get<GameApiClient>()) }
}

/** JWT 永続化ストレージを提供する。 */
val storageModule = module {
    single<TokenStorage> { TokenStorageImpl() }
}
