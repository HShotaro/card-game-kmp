package com.cardgame

import com.cardgame.screen.renderLoginScreen
import com.cardgame.screen.renderRoomsScreen
import com.cardgame.uimodel.login.LoginViewModel
import com.cardgame.uimodel.navigation.AppNavigator
import com.cardgame.uimodel.navigation.AppScreen
import com.cardgame.uimodel.room.RoomListViewModel
import kotlinx.browser.document
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.w3c.dom.HTMLElement

/**
 * Web アプリのルート。[AppNavigator] を observe して現在の画面を描画する。
 * DOM は画面切り替え時に root を丸ごと差し替える。
 */
class App : KoinComponent {

    private val navigator: AppNavigator by inject()
    private val loginViewModel: LoginViewModel by inject()
    private val roomListViewModel: RoomListViewModel by inject()

    private val root get() = document.getElementById("app") as HTMLElement
    private val scope = CoroutineScope(Dispatchers.Default)

    fun start() {
        scope.launch {
            navigator.currentScreen.collect { screen ->
                when (screen) {
                    AppScreen.Login -> renderLoginScreen(root, loginViewModel, scope)
                    AppScreen.Rooms -> renderRoomsScreen(root, roomListViewModel, scope)
                    is AppScreen.Game -> renderGamePlaceholder(root, screen.roomId)
                }
            }
        }
    }

    private fun renderGamePlaceholder(root: HTMLElement, roomId: String) {
        root.innerHTML = "<div style='padding:24px;text-align:center'>ゲーム画面（roomId=$roomId、Phase 3 で実装）</div>"
    }
}
