# ルーム管理テストケース

---

## ルーム管理 API（サーバー側）

| テスト名 | 状況 | 期待結果 |
|---|---|---|
| ルーム一覧取得 | ルームが3件ある | 200・3件返却 |
| ルーム一覧取得（認証なし） | JWT なし | 401 Unauthorized |
| ルーム一覧取得（空） | ルームが0件 | 200・空配列 |
| ルーム作成 | name="Test Room" | 201・作成されたルーム返却 |
| ルーム作成（name 空） | name="" | 400 Bad Request |
| ルーム作成（認証なし） | JWT なし | 401 Unauthorized |
| ルーム削除（作成者） | createdBy == userId | 204 |
| ルーム削除（非作成者） | createdBy != userId | 403 Forbidden |
| ルーム削除（不存在） | 存在しない id | 404 Not Found |
| ルーム参加 | WAITING ルームに参加 | 201 |
| ルーム参加（満員） | 10人参加済み | 400 Bad Request |
| ルーム参加（2回目） | 既に参加済み | 200（冪等） |
| ルーム参加（不存在） | 存在しない roomId | 404 Not Found |

---

## RoomListViewModel（クライアント側）

| テスト名 | 状況・入力 | 期待する UiState 変化 |
|---|---|---|
| 一覧取得成功 | サーバーが3件返却 | isLoading: true→false, rooms: 3件 |
| 一覧取得失敗 | ネットワークエラー | isLoading: false, error: エラーメッセージ |
| 一覧空 | ルーム0件 | rooms: emptyList(), isLoading: false |
| ルーム作成成功 | name="My Room" | 成功後 loadRooms が呼ばれ一覧が更新される |
| ルーム作成失敗（name 空） | name="" | error にメッセージが設定される |
| ルーム削除成功（作成者） | currentUserId == room.createdBy | 成功後 loadRooms が呼ばれ一覧が更新される |
| ルーム削除失敗（権限なし） | currentUserId != room.createdBy | error にメッセージが設定される |
| ルーム参加成功 | WAITING ルームを選択 | joinRoom が完了する（ナビゲーションコールバック） |
| ログアウト | logout 呼び出し | TokenStorage.clear が呼ばれる |
| トークンなし起動 | TokenStorage にトークン未保存 | ログイン画面へリダイレクト |
