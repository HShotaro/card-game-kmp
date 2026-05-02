# 認証 API 仕様

共通エラーレスポンスは [`docs/requirement/errors.md`](../errors.md) を参照。

## POST /auth/register

ユーザー新規登録。認証不要。

```json
Request
{ "username": "alice", "password": "secret" }

Response 201
{ "id": "uuid", "username": "alice", "token": "jwt" }
```

**バリデーション:**
- `username`: 1〜20文字、重複不可
- `password`: 6文字以上

**エラー:**
- `400 Bad Request` — バリデーション違反
- `409 Conflict` — username 重複

---

## POST /auth/login

ログイン・JWT 取得。認証不要。

```json
Request
{ "username": "alice", "password": "secret" }

Response 200
{ "token": "jwt" }
```

**エラー:**
- `401 Unauthorized` — 認証失敗（username 不存在 / パスワード不一致）
