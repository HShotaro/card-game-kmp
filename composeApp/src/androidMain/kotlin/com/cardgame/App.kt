package com.cardgame

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.cardgame.screen.GameScreen
import com.cardgame.screen.LoginScreen
import com.cardgame.screen.RoomsScreen

/** ルート定義 */
sealed interface AppRoute : NavKey {
    data object Login : AppRoute
    data object Rooms : AppRoute
    data class Game(val roomId: String) : AppRoute
}

/**
 * Android ルートコンポーザブル。Navigation3 の [NavDisplay] で画面遷移を管理する。
 */
@Composable
fun CardGameApp() {
    val backStack = rememberNavBackStack(AppRoute.Login)

    MaterialTheme {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = { route ->
                when (route) {
                    AppRoute.Login -> NavEntry(route) {
                        LoginScreen(
                            onLoginSuccess = {
                                backStack.clear()
                                backStack.add(AppRoute.Rooms)
                            }
                        )
                    }
                    AppRoute.Rooms -> NavEntry(route) {
                        RoomsScreen(
                            onJoinRoom = { roomId ->
                                backStack.add(AppRoute.Game(roomId))
                            },
                            onLogout = {
                                backStack.clear()
                                backStack.add(AppRoute.Login)
                            },
                        )
                    }
                    is AppRoute.Game -> NavEntry(route) {
                        GameScreen(roomId = route.roomId)
                    }
                    else -> NavEntry(route) {}
                }
            }
        )
    }
}
