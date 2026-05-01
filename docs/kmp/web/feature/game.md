# Game 画面（Web）

## 概要

Texas Hold'em ポーカーのゲーム画面。Android と同じ `GameScreen` Composable を共有する。WebSocket でリアルタイム同期。

## 共有コンポーザブル

```kotlin
// composeApp/src/commonMain/kotlin/com/cardgame/screen/GameScreen.kt
@Composable
fun GameScreen(
    roomId: String,
    onBack: () -> Unit,
) {
    val viewModel: PokerGameViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(roomId) { viewModel.connect(roomId) }
    DisposableEffect(Unit) { onDispose { viewModel.disconnect() } }
    // Android / Web 共通 UI
}
```

## Web 固有の考慮事項

- URL: `/rooms/{id}`（ブックマーク・直接アクセス可能）
- ブラウザタブを閉じた際に WebSocket を切断（`beforeunload` イベント）
- キーボードショートカット（`F`=FOLD, `C`=CHECK/CALL, `B`=BET）

## SEO

ゲーム画面はインデックス不要。ただし OGP で SNS シェア用の情報を設定。

```html
<meta property="og:title"       content="Card Game KMP でポーカーを始めよう">
<meta property="og:description" content="リアルタイムオンライン Texas Hold'em">
<meta name="robots" content="noindex">
```
