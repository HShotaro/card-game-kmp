package com.cardgame.uimodel.game

import com.cardgame.domain.poker.ActionType
import kotlinx.coroutines.flow.StateFlow

/**
 * ポーカーゲーム ViewModel の iOS Interop 用インターフェース。
 * Android / Web は [PokerGameViewModel] を直接利用する。
 * 画面遷移は [com.cardgame.uimodel.navigation.AppNavigator] が管理する。
 */
interface PokerGameViewModelInterface {

    /** 現在の UI 状態 */
    val uiState: StateFlow<PokerGameUiState>

    /**
     * WebSocket に接続し、ゲーム状態の受信を開始する。
     * 画面表示時（`onAppear` / `LaunchedEffect`）に呼び出す。
     */
    fun connect()

    /**
     * WebSocket を正常切断する。
     * 画面非表示時（`onDisappear` / `DisposableEffect`）に呼び出す。
     */
    fun disconnect()

    /**
     * アクションをサーバーへ送信する。
     * [PokerGameUiState.gameState] の `currentTurnUserId == myUserId` のときのみ呼び出すこと。
     *
     * @param type アクションの種類（FOLD / CHECK / CALL / BET / RAISE）
     * @param amount BET / RAISE 時のチップ額。それ以外は無視される
     */
    fun sendAction(type: ActionType, amount: Int = 0)

    /**
     * ゲーム開始または再戦を提案する。
     * WAITING フェーズ（初回）と FINISHED フェーズ（再戦）の両方で使用する。
     * サーバーが全接続プレイヤーへ [WsServerMessage.Proposal] をブロードキャストする。
     *
     * @param smallBlind スモールブラインドのチップ額（デフォルト: 前回の値）
     * @param bigBlind ビッグブラインドのチップ額（デフォルト: 前回の値）
     */
    fun sendPropose(smallBlind: Int = 5, bigBlind: Int = 10)

    /**
     * 提案への準備完了を通知する。
     * 全員が送信すると [WsServerMessage.Countdown] が届き、指定秒後にゲームが自動開始される。
     */
    fun sendReady()

    /**
     * 現在の提案をキャンセルする。
     * サーバーが全員へ [WsServerMessage.ProposalCancelled] をブロードキャストする。
     */
    fun sendCancelPropose()

    /**
     * BET / RAISE ダイアログのチップ額入力値を更新する。
     *
     * @param value 入力された文字列
     */
    fun onBetAmountChange(value: String)

    /**
     * ロビー（ルーム一覧）へ遷移する。
     * [com.cardgame.uimodel.navigation.AppNavigator.navigateToRooms] を呼び出す。
     */
    fun navigateToRooms()
}
