# ゲームモジュール

## 構成ファイル

```
server/src/main/kotlin/com/cardgame/game/
├── GameRoute.kt            # GET /game/state, POST /game/start, POST /game/restart, WS /game/ws
├── PokerGameService.kt     # ゲームロジック（:shared:domain を利用）
├── GameRepository.kt       # games / players / player_actions テーブルへのアクセス
├── WsSessionManager.kt     # WebSocket セッション管理・ブロードキャスト
├── WsMessageHandler.kt     # クライアントメッセージの処理
└── GameModule.kt           # Koin モジュール定義
```

## Koin モジュール

```kotlin
val gameModule = module {
    single<GameRepository> { GameRepositoryImpl() }
    single { WsSessionManager() }
    single { WsMessageHandler(get(), get()) }
    single { PokerGameService(get()) }
}
```

## PokerGameService

`:shared:domain` の `HandEvaluator` を利用してゲームロジックを実装する。

```kotlin
class PokerGameService(private val repository: GameRepository) {

    suspend fun getState(roomId: String, requestUserId: String): GameState
    suspend fun startGame(roomId: String, smallBlind: Int, bigBlind: Int): GameState
    suspend fun performAction(roomId: String, userId: String, action: PlayerAction): GameState
    suspend fun restart(roomId: String): GameState
}
```

## WsSessionManager

```kotlin
class WsSessionManager {
    private val sessions = ConcurrentHashMap<String, MutableSet<DefaultWebSocketSession>>()

    suspend fun add(roomId: String, session: DefaultWebSocketSession) {
        sessions.getOrPut(roomId) { CopyOnWriteArraySet() }.add(session)
    }

    suspend fun broadcast(roomId: String, message: WsMessage) {
        val json = Json.encodeToString(WsMessage.serializer(), message)
        sessions[roomId]?.forEach { it.send(Frame.Text(json)) }
    }

    suspend fun remove(roomId: String, session: DefaultWebSocketSession) {
        sessions[roomId]?.remove(session)
    }
}
```

## WebSocket ルート

```kotlin
// game/GameRoute.kt
fun Route.gameRoutes(service: PokerGameService, sessionManager: WsSessionManager) {
    authenticate("auth-jwt") {
        get("/rooms/{id}/game/state") {
            val userId = call.principal<JWTPrincipal>()!!.subject
            call.respond(service.getState(call.parameters["id"]!!, userId))
        }
        post("/rooms/{id}/game/start") {
            val req = call.receive<StartGameRequest>()
            call.respond(service.startGame(call.parameters["id"]!!, req.smallBlind, req.bigBlind))
        }
        post("/rooms/{id}/game/restart") {
            call.respond(service.restart(call.parameters["id"]!!))
        }
    }

    webSocket("/rooms/{id}/game/ws") {
        val roomId = call.parameters["id"] ?: return@webSocket close()
        val token  = call.request.queryParameters["token"] ?: return@webSocket close()
        val userId = JwtUtil.buildVerifier().verify(token).subject

        sessionManager.add(roomId, this)
        // 接続時に現在の状態を送信
        val state = service.getState(roomId, userId)
        send(Frame.Text(Json.encodeToString(WsMessage.StateUpdate(state))))

        try {
            for (frame in incoming) {
                if (frame !is Frame.Text) continue
                val msg = Json.decodeFromString<WsClientMessage>(frame.readText())
                val result = when (msg.type) {
                    "ACTION" -> service.performAction(roomId, userId, msg.payload!!.toAction())
                    "START"  -> service.startGame(roomId, msg.payload!!.smallBlind, msg.payload.bigBlind)
                    "PING"   -> null.also { send(Frame.Text("""{"type":"PONG"}""")) }
                    else     -> null
                }
                result?.let { sessionManager.broadcast(roomId, WsMessage.StateUpdate(it)) }
            }
        } finally {
            sessionManager.remove(roomId, this)
        }
    }
}
```
