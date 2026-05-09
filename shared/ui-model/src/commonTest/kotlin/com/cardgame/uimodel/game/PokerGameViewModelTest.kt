package com.cardgame.uimodel.game

import com.cardgame.domain.auth.TokenStorage
import com.cardgame.domain.card.Card
import com.cardgame.domain.card.Rank
import com.cardgame.domain.card.Suit
import com.cardgame.domain.poker.ActionType
import com.cardgame.domain.poker.ClientGameRepository
import com.cardgame.domain.poker.GamePhase
import com.cardgame.domain.poker.GameResult
import com.cardgame.domain.poker.GameState
import com.cardgame.domain.poker.PlayerAction
import com.cardgame.domain.poker.PlayerState
import com.cardgame.domain.poker.WsClientMessage
import com.cardgame.domain.poker.WsServerMessage
import com.cardgame.uimodel.navigation.AppNavigator
import com.cardgame.uimodel.navigation.AppScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * [PokerGameViewModel] のユニットテスト。
 *
 * **テスト観点:**
 * - connect(): isConnecting=true → STATE_UPDATE 受信後 gameState 更新・isConnecting=false
 * - connect(): GAME_END 受信後 gameResult 更新
 * - connect(): ERROR 受信後 error 設定
 * - connect(): STATE_UPDATE 受信で error がクリアされる
 * - sendAction(): FakeRepository に ACTION メッセージが記録される
 * - sendStart(): FakeRepository に START メッセージが記録される
 * - sendCancelPropose(): FakeRepository に CancelPropose メッセージが記録される
 * - PROPOSAL_CANCELLED 受信: proposal・readyUserIds がクリアされる
 * - PROPOSAL_CANCELLED 受信: gameState は保持される
 * - GAME_RESET 受信: gameResult がクリアされる（ゲーム開始直前のサーバーシグナル）
 * - GAME_RESET 受信: gameResult のみクリアされ他の状態は保持される
 * - エラーフィルタ: "Game already started" は error にセットされない
 * - エラーフィルタ: "game is not finished yet" は error にセットされない
 * - エラーフィルタ: 人数不足エラーは error にセットされる（フィルタ対象外）
 * - gameResult は STATE_UPDATE だけではクリアされない（GAME_RESET が必要）
 * - onBetAmountChange(): betAmountInput が更新される
 * - navigateToRooms(): AppNavigator が Rooms 画面へ遷移する
 * - disconnect(): FakeRepository の disconnect が呼ばれる
 * - myUserId: TokenStorage.getUserId() の値が UiState に反映される
 * - connect(): トークン未保存時は error が設定される
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PokerGameViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeGameRepository
    private lateinit var fakeStorage: FakeTokenStorage
    private lateinit var appNavigator: AppNavigator
    private lateinit var viewModel: PokerGameViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeGameRepository()
        fakeStorage = FakeTokenStorage()
        appNavigator = AppNavigator()
        viewModel = PokerGameViewModel("room-1", fakeRepo, fakeStorage, appNavigator)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ─── myUserId ─────────────────────────────────────────────────────────────

    @Test
    fun myUserId_reflectsTokenStorage() {
        assertEquals("user-123", viewModel.uiState.value.myUserId)
    }

    // ─── connect ──────────────────────────────────────────────────────────────

    @Test
    fun connect_setsIsConnectingTrue() = runTest {
        viewModel.connect()
        assertTrue(viewModel.uiState.value.isConnecting)
    }

    @Test
    fun connect_stateUpdate_updatesGameStateAndClearsConnecting() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.StateUpdate(sampleGameState))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(sampleGameState, viewModel.uiState.value.gameState)
        assertFalse(viewModel.uiState.value.isConnecting)
    }

    @Test
    fun connect_gameEnd_updatesGameResult() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        val result = GameResult("user-123", "ワンペア", emptyList())
        fakeRepo.emit(WsServerMessage.GameEnd(result))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(result, viewModel.uiState.value.gameResult)
        assertFalse(viewModel.uiState.value.isConnecting)
    }

    @Test
    fun connect_error_setsErrorMessage() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Error("NOT_YOUR_TURN", "今はあなたのターンではありません"))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("今はあなたのターンではありません", viewModel.uiState.value.error)
    }

    @Test
    fun connect_noToken_setsError() = runTest {
        fakeStorage = FakeTokenStorage(token = null)
        viewModel = PokerGameViewModel("room-1", fakeRepo, fakeStorage, appNavigator)

        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.error)
    }

    // ─── sendAction ───────────────────────────────────────────────────────────

    @Test
    fun sendAction_fold_recordsMessage() = runTest {
        viewModel.sendAction(ActionType.FOLD)
        testDispatcher.scheduler.advanceUntilIdle()

        val msg = fakeRepo.sentMessages.last()
        assertTrue(msg is WsClientMessage.Action)
        assertEquals(ActionType.FOLD, msg.action.type)
    }

    @Test
    fun sendAction_raise_recordsAmountCorrectly() = runTest {
        viewModel.sendAction(ActionType.RAISE, 100)
        testDispatcher.scheduler.advanceUntilIdle()

        val msg = fakeRepo.sentMessages.last() as WsClientMessage.Action
        assertEquals(ActionType.RAISE, msg.action.type)
        assertEquals(100, msg.action.amount)
    }

    // ─── sendPropose ──────────────────────────────────────────────────────────

    @Test
    fun sendPropose_recordsProposeMessage() = runTest {
        viewModel.sendPropose(5, 10)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, fakeRepo.sentMessages.size)
        val msg = fakeRepo.sentMessages.first()
        assertTrue(msg is WsClientMessage.Propose)
        assertEquals(5, msg.smallBlind)
        assertEquals(10, msg.bigBlind)
    }

    @Test
    fun sendPropose_doesNotClearGameResultLocally() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.GameEnd(GameResult("user-123", "ワンペア", emptyList())))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.gameResult)

        // sendPropose はローカルで gameResult をクリアしない（GAME_RESET シグナルを待つ）
        viewModel.sendPropose(smallBlind = 5, bigBlind = 10)
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.gameResult)
    }

    // ─── sendReady ────────────────────────────────────────────────────────────

    @Test
    fun sendReady_recordsReadyMessage() = runTest {
        viewModel.sendReady()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(fakeRepo.sentMessages.any { it is WsClientMessage.Ready })
    }

    // ─── sendCancelPropose ────────────────────────────────────────────────────

    @Test
    fun sendCancelPropose_recordsCancelProposeMessage() = runTest {
        viewModel.sendCancelPropose()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(fakeRepo.sentMessages.any { it is WsClientMessage.CancelPropose })
    }

    // ─── PROPOSAL 受信 ───────────────────────────────────────────────────────

    @Test
    fun proposal_received_setsProposalAndReadyUserIds() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Proposal("user-456", 5, 10, listOf("user-456")))
        testDispatcher.scheduler.advanceUntilIdle()

        val state    = viewModel.uiState.value
        val proposal = state.proposal
        assertNotNull(proposal)
        assertEquals("user-456", proposal.proposerUserId)
        assertEquals(5, proposal.smallBlind)
        assertEquals(10, proposal.bigBlind)
        assertEquals(listOf("user-456"), state.readyUserIds)
        assertNull(state.error)
    }

    @Test
    fun proposal_stateUpdateToPreflopClearsProposal() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Proposal("user-456", 5, 10, emptyList()))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.proposal)

        // PREFLOP に遷移したら提案がクリアされる
        fakeRepo.emit(WsServerMessage.StateUpdate(sampleGameState))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNull(viewModel.uiState.value.proposal)
        assertTrue(viewModel.uiState.value.readyUserIds.isEmpty())
    }

    // ─── PROPOSAL_CANCELLED 受信 ─────────────────────────────────────────────

    @Test
    fun proposalCancelled_clearsProposalAndReadyUserIds() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        // 提案をセット
        fakeRepo.emit(WsServerMessage.Proposal("user-456", 5, 10, listOf("user-456")))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.proposal)
        assertTrue(viewModel.uiState.value.readyUserIds.isNotEmpty())

        // PROPOSAL_CANCELLED 受信でクリアされる
        fakeRepo.emit(WsServerMessage.ProposalCancelled)
        testDispatcher.scheduler.advanceUntilIdle()
        assertNull(viewModel.uiState.value.proposal)
        assertTrue(viewModel.uiState.value.readyUserIds.isEmpty())
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun proposalCancelled_preservesGameState() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.StateUpdate(sampleGameState))
        fakeRepo.emit(WsServerMessage.Proposal("user-456", 5, 10, listOf("user-456")))
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.ProposalCancelled)
        testDispatcher.scheduler.advanceUntilIdle()

        // proposal のみクリア、gameState は保持される
        assertNull(viewModel.uiState.value.proposal)
        assertNotNull(viewModel.uiState.value.gameState)
    }

    // ─── COUNTDOWN 受信 ──────────────────────────────────────────────────────

    @Test
    fun countdown_received_setsCountdownSeconds() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Countdown(5))
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.countdownSeconds)
    }

    @Test
    fun countdown_stateUpdateToPreflopClearsCountdown() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Countdown(5))
        testDispatcher.scheduler.advanceUntilIdle()

        // PREFLOP に遷移したらカウントダウンがクリアされる
        fakeRepo.emit(WsServerMessage.StateUpdate(sampleGameState))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNull(viewModel.uiState.value.countdownSeconds)
    }

    // ─── STATE_UPDATE でエラーがクリアされる ──────────────────────────────────

    @Test
    fun connect_stateUpdate_clearsError() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Error("INVALID_ACTION", "何かのエラー"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.error)

        fakeRepo.emit(WsServerMessage.StateUpdate(sampleGameState))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNull(viewModel.uiState.value.error)
    }

    // ─── GAME_RESET ───────────────────────────────────────────────────────────

    @Test
    fun gameReset_clearsGameResult() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        // connect 後に gameResult をセット
        fakeRepo.emit(WsServerMessage.GameEnd(GameResult("user-123", "ワンペア", emptyList())))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.gameResult)

        // GAME_RESET 受信でクリアされる
        fakeRepo.emit(WsServerMessage.GameReset)
        testDispatcher.scheduler.advanceUntilIdle()
        assertNull(viewModel.uiState.value.gameResult)
    }

    @Test
    fun gameReset_preservesOtherState() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.StateUpdate(sampleGameState))
        fakeRepo.emit(WsServerMessage.GameEnd(GameResult("user-123", "ワンペア", emptyList())))
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.GameReset)
        testDispatcher.scheduler.advanceUntilIdle()

        // gameResult のみクリア、gameState・myUserId は保持
        assertNull(viewModel.uiState.value.gameResult)
        assertNotNull(viewModel.uiState.value.gameState)
        assertEquals("user-123", viewModel.uiState.value.myUserId)
    }

    @Test
    fun stateUpdate_doesNotClearGameResultAlone() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        // connect 後に gameResult をセット
        fakeRepo.emit(WsServerMessage.GameEnd(GameResult("user-123", "ワンペア", emptyList())))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.gameResult)

        // FINISHED 状態の STATE_UPDATE では gameResult はクリアされない
        val finishedState = sampleGameState.copy(phase = GamePhase.FINISHED)
        fakeRepo.emit(WsServerMessage.StateUpdate(finishedState))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.gameResult)
    }

    // ─── エラーフィルタ ───────────────────────────────────────────────────────

    @Test
    fun error_gameAlreadyStarted_isSuppressed() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Error("INVALID_ACTION", "Game already started: PREFLOP"))
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun error_gameNotFinishedYet_isSuppressed() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Error("INVALID_ACTION", "Game is not finished yet"))
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun error_insufficientPlayers_isShown() = runTest {
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emit(WsServerMessage.Error("INVALID_ACTION", "対戦には2人以上の接続が必要です（現在: 1人）"))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("対戦には2人以上の接続が必要です（現在: 1人）", viewModel.uiState.value.error)
    }

    // ─── onBetAmountChange ────────────────────────────────────────────────────

    @Test
    fun onBetAmountChange_updatesBetAmountInput() {
        viewModel.onBetAmountChange("200")
        assertEquals("200", viewModel.uiState.value.betAmountInput)
    }

    // ─── navigateToRooms ──────────────────────────────────────────────────────

    @Test
    fun navigateToRooms_navigatesToRoomsScreen() = runTest {
        viewModel.navigateToRooms()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(AppScreen.Rooms, appNavigator.currentScreen.value)
    }

    // ─── disconnect ───────────────────────────────────────────────────────────

    @Test
    fun disconnect_callsRepositoryDisconnect() = runTest {
        viewModel.disconnect()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(fakeRepo.disconnectCalled)
    }
}

// ─── サンプルデータ ────────────────────────────────────────────────────────────

private val sampleGameState = GameState(
    gameId = "game-1",
    roomId = "room-1",
    phase = GamePhase.PREFLOP,
    communityCards = emptyList(),
    pot = 15,
    currentBet = 10,
    currentTurnUserId = "user-123",
    smallBlind = 5,
    bigBlind = 10,
    players = listOf(
        PlayerState(userId = "user-123", username = "alice", holeCards = emptyList(), isActive = true, chips = 990, roundBet = 10, position = "BTN"),
        PlayerState(userId = "user-456", username = "bob",   holeCards = emptyList(), isActive = true, chips = 995, roundBet = 5,  position = "BB"),
    ),
)

// ─── Fake 実装 ────────────────────────────────────────────────────────────────

private class FakeGameRepository : ClientGameRepository {
    private val messageFlow = MutableSharedFlow<WsServerMessage>(extraBufferCapacity = 16)
    val sentMessages = mutableListOf<WsClientMessage>()
    var disconnectCalled = false

    suspend fun emit(msg: WsServerMessage) = messageFlow.emit(msg)

    override suspend fun getGameState(roomId: String, token: String): GameState? = null

    override fun observeGame(roomId: String, token: String): Flow<WsServerMessage> = messageFlow

    override suspend fun sendMessage(roomId: String, msg: WsClientMessage) {
        sentMessages.add(msg)
    }

    override suspend fun disconnect(roomId: String) {
        disconnectCalled = true
    }
}

private class FakeTokenStorage(
    private val token: String? = "fake-token",
    private val userId: String? = "user-123",
) : TokenStorage {
    override fun getToken(): String? = token
    override fun saveToken(token: String) {}
    override fun getUsername(): String? = "alice"
    override fun saveUsername(username: String) {}
    override fun getUserId(): String? = userId
    override fun saveUserId(userId: String) {}
    override fun clear() {}
}
