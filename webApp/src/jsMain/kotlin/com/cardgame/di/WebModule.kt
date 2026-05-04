package com.cardgame.di

import com.cardgame.uimodel.di.appModules
import org.koin.core.module.Module

/**
 * Web アプリが起動時に読み込む全 Koin モジュール。
 * [appModules] をそのまま利用する。
 * ViewModel は factory 登録されており、App の by inject() が一度だけ呼び出すため
 * セッション中は同一インスタンスが使われる。
 */
val webModules: List<Module> = appModules
