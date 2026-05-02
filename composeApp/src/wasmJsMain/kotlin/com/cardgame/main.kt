package com.cardgame

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.CanvasBasedWindow
import com.cardgame.screen.LoginScreen
import com.cardgame.uimodel.di.networkModule
import com.cardgame.uimodel.di.repositoryModule
import com.cardgame.uimodel.di.storageModule
import com.cardgame.uimodel.di.viewModelModule
import org.koin.compose.KoinApplication

/**
 * Web (wasmJs) のエントリポイント。Koin を初期化しログイン画面を表示する。
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    CanvasBasedWindow(canvasElementId = "ComposeTarget") {
        KoinApplication(
            application = {
                modules(networkModule, repositoryModule, storageModule, viewModelModule)
            }
        ) {
            LoginScreen(onLoginSuccess = {
                // Web のナビゲーションは Phase 2-2 rooms 実装時に追加
            })
        }
    }
}
