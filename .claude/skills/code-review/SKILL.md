# Code Review Skill

変更されたファイルのパスを判定し、該当するプラットフォーム固有のレビュー観点を読み込んでコードレビューを行います。

## 実行手順

### 1. 変更ファイルの特定とプラットフォーム判定

```bash
git diff --name-only HEAD
```

変更ファイルのパスを以下のルールでプラットフォームに分類し、**対応する review.md を読み込む**:

| 変更パス | 読み込む review.md |
|---|---|
| `server/` 配下 | `.claude/skills/code-review/server.md` |
| `shared/domain/`, `shared/core/`, `shared/network/`, `shared/data/`, `shared/ui-model/` | `.claude/skills/code-review/shared.md` |
| `iosApp/` 配下 | `.claude/skills/code-review/ios.md` |
| `composeApp/src/androidMain/` | `.claude/skills/code-review/android.md` |
| `composeApp/src/wasmJsMain/` | `.claude/skills/code-review/web.md` |
| `composeApp/src/commonMain/` | `shared.md` + `android.md` + `web.md` |

複数プラットフォームが変更されている場合はすべての review.md を読み込む。

### 2. レビューの実施

読み込んだ review.md の観点に従ってコードをレビューする。  
各プラットフォームのチェックリストを順番に確認し、問題があれば記録する。

### 3. レポート出力

```
## Code Review Report

### 対象プラットフォーム
- Server, Shared

### ✅ 問題なし
- Koin モジュール: シングルトン/ファクトリの使い分けが適切
- トランザクション: Exposed の transaction ブロックが正しく使用されている

### ❌ 要修正
- server/game/GameRoute.kt:85
  ビジネスロジック（ポット計算）がルートハンドラに直接書かれている
  → PokerGameService に移動してください

### ⚠️ 要検討
- shared/network/WsClient.kt:34
  再接続の最大試行回数がハードコードされている
  → BuildKonfig または設定値として外出しを検討
```
