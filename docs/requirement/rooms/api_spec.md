# ルーム管理 API 仕様

全エンドポイントは `Authorization: Bearer <jwt>` が必要。
共通エラーレスポンスは [`docs/requirement/errors.md`](../errors.md) を参照。

---

## GET /rooms

参加可能なルーム一覧取得。

```json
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

**エラー:**
- `401 Unauthorized` — JWT なし・無効

---

## POST /rooms

ルーム作成。

```json
Request
{ "name": "My Room" }

Response 201
{ "id": "uuid", "name": "My Room", "createdBy": "alice", "playerCount": 0, "maxPlayers": 10, "status": "WAITING" }
```

**エラー:**
- `400 Bad Request` — name が空
- `401 Unauthorized` — JWT なし・無効

---

## DELETE /rooms/{id}

ルーム削除（作成者のみ）。

```
Response 204
```

**エラー:**
- `401 Unauthorized` — JWT なし・無効
- `403 Forbidden` — 作成者以外
- `404 Not Found` — ルーム不存在

---

## POST /rooms/{id}/join

ルームに参加（ゲームへの参加登録）。既に参加済みの場合は冪等（200）。

```
Response 201
```

**エラー:**
- `400 Bad Request` — ルーム満員（10人上限）
- `401 Unauthorized` — JWT なし・無効
- `404 Not Found` — ルーム不存在
