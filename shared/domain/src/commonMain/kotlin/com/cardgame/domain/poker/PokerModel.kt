package com.cardgame.domain.poker

import com.cardgame.domain.card.Card
import kotlinx.serialization.Serializable

/**
 * テキサスホールデムのゲームフェーズを表す列挙型。
 * WAITING → PREFLOP → FLOP → TURN → RIVER → FINISHED の順に遷移する。
 */
@Serializable
enum class GamePhase {
    /** プレイヤー参加待機中 */
    WAITING,
    /** ホールカード配布済み・1回目のベッティングラウンド */
    PREFLOP,
    /** コミュニティカード 3 枚公開・2回目のベッティングラウンド */
    FLOP,
    /** コミュニティカード 4 枚目公開・3回目のベッティングラウンド */
    TURN,
    /** コミュニティカード 5 枚目公開・最終ベッティングラウンド */
    RIVER,
    /** ショーダウン完了・勝者確定済み */
    FINISHED
}

/**
 * プレイヤーが選択できるベッティングアクションの種類。
 */
@Serializable
enum class ActionType {
    /** 手札を放棄してポットへの権利を失う */
    FOLD,
    /** ベットなしでターンをパスする（currentBet が自分の roundBet 以下の場合のみ可） */
    CHECK,
    /** 現在のベット額に合わせてチップを支払う */
    CALL,
    /** 新たにベット額を設定する（currentBet = 0 の場合のみ可） */
    BET,
    /** 現在のベット額を上回る額に引き上げる */
    RAISE
}

/**
 * ゲーム内の各プレイヤーの状態スナップショット。
 *
 * @property userId プレイヤーの識別子（JWT の subject と一致）
 * @property username 表示用のユーザー名
 * @property holeCards プレイヤーのホールカード。他プレイヤーには空リストで返される（ショーダウン時を除く）
 * @property isActive フォールドしていない場合 `true`
 * @property chips 現在の所持チップ数
 * @property roundBet 現在のベッティングラウンドで支払ったチップ合計
 * @property position ポジション名（BTN / SB / BB / UTG など）。WAITING フェーズでは `null`
 */
@Serializable
data class PlayerState(
    val userId: String,
    val username: String = "",
    val holeCards: List<Card>,
    val isActive: Boolean,
    val chips: Int,
    val roundBet: Int,
    val position: String?,
)

/**
 * ゲーム全体の現在状態。WebSocket の STATE_UPDATE メッセージのペイロードとしても使用される。
 *
 * @property gameId ゲームの一意識別子
 * @property roomId 対応するルームの識別子
 * @property phase 現在のゲームフェーズ
 * @property communityCards 公開済みのコミュニティカード（0〜5 枚）
 * @property pot 現在のポット合計チップ数
 * @property currentBet 現在のベッティングラウンドでの最高ベット額
 * @property currentTurnUserId 現在アクションを求められているプレイヤーの userId。ゲーム未開始または終了時は `null`
 * @property smallBlind スモールブラインドのチップ額
 * @property bigBlind ビッグブラインドのチップ額
 * @property players 全プレイヤーの状態リスト（参加順）
 */
@Serializable
data class GameState(
    val gameId: String,
    val roomId: String,
    val phase: GamePhase,
    val communityCards: List<Card>,
    val pot: Int,
    val currentBet: Int,
    val currentTurnUserId: String?,
    val smallBlind: Int,
    val bigBlind: Int,
    val players: List<PlayerState>,
)

/**
 * プレイヤーが送信するアクションリクエスト。
 *
 * @property type アクションの種類
 * @property amount BET / RAISE 時のチップ額。CHECK / CALL / FOLD では無視される
 */
@Serializable
data class PlayerAction(
    val type: ActionType,
    val amount: Int = 0,
)

/**
 * ゲーム終了時の結果。WebSocket の GAME_END メッセージのペイロードとして使用される。
 *
 * @property winnerId 勝者プレイヤーの userId
 * @property handRank 勝者の手役名（例: "ワンペア"）。フォールドによる勝利の場合は "相手のフォールド"
 * @property bestCards 勝者のベスト 5 枚。フォールド勝利の場合は空リスト
 */
@Serializable
data class GameResult(
    val winnerId: String,
    val handRank: String,
    val bestCards: List<Card>,
)
