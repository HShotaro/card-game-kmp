# Texas Hold'em API 仕様

ゲーム進行に関する REST API と WebSocket プロトコルの定義。

## REST API

全エンドポイントは `Authorization: Bearer <jwt>` が必要。

### GET /rooms/{id}/game/state

現在のゲーム状態取得。

```json
Response 200
{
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
      "holeCards": [
        { "suit": "SPADE", "rank": "ACE" },
        { "suit": "HEART", "rank": "KING" }
      ],
      "isActive": true,
      "chips": 990,
      "roundBet": 0,
      "position": "BTN"
    }
  ]
}
```

> **注意:** `holeCards` は自分のカードのみ返す。相手のカードは空配列。ショーダウン時のみ全員のカードを返す。

---

### POST /rooms/{id}/game/start

ゲーム開始（プリフロップ）。WAITING フェーズ時のみ有効。

```json
Request  { "smallBlind": 5, "bigBlind": 10 }
Response 200 { /* GameState */ }
```

---

### POST /rooms/{id}/game/restart

再戦。FINISHED フェーズ時のみ有効。BTN をローテーションしてWAITING に戻る。

```json
Response 200
```

---

## WebSocket プロトコル

接続: `ws://localhost:8080/rooms/{id}/game/ws?token=<jwt>`

### クライアント → サーバー

**JOIN**（入室・現在状態を要求）
```json
{ "type": "JOIN" }
```

**ACTION**（ゲームアクション）
```json
{
  "type": "ACTION",
  "payload": { "action": "BET", "amount": 100 }
}
```

**START**（ゲーム開始）
```json
{
  "type": "START",
  "payload": { "smallBlind": 5, "bigBlind": 10 }
}
```

**PING**
```json
{ "type": "PING" }
```

---

### サーバー → クライアント

**STATE_UPDATE**（ゲーム状態更新・全クライアントへブロードキャスト）
```json
{
  "type": "STATE_UPDATE",
  "payload": { /* GameState（上記と同形式）*/ }
}
```

**GAME_END**（ゲーム終了）
```json
{
  "type": "GAME_END",
  "payload": {
    "winnerId": "alice",
    "handRank": "ワンペア",
    "bestCards": [
      { "suit": "SPADE", "rank": "ACE" }
    ]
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
{
  "type": "ERROR",
  "payload": { "code": "NOT_YOUR_TURN", "message": "It's not your turn" }
}
```

**PONG**
```json
{ "type": "PONG" }
```

---

## WebSocket エラーコード

| コード | 説明 |
|---|---|
| `NOT_YOUR_TURN` | 自分のターンでない |
| `INVALID_ACTION` | 無効なアクション（CHECK 不可など）|
| `GAME_NOT_STARTED` | ゲーム未開始 |
| `GAME_ALREADY_STARTED` | ゲーム進行中（再開始不可）|
| `INSUFFICIENT_CHIPS` | チップ不足 |
