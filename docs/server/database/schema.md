# データベーススキーマ

## 技術: Exposed ORM

Exposed の SQL DSL + DAO を使用。マイグレーションは Exposed の `SchemaUtils.createMissingTablesAndColumns` で管理（開発時）。

## テーブル定義

```kotlin
// database/Tables.kt

object Users : Table("users") {
    val id       = varchar("id", 36)
    val username = varchar("username", 50).uniqueIndex()
    val password = varchar("password", 255)
    override val primaryKey = PrimaryKey(id)
}

object Rooms : Table("rooms") {
    val id          = varchar("id", 36)
    val name        = varchar("name", 100)
    val createdBy   = varchar("created_by", 36).references(Users.id)
    val playerCount = integer("player_count").default(0)
    val status      = enumerationByName<RoomStatus>("status", 20)
    val createdAt   = datetime("created_at")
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
    val userId    = varchar("user_id", 36).references(Users.id)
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

## DB 初期化

```kotlin
// database/Database.kt
fun Application.configureDatabase() {
    val url  = System.getenv("DATABASE_URL")  ?: "jdbc:postgresql://localhost:5432/cardgame_db"
    val user = System.getenv("DATABASE_USER") ?: "postgres"
    val pass = System.getenv("DATABASE_PASSWORD") ?: ""

    Database.connect(url, driver = "org.postgresql.Driver", user = user, password = pass)

    transaction {
        SchemaUtils.createMissingTablesAndColumns(
            Users, Rooms, Games, Players, PlayerActions
        )
    }
}
```

## ER 図

```
users
  ├── rooms (created_by → users.id)
  │     └── games (room_id → rooms.id)
  │           ├── players (game_id → games.id, user_id → users.id)
  │           └── player_actions (game_id → games.id)
  └── players (user_id → users.id)
```

## 環境変数

| 変数名 | 説明 | デフォルト |
|---|---|---|
| `DATABASE_URL` | PostgreSQL 接続 URL | `jdbc:postgresql://localhost:5432/cardgame_db` |
| `DATABASE_USER` | DB ユーザー名 | `postgres` |
| `DATABASE_PASSWORD` | DB パスワード | `` |
| `JWT_SECRET` | JWT 署名キー | （必須） |
| `PORT` | サーバーポート | `8080` |
