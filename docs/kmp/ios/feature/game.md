# Game 画面（iOS）

## 概要

Texas Hold'em ポーカーのゲーム画面。WebSocket でリアルタイムにゲーム状態を受信し、アクションを送信する。

## ViewModel

```swift
// ViewModel/IosPokerGameViewModel.swift
@KmpObservableViewModel
@MainActor
class IosPokerGameViewModel: ObservableObject {}

@KmpForwardAll
extension IosPokerGameViewModel: @MainActor PokerGameViewModelInterface {
    func connect(roomId: String)
    func sendAction(type: ActionType, amount: Int32)
    func startGame(smallBlind: Int32, bigBlind: Int32)
    func restart()
    func disconnect()
}
```

## KMP 側インターフェース

```kotlin
interface PokerGameViewModelInterface {
    val uiState: StateFlow<PokerGameUiState>
    fun connect(roomId: String)
    fun sendAction(type: ActionType, amount: Int = 0)
    fun startGame(smallBlind: Int, bigBlind: Int)
    fun restart()
    fun disconnect()
}
```

## UI

```swift
// View/Screen/GameScreen.swift
struct GameScreen: View {
    let roomId: String
    @StateObject private var viewModel = IosPokerGameViewModel()

    var body: some View {
        Group {
            switch viewModel.uiState {
            case is PokerGameUiState.Loading:
                ProgressView()
            case let state as PokerGameUiState.Playing:
                PlayingView(state: state.state, viewModel: viewModel)
            case let state as PokerGameUiState.Finished:
                ResultView(result: state.result, onRestart: viewModel.restart)
            default:
                EmptyView()
            }
        }
        .onAppear  { viewModel.connect(roomId: roomId) }
        .onDisappear { viewModel.disconnect() }
    }
}
```

## UI コンポーネント

| コンポーネント | 説明 |
|---|---|
| `PhaseHeaderView` | フェーズ名・ポット・現在ベット額 |
| `CommunityCardsView` | コミュニティカード5枚（HStack）|
| `PlayerListView` | プレイヤー一覧（ポジションバッジ・ターン表示）|
| `ActionPanelView` | FOLD/CHECK/CALL/BET/RAISE ボタン群 |
| `BetSlider` | ベット額調整スライダー + テキストフィールド |
| `ResultOverlayView` | ショーダウン結果オーバーレイ |
| `BlindSettingView` | WAITING 時のブラインド設定 |

## 画面遷移

```swift
// ロビーに戻る
path.removeLast()
```
