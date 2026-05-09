package com.cardgame.uimodel.di

import com.cardgame.uimodel.game.PokerGameViewModel
import com.cardgame.uimodel.login.LoginViewModel
import com.cardgame.uimodel.room.RoomListViewModel
import org.koin.core.module.Module
import org.koin.dsl.module

/** JS（Web）: ViewModelStore 不要のため factory で登録する。 */
actual val viewModelRegistrations: Module = module {
    factory { LoginViewModel(get(), get(), get()) }
    factory { RoomListViewModel(get(), get(), get()) }
    factory { params -> PokerGameViewModel(params.get(), get(), get(), get()) }
}
