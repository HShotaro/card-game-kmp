package com.cardgame.uimodel.di

import com.cardgame.data.repositoryModule
import com.cardgame.data.storageModule
import com.cardgame.network.networkModule
import com.cardgame.uimodel.login.LoginViewModel
import com.cardgame.uimodel.navigation.AppNavigator
import com.cardgame.uimodel.room.RoomListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * ViewModel 層の Koin モジュール。
 */
val viewModelModule = module {
    single { AppNavigator() }
    viewModel { LoginViewModel(get(), get(), get()) }
    viewModel { RoomListViewModel(get(), get(), get()) }
}

/**
 * アプリが起動時に読み込む全 Koin モジュールのリスト。
 * [networkModule]・[repositoryModule]・[storageModule]・[viewModelModule] を集約する。
 * `composeApp` はこのリストのみを参照し、`shared:data` / `shared:network` に直接依存しない。
 */
val appModules: List<Module> = listOf(
    networkModule,
    repositoryModule,
    storageModule,
    viewModelModule,
)
