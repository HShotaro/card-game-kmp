# CLAUDE.md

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

| ドキュメント | 内容 |
|---|---|
| [docs/requirement/card_games.md](docs/requirement/card_games.md) | ゲームルール・フロー・手役・チップ管理 |
| [docs/requirement/api_spec.md](docs/requirement/api_spec.md) | REST API・WebSocket プロトコル・DTO 定義 |
| [docs/requirement/test_cases.md](docs/requirement/test_cases.md) | テストケース一覧 |
| [docs/server/architecture.md](docs/server/architecture.md) | Ktor サーバー実装・Exposed・Koin・JWT |
| [docs/kmp/architecture.md](docs/kmp/architecture.md) | KMP モジュール構成・ViewModel・iOS Interop・SEO |
