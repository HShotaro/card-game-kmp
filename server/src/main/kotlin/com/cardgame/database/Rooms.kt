package com.cardgame.database

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

/**
 * ルームテーブル。ルームの基本情報を管理する。
 * `createdBy` には Users.id（UUID）を格納し、username は JOIN で取得する。
 * `status` は "WAITING" または "IN_GAME" の文字列値を持つ。
 */
object Rooms : Table("rooms") {
    val id          = varchar("id", 36)
    val name        = varchar("name", 100)
    val createdBy   = varchar("created_by", 36).references(Users.id)
    val playerCount = integer("player_count").default(0)
    val status      = varchar("status", 20).default("WAITING")
    val createdAt   = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}
