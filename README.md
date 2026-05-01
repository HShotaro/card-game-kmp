# card-game-kmp

Kotlin Multiplatform + Ktor によるカードゲームプラットフォーム。  
Texas Hold'em ポーカーを初期ゲームとして、将来的に他のカードゲームへ拡張可能な設計。

## 技術スタック

| レイヤー | 技術 |
|---|---|
| バックエンド | Ktor 3.x + Exposed ORM + PostgreSQL |
| 共有ロジック | Kotlin Multiplatform |
| Android | Compose Multiplatform |
| iOS | SwiftUI + KMP Framework (Shared.xcframework) |
| Web | Compose Multiplatform for Web (Kotlin/Wasm) |
| リアルタイム通信 | WebSocket (Ktor) |
| DI | Koin |
| 認証 | JWT |

## ディレクトリ構成

```
card-game-kmp/
├── server/              # Ktor バックエンド
├── shared/
│   ├── core/            # 定数・BuildKonfig
│   ├── domain/          # カードゲームロジック（サーバーと共有）
│   ├── network/         # Ktor クライアント・WebSocket
│   ├── data/            # リポジトリ実装
│   └── ui-model/        # ViewModel (StateFlow)
├── composeApp/          # Android + Web UI
├── iosApp/              # iOS (SwiftUI)
└── docs/
    ├── requirement/     # サービス全体仕様・API・テストケース
    ├── server/          # サーバー実装アーキテクチャ
    └── kmp/             # KMP クライアント実装アーキテクチャ
```

## セットアップ

### 必要環境

- JDK 17+
- Android Studio (Android / Web 開発)
- Xcode 15+ (iOS 開発)
- PostgreSQL
- Redis (オプション：キャッシュ用)

### 環境変数

`local.properties` を作成して設定:

```properties
BASE_URL=http://localhost:8080
WS_URL=ws://localhost:8080
```

サーバー側は環境変数または `server/src/main/resources/application.conf` で設定:

```
DATABASE_URL=jdbc:postgresql://localhost:5432/cardgame_db
JWT_SECRET=your-secret-key
PORT=8080
```

### ビルド・実行

```bash
# サーバー起動
make server

# Android ビルド
make android

# Web 開発サーバー
make web

# iOS フレームワークビルド → Xcode で open iosApp/
make ios-framework && make open

# テスト
make test
```

## ドキュメント

- [サービス仕様・API・テストケース](docs/requirement/)
- [サーバーアーキテクチャ](docs/server/architecture.md)
- [KMP クライアントアーキテクチャ](docs/kmp/architecture.md)
