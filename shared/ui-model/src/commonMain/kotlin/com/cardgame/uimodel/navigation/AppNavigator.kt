package com.cardgame.uimodel.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** アプリ全体の画面定義。 */
sealed interface AppScreen {
    /** ログイン・新規登録画面 */
    data object Login : AppScreen
    /** ルーム一覧画面 */
    data object Rooms : AppScreen
    /** ゲーム画面 */
    data class Game(val roomId: String) : AppScreen
}

/**
 * アプリ全体のナビゲーション状態を管理するシングルトン。
 * ViewModel が直接呼び出し、画面側は [currentScreen] を observe するだけでよい。
 */
class AppNavigator {

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Login)

    /** 現在表示すべき画面。 */
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    /** ルーム一覧画面へ遷移する。 */
    fun navigateToRooms() { _currentScreen.value = AppScreen.Rooms }

    /** ログイン画面へ遷移する。 */
    fun navigateToLogin() { _currentScreen.value = AppScreen.Login }

    /**
     * ゲーム画面へ遷移する。
     *
     * @param roomId 参加するルームの識別子
     */
    fun navigateToGame(roomId: String) { _currentScreen.value = AppScreen.Game(roomId) }
}
