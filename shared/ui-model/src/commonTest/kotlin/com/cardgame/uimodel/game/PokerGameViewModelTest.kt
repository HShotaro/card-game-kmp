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
 * - sendAction(): FakeRepository に ACTION メッセージが記録される
 * - sendStart(): FakeRepository に START メッセージが記録される
 * - sendRestart(): FakeRepository に RESTART メッセージが記録され gameResult がクリアされる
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
        assertEquals(ActionType.FOLD, (msg as WsClientMessage.Action).action.type)
    }

    @Test
    fun sendAction_raise_recordsAmountCorrectly() = runTest {
        viewModel.sendAction(ActionType.RAISE, 100)
        testDispatcher.scheduler.advanceUntilIdle()

        val msg = fakeRepo.sentMessages.last() as WsClientMessage.Action
        assertEquals(ActionType.RAISE, msg.action.type)
        assertEquals(100, msg.action.amount)
    }

    // ─── sendStart ────────────────────────────────────────────────────────────

    @Test
    fun sendStart_recordsStartMessage() = runTest {
        viewModel.sendStart(5, 10)
        testDispatcher.scheduler.advanceUntilIdle()

        val msg = fakeRepo.sentMessages.last()
        assertTrue(msg is WsClientMessage.Start)
        assertEquals(5, (msg as WsClientMessage.Start).smallBlind)
        assertEquals(10, msg.bigBlind)
    }

    // ─── sendRestart ──────────────────────────────────────────────────────────

    @Test
    fun sendRestart_recordsRestartAndClearsGameResult() = runTest {
        // 先に gameResult をセット
        fakeRepo.emit(WsServerMessage.GameEnd(GameResult("user-123", "ワンペア", emptyList())))
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.sendRestart(smallBlind = 5, bigBlind = 10)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(fakeRepo.sentMessages.any { it is WsClientMessage.Restart })
        assertTrue(fakeRepo.sentMessages.any { it is WsClientMessage.Start })
        assertNull(viewModel.uiState.value.gameResult)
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
        PlayerState("user-123", emptyList(), true, 990, 10, "BTN"),
        PlayerState("user-456", emptyList(), true, 995, 5, "BB"),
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
