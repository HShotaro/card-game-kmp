package com.cardgame.domain.poker

/**
 * ゲームデータへのアクセスを抽象化するリポジトリインターフェース。
 *
 * - サーバー側: Exposed + PostgreSQL で実装（`server` モジュール）
 * - クライアント側: WebSocket / HTTP で実装（`shared:data` モジュール）
 */
interface GameRepository {

    /**
     * roomId に対応するゲームエンティティを取得する。
     *
     * @param roomId 対象ルームの識別子
     * @return 見つかった [GameEntity]、存在しない場合は `null`
     */
    suspend fun findGameByRoomId(roomId: String): GameEntity?

    /**
     * ゲームエンティティを永続化する。
     *
     * @param game 保存するゲームエンティティ
     * @return 保存後の [GameEntity]
     */
    suspend fun saveGame(game: GameEntity): GameEntity

    /**
     * ゲームに参加している全プレイヤーを参加順（createdAt 昇順）で取得する。
     *
     * @param gameId 対象ゲームの識別子
     * @return [PlayerEntity] のリスト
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
     * holeCards・roundBet を空/0 に戻し、isActive を `true`、position を `null` にする。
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

// ────────────────────────────────────────────────────────────
// ドメインエンティティ（DB行 / API レスポンスの内部表現）
// ────────────────────────────────────────────────────────────

/**
 * ゲームの内部表現エンティティ。サーバーは DB レコード、クライアントは API レスポンスから生成する。
 *
 * @property id ゲームの一意識別子
 * @property roomId 対応するルームの識別子
 * @property phase 現在のゲームフェーズ
 * @property communityCardsEncoded コミュニティカードのエンコード文字列（例: "SPADE:ACE,HEART:KING"）
 * @property pot ポット合計チップ数
 * @property currentBet 現在の最高ベット額
 * @property currentTurnUserId 現在アクションすべきプレイヤーの userId
 * @property btnUserId BTN プレイヤーの userId
 * @property smallBlind スモールブラインド額
 * @property bigBlind ビッグブラインド額
 */
data class GameEntity(
    val id: String,
    val roomId: String,
    val phase: GamePhase,
    val communityCardsEncoded: String = "",
    val pot: Int = 0,
    val currentBet: Int = 0,
    val currentTurnUserId: String? = null,
    val btnUserId: String? = null,
    val smallBlind: Int = 5,
    val bigBlind: Int = 10,
)

/**
 * プレイヤーの内部表現エンティティ。
 *
 * @property id プレイヤーレコードの一意識別子
 * @property gameId 所属するゲームの識別子
 * @property userId プレイヤーのユーザー識別子
 * @property holeCardsEncoded ホールカードのエンコード文字列（例: "SPADE:ACE,HEART:KING"）
 * @property isActive フォールドしていない場合 `true`
 * @property chips 現在の所持チップ数
 * @property roundBet 現在のベッティングラウンドで支払ったチップ合計
 * @property position ポジション名（WAITING フェーズでは `null`）
 */
data class PlayerEntity(
    val id: String,
    val gameId: String,
    val userId: String,
    val holeCardsEncoded: String = "",
    val isActive: Boolean = true,
    val chips: Int = 1000,
    val roundBet: Int = 0,
    val position: String? = null,
)

/**
 * プレイヤーアクションの内部表現エンティティ。
 *
 * @property id アクションレコードの一意識別子
 * @property gameId 所属するゲームの識別子
 * @property userId アクションを行ったプレイヤーの userId
 * @property phase アクションが発生したゲームフェーズ
 * @property actionType 実行されたアクションの種類
 * @property amount BET / CALL / RAISE 時のチップ額
 */
data class ActionEntity(
    val id: String,
    val gameId: String,
    val userId: String,
    val phase: GamePhase,
    val actionType: ActionType,
    val amount: Int = 0,
)
