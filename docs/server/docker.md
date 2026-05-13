# Docker 設計方針

## 概要

`docker-compose up` 一発でサーバー + PostgreSQL + Redis のローカル開発環境を起動できる構成。

## 構成ファイル

| ファイル | 役割 |
|---|---|
| `Dockerfile` | Ktor サーバーのマルチステージビルド |
| `docker-compose.yml` | サーバー・PostgreSQL・Redis の一括起動定義 |
| `.env.example` | 必要な環境変数のテンプレート（`.env` にコピーして使用） |

## サービス構成

| サービス名 | イメージ | ポート | 役割 |
|---|---|---|---|
| `server` | `./Dockerfile` でビルド | `8080:8080` | Ktor バックエンド |
| `db` | `postgres:14-alpine` | `5432:5432` | PostgreSQL |
| `redis` | `redis:7-alpine` | `6379:6379` | キャッシュ |

## settings.docker.gradle.kts

ルートの `settings.gradle.kts` は `:composeApp` / `:webApp` など全モジュールを `include` しているため、Docker ビルド内でそのまま使用するとディレクトリが存在せずエラーになる。

そのため、サーバービルド専用の `settings.docker.gradle.kts` を用意し、Dockerfile 内で `settings.gradle.kts` に上書きしてからビルドする。

```dockerfile
RUN cp settings.docker.gradle.kts settings.gradle.kts && \
    ./gradlew :server:buildFatJar --no-daemon
```

`settings.docker.gradle.kts` に含めるモジュール:

| モジュール | 理由 |
|---|---|
| `:server` | ビルド対象 |
| `:shared` / `:shared:*` | `:server` が依存するサブモジュール |

`:composeApp` / `:webApp` は除外する（Docker ビルドコンテキストにソースをコピーしない）。

> **注意**: `--settings-file` フラグは Gradle の `pluginManagement` 解決に反映されないため、ファイルの上書きで対応している。

## Dockerfile 設計方針

マルチステージビルドで本番イメージサイズを最小化する。

| ステージ | ベースイメージ | 処理 |
|---|---|---|
| `builder` | `gradle:9-jdk21` | `./gradlew :server:buildFatJar` で fat JAR を生成 |
| `runtime` | `eclipse-temurin:21-jre-alpine` | fat JAR のみコピーして実行 |

- fat JAR のビルドには Ktor Gradle Plugin の `buildFatJar` タスクを使用する
- `EXPOSE 8080` を宣言し、`application.conf` の `PORT` 環境変数でポート変更可能にする

## docker-compose 設計方針

- `server` サービスは `db` の **healthcheck** が通過してから起動する（`depends_on.condition: service_healthy`）
- 環境変数は `.env` ファイルから読み込む（`env_file: .env`）
- PostgreSQL のデータは named volume `postgres_data` で永続化する
- Redis はデフォルト設定（認証なし）で起動し、開発用途に限定する

## 環境変数

`.env.example` に定義するすべての変数:

| 変数 | 説明 | デフォルト値（例） |
|---|---|---|
| `DATABASE_URL` | PostgreSQL 接続 URL | `jdbc:postgresql://db:5432/cardgame_db` |
| `DATABASE_USER` | DB ユーザー名 | `postgres` |
| `DATABASE_PASSWORD` | DB パスワード | `password` |
| `JWT_SECRET` | JWT 署名用シークレット（本番では強力な値を設定） | `dev-secret` |
| `ENABLE_SWAGGER` | Swagger UI の有効/無効 | `true` |

- `DATABASE_URL` のホスト部分は `docker-compose.yml` のサービス名 `db` を指定する
- `JWT_SECRET` は本番環境では必ず強力なランダム文字列に変更する

## 起動手順

```bash
# 1. 環境変数ファイルを作成
cp .env.example .env

# 2. イメージビルド＆起動（初回）
docker compose up --build

# 3. バックグラウンド起動
docker compose up -d

# 4. 停止
docker compose down

# 5. データも含めてリセット
docker compose down -v
```

## make コマンド連携

`Makefile` に以下のターゲットを追加する:

| コマンド | 処理 |
|---|---|
| `make docker-up` | `docker compose up --build -d` |
| `make docker-down` | `docker compose down` |
| `make docker-logs` | `docker compose logs -f server` |
