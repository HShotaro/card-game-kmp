# API 仕様

## REST API

ベース URL: `http://localhost:8080`

### 認証

| メソッド | パス | 説明 | 認証 |
|---|---|---|---|
| POST | `/auth/register` | ユーザー登録 | 不要 |
| POST | `/auth/login` | ログイン・JWT取得 | 不要 |

**POST /auth/register**
```json
// Request
{ "username": "alice", "password": "secret" }

// Response 201
{ "id": "uuid", "username": "alice", "token": "jwt-token" }
```

**POST /auth/login**
```json
// Request
{ "username": "alice", "password": "secret" }

// Response 200
{ "token": "jwt-token" }
```

---

### ルーム

| メソッド | パス | 説明 | 認証 |
|---|---|---|---|
| GET | `/rooms` | ルーム一覧取得 | 必要 |
| POST | `/rooms` | ルーム作成 | 必要 |
| DELETE | `/rooms/{id}` | ルーム削除（作成者のみ） | 必要 |
| POST | `/rooms/{id}/join` | ルームに参加 | 必要 |

**GET /rooms**
```json
// Response 200
[
  {
    "id": "uuid",
    "name": "Alice's Table",
    "createdBy": "alice",
    "playerCount": 2,
    "status": "WAITING"
  }
]
```

**POST /rooms**
```json
// Request
{ "name": "My Room" }

// Response 201
{ "id": "uuid", "name": "My Room", "createdBy": "alice" }
```

---

### ゲーム

| メソッド | パス | 説明 | 認証 |
|---|---|---|---|
| GET | `/rooms/{id}/game/state` | ゲーム状態取得 | 必要 |
| POST | `/rooms/{id}/game/start` | ゲーム開始（プリフロップ） | 必要 |
| POST | `/rooms/{id}/game/restart` | 再戦 | 必要 |
| WS | `/rooms/{id}/game/ws` | WebSocket 接続 | JWT クエリパラメータ |

---

## WebSocket プロトコル

接続: `ws://localhost:8080/rooms/{id}/game/ws?token=<jwt>`

### クライアント → サーバー

**JOIN（入室）**
```json
{ "type": "JOIN" }
```

**ACTION（ゲームアクション）**
```json
{
  "type": "ACTION",
  "payload": {
    "action": "BET",
    "amount": 100
  }
}
```

**START（ゲーム開始）**
```json
{
  "type": "START",
  "payload": {
    "smallBlind": 5,
    "bigBlind": 10
  }
}
```

**PING**
```json
{ "type": "PING" }
```

---

### サーバー → クライアント

**STATE_UPDATE（ゲーム状態更新）**
```json
{
  "type": "STATE_UPDATE",
  "payload": {
    "gameId": "uuid",
    "roomId": "uuid",
    "phase": "PREFLOP",
    "communityCards": [],
    "pot": 15,
    "currentBet": 10,
    "currentTurnUserId": "alice",
    "smallBlind": 5,
    "bigBlind": 10,
    "players": [
      {
        "userId": "alice",
        "holeCards": [{"suit": "SPADE", "rank": "ACE"}, {"suit": "HEART", "rank": "KING"}],
        "isActive": true,
        "chips": 990,
        "roundBet": 0,
        "position": "BTN"
      },
      {
        "userId": "bob",
        "holeCards": [],
        "isActive": true,
        "chips": 990,
        "roundBet": 10,
        "position": "BB"
      }
    ]
  }
}
```

> **注意:** `holeCards` は自分のカードのみ返す。相手のカードは空配列。ショーダウン時のみ全員のカードを返す。

**GAME_END（ゲーム終了）**
```json
{
  "type": "GAME_END",
  "payload": {
    "winnerId": "alice",
    "handRank": "ワンペア",
    "bestCards": [...]
  }
}
```

**PLAYER_JOINED / PLAYER_LEFT**
```json
{ "type": "PLAYER_JOINED", "payload": { "userId": "charlie" } }
{ "type": "PLAYER_LEFT",   "payload": { "userId": "charlie" } }
```

**ERROR**
```json
{ "type": "ERROR", "payload": { "code": "NOT_YOUR_TURN", "message": "It's not your turn" } }
```

**PONG**
```json
{ "type": "PONG" }
```

---

## エラーコード

| コード | HTTP / WS | 説明 |
|---|---|---|
| `UNAUTHORIZED` | 401 | JWT なし・無効 |
| `NOT_FOUND` | 404 | ルーム・ゲーム不存在 |
| `NOT_YOUR_TURN` | WS ERROR | 自分のターンでない |
| `INVALID_ACTION` | WS ERROR | 無効なアクション（CHECK不可など） |
| `GAME_NOT_STARTED` | WS ERROR | ゲーム未開始 |
| `ROOM_FULL` | 400 | ルーム満員（10人上限） |
| `FORBIDDEN` | 403 | 権限なし（削除など） |

---

## DTO インターフェース（共有ドメイン）

`:shared:domain` に定義し、サーバー・クライアント双方で使用する。

```kotlin
// docs/requirement/api_spec.md 参照 → 実装は shared/domain/src/commonMain/

@Serializable
data class GameState(
    val gameId: String,
    val roomId: String,
    val phase: GamePhase,
    val communityCards: List<Card>,
    val pot: Int,
    val currentBet: Int,
    val currentTurnUserId: String?,
    val smallBlind: Int,
    val bigBlind: Int,
    val players: List<PlayerState>,
)

@Serializable
sealed class WsMessage {
    @Serializable @SerialName("STATE_UPDATE") data class StateUpdate(val payload: GameState) : WsMessage()
    @Serializable @SerialName("GAME_END")     data class GameEnd(val payload: GameResult) : WsMessage()
    @Serializable @SerialName("ERROR")        data class Error(val payload: WsError) : WsMessage()
    @Serializable @SerialName("PONG")         object Pong : WsMessage()
    @Serializable @SerialName("PLAYER_JOINED") data class PlayerJoined(val payload: PlayerInfo) : WsMessage()
    @Serializable @SerialName("PLAYER_LEFT")   data class PlayerLeft(val payload: PlayerInfo) : WsMessage()
}
```
