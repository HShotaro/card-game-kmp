# Texas Hold'em サービスインターフェース

サーバー実装が満たすべきサービス・リポジトリの契約定義。  
実装コードは `docs/server/game/` を参照。

---

## PokerGameService

```kotlin
interface PokerGameService {
    /**
     * 現在のゲーム状態を返す。
     * holeCards は requestUserId 自身のカードのみ含める（他者は空リスト）。
     * ショーダウン時（phase=FINISHED）は全員のカードを含める。
     * @throws NotFoundException ゲームが存在しない場合
     */
    suspend fun getState(roomId: String, requestUserId: String): GameState

    /**
     * プリフロップを開始する。ブラインドを自動支払いし PREFLOP フェーズへ移行。
     * @throws BadRequestException phase が WAITING でない場合、参加者が2人未満の場合
     * @throws IllegalArgumentException bigBlind < smallBlind の場合
     */
    suspend fun startGame(roomId: String, smallBlind: Int, bigBlind: Int): GameState

    /**
     * プレイヤーのアクションを処理する。
     * ラウンド完了時は自動で次フェーズへ進む。
     * フォールドで1人だけ残った場合は FINISHED へ移行しポットを渡す。
     * @throws NotFoundException プレイヤーが存在しない場合
     * @throws BadRequestException 自分のターンでない、無効なアクション の場合
     */
    suspend fun performAction(roomId: String, userId: String, action: PlayerAction): GameState

    /**
     * ゲームをリセットして WAITING に戻す。
     * チップは引き継ぎ、BTN をローテーションし、player_actions を削除する。
     * @throws BadRequestException phase が FINISHED でない場合
     */
    suspend fun restart(roomId: String): GameState
}
```

---

## GameRepository

```kotlin
interface GameRepository {
    suspend fun findByRoomId(roomId: String): Game?
    suspend fun save(game: Game): Game

    // Players
    suspend fun findPlayersByGameId(gameId: String): List<Player>
    suspend fun findPlayerByGameIdAndUserId(gameId: String, userId: String): Player?
    suspend fun savePlayer(player: Player): Player
    suspend fun resetPlayers(gameId: String)  // holeCards/roundBet/isActive/position をリセット

    // PlayerActions
    suspend fun findActionsByGameIdAndPhase(gameId: String, phase: GamePhase): List<PlayerAction>
    suspend fun saveAction(action: PlayerAction): PlayerAction
    suspend fun deleteActionsByGameId(gameId: String)
}
```

---

## CardGame（将来の拡張用）

```kotlin
interface CardGame<S : GameState, A : GameAction> {
    fun initialize(playerIds: List<String>, settings: GameSettings): S
    fun applyAction(state: S, userId: String, action: A): ActionResult<S>
    fun isTerminal(state: S): Boolean
    fun getWinner(state: S): WinResult
}
```
