package com.cardgame.uimodel.room

import com.cardgame.domain.room.ClientRoomRepository
import com.cardgame.domain.room.RoomException
import com.cardgame.domain.room.RoomSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
 * [RoomListViewModel] のテスト。
 *
 * ## テスト観点
 * - load: 正常取得時に rooms が更新される
 * - load: エラー時に error が設定される
 * - onRoomNameChange: newRoomName が更新される
 * - createRoom: 空白名では何もしない
 * - createRoom: 正常時に rooms が再取得される
 * - createRoom: エラー時に error が設定される
 * - deleteRoom: 正常時に rooms が再取得される
 * - deleteRoom: エラー時に error が設定される
 * - joinRoom: 正常時に joinedRoomId が設定される
 * - joinRoom: エラー時に error が設定される
 * - onJoinedRoomHandled: joinedRoomId が null にリセットされる
 * - logout: isLoggedOut が true になる、tokenStorage.clear が呼ばれる
 * - init: currentUsername が TokenStorage から読み込まれる
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val sampleRoom = RoomSummary(
        id = "room-1",
        name = "Test Room",
        createdBy = "alice",
        playerCount = 1,
        maxPlayers = 10,
        status = "WAITING",
    )

    private fun buildViewModel(
        roomRepository: ClientRoomRepository = FakeRoomRepository(),
        username: String = "alice",
    ) = RoomListViewModel(roomRepository, FakeTokenStorage(username = username))

    // ─── load ─────────────────────────────────────────────────────────────────

    @Test
    fun load_updatesRoomsOnSuccess() = runTest {
        val repo = FakeRoomRepository(rooms = listOf(sampleRoom))
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(sampleRoom), vm.uiState.value.rooms)
        assertFalse(vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun load_setsErrorOnFailure() = runTest {
        val repo = FakeRoomRepository(shouldThrow = true)
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(vm.uiState.value.error != null)
        assertFalse(vm.uiState.value.isLoading)
    }

    // ─── onRoomNameChange ──────────────────────────────────────────────────────

    @Test
    fun onRoomNameChange_updatesNewRoomName() = runTest {
        val vm = buildViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        vm.onRoomNameChange("My Room")
        assertEquals("My Room", vm.uiState.value.newRoomName)
    }

    // ─── createRoom ────────────────────────────────────────────────────────────

    @Test
    fun createRoom_doesNothingWhenNameIsBlank() = runTest {
        val repo = FakeRoomRepository()
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.onRoomNameChange("   ")
        vm.createRoom()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, repo.createCallCount)
    }

    @Test
    fun createRoom_refreshesRoomsOnSuccess() = runTest {
        val repo = FakeRoomRepository(rooms = listOf(sampleRoom))
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.onRoomNameChange("New Room")
        vm.createRoom()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, repo.createCallCount)
        assertEquals("", vm.uiState.value.newRoomName)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun createRoom_setsErrorOnFailure() = runTest {
        val repo = FakeRoomRepository(shouldThrow = true)
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.onRoomNameChange("New Room")
        vm.uiState.value.let {} // clear initial error
        val repo2 = FakeRoomRepository(shouldThrowOnCreate = true)
        val vm2 = buildViewModel(roomRepository = repo2)
        testDispatcher.scheduler.advanceUntilIdle()

        vm2.onRoomNameChange("New Room")
        vm2.createRoom()
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(vm2.uiState.value.error)
    }

    // ─── deleteRoom ────────────────────────────────────────────────────────────

    @Test
    fun deleteRoom_refreshesRoomsOnSuccess() = runTest {
        val repo = FakeRoomRepository(rooms = listOf(sampleRoom))
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.deleteRoom("room-1")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, repo.deleteCallCount)
        assertFalse(vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun deleteRoom_setsErrorOnFailure() = runTest {
        val repo = FakeRoomRepository(shouldThrowOnDelete = true)
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.deleteRoom("room-1")
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(vm.uiState.value.error)
    }

    // ─── joinRoom ──────────────────────────────────────────────────────────────

    @Test
    fun joinRoom_setsJoinedRoomIdOnSuccess() = runTest {
        val repo = FakeRoomRepository()
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.joinRoom("room-1")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("room-1", vm.uiState.value.joinedRoomId)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun joinRoom_setsErrorOnFailure() = runTest {
        val repo = FakeRoomRepository(shouldThrowOnJoin = true)
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.joinRoom("room-1")
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(vm.uiState.value.error)
        assertNull(vm.uiState.value.joinedRoomId)
    }

    // ─── onJoinedRoomHandled ───────────────────────────────────────────────────

    @Test
    fun onJoinedRoomHandled_resetsJoinedRoomId() = runTest {
        val repo = FakeRoomRepository()
        val vm = buildViewModel(roomRepository = repo)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.joinRoom("room-1")
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(vm.uiState.value.joinedRoomId)

        vm.onJoinedRoomHandled()
        assertNull(vm.uiState.value.joinedRoomId)
    }

    // ─── logout ────────────────────────────────────────────────────────────────

    @Test
    fun logout_setsIsLoggedOutAndClearsStorage() = runTest {
        val storage = FakeTokenStorage(username = "alice")
        val vm = RoomListViewModel(FakeRoomRepository(), storage)
        testDispatcher.scheduler.advanceUntilIdle()

        vm.logout()

        assertTrue(vm.uiState.value.isLoggedOut)
        assertTrue(storage.cleared)
    }

    // ─── init ─────────────────────────────────────────────────────────────────

    @Test
    fun init_loadsCurrentUsernameFromStorage() = runTest {
        val vm = buildViewModel(username = "bob")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("bob", vm.uiState.value.currentUsername)
    }
}

// ─── Fake 実装 ────────────────────────────────────────────────────────────────

private class FakeRoomRepository(
    private val rooms: List<RoomSummary> = emptyList(),
    private val shouldThrow: Boolean = false,
    private val shouldThrowOnCreate: Boolean = false,
    private val shouldThrowOnDelete: Boolean = false,
    private val shouldThrowOnJoin: Boolean = false,
) : ClientRoomRepository {
    var createCallCount = 0
    var deleteCallCount = 0

    override suspend fun getRooms(): List<RoomSummary> {
        if (shouldThrow) throw RoomException("取得失敗")
        return rooms
    }

    override suspend fun createRoom(name: String): RoomSummary {
        if (shouldThrowOnCreate) throw RoomException("作成失敗")
        createCallCount++
        return RoomSummary("new-room", name, "alice", 0, 10, "WAITING")
    }

    override suspend fun deleteRoom(id: String) {
        if (shouldThrowOnDelete) throw RoomException("削除失敗")
        deleteCallCount++
    }

    override suspend fun joinRoom(id: String) {
        if (shouldThrowOnJoin) throw RoomException("参加失敗")
    }
}

private class FakeTokenStorage(private val username: String = "") :
    com.cardgame.domain.auth.TokenStorage {
    var cleared = false

    override fun getToken(): String? = "fake-token"
    override fun saveToken(token: String) {}
    override fun getUsername(): String? = username.ifEmpty { null }
    override fun saveUsername(username: String) {}
    override fun clear() { cleared = true }
}
