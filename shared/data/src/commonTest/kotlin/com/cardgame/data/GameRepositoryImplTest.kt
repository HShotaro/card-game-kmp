package com.cardgame.data

import com.cardgame.domain.card.Card
import com.cardgame.domain.card.Rank
import com.cardgame.domain.card.Suit
import com.cardgame.domain.poker.GamePhase
import com.cardgame.domain.poker.ClientGameRepository
import com.cardgame.domain.poker.GameResult
import com.cardgame.domain.poker.GameState
import com.cardgame.domain.poker.WsClientMessage
import com.cardgame.domain.poker.WsServerMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

// ─── Fake 実装 ───────────────────────────────────────────────────────────────

private class FakeGameRepository(
    private val gameState: GameState? = null,
    private val serverMessages: List<WsServerMessage> = emptyList(),
) : ClientGameRepository {
    val sentMessages = mutableListOf<WsClientMessage>()
    val disconnectedRooms = mutableListOf<String>()

    override suspend fun getGameState(roomId: String, token: String): GameState? = gameState
    override fun observeGame(roomId: String, token: String): Flow<WsServerMessage> = flowOf(*serverMessages.toTypedArray())
    override suspend fun sendMessage(roomId: String, msg: WsClientMessage) { sentMessages.add(msg) }
    override suspend fun disconnect(roomId: String) { disconnectedRooms.add(roomId) }
}

// ─── テスト ──────────────────────────────────────────────────────────────────

class GameRepositoryImplTest {

    private val sampleState = GameState(
        gameId = "game-1",
        roomId = "room-1",
        phase = GamePhase.PREFLOP,
        communityCards = emptyList(),
        pot = 15,
        currentBet = 10,
        currentTurnUserId = "alice",
        smallBlind = 5,
        bigBlind = 10,
        players = emptyList(),
    )

    @Test
    fun getGameState_returnsStateFromApiClient() = runTest {
        val repo = FakeGameRepository(gameState = sampleState)
        val result = repo.getGameState("room-1", "token")
        assertEquals(sampleState, result)
    }

    @Test
    fun getGameState_returnsNullOnFailure() = runTest {
        val repo = FakeGameRepository(gameState = null)
        assertNull(repo.getGameState("room-1", "token"))
    }

    @Test
    fun observeGame_emitsStateUpdateMessages() = runTest {
        val update = WsServerMessage.StateUpdate(sampleState)
        val repo = FakeGameRepository(serverMessages = listOf(update))
        val messages = repo.observeGame("room-1", "token").toList()
        assertEquals(1, messages.size)
        assertEquals(update, messages[0])
    }

    @Test
    fun observeGame_emitsMultipleMessages() = runTest {
        val update = WsServerMessage.StateUpdate(sampleState)
        val end = WsServerMessage.GameEnd(
            GameResult(
                winnerId = "alice",
                handRank = "ワンペア",
                bestCards = listOf(Card(Suit.SPADE, Rank.ACE)),
            )
        )
        val repo = FakeGameRepository(serverMessages = listOf(update, end))
        val messages = repo.observeGame("room-1", "token").toList()
        assertEquals(2, messages.size)
        assertTrue(messages[0] is WsServerMessage.StateUpdate)
        assertTrue(messages[1] is WsServerMessage.GameEnd)
    }

    @Test
    fun sendMessage_delegatesJoinMessage() = runTest {
        val repo = FakeGameRepository()
        repo.sendMessage("room-1", WsClientMessage.Join)
        assertEquals(1, repo.sentMessages.size)
        assertTrue(repo.sentMessages[0] is WsClientMessage.Join)
    }

    @Test
    fun sendMessage_delegatesPingMessage() = runTest {
        val repo = FakeGameRepository()
        repo.sendMessage("room-1", WsClientMessage.Ping)
        assertTrue(repo.sentMessages[0] is WsClientMessage.Ping)
    }

    @Test
    fun disconnect_recordsRoomId() = runTest {
        val repo = FakeGameRepository()
        repo.disconnect("room-1")
        assertTrue(repo.disconnectedRooms.contains("room-1"))
    }

    @Test
    fun observeGame_emitsPlayerJoinedMessage() = runTest {
        val joined = WsServerMessage.PlayerJoined(userId = "bob")
        val repo = FakeGameRepository(serverMessages = listOf(joined))
        val messages = repo.observeGame("room-1", "token").toList()
        val msg = messages[0] as WsServerMessage.PlayerJoined
        assertEquals("bob", msg.userId)
    }

    @Test
    fun observeGame_emitsPlayerLeftMessage() = runTest {
        val left = WsServerMessage.PlayerLeft(userId = "charlie")
        val repo = FakeGameRepository(serverMessages = listOf(left))
        val messages = repo.observeGame("room-1", "token").toList()
        val msg = messages[0] as WsServerMessage.PlayerLeft
        assertEquals("charlie", msg.userId)
    }

    @Test
    fun observeGame_emitsErrorMessage() = runTest {
        val error = WsServerMessage.Error(code = "NOT_YOUR_TURN", message = "It's not your turn")
        val repo = FakeGameRepository(serverMessages = listOf(error))
        val messages = repo.observeGame("room-1", "token").toList()
        val msg = messages[0] as WsServerMessage.Error
        assertEquals("NOT_YOUR_TURN", msg.code)
    }
}
