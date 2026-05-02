package com.cardgame.game

import com.cardgame.domain.poker.ActionType
import com.cardgame.domain.poker.GamePhase
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

/**
 * ゲームテーブル。1ルームにつき最大1レコード存在する。
 * `:shared:domain` の [GamePhase] を使用して列挙型カラムを定義する。
 */
object Games : Table("games") {
    val id                = varchar("id", 36)
    val roomId            = varchar("room_id", 36)
    val phase             = enumerationByName<GamePhase>("phase", 20)
    val communityCards    = varchar("community_cards", 500).default("")
    val pot               = integer("pot").default(0)
    val currentBet        = integer("current_bet").default(0)
    val currentTurnUserId = varchar("current_turn_user_id", 255).nullable()
    val btnUserId         = varchar("btn_user_id", 255).nullable()
    val smallBlind        = integer("small_blind").default(5)
    val bigBlind          = integer("big_blind").default(10)
    override val primaryKey = PrimaryKey(id)
}

/**
 * プレイヤーテーブル。ゲームへの参加レコードを管理する。
 * `createdAt` 昇順でクエリすることで参加順（シート順）を保証する。
 */
object Players : Table("players") {
    val id        = varchar("id", 36)
    val gameId    = varchar("game_id", 36).references(Games.id)
    val userId    = varchar("user_id", 255)
    val holeCards = varchar("hole_cards", 100).default("")
    val isActive  = bool("is_active").default(true)
    val chips     = integer("chips").default(1000)
    val roundBet  = integer("round_bet").default(0)
    val position  = varchar("position", 10).nullable()
    val createdAt = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}

/**
 * プレイヤーアクションテーブル。ラウンド完了判定に使用する。
 * `:shared:domain` の [ActionType] / [GamePhase] を使用する。
 */
object PlayerActions : Table("player_actions") {
    val id         = varchar("id", 36)
    val gameId     = varchar("game_id", 36)
    val userId     = varchar("user_id", 255)
    val phase      = enumerationByName<GamePhase>("phase", 20)
    val actionType = enumerationByName<ActionType>("action_type", 10)
    val amount     = integer("amount").default(0)
    val createdAt  = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}
