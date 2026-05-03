package com.cardgame.game

import com.cardgame.domain.poker.*
import com.cardgame.domain.poker.ServerGameRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.kotlin.datetime.datetime
import org.jetbrains.exposed.sql.statements.InsertStatement
import org.jetbrains.exposed.sql.statements.UpdateStatement
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

/**
 * [GamePersistenceRepository] の Exposed + PostgreSQL 実装。
 * すべての DB 操作は `newSuspendedTransaction` 内で行い、スレッドセーフを保証する。
 */
class GameRepositoryImpl : ServerGameRepository {

    override suspend fun findGameByRoomId(roomId: String): GameEntity? =
        newSuspendedTransaction {
            Games.selectAll().where { Games.roomId eq roomId }
                .singleOrNull()
                ?.toGameEntity()
        }

    override suspend fun saveGame(game: GameEntity): GameEntity =
        newSuspendedTransaction {
            val exists = Games.selectAll().where { Games.id eq game.id }.count() > 0
            if (exists) {
                Games.update({ Games.id eq game.id }) { it.fromGameEntity(game) }
            } else {
                Games.insert { it.fromGameEntity(game) }
            }
            game
        }

    override suspend fun findPlayersByGameId(gameId: String): List<PlayerEntity> =
        newSuspendedTransaction {
            Players.selectAll()
                .where { Players.gameId eq gameId }
                .orderBy(Players.createdAt, SortOrder.ASC)
                .map { it.toPlayerEntity() }
        }

    override suspend fun findPlayerByGameIdAndUserId(gameId: String, userId: String): PlayerEntity? =
        newSuspendedTransaction {
            Players.selectAll()
                .where { (Players.gameId eq gameId) and (Players.userId eq userId) }
                .singleOrNull()
                ?.toPlayerEntity()
        }

    override suspend fun savePlayer(player: PlayerEntity): PlayerEntity =
        newSuspendedTransaction {
            val exists = Players.selectAll().where { Players.id eq player.id }.count() > 0
            if (exists) {
                Players.update({ Players.id eq player.id }) { it.fromPlayerEntity(player) }
            } else {
                Players.insert {
                    it.fromPlayerEntity(player)
                    it[createdAt] = Clock.System.now().toLocalDateTime(TimeZone.UTC)
                }
            }
            player
        }

    override suspend fun resetPlayers(gameId: String): Unit =
        newSuspendedTransaction {
            Players.update({ Players.gameId eq gameId }) {
                it[holeCards] = ""
                it[roundBet]  = 0
                it[isActive]  = true
                it[position]  = null
            }
        }

    override suspend fun findActionsByGameIdAndPhase(gameId: String, phase: GamePhase): List<ActionEntity> =
        newSuspendedTransaction {
            PlayerActions.selectAll()
                .where { (PlayerActions.gameId eq gameId) and (PlayerActions.phase eq phase) }
                .map { it.toActionEntity() }
        }

    override suspend fun saveAction(action: ActionEntity): ActionEntity =
        newSuspendedTransaction {
            PlayerActions.insert {
                it[id]         = action.id
                it[gameId]     = action.gameId
                it[userId]     = action.userId
                it[phase]      = action.phase
                it[actionType] = action.actionType
                it[amount]     = action.amount
                it[createdAt]  = Clock.System.now().toLocalDateTime(TimeZone.UTC)
            }
            action
        }

    override suspend fun deleteActionsByGameId(gameId: String): Unit =
        newSuspendedTransaction {
            PlayerActions.deleteWhere { PlayerActions.gameId eq gameId }
        }

    // ── マッピング関数 ──────────────────────────────────────

    private fun ResultRow.toGameEntity() = GameEntity(
        id                   = this[Games.id],
        roomId               = this[Games.roomId],
        phase                = this[Games.phase],
        communityCardsEncoded = this[Games.communityCards],
        pot                  = this[Games.pot],
        currentBet           = this[Games.currentBet],
        currentTurnUserId    = this[Games.currentTurnUserId],
        btnUserId            = this[Games.btnUserId],
        smallBlind           = this[Games.smallBlind],
        bigBlind             = this[Games.bigBlind],
    )

    private fun UpdateStatement.fromGameEntity(g: GameEntity) {
        this[Games.id]                = g.id
        this[Games.roomId]            = g.roomId
        this[Games.phase]             = g.phase
        this[Games.communityCards]    = g.communityCardsEncoded
        this[Games.pot]               = g.pot
        this[Games.currentBet]        = g.currentBet
        this[Games.currentTurnUserId] = g.currentTurnUserId
        this[Games.btnUserId]         = g.btnUserId
        this[Games.smallBlind]        = g.smallBlind
        this[Games.bigBlind]          = g.bigBlind
    }

    private fun InsertStatement<*>.fromGameEntity(g: GameEntity) {
        this[Games.id]                = g.id
        this[Games.roomId]            = g.roomId
        this[Games.phase]             = g.phase
        this[Games.communityCards]    = g.communityCardsEncoded
        this[Games.pot]               = g.pot
        this[Games.currentBet]        = g.currentBet
        this[Games.currentTurnUserId] = g.currentTurnUserId
        this[Games.btnUserId]         = g.btnUserId
        this[Games.smallBlind]        = g.smallBlind
        this[Games.bigBlind]          = g.bigBlind
    }

    private fun ResultRow.toPlayerEntity() = PlayerEntity(
        id               = this[Players.id],
        gameId           = this[Players.gameId],
        userId           = this[Players.userId],
        holeCardsEncoded = this[Players.holeCards],
        isActive         = this[Players.isActive],
        chips            = this[Players.chips],
        roundBet         = this[Players.roundBet],
        position         = this[Players.position],
    )

    private fun UpdateStatement.fromPlayerEntity(p: PlayerEntity) {
        this[Players.holeCards] = p.holeCardsEncoded
        this[Players.isActive]  = p.isActive
        this[Players.chips]     = p.chips
        this[Players.roundBet]  = p.roundBet
        this[Players.position]  = p.position
    }

    private fun InsertStatement<*>.fromPlayerEntity(p: PlayerEntity) {
        this[Players.id]        = p.id
        this[Players.gameId]    = p.gameId
        this[Players.userId]    = p.userId
        this[Players.holeCards] = p.holeCardsEncoded
        this[Players.isActive]  = p.isActive
        this[Players.chips]     = p.chips
        this[Players.roundBet]  = p.roundBet
        this[Players.position]  = p.position
    }

    private fun ResultRow.toActionEntity() = ActionEntity(
        id         = this[PlayerActions.id],
        gameId     = this[PlayerActions.gameId],
        userId     = this[PlayerActions.userId],
        phase      = this[PlayerActions.phase],
        actionType = this[PlayerActions.actionType],
        amount     = this[PlayerActions.amount],
    )
}
