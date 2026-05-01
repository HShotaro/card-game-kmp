# サーバー実装アーキテクチャ

## 技術スタック

| 技術 | バージョン | 用途 |
|---|---|---|
| Ktor | 3.x | HTTPサーバー・WebSocket |
| Exposed | 0.57.x | ORM（SQL DSL + DAO） |
| PostgreSQL | 14+ | データベース |
| Koin | 4.x | 依存性注入 |
| JWT (nimbus-jose) | Ktor内蔵 | 認証 |

## ディレクトリ構成

```
server/src/main/kotlin/com/cardgame/
├── Application.kt               # エントリーポイント・プラグイン設定
├── config/
│   ├── Database.kt              # Exposed 初期化・接続プール
│   ├── Security.kt              # JWT 設定
│   ├── Cors.kt                  # CORS 設定
│   ├── Serialization.kt         # ContentNegotiation
│   ├── WebSockets.kt            # WebSocket 設定
│   └── Koin.kt                  # Koin モジュール登録
├── route/
│   ├── AuthRoute.kt             # POST /auth/register, /auth/login
│   ├── RoomRoute.kt             # GET/POST/DELETE /rooms
│   └── GameRoute.kt             # GET /game/state, POST /game/start, WS /game/ws
├── service/
│   ├── AuthService.kt
│   ├── RoomService.kt
│   └── PokerGameService.kt      # ゲームロジック（:shared:domain を利用）
├── repository/
│   ├── UserRepository.kt
│   ├── RoomRepository.kt
│   ├── GameRepository.kt
│   └── PlayerRepository.kt
├── domain/                      # サーバー固有のデータクラス（DB Entity）
│   └── Tables.kt                # Exposed テーブル定義
├── ws/
│   ├── WsSessionManager.kt      # セッション管理・ブロードキャスト
│   └── WsMessageHandler.kt      # メッセージ処理
└── util/
    └── JwtUtil.kt
```

## Koin DI

```kotlin
// config/Koin.kt
val databaseModule = module {
    single { Database.connect(...) }
    single<UserRepository> { UserRepositoryImpl() }
    single<RoomRepository> { RoomRepositoryImpl() }
    single<GameRepository> { GameRepositoryImpl() }
    single<PlayerRepository> { PlayerRepositoryImpl() }
}

val serviceModule = module {
    single { AuthService(get()) }
    single { RoomService(get()) }
    single { PokerGameService(get(), get(), get()) }
    single { WsSessionManager() }
}

fun Application.configureKoin() {
    install(KoinPlugin) {
        modules(databaseModule, serviceModule)
    }
}
```

## Exposed テーブル定義

```kotlin
// domain/Tables.kt
object Users : Table("users") {
    val id       = varchar("id", 36)
    val username = varchar("username", 50).uniqueIndex()
    val password = varchar("password", 255)
    override val primaryKey = PrimaryKey(id)
}

object Rooms : Table("rooms") {
    val id        = varchar("id", 36)
    val name      = varchar("name", 100)
    val createdBy = varchar("created_by", 36)
    val status    = enumerationByName<RoomStatus>("status", 20)
    val createdAt = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}

object Games : Table("games") {
    val id                = varchar("id", 36)
    val roomId            = varchar("room_id", 36).references(Rooms.id)
    val phase             = enumerationByName<GamePhase>("phase", 20)
    val communityCards    = varchar("community_cards", 500).default("")
    val pot               = integer("pot").default(0)
    val currentBet        = integer("current_bet").default(0)
    val currentTurnUserId = varchar("current_turn_user_id", 36).nullable()
    val btnUserId         = varchar("btn_user_id", 36).nullable()
    val smallBlind        = integer("small_blind").default(5)
    val bigBlind          = integer("big_blind").default(10)
    override val primaryKey = PrimaryKey(id)
}

object Players : Table("players") {
    val id        = varchar("id", 36)
    val gameId    = varchar("game_id", 36).references(Games.id)
    val userId    = varchar("user_id", 36)
    val holeCards = varchar("hole_cards", 100).default("")
    val isActive  = bool("is_active").default(true)
    val chips     = integer("chips").default(1000)
    val roundBet  = integer("round_bet").default(0)
    val position  = varchar("position", 10).nullable()
    val createdAt = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}

object PlayerActions : Table("player_actions") {
    val id         = varchar("id", 36)
    val gameId     = varchar("game_id", 36)
    val userId     = varchar("user_id", 36)
    val phase      = enumerationByName<GamePhase>("phase", 20)
    val actionType = enumerationByName<ActionType>("action_type", 10)
    val amount     = integer("amount").default(0)
    val createdAt  = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}
```

## WebSocket 実装

```kotlin
// ws/WsSessionManager.kt
class WsSessionManager {
    private val sessions = ConcurrentHashMap<String, MutableSet<DefaultWebSocketSession>>()

    suspend fun addSession(roomId: String, session: DefaultWebSocketSession) {
        sessions.getOrPut(roomId) { CopyOnWriteArraySet() }.add(session)
    }

    suspend fun broadcast(roomId: String, message: WsMessage) {
        val json = Json.encodeToString(WsMessage.serializer(), message)
        sessions[roomId]?.forEach { it.send(Frame.Text(json)) }
    }

    suspend fun removeSession(roomId: String, session: DefaultWebSocketSession) {
        sessions[roomId]?.remove(session)
    }
}
```

```kotlin
// route/GameRoute.kt
fun Route.gameWebSocket(service: PokerGameService, sessionManager: WsSessionManager) {
    webSocket("/rooms/{id}/game/ws") {
        val roomId = call.parameters["id"] ?: return@webSocket close()
        val userId = call.principal<JWTPrincipal>()?.subject ?: return@webSocket close()

        sessionManager.addSession(roomId, this)
        // 接続時に現在のゲーム状態を送信
        service.getState(roomId, userId)?.let { send(Frame.Text(Json.encodeToString(it))) }

        try {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    val msg = Json.decodeFromString<WsClientMessage>(frame.readText())
                    val result = service.handleMessage(roomId, userId, msg)
                    sessionManager.broadcast(roomId, result)
                }
            }
        } finally {
            sessionManager.removeSession(roomId, this)
        }
    }
}
```

## JWT 認証

```kotlin
// config/Security.kt
fun Application.configureSecurity(jwtSecret: String) {
    install(Authentication) {
        jwt("auth-jwt") {
            verifier(JWT.require(Algorithm.HMAC256(jwtSecret)).build())
            validate { credential ->
                if (credential.payload.subject != null) JWTPrincipal(credential.payload) else null
            }
        }
    }
}
```

## エラーハンドリング

```kotlin
// Application.kt
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<AuthenticationException> { call, _ ->
            call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Unauthorized"))
        }
        exception<NotFoundException> { call, e ->
            call.respond(HttpStatusCode.NotFound, mapOf("error" to e.message))
        }
        exception<BadRequestException> { call, e ->
            call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
        }
    }
}
```

## 環境変数

| 変数名 | 説明 | デフォルト |
|---|---|---|
| `DATABASE_URL` | PostgreSQL 接続URL | `jdbc:postgresql://localhost:5432/cardgame_db` |
| `DATABASE_USER` | DB ユーザー名 | `postgres` |
| `DATABASE_PASSWORD` | DB パスワード | `` |
| `JWT_SECRET` | JWT 署名キー | （必須） |
| `PORT` | サーバーポート | `8080` |
