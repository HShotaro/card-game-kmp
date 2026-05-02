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
| `server/auth/` | `docs/requirement/login/interfaces.md`, `docs/requirement/login/api_spec.md` |
| `server/room/` | `docs/requirement/rooms/interfaces.md`, `docs/requirement/rooms/api_spec.md` |
| `server/game/` | `docs/requirement/games/texas_holdem/interfaces.md`, `docs/requirement/games/texas_holdem/api_spec.md` |
| `shared/domain/` | 変更内容に応じて `login/`, `rooms/`, `games/texas_holdem/` から判断 |
| `shared/` (network/data) — 認証・ルーム関連 | `docs/requirement/login/interfaces.md`, `docs/requirement/rooms/interfaces.md` |
| `shared/ui-model/` — LoginViewModel | `docs/requirement/login/interfaces.md`, `docs/requirement/login/test_cases.md` |
| `shared/ui-model/` — RoomListViewModel | `docs/requirement/rooms/interfaces.md`, `docs/requirement/rooms/test_cases.md` |
| `shared/` — ゲーム関連 | `docs/requirement/games/texas_holdem/interfaces.md`, `docs/requirement/games/texas_holdem/rules.md` |
| `composeApp/` または `iosApp/` — 認証・ルーム画面 | `docs/requirement/login/`, `docs/requirement/rooms/` |
| `composeApp/` または `iosApp/` — ゲーム画面 | `docs/requirement/games/texas_holdem/api_spec.md` |

### 2. インターフェース整合性チェック

`docs/requirement/*/interfaces.md` を読み込み、以下をチェックする:

**メソッドシグネチャ**
- [ ] 実装のメソッド名・引数・戻り値の型が `interfaces.md` と一致しているか
- [ ] `interfaces.md` に定義されたメソッドが実装に存在するか（未実装がないか）

**事前条件（バリデーション）**
- [ ] `@throws` に記載された例外が、対応する条件で実際にスローされているか
  - 例: `@throws NotFoundException ゲームが存在しない場合` → `repository.findByRoomId()` が null のとき例外をスローしているか

**事後条件**
- [ ] 戻り値の内容が仕様通りか
  - 例: `holeCards は requestUserId 自身のカードのみ含める` → 相手のカードが空リストになっているか

### 3. API 仕様整合性チェック

`docs/requirement/*/api_spec.md` を読み込み、以下をチェックする:

**エンドポイント**
- [ ] 仕様に定義された全エンドポイントが実装されているか
- [ ] HTTP メソッド・パスが仕様と一致しているか

**リクエスト・レスポンス**
- [ ] リクエストボディのフィールド名・型が一致しているか
- [ ] レスポンスの JSON 構造が一致しているか
- [ ] エラーレスポンスのステータスコードが仕様通りか

**WebSocket（該当する場合）**
- [ ] メッセージタイプが `api_spec.md` の定義通りか
- [ ] ブロードキャスト対象（全員 or 個人）が仕様通りか

### 4. ビジネスルール整合性チェック

`docs/requirement/games/*/rules.md` を読み込み、以下をチェックする:

- [ ] ゲームフェーズの遷移条件が仕様通りか
- [ ] アクションの制約条件（CHECK 不可の条件など）が実装されているか
- [ ] ポジション・ブラインドの計算ロジックが仕様通りか

### 5. KDoc チェック

実装ファイルの公開 API に KDoc が付与されているかをチェックする:

- [ ] `interface` のすべてのメソッドに KDoc（概要・`@param`・`@return`・`@throws`）があるか
- [ ] `data class` の全プロパティに `@property` または インラインコメントがあるか
- [ ] `enum` の各エントリに説明コメントがあるか
- [ ] 仕様書（`interfaces.md`）の KDoc と実装の KDoc の `@throws` 条件が一致しているか

### 6. テストカバレッジチェック

`docs/requirement/*/test_cases.md` を読み込み、以下をチェックする:

- [ ] テストケース表の全ケースに対応するテストコードが存在するか
- [ ] 正常系・異常系が両方カバーされているか

### 6. レポート出力

以下の形式でレポートを出力する:

```
## Spec Review Report

### ✅ 整合している項目
- AuthService.register: シグネチャ・事前条件・事後条件 すべて一致

### ❌ 矛盾・未実装
- PokerGameService.getState:
  - 仕様: 「相手の holeCards は空リスト」
  - 実装: holeCards をフィルタリングしていない → 修正が必要

### ⚠️ 要確認
- テストケース「RAISE 失敗（同額以下）」に対応するテストが見当たらない
```

矛盾が見つかった場合:
- **仕様が正しい** → 実装を修正（`fix-feature` の Step 3 に戻る）
- **仕様に誤りがある** → ユーザーに確認後、`docs/requirement/` を更新
