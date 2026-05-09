package com.cardgame.uimodel.game

import com.cardgame.domain.poker.GameResult
import com.cardgame.domain.poker.GameState

/**
 * ポーカーゲーム画面の UI 状態。
 * 画面遷移は [com.cardgame.uimodel.navigation.AppNavigator] が管理するため、この状態には含まない。
 *
 * @property gameState 最新のゲーム状態。WebSocket の STATE_UPDATE 受信前は `null`
 * @property gameResult ゲーム終了時の結果（GAME_END 受信後に設定）。未終了または再戦リセット後は `null`
 * @property isConnecting WebSocket 接続中かつ初回 STATE_UPDATE 未受信の場合 `true`
 * @property error サーバーエラーまたはネットワークエラーのメッセージ。`null` = エラーなし
 * @property betAmountInput BET / RAISE ダイアログの入力値。整数文字列で保持し View 側で変換する
 * @property myUserId ログイン中のユーザー ID（JWT `sub`）。`currentTurnUserId` との比較で自分のターンを判定する
 */
data class PokerGameUiState(
    val gameState: GameState? = null,
    val gameResult: GameResult? = null,
    val isConnecting: Boolean = true,
    val error: String? = null,
    val betAmountInput: String = "",
    val myUserId: String = "",
)
