# 認証テストケース

---

## 認証 API（サーバー側）

| テスト名 | 入力 | 期待結果 |
|---|---|---|
| 正常登録 | username="alice", password="secret123" | 201・JWT 返却 |
| username 重複 | 既存 username | 409 Conflict |
| username 空文字 | username="" | 400 Bad Request |
| username 長すぎ | username が21文字以上 | 400 Bad Request |
| password 短すぎ | password="ab"（5文字以下） | 400 Bad Request |
| 正常ログイン | 登録済み認証情報 | 200・JWT 返却 |
| 誤パスワード | 正しくない password | 401 Unauthorized |
| 存在しない username | 未登録 username | 401 Unauthorized |

---

## LoginViewModel（クライアント側）

### 入力値・バリデーション

| テスト名 | 操作 | 期待する UiState 変化 |
|---|---|---|
| 初期状態 | 起動直後 | username="", password="", isSubmitEnabled=false, isRegisterMode=false |
| username 入力 | onUsernameChange("alice") | username="alice" |
| password 入力 | onPasswordChange("pass12") | password="pass12" |
| バリデーション OK | username 1〜20文字 かつ password 6文字以上 | isSubmitEnabled=true |
| username 空で無効 | username="" / password="pass12" | isSubmitEnabled=false |
| password 短すぎで無効 | username="alice" / password="ab" | isSubmitEnabled=false |
| username 長すぎで無効 | username が21文字 | isSubmitEnabled=false |
| モード切り替え | onToggleMode() | isRegisterMode=true, error=null |
| エラー中にモード切り替え | error あり → onToggleMode() | error=null |

### 送信（submit）

| テスト名 | 状況・入力 | 期待する UiState 変化 |
|---|---|---|
| ログイン成功 | 正しい username / password | isLoading: true→false, isSuccess=true |
| ログイン失敗（誤パスワード） | 誤った password | isLoading: false, error="認証に失敗しました" |
| ログイン失敗（存在しない username） | 未登録 username | isLoading: false, error あり |
| ローディング中の二重送信を無視 | isLoading=true 中に submit() | 2回目を無視、状態変化なし |
| 新規登録成功 | isRegisterMode=true / 未登録 username | isLoading: false, isSuccess=true |
| 新規登録失敗（username 重複） | 既存 username | error="このユーザー名はすでに使われています" |
| 成功時 TokenStorage に保存 | submit() 成功後 | token・username が TokenStorage に保存されている |

---

## TokenStorage

| テスト名 | 操作 | 期待結果 |
|---|---|---|
| トークン保存・取得 | saveToken("jwt123") → getToken() | "jwt123" を返す |
| 未保存のトークン取得 | getToken()（保存なし） | null を返す |
| ユーザー名保存・取得 | saveUsername("alice") → getUsername() | "alice" を返す |
| clear 後のトークン取得 | saveToken → clear → getToken | null を返す |
| clear 後のユーザー名取得 | saveUsername → clear → getUsername | null を返す |
