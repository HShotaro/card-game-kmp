package com.cardgame.uimodel.login

/**
 * ログイン画面の UI 状態。入力値・バリデーション結果・通信状態をすべて保持する。
 * 画面遷移は [com.cardgame.uimodel.navigation.AppNavigator] が管理するため、この状態には含まない。
 *
 * @property username 入力中のユーザー名
 * @property password 入力中のパスワード
 * @property isRegisterMode 新規登録モードの場合 `true`
 * @property isLoading API 通信中の場合 `true`
 * @property isSubmitEnabled 送信ボタンが押せる場合 `true`（username 1〜20文字 かつ password 6文字以上）
 * @property error エラーメッセージ（`null` = エラーなし）
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitEnabled: Boolean = false,
    val error: String? = null,
)
