package com.cardgame

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.CanvasBasedWindow
import com.cardgame.screen.GameScreen
import com.cardgame.screen.LoginScreen
import com.cardgame.screen.RoomsScreen
import com.cardgame.uimodel.di.appModules
import org.koin.compose.KoinApplication

/** Web 画面定義 */
private sealed interface WebScreen {
    data object Login : WebScreen
    data object Rooms : WebScreen
    data class Game(val roomId: String) : WebScreen
}

/**
 * Web (wasmJs) のエントリポイント。Koin を初期化し画面遷移を管理する。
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
    var screen: WebScreen by remember { mutableStateOf(WebScreen.Login) }

    MaterialTheme {
        when (val current = screen) {
            WebScreen.Login -> LoginScreen(
                onLoginSuccess = { screen = WebScreen.Rooms }
            )
            WebScreen.Rooms -> RoomsScreen(
                onJoinRoom = { roomId -> screen = WebScreen.Game(roomId) },
                onLogout = { screen = WebScreen.Login },
            )
            is WebScreen.Game -> GameScreen(roomId = current.roomId)
        }
    }
}
