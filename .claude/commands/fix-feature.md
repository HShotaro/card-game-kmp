仕様書に基づいて機能を実装します。

以下の手順を順番に実行してください。各ステップが完了したら次に進む前に確認します。

---

## Step 1: 探索（Explore）

関連する仕様書をすべて読み込んでください。

1. `docs/requirement/` 配下の関連ファイルを特定して読む
   - `interfaces.md` — インターフェースリンク・テストファイルリンク
   - `rules.md` — ビジネスルール・画面仕様・spec/code-review チェックリスト
2. `interfaces.md` に記載されたリンク先の実装ファイルを読む（既存実装の確認）
3. `docs/server/` / `docs/kmp/` の architecture.md を読み、実装設計方針を把握する

探索完了後、「何を実装するか」を一文で要約してください。

---

## Step 2: 計画（Plan）

実装計画を立ててください。

- 作成・変更するファイルの一覧
- 各ファイルで行う変更の概要（`interfaces.md` のリンク先ファイルとの対応を明示）
- テストファイルの追加計画（`interfaces.md` のテストセクションを参照）
- ルートやサービスの KDoc に API 仕様・テスト観点を記述する計画

**計画が完成したら、実装を開始する前にユーザーに確認を取ってください。**
ユーザーが承認した場合のみ Step 3 に進んでください。

---

## Step 3: 実装（Implement）

計画に基づいてコードを実装してください。

- `rules.md` のビジネスルール・バリデーション条件を厳守する
- `docs/server/{module}/architecture.md` の設計方針に従う
- ルートファイル（Route.kt）の KDoc にエンドポイント・リクエスト/レスポンス形式を記述する
- テストクラスの KDoc にテスト観点を記述する

---

## Step 4: テスト（Test）

`interfaces.md` のテストセクションにリンクされたテストファイルのクラス KDoc に記載されたテスト観点を網羅するテストを書き、実行してください。

```bash
./gradlew test
```

テストが失敗した場合は Step 3 に戻って修正してください。

---

## Step 5: レビュー（Review）

以下の 2 つの Skill を順番に実行してください。

### 5-1. 仕様整合性チェック

`.claude/skills/spec-review/SKILL.md` の手順に従って実行してください。

- 変更ファイルに対応する `docs/requirement/` の `rules.md` を特定
- `rules.md` の **spec-review チェックリスト** を実装コードと照合する
- レポートを出力し、矛盾があれば Step 3 に戻って修正

### 5-2. コードレビュー

`.claude/skills/code-review/SKILL.md` の手順に従って実行してください。

- 変更ファイルのパスからプラットフォームを判定
- 該当する `code-review/{platform}.md` を読み込む
- `rules.md` の **code-review チェックリスト** も合わせて確認する
- レポートを出力し、要修正があれば Step 3 に戻って修正

**両方のレビューが ✅ のみになった場合に Step 6 へ進んでください。**

---

## Step 6: コミット（Commit）

**コミットを実行する前に、コミット内容（メッセージ・対象ファイル）をユーザーに確認してください。**
ユーザーが承認した場合のみコミットを実行してください。

```bash
git add <変更ファイル>
git commit -m "実装内容を簡潔に説明するメッセージ"
```

コミットメッセージ形式:
```
feat(module): 機能の概要

- 実装した内容1
- 実装した内容2
- 対応する requirement: docs/requirement/xxx/rules.md

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>
```
