# Shared モジュール アーキテクチャ

## モジュール依存グラフ

```
:shared:ui-model
    ├── :shared:domain   ← カードゲームロジック（:server とも共有）
    ├── :shared:network  ← Ktor クライアント・WebSocket
    ├── :shared:data     ← リポジトリ実装
    └── :shared:core     ← BuildKonfig (BASE_URL / WS_URL)
```

---

## :shared:domain

**責務:** プラットフォーム・サーバー双方で共有するゲームロジック・モデル定義。

```
src/commonMain/kotlin/com/cardgame/domain/
├── card/
│   ├── Card.kt           # Suit, Rank, Card, createDeck()
│   └── HandEvaluator.kt  # HandRank, HandResult, evaluate(holeCards, communityCards)
└── poker/
    └── PokerModel.kt     # GamePhase, ActionType, GameState, PlayerState, WsMessage
```

**`WsMessage` シリアライズ:**

```kotlin
@Serializable
sealed class WsMessage {
    @SerialName("STATE_UPDATE") data class StateUpdate(val payload: GameState) : WsMessage()
    @SerialName("GAME_END")     data class GameEnd(val payload: GameResult)    : WsMessage()
    @SerialName("ERROR")        data class Error(val payload: WsError)         : WsMessage()
    @SerialName("PONG")         object Pong                                    : WsMessage()
    @SerialName("PLAYER_JOINED") data class PlayerJoined(val payload: PlayerInfo) : WsMessage()
    @SerialName("PLAYER_LEFT")   data class PlayerLeft(val payload: PlayerInfo)   : WsMessage()
}
```

---

## :shared:core

**責務:** アプリ全体の定数・環境設定。

```kotlin
// BuildKonfig で生成（local.properties から注入）
object BuildConfig {
    const val BASE_URL: String = "http://localhost:8080"
    const val WS_URL:   String = "ws://localhost:8080"
}
```

---

## :shared:network

**責務:** Ktor HTTPクライアント・WebSocketクライアント。プラットフォーム別エンジンを `expect/actual` で切り替え。

```kotlin
// commonMain
expect fun createHttpClient(): HttpClient

// androidMain  → OkHttp
// iosMain      → Darwin
// wasmJsMain   → Js
```

**WsClient（自動再接続付き）:**

```kotlin
class WsClient(private val client: HttpClient) {
    fun connect(roomId: String, token: String): Flow<WsMessage> = flow {
        client.webSocket("${BuildConfig.WS_URL}/rooms/$roomId/game/ws?token=$token") {
            for (frame in incoming) {
                if (frame is Frame.Text)
                    emit(Json.decodeFromString<WsMessage>(frame.readText()))
            }
        }
    }.retryWhen { _, attempt -> delay(1000L * (attempt + 1)); attempt < 5 }
}
```

---

## :shared:data

**責務:** リポジトリインターフェースの実装。API 呼び出しと WebSocket を束ねる。

```kotlin
interface GameRepository {
    suspend fun getRooms(): List<RoomSummary>
    suspend fun createRoom(name: String): RoomSummary
    suspend fun deleteRoom(id: String)
    fun observeGame(roomId: String, token: String): Flow<WsMessage>
    suspend fun startGame(roomId: String, smallBlind: Int, bigBlind: Int)
    suspend fun sendAction(roomId: String, action: PlayerAction)
}
```

---

## :shared:ui-model

**責務:** ViewModel（`StateFlow<UiState>`）と Koin モジュール。Android・iOS・Web の全プラットフォームで共有。

**Koin モジュール（共通部分）:**

```kotlin
val networkModule = module {
    single { createHttpClient() }
    single { WsClient(get()) }
    single { GameApiClient(get()) }
}

val repositoryModule = module {
    single<GameRepository> { GameRepositoryImpl(get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
}

val viewModelModule = module {
    viewModel { LoginViewModel(get()) }
    viewModel { RoomListViewModel(get()) }
    viewModel { PokerGameViewModel(get(), get()) }
}
```

**テスト方針（FakeRepository）:**

```kotlin
class FakeGameRepository : GameRepository {
    var mockRooms = listOf<RoomSummary>()
    override suspend fun getRooms() = mockRooms
    override fun observeGame(roomId: String, token: String): Flow<WsMessage> = flowOf()
    // ...
}
```
