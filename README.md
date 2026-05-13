# card-game-kmp

Kotlin Multiplatform + Ktor によるカードゲームプラットフォーム。  
Texas Hold'em ポーカーを初期ゲームとして、将来的に他のカードゲームへ拡張可能な設計。

## 技術スタック

| レイヤー | 技術 |
|---|---|
| バックエンド | Ktor 3.0.3 + Exposed 0.57.0 + PostgreSQL |
| 共有ロジック | Kotlin Multiplatform 2.1.0 |
| Android | Compose Multiplatform 1.7.3 (AGP 9.0.1 / compileSdk 36 / minSdk 28) |
| iOS | SwiftUI + KMP Framework (Shared.xcframework) |
| Web | Kotlin/JS (kotlinx-html) |
| リアルタイム通信 | WebSocket (Ktor) |
| DI | Koin 4.0.0 |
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
│   ├── ui-model/        # ViewModel (StateFlow)
│   └── testing/         # テスト用共通ユーティリティ
├── composeApp/          # Android UI (Compose Multiplatform)
├── webApp/              # Web UI (Kotlin/JS + kotlinx-html)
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
- Docker Desktop（推奨：サーバー + DB をコンテナで起動）
- PostgreSQL 14+（Docker を使わない場合）
- Redis（Docker を使わない場合）

### Docker を使った起動（推奨）

```bash
# 1. 環境変数ファイルを作成
cp .env.example .env

# 2. サーバー + DB + Redis をまとめて起動
make docker-up

# 3. ログ確認
make docker-logs

# 4. 停止
make docker-down

# 5. データも含めてリセット
docker compose down -v
```

### ローカル起動（Docker を使わない場合）

`local.properties` を作成して設定:

```properties
BASE_URL=http://localhost:8080
WS_URL=ws://localhost:8080
```

サーバー側の環境変数を設定:

```
DATABASE_URL=jdbc:postgresql://localhost:5432/cardgame_db
DATABASE_USER=postgres
DATABASE_PASSWORD=your-password
JWT_SECRET=your-secret-key
ENABLE_SWAGGER=true
```

### ビルド・実行

```bash
# サーバー起動
make server

# Android ビルド
make android

# Web 開発サーバー (Kotlin/JS)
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
