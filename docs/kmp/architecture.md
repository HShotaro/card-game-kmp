# KMP クライアント実装アーキテクチャ

## モジュール依存グラフ

```
:composeApp (Android + Web / wasmJs)
:iosApp     ← Shared.xcframework
    └── :shared:ui-model
            ├── :shared:domain    ← カードゲームロジック（:server とも共有）
            ├── :shared:network   ← Ktor クライアント・WebSocket
            ├── :shared:data      ← リポジトリ実装
            └── :shared:core      ← BuildKonfig・定数

:server (Ktor)
    └── :shared:domain            ← ゲームロジックをクライアントと共有
```

## モジュール責務

### `:shared:domain`

プラットフォーム非依存のゲームロジック。サーバー・全クライアントで共有。

```
src/commonMain/kotlin/com/cardgame/domain/
├── card/
│   ├── Card.kt           # Suit, Rank, Card, createDeck()
│   └── HandEvaluator.kt  # HandRank, HandResult, evaluate()
└── poker/
    └── PokerModel.kt     # GamePhase, ActionType, GameState, PlayerState, WsMessage
```

### `:shared:network`

Ktor クライアント + WebSocket。プラットフォーム別エンジンを `expect/actual` で切り替え。

```kotlin
// commonMain
expect fun createHttpClient(): HttpClient

// androidMain
actual fun createHttpClient() = HttpClient(OkHttp) { /* 設定 */ }

// iosMain
actual fun createHttpClient() = HttpClient(Darwin) { /* 設定 */ }

// wasmJsMain
actual fun createHttpClient() = HttpClient(Js) { /* 設定 */ }
```

**WsClient:**

```kotlin
class WsClient(private val httpClient: HttpClient) {
    fun connect(roomId: String, token: String): Flow<WsMessage> = flow {
        httpClient.webSocket("$WS_URL/rooms/$roomId/game/ws?token=$token") {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    emit(Json.decodeFromString<WsMessage>(frame.readText()))
                }
            }
        }
    }.retry(3) { delay(1000L * it); true }  // 指数バックオフで再接続
}
```

### `:shared:ui-model`

ViewModel（`StateFlow<UiState>`）と Koin モジュール。

```kotlin
// PokerGameViewModel.kt
class PokerGameViewModel(
    private val gameRepository: GameRepository,
    private val wsClient: WsClient,
) : ViewModel() {

    private val _uiState = MutableStateFlow<PokerGameUiState>(PokerGameUiState.Loading)
    val uiState: StateFlow<PokerGameUiState> = _uiState.asStateFlow()

    fun connect(roomId: String) {
        viewModelScope.launch {
            wsClient.connect(roomId, token).collect { message ->
                when (message) {
                    is WsMessage.StateUpdate -> _uiState.value = PokerGameUiState.Playing(message.payload)
                    is WsMessage.GameEnd     -> _uiState.value = PokerGameUiState.Finished(message.payload)
                    is WsMessage.Error       -> _uiState.value = PokerGameUiState.Error(message.payload.message)
                    else -> {}
                }
            }
        }
    }
}

sealed class PokerGameUiState {
    object Loading : PokerGameUiState()
    data class Playing(val state: GameState) : PokerGameUiState()
    data class Finished(val result: GameResult) : PokerGameUiState()
    data class Error(val message: String) : PokerGameUiState()
}
```

## DI: Koin

```kotlin
// commonMain — 共通モジュール
val networkModule = module {
    single { createHttpClient() }
    single { WsClient(get()) }
    single { GameApiClient(get()) }
}

val repositoryModule = module {
    single<GameRepository> { GameRepositoryImpl(get()) }
    single<RoomRepository> { RoomRepositoryImpl(get()) }
}

val viewModelModule = module {
    viewModel { PokerGameViewModel(get(), get()) }
    viewModel { RoomListViewModel(get()) }
}

// Android
fun androidModules() = listOf(networkModule, repositoryModule, viewModelModule)

// iOS / Web も同様
```

## iOS Interop（HSMacro）

HSMacro の `@KmpObservableViewModel` / `@KmpForwardAll` を使い、KMP の `StateFlow` を SwiftUI の `@Published` に橋渡しする。

**KMP 側（ViewModelInterface 定義）:**

```kotlin
// shared/ui-model/src/commonMain/
interface PokerGameViewModelInterface {
    fun connect(roomId: String)
    fun sendAction(action: PlayerAction)
    fun disconnect()
}
```

**iOS 側:**

```swift
// iosApp/ViewModel/IosPokerGameViewModel.swift
@KmpObservableViewModel
@MainActor
class IosPokerGameViewModel: ObservableObject {}

@KmpForwardAll
extension IosPokerGameViewModel: @MainActor PokerGameViewModelInterface {
    func connect(roomId: String)
    func sendAction(action: PlayerAction)
    func disconnect()
}
```

**Swift Package 依存:**

| パッケージ | パス | 用途 |
|---|---|---|
| HSMacro | `~/HSMacro` (ローカル SPM) | `@KmpObservableViewModel`, `@KmpForwardAll` |
| SwiftUI_Utility | `~/SwiftUI_Utility` (ローカル SPM) | 共通 UI ユーティリティ |

## Web SEO 対策

Compose Multiplatform for Web（Wasm）はキャンバスレンダリングのため検索エンジンにクロールされない。以下で対処する。

### index.html のメタタグ設定

```html
<!-- composeApp/src/wasmJsMain/resources/index.html -->
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="オンラインカードゲームプラットフォーム — Texas Hold'em ポーカーをリアルタイムで楽しもう">
  <meta property="og:title" content="Card Game KMP">
  <meta property="og:description" content="リアルタイムオンラインポーカー">
  <meta property="og:type" content="website">
  <meta property="og:url" content="https://cardgame.example.com">
  <script type="application/ld+json">
  {
    "@context": "https://schema.org",
    "@type": "WebApplication",
    "name": "Card Game KMP",
    "description": "オンラインカードゲームプラットフォーム",
    "applicationCategory": "Game"
  }
  </script>
</head>
```

### ランディングページ

- `/` — 静的 HTML（純粋な HTML/CSS、ゲームへの誘導リンク）
- `/game` — Compose Wasm アプリ（ゲーム本体）
- `sitemap.xml` — 全ページ列挙
- ページ URL は `#hash` ではなく `/path` 形式

## テスト方針

```kotlin
// FakeRepository パターン（commonTest）
class FakeGameRepository : GameRepository {
    var mockState: GameState? = null
    override suspend fun getState(roomId: String): GameState? = mockState
}

class PokerGameViewModelTest {
    @Test
    fun `初期状態はLoading`() = runTest {
        val vm = PokerGameViewModel(FakeGameRepository(), FakeWsClient())
        assertEquals(PokerGameUiState.Loading, vm.uiState.value)
    }
}
```

## 実装フェーズ

| Phase | 内容 |
|---|---|
| 1 | プロジェクト雛形（Gradle・モジュール構造）✅ |
| 2 | `:shared:domain` — Card・HandEvaluator・PokerModel |
| 3 | `:server` — Ktor 全プラグイン・REST API・WebSocket |
| 4 | `:shared:network` — Ktor クライアント・WsClient |
| 5 | `:shared:data` / `:shared:ui-model` — Repository・ViewModel |
| 6 | `:composeApp` — Android UI（Compose Multiplatform） |
| 7 | `:composeApp` — Web UI（wasmJs、SEO 設定） |
| 8 | `iosApp` — SwiftUI + HSMacro |
