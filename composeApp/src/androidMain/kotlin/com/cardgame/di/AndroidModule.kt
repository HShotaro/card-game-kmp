package com.cardgame.di

import com.cardgame.uimodel.di.appModules
import org.koin.core.module.Module

/** Android で使用する全 Koin モジュールのリスト。 */
fun androidModules(): List<Module> = appModules
