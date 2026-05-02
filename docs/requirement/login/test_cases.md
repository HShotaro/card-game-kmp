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

| テスト名 | 状況・入力 | 期待する UiState 遷移 |
|---|---|---|
| ログイン成功 | 正しい username / password | Idle → Loading → Success |
| ログイン失敗（誤パスワード） | 誤った password | Loading → Error("認証に失敗しました") |
| ログイン失敗（存在しない username） | 未登録 username | Loading → Error |
| ログイン中の二重送信を無視 | Loading 中に再度 login 呼び出し | 2回目を無視、状態変化なし |
| 新規登録成功 | 未登録 username / 6文字以上 password | Loading → Success |
| 新規登録失敗（username 重複） | 既存 username | Loading → Error("このユーザー名はすでに使われています") |
| 新規登録失敗（バリデーション違反） | password < 6文字 | Loading → Error |
| 成功時 TokenStorage に保存 | ログイン成功後 | token・username が TokenStorage に保存されている |
| 初期状態 | 起動直後 | Idle |

---

## TokenStorage

| テスト名 | 操作 | 期待結果 |
|---|---|---|
| トークン保存・取得 | saveToken("jwt123") → getToken() | "jwt123" を返す |
| 未保存のトークン取得 | getToken()（保存なし） | null を返す |
| ユーザー名保存・取得 | saveUsername("alice") → getUsername() | "alice" を返す |
| clear 後のトークン取得 | saveToken → clear → getToken | null を返す |
| clear 後のユーザー名取得 | saveUsername → clear → getUsername | null を返す |
