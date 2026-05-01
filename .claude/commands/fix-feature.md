仕様書に基づいて機能を実装します。

以下の手順を順番に実行してください。各ステップが完了したら次に進む前に確認します。

---

## Step 1: 探索（Explore）

関連する仕様書をすべて読み込んでください。

1. `docs/requirement/` 配下の関連ファイルを特定して読む
   - `interfaces.md` — サービス・リポジトリのインターフェース契約
   - `api_spec.md` — API エンドポイント仕様
   - `rules.md` — ビジネスルール
   - `test_cases.md` — テストケース
2. 対応する `docs/server/` の実装ドキュメントを読む
3. 実装対象のソースファイルが存在する場合は読む

探索完了後、「何を実装するか」を一文で要約してください。

---

## Step 2: 計画（Plan）

実装計画を立ててください。

- 作成・変更するファイルの一覧
- 各ファイルで行う変更の概要
- `docs/requirement/interfaces.md` のどのメソッドに対応するか明示
- テストファイルの追加計画

**重要:** 計画段階でユーザーに確認が必要な点があれば質問してください。

---

## Step 3: 実装（Implement）

計画に基づいてコードを実装してください。

- `docs/requirement/interfaces.md` のシグネチャ・事前条件・事後条件を厳守する
- `docs/server/{module}/` の実装ドキュメントのパターンに従う
- `docs/requirement/rules.md` のビジネスルールを実装に反映する

---

## Step 4: テスト（Test）

`docs/requirement/{target}/test_cases.md` のテストケース表をすべてカバーするテストを書き、実行してください。

```bash
./gradlew test
```

テストが失敗した場合は Step 3 に戻って修正してください。

---

## Step 5: レビュー（Review）

以下の 2 つの Skill を順番に実行してください。

### 5-1. 仕様整合性チェック

`.claude/skills/spec-review/SKILL.md` の手順に従って実行してください。

- 変更ファイルに対応する `docs/requirement/` ドキュメントを特定
- インターフェース・API 仕様・ビジネスルール・テストカバレッジを検証
- レポートを出力し、矛盾があれば Step 3 に戻って修正

### 5-2. コードレビュー

`.claude/skills/code-review/SKILL.md` の手順に従って実行してください。

- 変更ファイルのパスからプラットフォームを判定
- 該当する `code-review/{platform}.md` を読み込む
- 各プラットフォームのチェックリストに従ってレビューを実施
- レポートを出力し、要修正があれば Step 3 に戻って修正

**両方のレビューが ✅ のみになった場合に Step 6 へ進んでください。**

---

## Step 6: コミット（Commit）

レビューが通ったらコミットしてください。

```bash
git add <変更ファイル>
git commit -m "実装内容を簡潔に説明するメッセージ"
```

コミットメッセージ形式:
```
feat(module): 機能の概要

- 実装した内容1
- 実装した内容2
- 対応する requirement: docs/requirement/xxx/yyy.md

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>
```
