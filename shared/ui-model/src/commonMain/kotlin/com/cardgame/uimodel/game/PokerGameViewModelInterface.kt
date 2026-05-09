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
     * ゲームを開始する（WAITING フェーズでのみ有効）。
     *
     * @param smallBlind スモールブラインドのチップ額（デフォルト: 5）
     * @param bigBlind ビッグブラインドのチップ額（デフォルト: 10）
     */
    fun sendStart(smallBlind: Int = 5, bigBlind: Int = 10)

    /**
     * 再戦リクエストを送信し、指定したブラインドでゲームを即座に開始する。
     * RESTART → START を連続送信することで WAITING フェーズを経由せずに再戦できる。
     *
     * @param smallBlind スモールブラインドのチップ額（デフォルト: 前回の値）
     * @param bigBlind ビッグブラインドのチップ額（デフォルト: 前回の値）
     */
    fun sendRestart(smallBlind: Int = 5, bigBlind: Int = 10)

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
