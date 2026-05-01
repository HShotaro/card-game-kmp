# Login 画面（Web）

## 概要

ユーザー名・パスワードでログインまたは新規登録する画面。Android と同じ `LoginScreen` Composable を共有する。

## 共有コンポーザブル

```kotlin
// composeApp/src/commonMain/kotlin/com/cardgame/screen/LoginScreen.kt
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val viewModel: LoginViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Android / Web 共通 UI
}
```

## Web 固有の考慮事項

- `Enter` キーでのフォーム送信対応
- パスワードマネージャー連携のため `<input type="password">` のセマンティクスを保持
- Wasm では `autocomplete` 属性は直接設定できないため、`index.html` 側での対応を検討

## 画面遷移

```kotlin
// wasmJs: ブラウザの history API を使用
window.history.pushState(null, "", "/rooms")
```

## SEO

ログイン画面自体はインデックス不要。`robots.txt` で除外。

```
User-agent: *
Disallow: /login
```
