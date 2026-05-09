package com.cardgame.uimodel.di

import com.cardgame.uimodel.game.PokerGameViewModel
import com.cardgame.uimodel.login.LoginViewModel
import com.cardgame.uimodel.room.RoomListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Android・iOS・JVM: ViewModelStore によるライフサイクル管理付きで登録する。 */
actual val viewModelRegistrations: Module = module {
    viewModel { LoginViewModel(get(), get(), get()) }
    viewModel { RoomListViewModel(get(), get(), get()) }
    viewModel { params -> PokerGameViewModel(params.get(), get(), get(), get()) }
}
