package com.cardgame.game

import com.cardgame.domain.poker.ServerGameRepository
import org.koin.dsl.module

/**
 * ゲームモジュールの Koin 定義。
 * [ServerGameRepository] を [GameRepositoryImpl] にバインドし、
 * [PokerGameService] を [PokerGameServiceImpl] にバインドする。
 */
val gameModule = module {
    single<ServerGameRepository> { GameRepositoryImpl() }
    single<WsSessionManager>     { WsSessionManager() }
    single<GameProposalManager>  { GameProposalManager() }
    single<PokerGameService>     { PokerGameServiceImpl(get(), get()) }
}
