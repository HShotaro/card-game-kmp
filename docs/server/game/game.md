# ゲームモジュール

インターフェース契約: [`docs/requirement/games/texas_holdem/interfaces.md`](../../requirement/games/texas_holdem/interfaces.md)

## 構成ファイル

```
server/src/main/kotlin/com/cardgame/game/
├── Tables.kt             # Exposed テーブル定義（Games / Players / PlayerActions）
├── GameRepositoryImpl.kt # :shared:domain の GameRepository を Exposed で実装
├── PokerGameServiceImpl.kt # PokerGameService 実装（HandEvaluator / PokerGameLogic を利用）
├── WsSessionManager.kt   # WebSocket セッション管理・ブロードキャスト
├── GameRoute.kt          # Ktor REST + WebSocket ルート
└── GameModule.kt         # Koin DI モジュール

shared/domain/src/commonMain/kotlin/com/cardgame/domain/poker/
├── GameRepository.kt     # GameRepository interface + GameEntity / PlayerEntity / ActionEntity
├── PokerGameLogic.kt     # 純粋ロジック（resolvePosition / nextTurn / isRoundComplete / handComparator）
├── WsMessage.kt          # WsServerMessage / WsClientMessage（sealed class）
└── PokerModel.kt         # GameState / PlayerState / GamePhase / ActionType など
```

## :shared:domain との依存関係

```
server (JVM) ──→ :shared:domain (KMP commonMain)
                 ├── GameRepository (interface) ← GameRepositoryImpl が実装
                 ├── HandEvaluator              ← PokerGameServiceImpl が使用
                 ├── PokerGameLogic             ← PokerGameServiceImpl が使用
                 └── WsMessage                  ← GameRoute / WsSessionManager が使用
```

## Koin モジュール

```kotlin
val gameModule = module {
    single<GameRepository>   { GameRepositoryImpl() }
    single<WsSessionManager> { WsSessionManager() }
    single<PokerGameService> { PokerGameServiceImpl(get()) }
}
```

## PokerGameServiceImpl の責務

`:shared:domain` の以下を直接呼び出す:

| 使用するもの | 目的 |
|---|---|
| `HandEvaluator.evaluate()` | ショーダウン時の手役評価 |
| `PokerGameLogic.resolvePosition()` | ポジション名の割り当て |
| `PokerGameLogic.postFlopFirstActor()` | ポストフロップ最初のアクタ決定 |
| `PokerGameLogic.nextTurn()` | ターンの循環 |
| `PokerGameLogic.isRoundComplete()` | ラウンド完了判定 |
| `PokerGameLogic.handComparator()` | タイブレーカー比較 |
| `createDeck()` | デッキ生成 |

## WsSessionManager

```kotlin
class WsSessionManager {
    private val sessions = ConcurrentHashMap<String, MutableSet<DefaultWebSocketSession>>()

    suspend fun add(roomId: String, session: DefaultWebSocketSession)
    suspend fun broadcast(roomId: String, message: WsServerMessage)
    suspend fun sendTo(session: DefaultWebSocketSession, message: WsServerMessage)
    fun remove(roomId: String, session: DefaultWebSocketSession)
}
```

## WebSocket フロー

```
クライアント接続
  → sessions.add(roomId, session)
  → getState() → sendTo(STATE_UPDATE)

クライアント ACTION メッセージ
  → service.performAction()
  → sessions.broadcast(STATE_UPDATE) ← 全クライアントへ

クライアント切断
  → sessions.remove(roomId, session)  // finally ブロックで保証
```
