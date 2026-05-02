package com.cardgame.di

import com.cardgame.data.repositoryModule
import com.cardgame.data.storageModule
import com.cardgame.network.networkModule
import com.cardgame.uimodel.di.viewModelModule
import org.koin.core.module.Module

/** Android で使用する全 Koin モジュールのリスト。 */
fun androidModules(): List<Module> = listOf(
    networkModule,
    repositoryModule,
    storageModule,
    viewModelModule,
)
