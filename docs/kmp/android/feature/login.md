# Login 画面（Android）

## 概要

ユーザー名・パスワードでログインまたは新規登録する画面。認証成功後にルーム一覧へ遷移する。

## UiState

```kotlin
sealed class LoginUiState {
    object Idle    : LoginUiState()
    object Loading : LoginUiState()
    data class Error(val message: String) : LoginUiState()
    object Success : LoginUiState()
}
```

## ViewModel

```kotlin
class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {
    val uiState: StateFlow<LoginUiState>
    fun login(username: String, password: String)
    fun register(username: String, password: String)
}
```

## UI コンポーネント

| コンポーネント | 説明 |
|---|---|
| `TextField` | ユーザー名入力 |
| `TextField` (password) | パスワード入力（`visualTransformation = PasswordVisualTransformation()`）|
| `Button` | ログイン |
| `TextButton` | 新規登録へ切り替え |
| `CircularProgressIndicator` | Loading 中 |
| `Text` (error) | エラーメッセージ表示 |

## 画面遷移

- ログイン成功 → `navController.navigate("rooms") { popUpTo("login") { inclusive = true } }`

## バリデーション

- ユーザー名: 空文字不可、1〜20文字
- パスワード: 空文字不可、6文字以上
