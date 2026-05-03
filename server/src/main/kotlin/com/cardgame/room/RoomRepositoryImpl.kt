package com.cardgame.room

import com.cardgame.database.Rooms
import com.cardgame.database.Users
import com.cardgame.domain.room.RoomSummary
import com.cardgame.domain.room.ServerRoomRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.sql.JoinType
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.plus
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.update

/**
 * [ServerRoomRepository] の Exposed + PostgreSQL 実装。
 * findAll / findById は Users テーブルと JOIN してユーザー名を取得する。
 */
class RoomRepositoryImpl : ServerRoomRepository {

    override suspend fun findAll(): List<RoomSummary> =
        newSuspendedTransaction {
            Rooms.join(Users, JoinType.INNER, onColumn = Rooms.createdBy, otherColumn = Users.id)
                .selectAll()
                .orderBy(Rooms.createdAt)
                .map { it.toSummary() }
        }

    override suspend fun findById(id: String): RoomSummary? =
        newSuspendedTransaction {
            Rooms.join(Users, JoinType.INNER, onColumn = Rooms.createdBy, otherColumn = Users.id)
                .selectAll()
                .where { Rooms.id eq id }
                .singleOrNull()
                ?.toSummary()
        }

    override suspend fun findCreatedByUserId(id: String): String? =
        newSuspendedTransaction {
            Rooms.selectAll()
                .where { Rooms.id eq id }
                .singleOrNull()
                ?.get(Rooms.createdBy)
        }

    override suspend fun create(
        id: String,
        name: String,
        createdByUserId: String,
        createdByUsername: String,
    ): RoomSummary =
        newSuspendedTransaction {
            Rooms.insert {
                it[Rooms.id]          = id
                it[Rooms.name]        = name
                it[Rooms.createdBy]   = createdByUserId
                it[Rooms.playerCount] = 0
                it[Rooms.status]      = "WAITING"
                it[Rooms.createdAt]   = Clock.System.now().toLocalDateTime(TimeZone.UTC)
            }
            RoomSummary(
                id          = id,
                name        = name,
                createdBy   = createdByUsername,
                playerCount = 0,
                maxPlayers  = 10,
                status      = "WAITING",
            )
        }

    override suspend fun delete(id: String): Unit =
        newSuspendedTransaction {
            Rooms.deleteWhere { Rooms.id eq id }
        }

    override suspend fun incrementPlayerCount(roomId: String): Unit =
        newSuspendedTransaction {
            Rooms.update({ Rooms.id eq roomId }) {
                it.update(playerCount, playerCount + 1)
            }
        }

    override suspend fun getPlayerCount(roomId: String): Int =
        newSuspendedTransaction {
            Rooms.selectAll()
                .where { Rooms.id eq roomId }
                .singleOrNull()
                ?.get(Rooms.playerCount) ?: 0
        }

    private fun ResultRow.toSummary() = RoomSummary(
        id          = this[Rooms.id],
        name        = this[Rooms.name],
        createdBy   = this[Users.username],
        playerCount = this[Rooms.playerCount],
        maxPlayers  = 10,
        status      = this[Rooms.status],
    )
}
