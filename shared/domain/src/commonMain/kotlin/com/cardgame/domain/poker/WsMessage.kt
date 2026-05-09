package com.cardgame.domain.poker

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ────────────────────────────────────────────────────────
// サーバー → クライアント メッセージ
// ────────────────────────────────────────────────────────

/**
 * サーバーからクライアントへ送信する WebSocket メッセージ。
 * `type` フィールドで種別を識別する（`@SerialName` に対応）。
 */
@Serializable
sealed class WsServerMessage {

    /**
     * ゲーム状態の更新通知。アクション処理後に全接続クライアントへブロードキャストされる。
     *
     * @property payload 最新の [GameState]
     */
    @Serializable
    @SerialName("STATE_UPDATE")
    data class StateUpdate(val payload: GameState) : WsServerMessage()

    /**
     * ゲーム終了通知。ショーダウンまたはフォールドによる即時終了時に送信される。
     *
     * @property payload 勝者・手役情報を含む [GameResult]
     */
    @Serializable
    @SerialName("GAME_END")
    data class GameEnd(val payload: GameResult) : WsServerMessage()

    /**
     * エラーメッセージ。無効なアクション等で発生し、送信者のみに届く。
     *
     * @property code エラーコード（例: "NOT_YOUR_TURN"）
     * @property message 人間可読なエラー説明
     */
    @Serializable
    @SerialName("ERROR")
    data class Error(val code: String, val message: String) : WsServerMessage()

    /** PING への応答。 */
    @Serializable
    @SerialName("PONG")
    object Pong : WsServerMessage()

    /**
     * 再戦開始直前に送信される通知。
     * クライアントは受信時に前ゲームの結果（gameResult）をクリアする。
     */
    @Serializable
    @SerialName("GAME_RESET")
    object GameReset : WsServerMessage()

    /**
     * ゲーム開始・再戦の提案通知。提案者が [Propose] を送信した後にブロードキャストされる。
     * 全員が準備完了になるまでこのメッセージで [readyUserIds] が更新される。
     *
     * @property proposerUserId 提案したプレイヤーの userId
     * @property smallBlind 提案されたスモールブラインド額
     * @property bigBlind 提案されたビッグブラインド額
     * @property readyUserIds 「準備完了」を押したプレイヤーの userId リスト
     */
    @Serializable
    @SerialName("PROPOSAL")
    data class Proposal(
        val proposerUserId: String,
        val smallBlind: Int,
        val bigBlind: Int,
        val readyUserIds: List<String>,
    ) : WsServerMessage()

    /**
     * 提案がキャンセルされたことを通知する。
     * クライアントは受信時に proposal・readyUserIds をクリアする。
     */
    @Serializable
    @SerialName("PROPOSAL_CANCELLED")
    object ProposalCancelled : WsServerMessage()

    /**
     * 全員が準備完了になったときに送信されるカウントダウン通知。
     * クライアントはこの秒数からローカルでカウントダウン表示を行う。
     * サーバーも同秒数後に自動でゲームを開始する。
     *
     * @property seconds カウントダウンの秒数（例: 5）
     */
    @Serializable
    @SerialName("COUNTDOWN")
    data class Countdown(val seconds: Int) : WsServerMessage()
}

// ────────────────────────────────────────────────────────
// クライアント → サーバー メッセージ
// ────────────────────────────────────────────────────────

/**
 * クライアントからサーバーへ送信する WebSocket メッセージ。
 */
@Serializable
sealed class WsClientMessage {

    /** 接続後に現在のゲーム状態を要求する。 */
    @Serializable
    @SerialName("JOIN")
    object Join : WsClientMessage()

    /**
     * ゲームアクションを送信する。
     *
     * @property action 実行するアクション（種類と金額）
     */
    @Serializable
    @SerialName("ACTION")
    data class Action(val action: PlayerAction) : WsClientMessage()

    /**
     * ゲーム開始または再戦を提案する。
     * WAITING フェーズ（初回開始）と FINISHED フェーズ（再戦）の両方で使用する。
     * サーバーは全接続プレイヤーへ [WsServerMessage.Proposal] をブロードキャストする。
     *
     * @property smallBlind スモールブラインドのチップ額
     * @property bigBlind ビッグブラインドのチップ額
     */
    @Serializable
    @SerialName("PROPOSE")
    data class Propose(val smallBlind: Int = 5, val bigBlind: Int = 10) : WsClientMessage()

    /**
     * 提案への準備完了を通知する。
     * 全員が送信すると [WsServerMessage.Countdown] が配信され、指定秒後にゲームが開始される。
     */
    @Serializable
    @SerialName("READY")
    object Ready : WsClientMessage()

    /**
     * 現在の提案をキャンセルする。提案が存在しない場合は何もしない。
     * サーバーは全員へ [WsServerMessage.ProposalCancelled] をブロードキャストする。
     */
    @Serializable
    @SerialName("CANCEL_PROPOSE")
    object CancelPropose : WsClientMessage()

    /** 接続維持用の疎通確認。サーバーは [WsServerMessage.Pong] を返す。 */
    @Serializable
    @SerialName("PING")
    object Ping : WsClientMessage()
}
