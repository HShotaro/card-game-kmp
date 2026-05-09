package com.cardgame

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.cardgame.screen.GameScreen
import com.cardgame.screen.LoginScreen
import com.cardgame.screen.RoomsScreen
import com.cardgame.theme.AppTheme
import com.cardgame.uimodel.navigation.AppNavigator
import com.cardgame.uimodel.navigation.AppScreen
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

/** Android ルート定義。NavKey を実装し Navigation3 の back stack で管理する。 */
@Serializable
sealed interface AppRoute : NavKey {
    @Serializable
    data object Login : AppRoute
    @Serializable
    data object Rooms : AppRoute
    @Serializable
    data class Game(val roomId: String) : AppRoute
}

/**
 * Android ルートコンポーザブル。
 * [AppNavigator] を source of truth として Navigation3 の back stack に同期する。
 * 画面遷移は ViewModel → AppNavigator → LaunchedEffect → NavBackStack の順で伝播する。
 * 戻る操作は NavBackStack → AppNavigator に逆伝播する。
 */
@Composable
fun CardGameApp() {
    val navigator: AppNavigator = koinInject()
    val screen by navigator.currentScreen.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(AppRoute.Login)

    // AppNavigator → NavBackStack へ同期
    LaunchedEffect(screen) {
        val targetRoute: AppRoute = when (val s = screen) {
            AppScreen.Login -> AppRoute.Login
            AppScreen.Rooms -> AppRoute.Rooms
            is AppScreen.Game -> AppRoute.Game(s.roomId)
        }
        if (backStack.lastOrNull() == targetRoute) return@LaunchedEffect
        when (screen) {
            AppScreen.Login -> { backStack.clear(); backStack.add(AppRoute.Login) }
            AppScreen.Rooms -> { backStack.clear(); backStack.add(AppRoute.Rooms) }
            is AppScreen.Game -> backStack.add(targetRoute)
        }
    }

    AppTheme {
        NavDisplay(
            backStack = backStack,
            onBack = {
                backStack.removeLastOrNull()
                // NavBackStack → AppNavigator に逆伝播
                when (val top = backStack.lastOrNull()) {
                    AppRoute.Login -> navigator.navigateToLogin()
                    AppRoute.Rooms -> navigator.navigateToRooms()
                    is AppRoute.Game -> navigator.navigateToGame(top.roomId)
                    else -> {}
                }
            },
            entryProvider = { route ->
                when (route) {
                    AppRoute.Login -> NavEntry(route) { LoginScreen() }
                    AppRoute.Rooms -> NavEntry(route) { RoomsScreen() }
                    is AppRoute.Game -> NavEntry(route) { GameScreen(roomId = route.roomId) }
                    else -> NavEntry(route) {}
                }
            }
        )
    }
}
