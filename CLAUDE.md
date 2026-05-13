# CLAUDE.md

## Custom Commands

| コマンド | 用途 |
|---|---|
| `/create-requirement` | 仕様書を `docs/requirement/` に作成（インターフェース・API 仕様・テストケース）|
| `/fix-feature` | 仕様書に基づいて実装（探索→計画→実装→テスト→レビュー→コミット）|

`/fix-feature` のレビューステップは以下の 2 つの Skill を実行します:

| Skill | ファイル | 内容 |
|---|---|---|
| spec-review | `.claude/skills/spec-review/SKILL.md` | 仕様書と実装の整合性チェック（インターフェース・API・ルール・テストケース）|
| code-review | `.claude/skills/code-review/SKILL.md` | 変更ファイルのパスでプラットフォームを判定し、対応する review.md を読み込んでレビュー |

**code-review が読み込む platform 別ファイル:**

| 変更パス | 読み込むファイル |
|---|---|
| `server/` | `.claude/skills/code-review/server.md` |
| `shared/` | `.claude/skills/code-review/shared.md` |
| `iosApp/` | `.claude/skills/code-review/ios.md` |
| `composeApp/src/androidMain/` | `.claude/skills/code-review/android.md` |
| `composeApp/src/wasmJsMain/` | `.claude/skills/code-review/web.md` |

## Build Commands

```bash
make server          # Ktor サーバー起動
make android         # Android ビルド
make web             # Web 開発サーバー (wasmJs)
make web-build       # Web 本番ビルド
make ios-framework   # Shared.xcframework ビルド
make open            # Xcode で iosApp/ を開く
make test            # 全テスト実行
make clean           # ビルドキャッシュ削除
```

## Coding Conventions

**KDoc（Kotlin ドキュメントコメント）をすべての公開 API に必須とする。**

仕様書（`docs/requirement/*/interfaces.md`）と実装コードの両方で以下のフォーマットを使用すること:

```kotlin
/**
 * メソッド・クラスの概要を1行で記述する。
 *
 * 必要に応じて詳細説明を追加する。
 *
 * @param paramName パラメータの説明
 * @return 戻り値の説明
 * @throws ExceptionType どのような場合にスローされるか
 */
```

| 要素 | KDoc 必須 |
|---|---|
| `interface` のメソッド | ✅ 必須（仕様書・実装の両方）|
| `data class` のプロパティ | ✅ 必須（`@property` タグで記述）|
| `enum` の各エントリ | ✅ 必須 |
| `object` / `companion object` の公開関数 | ✅ 必須 |
| `private` メソッド | ⚠️ 非自明なロジックのみ |

`create-requirement` で仕様書を作成する際と `fix-feature` で実装する際は、必ず KDoc を付与すること。

## Module Architecture

```
:composeApp (Android + Web)
:iosApp ← Shared.xcframework
    └── :shared:ui-model
            ├── :shared:domain   ← ゲームロジック（:server と共有）
            ├── :shared:network  ← Ktor クライアント・WsClient
            ├── :shared:data     ← リポジトリ実装
            └── :shared:core     ← BuildKonfig (BASE_URL / WS_URL)

:server (Ktor) ── :shared:domain
```

DI は Koin。ViewModel は `StateFlow<UiState>` で状態管理。iOS Interop は HSMacro（`@KmpObservableViewModel` / `@KmpForwardAll`）。

## Documentation

ドキュメントの方針:
- `docs/requirement/` — **「この機能は何ができるか」** の仕様（API spec / rules / インターフェースリンク＋checklists / テスト観点）
- `docs/server/` / `docs/kmp/` — **実装設計方針**（`/fix-feature` の計画フェーズで参照）

**Requirement**

| ドキュメント | 内容 |
|---|---|
| [docs/requirement/login/rules.md](docs/requirement/login/rules.md) | 認証ビジネスルール（バリデーション・ロール・JWT） |
| [docs/requirement/login/interfaces.md](docs/requirement/login/interfaces.md) | 認証インターフェースリンク・画面仕様・レビューチェックリスト |
| [docs/requirement/rooms/rules.md](docs/requirement/rooms/rules.md) | ルーム管理ビジネスルール（最大人数・削除権限・冪等性） |
| [docs/requirement/rooms/interfaces.md](docs/requirement/rooms/interfaces.md) | ルームインターフェースリンク・画面仕様・レビューチェックリスト |
| [docs/requirement/games/texas_holdem/rules.md](docs/requirement/games/texas_holdem/rules.md) | Texas Hold'em ルール・手役・チップ管理 |
| [docs/requirement/games/texas_holdem/interfaces.md](docs/requirement/games/texas_holdem/interfaces.md) | ゲームインターフェースリンク・画面仕様・レビューチェックリスト |

**Server（実装設計方針）**

| ドキュメント | 内容 |
|---|---|
| [docs/server/architecture.md](docs/server/architecture.md) | 全体設計・Ktor プラグイン・エラーハンドリング方針 |
| [docs/server/auth/auth.md](docs/server/auth/auth.md) | 認証モジュール設計方針 |
| [docs/server/room/room.md](docs/server/room/room.md) | ルーム管理モジュール設計方針 |
| [docs/server/game/game.md](docs/server/game/game.md) | ゲームサービス・WebSocket 設計方針 |
| [docs/server/database/schema.md](docs/server/database/schema.md) | Exposed テーブル定義・ER 図 |
| [docs/server/docker.md](docs/server/docker.md) | Docker 設計方針（Dockerfile・docker-compose・環境変数） |

**KMP（実装設計方針）**

| ドキュメント | 内容 |
|---|---|
| [docs/kmp/shared/architecture.md](docs/kmp/shared/architecture.md) | shared モジュール構成・WsClient・DI 設計方針 |
| [docs/kmp/android/architecture.md](docs/kmp/android/architecture.md) | Android アーキテクチャ設計方針 |
| [docs/kmp/ios/architecture.md](docs/kmp/ios/architecture.md) | iOS アーキテクチャ・HSMacro 設計方針 |
| [docs/kmp/web/architecture.md](docs/kmp/web/architecture.md) | Web アーキテクチャ・SEO 設計方針 |
