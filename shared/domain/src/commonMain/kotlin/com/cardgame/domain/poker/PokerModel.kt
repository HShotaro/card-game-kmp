package com.cardgame.domain.poker

import com.cardgame.domain.card.Card
import kotlinx.serialization.Serializable

@Serializable
enum class GamePhase { WAITING, PREFLOP, FLOP, TURN, RIVER, FINISHED }

@Serializable
enum class ActionType { FOLD, CHECK, BET, CALL, RAISE }

@Serializable
data class PlayerState(
    val userId: String,
    val holeCards: List<Card>,
    val isActive: Boolean,
    val chips: Int,
    val roundBet: Int,
    val position: String?,
)

@Serializable
data class GameState(
    val gameId: String,
    val roomId: String,
    val phase: GamePhase,
    val communityCards: List<Card>,
    val pot: Int,
    val currentBet: Int,
    val currentTurnUserId: String?,
    val smallBlind: Int,
    val bigBlind: Int,
    val players: List<PlayerState>,
)

@Serializable
data class PlayerAction(
    val type: ActionType,
    val amount: Int = 0,
)

@Serializable
data class GameResult(
    val winnerId: String,
    val handRank: String,
    val bestCards: List<Card>,
)
