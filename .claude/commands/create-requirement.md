機能の仕様書を作成します。

## ドキュメント方針

`docs/requirement/` 配下のドキュメントは「この機能は何ができるか」の仕様を記述する。
実装の詳細（HOW）は記述しない。

| ファイル | 内容 |
|---|---|
| `interfaces.md` | インターフェース・テストファイルへのリンク一覧 |
| `rules.md` | ビジネスルール・画面仕様・spec/code-review チェックリスト |

API 仕様（エンドポイント・リクエスト/レスポンス）はルートファイルの KDoc に記述する。
テスト観点はテストクラスの KDoc に記述する。

---

## 手順

### 1. 対象の特定

ユーザーの入力から配置先を判断する:
- 認証機能 → `docs/requirement/login/`
- ルーム管理機能 → `docs/requirement/rooms/`
- 特定のカードゲーム → `docs/requirement/games/{game_name}/`

### 2. interfaces.md の作成・更新

インターフェース・テストファイルへのリンクのみを記述する。定義・コードは記述しない。

```markdown
# [機能名] インターフェース

## クライアント（shared:domain / shared:data / shared:ui-model）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `FooRepository` | shared:domain | [FooRepository.kt](path/to/FooRepository.kt) |
...

## サーバー（server / shared:domain）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `ServerFooRepository` | shared:domain | [ServerFooRepository.kt](...) |
...

## テスト

| テスト対象 | ファイル |
|---|---|
| `FooService` | [FooServiceTest.kt](...) |
...
```

### 3. rules.md の作成・更新

ビジネスルール・画面仕様・レビューチェックリストを記述する。

```markdown
# [機能名] ビジネスルール・仕様

## ビジネスルール
- バリデーション条件
- 状態遷移ルール
- 権限ルール

## 画面仕様
- UI 要件（何のコンポーネントが必要か）
- 画面遷移
- プラットフォーム固有の考慮事項

## spec-review チェックリスト
- [ ] ビジネスルールが実装に反映されているか
- [ ] バリデーション条件が一致しているか

## code-review チェックリスト
- [ ] Value Object でバリデーションを行っているか
- [ ] KDoc が全公開 API に付与されているか
```

### 4. 完了確認

作成後に以下を確認する:
- ビジネスルールが「何ができるか」の観点で記述されているか（HOW は含めない）
- チェックリストが `fix-feature` の Step 5 で確認できる粒度か
- インターフェースリンクが実際のファイルパスと一致しているか
