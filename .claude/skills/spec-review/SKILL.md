# Spec Review Skill

仕様書（`docs/requirement/`）と実装コードの整合性を検証します。

## 実行手順

### 1. 変更ファイルの特定

```bash
git diff --name-only HEAD
```

変更ファイルのパスから対応する requirement ドキュメントを決定する:

| 変更パス | 参照する requirement |
|---|---|
| `server/auth/` | `docs/requirement/login/interfaces.md`, `docs/requirement/login/rules.md` |
| `server/room/` | `docs/requirement/rooms/interfaces.md`, `docs/requirement/rooms/rules.md` |
| `server/game/` | `docs/requirement/games/texas_holdem/interfaces.md` |
| `shared/domain/auth/` | `docs/requirement/login/interfaces.md`, `docs/requirement/login/rules.md` |
| `shared/domain/room/` | `docs/requirement/rooms/interfaces.md`, `docs/requirement/rooms/rules.md` |
| `shared/domain/poker/` | `docs/requirement/games/texas_holdem/interfaces.md`, `docs/requirement/games/texas_holdem/rules.md` |
| `shared/` (network/data) — 認証 | `docs/requirement/login/interfaces.md` |
| `shared/` (network/data) — ルーム | `docs/requirement/rooms/interfaces.md` |
| `shared/` (network/data) — ゲーム | `docs/requirement/games/texas_holdem/interfaces.md` |
| `shared/ui-model/` — LoginViewModel | `docs/requirement/login/interfaces.md` |
| `shared/ui-model/` — RoomListViewModel | `docs/requirement/rooms/interfaces.md` |
| `composeApp/` または `iosApp/` | 変更内容に応じて `login/`, `rooms/`, `games/` から判断 |

### 2. spec-review チェックリストの確認

対象の `docs/requirement/*/interfaces.md` を読み込み、**spec-review チェックリスト** セクションの各項目を実装コードと照合する。

また、以下も確認する:

**ビジネスルール整合性**（`rules.md`）
- [ ] バリデーション条件が rules.md と一致しているか
- [ ] 権限・状態遷移ルールが正しく実装されているか

**API / WebSocket 整合性**（実装コードの KDoc を参照）
- [ ] ルートファイルの KDoc に記載されたエンドポイント・レスポンス形式が実装と一致しているか
- [ ] WebSocket メッセージタイプが WsMessage.kt の定義通りか

**テストカバレッジ**（テストファイルのクラス KDoc を参照）
- [ ] テストクラスの KDoc に記載されたテスト観点が網羅されているか

### 3. レポート出力

```
## Spec Review Report

### ✅ 整合している項目
- spec-review チェックリスト全項目クリア

### ❌ 矛盾・未実装
- RoomService.deleteRoom:
  - rules.md: 「ADMIN は全ルーム削除可能」
  - 実装: isAdmin 判定が欠けている → 修正が必要

### ⚠️ 要確認
- LoginViewModel の「ローディング中の二重送信を無視」に対応するテストが未確認
```

矛盾が見つかった場合:
- **仕様が正しい** → 実装を修正（`fix-feature` の Step 3 に戻る）
- **仕様に誤りがある** → ユーザーに確認後、`docs/requirement/` を更新
