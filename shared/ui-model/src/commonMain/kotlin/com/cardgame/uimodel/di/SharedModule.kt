package com.cardgame.uimodel.di

import com.cardgame.uimodel.login.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * ViewModel 層の Koin モジュール。
 */
val viewModelModule = module {
    viewModel { LoginViewModel(get(), get()) }
}
