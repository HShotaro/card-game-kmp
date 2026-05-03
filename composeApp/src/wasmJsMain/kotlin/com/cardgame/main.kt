package com.cardgame

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.CanvasBasedWindow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cardgame.screen.GameScreen
import com.cardgame.screen.LoginScreen
import com.cardgame.screen.RoomsScreen
import com.cardgame.theme.AppTheme
import com.cardgame.uimodel.di.appModules
import com.cardgame.uimodel.navigation.AppNavigator
import com.cardgame.uimodel.navigation.AppScreen
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject

/**
 * Web (wasmJs) のエントリポイント。Koin を初期化し [AppNavigator] で画面遷移を管理する。
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    CanvasBasedWindow(canvasElementId = "ComposeTarget") {
        KoinApplication(application = { modules(appModules) }) {
            WebApp()
        }
    }
}

@Composable
private fun WebApp() {
    val navigator: AppNavigator = koinInject()
    val screen by navigator.currentScreen.collectAsStateWithLifecycle()

    AppTheme {
        when (val current = screen) {
            AppScreen.Login -> LoginScreen()
            AppScreen.Rooms -> RoomsScreen()
            is AppScreen.Game -> GameScreen(roomId = current.roomId)
        }
    }
}
