package com.cardgame.uimodel.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardgame.domain.auth.TokenStorage
import com.cardgame.domain.poker.ActionType
import com.cardgame.domain.poker.ClientGameRepository
import com.cardgame.domain.poker.PlayerAction
import com.cardgame.domain.poker.WsClientMessage
import com.cardgame.domain.poker.WsServerMessage
import com.cardgame.uimodel.navigation.AppNavigator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ポーカーゲーム画面の ViewModel。
 * WebSocket の接続・切断・メッセージ送受信を管理し、[PokerGameUiState] を更新する。
 * Koin の `parametersOf(roomId)` で注入する。
 *
 * @param roomId 参加しているルームの識別子
 * @param gameRepository ゲーム WebSocket / REST リポジトリ
 * @param tokenStorage JWT トークン・userId の永続化ストレージ
 * @param appNavigator アプリ全体のナビゲーション管理
 */
class PokerGameViewModel(
    private val roomId: String,
    private val gameRepository: ClientGameRepository,
    private val tokenStorage: TokenStorage,
    private val appNavigator: AppNavigator,
) : ViewModel(), PokerGameViewModelInterface {

    private val _uiState = MutableStateFlow(
        PokerGameUiState(myUserId = tokenStorage.getUserId() ?: "")
    )
    override val uiState: StateFlow<PokerGameUiState> = _uiState.asStateFlow()

    /** 現在実行中の WebSocket 受信 Job。二重接続を防ぐために使用する。 */
    private var connectJob: Job? = null

    /**
     * WebSocket に接続してゲーム状態の受信を開始する。
     * 既に接続中の場合は前の Job をキャンセルしてから再接続する。
     * [WsClient][com.cardgame.network.WsClient] が接続確立後に自動で JOIN を送信するため、
     * 呼び出し元は追加メッセージを送る必要がない。
     */
    override fun connect() {
        connectJob?.cancel()
        val token = tokenStorage.getToken() ?: run {
            _uiState.update { it.copy(error = "ログインが必要です") }
            return
        }
        _uiState.update { it.copy(isConnecting = true, error = null) }
        connectJob = viewModelScope.launch {
            gameRepository.observeGame(roomId, token).collect { msg ->
                handleServerMessage(msg)
            }
        }
    }

    override fun disconnect() {
        viewModelScope.launch { gameRepository.disconnect(roomId) }
    }

    override fun sendAction(type: ActionType, amount: Int) {
        viewModelScope.launch {
            gameRepository.sendMessage(roomId, WsClientMessage.Action(PlayerAction(type, amount)))
        }
    }

    override fun sendStart(smallBlind: Int, bigBlind: Int) {
        viewModelScope.launch {
            gameRepository.sendMessage(roomId, WsClientMessage.Start(smallBlind, bigBlind))
        }
    }

    override fun sendRestart(smallBlind: Int, bigBlind: Int) {
        viewModelScope.launch {
            gameRepository.sendMessage(roomId, WsClientMessage.Restart(smallBlind, bigBlind))
        }
    }

    override fun onBetAmountChange(value: String) {
        _uiState.update { it.copy(betAmountInput = value) }
    }

    override fun navigateToRooms() {
        disconnect()
        appNavigator.navigateToRooms()
    }

    override fun onCleared() {
        super.onCleared()
        disconnect()
    }

    private fun handleServerMessage(msg: WsServerMessage) {
        when (msg) {
            is WsServerMessage.StateUpdate -> _uiState.update {
                it.copy(gameState = msg.payload, isConnecting = false, error = null)
            }
            is WsServerMessage.GameEnd -> _uiState.update {
                it.copy(gameResult = msg.payload, isConnecting = false)
            }
            is WsServerMessage.GameReset -> _uiState.update {
                it.copy(gameResult = null)
            }
            is WsServerMessage.Error -> {
                // フェーズ遷移中の競合エラーは表示しない
                val isTransitionError = msg.message.contains("Game already started") ||
                        msg.message.contains("game is not finished yet", ignoreCase = true)
                if (!isTransitionError) {
                    _uiState.update { it.copy(error = msg.message) }
                }
            }
            else -> Unit
        }
    }
}
