package com.cardgame.domain.poker

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ────────────────────────────────────────────────────────
// サーバー → クライアント メッセージ
// ────────────────────────────────────────────────────────

/**
 * サーバーからクライアントへ送信する WebSocket メッセージ。
 * `type` フィールドで種別を識別する（`@SerialName` に対応）。
 *
 * 詳細は `docs/requirement/games/texas_holdem/api_spec.md` を参照。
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
     * ゲームを開始する（プリフロップ）。
     *
     * @property smallBlind スモールブラインドのチップ額
     * @property bigBlind ビッグブラインドのチップ額
     */
    @Serializable
    @SerialName("START")
    data class Start(val smallBlind: Int = 5, val bigBlind: Int = 10) : WsClientMessage()

    /**
     * 再戦リクエスト。[GameState.phase] が [GamePhase.FINISHED] の場合のみ有効。
     * サーバー側で RESTART → START をアトミックに処理する。
     *
     * @property smallBlind 次ゲームのスモールブラインド額
     * @property bigBlind 次ゲームのビッグブラインド額
     */
    @Serializable
    @SerialName("RESTART")
    data class Restart(val smallBlind: Int = 5, val bigBlind: Int = 10) : WsClientMessage()

    /** 接続維持用の疎通確認。サーバーは [WsServerMessage.Pong] を返す。 */
    @Serializable
    @SerialName("PING")
    object Ping : WsClientMessage()
}
