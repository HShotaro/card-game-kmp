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
| [docs/requirement/card_games.md](docs/requirement/card_games.md) | ゲームルール・手役・チップ管理 |
| [docs/requirement/api_spec.md](docs/requirement/api_spec.md) | REST API・WebSocket プロトコル・DTO 定義 |
| [docs/requirement/test_cases.md](docs/requirement/test_cases.md) | テストケース一覧 |
| [docs/server/architecture.md](docs/server/architecture.md) | Ktor・Exposed・Koin・JWT・WebSocket 実装 |
| [docs/kmp/shared/architecture.md](docs/kmp/shared/architecture.md) | shared モジュール構成・WsClient・DI |
| [docs/kmp/android/architecture.md](docs/kmp/android/architecture.md) | Android アーキテクチャ・ナビゲーション |
| [docs/kmp/android/feature/](docs/kmp/android/feature/) | Android 画面仕様（login / room_list / game） |
| [docs/kmp/ios/architecture.md](docs/kmp/ios/architecture.md) | iOS アーキテクチャ・HSMacro・SwiftUI |
| [docs/kmp/ios/feature/](docs/kmp/ios/feature/) | iOS 画面仕様（login / room_list / game） |
| [docs/kmp/web/architecture.md](docs/kmp/web/architecture.md) | Web アーキテクチャ・SEO 対策 |
| [docs/kmp/web/feature/](docs/kmp/web/feature/) | Web 画面仕様（login / room_list / game） |
