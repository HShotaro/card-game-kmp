package com.cardgame.uimodel.login

import kotlinx.coroutines.flow.StateFlow

/**
 * ログイン ViewModel の iOS Interop 用インターフェース。
 * Android / Web は [LoginViewModel] を直接利用する。
 * 画面遷移は [com.cardgame.uimodel.navigation.AppNavigator] が管理する。
 */
interface LoginViewModelInterface {

    /** 現在の UI 状態 */
    val uiState: StateFlow<LoginUiState>

    /**
     * ユーザー名入力値を更新する。更新後に [LoginUiState.isSubmitEnabled] を再計算する。
     *
     * @param value 入力されたユーザー名
     */
    fun onUsernameChange(value: String)

    /**
     * パスワード入力値を更新する。更新後に [LoginUiState.isSubmitEnabled] を再計算する。
     *
     * @param value 入力されたパスワード
     */
    fun onPasswordChange(value: String)

    /**
     * ログインモード / 新規登録モードを切り替える。切り替え時にエラーをクリアする。
     */
    fun onToggleMode()

    /**
     * 現在のモードに応じてログインまたは新規登録を実行する。
     * [LoginUiState.isLoading] が `true` の場合は無視する。
     * 成功時は [com.cardgame.uimodel.navigation.AppNavigator.navigateToRooms] を呼び出す。
     * 失敗時は [LoginUiState.error] にメッセージを設定する。
     */
    fun submit()
}
