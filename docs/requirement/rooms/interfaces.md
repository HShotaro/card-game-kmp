# ルーム管理インターフェース

## クライアント（shared:domain / shared:data / shared:network / shared:ui-model）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `RoomSummary` | shared:domain | [RoomSummary.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/room/RoomSummary.kt) |
| `RoomName` (VO) | shared:domain | [RoomName.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/room/RoomName.kt) |
| `ClientRoomRepository` | shared:domain | [ClientRoomRepository.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/room/ClientRoomRepository.kt) |
| `RoomApiClient` | shared:network | [RoomApiClient.kt](../../../shared/network/src/commonMain/kotlin/com/cardgame/network/RoomApiClient.kt) |
| `RoomRepositoryImpl`（client） | shared:data | [RoomRepositoryImpl.kt](../../../shared/data/src/commonMain/kotlin/com/cardgame/data/RoomRepositoryImpl.kt) |
| `RoomListUiState` | shared:ui-model | [RoomListUiState.kt](../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/room/RoomListUiState.kt) |
| `RoomListViewModelInterface` | shared:ui-model | [RoomListViewModelInterface.kt](../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/room/RoomListViewModelInterface.kt) |
| `RoomListViewModel` | shared:ui-model | [RoomListViewModel.kt](../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/room/RoomListViewModel.kt) |

## サーバー（server / shared:domain）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `ServerRoomRepository` | shared:domain | [ServerRoomRepository.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/room/ServerRoomRepository.kt) |
| `RoomService` | server | [RoomService.kt](../../../server/src/main/kotlin/com/cardgame/room/RoomService.kt) |
| `RoomRepositoryImpl`（server） | server | [RoomRepositoryImpl.kt](../../../server/src/main/kotlin/com/cardgame/room/RoomRepositoryImpl.kt) |

## テスト

| テスト対象 | ファイル |
|---|---|
| `RoomService` | [RoomServiceTest.kt](../../../server/src/test/kotlin/com/cardgame/room/RoomServiceTest.kt) |
| `RoomListViewModel` | [RoomListViewModelTest.kt](../../../shared/ui-model/src/commonTest/kotlin/com/cardgame/uimodel/room/RoomListViewModelTest.kt) |
