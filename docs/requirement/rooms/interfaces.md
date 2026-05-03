# ルーム管理インターフェース

## クライアント（shared:domain / shared:data / shared:ui-model）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `RoomSummary` | shared:domain | [RoomSummary.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/room/RoomSummary.kt) |
| `RoomName` (VO) | shared:domain | [RoomName.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/room/RoomName.kt) |
| `RoomListUiState` | shared:ui-model | *(Phase 2-2 rooms で追加)* |
| `RoomListViewModelInterface` | shared:ui-model | *(Phase 2-2 rooms で追加)* |
| `RoomListViewModel` | shared:ui-model | *(Phase 2-2 rooms で追加)* |

## サーバー（server / shared:domain）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `ServerRoomRepository` | shared:domain | [ServerRoomRepository.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/room/ServerRoomRepository.kt) |
| `RoomService` | server | [RoomService.kt](../../../server/src/main/kotlin/com/cardgame/room/RoomService.kt) |
| `RoomRepositoryImpl` | server | [RoomRepositoryImpl.kt](../../../server/src/main/kotlin/com/cardgame/room/RoomRepositoryImpl.kt) |

## テスト

| テスト対象 | ファイル |
|---|---|
| `RoomService` | [RoomServiceTest.kt](../../../server/src/test/kotlin/com/cardgame/room/RoomServiceTest.kt) |
| `RoomListViewModel` | *(Phase 2-2 rooms で追加)* |
