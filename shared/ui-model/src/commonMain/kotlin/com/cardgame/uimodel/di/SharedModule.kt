package com.cardgame.uimodel.di

import com.cardgame.data.repositoryModule
import com.cardgame.data.storageModule
import com.cardgame.network.networkModule
import com.cardgame.uimodel.navigation.AppNavigator
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * AppNavigator シングルトンのみを登録するベースモジュール。
 * ViewModel の登録方法はプラットフォームにより [viewModelRegistrations] で分岐する。
 */
val viewModelModule = module {
    single { AppNavigator() }
    includes(viewModelRegistrations)
}

/**
 * プラットフォーム別の ViewModel 登録モジュール。
 * - Android / iOS / JVM: `viewModel {}` （ViewModelStore によるライフサイクル管理）
 * - JS: `factory {}` （Web では ViewModelStore 不要）
 */
expect val viewModelRegistrations: Module

/**
 * アプリが起動時に読み込む全 Koin モジュールのリスト。
 */
val appModules: List<Module> = listOf(
    networkModule,
    repositoryModule,
    storageModule,
    viewModelModule,
)
