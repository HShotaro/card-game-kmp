# OpenAPI / Swagger 設計方針

## 概要

Ktor の `ktor-server-swagger` プラグインを使用して REST API の仕様書（Swagger UI）を自動生成する。
開発者がブラウザから `/swagger` にアクセスすることで、全エンドポイントの仕様を確認・試行できる。

## アクセス URL

| URL | 内容 |
|---|---|
| `GET /swagger` | Swagger UI（ブラウザで操作可能な仕様書） |
| `GET /openapi` | OpenAPI JSON（機械可読形式） |

## 対象エンドポイント

| エンドポイント | 認証 | 概要 |
|---|---|---|
| `POST /auth/register` | 不要 | ユーザー登録 |
| `POST /auth/login` | 不要 | ログイン・JWT 取得 |
| `GET /rooms` | Bearer | ルーム一覧取得 |
| `POST /rooms` | Bearer | ルーム作成 |
| `DELETE /rooms/{id}` | Bearer | ルーム削除 |
| `POST /rooms/{id}/join` | Bearer | ルーム参加 |
| `GET /rooms/{id}/game/state` | Bearer | ゲーム状態取得 |

WebSocket（`WS /rooms/{id}/game/ws`）は OpenAPI 仕様外のため UI に表示しない。KDoc で補足する。

## 認証

- `POST /auth/login` でトークンを取得し、Swagger UI の「Authorize」ボタンに貼り付けると認証付きエンドポイントを試行できる
- Bearer トークンが必要なエンドポイントには `BearerAuth` セキュリティスキームを付与する

## CORS

Swagger UI は同一サーバー（ポート 8080）で提供されるため、同一オリジンとなり CORS の追加設定は不要。
外部クライアントからのアクセスが必要な場合は `Cors.kt` の `allowHost` に追加する。

```kotlin
// Cors.kt — 開発中のフロントエンドから叩く場合の例
allowHost("localhost:5173")  // Vite 開発サーバー等
```

## 本番環境での扱い

Swagger UI は開発・デバッグ用途のため、本番デプロイ時は環境変数で無効化することを推奨する。

```kotlin
// 環境変数 ENABLE_SWAGGER=true のときのみ有効化
if (System.getenv("ENABLE_SWAGGER") == "true") {
    swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")
}
```
