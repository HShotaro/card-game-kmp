package com.cardgame.uimodel.login

/**
 * ログイン画面の UI 状態。入力値・バリデーション結果・通信状態をすべて保持する。
 *
 * @property username 入力中のユーザー名
 * @property password 入力中のパスワード
 * @property isRegisterMode 新規登録モードの場合 `true`
 * @property isLoading API 通信中の場合 `true`
 * @property isSubmitEnabled 送信ボタンが押せる場合 `true`（username 1〜20文字 かつ password 6文字以上）
 * @property error エラーメッセージ（`null` = エラーなし）
 * @property isSuccess 認証成功の場合 `true`（画面遷移トリガー）
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitEnabled: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
)
