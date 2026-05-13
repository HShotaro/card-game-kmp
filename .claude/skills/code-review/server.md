# Server コードレビュー観点

## アーキテクチャ

- [ ] ビジネスロジックがルートハンドラ（`Route.xxxRoutes`）に直接書かれていないか
  → ロジックは `Service` 層に、ルートは呼び出しのみにする
- [ ] `PokerGameService` が `docs/requirement/games/texas_holdem/interfaces.md` の interface を実装しているか
- [ ] `AuthService`, `RoomService` が `docs/requirement/platform/interfaces.md` の interface を実装しているか
- [ ] 新しいサービス・リポジトリが Koin モジュールに登録されているか

## Ktor ルート

- [ ] 全エンドポイントに `authenticate("auth-jwt")` が付与されているか（認証不要エンドポイントを除く）
- [ ] `call.principal<JWTPrincipal>()!!.subject` で userId を取得しているか（`!!` は JWT 認証済みが保証されるため許容）
- [ ] `call.respond()` のステータスコードが `docs/requirement/*/api_spec.md` と一致しているか
- [ ] PathVariable の null チェックが適切か（`?: return@route` など）

## エラーハンドリング

- [ ] ビジネス例外（`NotFoundException`, `ForbiddenException` など）が StatusPages で処理されているか
- [ ] try-catch で例外を握りつぶしていないか
- [ ] エラーレスポンスの形式が `{ "error": "CODE", "message": "説明" }` で統一されているか

## Exposed ORM

- [ ] DB 操作が `transaction {}` または `newSuspendedTransaction {}` ブロック内にあるか
- [ ] N+1 クエリが発生していないか（`find` 後にループで再 `find` していないか）
- [ ] 削除時に外部キー制約の順序（子→親）が考慮されているか

## WebSocket

- [ ] `WsSessionManager` のセッション追加・削除が `try-finally` で確実に行われているか
- [ ] `ConcurrentHashMap` / `CopyOnWriteArraySet` などスレッドセーフなコレクションを使用しているか
- [ ] ブロードキャスト対象（全員 or 送信者除く）が `docs/requirement/games/texas_holdem/api_spec.md` の仕様通りか
- [ ] クライアントの `holeCards` が `requestUserId` 以外に漏れていないか

## Docker / インフラ

Docker 関連ファイル（`Dockerfile`, `docker-compose.yml`, `.env.example`, `settings.docker.gradle.kts`）を変更した場合に確認する。

- [ ] `.env` が `.gitignore` に追加されており、シークレットがコミットされていないか
- [ ] `.env.example` に全環境変数が定義されているか（`DatabaseConfig.kt` / `JwtUtil.kt` / `Routing.kt` で参照する変数と一致しているか）
- [ ] `docker-compose.yml` の `server` サービスが `db` の healthcheck 通過後に起動する設定になっているか（`depends_on.condition: service_healthy`）
- [ ] `settings.docker.gradle.kts` に `:composeApp` / `:webApp` が含まれていないか（Docker ビルドコンテキスト外のモジュールを除外しているか）
- [ ] 新しい環境変数を追加した場合、`docs/server/docker.md` の環境変数テーブルも更新されているか

## セキュリティ

- [ ] SQL インジェクション: Exposed の DSL を使用し、生 SQL 文字列連結をしていないか
- [ ] JWT 検証: WebSocket エンドポイントでもトークン検証をしているか
- [ ] パスワード: `BCrypt.hashpw()` でハッシュ化されているか（平文保存していないか）
- [ ] 入力値: サービス層でバリデーションを実施しているか（ルート層だけに頼らない）
