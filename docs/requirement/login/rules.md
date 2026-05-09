# 認証ビジネスルール・仕様

## ビジネスルール

### バリデーション
- `username`: 1〜20文字、空白不可、重複不可
- `password`: 6文字以上

### ロール
| ロール | 説明 | 付与タイミング |
|---|---|---|
| `NORMAL` | 通常ユーザー | 新規登録時のデフォルト |
| `ADMIN` | 管理者。全ルームの削除が可能 | DB 直接設定 |

### JWT
- 有効期限: 24時間
- ペイロード: `subject`（userId）、`username`、`role`
- 秘密鍵: 環境変数 `JWT_SECRET`

### 認証フロー
- **登録**: バリデーション → 重複チェック → BCrypt ハッシュ化 → JWT 生成（id・username・token を返却）
- **ログイン**: username 検索 → BCrypt 照合 → JWT 生成（token を返却）
- 認証失敗は "Invalid credentials" に統一（username 存在有無を公開しない）

### トークン保存ポリシー（クライアント）
- 認証成功後: `token`・`username`・`userId` を `TokenStorage` に保存
  - `userId` は JWT ペイロード（Base64url デコード）の `sub` クレームから取得する
- ログアウト時: `TokenStorage` を全消去
- アプリ起動時: トークン未保存 → ログイン画面へリダイレクト

### TokenStorage インターフェース拡張（Phase 3）
- `getUserId(): String?` — 保存済みユーザー ID を返す。未保存の場合は `null`
- `saveUserId(userId: String)` — ユーザー ID を永続化する
- `clear()` は `userId` も含めて全削除する

---

## 画面仕様

ユーザー名・パスワードでログインまたは新規登録する画面。認証成功後はルーム一覧へ遷移する。

### UI 要件
| コンポーネント | 説明 |
|---|---|
| ユーザー名入力 | テキスト入力（最大20文字） |
| パスワード入力 | マスク表示 |
| 送信ボタン | `isSubmitEnabled=false` の間は非活性 / ローディング中はスピナー |
| モード切り替えボタン | ログイン ↔ 新規登録、切り替え時にエラーをクリア |
| エラーメッセージ | `error != null` の場合に表示 |

### 画面遷移
```
ログイン/登録成功 → ルーム一覧（バックスタッククリア）
```

### プラットフォーム固有
- **Android / Web**: `LoginScreen.kt`（commonMain）で共有。`koinViewModel()` + `collectAsStateWithLifecycle()`
- **iOS**: `LoginViewModelInterface` を `@KmpObservableViewModel` + `@KmpForwardAll` で Swift に公開
- **Web**: `Enter` キーでフォーム送信。`robots.txt` で `Disallow: /login`

---

## spec-review チェックリスト

- [ ] `AuthRepository.login/register` が `POST /auth/login`, `POST /auth/register` に対応している
- [ ] `Username.of()` / `RawPassword.of()` が上記バリデーション条件を強制している
- [ ] `LoginUiState.isSubmitEnabled` の条件が rules と一致している（username 1〜20文字 / password 6文字以上）
- [ ] 認証成功後に `TokenStorage` へ token・username・userId（JWT `sub` クレーム）を保存している
- [ ] `TokenStorage` に `getUserId()` / `saveUserId()` が追加されており、`clear()` で userId も削除されている
- [ ] `AuthService` の認証失敗メッセージが "Invalid credentials" に統一されている
- [ ] ADMIN / NORMAL ロールが JWT クレームに含まれている

## code-review チェックリスト

- [ ] Value Object（`Username`, `RawPassword`）が `IllegalArgumentException` でバリデーション違反を通知している
- [ ] `StatusPages` が `IllegalArgumentException` → 400 にマップしている
- [ ] `ServerAuthRepository` が `shared:domain` に定義されている（server モジュールに重複定義なし）
- [ ] KDoc が全公開 API に付与されている
- [ ] `AuthRepositoryImpl`（server）が `newSuspendedTransaction` 内で DB 操作を行っている
