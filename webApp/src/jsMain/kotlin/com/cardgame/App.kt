package com.cardgame

import com.cardgame.screen.renderGameScreen
import com.cardgame.screen.renderLoginScreen
import com.cardgame.screen.renderRoomsScreen
import com.cardgame.uimodel.game.PokerGameViewModel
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
import org.koin.core.parameter.parametersOf
import org.w3c.dom.HTMLElement

/**
 * Web アプリのルート。[AppNavigator] を observe して現在の画面を描画する。
 * DOM は画面切り替え時に root を丸ごと差し替える。
 * ゲーム画面から離れる際は [PokerGameViewModel.disconnect] を呼び出して WebSocket を切断する。
 */
class App : KoinComponent {

    private val navigator: AppNavigator by inject()
    private val loginViewModel: LoginViewModel by inject()
    private val roomListViewModel: RoomListViewModel by inject()

    private val root get() = document.getElementById("app") as HTMLElement
    private val scope = CoroutineScope(Dispatchers.Default)
    private var currentGameVm: PokerGameViewModel? = null

    fun start() {
        scope.launch {
            navigator.currentScreen.collect { screen ->
                // ゲーム画面から離れる際に WebSocket を切断する
                currentGameVm?.disconnect()
                currentGameVm = null

                when (screen) {
                    AppScreen.Login -> renderLoginScreen(root, loginViewModel, scope)
                    AppScreen.Rooms -> renderRoomsScreen(root, roomListViewModel, scope)
                    is AppScreen.Game -> {
                        val gameVm = getKoin().get<PokerGameViewModel> { parametersOf(screen.roomId) }
                        currentGameVm = gameVm
                        renderGameScreen(root, gameVm, scope)
                    }
                }
            }
        }
    }
}
