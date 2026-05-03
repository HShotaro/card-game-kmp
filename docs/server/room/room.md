# ルーム管理モジュール 設計方針

実装: `server/src/main/kotlin/com/cardgame/room/`

## 構成ファイル

```
server/src/main/kotlin/com/cardgame/room/
├── RoomRoute.kt        # GET/POST/DELETE /rooms, POST /rooms/{id}/join
├── RoomService.kt      # CRUD・参加ロジック
├── RoomRepositoryImpl.kt # rooms テーブルアクセス
└── RoomModule.kt       # Koin モジュール
```

## 設計方針

- ルーム名バリデーションは `shared:domain` の Value Object（`RoomName`）が担当
- `Rooms.created_by` カラムには userId（UUID）を FK として格納。API レスポンスでは Users テーブルと JOIN して username を返す
- 削除権限の判定は JWT クレームの `role` で行う。ADMIN は全ルームを削除可能。NORMAL は `createdByUserId == requestUserId` の場合のみ
- 参加の冪等性: 同一ユーザーの再参加は 200 を返す（playerCount の二重加算は行わない ※ 未実装、要確認）
- `StatusPages` が `IllegalArgumentException` → 400、`NotFoundException` → 404、`ForbiddenException` → 403 に変換する

## Koin

```kotlin
val roomModule = module {
    single<ServerRoomRepository> { RoomRepositoryImpl() }
    single { RoomService(get()) }
}
```
