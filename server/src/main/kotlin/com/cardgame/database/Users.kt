package com.cardgame.database

import org.jetbrains.exposed.sql.Table

/**
 * ユーザーテーブル。認証情報とロールを管理する。
 * `password` は BCrypt でハッシュ化した値を格納する。
 * `role` は "ADMIN" または "NORMAL"（デフォルト）。
 */
object Users : Table("users") {
    val id       = varchar("id", 36)
    val username = varchar("username", 50).uniqueIndex()
    val password = varchar("password", 255)
    val role     = varchar("role", 10).default("NORMAL")
    override val primaryKey = PrimaryKey(id)
}
