# Room List 画面（Web）

## 概要

参加可能なルームの一覧・作成・参加・削除を行うロビー画面。Android と同じ `RoomListScreen` Composable を共有する。

## 共有コンポーザブル

```kotlin
// composeApp/src/commonMain/kotlin/com/cardgame/screen/RoomListScreen.kt
@Composable
fun RoomListScreen(
    onJoinRoom: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val viewModel: RoomListViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Android / Web 共通 UI
}
```

## Web 固有の考慮事項

- URL: `/rooms`（ブックマーク・共有可能）
- ページリロード時に認証トークンが `localStorage` から復元できること
- ルーム参加後は `/rooms/{id}` へブラウザ遷移

## SEO

```html
<title>ロビー — Card Game KMP</title>
<meta name="robots" content="noindex">  <!-- ログイン必須ページはインデックス不要 -->
```
