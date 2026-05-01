# プラットフォーム テストケース

認証・ルーム管理など、ゲーム種別に依存しない共通機能のテストケース。

## 認証

| テスト名 | 入力 | 期待結果 |
|---|---|---|
| 正常登録 | username="alice", password="secret123" | 201・JWT 返却 |
| username 重複 | 既存 username | 409 Conflict |
| username 空文字 | username="" | 400 Bad Request |
| password 短すぎ | password="ab" (5文字以下) | 400 Bad Request |
| 正常ログイン | 登録済み認証情報 | 200・JWT 返却 |
| 誤パスワード | 正しくない password | 401 Unauthorized |
| 存在しない username | 未登録 username | 401 Unauthorized |

## ルーム管理

| テスト名 | 状況 | 期待結果 |
|---|---|---|
| ルーム一覧取得 | ルームが3件ある | 200・3件返却 |
| ルーム一覧取得（認証なし） | JWT なし | 401 Unauthorized |
| ルーム作成 | name="Test Room" | 201・作成されたルーム返却 |
| ルーム作成（name 空） | name="" | 400 Bad Request |
| ルーム削除（作成者） | createdBy == userId | 204 |
| ルーム削除（非作成者） | createdBy != userId | 403 Forbidden |
| ルーム削除（不存在） | 存在しない id | 404 Not Found |
| ルーム参加 | WAITING ルームに参加 | 201 |
| ルーム参加（満員） | 10人参加済み | 400 Bad Request |
| ルーム参加（2回目） | 既に参加済み | 200（冪等） |
