# 共通エラーレスポンス

全 API エンドポイントで共通のエラーレスポンス形式。

## レスポンス形式

```json
{ "error": "エラーコード", "message": "説明" }
```

## エラーコード一覧

| コード | HTTP | 説明 |
|---|---|---|
| `UNAUTHORIZED` | 401 | JWT なし・無効 |
| `FORBIDDEN` | 403 | 権限なし |
| `NOT_FOUND` | 404 | リソース不存在 |
| `CONFLICT` | 409 | 重複（username 等）|
| `BAD_REQUEST` | 400 | 入力値エラー |
