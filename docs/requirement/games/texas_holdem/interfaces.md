# Texas Hold'em サービスインターフェース

サーバー実装が満たすべきサービス・リポジトリの契約定義。  
実装コードは `docs/server/game/` を参照。

---

## PokerGameService

```kotlin
interface PokerGameService {

    /**
     * 現在のゲーム状態を返す。
     *
     * holeCards の公開ルール:
     * - [requestUserId] 自身のカードのみ含める
     * - 他プレイヤーのカードは空リストで返す
     * - [GamePhase.FINISHED]（ショーダウン）時のみ全員のカードを含める
     *
     * @param roomId 対象ルームの識別子
     * @param requestUserId 状態を要求するプレイヤーの userId
     * @return 現在の [GameState]
     * @throws NotFoundException roomId に対応するゲームが存在しない場合
     */
    suspend fun getState(roomId: String, requestUserId: String): GameState

    /**
     * プリフロップを開始する。
     *
     * 処理内容:
     * - BTN / SB / BB のポジションを割り当てる
     * - SB・BB のブラインドを自動支払いする（2 人ゲームは BTN が SB を支払う）
     * - 各プレイヤーにホールカード 2 枚を配布する
     * - [GamePhase.PREFLOP] へ遷移し、最初のアクタ（BTN または UTG）にターンをセットする
     *
     * @param roomId 対象ルームの識別子
     * @param smallBlind スモールブラインドのチップ額
     * @param bigBlind ビッグブラインドのチップ額
     * @return 更新後の [GameState]
     * @throws BadRequestException 現在のフェーズが [GamePhase.WAITING] でない場合、または参加者が 2 人未満の場合
     * @throws IllegalArgumentException bigBlind < smallBlind の場合
     */
    suspend fun startGame(roomId: String, smallBlind: Int, bigBlind: Int): GameState

    /**
     * プレイヤーのアクションを処理する。
     *
     * 処理内容:
     * - アクションを検証し、チップとポットを更新する
     * - 全アクティブプレイヤーのアクションが揃いベット額が一致したら自動で次フェーズへ進む
     * - [ActionType.FOLD] でアクティブプレイヤーが 1 人のみになった場合は即時 [GamePhase.FINISHED] へ遷移し、最後の 1 人にポットを渡す
     *
     * @param roomId 対象ルームの識別子
     * @param userId アクションを行うプレイヤーの userId
     * @param action 実行するアクション（種類と金額）
     * @return 更新後の [GameState]
     * @throws NotFoundException userId に対応するプレイヤーが存在しない場合
     * @throws BadRequestException 自分のターンでない場合、またはアクションが無効な場合（例: ベットがあるのに CHECK）
     */
    suspend fun performAction(roomId: String, userId: String, action: PlayerAction): GameState

    /**
     * ゲームをリセットして [GamePhase.WAITING] に戻す。
     *
     * 処理内容:
     * - チップは現在の値を引き継ぐ（リセットしない）
     * - BTN を次のプレイヤーへローテーションする
     * - 全プレイヤーの holeCards / roundBet / isActive / position をリセットする
     * - player_actions を全件削除する（旧アクションによるラウンド完了誤検知を防ぐ）
     *
     * @param roomId 対象ルームの識別子
     * @return リセット後の [GameState]
     * @throws BadRequestException 現在のフェーズが [GamePhase.FINISHED] でない場合
     */
    suspend fun restart(roomId: String): GameState
}
```

---

## GameRepository

```kotlin
interface GameRepository {

    /**
     * roomId に対応するゲームを取得する。
     *
     * @param roomId 対象ルームの識別子
     * @return 見つかった [Game]、存在しない場合は `null`
     */
    suspend fun findByRoomId(roomId: String): Game?

    /**
     * ゲームを永続化する。
     *
     * @param game 保存するゲームエンティティ
     * @return 保存後の [Game]
     */
    suspend fun save(game: Game): Game

    /**
     * ゲームに参加している全プレイヤーを参加順（createdAt 昇順）で取得する。
     *
     * @param gameId 対象ゲームの識別子
     * @return [Player] のリスト
     */
    suspend fun findPlayersByGameId(gameId: String): List<Player>

    /**
     * ゲームと userId からプレイヤーを取得する。
     *
     * @param gameId 対象ゲームの識別子
     * @param userId 対象プレイヤーの userId
     * @return 見つかった [Player]、存在しない場合は `null`
     */
    suspend fun findPlayerByGameIdAndUserId(gameId: String, userId: String): Player?

    /**
     * プレイヤーを永続化する。
     *
     * @param player 保存するプレイヤーエンティティ
     * @return 保存後の [Player]
     */
    suspend fun savePlayer(player: Player): Player

    /**
     * 指定ゲームの全プレイヤーを再戦用にリセットする。
     * holeCards / roundBet を空・0 に戻し、isActive を `true`、position を `null` にする。
     *
     * @param gameId 対象ゲームの識別子
     */
    suspend fun resetPlayers(gameId: String)

    /**
     * 指定ゲーム・フェーズのアクション一覧を取得する。ラウンド完了判定に使用する。
     *
     * @param gameId 対象ゲームの識別子
     * @param phase 対象のゲームフェーズ
     * @return [PlayerAction] のリスト
     */
    suspend fun findActionsByGameIdAndPhase(gameId: String, phase: GamePhase): List<PlayerAction>

    /**
     * アクションを永続化する。
     *
     * @param action 保存するアクションエンティティ
     * @return 保存後の [PlayerAction]
     */
    suspend fun saveAction(action: PlayerAction): PlayerAction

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

## CardGame（将来の拡張用）

```kotlin
/**
 * カードゲームの汎用インターフェース。
 * 新しいカードゲームを追加する際はこのインターフェースを実装する。
 *
 * @param S ゲーム状態の型
 * @param A アクションの型
 */
interface CardGame<S : GameState, A : GameAction> {

    /**
     * ゲームを初期化して開始状態を返す。
     *
     * @param playerIds 参加プレイヤーの userId リスト
     * @param settings ゲーム固有の設定（ブラインド額など）
     * @return 初期化された [S]
     */
    fun initialize(playerIds: List<String>, settings: GameSettings): S

    /**
     * プレイヤーのアクションを適用して新しいゲーム状態を返す。
     *
     * @param state 現在のゲーム状態
     * @param userId アクションを行うプレイヤーの userId
     * @param action 実行するアクション
     * @return アクション結果（新しい状態またはエラー）
     */
    fun applyAction(state: S, userId: String, action: A): ActionResult<S>

    /**
     * ゲームが終了状態かどうかを返す。
     *
     * @param state 現在のゲーム状態
     * @return 終了している場合 `true`
     */
    fun isTerminal(state: S): Boolean

    /**
     * ゲームの勝者を決定する。[isTerminal] が `true` の場合のみ呼び出し可能。
     *
     * @param state 終了状態のゲーム
     * @return 勝者情報を含む [WinResult]
     */
    fun getWinner(state: S): WinResult
}
```
