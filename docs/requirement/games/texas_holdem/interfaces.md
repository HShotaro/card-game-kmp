# Texas Hold'em サービスインターフェース

## アーキテクチャ方針

```
shared:domain (commonMain)
├── GameRepository interface  ← サーバー(Exposed) / クライアント(Ktor) 双方が実装
├── GameEntity / PlayerEntity / ActionEntity  ← 内部表現エンティティ
└── PokerGameLogic / HandEvaluator  ← 純粋ロジック（共有）

server (JVM only)
└── PokerGameService + PokerGameServiceImpl  ← 権威ゲームロジック

shared:data (commonMain)  ← 次フェーズ実装
└── GameRepositoryImpl (Ktor/WebSocket ベース)
```

---

## GameRepository（shared:domain）

`docs/requirement/games/texas_holdem/interfaces.md` の契約定義。  
サーバーは `GameRepositoryImpl`（Exposed）、クライアントは `GameRepositoryImpl`（Ktor）で実装する。

```kotlin
interface GameRepository {

    /**
     * roomId に対応するゲームエンティティを取得する。
     *
     * @param roomId 対象ルームの識別子
     * @return 見つかった [GameEntity]、存在しない場合は `null`
     */
    suspend fun findGameByRoomId(roomId: String): GameEntity?

    /**
     * ゲームエンティティを永続化する（存在すれば更新、なければ挿入）。
     *
     * @param game 保存するゲームエンティティ
     * @return 保存後の [GameEntity]
     */
    suspend fun saveGame(game: GameEntity): GameEntity

    /**
     * ゲームに参加している全プレイヤーを参加順（createdAt 昇順）で取得する。
     *
     * @param gameId 対象ゲームの識別子
     * @return [PlayerEntity] のリスト（空の場合は空リスト）
     */
    suspend fun findPlayersByGameId(gameId: String): List<PlayerEntity>

    /**
     * ゲームと userId からプレイヤーエンティティを取得する。
     *
     * @param gameId 対象ゲームの識別子
     * @param userId 対象プレイヤーの userId
     * @return 見つかった [PlayerEntity]、存在しない場合は `null`
     */
    suspend fun findPlayerByGameIdAndUserId(gameId: String, userId: String): PlayerEntity?

    /**
     * プレイヤーエンティティを永続化する。
     *
     * @param player 保存するプレイヤーエンティティ
     * @return 保存後の [PlayerEntity]
     */
    suspend fun savePlayer(player: PlayerEntity): PlayerEntity

    /**
     * 指定ゲームの全プレイヤーを再戦用にリセットする。
     * holeCardsEncoded / roundBet を空/0、isActive を `true`、position を `null` にする。
     *
     * @param gameId 対象ゲームの識別子
     */
    suspend fun resetPlayers(gameId: String)

    /**
     * 指定ゲーム・フェーズのアクション一覧を取得する。ラウンド完了判定に使用する。
     *
     * @param gameId 対象ゲームの識別子
     * @param phase 対象のゲームフェーズ
     * @return [ActionEntity] のリスト
     */
    suspend fun findActionsByGameIdAndPhase(gameId: String, phase: GamePhase): List<ActionEntity>

    /**
     * アクションエンティティを永続化する。
     *
     * @param action 保存するアクションエンティティ
     * @return 保存後の [ActionEntity]
     */
    suspend fun saveAction(action: ActionEntity): ActionEntity

    /**
     * 指定ゲームの全アクションを削除する。
     * 再戦時に旧アクションによるラウンド完了誤検知を防ぐために呼び出す。
     *
     * @param gameId 対象ゲームの識別子
     */
    suspend fun deleteActionsByGameId(gameId: String)
}
```

---

## PokerGameService（server）

サーバー側のみに存在するサービス。権威ゲームロジックを提供する。

```kotlin
interface PokerGameService {

    /**
     * 現在のゲーム状態を返す。
     * holeCards は requestUserId 自身のカードのみ含める（他は空リスト）。
     * [GamePhase.FINISHED] 時のみ全員のカードを返す。
     *
     * @param roomId 対象ルームの識別子
     * @param requestUserId 状態を要求するプレイヤーの userId
     * @return 現在の [GameState]
     * @throws IllegalStateException ゲームが存在しない場合
     */
    suspend fun getState(roomId: String, requestUserId: String): GameState

    /**
     * プリフロップを開始する。BTN/SB/BB を割り当て、ブラインドを自動支払いする。
     *
     * @param roomId 対象ルームの識別子
     * @param smallBlind スモールブラインドのチップ額
     * @param bigBlind ビッグブラインドのチップ額（>= smallBlind）
     * @return 更新後の [GameState]
     * @throws IllegalStateException フェーズが WAITING でない、または参加者が2人未満の場合
     * @throws IllegalArgumentException bigBlind < smallBlind の場合
     */
    suspend fun startGame(roomId: String, smallBlind: Int, bigBlind: Int): GameState

    /**
     * プレイヤーのアクションを処理する。
     * ラウンド完了時は自動で次フェーズへ進む。1人残りで即時 FINISHED。
     *
     * @param roomId 対象ルームの識別子
     * @param userId アクションを行うプレイヤーの userId
     * @param action 実行するアクション
     * @return 更新後の [GameState]
     * @throws IllegalStateException 自分のターンでない、無効なアクションの場合
     */
    suspend fun performAction(roomId: String, userId: String, action: PlayerAction): GameState

    /**
     * ゲームをリセットして WAITING に戻す。チップ引き継ぎ、BTN ローテーション、actions 削除を行う。
     *
     * @param roomId 対象ルームの識別子
     * @return リセット後の [GameState]
     * @throws IllegalStateException フェーズが FINISHED でない場合
     */
    suspend fun restart(roomId: String): GameState
}
```

---

## CardGame（将来の拡張用）

```kotlin
/**
 * カードゲームの汎用インターフェース。新しいゲームはこれを実装する。
 *
 * @param S ゲーム状態の型
 * @param A アクションの型
 */
interface CardGame<S : GameState, A : GameAction> {

    /**
     * ゲームを初期化して開始状態を返す。
     *
     * @param playerIds 参加プレイヤーの userId リスト
     * @param settings ゲーム固有の設定
     * @return 初期化された [S]
     */
    fun initialize(playerIds: List<String>, settings: GameSettings): S

    /**
     * アクションを適用して新しい状態を返す。
     *
     * @param state 現在のゲーム状態
     * @param userId アクションを行うプレイヤーの userId
     * @param action 実行するアクション
     * @return アクション結果
     */
    fun applyAction(state: S, userId: String, action: A): ActionResult<S>

    /** ゲームが終了状態かどうかを返す。 */
    fun isTerminal(state: S): Boolean

    /**
     * 勝者を決定する。[isTerminal] が `true` の場合のみ呼び出し可能。
     *
     * @param state 終了状態のゲーム
     * @return 勝者情報
     */
    fun getWinner(state: S): WinResult
}
```
