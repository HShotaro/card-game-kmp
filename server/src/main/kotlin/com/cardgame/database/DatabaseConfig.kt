package com.cardgame.database

import com.cardgame.game.Games
import com.cardgame.game.PlayerActions
import com.cardgame.game.Players
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * PostgreSQL への接続を確立し、未作成テーブルを自動作成する。
 * 接続先は環境変数 `DATABASE_URL` / `DATABASE_USER` / `DATABASE_PASSWORD` で制御する。
 */
fun Application.configureDatabase() {
    val url  = System.getenv("DATABASE_URL")      ?: "jdbc:postgresql://localhost:5432/cardgame_db"
    val user = System.getenv("DATABASE_USER")     ?: System.getProperty("user.name")
    val pass = System.getenv("DATABASE_PASSWORD") ?: ""

    Database.connect(url, driver = "org.postgresql.Driver", user = user, password = pass)

    transaction {
        SchemaUtils.createMissingTablesAndColumns(
            Users, Rooms,
            Games, Players, PlayerActions,
        )
    }
}
