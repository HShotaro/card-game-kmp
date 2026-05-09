# Texas Hold'em インターフェース

## ゲームロジック（shared:domain）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `ClientGameRepository` | shared:domain | [ClientGameRepository.kt](../../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/poker/ClientGameRepository.kt) |
| `ServerGameRepository` | shared:domain | [ServerGameRepository.kt](../../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/poker/ServerGameRepository.kt) |
| `PokerGameLogic` | shared:domain | [PokerGameLogic.kt](../../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/poker/PokerGameLogic.kt) |
| `HandEvaluator` | shared:domain | [HandEvaluator.kt](../../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/card/HandEvaluator.kt) |
| `WsServerMessage` / `WsClientMessage` | shared:domain | [WsMessage.kt](../../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/poker/WsMessage.kt) |
| `GameState` / `PlayerState` / `GameResult` / `GameProposal` | shared:domain | [PokerModel.kt](../../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/poker/PokerModel.kt) |
| `GameEntity` / `PlayerEntity` / `ActionEntity` | shared:domain | [ServerGameRepository.kt](../../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/poker/ServerGameRepository.kt) |

## ネットワーク・データ（shared:network / shared:data）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `WsClient` | shared:network | [WsClient.kt](../../../../shared/network/src/commonMain/kotlin/com/cardgame/network/WsClient.kt) |
| `GameApiClient` | shared:network | [GameApiClient.kt](../../../../shared/network/src/commonMain/kotlin/com/cardgame/network/GameApiClient.kt) |
| `GameRepositoryImpl`（client） | shared:data | [GameRepositoryImpl.kt](../../../../shared/data/src/commonMain/kotlin/com/cardgame/data/GameRepositoryImpl.kt) |

## サーバー（server）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `PokerGameService` | server | [PokerGameServiceImpl.kt](../../../../server/src/main/kotlin/com/cardgame/game/PokerGameServiceImpl.kt) |
| `GameRepositoryImpl`（server） | server | [GameRepositoryImpl.kt](../../../../server/src/main/kotlin/com/cardgame/game/GameRepositoryImpl.kt) |
| `WsSessionManager` | server | [WsSessionManager.kt](../../../../server/src/main/kotlin/com/cardgame/game/WsSessionManager.kt) |

## ViewModel（shared:ui-model）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `PokerGameUiState` | shared:ui-model | [PokerGameUiState.kt](../../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/game/PokerGameUiState.kt) |
| `PokerGameViewModelInterface` | shared:ui-model | [PokerGameViewModelInterface.kt](../../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/game/PokerGameViewModelInterface.kt) |
| `PokerGameViewModel` | shared:ui-model | [PokerGameViewModel.kt](../../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/game/PokerGameViewModel.kt) |

## テスト

| テスト対象 | ファイル |
|---|---|
| `HandEvaluator` | [HandEvaluatorTest.kt](../../../../shared/domain/src/commonTest/kotlin/com/cardgame/domain/card/HandEvaluatorTest.kt) |
| `PokerGameLogic` | [PokerGameLogicTest.kt](../../../../shared/domain/src/commonTest/kotlin/com/cardgame/domain/poker/PokerGameLogicTest.kt) |
| `ClientGameRepository` | [GameRepositoryImplTest.kt](../../../../shared/data/src/commonTest/kotlin/com/cardgame/data/GameRepositoryImplTest.kt) |
| `PokerGameViewModel` | [PokerGameViewModelTest.kt](../../../../shared/ui-model/src/commonTest/kotlin/com/cardgame/uimodel/game/PokerGameViewModelTest.kt) |
