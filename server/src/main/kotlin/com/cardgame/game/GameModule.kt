package com.cardgame.game

import com.cardgame.domain.poker.GameRepository
import org.koin.dsl.module

/**
 * ゲームモジュールの Koin 定義。
 * [GameRepository] を [GameRepositoryImpl] にバインドし、
 * [PokerGameService] を [PokerGameServiceImpl] にバインドする。
 */
val gameModule = module {
    single<GameRepository>    { GameRepositoryImpl() }
    single<WsSessionManager>  { WsSessionManager() }
    single<PokerGameService>  { PokerGameServiceImpl(get()) }
}
