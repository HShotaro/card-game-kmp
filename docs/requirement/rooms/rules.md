# ルーム管理ビジネスルール・仕様

## ビジネスルール

### ルームの状態
| 状態 | 説明 |
|---|---|
| `WAITING` | ゲーム開始待ち。参加可能。 |
| `IN_GAME` | ゲーム進行中。 |

### 参加人数
- 最大10名。上限超過時は `400 Bad Request`

### 削除権限
| ロール | 削除可能なルーム |
|---|---|
| `ADMIN` | 全ルーム |
| `NORMAL` | 自分が作成したルームのみ（`createdByUserId == requestUserId`） |

### 参加の冪等性
同一ユーザーが同じルームに再度参加しても `200 OK` を返す（エラーにしない）。

### ルーム名バリデーション
空白不可（空文字・スペースのみ不可）。

### createdBy の扱い
- **DB**: `Rooms.created_by` に `userId`（UUID）を格納（FK: `users.id`）
- **API レスポンス**: `createdBy` にはユーザー名（username）を返す（JOIN で取得）
- **クライアント権限チェック**: `tokenStorage.getUsername()` と `room.createdBy` を比較

---

## 画面仕様

参加可能なルームの一覧表示・作成・参加・削除を行うロビー画面。

### UI 要件
| コンポーネント | 説明 |
|---|---|
| ルーム一覧 | ルーム名・参加人数・ステータスを表示 |
| 参加ボタン | 各ルームに表示。タップでゲーム画面へ遷移 |
| 削除ボタン | `currentUserId == room.createdBy` または ADMIN の場合のみ表示 |
| ルーム作成フォーム | ルーム名入力 + 作成ボタン |
| ローディング / エラー / Pull-to-Refresh | 標準的なリスト UI |
| ログアウトボタン | TopAppBar 等に配置 |

### 画面遷移
```
ルーム参加 → ゲーム画面（roomId を渡す）
ログアウト → ログイン画面（バックスタッククリア）
```

### プラットフォーム固有
- **Android / Web**: `RoomListScreen.kt`（commonMain）で共有
- **iOS**: `RoomListViewModelInterface` を `@KmpObservableViewModel` + `@KmpForwardAll` で Swift に公開。スワイプ削除に `SwipeAction` を活用
- **Web**: URL `/rooms`（ブックマーク可能）。ページリロード時に TokenStorage からトークン復元

---

## spec-review チェックリスト

- [ ] 全エンドポイント（GET/POST/DELETE /rooms, POST /rooms/{id}/join）が実装されている
- [ ] `RoomName.of()` が空白不可ルールを強制している
- [ ] 削除権限（ADMIN / NORMAL）が正しく実装されている
- [ ] 参加人数上限（10名）が正しく実装されている
- [ ] `RoomSummary.createdBy` に username（JOIN 取得）が入っている
- [ ] クライアントの削除ボタン表示が `currentUserId == room.createdBy` で制御されている

## code-review チェックリスト

- [ ] `RoomName` Value Object が `IllegalArgumentException` でバリデーション違反を通知している
- [ ] `Rooms.created_by` が userId（UUID、FK）で格納され JOIN で username を取得している
- [ ] `ServerRoomRepository` が `shared:domain` に定義されている
- [ ] KDoc が全公開 API に付与されている
- [ ] `RoomRepositoryImpl` が `newSuspendedTransaction` 内で DB 操作を行っている
