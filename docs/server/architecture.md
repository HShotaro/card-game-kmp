# サーバー全体アーキテクチャ

## 関連ドキュメント

- [Docker 設計方針](docker.md) — ローカル開発環境の構成・起動手順

## 技術スタック

| 技術 | バージョン | 用途 |
|---|---|---|
| Ktor | 3.x | HTTP サーバー・WebSocket |
| Exposed | 0.57.x | ORM（SQL DSL + DAO） |
| PostgreSQL | 14+ | データベース |
| Koin | 4.x | 依存性注入 |

## ディレクトリ構成

```
server/src/main/kotlin/com/cardgame/
├── Application.kt          # エントリーポイント・全プラグイン登録
├── auth/                   # 認証モジュール
├── room/                   # ルーム管理モジュール
├── game/                   # ゲームモジュール（WebSocket 含む）
├── database/               # DB 初期化・共通設定
└── util/                   # JwtUtil など共通ユーティリティ
```

## Ktor プラグイン設定

```kotlin
fun Application.module() {
    configureKoin()
    configureSecurity()
    configureSerialization()
    configureCors()
    configureWebSockets()
    configureStatusPages()
    configureRouting()
}
```

## Koin モジュール構成

```kotlin
fun Application.configureKoin() {
    install(KoinPlugin) {
        modules(databaseModule, authModule, roomModule, gameModule)
    }
}
```

各モジュールの詳細は各ディレクトリのドキュメントを参照。

## CORS 設定

```kotlin
fun Application.configureCors() {
    install(CORS) {
        allowHost("localhost:3000")
        allowHost("cardgame.example.com", schemes = listOf("https"))
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Delete)
    }
}
```

## StatusPages（エラーハンドリング）

```kotlin
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<AuthenticationException> { call, _ ->
            call.respond(HttpStatusCode.Unauthorized, ErrorResponse("UNAUTHORIZED"))
        }
        exception<NotFoundException> { call, e ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse("NOT_FOUND", e.message))
        }
        exception<ForbiddenException> { call, e ->
            call.respond(HttpStatusCode.Forbidden, ErrorResponse("FORBIDDEN", e.message))
        }
        exception<BadRequestException> { call, e ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("BAD_REQUEST", e.message))
        }
    }
}
```
