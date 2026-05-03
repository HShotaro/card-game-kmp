package com.cardgame.auth

import com.cardgame.domain.auth.ServerAuthRepository
import org.koin.dsl.module

/** 認証モジュールの Koin 定義。 */
val authModule = module {
    single<ServerAuthRepository> { AuthRepositoryImpl() }
    single { AuthService(get()) }
}
