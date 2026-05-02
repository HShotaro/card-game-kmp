package com.cardgame.game

import com.cardgame.domain.poker.GamePersistenceRepository
import org.koin.dsl.module

/**
 * ゲームモジュールの Koin 定義。
 * [GamePersistenceRepository] を [GameRepositoryImpl] にバインドし、
 * [PokerGameService] を [PokerGameServiceImpl] にバインドする。
 */
val gameModule = module {
    single<GamePersistenceRepository> { GameRepositoryImpl() }
    single<WsSessionManager>  { WsSessionManager() }
    single<PokerGameService>  { PokerGameServiceImpl(get()) }
}
