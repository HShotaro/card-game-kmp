package com.cardgame.room

import com.cardgame.domain.room.RoomSummary
import com.cardgame.domain.room.ServerRoomRepository
import com.cardgame.exception.ForbiddenException
import com.cardgame.exception.NotFoundException
import kotlinx.coroutines.test.runTest
import kotlin.test.*

// ─── Fake ──────────────────────────────────────────────────────────────────

private class FakeRoomRepository : ServerRoomRepository {
    private val rooms    = mutableMapOf<String, RoomSummary>()
    private val creators = mutableMapOf<String, String>()  // roomId -> createdByUserId

    override suspend fun findAll(): List<RoomSummary> = rooms.values.toList()
    override suspend fun findById(id: String): RoomSummary? = rooms[id]
    override suspend fun findCreatedByUserId(id: String): String? = creators[id]

    override suspend fun create(
        id: String, name: String, createdByUserId: String, createdByUsername: String,
    ): RoomSummary {
        val room = RoomSummary(id, name, createdByUsername, 0, 10, "WAITING")
        rooms[id]    = room
        creators[id] = createdByUserId
        return room
    }

    override suspend fun delete(id: String) { rooms.remove(id); creators.remove(id) }

    override suspend fun incrementPlayerCount(roomId: String) {
        rooms[roomId]?.let { rooms[roomId] = it.copy(playerCount = it.playerCount + 1) }
    }

    override suspend fun getPlayerCount(roomId: String): Int = rooms[roomId]?.playerCount ?: 0
}

// ─── Tests ─────────────────────────────────────────────────────────────────

/**
 * [RoomService] のユニットテスト。
 *
 * **テスト観点:**
 * - 正常作成 → [com.cardgame.domain.room.RoomSummary] 返却
 * - name 空白 → [IllegalArgumentException]（Value Object）
 * - 削除（作成者）→ 成功
 * - 削除（ADMIN）→ 成功
 * - 削除（非作成者・非 ADMIN）→ [com.cardgame.exception.ForbiddenException]
 * - 削除（不存在）→ [com.cardgame.exception.NotFoundException]
 * - 参加 → playerCount 増加
 * - 参加（10名満員）→ [IllegalArgumentException]
 * - 参加（不存在）→ [com.cardgame.exception.NotFoundException]
 */
class RoomServiceTest {

    private lateinit var repository: FakeRoomRepository
    private lateinit var service: RoomService

    @BeforeTest
    fun setUp() {
        repository = FakeRoomRepository()
        service    = RoomService(repository)
    }

    @Test
    fun createRoom_success() = runTest {
        val room = service.createRoom("Test Room", "user-1", "alice")
        assertEquals("Test Room", room.name)
        assertEquals("alice", room.createdBy)
        assertEquals(0, room.playerCount)
        assertEquals("WAITING", room.status)
    }

    // バリデーションは RoomName Value Object が担う → IllegalArgumentException
    @Test
    fun createRoom_blankName_throwsIllegalArgument() = runTest {
        assertFailsWith<IllegalArgumentException> {
            service.createRoom("", "user-1", "alice")
        }
    }

    @Test
    fun getRooms_returnsAll() = runTest {
        service.createRoom("Room A", "user-1", "alice")
        service.createRoom("Room B", "user-2", "bob")
        assertEquals(2, service.getRooms().size)
    }

    @Test
    fun deleteRoom_byCreator_success() = runTest {
        val room = service.createRoom("My Room", "user-1", "alice")
        service.deleteRoom(room.id, "user-1", isAdmin = false)
        assertTrue(service.getRooms().isEmpty())
    }

    @Test
    fun deleteRoom_byAdmin_success() = runTest {
        val room = service.createRoom("My Room", "user-1", "alice")
        service.deleteRoom(room.id, "admin-id", isAdmin = true)
        assertTrue(service.getRooms().isEmpty())
    }

    @Test
    fun deleteRoom_byOtherUser_throwsForbidden() = runTest {
        val room = service.createRoom("My Room", "user-1", "alice")
        assertFailsWith<ForbiddenException> {
            service.deleteRoom(room.id, "user-2", isAdmin = false)
        }
    }

    @Test
    fun deleteRoom_notFound_throwsNotFound() = runTest {
        assertFailsWith<NotFoundException> {
            service.deleteRoom("no-such-id", "user-1", isAdmin = false)
        }
    }

    @Test
    fun joinRoom_success_incrementsCount() = runTest {
        val room = service.createRoom("Room", "user-1", "alice")
        service.joinRoom(room.id, "user-2")
        assertEquals(1, repository.getPlayerCount(room.id))
    }

    @Test
    fun joinRoom_full_throwsIllegalArgument() = runTest {
        val room = service.createRoom("Room", "user-1", "alice")
        repeat(10) { service.joinRoom(room.id, "user-$it") }
        assertFailsWith<IllegalArgumentException> {
            service.joinRoom(room.id, "user-11")
        }
    }

    @Test
    fun joinRoom_notFound_throwsNotFound() = runTest {
        assertFailsWith<NotFoundException> {
            service.joinRoom("no-such-id", "user-1")
        }
    }
}
