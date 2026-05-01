# Game 画面（Android）

## 概要

Texas Hold'em ポーカーのゲーム画面。WebSocket でリアルタイムにゲーム状態を受信し、アクション（FOLD/CHECK/CALL/BET/RAISE）を送信する。

## UiState

```kotlin
sealed class PokerGameUiState {
    object Loading : PokerGameUiState()
    data class Playing(
        val state: GameState,
        val myUserId: String,
    ) : PokerGameUiState()
    data class Finished(val result: GameResult) : PokerGameUiState()
    data class Error(val message: String) : PokerGameUiState()
}
```

## ViewModel

```kotlin
class PokerGameViewModel(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    val uiState: StateFlow<PokerGameUiState>
    fun connect(roomId: String)
    fun sendAction(type: ActionType, amount: Int = 0)
    fun startGame(smallBlind: Int, bigBlind: Int)
    fun restart()
    fun disconnect()
}
```

## UI コンポーネント

| コンポーネント | 説明 |
|---|---|
| `PhaseHeader` | フェーズ名（プリフロップ等）・ポット額・現在のベット額 |
| `CommunityCardRow` | コミュニティカード5枚表示 |
| `PlayerList` | プレイヤー一覧（ポジションバッジ・チップ・ターン表示） |
| `HoleCards` | 自分のホールカード（相手は裏向き🂠）|
| `ActionPanel` | FOLD/CHECK/CALL/BET/RAISE ボタン（自分のターン時のみ表示）|
| `BetAmountInput` | ベット額入力（`NumberPicker`）|
| `ResultCard` | ショーダウン結果（勝者・役・ベストカード）|
| `BlindSettingPanel` | WAITING フェーズ時のブラインド設定（SB/BB 入力）|

## WebSocket 接続ライフサイクル

```
onStart  → viewModel.connect(roomId)
onStop   → viewModel.disconnect()
```

## 画面遷移

- ロビーに戻る → `navController.popBackStack()`
- 再戦 → `sendAction` で RESTART メッセージ送信（WAITING に戻る）
