# プラットフォーム API 仕様

認証・ルーム管理など、カードゲームの種類に依存しないプラットフォーム共通の API 定義。

## 認証

### POST /auth/register

ユーザー新規登録。

```
Request  { "username": "alice", "password": "secret" }
Response 201 { "id": "uuid", "username": "alice", "token": "jwt" }
```

**バリデーション:**
- `username`: 1〜20文字、重複不可
- `password`: 6文字以上

**エラー:**
- `409 Conflict` — username 重複

---

### POST /auth/login

ログイン・JWT 取得。

```
Request  { "username": "alice", "password": "secret" }
Response 200 { "token": "jwt" }
```

**エラー:**
- `401 Unauthorized` — 認証失敗

---

## ルーム管理

全エンドポイントは `Authorization: Bearer <jwt>` が必要。

### GET /rooms

参加可能なルーム一覧取得。

```
Response 200
[
  {
    "id": "uuid",
    "name": "Alice's Table",
    "createdBy": "alice",
    "playerCount": 2,
    "maxPlayers": 10,
    "status": "WAITING"
  }
]
```

---

### POST /rooms

ルーム作成。

```
Request  { "name": "My Room" }
Response 201 { "id": "uuid", "name": "My Room", "createdBy": "alice" }
```

**エラー:**
- `400 Bad Request` — name が空

---

### DELETE /rooms/{id}

ルーム削除（作成者のみ）。

```
Response 204
```

**エラー:**
- `403 Forbidden` — 作成者以外
- `404 Not Found`  — ルーム不存在

---

### POST /rooms/{id}/join

ルームに参加（ゲームへの参加登録）。

```
Response 201
```

**エラー:**
- `404 Not Found` — ルーム不存在
- `400 Bad Request` — ルーム満員（10人上限）

---

## 共通エラーレスポンス

```json
{ "error": "エラーコード", "message": "説明" }
```

| コード | HTTP | 説明 |
|---|---|---|
| `UNAUTHORIZED` | 401 | JWT なし・無効 |
| `FORBIDDEN` | 403 | 権限なし |
| `NOT_FOUND` | 404 | リソース不存在 |
| `CONFLICT` | 409 | 重複（username 等）|
| `BAD_REQUEST` | 400 | 入力値エラー |
